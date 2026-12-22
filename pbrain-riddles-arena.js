/* PBrain Premium Futuristic Coding Riddles Arena — Web Companion
 * Preserves 100% of existing PBrainMindFresh RIDDLES (104) & CODING_LOGIC_PUZZLES (102)
 * while adding 6 interactive coding challenge categories, 5 progressive difficulty tiers,
 * Daily Riddle, XP/level unlocking, badges, hints, syntax-highlighted code console & 3D arena UI.
 */
const PBrainRiddlesArena = (() => {
  const STORAGE_KEY = "pbrain_riddles_arena_v1";

  const CATEGORIES = [
    {
      id: "output",
      title: "Predict the Output",
      shortTitle: "Output",
      icon: "▸_",
      accent: "#06b6d4",
      glow: "rgba(6,182,212,0.45)",
      desc: "Trace real loops, scopes, closures, pointers & bitwise ops."
    },
    {
      id: "find_bug",
      title: "Find the Bug",
      shortTitle: "Find Bug",
      icon: "⌖",
      accent: "#f43f5e",
      glow: "rgba(244,63,94,0.45)",
      desc: "Pinpoint the exact hidden defect inside production-style code."
    },
    {
      id: "fix_code",
      title: "Fix the Code",
      shortTitle: "Fix Code",
      icon: "🛠",
      accent: "#10b981",
      glow: "rgba(16,185,129,0.45)",
      desc: "Pick the cleanest patch that repairs broken algorithms."
    },
    {
      id: "missing_code",
      title: "Complete the Missing Code",
      shortTitle: "Fill Code",
      icon: "{ ? }",
      accent: "#3b82f6",
      glow: "rgba(59,130,246,0.45)",
      desc: "Restore the missing expression inside iconic CS templates."
    },
    {
      id: "logic",
      title: "Logic-Based Coding Puzzles",
      shortTitle: "Logic",
      icon: "◈",
      accent: "#a855f7",
      glow: "rgba(168,85,247,0.45)",
      desc: "All 104 classic PBrain riddles + 102 coding logic puzzles."
    },
    {
      id: "debugging",
      title: "Debugging Challenges",
      shortTitle: "Debug",
      icon: "⚡",
      accent: "#f59e0b",
      glow: "rgba(245,158,11,0.45)",
      desc: "Diagnose race conditions, leaks, precision bugs & crashes."
    }
  ];

  const DIFFICULTIES = [
    { id: "Beginner", label: "Beginner", xp: 20, unlockXp: 0, color: "#10b981", mult: "1.0x", badge: "TIER I" },
    { id: "Intermediate", label: "Intermediate", xp: 30, unlockXp: 0, color: "#06b6d4", mult: "1.5x", badge: "TIER II" },
    { id: "Advanced", label: "Advanced", xp: 45, unlockXp: 120, color: "#3b82f6", mult: "2.2x", badge: "TIER III" },
    { id: "Expert", label: "Expert", xp: 60, unlockXp: 320, color: "#8b5cf6", mult: "3.0x", badge: "TIER IV" },
    { id: "Master", label: "Master", xp: 85, unlockXp: 650, color: "#f59e0b", mult: "4.2x", badge: "TIER V" }
  ];

  const RANKS = [
    { name: "Syntax Scout", minXp: 0 },
    { name: "Logic Hacker", minXp: 120 },
    { name: "Bug Hunter", minXp: 320 },
    { name: "Code Architect", minXp: 650 },
    { name: "Grandmaster", minXp: 1100 }
  ];

  const BADGES = [
    { id: "first_solve", title: "First Spark", desc: "Solve your first coding riddle", icon: "✦", color: "#06b6d4" },
    { id: "streak_5", title: "Hot Streak", desc: "Reach a 5-answer streak", icon: "🔥", color: "#f97316" },
    { id: "bug_hunter", title: "Bug Hunter", desc: "Solve 5 Find, Fix, or Debug riddles", icon: "⌖", color: "#f43f5e" },
    { id: "output_oracle", title: "Output Oracle", desc: "Solve 5 Predict the Output riddles", icon: "▸_", color: "#3b82f6" },
    { id: "daily_solver", title: "Daily Champion", desc: "Complete a Daily Riddle", icon: "◈", color: "#f59e0b" },
    { id: "hint_free_5", title: "Pure Genius", desc: "Solve 5 riddles without hints", icon: "◆", color: "#10b981" },
    { id: "explorer_6", title: "Arena Explorer", desc: "Solve at least 1 in all 6 categories", icon: "⬡", color: "#a855f7" },
    { id: "master_xp", title: "Neon Legend", desc: "Earn 650+ Arena XP", icon: "👑", color: "#fbbf24" }
  ];

  // Curated authentic, progressive multi-language coding riddles
  const CURATED = [
    // === PREDICT THE OUTPUT ===
    {
      id: "out_b1", category: "output", difficulty: "Beginner", lang: "Python",
      prompt: "What does this Python snippet print?",
      code: `nums = [2, 4, 6, 8]\nprint(nums[-2] + nums[1])`,
      options: ["10", "12", "8", "IndexError"],
      correctIndex: 0,
      hint: "Negative index -1 is the last item; -2 is the second from the end.",
      explanation: "nums[-2] is 6 and nums[1] is 4, so 6 + 4 prints 10."
    },
    {
      id: "out_b2", category: "output", difficulty: "Beginner", lang: "JavaScript",
      prompt: "What is logged to the console?",
      code: `const a = "5";\nconst b = 2;\nconsole.log(a + b, a - b);`,
      options: ['"52" 3', "7 3", '"52" "52"', "NaN 3"],
      correctIndex: 0,
      hint: "The + operator concatenates strings, whereas - coerces operands to numbers.",
      explanation: '"5" + 2 triggers string concatenation ("52"), while "5" - 2 performs numeric subtraction (3).'
    },
    {
      id: "out_i1", category: "output", difficulty: "Intermediate", lang: "Python",
      prompt: "What output is produced by this default argument call?",
      code: `def add(item, box=[]):\n    box.append(item)\n    return box\n\nadd("A")\nprint(add("B"))`,
      options: [`['A', 'B']`, `['B']`, `['A']`, "TypeError"],
      correctIndex: 0,
      hint: "In Python, default mutable arguments are evaluated only once at function definition.",
      explanation: "Both calls share the exact same list object box, so after adding 'A' then 'B', it prints ['A', 'B']."
    },
    {
      id: "out_i2", category: "output", difficulty: "Intermediate", lang: "C++",
      prompt: "What does this C++ loop print?",
      code: `int sum = 0;\nfor (int i = 1; i <= 5; i++) {\n    if (i == 3) continue;\n    sum += i;\n}\ncout << sum;`,
      options: ["12", "15", "3", "11"],
      correctIndex: 0,
      hint: "continue skips only the current iteration rather than exiting the loop.",
      explanation: "It adds 1 + 2 + 4 + 5 = 12, skipping 3."
    },
    {
      id: "out_a1", category: "output", difficulty: "Advanced", lang: "JavaScript",
      prompt: "What order do these console logs appear in?",
      code: `console.log("1");\nsetTimeout(() => console.log("2"), 0);\nPromise.resolve().then(() => console.log("3"));\nconsole.log("4");`,
      options: ["1, 4, 3, 2", "1, 2, 3, 4", "1, 3, 4, 2", "1, 4, 2, 3"],
      correctIndex: 0,
      hint: "Microtasks (Promises) always drain before macrotasks (setTimeout).",
      explanation: "Synchronous logs run first (1, 4), then Promise microtask (3), then timer macrotask (2)."
    },
    {
      id: "out_a2", category: "output", difficulty: "Advanced", lang: "Java",
      prompt: "What does this Integer caching snippet print?",
      code: `Integer x = 127, y = 127;\nInteger p = 200, q = 200;\nSystem.out.println((x == y) + " " + (p == q));`,
      options: ["true false", "true true", "false false", "false true"],
      correctIndex: 0,
      hint: "Java caches autoboxed Integer objects in a specific byte-sized range.",
      explanation: "Java caches Integer instances from -128 to 127. x and y reuse the same object (true), while 200 creates two distinct objects (false)."
    },
    {
      id: "out_e1", category: "output", difficulty: "Expert", lang: "Python",
      prompt: "Trace the generator & list evaluation carefully:",
      code: `funcs = [lambda x: x + i for i in range(3)]\nprint([f(10) for f in funcs])`,
      options: ["[12, 12, 12]", "[10, 11, 12]", "[13, 13, 13]", "NameError"],
      correctIndex: 0,
      hint: "Python closures capture variables by reference (late binding), not value.",
      explanation: "When each lambda finally executes, loop variable i equals 2, so all three return 10 + 2 = 12."
    },
    {
      id: "out_m1", category: "output", difficulty: "Master", lang: "C++",
      prompt: "What does this bitwise expression evaluate to?",
      code: `int n = 12; // binary 1100\nint res = n & (n - 1);\ncout << res << " " << ((n & -n));`,
      options: ["8 4", "4 8", "12 1", "0 12"],
      correctIndex: 0,
      hint: "n & (n - 1) clears the lowest set bit; n & -n isolates it.",
      explanation: "1100 & 1011 = 1000 (8). Two's complement -12 ends in ...0100, so 12 & -12 isolates the lowest set bit (4)."
    },

    // === FIND THE BUG ===
    {
      id: "bug_b1", category: "find_bug", difficulty: "Beginner", lang: "Python",
      prompt: "Which line causes an off-by-one crash when summing a list?",
      code: `1: def total(arr):\n2:     s = 0\n3:     for i in range(len(arr) + 1):\n4:         s += arr[i]\n5:     return s`,
      options: ["Line 3: range(len(arr) + 1)", "Line 2: s = 0", "Line 4: s += arr[i]", "Line 5: return s"],
      correctIndex: 0,
      hint: "Valid indices run from 0 up to len(arr) - 1.",
      explanation: "range(len(arr) + 1) reaches index len(arr), raising IndexError. It should be range(len(arr))."
    },
    {
      id: "bug_b2", category: "find_bug", difficulty: "Beginner", lang: "JavaScript",
      prompt: "Why does isAdmin() always return true for every user?",
      code: `1: function isAdmin(user) {\n2:     if (user.role = "admin") {\n3:         return true;\n4:     }\n5:     return false;\n6: }`,
      options: ["Line 2 uses = assignment instead of ===", "Line 3 should return 'true'", "Line 5 is unreachable syntax", "Line 1 misses async"],
      correctIndex: 0,
      hint: "Check the operator inside the if condition closely.",
      explanation: "Single = assigns 'admin' to user.role and evaluates truthy. Use strict equality ===."
    },
    {
      id: "bug_i1", category: "find_bug", difficulty: "Intermediate", lang: "Java",
      prompt: "Why does this string check fail even when input is 'EXIT'?",
      code: `1: boolean shouldQuit(String cmd) {\n2:     String clean = cmd.trim().toUpperCase();\n3:     return clean == "EXIT";\n4: }`,
      options: ["Line 3 compares object references with ==", "Line 2 mutates immutable String", "Line 1 returns wrong primitive", "trim() deletes letters"],
      correctIndex: 0,
      hint: "In Java, Strings created at runtime do not always share the intern pool reference.",
      explanation: "Use clean.equals(\"EXIT\") or \"EXIT\".equals(clean) to compare character contents rather than memory references."
    },
    {
      id: "bug_i2", category: "find_bug", difficulty: "Intermediate", lang: "Python",
      prompt: "Why do all 3 rows update when modifying grid[0][1]?",
      code: `1: grid = [[0] * 3] * 3\n2: grid[0][1] = 9\n3: print(grid)`,
      options: ["Line 1 duplicates references to the same inner list", "Line 2 assigns out of bounds", "Lists cannot store ints", "print mutates lists"],
      correctIndex: 0,
      hint: "What does multiplying a list of lists actually copy?",
      explanation: "[[0]*3]*3 creates 3 pointers to the exact same row object. Use [[0]*3 for _ in range(3)]."
    },
    {
      id: "bug_a1", category: "find_bug", difficulty: "Advanced", lang: "JavaScript",
      prompt: "Why does this loop print 3, 3, 3 after 100ms instead of 0, 1, 2?",
      code: `1: for (var i = 0; i < 3; i++) {\n2:     setTimeout(() => {\n3:         console.log(i);\n4:     }, 100);\n5: }`,
      options: ["Line 1 uses function-scoped var shared across callbacks", "Line 2 needs clearTimeout", "Line 4 delay is too short", "Arrow functions block loops"],
      correctIndex: 0,
      hint: "Compare block scoping vs function scoping for loop counters.",
      explanation: "var i creates one binding shared by all 3 timers, which equals 3 once the loop ends. Replace var with let."
    },
    {
      id: "bug_e1", category: "find_bug", difficulty: "Expert", lang: "C++",
      prompt: "Find the subtle binary search bug on huge arrays:",
      code: `1: int mid = (low + high) / 2;\n2: if (arr[mid] == target) return mid;\n3: if (arr[mid] < target) low = mid + 1;\n4: else high = mid - 1;`,
      options: ["Line 1 can overflow 32-bit signed int", "Line 2 should use >=", "Line 3 skips target", "Line 4 loops forever"],
      correctIndex: 0,
      hint: "What happens when low and high are both near 1.5 billion?",
      explanation: "low + high can exceed INT_MAX (2,147,483,647) causing overflow. Use low + (high - low) / 2."
    },
    {
      id: "bug_m1", category: "find_bug", difficulty: "Master", lang: "SQL",
      prompt: "Why does this query return 0 rows even though NULL emails exist?",
      code: `1: SELECT id, name\n2: FROM users\n3: WHERE email != 'test@pbrain.dev'\n4:   AND backup_email = NULL;`,
      options: ["Line 4 uses = NULL instead of IS NULL", "Line 1 omits GROUP BY", "Line 2 misses semicolon", "Line 3 cannot use !="],
      correctIndex: 0,
      hint: "In SQL three-valued logic, comparing anything with NULL yields UNKNOWN.",
      explanation: "NULL represents an unknown value, so backup_email = NULL is never TRUE. Always write backup_email IS NULL."
    },

    // === FIX THE CODE ===
    {
      id: "fix_b1", category: "fix_code", difficulty: "Beginner", lang: "Python",
      prompt: "Fix this function so it returns the average as a clean float safely:",
      code: `def average(nums):\n    if not nums:\n        return 0.0\n    return sum(nums) // len(nums)  # <-- fix`,
      options: [
        "return sum(nums) / len(nums)",
        "return len(nums) / sum(nums)",
        "return sum(nums) % len(nums)",
        "return sum(nums) * len(nums)"
      ],
      correctIndex: 0,
      hint: "Compare Python floor division // versus true float division /.",
      explanation: "// discards the fractional remainder; / produces the true floating-point average."
    },
    {
      id: "fix_b2", category: "fix_code", difficulty: "Beginner", lang: "JavaScript",
      prompt: "Fix numeric sorting in JavaScript (currently [10, 2, 1] stays wrong):",
      code: `const scores = [10, 2, 30, 1];\nscores.sort(); // <-- fix`,
      options: [
        "scores.sort((a, b) => a - b);",
        "scores.sort((a, b) => a + b);",
        "scores.reverse();",
        "scores.sort('number');"
      ],
      correctIndex: 0,
      hint: "Default Array.prototype.sort() compares elements lexicographically as UTF-16 strings.",
      explanation: "Providing comparator (a, b) => a - b sorts numbers accurately in ascending order: [1, 2, 10, 30]."
    },
    {
      id: "fix_i1", category: "fix_code", difficulty: "Intermediate", lang: "Python",
      prompt: "Fix this palindrome checker to ignore letter casing and spaces:",
      code: `def is_pal(s):\n    clean = s.lower()  # <-- fix spaces\n    return clean == clean[::-1]`,
      options: [
        `clean = "".join(ch for ch in s.lower() if ch.isalnum())`,
        `clean = s.upper().split()`,
        `clean = s[::-1].strip()`,
        `clean = s.lower().sort()`
      ],
      correctIndex: 0,
      hint: "Remove spaces and punctuation before reversing.",
      explanation: "Filtering with ch.isalnum() on s.lower() strips spaces and punctuation so phrases like 'Race Car' match properly."
    },
    {
      id: "fix_a1", category: "fix_code", difficulty: "Advanced", lang: "JavaScript",
      prompt: "Fix this React-style state updater so rapid calls never lose counts:",
      code: `function addThree() {\n    setCount(count + 1);\n    setCount(count + 1);\n    setCount(count + 1);\n}`,
      options: [
        "setCount(c => c + 1); // repeated 3 times",
        "setCount(count++); // repeated 3 times",
        "setCount(count + 0.33);",
        "delete count; setCount(3);"
      ],
      correctIndex: 0,
      hint: "Batched updates read the same stale closure value unless passed an updater function.",
      explanation: "Functional updater c => c + 1 receives the latest queued state on each step, incrementing reliably by 3."
    },
    {
      id: "fix_e1", category: "fix_code", difficulty: "Expert", lang: "Python",
      prompt: "Fix this O(N²) duplicate check so it scales cleanly to O(N) time:",
      code: `def has_dup(nums):\n    seen = []  # <-- fix data structure\n    for x in nums:\n        if x in seen: return True\n        seen.append(x)\n    return False`,
      options: [
        "seen = set()  # and seen.add(x)",
        "seen = tuple()  # and seen + (x,)",
        "seen = sorted(nums)  # and seen.pop()",
        "seen = str(nums)"
      ],
      correctIndex: 0,
      hint: "Which Python structure provides O(1) average-case membership lookup?",
      explanation: "List membership (`in`) scans linearly O(N). Switching to a hash set makes each check O(1) average time."
    },
    {
      id: "fix_m1", category: "fix_code", difficulty: "Master", lang: "C++",
      prompt: "Eliminate the deadlock risk between two threads transferring funds:",
      code: `void transfer(Account& a, Account& b, int amt) {\n    lock_guard<mutex> l1(a.mtx);\n    lock_guard<mutex> l2(b.mtx);\n    a.bal -= amt; b.bal += amt;\n}`,
      options: [
        "scoped_lock lock(a.mtx, b.mtx); // deadlock-free ordering",
        "Sleep 10ms before locking b.mtx",
        "Remove l2 completely",
        "Lock a.mtx twice instead"
      ],
      correctIndex: 0,
      hint: "If Thread 1 calls transfer(A,B) while Thread 2 calls transfer(B,A), classic AB-BA deadlock occurs.",
      explanation: "std::scoped_lock acquires both mutexes atomically using a deadlock-avoidance algorithm regardless of argument order."
    },

    // === COMPLETE THE MISSING CODE ===
    {
      id: "miss_b1", category: "missing_code", difficulty: "Beginner", lang: "Python",
      prompt: "Fill in the blank to reverse a string cleanly:",
      code: `def reverse_str(text):\n    return text[ ??? ]`,
      options: ["::-1", "-1::", "::1", "0:-1"],
      correctIndex: 0,
      hint: "Use slice syntax [start:stop:step] with a negative step.",
      explanation: "text[::-1] traverses the entire string from back to front with step -1."
    },
    {
      id: "miss_b2", category: "missing_code", difficulty: "Beginner", lang: "JavaScript",
      prompt: "Keep only even numbers from the array:",
      code: `const evens = nums.filter(n => ???);`,
      options: ["n % 2 === 0", "n / 2 === 0", "n % 2 === 1", "n * 2 === 0"],
      correctIndex: 0,
      hint: "Use the modulo remainder operator %.",
      explanation: "Even integers leave remainder 0 when divided by 2."
    },
    {
      id: "miss_i1", category: "missing_code", difficulty: "Intermediate", lang: "Python",
      prompt: "Complete the Two Sum hash-map lookup inside one pass:",
      code: `seen = {}\nfor i, n in enumerate(nums):\n    comp = target - n\n    if ???:\n        return [seen[comp], i]\n    seen[n] = i`,
      options: ["comp in seen", "n in target", "seen[i] == comp", "i in seen"],
      correctIndex: 0,
      hint: "Check whether the needed complement value has already been recorded.",
      explanation: "Looking up comp in seen checks in O(1) time whether the partner index was previously visited."
    },
    {
      id: "miss_a1", category: "missing_code", difficulty: "Advanced", lang: "JavaScript",
      prompt: "Complete the classic debounce cleanup line:",
      code: `function debounce(fn, ms) {\n    let timer;\n    return (...args) => {\n        ???;\n        timer = setTimeout(() => fn(...args), ms);\n    };\n}`,
      options: ["clearTimeout(timer)", "return timer", "delete fn", "setInterval(fn, ms)"],
      correctIndex: 0,
      hint: "You must cancel any previously scheduled timer before creating a new one.",
      explanation: "clearTimeout(timer) resets the countdown so fn only fires once input pauses for ms milliseconds."
    },
    {
      id: "miss_e1", category: "missing_code", difficulty: "Expert", lang: "C++",
      prompt: "Complete the power-of-two bit trick (for n > 0):",
      code: `bool isPowerOfTwo(int n) {\n    return n > 0 && ( ??? ) == 0;\n}`,
      options: ["n & (n - 1)", "n | (n - 1)", "n ^ (n + 1)", "n >> 1"],
      correctIndex: 0,
      hint: "A power of two has exactly one 1-bit in binary.",
      explanation: "Subtracting 1 flips that single 1-bit to 0 and all lower bits to 1, so n & (n - 1) equals 0 strictly for powers of two."
    },
    {
      id: "miss_m1", category: "missing_code", difficulty: "Master", lang: "Python",
      prompt: "Complete Floyd's cycle detection condition on a linked list:",
      code: `slow = fast = head\nwhile fast and fast.next:\n    slow = slow.next\n    fast = fast.next.next\n    if ???:\n        return True\nreturn False`,
      options: ["slow is fast", "slow.val == fast.val", "head is slow", "fast.next is None"],
      correctIndex: 0,
      hint: "Two distinct nodes can hold the same value; compare node identity instead.",
      explanation: "Comparing object identity (slow is fast) guarantees both pointers literally meet at the exact same node inside the cycle."
    },

    // === DEBUGGING CHALLENGES ===
    {
      id: "dbg_b1", category: "debugging", difficulty: "Beginner", lang: "Python",
      prompt: "A recursive countdown crashes with RecursionError. What is the root cause?",
      code: `def countdown(n):\n    print(n)\n    countdown(n - 1)`,
      options: ["Missing base case (e.g. if n <= 0: return)", "print() runs too fast", "n - 1 should be n + 1", "Python forbids recursion"],
      correctIndex: 0,
      hint: "Every recursive function needs a stopping condition.",
      explanation: "Without a base case, countdown recurses indefinitely into negative numbers until the call stack overflows."
    },
    {
      id: "dbg_i1", category: "debugging", difficulty: "Intermediate", lang: "JavaScript",
      prompt: "A checkout test expects 0.1 + 0.2 === 0.3, yet fails in production. Why?",
      code: `const total = 0.1 + 0.2;\nconsole.log(total === 0.3); // false!`,
      options: ["IEEE-754 binary floating-point rounding yields 0.30000000000000004", "=== compares types wrongly", "0.3 is parsed as a string", "JS lacks decimals"],
      correctIndex: 0,
      hint: "Base-2 floats cannot represent tenths exactly.",
      explanation: "Store currency in integer cents (10 + 20 === 30) or compare within Number.EPSILON tolerance."
    },
    {
      id: "dbg_a1", category: "debugging", difficulty: "Advanced", lang: "JavaScript",
      prompt: "An SPA slowly eats 2 GB of RAM after opening/closing a modal 50 times. Most likely cause?",
      code: `function openModal() {\n    window.addEventListener("resize", handleResize);\n}`,
      options: ["Event listener leak — never removed on modal close", "Too many CSS animations", "Garbage collector stopped permanently", "window object expired"],
      correctIndex: 0,
      hint: "Check what retains closures and DOM references after close.",
      explanation: "Every openModal attaches another global resize listener referencing old modal state. Always call removeEventListener on cleanup."
    },
    {
      id: "dbg_e1", category: "debugging", difficulty: "Expert", lang: "SQL",
      prompt: "Loading 100 posts suddenly runs 101 database queries and spikes latency. Name this bug:",
      code: `posts = db.query("SELECT * FROM posts LIMIT 100")\nfor p in posts:\n    p.author = db.query("SELECT * FROM users WHERE id=?", p.user_id)`,
      options: ["N+1 Query Problem — fix with JOIN or batch IN clause", "SQL Injection vulnerability", "Deadlock cascade", "Missing primary key"],
      correctIndex: 0,
      hint: "1 initial query plus N queries inside a loop.",
      explanation: "Fetching each author separately triggers 100 extra round-trips. Eager-load via JOIN or SELECT ... WHERE id IN (...)."
    },
    {
      id: "dbg_m1", category: "debugging", difficulty: "Master", lang: "Backend",
      prompt: "Two concurrent API requests both redeem the same 1-use promo code successfully. What root defect allowed this?",
      code: `if (coupon.used == false) {\n    applyDiscount(user);\n    coupon.used = true;\n    db.save(coupon);\n}`,
      options: ["TOCTOU race condition — needs atomic conditional UPDATE / transaction lock", "Floating-point overflow", "HTTP caching header", "DNS lookup timeout"],
      correctIndex: 0,
      hint: "Both requests pass the check BEFORE either writes used = true.",
      explanation: "Time-Of-Check to Time-Of-Use race condition. Fix with an atomic UPDATE coupons SET used=true WHERE id=? AND used=false checking affected rows === 1."
    }
  ];

  // State
  let mode = "lobby"; // lobby | play | summary | badges
  let selectedCatId = "output";
  let selectedDiffId = "Beginner";
  let roundQs = [];
  let roundIdx = 0;
  let pickedIdx = null;
  let submitted = false;
  let hintUsed = false;
  let isDailyRun = false;
  let roundScore = 0;
  let roundXp = 0;
  let roundMaxStreak = 0;
  let roundStartStreak = 0;
  let roundBadges = [];
  let roundUnlocks = [];
  let activeHostId = "mf-panel-riddles";
  let toastQueue = [];
  let bankLoaded = false;
  let combinedPoolCache = null;

  function escapeHtml(s) {
    return String(s).replace(/[&<>"']/g, c => ({
      "&": "&amp;", "<": "&lt;", ">": "&gt;", "\"": "&quot;", "'": "&#39;"
    }[c]));
  }

  function todayKey() {
    const d = new Date();
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
  }

  function hashStr(s) {
    let h = 0;
    for (let i = 0; i < s.length; i++) h = (Math.imul(31, h) + s.charCodeAt(i)) | 0;
    return h >>> 0;
  }

  function shuffle(arr, seedStr) {
    const out = arr.slice();
    let s = seedStr ? (hashStr(seedStr) || 1) : ((Date.now() ^ Math.floor(Math.random() * 1e9)) >>> 0 || 1);
    for (let i = out.length - 1; i > 0; i--) {
      s = (Math.imul(1664525, s) + 1013904223) >>> 0;
      const j = s % (i + 1);
      [out[i], out[j]] = [out[j], out[i]];
    }
    return out;
  }

  function defaultState() {
    return {
      xp: 0,
      solvedIds: [],
      streak: 0,
      bestStreak: 0,
      hintFreeSolved: 0,
      catSolved: {},
      unlockedBadges: [],
      unlockedTiers: ["Beginner", "Intermediate"],
      dailySolvedDate: ""
    };
  }

  function loadProgress() {
    try {
      if (typeof localStorage === "undefined") return defaultState();
      const raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) return defaultState();
      return { ...defaultState(), ...JSON.parse(raw) };
    } catch (_) {
      return defaultState();
    }
  }

  function saveProgress(st) {
    try {
      if (typeof localStorage !== "undefined") {
        localStorage.setItem(STORAGE_KEY, JSON.stringify(st));
      }
    } catch (_) {}
  }

  function mapLegacyDiff(diffStr) {
    if (diffStr === "Easy") return "Beginner";
    if (diffStr === "Medium") return "Intermediate";
    if (diffStr === "Hard") return "Advanced";
    return "Beginner";
  }

  // Pull ALL real questions from existing PBrainMindFresh bank without altering it
  function getFullPool() {
    if (combinedPoolCache && bankLoaded) return combinedPoolCache;
    const pool = CURATED.slice();
    if (typeof PBrainMindFresh !== "undefined" && PBrainMindFresh.getCategoryQuestions) {
      bankLoaded = true;
      const all = PBrainMindFresh.getCategoryQuestions();
      const riddles = all.RIDDLES || [];
      const codingLogic = all.CODING_LOGIC_PUZZLES || [];

      riddles.forEach((q, idx) => {
        const tier = idx % 5 === 4 ? "Master" : idx % 5 === 3 ? "Expert" : mapLegacyDiff(q.difficulty);
        pool.push({
          id: q.id,
          category: "logic",
          difficulty: tier,
          lang: "CS Logic",
          prompt: q.prompt,
          code: "",
          options: q.options,
          correctIndex: q.correctIndex,
          hint: `Think closely about the core computer science concept matching: "${q.options[q.correctIndex].slice(0, 1)}..."`,
          explanation: q.explanation,
          source: "PBrain Riddles Bank"
        });
      });

      codingLogic.forEach((q, idx) => {
        const tier = idx % 5 === 4 ? "Master" : idx % 5 === 3 ? "Expert" : mapLegacyDiff(q.difficulty);
        pool.push({
          id: q.id,
          category: "output",
          difficulty: tier,
          lang: "Python / Bits",
          prompt: q.prompt,
          code: "",
          options: q.options,
          correctIndex: q.correctIndex,
          hint: "Trace each variable step-by-step on scratch paper before locking your choice.",
          explanation: q.explanation,
          source: "PBrain Coding Logic Bank"
        });
      });
    }
    combinedPoolCache = pool;
    return pool;
  }

  function getCategory(id) {
    return CATEGORIES.find(c => c.id === id) || CATEGORIES[0];
  }

  function getDifficulty(id) {
    return DIFFICULTIES.find(d => d.id === id) || DIFFICULTIES[0];
  }

  function getRank(xp) {
    let cur = RANKS[0];
    let next = RANKS[1] || null;
    for (let i = 0; i < RANKS.length; i++) {
      if (xp >= RANKS[i].minXp) {
        cur = RANKS[i];
        next = RANKS[i + 1] || null;
      }
    }
    const pct = next
      ? Math.max(0, Math.min(100, Math.round(((xp - cur.minXp) / (next.minXp - cur.minXp)) * 100)))
      : 100;
    return { cur, next, pct };
  }

  function isTierUnlocked(diffId, progress) {
    const d = getDifficulty(diffId);
    return progress.xp >= d.unlockXp || (progress.unlockedTiers || []).includes(diffId);
  }

  function getDailyRiddle() {
    const pool = getFullPool().filter(q => q.code && q.code.length > 0);
    const list = pool.length ? pool : getFullPool();
    const idx = hashStr(`pbrain_daily_${todayKey()}`) % list.length;
    return list[idx];
  }

  // Safe syntax highlighter for dark arena code console
  function highlightCode(rawCode) {
    if (!rawCode) return "";
    return rawCode.split("\n").map(line => {
      let safe = escapeHtml(line);
      // Highlight line numbers like "1: "
      safe = safe.replace(/^(\d+:\s)/, '<span class="ra-tok-ln">$1</span>');
      // Highlight comments
      if (safe.includes("# ") || safe.includes("// ")) {
        safe = safe.replace(/(# .*|\/\/ .*)$/, '<span class="ra-tok-cmt">$1</span>');
      }
      // Highlight placeholder blank
      safe = safe.replace(/\?\?\?/g, '<span class="ra-tok-blank">???</span>');
      // Highlight strings
      safe = safe.replace(/(&quot;[^&]*&quot;|&#39;[^&]*&#39;)/g, '<span class="ra-tok-str">$1</span>');
      // Highlight keywords
      safe = safe.replace(
        /\b(def|return|if|else|for|in|while|const|let|var|function|int|bool|boolean|cout|SELECT|FROM|WHERE|AND|LIMIT|void|class|new|true|false|True|False|None|NULL|IS|continue|async|await)\b/g,
        '<span class="ra-tok-kw">$1</span>'
      );
      // Highlight standalone numbers (avoid touching already-injected HTML attributes)
      safe = safe.replace(/(?<![\w&;#="-])\b(\d+(?:\.\d+)?)\b(?![^<]*>)/g, '<span class="ra-tok-num">$1</span>');
      return `<div class="ra-code-line">${safe || "&nbsp;"}</div>`;
    }).join("");
  }

  function buildRoundQuestions(catId, diffId, count = 6) {
    const pool = getFullPool();
    const exact = pool.filter(q => q.category === catId && q.difficulty === diffId);
    const sameCat = pool.filter(q => q.category === catId && q.difficulty !== diffId);
    const fallback = pool.filter(q => q.category !== catId);
    const picked = [
      ...shuffle(exact),
      ...shuffle(sameCat),
      ...shuffle(fallback)
    ].slice(0, count);
    // Dedupe by id preserving order
    const seen = new Set();
    return picked.filter(q => {
      if (seen.has(q.id)) return false;
      seen.add(q.id);
      return true;
    });
  }

  function evaluateAchievementsAndUnlocks(progress, q, wasCorrect, usedHint, wasDaily) {
    const newBadges = [];
    const newTiers = [];

    // Tier unlocks
    DIFFICULTIES.forEach(d => {
      if (progress.xp >= d.unlockXp && !(progress.unlockedTiers || []).includes(d.id)) {
        progress.unlockedTiers = [...(progress.unlockedTiers || []), d.id];
        newTiers.push(d);
      }
    });

    const unlockBadge = id => {
      if (!progress.unlockedBadges.includes(id)) {
        progress.unlockedBadges.push(id);
        const b = BADGES.find(x => x.id === id);
        if (b) newBadges.push(b);
      }
    };

    if (wasCorrect) {
      if (progress.solvedIds.length >= 1) unlockBadge("first_solve");
      if (progress.streak >= 5) unlockBadge("streak_5");
      if (progress.hintFreeSolved >= 5) unlockBadge("hint_free_5");
      if (wasDaily) unlockBadge("daily_solver");
      const bugCount = (progress.catSolved.find_bug || 0) + (progress.catSolved.fix_code || 0) + (progress.catSolved.debugging || 0);
      if (bugCount >= 5) unlockBadge("bug_hunter");
      if ((progress.catSolved.output || 0) >= 5) unlockBadge("output_oracle");
      const touchedCats = CATEGORIES.filter(c => (progress.catSolved[c.id] || 0) > 0).length;
      if (touchedCats >= 6) unlockBadge("explorer_6");
      if (progress.xp >= 650) unlockBadge("master_xp");
    }

    return { newBadges, newTiers };
  }

  function startRound(catId = selectedCatId, diffId = selectedDiffId) {
    const progress = loadProgress();
    if (!isTierUnlocked(diffId, progress)) {
      const req = getDifficulty(diffId).unlockXp;
      toastQueue.push(`🔒 Reach ${req} XP to unlock ${diffId} tier!`);
      render();
      return;
    }
    selectedCatId = catId;
    selectedDiffId = diffId;
    isDailyRun = false;
    roundQs = buildRoundQuestions(catId, diffId, 6);
    roundIdx = 0;
    pickedIdx = null;
    submitted = false;
    hintUsed = false;
    roundScore = 0;
    roundXp = 0;
    roundStartStreak = progress.streak;
    roundMaxStreak = progress.streak;
    roundBadges = [];
    roundUnlocks = [];
    mode = "play";
    render();
  }

  function startDaily() {
    const daily = getDailyRiddle();
    isDailyRun = true;
    selectedCatId = daily.category;
    selectedDiffId = daily.difficulty;
    roundQs = [daily];
    roundIdx = 0;
    pickedIdx = null;
    submitted = false;
    hintUsed = false;
    roundScore = 0;
    roundXp = 0;
    roundBadges = [];
    roundUnlocks = [];
    mode = "play";
    render();
  }

  function selectOption(idx) {
    if (submitted) return;
    pickedIdx = idx;
    render();
  }

  function revealHint() {
    if (submitted || hintUsed) return;
    hintUsed = true;
    render();
  }

  function submitAnswer() {
    if (submitted || pickedIdx === null) return;
    const q = roundQs[roundIdx];
    if (!q) return;

    submitted = true;
    const progress = loadProgress();
    const isCorrect = pickedIdx === q.correctIndex;
    const diff = getDifficulty(selectedDiffId);

    if (isCorrect) {
      roundScore += 1;
      progress.streak += 1;
      progress.bestStreak = Math.max(progress.bestStreak, progress.streak);
      roundMaxStreak = Math.max(roundMaxStreak, progress.streak);

      const baseXp = isDailyRun ? 50 : diff.xp;
      const hintPenalty = hintUsed ? 10 : 0;
      const streakBonus = progress.streak >= 3 ? Math.min(25, progress.streak * 4) : 0;
      const earned = Math.max(10, baseXp - hintPenalty + streakBonus);

      progress.xp += earned;
      roundXp += earned;
      if (!progress.solvedIds.includes(q.id)) progress.solvedIds.push(q.id);
      progress.catSolved[q.category] = (progress.catSolved[q.category] || 0) + 1;
      if (!hintUsed) progress.hintFreeSolved += 1;
      if (isDailyRun) progress.dailySolvedDate = todayKey();

      if (typeof appState !== "undefined") {
        appState.quizScore = (appState.quizScore || 0) + earned;
      }
      if (typeof recordActivity === "function") {
        recordActivity(`Coding Riddles (${getCategory(q.category).shortTitle}): +${earned} XP`);
      }

      const { newBadges, newTiers } = evaluateAchievementsAndUnlocks(progress, q, true, hintUsed, isDailyRun);
      newBadges.forEach(b => {
        roundBadges.push(b);
        toastQueue.push(`🏅 Badge Unlocked: ${b.title}!`);
      });
      newTiers.forEach(t => {
        roundUnlocks.push(t);
        toastQueue.push(`⚡ Tier Unlocked: ${t.label} (${t.mult} XP)!`);
      });
    } else {
      progress.streak = 0;
    }

    saveProgress(progress);
    render();
  }

  function nextQuestion() {
    if (roundIdx < roundQs.length - 1) {
      roundIdx += 1;
      pickedIdx = null;
      submitted = false;
      hintUsed = false;
      render();
    } else {
      mode = "summary";
      render();
    }
  }

  function retryQuestion() {
    pickedIdx = null;
    submitted = false;
    render();
  }

  function setDifficulty(diffId) {
    const progress = loadProgress();
    if (!isTierUnlocked(diffId, progress)) {
      const req = getDifficulty(diffId).unlockXp;
      toastQueue.push(`🔒 ${diffId} unlocks at ${req} XP (you have ${progress.xp} XP).`);
      render();
      return;
    }
    selectedDiffId = diffId;
    render();
  }

  function renderToasts() {
    if (!toastQueue.length) return "";
    const msg = toastQueue.shift();
    setTimeout(() => {
      const el = document.getElementById("raLiveToast");
      if (el) el.classList.add("ra-toast-hide");
    }, 3400);
    return `<div id="raLiveToast" class="ra-toast" role="status">${escapeHtml(msg)}</div>`;
  }

  function renderLobby(progress) {
    const rank = getRank(progress.xp);
    const pool = getFullPool();
    const daily = getDailyRiddle();
    const dailyDone = progress.dailySolvedDate === todayKey();
    const totalRiddles = pool.length;

    const diffPills = DIFFICULTIES.map(d => {
      const unlocked = isTierUnlocked(d.id, progress);
      const active = selectedDiffId === d.id && unlocked;
      const pctToUnlock = unlocked ? 100 : Math.min(100, Math.round((progress.xp / d.unlockXp) * 100));
      return `<button type="button" class="ra-diff-card ${active ? "active" : ""} ${unlocked ? "" : "locked"}" style="--ra-accent:${d.color};" onclick="PBrainRiddlesArena.setDifficulty('${d.id}')">
        <span class="ra-diff-top">
          <span class="ra-diff-badge">${d.badge}</span>
          <span class="ra-diff-mult">${unlocked ? d.mult : `🔒 ${d.unlockXp} XP`}</span>
        </span>
        <strong class="ra-diff-name">${d.label}</strong>
        <span class="ra-diff-bar"><span style="width:${pctToUnlock}%;background:${d.color};"></span></span>
      </button>`;
    }).join("");

    const catCards = CATEGORIES.map(c => {
      const catPoolCount = pool.filter(q => q.category === c.id).length;
      const solvedInCat = progress.catSolved[c.id] || 0;
      const fillPct = Math.min(100, Math.round((solvedInCat / Math.max(1, catPoolCount)) * 100));
      return `<button type="button" class="ra-cat-card" style="--ra-accent:${c.accent};--ra-glow:${c.glow};" onclick="PBrainRiddlesArena.startRound('${c.id}', '${selectedDiffId}')">
        <div class="ra-cat-head">
          <span class="ra-cat-icon">${escapeHtml(c.icon)}</span>
          <span class="ra-cat-count">${catPoolCount} Qs</span>
        </div>
        <div class="ra-cat-title">${escapeHtml(c.title)}</div>
        <div class="ra-cat-desc">${escapeHtml(c.desc)}</div>
        <div class="ra-cat-foot">
          <div class="ra-mini-track"><div class="ra-mini-fill" style="width:${Math.max(solvedInCat > 0 ? 8 : 0, fillPct)}%;background:${c.accent};"></div></div>
          <span class="ra-cat-go">Enter →</span>
        </div>
      </button>`;
    }).join("");

    const badgePreview = BADGES.slice(0, 6).map(b => {
      const earned = progress.unlockedBadges.includes(b.id);
      return `<span class="ra-badge-chip ${earned ? "earned" : ""}" style="--ra-accent:${b.color};" title="${escapeHtml(b.title)}: ${escapeHtml(b.desc)}">
        <span>${b.icon}</span> ${escapeHtml(b.title)}
      </span>`;
    }).join("");

    return `
      <div class="ra-hero">
        <div class="ra-hero-copy">
          <div class="ra-eyebrow">
            <span class="ra-pulse-dot"></span>
            <span>PBRAIN • INTERACTIVE ARENA • ${totalRiddles}+ REAL CHALLENGES</span>
          </div>
          <h2 class="ra-title">Coding Riddles <span>Arena</span></h2>
          <p class="ra-subtitle">Crack output puzzles, hunt subtle production bugs, fix broken algorithms, and unlock Master rank inside the neon code arena.</p>
          <div class="ra-hero-actions">
            <button type="button" class="ra-cta-primary" onclick="PBrainRiddlesArena.startRound('${selectedCatId}', '${selectedDiffId}')">
              <span>⚡ Start Challenge</span>
            </button>
            <button type="button" class="ra-cta-ghost" onclick="PBrainRiddlesArena.openBadges()">
              <span>🏅 Badges (${progress.unlockedBadges.length}/${BADGES.length})</span>
            </button>
          </div>
        </div>

        <div class="ra-stage-3d" aria-hidden="true">
          <div class="ra-orbit-ring"></div>
          <div class="ra-orbit-ring ring-2"></div>
          <div class="ra-cube">
            <div class="ra-cube-face face-front">&lt;/&gt;</div>
            <div class="ra-cube-face face-back">{ }</div>
            <div class="ra-cube-face face-right">01</div>
            <div class="ra-cube-face face-left">λ</div>
            <div class="ra-cube-face face-top">Σ</div>
            <div class="ra-cube-face face-bottom">⚡</div>
          </div>
          <div class="ra-float-tag tag-1">O(log N)</div>
          <div class="ra-float-tag tag-2">bug == null</div>
        </div>
      </div>

      <div class="ra-top-grid">
        <div class="ra-glass ra-xp-card">
          <div class="ra-xp-head">
            <div>
              <div class="ra-label">ARENA RANK</div>
              <div class="ra-rank-name">${escapeHtml(rank.cur.name)}</div>
            </div>
            <div class="ra-xp-num"><strong>${progress.xp}</strong><span>XP</span></div>
          </div>
          <div class="ra-xp-track"><div class="ra-xp-fill" style="width:${rank.pct}%;"></div></div>
          <div class="ra-xp-meta">
            <span>${rank.next ? `${rank.next.minXp - progress.xp} XP to ${rank.next.name}` : "Max Rank Achieved!"}</span>
            <span>🔥 Best Streak: ${progress.bestStreak}</span>
          </div>
          <div class="ra-stat-strip">
            <div><strong>${progress.solvedIds.length}</strong><span>Solved</span></div>
            <div><strong>${progress.streak}</strong><span>Streak</span></div>
            <div><strong>${progress.unlockedBadges.length}/${BADGES.length}</strong><span>Badges</span></div>
            <div><strong>${progress.unlockedTiers.length}/5</strong><span>Tiers</span></div>
          </div>
        </div>

        <div class="ra-glass ra-daily-card ${dailyDone ? "done" : ""}">
          <div class="ra-daily-head">
            <span class="ra-daily-pill">${dailyDone ? "✓ DAILY CLEARED" : "★ DAILY RIDDLE"}</span>
            <span class="ra-daily-xp">+50 BONUS XP</span>
          </div>
          <div class="ra-daily-title">${escapeHtml(daily.prompt.slice(0, 88))}${daily.prompt.length > 88 ? "..." : ""}</div>
          <div class="ra-daily-meta">
            <span>${escapeHtml(getCategory(daily.category).shortTitle)}</span>
            <span>•</span>
            <span>${escapeHtml(daily.lang || "Logic")}</span>
            <span>•</span>
            <span>${escapeHtml(daily.difficulty)}</span>
          </div>
          <button type="button" class="ra-daily-btn" onclick="PBrainRiddlesArena.startDaily()">
            ${dailyDone ? "Replay Daily Riddle →" : "Launch Daily Riddle →"}
          </button>
        </div>
      </div>

      <div class="ra-section">
        <div class="ra-section-head">
          <div>
            <div class="ra-label">SELECT CLEARANCE</div>
            <div class="ra-section-title">5 Progressive Difficulty Tiers</div>
          </div>
          <span class="ra-section-pill">Active: ${escapeHtml(selectedDiffId)}</span>
        </div>
        <div class="ra-diff-grid">${diffPills}</div>
      </div>

      <div class="ra-section">
        <div class="ra-section-head">
          <div>
            <div class="ra-label">ARENA MODULES</div>
            <div class="ra-section-title">6 Challenge Categories</div>
          </div>
          <span class="ra-section-pill">Real PBrain Content</span>
        </div>
        <div class="ra-cat-grid">${catCards}</div>
      </div>

      <div class="ra-glass ra-ach-strip">
        <div class="ra-label" style="margin-bottom:8px;">ACHIEVEMENTS PREVIEW</div>
        <div class="ra-badge-row">${badgePreview}</div>
      </div>
    `;
  }

  function renderPlay(progress) {
    const q = roundQs[roundIdx];
    if (!q) {
      mode = "lobby";
      return renderLobby(progress);
    }
    const cat = getCategory(q.category);
    const diff = getDifficulty(selectedDiffId);
    const isCorrect = submitted && pickedIdx === q.correctIndex;

    const progressSegs = roundQs.map((_, i) => {
      const cls = i < roundIdx ? "done" : i === roundIdx ? "active" : "";
      return `<span class="ra-seg ${cls}"></span>`;
    }).join("");

    const optionsHtml = q.options.map((opt, idx) => {
      const letter = String.fromCharCode(65 + idx);
      let cls = "ra-opt";
      if (!submitted && pickedIdx === idx) cls += " selected";
      if (submitted) {
        if (idx === q.correctIndex) cls += " correct";
        else if (idx === pickedIdx && idx !== q.correctIndex) cls += " wrong";
      }
      return `<button type="button" class="${cls}" onclick="PBrainRiddlesArena.selectOption(${idx})" ${submitted ? "disabled" : ""}>
        <span class="ra-opt-key">${letter}</span>
        <span class="ra-opt-text">${escapeHtml(opt)}</span>
        ${submitted && idx === q.correctIndex ? '<span class="ra-opt-mark">✓</span>' : ""}
        ${submitted && idx === pickedIdx && idx !== q.correctIndex ? '<span class="ra-opt-mark">✕</span>' : ""}
      </button>`;
    }).join("");

    const codeBlockHtml = q.code ? `
      <div class="ra-console">
        <div class="ra-console-bar">
          <div class="ra-console-dots"><i></i><i></i><i></i></div>
          <span class="ra-console-lang">${escapeHtml(q.lang || "CODE")}</span>
        </div>
        <div class="ra-console-body">${highlightCode(q.code)}</div>
      </div>
    ` : "";

    const hintHtml = hintUsed ? `
      <div class="ra-hint-box">
        <strong>💡 HINT</strong>
        <span>${escapeHtml(q.hint || "Trace the logic carefully from top to bottom.")}</span>
      </div>
    ` : "";

    const feedbackHtml = submitted ? `
      <div class="ra-feedback ${isCorrect ? "ok" : "err"}">
        <div class="ra-feedback-head">
          <strong>${isCorrect ? "✓ Correct! Logic Verified" : "✕ Not Quite — Check the Explanation"}</strong>
          ${isCorrect ? `<span class="ra-xp-burst">+${Math.max(10, (isDailyRun ? 50 : diff.xp) - (hintUsed ? 10 : 0))} XP</span>` : ""}
        </div>
        <p>${escapeHtml(q.explanation)}</p>
        <div class="ra-feedback-actions">
          ${!isCorrect ? `<button type="button" class="ra-cta-ghost" onclick="PBrainRiddlesArena.retryQuestion()">↻ Retry</button>` : ""}
          <button type="button" class="ra-cta-primary" onclick="PBrainRiddlesArena.nextQuestion()">
            <span>${roundIdx < roundQs.length - 1 ? "Next Challenge →" : "View Results →"}</span>
          </button>
        </div>
      </div>
    ` : "";

    return `
      <div class="ra-play-hud">
        <button type="button" class="ra-back-btn" onclick="PBrainRiddlesArena.backToLobby()">← Arena</button>
        <div class="ra-hud-center">
          <span class="ra-hud-pill" style="--ra-accent:${cat.accent};">${escapeHtml(cat.shortTitle)}</span>
          <span class="ra-hud-pill" style="--ra-accent:${diff.color};">${isDailyRun ? "DAILY" : escapeHtml(diff.label)}</span>
        </div>
        <div class="ra-hud-stats">
          <span>⚡ ${progress.xp} XP</span>
          <span>🔥 ${progress.streak}</span>
        </div>
      </div>

      <div class="ra-seg-row">${progressSegs}</div>

      <div class="ra-glass ra-question-card">
        <div class="ra-q-meta">
          <span>${isDailyRun ? "DAILY CHALLENGE" : `CHALLENGE ${roundIdx + 1} OF ${roundQs.length}`}</span>
          <span>${escapeHtml(q.source || q.lang || "Arena Original")}</span>
        </div>
        <h3 class="ra-q-prompt">${escapeHtml(q.prompt)}</h3>
        ${codeBlockHtml}
        ${hintHtml}
        <div class="ra-options-grid">${optionsHtml}</div>

        ${!submitted ? `
          <div class="ra-action-bar">
            <button type="button" class="ra-cta-ghost" onclick="PBrainRiddlesArena.revealHint()" ${hintUsed ? "disabled" : ""}>
              ${hintUsed ? "💡 Hint Revealed" : "💡 Use Hint (-10 XP)"}
            </button>
            <button type="button" class="ra-cta-primary" onclick="PBrainRiddlesArena.submitAnswer()" ${pickedIdx === null ? "disabled" : ""}>
              <span>Submit Answer</span>
            </button>
          </div>
        ` : feedbackHtml}
      </div>
    `;
  }

  function renderSummary(progress) {
    const accuracy = roundQs.length ? Math.round((roundScore / roundQs.length) * 100) : 0;
    const unlockCards = [
      ...roundUnlocks.map(t => `<div class="ra-unlock-card tier">⚡ Tier Unlocked: <strong>${escapeHtml(t.label)}</strong> (${t.mult} XP)</div>`),
      ...roundBadges.map(b => `<div class="ra-unlock-card badge">${b.icon} Badge Earned: <strong>${escapeHtml(b.title)}</strong></div>`)
    ].join("");

    const diffIdx = DIFFICULTIES.findIndex(d => d.id === selectedDiffId);
    const nextDiff = diffIdx >= 0 && diffIdx < DIFFICULTIES.length - 1 ? DIFFICULTIES[diffIdx + 1] : null;
    const canNext = nextDiff && isTierUnlocked(nextDiff.id, progress);

    return `
      <div class="ra-glass ra-summary">
        <div class="ra-summary-orb">${accuracy >= 80 ? "🏆" : accuracy >= 50 ? "⚡" : "🧠"}</div>
        <div class="ra-label">ROUND COMPLETE</div>
        <h2 class="ra-summary-title">${accuracy >= 80 ? "Arena Dominated!" : accuracy >= 50 ? "Solid Execution!" : "Keep Sharpening!"}</h2>
        <div class="ra-summary-grid">
          <div><strong>${roundScore}/${roundQs.length}</strong><span>Correct</span></div>
          <div><strong>${accuracy}%</strong><span>Accuracy</span></div>
          <div><strong>+${roundXp}</strong><span>XP Earned</span></div>
          <div><strong>${roundMaxStreak}</strong><span>Streak</span></div>
        </div>
        ${unlockCards ? `<div class="ra-unlock-stack">${unlockCards}</div>` : ""}
        <div class="ra-summary-actions">
          <button type="button" class="ra-cta-ghost" onclick="PBrainRiddlesArena.backToLobby()">← Arena Hub</button>
          <button type="button" class="ra-cta-ghost" onclick="PBrainRiddlesArena.startRound('${selectedCatId}', '${selectedDiffId}')">↻ Play Again</button>
          ${canNext ? `<button type="button" class="ra-cta-primary" onclick="PBrainRiddlesArena.startRound('${selectedCatId}', '${nextDiff.id}')"><span>Next: ${escapeHtml(nextDiff.label)} →</span></button>` : ""}
        </div>
      </div>
    `;
  }

  function renderBadges(progress) {
    const cards = BADGES.map(b => {
      const earned = progress.unlockedBadges.includes(b.id);
      return `<div class="ra-glass ra-ach-card ${earned ? "earned" : "locked"}" style="--ra-accent:${b.color};">
        <div class="ra-ach-icon">${b.icon}</div>
        <div>
          <div class="ra-ach-title">${escapeHtml(b.title)}</div>
          <div class="ra-ach-desc">${escapeHtml(b.desc)}</div>
        </div>
        <span class="ra-ach-status">${earned ? "UNLOCKED" : "LOCKED"}</span>
      </div>`;
    }).join("");

    return `
      <div class="ra-play-hud">
        <button type="button" class="ra-back-btn" onclick="PBrainRiddlesArena.backToLobby()">← Arena</button>
        <div class="ra-hud-center"><span class="ra-hud-pill" style="--ra-accent:#fbbf24;">ACHIEVEMENTS</span></div>
        <div class="ra-hud-stats"><span>${progress.unlockedBadges.length}/${BADGES.length}</span></div>
      </div>
      <div class="ra-ach-grid">${cards}</div>
    `;
  }

  function render(targetId) {
    if (targetId) activeHostId = targetId;
    if (typeof document === "undefined") return;
    const host = document.getElementById(activeHostId);
    if (!host) return;
    const progress = loadProgress();
    let inner = "";
    if (mode === "play") inner = renderPlay(progress);
    else if (mode === "summary") inner = renderSummary(progress);
    else if (mode === "badges") inner = renderBadges(progress);
    else inner = renderLobby(progress);

    host.innerHTML = `<div class="ra-arena">${renderToasts()}${inner}</div>`;
  }

  return {
    CATEGORIES,
    DIFFICULTIES,
    BADGES,
    CURATED,
    getFullPool,
    getDailyRiddle,
    getRank,
    isTierUnlocked,
    highlightCode,
    buildRoundQuestions,
    render,
    startRound,
    startDaily,
    setDifficulty,
    selectOption,
    revealHint,
    submitAnswer,
    nextQuestion,
    retryQuestion,
    openBadges() { mode = "badges"; render(); },
    backToLobby() { mode = "lobby"; render(); },
    getState() {
      return {
        mode,
        selectedCatId,
        selectedDiffId,
        roundCount: roundQs.length,
        roundIdx,
        pickedIdx,
        submitted,
        hintUsed,
        isDailyRun,
        progress: loadProgress()
      };
    }
  };
})();

if (typeof module !== "undefined" && module.exports) {
  module.exports = PBrainRiddlesArena;
}
