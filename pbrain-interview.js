// PBrain Campus Interview Zone — 25 Categories x 50 Verified MCQs (1,250 Questions)
const PBrainInterview = (() => {
  const STORAGE_KEY = "pbrain_interview_progress_v1";
  const LETTERS = ["A", "B", "C", "D"];
  const GROUP_TABS = [
    { id: "all", label: "All Categories", count: 25 },
    { id: "languages", label: "Programming Languages", count: 10 },
    { id: "technical", label: "Technical Subjects", count: 8 },
    { id: "placement", label: "Placement Prep", count: 7 }
  ];

  const CATEGORY_META_LIST = [
    { id: "c_prog", title: "C Programming", short: "C", group: "languages", icon: "C", accent: "#2563EB", keywords: "c programming pointers memory structs" },
    { id: "cpp_prog", title: "C++ Programming", short: "C++", group: "languages", icon: "C++", accent: "#7C3AED", keywords: "cpp c++ oop stl templates smart pointers" },
    { id: "java_prog", title: "Java Programming", short: "Java", group: "languages", icon: "☕", accent: "#D97706", keywords: "java jvm collections streams concurrency" },
    { id: "python_prog", title: "Python Programming", short: "Python", group: "languages", icon: "🐍", accent: "#059669", keywords: "python decorators generators gil comprehensions" },
    { id: "r_prog", title: "R Programming", short: "R", group: "languages", icon: "📊", accent: "#0284C7", keywords: "r programming dataframes factors apply ggplot2 statistics" },
    { id: "javascript", title: "JavaScript", short: "JS", group: "languages", icon: "JS", accent: "#CA8A04", keywords: "javascript es6 closures promises event loop async" },
    { id: "html", title: "HTML", short: "HTML", group: "languages", icon: "<>", accent: "#E11D48", keywords: "html html5 semantic aria forms dom" },
    { id: "css", title: "CSS", short: "CSS", group: "languages", icon: "🎨", accent: "#0284C7", keywords: "css css3 flexbox grid specificity animations" },
    { id: "sql", title: "SQL", short: "SQL", group: "languages", icon: "🗄️", accent: "#0F766E", keywords: "sql joins window functions group by subqueries" },
    { id: "dbms", title: "DBMS", short: "DBMS", group: "languages", icon: "🏛️", accent: "#4F46E5", keywords: "dbms acid normalization b-tree transactions locking" },
    { id: "dsa", title: "Data Structures & Algorithms", short: "DSA", group: "technical", icon: "🧩", accent: "#4F46E5", keywords: "dsa trees graphs dp sorting stacks queues complexity" },
    { id: "operating_systems", title: "Operating Systems", short: "OS", group: "technical", icon: "⚙️", accent: "#2563EB", keywords: "os operating systems scheduling deadlock paging threads" },
    { id: "computer_networks", title: "Computer Networks", short: "CN", group: "technical", icon: "🌐", accent: "#0284C7", keywords: "cn computer networks tcp ip osi dns http tls routing" },
    { id: "linux", title: "Linux", short: "Linux", group: "technical", icon: "🐧", accent: "#0F766E", keywords: "linux bash permissions grep awk systemd processes" },
    { id: "data_science", title: "Data Science", short: "Data Sci", group: "technical", icon: "📈", accent: "#059669", keywords: "data science eda statistics feature engineering pandas" },
    { id: "ai", title: "Artificial Intelligence", short: "AI", group: "technical", icon: "🧠", accent: "#D97706", keywords: "ai artificial intelligence search heuristics agents nlp llm" },
    { id: "machine_learning", title: "Machine Learning", short: "ML", group: "technical", icon: "🤖", accent: "#E11D48", keywords: "ml machine learning regression trees boosting bias variance" },
    { id: "cyber_security", title: "Cyber Security", short: "Cyber Sec", group: "technical", icon: "🛡️", accent: "#0F766E", keywords: "cyber security cryptography owasp tls zero trust auth" },
    { id: "aptitude", title: "Aptitude", short: "Aptitude", group: "placement", icon: "🧮", accent: "#EA580C", keywords: "aptitude percentages ratio work speed probability" },
    { id: "logical_reasoning", title: "Logical Reasoning", short: "Logical", group: "placement", icon: "🧠", accent: "#7C3AED", keywords: "logical reasoning syllogism puzzles blood relations series" },
    { id: "quantitative_ability", title: "Quantitative Ability", short: "Quant", group: "placement", icon: "📐", accent: "#2563EB", keywords: "quantitative aptitude algebra geometry permutation mensuration" },
    { id: "verbal_ability", title: "Verbal Ability", short: "Verbal", group: "placement", icon: "✍️", accent: "#059669", keywords: "verbal ability grammar comprehension synonyms sentence correction" },
    { id: "technical_interview", title: "Technical Interview", short: "Tech Round", group: "placement", icon: "💻", accent: "#4F46E5", keywords: "technical interview system design architecture debugging oop api" },
    { id: "hr_interview", title: "HR Interview", short: "HR Round", group: "placement", icon: "🤝", accent: "#DB2777", keywords: "hr interview behavioral star teamwork leadership strengths" },
    { id: "company_prep", title: "Company Interview Preparation", short: "Company Prep", group: "placement", icon: "🏢", accent: "#0F766E", keywords: "company interview preparation placement rounds coding hr resume" }
  ];

  const CATEGORY_ALIASES = {
    c: "c_prog",
    c_prog: "c_prog",
    cpp: "cpp_prog",
    "c++": "cpp_prog",
    cpp_prog: "cpp_prog",
    java: "java_prog",
    java_prog: "java_prog",
    python: "python_prog",
    python_prog: "python_prog",
    r: "r_prog",
    r_prog: "r_prog",
    r_programming: "r_prog",
    js: "javascript",
    javascript: "javascript",
    html: "html",
    html5: "html",
    css: "css",
    css3: "css",
    sql: "sql",
    dbms: "dbms",
    dsa: "dsa",
    os: "operating_systems",
    operating_systems: "operating_systems",
    cn: "computer_networks",
    networks: "computer_networks",
    computer_networks: "computer_networks",
    linux: "linux",
    ds: "data_science",
    data_science: "data_science",
    ai: "ai",
    ml: "machine_learning",
    machine_learning: "machine_learning",
    cyber: "cyber_security",
    cyber_security: "cyber_security",
    aptitude: "aptitude",
    logical: "logical_reasoning",
    logical_reasoning: "logical_reasoning",
    quant: "quantitative_ability",
    quantitative: "quantitative_ability",
    quantitative_aptitude: "quantitative_ability",
    quantitative_ability: "quantitative_ability",
    verbal: "verbal_ability",
    verbal_ability: "verbal_ability",
    technical_interview: "technical_interview",
    technical_mcq: "technical_interview",
    hr_interview: "hr_interview",
    hr_mcq: "hr_interview",
    company: "company_prep",
    company_prep: "company_prep"
  };

  function resolveCategoryId(raw) {
    if (!raw) return null;
    const key = String(raw).trim().toLowerCase().replace(/[\s-]+/g, "_");
    if (CATEGORY_ALIASES[key]) return CATEGORY_ALIASES[key];
    const direct = CATEGORY_META_LIST.find(c => c.id === key);
    return direct ? direct.id : null;
  }

  function getCategoryMetaList() {
    return CATEGORY_META_LIST.slice();
  }

  let bank = null;
  let loadErr = null;
  let loadingPromise = null;

  // View / Session State
  let selectedGroup = "all";
  let searchQ = "";
  let difficultyFilter = "ALL";
  let session = null; // { key, title, catId, mode, topicFilter, diffFilter, searchQuery, ids, index, answers, completed, reviewFilter, startedAt }
  let pendingOpen = null;
  let activeScope = null;
  let hostRef = null;

  function syncScope() {
    const scope = getUserScope();
    if (activeScope !== null && activeScope !== scope) {
      session = null;
    }
    activeScope = scope;
    return scope;
  }

  function esc(val) {
    if (typeof escapeHtml === "function") return escapeHtml(val);
    return String(val == null ? "" : val)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function getUserScope() {
    if (typeof appState !== "undefined" && appState && appState.firebaseUid) {
      return `uid:${String(appState.firebaseUid)}`;
    }
    return "local";
  }

  function readStore() {
    try {
      const raw = typeof localStorage !== "undefined" ? localStorage.getItem(STORAGE_KEY) : null;
      const parsed = raw ? JSON.parse(raw) : {};
      return parsed && typeof parsed === "object" ? parsed : {};
    } catch (_) {
      return {};
    }
  }

  function writeStore(fullStore) {
    try {
      if (typeof localStorage !== "undefined") {
        localStorage.setItem(STORAGE_KEY, JSON.stringify(fullStore));
      }
    } catch (_) {}
  }

  function getScopeState() {
    const scope = getUserScope();
    const store = readStore();
    const cur = store[scope];
    if (cur && typeof cur === "object") {
      return {
        answersByCat: cur.answersByCat && typeof cur.answersByCat === "object" ? cur.answersByCat : {},
        sessionsByKey: cur.sessionsByKey && typeof cur.sessionsByKey === "object" ? cur.sessionsByKey : {},
        lastActive: cur.lastActive || null
      };
    }
    return { answersByCat: {}, sessionsByKey: {}, lastActive: null };
  }

  function saveScopeState(updater) {
    const scope = getUserScope();
    const store = readStore();
    const prev = getScopeState();
    store[scope] = updater(prev);
    writeStore(store);
    return store[scope];
  }

  async function ensureLoaded() {
    if (bank) return bank;
    if (loadingPromise) return loadingPromise;
    loadingPromise = PBrainDataLoader.loadInterviewBank()
      .then(res => {
        bank = res;
        loadErr = null;
        return bank;
      })
      .catch(err => {
        loadErr = (err && err.message) || "Failed to load Campus Interview question bank.";
        loadingPromise = null;
        throw err;
      });
    return loadingPromise;
  }

  function getQuestionById(qId) {
    if (!bank) return null;
    if (!bank._byId) {
      bank._byId = new Map();
      bank.questions.forEach(q => bank._byId.set(q.id, q));
    }
    return bank._byId.get(qId) || null;
  }

  function getCategoryById(catId) {
    if (!bank) return null;
    return bank.categories.find(c => c.id === catId) || null;
  }

  function shuffleArray(arr) {
    const copy = [...arr];
    for (let i = copy.length - 1; i > 0; i--) {
      const j = Math.floor(Math.random() * (i + 1));
      const tmp = copy[i];
      copy[i] = copy[j];
      copy[j] = tmp;
    }
    return copy;
  }

  function matchesFilters(q, qText, diff) {
    if (diff && diff !== "ALL" && String(q.difficulty || "").toUpperCase() !== diff) return false;
    if (!qText) return true;
    const hay = `${q.question} ${q.topic} ${q.explanation} ${q.category}`.toLowerCase();
    return hay.includes(qText);
  }

  function looksLikeCodeLine(line) {
    const s = String(line || "");
    if (!s.trim()) return false;
    if (/^\s{2,}\S/.test(s)) return true;
    if (/^\s*[a-zA-Z_]\w*\s*(?:\+=|-=|\*=|\/=|=)\s*\S/.test(s)) return true;
    return /[;{}]|#include\b|int\s+main|def\s+\w+\(|class\s+\w+|function\s+\w+|const\s+\w+\s*=|let\s+\w+\s*=|var\s+\w+\s*=|console\.log|System\.out|printf?\(|SELECT\s+.+\s+FROM|CREATE\s+TABLE|<-|\|>|=>|<\/?[a-zA-Z][\w-]*[^>]*>/.test(s);
  }

  function formatQuestionHtml(raw, catId) {
    const lines = String(raw || "").split("\n");
    if (lines.length <= 1) return `<div class="iv-q-prompt">${esc(raw)}</div>`;
    const isCodeCat = ["c_prog", "cpp_prog", "java_prog", "python_prog", "r_prog", "javascript", "html", "css", "sql"].includes(catId);
    let html = "";
    let codeBuf = [];
    const flushCode = () => {
      if (codeBuf.length) {
        html += `<pre class="iv-code-block"><code>${esc(codeBuf.join("\n"))}</code></pre>`;
        codeBuf = [];
      }
    };
    lines.forEach((line, idx) => {
      if (idx > 0 && ((isCodeCat && (line.trim() || codeBuf.length > 0)) || looksLikeCodeLine(line) || (codeBuf.length > 0 && line.trim() === ""))) {
        codeBuf.push(line);
      } else {
        flushCode();
        if (line.trim()) {
          html += `<div class="${idx === 0 ? "iv-q-prompt" : "iv-q-subline"}">${esc(line)}</div>`;
        }
      }
    });
    flushCode();
    return html;
  }

  function getCategoryStats(catId, scopeState) {
    const qs = (bank && bank.byCategory && bank.byCategory[catId]) || [];
    const catAnswers = (scopeState.answersByCat && scopeState.answersByCat[catId]) || {};
    let solved = 0;
    let correct = 0;
    if (qs.length) {
      qs.forEach(q => {
        if (Object.prototype.hasOwnProperty.call(catAnswers, q.id)) {
          solved++;
          if (catAnswers[q.id] === q.correctIndex) correct++;
        }
      });
    } else {
      solved = Object.keys(catAnswers).length;
    }
    const total = qs.length || 50;
    const pct = total ? Math.round((solved / total) * 100) : 0;
    const accuracy = qs.length && solved ? Math.round((correct / solved) * 100) : 0;
    return { total, solved, correct, pct, accuracy };
  }

  function getCategorySummary(catId) {
    const resolved = resolveCategoryId(catId) || catId;
    return getCategoryStats(resolved, getScopeState());
  }

  function getOverallStats(scopeState) {
    const cats = (bank && bank.categories) || [];
    let totalQuestions = 0;
    let totalSolved = 0;
    let totalCorrect = 0;
    let completedCategories = 0;
    cats.forEach(c => {
      const st = getCategoryStats(c.id, scopeState);
      totalQuestions += st.total;
      totalSolved += st.solved;
      totalCorrect += st.correct;
      if (st.total > 0 && st.solved >= st.total) completedCategories++;
    });
    const accuracy = totalSolved ? Math.round((totalCorrect / totalSolved) * 100) : 0;
    return { totalCategories: cats.length, totalQuestions, totalSolved, totalCorrect, completedCategories, accuracy };
  }

  function persistCurrentSession() {
    if (!session) return;
    saveScopeState(prev => {
      const nextSessions = { ...prev.sessionsByKey };
      nextSessions[session.key] = {
        key: session.key,
        title: session.title,
        catId: session.catId,
        mode: session.mode,
        topicFilter: session.topicFilter || "ALL",
        diffFilter: session.diffFilter || "ALL",
        searchQuery: session.searchQuery || "",
        ids: session.ids,
        index: session.index,
        answers: session.answers,
        completed: !!session.completed,
        updatedAt: Date.now()
      };
      return {
        ...prev,
        sessionsByKey: nextSessions,
        lastActive: { key: session.key, catId: session.catId, title: session.title, mode: session.mode, updatedAt: Date.now() }
      };
    });
  }

  function syncProfileScore(catId, title, ids, answers, incrementAttempt) {
    if (typeof PBrainProfile === "undefined" || !PBrainProfile.recordSavedQuizAttempt) return;
    const list = (ids || []).map(getQuestionById).filter(Boolean);
    if (!list.length) return;
    let correct = 0;
    let answered = 0;
    list.forEach(q => {
      if (Object.prototype.hasOwnProperty.call(answers, q.id)) {
        answered++;
        if (answers[q.id] === q.correctIndex) correct++;
      }
    });
    if (!answered) return;
    const pct = Math.round((correct / list.length) * 100);
    PBrainProfile.recordSavedQuizAttempt({
      targetType: "CAMPUS_INTERVIEW",
      targetId: catId || "mock_interview",
      roadmapPathId: null,
      title: `Interview: ${title || catId || "Mock Test"}`,
      correctAnswers: correct,
      totalQuestions: list.length,
      scorePercent: pct,
      incrementAttempt: !!incrementAttempt
    });
  }

  function buildSessionFromSaved(saved) {
    if (!saved || !Array.isArray(saved.ids) || !saved.ids.length) return null;
    const validIds = saved.ids.filter(id => !!getQuestionById(id));
    if (!validIds.length) return null;
    return {
      key: saved.key,
      title: saved.title,
      catId: saved.catId || null,
        mode: saved.mode || "all",
      topicFilter: saved.topicFilter || "ALL",
      diffFilter: saved.diffFilter || "ALL",
      searchQuery: saved.searchQuery || "",
      ids: validIds,
      index: Math.max(0, Math.min(validIds.length - 1, Number(saved.index) || 0)),
      answers: saved.answers && typeof saved.answers === "object" ? { ...saved.answers } : {},
      completed: !!saved.completed,
      reviewFilter: "all",
      startedAt: saved.updatedAt || Date.now()
    };
  }

  function openCategory(rawCatId, opts = {}) {
    syncScope();
    const catId = resolveCategoryId(rawCatId) || rawCatId;
    if (!bank) {
      pendingOpen = { catId, opts };
      render();
      return;
    }
    const cat = getCategoryById(catId);
    if (!cat) return;
    selectedGroup = cat.group || selectedGroup;
    const scopeState = getScopeState();
    const mode = opts.mode || "all";
    const pool = (bank.byCategory && bank.byCategory[catId]) || [];
    const sessKey = mode === "random" ? `cat_rand_${catId}` : `cat_${catId}`;

    if (mode === "resume") {
      const saved = scopeState.sessionsByKey[sessKey] || scopeState.sessionsByKey[`cat_${catId}`];
      const restored = buildSessionFromSaved(saved);
      if (restored && !restored.completed) {
        session = restored;
        scrollTop();
        render();
        syncHash(true);
        return;
      }
      const catAnswers = scopeState.answersByCat[catId] || {};
      const firstUnanswered = pool.findIndex(q => !Object.prototype.hasOwnProperty.call(catAnswers, q.id));
      session = {
        key: `cat_${catId}`,
        title: cat.title,
        catId,
        mode: "resume",
        topicFilter: "ALL",
        diffFilter: "ALL",
        searchQuery: "",
        ids: pool.map(q => q.id),
        index: firstUnanswered >= 0 ? firstUnanswered : 0,
        answers: { ...catAnswers },
        completed: firstUnanswered < 0 && pool.length > 0 && Object.keys(catAnswers).length >= pool.length,
        reviewFilter: "all",
        startedAt: Date.now()
      };
      persistCurrentSession();
      scrollTop();
      render();
      syncHash(true);
      return;
    }

    let filtered = pool;
    const topicFilter = opts.topic || "ALL";
    const diffFilter = opts.difficulty || (opts.useSearch ? difficultyFilter : "ALL") || "ALL";
    const sessionQuery = opts.useSearch && searchQ.trim() ? searchQ.trim() : "";
    if (topicFilter !== "ALL") filtered = filtered.filter(q => q.topic === topicFilter);
    if (diffFilter !== "ALL") filtered = filtered.filter(q => q.difficulty === diffFilter);
    if (sessionQuery) {
      const low = sessionQuery.toLowerCase();
      filtered = filtered.filter(q => matchesFilters(q, low, "ALL"));
    }
    if (!filtered.length) filtered = pool;

    const picked = mode === "random" ? shuffleArray(filtered).slice(0, Math.min(15, filtered.length)) : filtered;
    session = {
      key: sessKey,
      title: cat.title,
      catId,
      mode: mode === "random" ? "random" : (topicFilter !== "ALL" ? "topic" : "all"),
      topicFilter,
      diffFilter,
      searchQuery: sessionQuery,
      ids: picked.map(q => q.id),
      index: 0,
      answers: {},
      completed: false,
      reviewFilter: "all",
      startedAt: Date.now()
    };
    persistCurrentSession();
    scrollTop();
    render();
    syncHash(true);
  }

  function startMode(mode, catId) {
    syncScope();
    if (!bank) {
      ensureLoaded().then(() => startMode(mode, catId)).catch(() => render());
      return;
    }
    if (catId) {
      openCategory(catId, { mode });
      return;
    }
    const scopeState = getScopeState();
    if (mode === "resume") {
      const last = scopeState.lastActive;
      if (last && last.key && scopeState.sessionsByKey[last.key]) {
        const restored = buildSessionFromSaved(scopeState.sessionsByKey[last.key]);
        if (restored) {
          session = restored;
          scrollTop();
          render();
          syncHash(true);
          return;
        }
      }
      const firstCat = bank.categories.find(c => {
        const st = getCategoryStats(c.id, scopeState);
        return st.solved > 0 && st.solved < st.total;
      });
      if (firstCat) {
        openCategory(firstCat.id, { mode: "resume" });
        return;
      }
    }

    if (mode === "filtered") {
      const qLow = searchQ.trim().toLowerCase();
      const matchingCats = selectedGroup === "all"
        ? new Set(bank.categories.map(c => c.id))
        : new Set(bank.categories.filter(c => c.group === selectedGroup).map(c => c.id));
      const matched = bank.questions.filter(q => matchingCats.has(q.category) && matchesFilters(q, qLow, difficultyFilter));
      if (!matched.length) return;
      session = {
        key: "global_filtered",
        title: "Filtered Practice Set",
        catId: null,
        mode: "filtered",
        topicFilter: "ALL",
        diffFilter: difficultyFilter,
        ids: matched.map(q => q.id),
        index: 0,
        answers: {},
        completed: false,
        reviewFilter: "all",
        startedAt: Date.now()
      };
      persistCurrentSession();
      scrollTop();
      render();
      syncHash(true);
      return;
    }

    if (mode === "mock") {
      const langs = shuffleArray(bank.questions.filter(q => getCategoryById(q.category)?.group === "languages")).slice(0, 9);
      const tech = shuffleArray(bank.questions.filter(q => getCategoryById(q.category)?.group === "technical")).slice(0, 8);
      const place = shuffleArray(bank.questions.filter(q => getCategoryById(q.category)?.group === "placement")).slice(0, 8);
      const picked = shuffleArray([...langs, ...tech, ...place]);
      session = {
        key: "global_mock",
        title: "Full Campus Mock Interview Test",
        catId: null,
        mode: "mock",
        topicFilter: "ALL",
        diffFilter: "ALL",
        ids: picked.map(q => q.id),
        index: 0,
        answers: {},
        completed: false,
        reviewFilter: "all",
        startedAt: Date.now()
      };
      persistCurrentSession();
      scrollTop();
      render();
      syncHash(true);
      return;
    }

    // Random Practice (20 questions across current group or full bank)
    const allowedCats = selectedGroup === "all"
      ? bank.categories
      : bank.categories.filter(c => c.group === selectedGroup);
    const catSet = new Set(allowedCats.map(c => c.id));
    const pool = bank.questions.filter(q => catSet.has(q.category) && matchesFilters(q, "", difficultyFilter));
    const picked = shuffleArray(pool.length ? pool : bank.questions).slice(0, 20);
    session = {
      key: "global_random",
      title: selectedGroup === "all" ? "Random Mixed Practice (20 Qs)" : "Random Group Practice (20 Qs)",
      catId: null,
      mode: "random",
      topicFilter: "ALL",
      diffFilter: difficultyFilter,
      ids: picked.map(q => q.id),
      index: 0,
      answers: {},
      completed: false,
      reviewFilter: "all",
      startedAt: Date.now()
    };
    persistCurrentSession();
    scrollTop();
    render();
    syncHash(true);
  }

  function applySessionFilters(topic, diff, sQuery) {
    if (!session || !bank) return;
    const pool = session.catId
      ? (bank.byCategory[session.catId] || [])
      : bank.questions;
    const nextTopic = topic != null ? topic : (session.topicFilter || "ALL");
    let nextDiff = diff != null ? diff : (session.diffFilter || "ALL");
    const nextSearch = sQuery != null ? String(sQuery) : (session.searchQuery || "");
    const qLow = nextSearch.trim().toLowerCase();
    let filtered = pool.filter(q =>
      (nextTopic === "ALL" || q.topic === nextTopic) &&
      matchesFilters(q, qLow, nextDiff)
    );
    if (topic != null && nextTopic !== "ALL" && filtered.length === 0 && nextDiff !== "ALL") {
      const fallback = pool.filter(q =>
        q.topic === nextTopic && matchesFilters(q, qLow, "ALL")
      );
      if (fallback.length > 0) {
        nextDiff = "ALL";
        filtered = fallback;
      }
    }
    session.topicFilter = nextTopic;
    session.diffFilter = nextDiff;
    session.searchQuery = nextSearch;
    session.mode = (nextTopic !== "ALL" || nextDiff !== "ALL" || qLow) ? "filtered" : (session.catId ? "all" : session.mode);
    session.ids = filtered.map(q => q.id);
    session.index = 0;
    session.completed = false;
    persistCurrentSession();
    render();
  }

  function clearSessionFilters() {
    applySessionFilters("ALL", "ALL", "");
  }

  function openGroup(g) {
    selectedGroup = ["all", "languages", "technical", "placement"].includes(g) ? g : "all";
    session = null;
    scrollTop();
    render();
    syncHash(true);
  }

  function selectOption(optIdx) {
    if (!session || session.completed || !bank) return;
    const qId = session.ids[session.index];
    const q = getQuestionById(qId);
    if (!q || !Array.isArray(q.options) || optIdx < 0 || optIdx >= q.options.length) return;
    // Lock already answered question in this session to prevent accidental double submission
    if (Object.prototype.hasOwnProperty.call(session.answers, qId)) return;

    session.answers[qId] = optIdx;
    const isCorrect = optIdx === q.correctIndex;

    // Record permanent category mastery
    saveScopeState(prev => {
      const catAnswers = { ...(prev.answersByCat[q.category] || {}) };
      catAnswers[q.id] = optIdx;
      return {
        ...prev,
        answersByCat: { ...prev.answersByCat, [q.category]: catAnswers }
      };
    });
    persistCurrentSession();

    if (typeof recordActivity === "function" && Object.keys(session.answers).length === 1) {
      recordActivity(`Started ${session.title} MCQ Practice`);
    }
    if (isCorrect && typeof PBrainProfile !== "undefined" && PBrainProfile.recordPracticeSolved) {
      PBrainProfile.recordPracticeSolved(`iv_${q.id}`, `${session.title}: ${q.topic}`, q.category);
    }

    render();
  }

  function prevQuestion() {
    if (!session || session.index <= 0) return;
    session.index -= 1;
    persistCurrentSession();
    scrollTop();
    render();
  }

  function nextQuestion() {
    if (!session) return;
    if (session.index < session.ids.length - 1) {
      session.index += 1;
      persistCurrentSession();
      scrollTop();
      render();
    } else {
      finishSession();
    }
  }

  function jumpTo(idx) {
    if (!session || idx < 0 || idx >= session.ids.length) return;
    session.completed = false;
    session.index = idx;
    persistCurrentSession();
    scrollTop();
    render();
  }

  function shuffleCurrentSession() {
    if (!session) return;
    session.ids = shuffleArray(session.ids);
    session.index = 0;
    session.completed = false;
    persistCurrentSession();
    render();
  }

  function finishSession() {
    if (!session) return;
    session.completed = true;
    session.reviewFilter = "all";
    persistCurrentSession();
    syncProfileScore(session.catId || session.key, session.title, session.ids, session.answers, true);
    if (typeof recordActivity === "function") {
      const stats = computeSessionStats();
      recordActivity(`Completed ${session.title} (${stats.correct}/${stats.total} • ${stats.pct}%)`);
    }
    scrollTop();
    render();
  }

  function retrySession() {
    if (!session) return;
    session.answers = {};
    session.index = 0;
    session.completed = false;
    session.reviewFilter = "all";
    if (session.mode === "random" || session.mode === "mock") {
      session.ids = shuffleArray(session.ids);
    }
    persistCurrentSession();
    scrollTop();
    render();
  }

  function closeSession() {
    session = null;
    scrollTop();
    render();
    syncHash("back");
  }

  function resetCategoryProgress(catId) {
    saveScopeState(prev => {
      const nextAnswers = { ...prev.answersByCat };
      delete nextAnswers[catId];
      const nextSessions = { ...prev.sessionsByKey };
      delete nextSessions[`cat_${catId}`];
      delete nextSessions[`cat_rand_${catId}`];
      return { ...prev, answersByCat: nextAnswers, sessionsByKey: nextSessions };
    });
    if (session && session.catId === catId) {
      session.answers = {};
      session.index = 0;
      session.completed = false;
    }
    render();
  }

  function computeSessionStats() {
    if (!session) return { total: 0, answered: 0, correct: 0, wrong: 0, pct: 0, accuracy: 0 };
    const total = session.ids.length;
    let answered = 0;
    let correct = 0;
    session.ids.forEach(id => {
      if (Object.prototype.hasOwnProperty.call(session.answers, id)) {
        answered++;
        const q = getQuestionById(id);
        if (q && session.answers[id] === q.correctIndex) correct++;
      }
    });
    const wrong = answered - correct;
    const pct = total ? Math.round((correct / total) * 100) : 0;
    const accuracy = answered ? Math.round((correct / answered) * 100) : 0;
    return { total, answered, correct, wrong, pct, accuracy };
  }

  function scrollTop() {
    const vp = typeof document !== "undefined" ? document.getElementById("mainViewport") : null;
    if (vp) vp.scrollTop = 0;
  }

  function syncHash(mode = false) {
    if (typeof window === "undefined") return;
    if (mode === "back" && typeof window.syncPBrainUrlHashBackOrReplace === "function") {
      window.syncPBrainUrlHashBackOrReplace();
    } else if (mode === true && typeof window.syncPBrainUrlHashPush === "function") {
      window.syncPBrainUrlHashPush();
    } else if (typeof window.syncPBrainUrlHash === "function") {
      window.syncPBrainUrlHash();
    }
  }

  function renderDirectory(host) {
    const scopeState = getScopeState();
    const overall = getOverallStats(scopeState);
    const qLow = searchQ.trim().toLowerCase();
    const hasFilter = !!qLow || difficultyFilter !== "ALL";

    const visibleCats = bank.categories.filter(c => selectedGroup === "all" || c.group === selectedGroup);
    const visibleCatIds = new Set(visibleCats.map(c => c.id));
    const filteredGlobalMatches = hasFilter
      ? bank.questions.filter(q => visibleCatIds.has(q.category) && matchesFilters(q, qLow, difficultyFilter))
      : [];

    const hasResumable = !!(
      (scopeState.lastActive && scopeState.lastActive.key && scopeState.sessionsByKey[scopeState.lastActive.key]) ||
      bank.categories.some(c => {
        const st = getCategoryStats(c.id, scopeState);
        return st.solved > 0 && st.solved < st.total;
      })
    );

    host.innerHTML = `
      <div class="iv-hero-card">
        <div class="iv-hero-top">
          <div>
            <div class="iv-hero-kicker">CAMPUS PLACEMENT QUESTION BANK</div>
            <h2 class="iv-hero-title">Master ${overall.totalQuestions.toLocaleString()} Verified Interview MCQs</h2>
            <p class="iv-hero-sub">${overall.totalCategories} curated categories across Programming Languages, Core CS Subjects &amp; Placement Aptitude — every question includes instant evaluation and clear explanations.</p>
          </div>
          <div class="iv-hero-metrics">
            <div class="iv-metric-pill"><strong>${overall.totalSolved}</strong><span>Solved</span></div>
            <div class="iv-metric-pill"><strong>${overall.accuracy}%</strong><span>Accuracy</span></div>
            <div class="iv-metric-pill"><strong>${overall.completedCategories}/${overall.totalCategories}</strong><span>Completed</span></div>
          </div>
        </div>
        <div class="iv-quick-actions">
          <button class="btn btn-primary iv-touch-btn" data-testid="iv_random_practice_btn" onclick="PBrainInterview.startMode('random')" type="button">🎲 Random Practice (20 Qs)</button>
          <button class="btn btn-outline iv-touch-btn" data-testid="iv_mock_test_btn" onclick="PBrainInterview.startMode('mock')" type="button">⏱️ Mock Interview Test (25 Qs)</button>
          ${hasResumable ? `<button class="btn btn-emerald iv-touch-btn" data-testid="iv_resume_btn" onclick="PBrainInterview.startMode('resume')" type="button">▶ Resume Practice</button>` : ""}
        </div>
      </div>

      <div class="iv-filter-card">
        <div class="iv-group-tabs" role="tablist" aria-label="Category Groups">
          ${GROUP_TABS.map(g => `
            <button class="iv-group-btn ${selectedGroup === g.id ? "active" : ""}" data-testid="iv_group_${g.id}" onclick="PBrainInterview.setGroup('${g.id}')" type="button">
              ${esc(g.label)} <span class="iv-count-tag">${g.count}</span>
            </button>`).join("")}
        </div>
        <div class="iv-search-row">
          <input class="search-input iv-search-input" id="ivBankSearchInput" value="${esc(searchQ)}" placeholder="Search topics or questions across ${overall.totalQuestions.toLocaleString()} MCQs..." oninput="PBrainInterview.setSearch(this.value)" />
          <div class="iv-diff-row" role="group" aria-label="Difficulty Filter">
            ${["ALL", "BEGINNER", "INTERMEDIATE", "ADVANCED"].map(df => `
              <button class="iv-diff-btn ${difficultyFilter === df ? "active" : ""}" data-testid="iv_diff_${df.toLowerCase()}" onclick="PBrainInterview.setDifficulty('${df}')" type="button">${df}</button>
            `).join("")}
          </div>
        </div>
        ${hasFilter ? `
          <div class="iv-filter-summary">
            <span>Found <strong>${filteredGlobalMatches.length}</strong> matching question${filteredGlobalMatches.length === 1 ? "" : "s"} in selected categories</span>
            ${filteredGlobalMatches.length > 0 ? `<button class="btn btn-primary iv-touch-btn" data-testid="iv_practice_filtered_btn" onclick="PBrainInterview.startMode('filtered')" type="button">▶ Practice Matching (${filteredGlobalMatches.length} Qs)</button>` : ""}
          </div>` : ""}
      </div>

      <div class="iv-cat-grid" data-testid="iv_category_grid">
        ${visibleCats.map(cat => {
          const pool = bank.byCategory[cat.id] || [];
          const st = getCategoryStats(cat.id, scopeState);
          const matching = hasFilter ? pool.filter(q => matchesFilters(q, qLow, difficultyFilter)) : pool;
          if (hasFilter && !matching.length) return "";
          const topics = Array.from(new Set(pool.map(q => q.topic))).slice(0, 3);
          const hasSaved = !!(scopeState.sessionsByKey[`cat_${cat.id}`] && !scopeState.sessionsByKey[`cat_${cat.id}`].completed && Object.keys(scopeState.sessionsByKey[`cat_${cat.id}`].answers || {}).length > 0);
          return `
            <div class="iv-cat-card" data-testid="iv_cat_card_${esc(cat.id)}" style="--iv-accent:${esc(cat.accent || "#2563EB")};">
              <div class="iv-cat-head">
                <div class="iv-cat-icon-wrap">${esc(cat.icon || "📘")}</div>
                <div class="iv-cat-badges">
                  <span class="iv-badge-count">${hasFilter ? `${matching.length}/${st.total}` : `${st.total}`} Qs</span>
                  ${st.solved > 0 ? `<span class="iv-badge-acc">${st.accuracy}% acc</span>` : ""}
                </div>
              </div>
              <div class="iv-cat-title">${esc(cat.title)}</div>
              <div class="iv-cat-desc">${esc(cat.description || "")}</div>
              <div class="iv-topic-preview">
                ${topics.map(t => `<span class="iv-topic-mini">${esc(t)}</span>`).join("")}
              </div>
              <div class="iv-cat-progress-wrap">
                <div class="iv-cat-progress-label">
                  <span>Progress: ${st.solved} / ${st.total}</span>
                  <span>${st.pct}%</span>
                </div>
                <div class="iv-progress-track"><div class="iv-progress-fill" style="width:${st.pct}%;"></div></div>
              </div>
              <div class="iv-cat-actions">
                <button class="btn btn-primary iv-touch-btn" data-testid="iv_open_${esc(cat.id)}" onclick="PBrainInterview.openCategory('${esc(cat.id)}', { mode: 'all', useSearch: ${hasFilter ? "true" : "false"} })" type="button">
                  ${hasFilter ? `Practice (${matching.length})` : "Practice All"}
                </button>
                ${hasSaved || (st.solved > 0 && st.solved < st.total)
                  ? `<button class="btn btn-emerald iv-touch-btn" data-testid="iv_resume_${esc(cat.id)}" onclick="PBrainInterview.openCategory('${esc(cat.id)}', { mode: 'resume' })" type="button">Resume</button>`
                  : `<button class="btn btn-outline iv-touch-btn" data-testid="iv_rand_${esc(cat.id)}" onclick="PBrainInterview.openCategory('${esc(cat.id)}', { mode: 'random' })" type="button">🎲 Quick 15</button>`
                }
              </div>
            </div>`;
        }).join("")}
      </div>
      ${hasFilter && !filteredGlobalMatches.length ? `<div class="card iv-empty-card"><div class="section-title">No matching questions found</div><div class="section-sub">Try clearing the search query or switching difficulty to ALL.</div></div>` : ""}
    `;
  }

  function renderSummary(host) {
    const stats = computeSessionStats();
    const qs = session.ids.map(getQuestionById).filter(Boolean);
    const topicMap = new Map();
    qs.forEach(q => {
      const cur = topicMap.get(q.topic) || { total: 0, answered: 0, correct: 0 };
      cur.total++;
      if (Object.prototype.hasOwnProperty.call(session.answers, q.id)) {
        cur.answered++;
        if (session.answers[q.id] === q.correctIndex) cur.correct++;
      }
      topicMap.set(q.topic, cur);
    });

    const rf = session.reviewFilter || "all";
    const reviewItems = qs.map((q, idx) => ({ q, idx, chosen: session.answers[q.id] })).filter(item => {
      const hasAns = item.chosen !== undefined;
      if (rf === "wrong") return hasAns && item.chosen !== item.q.correctIndex;
      if (rf === "correct") return hasAns && item.chosen === item.q.correctIndex;
      if (rf === "unanswered") return !hasAns;
      return true;
    });

    const verdict = stats.pct >= 80
      ? "Placement Ready! Outstanding performance."
      : stats.pct >= 60
        ? "Strong Foundation! Review missed questions below."
        : "Keep Practicing! Study the explanations to lock in concepts.";

    host.innerHTML = `
      <div class="iv-session-bar">
        <button class="btn btn-outline iv-touch-btn" onclick="PBrainInterview.closeSession()" type="button">← All Categories</button>
        <div class="iv-session-meta">
          <div class="iv-session-title">${esc(session.title)} — Results</div>
          <div class="section-sub">${stats.answered} of ${stats.total} questions answered</div>
        </div>
        <button class="btn btn-primary iv-touch-btn" data-testid="iv_retry_btn" onclick="PBrainInterview.retrySession()" type="button">↻ Retry Test</button>
      </div>

      <div class="iv-summary-hero" data-testid="iv_summary_card">
        <div class="iv-score-ring">
          <div class="iv-score-pct" data-testid="iv_final_pct">${stats.pct}%</div>
          <div class="iv-score-frac" data-testid="iv_final_score">${stats.correct} / ${stats.total}</div>
        </div>
        <div class="iv-summary-info">
          <div class="iv-summary-verdict">${esc(verdict)}</div>
          <div class="iv-summary-pills">
            <span class="iv-stat-chip ok">✓ Correct: ${stats.correct}</span>
            <span class="iv-stat-chip bad">✕ Incorrect: ${stats.wrong}</span>
            <span class="iv-stat-chip muted">Unanswered: ${stats.total - stats.answered}</span>
          </div>
          <div class="iv-summary-actions">
            <button class="btn btn-primary iv-touch-btn" onclick="PBrainInterview.retrySession()" type="button">↻ Retry This Test</button>
            <button class="btn btn-outline iv-touch-btn" onclick="PBrainInterview.startMode('${session.mode === "mock" ? "mock" : "random"}', ${session.catId ? `'${esc(session.catId)}'` : "null"})" type="button">🎲 New Random Set</button>
            <button class="btn btn-outline iv-touch-btn" onclick="PBrainInterview.closeSession()" type="button">← Back to Categories</button>
          </div>
        </div>
      </div>

      <div class="card">
        <div class="section-title" style="margin-bottom:8px;">Topic Breakdown</div>
        <div class="iv-topic-breakdown">
          ${Array.from(topicMap.entries()).map(([tName, tVal]) => {
            const tPct = tVal.total ? Math.round((tVal.correct / tVal.total) * 100) : 0;
            return `
              <div class="iv-tb-row">
                <div class="iv-tb-head"><span>${esc(tName)}</span><span>${tVal.correct}/${tVal.total} (${tPct}%)</span></div>
                <div class="iv-progress-track"><div class="iv-progress-fill" style="width:${tPct}%;"></div></div>
              </div>`;
          }).join("")}
        </div>
      </div>

      <div class="card">
        <div class="section-head" style="flex-wrap:wrap;gap:8px;margin-bottom:10px;">
          <div class="section-title">Answer Review (${reviewItems.length})</div>
          <div class="iv-diff-row">
            ${[
              ["all", `All (${stats.total})`],
              ["wrong", `Incorrect (${stats.wrong})`],
              ["correct", `Correct (${stats.correct})`],
              ["unanswered", `Unanswered (${stats.total - stats.answered})`]
            ].map(([k, lbl]) => `
              <button class="iv-diff-btn ${rf === k ? "active" : ""}" onclick="PBrainInterview.setReviewFilter('${k}')" type="button">${esc(lbl)}</button>
            `).join("")}
          </div>
        </div>
        <div class="iv-review-list">
          ${reviewItems.map(({ q, idx, chosen }) => {
            const isCorrect = chosen === q.correctIndex;
            const statusCls = chosen === undefined ? "unanswered" : (isCorrect ? "ok" : "bad");
            return `
              <div class="iv-review-item ${statusCls}">
                <div class="iv-review-top">
                  <span class="iv-q-num-badge">Q${idx + 1}</span>
                  <span class="iv-topic-mini">${esc(q.topic)}</span>
                  <span class="iv-diff-tag ${esc(q.difficulty.toLowerCase())}">${esc(q.difficulty)}</span>
                  <button class="iv-jump-btn" onclick="PBrainInterview.jumpTo(${idx})" type="button">Inspect Q${idx + 1} →</button>
                </div>
                ${formatQuestionHtml(q.question, q.category)}
                <div class="iv-review-ans-row">
                  <div><strong>Your Answer:</strong> ${chosen !== undefined ? `${LETTERS[chosen]}. ${esc(q.options[chosen])}` : "Not answered"}</div>
                  <div><strong>Correct Answer:</strong> ${LETTERS[q.correctIndex]}. ${esc(q.options[q.correctIndex])}</div>
                </div>
                <div class="iv-explain-box"><strong>💡 Explanation:</strong> ${esc(q.explanation)}</div>
              </div>`;
          }).join("") || `<div class="section-sub">No questions in this review filter.</div>`}
        </div>
      </div>
    `;
  }

  function renderActiveSession(host) {
    if (session.completed) {
      renderSummary(host);
      return;
    }
    const scopeState = getScopeState();
    const catObj = session.catId ? getCategoryById(session.catId) : null;
    const pool = session.catId ? (bank.byCategory[session.catId] || []) : [];
    const catStats = session.catId ? getCategoryStats(session.catId, scopeState) : null;
    const siblings = catObj ? bank.categories.filter(c => c.group === catObj.group) : [];
    const topicCounts = new Map();
    const diffCounts = { ALL: pool.length, BEGINNER: 0, INTERMEDIATE: 0, ADVANCED: 0 };
    pool.forEach(item => {
      topicCounts.set(item.topic, (topicCounts.get(item.topic) || 0) + 1);
      const dk = String(item.difficulty || "").toUpperCase();
      if (Object.prototype.hasOwnProperty.call(diffCounts, dk)) diffCounts[dk]++;
    });
    const topics = Array.from(topicCounts.keys());
    const hasSessionFilter = !!(session.catId && ((session.topicFilter && session.topicFilter !== "ALL") || (session.diffFilter && session.diffFilter !== "ALL") || (session.searchQuery && session.searchQuery.trim())));
    const modeLabel = session.mode === "mock"
      ? "Mock Interview Test"
      : session.mode === "random"
        ? "Random Practice"
        : session.mode === "filtered"
          ? "Filtered Drill"
          : session.mode === "topic"
            ? "Topic Drill"
            : session.mode === "resume"
              ? "Resumed Practice"
              : "Full Practice";

    const siblingBarHtml = siblings.length ? `
      <div class="iv-sibling-bar" aria-label="Switch Interview Section">
        <span class="iv-sibling-group-label">${catObj.group === "languages" ? "Languages (10)" : (catObj.group === "technical" ? "Tech Subjects (8)" : "Placement Prep (7)")}:</span>
        <div class="iv-sibling-chips">
          ${siblings.map(sc => {
            const sst = getCategoryStats(sc.id, scopeState);
            const isAct = sc.id === session.catId;
            return `<button class="iv-sibling-chip ${isAct ? "active" : ""}" data-testid="iv_switch_${esc(sc.id)}" onclick="PBrainInterview.openCategory('${esc(sc.id)}', { mode: 'all' })" type="button">
              <span>${esc(sc.icon || "")} ${esc(sc.title)}</span>
              <span class="iv-sib-count">${sst.solved}/${sst.total}</span>
            </button>`;
          }).join("")}
        </div>
      </div>` : "";

    const filtersBarHtml = session.catId ? `
      <div class="iv-session-filters-wrap" style="--iv-accent:${esc((catObj && catObj.accent) || "#2563EB")};">
        <div class="iv-cat-section-banner">
          <div class="iv-cat-section-copy">
            <div class="iv-cat-section-desc">${esc((catObj && catObj.description) || "")}</div>
            <div class="iv-cat-section-stats">
              <span class="iv-stat-chip muted">Category Mastery: ${catStats.solved}/${catStats.total} (${catStats.pct}%)</span>
              ${catStats.solved > 0 ? `<span class="iv-stat-chip ok">Overall Accuracy: ${catStats.accuracy}%</span>` : ""}
              ${(session.catId === "technical_interview" || session.catId === "hr_interview") ? `<button class="btn btn-outline iv-compact-link" onclick="InterviewModule.setTab('faq_guides', '${session.catId === "hr_interview" ? "hr" : "technical"}')" type="button">📖 Long-Form Model Answers &amp; STAR Guides →</button>` : ""}
            </div>
          </div>
          ${catStats.solved > 0 ? `<button class="btn btn-outline iv-touch-btn" data-testid="iv_reset_cat_btn" onclick="PBrainInterview.resetCategoryProgress('${esc(session.catId)}')" type="button">↺ Clear Mastery</button>` : ""}
        </div>
        <div class="iv-session-filters">
          <input class="search-input iv-session-search" id="ivSessionSearchInput" data-testid="iv_session_search_input" value="${esc(session.searchQuery || "")}" placeholder="Search within ${esc(session.title)} (${pool.length} Qs)..." oninput="PBrainInterview.setSessionSearch(this.value)" />
          <label class="iv-filter-label">
            <span>Topic:</span>
            <select class="iv-topic-select" data-testid="iv_session_topic_select" onchange="PBrainInterview.setSessionTopic(this.value)">
              <option value="ALL" ${session.topicFilter === "ALL" ? "selected" : ""}>All Topics (${pool.length})</option>
              ${topics.map(t => `<option value="${esc(t)}" ${session.topicFilter === t ? "selected" : ""}>${esc(t)} (${topicCounts.get(t)})</option>`).join("")}
            </select>
          </label>
          <div class="iv-diff-row">
            ${["ALL", "BEGINNER", "INTERMEDIATE", "ADVANCED"].filter(df => df === "ALL" || diffCounts[df] > 0).map(df => `
              <button class="iv-diff-btn ${session.diffFilter === df ? "active" : ""}" data-testid="iv_session_diff_${df.toLowerCase()}" onclick="PBrainInterview.setSessionDiff('${df}')" type="button">${df} (${diffCounts[df]})</button>
            `).join("")}
          </div>
          ${hasSessionFilter ? `<button class="btn btn-outline iv-touch-btn" data-testid="iv_clear_filters_btn" onclick="PBrainInterview.clearSessionFilters()" type="button">Clear Filters (${session.ids.length}/${pool.length})</button>` : ""}
        </div>
      </div>` : "";

    const headerBarHtml = `
      <div class="iv-session-bar">
        <button class="btn btn-outline iv-touch-btn" data-testid="iv_back_categories_btn" onclick="PBrainInterview.closeSession()" type="button">← All Categories</button>
        <div class="iv-session-meta">
          <div class="iv-session-title">${catObj ? `${esc(catObj.icon)} ` : ""}${esc(session.title)}</div>
          <div class="iv-session-subline">
            <span class="iv-mode-pill">${esc(modeLabel)}</span>
            ${session.catId ? `<span class="iv-topic-mini">${session.ids.length} of ${pool.length} Qs shown</span>` : ""}
          </div>
        </div>
        <div class="iv-session-top-actions">
          <button class="btn btn-outline iv-touch-btn" onclick="PBrainInterview.shuffleCurrentSession()" type="button">🎲 Shuffle</button>
          <button class="btn btn-outline iv-touch-btn" data-testid="iv_retry_session_btn" onclick="PBrainInterview.retrySession()" type="button">↻ Retry</button>
          <button class="btn btn-primary iv-touch-btn" data-testid="iv_finish_session_btn" onclick="PBrainInterview.finishSession()" type="button">Finish &amp; Score</button>
        </div>
      </div>`;

    if (!session.ids.length) {
      host.innerHTML = `
        ${headerBarHtml}
        ${siblingBarHtml}
        ${filtersBarHtml}
        <div class="card iv-empty-card" data-testid="iv_empty_filter_card">
          <div class="section-title">No matching questions in ${esc(session.title)}</div>
          <div class="section-sub">Try clearing the search text, switching Topic back to All Topics, or selecting ALL difficulty.</div>
          <div style="margin-top:10px;">
            <button class="btn btn-primary iv-touch-btn" onclick="PBrainInterview.clearSessionFilters()" type="button">Show All ${pool.length} Questions</button>
          </div>
        </div>`;
      return;
    }

    if (session.index >= session.ids.length) session.index = 0;
    const qId = session.ids[session.index];
    const q = getQuestionById(qId);
    if (!q) {
      closeSession();
      return;
    }

    const stats = computeSessionStats();
    const chosen = Object.prototype.hasOwnProperty.call(session.answers, qId) ? session.answers[qId] : undefined;
    const isAnswered = chosen !== undefined;
    const isCorrect = isAnswered && chosen === q.correctIndex;
    const qCat = getCategoryById(q.category);

    host.innerHTML = `
      ${headerBarHtml}
      ${siblingBarHtml}
      ${filtersBarHtml}

      <div class="iv-progress-card">
        <div class="iv-progress-stats">
          <div class="iv-q-counter" data-testid="iv_q_counter">Question ${session.index + 1} of ${stats.total}</div>
          <div class="iv-live-score" data-testid="iv_live_score">
            <span class="iv-stat-chip ok">✓ ${stats.correct}</span>
            <span class="iv-stat-chip bad">✕ ${stats.wrong}</span>
            <span class="iv-stat-chip muted">Score: ${stats.correct}/${stats.total} (${stats.pct}%)</span>
          </div>
        </div>
        <div class="iv-progress-track">
          <div class="iv-progress-fill" style="width:${stats.total ? Math.round(((session.index + 1) / stats.total) * 100) : 0}%;"></div>
        </div>
        <div class="iv-nav-strip" aria-label="Question Navigator">
          ${session.ids.map((id, idx) => {
            const ans = session.answers[id];
            const itemQ = getQuestionById(id);
            const cls = idx === session.index
              ? "active"
              : (ans === undefined ? "" : (itemQ && ans === itemQ.correctIndex ? "correct" : "wrong"));
            return `<button class="iv-nav-pill ${cls}" onclick="PBrainInterview.jumpTo(${idx})" type="button" aria-label="Question ${idx + 1}">${idx + 1}</button>`;
          }).join("")}
        </div>
      </div>

      <article class="iv-question-card" data-testid="iv_question_card">
        <div class="iv-q-header">
          <span class="iv-q-num-badge">Question ${session.index + 1}</span>
          <span class="iv-topic-mini">${esc(q.topic)}</span>
          <span class="iv-diff-tag ${esc(String(q.difficulty || "BEGINNER").toLowerCase())}">${esc(q.difficulty)}</span>
          ${qCat && !session.catId ? `<span class="iv-topic-mini">${esc(qCat.icon)} ${esc(qCat.title)}</span>` : ""}
        </div>

        <div class="iv-q-body" data-testid="iv_question_text">${formatQuestionHtml(q.question, q.category)}</div>

        <div class="iv-options-list" role="radiogroup" aria-label="Answer Choices">
          ${q.options.map((optText, oi) => {
            let stateCls = "";
            let statusTag = "";
            if (isAnswered) {
              if (oi === q.correctIndex) {
                stateCls = "is-correct";
                statusTag = `<span class="iv-opt-status ok">✓ Correct</span>`;
              } else if (oi === chosen) {
                stateCls = "is-wrong";
                statusTag = `<span class="iv-opt-status bad">✕ Your Pick</span>`;
              } else {
                stateCls = "is-dimmed";
              }
            }
            return `
              <button
                class="iv-option-btn ${stateCls}"
                data-testid="iv_option_${oi}"
                ${isAnswered ? "disabled" : ""}
                onclick="PBrainInterview.selectOption(${oi})"
                type="button"
              >
                <span class="iv-opt-letter">${LETTERS[oi]}</span>
                <span class="iv-opt-text">${esc(optText)}</span>
                ${statusTag}
              </button>`;
          }).join("")}
        </div>

        ${isAnswered ? `
          <div class="iv-feedback-box ${isCorrect ? "ok" : "bad"}" data-testid="iv_feedback_box">
            <div class="iv-feedback-head">
              ${isCorrect
                ? "✓ Correct! Great job."
                : `✕ Incorrect — Correct answer is Option ${LETTERS[q.correctIndex]} (${esc(q.options[q.correctIndex])})`}
            </div>
            <div class="iv-explain-box" data-testid="iv_explanation_text">
              <strong>💡 Explanation:</strong> ${esc(q.explanation)}
            </div>
          </div>` : ""}

        <div class="iv-nav-footer">
          <button class="btn btn-outline iv-touch-btn" data-testid="iv_prev_btn" ${session.index <= 0 ? "disabled" : ""} onclick="PBrainInterview.prevQuestion()" type="button">← Previous Question</button>
          <span class="iv-footer-pos">${session.index + 1} / ${stats.total}</span>
          <button class="btn btn-primary iv-touch-btn" data-testid="iv_next_btn" onclick="PBrainInterview.nextQuestion()" type="button">
            ${session.index >= stats.total - 1 ? "Finish & View Score →" : "Next Question →"}
          </button>
        </div>
      </article>
    `;
  }

  function render(hostEl) {
    syncScope();
    const host = hostEl || hostRef || (typeof document !== "undefined" ? document.getElementById("interviewBody") : null);
    if (!host) return;
    hostRef = host;

    if (!bank) {
      if (loadErr) {
        host.innerHTML = `<div class="card"><div class="section-title">Unable to load Campus Interview Bank</div><div class="section-sub">${esc(loadErr)}</div><button class="btn btn-primary iv-touch-btn" style="margin-top:10px;" onclick="PBrainInterview.reload()" type="button">Retry Loading</button></div>`;
        return;
      }
      host.innerHTML = `<div class="card"><div class="section-title">Loading 1,250 Verified Interview MCQs...</div><div class="section-sub">Preparing 25 categories across Programming Languages, Tech Subjects &amp; Placement Prep.</div></div>`;
      ensureLoaded().then(() => {
        if (pendingOpen) {
          const p = pendingOpen;
          pendingOpen = null;
          openCategory(p.catId, p.opts);
        } else {
          render(host);
        }
      }).catch(() => render(host));
      return;
    }

    const activeEl = typeof document !== "undefined" ? document.activeElement : null;
    const focusId = activeEl && (activeEl.id === "ivBankSearchInput" || activeEl.id === "ivSessionSearchInput") ? activeEl.id : null;
    const focusSel = focusId && typeof activeEl.selectionStart === "number" ? activeEl.selectionStart : null;

    if (session) renderActiveSession(host);
    else renderDirectory(host);

    if (typeof InterviewModule !== "undefined" && typeof InterviewModule.syncTabs === "function") {
      InterviewModule.syncTabs();
    }

    if (focusId) {
      const el = typeof document !== "undefined" ? document.getElementById(focusId) : null;
      if (el) {
        el.focus();
        if (focusSel !== null && typeof el.setSelectionRange === "function") el.setSelectionRange(focusSel, focusSel);
      }
    }
  }

  return {
    render,
    ensureLoaded,
    reload() {
      loadErr = null;
      loadingPromise = null;
      bank = null;
      render();
    },
    getCategoryMetaList,
    resolveCategoryId,
    hasCategory: (catId) => !!resolveCategoryId(catId),
    getCategorySummary,
    getState: () => ({
      selectedGroup,
      searchQ,
      difficultyFilter,
      activeCategoryId: session ? session.catId : null,
      inSession: !!session,
      sessionKey: session ? session.key : null,
      mode: session ? session.mode : null
    }),
    setGroup(g) { selectedGroup = g || "all"; render(); syncHash(true); },
    openGroup,
    setSearch(q) { searchQ = q || ""; render(); },
    setDifficulty(df) { difficultyFilter = df || "ALL"; render(); },
    setSessionTopic(t) { applySessionFilters(t, null, null); },
    setSessionDiff(df) { applySessionFilters(null, df, null); },
    setSessionSearch(q) { applySessionFilters(null, null, q); },
    clearSessionFilters,
    setReviewFilter(rf) { if (session) { session.reviewFilter = rf || "all"; render(); } },
    openCategory,
    startMode,
    selectOption,
    prevQuestion,
    nextQuestion,
    jumpTo,
    shuffleCurrentSession,
    finishSession,
    retrySession,
    closeSession,
    resetCategoryProgress
  };
})();
