// PBrain Coding Practice Hub (Home Page) – Phase 4
// Pulls exclusively from real existing challenge banks & Phase 2 unified XP calculator.
// Zero dummy problems, zero fabricated progress or statistics.
const CodingPracticeHubModule = (() => {
  const LANGUAGE_ROUTES = [
    { id: "lang_c", label: "C", short: "C", color: "#2563EB" },
    { id: "lang_cpp", label: "C++", short: "C++", color: "#7C3AED" },
    { id: "lang_python", label: "Python", short: "Py", color: "#059669" },
    { id: "lang_java", label: "Java", short: "Ja", color: "#D97706" },
    { id: "lang_html_css", label: "HTML & CSS", short: "Web", color: "#E11D48" },
    { id: "r_programming", label: "R", short: "R", color: "#0284C7" },
    { id: "sql_dbms", label: "SQL / DBMS", short: "SQL", color: "#0D9488" },
    { id: "dsa", label: "DSA", short: "DSA", color: "#4F46E5" },
    { id: "linux", label: "Linux", short: "CLI", color: "#0369A1" },
    { id: "cyber_security", label: "Cyber", short: "Sec", color: "#0F766E" },
    { id: "data_science", label: "Data Sci", short: "DS", color: "#047857" },
    { id: "machine_learning", label: "ML", short: "ML", color: "#BE123C" },
    { id: "ai", label: "AI", short: "AI", color: "#6D28D9" }
  ];

  const DIFFICULTY_FILTERS = ["All", "Beginner", "Intermediate", "Advanced", "Expert"];

  const state = {
    loaded: false,
    loading: false,
    codingProblems: [],
    bugChallenges: [],
    outputChallenges: [],
    searchQuery: "",
    selectedLanguage: "All",
    selectedDifficulty: "All"
  };

  function esc(str) {
    return String(str == null ? "" : str)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;");
  }

  function normalizeDifficulty(raw) {
    const s = String(raw || "").trim().toLowerCase();
    if (s === "easy" || s === "beginner") return "Beginner";
    if (s === "medium" || s === "intermediate" || s === "core") return "Intermediate";
    if (s === "hard" || s === "advanced") return "Advanced";
    if (s === "expert") return "Expert";
    return raw ? String(raw) : "Intermediate";
  }

  function formatPracticeTime(seconds) {
    const sec = Math.max(0, Number(seconds) || 0);
    if (sec === 0) return "0m";
    const mins = Math.floor(sec / 60);
    if (mins < 60) return `${mins}m`;
    const hrs = Math.floor(mins / 60);
    const rem = mins % 60;
    return rem === 0 ? `${hrs}h` : `${hrs}h ${rem}m`;
  }

  function getCatalog() {
    const coding = state.codingProblems.map(p => ({
      id: p.id,
      courseId: p.courseId || "all",
      title: p.title || "Coding Problem",
      subtitle: p.topic || p.lang || "Practice",
      category: "Coding Problem",
      categoryKey: "coding",
      lang: p.lang || "Multi-Lang",
      difficulty: normalizeDifficulty(p.difficulty)
    }));
    const bugs = state.bugChallenges.map(b => ({
      id: b.id,
      courseId: b.courseId || "all",
      title: b.title || "Bug Hunter Challenge",
      subtitle: b.topic || "Debugging",
      category: "Bug Hunter",
      categoryKey: "bug",
      lang: b.lang || b.language || "Python",
      difficulty: normalizeDifficulty(b.difficulty)
    }));
    const outs = state.outputChallenges.map(o => ({
      id: o.id,
      courseId: o.courseId || "all",
      title: o.title || "Output Master Challenge",
      subtitle: o.topic || "Output Trace",
      category: "Output Master",
      categoryKey: "output",
      lang: o.lang || o.language || "Python",
      difficulty: normalizeDifficulty(o.difficulty)
    }));
    return coding.concat(bugs, outs);
  }

  function getDailyChallenge(dateObj) {
    const pool = state.codingProblems;
    if (!pool.length) return null;
    const d = dateObj || new Date();
    const epochDay = Math.floor(Date.UTC(d.getUTCFullYear(), d.getUTCMonth(), d.getUTCDate()) / 86400000);
    const idx = ((epochDay % pool.length) + pool.length) % pool.length;
    const p = pool[idx];
    return {
      id: p.id,
      courseId: p.courseId || "all",
      title: p.title || "Daily Coding Problem",
      topic: p.topic || p.lang || "Core Practice",
      lang: p.lang || "Multi-Lang",
      difficulty: normalizeDifficulty(p.difficulty)
    };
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

  function getStreakDays() {
    if (typeof PBrainProfile !== "undefined" && PBrainProfile.computeStreakDays) {
      return PBrainProfile.computeStreakDays();
    }
    if (typeof appState !== "undefined" && appState.telemetry && Array.isArray(appState.telemetry.activeDatesIso)) {
      return appState.telemetry.activeDatesIso.length;
    }
    return 0;
  }

  function getAchievements(xp, streakDays) {
    const totalSolved = xp.practiceSolvedCount + xp.bugHunterSolvedCount + xp.outputMasterSolvedCount;
    return [
      { id: "first_solve", title: "First Solve", unlocked: totalSolved >= 1 },
      { id: "bug_squasher", title: "Bug Squasher", unlocked: xp.bugHunterSolvedCount >= 1 },
      { id: "output_trace", title: "Output Trace", unlocked: xp.outputMasterSolvedCount >= 1 },
      { id: "streak_3", title: "Streak x3", unlocked: streakDays >= 3 }
    ];
  }

  function getFilteredCatalog() {
    const q = state.searchQuery.trim().toLowerCase();
    return getCatalog().filter(item => {
      const langOk = state.selectedLanguage === "All" || item.lang === state.selectedLanguage;
      const diffOk = state.selectedDifficulty === "All" || item.difficulty === state.selectedDifficulty;
      const queryOk = !q ||
        item.title.toLowerCase().includes(q) ||
        item.subtitle.toLowerCase().includes(q) ||
        item.lang.toLowerCase().includes(q) ||
        item.category.toLowerCase().includes(q) ||
        item.difficulty.toLowerCase().includes(q);
      return langOk && diffOk && queryOk;
    });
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
        const loadOm = (typeof PBrainDataLoader !== "undefined" && PBrainDataLoader.loadOutputMaster)
          ? PBrainDataLoader.loadOutputMaster().catch(() => ({}))
          : fetch("./data/output_master.json").then(r => r.ok ? r.json() : {}).catch(() => ({}));
        const [cpRes, bhRes, omRes] = await Promise.all([loadCp, loadBh, loadOm]);
        const coding = [];
        if (cpRes && cpRes.courses && typeof cpRes.courses === "object") {
          Object.keys(cpRes.courses).forEach(courseId => {
            const entry = cpRes.courses[courseId];
            const routeMeta = LANGUAGE_ROUTES.find(r => r.id === courseId);
            const list = (entry && Array.isArray(entry.problems)) ? entry.problems : [];
            list.forEach(p => {
              coding.push(Object.assign({}, p, {
                courseId: p.courseId || courseId,
                lang: p.lang || (routeMeta ? routeMeta.label : courseId)
              }));
            });
          });
        } else if (Array.isArray(cpRes.problems)) {
          cpRes.problems.forEach(p => coding.push(p));
        }
        const legacyBugs = Array.isArray(cpRes.bugChallenges) ? cpRes.bugChallenges : [];
        const upgradedBugs = Array.isArray(bhRes.challenges) ? bhRes.challenges : [];
        const legacyOuts = Array.isArray(cpRes.outputChallenges) ? cpRes.outputChallenges : [];
        const upgradedOuts = Array.isArray(omRes.challenges) ? omRes.challenges : [];

        const seenBugs = new Set();
        const bugs = [];
        upgradedBugs.concat(legacyBugs).forEach(b => {
          const key = String((b && b.id) || "").toLowerCase();
          if (key && !seenBugs.has(key)) { seenBugs.add(key); bugs.push(b); }
        });

        const seenOuts = new Set();
        const outs = [];
        upgradedOuts.concat(legacyOuts).forEach(o => {
          const key = String((o && o.id) || "").toLowerCase();
          if (key && !seenOuts.has(key)) { seenOuts.add(key); outs.push(o); }
        });

        state.codingProblems = coding;
        state.bugChallenges = bugs;
        state.outputChallenges = outs;
        state.loaded = true;
      } finally {
        state.loading = false;
        loadPromise = null;
      }
    })();
    return loadPromise;
  }

  function openCatalogEntry(categoryKey, id, courseId) {
    if (categoryKey === "bug") {
      if (typeof BugHunterModule !== "undefined" && BugHunterModule.selectChallenge) {
        BugHunterModule.selectChallenge(id);
      }
      if (typeof navigateTo === "function") navigateTo("bug-hunter");
      return;
    }
    if (categoryKey === "output") {
      if (typeof OutputMasterModule !== "undefined" && OutputMasterModule.selectChallenge) {
        OutputMasterModule.selectChallenge(id);
      }
      if (typeof navigateTo === "function") navigateTo("output-master");
      return;
    }
    if (typeof window !== "undefined" && typeof window.openCoursePractice === "function") {
      window.openCoursePractice(courseId || "all", id, "coding_problems");
    } else if (typeof openPracticeMode === "function") {
      openPracticeMode("coding_problems");
    }
  }

  function openDailyChallenge() {
    const daily = getDailyChallenge();
    if (daily && typeof window !== "undefined" && typeof window.openCoursePractice === "function") {
      window.openCoursePractice(daily.courseId, daily.id, "coding_problems");
    } else if (typeof openPracticeMode === "function") {
      openPracticeMode("coding_problems");
    }
  }

  function openLanguageRoute(courseId) {
    if (typeof window !== "undefined" && typeof window.openCoursePractice === "function") {
      window.openCoursePractice(courseId, null, "coding_problems");
    } else if (typeof navigateTo === "function") {
      navigateTo("practice");
    }
  }

  function setSearch(q) {
    state.searchQuery = String(q || "");
    render();
  }

  function setDifficulty(level) {
    state.selectedDifficulty = level;
    render();
  }

  function setLanguage(lang) {
    state.selectedLanguage = lang;
    render();
  }

  function render() {
    if (typeof document === "undefined") return;
    const host = document.getElementById("homePracticeHubRoot");
    if (!host) return;
    if (!state.loaded && !state.loading) {
      host.innerHTML = `<div class="cph-card"><div class="section-sub">Loading Coding Practice Hub...</div></div>`;
      ensureLoaded().then(() => render());
      return;
    }

    const xp = getXpBreakdown();
    const streakDays = getStreakDays();
    const achievements = getAchievements(xp, streakDays);
    const unlockedCount = achievements.filter(a => a.unlocked).length;
    const catalog = getCatalog();
    const totalSolved = xp.practiceSolvedCount + xp.bugHunterSolvedCount + xp.outputMasterSolvedCount;
    const totalCatalog = catalog.length || 1;
    const progressPct = Math.min(100, Math.round((totalSolved / totalCatalog) * 100));
    const daily = getDailyChallenge();
    const telemetry = (typeof appState !== "undefined" && appState.telemetry) || {};
    const recent = Array.isArray(telemetry.recentActivities) ? telemetry.recentActivities.slice(0, 3) : [];
    const languages = ["All"].concat(Array.from(new Set(catalog.map(i => i.lang))).sort());
    const hasActiveFilter = state.searchQuery.trim() !== "" || state.selectedLanguage !== "All" || state.selectedDifficulty !== "All";
    const filtered = hasActiveFilter ? getFilteredCatalog() : [];

    host.innerHTML = `
      <div class="cph-shell" data-testid="coding_practice_hub_card">
        <div class="cph-header">
          <div class="icon-header-left">
            <div class="circle-icon-badge" style="background:#2563EB;">&lt;/&gt;</div>
            <div>
              <div class="section-title">Coding Practice Hub</div>
              <div class="section-sub">Problems, Bug Hunter &amp; Output Master</div>
            </div>
          </div>
          <button class="see-all-link" onclick="navigateTo('practice')" type="button">See All ›</button>
        </div>

        <div class="cph-stat-strip">
          <div class="cph-stat-pill violet">⚡ ${xp.totalXp} XP</div>
          <div class="cph-stat-pill amber">🔥 ${streakDays} Day${streakDays === 1 ? "" : "s"}</div>
          <div class="cph-stat-pill green">★ ${unlockedCount}/${achievements.length} Badges</div>
        </div>

        <button class="cph-quickstart-btn" data-testid="home_hub_quick_start_btn" onclick="openPracticeMode('coding_problems')" type="button">
          ▶ Quick Start Practice
        </button>

        ${daily ? `
          <button class="cph-daily-card" data-testid="home_daily_challenge_card" id="cphDailyBtn" type="button">
            <div class="cph-daily-copy">
              <div class="cph-daily-tags">
                <span class="cph-eyebrow">DAILY CHALLENGE</span>
                <span class="cph-diff-pill">${esc(daily.difficulty)}</span>
              </div>
              <div class="cph-daily-title">${esc(daily.title)}</div>
              <div class="cph-daily-sub">${esc(daily.topic)} • ${esc(daily.lang)} • +25 XP</div>
            </div>
            <span class="cph-arrow" style="color:var(--accent-blue-text);" aria-hidden="true">→</span>
          </button>
        ` : ""}

        <div class="cph-mode-grid">
          <button class="cph-mode-card blue" data-testid="card_coding_problems" onclick="openPracticeMode('coding_problems')" type="button">
            <div class="cph-mode-icon blue" aria-hidden="true">🧩</div>
            <div class="cph-mode-title">Coding Problems</div>
            <div class="cph-mode-sub">${state.codingProblems.length} problems • +25 XP</div>
          </button>
          <button class="cph-mode-card amber" data-testid="card_find_bug" onclick="navigateTo('bug-hunter')" type="button">
            <div class="cph-mode-icon amber" aria-hidden="true">🐞</div>
            <div class="cph-mode-title">Bug Hunter</div>
            <div class="cph-mode-sub">${state.bugChallenges.length} bugs • +20 XP</div>
          </button>
          <button class="cph-mode-card violet" data-testid="card_guess_output" onclick="navigateTo('output-master')" type="button">
            <div class="cph-mode-icon violet" aria-hidden="true">⚡</div>
            <div class="cph-mode-title">Output Master</div>
            <div class="cph-mode-sub">${state.outputChallenges.length} traces • +15 XP</div>
          </button>
        </div>

        <div class="cph-journey-card" data-testid="hub_coding_journey_card">
          <div class="cph-journey-top">
            <strong>My Coding Journey</strong>
            <span>${totalSolved} / ${catalog.length} solved • ${formatPracticeTime(telemetry.totalPracticeSeconds)}</span>
          </div>
          <div class="cph-progress-track"><div class="cph-progress-fill" style="width:${progressPct}%"></div></div>
          <div class="cph-journey-sub">
            ${totalSolved === 0
              ? "Fresh start — solve your first challenge to earn XP and unlock badges."
              : `Problems: ${xp.practiceSolvedCount} • Bugs Fixed: ${xp.bugHunterSolvedCount} • Outputs: ${xp.outputMasterSolvedCount} • Runs: ${telemetry.successfulPrograms || 0}`}
          </div>
          <div class="cph-badge-row">
            ${achievements.map(a => `<span class="cph-ach ${a.unlocked ? "unlocked" : ""}">${a.unlocked ? "✓ " : "🔒 "}${esc(a.title)}</span>`).join("")}
          </div>
        </div>

        <div class="cph-sub-block">
          <div class="cph-label">Practice by Language &amp; Track (13 Routes)</div>
          <div class="cph-lang-row">
            ${LANGUAGE_ROUTES.map(r => `
              <button class="cph-lang-card" style="border-color:${r.color}55;" data-testid="hub_lang_${esc(r.id)}" data-cph-route="${esc(r.id)}" type="button">
                <span class="cph-lang-code" style="color:${r.color};">${esc(r.short)}</span>
                <span class="cph-lang-name">${esc(r.label)}</span>
              </button>
            `).join("")}
          </div>
        </div>

        <div class="cph-sub-block">
          <input id="cphSearchInput" class="cph-search" type="search" placeholder="Search problems, bugs, or output traces…" value="${esc(state.searchQuery)}" />
          <div class="cph-chip-row">
            ${DIFFICULTY_FILTERS.map(d => `<button class="cph-chip ${state.selectedDifficulty === d ? "active" : ""}" data-cph-diff="${esc(d)}" type="button">${esc(d === "All" ? "All Levels" : d)}</button>`).join("")}
          </div>
          <div class="cph-chip-row">
            ${languages.map(l => `<button class="cph-chip lang ${state.selectedLanguage === l ? "active" : ""}" data-cph-lang="${esc(l)}" type="button">${esc(l)}</button>`).join("")}
          </div>
          ${hasActiveFilter ? (
            !filtered.length
              ? `<div class="cph-empty">No matching challenges found. Try resetting filters.</div>`
              : `<div class="cph-results">
                  <div class="cph-label">Matches (${filtered.length})</div>
                  ${filtered.slice(0, 4).map(item => `
                    <button class="cph-result-row" data-cph-cat="${esc(item.categoryKey)}" data-cph-id="${esc(item.id)}" data-cph-course="${esc(item.courseId)}" type="button">
                      <div>
                        <div class="cph-result-title">${esc(item.title)}</div>
                        <div class="cph-result-sub">${esc(item.category)} • ${esc(item.lang)} • ${esc(item.difficulty)}</div>
                      </div>
                      <span aria-hidden="true">→</span>
                    </button>
                  `).join("")}
                </div>`
          ) : ""}
        </div>

        <div class="cph-sub-block">
          <div class="cph-label">Recently Practiced</div>
          ${!recent.length
            ? `<div class="cph-empty">No practice activity yet — start a challenge above to track your history.</div>`
            : `<div class="cph-recent-list">
                ${recent.map(act => `
                  <div class="cph-recent-row">
                    <div>
                      <div class="cph-recent-title">${esc(act.title)}</div>
                      <div class="cph-recent-sub">${esc(act.languageLabel || act.languageId || "Code")}${act.detail ? ` • ${esc(act.detail)}` : ""}</div>
                    </div>
                    <span class="cph-recent-status">${esc(act.status || "Practiced")}</span>
                  </div>
                `).join("")}
              </div>`}
        </div>

        <button class="cph-dsa-banner" onclick="if (typeof openDsaCat === 'function') openDsaCat('All'); else navigateTo('dsa');" type="button">
          <span style="font-size:1.2rem;" aria-hidden="true">🌳</span>
          <span class="cph-dsa-copy">
            <span class="cph-dsa-title">DSA Coding Practice Labs (37 Exercises)</span>
            <span class="cph-dsa-sub">Arrays, Strings, Lists, Stacks, Trees, Sorting &amp; 5 Graph Labs</span>
          </span>
          <span class="cph-arrow" style="color:var(--blue, #2563EB);" aria-hidden="true">→</span>
        </button>
      </div>
    `;

    bindEvents(host);
  }

  function bindEvents(host) {
    const dailyBtn = host.querySelector("#cphDailyBtn");
    if (dailyBtn) dailyBtn.addEventListener("click", () => openDailyChallenge());
    host.querySelectorAll("[data-cph-route]").forEach(el => {
      el.addEventListener("click", () => openLanguageRoute(el.dataset.cphRoute));
    });
    const search = host.querySelector("#cphSearchInput");
    if (search) {
      search.addEventListener("input", e => {
        const pos = e.target.selectionStart;
        setSearch(e.target.value);
        const next = document.getElementById("cphSearchInput");
        if (next) {
          next.focus();
          try { next.setSelectionRange(pos, pos); } catch (_) {}
        }
      });
    }
    host.querySelectorAll("[data-cph-diff]").forEach(el => {
      el.addEventListener("click", () => setDifficulty(el.dataset.cphDiff));
    });
    host.querySelectorAll("[data-cph-lang]").forEach(el => {
      el.addEventListener("click", () => setLanguage(el.dataset.cphLang));
    });
    host.querySelectorAll("[data-cph-id]").forEach(el => {
      el.addEventListener("click", () => openCatalogEntry(el.dataset.cphCat, el.dataset.cphId, el.dataset.cphCourse));
    });
  }

  return {
    LANGUAGE_ROUTES,
    DIFFICULTY_FILTERS,
    render,
    ensureLoaded,
    setSearch,
    setDifficulty,
    setLanguage,
    getCatalog,
    getFilteredCatalog,
    getDailyChallenge,
    getAchievements,
    getXpBreakdown,
    openLanguageRoute,
    openCatalogEntry,
    __loadForTest(problems, bugs, outs) {
      state.codingProblems = Array.isArray(problems) ? problems : [];
      state.bugChallenges = Array.isArray(bugs) ? bugs : [];
      state.outputChallenges = Array.isArray(outs) ? outs : [];
      state.loaded = true;
    },
    __resetFiltersForTest() {
      state.searchQuery = "";
      state.selectedLanguage = "All";
      state.selectedDifficulty = "All";
    }
  };
})();

if (typeof window !== "undefined") {
  window.CodingPracticeHubModule = CodingPracticeHubModule;
}
if (typeof module !== "undefined" && module.exports) {
  module.exports = { CodingPracticeHubModule };
}
