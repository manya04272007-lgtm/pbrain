// PBrain Complete Web Companion — State, Adaptive Navigation, DSA 37 Runner,
// Real Code Runner (13 Languages), 5 Java Graph Labs, 1,670-Item Search & SHA-256 Backup

const STORAGE_KEY = "pbrain_web_state_v2";
const defaultAppState = {
  currentPage: "home",
  historyStack: [],
  darkMode: false,
  defaultLang: "java",
  isLoggedIn: true,
  studentName: "PBrain Student",
  studentEmail: "student@pbrain.dev",
  studentTrack: "Computer Science & Full-Stack Learner",
  completedTrackIds: [],
  completedMilestones: [],
  solvedDsaNumbers: [],
  ranAlgoIds: [],
  completedMissions: [],
  quizScore: 0,
  quizHistory: [],
  aiChats: [],
  activities: []
};

let appState = loadAppState();

function loadAppState() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) return { ...defaultAppState, ...JSON.parse(raw), historyStack: [] };
  } catch (_) {}
  return { ...defaultAppState };
}

function saveAppState() {
  try { localStorage.setItem(STORAGE_KEY, JSON.stringify({ ...appState, historyStack: [] })); } catch (_) {}
}

function recordActivity(text) {
  appState.activities = [{ text, time: new Date().toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" }) }, ...appState.activities].slice(0, 20);
  saveAppState();
  renderProgressAndProfile();
  renderHomeStats();
}

function escapeHtml(str) {
  return String(str == null ? "" : str)
    .replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;").replace(/"/g, "&quot;");
}

// ============================================================================
// Adaptive Navigation Across All 16 PBrain Screens
// ============================================================================
const PAGE_META = {
  "home": { title: "PBrain", sub: "Learn • Code • Practice • Grow", tab: "home" },
  "learn": { title: "Learn & Curriculum", sub: "13 Full Tracks • Verbatim Lessons, Programs & Quizzes", tab: "learn" },
  "practice": { title: "Practice Zone", sub: "Coding Challenges • Find the Bug • Guess the Output", tab: "practice" },
  "dsa": { title: "DSA Hub", sub: "15 Visualizers • 37 Practice Problems • 13 Notes & Blind-75", tab: "practice" },
  "compiler": { title: "Code Runner", sub: "13 Languages (Live Sandbox + Judge0 / Wandbox)", tab: "practice" },
  "java-algorithms": { title: "Java Algorithms Visual Lab", sub: "Bellman-Ford, Topological, Kruskal, Prim & Dijkstra", tab: "practice" },
  "ai-studio": { title: "Pbrain AI Studio", sub: "Live Gemini Models • Code Mentor & Search Grounding", tab: "practice" },
  "quiz-zone": { title: "PBrain Quiz Zone", sub: "16 Subjects (480 Qs) + 10 Tech MCQ Banks (53 Qs)", tab: "practice" },
  "three-d-lab": { title: "3D Learning Lab", sub: "6 Interactive WebGL Three.js Scenes (EN / ಕನ್ನಡ)", tab: "learn" },
  "cyber-security": { title: "Complete Cyber Security", sub: "16 Topics • 20 Python Labs • SHA-256 & Zero Trust", tab: "learn" },
  "linux-terminal": { title: "Linux CLI Simulator", sub: "Sandbox Bash Shell, 10 Missions & 60 Command Guides", tab: "practice" },
  "interview-prep": { title: "Campus Interview Prep", sub: "Technical FAQs, HR, Aptitude & Coding Challenges", tab: "learn" },
  "mind-fresh": { title: "Mind Fresh Zone", sub: "15 Categories (1,530+ Qs), Memory Grid & Dev Memes", tab: "practice" },
  "roadmap": { title: "Career Learning Roadmaps", sub: "Full Stack, AI Engineer, Systems & Data Science", tab: "learn" },
  "progress": { title: "Learning Progress", sub: "Live Mastery Breakdown & XP", tab: "progress" },
  "profile": { title: "Developer Profile", sub: "Achievements, Appearance & SHA-256 Backup", tab: "profile" }
};

function navigateTo(pageId, pushHistory = true) {
  if (!PAGE_META[pageId]) pageId = "home";
  if (pushHistory && appState.currentPage !== pageId) appState.historyStack.push(appState.currentPage);
  appState.currentPage = pageId;
  saveAppState();
  try {
    if (location.hash !== `#${pageId}`) {
      if (pushHistory) history.pushState({ pageId }, "", `#${pageId}`);
      else history.replaceState({ pageId }, "", `#${pageId}`);
    }
  } catch (_) {}

  document.querySelectorAll(".page").forEach(el => el.classList.remove("active"));
  const target = document.getElementById(`page-${pageId}`);
  if (target) target.classList.add("active");

  const meta = PAGE_META[pageId];
  document.getElementById("topBarTitle").textContent = meta.title;
  document.getElementById("topBarSubtitle").textContent = meta.sub;
  document.getElementById("appTopBar").classList.toggle("visible-bar", pageId !== "home");

  document.querySelectorAll(".nav-btn, .rail-btn").forEach(btn => {
    btn.classList.toggle("active", btn.dataset.tab === meta.tab);
  });
  document.getElementById("mainViewport").scrollTop = 0;

  if (pageId === "home") renderHomePage();
  if (pageId === "learn") renderLearnPage();
  if (pageId === "practice") renderPracticePage();
  if (pageId === "dsa") PBrainDsaViz.initHub();
  if (pageId === "progress" || pageId === "profile") renderProgressAndProfile();
  if (pageId === "ai-studio") AiStudioModule.render();
  if (pageId === "quiz-zone") QuizZoneModule.render();
  if (pageId === "three-d-lab") PBrain3D.init();
  if (pageId === "cyber-security") CyberModule.render();
  if (pageId === "linux-terminal") PBrainLinux.render();
  if (pageId === "interview-prep") InterviewModule.render();
  if (pageId === "mind-fresh") PBrainMindFresh.render();
  if (pageId === "roadmap") CareerRoadmapModule.render();
}

// Direct Launcher Helpers
function filterLearnAndOpen(category) { activeLearnFilter = category || "All"; activeLearnTier = "All"; navigateTo("learn"); }
function openTrackInLearn(trackId, lessonId, initialFilter) { activeTrackId = trackId; navigateTo("learn"); return PBrainCourseHub.open(trackId, lessonId, initialFilter); }
function openLessonReader(trackId) { activeTrackId = trackId; PBrainCourseHub.open(trackId); }
function openDsaCat(cat) {
  activeDsaCat = cat || "All";
  navigateTo("dsa");
  PBrainDsaViz.initHub().then(() => PBrainDsaViz.setTab("practice"));
}
function openDsaProblem(num) {
  selectedDsaNum = num;
  navigateTo("dsa");
  PBrainDsaViz.initHub().then(() => PBrainDsaViz.setTab("practice"));
}
function openRoadmapPath(pathId) { navigateTo("roadmap"); CareerRoadmapModule.selectPath(pathId || "full_stack"); }
function openInterviewTab(tabId) { navigateTo("interview-prep"); InterviewModule.setTab(tabId || "technical"); }
function openPracticeMode(modeId) { activePracticeMode = modeId || "coding_problems"; navigateTo("practice"); }
function openQuizSubject(subjId, diff) {
  navigateTo("quiz-zone");
  QuizZoneModule.openSubject(subjId || "all", diff);
}
function openMindFreshTab(tabId) {
  navigateTo("mind-fresh");
  if (tabId === "puzzles") PBrainMindFresh.startCategory("LOGIC_PUZZLES");
  else if (tabId === "riddles") PBrainMindFresh.startCategory("RIDDLES");
  else PBrainMindFresh.setTab(tabId || "memory");
}

// ============================================================================
// Home Screen, Stats & 1,670-Item Global Search
// ============================================================================
let activeLearnFilter = "All", activeLearnTier = "All", activeTrackId = null;
let cachedSearchIndex = null;

function computeMasterySummary() {
  const cDone = appState.completedTrackIds.length;
  const mDone = (appState.completedMilestones || []).length;
  const dDone = appState.solvedDsaNumbers.length;
  const gDone = appState.ranAlgoIds.length;
  const lDone = appState.completedMissions.length;
  const totalUnits = TRACKS.length + 10 + 5 + PBrainLinux.MISSIONS.length;
  const earnedUnits = cDone + Math.min(10, dDone) + gDone + lDone + Math.min(6, mDone);
  const pct = Math.min(100, Math.round((earnedUnits / totalUnits) * 100));
  const tier = pct >= 85 ? "Master" : pct >= 60 ? "Proficient" : pct >= 35 ? "Builder" : pct >= 12 ? "Apprentice" : "Explorer";
  return { cDone, mDone, dDone, gDone, lDone, pct, tier };
}

function renderHomeStats() {
  const m = computeMasterySummary();
  const tierBadge = document.getElementById("homeMasteryTierBadge");
  const pctText = document.getElementById("homeMasteryPctText");
  const bar = document.getElementById("homeMasteryBar");
  const les = document.getElementById("homeMasteryLessonsText");
  const quiz = document.getElementById("homeMasteryQuizText");
  if (tierBadge) tierBadge.textContent = m.tier;
  if (pctText) pctText.textContent = `${m.pct}%`;
  if (bar) bar.style.width = `${m.pct}%`;
  if (les) les.textContent = `${m.cDone} Courses Completed`;
  const avgQuiz = appState.quizHistory.length
    ? Math.round(appState.quizHistory.reduce((s, x) => s + x.pct, 0) / appState.quizHistory.length) : 0;
  if (quiz) quiz.textContent = `★ ${avgQuiz}% Quiz Avg`;

  const sumEl = document.getElementById("homeProgressSummary");
  if (sumEl) sumEl.textContent = `Mastery: ${m.pct}% (${m.tier})`;
  const sl = document.getElementById("homeStatLessons");
  const sq = document.getElementById("homeStatQuiz");
  const ss = document.getElementById("homeStatSolved");
  if (sl) sl.textContent = String(m.cDone);
  if (sq) sq.textContent = `${appState.quizScore} XP`;
  if (ss) ss.textContent = String(m.dDone);
}

function renderHomePage() {
  const langs = [
    { id: "lang_c", label: "C", badge: "C", color: "#2563EB" },
    { id: "lang_cpp", label: "C++", badge: "C++", color: "#7C3AED" },
    { id: "lang_java", label: "Java", badge: "☕", color: "#D97706" },
    { id: "lang_python", label: "Python", badge: "Py", color: "#059669" },
    { id: "lang_html_css", label: "HTML", badge: "H5", color: "#E11D48" },
    { id: "lang_html_css_css", label: "CSS", badge: "C3", color: "#0284C7", target: "lang_html_css", filter: "CSS" },
    { id: "r_programming", label: "R", badge: "R", color: "#0369A1" },
    { id: "cyber_security", label: "Cyber", badge: "🛡️", color: "#0F766E" }
  ];
  document.getElementById("homeLangStrip").innerHTML = langs.map(l => {
    const clickAction = l.id === "cyber_security"
      ? "navigateTo('cyber-security')"
      : l.filter
        ? `openTrackInLearn('${l.target || l.id}', null, '${l.filter}')`
        : `openTrackInLearn('${l.target || l.id}')`;
    return `<button class="lang-pill-card" onclick="${clickAction}" type="button">
      <div class="lang-emblem" style="background:${l.color};">${l.badge}</div>
      <span>${escapeHtml(l.label)}</span>
    </button>`;
  }).join("");
  renderHomeStats();
}

function routeSearchHitByIdx(idx) {
  const item = (window._pbrainSearchHits || [])[idx];
  if (!item) return;
  routeSearchHit(item.kind, item.course, item.id, item.title);
}

function routeSearchHit(kind, course, id, title) {
  if (course === "cyber" || String(kind || "").includes("Cyber")) { navigateTo("cyber-security"); return; }
  if (course === "roadmap" || kind === "Roadmap") { openRoadmapPath(id); return; }
  if (course === "quiz" || kind === "Quiz Zone") { navigateTo("quiz-zone"); return; }
  if (kind === "DSA Problem") {
    const m = String(id).match(/\d+/);
    openDsaProblem(m ? Number(m[0]) : 1);
    return;
  }
  if (kind === "DSA Topic" || kind === "DSA Sheet" || course === "dsa") {
    navigateTo("dsa");
    PBrainDsaViz.initHub().then(() => {
      PBrainDsaViz.setTab(kind === "DSA Sheet" ? "notes" : "visualizers");
      if (kind === "DSA Topic" && id) PBrainDsaViz.selectTopic(id);
    });
    return;
  }
  const track = TRACKS.find(t => t.dataFile === course || t.id === course);
  if (track) { openTrackInLearn(track.id, id); return; }
  navigateTo("learn");
}

async function handleGlobalSearch(rawQuery) {
  const q = rawQuery.trim().toLowerCase();
  const box = document.getElementById("homeSearchResults");
  if (!box) return;
  if (!q) { box.style.display = "none"; return; }

  if (!cachedSearchIndex) {
    try { cachedSearchIndex = await PBrainDataLoader.loadSearchIndex(); } catch (_) { cachedSearchIndex = []; }
  }

  const matchedItems = (cachedSearchIndex || []).filter(item =>
    (item.title || "").toLowerCase().includes(q) || (item.sub || "").toLowerCase().includes(q) || (item.course || "").toLowerCase().includes(q)
  ).slice(0, 14);
  window._pbrainSearchHits = matchedItems;

  const hits = [
    ...ALGORITHMS.filter(a => a.title.toLowerCase().includes(q)).map(a =>
      `<button class="quick-tile" type="button" onclick="navigateTo('java-algorithms')"><span class="tile-title">Graph Lab: ${escapeHtml(a.title)}</span><span class="tile-sub">${escapeHtml(a.subtitle)}</span></button>`),
    ...THREE_D_SCENES.filter(s => s.titleEn.toLowerCase().includes(q) || s.titleKn.includes(q)).map(s =>
      `<button class="quick-tile" type="button" onclick="navigateTo('three-d-lab');PBrain3D.selectScene('${s.id}')"><span class="tile-title">3D Scene: ${escapeHtml(s.titleEn)}</span><span class="tile-sub">${escapeHtml(s.descEn)}</span></button>`),
    ...TRACKS.filter(t => t.title.toLowerCase().includes(q) || t.summary.toLowerCase().includes(q)).slice(0, 4).map(t =>
      `<button class="quick-tile" type="button" onclick="openTrackInLearn('${t.id}')"><span class="tile-title">Course: ${escapeHtml(t.title)}</span><span class="tile-sub">${escapeHtml(t.summary)}</span></button>`),
    ...matchedItems.map((item, idx) =>
      `<button class="quick-tile" type="button" onclick="routeSearchHitByIdx(${idx})">
        <span class="tile-title">${escapeHtml(item.kind)}: ${escapeHtml(item.title)}</span>
        <span class="tile-sub">${escapeHtml(item.sub)}</span>
      </button>`)
  ];

  box.style.display = "grid";
  box.innerHTML = hits.length ? hits.join("") : `<div class="card">No matching topics for "${escapeHtml(q)}" across 1,670+ lessons, DSA &amp; 3D labs.</div>`;
}

// ============================================================================
// Learn Curriculum Page
// ============================================================================
function renderLearnPage() {
  const filters = ["All", "Languages", "DSA", "Data & AI", "Systems & Career"];
  const tiers = ["All", "Basic", "Intermediate", "Advanced"];
  document.getElementById("learnFilterChips").innerHTML = filters.map(f =>
    `<button class="chip ${activeLearnFilter === f ? "active" : ""}" onclick="setLearnFilter('${f}')" type="button">${f}</button>`
  ).join("");
  document.getElementById("learnTierChips").innerHTML = tiers.map(tr =>
    `<button class="chip ${activeLearnTier === tr ? "active" : ""}" onclick="setLearnTier('${tr}')" type="button">${tr} Level</button>`
  ).join("");

  const completed = appState.completedTrackIds.length;
  const pct = Math.round((completed / TRACKS.length) * 100);
  document.getElementById("learnProgressSummary").textContent = `${completed} of ${TRACKS.length} tracks completed`;
  document.getElementById("learnPctBadge").textContent = `${pct}%`;
  document.getElementById("learnProgressBar").style.width = `${pct}%`;

  const list = TRACKS.filter(t => (activeLearnFilter === "All" || t.category === activeLearnFilter) && (activeLearnTier === "All" || t.level === activeLearnTier));
  document.getElementById("learnTracksGrid").innerHTML = list.map(t => {
    const done = appState.completedTrackIds.includes(t.id);
    return `<div class="card">
      <div class="section-head">
        <div><div style="font-weight:800;font-size:0.96rem;color:${t.color};">${escapeHtml(t.title)}</div>
        <div class="section-sub">${t.category} • ${t.level} • ${t.lessons} Lessons</div></div>
        <span class="diff-badge ${done ? "done" : ""}">${done ? "✓ Done" : "Ready"}</span>
      </div>
      <p style="font-size:0.82rem;color:var(--text-secondary);">${escapeHtml(t.summary)}</p>
      <div style="display:flex;gap:8px;flex-wrap:wrap;">
        <button class="btn btn-primary" onclick="openLessonReader('${t.id}')" type="button">Open Course</button>
        <button class="btn btn-outline" onclick="toggleTrackComplete('${t.id}')" type="button">${done ? "Completed ✓" : "Mark Done"}</button>
      </div>
    </div>`;
  }).join("");
}

function setLearnFilter(f) { activeLearnFilter = f; renderLearnPage(); }
function setLearnTier(tr) { activeLearnTier = tr; renderLearnPage(); }

function toggleTrackComplete(trackId) {
  const t = TRACKS.find(x => x.id === trackId);
  if (!appState.completedTrackIds.includes(trackId)) {
    appState.completedTrackIds.push(trackId);
    if (t) recordActivity(`Completed course: ${t.title}`);
  } else {
    appState.completedTrackIds = appState.completedTrackIds.filter(x => x !== trackId);
    saveAppState();
  }
  renderLearnPage();
  if (activeTrackId === trackId) PBrainCourseHub.refresh();
  renderProgressAndProfile();
  renderHomeStats();
}

// ============================================================================
// Practice Zone (data/career_interview.json -> homePractice + codingChallenges)
// ============================================================================
let activePracticeMode = "coding_problems";
let cachedCareerData = null;

async function ensurePracticeData() {
  if (!cachedCareerData) cachedCareerData = await PBrainDataLoader.loadCareerInterview();
  return cachedCareerData;
}

function mapCompilerLanguageEnum(raw) {
  const s = String(raw || "").toLowerCase();
  if (s.includes("python")) return "python";
  if (s.includes("cpp") || s.includes("c++")) return "cpp";
  if (s.includes("csharp") || s.includes("c#")) return "csharp";
  if (s.includes("javascript")) return "javascript";
  if (s.includes("java")) return "java";
  if (s.includes("kotlin")) return "kotlin";
  if (s === "c" || s === "compilerlanguage.c") return "c";
  if (s.includes("html")) return "html";
  if (s.includes("go")) return "go";
  if (s.includes("ruby")) return "ruby";
  if (s.includes("php")) return "php";
  if (s.includes("bash")) return "bash";
  if (s === "r" || s === "compilerlanguage.r") return "r";
  return "python";
}

function renderPracticePage() {
  const modes = [
    { id: "coding_problems", label: "Coding Problems" },
    { id: "find_the_bug", label: "Find the Bug" },
    { id: "guess_the_output", label: "Guess the Output" }
  ];
  document.getElementById("practiceModeChips").innerHTML = modes.map(m =>
    `<button class="chip ${activePracticeMode === m.id ? "active" : ""}" onclick="setPracticeMode('${m.id}')" type="button">${m.label}</button>`
  ).join("") +
    `<button class="chip" onclick="navigateTo('compiler')" type="button">Code Runner (13 Langs)</button>` +
    `<button class="chip" onclick="navigateTo('java-algorithms')" type="button">Java Graph Lab (5)</button>`;

  const container = document.getElementById("practiceModeContent");
  if (!cachedCareerData) {
    container.innerHTML = `<div class="card">Loading Practice Zone problems, bug hunts &amp; output challenges...</div>`;
    ensurePracticeData().then(() => renderPracticePage()).catch(err => {
      container.innerHTML = `<div class="card">Error loading Practice data: ${escapeHtml(err.message)}</div>`;
    });
    return;
  }

  const hp = cachedCareerData.homePractice || {};
  const challenges = cachedCareerData.codingChallenges || [];

  if (activePracticeMode === "coding_problems") {
    const chCards = challenges.map(c => {
      const firstKey = Object.keys(c.starterCodeByLang || {})[0] || "CompilerLanguage.PYTHON";
      const code = (c.starterCodeByLang || {})[firstKey] || "";
      const lang = mapCompilerLanguageEnum(firstKey);
      return `<div class="card">
        <div class="section-head">
          <div><div class="section-title">${escapeHtml(c.title)}</div><div class="section-sub">${lang.toUpperCase()} • ${escapeHtml(c.difficulty || "")} • ${escapeHtml(c.topic || "")}</div></div>
          <span class="diff-badge">Expected: ${escapeHtml(c.sampleOutput || "")}</span>
        </div>
        <p style="font-size:0.82rem;color:var(--text-secondary);">${escapeHtml(c.problemStatement || "")}</p>
        <textarea class="code-editor" id="prac-code-${c.id}" style="min-height:155px;" spellcheck="false">${escapeHtml(code)}</textarea>
        <div style="display:flex;gap:8px;flex-wrap:wrap;">
          <button class="btn btn-primary" onclick="runPracticeCoding('${c.id}','${lang}')" type="button">▶ Compile, Run &amp; Verify</button>
          <button class="btn btn-outline" onclick="openCompilerWithCode('${lang}', document.getElementById('prac-code-${c.id}').value)" type="button">Open in Full Compiler →</button>
        </div>
        <div class="output-box" id="prac-out-${c.id}" style="display:none;"><div class="output-label">Live Verification Result</div><div id="prac-out-txt-${c.id}"></div></div>
      </div>`;
    }).join("");

    const kpCards = (hp.practiceProblems || []).map(p => `
      <div class="card">
        <div class="section-head"><div><div class="section-title">${escapeHtml(p.title)}</div><div class="section-sub">Kotlin Starter • ${escapeHtml(p.difficulty || "")} • ${escapeHtml(p.topic || "")}</div></div>
        <span class="diff-badge">Out: ${escapeHtml(p.sampleOutput || "")}</span></div>
        <p style="font-size:0.82rem;color:var(--text-secondary);">${escapeHtml(p.description || "")}</p>
        <pre class="code-pre">${escapeHtml(p.starterCode || "")}</pre>
        <div class="sample-box" style="font-size:0.78rem;"><strong>Complexity Note:</strong> ${escapeHtml(p.solutionCode || p.explanation || "")}</div>
      </div>`).join("");

    container.innerHTML = chCards + kpCards;
  } else if (activePracticeMode === "find_the_bug") {
    const list = hp.bugChallenges || [];
    container.innerHTML = list.map(q => `
      <div class="card">
        <div class="section-head"><div class="section-title">${escapeHtml(q.title)}</div><span class="diff-badge">${escapeHtml(q.language || "")}</span></div>
        <pre class="code-pre">${escapeHtml(q.buggyCode || "")}</pre>
        <div class="chip-row">${(q.options || []).map((o, idx) =>
          `<button class="btn btn-outline" style="justify-content:flex-start;text-align:left;" onclick="checkPracticeMcq('bugChallenges','${q.id}',${idx})" type="button">${String.fromCharCode(65 + idx)}. ${escapeHtml(o)}</button>`
        ).join("")}</div>
        <div id="prac-mcq-msg-${q.id}" class="section-sub" style="font-weight:700;"></div>
      </div>`).join("");
  } else {
    const list = hp.outputChallenges || [];
    container.innerHTML = list.map(q => `
      <div class="card">
        <div class="section-head"><div class="section-title">${escapeHtml(q.title)}</div><span class="diff-badge">${escapeHtml(q.language || "")}</span></div>
        <pre class="code-pre">${escapeHtml(q.code || "")}</pre>
        <div class="chip-row">${(q.options || []).map((o, idx) =>
          `<button class="btn btn-outline" style="justify-content:flex-start;text-align:left;" onclick="checkPracticeMcq('outputChallenges','${q.id}',${idx})" type="button">${String.fromCharCode(65 + idx)}. ${escapeHtml(o)}</button>`
        ).join("")}</div>
        <div id="prac-mcq-msg-${q.id}" class="section-sub" style="font-weight:700;"></div>
      </div>`).join("");
  }
}

function setPracticeMode(m) { activePracticeMode = m; renderPracticePage(); }

async function runPracticeCoding(id, lang) {
  const outBox = document.getElementById(`prac-out-${id}`);
  const txt = document.getElementById(`prac-out-txt-${id}`);
  const code = document.getElementById(`prac-code-${id}`).value;
  if (!outBox || !txt) return;
  const ch = (cachedCareerData && cachedCareerData.codingChallenges || []).find(x => x.id === id);
  const expected = ch ? (ch.sampleOutput || "") : "";
  outBox.style.display = "block";
  txt.textContent = `Executing ${lang.toUpperCase()} via PBrainCompiler...`;
  const res = await PBrainCompiler.execute(lang, code, (ch && ch.sampleInput) || "");
  const matched = res.success && expected && res.stdout.trim() === expected.trim();
  txt.textContent = `${PBrainCompiler.formatResult(res)}\n\n${matched ? "✓ Matches expected output: " + expected : "Compare stdout above with expected: " + expected}`;
  if (matched) recordActivity(`Verified coding challenge (${id})`);
}

function checkPracticeMcq(modeKey, id, idx) {
  const list = (cachedCareerData && cachedCareerData.homePractice && cachedCareerData.homePractice[modeKey]) || [];
  const item = list.find(x => x.id === id);
  const msg = document.getElementById(`prac-mcq-msg-${id}`);
  if (!item || !msg) return;
  if (idx === item.correctOptionIndex) {
    msg.style.color = "#059669";
    msg.textContent = `✓ Correct! ${item.explanation || ""}`;
    recordActivity(`Completed Practice challenge: ${item.title}`);
  } else {
    msg.style.color = "#d97706";
    msg.textContent = `Try again — ${item.explanation || ""}`;
  }
}

// ============================================================================
// DSA 37 Problems (Backed by data/dsa.json + PBrainCompiler.execute)
// ============================================================================
let activeDsaCat = "All", selectedDsaNum = 33, dsaLang = "JAVA";
let cachedDsaPractice = null;

function mapDsaLangKey(k) {
  if (k === "PYTHON") return "python";
  if (k === "CPP") return "cpp";
  if (k === "C") return "c";
  return "java";
}

function renderDsaPage(practiceList) {
  if (Array.isArray(practiceList) && practiceList.length) cachedDsaPractice = practiceList;
  const problems = cachedDsaPractice || (PBrainDsaViz.getDataset && PBrainDsaViz.getDataset()?.practice) || [];
  if (!problems.length) {
    PBrainDataLoader.loadDsa().then(d => { cachedDsaPractice = d.practice || []; renderDsaPage(); }).catch(() => {});
    return;
  }

  const cats = ["All", ...new Set(problems.map(p => p.category))];
  document.getElementById("dsaCategoryChips").innerHTML = cats.map(c =>
    `<button class="chip ${activeDsaCat === c ? "active" : ""}" onclick="setDsaCat('${c}')" type="button">${escapeHtml(c.replace(/_/g, " "))}</button>`
  ).join("");
  document.getElementById("dsaSolvedCountBadge").textContent = `${appState.solvedDsaNumbers.length} / ${problems.length} Solved`;

  const filtered = activeDsaCat === "All" ? problems : problems.filter(p => p.category === activeDsaCat);
  document.getElementById("dsaProblemsList").innerHTML = filtered.map(p => {
    const solved = appState.solvedDsaNumbers.includes(p.number);
    return `<div class="dsa-list-item ${p.number === selectedDsaNum ? "selected" : ""}" onclick="selectDsa(${p.number})">
      <div><div style="font-weight:700;font-size:0.84rem;">#${p.number} ${escapeHtml(p.title)}</div><div class="section-sub">${escapeHtml(p.category)} • ${escapeHtml(p.difficulty)}</div></div>
      <span class="diff-badge ${solved ? "done" : ""}">${solved ? "✓ Solved" : "Open"}</span></div>`;
  }).join("");

  const p = problems.find(x => x.number === selectedDsaNum) || problems[0];
  const isSolved = appState.solvedDsaNumbers.includes(p.number);
  document.getElementById("dsaDetailTitle").textContent = `#${p.number}. ${p.title}`;
  document.getElementById("dsaDetailMeta").textContent = `${p.category} • ${p.difficulty}`;
  document.getElementById("dsaDetailStatus").textContent = isSolved ? "✓ Solved" : "Ready";
  document.getElementById("dsaDetailStatus").className = isSolved ? "diff-badge done" : "diff-badge";
  document.getElementById("dsaDetailPrompt").textContent = p.description || "";
  const ioEl = document.getElementById("dsaDetailIo");
  if (ioEl) {
    ioEl.innerHTML = `<div><strong>Sample Stdin:</strong> <code>${escapeHtml(p.sampleInput || "(none)")}</code></div><div><strong>Expected Stdout:</strong> <code>${escapeHtml(p.expectedOutput || "")}</code></div>`;
  }

  ["C", "CPP", "JAVA", "PYTHON"].forEach(lk => {
    const btn = document.getElementById(`dsaLangBtn-${lk}`);
    if (btn) btn.classList.toggle("active", dsaLang === lk);
  });

  const starter = (p.starterCodeByLanguage && p.starterCodeByLanguage[dsaLang]) || "";
  document.getElementById("dsaCodeBox").value = starter;
  const visualBtn = document.getElementById("dsaOpenVisualBtn");
  const algoMap = { 33: "dijkstra", 34: "kruskal", 35: "prim", 36: "topological_sort", 37: "bellman_ford" };
  const algoId = algoMap[p.number];
  visualBtn.style.display = algoId ? "inline-flex" : "none";
  if (algoId) {
    visualBtn.onclick = () => {
      navigateTo("java-algorithms");
      setTimeout(() => { const el = document.getElementById(`card-${algoId}`); if (el) el.scrollIntoView({ behavior: "smooth" }); }, 80);
    };
  }
}

function setDsaCat(c) { activeDsaCat = c; renderDsaPage(); }
function setDsaLang(lk) { dsaLang = lk; renderDsaPage(); }
function selectDsa(num) { selectedDsaNum = num; document.getElementById("dsaOutputBox").style.display = "none"; renderDsaPage(); }
function loadDsaSolution() {
  const problems = cachedDsaPractice || [];
  const p = problems.find(x => x.number === selectedDsaNum);
  const sol = p && p.solutionCodeByLanguage && p.solutionCodeByLanguage[dsaLang];
  if (sol) document.getElementById("dsaCodeBox").value = sol;
}

// ============================================================================
// Multi-Language Code Runner (13 Languages via PBrainCompiler)
// ============================================================================
let compilerLang = "java", compilerPresetIdx = 0;

function openCompilerWithCode(lang, code, stdin = "") {
  compilerLang = COMPILER_TEMPLATES[lang] ? lang : "java";
  navigateTo("compiler");
  renderCompilerControls();
  document.getElementById("compilerCodeEditor").value = code;
  document.getElementById("compilerStdinInput").value = stdin || "";
  updateCompilerHtmlPreview(compilerLang === "html" ? code : null);
}

function updateCompilerHtmlPreview(htmlCode) {
  const wrap = document.getElementById("compilerHtmlWrap");
  const frame = document.getElementById("compilerHtmlFrame");
  if (htmlCode !== null) { wrap.style.display = "block"; frame.srcdoc = htmlCode; }
  else { wrap.style.display = "none"; }
}

function renderCompilerControls() {
  const chipsHost = document.getElementById("compilerLangChips");
  if (chipsHost) {
    chipsHost.innerHTML = PBrainCompiler.LANGUAGES.map(l =>
      `<button class="chip ${compilerLang === l.id ? "active" : ""}" onclick="selectCompilerLang('${l.id}')" type="button">${escapeHtml(l.name || l.label || l.id)}</button>`
    ).join("");
  }
  const tpl = COMPILER_TEMPLATES[compilerLang] || COMPILER_TEMPLATES.java;
  document.getElementById("compilerTemplateChips").innerHTML = tpl.presets.map((pr, i) =>
    `<button class="chip ${i === compilerPresetIdx ? "active" : ""}" onclick="loadCompilerPreset(${i})" type="button">${escapeHtml(pr.name)}</button>`
  ).join("");

  const nodeWrap = document.getElementById("compilerNodeToggleBtn");
  if (nodeWrap) {
    nodeWrap.style.display = compilerLang === "javascript" ? "inline-flex" : "none";
    const cfg = PBrainCompiler.getConfig();
    nodeWrap.className = cfg.forceRemoteJs ? "chip active" : "chip";
    nodeWrap.textContent = cfg.forceRemoteJs ? "JS Runtime: Node.js API" : "JS Runtime: Browser Worker";
  }
}

function selectCompilerLang(langId) {
  compilerLang = langId;
  compilerPresetIdx = 0;
  loadCompilerPreset(0);
}

function loadCompilerPreset(idx) {
  compilerPresetIdx = idx;
  const tpl = COMPILER_TEMPLATES[compilerLang] || COMPILER_TEMPLATES.java;
  const code = (tpl.presets[idx] || tpl.presets[0]).code;
  document.getElementById("compilerCodeEditor").value = code;
  renderCompilerControls();
  updateCompilerHtmlPreview(compilerLang === "html" ? code : null);
}

async function runCompilerCode() {
  const btn = document.getElementById("compilerRunBtn");
  const out = document.getElementById("compilerOutputText");
  const code = document.getElementById("compilerCodeEditor").value;
  const stdin = document.getElementById("compilerStdinInput").value;
  if (btn) { btn.disabled = true; btn.textContent = "Running..."; }
  out.textContent = `Running ${compilerLang.toUpperCase()}...`;

  const res = await PBrainCompiler.execute(compilerLang, code, stdin);
  if (res.isHtmlPreview) updateCompilerHtmlPreview(res.htmlContent);
  else updateCompilerHtmlPreview(null);

  out.textContent = PBrainCompiler.formatResult(res);
  if (btn) { btn.disabled = false; btn.textContent = "▶ Compile & Run"; }
  if (res.success) recordActivity(`Ran ${(COMPILER_TEMPLATES[compilerLang] || {}).label || compilerLang} program`);
}

// ============================================================================
// Java Algorithms Visual Lab (All 5 Graphs + Direct SVG + PNG Modal)
// ============================================================================
const algoState = {};
ALGORITHMS.forEach(a => { algoState[a.id] = { stepIndex: 0, timer: null, hasRun: false, lang: "java", showCode: true }; });

function computeEdgeGeometry(u, v, width, height, radius, isDirected) {
  const ux = (u.xPct / 100) * width, uy = (u.yPct / 100) * height;
  const vx = (v.xPct / 100) * width, vy = (v.yPct / 100) * height;
  const dx = vx - ux, dy = vy - uy, len = Math.max(1, Math.hypot(dx, dy));
  const nx = dx / len, ny = dy / len, sp = radius + 2, ep = isDirected ? radius + 6 : radius + 2;
  return { x1: Math.round(ux + nx * sp), y1: Math.round(uy + ny * sp), x2: Math.round(vx - nx * ep), y2: Math.round(vy - ny * ep), labelX: Math.round((ux + vx) / 2 - ny * 10), labelY: Math.round((uy + vy) / 2 + nx * 10) };
}

function buildInlineSvg(algo) {
  const w = 640, h = 340, r = 24, map = {};
  algo.nodes.forEach(n => { map[n.id] = n; });
  const edges = algo.edges.map(e => {
    const c = computeEdgeGeometry(map[e.from], map[e.to], w, h, r, e.isDirected);
    const marker = e.isDirected ? ` marker-end="url(#arrow-default-${algo.id})"` : "";
    return `<g class="edge-group edge-default" id="edge-group-${e.id}"><line id="edge-line-${e.id}" x1="${c.x1}" y1="${c.y1}" x2="${c.x2}" y2="${c.y2}"${marker} /><rect class="weight-pill" x="${c.labelX - 15}" y="${c.labelY - 11}" width="30" height="22" rx="7" /><text class="weight-text" x="${c.labelX}" y="${c.labelY + 4}">${e.weight}</text></g>`;
  }).join("");
  const nodes = algo.nodes.map(n => {
    const cx = Math.round((n.xPct / 100) * w), cy = Math.round((n.yPct / 100) * h);
    const by = n.yPct < 30 ? cy + 40 : cy - 34;
    return `<g class="node-group node-default" id="node-group-${algo.id}-${n.id}"><circle class="node-halo" cx="${cx}" cy="${cy}" r="30" /><circle class="node-circle" cx="${cx}" cy="${cy}" r="${r}" /><text class="node-label" x="${cx}" y="${cy + 5}">${escapeHtml(n.label)}</text><g id="node-badge-${algo.id}-${n.id}" opacity="0"><rect class="badge-pill" x="${cx - 22}" y="${by - 11}" width="44" height="19" rx="6" /><text class="badge-text" id="node-badge-text-${algo.id}-${n.id}" x="${cx}" y="${by + 2}"></text></g></g>`;
  }).join("");
  return `<svg class="graph-svg" viewBox="0 0 ${w} ${h}" preserveAspectRatio="xMidYMid meet" role="img" aria-label="${escapeHtml(algo.title)} Graph"><defs><pattern id="dotGrid-${algo.id}" width="24" height="24" patternUnits="userSpaceOnUse"><circle cx="2" cy="2" r="1.1" fill="#E2E8F0" /></pattern><marker id="arrow-default-${algo.id}" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="6.5" markerHeight="6.5" orient="auto-start-reverse"><path d="M 0 1.5 L 10 5 L 0 8.5 z" fill="#94A3B8" /></marker><marker id="arrow-selected-${algo.id}" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="6.5" markerHeight="6.5" orient="auto-start-reverse"><path d="M 0 1.5 L 10 5 L 0 8.5 z" fill="#059669" /></marker><marker id="arrow-candidate-${algo.id}" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="6.5" markerHeight="6.5" orient="auto-start-reverse"><path d="M 0 1.5 L 10 5 L 0 8.5 z" fill="#D97706" /></marker><marker id="arrow-rejected-${algo.id}" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="6.5" markerHeight="6.5" orient="auto-start-reverse"><path d="M 0 1.5 L 10 5 L 0 8.5 z" fill="#E11D48" /></marker></defs><rect x="0" y="0" width="${w}" height="${h}" fill="#FFFFFF" /><rect x="0" y="0" width="${w}" height="${h}" fill="url(#dotGrid-${algo.id})" />${edges}${nodes}</svg>`;
}

function applyStepToAlgoCard(algoId) {
  const algo = ALGORITHMS.find(a => a.id === algoId), st = algoState[algoId];
  st.stepIndex = Math.max(0, Math.min(st.stepIndex, algo.steps.length - 1));
  const step = algo.steps[st.stepIndex];
  algo.edges.forEach(e => {
    const grp = document.getElementById(`edge-group-${e.id}`), line = document.getElementById(`edge-line-${e.id}`);
    if (!grp || !line) return;
    let cls = "edge-default", marker = `arrow-default-${algo.id}`;
    if (step.candidate === e.id) { cls = "edge-candidate"; marker = `arrow-candidate-${algo.id}`; }
    else if (step.selected.includes(e.id)) { cls = "edge-selected"; marker = `arrow-selected-${algo.id}`; }
    else if (step.rejected.includes(e.id)) { cls = "edge-rejected"; marker = `arrow-rejected-${algo.id}`; }
    grp.setAttribute("class", `edge-group ${cls}`);
    if (e.isDirected) line.setAttribute("marker-end", `url(#${marker})`);
  });
  algo.nodes.forEach(n => {
    const grp = document.getElementById(`node-group-${algo.id}-${n.id}`);
    if (grp) grp.setAttribute("class", `node-group ${step.active.includes(n.id) ? "node-active" : step.visited.includes(n.id) ? "node-visited" : "node-default"}`);
    const bg = document.getElementById(`node-badge-${algo.id}-${n.id}`), bt = document.getElementById(`node-badge-text-${algo.id}-${n.id}`);
    if (bg && bt) { const v = (step.badges && step.badges[n.id]) || ""; bt.textContent = v; bg.setAttribute("opacity", v ? "1" : "0"); }
  });
  document.getElementById(`step-title-${algoId}`).textContent = `Step ${st.stepIndex + 1}/${algo.steps.length}: ${step.title}`;
  document.getElementById(`step-desc-${algoId}`).textContent = step.description;
  const isComplete = st.stepIndex === algo.steps.length - 1;
  document.getElementById(`step-status-${algoId}`).textContent = isComplete ? "Complete" : "Trace";
  document.getElementById(`step-status-${algoId}`).className = isComplete ? "diff-badge done" : "diff-badge";
  document.getElementById(`progress-${algoId}`).style.width = `${algo.steps.length <= 1 ? 100 : (st.stepIndex / (algo.steps.length - 1)) * 100}%`;
  document.getElementById(`prev-btn-${algoId}`).disabled = st.stepIndex === 0;
  document.getElementById(`next-btn-${algoId}`).disabled = isComplete;
  document.getElementById(`play-btn-${algoId}`).textContent = st.timer ? "Pause" : "Play";
}

function stopAlgoPlayback(id) { if (algoState[id].timer) { clearInterval(algoState[id].timer); algoState[id].timer = null; } }
function startAlgoPlayback(id) {
  const algo = ALGORITHMS.find(a => a.id === id), st = algoState[id];
  stopAlgoPlayback(id);
  if (st.stepIndex >= algo.steps.length - 1) { st.stepIndex = 0; applyStepToAlgoCard(id); }
  st.timer = setInterval(() => {
    if (st.stepIndex < algo.steps.length - 1) { st.stepIndex++; applyStepToAlgoCard(id); }
    else { stopAlgoPlayback(id); applyStepToAlgoCard(id); }
  }, 650);
  applyStepToAlgoCard(id);
}

function runAlgoVisual(id) {
  const algo = ALGORITHMS.find(a => a.id === id), st = algoState[id];
  st.hasRun = true; st.stepIndex = 0;
  document.getElementById(`output-wrap-${id}`).style.display = "block";
  document.getElementById(`output-text-${id}`).textContent = st.lang === "java" ? algo.expectedJavaStdout : algo.expectedPythonStdout;
  if (!appState.ranAlgoIds.includes(id)) appState.ranAlgoIds.push(id);
  recordActivity(`Executed Graph Visual Lab: ${algo.title}`);
  startAlgoPlayback(id);
}

function resetAlgoVisual(id) { stopAlgoPlayback(id); algoState[id].hasRun = false; algoState[id].stepIndex = 0; document.getElementById(`output-wrap-${id}`).style.display = "none"; applyStepToAlgoCard(id); }
function setAlgoLang(id, lang) {
  const algo = ALGORITHMS.find(a => a.id === id); algoState[id].lang = lang;
  document.getElementById(`tab-java-${id}`).classList.toggle("active", lang === "java");
  document.getElementById(`tab-python-${id}`).classList.toggle("active", lang === "python");
  document.getElementById(`run-btn-${id}`).textContent = lang === "java" ? "▶ Run Java" : "▶ Run Python";
  document.getElementById(`code-pre-${id}`).textContent = lang === "java" ? algo.javaCode : algo.pythonCode;
  if (algoState[id].hasRun) document.getElementById(`output-text-${id}`).textContent = lang === "java" ? algo.expectedJavaStdout : algo.expectedPythonStdout;
}

function exportAlgoPng(id) {
  const algo = ALGORITHMS.find(a => a.id === id), st = algoState[id];
  stopAlgoPlayback(id); applyStepToAlgoCard(id);
  const step = algo.steps[st.stepIndex], canvas = document.createElement("canvas");
  canvas.width = 1280; canvas.height = 980;
  const ctx = canvas.getContext("2d");
  ctx.fillStyle = "#FFFFFF"; ctx.fillRect(0, 0, 1280, 980);
  ctx.fillStyle = algo.accentColor; ctx.fillRect(0, 0, 1280, 96);
  ctx.fillStyle = "#FFFFFF"; ctx.font = "bold 32px sans-serif"; ctx.fillText(`${algo.orderNumber}. ${algo.title}`, 36, 46);
  ctx.font = "600 18px sans-serif"; ctx.fillText(`Step ${st.stepIndex + 1}/${algo.steps.length}: ${step.title}`, 36, 78);
  const gx0 = 60, gy0 = 130, gw = 1160, gh = 600, r = 38, nodeMap = {};
  algo.nodes.forEach(n => { nodeMap[n.id] = { ...n, cx: gx0 + (n.xPct / 100) * gw, cy: gy0 + (n.yPct / 100) * gh }; });
  algo.edges.forEach(edge => {
    const u = nodeMap[edge.from], v = nodeMap[edge.to], dx = v.cx - u.cx, dy = v.cy - u.cy, len = Math.max(1, Math.hypot(dx, dy));
    const nx = dx / len, ny = dy / len, sx = u.cx + nx * (r + 3), sy = u.cy + ny * (r + 3), ex = v.cx - nx * (edge.isDirected ? r + 8 : r + 3), ey = v.cy - ny * (edge.isDirected ? r + 8 : r + 3);
    let color = "#94A3B8", width = 4, dashed = false;
    if (step.candidate === edge.id) { color = "#D97706"; width = 8; } else if (step.selected.includes(edge.id)) { color = "#059669"; width = 7; } else if (step.rejected.includes(edge.id)) { color = "#E11D48"; width = 4; dashed = true; }
    ctx.save(); ctx.strokeStyle = color; ctx.lineWidth = width; ctx.lineCap = "round"; if (dashed) ctx.setLineDash([12, 8]);
    ctx.beginPath(); ctx.moveTo(sx, sy); ctx.lineTo(ex, ey); ctx.stroke(); ctx.restore();
    if (edge.isDirected) { const ang = Math.atan2(ey - sy, ex - sx); ctx.fillStyle = color; ctx.beginPath(); ctx.moveTo(ex, ey); ctx.lineTo(ex - 16 * Math.cos(ang - 0.42), ey - 16 * Math.sin(ang - 0.42)); ctx.lineTo(ex - 16 * Math.cos(ang + 0.42), ey - 16 * Math.sin(ang + 0.42)); ctx.closePath(); ctx.fill(); }
    const lx = (u.cx + v.cx) / 2 - ny * 16, ly = (u.cy + v.cy) / 2 + nx * 16;
    ctx.fillStyle = "#FFFFFF"; ctx.strokeStyle = color; ctx.lineWidth = 2; ctx.beginPath(); ctx.roundRect(lx - 22, ly - 16, 44, 32, 8); ctx.fill(); ctx.stroke();
    ctx.fillStyle = "#0F172A"; ctx.font = "bold 18px sans-serif"; ctx.textAlign = "center"; ctx.textBaseline = "middle"; ctx.fillText(String(edge.weight), lx, ly);
  });
  algo.nodes.forEach(n => {
    const pt = nodeMap[n.id], a = step.active.includes(n.id), vis = step.visited.includes(n.id);
    ctx.fillStyle = a ? "#DBEAFE" : vis ? "#ECFDF5" : "#FFFFFF"; ctx.strokeStyle = a ? "#2563EB" : vis ? "#059669" : "#475569";
    ctx.lineWidth = 4; ctx.beginPath(); ctx.arc(pt.cx, pt.cy, r, 0, Math.PI * 2); ctx.fill(); ctx.stroke();
    ctx.fillStyle = "#0F172A"; ctx.font = "bold 24px sans-serif"; ctx.textAlign = "center"; ctx.textBaseline = "middle"; ctx.fillText(n.label, pt.cx, pt.cy);
  });
  ctx.fillStyle = "#ECFDF5"; ctx.strokeStyle = "#86EFAC"; ctx.lineWidth = 2; ctx.beginPath(); ctx.roundRect(36, 765, 1208, 175, 14); ctx.fill(); ctx.stroke();
  ctx.textAlign = "left"; ctx.textBaseline = "top"; ctx.fillStyle = "#065F46"; ctx.font = "bold 22px sans-serif"; ctx.fillText(algo.finalResultTitle, 58, 788);
  ctx.fillStyle = "#047857"; ctx.font = "600 18px sans-serif"; ctx.fillText(algo.finalResultSummary, 58, 826);
  const url = canvas.toDataURL("image/png");
  document.getElementById("exportPreviewImg").src = url;
  document.getElementById("exportModalTitle").textContent = `${algo.title} — Snapshot Preview`;
  document.getElementById("downloadPngBtn").onclick = () => { const l = document.createElement("a"); l.download = `${algo.id}_step_${st.stepIndex + 1}.png`; l.href = url; l.click(); };
  document.getElementById("exportModal").classList.add("open");
}

function renderAlgoVisualLab() {
  document.getElementById("algoQuickJump").innerHTML = ALGORITHMS.map(a => `<a class="chip" href="#card-${a.id}" style="text-decoration:none;">${a.orderNumber}. ${escapeHtml(a.title)}</a>`).join("");
  document.getElementById("algoCardsGrid").innerHTML = ALGORITHMS.map(algo => `
    <article class="card" id="card-${algo.id}">
      <div style="display:flex;align-items:center;gap:10px;"><div class="sq-icon-badge" style="background:${algo.accentColor};color:#fff;width:32px;height:32px;border-radius:999px;font-weight:900;">${algo.orderNumber}</div>
      <div><div class="section-title">${escapeHtml(algo.title)}</div><div class="section-sub">${escapeHtml(algo.subtitle)}</div></div></div>
      <div style="display:flex;gap:8px;flex-wrap:wrap;"><button class="btn btn-primary" id="run-btn-${algo.id}" type="button" style="flex:1;background:${algo.accentColor};">▶ Run Java</button><button class="btn btn-outline" id="reset-btn-${algo.id}" type="button">↻ Reset</button><button class="btn btn-outline" id="export-btn-${algo.id}" type="button" style="color:${algo.accentColor};">Export PNG</button></div>
      <div class="chip-row"><span class="diff-badge">${escapeHtml(algo.sampleGraphSummary)}</span><span class="diff-badge" style="background:#eff6ff;color:#1d4ed8;">Time: ${escapeHtml(algo.complexity)}</span></div>
      <div class="sample-box"><div style="font-size:0.74rem;font-weight:700;margin-bottom:3px;">Sample Graph Input:</div><pre>${escapeHtml(algo.sampleGraphInput)}</pre></div>
      <div class="explain-box"><span aria-hidden="true">💡</span><span>${escapeHtml(algo.studentExplanation)}</span></div>
      <div class="graph-frame">${buildInlineSvg(algo)}<div class="graph-legend"><span class="legend-item"><span class="legend-dot"></span>Active</span><span class="legend-item"><span class="legend-bar" style="background:#059669;"></span>Selected</span><span class="legend-item"><span class="legend-bar" style="background:#D97706;"></span>Current</span><span class="legend-item"><span class="legend-dash"></span>Skipped</span></div></div>
      <div class="sample-box" style="display:flex;flex-direction:column;gap:8px;"><div class="section-head"><span style="font-size:0.82rem;font-weight:700;" id="step-title-${algo.id}"></span><span class="diff-badge" id="step-status-${algo.id}">Trace</span></div><div class="progress-track"><div class="progress-fill" id="progress-${algo.id}" style="background:${algo.accentColor};width:0%;"></div></div><p class="section-sub" id="step-desc-${algo.id}"></p><div style="display:flex;gap:6px;"><button class="btn btn-outline" style="flex:1;min-height:36px;" id="prev-btn-${algo.id}" type="button">Prev</button><button class="btn btn-outline" style="flex:1;min-height:36px;" id="play-btn-${algo.id}" type="button">Play</button><button class="btn btn-outline" style="flex:1;min-height:36px;" id="next-btn-${algo.id}" type="button">Next</button></div></div>
      <div class="result-box"><div style="font-weight:800;">✓ ${escapeHtml(algo.finalResultTitle)}</div><div>${escapeHtml(algo.finalResultSummary)}</div></div>
      <div class="output-box" id="output-wrap-${algo.id}" style="display:none;"><div class="output-label">Program Output</div><div id="output-text-${algo.id}"></div></div>
      <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;"><div class="chip-row"><button class="chip active" id="tab-java-${algo.id}" type="button">Java</button><button class="chip" id="tab-python-${algo.id}" type="button">Python</button></div><button class="top-pill-btn" id="toggle-code-btn-${algo.id}" type="button">Hide Code</button></div>
      <pre class="code-pre" id="code-pre-${algo.id}">${escapeHtml(algo.javaCode)}</pre>
    </article>`).join("");

  ALGORITHMS.forEach(a => {
    const id = a.id;
    document.getElementById(`run-btn-${id}`).addEventListener("click", () => runAlgoVisual(id));
    document.getElementById(`reset-btn-${id}`).addEventListener("click", () => resetAlgoVisual(id));
    document.getElementById(`export-btn-${id}`).addEventListener("click", () => exportAlgoPng(id));
    document.getElementById(`prev-btn-${id}`).addEventListener("click", () => { stopAlgoPlayback(id); algoState[id].stepIndex = Math.max(0, algoState[id].stepIndex - 1); applyStepToAlgoCard(id); });
    document.getElementById(`next-btn-${id}`).addEventListener("click", () => { stopAlgoPlayback(id); algoState[id].stepIndex = Math.min(a.steps.length - 1, algoState[id].stepIndex + 1); applyStepToAlgoCard(id); });
    document.getElementById(`play-btn-${id}`).addEventListener("click", () => { if (algoState[id].timer) { stopAlgoPlayback(id); applyStepToAlgoCard(id); } else startAlgoPlayback(id); });
    document.getElementById(`tab-java-${id}`).addEventListener("click", () => setAlgoLang(id, "java"));
    document.getElementById(`tab-python-${id}`).addEventListener("click", () => setAlgoLang(id, "python"));
    document.getElementById(`toggle-code-btn-${id}`).addEventListener("click", () => {
      algoState[id].showCode = !algoState[id].showCode;
      document.getElementById(`code-pre-${id}`).style.display = algoState[id].showCode ? "block" : "none";
      document.getElementById(`toggle-code-btn-${id}`).textContent = algoState[id].showCode ? "Hide Code" : "Show Code";
    });
    applyStepToAlgoCard(id);
  });
}

// ============================================================================
// Progress, Profile, Storage Metrics & Signed SHA-256 Backup/Restore
// ============================================================================
async function sha256Hex(text) {
  const buf = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(text));
  return Array.from(new Uint8Array(buf)).map(b => b.toString(16).padStart(2, "0")).join("");
}

function measureLocalStorageKb() {
  let bytes = 0;
  try {
    for (let i = 0; i < localStorage.length; i++) {
      const k = localStorage.key(i) || "";
      bytes += (k.length + (localStorage.getItem(k) || "").length) * 2;
    }
  } catch (_) {}
  return (bytes / 1024).toFixed(1);
}

function renderProgressAndProfile() {
  const cDone = appState.completedTrackIds.length, dDone = appState.solvedDsaNumbers.length, gDone = appState.ranAlgoIds.length, mDone = appState.completedMissions.length, rDone = (appState.completedMilestones || []).length;
  const totalRoadmaps = CAREER_ROADMAPS.reduce((s, p) => s + p.stages.reduce((ss, st) => ss + st.milestones.length, 0), 0);
  const xp = cDone * 50 + dDone * 25 + gDone * 30 + mDone * 20 + rDone * 35 + appState.quizScore;
  document.getElementById("progCoursesVal").textContent = `${cDone} / ${TRACKS.length}`;
  document.getElementById("progDsaVal").textContent = `${dDone} / 37`;
  document.getElementById("progGraphVal").textContent = `${gDone} / 5`;
  document.getElementById("progXpVal").textContent = `${xp} XP`;

  document.getElementById("progressBarsList").innerHTML = [
    { label: "Programming Languages & Core Tracks", val: cDone, max: TRACKS.length, color: "#2563EB" },
    { label: "Career Roadmap Milestones", val: rDone, max: totalRoadmaps, color: "#4F46E5" },
    { label: "DSA Practice Problems (#1 – #37)", val: dDone, max: 37, color: "#059669" },
    { label: "Java Graph Algorithms Visual Lab", val: gDone, max: 5, color: "#D97706" },
    { label: "Linux CLI Simulator Missions", val: mDone, max: PBrainLinux.MISSIONS.length, color: "#0F766E" }
  ].map(g => {
    const pct = Math.min(100, Math.round((g.val / Math.max(1, g.max)) * 100));
    return `<div><div class="section-head" style="margin-bottom:4px;"><span style="font-size:0.82rem;font-weight:700;">${g.label}</span><span class="section-sub">${g.val}/${g.max} (${pct}%)</span></div><div class="progress-track"><div class="progress-fill" style="width:${pct}%;background:${g.color};"></div></div></div>`;
  }).join("");

  document.getElementById("progressActivityList").innerHTML = appState.activities.length
    ? appState.activities.map(a => `<div class="dsa-list-item"><span>${escapeHtml(a.text)}</span><span class="diff-badge">${a.time}</span></div>`).join("")
    : `<div class="section-sub">No activity recorded yet. Complete a lesson, run a Graph Lab, or finish a quiz!</div>`;

  const signedOutEl = document.getElementById("profileSignedOutCard");
  const signedInEl = document.getElementById("profileSignedInWrap");
  const loggedIn = appState.isLoggedIn !== false;
  if (signedOutEl) signedOutEl.style.display = loggedIn ? "none" : "flex";
  if (signedInEl) signedInEl.style.display = loggedIn ? "flex" : "none";

  document.getElementById("profileStudentName").textContent = appState.studentName;
  document.getElementById("profileStudentTrack").textContent = appState.studentTrack;
  const emailEl = document.getElementById("profileStudentEmail");
  if (emailEl) emailEl.textContent = appState.studentEmail || "student@pbrain.dev";

  const hasLive = cDone > 0 || dDone > 0 || gDone > 0 || mDone > 0 || rDone > 0 || appState.quizScore > 0;
  document.getElementById("profileSampleNotice").style.display = hasLive ? "none" : "block";
  const stats = hasLive
    ? [{ label: "Courses", val: `${cDone}/${TRACKS.length}`, sub: "Live" }, { label: "DSA Solved", val: `${dDone}/37`, sub: "Live" }, { label: "Graph Labs", val: `${gDone}/5`, sub: "Live" }, { label: "Total XP", val: `${xp}`, sub: "Live" }]
    : [{ label: "Courses", val: "4/13", sub: "Sample Preview" }, { label: "DSA Solved", val: "12/37", sub: "Sample Preview" }, { label: "Graph Labs", val: "3/5", sub: "Sample Preview" }, { label: "Streak Days", val: "7 Days", sub: "Sample Preview" }];
  document.getElementById("profileStatsGrid").innerHTML = stats.map(s => `<div class="card"><div class="section-head"><span class="section-sub">${s.label}</span><span class="diff-badge">${s.sub}</span></div><div style="font-size:1.35rem;font-weight:900;color:var(--blue);">${s.val}</div></div>`).join("");

  const completedCourses = hasLive ? TRACKS.filter(t => appState.completedTrackIds.includes(t.id)) : TRACKS.slice(0, 3);
  document.getElementById("profileBadgesCount").textContent = hasLive ? `${completedCourses.length} Earned` : "Sample Preview";
  document.getElementById("profileCompletedCourses").innerHTML = completedCourses.length
    ? completedCourses.map(t => `<div class="sample-box" style="border-left:4px solid ${t.color};"><div style="font-weight:800;font-size:0.84rem;">🏅 ${escapeHtml(t.title)}</div><div class="section-sub">${hasLive ? "Completed Course" : "Sample Preview Course"}</div></div>`).join("")
    : `<div class="section-sub">Mark a course completed on the Learn page to earn your first badge!</div>`;

  const storageEl = document.getElementById("profileStorageInfo");
  if (storageEl) {
    const loaderStats = PBrainDataLoader.getStats();
    storageEl.textContent = `localStorage used: ${measureLocalStorageKb()} KB • JSON datasets cached in RAM: ${loaderStats.loadedCount} files`;
  }

  document.getElementById("toggleDarkModeBtn").textContent = appState.darkMode ? "On" : "Off";
  const darkOutBtn = document.getElementById("toggleDarkModeSignedOutBtn");
  if (darkOutBtn) darkOutBtn.textContent = appState.darkMode ? "On" : "Off";
  document.getElementById("toggleDefaultLangBtn").textContent = appState.defaultLang === "java" ? "Java" : "Python";
  document.body.classList.toggle("dark", appState.darkMode);
}

// ============================================================================
// Wire Events & Boot Complete PBrain Web Companion
// ============================================================================
window.addEventListener("popstate", () => {
  const hashPage = location.hash ? location.hash.slice(1) : "home";
  navigateTo(PAGE_META[hashPage] ? hashPage : "home", false);
});

window.addEventListener("DOMContentLoaded", () => {
  const splash = document.getElementById("startingSplash");
  if (splash) {
    const dismissSplash = () => splash.classList.add("hidden");
    splash.addEventListener("click", dismissSplash);
    splash.addEventListener("keydown", e => { if (e.key === "Enter" || e.key === " ") dismissSplash(); });
    setTimeout(dismissSplash, 900);
  }

  document.querySelectorAll(".nav-btn, .rail-btn, .rail-brand").forEach(btn => {
    btn.addEventListener("click", () => { appState.historyStack = []; navigateTo(btn.dataset.tab || "home", true); });
  });
  document.querySelectorAll("[data-nav]").forEach(el => {
    el.addEventListener("click", e => {
      e.stopPropagation();
      navigateTo(el.dataset.nav);
    });
  });
  document.getElementById("topBackBtn").addEventListener("click", () => {
    navigateTo(appState.historyStack.pop() || "home", false);
  });

  document.getElementById("homeThemeBtn").addEventListener("click", () => {
    appState.darkMode = !appState.darkMode; saveAppState(); renderProgressAndProfile();
  });

  const notifModal = document.getElementById("notificationsModal");
  document.getElementById("notificationsBtn").addEventListener("click", () => notifModal.classList.add("open"));
  document.getElementById("closeNotifBtn").addEventListener("click", () => notifModal.classList.remove("open"));
  document.getElementById("closeNotifFooterBtn").addEventListener("click", () => notifModal.classList.remove("open"));
  document.getElementById("notifDailyBtn").addEventListener("click", () => { notifModal.classList.remove("open"); openQuizSubject("dsa", "MEDIUM"); });
  notifModal.addEventListener("click", e => { if (e.target.id === "notificationsModal") notifModal.classList.remove("open"); });

  document.getElementById("homeSearchInput").addEventListener("input", e => handleGlobalSearch(e.target.value));
  document.getElementById("closeReaderBtn").addEventListener("click", () => { document.getElementById("lessonReaderCard").style.display = "none"; });

  // DSA 37 Runner
  document.getElementById("dsaRunBtn").addEventListener("click", async () => {
    const problems = cachedDsaPractice || [];
    const p = problems.find(x => x.number === selectedDsaNum);
    const outBox = document.getElementById("dsaOutputBox");
    const outTxt = document.getElementById("dsaOutputText");
    outBox.style.display = "block";
    outTxt.textContent = `Executing ${dsaLang} via PBrainCompiler...`;
    const res = await PBrainCompiler.execute(mapDsaLangKey(dsaLang), document.getElementById("dsaCodeBox").value, p ? (p.sampleInput || "") : "");
    const matched = res.success && p && p.expectedOutput && res.stdout.trim() === p.expectedOutput.trim();
    outTxt.textContent = `${PBrainCompiler.formatResult(res)}${matched ? "\n\n✓ Sample Test Case Passed!" : ""}`;
    if (p) recordActivity(`Ran DSA #${p.number}: ${p.title}`);
  });
  document.getElementById("dsaMarkSolvedBtn").addEventListener("click", () => {
    const problems = cachedDsaPractice || [];
    const p = problems.find(x => x.number === selectedDsaNum);
    if (p && !appState.solvedDsaNumbers.includes(p.number)) { appState.solvedDsaNumbers.push(p.number); recordActivity(`Solved DSA #${p.number}: ${p.title}`); }
    renderDsaPage();
  });

  // Code Runner & Compiler Settings
  document.getElementById("compilerRunBtn").addEventListener("click", runCompilerCode);
  document.getElementById("compilerCopyBtn").addEventListener("click", () => {
    if (navigator.clipboard) navigator.clipboard.writeText(document.getElementById("compilerCodeEditor").value);
    document.getElementById("compilerCopyBtn").textContent = "Copied!";
    setTimeout(() => { document.getElementById("compilerCopyBtn").textContent = "Copy Code"; }, 1200);
  });
  document.getElementById("compilerResetBtn").addEventListener("click", () => loadCompilerPreset(compilerPresetIdx));

  const nodeToggle = document.getElementById("compilerNodeToggleBtn");
  if (nodeToggle) {
    nodeToggle.addEventListener("click", () => {
      const cfg = PBrainCompiler.getConfig();
      PBrainCompiler.saveConfig({ ...cfg, forceRemoteJs: !cfg.forceRemoteJs });
      renderCompilerControls();
    });
  }
  const settingsBtn = document.getElementById("compilerSettingsToggleBtn");
  const settingsBox = document.getElementById("compilerSettingsPanel");
  if (settingsBtn && settingsBox) {
    settingsBtn.addEventListener("click", () => {
      const open = settingsBox.style.display === "none";
      settingsBox.style.display = open ? "flex" : "none";
      if (open) {
        const cfg = PBrainCompiler.getConfig();
        document.getElementById("cfgJudgeUrl").value = cfg.judge0Url || "";
        document.getElementById("cfgRapidKey").value = cfg.rapidApiKey || "";
        document.getElementById("cfgCodapiKey").value = cfg.codapiApiKey || "";
      }
    });
  }
  const saveCfgBtn = document.getElementById("cfgSaveCompilerBtn");
  if (saveCfgBtn) {
    saveCfgBtn.addEventListener("click", () => {
      const cfg = PBrainCompiler.getConfig();
      PBrainCompiler.saveConfig({
        ...cfg,
        judge0Url: document.getElementById("cfgJudgeUrl").value.trim(),
        rapidApiKey: document.getElementById("cfgRapidKey").value.trim(),
        codapiApiKey: document.getElementById("cfgCodapiKey").value.trim()
      });
      document.getElementById("compilerSettingsMsg").textContent = "✓ Compiler API settings saved in browser.";
    });
  }

  // Profile, Sign-In / Sign-Out, Storage Cache Clear & SHA-256 Verified Export / Import
  document.getElementById("editProfileBtn").addEventListener("click", () => {
    const n = prompt("Enter developer name:", appState.studentName);
    if (n && n.trim()) appState.studentName = n.trim();
    const em = prompt("Enter developer email:", appState.studentEmail || "student@pbrain.dev");
    if (em && em.trim()) appState.studentEmail = em.trim();
    saveAppState(); renderProgressAndProfile();
  });
  const signInBtn = document.getElementById("signInSubmitBtn");
  if (signInBtn) {
    signInBtn.addEventListener("click", () => {
      const n = document.getElementById("signInNameInput")?.value.trim();
      const em = document.getElementById("signInEmailInput")?.value.trim();
      if (n) appState.studentName = n;
      if (em) appState.studentEmail = em;
      appState.isLoggedIn = true;
      recordActivity(`Signed in as ${appState.studentName}`);
      renderProgressAndProfile();
    });
  }
  const guestBtn = document.getElementById("continueGuestBtn");
  if (guestBtn) {
    guestBtn.addEventListener("click", () => {
      appState.isLoggedIn = true;
      saveAppState();
      renderProgressAndProfile();
    });
  }
  const logoutBtn = document.getElementById("logoutProfileBtn");
  if (logoutBtn) {
    logoutBtn.addEventListener("click", () => {
      appState.isLoggedIn = false;
      const ni = document.getElementById("signInNameInput");
      const ei = document.getElementById("signInEmailInput");
      if (ni) ni.value = appState.studentName;
      if (ei) ei.value = appState.studentEmail || "student@pbrain.dev";
      saveAppState();
      renderProgressAndProfile();
    });
  }
  document.getElementById("toggleDarkModeBtn").addEventListener("click", () => { appState.darkMode = !appState.darkMode; saveAppState(); renderProgressAndProfile(); });
  const darkOutBtn = document.getElementById("toggleDarkModeSignedOutBtn");
  if (darkOutBtn) darkOutBtn.addEventListener("click", () => { appState.darkMode = !appState.darkMode; saveAppState(); renderProgressAndProfile(); });
  document.getElementById("toggleDefaultLangBtn").addEventListener("click", () => { appState.defaultLang = appState.defaultLang === "java" ? "python" : "java"; saveAppState(); renderProgressAndProfile(); });
  document.getElementById("clearCacheBtn").addEventListener("click", () => {
    PBrainDataLoader.clearCache();
    renderProgressAndProfile();
    document.getElementById("backupStatusMsg").textContent = "Cleared in-memory dataset cache.";
  });
  document.getElementById("exportBackupBtn").addEventListener("click", async () => {
    const payload = { ...appState, historyStack: [] };
    const canonical = JSON.stringify(payload);
    const sha256 = await sha256Hex(canonical);
    const envelope = { format: "pbrain-backup-v1", exportedAt: new Date().toISOString(), sha256, payload };
    const blob = new Blob([JSON.stringify(envelope, null, 2)], { type: "application/json" });
    const a = document.createElement("a");
    a.href = URL.createObjectURL(blob);
    a.download = "pbrain-verified-backup.json";
    a.click();
    document.getElementById("backupStatusMsg").textContent = `✓ Exported SHA-256 verified backup (${sha256.slice(0, 12)}...).`;
  });
  document.getElementById("importBackupInput").addEventListener("change", async (e) => {
    const file = e.target.files && e.target.files[0];
    const msg = document.getElementById("backupStatusMsg");
    if (!file) return;
    try {
      const parsed = JSON.parse(await file.text());
      if (parsed.format !== "pbrain-backup-v1" || !parsed.payload || !parsed.sha256) {
        msg.style.color = "#e11d48";
        msg.textContent = "Rejected: File is not a valid SHA-256 signed pbrain-backup-v1 envelope.";
        return;
      }
      const computed = await sha256Hex(JSON.stringify(parsed.payload));
      if (computed !== parsed.sha256) {
        msg.style.color = "#e11d48";
        msg.textContent = "Rejected: SHA-256 checksum mismatch! Backup file was modified or corrupted.";
        return;
      }
      appState = { ...defaultAppState, ...parsed.payload, historyStack: [] };
      saveAppState();
      renderHomePage(); renderLearnPage(); renderProgressAndProfile();
      msg.style.color = "#059669";
      msg.textContent = `✓ Verified SHA-256 (${computed.slice(0, 12)}...) and restored PBrain progress!`;
    } catch (err) {
      msg.style.color = "#e11d48";
      msg.textContent = `Import error: ${err.message}`;
    } finally { e.target.value = ""; }
  });
  document.getElementById("resetProgressBtn").addEventListener("click", () => {
    appState = { ...defaultAppState, darkMode: appState.darkMode, studentName: appState.studentName };
    saveAppState(); renderHomePage(); renderLearnPage(); renderProgressAndProfile();
  });

  const closeModal = () => document.getElementById("exportModal").classList.remove("open");
  document.getElementById("closeModalBtn").addEventListener("click", closeModal);
  document.getElementById("closeModalFooterBtn").addEventListener("click", closeModal);
  document.getElementById("exportModal").addEventListener("click", e => { if (e.target.id === "exportModal") closeModal(); });

  document.body.classList.toggle("dark", !!appState.darkMode);
  renderHomePage(); renderLearnPage(); loadCompilerPreset(0); renderAlgoVisualLab(); renderProgressAndProfile();
  const hashPage = location.hash ? location.hash.slice(1) : "";
  navigateTo(PAGE_META[hashPage] ? hashPage : (appState.currentPage || "home"), false);
});
