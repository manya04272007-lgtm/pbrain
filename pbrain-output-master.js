// PBrain Output Master – Independent Output Prediction & Execution Module
// Preserves ALL 20 existing outputChallenges from data/course_practice.json and merges
// verified 4-level, 8-topic challenges from data/output_master.json.
const OutputMasterModule = (() => {
  const LEVELS = ["All", "Beginner", "Intermediate", "Advanced", "Expert"];
  const TOPICS = ["All", "Variables", "Operators", "Loops", "Conditions", "Arrays", "Strings", "Functions", "Recursion"];
  const COMPILER_LANGS = new Set(["c", "cpp", "java", "python", "javascript", "kotlin", "r", "bash", "go", "csharp", "ruby", "php"]);

  const LEGACY_META = {
    out_c_1: { difficulty: "Beginner", topic: "Operators" },
    out_c_2: { difficulty: "Intermediate", topic: "Variables" },
    out_cpp_1: { difficulty: "Advanced", topic: "Functions" },
    out_cpp_2: { difficulty: "Advanced", topic: "Arrays" },
    out_py_1: { difficulty: "Intermediate", topic: "Strings" },
    out_py_2: { difficulty: "Intermediate", topic: "Arrays" },
    out_java_1: { difficulty: "Intermediate", topic: "Strings" },
    out_java_2: { difficulty: "Advanced", topic: "Functions" },
    out_r_1: { difficulty: "Intermediate", topic: "Arrays" },
    out_r_2: { difficulty: "Beginner", topic: "Operators" },
    out_hc_1: { difficulty: "Intermediate", topic: "Conditions" },
    out_sql_1: { difficulty: "Intermediate", topic: "Functions" },
    out_sql_2: { difficulty: "Advanced", topic: "Conditions" },
    out_dsa_1: { difficulty: "Expert", topic: "Operators" },
    out_linux_1: { difficulty: "Advanced", topic: "Operators" },
    out_cyber_1: { difficulty: "Beginner", topic: "Strings" },
    out_ds_1: { difficulty: "Beginner", topic: "Arrays" },
    out_ml_1: { difficulty: "Intermediate", topic: "Functions" },
    out_ai_1: { difficulty: "Expert", topic: "Functions" },
    out_cp_1: { difficulty: "Advanced", topic: "Arrays" }
  };

  const state = {
    loaded: false,
    loading: false,
    challenges: [],
    selectedLanguage: "All",
    selectedDifficulty: "All",
    selectedTopic: "All",
    searchQuery: "",
    activeChallengeId: null,
    draftSelections: {},
    submittedPredictions: {},
    runResults: {},
    isRunningCode: false,
    currentStreak: 0,
    bestStreak: 0,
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

  function inferTopic(item) {
    if (item && item.topic && TOPICS.includes(item.topic)) return item.topic;
    if (item && LEGACY_META[item.id]) return LEGACY_META[item.id].topic;
    const hay = `${(item && item.title) || ""} ${(item && item.code) || ""}`.toLowerCase();
    if (hay.includes("recurs") || hay.includes("fib(")) return "Recursion";
    if (hay.includes("for ") || hay.includes("while ")) return "Loops";
    if (hay.includes("if ") || hay.includes("case when") || hay.includes("ternary")) return "Conditions";
    if (hay.includes("string") || hay.includes("slice") || hay.includes("substring")) return "Strings";
    if (hay.includes("array") || hay.includes("vector") || hay.includes("list")) return "Arrays";
    if (hay.includes("def ") || hay.includes("lambda") || hay.includes("function")) return "Functions";
    if (hay.includes("++") || hay.includes("xor") || hay.includes("<<")) return "Operators";
    return "Variables";
  }

  function inferDifficulty(item, idx) {
    if (item && item.difficulty && LEVELS.includes(item.difficulty)) return item.difficulty;
    if (item && LEGACY_META[item.id]) return LEGACY_META[item.id].difficulty;
    return ["Beginner", "Intermediate", "Advanced", "Expert"][idx % 4];
  }

  function normalizeChallenge(item, idx, isLegacy) {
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
      topic: inferTopic(item),
      title: item.title || "Output Prediction",
      code: item.code || "",
      options,
      correct: correctIdx,
      expectedOutput: item.expectedOutput !== undefined ? String(item.expectedOutput) : String(options[correctIdx] || ""),
      explanation: item.explanation || "",
      isLegacyPreserved: Boolean(isLegacy)
    };
  }

  function canonOutputId(id) {
    if (typeof PBrainProfile !== "undefined" && PBrainProfile.xpCalculator && PBrainProfile.xpCalculator.canonicalOutputId) {
      return PBrainProfile.xpCalculator.canonicalOutputId(id);
    }
    const n = String(id || "").trim().toLowerCase();
    return n.startsWith("prac_mcq_outputchallenges_") ? n.slice("prac_mcq_outputchallenges_".length) : n;
  }

  function getSolvedOutputSet() {
    const out = new Set();
    if (typeof appState !== "undefined" && appState.telemetry) {
      (Array.isArray(appState.telemetry.outputMasterSolvedIds) ? appState.telemetry.outputMasterSolvedIds : []).forEach(id => {
        const c = canonOutputId(id);
        if (c) out.add(c);
      });
      (Array.isArray(appState.telemetry.solvedPracticeIds) ? appState.telemetry.solvedPracticeIds : []).forEach(id => {
        const norm = String(id || "").trim().toLowerCase();
        const isOut = norm.startsWith("prac_mcq_outputchallenges_") || norm.startsWith("out_") || norm.startsWith("om_") || (norm.startsWith("out") && norm.length > 3 && /^\d+$/.test(norm.slice(3)));
        if (isOut) {
          const c = canonOutputId(norm);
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
    return {
      practiceSolvedCount: 0,
      bugHunterSolvedCount: 0,
      outputMasterSolvedCount: 0,
      cappedSuccessfulRuns: 0,
      practiceXp: 0,
      bugHunterXp: 0,
      outputMasterXp: 0,
      runXp: 0,
      totalXp: 0
    };
  }

  function mergeChallenges(legacyOuts, upgradedOuts) {
    const seen = new Set();
    const merged = [];
    (Array.isArray(upgradedOuts) ? upgradedOuts : []).forEach((item, idx) => {
      const norm = normalizeChallenge(item, idx, false);
      const key = canonOutputId(norm.id);
      if (key && !seen.has(key)) {
        seen.add(key);
        merged.push(norm);
      }
    });
    (Array.isArray(legacyOuts) ? legacyOuts : []).forEach((item, idx) => {
      const norm = normalizeChallenge(item, idx, true);
      const key = canonOutputId(norm.id);
      if (key && !seen.has(key)) {
        seen.add(key);
        merged.push(norm);
      }
    });
    return merged;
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
        const loadOm = (typeof PBrainDataLoader !== "undefined" && PBrainDataLoader.loadOutputMaster)
          ? PBrainDataLoader.loadOutputMaster().catch(() => ({}))
          : fetch("./data/output_master.json").then(r => r.ok ? r.json() : {}).catch(() => ({}));
        const [cpRes, omRes] = await Promise.all([loadCp, loadOm]);
        const merged = mergeChallenges(cpRes.outputChallenges, omRes.challenges);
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
      const topicOk = state.selectedTopic === "All" || c.topic === state.selectedTopic;
      const searchOk = !q ||
        c.title.toLowerCase().includes(q) ||
        c.topic.toLowerCase().includes(q) ||
        c.lang.toLowerCase().includes(q) ||
        c.difficulty.toLowerCase().includes(q) ||
        c.code.toLowerCase().includes(q);
      return langOk && diffOk && topicOk && searchOk;
    });
  }

  function getActiveChallenge(filtered) {
    const list = filtered || getFilteredChallenges();
    return list.find(c => c.id === state.activeChallengeId) || list[0] || null;
  }

  function syncActiveAfterFilter() {
    const filtered = getFilteredChallenges();
    if (!filtered.some(c => c.id === state.activeChallengeId)) {
      state.activeChallengeId = filtered[0] ? filtered[0].id : null;
    }
    state.statusMessage = "";
  }

  function setLanguage(lang) {
    state.selectedLanguage = lang;
    syncActiveAfterFilter();
    render();
  }

  function setDifficulty(level) {
    state.selectedDifficulty = level;
    syncActiveAfterFilter();
    render();
  }

  function setTopic(topic) {
    state.selectedTopic = topic;
    syncActiveAfterFilter();
    render();
  }

  function setSearch(q) {
    state.searchQuery = String(q || "");
    syncActiveAfterFilter();
    render();
  }

  function resetFilters() {
    state.selectedLanguage = "All";
    state.selectedDifficulty = "All";
    state.selectedTopic = "All";
    state.searchQuery = "";
    state.activeChallengeId = state.challenges[0] ? state.challenges[0].id : null;
    state.statusMessage = "";
    render();
  }

  function selectChallenge(id) {
    state.activeChallengeId = id;
    state.statusMessage = "";
    render();
  }

  function selectDraftOption(id, idx) {
    if (state.submittedPredictions[id] !== undefined) return;
    state.draftSelections[id] = Number(idx);
    state.statusMessage = "";
    render();
  }

  function submitPrediction(id) {
    const ch = state.challenges.find(x => x.id === id);
    if (!ch || state.submittedPredictions[id] !== undefined) return;
    const draft = state.draftSelections[id];
    if (draft === undefined) {
      state.statusMessage = "Pick an output prediction before submitting.";
      state.statusTone = "err";
      render();
      return;
    }

    state.submittedPredictions[id] = draft;
    const isCorrect = draft === ch.correct;
    const already = getSolvedOutputSet().has(canonOutputId(ch.id));
    state.currentStreak = isCorrect ? state.currentStreak + 1 : 0;
    state.bestStreak = Math.max(state.bestStreak, state.currentStreak);

    if (isCorrect) {
      if (typeof PBrainProfile !== "undefined" && PBrainProfile.recordOutputMasterSolved) {
        PBrainProfile.recordOutputMasterSolved(ch.id, ch.title, ch.langId);
      }
      if (typeof renderHomeStats === "function") renderHomeStats();
      if (typeof PBrainProgress !== "undefined" && PBrainProgress.render) PBrainProgress.render();
      state.statusMessage = already
        ? "Correct prediction! Already credited previously. Run Code unlocked."
        : "Exact prediction! +15 XP awarded. Run Code is now unlocked.";
      state.statusTone = "ok";
    } else {
      state.statusMessage = "Not quite right. Review the explanation and click Run Code to verify.";
      state.statusTone = "err";
    }
    render();
  }

  async function runCode(id) {
    const ch = state.challenges.find(x => x.id === id);
    if (!ch || state.isRunningCode) return;

    if (state.submittedPredictions[id] === undefined) {
      state.statusMessage = "Submit your prediction first to unlock Run Code.";
      state.statusTone = "info";
      render();
      return;
    }

    const canCompile = COMPILER_LANGS.has(ch.langId) && typeof PBrainCompiler !== "undefined" && PBrainCompiler.execute;
    if (!canCompile) {
      state.runResults[id] = {
        output: ch.expectedOutput,
        expected: ch.expectedOutput,
        matchedExpected: true,
        isLiveExecution: false,
        errorMessage: ""
      };
      state.statusMessage = `Verified ${ch.lang} trace displayed below.`;
      state.statusTone = "info";
      render();
      return;
    }

    state.isRunningCode = true;
    state.statusMessage = "Running snippet via PBrain Compiler...";
    state.statusTone = "info";
    render();

    try {
      const res = await PBrainCompiler.execute(ch.langId, ch.code, "");
      const actual = String((res && res.output) || "").replace(/\r\n/g, "\n").trim();
      const expected = String(ch.expectedOutput || "").replace(/\r\n/g, "\n").trim();
      const errMsg = String((res && (res.compileError || res.runtimeError)) || "").trim();
      state.runResults[id] = {
        output: actual || (errMsg ? "Error" : "(empty)"),
        expected,
        matchedExpected: Boolean(res && res.success && actual === expected),
        isLiveExecution: true,
        errorMessage: errMsg
      };
      state.statusMessage = res && res.success ? "Live execution complete!" : "Execution returned an error.";
      state.statusTone = res && res.success ? "ok" : "err";
    } catch (err) {
      state.runResults[id] = {
        output: "Error",
        expected: String(ch.expectedOutput || "").trim(),
        matchedExpected: false,
        isLiveExecution: true,
        errorMessage: (err && err.message) || String(err)
      };
      state.statusMessage = `Compiler error: ${(err && err.message) || String(err)}`;
      state.statusTone = "err";
    } finally {
      state.isRunningCode = false;
      render();
    }
  }

  function render() {
    if (typeof document === "undefined") return;
    const host = document.getElementById("outputMasterRoot");
    if (!host) return;
    if (!state.loaded && !state.loading) {
      host.innerHTML = `<div class="om-card"><div class="section-sub">Loading Output Master challenges...</div></div>`;
      ensureLoaded().then(() => render());
      return;
    }

    const solvedSet = getSolvedOutputSet();
    const xp = getXpBreakdown();
    const total = state.challenges.length || 1;
    const pct = Math.min(100, Math.round((solvedSet.size / total) * 100));
    const languages = ["All", ...Array.from(new Set(state.challenges.map(c => c.lang))).sort()];
    const filtered = getFilteredChallenges();
    const active = getActiveChallenge(filtered);
    const statusToneClass = state.statusTone === "ok" ? "om-banner-ok" : state.statusTone === "err" ? "om-banner-err" : "om-banner-info";

    const badges = [
      { title: "First Trace", unlocked: solvedSet.size >= 1, req: "1+" },
      { title: "Streak x3", unlocked: state.bestStreak >= 3, req: "3 streak" },
      { title: "Output Pro", unlocked: solvedSet.size >= 5, req: "5+" },
      { title: "Mastermind", unlocked: solvedSet.size >= 10, req: "10+" }
    ];

    host.innerHTML = `
      <div class="om-hero-card">
        <div class="om-hero-top">
          <div>
            <div class="om-eyebrow">⚡ PREDICT FIRST, THEN RUN</div>
            <h2 class="om-title">Output Master</h2>
            <p class="om-sub">${solvedSet.size}/${state.challenges.length} mastered • Streak ${state.currentStreak} (Best ${state.bestStreak}) • ${xp.outputMasterXp} Output XP</p>
          </div>
          <div class="om-xp-pill">${xp.totalXp} XP</div>
        </div>
        <div class="om-progress-track" aria-label="Output Master progress">
          <div class="om-progress-fill" style="width:${pct}%"></div>
        </div>
        <div class="om-badge-row" aria-label="Achievements">
          ${badges.map(b => `<span class="om-ach-pill ${b.unlocked ? "unlocked" : ""}">${b.unlocked ? "✓ " : "🔒 "}${esc(b.title)}${b.unlocked ? "" : ` (${esc(b.req)})`}</span>`).join("")}
        </div>
        <div class="om-search-row">
          <input id="omSearchInput" class="om-search-input" type="search" placeholder="Search output challenges by title, topic, or code..." value="${esc(state.searchQuery)}" />
        </div>
        <div class="om-chip-row" aria-label="Language filters">
          ${languages.map(lang => `<button type="button" class="om-chip ${state.selectedLanguage === lang ? "active" : ""}" data-om-lang="${esc(lang)}">${esc(lang)}</button>`).join("")}
        </div>
        <div class="om-chip-row" aria-label="Difficulty filters">
          ${LEVELS.map(lv => `<button type="button" class="om-chip level ${state.selectedDifficulty === lv ? "active" : ""}" data-om-level="${esc(lv)}">${esc(lv === "All" ? "All Levels" : lv)}</button>`).join("")}
        </div>
        <div class="om-chip-row" aria-label="Topic filters">
          ${TOPICS.map(tp => `<button type="button" class="om-chip topic ${state.selectedTopic === tp ? "active" : ""}" data-om-topic="${esc(tp)}">${esc(tp === "All" ? "All Topics" : tp)}</button>`).join("")}
        </div>
      </div>

      ${!filtered.length ? `
        <div class="om-card" style="text-align:center;">
          <div style="font-weight:800;margin-bottom:6px;">No matching output challenges</div>
          <div class="section-sub" style="margin-bottom:12px;">Reset filters to browse all 8 topics and 4 difficulty levels.</div>
          <button type="button" class="btn btn-outline" id="omResetFiltersBtn">Reset Filters</button>
        </div>
      ` : `
        <div class="om-chip-row" aria-label="Challenges">
          ${filtered.map(ch => {
            const done = solvedSet.has(canonOutputId(ch.id));
            return `<button type="button" class="om-chip ${active && ch.id === active.id ? "active" : ""} ${done ? "done" : ""}" data-om-ch="${esc(ch.id)}">${done ? "✓ " : ""}${esc(ch.title)} · ${esc(ch.lang)}</button>`;
          }).join("")}
        </div>

        ${active ? renderChallengeCard(active, solvedSet, statusToneClass) : ""}
      `}
    `;

    bindEvents(host);
  }

  function renderChallengeCard(ch, solvedSet, statusToneClass) {
    const done = solvedSet.has(canonOutputId(ch.id));
    const draft = state.draftSelections[ch.id];
    const submitted = state.submittedPredictions[ch.id];
    const isSubmitted = submitted !== undefined;
    const runRes = state.runResults[ch.id] || null;
    const canCompile = COMPILER_LANGS.has(ch.langId);

    return `
      <div class="om-card ${done ? "solved" : ""}">
        <div class="om-meta-row">
          <span class="om-badge lang">${esc(ch.lang)}</span>
          <span class="om-badge level">${esc(ch.difficulty)}</span>
          <span class="om-badge topic">${esc(ch.topic)}</span>
          ${done ? `<span class="om-badge ok">Mastered +15 XP</span>` : ""}
        </div>
        <h3 class="om-card-title">${esc(ch.title)}</h3>
        <div class="om-section-label">Read the snippet carefully before predicting:</div>
        <pre class="om-code-block"><code>${esc(ch.code)}</code></pre>
      </div>

      ${state.statusMessage ? `<div class="om-banner ${statusToneClass}" data-testid="output_master_status_banner">${esc(state.statusMessage)}</div>` : ""}

      <div class="om-card">
        <div class="om-section-label">${isSubmitted ? "Prediction submitted — Run Code is now unlocked:" : "Select your output prediction and submit to unlock Run Code:"}</div>
        <div class="om-options">
          ${ch.options.map((opt, idx) => {
            const isDraft = !isSubmitted && draft === idx;
            const isSubmittedPick = submitted === idx;
            const isCorrect = idx === ch.correct;
            let cls = "";
            if (isSubmitted) {
              cls = isCorrect ? "correct" : (isSubmittedPick ? "wrong" : "dim");
            } else if (isDraft) {
              cls = "selected";
            }
            return `<button type="button" class="om-option ${cls}" data-om-opt="${idx}" data-om-id="${esc(ch.id)}" ${isSubmitted ? "disabled" : ""}><code>${esc(opt)}</code></button>`;
          }).join("")}
        </div>
        <div class="om-action-row">
          <button type="button" class="om-submit-btn" id="omSubmitBtn" data-om-submit="${esc(ch.id)}" ${isSubmitted ? "disabled" : ""}>
            ${isSubmitted ? "✓ Submitted" : "Submit Prediction"}
          </button>
          <button type="button" class="om-run-btn" id="omRunBtn" data-om-run="${esc(ch.id)}" ${(!isSubmitted || state.isRunningCode) ? "disabled" : ""}>
            ${!isSubmitted ? "🔒 Run Code" : (state.isRunningCode ? "Running..." : (canCompile ? "▶ Run Code" : "Show Trace"))}
          </button>
        </div>
        ${isSubmitted ? `<div class="om-explain"><strong>Explanation:</strong> ${esc(ch.explanation)}</div>` : ""}
      </div>

      ${runRes ? `
        <div class="om-card ${runRes.matchedExpected ? "solved" : ""}">
          <div class="om-section-label">${runRes.isLiveExecution ? "Live Compiler Output" : `Verified ${esc(ch.lang)} Trace`}</div>
          <pre class="om-code-block"><code>${esc(runRes.output)}</code></pre>
          <div class="om-run-meta">Expected: <code>${esc(runRes.expected)}</code> • ${runRes.matchedExpected ? "✓ Matched" : "⚠ Differs"}</div>
          ${runRes.errorMessage ? `<div class="om-test-err">${esc(runRes.errorMessage.slice(0, 260))}</div>` : ""}
        </div>
      ` : ""}
    `;
  }

  function bindEvents(host) {
    const search = host.querySelector("#omSearchInput");
    if (search) {
      search.addEventListener("input", e => {
        const pos = e.target.selectionStart;
        setSearch(e.target.value);
        const next = document.getElementById("omSearchInput");
        if (next) {
          next.focus();
          try { next.setSelectionRange(pos, pos); } catch (_) {}
        }
      });
    }
    host.querySelectorAll("[data-om-lang]").forEach(el => el.addEventListener("click", () => setLanguage(el.dataset.omLang)));
    host.querySelectorAll("[data-om-level]").forEach(el => el.addEventListener("click", () => setDifficulty(el.dataset.omLevel)));
    host.querySelectorAll("[data-om-topic]").forEach(el => el.addEventListener("click", () => setTopic(el.dataset.omTopic)));
    host.querySelectorAll("[data-om-ch]").forEach(el => el.addEventListener("click", () => selectChallenge(el.dataset.omCh)));
    host.querySelectorAll("[data-om-opt]").forEach(el => el.addEventListener("click", () => selectDraftOption(el.dataset.omId, Number(el.dataset.omOpt))));
    host.querySelectorAll("[data-om-submit]").forEach(el => el.addEventListener("click", () => submitPrediction(el.dataset.omSubmit)));
    host.querySelectorAll("[data-om-run]").forEach(el => el.addEventListener("click", () => runCode(el.dataset.omRun)));
    const resetBtn = host.querySelector("#omResetFiltersBtn");
    if (resetBtn) resetBtn.addEventListener("click", () => resetFilters());
  }

  return {
    LEVELS,
    TOPICS,
    render,
    ensureLoaded,
    setLanguage,
    setDifficulty,
    setTopic,
    setSearch,
    resetFilters,
    selectChallenge,
    selectDraftOption,
    submitPrediction,
    runCode,
    getFilteredChallenges,
    getChallenges: () => state.challenges.slice(),
    getState: () => ({ ...state }),
    __loadForTest(legacyOuts, upgradedOuts) {
      const merged = mergeChallenges(legacyOuts, upgradedOuts);
      state.challenges = merged;
      state.activeChallengeId = merged[0] ? merged[0].id : null;
      state.loaded = true;
    },
    __resetStateForTest() {
      state.selectedLanguage = "All";
      state.selectedDifficulty = "All";
      state.selectedTopic = "All";
      state.searchQuery = "";
      state.draftSelections = {};
      state.submittedPredictions = {};
      state.runResults = {};
      state.isRunningCode = false;
      state.currentStreak = 0;
      state.bestStreak = 0;
      state.statusMessage = "";
      state.statusTone = "info";
      state.activeChallengeId = state.challenges[0] ? state.challenges[0].id : null;
    }
  };
})();

if (typeof window !== "undefined") {
  window.OutputMasterModule = OutputMasterModule;
}
if (typeof module !== "undefined" && module.exports) {
  module.exports = { OutputMasterModule };
}
