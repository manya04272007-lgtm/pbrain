// PBrain Bug Hunter – Independent Debugging & Fix-the-Code Module
// Preserves ALL 25 existing bugChallenges from data/course_practice.json and merges
// verified 4-level Fix-the-Code challenges from data/bug_hunter.json.
const BugHunterModule = (() => {
  const LEVELS = ["All", "Beginner", "Intermediate", "Advanced", "Expert"];
  const COMPILER_LANGS = new Set(["c", "cpp", "java", "python", "javascript", "kotlin", "r", "bash", "go", "csharp", "ruby", "php"]);

  const state = {
    loaded: false,
    loading: false,
    challenges: [],
    selectedLanguage: "All",
    selectedDifficulty: "All",
    searchQuery: "",
    activeMode: "mcq", // "mcq" | "fix"
    activeChallengeId: null,
    mcqSelections: {},
    hintsShown: {},
    solutionOpen: {},
    editorCode: {},
    testResults: {},
    isRunningTests: false,
    statusMessage: "",
    statusTone: "info" // "info" | "ok" | "err"
  };

  function esc(str) {
    return String(str == null ? "" : str)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;");
  }

  function mapLangId(langLabel, rawLangId) {
    if (rawLangId) return String(rawLangId).trim().toLowerCase();
    const s = String(langLabel || "").trim().toLowerCase();
    if (s === "c++" || s === "cpp") return "cpp";
    if (s === "c") return "c";
    if (s === "python") return "python";
    if (s === "java") return "java";
    if (s === "javascript" || s === "js") return "javascript";
    if (s === "r" || s === "r programming") return "r";
    if (s === "bash" || s === "linux" || s === "shell") return "bash";
    if (s === "sql" || s === "dbms") return "sql";
    if (s.includes("html") || s.includes("css")) return "html";
    if (s === "dsa") return "python";
    return "python";
  }

  function inferDifficulty(item, idx) {
    if (item && item.difficulty && LEVELS.includes(item.difficulty)) return item.difficulty;
    const id = String((item && item.id) || "");
    if (id.endsWith("_1")) return "Beginner";
    if (id.endsWith("_2")) return "Intermediate";
    if (id.endsWith("_3")) return "Advanced";
    return ["Beginner", "Intermediate", "Advanced", "Expert"][idx % 4];
  }

  function normalizeLegacyBug(item, idx) {
    const langLabel = item.lang || item.language || "Python";
    const langId = mapLangId(langLabel, item.langId);
    const options = Array.isArray(item.options) ? item.options : [];
    const correctIdx = typeof item.correctOptionIndex === "number"
      ? item.correctOptionIndex
      : (typeof item.correct === "number" ? item.correct : 0);
    return {
      id: item.id,
      courseId: item.courseId || "all",
      lang: langLabel,
      langId,
      difficulty: inferDifficulty(item, idx),
      topic: item.topic || `${langLabel} Debugging`,
      title: item.title || "Debug Challenge",
      summary: item.summary || `Inspect the ${langLabel} snippet and locate the bug.`,
      code: item.code || item.buggyCode || "",
      fixedCode: item.fixedCode || "",
      options,
      correct: correctIdx,
      hints: Array.isArray(item.hints) && item.hints.length
        ? item.hints
        : [
            `Focus on how ${langLabel} evaluates the highlighted operation.`,
            options[correctIdx] ? `Look closely for: ${options[correctIdx].slice(0, 60)}` : "Trace each line carefully."
          ],
      explanation: item.explanation || "",
      testCases: Array.isArray(item.testCases) ? item.testCases : [],
      hasFixMode: Boolean(item.fixedCode && item.fixedCode.trim().length > 0),
      isLegacyPreserved: true
    };
  }

  function normalizeUpgradedBug(item) {
    const langLabel = item.lang || item.language || "Python";
    const langId = mapLangId(langLabel, item.langId);
    return {
      id: item.id,
      courseId: item.courseId || "all",
      lang: langLabel,
      langId,
      difficulty: LEVELS.includes(item.difficulty) ? item.difficulty : "Intermediate",
      topic: item.topic || `${langLabel} Debugging`,
      title: item.title || "Bug Hunter Challenge",
      summary: item.summary || "",
      code: item.code || "",
      fixedCode: item.fixedCode || "",
      options: Array.isArray(item.options) ? item.options : [],
      correct: typeof item.correct === "number" ? item.correct : 0,
      hints: Array.isArray(item.hints) ? item.hints : [],
      explanation: item.explanation || "",
      testCases: Array.isArray(item.testCases) ? item.testCases : [],
      hasFixMode: Boolean(item.fixedCode && item.fixedCode.trim().length > 0),
      isLegacyPreserved: false
    };
  }

  function canonBugId(id) {
    if (typeof PBrainProfile !== "undefined" && PBrainProfile.xpCalculator && PBrainProfile.xpCalculator.canonicalBugId) {
      return PBrainProfile.xpCalculator.canonicalBugId(id);
    }
    const n = String(id || "").trim().toLowerCase();
    return n.startsWith("prac_mcq_bugchallenges_") ? n.slice("prac_mcq_bugchallenges_".length) : n;
  }

  function getSolvedBugSet() {
    const out = new Set();
    if (typeof appState !== "undefined" && appState.telemetry) {
      (Array.isArray(appState.telemetry.bugHunterSolvedIds) ? appState.telemetry.bugHunterSolvedIds : []).forEach(id => {
        const c = canonBugId(id);
        if (c) out.add(c);
      });
      (Array.isArray(appState.telemetry.solvedPracticeIds) ? appState.telemetry.solvedPracticeIds : []).forEach(id => {
        const norm = String(id || "").trim().toLowerCase();
        const isBug = norm.startsWith("prac_mcq_bugchallenges_") || norm.startsWith("bug_") || norm.startsWith("bh_") || (norm.startsWith("bug") && norm.length > 3 && /^\d+$/.test(norm.slice(3)));
        if (isBug) {
          const c = canonBugId(norm);
          if (c) out.add(c);
        }
      });
    }
    return out;
  }

  function getXpBreakdown() {
    if (typeof PBrainProfile !== "undefined" && PBrainProfile.computeXpBreakdown) {
      return PBrainProfile.computeXpBreakdown();
    }
    return { practiceSolvedCount: 0, bugHunterSolvedCount: 0, outputMasterSolvedCount: 0, cappedSuccessfulRuns: 0, practiceXp: 0, bugHunterXp: 0, outputMasterXp: 0, runXp: 0, totalXp: 0 };
  }

  let loadPromise = null;
  async function ensureLoaded() {
    if (state.loaded) return;
    if (loadPromise) return loadPromise;
    state.loading = true;
    loadPromise = (async () => {
      try {
        const loadCp = (typeof PBrainDataLoader !== "undefined" && PBrainDataLoader.loadCoursePractice)
          ? PBrainDataLoader.loadCoursePractice().catch(() => ({}))
          : fetch("./data/course_practice.json").then(r => r.ok ? r.json() : {}).catch(() => ({}));
        const loadBh = (typeof PBrainDataLoader !== "undefined" && PBrainDataLoader.loadBugHunter)
          ? PBrainDataLoader.loadBugHunter().catch(() => ({}))
          : fetch("./data/bug_hunter.json").then(r => r.ok ? r.json() : {}).catch(() => ({}));
        const [cpRes, bhRes] = await Promise.all([loadCp, loadBh]);
      const seen = new Set();
      const merged = [];
      const legacyBugs = Array.isArray(cpRes.bugChallenges) ? cpRes.bugChallenges : [];
      const upgradedBugs = Array.isArray(bhRes.challenges) ? bhRes.challenges : [];

      upgradedBugs.forEach(item => {
        const norm = normalizeUpgradedBug(item);
        const key = canonBugId(norm.id);
        if (key && !seen.has(key)) {
          seen.add(key);
          merged.push(norm);
        }
      });
      legacyBugs.forEach((item, idx) => {
        const norm = normalizeLegacyBug(item, idx);
        const key = canonBugId(norm.id);
        if (key && !seen.has(key)) {
          seen.add(key);
          merged.push(norm);
        }
      });

      state.challenges = merged;
      if (!state.activeChallengeId && merged.length) {
        state.activeChallengeId = merged[0].id;
      }
      state.loaded = true;
    } finally {
      state.loading = false;
      loadPromise = null;
    }
    })();
    return loadPromise;
  }

  function getFilteredChallenges() {
    const q = state.searchQuery.trim().toLowerCase();
    return state.challenges.filter(c => {
      const langOk = state.selectedLanguage === "All" || c.lang === state.selectedLanguage;
      const diffOk = state.selectedDifficulty === "All" || c.difficulty === state.selectedDifficulty;
      const searchOk = !q ||
        c.title.toLowerCase().includes(q) ||
        c.topic.toLowerCase().includes(q) ||
        c.lang.toLowerCase().includes(q) ||
        c.summary.toLowerCase().includes(q);
      return langOk && diffOk && searchOk;
    });
  }

  function getActiveChallenge(filtered) {
    const list = filtered || getFilteredChallenges();
    return list.find(c => c.id === state.activeChallengeId) || list[0] || null;
  }

  function setLanguage(lang) {
    state.selectedLanguage = lang;
    const filtered = getFilteredChallenges();
    if (!filtered.some(c => c.id === state.activeChallengeId)) {
      state.activeChallengeId = filtered[0] ? filtered[0].id : null;
    }
    state.statusMessage = "";
    render();
  }

  function setDifficulty(level) {
    state.selectedDifficulty = level;
    const filtered = getFilteredChallenges();
    if (!filtered.some(c => c.id === state.activeChallengeId)) {
      state.activeChallengeId = filtered[0] ? filtered[0].id : null;
    }
    state.statusMessage = "";
    render();
  }

  function setSearch(q) {
    state.searchQuery = String(q || "");
    const filtered = getFilteredChallenges();
    if (!filtered.some(c => c.id === state.activeChallengeId)) {
      state.activeChallengeId = filtered[0] ? filtered[0].id : null;
    }
    render();
  }

  function setMode(mode) {
    state.activeMode = mode === "fix" ? "fix" : "mcq";
    state.statusMessage = "";
    render();
  }

  function selectChallenge(id) {
    state.activeChallengeId = id;
    state.statusMessage = "";
    const ch = state.challenges.find(x => x.id === id);
    if (state.activeMode === "fix" && ch && !ch.hasFixMode) {
      state.activeMode = "mcq";
    }
    render();
  }

  function revealNextHint(id) {
    const ch = state.challenges.find(x => x.id === id);
    if (!ch) return;
    const cur = state.hintsShown[id] || 0;
    state.hintsShown[id] = Math.min(ch.hints.length, cur + 1);
    render();
  }

  function toggleSolution(id) {
    state.solutionOpen[id] = !state.solutionOpen[id];
    render();
  }

  function updateCode(id, code) {
    state.editorCode[id] = String(code || "");
  }

  function resetCode(id) {
    const ch = state.challenges.find(x => x.id === id);
    if (!ch) return;
    state.editorCode[id] = ch.code;
    delete state.testResults[id];
    state.statusMessage = "Code reset to buggy starter.";
    state.statusTone = "info";
    render();
  }

  function pickOption(id, idx) {
    const ch = state.challenges.find(x => x.id === id);
    if (!ch || state.mcqSelections[id] !== undefined) return;
    state.mcqSelections[id] = idx;
    const ok = idx === ch.correct;
    const solvedSet = getSolvedBugSet();
    const already = solvedSet.has(canonBugId(ch.id));
    if (ok) {
      if (typeof PBrainProfile !== "undefined" && PBrainProfile.recordBugHunterSolved) {
        PBrainProfile.recordBugHunterSolved(ch.id, ch.title, ch.langId, "Find the Bug");
      }
      state.statusMessage = already
        ? "Correct! Already credited previously."
        : "Bug identified! +20 XP awarded.";
      state.statusTone = "ok";
    } else {
      state.statusMessage = "Not quite. Reveal a hint or compare with the explanation.";
      state.statusTone = "err";
    }
    render();
  }

  async function runFixTests(id) {
    const ch = state.challenges.find(x => x.id === id);
    if (!ch || state.isRunningTests) return;
    const userCode = state.editorCode[id] !== undefined ? state.editorCode[id] : ch.code;
    if (!userCode.trim()) {
      state.statusMessage = "Enter your fix before running tests.";
      state.statusTone = "err";
      render();
      return;
    }

    const canCompile = COMPILER_LANGS.has(ch.langId) && ch.testCases.length > 0 && typeof PBrainCompiler !== "undefined" && PBrainCompiler.execute;
    if (!canCompile) {
      const norm = s => String(s || "").replace(/\s+/g, " ").trim();
      const matched = ch.fixedCode && norm(userCode) === norm(ch.fixedCode);
      state.testResults[id] = [{
        label: "Static fix verification",
        expected: `Matches verified ${ch.lang} fix`,
        actual: matched ? "Exact fix verified" : "Differs from verified fix",
        passed: Boolean(matched),
        error: ""
      }];
      const already = getSolvedBugSet().has(canonBugId(ch.id));
      if (matched) {
        if (typeof PBrainProfile !== "undefined" && PBrainProfile.recordBugHunterSolved) {
          PBrainProfile.recordBugHunterSolved(ch.id, ch.title, ch.langId, "Fix the Code");
        }
        state.statusMessage = already ? "Fix verified! Already credited previously." : "Fix verified! +20 XP awarded.";
        state.statusTone = "ok";
      } else {
        state.statusMessage = "Not matching yet. Check a hint or inspect the verified fix.";
        state.statusTone = "err";
      }
      render();
      return;
    }

    state.isRunningTests = true;
    state.statusMessage = "Running test cases via PBrain Compiler...";
    state.statusTone = "info";
    render();

    const results = [];
    const stdinCache = new Map();
    let shortCircuitErr = "";
    try {
      for (const tc of ch.testCases) {
        const stdinVal = tc.stdin || "";
        const expected = String(tc.expectedOutput || "").replace(/\r\n/g, "\n").trim();
        if (shortCircuitErr) {
          results.push({
            label: tc.label || "Test case",
            expected,
            actual: "Skipped",
            passed: false,
            error: shortCircuitErr
          });
          continue;
        }
        let res;
        if (stdinCache.has(stdinVal)) {
          res = stdinCache.get(stdinVal);
        } else {
          res = await PBrainCompiler.execute(ch.langId, userCode, stdinVal, { isBatchTest: true });
          stdinCache.set(stdinVal, res);
        }
        const actual = String((res && (res.stdout != null ? res.stdout : res.output)) || "").replace(/\r\n/g, "\n").trim();
        const err = String((res && (res.compileError || res.runtimeError)) || "").trim();
        results.push({
          label: tc.label || "Test case",
          expected,
          actual: actual || (err ? "Error" : "(empty)"),
          passed: Boolean(res && res.success && actual === expected),
          error: err
        });
        if (res && (res.compileError || res.cancelled || res.isRateLimited || res.isInfraError)) {
          shortCircuitErr = err || "Stopped remaining tests to prevent unnecessary API requests.";
        }
      }
      state.testResults[id] = results;
      const allPassed = results.length > 0 && results.every(r => r.passed);
      const already = getSolvedBugSet().has(canonBugId(ch.id));
      if (allPassed) {
        if (typeof PBrainProfile !== "undefined" && PBrainProfile.recordBugHunterSolved) {
          PBrainProfile.recordBugHunterSolved(ch.id, ch.title, ch.langId, "Fix the Code");
        }
        state.statusMessage = already ? "All tests passed! Already credited previously." : "All tests passed! +20 XP awarded.";
        state.statusTone = "ok";
      } else {
        const passed = results.filter(r => r.passed).length;
        state.statusMessage = `${passed}/${results.length} tests passed. Keep debugging!`;
        state.statusTone = "err";
      }
    } catch (err) {
      state.statusMessage = `Compiler error: ${(err && err.message) || String(err)}`;
      state.statusTone = "err";
    } finally {
      state.isRunningTests = false;
      render();
    }
  }

  function render() {
    if (typeof document === "undefined") return;
    const host = document.getElementById("bugHunterRoot");
    if (!host) return;
    if (!state.loaded && !state.loading) {
      host.innerHTML = `<div class="bh-card"><div class="section-sub">Loading Bug Hunter challenges...</div></div>`;
      ensureLoaded().then(() => render());
      return;
    }

    const solvedSet = getSolvedBugSet();
    const xp = getXpBreakdown();
    const languages = ["All", ...Array.from(new Set(state.challenges.map(c => c.lang))).sort()];
    const filtered = getFilteredChallenges();
    const active = getActiveChallenge(filtered);

    const statusToneClass = state.statusTone === "ok" ? "bh-banner-ok" : state.statusTone === "err" ? "bh-banner-err" : "bh-banner-info";

    host.innerHTML = `
      <div class="bh-hero-card">
        <div class="bh-hero-top">
          <div>
            <div class="bh-eyebrow">🐞 DEBUGGING &amp; FIX-THE-CODE</div>
            <h2 class="bh-title">Bug Hunter</h2>
            <p class="bh-sub">${solvedSet.size}/${state.challenges.length} fixed • ${xp.bugHunterXp} Bug XP • ${xp.totalXp} Total XP</p>
          </div>
          <div class="bh-xp-pill">${xp.totalXp} XP</div>
        </div>
        <div class="bh-search-row">
          <input id="bhSearchInput" class="bh-search-input" type="search" placeholder="Search bugs by title, topic, or language..." value="${esc(state.searchQuery)}" />
        </div>
        <div class="bh-chip-row" aria-label="Language filters">
          ${languages.map(lang => `<button type="button" class="bh-chip ${state.selectedLanguage === lang ? "active" : ""}" data-bh-lang="${esc(lang)}">${esc(lang)}</button>`).join("")}
        </div>
        <div class="bh-chip-row" aria-label="Difficulty filters">
          ${LEVELS.map(lv => `<button type="button" class="bh-chip level ${state.selectedDifficulty === lv ? "active" : ""}" data-bh-level="${esc(lv)}">${esc(lv === "All" ? "All Levels" : lv)}</button>`).join("")}
        </div>
      </div>

      ${!filtered.length ? `
        <div class="bh-card" style="text-align:center;">
          <div style="font-weight:800;margin-bottom:6px;">No matching bug challenges</div>
          <div class="section-sub" style="margin-bottom:12px;">Clear search or pick All Levels to continue debugging.</div>
          <button type="button" class="btn btn-outline" id="bhResetFiltersBtn">Reset Filters</button>
        </div>
      ` : `
        <div class="bh-chip-row" aria-label="Challenges">
          ${filtered.map(ch => {
            const done = solvedSet.has(canonBugId(ch.id));
            return `<button type="button" class="bh-chip ${active && ch.id === active.id ? "active" : ""} ${done ? "done" : ""}" data-bh-ch="${esc(ch.id)}">${done ? "✓ " : ""}${esc(ch.title)} · ${esc(ch.lang)}</button>`;
          }).join("")}
        </div>

        ${active ? renderChallengeCard(active, solvedSet, statusToneClass) : ""}
      `}
    `;

    bindEvents(host);
  }

  function renderChallengeCard(ch, solvedSet, statusToneClass) {
    const done = solvedSet.has(canonBugId(ch.id));
    const hintsShown = state.hintsShown[ch.id] || 0;
    const showSol = Boolean(state.solutionOpen[ch.id]);
    const picked = state.mcqSelections[ch.id];
    const editorVal = state.editorCode[ch.id] !== undefined ? state.editorCode[ch.id] : ch.code;
    const results = state.testResults[ch.id] || [];
    const mode = state.activeMode === "fix" && ch.hasFixMode ? "fix" : "mcq";

    return `
      <div class="bh-card ${done ? "solved" : ""}">
        <div class="bh-meta-row">
          <span class="bh-badge lang">${esc(ch.lang)}</span>
          <span class="bh-badge level">${esc(ch.difficulty)}</span>
          ${done ? `<span class="bh-badge ok">Solved +20 XP</span>` : ""}
        </div>
        <h3 class="bh-card-title">${esc(ch.title)}</h3>
        <p class="bh-card-sub">${esc(ch.topic)} • ${esc(ch.summary)}</p>
        <div class="bh-mode-row">
          <button type="button" class="bh-mode-btn ${mode === "mcq" ? "active" : ""}" data-bh-mode="mcq">Find the Bug</button>
          ${ch.hasFixMode ? `<button type="button" class="bh-mode-btn ${mode === "fix" ? "active" : ""}" data-bh-mode="fix">Fix the Code</button>` : ""}
        </div>
      </div>

      ${state.statusMessage ? `<div class="bh-banner ${statusToneClass}">${esc(state.statusMessage)}</div>` : ""}

      ${mode === "mcq" ? `
        <div class="bh-card">
          <div class="bh-section-label">Inspect the Buggy Code</div>
          <pre class="bh-code-block"><code>${esc(ch.code)}</code></pre>
          <div class="bh-section-label" style="margin-top:12px;">Pick the exact root cause / fix:</div>
          <div class="bh-options">
            ${ch.options.map((opt, idx) => {
              const isSel = picked === idx;
              const isCor = idx === ch.correct;
              const cls = picked === undefined ? "" : (isCor ? "correct" : (isSel ? "wrong" : "dim"));
              return `<button type="button" class="bh-option ${cls}" data-bh-opt="${idx}" data-bh-id="${esc(ch.id)}" ${picked !== undefined ? "disabled" : ""}>${esc(opt)}</button>`;
            }).join("")}
          </div>
          ${picked !== undefined ? `<div class="bh-explain">${esc(ch.explanation)}</div>` : ""}
        </div>
      ` : `
        <div class="bh-card">
          <div class="bh-section-label">Fix the Code (${esc(ch.lang)})</div>
          <textarea id="bhFixEditor" class="bh-editor" spellcheck="false" data-bh-editor="${esc(ch.id)}">${esc(editorVal)}</textarea>
          <div class="bh-action-row">
            <button type="button" class="bh-run-btn" id="bhRunTestsBtn" data-bh-run="${esc(ch.id)}" ${state.isRunningTests ? "disabled" : ""}>
              ${state.isRunningTests ? "Running tests..." : (ch.testCases.length ? "▶ Run & Grade Fix" : "✓ Verify Fix")}
            </button>
            <button type="button" class="btn btn-outline" id="bhResetCodeBtn" data-bh-reset="${esc(ch.id)}">Reset</button>
          </div>
          ${results.length ? `
            <div class="bh-test-list">
              ${results.map(r => `
                <div class="bh-test-item ${r.passed ? "pass" : "fail"}">
                  <div class="bh-test-head">${r.passed ? "PASS" : "FAIL"} • ${esc(r.label)}</div>
                  <div class="bh-test-line">Expected: <code>${esc(r.expected)}</code></div>
                  <div class="bh-test-line">Actual: <code>${esc(r.actual)}</code></div>
                  ${r.error ? `<div class="bh-test-err">${esc(r.error.slice(0, 240))}</div>` : ""}
                </div>
              `).join("")}
            </div>
          ` : ""}
        </div>
      `}

      <div class="bh-card">
        <div class="bh-action-row">
          <button type="button" class="btn btn-outline" data-bh-hint="${esc(ch.id)}" ${hintsShown >= ch.hints.length ? "disabled" : ""}>💡 Hint (${hintsShown}/${ch.hints.length})</button>
          <button type="button" class="btn btn-outline" data-bh-sol="${esc(ch.id)}">${showSol ? "Hide Solution" : "Verified Solution"}</button>
        </div>
        ${ch.hints.slice(0, hintsShown).map((h, i) => `<div class="bh-hint-box"><strong>Hint ${i + 1}:</strong> ${esc(h)}</div>`).join("")}
        ${showSol ? `
          <div style="margin-top:10px;">
            ${ch.fixedCode ? `<pre class="bh-code-block"><code>${esc(ch.fixedCode)}</code></pre>` : ""}
            <div class="bh-explain">${esc(ch.explanation)}</div>
          </div>
        ` : ""}
      </div>
    `;
  }

  function bindEvents(host) {
    const search = host.querySelector("#bhSearchInput");
    if (search) {
      search.addEventListener("input", e => {
        const pos = e.target.selectionStart;
        setSearch(e.target.value);
        const next = document.getElementById("bhSearchInput");
        if (next) {
          next.focus();
          try { next.setSelectionRange(pos, pos); } catch (_) {}
        }
      });
    }
    host.querySelectorAll("[data-bh-lang]").forEach(el => el.addEventListener("click", () => setLanguage(el.dataset.bhLang)));
    host.querySelectorAll("[data-bh-level]").forEach(el => el.addEventListener("click", () => setDifficulty(el.dataset.bhLevel)));
    host.querySelectorAll("[data-bh-ch]").forEach(el => el.addEventListener("click", () => selectChallenge(el.dataset.bhCh)));
    host.querySelectorAll("[data-bh-mode]").forEach(el => el.addEventListener("click", () => setMode(el.dataset.bhMode)));
    host.querySelectorAll("[data-bh-opt]").forEach(el => el.addEventListener("click", () => pickOption(el.dataset.bhId, Number(el.dataset.bhOpt))));
    host.querySelectorAll("[data-bh-hint]").forEach(el => el.addEventListener("click", () => revealNextHint(el.dataset.bhHint)));
    host.querySelectorAll("[data-bh-sol]").forEach(el => el.addEventListener("click", () => toggleSolution(el.dataset.bhSol)));
    host.querySelectorAll("[data-bh-run]").forEach(el => el.addEventListener("click", () => runFixTests(el.dataset.bhRun)));
    host.querySelectorAll("[data-bh-reset]").forEach(el => el.addEventListener("click", () => resetCode(el.dataset.bhReset)));
    const ed = host.querySelector("#bhFixEditor");
    if (ed) ed.addEventListener("input", e => updateCode(ed.dataset.bhEditor, e.target.value));
    const resetFilters = host.querySelector("#bhResetFiltersBtn");
    if (resetFilters) resetFilters.addEventListener("click", () => {
      state.selectedLanguage = "All";
      state.selectedDifficulty = "All";
      state.searchQuery = "";
      state.activeChallengeId = state.challenges[0] ? state.challenges[0].id : null;
      render();
    });
  }

  return {
    render,
    ensureLoaded,
    setLanguage,
    setDifficulty,
    setSearch,
    setMode,
    selectChallenge,
    pickOption,
    revealNextHint,
    toggleSolution,
    updateCode,
    resetCode,
    runFixTests,
    getChallenges: () => state.challenges.slice(),
    getState: () => ({ ...state }),
    __loadForTest(legacyBugs, upgradedBugs) {
      const seen = new Set();
      const merged = [];
      (upgradedBugs || []).forEach(x => {
        const n = normalizeUpgradedBug(x);
        const k = canonBugId(n.id);
        if (k && !seen.has(k)) { seen.add(k); merged.push(n); }
      });
      (legacyBugs || []).forEach((x, i) => {
        const n = normalizeLegacyBug(x, i);
        const k = canonBugId(n.id);
        if (k && !seen.has(k)) { seen.add(k); merged.push(n); }
      });
      state.challenges = merged;
      state.activeChallengeId = merged[0] ? merged[0].id : null;
      state.loaded = true;
    }
  };
})();

if (typeof window !== "undefined") {
  window.BugHunterModule = BugHunterModule;
}
if (typeof module !== "undefined" && module.exports) {
  module.exports = { BugHunterModule };
}
