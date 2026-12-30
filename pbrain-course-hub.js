// PBrain Complete Course Hub — Exact Android CourseHubScreen + HomeTab + Special Tabs Parity
// Covers C (138), C++ (82), Python (106), Java (188 + 12 Frameworks), HTML/CSS (106 + Live Editor),
// R (94 + 12 Graph Labs), DS (50 + Analytics Sandbox), ML (100), AI (222), Linux (358 + 60 Commands + Terminal)
const PBrainCourseHub = (() => {
  let trackMeta = null;
  let courseData = null;
  let courseLoadState = "idle"; // "idle" | "loading" | "loaded" | "error" | "invalid_track"
  let courseLoadError = "";
  let openLoadToken = 0;
  let activeSubTab = "home";
  let topicViewOpen = false;
  let selectedLessonIdx = 0;
  let selectedDsLang = "primary";
  let lessonSearch = "";
  let lessonLevelFilter = "ALL";
  let lessonModuleFilter = "";
  let lessonModuleIdFilter = "";
  let lessonModuleFilters = [];
  let lessonModuleKeywordFilters = [];
  let pendingModuleFilter = "";
  let lastOpenArgs = null;
  let projectFilter = "ALL";
  let programSearch = "";
  let cProgramDiffFilter = "ALL";
  let cProgramCatFilter = "ALL";
  const C_PROGRAMS_PAGE_SIZE = 12;
  let cProgramPage = 1;
  let cProgramViewOpen = false;
  let cProgramSelectedId = "";
  let cProgramListScrollTop = 0;
  let cLessonsListScrollTop = 0;
  let quizFeedback = {};
  let lessonMcqFeedback = {};
  let testFillFeedback = {};
  let currentFilteredLessons = [];
  let currentFilteredPrograms = [];
  let currentProjectsList = [];
  let rVizCatFilter = "ALL";
  const rVizRunState = {};
  const lessonRunState = {};
  let coursePracticeList = [];

  // Course-specific interactive state
  let javaFwCat = "ALL";
  let javaFwId = "";
  let htmlEditorDoc = { title: "Student Bio Card", activeFile: "html", html: "", css: "", viewport: "desktop", evalRes: null };
  let htmlPresetIdx = 0;
  let dsSandbox = { lang: "python", sampleIdx: 0, code: "", stdin: "", running: false, res: null };
  let linuxCmdSearch = "";
  let linuxCmdCat = "ALL";
  let linuxQuickShellOpen = false;
  let linuxQuickShellHistory = [];
  let linuxTerm = { lang: "bash", sampleIdx: 0, code: "", stdin: "", running: false, res: null };
  let aiModuleSearch = "";
  let interviewSearch = "";
  let inlineCompiler = { code: "", stdin: "", running: false, res: null };

  const COURSE_INTERVIEW_MAP = {
    lang_c: ["c_prog"],
    lang_cpp: ["cpp_prog"],
    lang_java: ["java_prog"],
    lang_python: ["python_prog"],
    r_programming: ["r_prog"],
    lang_html_css: ["html", "css", "javascript"],
    linux: ["linux", "operating_systems"],
    data_science: ["data_science", "sql", "dbms"],
    ai: ["ai", "machine_learning"],
    machine_learning: ["machine_learning", "data_science"]
  };

  const prac = {
    diffFilter: "ALL",
    selectedId: "",
    codeInput: "",
    cssInput: "",
    stdinInput: "",
    showHint: false,
    showSolution: false,
    isRunning: false,
    isGrading: false,
    gradeStatusText: "",
    runOutputMessage: null,
    runOutputIsError: false,
    runResultRaw: null,
    testResults: null,
    htmlCssEval: null,
    rViewOpen: false,
    searchQuery: "",
    topicFilter: "ALL",
    listScrollTop: 0
  };

  const HTML_PRESETS = [
    {
      title: "Responsive Profile Card",
      html: `<section class="profile-card">\n  <span class="tag">PBrain Web Studio</span>\n  <h2>Ananya Rao</h2>\n  <p>Full-Stack &amp; UI Engineering Learner building clean semantic interfaces.</p>\n  <div class="stats">\n    <div><strong>106</strong><span>Lessons</span></div>\n    <div><strong>10</strong><span>Projects</span></div>\n    <div><strong>Live</strong><span>Preview</span></div>\n  </div>\n</section>`,
      css: `body {\n  font-family: system-ui, -apple-system, sans-serif;\n  background: #f1f5f9;\n  padding: 20px;\n  margin: 0;\n}\n.profile-card {\n  max-width: 360px;\n  margin: auto;\n  background: #ffffff;\n  border-radius: 16px;\n  padding: 20px;\n  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.08);\n  border: 1px solid #e2e8f0;\n}\n.tag {\n  display: inline-block;\n  background: #ffe4e6;\n  color: #be123c;\n  padding: 4px 10px;\n  border-radius: 999px;\n  font-size: 12px;\n  font-weight: 700;\n}\nh2 { margin: 10px 0 6px; color: #0f172a; }\np { color: #475569; font-size: 14px; line-height: 1.5; }\n.stats {\n  display: grid;\n  grid-template-columns: repeat(3, 1fr);\n  gap: 8px;\n  margin-top: 14px;\n  text-align: center;\n}\n.stats div {\n  background: #f8fafc;\n  border-radius: 10px;\n  padding: 8px;\n}\n.stats strong { display: block; color: #2563eb; font-size: 15px; }\n.stats span { font-size: 11px; color: #64748b; }`
    },
    {
      title: "CSS Grid Pricing Layout",
      html: `<div class="pricing-grid">\n  <article class="plan">\n    <h3>Starter</h3>\n    <div class="price">$0</div>\n    <p>Core HTML5 semantics &amp; Flexbox fundamentals.</p>\n  </article>\n  <article class="plan featured">\n    <h3>Pro Track</h3>\n    <div class="price">$19</div>\n    <p>CSS Grid, Animations &amp; Responsive Design.</p>\n  </article>\n</div>`,
      css: `body { font-family: system-ui, sans-serif; padding: 16px; background: #f8fafc; margin: 0; }\n.pricing-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(170px, 1fr)); gap: 12px; }\n.plan { background: #fff; border: 1px solid #cbd5e1; border-radius: 14px; padding: 16px; }\n.plan.featured { border-color: #2563eb; background: #eff6ff; }\n.price { font-size: 24px; font-weight: 800; color: #1d4ed8; margin: 6px 0; }\np { margin: 0; font-size: 13px; color: #475569; }`
    }
  ];

  const DS_SANDBOX_SAMPLES = [
    {
      lang: "python",
      title: "Pandas Sales EDA",
      code: `import pandas as pd\nimport numpy as np\n\ndf = pd.DataFrame({\n    "Region": ["North", "South", "East", "West"],\n    "Revenue": [42000, 58000, 39000, 64000],\n    "Orders": [120, 165, 110, 182]\n})\ndf["AvgOrder"] = (df["Revenue"] / df["Orders"]).round(2)\nprint(df.to_string(index=False))\nprint("\\nMean Revenue:", round(np.mean(df["Revenue"]), 2))`,
      stdin: ""
    },
    {
      lang: "python",
      title: "Matplotlib Distribution",
      code: `import numpy as np\nimport matplotlib.pyplot as plt\n\nscores = np.array([62, 68, 74, 79, 82, 85, 88, 91, 94, 96])\nplt.figure(figsize=(6.8, 3.8))\nplt.plot(range(1, len(scores)+1), scores, marker="o", color="#059669", linewidth=2.4)\nplt.title("Model Validation Accuracy Across Epochs")\nplt.xlabel("Epoch")\nplt.ylabel("Accuracy (%)")\nplt.grid(True, linestyle=":", alpha=0.6)\nplt.tight_layout()\nplt.show()`,
      stdin: ""
    },
    {
      lang: "r",
      title: "R Summary & Boxplot",
      code: `scores <- c(71, 78, 84, 88, 90, 93, 96, 82, 76, 89)\ncat("Mean:", mean(scores), "SD:", round(sd(scores), 2), "\\n")\nsummary(scores)\nboxplot(scores, main="Assessment Score Distribution", col="#10B981", ylab="Score")`,
      stdin: ""
    },
    {
      lang: "sql",
      title: "SQL Analytics Query",
      code: `CREATE TABLE learners (id INT, track TEXT, score INT);\nINSERT INTO learners VALUES (1,'DS',88),(2,'DS',94),(3,'ML',91),(4,'AI',95),(5,'ML',84);\nSELECT track, COUNT(*) AS students, ROUND(AVG(score), 1) AS avg_score\nFROM learners\nGROUP BY track\nORDER BY avg_score DESC;`,
      stdin: ""
    }
  ];

  const LINUX_TERM_SAMPLES = [
    {
      lang: "bash",
      title: "Log Inspection Pipeline",
      code: `echo "=== System Snapshot ==="\nuname -s -m\necho "Parsing server logs:"\nprintf "INFO boot ok\\nERROR timeout 504\\nWARN retry 1\\nERROR auth fail\\n" | grep "ERROR" | wc -l`,
      stdin: ""
    },
    {
      lang: "bash",
      title: "Directory & Loop Audit",
      code: `for step in "Check-Disk" "Verify-Env" "Audit-Perms"; do\n  echo "[OK] $step completed"\ndone`,
      stdin: ""
    },
    {
      lang: "c",
      title: "POSIX C Process Info",
      code: `#include <stdio.h>\n#include <unistd.h>\nint main() {\n    printf("POSIX C Runtime Ready (PID=%d)\\n", (int)getpid());\n    return 0;\n}`,
      stdin: ""
    }
  ];

  function ensureHubState() {
    if (typeof appState === "undefined") return;
    if (!appState.lastOpenedLessonByTrack || typeof appState.lastOpenedLessonByTrack !== "object") {
      appState.lastOpenedLessonByTrack = {};
    }
    if (!Array.isArray(appState.savedHtmlPages)) appState.savedHtmlPages = [];
    if (!Array.isArray(appState.savedSandboxScripts)) appState.savedSandboxScripts = [];
    if (!Array.isArray(appState.exploredJavaFrameworkIds)) appState.exploredJavaFrameworkIds = [];
    if (typeof appState.cKannadaMode !== "boolean") appState.cKannadaMode = false;
  }

  const COURSE_THEMES = {
    lang_c: { id: "c", accent: "#2563EB", dark: "#1D4ED8", deep: "#1E3A8A", rgb: "37, 99, 235", darkText: "#93C5FD" },
    lang_cpp: { id: "cpp", accent: "#7C3AED", dark: "#6D28D9", deep: "#4C1D95", rgb: "124, 58, 237", darkText: "#C4B5FD" },
    lang_java: { id: "java", accent: "#D97706", dark: "#B45309", deep: "#78350F", rgb: "217, 119, 6", darkText: "#FCD34D" },
    lang_python: { id: "python", accent: "#059669", dark: "#047857", deep: "#064E3B", rgb: "5, 150, 105", darkText: "#6EE7B7" },
    lang_html: { id: "html", accent: "#E11D48", dark: "#BE123C", deep: "#881337", rgb: "225, 29, 72", darkText: "#FDA4AF" },
    lang_css: { id: "css", accent: "#0284C7", dark: "#0369A1", deep: "#0C4A6E", rgb: "2, 132, 199", darkText: "#7DD3FC" },
    lang_html_css: { id: "html", accent: "#E11D48", dark: "#BE123C", deep: "#881337", rgb: "225, 29, 72", darkText: "#FDA4AF" },
    r_programming: { id: "r", accent: "#0369A1", dark: "#075985", deep: "#0C4A6E", rgb: "3, 105, 161", darkText: "#7DD3FC" },
    cyber_security: { id: "cyber", accent: "#0F766E", dark: "#115E59", deep: "#134E4A", rgb: "15, 118, 110", darkText: "#5EEAD4" }
  };

  function hexToRgbTuple(hex) {
    const clean = String(hex || "#2563EB").replace("#", "").trim();
    const full = clean.length === 3 ? clean.split("").map(c => c + c).join("") : clean;
    const n = parseInt(full, 16);
    if (!Number.isFinite(n)) return [37, 99, 235];
    return [(n >> 16) & 255, (n >> 8) & 255, n & 255];
  }

  function shadeHex(hex, factor) {
    const [r, g, b] = hexToRgbTuple(hex);
    const rr = Math.max(0, Math.min(255, Math.round(r * factor)));
    const gg = Math.max(0, Math.min(255, Math.round(g * factor)));
    const bb = Math.max(0, Math.min(255, Math.round(b * factor)));
    return `#${[rr, gg, bb].map(v => v.toString(16).padStart(2, "0")).join("").toUpperCase()}`;
  }

  function getActiveCourseTheme() {
    if (!trackMeta) return null;
    if (trackMeta.id === "lang_html_css") {
      const modStr = String(lessonModuleFilter || "").toLowerCase();
      const searchStr = String(lessonSearch || "").trim().toLowerCase();
      const activeLesson = (topicViewOpen && Array.isArray(currentFilteredLessons))
        ? currentFilteredLessons[selectedLessonIdx]
        : null;
      const isCssLesson = activeLesson && String(activeLesson.tech || "").toUpperCase() === "CSS";
      const kwArr = getActiveKeywordFilters();
      const isCssFilter = activeSubTab === "lessons" && (
        modStr.startsWith("css") ||
        (kwArr.length === 1 && kwArr[0] === "css") ||
        (searchStr === "css" && !modStr.startsWith("html"))
      );
      if (isCssLesson || isCssFilter) return COURSE_THEMES.lang_css;
      return COURSE_THEMES.lang_html;
    }
    if (COURSE_THEMES[trackMeta.id]) return COURSE_THEMES[trackMeta.id];
    const base = trackMeta.color || "#2563EB";
    const [r, g, b] = hexToRgbTuple(base);
    return {
      id: String(trackMeta.id || "course").replace(/[^a-z0-9_-]/gi, "_"),
      accent: base,
      dark: shadeHex(base, 0.84),
      deep: shadeHex(base, 0.62),
      rgb: `${r}, ${g}, ${b}`,
      darkText: base
    };
  }

  function setCourseThemeVarsOnEl(el, theme) {
    if (!el || !el.style || typeof el.style.setProperty !== "function") return;
    if (!theme) {
      ["--course-accent", "--course-accent-dark", "--course-accent-deep", "--course-accent-rgb",
       "--course-accent-soft", "--course-accent-soft-2", "--course-accent-border",
       "--course-accent-glow", "--course-accent-dark-text", "--course-hero-bg",
       "--course-hero-bg-end", "--course-bar-grad", "--course-pill-bg"].forEach(k => {
        if (typeof el.style.removeProperty === "function") el.style.removeProperty(k);
      });
      if (typeof el.removeAttribute === "function") el.removeAttribute("data-course-theme");
      return;
    }
    el.style.setProperty("--course-accent", theme.accent);
    el.style.setProperty("--course-accent-dark", theme.dark);
    el.style.setProperty("--course-accent-deep", theme.deep);
    el.style.setProperty("--course-accent-rgb", theme.rgb);
    el.style.setProperty("--course-accent-soft", `rgba(${theme.rgb}, 0.10)`);
    el.style.setProperty("--course-accent-soft-2", `rgba(${theme.rgb}, 0.16)`);
    el.style.setProperty("--course-accent-border", `rgba(${theme.rgb}, 0.28)`);
    el.style.setProperty("--course-accent-glow", `rgba(${theme.rgb}, 0.24)`);
    el.style.setProperty("--course-accent-dark-text", theme.darkText || theme.accent);
    const needsDarkerBg = theme.id === "java" || theme.id === "python" || theme.id === "css";
    el.style.setProperty("--course-hero-bg", theme.deep);
    el.style.setProperty("--course-hero-bg-end", needsDarkerBg ? theme.dark : theme.accent);
    el.style.setProperty("--course-bar-grad", `linear-gradient(90deg, ${theme.dark}, ${theme.accent})`);
    el.style.setProperty("--course-pill-bg", needsDarkerBg
      ? `linear-gradient(135deg, ${theme.dark} 0%, ${theme.deep} 100%)`
      : `linear-gradient(135deg, ${theme.accent} 0%, ${theme.dark} 100%)`);
    if (typeof el.setAttribute === "function") el.setAttribute("data-course-theme", theme.id);
  }

  function applyActiveCourseTheme(isOpen) {
    const theme = isOpen ? getActiveCourseTheme() : null;
    const learnPage = document.getElementById("page-learn");
    const readerCard = document.getElementById("lessonReaderCard");
    setCourseThemeVarsOnEl(learnPage, theme);
    setCourseThemeVarsOnEl(readerCard, theme);
    if (document.body) {
      if (theme) {
        setCourseThemeVarsOnEl(document.body, theme);
        document.body.classList.add("course-themed");
      } else if (typeof appState === "undefined" || appState.currentPage !== "cyber-security") {
        setCourseThemeVarsOnEl(document.body, null);
        document.body.classList.remove("course-themed");
      }
    }
    return theme;
  }

  function syncLearnCatalogVisibility(isOpen) {
    const learnPage = document.getElementById("page-learn");
    if (learnPage) learnPage.classList.toggle("course-hub-active", !!isOpen);
    applyActiveCourseTheme(!!isOpen);
    const titleEl = document.getElementById("topBarTitle");
    const subEl = document.getElementById("topBarSubtitle");
    const topBar = document.getElementById("appTopBar");
    if (isOpen && trackMeta) {
      if (titleEl) titleEl.textContent = `Pbrain • ${trackMeta.title}`;
      if (subEl) subEl.textContent = `${trackMeta.lessons} Lessons • ${trackMeta.level} • ${trackMeta.category}`;
      if (topBar && typeof appState !== "undefined" && appState.currentPage === "learn") {
        topBar.classList.add("visible-bar");
      }
    } else if (typeof PAGE_META !== "undefined" && PAGE_META.learn && typeof appState !== "undefined" && appState.currentPage === "learn") {
      if (titleEl) titleEl.textContent = PAGE_META.learn.title;
      if (subEl) subEl.textContent = PAGE_META.learn.sub;
    }
    if (typeof window !== "undefined" && typeof window.syncPBrainCourseFullscreen === "function") {
      window.syncPBrainCourseFullscreen(typeof appState !== "undefined" ? appState.currentPage : "learn");
    }
  }

  function notifyRouteSync(mode = false) {
    if (mode === "back" && typeof window !== "undefined" && typeof window.syncPBrainUrlHashBackOrReplace === "function") {
      window.syncPBrainUrlHashBackOrReplace();
    } else if (mode === true && typeof window !== "undefined" && typeof window.syncPBrainUrlHashPush === "function") {
      window.syncPBrainUrlHashPush();
    } else if (typeof PBrainApp !== "undefined" && typeof PBrainApp.syncUrlHash === "function") {
      PBrainApp.syncUrlHash(mode === true);
    } else if (typeof window !== "undefined" && typeof window.syncPBrainUrlHash === "function") {
      window.syncPBrainUrlHash();
    }
  }

  function isCTabAllowed(tabId) {
    return tabId === "home" || tabId === "lessons" || tabId === "programs";
  }

  const JAVA_HIDDEN_TABS = new Set(["projects", "interviews", "frameworks"]);
  function isJavaTabAllowed(tabId) {
    return !JAVA_HIDDEN_TABS.has(tabId);
  }

  const HTML_CSS_HIDDEN_TABS = new Set(["projects", "interviews"]);
  function isHtmlCssTabAllowed(tabId) {
    return !HTML_CSS_HIDDEN_TABS.has(tabId);
  }

  const R_HIDDEN_TABS = new Set(["interviews"]);
  function isRTabAllowed(tabId) {
    return !R_HIDDEN_TABS.has(tabId);
  }

  function normalizeLevel(raw) {
    const u = String(raw || "").toUpperCase();
    if (u.includes("EXPERT")) return "EXPERT";
    if (u.includes("BEGINNER") || u.includes("BASIC")) return "BEGINNER";
    if (u.includes("INTERMEDIATE")) return "INTERMEDIATE";
    if (u.includes("ADVANCED")) return "ADVANCED";
    return u || "CORE";
  }

  function getLessonKey(trackId, l, fallbackIdx) {
    const rawId = l && (l.id || l.number || fallbackIdx + 1);
    return `${trackId}::${rawId}`;
  }

  function isLessonDone(trackId, l, fallbackIdx) {
    if (typeof appState === "undefined") return false;
    if ((appState.completedTrackIds || []).includes(trackId)) return true;
    const key = getLessonKey(trackId, l, fallbackIdx);
    return (appState.completedLessonIds || []).includes(key);
  }

  function getCourseDoneLessonCount(trackId, lessonsArr) {
    if (typeof appState === "undefined") return 0;
    const arr = Array.isArray(lessonsArr) ? lessonsArr : [];
    if ((appState.completedTrackIds || []).includes(trackId)) return arr.length || (trackMeta ? trackMeta.lessons : 0);
    const doneSet = new Set(appState.completedLessonIds || []);
    if (arr.length) return arr.filter((l, i) => doneSet.has(getLessonKey(trackId, l, i))).length;
    const prefix = `${trackId}::`;
    return (appState.completedLessonIds || []).filter(k => String(k).startsWith(prefix)).length;
  }

  function rememberLastOpenedLesson(l, idx) {
    if (!trackMeta || !l || typeof appState === "undefined") return;
    ensureHubState();
    const num = l.number || idx + 1;
    const title = l.topicName || l.title || `Lesson ${num}`;
    appState.lastOpenedLessonByTrack[trackMeta.id] = {
      id: l.id || String(num),
      number: num,
      title,
      idx
    };
    if (typeof saveAppState === "function") saveAppState();
  }

  function mapProgramLang(rawLang, fallback) {
    const s = String(rawLang || "").toLowerCase();
    if (!s) return fallback || "java";
    if (s.includes("python")) return "python";
    if (s.includes("bash") || s.includes("shell") || s.includes("linux")) return "bash";
    if (s.includes("c++") || s.includes("cpp")) return "cpp";
    if (s === "c") return "c";
    if (s.includes("java")) return "java";
    if (s.includes("html") || s.includes("css")) return "html";
    if (s.includes("sql")) return "sql";
    if (s === "r" || s.startsWith("r ")) return "r";
    if (s.includes("javascript") || s === "js") return "javascript";
    return fallback || "python";
  }

  function formatPairItem(item) {
    if (item == null) return "";
    if (typeof item === "string") return item;
    if (Array.isArray(item)) return item.join(" — ");
    if (item.first !== undefined && item.second !== undefined) {
      return `${item.first}: ${item.second}`;
    }
    return item.title || item.name || (item.term ? `${item.term}: ${item.definition || item.meaning || ""}` : "") ||
      (item.flag ? `${item.flag} — ${item.description || item.meaning || ""}` : "") ||
      Object.values(item).filter(v => typeof v === "string" || typeof v === "number").join(" — ");
  }

  function normalizeQuizzes(rawList) {
    const out = [];
    (rawList || []).forEach((q, idx) => {
      if (!q) return;
      if (Array.isArray(q._pos)) {
        const p = q._pos;
        if (Array.isArray(q.options) && q.options.length > 0 && p.length >= 4) {
          out.push({
            id: p[0] || `q_${idx}`, level: normalizeLevel(p[1]), topicTag: p[2] || "",
            question: p[3] || "", codeSnippet: q.codeSnippet || null,
            options: q.options, correctIndex: Number(q.correctIndex) || 0, explanation: q.explanation || ""
          });
        } else if (typeof p[1] === "number" && p.length >= 9 && Array.isArray(p[6]) && p[6].length) {
          out.push({
            id: p[0], level: normalizeLevel(p[2]), topicTag: p[3] || "",
            question: p[4] || "", codeSnippet: p[5] || null,
            options: p[6], correctIndex: Number(p[7]) || 0, explanation: p[8] || ""
          });
        } else if (p.length >= 8 && Array.isArray(p[5])) {
          out.push({
            id: p[0], level: normalizeLevel(p[1]), topicTag: p[2] || "",
            question: p[3] || "", codeSnippet: p[4] || null,
            options: p[5], correctIndex: Number(p[6]) || 0, explanation: p[7] || ""
          });
        }
        return;
      }
      const qText = q.question || q.questionText || q.prompt;
      if (!qText || !Array.isArray(q.options) || !q.options.length) return;
      out.push({
        id: q.id || `q_${idx}`, level: normalizeLevel(q.level || q.difficulty),
        topicTag: q.topicTag || q.topic || "", question: qText,
        codeSnippet: q.codeSnippet || null, options: q.options,
        correctIndex: Number(q.correctIndex ?? q.correctOptionIndex ?? 0), explanation: q.explanation || ""
      });
    });
    return out;
  }

  function normalizeInterviews(rawList) {
    const out = [];
    (rawList || []).forEach((item, idx) => {
      if (!item) return;
      if (Array.isArray(item._pos)) {
        const p = item._pos;
        if (p.length >= 8) {
          out.push({ id: p[0], number: p[1], category: p[2], level: p[3], question: p[4], answer: p[5], code: p[6], takeaway: p[7] });
        } else if (p.length >= 5) {
          out.push({ id: p[0], number: p[1], category: p[2], question: p[3], answer: p[4], code: p[5] || null });
        }
        return;
      }
      if (!item.question || !item.answer || item.answer === "answer") return;
      out.push({
        id: item.id || `iq_${idx}`, number: item.number || idx + 1,
        category: item.category || item.tech || "Core", level: item.level || "",
        question: item.question, answer: item.answer,
        code: item.codeExample || item.commandOrCodeExample || item.codeSnippet || item.commandExample || item.htmlSnippet || null,
        cssSnippet: item.cssSnippet || null, takeaway: item.keyTakeaway || null
      });
    });
    return out;
  }

  function renderBullets(title, items) {
    if (!items) return "";
    if (typeof items === "string") {
      if (!items.trim()) return "";
      return `<div class="sample-box"><div style="font-weight:800;font-size:0.8rem;margin-bottom:4px;">${escapeHtml(title)}</div>
        <div style="font-size:0.78rem;color:var(--text-secondary);line-height:1.5;white-space:pre-wrap;">${escapeHtml(items)}</div></div>`;
    }
    if (!Array.isArray(items) || !items.length) return "";
    return `<div class="sample-box"><div style="font-weight:800;font-size:0.8rem;margin-bottom:4px;">${escapeHtml(title)}</div>
      <ul style="padding-left:18px;font-size:0.78rem;color:var(--text-secondary);line-height:1.5;">
        ${items.map(x => `<li>${escapeHtml(formatPairItem(x))}</li>`).join("")}
      </ul></div>`;
  }

  function renderPairGrid(title, pairs) {
    if (!Array.isArray(pairs) || !pairs.length) return "";
    return `
      <div class="course-section-heading">${escapeHtml(title)}</div>
      <div class="grid-2">${pairs.map(p => {
        const head = p && p.first !== undefined ? p.first : (p && p.title) || "";
        const body = p && p.second !== undefined ? p.second : (p && (p.summary || p.description)) || (typeof p === "string" ? p : "");
        return `<div class="sample-box"><div style="font-weight:800;font-size:0.82rem;margin-bottom:3px;">${escapeHtml(head)}</div><div style="font-size:0.77rem;color:var(--text-secondary);line-height:1.45;">${escapeHtml(body)}</div></div>`;
      }).join("")}</div>`;
  }

  function renderComparisonTable(title, headers, rows, mapper) {
    if (!Array.isArray(rows) || !rows.length) return "";
    return `
      <div class="course-section-heading">${escapeHtml(title)}</div>
      <div class="course-table-wrap">
        <table class="course-comparison-table">
          <thead><tr>${headers.map(h => `<th>${escapeHtml(h)}</th>`).join("")}</tr></thead>
          <tbody>
            ${rows.map(r => {
              const cols = mapper(r);
              return `<tr>${cols.map((c, ci) => `<td${ci === 0 ? ' style="font-weight:700;color:var(--text-primary);"' : ""}>${escapeHtml(c || "-")}</td>`).join("")}</tr>`;
            }).join("")}
          </tbody>
        </table>
      </div>`;
  }

  function renderTimelineGrid(title, items) {
    if (!Array.isArray(items) || !items.length) return "";
    return `
      <div class="course-section-heading">${escapeHtml(title)}</div>
      <div class="grid-2">
        ${items.map(it => {
          const yr = it.year || it.releaseDate || it.era || "";
          const name = it.standardName || it.versionName || it.version || it.milestoneName || it.milestone || it.title || "";
          const badge = it.statusLabel || it.officialName || it.steward || it.pioneers || "";
          const sum = it.summary || it.details || "";
          const hi = Array.isArray(it.highlights) ? it.highlights : (Array.isArray(it.keyAdditions) ? it.keyAdditions : []);
          return `<div class="sample-box">
            <div class="section-head" style="margin-bottom:4px;">
              <strong style="font-size:0.84rem;">${escapeHtml(yr ? `${yr} • ${name}` : name)}</strong>
              ${badge ? `<span class="diff-badge ${it.isLts ? "done" : ""}">${escapeHtml(badge)}</span>` : ""}
            </div>
            ${sum ? `<div style="font-size:0.77rem;color:var(--text-secondary);line-height:1.45;margin-bottom:4px;">${escapeHtml(sum)}</div>` : ""}
            ${hi.length ? `<ul style="padding-left:16px;font-size:0.74rem;color:var(--text-secondary);line-height:1.42;">${hi.map(h => `<li>${escapeHtml(h)}</li>`).join("")}</ul>` : ""}
          </div>`;
        }).join("")}
      </div>`;
  }

  function renderIntroCards(title, items) {
    if (!Array.isArray(items) || !items.length) return "";
    return `
      <div class="course-section-heading">${escapeHtml(title)}</div>
      <div class="grid-2">${items.map(it => {
        const pts = it.bulletPoints || it.keyPoints || [];
        return `<div class="sample-box">
          <div style="font-weight:800;font-size:0.84rem;margin-bottom:4px;">${it.number ? `${it.number}. ` : ""}${escapeHtml(it.title || "")}</div>
          ${it.summary ? `<div style="font-size:0.78rem;color:var(--text-secondary);line-height:1.45;margin-bottom:4px;">${escapeHtml(it.summary)}</div>` : ""}
          ${Array.isArray(pts) && pts.length ? `<ul style="padding-left:16px;font-size:0.75rem;color:var(--text-secondary);line-height:1.42;">${pts.map(p => `<li>${escapeHtml(p)}</li>`).join("")}</ul>` : ""}
        </div>`;
      }).join("")}</div>`;
  }

  function mapDsLang(raw) {
    const s = String(raw || "").toLowerCase();
    if (s === "r" || /\br\b/.test(s)) return "r";
    if (s.includes("sql")) return "sql";
    return "python";
  }

  function getLessonModuleKey(l) {
    return String((l && (l.module || l.sectionTag || l.category)) || "Core Curriculum").replace(/\s+/g, " ").trim();
  }

  function normalizeModuleKey(raw) {
    return String(raw || "").replace(/\s+/g, " ").trim().toLowerCase();
  }

  function slugifyModuleId(rawKey) {
    const base = normalizeModuleKey(rawKey)
      .replace(/[^a-z0-9]+/g, "_")
      .replace(/^_+|_+$/g, "");
    return `mod_${base || "core"}`;
  }

  function resolveTrack(rawTrackId) {
    const raw = String(rawTrackId || "").trim();
    if (!raw || typeof TRACKS === "undefined" || !Array.isArray(TRACKS)) return null;
    const direct = TRACKS.find(x => x.id === raw || x.dataFile === raw);
    if (direct) return direct;
    const low = raw.toLowerCase();
    const ci = TRACKS.find(x => String(x.id || "").toLowerCase() === low || String(x.dataFile || "").toLowerCase() === low);
    if (ci) return ci;
    if (typeof PBrainDataLoader !== "undefined" && typeof PBrainDataLoader.resolveCourseId === "function") {
      const aliased = PBrainDataLoader.resolveCourseId(raw);
      if (aliased) {
        return TRACKS.find(x => x.id === aliased) || null;
      }
    }
    return null;
  }

  function normalizeLevelFilter(raw) {
    const u = String(raw || "ALL").trim().toUpperCase();
    if (!u || u === "ALL") return "ALL";
    return normalizeLevel(u);
  }

  function normalizeModuleFilter(raw) {
    const s = String(raw || "").replace(/\s+/g, " ").trim();
    const low = s.toLowerCase();
    if (!s || low === "all" || low === "all modules") return "";
    return s;
  }

  function escapeJsAttr(raw) {
    return escapeHtml(String(raw ?? "").replace(/\\/g, "\\\\").replace(/'/g, "\\'"));
  }

  function getActiveKeywordFilters() {
    if (!Array.isArray(lessonModuleKeywordFilters)) return [];
    return lessonModuleKeywordFilters
      .map(s => String(s || "").replace(/\s+/g, " ").trim().toLowerCase())
      .filter(Boolean);
  }

  function getActiveModuleFilters() {
    if (Array.isArray(lessonModuleFilters) && lessonModuleFilters.length) {
      return lessonModuleFilters.map(s => normalizeModuleKey(s)).filter(Boolean);
    }
    const activeMod = normalizeModuleFilter(lessonModuleFilter);
    return activeMod ? [normalizeModuleKey(activeMod)] : [];
  }

  function hasAnyActiveModuleOrKeywordFilter() {
    return !!(getActiveModuleFilters().length || normalizeModuleFilter(lessonModuleIdFilter) || getActiveKeywordFilters().length);
  }

  function getLessonSearchText(l) {
    return `${(l && (l.topicName || l.title)) || ""} ${(l && (l.sectionTag || l.module || l.category)) || ""} ${(l && l.tech) || ""} ${(l && l.definition) || ""}`.toLowerCase();
  }

  function isModuleGroupActive(g) {
    if (!g) return false;
    const modList = getActiveModuleFilters();
    const targetKey = normalizeModuleKey(g.key);
    const activeId = String(lessonModuleIdFilter || "").trim().toLowerCase();
    if (activeId && String(g.id || "").toLowerCase() === activeId) return true;
    return modList.includes(targetKey);
  }

  // Group lessons cleanly into Modules with stable URL-safe IDs (never split on commas)
  function groupLessonsByModule(lessons) {
    const groups = new Map();
    const usedIds = new Set();
    (lessons || []).forEach((l, idx) => {
      const key = getLessonModuleKey(l);
      const normKey = normalizeModuleKey(key);
      if (!groups.has(normKey)) {
        let modId = slugifyModuleId(key);
        let suffix = 2;
        while (usedIds.has(modId)) {
          modId = `${slugifyModuleId(key)}_${suffix++}`;
        }
        usedIds.add(modId);
        groups.set(normKey, { id: modId, key, normKey, count: 0, done: 0, firstIdx: idx });
      }
      const g = groups.get(normKey);
      g.count++;
      if (trackMeta && isLessonDone(trackMeta.id, l, idx)) g.done++;
    });
    return Array.from(groups.values());
  }

  function resolveModuleGroup(rawModOrId, allLessons) {
    const cleaned = normalizeModuleFilter(rawModOrId);
    if (!cleaned) return null;
    const low = cleaned.toLowerCase();
    const groups = groupLessonsByModule(allLessons);
    const byId = groups.find(g => g.id.toLowerCase() === low);
    if (byId) return byId;
    const byNorm = groups.find(g => g.normKey === low);
    if (byNorm) return byNorm;
    // Allow matching raw slug without mod_ prefix
    const slug = slugifyModuleId(cleaned).toLowerCase();
    return groups.find(g => g.id.toLowerCase() === slug) || null;
  }

  function applyResolvedModuleFilter(rawModOrId, allLessons) {
    const cleaned = normalizeModuleFilter(rawModOrId);
    lessonModuleKeywordFilters = [];
    if (!cleaned) {
      lessonModuleFilter = "";
      lessonModuleIdFilter = "";
      lessonModuleFilters = [];
      return true;
    }
    const group = resolveModuleGroup(cleaned, allLessons);
    if (group) {
      lessonModuleFilter = group.key;
      lessonModuleIdFilter = group.id;
      lessonModuleFilters = [group.normKey];
      return true;
    }
    // Preserve unmatched request so diagnostics clearly report module_id_mismatch
    lessonModuleFilter = cleaned;
    lessonModuleIdFilter = /^mod_/i.test(cleaned) ? cleaned : "";
    lessonModuleFilters = [normalizeModuleKey(cleaned)];
    return false;
  }

  function getLinuxModuleMatchedLessons(m, lessons) {
    if (!m || !Array.isArray(lessons)) return [];
    const targetMods = Array.isArray(m.modules) ? m.modules.map(x => normalizeModuleKey(x)).filter(Boolean) : [];
    const kwArr = Array.isArray(m.filterKeywords) ? m.filterKeywords.map(x => String(x || "").trim().toLowerCase()).filter(Boolean) : [];
    return lessons
      .map((l, idx) => ({ l, idx }))
      .filter(x => {
        const lMod = normalizeModuleKey(getLessonModuleKey(x.l));
        const modMatch = !targetMods.length || targetMods.includes(lMod);
        if (!modMatch) return false;
        if (!kwArr.length) return true;
        const hay = getLessonSearchText(x.l);
        return kwArr.some(kw => hay.includes(kw));
      });
  }

  function filterLessonsList(allLessons) {
    const list = Array.isArray(allLessons) ? allLessons : [];
    if (!list.length) return [];
    const q = String(lessonSearch || "").trim().toLowerCase();
    const activeLvl = normalizeLevelFilter(lessonLevelFilter);
    const modList = getActiveModuleFilters();
    const modIdFilter = String(lessonModuleIdFilter || "").trim().toLowerCase();
    const kwList = getActiveKeywordFilters();
    if (!q && activeLvl === "ALL" && !modList.length && !modIdFilter && !kwList.length) {
      return list.slice();
    }
    // Build stable ID lookup map when filtering by module ID (immune to commas or escaping)
    let matchedIdKeys = null;
    if (modIdFilter) {
      const grp = groupLessonsByModule(list).find(g => g.id.toLowerCase() === modIdFilter);
      if (grp) matchedIdKeys = new Set([grp.normKey]);
    }
    return list.filter(l => {
      const lvlOk = activeLvl === "ALL" || normalizeLevel(l.level) === activeLvl;
      const lMod = normalizeModuleKey(getLessonModuleKey(l));
      let modOk = true;
      if (matchedIdKeys) {
        modOk = matchedIdKeys.has(lMod);
      } else if (modList.length) {
        modOk = modList.includes(lMod);
      } else if (modIdFilter) {
        modOk = false;
      }
      const txt = getLessonSearchText(l);
      const kwOk = !kwList.length || kwList.some(kw => txt.includes(kw));
      const qOk = !q || txt.includes(q);
      return lvlOk && modOk && kwOk && qOk;
    });
  }

  function getLessonFilterDiagnostics(allLessons, filteredLessons) {
    const list = Array.isArray(allLessons) ? allLessons : [];
    const filtered = Array.isArray(filteredLessons) ? filteredLessons : filterLessonsList(list);
    if (!trackMeta || courseLoadState === "invalid_track") {
      return {
        code: "invalid_track",
        title: "Invalid Course Link",
        message: "The requested course link does not match any available PBrain course.",
        canRetry: false,
        canResetFilters: false
      };
    }
    if (courseLoadState === "loading") {
      return {
        code: "loading_incomplete",
        title: "Course Data Still Loading",
        message: `Loading lessons for ${trackMeta.title || "this course"}...`,
        canRetry: true,
        canResetFilters: false
      };
    }
    if (courseLoadState === "error" || !courseData || !Array.isArray(courseData.lessons) || list.length === 0) {
      return {
        code: "course_data_unavailable",
        title: "Course Content Unavailable",
        message: courseLoadError
          ? `Could not load ${trackMeta.title || "this course"} right now: ${courseLoadError}`
          : `No lesson records are available for ${trackMeta.title || "this course"}. Please retry loading.`,
        canRetry: true,
        canResetFilters: false
      };
    }
    if (filtered.length > 0) {
      return { code: "ok", title: "", message: "", canRetry: false, canResetFilters: false };
    }
    const groups = groupLessonsByModule(list);
    const modList = getActiveModuleFilters();
    const modIdFilter = String(lessonModuleIdFilter || "").trim().toLowerCase();
    const hasModRequest = !!(modIdFilter || modList.length);
    if (hasModRequest) {
      const idValid = !modIdFilter || groups.some(g => g.id.toLowerCase() === modIdFilter);
      const keyValid = !modList.length || modList.some(m => groups.some(g => g.normKey === m));
      if (!idValid || !keyValid) {
        return {
          code: "module_id_mismatch",
          title: "Module Filter Mismatch",
          message: `The selected module could not be matched inside ${trackMeta.title || "this course"} (${list.length} lessons available). Reset filters to browse all topics.`,
          canRetry: true,
          canResetFilters: true
        };
      }
    }
    return {
      code: "filter_mismatch",
      title: "No Matching Topics",
      message: `No topics match the active search or filters across ${list.length} lessons in ${trackMeta.title || "this course"}.`,
      canRetry: true,
      canResetFilters: true
    };
  }

  function renderNoMatchingTopicsCard(allLessons, filteredLessons) {
    const diag = getLessonFilterDiagnostics(allLessons, filteredLessons);
    const parts = [];
    const q = String(lessonSearch || "").trim();
    const activeLvl = normalizeLevelFilter(lessonLevelFilter);
    const activeMod = normalizeModuleFilter(lessonModuleFilter);
    const kwList = getActiveKeywordFilters();
    if (q) parts.push(`Search: "${escapeHtml(q)}"`);
    if (activeLvl !== "ALL") parts.push(`Level: ${escapeHtml(activeLvl)}`);
    if (activeMod) parts.push(`Module: ${escapeHtml(activeMod)}`);
    else if (lessonModuleIdFilter) parts.push(`Module ID: ${escapeHtml(lessonModuleIdFilter)}`);
    if (kwList.length) parts.push(`Keywords: ${escapeHtml(kwList.join(" / "))}`);
    const activeSummary = parts.length
      ? `<p class="section-sub" style="margin-top:4px;"><strong>Active filters:</strong> ${parts.join(" • ")}</p>`
      : "";
    return `
          <div class="card" data-testid="no_matching_topics_card" data-diagnostic-code="${escapeHtml(diag.code)}">
            <div class="section-head" style="flex-wrap:wrap;gap:8px;align-items:center;">
              <div class="section-title">${escapeHtml(diag.title)}</div>
              <span class="diff-badge" data-testid="topic_diagnostic_badge">${escapeHtml(diag.code)}</span>
            </div>
            <p class="section-sub">${escapeHtml(diag.message)}</p>
            ${activeSummary}
            <div style="display:flex;gap:8px;flex-wrap:wrap;margin-top:8px;">
              ${diag.canResetFilters ? `<button class="btn btn-outline" onclick="PBrainCourseHub.resetTopicFilters()" type="button" data-testid="reset_topic_filters_btn">Reset Topic Filters</button>` : ""}
              ${diag.canRetry ? `<button class="btn btn-primary" onclick="PBrainCourseHub.retryLoad()" type="button" data-testid="retry_course_load_btn">↻ Retry Loading Course Data</button>` : ""}
              ${diag.code === "invalid_track" ? `<button class="btn btn-primary" onclick="filterLearnAndOpen('All')" type="button">Browse All Courses</button>` : ""}
            </div>
          </div>`;
  }

  function clearLessonSearchDomInput() {
    const inp = typeof document !== "undefined" ? document.getElementById("chLessonSearchInput") : null;
    if (inp) inp.value = lessonSearch;
  }

  function resetAllLessonFilters() {
    lessonSearch = "";
    lessonLevelFilter = "ALL";
    lessonModuleFilter = "";
    lessonModuleIdFilter = "";
    lessonModuleFilters = [];
    lessonModuleKeywordFilters = [];
    pendingModuleFilter = "";
    selectedLessonIdx = 0;
  }

  function highlightCCode(rawCode) {
    const src = String(rawCode || "");
    if (!src) return "";
    const tokenRe = /(\/\*[\s\S]*?\*\/|\/\/[^\n]*|"(?:\\.|[^"\\])*"|'(?:\\.|[^'\\])*'|^[ \t]*#[^\n]*|\b(?:auto|break|case|char|const|continue|default|do|double|else|enum|extern|float|for|goto|if|inline|int|long|register|restrict|return|short|signed|sizeof|static|struct|switch|typedef|union|unsigned|void|volatile|while|_Bool|NULL|EOF|true|false)\b|\b(?:printf|scanf|fgets|fputs|puts|getchar|putchar|fopen|fclose|fread|fwrite|fprintf|fscanf|fseek|ftell|rewind|malloc|calloc|realloc|free|strlen|strcpy|strncpy|strcat|strncat|strcmp|strncmp|strstr|strchr|memcpy|memset|memmove|atoi|atof|strtol|rand|srand|time|sqrt|pow|fabs|sin|cos|main)\b|\b\d+(?:\.\d+)?(?:[uUlLfF]+)?\b)/gm;
    let out = "";
    let last = 0;
    let m;
    while ((m = tokenRe.exec(src)) !== null) {
      if (m.index > last) out += escapeHtml(src.slice(last, m.index));
      const tok = m[0];
      let cls = "c-tok-num";
      if (tok.startsWith("//") || tok.startsWith("/*")) cls = "c-tok-cmt";
      else if (tok.startsWith('"') || tok.startsWith("'")) cls = "c-tok-str";
      else if (/^\s*#/.test(tok)) cls = "c-tok-pre";
      else if (/^(?:auto|break|case|char|const|continue|default|do|double|else|enum|extern|float|for|goto|if|inline|int|long|register|restrict|return|short|signed|sizeof|static|struct|switch|typedef|union|unsigned|void|volatile|while|_Bool|NULL|EOF|true|false)$/.test(tok)) cls = "c-tok-kw";
      else if (/^[a-zA-Z_]/.test(tok)) cls = "c-tok-fn";
      out += `<span class="${cls}">${escapeHtml(tok)}</span>`;
      last = tokenRe.lastIndex;
    }
    if (last < src.length) out += escapeHtml(src.slice(last));
    return out;
  }

  function getCProgramCategoryLabel(p) {
    if (!p || !p.category) return "Core Example";
    return String(p.category).replace(/_/g, " ");
  }

  function getCProgramDifficultyClass(diff) {
    const d = String(diff || "").trim().toLowerCase();
    if (d === "easy" || d === "beginner") return "is-easy";
    if (d === "medium" || d === "intermediate") return "is-medium";
    if (d === "hard" || d === "advanced") return "is-hard";
    return "is-core";
  }

  function filterCProgramsList(programs) {
    const list = Array.isArray(programs) ? programs : [];
    const q = String(programSearch || "").trim().toLowerCase();
    const diffF = String(cProgramDiffFilter || "ALL").trim();
    const catF = String(cProgramCatFilter || "ALL").trim();
    return list.filter(p => {
      const pDiff = String(p.difficulty || "").trim();
      const diffOk = !diffF || diffF.toUpperCase() === "ALL" || pDiff.toLowerCase() === diffF.toLowerCase();
      const catOk = !catF || catF.toUpperCase() === "ALL" ||
        (catF === "__FOUNDATIONAL__" ? !p.category : String(p.category || "").trim().toLowerCase() === catF.toLowerCase());
      if (!diffOk || !catOk) return false;
      if (!q) return true;
      const hay = `${p.id || ""} ${p.number || ""} ${p.title || ""} ${p.name || ""} ${p.kannadaTitle || ""} ${p.kannadaMeaning || ""} ${p.category || ""} ${p.difficulty || ""} ${p.techFocus || ""} ${p.language || ""} ${p.problemDescription || ""} ${p.description || ""} ${p.aim || ""} ${p.summary || ""} ${p.requiredInput || ""} ${p.explanation || ""} ${p.sourceCode || ""} ${p.code || ""} ${p.htmlCode || ""} ${p.cssCode || ""}`.toLowerCase();
      return hay.includes(q);
    });
  }

  function renderCProgramPagination(currentPage, totalPages, startIdx, endIdx, totalFiltered) {
    if (totalFiltered <= 0) return "";
    const pages = [];
    if (totalPages <= 7) {
      for (let i = 1; i <= totalPages; i++) pages.push(i);
    } else {
      pages.push(1);
      if (currentPage > 3) pages.push("...");
      const lo = Math.max(2, currentPage - 1);
      const hi = Math.min(totalPages - 1, currentPage + 1);
      for (let i = lo; i <= hi; i++) pages.push(i);
      if (currentPage < totalPages - 2) pages.push("...");
      pages.push(totalPages);
    }
    return `
      <div class="c-programs-pagination" data-testid="c_programs_pagination">
        <div class="c-programs-range">Showing <strong>${startIdx + 1}–${endIdx}</strong> of <strong>${totalFiltered}</strong> programs</div>
        ${totalPages > 1 ? `
          <div class="c-programs-page-controls">
            <button class="btn btn-outline c-page-btn" type="button" ${currentPage <= 1 ? "disabled" : ""} onclick="PBrainCourseHub.setCProgramPage(${currentPage - 1})">← Prev</button>
            <div class="c-page-numbers">
              ${pages.map(pg => pg === "..."
                ? `<span class="c-page-ellipsis">…</span>`
                : `<button class="chip c-page-num ${pg === currentPage ? "active" : ""}" type="button" onclick="PBrainCourseHub.setCProgramPage(${pg})">${pg}</button>`
              ).join("")}
            </div>
            <button class="btn btn-outline c-page-btn" type="button" ${currentPage >= totalPages ? "disabled" : ""} onclick="PBrainCourseHub.setCProgramPage(${currentPage + 1})">Next →</button>
          </div>` : ""}
      </div>`;
  }

  function getProgramLangMeta(p) {
    const tid = trackMeta ? trackMeta.id : "";
    if (tid === "lang_c") return { display: "C", cls: "language-c", compLang: "c" };
    if (tid === "lang_cpp") return { display: "C++", cls: "language-cpp", compLang: "cpp" };
    if (tid === "lang_java") return { display: "Java", cls: "language-java", compLang: "java" };
    if (p && (p.htmlCode || p.cssCode)) {
      const isCssOnly = String(p.techFocus || "").toUpperCase() === "CSS" && !p.htmlCode;
      return { display: isCssOnly ? "CSS" : "HTML & CSS", cls: isCssOnly ? "language-css" : "language-html", compLang: "html" };
    }
    const rawLang = (p && (p.language || p.codeLanguage)) || (trackMeta && trackMeta.langKey) || "python";
    const mapped = mapProgramLang(rawLang, (trackMeta && trackMeta.langKey) || "python");
    const displayMap = {
      c: "C", cpp: "C++", java: "Java", python: "Python", r: "R",
      bash: "Bash", shell: "Bash", sql: "SQL", html: "HTML", css: "CSS", javascript: "JavaScript"
    };
    return {
      display: displayMap[mapped] || mapped.toUpperCase(),
      cls: `language-${mapped}`,
      compLang: mapped
    };
  }

  function renderCProgramDetail(allPrograms, filteredPrograms) {
    const tid = trackMeta ? trackMeta.id : "";
    const isCppDetail = tid === "lang_cpp";
    const isJavaDetail = tid === "lang_java";
    const isCDetail = tid === "lang_c";
    const kannadaOn = isCDetail && !!appState.cKannadaMode;
    const origIdx = allPrograms.findIndex(p => String(p.id || "") === String(cProgramSelectedId));
    const p = origIdx >= 0 ? allPrograms[origIdx] : null;
    const langMeta = getProgramLangMeta(p);
    const langDisplay = langMeta.display;
    const langClass = langMeta.cls;
    if (!p) {
      return `
        <div class="card c-prog-detail-card">
          <div class="section-title">Program Not Found</div>
          <p class="section-sub">The selected ${escapeHtml(langDisplay)} program could not be loaded.</p>
          <button class="btn btn-outline" style="align-self:flex-start;" onclick="PBrainCourseHub.backToCPrograms()" type="button">← Back to Programs</button>
        </div>`;
    }
    const navList = filteredPrograms.some(x => String(x.id || "") === String(p.id || "")) ? filteredPrograms : allPrograms;
    const navIdx = navList.findIndex(x => String(x.id || "") === String(p.id || ""));
    const prevProg = navIdx > 0 ? navList[navIdx - 1] : null;
    const nextProg = navIdx >= 0 && navIdx < navList.length - 1 ? navList[navIdx + 1] : null;

    const isWeb = !!(p.htmlCode || p.cssCode);
    const fullHtml = isWeb ? (p.cssCode ? `<style>${p.cssCode}</style>\n${p.htmlCode || ""}` : (p.htmlCode || "")) : "";
    const code = isWeb ? fullHtml : (p.sourceCode || p.code || p.workingProgram || "");
    const problemStmt = p.problemDescription || p.description || p.aim || p.summary || "";
    const reqInput = p.requiredInput || "";
    const stdin = p.sampleStdin || p.sampleInput || "";
    const expOut = p.expectedOutput || p.expectedBrowserPreview || "";
    const rawExp = p.explanation || p.stepByStepExplanation || "";
    const expList = Array.isArray(rawExp) ? rawExp.map(s => String(s || "").trim()).filter(Boolean) : [];
    const expText = expList.length ? "" : String(rawExp || "").trim();
    const expSteps = expList.length ? expList : (expText ? expText.split(/(?<=[.!?])\s+/).map(s => s.trim()).filter(Boolean) : []);
    const lineByLine = Array.isArray(p.lineByLineExplanation) ? p.lineByLineExplanation.filter(Boolean) : [];
    const commonMistakes = Array.isArray(p.commonMistakes) ? p.commonMistakes.filter(Boolean) : [];
    const safeId = escapeHtml(String(p.id || "").replace(/\\/g, "\\\\").replace(/'/g, "\\'"));
    const catLabel = getCProgramCategoryLabel(p);
    const diffLabel = p.difficulty ? String(p.difficulty).trim() : (p.level ? normalizeLevel(p.level) : "Foundational");
    const diffCls = getCProgramDifficultyClass(p.difficulty || p.level);
    const numDisplay = origIdx + 1;
    const testIdSlug = isCDetail ? "c" : (isCppDetail ? "cpp" : (isJavaDetail ? "java" : String(tid || "course").replace(/[^a-z0-9]/gi, "_")));

    return `
      <div class="c-prog-detail-shell" data-testid="${testIdSlug}_program_detail_view">
        <div class="c-prog-detail-topbar">
          <button class="btn btn-outline c-prog-back-btn" onclick="PBrainCourseHub.backToCPrograms()" type="button">← Back to Programs</button>
          <div class="c-prog-detail-topbar-right">
            <span class="c-prog-pos-pill">Program ${numDisplay} of ${allPrograms.length}</span>
            ${isCDetail ? `<button class="c-kannada-pill ${kannadaOn ? "active" : ""}" onclick="PBrainCourseHub.toggleCKannada()" type="button">ಕನ್ನಡ ${kannadaOn ? "ON ✓" : "OFF"}</button>` : ""}
          </div>
        </div>

        <article class="card c-prog-detail-hero">
          <div class="c-prog-detail-badges">
            <span class="c-prog-num-badge">#${numDisplay}</span>
            <span class="c-prog-diff-badge ${diffCls}">${escapeHtml(diffLabel)}</span>
            <span class="c-prog-cat-badge">${escapeHtml(catLabel)}</span>
            ${isCDetail && p.kannadaTitle ? `<span class="diff-badge done">ಕನ್ನಡ</span>` : ""}
            <span class="c-prog-id-pill">ID: ${escapeHtml(String(p.id || ""))}</span>
          </div>
          <h2 class="c-prog-detail-title">${escapeHtml(p.title || p.name || `${langDisplay} Program`)}</h2>
          ${kannadaOn && p.kannadaTitle ? `<div class="c-prog-kannada-title">${escapeHtml(p.kannadaTitle)}</div>` : ""}
          ${kannadaOn && p.kannadaMeaning ? `<p class="c-prog-kannada-meaning">${escapeHtml(p.kannadaMeaning)}</p>` : ""}
          <div class="c-prog-detail-actions">
            ${code ? `<button class="btn btn-primary" onclick="PBrainCourseHub.runCProgramById('${safeId}')" type="button">▶ ${isWeb ? "Open & Preview Live" : "Run in Compiler"}</button>` : ""}
            ${code ? `<button class="btn btn-outline" onclick="PBrainCourseHub.copyCProgramCode('${safeId}')" type="button">📋 Copy Code</button>` : ""}
          </div>
        </article>

        <section class="card c-prog-detail-section">
          <div class="c-prog-sec-heading">Problem Statement</div>
          <p class="c-prog-sec-body">${escapeHtml(problemStmt || (kannadaOn && p.kannadaMeaning ? p.kannadaMeaning : (p.title ? `Write a ${langDisplay} program for: ${p.title}.` : `Implement the requested ${langDisplay} program.`)))}</p>
        </section>

        ${!isWeb ? `
          <section class="card c-prog-detail-section">
            <div class="c-prog-sec-heading">Input Requirements</div>
            <p class="c-prog-sec-body">${escapeHtml(reqInput || (stdin ? "Standard input values as shown in the Sample Input below." : "No input required."))}</p>
          </section>

          <div class="c-prog-io-grid">
            <section class="card c-prog-detail-section c-prog-io-card">
              <div class="c-prog-sec-heading">Sample Input</div>
              ${stdin
                ? `<pre class="c-prog-io-pre">${escapeHtml(stdin)}</pre>`
                : `<div class="c-prog-empty-note">No input required</div>`}
            </section>
            <section class="card c-prog-detail-section c-prog-io-card">
              <div class="c-prog-sec-heading">Expected Output</div>
              ${expOut
                ? `<pre class="c-prog-io-pre is-output">${escapeHtml(expOut)}</pre>`
                : `<div class="c-prog-empty-note">No expected output recorded</div>`}
            </section>
          </div>` : `
          <section class="card c-prog-detail-section">
            <div class="c-prog-sec-heading">Live Browser Preview</div>
            <iframe class="html-preview-frame c-prog-html-preview" sandbox="allow-scripts" srcdoc="${escapeHtml(fullHtml)}"></iframe>
            ${expOut ? `<p class="c-prog-sec-body" style="margin-top:8px;"><strong>Expected Result:</strong> ${escapeHtml(expOut)}</p>` : ""}
          </section>`}

        ${isWeb ? `
          ${p.htmlCode ? `
            <section class="card c-prog-detail-section">
              <div class="c-prog-code-header">
                <div class="c-prog-sec-heading" style="margin:0;">HTML Source Code</div>
                <div class="c-prog-code-actions">
                  <button class="btn btn-outline c-prog-mini-btn" onclick="PBrainCourseHub.copyCProgramCode('${safeId}')" type="button">Copy All</button>
                  <button class="btn btn-primary c-prog-mini-btn" onclick="PBrainCourseHub.runCProgramById('${safeId}')" type="button">▶ Open &amp; Preview Live</button>
                </div>
              </div>
              <pre class="code-pre c-prog-code-block"><code class="language-html">${escapeHtml(p.htmlCode)}</code></pre>
            </section>` : ""}
          ${p.cssCode ? `
            <section class="card c-prog-detail-section">
              <div class="c-prog-sec-heading">CSS Styles</div>
              <pre class="code-pre c-prog-code-block"><code class="language-css">${escapeHtml(p.cssCode)}</code></pre>
            </section>` : ""}`
        : (code ? `
          <section class="card c-prog-detail-section">
            <div class="c-prog-code-header">
              <div class="c-prog-sec-heading" style="margin:0;">Full ${escapeHtml(langDisplay)} Source Code</div>
              <div class="c-prog-code-actions">
                <button class="btn btn-outline c-prog-mini-btn" onclick="PBrainCourseHub.copyCProgramCode('${safeId}')" type="button">Copy</button>
                <button class="btn btn-primary c-prog-mini-btn" onclick="PBrainCourseHub.runCProgramById('${safeId}')" type="button">▶ Run in Compiler</button>
              </div>
            </div>
            <pre class="code-pre c-prog-code-block"><code class="${langClass}">${(isCDetail || isCppDetail || isJavaDetail) ? highlightCCode(code) : escapeHtml(code)}</code></pre>
          </section>` : "")}

        ${(expSteps.length || expText) ? `
          <section class="card c-prog-detail-section">
            <div class="c-prog-sec-heading">Explanation</div>
            ${expSteps.length > 1
              ? `<ol class="c-prog-exp-list">${expSteps.map(s => `<li>${escapeHtml(s)}</li>`).join("")}</ol>`
              : `<p class="c-prog-sec-body">${escapeHtml(expText || expSteps[0])}</p>`}
          </section>` : ""}

        ${lineByLine.length ? `
          <section class="card c-prog-detail-section">
            <div class="c-prog-sec-heading">Line-by-Line Explanation</div>
            <ol class="c-prog-exp-list">${lineByLine.map(s => `<li>${escapeHtml(typeof s === "string" ? s : (s.explanation || JSON.stringify(s)))}</li>`).join("")}</ol>
          </section>` : ""}

        ${commonMistakes.length ? `
          <section class="card c-prog-detail-section">
            <div class="c-prog-sec-heading">Common Mistakes to Avoid</div>
            <ul class="c-prog-exp-list">${commonMistakes.map(s => `<li>${escapeHtml(typeof s === "string" ? s : JSON.stringify(s))}</li>`).join("")}</ul>
          </section>` : ""}

        <div class="c-prog-detail-footer">
          <button class="btn btn-outline" type="button" ${prevProg ? "" : "disabled"} onclick="PBrainCourseHub.openCProgramById('${prevProg ? escapeHtml(String(prevProg.id).replace(/\\/g, "\\\\").replace(/'/g, "\\'")) : ""}')">← Previous Program</button>
          <button class="btn btn-outline" type="button" onclick="PBrainCourseHub.backToCPrograms()">Back to Programs</button>
          <button class="btn btn-outline" type="button" ${nextProg ? "" : "disabled"} onclick="PBrainCourseHub.openCProgramById('${nextProg ? escapeHtml(String(nextProg.id).replace(/\\/g, "\\\\").replace(/'/g, "\\'")) : ""}')">Next Program →</button>
        </div>
      </div>`;
  }

  function renderCourseHomeTab() {
    ensureHubState();
    const lessons = courseData.lessons || [];
    const programs = courseData.programs || [];
    const projects = courseData.projects || [];
    const frameworks = courseData.frameworks || [];
    const tests = courseData.tests || [];
    const commands = courseData.commands || [];
    const quizzes = normalizeQuizzes(courseData.quizzes);
    const interviews = normalizeInterviews(courseData.interviews);
    const activeTheme = getActiveCourseTheme() || COURSE_THEMES.lang_c;
    const accent = activeTheme.accent;
    const lastOpened = appState.lastOpenedLessonByTrack[trackMeta.id];
    const firstLesson = lessons[0];
    const continueLabel = lastOpened
      ? `Continue #${lastOpened.number}: ${lastOpened.title}`
      : (firstLesson ? `Start #${firstLesson.number || 1}: ${firstLesson.topicName || firstLesson.title}` : "Browse Curriculum");
    const continueIdx = lastOpened && Number.isFinite(lastOpened.idx) ? lastOpened.idx : 0;

    // 1. Colored Course Hero Banner
    const isC = trackMeta.id === "lang_c";
    const isJavaHome = trackMeta.id === "lang_java";
    const isHtmlCssHome = trackMeta.id === "lang_html_css";
    const isRHome = trackMeta.id === "r_programming";
    const hideProjIvHome = isJavaHome || isHtmlCssHome;
    const hideIvHome = hideProjIvHome || isRHome;
    const heroMetrics = isC
      ? [
          lessons.length ? `${lessons.length} Lessons` : "",
          programs.length ? `${programs.length} Programs` : ""
        ].filter(Boolean)
      : [
          lessons.length ? `${lessons.length} Lessons` : "",
          programs.length ? `${programs.length} Programs` : "",
          !hideProjIvHome && projects.length ? `${projects.length} Projects` : "",
          quizzes.length ? `${quizzes.length} Quizzes` : "",
          coursePracticeList.length ? `${coursePracticeList.length} Practice` : ""
        ].filter(Boolean);
    const heroHtml = `
      <div class="course-hero-banner" style="--hero-bg:${escapeHtml(activeTheme.deep)};--hero-bg-end:${escapeHtml(activeTheme.accent)};">
        <div class="course-hero-top">
          <span class="course-hero-kicker">${escapeHtml(trackMeta.category)} • ${escapeHtml(trackMeta.level)}</span>
          <span class="course-hero-emblem" aria-hidden="true">${escapeHtml(trackMeta.short || trackMeta.title.slice(0, 3))}</span>
        </div>
        <h2 class="course-hero-title">${escapeHtml(trackMeta.title)} Dashboard</h2>
        <p class="course-hero-sub">${escapeHtml(trackMeta.subtitle || trackMeta.summary || "")}</p>
        ${heroMetrics.length ? `<div class="course-hero-metrics">${heroMetrics.map(m => `<span class="course-hero-metric">${escapeHtml(m)}</span>`).join("")}</div>` : ""}
        <div class="course-hero-cta-row">
          ${lessons.length ? `<button class="course-continue-btn" onclick="PBrainCourseHub.jumpToLessonIndex(${continueIdx})" type="button">▶ ${escapeHtml(continueLabel)}</button>` : ""}
          ${isC && programs.length ? `<button class="course-hero-ghost-btn" onclick="PBrainCourseHub.setTab('programs')" type="button">💻 Browse Programs (${programs.length})</button>` : ""}
          ${!isC && coursePracticeList.length ? `<button class="course-hero-ghost-btn" onclick="PBrainCourseHub.setTab('practice')" type="button">⚡ Practice Zone (${coursePracticeList.length})</button>` : ""}
          ${trackMeta.id === "lang_html_css" ? `<button class="course-hero-ghost-btn" onclick="PBrainCourseHub.setTab('editor')" type="button">&lt;/&gt; Open Live Editor</button>` : ""}
          ${trackMeta.id === "r_programming" && typeof PBrainVisuals !== "undefined" && Array.isArray(PBrainVisuals.R_GRAPH_EXAMPLES) ? `<button class="course-hero-ghost-btn" onclick="PBrainCourseHub.setTab('visuals')" type="button">📈 ${PBrainVisuals.R_GRAPH_EXAMPLES.length} R Graph Labs</button>` : ""}
          ${trackMeta.id === "data_science" ? `<button class="course-hero-ghost-btn" onclick="PBrainCourseHub.setTab('sandbox')" type="button">🧪 Analytics Sandbox</button>` : ""}
          ${trackMeta.id === "linux" ? `<button class="course-hero-ghost-btn" onclick="PBrainCourseHub.setTab('terminal')" type="button">🐚 Launch CLI Shell</button>` : ""}
        </div>
      </div>`;

    // 2. Workspace Action Tiles (2-Column Grid — strictly themed to the active course accent)
    const tiles = [];
    if (isC) {
      if (lessons.length) {
        tiles.push({ title: `All Lessons (${lessons.length})`, sub: `${lessons.length} structured C lessons with explanations`, icon: "📘", color: accent, action: "PBrainCourseHub.setTab('lessons')" });
      }
      if (programs.length) {
        tiles.push({ title: `C Programs (${programs.length})`, sub: "Coding questions, C source code, outputs & test cases", icon: "💻", color: accent, action: "PBrainCourseHub.setTab('programs')" });
      }
    } else {
      tiles.push({ title: "All Lessons & Theory", sub: `${lessons.length} structured lessons with examples`, icon: "📘", color: accent, action: "PBrainCourseHub.setTab('lessons')" });
      if (coursePracticeList.length) {
        tiles.push({ title: `${trackMeta.short} Practice Zone`, sub: `${coursePracticeList.length} interactive course exercises`, icon: "⚡", color: accent, action: "PBrainCourseHub.setTab('practice')" });
      }
      if (trackMeta.id === "lang_java") {
        const algoCount = (typeof ALGORITHMS !== "undefined" && Array.isArray(ALGORITHMS)) ? ALGORITHMS.length : 0;
        if (algoCount > 0) tiles.push({ title: "Java Graph Visual Lab", sub: `${algoCount} animated graph algorithms in Java/Python`, icon: "🔗", color: accent, action: "navigateTo('java-algorithms')" });
      }
      if (trackMeta.id === "lang_html_css") {
        tiles.push({ title: "HTML & CSS Live Editor", sub: "Mobile / Tablet / Desktop preview & validator", icon: "</>", color: accent, action: "PBrainCourseHub.setTab('editor')" });
      }
      if (trackMeta.id === "r_programming" && typeof PBrainVisuals !== "undefined" && Array.isArray(PBrainVisuals.R_GRAPH_EXAMPLES)) {
        tiles.push({ title: "R Statistical Graph Labs", sub: `${PBrainVisuals.R_GRAPH_EXAMPLES.length} base R & ggplot2 interactive plots`, icon: "📊", color: accent, action: "PBrainCourseHub.setTab('visuals')" });
      }
      if (trackMeta.id === "data_science") {
        tiles.push({ title: "Analytics Sandbox", sub: "Run Python, R & SQL queries + inline plots", icon: "🧪", color: accent, action: "PBrainCourseHub.setTab('sandbox')" });
      }
      if (trackMeta.id === "linux" && commands.length) {
        tiles.push({ title: `Commands Guide (${commands.length})`, sub: "Searchable flags, syntax & quick Bash", icon: "⌘", color: accent, action: "PBrainCourseHub.setTab('commands')" });
        tiles.push({ title: "Bash & C Terminal", sub: "Sandbox shell + remote Judge0 compiler", icon: ">_", color: accent, action: "PBrainCourseHub.setTab('terminal')" });
      }
      if (programs.length) {
        tiles.push({ title: `Runnable Programs (${programs.length})`, sub: "Copy, run and inspect output step-by-step", icon: "💻", color: accent, action: "PBrainCourseHub.setTab('programs')" });
      }
      if (tests.length) {
        tiles.push({ title: `Module Tests (${tests.length})`, sub: "MCQs, fill-in-blank & coding drills", icon: "📝", color: accent, action: "PBrainCourseHub.setTab('tests')" });
      }
      if (!hideProjIvHome && projects.length) {
        tiles.push({ title: `Mini-Projects (${projects.length})`, sub: "Guided end-to-end builds & checklists", icon: "🚀", color: accent, action: "PBrainCourseHub.setTab('projects')" });
      }
      if (quizzes.length) {
        tiles.push({ title: `Course Quizzes (${quizzes.length})`, sub: "Track quiz mastery & save score history", icon: "❓", color: accent, action: "PBrainCourseHub.setTab('quizzes')" });
      }
      const mappedIvCats = COURSE_INTERVIEW_MAP[trackMeta.id] || [];
      const mappedIvTotal = mappedIvCats.reduce((sum, catId) => {
        if (typeof PBrainInterview !== "undefined" && PBrainInterview.getCategorySummary) {
          return sum + (Number(PBrainInterview.getCategorySummary(catId)?.total) || 0);
        }
        return sum;
      }, 0);
      if (!hideIvHome && (interviews.length || mappedIvCats.length)) {
        const ivCountLabel = mappedIvTotal > 0 ? `${mappedIvTotal} MCQs` : (interviews.length ? `${interviews.length}` : "Practice");
        const ivSub = mappedIvTotal > 0
          ? `${mappedIvTotal} Verified Interview MCQs${interviews.length ? ` + ${interviews.length} Course Q&As` : ""}`
          : (mappedIvCats.length ? `${mappedIvCats.length} Interview MCQ sets${interviews.length ? ` + ${interviews.length} Course Q&As` : ""}` : "Role-specific Q&A with code takeaways");
        tiles.push({ title: `Interview Prep (${ivCountLabel})`, sub: ivSub, icon: "🎯", color: accent, action: "PBrainCourseHub.setTab('interviews')" });
      }
    }

    const tilesHtml = `
      <div class="course-section-heading"><span>Learning Workspace</span><span class="section-sub">${isC ? "Open C Lessons or Practical Programs" : `Open dedicated ${escapeHtml(trackMeta.short)} modules`}</span></div>
      <div class="workspace-tiles-grid">
        ${tiles.map(tl => `
          <button class="workspace-tile" onclick="${tl.action}" type="button">
            <div class="workspace-tile-icon" style="background:${escapeHtml(tl.color)}1a;color:${escapeHtml(tl.color)};">${tl.icon}</div>
            <div class="workspace-tile-copy">
              <div class="workspace-tile-title">${escapeHtml(tl.title)}</div>
              <div class="workspace-tile-sub">${escapeHtml(tl.sub)}</div>
            </div>
            <span class="workspace-tile-arrow">→</span>
          </button>`).join("")}
      </div>`;

    // 3. Learning Level Progress Jump Cards (Beginner / Intermediate / Advanced / Expert)
    const lvlStats = ["BEGINNER", "INTERMEDIATE", "ADVANCED", "EXPERT"].map(lv => {
      const items = lessons.map((l, idx) => ({ l, idx })).filter(x => normalizeLevel(x.l.level) === lv);
      const doneCnt = items.filter(x => isLessonDone(trackMeta.id, x.l, x.idx)).length;
      return { lv, count: items.length, doneCnt };
    }).filter(x => x.count > 0);

    const levelsHtml = lvlStats.length ? `
      <div class="course-section-heading"><span>Learning Levels</span><span class="section-sub">Click a level to open filtered lessons</span></div>
      <div class="course-level-cards-grid">
        ${lvlStats.map(s => {
          const pct = Math.round((s.doneCnt / Math.max(1, s.count)) * 100);
          return `<button class="course-level-jump-card" onclick="PBrainCourseHub.openFilteredLessons('${s.lv}')" type="button">
            <div class="section-head"><strong style="font-size:0.84rem;">${escapeHtml(s.lv)}</strong><span class="diff-badge ${s.doneCnt === s.count ? "done" : ""}">${s.doneCnt}/${s.count}</span></div>
            <div class="progress-track"><div class="progress-fill" style="width:${pct}%;background:${escapeHtml(accent)};"></div></div>
            <span class="section-sub">${pct}% completed • View ${s.count} topics →</span>
          </button>`;
        }).join("")}
      </div>` : "";

    // 4. Course-Specific Structured Sections & Overview Cards (NO raw JSON.stringify!)
    const ov = courseData.overview && typeof courseData.overview === "object" ? courseData.overview : {};
    let structuredHtml = "";

    if (trackMeta.id === "lang_c") {
      const kannadaOn = !!appState.cKannadaMode;
      const mods = Array.isArray(courseData.modules) ? courseData.modules : [];
      structuredHtml += `
        <div class="course-section-heading">
          <span>C Structured Syllabus Modules (${mods.length})</span>
          <button class="c-kannada-pill ${kannadaOn ? "active" : ""}" onclick="PBrainCourseHub.toggleCKannada()" type="button">ಕನ್ನಡ ${kannadaOn ? "ON ✓" : "OFF"}</button>
        </div>
        <div class="grid-2">
          ${mods.map(m => `<div class="card">
            <div class="section-head">
              <div style="font-weight:800;font-size:0.88rem;">Module ${m.number || ""}: ${escapeHtml(m.title)}</div>
              <span class="diff-badge">${(m.topics || []).length} Topics</span>
            </div>
            ${kannadaOn && m.kannadaTitle ? `<div style="font-size:0.8rem;font-weight:700;color:var(--indigo);">${escapeHtml(m.kannadaTitle)}</div>` : ""}
            <div class="section-sub">${escapeHtml(m.summary || "")}</div>
            ${(m.topics || []).map(tp => `<div class="sample-box" style="padding:8px;">
              <div style="font-weight:700;font-size:0.8rem;">${escapeHtml(tp.title)}</div>
              <div style="font-size:0.76rem;color:var(--text-secondary);margin-top:2px;">${escapeHtml(tp.englishExplanation || "")}</div>
              ${kannadaOn && tp.kannadaMeaning ? `<div style="font-size:0.75rem;color:var(--indigo);margin-top:3px;">${escapeHtml(tp.kannadaMeaning)}</div>` : ""}
              ${tp.codeExample ? `<pre class="code-pre" style="margin-top:5px;">${escapeHtml(tp.codeExample)}</pre>` : ""}
            </div>`).join("")}
          </div>`).join("")}
        </div>`;

      structuredHtml += renderIntroCards("C Introduction Topics", ov.introTopics);
      structuredHtml += renderComparisonTable("Language Lineage: BCPL vs B vs C", ["Aspect", "BCPL", "B", "C Language"], ov.languageLineage, r => [r.aspect, r.bcpl, r.bLang, r.cLang]);
      structuredHtml += renderTimelineGrid("C Standards Timeline (K&R to C23)", ov.standardsTimeline);
      structuredHtml += renderPairGrid("Key Features of C", ov.features);
      structuredHtml += renderBullets("Why Learn C", ov.whyLearnC);
      structuredHtml += renderBullets("Why Students Should Master C", ov.studentImportance);
      structuredHtml += `<div class="grid-2">${renderBullets("Advantages", ov.advantages)}${renderBullets("Disadvantages", ov.disadvantages)}</div>`;
      structuredHtml += renderPairGrid("Real-World C Applications", ov.applications);
      structuredHtml += renderPairGrid("GCC Compiler & IDE Setup", ov.gccAndIdeSetup);

      if (Array.isArray(courseData.history) && courseData.history.length) {
        structuredHtml += `<div class="course-section-heading"><span>History &amp; Evolution of C (${courseData.history.length} Briefs)</span></div>
          <div class="grid-2">${courseData.history.map(h => `<div class="sample-box">
            <div style="font-weight:800;font-size:0.84rem;">${h.number || ""}. ${escapeHtml(h.title || "")}</div>
            <p style="font-size:0.77rem;color:var(--text-secondary);margin:4px 0;">${escapeHtml(h.summary || "")}</p>
            ${renderBullets("Key Highlights", h.keyPoints)}
          </div>`).join("")}</div>`;
      }
    } else if (trackMeta.id === "lang_cpp") {
      structuredHtml += `
        ${ov.whatIsCpp ? `<div class="explain-box"><span>📘</span><div><strong>What is C++?</strong> ${escapeHtml(ov.whatIsCpp)}</div></div>` : ""}
        ${ov.creatorOverview ? `<div class="sample-box"><strong>Creator &amp; Origins:</strong> <span style="font-size:0.79rem;color:var(--text-secondary);">${escapeHtml(ov.creatorOverview)}</span></div>` : ""}
        ${renderPairGrid("C vs C++ Relationship", ov.cVsCppRelationship)}
        ${renderPairGrid("Historical Milestones", ov.milestones)}
        ${renderTimelineGrid("C++ Standards Timeline (C++98 – C++23)", ov.standards)}
        ${renderPairGrid("Key Features of C++", ov.features)}
        <div class="grid-2">${renderBullets("Advantages", ov.advantages)}${renderBullets("Disadvantages", ov.disadvantages)}</div>
        ${renderPairGrid("Industry Applications", ov.applications)}
        ${renderPairGrid("C++ Compiler & IDE Setup Steps", ov.installationSteps)}`;
    } else if (trackMeta.id === "lang_python") {
      structuredHtml += `
        ${ov.whatIsPython ? `<div class="explain-box"><span>🐍</span><div><strong>What is Python?</strong> ${escapeHtml(ov.whatIsPython)}</div></div>` : ""}
        ${ov.creatorOverview ? `<div class="sample-box"><strong>Creator (Guido van Rossum):</strong> <span style="font-size:0.79rem;color:var(--text-secondary);">${escapeHtml(ov.creatorOverview)}</span></div>` : ""}
        ${ov.whyCreated ? `<div class="sample-box"><strong>Why Python Was Created:</strong> <span style="font-size:0.79rem;color:var(--text-secondary);">${escapeHtml(ov.whyCreated)}</span></div>` : ""}
        ${renderComparisonTable("Python 2 vs Python 3", ["Aspect", "Python 2 (Legacy)", "Python 3 (Modern)"], ov.python2VsPython3, r => [r.aspect, r.python2, r.python3])}
        ${renderTimelineGrid("Recent Python Releases", ov.latestVersions)}
        ${renderPairGrid("Python History Milestones", ov.milestones)}
        ${renderPairGrid("Core Python Features", ov.features)}
        <div class="grid-2">${renderBullets("Why Students Learn Python", ov.whyStudentsLearn)}${renderBullets("Career Opportunities", ov.careerOpportunities)}</div>
        <div class="grid-2">${renderBullets("Advantages", ov.advantages)}${renderBullets("Disadvantages", ov.disadvantages)}</div>
        ${renderPairGrid("Applications", ov.applications)}
        ${renderPairGrid("Installation & Virtual Environment Setup", ov.installationSteps)}`;
    } else if (trackMeta.id === "lang_java") {
      structuredHtml += `
        ${ov.ltsExplanation ? `<div class="explain-box"><span>☕</span><div><strong>Java LTS (${escapeHtml(ov.defaultTargetVersion || "Java 21/25")}):</strong> ${escapeHtml(ov.ltsExplanation)} ${ov.latestFeatureVersion ? "Latest: " + escapeHtml(ov.latestFeatureVersion) : ""}</div></div>` : ""}
        ${renderIntroCards("Java Core Concepts", ov.introTopics)}
        ${Array.isArray(ov.editions) && ov.editions.length ? `
          <div class="course-section-heading">Java Platform Editions</div>
          <div class="grid-3">${ov.editions.map(ed => `<div class="sample-box">
            <div style="font-weight:800;color:var(--accent-amber-text);">${escapeHtml(ed.edition || "")}</div>
            <div style="font-size:0.78rem;font-weight:700;margin:2px 0;">${escapeHtml(ed.fullName || "")}</div>
            <div style="font-size:0.75rem;color:var(--text-secondary);margin-bottom:4px;">${escapeHtml(ed.primaryUse || "")}</div>
            ${renderBullets("Key Technologies", ed.keyTechnologies)}
          </div>`).join("")}</div>` : ""}
        ${renderPairGrid("JDK vs JRE vs JVM Breakdown", ov.jdkJreJvmBreakdown)}
        ${renderPairGrid("JVM Architecture Execution Pipeline", ov.jvmArchitectureSteps)}
        ${renderComparisonTable("Java vs JavaScript Comparison", ["Aspect", "Java", "JavaScript"], ov.javaVsJavascript, r => [r.aspect, r.javaDetail, r.javascriptDetail])}
        ${renderTimelineGrid("Java Versions & LTS Timeline", ov.versionsTimeline)}
        ${renderPairGrid("Key Java Features", ov.features)}
        <div class="grid-2">${renderBullets("Why Students Learn Java", ov.whyStudentsLearn)}${renderBullets("Career Paths", ov.careerOpportunities)}</div>
        <div class="grid-2">${renderBullets("Advantages", ov.advantages)}${renderBullets("Disadvantages", ov.disadvantages)}</div>
        ${renderPairGrid("Applications", ov.applications)}
        ${renderPairGrid("JDK & IDE Installation Setup", ov.jdkAndIdeSetup)}`;
    } else if (trackMeta.id === "lang_html_css") {
      const trioPreview = typeof PBrainHtmlCssEngine !== "undefined"
        ? PBrainHtmlCssEngine.buildCombinedDocument(ov.combinedTrioHtml || "", ov.combinedTrioCss || "")
        : `<style>${ov.combinedTrioCss || ""}</style>${ov.combinedTrioHtml || ""}`;
      structuredHtml += `
        ${renderPairGrid("How Browsers Render HTML, CSS & JS", ov.browserWorkflowSteps)}
        ${renderComparisonTable("The Web Trio: HTML vs CSS vs JS", ["Aspect", "HTML Role", "CSS Role", "JavaScript Role"], ov.webTrioComparison, r => [r.aspect, r.htmlRole, r.cssRole, r.jsRole])}
        ${ov.combinedTrioHtml ? `
          <div class="card" style="border-color:rgba(225,29,72,0.35);">
            <div class="section-head">
              <div><div class="section-title">Combined Real Example: Semantic HTML + CSS Styling</div><div class="section-sub">${escapeHtml(ov.combinedTrioExplanation || "")}</div></div>
              <button class="btn btn-primary" onclick="PBrainCourseHub.openCombinedTrioInEditor()" type="button">Edit in Live Editor →</button>
            </div>
            <iframe class="html-preview-frame" style="height:210px;" sandbox="allow-scripts" srcdoc="${escapeHtml(trioPreview)}"></iframe>
          </div>` : ""}
        ${Array.isArray(ov.cssTypes) && ov.cssTypes.length ? `
          <div class="course-section-heading">3 Ways to Apply CSS (Inline, Internal, External)</div>
          <div class="grid-3">${ov.cssTypes.map(ct => `<div class="card">
            <div style="font-weight:800;font-size:0.86rem;color:var(--accent-rose-text);">${escapeHtml(ct.title || "")}</div>
            <p style="font-size:0.77rem;color:var(--text-secondary);">${escapeHtml(ct.summary || "")}</p>
            ${ct.codeExample ? `<pre class="code-pre">${escapeHtml(ct.codeExample)}</pre>` : ""}
            ${renderBullets("Pros", ct.pros)}
            ${renderBullets("Cons", ct.cons)}
            ${ct.whenToUse ? `<div class="section-sub"><strong>Best for:</strong> ${escapeHtml(ct.whenToUse)}</div>` : ""}
          </div>`).join("")}</div>` : ""}
        ${renderIntroCards("HTML5 Foundations", ov.htmlIntroTopics)}
        ${renderIntroCards("CSS3 Foundations", ov.cssIntroTopics)}
        ${renderTimelineGrid("HTML Evolution Timeline", ov.htmlVersionsTimeline)}
        ${renderTimelineGrid("CSS Evolution Timeline", ov.cssVersionsTimeline)}
        ${renderIntroCards("HTML & Web History", ov.htmlHistoryTopics)}
        ${renderIntroCards("CSS History", ov.cssHistoryTopics)}`;
    } else if (trackMeta.id === "r_programming") {
      structuredHtml += `
        ${ov.currentStableVersion ? `<div class="explain-box"><span>📊</span><div><strong>Latest R Release: ${escapeHtml(ov.currentStableVersion)}</strong> (“${escapeHtml(ov.currentCodename || "")}” • ${escapeHtml(ov.currentReleaseDate || "")})<br/>${escapeHtml(ov.whatIsR || "")}</div></div>` : ""}
        <div class="grid-2">
          ${ov.fullFormAndMeaning ? `<div class="sample-box"><strong>Name Origin:</strong><div style="font-size:0.77rem;color:var(--text-secondary);margin-top:3px;">${escapeHtml(ov.fullFormAndMeaning)}</div></div>` : ""}
          ${ov.whyDeveloped ? `<div class="sample-box"><strong>Why R Was Developed:</strong><div style="font-size:0.77rem;color:var(--text-secondary);margin-top:3px;">${escapeHtml(ov.whyDeveloped)}</div></div>` : ""}
          ${ov.creatorsOverview ? `<div class="sample-box"><strong>Creators (Ihaka &amp; Gentleman):</strong><div style="font-size:0.77rem;color:var(--text-secondary);margin-top:3px;">${escapeHtml(ov.creatorsOverview)}</div></div>` : ""}
          ${ov.relationshipWithS ? `<div class="sample-box"><strong>S Language Heritage:</strong><div style="font-size:0.77rem;color:var(--text-secondary);margin-top:3px;">${escapeHtml(ov.relationshipWithS)}</div></div>` : ""}
        </div>
        <div class="grid-3">
          ${ov.whatIsCran ? `<div class="sample-box"><strong>CRAN:</strong><div style="font-size:0.76rem;color:var(--text-secondary);margin-top:3px;">${escapeHtml(ov.whatIsCran)}</div></div>` : ""}
          ${ov.whatIsRStudio ? `<div class="sample-box"><strong>RStudio IDE:</strong><div style="font-size:0.76rem;color:var(--text-secondary);margin-top:3px;">${escapeHtml(ov.whatIsRStudio)}</div></div>` : ""}
          ${ov.whatIsPosit ? `<div class="sample-box"><strong>Posit (PBC):</strong><div style="font-size:0.76rem;color:var(--text-secondary);margin-top:3px;">${escapeHtml(ov.whatIsPosit)}</div></div>` : ""}
        </div>
        ${renderComparisonTable("R vs Python for Data & Statistics", ["Aspect", "R Programming", "Python"], ov.rVsPython, r => [r.aspect, r.leftCol, r.rightCol])}
        ${renderComparisonTable("R Engine vs RStudio IDE", ["Aspect", "R Runtime", "RStudio IDE"], ov.rVsRStudio, r => [r.aspect, r.leftCol, r.rightCol])}
        ${Array.isArray(ov.rstudioPanels) && ov.rstudioPanels.length ? `
          <div class="course-section-heading">RStudio Panels Workspace Guide</div>
          <div class="grid-2">${ov.rstudioPanels.map(pn => `<div class="sample-box">
            <div class="section-head"><strong>${escapeHtml(pn.paneName || "")}</strong><span class="diff-badge">${escapeHtml(pn.position || "")}</span></div>
            <div style="font-size:0.77rem;color:var(--text-secondary);margin:3px 0;">${escapeHtml(pn.role || "")}</div>
            ${renderBullets("Common Actions", pn.commonActions)}
          </div>`).join("")}</div>` : ""}
        ${renderTimelineGrid("R Version History", ov.versionHistory)}
        ${renderPairGrid("R Workflow Steps", ov.workflowSteps)}
        ${renderPairGrid("Role in Data Science & AI", ov.roleInDataAndAi)}
        ${renderPairGrid("Core Features of R", ov.features)}
        <div class="grid-2">${renderBullets("Advantages", ov.advantages)}${renderBullets("Disadvantages", ov.disadvantages)}</div>
        ${renderPairGrid("Applications", ov.applications)}
        ${renderPairGrid("OS Installation Steps", ov.osInstallSteps)}`;
    } else if (trackMeta.id === "data_science") {
      const modGroups = groupLessonsByModule(lessons);
      structuredHtml += `
        <div class="course-section-heading"><span>Data Science Syllabus Modules (${modGroups.length})</span></div>
        <div class="course-level-cards-grid">
          ${modGroups.map((g, gi) => {
            const pct = Math.round((g.done / Math.max(1, g.count)) * 100);
            return `<button class="course-level-jump-card" onclick="PBrainCourseHub.openModuleLessonsById('${escapeJsAttr(g.id)}')" type="button">
              <div class="section-head"><strong style="font-size:0.82rem;">${gi + 1}. ${escapeHtml(g.key)}</strong><span class="diff-badge">${g.done}/${g.count}</span></div>
              <div class="progress-track"><div class="progress-fill" style="width:${pct}%;background:var(--course-bar-grad, #059669);"></div></div>
            </button>`;
          }).join("")}
        </div>
        ${ov.samplePipelinePython ? `
          <div class="card" style="border-color:var(--course-accent-border, rgba(5,150,105,0.35));">
            <div class="section-head">
              <div><div class="section-title">End-to-End Analytics Mini-Pipeline (Python)</div><div class="section-sub">Test interactive Python/R/SQL analytics inside the Sandbox</div></div>
              <button class="btn btn-primary" onclick="PBrainCourseHub.runDsPipelineInSandbox()" type="button">▶ Run Pipeline in Sandbox →</button>
            </div>
            <pre class="code-pre">${escapeHtml(ov.samplePipelinePython)}</pre>
            ${ov.samplePipelineOutput ? `<div class="result-box"><strong>Expected Result:</strong> <code>${escapeHtml(ov.samplePipelineOutput)}</code></div>` : ""}
          </div>` : ""}
        ${renderIntroCards("Data Science Core Highlights", ov.introHighlights)}
        ${renderPairGrid("6-Stage Data Science Lifecycle", ov.lifecycleStages)}
        ${renderComparisonTable("Data Science Technology Stack (Python vs R vs SQL)", ["Tool", "Primary Role", "Key Strength", "Ideal Use Case"], ov.stackComparison, r => [r.tool, r.primaryRole, r.strength, r.idealUseCase])}
        ${renderIntroCards("Data Roles & Responsibilities", ov.roleResponsibilities)}
        ${renderTimelineGrid("History & Evolution of Data Science", ov.historyTimeline)}`;
    } else if (trackMeta.id === "machine_learning") {
      const modGroups = groupLessonsByModule(lessons);
      structuredHtml += `
        <div class="course-section-heading"><span>Machine Learning Syllabus Modules (${modGroups.length})</span></div>
        <div class="course-level-cards-grid">
          ${modGroups.map((g, gi) => {
            const pct = Math.round((g.done / Math.max(1, g.count)) * 100);
            return `<button class="course-level-jump-card" onclick="PBrainCourseHub.openModuleLessonsById('${escapeJsAttr(g.id)}')" type="button">
              <div class="section-head"><strong style="font-size:0.8rem;">${gi + 1}. ${escapeHtml(g.key)}</strong><span class="diff-badge">${g.done}/${g.count}</span></div>
              <div class="progress-track"><div class="progress-fill" style="width:${pct}%;background:var(--course-bar-grad, #e11d48);"></div></div>
            </button>`;
          }).join("")}
        </div>
        ${renderIntroCards("ML Conceptual Foundations", ov.introTopics)}
        ${renderComparisonTable("AI vs Machine Learning vs Deep Learning", ["Aspect", "Artificial Intelligence", "Machine Learning", "Deep Learning"], ov.aiMlDlComparison, r => [r.aspect, r.artificialIntelligence, r.machineLearning, r.deepLearning])}
        ${renderTimelineGrid("Evolution Timeline of Machine Learning", ov.evolutionTimeline)}
        ${renderPairGrid("Key Features of Machine Learning", ov.features)}
        ${renderBullets("Why Learn Machine Learning", ov.whyLearnMl)}
        <div class="grid-2">${renderBullets("Advantages", ov.advantages)}${renderBullets("Disadvantages", ov.disadvantages)}</div>
        ${renderPairGrid("Real-World ML Applications", ov.applications)}
        ${renderPairGrid("Python & Environment Setup", ov.pythonAndEnvSetup)}`;
    } else if (trackMeta.id === "ai") {
      const allMods = groupLessonsByModule(lessons);
      const qAi = aiModuleSearch.trim().toLowerCase();
      const visMods = allMods.filter(m => !qAi || m.key.toLowerCase().includes(qAi));
      structuredHtml += `
        <div class="course-section-heading">
          <span>AI Curriculum Modules (${allMods.length})</span>
          <input class="search-input" style="max-width:260px;min-height:36px;" value="${escapeHtml(aiModuleSearch)}" placeholder="Search AI modules..." oninput="PBrainCourseHub.setAiModuleSearch(this.value)" />
        </div>
        <div class="course-level-cards-grid">
          ${visMods.map((g, gi) => {
            const pct = Math.round((g.done / Math.max(1, g.count)) * 100);
            return `<button class="course-level-jump-card" onclick="PBrainCourseHub.openModuleLessonsById('${escapeJsAttr(g.id)}')" type="button">
              <div class="section-head"><strong style="font-size:0.8rem;">${gi + 1}. ${escapeHtml(g.key)}</strong><span class="diff-badge">${g.done}/${g.count}</span></div>
              <div class="progress-track"><div class="progress-fill" style="width:${pct}%;background:var(--course-bar-grad, #d97706);"></div></div>
            </button>`;
          }).join("")}
        </div>
        ${renderIntroCards("AI Foundations", ov.introTopics)}
        ${renderComparisonTable("AI vs ML vs DL vs Data Science", ["Aspect", "AI", "Machine Learning", "Deep Learning", "Data Science"], ov.paradigmComparison, r => [r.aspect, r.artificialIntelligence, r.machineLearning, r.deepLearning, r.dataScience])}
        ${renderPairGrid("5 Core Pillars of Modern AI", ov.pillarsOfAi)}
        ${renderTimelineGrid("Evolution Timeline of Artificial Intelligence", ov.evolutionTimeline)}
        ${renderPairGrid("Key AI Capabilities", ov.features)}
        <div class="grid-2">${renderBullets("Advantages", ov.advantages)}${renderBullets("Disadvantages", ov.disadvantages)}</div>
        ${renderPairGrid("Real-World AI Applications", ov.applications)}
        ${renderPairGrid("Python & AI Toolchain Setup", ov.pythonAndToolsSetup)}`;
    } else if (trackMeta.id === "linux") {
      const allMods = groupLessonsByModule(lessons);
      const lxMods = typeof PBrainLinux !== "undefined" && Array.isArray(PBrainLinux.LINUX_MODULES) ? PBrainLinux.LINUX_MODULES : [];
      const doneProjects = projects.filter(pr => (appState.completedLessonIds || []).includes(`project::linux::${pr.id}`)).length;
      const doneMissions = (appState.completedMissions || []).length;
      const totalMissions = typeof PBrainLinux !== "undefined" && PBrainLinux.MISSIONS ? PBrainLinux.MISSIONS.length : 24;
      const coreModStats = [];
      for (let mn = 1; mn <= 16; mn++) {
        const key = `MODULE_${mn}`;
        const matchedMod = lessons.map((l, idx) => ({ l, idx })).filter(x => x.l.module === key);
        const doneMod = matchedMod.filter(x => isLessonDone("linux", x.l, x.idx)).length;
        const pctMod = matchedMod.length ? Math.round((doneMod / matchedMod.length) * 100) : 0;
        coreModStats.push({ num: mn, key, done: doneMod, total: matchedMod.length, pct: pctMod });
      }
      const coreDoneSum = coreModStats.reduce((a, b) => a + b.done, 0);
      const coreTotalSum = coreModStats.reduce((a, b) => a + b.total, 0) || 1;
      const coreOverallPct = Math.round((coreDoneSum / coreTotalSum) * 100);
      const gitLessons = lessons.map((l, idx) => ({ l, idx })).filter(x => x.l.module === "MODULE_17");
      const gitDone = gitLessons.filter(x => isLessonDone("linux", x.l, x.idx)).length;
      const gitPct = gitLessons.length ? Math.round((gitDone / gitLessons.length) * 100) : 0;
      structuredHtml += `
        ${ov.terminalEnvironmentNote ? `<div class="explain-box"><span>🖥️</span><div><strong>Simulated Sandbox vs Remote Compiler:</strong> Quick Shell &amp; Interactive CLI simulate commands safely in browser memory (never executing on host OS). Topic Code Runners &amp; Terminal Compiler run Bash 5.0 / GCC remotely.</div></div>` : ""}
        <div class="linux-progress-chart-card" aria-label="16-Module Linux Progress Chart">
          <div class="section-head" style="margin-bottom:8px;">
            <div>
              <div style="font-weight:800;font-size:0.92rem;">📊 16-Module Progress Chart</div>
              <div class="section-sub">Click any module bar to open its lessons • Updates live as you complete topics</div>
            </div>
            <span class="diff-badge">${coreDoneSum}/${coreTotalSum} (${coreOverallPct}%)</span>
          </div>
          <div class="linux-progress-bars" role="list">
            ${coreModStats.map(s => `
              <button class="linux-bar-col" type="button" role="listitem"
                title="Module ${s.num}: ${s.done}/${s.total} topics (${s.pct}%)"
                aria-label="Module ${s.num}: ${s.done} of ${s.total} completed (${s.pct}%)"
                onclick="PBrainCourseHub.openModuleLessons('${s.key}')">
                <span class="linux-bar-pct">${s.pct}%</span>
                <span class="linux-bar-track">
                  <span class="linux-bar-fill" style="height:${s.pct}%;"></span>
                </span>
                <span class="linux-bar-lbl">M${s.num}</span>
              </button>
            `).join("")}
          </div>
          ${gitLessons.length ? `
            <button class="linux-git-chart-pill" type="button" onclick="PBrainCourseHub.openModuleLessons('MODULE_17')">
              <span>🌿 Bonus • M17: Git &amp; Linux Developer Workflow</span>
              <strong>${gitDone}/${gitLessons.length} (${gitPct}%) →</strong>
            </button>
          ` : ""}
        </div>
        <div class="course-section-heading">
          <span>Linux Programming Dashboard — 15 Core Modules</span>
          <span class="section-sub">${doneProjects}/${projects.length} Projects • ${doneMissions}/${totalMissions} CLI Missions</span>
        </div>
        ${lxMods.length ? `
          <div class="linux-module-grid">
            ${lxMods.map(m => {
              const matched = getLinuxModuleMatchedLessons(m, lessons);
              const doneCnt = matched.filter(x => isLessonDone("linux", x.l, x.idx)).length;
              const pct = matched.length ? Math.round((doneCnt / matched.length) * 100) : (m.action === "projects" && projects.length ? Math.round((doneProjects / projects.length) * 100) : m.action === "missions" ? Math.round((doneMissions / totalMissions) * 100) : 0);
              return `<div class="linux-module-card">
                <div class="section-head">
                  <div class="icon-header-left">
                    <div class="sq-icon-badge" style="background:${escapeHtml(m.color)}1f;color:${escapeHtml(m.color)};">${m.icon}</div>
                    <div>
                      <div style="font-weight:800;font-size:0.86rem;">${m.number}. ${escapeHtml(m.title)}</div>
                      <span class="diff-badge">${escapeHtml(m.level)}</span>
                    </div>
                  </div>
                </div>
                <div class="section-sub">${escapeHtml(m.desc)}</div>
                <div class="progress-track"><div class="progress-fill" style="width:${pct}%;background:${escapeHtml(m.color)};"></div></div>
                <div style="display:flex;gap:6px;flex-wrap:wrap;margin-top:auto;">
                  <button class="btn btn-primary" style="min-height:38px;" onclick="PBrainCourseHub.openLinuxCurriculumModule('${escapeHtml(m.id)}')" type="button">${m.action ? "Open Section →" : `${matched.length} Topics →`}</button>
                </div>
              </div>`;
            }).join("")}
          </div>` : `
          <div class="course-level-cards-grid">
            ${allMods.map(g => {
              const pct = Math.round((g.done / Math.max(1, g.count)) * 100);
              return `<button class="course-level-jump-card" onclick="PBrainCourseHub.openModuleLessonsById('${escapeJsAttr(g.id)}')" type="button">
                <div class="section-head"><strong style="font-size:0.8rem;">${escapeHtml(g.key)}</strong><span class="diff-badge">${g.done}/${g.count}</span></div>
                <div class="progress-track"><div class="progress-fill" style="width:${pct}%;background:var(--course-bar-grad, #0284c7);"></div></div>
              </button>`;
            }).join("")}
          </div>`}
        ${renderComparisonTable("Linux vs Windows / macOS", ["Aspect", "Linux", "Windows / macOS"], ov.osComparisons, r => [r.aspect, r.linuxValue, r.comparisonValue])}
        ${Array.isArray(ov.sections) && ov.sections.length ? `
          <div class="course-section-heading">Linux Systems &amp; Architecture Briefs (${ov.sections.length})</div>
          <div class="grid-2">${ov.sections.map(s => `<div class="sample-box">
            <div style="font-weight:800;font-size:0.84rem;margin-bottom:4px;">${escapeHtml(s.title || "")}</div>
            ${s.summary ? `<div style="font-size:0.78rem;color:var(--text-secondary);margin-bottom:4px;">${escapeHtml(s.summary)}</div>` : ""}
            ${renderBullets("Highlights", s.bullets)}
          </div>`).join("")}</div>` : ""}`;
    }

    return `<div style="display:flex;flex-direction:column;gap:14px;">${heroHtml}${tilesHtml}${levelsHtml}${structuredHtml}</div>`;
  }

  // Dedicated Java Frameworks (12) Tab
  function renderJavaFrameworksTab() {
    const fws = Array.isArray(courseData.frameworks) ? courseData.frameworks : [];
    const cats = ["ALL", ...new Set(fws.map(f => f.category).filter(Boolean))];
    const filtered = fws.filter(f => javaFwCat === "ALL" || f.category === javaFwCat);
    const active = filtered.find(f => String(f.id) === String(javaFwId)) || filtered[0] || fws[0];
    ensureHubState();
    const exploredSet = new Set(appState.exploredJavaFrameworkIds || []);

    return `
      <div style="display:flex;flex-direction:column;gap:12px;">
        <div class="explain-box"><span>☕</span><div><strong>Core Java SE vs External Frameworks:</strong> Core Java ships <code>java.lang</code>, Collections, Streams, NIO &amp; JDBC interfaces. Frameworks like Spring Boot, Hibernate, Maven, Gradle &amp; JUnit 5 are external ecosystem libraries built on top of the JDK.</div></div>
        <div class="chip-row">${cats.map(c => `<button class="chip ${javaFwCat === c ? "active" : ""}" onclick="PBrainCourseHub.setJavaFwCat('${escapeHtml(c)}')" type="button">${c === "ALL" ? `All (${fws.length})` : escapeHtml(c)}</button>`).join("")}</div>
        <div class="grid-2">
          <div class="card" style="max-height:560px;overflow-y:auto;">
            <div class="section-head"><span class="section-title">Java Ecosystem (${filtered.length})</span><span class="diff-badge">${exploredSet.size}/${fws.length} Explored</span></div>
            ${filtered.map(fw => {
              const isSel = active && fw.id === active.id;
              const isExp = exploredSet.has(fw.id);
              return `<div class="dsa-list-item ${isSel ? "selected" : ""}" onclick="PBrainCourseHub.selectJavaFw('${escapeHtml(fw.id)}')">
                <div><div style="font-weight:700;font-size:0.82rem;">${fw.number}. ${escapeHtml(fw.name)}</div><div class="section-sub">${escapeHtml(fw.category || "")}</div></div>
                <span class="diff-badge ${isExp ? "done" : ""}">${isExp ? "✓ Explored" : "View"}</span>
              </div>`;
            }).join("")}
          </div>
          <div class="card" style="display:flex;flex-direction:column;gap:10px;">
            ${active ? `
              <div class="section-head">
                <div><div class="section-title">${active.number}. ${escapeHtml(active.name)}</div><div class="section-sub">${escapeHtml(active.category || "")}</div></div>
                <button class="btn ${exploredSet.has(active.id) ? "btn-emerald" : "btn-outline"}" style="min-height:36px;" onclick="PBrainCourseHub.toggleJavaFwExplored('${escapeHtml(active.id)}')" type="button">${exploredSet.has(active.id) ? "✓ Explored" : "Mark Explored"}</button>
              </div>
              <p style="font-size:0.82rem;color:var(--text-secondary);line-height:1.5;">${escapeHtml(active.summary || "")}</p>
              ${active.coreVsExternalNote ? `<div class="sample-box" style="font-size:0.78rem;"><strong>Core vs External Note:</strong> ${escapeHtml(active.coreVsExternalNote)}</div>` : ""}
              ${active.whatItDoes ? `<div class="sample-box" style="font-size:0.78rem;"><strong>What It Does:</strong> ${escapeHtml(active.whatItDoes)}</div>` : ""}
              ${active.whenToUse ? `<div class="explain-box" style="font-size:0.78rem;"><span>🎯</span><div><strong>When To Use:</strong> ${escapeHtml(active.whenToUse)}</div></div>` : ""}
              ${active.codeExample ? `<pre class="code-pre">${escapeHtml(active.codeExample)}</pre>` : ""}
              <div style="display:flex;gap:8px;flex-wrap:wrap;align-items:center;">
                ${active.codeExample ? `<button class="btn btn-primary" onclick="PBrainCourseHub.testJavaFwInCompiler('${escapeHtml(active.id)}')" type="button">▶ Test Core Java Pattern in Compiler</button>` : ""}
                ${active.runnableInCompilerNote ? `<span class="section-sub">${escapeHtml(active.runnableInCompilerNote)}</span>` : ""}
              </div>` : ""}
          </div>
        </div>
      </div>`;
  }

  // Dedicated HTML & CSS Live Editor Tab
  function ensureHtmlEditorInitialized() {
    if (!htmlEditorDoc.html && !htmlEditorDoc.css) {
      const first = HTML_PRESETS[0];
      htmlEditorDoc.title = first.title;
      htmlEditorDoc.html = first.html;
      htmlEditorDoc.css = first.css;
    }
  }

  function renderHtmlCssEditorTab() {
    ensureHubState();
    ensureHtmlEditorInitialized();
    const saved = appState.savedHtmlPages || [];
    const docPreview = typeof PBrainHtmlCssEngine !== "undefined"
      ? PBrainHtmlCssEngine.buildCombinedDocument(htmlEditorDoc.html, htmlEditorDoc.css)
      : `<style>${htmlEditorDoc.css}</style>${htmlEditorDoc.html}`;
    const vpWidth = htmlEditorDoc.viewport === "mobile" ? "375px" : htmlEditorDoc.viewport === "tablet" ? "768px" : "100%";
    const activeText = htmlEditorDoc.activeFile === "css" ? htmlEditorDoc.css : htmlEditorDoc.html;
    const lineCount = activeText ? activeText.split("\n").length : 1;
    const ev = htmlEditorDoc.evalRes;

    return `
      <div style="display:flex;flex-direction:column;gap:12px;">
        <div class="card">
          <div class="section-head">
            <div><div class="section-title">HTML &amp; CSS Live Interactive Editor</div><div class="section-sub">Edit index.html + styles.css side-by-side with live diagnostics &amp; responsive viewports</div></div>
            <button class="btn btn-primary" style="min-height:36px;" onclick="PBrainCourseHub.openHtmlFullscreen()" type="button">⛶ Fullscreen Preview</button>
          </div>
          <div class="chip-row">
            ${HTML_PRESETS.map((pr, i) => `<button class="chip ${htmlPresetIdx === i ? "active" : ""}" onclick="PBrainCourseHub.loadHtmlPreset(${i})" type="button">${escapeHtml(pr.title)}</button>`).join("")}
            ${saved.map(sp => `<button class="chip ${htmlPresetIdx === -1 && htmlEditorDoc.title === sp.title ? "active" : ""}" onclick="PBrainCourseHub.loadSavedHtmlPage('${escapeHtml(sp.id)}')" type="button">💾 ${escapeHtml(sp.title)}</button>`).join("")}
          </div>
          <div style="display:flex;gap:8px;flex-wrap:wrap;align-items:center;">
            <input class="search-input" id="hcEditorTitleInput" style="flex:1;min-width:180px;min-height:38px;" value="${escapeHtml(htmlEditorDoc.title)}" placeholder="Page title..." />
            <button class="btn btn-emerald" style="min-height:38px;" onclick="PBrainCourseHub.saveHtmlEditorPage()" type="button">💾 Save Page</button>
            <button class="btn btn-outline" style="min-height:38px;" onclick="PBrainCourseHub.validateHtmlEditor()" type="button">✓ Run Validator</button>
            <button class="btn btn-outline" style="min-height:38px;" onclick="PBrainCourseHub.resetHtmlEditor()" type="button">↺ Reset</button>
            <button class="btn btn-outline" style="min-height:38px;" onclick="PBrainCourseHub.clearHtmlEditor()" type="button">Clear</button>
          </div>
        </div>

        <div class="grid-2">
          <div class="practice-editor-card">
            <div class="practice-editor-topbar">
              <div style="display:flex;gap:6px;align-items:center;">
                <button class="chip ${htmlEditorDoc.activeFile === "html" ? "active" : ""}" onclick="PBrainCourseHub.setHtmlEditorFile('html')" type="button">index.html</button>
                <button class="chip ${htmlEditorDoc.activeFile === "css" ? "active" : ""}" onclick="PBrainCourseHub.setHtmlEditorFile('css')" type="button">styles.css</button>
                <span class="diff-badge" style="background:rgba(255,255,255,0.12);color:#e2e8f0;">${lineCount} lines</span>
              </div>
              <button class="top-pill-btn" style="min-height:30px;padding:3px 10px;" onclick="PBrainCourseHub.copyHtmlActiveCode()" type="button">Copy</button>
            </div>
            <textarea class="practice-code-textarea" id="hcLiveEditorBox" style="min-height:290px;" spellcheck="false" oninput="PBrainCourseHub.onHtmlEditorInput(this.value)">${escapeHtml(activeText)}</textarea>
          </div>

          <div class="card" style="gap:8px;">
            <div class="editor-viewport-bar">
              <strong style="font-size:0.78rem;">Viewport Preview (${escapeHtml(htmlEditorDoc.viewport.toUpperCase())})</strong>
              <div class="chip-row">
                <button class="chip ${htmlEditorDoc.viewport === "mobile" ? "active" : ""}" onclick="PBrainCourseHub.setHtmlPreviewViewport('mobile')" type="button">Mobile 375px</button>
                <button class="chip ${htmlEditorDoc.viewport === "tablet" ? "active" : ""}" onclick="PBrainCourseHub.setHtmlPreviewViewport('tablet')" type="button">Tablet 768px</button>
                <button class="chip ${htmlEditorDoc.viewport === "desktop" ? "active" : ""}" onclick="PBrainCourseHub.setHtmlPreviewViewport('desktop')" type="button">Desktop 100%</button>
              </div>
            </div>
            <div class="html-preview-stage">
              <iframe id="hcLivePreviewFrame" style="width:${vpWidth};max-width:100%;" sandbox="allow-scripts" srcdoc="${escapeHtml(docPreview)}"></iframe>
            </div>
            ${ev ? `<div class="sample-box" style="border-left:4px solid ${ev.errorCount ? "#e11d48" : "#059669"};">
              <strong style="font-size:0.78rem;">${ev.errorCount ? `⚠ ${ev.errorCount} Issue(s) Found` : "✓ HTML &amp; CSS Syntax Validated"}</strong>
              ${Array.isArray(ev.diagnostics) && ev.diagnostics.length ? `<div class="prac-diag-list">${ev.diagnostics.map(d => `<div class="prac-diag-item ${d.severity === "ERROR" ? "error" : "warn"}">${escapeHtml(d.message)}</div>`).join("")}</div>` : `<div class="section-sub">Clean markup &amp; stylesheet rules!</div>`}
            </div>` : ""}
          </div>
        </div>
      </div>`;
  }

  // Dedicated Data Science Analytics Sandbox Tab
  function ensureDsSandboxInitialized() {
    if (!dsSandbox.code) {
      const s = DS_SANDBOX_SAMPLES[0];
      dsSandbox.lang = s.lang;
      dsSandbox.code = s.code;
      dsSandbox.stdin = s.stdin;
    }
  }

  function renderDsSandboxTab() {
    ensureHubState();
    ensureDsSandboxInitialized();
    const saved = (appState.savedSandboxScripts || []).filter(s => s.courseId === "data_science");
    return `
      <div style="display:flex;flex-direction:column;gap:12px;">
        <div class="card">
          <div class="section-head">
            <div><div class="section-title">Data Science Analytics Sandbox (Python • R • SQL)</div><div class="section-sub">Run Python (Pyodide/Judge0), R statistical plots &amp; SQLite queries with live inline charts</div></div>
          </div>
          <div class="chip-row">
            ${["python", "r", "sql"].map(lg => `<button class="chip ${dsSandbox.lang === lg ? "active" : ""}" onclick="PBrainCourseHub.setDsSandboxLang('${lg}')" type="button">${lg === "python" ? "Python 3 + Pandas/Plot" : lg === "r" ? "R 4.0 + Stats" : "SQL (SQLite)"}</button>`).join("")}
          </div>
          <div class="chip-row">
            ${DS_SANDBOX_SAMPLES.map((s, idx) => `<button class="chip ${dsSandbox.sampleIdx === idx ? "active" : ""}" onclick="PBrainCourseHub.loadDsSandboxSample(${idx})" type="button">${escapeHtml(s.title)} (${s.lang.toUpperCase()})</button>`).join("")}
            ${saved.map(sc => `<button class="chip" onclick="PBrainCourseHub.loadSavedSandboxScript('${escapeHtml(sc.id)}')" type="button">💾 ${escapeHtml(sc.title)}</button>`).join("")}
          </div>
          <textarea class="code-editor" id="dsSandboxCodeBox" style="min-height:210px;" spellcheck="false" oninput="PBrainCourseHub.onDsSandboxCode(this.value)">${escapeHtml(dsSandbox.code)}</textarea>
          <input class="search-input" id="dsSandboxStdinBox" style="min-height:36px;" value="${escapeHtml(dsSandbox.stdin)}" placeholder="Optional stdin..." oninput="PBrainCourseHub.onDsSandboxStdin(this.value)" />
          <div style="display:flex;gap:8px;flex-wrap:wrap;">
            <button class="btn btn-primary" onclick="PBrainCourseHub.runDsSandbox()" ${dsSandbox.running ? "disabled" : ""} type="button">${dsSandbox.running ? "⏳ Executing..." : "▶ Run Analytics Script"}</button>
            <button class="btn btn-emerald" onclick="PBrainCourseHub.saveSandboxScript('data_science')" type="button">💾 Save Script Locally</button>
            <button class="btn btn-outline" onclick="PBrainCourseHub.clearDsSandboxOutput()" type="button">Clear Output</button>
          </div>
          ${dsSandbox.res ? `
            <div class="practice-console-card ${dsSandbox.res.success ? "is-success" : "is-error"}">
              <div class="practice-console-head">
                <span class="practice-status-pill ${dsSandbox.res.success ? "is-success" : "is-error"}">${dsSandbox.res.success ? "✓ Execution Output" : "⚠ Execution Error"}</span>
                <span class="practice-console-lang">${escapeHtml(dsSandbox.lang.toUpperCase())}</span>
              </div>
              <pre class="practice-console-text ${dsSandbox.res.success ? "" : "is-error"}">${escapeHtml(PBrainCompiler.formatResult(dsSandbox.res))}</pre>
              <div id="dsSandboxVisualHost" class="visual-host"></div>
            </div>` : ""}
        </div>
      </div>`;
  }

  // Dedicated Linux Commands (60) Tab + Terminal Tab
  function renderLinuxCommandsTab() {
    const cmds = Array.isArray(courseData.commands) ? courseData.commands : [];
    const cats = ["ALL", ...new Set(cmds.map(c => c.category).filter(Boolean))];
    const q = linuxCmdSearch.trim().toLowerCase();
    const filtered = cmds.filter(c => {
      const catOk = linuxCmdCat === "ALL" || c.category === linuxCmdCat;
      const txt = `${c.command || ""} ${c.summary || ""} ${c.syntax || ""}`.toLowerCase();
      return catOk && (!q || txt.includes(q));
    });

    return `
      <div style="display:flex;flex-direction:column;gap:12px;">
        <div class="card">
          <div class="section-head">
            <div><div class="section-title">Linux Command Reference (${cmds.length} Commands)</div><div class="section-sub">Search commands, inspect syntax &amp; flags, or test live in Quick Shell</div></div>
            <button class="btn ${linuxQuickShellOpen ? "btn-indigo" : "btn-outline"}" style="min-height:36px;" onclick="PBrainCourseHub.toggleLinuxQuickShell()" type="button">${linuxQuickShellOpen ? "Hide Quick Shell" : ">_ Try Terminal"}</button>
          </div>
          ${linuxQuickShellOpen ? `
            <div class="linux-term-wrap">
              <div class="linux-term-head"><span>student@pbrain:~</span><span>Inline Quick Shell</span></div>
              <div class="linux-term-log" style="max-height:150px;">${(linuxQuickShellHistory.length ? linuxQuickShellHistory : ["$ help — try ls, pwd, uname -a, grep, cat"]).map(l => `<div>${escapeHtml(l)}</div>`).join("")}</div>
              <div class="linux-term-input-row">
                <span class="linux-term-prompt">student@pbrain:~$</span>
                <input class="linux-term-input" id="chLinuxQuickInput" placeholder="Type command (e.g. ls -la, uname -a, pwd)..." onkeydown="if(event.key==='Enter')PBrainCourseHub.runLinuxQuickCmd()" />
                <button class="top-pill-btn accent" onclick="PBrainCourseHub.runLinuxQuickCmd()" type="button">Run</button>
              </div>
            </div>` : ""}
          <div style="display:flex;gap:8px;flex-wrap:wrap;align-items:center;">
            <input id="chLinuxCmdSearchInput" class="search-input" style="flex:1;min-width:200px;" value="${escapeHtml(linuxCmdSearch)}" placeholder="Search ${cmds.length} commands (git, grep, chmod, awk, crontab, ss...)" oninput="PBrainCourseHub.setLinuxCmdSearch(this.value)" />
          </div>
          <div class="chip-row">${cats.map(c => `<button class="chip ${linuxCmdCat === c ? "active" : ""}" onclick="PBrainCourseHub.setLinuxCmdCat('${escapeHtml(c)}')" type="button">${c === "ALL" ? `All (${cmds.length})` : escapeHtml(c)}</button>`).join("")}</div>
        </div>
        <div class="grid-3">
          ${filtered.map(c => {
            const origIdx = cmds.indexOf(c);
            return `<div class="sample-box">
              <div class="section-head"><strong style="color:var(--blue);font-size:0.86rem;">${escapeHtml(c.command || c.name || "")}</strong><span class="diff-badge">${escapeHtml(c.category || "")}</span></div>
              <div style="font-size:0.76rem;color:var(--text-secondary);margin:3px 0;">${escapeHtml(c.summary || c.description || "")}</div>
              ${c.syntax ? `<pre style="margin-top:4px;">${escapeHtml(c.syntax)}</pre>` : ""}
              ${renderBullets("Flags", c.options)}
              ${c.runnableExample ? `<button class="btn btn-outline" style="min-height:36px;margin-top:6px;" onclick="PBrainCourseHub.runCommandDoc(${origIdx})" type="button">▶ Run Example in Bash</button>` : ""}
            </div>`;
          }).join("")}
        </div>
      </div>`;
  }

  function renderLinuxTerminalTab() {
    ensureHubState();
    if (!linuxTerm.code) {
      const s = LINUX_TERM_SAMPLES[0];
      linuxTerm.lang = s.lang;
      linuxTerm.code = s.code;
      linuxTerm.stdin = s.stdin;
    }
    const saved = (appState.savedSandboxScripts || []).filter(s => s.courseId === "linux");
    const missionTotal = typeof PBrainLinux !== "undefined" && PBrainLinux.MISSIONS ? PBrainLinux.MISSIONS.length : 24;
    return `
      <div class="card">
        <div class="section-head">
          <div><div class="section-title">Linux Terminal &amp; C Runtime</div><div class="section-sub">Remote Judge0 Execution (Bash 5.0.0 / GCC 14.1.0 POSIX) — distinct from browser-simulated Sandbox FS</div></div>
          <button class="btn btn-indigo" style="min-height:38px;" onclick="navigateTo('linux-terminal')" type="button">Open Full CLI Simulator (${missionTotal} Missions) →</button>
        </div>
        <div class="chip-row">
          <button class="chip ${linuxTerm.lang === "bash" ? "active" : ""}" onclick="PBrainCourseHub.setLinuxTermLang('bash')" type="button">Bash 5.0.0 Shell</button>
          <button class="chip ${linuxTerm.lang === "c" ? "active" : ""}" onclick="PBrainCourseHub.setLinuxTermLang('c')" type="button">C (GCC 14.1.0 POSIX)</button>
        </div>
        <div class="chip-row">
          ${LINUX_TERM_SAMPLES.map((s, idx) => `<button class="chip ${linuxTerm.sampleIdx === idx ? "active" : ""}" onclick="PBrainCourseHub.loadLinuxTermSample(${idx})" type="button">${escapeHtml(s.title)} (${s.lang.toUpperCase()})</button>`).join("")}
          ${saved.map(sc => `<button class="chip" onclick="PBrainCourseHub.loadSavedSandboxScript('${escapeHtml(sc.id)}')" type="button">💾 ${escapeHtml(sc.title)}</button>`).join("")}
        </div>
        <textarea class="code-editor" id="linuxTermCodeBox" style="min-height:200px;" spellcheck="false" oninput="PBrainCourseHub.onLinuxTermCode(this.value)">${escapeHtml(linuxTerm.code)}</textarea>
        <input class="search-input" id="linuxTermStdinBox" style="min-height:36px;" value="${escapeHtml(linuxTerm.stdin)}" placeholder="Optional stdin..." oninput="PBrainCourseHub.onLinuxTermStdin(this.value)" />
        <div style="display:flex;gap:8px;flex-wrap:wrap;">
          <button class="btn btn-primary" onclick="PBrainCourseHub.runLinuxTerm()" ${linuxTerm.running ? "disabled" : ""} type="button">${linuxTerm.running ? "⏳ Executing..." : `▶ Execute ${linuxTerm.lang.toUpperCase()}`}</button>
          <button class="btn btn-emerald" onclick="PBrainCourseHub.saveSandboxScript('linux')" type="button">💾 Save Script Locally</button>
        </div>
        ${linuxTerm.res ? `
          <div class="practice-console-card ${linuxTerm.res.success ? "is-success" : "is-error"}">
            <div class="practice-console-head">
              <span class="practice-status-pill ${linuxTerm.res.success ? "is-success" : "is-error"}">${linuxTerm.res.success ? "✓ Execution Output" : "⚠ Error"}</span>
              <span class="practice-console-lang">${escapeHtml(linuxTerm.lang.toUpperCase())}</span>
            </div>
            <pre class="practice-console-text ${linuxTerm.res.success ? "" : "is-error"}">${escapeHtml(PBrainCompiler.formatResult(linuxTerm.res))}</pre>
          </div>` : ""}
      </div>`;
  }

  // Embedded Course Compiler Tab
  function renderCourseCompilerTab() {
    const langId = trackMeta.langKey || "python";
    const tpl = (typeof COMPILER_TEMPLATES !== "undefined" && COMPILER_TEMPLATES[langId]) || { label: langId.toUpperCase(), presets: [] };
    if (!inlineCompiler.code) {
      inlineCompiler.code = trackMeta.sampleCode || (tpl.presets[0] && tpl.presets[0].code) || "";
    }
    return `
      <div class="card">
        <div class="section-head">
          <div><div class="section-title">${escapeHtml(trackMeta.short)} Embedded Compiler (${escapeHtml(tpl.label || langId)})</div><div class="section-sub">Execute real ${escapeHtml(trackMeta.title)} snippets &amp; plots directly inside the Course Hub</div></div>
          <button class="btn btn-outline" style="min-height:36px;" onclick="openCompilerWithCode('${escapeHtml(langId)}', document.getElementById('chInlineCompilerCode')?.value || '')" type="button">Pop Out to Multi-Lang Runner →</button>
        </div>
        ${Array.isArray(tpl.presets) && tpl.presets.length ? `<div class="chip-row">${tpl.presets.map((pr, i) => `<button class="chip" onclick="PBrainCourseHub.loadInlineCompilerPreset(${i})" type="button">${escapeHtml(pr.name)}</button>`).join("")}</div>` : ""}
        <textarea class="code-editor" id="chInlineCompilerCode" style="min-height:220px;" spellcheck="false" oninput="PBrainCourseHub.onInlineCompilerCode(this.value)">${escapeHtml(inlineCompiler.code)}</textarea>
        <input class="search-input" id="chInlineCompilerStdin" style="min-height:36px;" value="${escapeHtml(inlineCompiler.stdin)}" placeholder="Optional stdin..." oninput="PBrainCourseHub.onInlineCompilerStdin(this.value)" />
        <div style="display:flex;gap:8px;flex-wrap:wrap;">
          <button class="btn btn-primary" onclick="PBrainCourseHub.runInlineCompiler()" ${inlineCompiler.running ? "disabled" : ""} type="button">${inlineCompiler.running ? "⏳ Executing..." : "▶ Compile & Run"}</button>
          <button class="btn btn-outline" onclick="PBrainCourseHub.resetInlineCompiler()" type="button">↺ Reset Sample</button>
        </div>
        ${inlineCompiler.res ? `
          <div class="practice-console-card ${inlineCompiler.res.success ? "is-success" : "is-error"}">
            <div class="practice-console-head">
              <span class="practice-status-pill ${inlineCompiler.res.success ? "is-success" : "is-error"}">${inlineCompiler.res.success ? "✓ Execution Output" : "⚠ Compilation / Runtime Error"}</span>
              <span class="practice-console-lang">${escapeHtml(langId.toUpperCase())}</span>
            </div>
            <pre class="practice-console-text ${inlineCompiler.res.success ? "" : "is-error"}">${escapeHtml(PBrainCompiler.formatResult(inlineCompiler.res))}</pre>
            <div id="chInlineCompilerVisualHost" class="visual-host"></div>
          </div>` : ""}
      </div>`;
  }

  function renderTestsTab(tests) {
    ensureHubState();
    const isC = trackMeta && trackMeta.id === "lang_c";
    const showKannada = isC && !!appState.cKannadaMode;
    return `
      <div style="display:flex;flex-direction:column;gap:10px;">
        <div class="section-head">
          <div class="section-title">Module Practice Tests (${tests.length})</div>
          ${isC ? `<button class="c-kannada-pill ${showKannada ? "active" : ""}" onclick="PBrainCourseHub.toggleCKannada()" type="button">ಕನ್ನಡ ${showKannada ? "ON ✓" : "OFF"}</button>` : ""}
        </div>
        <div class="grid-2">${tests.map((t, i) => {
          const isFill = t.type === "FILL_BLANK";
          const isCoding = t.type === "CODING_CHALLENGE" || (!isFill && (!Array.isArray(t.options) || !t.options.length));
          const fillMsg = testFillFeedback[i];
          return `<div class="sample-box"><div style="font-weight:700;font-size:0.82rem;white-space:pre-wrap;">${i + 1}. ${escapeHtml(t.prompt)}</div>
            ${showKannada && t.kannadaHint ? `<div class="section-sub" style="margin:3px 0;color:var(--indigo);">${escapeHtml(t.kannadaHint)}</div>` : ""}
            ${t.codeSnippet || t.starterCode ? `<pre class="code-pre" style="margin:6px 0;">${escapeHtml(t.codeSnippet || t.starterCode)}</pre>` : ""}
            ${isFill
              ? `<div style="display:flex;gap:8px;margin-top:6px;flex-wrap:wrap;">
                   <input class="search-input" id="ct-fill-${i}" style="flex:1;min-width:140px;min-height:38px;" placeholder="Type exact answer..." />
                   <button class="btn btn-primary" style="min-height:38px;" onclick="PBrainCourseHub.checkFillTest(${i})" type="button">Check Answer</button>
                 </div>
                 ${fillMsg ? `<div class="section-sub" style="margin-top:4px;font-weight:700;color:${fillMsg.ok ? "var(--accent-emerald-text)" : "var(--accent-amber-text)"};">${escapeHtml(fillMsg.text)}</div>` : ""}`
              : isCoding
                ? `<div style="display:flex;gap:8px;align-items:center;flex-wrap:wrap;margin-top:6px;">
                     ${t.starterCode ? `<button class="btn btn-primary" style="min-height:36px;" onclick="PBrainCourseHub.runTestStarter(${i})" type="button">▶ Solve in Compiler</button>` : ""}
                     ${t.expectedSampleOutput ? `<span class="section-sub"><strong>Expected:</strong> <code>${escapeHtml(t.expectedSampleOutput)}</code></span>` : ""}
                   </div>
                   ${t.explanation ? `<div class="section-sub" style="margin-top:4px;">${escapeHtml(t.explanation)}</div>` : ""}`
                : `<div class="chip-row" style="margin-top:6px;">${(t.options || []).map((o, oi) => `<button class="btn btn-outline" onclick="PBrainCourseHub.checkTest(${i},${oi},${t.correctOptionIndex})" type="button">${escapeHtml(o)}</button>`).join("")}</div>
                   <div id="ct-msg-${i}" class="section-sub" style="margin-top:4px;font-weight:700;"></div>`}
          </div>`;
        }).join("")}</div>
      </div>`;
  }

  function getFilteredCoursePractice() {
    const list = Array.isArray(coursePracticeList) ? coursePracticeList : [];
    const isR = !!(trackMeta && trackMeta.id === "r_programming");
    const q = isR ? String(prac.searchQuery || "").trim().toLowerCase() : "";
    const topicF = isR ? String(prac.topicFilter || "ALL").trim() : "ALL";
    return list.filter(p => {
      if (prac.diffFilter !== "ALL") {
        const d = String(p.difficulty || "").toUpperCase();
        if (prac.diffFilter === "EASY" && !(d.includes("EASY") || d.includes("BEGINNER") || d.includes("BASIC"))) return false;
        if (prac.diffFilter === "MEDIUM" && !(d.includes("MEDIUM") || d.includes("INTERMEDIATE"))) return false;
        if (prac.diffFilter === "HARD" && !(d.includes("HARD") || d.includes("ADVANCED"))) return false;
      }
      if (isR && topicF !== "ALL" && String(p.topicTag || "").trim() !== topicF) return false;
      if (isR && q) {
        const hay = `${p.id || ""} ${p.title || ""} ${p.topicTag || ""} ${p.difficulty || ""} ${p.problemDescription || p.description || ""}`.toLowerCase();
        if (!hay.includes(q)) return false;
      }
      return true;
    });
  }

  function getActiveCoursePracticeProblem() {
    const filtered = getFilteredCoursePractice();
    return filtered.find(p => String(p.id) === String(prac.selectedId)) || filtered[0] || null;
  }

  function clearHubPracticeOutputs() {
    prac.runOutputMessage = null;
    prac.runOutputIsError = false;
    prac.runResultRaw = null;
    prac.testResults = null;
    prac.htmlCssEval = null;
    prac.gradeStatusText = "";
  }

  function hydrateHubPracticeProblem(prob) {
    if (!prob) {
      prac.selectedId = ""; prac.codeInput = ""; prac.cssInput = ""; prac.stdinInput = "";
      return;
    }
    prac.selectedId = prob.id;
    prac.showHint = false;
    prac.showSolution = false;
    clearHubPracticeOutputs();
    if (prob.isDualHtmlCss) {
      prac.codeInput = prob.starterHtml || "";
      prac.cssInput = prob.starterCss || "";
      prac.stdinInput = "";
    } else {
      prac.codeInput = prob.starterCode || "";
      prac.cssInput = "";
      prac.stdinInput = prob.sampleInput || "";
    }
  }

  function bindHubPracticeEditorEvents() {
    const ed = document.getElementById("chPracCodeEditor");
    if (ed) {
      if (ed.value !== prac.codeInput) ed.value = prac.codeInput;
      ed.addEventListener("input", () => {
        prac.codeInput = ed.value;
        const iframe = document.getElementById("chPracLiveIframe");
        if (iframe && typeof PBrainHtmlCssEngine !== "undefined") {
          iframe.srcdoc = PBrainHtmlCssEngine.buildCombinedDocument(prac.codeInput, prac.cssInput);
        }
      });
    }
    const cssEd = document.getElementById("chPracCssEditor");
    if (cssEd) {
      if (cssEd.value !== prac.cssInput) cssEd.value = prac.cssInput;
      cssEd.addEventListener("input", () => {
        prac.cssInput = cssEd.value;
        const iframe = document.getElementById("chPracLiveIframe");
        if (iframe && typeof PBrainHtmlCssEngine !== "undefined") {
          iframe.srcdoc = PBrainHtmlCssEngine.buildCombinedDocument(prac.codeInput, prac.cssInput);
        }
      });
    }
    const stEd = document.getElementById("chPracStdinInput");
    if (stEd) {
      if (stEd.value !== prac.stdinInput) stEd.value = prac.stdinInput;
      stEd.addEventListener("input", () => { prac.stdinInput = stEd.value; });
    }
  }

  function formatRPracticeDiffLabel(raw) {
    const d = String(raw || "").trim().toUpperCase();
    if (d === "EASY") return "Easy";
    if (d === "MEDIUM") return "Medium";
    if (d === "HARD") return "Hard";
    return raw ? String(raw).trim() : "Core";
  }

  function renderRPracticeGridHtml(allList, filtered) {
    const total = allList.length;
    const topicVals = [...new Set(allList.map(p => String(p.topicTag || "").trim()).filter(Boolean))];
    const hasFilter = !!(String(prac.searchQuery || "").trim() || prac.diffFilter !== "ALL" || (prac.topicFilter && prac.topicFilter !== "ALL"));
    const isFiltered = filtered.length !== total;
    const solvedCount = typeof PBrainPracticeEngine !== "undefined"
      ? allList.filter(p => PBrainPracticeEngine.isCourseProblemSolved("r_programming", p.id)).length
      : 0;
    const levelChips = [
      { label: "All", active: prac.diffFilter === "ALL", onClick: "PBrainCourseHub.setPracticeDiff('ALL')" },
      { label: "Easy", active: prac.diffFilter === "EASY", onClick: "PBrainCourseHub.setPracticeDiff('EASY')" },
      { label: "Medium", active: prac.diffFilter === "MEDIUM", onClick: "PBrainCourseHub.setPracticeDiff('MEDIUM')" },
      { label: "Hard", active: prac.diffFilter === "HARD", onClick: "PBrainCourseHub.setPracticeDiff('HARD')" }
    ];
    const hasRViz = typeof PBrainVisuals !== "undefined" && Array.isArray(PBrainVisuals.R_GRAPH_EXAMPLES) && PBrainVisuals.R_GRAPH_EXAMPLES.length > 0;
    const moduleChipsHtml = (topicVals.length > 1 || hasRViz) ? `
      <div class="h-scroll-chips c-lessons-mod-chips">
        ${topicVals.length > 1 ? `<button class="chip ${prac.topicFilter === "ALL" ? "active" : ""}" onclick="PBrainCourseHub.setRPracticeTopic('ALL')" type="button">All Topics (${total})</button>` : ""}
        ${topicVals.length > 1 ? topicVals.map(tv => {
          const safeTv = escapeHtml(tv.replace(/\\/g, "\\\\").replace(/'/g, "\\'"));
          const cnt = allList.filter(p => String(p.topicTag || "").trim() === tv).length;
          return `<button class="chip ${prac.topicFilter === tv ? "active" : ""}" onclick="PBrainCourseHub.setRPracticeTopic('${safeTv}')" type="button">${escapeHtml(tv)} (${cnt})</button>`;
        }).join("") : ""}
        ${hasRViz ? `<button class="chip" onclick="PBrainCourseHub.setTab('visuals')" type="button">📈 ${PBrainVisuals.R_GRAPH_EXAMPLES.length} R Graph Labs</button>` : ""}
      </div>` : "";

    const heroHtml = (typeof PBrainCLessonArt !== "undefined" && PBrainCLessonArt.renderSectionHeroHtml)
      ? PBrainCLessonArt.renderSectionHeroHtml({
          isPrograms: true,
          testId: "r_programming_practice_header",
          badgeText: "R",
          heading: `R Programming – ${total} Practice Problems`,
          subtitle: `${isFiltered ? `Showing ${filtered.length} of ${total} exercises • ` : ""}${solvedCount}/${total} solved • Interactive R coding drills with test-case grading`,
          searchId: "chRPracticeSearchInput",
          searchName: "pbrain_r_practice_search",
          searchValue: prac.searchQuery || "",
          searchPlaceholder: "Search R practice problems...",
          onSearch: "PBrainCourseHub.setRPracticeSearch(this.value)",
          levelChips,
          levelAriaLabel: "Filter R practice problems by difficulty",
          moduleChipsHtml,
          hasFilter,
          onReset: "PBrainCourseHub.resetRPracticeFilters()"
        })
      : "";

    const gridHtml = filtered.length ? `
      <div class="c-lesson-cards-grid" data-testid="r_programming_practice_grid">
        ${filtered.map((p, i) => {
          const origIdx = allList.indexOf(p);
          const resolvedIdx = origIdx >= 0 ? origIdx : i;
          const numDisplay = p.number || (resolvedIdx + 1);
          const pSolved = typeof PBrainPracticeEngine !== "undefined" && PBrainPracticeEngine.isCourseProblemSolved("r_programming", p.id);
          const diffLabel = formatRPracticeDiffLabel(p.difficulty);
          const diffCls = getCProgramDifficultyClass(p.difficulty);
          const safeId = escapeHtml(String(p.id || "").replace(/\\/g, "\\\\").replace(/'/g, "\\'"));
          const art = (typeof PBrainCLessonArt !== "undefined" && PBrainCLessonArt.getRPracticeCardAssets)
            ? PBrainCLessonArt.getRPracticeCardAssets(p, resolvedIdx)
            : null;
          return PBrainCLessonArt.renderProgramCardHtml({
            art,
            courseKey: "r_programming",
            item: p,
            idx: resolvedIdx,
            accent: "#0369A1",
            badgeText: `R PRACTICE • #${numDisplay}`,
            diffLabel,
            diffClass: diffCls,
            isDone: pSolved,
            title: p.title || `Practice ${numDisplay}`,
            shortDesc: p.problemDescription || p.description || "",
            actionLabel: pSolved ? "Review Practice" : "Solve Practice",
            dataTestId: `r_practice_card_${String(p.id || numDisplay)}`,
            dataId: String(p.id || ""),
            onClick: `PBrainCourseHub.openRPracticeById('${safeId}')`
          });
        }).join("")}
      </div>
      <div class="c-lessons-footer-bar">
        <span class="c-lessons-range-pill">${filtered.length ? `1–${filtered.length} of ${total}` : `0 of ${total}`}</span>
      </div>` : `
      <div class="card">
        <div class="section-title">No Matching R Practice Problems</div>
        <p class="section-sub">Try clearing your search or topic/difficulty filters to view all ${total} R practice problems.</p>
        <button class="btn btn-outline" style="align-self:flex-start;" onclick="PBrainCourseHub.resetRPracticeFilters()" type="button">Reset Filters</button>
      </div>`;

    return heroHtml + gridHtml;
  }

  function renderCoursePracticeTab() {
    const allList = Array.isArray(coursePracticeList) ? coursePracticeList : [];
    const filtered = getFilteredCoursePractice();
    const isR = !!(trackMeta && trackMeta.id === "r_programming");
    if (isR && !prac.rViewOpen) {
      return renderRPracticeGridHtml(allList, filtered);
    }
    const cur = getActiveCoursePracticeProblem();
    if (!cur) {
      return `
        <div class="card">
          <div class="section-title">No practice problems match difficulty "${escapeHtml(prac.diffFilter)}"</div>
          <div class="chip-row" style="margin-top:8px;">
            ${isR ? `<button class="btn btn-outline" onclick="PBrainCourseHub.backToRPractice()" type="button">← Back to Practice</button>` : ""}
            <button class="btn btn-outline" onclick="${isR ? "PBrainCourseHub.resetRPracticeFilters()" : "PBrainCourseHub.setPracticeDiff('ALL')"}" type="button">Show All Exercises</button>
          </div>
        </div>`;
    }
    const trackId = trackMeta ? trackMeta.id : "";
    const langId = cur.isDualHtmlCss ? "html" : (cur.language || (trackMeta && trackMeta.langKey) || "python");
    const langSpec = typeof PBrainCompiler !== "undefined" && PBrainCompiler.getLanguageSpec
      ? PBrainCompiler.getLanguageSpec(langId) : { id: langId, name: langId.toUpperCase() };
    const solved = typeof PBrainPracticeEngine !== "undefined" && PBrainPracticeEngine.isCourseProblemSolved(trackId, cur.id);

    const diffRow = `
      <div style="display:flex;align-items:center;justify-content:space-between;gap:8px;flex-wrap:wrap;margin-bottom:8px;">
        <div class="chip-row">
          ${["ALL", "EASY", "MEDIUM", "HARD"].map(df =>
            `<button class="chip ${prac.diffFilter === df ? "active" : ""}" onclick="PBrainCourseHub.setPracticeDiff('${df}')" type="button">${df === "ALL" ? "All Levels" : df}</button>`
          ).join("")}
        </div>
        <div style="display:flex;gap:6px;flex-wrap:wrap;">
          ${trackId === "r_programming" ? `<button class="chip" onclick="PBrainCourseHub.setTab('visuals')" type="button">📈 Open 12 R Graph Labs</button>` : ""}
        </div>
      </div>`;

    const listHtml = `
      <div class="card" style="max-height:560px;overflow-y:auto;">
        <div class="section-head">
          <span class="section-title">${escapeHtml(trackMeta.title)} Exercises (${filtered.length})</span>
          <span class="diff-badge">${escapeHtml(langSpec.name)}</span>
        </div>
        ${filtered.map((p, idx) => {
          const isSel = String(p.id) === String(cur.id);
          const pSolved = typeof PBrainPracticeEngine !== "undefined" && PBrainPracticeEngine.isCourseProblemSolved(trackId, p.id);
          return `<div class="dsa-list-item ${isSel ? "selected" : ""}" onclick="PBrainCourseHub.selectPracticeProblem('${escapeHtml(p.id)}')">
            <div>
              <div style="font-weight:700;font-size:0.8rem;">#${p.number || idx + 1} ${escapeHtml(p.title)}</div>
              <div class="section-sub">${escapeHtml(p.difficulty || "CORE")} • ${escapeHtml((p.language || langId).toUpperCase())}${p.topicTag ? " • " + escapeHtml(p.topicTag) : ""}</div>
            </div>
            <span class="diff-badge ${pSolved ? "done" : ""}">${pSolved ? "✓ Solved" : "Solve"}</span>
          </div>`;
        }).join("")}
      </div>`;

    const instructionsHtml = Array.isArray(cur.instructions) && cur.instructions.length
      ? `<ul class="prac-instructions-list">${cur.instructions.map(x => `<li>${escapeHtml(x)}</li>`).join("")}</ul>` : "";

    const ioSummary = (!cur.isDualHtmlCss && (cur.inputFormat || cur.outputFormat || cur.sampleInput || cur.sampleOutput || cur.expectedOutput)) ? `
      <div class="sample-box" style="font-size:0.78rem;">
        ${cur.inputFormat ? `<div><strong>Input Format:</strong> ${escapeHtml(cur.inputFormat)}</div>` : ""}
        ${cur.outputFormat ? `<div><strong>Output Format:</strong> ${escapeHtml(cur.outputFormat)}</div>` : ""}
        ${cur.sampleInput ? `<div style="margin-top:3px;"><strong>Sample Input:</strong> <code>${escapeHtml(cur.sampleInput)}</code></div>` : ""}
        ${(cur.sampleOutput || cur.expectedOutput) ? `<div style="margin-top:3px;"><strong>Expected Output:</strong> <code>${escapeHtml(cur.sampleOutput || cur.expectedOutput)}</code></div>` : ""}
      </div>` : "";

    let workspaceHtml = "";
    if (cur.isDualHtmlCss && typeof PBrainHtmlCssEngine !== "undefined") {
      const previewDoc = PBrainHtmlCssEngine.buildCombinedDocument(prac.codeInput, prac.cssInput);
      const ev = prac.htmlCssEval;
      workspaceHtml = `
        <div class="hc-dual-grid">
          <div class="practice-editor-card">
            <div class="practice-editor-topbar"><span class="practice-editor-title">index.html</span></div>
            <textarea class="practice-code-textarea hc-textarea" id="chPracCodeEditor" spellcheck="false">${escapeHtml(prac.codeInput)}</textarea>
          </div>
          <div class="practice-editor-card">
            <div class="practice-editor-topbar"><span class="practice-editor-title">styles.css</span></div>
            <textarea class="practice-code-textarea hc-textarea" id="chPracCssEditor" spellcheck="false">${escapeHtml(prac.cssInput)}</textarea>
          </div>
        </div>
        <div style="display:flex;gap:8px;flex-wrap:wrap;">
          <button class="btn btn-primary" onclick="PBrainCourseHub.runPracticeExercise()" type="button">▶ Validate &amp; Check Requirements</button>
          <button class="btn btn-outline" onclick="PBrainCourseHub.resetPracticeExercise()" type="button">↺ Reset</button>
          <button class="btn btn-outline" onclick="PBrainCourseHub.loadPracticeSolution()" type="button">Load Solution</button>
        </div>
        <div class="sample-box">
          <div style="font-weight:800;font-size:0.78rem;margin-bottom:4px;">Live Sandboxed Browser Preview</div>
          <iframe class="html-preview-frame" id="chPracLiveIframe" style="height:190px;" sandbox="allow-scripts" srcdoc="${escapeHtml(previewDoc)}"></iframe>
        </div>
        ${ev ? `
          <div class="practice-console-card ${ev.passed ? "is-success" : "is-error"}">
            <div class="practice-console-head">
              <span class="practice-status-pill ${ev.passed ? "is-success" : "is-error"}">${ev.passed ? "✓ Passed All Checks" : "⚠ Needs Fixes"}</span>
              <span class="practice-console-lang">HtmlCssCodeEngine</span>
            </div>
            <div style="font-size:0.8rem;font-weight:700;padding:4px 0;">${escapeHtml(ev.summaryMessage)}</div>
            <div class="prac-token-chips">
              ${ev.matchedHtmlTokens.map(t => `<span class="diff-badge done">✓ HTML: ${escapeHtml(t)}</span>`).join("")}
              ${ev.missingHtmlTokens.map(t => `<span class="diff-badge" style="color:var(--accent-rose-text);">✕ HTML: ${escapeHtml(t)}</span>`).join("")}
              ${ev.matchedCssTokens.map(t => `<span class="diff-badge done">✓ CSS: ${escapeHtml(t)}</span>`).join("")}
              ${ev.missingCssTokens.map(t => `<span class="diff-badge" style="color:var(--accent-rose-text);">✕ CSS: ${escapeHtml(t)}</span>`).join("")}
            </div>
          </div>` : ""}`;
    } else {
      const hasTests = (Array.isArray(cur.testCases) && cur.testCases.length > 0) || !!(cur.sampleOutput || cur.expectedOutput) || cur.id === "ds_prac_07";
      const tcHtml = (prac.testResults && Array.isArray(prac.testResults.results)) ? `
        <div class="prac-testcase-card">
          <div class="prac-testcase-head">
            <strong>Test Case Results: ${prac.testResults.passedCount} / ${prac.testResults.totalCount} Passed</strong>
            <span class="diff-badge ${prac.testResults.allPassed ? "done" : ""}">${prac.testResults.allPassed ? "✓ All Passed" : "Check Output"}</span>
          </div>
          <div class="prac-testcase-list">
            ${prac.testResults.results.map(tc => `
              <div class="prac-testcase-row ${tc.passed ? "is-pass" : "is-fail"}">
                <div class="prac-testcase-row-top">
                  <span style="font-weight:800;">${tc.passed ? "✓" : "✕"} ${escapeHtml(tc.label)}</span>
                  <span class="diff-badge ${tc.passed ? "done" : ""}">${tc.passed ? "PASS" : "FAIL"}</span>
                </div>
                <div class="prac-tc-io"><strong>Expected:</strong> <code>${escapeHtml(tc.expectedOutput || "(none)")}</code> • <strong>Actual:</strong> <code>${escapeHtml(tc.actualOutput || "(empty)")}</code></div>
                ${tc.error ? `<div class="prac-tc-err">${escapeHtml(tc.error)}</div>` : ""}
              </div>`).join("")}
          </div>
        </div>` : "";

      workspaceHtml = `
        <div class="practice-editor-card">
          <div class="practice-editor-topbar">
            <span class="practice-editor-title">${escapeHtml(langSpec.name)} • ${escapeHtml(langSpec.fileName || "main")} 🔒</span>
            <span class="diff-badge" style="background:rgba(255,255,255,0.12);color:#e2e8f0;">Course-Locked</span>
          </div>
          <textarea class="practice-code-textarea" id="chPracCodeEditor" style="min-height:200px;" spellcheck="false" placeholder="Write ${escapeHtml(langSpec.name)} code here...">${escapeHtml(prac.codeInput)}</textarea>
        </div>
        <textarea class="practice-stdin-input" id="chPracStdinInput" rows="2" placeholder="Custom stdin..." spellcheck="false">${escapeHtml(prac.stdinInput)}</textarea>
        <div style="display:flex;gap:8px;flex-wrap:wrap;">
          <button class="btn btn-primary" onclick="PBrainCourseHub.runPracticeExercise()" ${prac.isRunning || prac.isGrading ? "disabled" : ""} type="button">${prac.isRunning ? "⏳ Running..." : "▶ Run Code"}</button>
          ${hasTests ? `<button class="btn btn-emerald" onclick="PBrainCourseHub.gradePracticeExercise()" ${prac.isRunning || prac.isGrading ? "disabled" : ""} type="button">${prac.isGrading ? "⏳ Grading..." : `✓ Submit & Grade (${(cur.testCases && cur.testCases.length) || 1})`}</button>` : ""}
          <button class="btn btn-outline" onclick="PBrainCourseHub.resetPracticeExercise()" ${prac.isRunning || prac.isGrading ? "disabled" : ""} type="button">↺ Reset</button>
          ${cur.solutionCode ? `<button class="btn btn-outline" onclick="PBrainCourseHub.togglePracticeSolution()" type="button">${prac.showSolution ? "Hide Solution" : "View Solution"}</button>` : ""}
        </div>
        ${prac.showSolution && cur.solutionCode ? `
          <div class="sample-box">
            <div class="section-head"><strong style="font-size:0.8rem;">Reference Solution</strong><button class="chip" onclick="PBrainCourseHub.loadPracticeSolution()" type="button">Copy into Editor</button></div>
            <pre class="code-pre" style="margin-top:6px;">${escapeHtml(cur.solutionCode)}</pre>
            ${cur.explanation ? `<div class="section-sub" style="margin-top:4px;">${escapeHtml(cur.explanation)}</div>` : ""}
          </div>` : ""}
        ${(prac.runOutputMessage !== null || prac.testResults) ? `
          <div class="practice-console-card ${prac.runOutputIsError ? "is-error" : "is-success"}">
            <div class="practice-console-head">
              <span class="practice-status-pill ${prac.runOutputIsError ? "is-error" : "is-success"}" id="chPracGradeStatusPill">${prac.isGrading ? escapeHtml(prac.gradeStatusText || "Grading...") : (prac.runOutputIsError ? "⚠ Needs Attention / Error" : "✓ Output")}</span>
              <span class="practice-console-lang">${escapeHtml(langSpec.name)}</span>
            </div>
            <pre class="practice-console-text ${prac.runOutputIsError ? "is-error" : ""}">${escapeHtml(prac.runOutputMessage || "")}</pre>
            ${tcHtml}
            <div id="chPracVisualHost" class="visual-host"></div>
          </div>` : ""}`;
    }

    if (isR) {
      const origIdx = allList.findIndex(p => String(p.id) === String(cur.id));
      const numDisplay = cur.number || (origIdx >= 0 ? origIdx + 1 : 1);
      const navList = filtered.some(p => String(p.id) === String(cur.id)) ? filtered : allList;
      const navIdx = navList.findIndex(p => String(p.id) === String(cur.id));
      const prevPrac = navIdx > 0 ? navList[navIdx - 1] : null;
      const nextPrac = navIdx >= 0 && navIdx < navList.length - 1 ? navList[navIdx + 1] : null;
      const diffLabel = formatRPracticeDiffLabel(cur.difficulty);
      const diffCls = getCProgramDifficultyClass(cur.difficulty);
      const hasTests = (Array.isArray(cur.testCases) && cur.testCases.length > 0) || !!(cur.sampleOutput || cur.expectedOutput);
      const prevId = prevPrac ? escapeHtml(String(prevPrac.id || "").replace(/\\/g, "\\\\").replace(/'/g, "\\'")) : "";
      const nextId = nextPrac ? escapeHtml(String(nextPrac.id || "").replace(/\\/g, "\\\\").replace(/'/g, "\\'")) : "";
      const sampleIn = cur.sampleInput || "";
      const sampleOut = cur.sampleOutput || cur.expectedOutput || "";
      return `
        <div class="c-prog-detail-shell" data-testid="r_practice_detail_view">
          <div class="c-prog-detail-topbar">
            <button class="btn btn-outline c-prog-back-btn" onclick="PBrainCourseHub.backToRPractice()" type="button">← Back to Practice</button>
            <div class="c-prog-detail-topbar-right">
              <span class="c-prog-pos-pill">Practice ${numDisplay} of ${allList.length}</span>
              ${solved ? `<span class="diff-badge done">✓ Solved</span>` : ""}
            </div>
          </div>

          <article class="card c-prog-detail-hero">
            <div class="c-prog-detail-badges">
              <span class="c-prog-num-badge">#${numDisplay}</span>
              <span class="c-prog-diff-badge ${diffCls}">${escapeHtml(diffLabel)}</span>
              ${cur.topicTag ? `<span class="c-prog-cat-badge">${escapeHtml(cur.topicTag)}</span>` : ""}
              <span class="c-prog-id-pill">ID: ${escapeHtml(String(cur.id || ""))}</span>
            </div>
            <h2 class="c-prog-detail-title">${escapeHtml(cur.title || `Practice ${numDisplay}`)}</h2>
            <div class="c-prog-detail-actions">
              <button class="btn btn-primary" onclick="PBrainCourseHub.runPracticeExercise()" ${prac.isRunning || prac.isGrading ? "disabled" : ""} type="button">${prac.isRunning ? "⏳ Running..." : "▶ Run Code"}</button>
              ${hasTests ? `<button class="btn btn-emerald" onclick="PBrainCourseHub.gradePracticeExercise()" ${prac.isRunning || prac.isGrading ? "disabled" : ""} type="button">${prac.isGrading ? "⏳ Grading..." : `✓ Submit & Grade (${(cur.testCases && cur.testCases.length) || 1})`}</button>` : ""}
              <button class="btn btn-outline" onclick="PBrainCourseHub.resetPracticeExercise()" ${prac.isRunning || prac.isGrading ? "disabled" : ""} type="button">↺ Reset</button>
            </div>
          </article>

          <section class="card c-prog-detail-section">
            <div class="c-prog-sec-heading">Problem Statement</div>
            <p class="c-prog-sec-body">${escapeHtml(cur.problemDescription || cur.description || "")}</p>
            ${instructionsHtml}
          </section>

          ${(cur.inputFormat || cur.outputFormat || sampleIn || sampleOut) ? `
            <div class="c-prog-io-grid">
              <section class="card c-prog-detail-section c-prog-io-card">
                <div class="c-prog-sec-heading">Sample Input</div>
                ${cur.inputFormat ? `<p class="c-prog-sec-body" style="margin-bottom:8px;">${escapeHtml(cur.inputFormat)}</p>` : ""}
                ${sampleIn ? `<pre class="c-prog-io-pre">${escapeHtml(sampleIn)}</pre>` : `<div class="c-prog-empty-note">No input required</div>`}
              </section>
              <section class="card c-prog-detail-section c-prog-io-card">
                <div class="c-prog-sec-heading">Expected Output</div>
                ${cur.outputFormat ? `<p class="c-prog-sec-body" style="margin-bottom:8px;">${escapeHtml(cur.outputFormat)}</p>` : ""}
                ${sampleOut ? `<pre class="c-prog-io-pre is-output">${escapeHtml(sampleOut)}</pre>` : `<div class="c-prog-empty-note">No expected output recorded</div>`}
              </section>
            </div>` : ""}

          ${cur.hint ? `
            <section class="card c-prog-detail-section">
              <div style="display:flex;align-items:center;justify-content:space-between;gap:8px;flex-wrap:wrap;">
                <div class="c-prog-sec-heading" style="margin:0;">Hint</div>
                <button class="chip ${prac.showHint ? "active" : ""}" onclick="PBrainCourseHub.togglePracticeHint()" type="button">${prac.showHint ? "Hide Hint" : "💡 Show Hint"}</button>
              </div>
              ${prac.showHint ? `<div class="explain-box" style="margin-top:10px;"><span>💡</span><span>${escapeHtml(cur.hint)}</span></div>` : ""}
            </section>` : ""}

          <section class="card c-prog-detail-section" style="display:flex;flex-direction:column;gap:10px;">
            <div class="c-prog-sec-heading" style="margin:0;">R Code Workspace</div>
            ${workspaceHtml}
          </section>

          <div class="c-prog-detail-footer">
            <button class="btn btn-outline" type="button" ${prevPrac ? "" : "disabled"} onclick="PBrainCourseHub.openRPracticeById('${prevId}')">← Previous Practice</button>
            <button class="btn btn-outline" type="button" onclick="PBrainCourseHub.backToRPractice()">Back to Practice</button>
            <button class="btn btn-outline" type="button" ${nextPrac ? "" : "disabled"} onclick="PBrainCourseHub.openRPracticeById('${nextId}')">Next Practice →</button>
          </div>
        </div>`;
    }

    const detailHtml = `
      <div class="card" style="display:flex;flex-direction:column;gap:10px;">
        <div class="section-head" style="flex-wrap:wrap;gap:6px;">
          <div>
            <div class="section-title">#${cur.number || ""} ${escapeHtml(cur.title)}</div>
            <div class="section-sub">${escapeHtml(cur.difficulty || "CORE")} • ${escapeHtml(langSpec.name)}${cur.topicTag ? " • " + escapeHtml(cur.topicTag) : ""}</div>
          </div>
          ${solved ? `<span class="diff-badge done">✓ Solved</span>` : ""}
        </div>
        <p style="font-size:0.82rem;color:var(--text-secondary);line-height:1.5;">${escapeHtml(cur.problemDescription || cur.description || "")}</p>
        ${instructionsHtml}
        ${ioSummary}
        ${cur.hint ? `
          <div><button class="chip ${prac.showHint ? "active" : ""}" onclick="PBrainCourseHub.togglePracticeHint()" type="button">${prac.showHint ? "Hide Hint" : "💡 Show Hint"}</button></div>
          ${prac.showHint ? `<div class="explain-box"><span>💡</span><span>${escapeHtml(cur.hint)}</span></div>` : ""}
        ` : ""}
        ${workspaceHtml}
      </div>`;

    return diffRow + `<div class="grid-2">${listHtml}<div>${detailHtml}</div></div>`;
  }

  function collectLessonMcqs(l) {
    const out = [];
    const seen = new Set();
    const pushIfValid = (m) => {
      if (!m || !Array.isArray(m.options) || !m.options.length) return;
      const qTxt = String(m.question || m.prompt || "").trim();
      if (!qTxt || seen.has(qTxt)) return;
      seen.add(qTxt);
      out.push(m);
    };
    pushIfValid(l.mcq);
    pushIfValid(l.primaryMcq);
    if (Array.isArray(l.mcqs)) l.mcqs.forEach(pushIfValid);
    return out;
  }

  function getLessonCodeAndLang(l) {
    if (!l) return { lang: trackMeta?.langKey || "java", code: "", stdin: "" };
    const stdin = l.sampleStdin || l.expectedInput || l.sampleInput || "";
    if (l.htmlCode || l.cssCode) {
      return {
        lang: "html",
        code: l.cssCode ? `<style>${l.cssCode}</style>\n${l.htmlCode || ""}` : (l.htmlCode || ""),
        stdin
      };
    }
    if (l.primaryCode || l.secondaryCode) {
      const useSec = selectedDsLang === "secondary" && l.secondaryCode;
      const code = useSec ? l.secondaryCode : (l.primaryCode || l.workingProgram || "");
      const langLbl = useSec ? (l.secondaryLanguage || "Secondary") : (l.primaryLanguage || "Python");
      return { lang: mapDsLang(langLbl), code, stdin };
    }
    return {
      lang: mapProgramLang(l.codeLanguage, trackMeta?.langKey || "java"),
      code: l.workingProgram || "",
      stdin
    };
  }

  function getResolvedLessonIdx(l, fallbackIdx) {
    if (courseData && Array.isArray(courseData.lessons) && l) {
      const orig = courseData.lessons.indexOf(l);
      if (orig >= 0) return orig;
    }
    return fallbackIdx;
  }

  function getActiveLessonKey(l, idx) {
    const resolved = getResolvedLessonIdx(l, idx);
    return trackMeta ? getLessonKey(trackMeta.id, l, resolved) : `course::${resolved + 1}`;
  }

  function ensureTopicRunnerState(l, idx, forceReset) {
    if (!l || !trackMeta) return null;
    const key = getActiveLessonKey(l, idx);
    const info = getLessonCodeAndLang(l);
    const isWeb = !!(l.htmlCode || l.cssCode);
    if (forceReset || !lessonRunState[key] || lessonRunState[key].dsLangMode !== selectedDsLang) {
      lessonRunState[key] = {
        key,
        lang: isWeb ? "html" : info.lang,
        dsLangMode: selectedDsLang,
        code: isWeb ? (l.htmlCode || "") : (info.code || ""),
        cssCode: isWeb ? (l.cssCode || "") : "",
        stdin: info.stdin || "",
        running: false,
        res: null,
        htmlEval: null
      };
    }
    return lessonRunState[key];
  }

  function codeSupportsPlots(lang, code) {
    const src = String(code || "");
    if (lang === "r") {
      return /\b(plot|barplot|hist|boxplot|pie|ggplot|qplot|density|heatmap|curve|pairs|stripchart)\s*\(/i.test(src);
    }
    if (lang === "python") {
      return /(matplotlib|pyplot|\bplt\.|\bsns\.|seaborn|plotly|df\.plot|hist\(|scatter\()/i.test(src);
    }
    return false;
  }

  function deriveLearningObjectives(l) {
    if (Array.isArray(l.learningObjectives) && l.learningObjectives.length) return l.learningObjectives;
    if (Array.isArray(l.objectives) && l.objectives.length) return l.objectives;
    const objs = [];
    const title = l.topicName || l.title || "this topic";
    const langName = trackMeta ? trackMeta.title : "this course";
    if (l.definition) {
      objs.push(`Understand the core concept and rules of ${title} in ${langName}.`);
    } else if (l.commandDescription) {
      objs.push(`Understand how ${title} works: ${l.commandDescription}`);
    } else {
      objs.push(`Master the fundamentals of ${title} within ${langName}.`);
    }
    if (l.syntax) {
      objs.push(`Apply the proper ${trackMeta ? trackMeta.short : ""} syntax and structural rules in real code.`);
    }
    if (l.exampleSummary) {
      objs.push(`Practice hands-on implementation: ${l.exampleSummary}`);
    } else if (l.workingProgram || l.primaryCode || l.htmlCode) {
      objs.push(`Write, edit, and execute the working ${l.codeLanguage || (trackMeta ? trackMeta.short : "")} program and verify its output.`);
    }
    const keyPts = l.importantPoints || l.importantConcepts || l.importantNotes || [];
    if (Array.isArray(keyPts) && keyPts.length) {
      const firstPt = formatPairItem(keyPts[0]);
      if (firstPt) objs.push(`Key focus: ${firstPt}`);
    }
    return objs.slice(0, 4);
  }

  function renderStepByStepSection(steps) {
    if (!Array.isArray(steps) || !steps.length) return "";
    return `
      <div class="topic-section-card">
        <div class="topic-section-heading"><span>Step-by-Step Code Explanation</span><span class="diff-badge">${steps.length} Steps</span></div>
        <div class="topic-step-list">
          ${steps.map((st, idx) => {
            if (typeof st === "string") {
              return `<div class="topic-step-row"><span class="topic-step-num">${idx + 1}</span><div class="topic-step-exp">${escapeHtml(st)}</div></div>`;
            }
            const line = st.line || st.code || st.step || "";
            const exp = st.explanation || st.description || st.detail || "";
            return `<div class="topic-step-row">
              <span class="topic-step-num">${idx + 1}</span>
              <div class="topic-step-body">
                ${line ? `<code class="topic-step-code">${escapeHtml(line)}</code>` : ""}
                ${exp ? `<div class="topic-step-exp">${escapeHtml(exp)}</div>` : ""}
              </div>
            </div>`;
          }).join("")}
        </div>
      </div>`;
  }

  function renderPracticeProgramsSection(items) {
    if (!Array.isArray(items) || !items.length) return "";
    return `
      <div class="topic-section-card">
        <div class="topic-section-heading"><span>Practical Coding Exercises (${items.length})</span></div>
        <div style="display:flex;flex-direction:column;gap:8px;">
          ${items.map((it, idx) => {
            if (typeof it === "string") {
              return `<div class="sample-box" style="font-size:0.8rem;"><strong>Exercise ${idx + 1}:</strong> ${escapeHtml(it)}</div>`;
            }
            const title = it.title || it.name || `Exercise ${idx + 1}`;
            const desc = it.description || it.prompt || it.task || "";
            const code = it.code || it.starterCode || "";
            return `<div class="sample-box" style="font-size:0.8rem;">
              <div style="font-weight:800;margin-bottom:3px;">${idx + 1}. ${escapeHtml(title)}</div>
              ${desc ? `<div style="color:var(--text-secondary);">${escapeHtml(desc)}</div>` : ""}
              ${code ? `<pre class="code-pre" style="margin-top:6px;">${escapeHtml(code)}</pre>` : ""}
            </div>`;
          }).join("")}
        </div>
      </div>`;
  }

  function renderTopicInterviewQuestions(items) {
    if (!Array.isArray(items) || !items.length) return "";
    return `
      <div class="topic-section-card">
        <div class="topic-section-heading"><span>Topic Interview Questions &amp; Solutions (${items.length})</span></div>
        <div style="display:flex;flex-direction:column;gap:8px;">
          ${items.map((q, idx) => {
            if (typeof q === "string") {
              return `<div class="topic-qa-item"><div style="font-weight:700;font-size:0.82rem;">Q${idx + 1}. ${escapeHtml(q)}</div></div>`;
            }
            const qTxt = q.question || q.prompt || `Question ${idx + 1}`;
            const aTxt = q.answer || q.solution || "";
            const tk = q.keyTakeaway || "";
            return `<div class="topic-qa-item">
              <div style="font-weight:800;font-size:0.84rem;color:var(--text-primary);">Q${idx + 1}. ${escapeHtml(qTxt)}</div>
              ${aTxt ? `<div style="font-size:0.79rem;color:var(--text-secondary);line-height:1.5;margin-top:4px;white-space:pre-wrap;">${escapeHtml(aTxt)}</div>` : ""}
              ${tk ? `<div class="section-sub" style="margin-top:4px;"><strong>Key Takeaway:</strong> ${escapeHtml(tk)}</div>` : ""}
            </div>`;
          }).join("")}
        </div>
      </div>`;
  }

  function renderTopicDirectory(allLessons, filteredLessons) {
    const doneCount = getCourseDoneLessonCount(trackMeta.id, allLessons);
    const accent = trackMeta.color || "#2563EB";
    const modGroups = groupLessonsByModule(allLessons);
    const lastOpened = appState.lastOpenedLessonByTrack && appState.lastOpenedLessonByTrack[trackMeta.id];

    const activeLvl = normalizeLevelFilter(lessonLevelFilter);
    const activeMod = normalizeModuleFilter(lessonModuleFilter);
    const hasModOrKw = hasAnyActiveModuleOrKeywordFilter();
    const isFiltered = filteredLessons.length !== allLessons.length;
    const isC = trackMeta && trackMeta.id === "lang_c";

    if (isC) {
      const hasAnyFilter = !!(String(lessonSearch || "").trim() || activeLvl !== "ALL" || hasModOrKw);
      const levelChips = [
        { id: "ALL", label: "All" },
        { id: "BEGINNER", label: "Beginner" },
        { id: "INTERMEDIATE", label: "Intermediate" },
        { id: "ADVANCED", label: "Advanced" }
      ];
      return `
        <section class="c-lessons-hero-bar" data-testid="c_lessons_header">
          <div class="c-lessons-brand">
            <div class="c-lessons-hex-badge" aria-hidden="true"><span>C</span></div>
            <div class="c-lessons-brand-copy">
              <h2 class="c-lessons-heading">C Programming – ${allLessons.length} Lessons</h2>
              <div class="c-lessons-sub">${isFiltered ? `Showing ${filteredLessons.length} of ${allLessons.length} lessons • ` : ""}Build strong concepts with interactive lessons (${doneCount}/${allLessons.length} completed)</div>
            </div>
          </div>

          <div class="c-lessons-controls">
            <div class="c-lessons-search-wrap">
              <svg class="c-lessons-search-ico" viewBox="0 0 20 20" fill="none" aria-hidden="true">
                <circle cx="9" cy="9" r="6" stroke="currentColor" stroke-width="2"/>
                <path d="M13.5 13.5L17 17" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
              </svg>
              <input class="c-lessons-search-input" id="chLessonSearchInput" name="pbrain_lesson_topic_search" type="search" autocomplete="off" autocorrect="off" autocapitalize="none" spellcheck="false" data-lpignore="true" data-1p-ignore="true" data-bwignore="true" data-form-type="other" aria-autocomplete="none" enterkeyhint="search" value="${escapeHtml(lessonSearch)}" placeholder="Search lessons..." oninput="PBrainCourseHub.setLessonSearch(this.value)" />
            </div>
            <div class="c-lessons-level-pills" role="group" aria-label="Filter by difficulty">
              ${levelChips.map(ch =>
                `<button class="c-lvl-pill ${activeLvl === ch.id ? "active" : ""}" onclick="PBrainCourseHub.setLessonLevel('${ch.id}')" type="button">${ch.label}</button>`
              ).join("")}
            </div>
          </div>

          <div class="c-lessons-meta-row">
            ${modGroups.length > 1 ? `
              <div class="h-scroll-chips c-lessons-mod-chips">
                <button class="chip ${!hasModOrKw ? "active" : ""}" onclick="PBrainCourseHub.clearModuleFilter()" type="button">All Modules (${allLessons.length})</button>
                ${modGroups.map(g => {
                  const isModActive = isModuleGroupActive(g);
                  return `<button class="chip ${isModActive ? "active" : ""}" data-module-id="${escapeHtml(g.id)}" onclick="PBrainCourseHub.setLessonModuleById('${escapeJsAttr(g.id)}')" type="button">${escapeHtml(g.key)} (${g.count})</button>`;
                }).join("")}
              </div>` : ""}
            <div class="c-lessons-meta-actions">
              ${hasAnyFilter ? `<button class="btn btn-outline c-lessons-reset-btn" onclick="PBrainCourseHub.resetTopicFilters()" type="button">Reset Filters</button>` : ""}
              ${lastOpened && Number.isFinite(lastOpened.idx) && allLessons[lastOpened.idx] ? `
                <button class="btn btn-primary c-lessons-resume-btn" onclick="PBrainCourseHub.jumpToLessonIndex(${lastOpened.idx})" type="button">
                  ▶ Resume #${escapeHtml(String(lastOpened.number))}
                </button>` : ""}
            </div>
          </div>
        </section>

        ${filteredLessons.length ? `
          <div class="c-lesson-cards-grid" data-testid="course_topics_directory">
            ${filteredLessons.map((l, idx) => {
              const origIdx = allLessons.indexOf(l);
              const resolvedIdx = origIdx >= 0 ? origIdx : idx;
              const rowDone = isLessonDone(trackMeta.id, l, resolvedIdx);
              const title = l.topicName || l.title || `Topic ${l.number || idx + 1}`;
              const safeId = escapeHtml(String(l.id || "").replace(/\\/g, "\\\\").replace(/'/g, "\\'"));
              const art = (typeof PBrainCLessonArt !== "undefined" && PBrainCLessonArt.getCardAssets)
                ? PBrainCLessonArt.getCardAssets(l, resolvedIdx)
                : { gradient: "linear-gradient(135deg, #e0f2fe 0%, #bae6fd 50%, #3b82f6 100%)", badgeBg: "linear-gradient(90deg,#2563eb,#1d4ed8)", svg: "" };
              return `
                <button class="c-lesson-art-card ${rowDone ? "is-done" : ""}" style="background:${art.gradient};" data-testid="topic_card_${escapeHtml(String(l.id || idx))}" data-lesson-id="${escapeHtml(String(l.id || ""))}" onclick="PBrainCourseHub.selectLessonById('${safeId}')" type="button">
                  <span class="c-lesson-art-content">
                    <span class="c-lesson-art-badges">
                      <span class="c-lesson-pill" style="background:${art.badgeBg};">C PROGRAMMING • LESSON #${resolvedIdx + 1}</span>
                      ${rowDone ? `<span class="c-lesson-done-pill">✓ DONE</span>` : ""}
                    </span>
                    <span class="c-lesson-art-title">${escapeHtml(title)}</span>
                    <span class="c-lesson-art-arrow ${rowDone ? "is-done" : ""}" aria-hidden="true">${rowDone ? "✓" : "→"}</span>
                  </span>
                  <span class="c-lesson-art-visual" aria-hidden="true">${art.svg}</span>
                </button>`;
            }).join("")}
          </div>
          <div class="c-lessons-footer-bar">
            <span class="c-lessons-range-pill">${filteredLessons.length ? `1–${filteredLessons.length} of ${allLessons.length}` : `0 of ${allLessons.length}`}</span>
          </div>
        ` : renderNoMatchingTopicsCard(allLessons)}
      `;
    }

    if (trackMeta && trackMeta.id === "lang_cpp") {
      const hasAnyFilter = !!(String(lessonSearch || "").trim() || activeLvl !== "ALL" || hasModOrKw);
      const levelChips = [
        { id: "ALL", label: "All" },
        { id: "BEGINNER", label: "Beginner" },
        { id: "INTERMEDIATE", label: "Intermediate" },
        { id: "ADVANCED", label: "Advanced" }
      ];
      return `
        <section class="c-lessons-hero-bar" data-testid="cpp_lessons_header">
          <div class="c-lessons-brand">
            <div class="c-lessons-hex-badge is-cpp" aria-hidden="true"><span>C++</span></div>
            <div class="c-lessons-brand-copy">
              <h2 class="c-lessons-heading">C++ Programming – ${allLessons.length} Lessons</h2>
              <div class="c-lessons-sub">${isFiltered ? `Showing ${filteredLessons.length} of ${allLessons.length} lessons • ` : ""}Build strong OOP &amp; STL concepts with interactive lessons (${doneCount}/${allLessons.length} completed)</div>
            </div>
          </div>

          <div class="c-lessons-controls">
            <div class="c-lessons-search-wrap">
              <svg class="c-lessons-search-ico" viewBox="0 0 20 20" fill="none" aria-hidden="true">
                <circle cx="9" cy="9" r="6" stroke="currentColor" stroke-width="2"/>
                <path d="M13.5 13.5L17 17" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
              </svg>
              <input class="c-lessons-search-input" id="chLessonSearchInput" name="pbrain_cpp_lesson_search" type="search" autocomplete="off" autocorrect="off" autocapitalize="none" spellcheck="false" data-lpignore="true" data-1p-ignore="true" data-bwignore="true" data-form-type="other" aria-autocomplete="none" enterkeyhint="search" value="${escapeHtml(lessonSearch)}" placeholder="Search C++ lessons..." oninput="PBrainCourseHub.setLessonSearch(this.value)" />
            </div>
            <div class="c-lessons-level-pills" role="group" aria-label="Filter C++ lessons by difficulty">
              ${levelChips.map(ch =>
                `<button class="c-lvl-pill ${activeLvl === ch.id ? "active" : ""}" onclick="PBrainCourseHub.setLessonLevel('${ch.id}')" type="button">${ch.label}</button>`
              ).join("")}
            </div>
          </div>

          ${(modGroups.length > 1 || hasAnyFilter || (lastOpened && Number.isFinite(lastOpened.idx) && allLessons[lastOpened.idx])) ? `
            <div class="c-lessons-meta-row">
              ${modGroups.length > 1 ? `
                <div class="h-scroll-chips c-lessons-mod-chips">
                  <button class="chip ${!hasModOrKw ? "active" : ""}" onclick="PBrainCourseHub.clearModuleFilter()" type="button">All Modules (${allLessons.length})</button>
                  ${modGroups.map(g => {
                    const isModActive = isModuleGroupActive(g);
                    return `<button class="chip ${isModActive ? "active" : ""}" data-module-id="${escapeHtml(g.id)}" onclick="PBrainCourseHub.setLessonModuleById('${escapeJsAttr(g.id)}')" type="button">${escapeHtml(g.key)} (${g.count})</button>`;
                  }).join("")}
                </div>` : ""}
              <div class="c-lessons-meta-actions">
                ${hasAnyFilter ? `<button class="btn btn-outline c-lessons-reset-btn" onclick="PBrainCourseHub.resetTopicFilters()" type="button">Reset Filters</button>` : ""}
                ${lastOpened && Number.isFinite(lastOpened.idx) && allLessons[lastOpened.idx] ? `
                  <button class="btn btn-primary c-lessons-resume-btn" onclick="PBrainCourseHub.jumpToLessonIndex(${lastOpened.idx})" type="button">
                    ▶ Resume #${escapeHtml(String(lastOpened.number))}
                  </button>` : ""}
              </div>
            </div>` : ""}
        </section>

        ${filteredLessons.length ? `
          <div class="c-lesson-cards-grid" data-testid="cpp_topics_directory">
            ${filteredLessons.map((l, idx) => {
              const origIdx = allLessons.indexOf(l);
              const resolvedIdx = origIdx >= 0 ? origIdx : idx;
              const rowDone = isLessonDone(trackMeta.id, l, resolvedIdx);
              const title = l.topicName || l.title || `Topic ${l.number || idx + 1}`;
              const safeId = escapeHtml(String(l.id || "").replace(/\\/g, "\\\\").replace(/'/g, "\\'"));
              const art = (typeof PBrainCLessonArt !== "undefined" && PBrainCLessonArt.getCppLessonCardAssets)
                ? PBrainCLessonArt.getCppLessonCardAssets(l, resolvedIdx)
                : { gradient: "linear-gradient(135deg, #f5f3ff 0%, #ddd6fe 50%, #7c3aed 100%)", badgeBg: "linear-gradient(90deg,#7c3aed,#6d28d9)", svg: "" };
              return `
                <button class="c-lesson-art-card ${rowDone ? "is-done" : ""}" style="background:${art.gradient};" data-testid="topic_card_${escapeHtml(String(l.id || idx))}" data-lesson-id="${escapeHtml(String(l.id || ""))}" onclick="PBrainCourseHub.selectLessonById('${safeId}')" type="button">
                  <span class="c-lesson-art-content">
                    <span class="c-lesson-art-badges">
                      <span class="c-lesson-pill" style="background:${art.badgeBg};">C++ • LESSON #${resolvedIdx + 1}</span>
                      ${rowDone ? `<span class="c-lesson-done-pill">✓ DONE</span>` : ""}
                    </span>
                    <span class="c-lesson-art-title">${escapeHtml(title)}</span>
                    <span class="c-lesson-art-arrow ${rowDone ? "is-done" : ""}" aria-hidden="true">${rowDone ? "✓" : "→"}</span>
                  </span>
                  <span class="c-lesson-art-visual" aria-hidden="true">${art.svg}</span>
                </button>`;
            }).join("")}
          </div>
          <div class="c-lessons-footer-bar">
            <span class="c-lessons-range-pill">${filteredLessons.length ? `1–${filteredLessons.length} of ${allLessons.length}` : `0 of ${allLessons.length}`}</span>
          </div>
        ` : renderNoMatchingTopicsCard(allLessons)}
      `;
    }

    if (trackMeta && trackMeta.id === "lang_java") {
      const hasAnyFilter = !!(String(lessonSearch || "").trim() || activeLvl !== "ALL" || hasModOrKw);
      const levelChips = [
        { id: "ALL", label: "All" },
        { id: "BEGINNER", label: "Beginner" },
        { id: "INTERMEDIATE", label: "Intermediate" },
        { id: "ADVANCED", label: "Advanced" }
      ];
      return `
        <section class="c-lessons-hero-bar" data-testid="java_lessons_header">
          <div class="c-lessons-brand">
            <div class="c-lessons-hex-badge is-java" aria-hidden="true"><span>Java</span></div>
            <div class="c-lessons-brand-copy">
              <h2 class="c-lessons-heading">Java Programming – ${allLessons.length} Lessons</h2>
              <div class="c-lessons-sub">${isFiltered ? `Showing ${filteredLessons.length} of ${allLessons.length} lessons • ` : ""}Master core Java, OOP, collections &amp; JVM internals (${doneCount}/${allLessons.length} completed)</div>
            </div>
          </div>

          <div class="c-lessons-controls">
            <div class="c-lessons-search-wrap">
              <svg class="c-lessons-search-ico" viewBox="0 0 20 20" fill="none" aria-hidden="true">
                <circle cx="9" cy="9" r="6" stroke="currentColor" stroke-width="2"/>
                <path d="M13.5 13.5L17 17" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
              </svg>
              <input class="c-lessons-search-input" id="chLessonSearchInput" name="pbrain_java_lesson_search" type="search" autocomplete="off" autocorrect="off" autocapitalize="none" spellcheck="false" data-lpignore="true" data-1p-ignore="true" data-bwignore="true" data-form-type="other" aria-autocomplete="none" enterkeyhint="search" value="${escapeHtml(lessonSearch)}" placeholder="Search Java lessons..." oninput="PBrainCourseHub.setLessonSearch(this.value)" />
            </div>
            <div class="c-lessons-level-pills" role="group" aria-label="Filter Java lessons by difficulty">
              ${levelChips.map(ch =>
                `<button class="c-lvl-pill ${activeLvl === ch.id ? "active" : ""}" onclick="PBrainCourseHub.setLessonLevel('${ch.id}')" type="button">${ch.label}</button>`
              ).join("")}
            </div>
          </div>

          ${(modGroups.length > 1 || hasAnyFilter || (lastOpened && Number.isFinite(lastOpened.idx) && allLessons[lastOpened.idx])) ? `
            <div class="c-lessons-meta-row">
              ${modGroups.length > 1 ? `
                <div class="h-scroll-chips c-lessons-mod-chips">
                  <button class="chip ${!hasModOrKw ? "active" : ""}" onclick="PBrainCourseHub.clearModuleFilter()" type="button">All Modules (${allLessons.length})</button>
                  ${modGroups.map(g => {
                    const isModActive = isModuleGroupActive(g);
                    return `<button class="chip ${isModActive ? "active" : ""}" data-module-id="${escapeHtml(g.id)}" onclick="PBrainCourseHub.setLessonModuleById('${escapeJsAttr(g.id)}')" type="button">${escapeHtml(g.key)} (${g.count})</button>`;
                  }).join("")}
                </div>` : ""}
              <div class="c-lessons-meta-actions">
                ${hasAnyFilter ? `<button class="btn btn-outline c-lessons-reset-btn" onclick="PBrainCourseHub.resetTopicFilters()" type="button">Reset Filters</button>` : ""}
                ${lastOpened && Number.isFinite(lastOpened.idx) && allLessons[lastOpened.idx] ? `
                  <button class="btn btn-primary c-lessons-resume-btn" onclick="PBrainCourseHub.jumpToLessonIndex(${lastOpened.idx})" type="button">
                    ▶ Resume #${escapeHtml(String(lastOpened.number))}
                  </button>` : ""}
              </div>
            </div>` : ""}
        </section>

        ${filteredLessons.length ? `
          <div class="c-lesson-cards-grid" data-testid="java_topics_directory">
            ${filteredLessons.map((l, idx) => {
              const origIdx = allLessons.indexOf(l);
              const resolvedIdx = origIdx >= 0 ? origIdx : idx;
              const rowDone = isLessonDone(trackMeta.id, l, resolvedIdx);
              const title = l.topicName || l.title || `Topic ${l.number || idx + 1}`;
              const safeId = escapeHtml(String(l.id || "").replace(/\\/g, "\\\\").replace(/'/g, "\\'"));
              const art = (typeof PBrainCLessonArt !== "undefined" && PBrainCLessonArt.getJavaLessonCardAssets)
                ? PBrainCLessonArt.getJavaLessonCardAssets(l, resolvedIdx)
                : { gradient: "linear-gradient(135deg, #fffbeb 0%, #fde68a 50%, #d97706 100%)", badgeBg: "linear-gradient(90deg,#d97706,#b45309)", svg: "" };
              return `
                <button class="c-lesson-art-card ${rowDone ? "is-done" : ""}" style="background:${art.gradient};" data-testid="topic_card_${escapeHtml(String(l.id || idx))}" data-lesson-id="${escapeHtml(String(l.id || ""))}" onclick="PBrainCourseHub.selectLessonById('${safeId}')" type="button">
                  <span class="c-lesson-art-content">
                    <span class="c-lesson-art-badges">
                      <span class="c-lesson-pill" style="background:${art.badgeBg};">JAVA • LESSON #${resolvedIdx + 1}</span>
                      ${rowDone ? `<span class="c-lesson-done-pill">✓ DONE</span>` : ""}
                    </span>
                    <span class="c-lesson-art-title">${escapeHtml(title)}</span>
                    <span class="c-lesson-art-arrow ${rowDone ? "is-done" : ""}" aria-hidden="true">${rowDone ? "✓" : "→"}</span>
                  </span>
                  <span class="c-lesson-art-visual" aria-hidden="true">${art.svg}</span>
                </button>`;
            }).join("")}
          </div>
          <div class="c-lessons-footer-bar">
            <span class="c-lessons-range-pill">${filteredLessons.length ? `1–${filteredLessons.length} of ${allLessons.length}` : `0 of ${allLessons.length}`}</span>
          </div>
        ` : renderNoMatchingTopicsCard(allLessons)}`;
    }

    // Global reusable illustrated card design for ALL remaining PBrain courses
    if (typeof PBrainCLessonArt !== "undefined" && PBrainCLessonArt.renderLessonCardHtml && PBrainCLessonArt.renderSectionHeroHtml) {
      const tid = trackMeta ? trackMeta.id : "course";
      const courseShort = (trackMeta && trackMeta.short) || "Course";
      const hasAnyFilter = !!(String(lessonSearch || "").trim() || activeLvl !== "ALL" || hasModOrKw);
      const hasExpert = allLessons.some(l => normalizeLevel(l.level) === "EXPERT");
      const levelChips = [
        { id: "ALL", label: "All" },
        { id: "BEGINNER", label: "Beginner" },
        { id: "INTERMEDIATE", label: "Intermediate" },
        { id: "ADVANCED", label: "Advanced" },
        ...(hasExpert ? [{ id: "EXPERT", label: "Expert" }] : [])
      ].map(ch => ({
        label: ch.label,
        active: activeLvl === ch.id,
        onClick: `PBrainCourseHub.setLessonLevel('${ch.id}')`
      }));
      const moduleChipsHtml = modGroups.length > 1 ? `
        <div class="h-scroll-chips c-lessons-mod-chips">
          <button class="chip ${!hasModOrKw ? "active" : ""}" onclick="PBrainCourseHub.clearModuleFilter()" type="button">All Modules (${allLessons.length})</button>
          ${modGroups.map(g => {
            const isModActive = isModuleGroupActive(g);
            return `<button class="chip ${isModActive ? "active" : ""}" data-module-id="${escapeHtml(g.id)}" onclick="PBrainCourseHub.setLessonModuleById('${escapeJsAttr(g.id)}')" type="button">${escapeHtml(g.key)} (${g.count})</button>`;
          }).join("")}
        </div>` : "";
      const resumeHtml = (lastOpened && Number.isFinite(lastOpened.idx) && allLessons[lastOpened.idx])
        ? `<button class="btn btn-primary c-lessons-resume-btn" onclick="PBrainCourseHub.jumpToLessonIndex(${lastOpened.idx})" type="button">▶ Resume #${escapeHtml(String(lastOpened.number))}</button>`
        : "";
      const resolvedCourseTheme = getActiveCourseTheme();
      const courseAccent = (resolvedCourseTheme && resolvedCourseTheme.accent) || (PBrainCLessonArt.COURSE_ACCENTS && PBrainCLessonArt.COURSE_ACCENTS[tid]) || accent;
      const slug = String(tid).replace(/[^a-z0-9]/gi, "_");
      const heroHtml = PBrainCLessonArt.renderSectionHeroHtml({
        testId: `${slug}_lessons_header`,
        badgeText: courseShort,
        heading: `${trackMeta.title} – ${allLessons.length} Lessons`,
        subtitle: `${isFiltered ? `Showing ${filteredLessons.length} of ${allLessons.length} lessons • ` : ""}${trackMeta.subtitle || "Build strong concepts with interactive lessons"} (${doneCount}/${allLessons.length} completed)`,
        searchId: "chLessonSearchInput",
        searchName: `pbrain_${slug}_lesson_search`,
        searchValue: lessonSearch,
        searchPlaceholder: `Search ${trackMeta.title} lessons...`,
        onSearch: "PBrainCourseHub.setLessonSearch(this.value)",
        levelChips,
        levelAriaLabel: `Filter ${trackMeta.title} lessons by difficulty`,
        moduleChipsHtml,
        hasFilter: hasAnyFilter,
        onReset: "PBrainCourseHub.resetTopicFilters()",
        resumeHtml
      });

      return `
        ${heroHtml}
        ${filteredLessons.length ? `
          <div class="c-lesson-cards-grid" data-testid="course_topics_directory">
            ${filteredLessons.map((l, idx) => {
              const origIdx = allLessons.indexOf(l);
              const resolvedIdx = origIdx >= 0 ? origIdx : idx;
              const rowDone = isLessonDone(trackMeta.id, l, resolvedIdx);
              const title = l.topicName || l.title || `Topic ${l.number || idx + 1}`;
              const safeId = escapeHtml(String(l.id || "").replace(/\\/g, "\\\\").replace(/'/g, "\\'"));
              const isCssItem = tid === "lang_html_css" && String(l.tech || "").toUpperCase() === "CSS";
              const itemKey = isCssItem ? "lang_css" : (tid === "lang_html_css" ? "lang_html" : tid);
              const itemAccent = isCssItem ? "#0284C7" : (tid === "lang_html_css" ? "#E11D48" : courseAccent);
              const pillPrefix = tid === "lang_html_css" ? (isCssItem ? "CSS" : "HTML") : courseShort.toUpperCase();
              const clickCall = l.id !== undefined && l.id !== null && String(l.id) !== ""
                ? `PBrainCourseHub.selectLessonById('${safeId}')`
                : `PBrainCourseHub.selectLesson(${idx})`;
              return PBrainCLessonArt.renderLessonCardHtml({
                courseKey: itemKey,
                item: l,
                idx: resolvedIdx,
                accent: itemAccent,
                badgeText: `${pillPrefix} • LESSON #${resolvedIdx + 1}`,
                title,
                isDone: rowDone,
                dataTestId: `topic_card_${String(l.id || idx)}`,
                dataId: String(l.id || ""),
                onClick: clickCall
              });
            }).join("")}
          </div>
          <div class="c-lessons-footer-bar">
            <span class="c-lessons-range-pill">${filteredLessons.length ? `1–${filteredLessons.length} of ${allLessons.length}` : `0 of ${allLessons.length}`}</span>
          </div>
        ` : renderNoMatchingTopicsCard(allLessons)}`;
    }

    return `
      <div class="card">
        <div class="section-head" style="flex-wrap:wrap;gap:10px;">
          <div>
            <div class="section-title">${escapeHtml(trackMeta.title)} — All Topics (${allLessons.length})</div>
            <div class="section-sub">${isFiltered ? `Showing ${filteredLessons.length} of ${allLessons.length} topics • ` : ""}Click any topic card to open its dedicated full-page learning screen (${doneCount}/${allLessons.length} completed)</div>
          </div>
          ${lastOpened && Number.isFinite(lastOpened.idx) && allLessons[lastOpened.idx] ? `
            <button class="btn btn-primary" style="min-height:40px;" onclick="PBrainCourseHub.jumpToLessonIndex(${lastOpened.idx})" type="button">
              ▶ Resume #${escapeHtml(String(lastOpened.number))}: ${escapeHtml(lastOpened.title)}
            </button>` : ""}
        </div>

        <div style="display:flex;gap:8px;flex-wrap:wrap;align-items:center;margin-top:6px;">
          <input class="search-input" id="chLessonSearchInput" name="pbrain_lesson_topic_search" type="search" autocomplete="off" autocorrect="off" autocapitalize="none" spellcheck="false" data-lpignore="true" data-1p-ignore="true" data-bwignore="true" data-form-type="other" aria-autocomplete="none" enterkeyhint="search" style="flex:1;min-width:200px;" value="${escapeHtml(lessonSearch)}" placeholder="Search ${allLessons.length} ${escapeHtml(trackMeta.short)} topics..." oninput="PBrainCourseHub.setLessonSearch(this.value)" />
          <div class="chip-row">
            ${["ALL", "BEGINNER", "INTERMEDIATE", "ADVANCED", ...(allLessons.some(l => normalizeLevel(l.level) === "EXPERT") ? ["EXPERT"] : [])].map(lv =>
              `<button class="chip ${activeLvl === lv ? "active" : ""}" onclick="PBrainCourseHub.setLessonLevel('${lv}')" type="button">${lv}</button>`
            ).join("")}
          </div>
        </div>

        ${modGroups.length > 1 ? `
          <div class="h-scroll-chips" style="margin-top:6px;">
            <button class="chip ${!hasModOrKw ? "active" : ""}" onclick="PBrainCourseHub.clearModuleFilter()" type="button">All Modules (${allLessons.length})</button>
            ${modGroups.map(g => {
              const isModActive = isModuleGroupActive(g);
              return `<button class="chip ${isModActive ? "active" : ""}" data-module-id="${escapeHtml(g.id)}" onclick="PBrainCourseHub.setLessonModuleById('${escapeJsAttr(g.id)}')" type="button">${escapeHtml(g.key)} (${g.count})</button>`;
            }).join("")}
          </div>` : ""}
      </div>

      ${filteredLessons.length ? `
        <div class="topics-directory-grid" data-testid="course_topics_directory">
          ${filteredLessons.map((l, idx) => {
            const origIdx = allLessons.indexOf(l);
            const resolvedIdx = origIdx >= 0 ? origIdx : idx;
            const rowDone = isLessonDone(trackMeta.id, l, resolvedIdx);
            const title = l.topicName || l.title || `Topic ${l.number || idx + 1}`;
            const lvl = normalizeLevel(l.level);
            const modTag = [l.tech, l.sectionTag || l.module].filter(Boolean).join(" • ");
            const preview = l.introduction || l.definition || l.summary || "";
            const info = getLessonCodeAndLang(l);
            const hasCode = !!(l.workingProgram || l.primaryCode || l.htmlCode);
            const hasPlot = codeSupportsPlots(info.lang, info.code);
            const hasQuiz = collectLessonMcqs(l).length > 0;
            return `
              <button class="topic-directory-card ${rowDone ? "is-done" : ""}" data-testid="topic_card_${escapeHtml(String(l.id || idx))}" onclick="PBrainCourseHub.selectLesson(${idx})" type="button">
                <div class="topic-dir-card-top">
                  <span class="topic-dir-num" style="background:${rowDone ? "#059669" : accent};">#${l.number || idx + 1}</span>
                  <div class="topic-dir-badges">
                    <span class="diff-badge">${escapeHtml(lvl)}</span>
                    <span class="diff-badge ${rowDone ? "done" : ""}">${rowDone ? "✓ Completed" : "Open →"}</span>
                  </div>
                </div>
                <div class="topic-dir-title">${escapeHtml(title)}</div>
                ${modTag ? `<div class="topic-dir-mod">${escapeHtml(modTag)}</div>` : ""}
                ${preview ? `<div class="topic-dir-preview">${escapeHtml(preview)}</div>` : ""}
                <div class="topic-dir-meta-pills">
                  ${hasCode ? `<span class="topic-mini-pill">${l.htmlCode ? "Live HTML/CSS" : `${escapeHtml(info.lang.toUpperCase())} Code`}</span>` : ""}
                  ${hasPlot ? `<span class="topic-mini-pill plot">📊 Graph Output</span>` : ""}
                  ${hasQuiz ? `<span class="topic-mini-pill">Quiz Check</span>` : ""}
                </div>
              </button>`;
          }).join("")}
        </div>
      ` : renderNoMatchingTopicsCard(allLessons)}
    `;
  }

  function renderLessonDetail(l, filteredLen, trackLangKey) {
    if (!l) {
      return `
        <div class="card">
          <div class="section-title">Topic Not Found</div>
          <p class="section-sub">No matching topic is currently selected.</p>
          <button class="btn btn-outline" onclick="PBrainCourseHub.backToTopics()" type="button">← Back to Topics</button>
        </div>`;
    }
    const title = l.topicName || l.title || `Lesson ${l.number || ""}`;
    const level = normalizeLevel(l.level);
    const sec = [l.tech, l.sectionTag || l.module].filter(Boolean).join(" • ");
    const detailText = l.detailedExplanation || l.completeConceptInfo || l.summary || "";
    const extraConceptInfo = (l.completeConceptInfo && l.detailedExplanation && l.completeConceptInfo !== l.detailedExplanation) ? l.completeConceptInfo : "";
    const steps = l.lineByLineExplanation || l.stepByStepExplanation || [];
    const pts = l.importantPoints || l.importantConcepts || [];
    const expOut = l.expectedOutput || l.expectedBrowserPreview || "";
    const objectives = deriveLearningObjectives(l);
    const rState = ensureTopicRunnerState(l, selectedLessonIdx, false);
    const prevLesson = selectedLessonIdx > 0 ? currentFilteredLessons[selectedLessonIdx - 1] : null;
    const nextLesson = selectedLessonIdx < filteredLen - 1 ? currentFilteredLessons[selectedLessonIdx + 1] : null;
    const resolvedIdx = getResolvedLessonIdx(l, selectedLessonIdx);
    const isDone = trackMeta ? isLessonDone(trackMeta.id, l, resolvedIdx) : false;

    let interactiveEditorHtml = "";
    if (l.htmlCode || l.cssCode) {
      const liveHtml = rState ? rState.code : (l.htmlCode || "");
      const liveCss = rState ? rState.cssCode : (l.cssCode || "");
      const previewDoc = typeof PBrainHtmlCssEngine !== "undefined"
        ? PBrainHtmlCssEngine.buildCombinedDocument(liveHtml, liveCss)
        : (liveCss ? `<style>${liveCss}</style>\n${liveHtml}` : liveHtml);
      const htmlEv = rState && rState.htmlEval ? rState.htmlEval : null;
      interactiveEditorHtml = `
        <div class="topic-section-card topic-inline-runner" data-testid="topic_inline_runner">
          <div class="topic-section-heading">
            <span>Interactive HTML &amp; CSS Editor &amp; Live Browser Preview</span>
            <div style="display:flex;gap:6px;flex-wrap:wrap;">
              <button class="btn btn-primary" style="min-height:38px;" onclick="PBrainCourseHub.runTopicHtmlPreview()" type="button">▶ Run &amp; Preview Live</button>
              <button class="btn btn-outline" style="min-height:38px;" onclick="PBrainCourseHub.resetTopicEditorCode()" type="button">↺ Reset Code</button>
              <button class="btn btn-outline" style="min-height:38px;" onclick="PBrainCourseHub.runCurrentLessonCode('html')" type="button">Open in Full Compiler →</button>
            </div>
          </div>
          <div class="hc-dual-grid">
            <div class="practice-editor-shell">
              <div class="practice-editor-head"><span>HTML5 Markup</span><span class="practice-editor-meta">Editable</span></div>
              <textarea id="chTopicHtmlEditor" class="practice-code-textarea hc-textarea" spellcheck="false" oninput="PBrainCourseHub.onTopicCodeInput(this.value)">${escapeHtml(liveHtml)}</textarea>
            </div>
            <div class="practice-editor-shell">
              <div class="practice-editor-head"><span>CSS3 Stylesheet</span><span class="practice-editor-meta">Editable</span></div>
              <textarea id="chTopicCssEditor" class="practice-code-textarea hc-textarea" spellcheck="false" oninput="PBrainCourseHub.onTopicCssInput(this.value)">${escapeHtml(liveCss)}</textarea>
            </div>
          </div>
          <div>
            <div class="section-sub" style="font-weight:800;margin-bottom:4px;">Actual Rendered Browser Output</div>
            <iframe id="chTopicHtmlPreviewFrame" class="html-preview-frame" style="height:210px;" sandbox="allow-scripts" srcdoc="${escapeHtml(previewDoc)}"></iframe>
          </div>
          ${htmlEv ? `
            <div class="practice-console-card ${htmlEv.valid ? "is-success" : "is-error"}">
              <div class="practice-console-head">
                <span class="practice-status-pill ${htmlEv.valid ? "is-success" : "is-error"}">${htmlEv.valid ? "✓ HTML/CSS Validated & Rendered" : "⚠ Syntax Diagnostic"}</span>
                <span class="practice-console-lang">Browser Sandbox Preview</span>
              </div>
              ${htmlEv.diagnostics && htmlEv.diagnostics.length ? `<pre class="practice-console-text ${htmlEv.valid ? "" : "is-error"}">${escapeHtml(htmlEv.diagnostics.map(d => `[${d.level.toUpperCase()}] ${d.message}`).join("\n"))}</pre>` : `<div class="practice-console-text">Clean HTML5 &amp; CSS3 syntax — live preview updated above.</div>`}
            </div>` : ""}
        </div>`;
    } else if (l.primaryCode || l.secondaryCode || l.workingProgram) {
      const useSec = selectedDsLang === "secondary" && l.secondaryCode;
      const activeLang = rState ? rState.lang : mapProgramLang(l.codeLanguage, trackLangKey || "python");
      const activeCode = rState ? rState.code : (l.workingProgram || l.primaryCode || "");
      const activeStdin = rState ? rState.stdin : "";
      const langLbl = (l.primaryCode || l.secondaryCode)
        ? (useSec ? (l.secondaryLanguage || "Secondary") : (l.primaryLanguage || "Python"))
        : (l.codeLanguage || activeLang.toUpperCase());
      const hasPlotHint = codeSupportsPlots(activeLang, activeCode);
      const isRunning = !!(rState && rState.running);
      const res = rState && !isRunning ? rState.res : null;
      const outText = res ? PBrainCompiler.formatResult(res) : "";

      interactiveEditorHtml = `
        <div class="topic-section-card topic-inline-runner" data-testid="topic_inline_runner">
          <div class="topic-section-heading">
            <div style="display:flex;align-items:center;gap:8px;flex-wrap:wrap;">
              <span>Sample Program &amp; Interactive Code Editor (${escapeHtml(langLbl)})</span>
              ${hasPlotHint ? `<span class="diff-badge done">📊 Visualization Output Ready</span>` : ""}
            </div>
            <div class="chip-row">
              ${l.primaryCode ? `<button class="chip ${!useSec ? "active" : ""}" onclick="PBrainCourseHub.setDsLang('primary')" type="button">${escapeHtml(l.primaryLanguage || "Primary")}</button>` : ""}
              ${l.secondaryCode ? `<button class="chip ${useSec ? "active" : ""}" onclick="PBrainCourseHub.setDsLang('secondary')" type="button">${escapeHtml(l.secondaryLanguage || "Secondary")}</button>` : ""}
            </div>
          </div>
          ${l.exampleSummary ? `<div class="section-sub" style="margin-bottom:4px;"><strong>Example Focus:</strong> ${escapeHtml(l.exampleSummary)}</div>` : ""}
          <div class="practice-editor-shell">
            <div class="practice-editor-head">
              <span>${escapeHtml(trackMeta.short)} • ${escapeHtml(activeLang.toUpperCase())}</span>
              <span class="practice-editor-meta">Editable Topic Sandbox</span>
            </div>
            <textarea id="chTopicCodeEditor" class="practice-code-textarea" style="min-height:210px;" spellcheck="false" oninput="PBrainCourseHub.onTopicCodeInput(this.value)">${escapeHtml(activeCode)}</textarea>
          </div>
          <div style="display:flex;flex-direction:column;gap:4px;">
            <label for="chTopicStdinInput" style="font-size:0.74rem;font-weight:700;color:var(--text-secondary);">Program Stdin / Sample Input (optional)</label>
            <input id="chTopicStdinInput" class="practice-stdin-input" style="min-height:40px;" value="${escapeHtml(activeStdin)}" placeholder="Enter stdin lines if program reads input..." oninput="PBrainCourseHub.onTopicStdinInput(this.value)" />
          </div>
          <div class="practice-action-row">
            <button class="btn btn-primary practice-run-btn" id="chTopicRunBtn" ${isRunning ? "disabled" : ""} onclick="PBrainCourseHub.runTopicEditorCode()" type="button">
              ${isRunning ? `⏳ Running ${escapeHtml(activeLang.toUpperCase())}...` : `▶ Run ${escapeHtml(activeLang.toUpperCase())} Code`}
            </button>
            <button class="btn btn-outline practice-reset-btn" onclick="PBrainCourseHub.resetTopicEditorCode()" type="button">↺ Reset Code</button>
            <button class="btn btn-outline practice-reset-btn" onclick="PBrainCourseHub.runCurrentLessonCode('${escapeHtml(activeLang)}')" type="button">Open in Full Compiler →</button>
          </div>
          ${isRunning ? `<div class="sample-box">⏳ Compiling and executing ${escapeHtml(activeLang.toUpperCase())} code...</div>` : ""}
          ${res ? `
            <div class="practice-console-card ${res.success ? "is-success" : "is-error"}" data-testid="topic_actual_output">
              <div class="practice-console-head">
                <span class="practice-status-pill ${res.success ? "is-success" : "is-error"}">${res.success ? "✓ Program Executed Successfully" : "⚠ Execution Error"}</span>
                <span class="practice-console-lang">${escapeHtml(activeLang.toUpperCase())}${res.executionTimeMs ? ` • ${res.executionTimeMs}ms` : ""}</span>
              </div>
              <pre class="practice-console-text ${res.success ? "" : "is-error"}">${escapeHtml(outText || (res.success ? "(Program finished with no stdout)" : "Execution failed."))}</pre>
              <div id="chTopicVisualHost" class="visual-host"></div>
            </div>` : ""}
        </div>`;
    }

    const lessonMcqs = collectLessonMcqs(l);
    const mcqsHtml = lessonMcqs.length ? `
      <div class="topic-section-card" data-testid="topic_quiz_section">
        <div class="topic-section-heading"><span>Topic Quiz &amp; Solutions (${lessonMcqs.length} Question${lessonMcqs.length > 1 ? "s" : ""})</span></div>
        <div style="display:flex;flex-direction:column;gap:10px;">
          ${lessonMcqs.map((mcq, mi) => {
            const fbKey = `${l.id || selectedLessonIdx}__${mi}`;
            const picked = lessonMcqFeedback[fbKey];
            const corr = Number(mcq.correctIndex ?? mcq.correctOptionIndex ?? 0);
            const answered = picked !== undefined && picked !== null;
            return `<div class="sample-box" style="border-left:4px solid var(--indigo);">
              <div style="font-weight:800;font-size:0.84rem;margin-bottom:6px;">${lessonMcqs.length > 1 ? `Q${mi + 1}. ` : ""}${escapeHtml(mcq.question || mcq.prompt || "")}</div>
              ${mcq.codeSnippet ? `<pre class="code-pre" style="margin-bottom:6px;">${escapeHtml(mcq.codeSnippet)}</pre>` : ""}
              <div class="practice-options-stack">
                ${mcq.options.map((o, oi) => {
                  let cls = "practice-option-btn";
                  if (answered) {
                    if (oi === corr) cls += " is-correct";
                    else if (picked === oi) cls += " is-wrong";
                  }
                  return `<button class="${cls}" onclick="PBrainCourseHub.checkLessonMcq('${escapeHtml(fbKey)}',${oi})" type="button">
                    <span class="practice-option-key">${String.fromCharCode(65 + oi)}.</span>
                    <span class="practice-option-text">${escapeHtml(o)}</span>
                    ${answered && oi === corr ? `<span class="practice-option-mark">✓</span>` : (answered && picked === oi ? `<span class="practice-option-mark">✕</span>` : "")}
                  </button>`;
                }).join("")}
              </div>
              ${answered ? `<div class="practice-explanation-box ${picked === corr ? "output" : "bug"}" style="margin-top:8px;"><strong>${picked === corr ? "✓ Correct!" : `✕ Answer: ${String.fromCharCode(65 + corr)}`}</strong> ${escapeHtml(mcq.explanation || "")}</div>` : ""}
            </div>`;
          }).join("")}
        </div>
      </div>` : "";

    return `
      <div class="topic-full-page" data-testid="topic_full_page">
        <div class="topic-nav-bar">
          <div class="topic-nav-left">
            <button class="btn btn-outline" style="min-height:42px;" data-testid="topic_back_btn" onclick="PBrainCourseHub.backToTopics()" type="button">← Back to Topics</button>
            <div class="topic-nav-crumbs">
              <span class="diff-badge">${escapeHtml(trackMeta.short)}</span>
              <span class="section-sub" style="font-weight:700;">Lesson ${resolvedIdx + 1} of ${(courseData && Array.isArray(courseData.lessons)) ? courseData.lessons.length : filteredLen} • ${isDone ? "✓ Completed" : "In Progress"}</span>
            </div>
          </div>
          <div class="topic-nav-actions">
            <button class="btn ${isDone ? "btn-emerald" : "btn-outline"}" style="min-height:42px;" data-testid="topic_mark_complete_btn" onclick="PBrainCourseHub.toggleCurrentLessonComplete()" type="button">${isDone ? "✓ Completed" : "✓ Mark as Completed"}</button>
            <button class="btn btn-outline" style="min-height:42px;" data-testid="topic_prev_btn" ${selectedLessonIdx <= 0 ? "disabled" : ""} onclick="PBrainCourseHub.stepLesson(-1)" type="button">← Previous Topic</button>
            <button class="btn btn-primary" style="min-height:42px;" data-testid="topic_next_btn" ${selectedLessonIdx >= filteredLen - 1 ? "disabled" : ""} onclick="PBrainCourseHub.stepLesson(1)" type="button">Next Topic →</button>
          </div>
        </div>

        <article class="card topic-hero-card">
          <div class="section-head" style="flex-wrap:wrap;gap:8px;">
            <div>
              <span class="diff-badge">${escapeHtml(level)}${sec ? " • " + escapeHtml(sec) : ""}</span>
              <h2 class="topic-page-title">#${trackMeta && trackMeta.id === "lang_c" ? (resolvedIdx + 1) : (l.number || selectedLessonIdx + 1)} ${escapeHtml(title)}</h2>
            </div>
            <span class="diff-badge ${isDone ? "done" : ""}">${isDone ? "✓ Completed" : "In Study"}</span>
          </div>
          ${l.introduction ? `<p class="topic-intro-text">${escapeHtml(l.introduction)}</p>` : ""}
          ${l.definition ? `<div class="explain-box"><span>📘</span><div><strong>Core Definition:</strong> ${escapeHtml(l.definition)}</div></div>` : ""}
        </article>

        <div class="topic-objectives-card">
          <div class="topic-section-heading"><span>🎯 Learning Objectives</span></div>
          <ul class="topic-objectives-list">
            ${objectives.map(obj => `<li>${escapeHtml(obj)}</li>`).join("")}
          </ul>
        </div>

        ${(detailText || extraConceptInfo || l.commandDescription) ? `
          <div class="topic-section-card">
            <div class="topic-section-heading"><span>Detailed Explanation</span></div>
            ${detailText ? `<p style="font-size:0.84rem;color:var(--text-secondary);line-height:1.6;white-space:pre-wrap;margin:0;">${escapeHtml(detailText)}</p>` : ""}
            ${extraConceptInfo ? `<div class="sample-box" style="margin-top:8px;font-size:0.8rem;color:var(--text-secondary);white-space:pre-wrap;"><strong>Complete Concept Overview:</strong>\n${escapeHtml(extraConceptInfo)}</div>` : ""}
            ${l.commandDescription ? `<div class="sample-box" style="margin-top:8px;font-size:0.8rem;color:var(--text-secondary);"><strong>Command Purpose:</strong> ${escapeHtml(l.commandDescription)}</div>` : ""}
          </div>` : ""}

        ${(l.syntax || l.syntaxExplanation || (Array.isArray(l.commandOptions) && l.commandOptions.length)) ? `
          <div class="topic-section-card">
            <div class="topic-section-heading"><span>Syntax &amp; Explanation</span></div>
            ${l.syntax ? `<pre class="code-pre">${escapeHtml(l.syntax)}</pre>` : ""}
            ${l.syntaxExplanation ? `<p style="font-size:0.81rem;color:var(--text-secondary);line-height:1.58;margin:8px 0 0;white-space:pre-wrap;">${escapeHtml(l.syntaxExplanation)}</p>` : ""}
            ${renderBullets("Command Options & Flags", l.commandOptions)}
          </div>` : ""}

        ${(pts.length || l.importantNotes || l.workingPrinciples || l.architectureComponents || l.architectureSummary || l.typesAndClassifications || l.classifications || l.importantTerminology || l.requiredLibraries || l.advantages || l.disadvantages || l.practicalUseCases || l.realWorldApplications) ? `
          <div class="topic-section-card">
            <div class="topic-section-heading"><span>Important Concepts &amp; Architecture</span></div>
            <div style="display:flex;flex-direction:column;gap:8px;">
              ${renderBullets("Important Concepts & Key Points", pts)}
              ${renderBullets("Important Notes", l.importantNotes)}
              ${renderBullets("Working Principles", l.workingPrinciples)}
              ${renderBullets("Architecture & Components", l.architectureComponents || l.architectureSummary)}
              ${renderBullets("Types & Classifications", l.typesAndClassifications || l.classifications)}
              ${renderBullets("Key Terminology", l.importantTerminology)}
              ${renderBullets("Required Libraries & Environment", l.requiredLibraries)}
              <div class="grid-2">
                ${renderBullets("Advantages", l.advantages)}
                ${renderBullets("Disadvantages & Trade-offs", l.disadvantages)}
              </div>
              ${renderBullets("Practical Use Cases", l.practicalUseCases)}
              ${renderBullets("Real-World Applications", l.realWorldApplications)}
            </div>
          </div>` : ""}

        ${interactiveEditorHtml}

        ${(expOut || l.executionInstructions) ? `
          <div class="topic-section-card">
            <div class="topic-section-heading"><span>Expected Output &amp; Verification</span></div>
            ${expOut ? `<div class="result-box"><pre style="white-space:pre-wrap;font-family:ui-monospace,monospace;font-size:0.78rem;margin:0;">${escapeHtml(expOut)}</pre></div>` : ""}
            ${l.executionInstructions ? `<div class="sample-box" style="margin-top:6px;font-size:0.79rem;"><strong>Execution Notes:</strong> ${escapeHtml(l.executionInstructions)}</div>` : ""}
          </div>` : ""}

        ${renderStepByStepSection(steps)}
        ${trackMeta && trackMeta.id === "lang_c" ? "" : renderPracticeProgramsSection(l.practicePrograms)}

        ${(l.commonErrors || l.troubleshooting) ? `
          <div class="topic-mistakes-card">
            <div class="topic-section-heading"><span>⚠ Common Mistakes &amp; Troubleshooting</span></div>
            ${renderBullets("Avoid These Pitfalls", l.commonErrors || l.troubleshooting)}
          </div>` : ""}

        ${(Array.isArray(l.practiceQuestions) && l.practiceQuestions.length) ? `
          <div class="topic-section-card">
            <div class="topic-section-heading"><span>Practice Questions (${l.practiceQuestions.length})</span></div>
            ${renderBullets("Self-Practice Prompts", l.practiceQuestions)}
          </div>` : ""}

        ${trackMeta && trackMeta.id === "lang_c" ? "" : renderTopicInterviewQuestions(l.interviewQuestions)}
        ${trackMeta && trackMeta.id === "lang_c" ? "" : mcqsHtml}

        ${(Array.isArray(l.quickRevision) && l.quickRevision.length) ? `
          <div class="topic-section-card topic-revision-card" data-testid="topic_quick_revision_card">
            <div class="topic-section-heading"><span>⚡ Quick Revision (${l.quickRevision.length} Key Takeaways)</span></div>
            <ul class="topic-objectives-list">
              ${l.quickRevision.map(item => `<li>${escapeHtml(typeof item === "string" ? item : formatPairItem(item))}</li>`).join("")}
            </ul>
          </div>` : ""}

        <div class="topic-footer-nav">
          <button class="btn btn-outline" style="min-height:46px;" onclick="PBrainCourseHub.backToTopics()" type="button">← Back to Topics</button>
          <div class="topic-footer-center">
            <button class="btn btn-outline" style="min-height:46px;" ${!prevLesson ? "disabled" : ""} onclick="PBrainCourseHub.stepLesson(-1)" type="button">
              ← Previous${prevLesson ? `: ${escapeHtml((prevLesson.topicName || prevLesson.title || "").slice(0, 26))}` : ""}
            </button>
            <button class="btn ${isDone ? "btn-emerald" : "btn-outline"}" style="min-height:46px;" onclick="PBrainCourseHub.toggleCurrentLessonComplete()" type="button">
              ${isDone ? "✓ Completed" : "✓ Mark as Completed"}
            </button>
            <button class="btn btn-primary" style="min-height:46px;" ${!nextLesson ? "disabled" : ""} onclick="PBrainCourseHub.stepLesson(1)" type="button">
              Next${nextLesson ? `: ${escapeHtml((nextLesson.topicName || nextLesson.title || "").slice(0, 26))}` : ""} →
            </button>
          </div>
        </div>
      </div>`;
  }

  function render() {
    const host = document.getElementById("lessonReaderCard");
    if (!host || !trackMeta) return;
    ensureHubState();

    const activeEl = typeof document !== "undefined" ? document.activeElement : null;
    const focusId = activeEl && activeEl.id ? activeEl.id : null;
    const focusSelStart = focusId && typeof activeEl.selectionStart === "number" ? activeEl.selectionStart : null;

    syncLearnCatalogVisibility(true);
    host.style.display = "flex";
    document.getElementById("readerTitle").textContent = trackMeta.title;
    document.getElementById("readerCategory").textContent = `${trackMeta.category} • ${trackMeta.level} • ${trackMeta.lessons} Lessons`;
    document.getElementById("readerBody").textContent = trackMeta.summary;
    const emblemEl = document.getElementById("readerEmblem");
    const activeCourseTheme = applyActiveCourseTheme(true);
    if (emblemEl) {
      emblemEl.textContent = trackMeta.short || "PB";
      emblemEl.style.background = (activeCourseTheme && activeCourseTheme.accent) || trackMeta.color || "#2563EB";
      emblemEl.style.boxShadow = activeCourseTheme ? `0 4px 14px rgba(${activeCourseTheme.rgb}, 0.30)` : "";
    }

    const done = (appState.completedTrackIds || []).includes(trackMeta.id);
    const markBtn = document.getElementById("markTrackCompleteBtn");
    if (markBtn) {
      markBtn.textContent = done ? "Completed ✓" : "✓ Mark Completed";
      markBtn.onclick = () => toggleTrackComplete(trackMeta.id);
    }
    const bmBtn = document.getElementById("bookmarkTrackBtn");
    if (bmBtn) {
      const isBm = (appState.bookmarkedTrackIds || []).includes(trackMeta.id);
      bmBtn.textContent = isBm ? "★ Bookmarked" : "☆ Bookmark";
      bmBtn.className = isBm ? "btn btn-indigo" : "btn btn-outline";
      bmBtn.onclick = () => {
        if (typeof PBrainProfile !== "undefined" && PBrainProfile.toggleBookmark) {
          PBrainProfile.toggleBookmark(trackMeta.id);
        }
        render();
      };
    }
    const compBtn = document.getElementById("tryTrackCompilerBtn");
    if (compBtn) compBtn.onclick = () => openCompilerWithCode(trackMeta.langKey || "java", trackMeta.sampleCode);

    const modHost = document.getElementById("readerModules");
    if (!modHost) return;
    if (!courseData) {
      if (courseLoadState === "error" || courseLoadState === "invalid_track") {
        modHost.innerHTML = renderNoMatchingTopicsCard([], []);
      } else {
        modHost.innerHTML = `<div class="sample-box" data-testid="course_loading_indicator">Loading complete ${escapeHtml(trackMeta.title)} curriculum &amp; interactive exercises...</div>`;
      }
      return;
    }

    const isC = trackMeta.id === "lang_c";
    const lessons = courseData.lessons || [];
    const programs = courseData.programs || [];
    const projects = courseData.projects || [];
    currentProjectsList = projects;
    const frameworks = courseData.frameworks || [];
    const tests = courseData.tests || [];
    const commands = courseData.commands || [];
    const quizzes = normalizeQuizzes(courseData.quizzes);
    const interviews = normalizeInterviews(courseData.interviews);
    const rVizExamples = (trackMeta.id === "r_programming" && typeof PBrainVisuals !== "undefined" && Array.isArray(PBrainVisuals.R_GRAPH_EXAMPLES))
      ? PBrainVisuals.R_GRAPH_EXAMPLES : [];
    const hasEmbeddedCompiler = !isC && ["lang_cpp", "lang_python", "lang_java", "r_programming", "machine_learning", "ai"].includes(trackMeta.id);

    if (isC) {
      document.getElementById("readerBody").textContent = `${lessons.length} structured lessons & ${programs.length} practical C programs — Basics, Data Structures & System Programming.`;
    }

    const tabs = [{ id: "home", label: "Home" }];
    if (lessons.length) tabs.push({ id: "lessons", label: `Lessons (${lessons.length})` });
    if (programs.length) tabs.push({ id: "programs", label: `Programs (${programs.length})` });
    if (!isC) {
      const isJavaCourse = trackMeta.id === "lang_java";
      const isHtmlCssCourse = trackMeta.id === "lang_html_css";
      const isRCourse = trackMeta.id === "r_programming";
      const hideProjIvTab = isJavaCourse || isHtmlCssCourse;
      const hideIvTab = hideProjIvTab || isRCourse;
      if (!hideProjIvTab && projects.length) tabs.push({ id: "projects", label: `Projects (${projects.length})` });
      if (coursePracticeList.length) tabs.push({ id: "practice", label: `Practice (${coursePracticeList.length})` });
      const mappedIvCats = COURSE_INTERVIEW_MAP[trackMeta.id] || [];
      const mappedIvTotal = mappedIvCats.reduce((sum, catId) => {
        if (typeof PBrainInterview !== "undefined" && PBrainInterview.getCategorySummary) {
          return sum + (Number(PBrainInterview.getCategorySummary(catId)?.total) || 0);
        }
        return sum;
      }, 0);
      if (quizzes.length) tabs.push({ id: "quizzes", label: `Quizzes (${quizzes.length})` });
      if (!hideIvTab && (interviews.length || mappedIvCats.length)) {
        const ivTabCount = mappedIvTotal > 0 ? `${mappedIvTotal}` : (interviews.length ? `${interviews.length}` : "");
        tabs.push({ id: "interviews", label: ivTabCount ? `Interview Q&A (${ivTabCount})` : "Interview Q&A" });
      }
      if (trackMeta.id === "lang_html_css") tabs.push({ id: "editor", label: "Live Editor" });
      if (trackMeta.id === "data_science") tabs.push({ id: "sandbox", label: "Analytics Sandbox" });
      if (rVizExamples.length) tabs.push({ id: "visuals", label: `Graphs & ggplot2 (${rVizExamples.length})` });
      if (trackMeta.id === "linux" && commands.length) tabs.push({ id: "commands", label: `Commands (${commands.length})` });
      if (trackMeta.id === "linux") tabs.push({ id: "terminal", label: "Terminal" });
      if (tests.length) tabs.push({ id: "tests", label: `Tests (${tests.length})` });
      if (hasEmbeddedCompiler) tabs.push({ id: "compiler", label: "Compiler" });
    }

    if (!tabs.some(t => t.id === activeSubTab) && tabs.length) {
      // Preserve lessons tab when data payload is unexpectedly empty so diagnostics render clearly
      if (!(activeSubTab === "lessons" && (!Array.isArray(courseData.lessons) || !courseData.lessons.length))) {
        activeSubTab = tabs[0].id;
      }
    }

    const totalLessonsCount = lessons.length;
    const doneLessonsCount = getCourseDoneLessonCount(trackMeta.id, lessons);
    const coursePct = totalLessonsCount > 0 ? Math.min(100, Math.round((doneLessonsCount / totalLessonsCount) * 100)) : 0;

    const isJava = trackMeta.id === "lang_java";
    const hideProjIvStats = isJava || trackMeta.id === "lang_html_css";
    const hideIvStats = hideProjIvStats || trackMeta.id === "r_programming";
    const statsRowHtml = isC
      ? `${lessons.length ? `<span>📘 ${lessons.length} Lessons</span>` : ""}
         ${programs.length ? `<span>💻 ${programs.length} Programs</span>` : ""}`
      : `${lessons.length ? `<span>📘 ${lessons.length} Lessons</span>` : ""}
         ${coursePracticeList.length ? `<span>⚡ ${coursePracticeList.length} Practice Exercises</span>` : ""}
         ${!isJava && frameworks.length ? `<span>☕ ${frameworks.length} Frameworks</span>` : ""}
         ${rVizExamples.length ? `<span>📈 ${rVizExamples.length} Graph Labs</span>` : ""}
         ${commands.length ? `<span>⌘ ${commands.length} Commands</span>` : ""}
         ${programs.length ? `<span>💻 ${programs.length} Programs</span>` : ""}
         ${!hideProjIvStats && projects.length ? `<span>🚀 ${projects.length} Projects</span>` : ""}
         ${tests.length ? `<span>📝 ${tests.length} Tests</span>` : ""}
         ${quizzes.length ? `<span>❓ ${quizzes.length} Quizzes</span>` : ""}
         ${!hideIvStats && interviews.length ? `<span>🎯 ${interviews.length} Interviews</span>` : ""}`;

    const isCpp = trackMeta.id === "lang_cpp";
    const hideChromeForCDetail = (activeSubTab === "lessons" && topicViewOpen) || (activeSubTab === "programs" && cProgramViewOpen) || (activeSubTab === "practice" && trackMeta.id === "r_programming" && prac.rViewOpen);
    let bodyHtml = hideChromeForCDetail ? "" : `
      <div class="learn-hub-progress-strip">
        <div class="learn-hub-progress-top">
          <span><strong>Course Progress:</strong> ${doneLessonsCount} / ${totalLessonsCount} Lessons Completed</span>
          <span class="learn-hub-pct">${coursePct}%</span>
        </div>
        <div class="progress-track"><div class="progress-fill" style="width:${coursePct}%;background:var(--course-bar-grad, linear-gradient(90deg,${escapeHtml((activeCourseTheme && activeCourseTheme.deep) || "#1E3A8A")},${escapeHtml((activeCourseTheme && activeCourseTheme.accent) || "#1D4ED8")}));"></div></div>
        <div class="learn-hub-stats-row">
          ${statsRowHtml}
        </div>
      </div>
      <div class="course-hub-tabs">${tabs.map(t =>
      `<button class="chip ${activeSubTab === t.id ? "active" : ""}" onclick="PBrainCourseHub.setTab('${t.id}')" type="button">${escapeHtml(t.label)}</button>`
    ).join("")}</div>`;

    if (activeSubTab === "home") {
      bodyHtml += renderCourseHomeTab();
    } else if (activeSubTab === "practice") {
      bodyHtml += renderCoursePracticeTab();
    } else if (activeSubTab === "frameworks" && !isJava) {
      bodyHtml += renderJavaFrameworksTab();
    } else if (activeSubTab === "editor") {
      bodyHtml += renderHtmlCssEditorTab();
    } else if (activeSubTab === "sandbox") {
      bodyHtml += renderDsSandboxTab();
    } else if (activeSubTab === "commands") {
      bodyHtml += renderLinuxCommandsTab();
    } else if (activeSubTab === "terminal") {
      bodyHtml += renderLinuxTerminalTab();
    } else if (activeSubTab === "tests") {
      bodyHtml += renderTestsTab(tests);
    } else if (activeSubTab === "compiler") {
      bodyHtml += renderCourseCompilerTab();
    } else if (activeSubTab === "lessons") {
      if (!Array.isArray(lessons) || !lessons.length) {
        currentFilteredLessons = [];
        topicViewOpen = false;
        bodyHtml += renderNoMatchingTopicsCard([], []);
      } else {
        const filtered = filterLessonsList(lessons);
        currentFilteredLessons = filtered;
        if (selectedLessonIdx >= filtered.length) selectedLessonIdx = 0;
        const cur = filtered[selectedLessonIdx];
        if (topicViewOpen && cur) {
          bodyHtml += renderLessonDetail(cur, filtered.length, trackMeta.langKey);
        } else {
          topicViewOpen = false;
          bodyHtml += renderTopicDirectory(lessons, filtered);
        }
      }
    } else if (activeSubTab === "visuals") {
      const cats = ["ALL", ...new Set(rVizExamples.map(ex => ex.category).filter(Boolean))];
      const filteredViz = rVizExamples.filter(ex => rVizCatFilter === "ALL" || ex.category === rVizCatFilter);
      bodyHtml += `
        <div class="r-viz-guide-card" style="margin-bottom:10px;">
          <div class="r-viz-guide-head">
            <div>
              <strong>R Statistical Visualization &amp; ggplot2 Studio (${rVizExamples.length} Examples)</strong>
              <div class="section-sub">Executes real R 4.0 scripts headlessly via Judge0 R engine with automatic Cairo PNG/SVG capture, interactive resize &amp; inspector controls, and PBrain's embedded ggplot2 compatibility runtime.</div>
            </div>
            <div class="chip-row">
              ${cats.map(c => `<button class="chip ${rVizCatFilter === c ? "active" : ""}" onclick="PBrainCourseHub.setRVizCategory('${escapeHtml(c)}')" type="button">${escapeHtml(c)}</button>`).join("")}
            </div>
          </div>
        </div>
        <div style="display:flex;flex-direction:column;gap:12px;">
          ${filteredViz.map(ex => {
            const rState = rVizRunState[ex.id] || null;
            const isRunning = !!(rState && rState.running);
            const res = rState && !isRunning ? rState.res : null;
            const outText = res ? PBrainCompiler.formatResult(res) : "";
            return `
              <article class="card" id="rviz-card-${escapeHtml(ex.id)}">
                <div class="section-head" style="flex-wrap:wrap;gap:8px;">
                  <div>
                    <div class="section-title">#${ex.order} ${escapeHtml(ex.title)}</div>
                    <div class="section-sub">${escapeHtml(ex.category)} • Packages: ${escapeHtml((ex.packages || []).join(", "))}</div>
                  </div>
                  <div style="display:flex;gap:6px;flex-wrap:wrap;">
                    <button class="btn btn-primary" style="min-height:36px;" ${isRunning ? "disabled" : ""} onclick="PBrainCourseHub.runRVizExample('${escapeHtml(ex.id)}')" type="button">
                      ${isRunning ? "⏳ Rendering..." : "▶ Execute &amp; Render Graph"}
                    </button>
                    <button class="btn btn-outline" style="min-height:36px;" onclick="PBrainCourseHub.openRVizInCompiler('${escapeHtml(ex.id)}')" type="button">
                      Open in Compiler →
                    </button>
                  </div>
                </div>
                <div class="r-viz-meta-grid">
                  <div class="r-viz-meta-item"><div class="r-viz-meta-label">Sample Data</div><div class="r-viz-meta-val"><code>${escapeHtml(ex.sampleData)}</code></div></div>
                  <div class="r-viz-meta-item"><div class="r-viz-meta-label">Explanation</div><div class="r-viz-meta-val">${escapeHtml(ex.explanation)}</div></div>
                  <div class="r-viz-meta-item"><div class="r-viz-meta-label">Expected Learning Outcome</div><div class="r-viz-meta-val">${escapeHtml(ex.learningOutcome)}</div></div>
                </div>
                <pre class="code-pre" style="margin-top:8px;">${escapeHtml(ex.code)}</pre>
                ${isRunning ? `<div class="sample-box" style="margin-top:8px;">⏳ Compiling &amp; rendering ${escapeHtml(ex.title)} in headless R...</div>` : ""}
                ${res ? `
                  <div class="practice-console-card ${res.success ? "is-success" : "is-error"}" style="margin-top:8px;">
                    <div class="practice-console-head">
                      <span class="practice-status-pill ${res.success ? "is-success" : "is-error"}">${res.success ? "✓ R Execution Complete" : "⚠ R Execution Error"}</span>
                      <span class="practice-console-lang">R (${escapeHtml(ex.title)})</span>
                    </div>
                    <pre class="practice-console-text ${res.success ? "" : "is-error"}">${escapeHtml(outText)}</pre>
                    <div id="rviz-host-${escapeHtml(ex.id)}" class="visual-host" data-testid="rviz_output_host_${escapeHtml(ex.id)}"></div>
                  </div>` : ""}
              </article>`;
          }).join("")}
        </div>`;
    } else if (activeSubTab === "programs") {
      const q = programSearch.trim().toLowerCase();
      if (isC) {
        const kannadaOn = !!appState.cKannadaMode;
        const diffVals = [...new Set(programs.map(p => String(p.difficulty || "").trim()).filter(Boolean))];
        const catVals = [...new Set(programs.map(p => String(p.category || "").trim()).filter(Boolean))];
        const hasBasicNoCat = programs.some(p => !p.category);
        const filtered = filterCProgramsList(programs);
        currentFilteredPrograms = filtered;

        if (cProgramViewOpen && cProgramSelectedId) {
          bodyHtml += renderCProgramDetail(programs, filtered);
        } else {
          cProgramViewOpen = false;
          const totalFiltered = filtered.length;
          const hasActiveFilter = !!(q || cProgramDiffFilter !== "ALL" || cProgramCatFilter !== "ALL");
          const isFiltered = totalFiltered !== programs.length;
          const orderedDiffs = ["Easy", "Medium", "Intermediate", "Hard"];
          const sortedDiffVals = [...diffVals].sort((a, b) => {
            const ia = orderedDiffs.indexOf(a);
            const ib = orderedDiffs.indexOf(b);
            return (ia === -1 ? 99 : ia) - (ib === -1 ? 99 : ib);
          });

          bodyHtml += `
            <section class="c-lessons-hero-bar c-prog-hero-bar" data-testid="c_programs_header">
              <div class="c-lessons-brand c-prog-hero-brand">
                <div class="c-lessons-hex-badge" aria-hidden="true"><span>C</span></div>
                <div class="c-lessons-brand-copy">
                  <h2 class="c-lessons-heading">C Programming – ${programs.length} Programs</h2>
                  <div class="c-lessons-sub">${isFiltered ? `Showing ${totalFiltered} of ${programs.length} programs • ` : ""}Practical coding programs with source code, output &amp; live compiler</div>
                </div>
                <button class="c-kannada-pill c-prog-hero-kannada ${kannadaOn ? "active" : ""}" onclick="PBrainCourseHub.toggleCKannada()" type="button">ಕನ್ನಡ ${kannadaOn ? "ON ✓" : "OFF"}</button>
              </div>

              <div class="c-lessons-controls">
                <div class="c-lessons-search-wrap">
                  <svg class="c-lessons-search-ico" viewBox="0 0 20 20" fill="none" aria-hidden="true">
                    <circle cx="9" cy="9" r="6" stroke="currentColor" stroke-width="2"/>
                    <path d="M13.5 13.5L17 17" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                  </svg>
                  <input class="c-lessons-search-input" id="chProgramSearchInput" name="pbrain_c_program_search" type="search" autocomplete="off" autocorrect="off" autocapitalize="none" spellcheck="false" value="${escapeHtml(programSearch)}" placeholder="Search programs..." oninput="PBrainCourseHub.setProgramSearch(this.value)" />
                </div>
                ${sortedDiffVals.length ? `
                  <div class="c-lessons-level-pills" role="group" aria-label="Filter programs by difficulty">
                    <button class="c-lvl-pill ${cProgramDiffFilter === "ALL" ? "active" : ""}" onclick="PBrainCourseHub.setCProgramDiff('ALL')" type="button">All</button>
                    ${sortedDiffVals.map(dv => `<button class="c-lvl-pill ${cProgramDiffFilter === dv ? "active" : ""}" onclick="PBrainCourseHub.setCProgramDiff('${escapeHtml(dv.replace(/\\/g, "\\\\").replace(/'/g, "\\'"))}')" type="button">${escapeHtml(dv)}</button>`).join("")}
                  </div>` : ""}
              </div>

              <div class="c-lessons-meta-row">
                <div class="h-scroll-chips c-lessons-mod-chips">
                  <button class="chip ${cProgramCatFilter === "ALL" ? "active" : ""}" onclick="PBrainCourseHub.setCProgramCat('ALL')" type="button">All Topics (${programs.length})</button>
                  ${hasBasicNoCat ? `<button class="chip ${cProgramCatFilter === "__FOUNDATIONAL__" ? "active" : ""}" onclick="PBrainCourseHub.setCProgramCat('__FOUNDATIONAL__')" type="button">Core Examples (${programs.filter(p => !p.category).length})</button>` : ""}
                  ${catVals.map(cv => `<button class="chip ${cProgramCatFilter === cv ? "active" : ""}" onclick="PBrainCourseHub.setCProgramCat('${escapeHtml(cv.replace(/\\/g, "\\\\").replace(/'/g, "\\'"))}')" type="button">${escapeHtml(cv.replace(/_/g, " "))} (${programs.filter(p => p.category === cv).length})</button>`).join("")}
                </div>
                ${hasActiveFilter ? `
                  <div class="c-lessons-meta-actions">
                    <button class="btn btn-outline c-lessons-reset-btn" onclick="PBrainCourseHub.resetCProgramFilters()" type="button">Reset Filters</button>
                  </div>` : ""}
              </div>
            </section>

            ${filtered.length ? `
              <div class="c-lesson-cards-grid" data-testid="c_programs_grid">
                ${filtered.map((p, i) => {
                  const origIdx = programs.indexOf(p);
                  const resolvedIdx = origIdx >= 0 ? origIdx : i;
                  const numDisplay = resolvedIdx + 1;
                  const title = p.title || p.name || `Program ${numDisplay}`;
                  const shortDesc = p.problemDescription || p.description || p.aim || p.summary || (kannadaOn && p.kannadaMeaning ? p.kannadaMeaning : "") || p.explanation || "";
                  const diffLabel = p.difficulty ? String(p.difficulty).trim() : "Foundational";
                  const diffCls = getCProgramDifficultyClass(p.difficulty);
                  const safeId = escapeHtml(String(p.id || "").replace(/\\/g, "\\\\").replace(/'/g, "\\'"));
                  const art = (typeof PBrainCLessonArt !== "undefined" && PBrainCLessonArt.getProgramCardAssets)
                    ? PBrainCLessonArt.getProgramCardAssets(p, resolvedIdx)
                    : { gradient: "linear-gradient(135deg, #e0f2fe 0%, #bae6fd 50%, #3b82f6 100%)", badgeBg: "linear-gradient(90deg,#2563eb,#1d4ed8)", svg: "" };
                  return `
                    <button class="c-lesson-art-card c-prog-art-card" style="background:${art.gradient};" data-testid="c_program_card_${escapeHtml(String(p.id || numDisplay))}" data-program-id="${escapeHtml(String(p.id || ""))}" onclick="PBrainCourseHub.openCProgramById('${safeId}')" type="button">
                      <span class="c-lesson-art-content c-prog-art-content">
                        <span class="c-lesson-art-badges">
                          <span class="c-lesson-pill" style="background:${art.badgeBg};">C PROGRAM • #${numDisplay}</span>
                          <span class="c-prog-art-diff ${diffCls}">${escapeHtml(diffLabel)}</span>
                          ${p.kannadaTitle ? `<span class="c-prog-art-kn-pill">ಕನ್ನಡ</span>` : ""}
                        </span>
                        <span class="c-lesson-art-title">${escapeHtml(title)}</span>
                        ${kannadaOn && p.kannadaTitle ? `<span class="c-prog-art-kannada">${escapeHtml(p.kannadaTitle)}</span>` : ""}
                        ${shortDesc ? `<span class="c-prog-art-desc">${escapeHtml(shortDesc)}</span>` : ""}
                        <span class="c-prog-art-action">
                          <span class="c-prog-art-action-label">View Program</span>
                          <span class="c-lesson-art-arrow" aria-hidden="true">→</span>
                        </span>
                      </span>
                      <span class="c-lesson-art-visual" aria-hidden="true">${art.svg}</span>
                    </button>`;
                }).join("")}
              </div>
              <div class="c-lessons-footer-bar">
                <span class="c-lessons-range-pill">${filtered.length ? `1–${filtered.length} of ${programs.length}` : `0 of ${programs.length}`}</span>
              </div>
            ` : `
              <div class="card">
                <div class="section-title">No Matching C Programs</div>
                <p class="section-sub">Try clearing your search or topic/difficulty filters to view all ${programs.length} programs.</p>
                <button class="btn btn-outline" style="align-self:flex-start;" onclick="PBrainCourseHub.resetCProgramFilters()" type="button">Reset Filters</button>
              </div>`}`;
        }
      } else if (isCpp) {
        const diffVals = [...new Set(programs.map(p => String(p.difficulty || "").trim()).filter(Boolean))];
        const catVals = [...new Set(programs.map(p => String(p.category || "").trim()).filter(Boolean))];
        const filtered = filterCProgramsList(programs);
        currentFilteredPrograms = filtered;

        if (cProgramViewOpen && cProgramSelectedId) {
          bodyHtml += renderCProgramDetail(programs, filtered);
        } else {
          cProgramViewOpen = false;
          const totalFiltered = filtered.length;
          const hasActiveFilter = !!(q || cProgramDiffFilter !== "ALL" || cProgramCatFilter !== "ALL");
          const isFiltered = totalFiltered !== programs.length;
          const orderedDiffs = ["Beginner", "Easy", "Intermediate", "Medium", "Advanced", "Hard"];
          const sortedDiffVals = [...diffVals].sort((a, b) => {
            const ia = orderedDiffs.indexOf(a);
            const ib = orderedDiffs.indexOf(b);
            return (ia === -1 ? 99 : ia) - (ib === -1 ? 99 : ib);
          });

          bodyHtml += `
            <section class="c-lessons-hero-bar c-prog-hero-bar" data-testid="cpp_programs_header">
              <div class="c-lessons-brand c-prog-hero-brand">
                <div class="c-lessons-hex-badge is-cpp" aria-hidden="true"><span>C++</span></div>
                <div class="c-lessons-brand-copy">
                  <h2 class="c-lessons-heading">C++ Programming – ${programs.length} Programs</h2>
                  <div class="c-lessons-sub">${isFiltered ? `Showing ${totalFiltered} of ${programs.length} programs • ` : ""}Practical C++ coding programs with source code, output &amp; live compiler</div>
                </div>
              </div>

              <div class="c-lessons-controls">
                <div class="c-lessons-search-wrap">
                  <svg class="c-lessons-search-ico" viewBox="0 0 20 20" fill="none" aria-hidden="true">
                    <circle cx="9" cy="9" r="6" stroke="currentColor" stroke-width="2"/>
                    <path d="M13.5 13.5L17 17" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                  </svg>
                  <input class="c-lessons-search-input" id="chProgramSearchInput" name="pbrain_cpp_program_search" type="search" autocomplete="off" autocorrect="off" autocapitalize="none" spellcheck="false" value="${escapeHtml(programSearch)}" placeholder="Search C++ programs..." oninput="PBrainCourseHub.setProgramSearch(this.value)" />
                </div>
                ${sortedDiffVals.length ? `
                  <div class="c-lessons-level-pills" role="group" aria-label="Filter C++ programs by difficulty">
                    <button class="c-lvl-pill ${cProgramDiffFilter === "ALL" ? "active" : ""}" onclick="PBrainCourseHub.setCProgramDiff('ALL')" type="button">All</button>
                    ${sortedDiffVals.map(dv => `<button class="c-lvl-pill ${cProgramDiffFilter === dv ? "active" : ""}" onclick="PBrainCourseHub.setCProgramDiff('${escapeHtml(dv.replace(/\\/g, "\\\\").replace(/'/g, "\\'"))}')" type="button">${escapeHtml(dv)}</button>`).join("")}
                  </div>` : ""}
              </div>

              <div class="c-lessons-meta-row">
                <div class="h-scroll-chips c-lessons-mod-chips">
                  <button class="chip ${cProgramCatFilter === "ALL" ? "active" : ""}" onclick="PBrainCourseHub.setCProgramCat('ALL')" type="button">All Topics (${programs.length})</button>
                  ${catVals.map(cv => `<button class="chip ${cProgramCatFilter === cv ? "active" : ""}" onclick="PBrainCourseHub.setCProgramCat('${escapeHtml(cv.replace(/\\/g, "\\\\").replace(/'/g, "\\'"))}')" type="button">${escapeHtml(cv.replace(/_/g, " "))} (${programs.filter(p => p.category === cv).length})</button>`).join("")}
                </div>
                ${hasActiveFilter ? `
                  <div class="c-lessons-meta-actions">
                    <button class="btn btn-outline c-lessons-reset-btn" onclick="PBrainCourseHub.resetCProgramFilters()" type="button">Reset Filters</button>
                  </div>` : ""}
              </div>
            </section>

            ${filtered.length ? `
              <div class="c-lesson-cards-grid" data-testid="cpp_programs_grid">
                ${filtered.map((p, i) => {
                  const origIdx = programs.indexOf(p);
                  const resolvedIdx = origIdx >= 0 ? origIdx : i;
                  const numDisplay = resolvedIdx + 1;
                  const title = p.title || p.name || `Program ${numDisplay}`;
                  const shortDesc = p.problemDescription || p.description || p.aim || p.summary || p.explanation || "";
                  const diffLabel = p.difficulty ? String(p.difficulty).trim() : "Foundational";
                  const diffCls = getCProgramDifficultyClass(p.difficulty);
                  const safeId = escapeHtml(String(p.id || "").replace(/\\/g, "\\\\").replace(/'/g, "\\'"));
                  const art = (typeof PBrainCLessonArt !== "undefined" && PBrainCLessonArt.getCppProgramCardAssets)
                    ? PBrainCLessonArt.getCppProgramCardAssets(p, resolvedIdx)
                    : { gradient: "linear-gradient(135deg, #f5f3ff 0%, #ddd6fe 50%, #7c3aed 100%)", badgeBg: "linear-gradient(90deg,#7c3aed,#6d28d9)", svg: "" };
                  return `
                    <button class="c-lesson-art-card c-prog-art-card" style="background:${art.gradient};" data-testid="cpp_program_card_${escapeHtml(String(p.id || numDisplay))}" data-program-id="${escapeHtml(String(p.id || ""))}" onclick="PBrainCourseHub.openCProgramById('${safeId}')" type="button">
                      <span class="c-lesson-art-content c-prog-art-content">
                        <span class="c-lesson-art-badges">
                          <span class="c-lesson-pill" style="background:${art.badgeBg};">C++ PROGRAM • #${numDisplay}</span>
                          <span class="c-prog-art-diff ${diffCls}">${escapeHtml(diffLabel)}</span>
                        </span>
                        <span class="c-lesson-art-title">${escapeHtml(title)}</span>
                        ${shortDesc ? `<span class="c-prog-art-desc">${escapeHtml(shortDesc)}</span>` : ""}
                        <span class="c-prog-art-action">
                          <span class="c-prog-art-action-label">View Program</span>
                          <span class="c-lesson-art-arrow" aria-hidden="true">→</span>
                        </span>
                      </span>
                      <span class="c-lesson-art-visual" aria-hidden="true">${art.svg}</span>
                    </button>`;
                }).join("")}
              </div>
              <div class="c-lessons-footer-bar">
                <span class="c-lessons-range-pill">${filtered.length ? `1–${filtered.length} of ${programs.length}` : `0 of ${programs.length}`}</span>
              </div>
            ` : `
              <div class="card">
                <div class="section-title">No Matching C++ Programs</div>
                <p class="section-sub">Try clearing your search or topic/difficulty filters to view all ${programs.length} programs.</p>
                <button class="btn btn-outline" style="align-self:flex-start;" onclick="PBrainCourseHub.resetCProgramFilters()" type="button">Reset Filters</button>
              </div>`}`;
        }
      } else if (isJava) {
        const diffVals = [...new Set(programs.map(p => String(p.difficulty || "").trim()).filter(Boolean))];
        const catVals = [...new Set(programs.map(p => String(p.category || "").trim()).filter(Boolean))];
        const filtered = filterCProgramsList(programs);
        currentFilteredPrograms = filtered;

        if (cProgramViewOpen && cProgramSelectedId) {
          bodyHtml += renderCProgramDetail(programs, filtered);
        } else {
          cProgramViewOpen = false;
          const totalFiltered = filtered.length;
          const hasActiveFilter = !!(q || cProgramDiffFilter !== "ALL" || cProgramCatFilter !== "ALL");
          const isFiltered = totalFiltered !== programs.length;
          const orderedDiffs = ["Beginner", "Easy", "Intermediate", "Medium", "Advanced", "Hard"];
          const sortedDiffVals = [...diffVals].sort((a, b) => {
            const ia = orderedDiffs.indexOf(a);
            const ib = orderedDiffs.indexOf(b);
            return (ia === -1 ? 99 : ia) - (ib === -1 ? 99 : ib);
          });

          bodyHtml += `
            <section class="c-lessons-hero-bar c-prog-hero-bar" data-testid="java_programs_header">
              <div class="c-lessons-brand c-prog-hero-brand">
                <div class="c-lessons-hex-badge is-java" aria-hidden="true"><span>Java</span></div>
                <div class="c-lessons-brand-copy">
                  <h2 class="c-lessons-heading">Java Programming – ${programs.length} Programs</h2>
                  <div class="c-lessons-sub">${isFiltered ? `Showing ${totalFiltered} of ${programs.length} programs • ` : ""}Practical Java coding programs with source code, output &amp; live compiler</div>
                </div>
              </div>

              <div class="c-lessons-controls">
                <div class="c-lessons-search-wrap">
                  <svg class="c-lessons-search-ico" viewBox="0 0 20 20" fill="none" aria-hidden="true">
                    <circle cx="9" cy="9" r="6" stroke="currentColor" stroke-width="2"/>
                    <path d="M13.5 13.5L17 17" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                  </svg>
                  <input class="c-lessons-search-input" id="chProgramSearchInput" name="pbrain_java_program_search" type="search" autocomplete="off" autocorrect="off" autocapitalize="none" spellcheck="false" value="${escapeHtml(programSearch)}" placeholder="Search Java programs..." oninput="PBrainCourseHub.setProgramSearch(this.value)" />
                </div>
                ${sortedDiffVals.length ? `
                  <div class="c-lessons-level-pills" role="group" aria-label="Filter Java programs by difficulty">
                    <button class="c-lvl-pill ${cProgramDiffFilter === "ALL" ? "active" : ""}" onclick="PBrainCourseHub.setCProgramDiff('ALL')" type="button">All</button>
                    ${sortedDiffVals.map(dv => `<button class="c-lvl-pill ${cProgramDiffFilter === dv ? "active" : ""}" onclick="PBrainCourseHub.setCProgramDiff('${escapeHtml(dv.replace(/\\/g, "\\\\").replace(/'/g, "\\'"))}')" type="button">${escapeHtml(dv)}</button>`).join("")}
                  </div>` : ""}
              </div>

              <div class="c-lessons-meta-row">
                <div class="h-scroll-chips c-lessons-mod-chips">
                  <button class="chip ${cProgramCatFilter === "ALL" ? "active" : ""}" onclick="PBrainCourseHub.setCProgramCat('ALL')" type="button">All Topics (${programs.length})</button>
                  ${catVals.map(cv => `<button class="chip ${cProgramCatFilter === cv ? "active" : ""}" onclick="PBrainCourseHub.setCProgramCat('${escapeHtml(cv.replace(/\\/g, "\\\\").replace(/'/g, "\\'"))}')" type="button">${escapeHtml(cv.replace(/_/g, " "))} (${programs.filter(p => p.category === cv).length})</button>`).join("")}
                </div>
                ${hasActiveFilter ? `
                  <div class="c-lessons-meta-actions">
                    <button class="btn btn-outline c-lessons-reset-btn" onclick="PBrainCourseHub.resetCProgramFilters()" type="button">Reset Filters</button>
                  </div>` : ""}
              </div>
            </section>

            ${filtered.length ? `
              <div class="c-lesson-cards-grid" data-testid="java_programs_grid">
                ${filtered.map((p, i) => {
                  const origIdx = programs.indexOf(p);
                  const resolvedIdx = origIdx >= 0 ? origIdx : i;
                  const numDisplay = resolvedIdx + 1;
                  const title = p.title || p.name || `Program ${numDisplay}`;
                  const shortDesc = p.problemDescription || p.description || p.aim || p.summary || p.explanation || "";
                  const diffLabel = p.difficulty ? String(p.difficulty).trim() : "Foundational";
                  const diffCls = getCProgramDifficultyClass(p.difficulty);
                  const safeId = escapeHtml(String(p.id || "").replace(/\\/g, "\\\\").replace(/'/g, "\\'"));
                  const art = (typeof PBrainCLessonArt !== "undefined" && PBrainCLessonArt.getJavaProgramCardAssets)
                    ? PBrainCLessonArt.getJavaProgramCardAssets(p, resolvedIdx)
                    : { gradient: "linear-gradient(135deg, #fffbeb 0%, #fde68a 50%, #d97706 100%)", badgeBg: "linear-gradient(90deg,#d97706,#b45309)", svg: "" };
                  return `
                    <button class="c-lesson-art-card c-prog-art-card" style="background:${art.gradient};" data-testid="java_program_card_${escapeHtml(String(p.id || numDisplay))}" data-program-id="${escapeHtml(String(p.id || ""))}" onclick="PBrainCourseHub.openCProgramById('${safeId}')" type="button">
                      <span class="c-lesson-art-content c-prog-art-content">
                        <span class="c-lesson-art-badges">
                          <span class="c-lesson-pill" style="background:${art.badgeBg};">JAVA PROGRAM • #${numDisplay}</span>
                          <span class="c-prog-art-diff ${diffCls}">${escapeHtml(diffLabel)}</span>
                        </span>
                        <span class="c-lesson-art-title">${escapeHtml(title)}</span>
                        ${shortDesc ? `<span class="c-prog-art-desc">${escapeHtml(shortDesc)}</span>` : ""}
                        <span class="c-prog-art-action">
                          <span class="c-prog-art-action-label">View Program</span>
                          <span class="c-lesson-art-arrow" aria-hidden="true">→</span>
                        </span>
                      </span>
                      <span class="c-lesson-art-visual" aria-hidden="true">${art.svg}</span>
                    </button>`;
                }).join("")}
              </div>
              <div class="c-lessons-footer-bar">
                <span class="c-lessons-range-pill">${filtered.length ? `1–${filtered.length} of ${programs.length}` : `0 of ${programs.length}`}</span>
              </div>
            ` : `
              <div class="card">
                <div class="section-title">No Matching Java Programs</div>
                <p class="section-sub">Try clearing your search or topic/difficulty filters to view all ${programs.length} programs.</p>
                <button class="btn btn-outline" style="align-self:flex-start;" onclick="PBrainCourseHub.resetCProgramFilters()" type="button">Reset Filters</button>
              </div>`}`;
        }
      } else {
        const tid = trackMeta ? trackMeta.id : "course";
        const courseShort = (trackMeta && trackMeta.short) || "Course";
        const slug = String(tid).replace(/[^a-z0-9]/gi, "_");
        const diffVals = [...new Set(programs.map(p => String(p.difficulty || p.level || "").trim()).filter(Boolean))];
        const catVals = [...new Set(programs.map(p => String(p.category || "").trim()).filter(Boolean))];
        const filtered = filterCProgramsList(programs);
        currentFilteredPrograms = filtered;

        if (cProgramViewOpen && cProgramSelectedId) {
          bodyHtml += renderCProgramDetail(programs, filtered);
        } else {
          cProgramViewOpen = false;
          const totalFiltered = filtered.length;
          const hasActiveFilter = !!(q || cProgramDiffFilter !== "ALL" || cProgramCatFilter !== "ALL");
          const isFiltered = totalFiltered !== programs.length;
          const orderedDiffs = ["Beginner", "Easy", "Intermediate", "Medium", "Advanced", "Hard", "Expert"];
          const sortedDiffVals = [...diffVals].sort((a, b) => {
            const ia = orderedDiffs.findIndex(x => x.toLowerCase() === a.toLowerCase());
            const ib = orderedDiffs.findIndex(x => x.toLowerCase() === b.toLowerCase());
            return (ia === -1 ? 99 : ia) - (ib === -1 ? 99 : ib);
          });
          const courseAccent = (activeCourseTheme && activeCourseTheme.accent) || (typeof PBrainCLessonArt !== "undefined" && PBrainCLessonArt.COURSE_ACCENTS && PBrainCLessonArt.COURSE_ACCENTS[tid]) || (trackMeta && trackMeta.color) || "#2563EB";
          const levelChips = sortedDiffVals.length ? [
            { label: "All", active: cProgramDiffFilter === "ALL", onClick: "PBrainCourseHub.setCProgramDiff('ALL')" },
            ...sortedDiffVals.map(dv => ({
              label: dv,
              active: cProgramDiffFilter === dv,
              onClick: `PBrainCourseHub.setCProgramDiff('${escapeHtml(dv.replace(/\\/g, "\\\\").replace(/'/g, "\\'"))}')`
            }))
          ] : [];
          const moduleChipsHtml = catVals.length > 1 ? `
            <div class="h-scroll-chips c-lessons-mod-chips">
              <button class="chip ${cProgramCatFilter === "ALL" ? "active" : ""}" onclick="PBrainCourseHub.setCProgramCat('ALL')" type="button">All Topics (${programs.length})</button>
              ${catVals.map(cv => `<button class="chip ${cProgramCatFilter === cv ? "active" : ""}" onclick="PBrainCourseHub.setCProgramCat('${escapeHtml(cv.replace(/\\/g, "\\\\").replace(/'/g, "\\'"))}')" type="button">${escapeHtml(cv.replace(/_/g, " "))} (${programs.filter(p => p.category === cv).length})</button>`).join("")}
            </div>` : "";

          bodyHtml += (typeof PBrainCLessonArt !== "undefined" && PBrainCLessonArt.renderSectionHeroHtml)
            ? PBrainCLessonArt.renderSectionHeroHtml({
                isPrograms: true,
                testId: `${slug}_programs_header`,
                badgeText: courseShort,
                heading: `${trackMeta.title} – ${programs.length} Programs`,
                subtitle: `${isFiltered ? `Showing ${totalFiltered} of ${programs.length} programs • ` : ""}Practical ${trackMeta.title} programs with source code, output & live compiler`,
                searchId: "chProgramSearchInput",
                searchName: `pbrain_${slug}_program_search`,
                searchValue: programSearch,
                searchPlaceholder: `Search ${trackMeta.title} programs...`,
                onSearch: "PBrainCourseHub.setProgramSearch(this.value)",
                levelChips,
                levelAriaLabel: `Filter ${trackMeta.title} programs by difficulty`,
                moduleChipsHtml,
                hasFilter: hasActiveFilter,
                onReset: "PBrainCourseHub.resetCProgramFilters()"
              })
            : "";

          bodyHtml += filtered.length ? `
            <div class="c-lesson-cards-grid" data-testid="${slug}_programs_grid">
              ${filtered.map((p, i) => {
                const origIdx = programs.indexOf(p);
                const resolvedIdx = origIdx >= 0 ? origIdx : i;
                const numDisplay = resolvedIdx + 1;
                const title = p.title || p.name || `Program ${numDisplay}`;
                const shortDesc = p.problemDescription || p.description || p.aim || p.summary || p.explanation || "";
                const diffLabel = p.difficulty ? String(p.difficulty).trim() : (p.level ? normalizeLevel(p.level) : "Core");
                const diffCls = getCProgramDifficultyClass(p.difficulty || p.level);
                const safeId = escapeHtml(String(p.id || "").replace(/\\/g, "\\\\").replace(/'/g, "\\'"));
                const isCssProg = tid === "lang_html_css" && (String(p.techFocus || "").toUpperCase() === "CSS" || String(p.category || "").toUpperCase().startsWith("CSS"));
                const itemKey = isCssProg ? "lang_css" : (tid === "lang_html_css" ? "lang_html" : tid);
                const itemAccent = isCssProg ? "#0284C7" : (tid === "lang_html_css" ? "#E11D48" : courseAccent);
                const pillPrefix = tid === "lang_html_css" ? (isCssProg ? "CSS PROGRAM" : "HTML PROGRAM") : `${courseShort.toUpperCase()} PROGRAM`;
                return PBrainCLessonArt.renderProgramCardHtml({
                  courseKey: itemKey,
                  item: p,
                  idx: resolvedIdx,
                  accent: itemAccent,
                  badgeText: `${pillPrefix} • #${numDisplay}`,
                  diffLabel,
                  diffClass: diffCls,
                  title,
                  shortDesc,
                  actionLabel: "View Program",
                  dataTestId: `${slug}_program_card_${String(p.id || numDisplay)}`,
                  dataId: String(p.id || ""),
                  onClick: `PBrainCourseHub.openCProgramById('${safeId}')`
                });
              }).join("")}
            </div>
            <div class="c-lessons-footer-bar">
              <span class="c-lessons-range-pill">${filtered.length ? `1–${filtered.length} of ${programs.length}` : `0 of ${programs.length}`}</span>
            </div>` : `
            <div class="card">
              <div class="section-title">No Matching ${escapeHtml(trackMeta.title)} Programs</div>
              <p class="section-sub">Try clearing your search or topic/difficulty filters to view all ${programs.length} programs.</p>
              <button class="btn btn-outline" style="align-self:flex-start;" onclick="PBrainCourseHub.resetCProgramFilters()" type="button">Reset Filters</button>
            </div>`;
        }
      }
    } else if (activeSubTab === "projects") {
      const hasFeatured = projects.some(pr => pr.featuredGuide);
      const filteredProjs = projects.filter(pr => {
        if (projectFilter === "FEATURED") return !!pr.featuredGuide;
        if (projectFilter === "ALL") return true;
        return normalizeLevel(pr.difficulty || pr.level) === projectFilter;
      });
      const doneSet = new Set(appState.completedLessonIds || []);
      const doneProjCount = projects.filter(pr => doneSet.has(`project::${trackMeta.id}::${pr.id}`)).length;
      const projPct = projects.length ? Math.round((doneProjCount / projects.length) * 100) : 0;
      bodyHtml += `<div style="display:flex;flex-direction:column;gap:12px;">
        <div class="card linux-project-done-bar">
          <div class="section-head" style="flex-wrap:wrap;gap:8px;">
            <div>
              <div class="section-title">Practical Projects (${projects.length})</div>
              <div class="section-sub">Complete hands-on builds with source code, step-by-step explanation, expected output &amp; completion tracking</div>
            </div>
            <span class="diff-badge ${doneProjCount === projects.length && projects.length ? "done" : ""}">${doneProjCount} / ${projects.length} Completed (${projPct}%)</span>
          </div>
          <div class="progress-track"><div class="progress-fill" style="width:${projPct}%;background:var(--course-bar-grad, #059669);"></div></div>
          <div class="chip-row">
            <button class="chip ${projectFilter === "ALL" ? "active" : ""}" onclick="PBrainCourseHub.setProjectFilter('ALL')" type="button">All (${projects.length})</button>
            ${hasFeatured ? `<button class="chip ${projectFilter === "FEATURED" ? "active" : ""}" onclick="PBrainCourseHub.setProjectFilter('FEATURED')" type="button">⭐ Featured Guided Tools (${projects.filter(x => x.featuredGuide).length})</button>` : ""}
            ${["BEGINNER", "INTERMEDIATE", "ADVANCED"].map(lv => `<button class="chip ${projectFilter === lv ? "active" : ""}" onclick="PBrainCourseHub.setProjectFilter('${lv}')" type="button">${lv}</button>`).join("")}
          </div>
        </div>
        <div class="grid-2">${filteredProjs.map((pr, i) => {
          const origIdx = projects.indexOf(pr);
          const isWeb = !!(pr.htmlCode || pr.cssCode);
          const fullHtml = isWeb ? (pr.cssCode ? `<style>${pr.cssCode}</style>\n${pr.htmlCode || ""}` : (pr.htmlCode || "")) : "";
          const code = isWeb ? fullHtml : (pr.code || pr.sourceCode || pr.starterCode || "");
          const desc = pr.projectDescription || pr.description || pr.overview || pr.projectIntroduction || pr.problemStatement || pr.summary || pr.goal || "";
          const obj = pr.objective || pr.projectObjective || pr.businessImpact || "";
          const expOut = pr.expectedOutput || pr.expectedResult || pr.projectResult || pr.expectedPreview || "";
          const pDone = doneSet.has(`project::${trackMeta.id}::${pr.id}`);
          return `<div class="card ${pDone ? "is-done" : ""}" data-testid="project_card_${escapeHtml(String(pr.id || origIdx))}">
            <div class="section-head" style="flex-wrap:wrap;gap:6px;">
              <div style="font-weight:800;">#${pr.number || origIdx + 1} ${escapeHtml(pr.title || pr.name)}${pr.featuredGuide ? ` <span class="diff-badge done">Guided Tool</span>` : ""}</div>
              <span class="diff-badge">${escapeHtml(normalizeLevel(pr.difficulty || pr.level))}</span>
            </div>
            ${desc ? `<p style="font-size:0.78rem;color:var(--text-secondary);white-space:pre-wrap;">${escapeHtml(desc)}</p>` : ""}
            ${obj ? `<div class="explain-box" style="font-size:0.76rem;"><span>🎯</span><div><strong>Objective:</strong> ${escapeHtml(obj)}</div></div>` : ""}
            ${renderBullets("Requirements & Tools", pr.requirements || pr.pipelineSteps || pr.requiredLibraries || pr.toolsUsed || pr.requiredTools)}
            ${isWeb ? `<iframe class="html-preview-frame" style="height:160px;" sandbox="allow-scripts" srcdoc="${escapeHtml(fullHtml)}"></iframe>` : ""}
            ${pr.htmlCode ? `<pre class="code-pre">${escapeHtml(pr.htmlCode)}</pre>` : ""}
            ${pr.cssCode ? `<pre class="code-pre">/* CSS */\n${escapeHtml(pr.cssCode)}</pre>` : ""}
            ${!isWeb && code ? `<pre class="code-pre">${escapeHtml(code)}</pre>` : ""}
            <div style="display:flex;gap:8px;flex-wrap:wrap;">
              ${code ? `<button class="btn btn-primary" style="min-height:42px;" onclick="PBrainCourseHub.runProject(${origIdx})" type="button">▶ ${isWeb ? "Open & Preview Project" : "Run Project in Compiler"}</button>` : ""}
              <button class="btn ${pDone ? "btn-emerald" : "btn-outline"}" style="min-height:42px;" data-testid="project_complete_btn_${escapeHtml(String(pr.id || origIdx))}" onclick="PBrainCourseHub.toggleProjectComplete('${escapeHtml(String(pr.id))}')" type="button">${pDone ? "✓ Completed" : "✓ Mark Completed"}</button>
            </div>
            ${renderBullets("Step-by-Step Explanation", pr.stepByStepExplanation || pr.codeExplanation)}
            ${expOut ? `<div class="result-box"><pre style="white-space:pre-wrap;font-size:0.74rem;">${escapeHtml(expOut)}</pre></div>` : ""}
          </div>`;
        }).join("")}</div></div>`;
    } else if (activeSubTab === "quizzes") {
      bodyHtml += `<div style="display:flex;flex-direction:column;gap:10px;">${quizzes.map((q, qi) => {
        const picked = quizFeedback[q.id];
        return `<div class="sample-box"><div style="font-weight:700;font-size:0.84rem;">${qi + 1}. ${escapeHtml(q.question)}</div>
          ${q.codeSnippet ? `<pre class="code-pre" style="margin:6px 0;">${escapeHtml(q.codeSnippet)}</pre>` : ""}
          <div class="chip-row" style="margin-top:6px;">${q.options.map((o, oi) => `<button class="btn ${picked === oi && oi === q.correctIndex ? "btn-emerald" : "btn-outline"}" onclick="PBrainCourseHub.answerQuiz('${escapeHtml(q.id)}',${oi},${q.correctIndex})" type="button">${escapeHtml(o)}</button>`).join("")}</div>
          ${picked !== undefined ? `<div class="section-sub" style="margin-top:4px;font-weight:700;color:${picked === q.correctIndex ? "var(--accent-emerald-text)" : "var(--accent-rose-text)"};">${picked === q.correctIndex ? "✓ Correct! " : "Incorrect — "}${escapeHtml(q.explanation)}</div>` : ""}
        </div>`;
      }).join("")}</div>`;
    } else if (activeSubTab === "interviews") {
      const mappedCats = COURSE_INTERVIEW_MAP[trackMeta.id] || [];
      const ivMetaList = (typeof PBrainInterview !== "undefined" && PBrainInterview.getCategoryMetaList)
        ? PBrainInterview.getCategoryMetaList()
        : [];
      const mappedCardsHtml = mappedCats.length ? `
        <div class="card iv-course-mcq-banner" style="--iv-accent:${escapeHtml((activeCourseTheme && activeCourseTheme.accent) || trackMeta.color || "#2563EB")};">
          <div class="section-head" style="flex-wrap:wrap;gap:8px;margin-bottom:8px;">
            <div>
              <div class="iv-course-kicker">CAMPUS INTERVIEW ZONE • UPDATED MCQ SETS</div>
              <div class="section-title">${escapeHtml(trackMeta.title)} Interactive Interview MCQs</div>
              <div class="section-sub">Verified interview MCQs with 4 options (A–D), instant evaluation, topic &amp; difficulty filters, explanations, and saved mastery.</div>
            </div>
          </div>
          <div class="iv-course-mcq-grid">
            ${mappedCats.map(catId => {
              const cm = ivMetaList.find(x => x.id === catId) || { id: catId, title: catId, icon: "🎯", accent: (activeCourseTheme && activeCourseTheme.accent) || trackMeta.color || "#2563EB" };
              const sum = (typeof PBrainInterview !== "undefined" && PBrainInterview.getCategorySummary)
                ? PBrainInterview.getCategorySummary(catId)
                : { total: 0, solved: 0, pct: 0, accuracy: 0 };
              return `
                <div class="iv-course-mcq-card" style="--iv-accent:${escapeHtml((activeCourseTheme && activeCourseTheme.accent) || cm.accent || "#2563EB")};">
                  <div class="iv-cat-head">
                    <div class="iv-cat-icon-wrap">${escapeHtml(cm.icon || "🎯")}</div>
                    <div class="iv-cat-badges">
                      <span class="iv-badge-count">${sum.total} MCQs</span>
                      ${sum.solved > 0 ? `<span class="iv-badge-acc">${sum.accuracy}% acc</span>` : ""}
                    </div>
                  </div>
                  <div class="iv-cat-title">${escapeHtml(cm.title)}</div>
                  <div class="iv-cat-progress-wrap">
                    <div class="iv-cat-progress-label">
                      <span>Solved: ${sum.solved} / ${sum.total}</span>
                      <span>${sum.pct}%</span>
                    </div>
                    <div class="iv-progress-track"><div class="iv-progress-fill" style="width:${sum.pct}%;"></div></div>
                  </div>
                  <div class="iv-cat-actions">
                    <button class="btn btn-primary iv-touch-btn" data-testid="ch_open_iv_${escapeHtml(catId)}" onclick="openCampusInterviewCategory('${escapeHtml(catId)}', 'all')" type="button">Practice ${sum.total} MCQs →</button>
                    <button class="btn btn-outline iv-touch-btn" onclick="openCampusInterviewCategory('${escapeHtml(catId)}', '${sum.solved > 0 && sum.solved < sum.total ? "resume" : "random"}')" type="button">${sum.solved > 0 && sum.solved < sum.total ? "▶ Resume" : "🎲 Quick 15"}</button>
                  </div>
                </div>`;
            }).join("")}
          </div>
        </div>` : "";

      const ivQ = interviewSearch.trim().toLowerCase();
      const filteredIv = interviews.filter(iv => {
        if (!ivQ) return true;
        return `${iv.question || ""} ${iv.answer || ""} ${iv.category || ""} ${iv.takeaway || ""}`.toLowerCase().includes(ivQ);
      });

      const vivaListHtml = interviews.length ? `
        <div class="card">
          <div class="section-head" style="flex-wrap:wrap;gap:8px;">
            <div>
              <div class="section-title">${escapeHtml(trackMeta.short)} Reference Viva &amp; Concept Q&amp;As (${filteredIv.length} / ${interviews.length})</div>
              <div class="section-sub">Quick conceptual questions &amp; code takeaways for ${escapeHtml(trackMeta.title)}</div>
            </div>
          </div>
          <input class="search-input" id="chInterviewSearchInput" style="margin-top:8px;" value="${escapeHtml(interviewSearch)}" placeholder="Search ${interviews.length} ${escapeHtml(trackMeta.short)} Q&amp;As..." oninput="PBrainCourseHub.setInterviewSearch(this.value)" />
        </div>
        <div style="display:flex;flex-direction:column;gap:10px;">${filteredIv.map((iv, idx) => `
          <div class="sample-box"><div class="section-head"><div style="font-weight:800;font-size:0.86rem;">${idx + 1}. ${escapeHtml(iv.question)}</div><span class="diff-badge">${escapeHtml(iv.category)}</span></div>
          <p style="font-size:0.8rem;color:var(--text-secondary);margin-top:4px;white-space:pre-wrap;">${escapeHtml(iv.answer)}</p>
          ${iv.code ? `<pre class="code-pre" style="margin-top:6px;">${escapeHtml(iv.code)}</pre>` : ""}
          ${iv.cssSnippet ? `<pre class="code-pre" style="margin-top:6px;">/* CSS */\n${escapeHtml(iv.cssSnippet)}</pre>` : ""}
          ${iv.takeaway ? `<div class="section-sub" style="margin-top:4px;"><strong>Takeaway:</strong> ${escapeHtml(iv.takeaway)}</div>` : ""}</div>`).join("") || `<div class="card"><div class="section-sub">No matching reference Q&amp;As found.</div></div>`}</div>` : "";

      bodyHtml += `<div style="display:flex;flex-direction:column;gap:12px;">${mappedCardsHtml}${vivaListHtml}</div>`;
    }

    modHost.innerHTML = bodyHtml;

    if (activeSubTab === "practice") {
      bindHubPracticeEditorEvents();
      const vHost = document.getElementById("chPracVisualHost");
      if (vHost && typeof PBrainVisuals !== "undefined") {
        if (prac.runResultRaw && !prac.runResultRaw.isHtmlPreview) PBrainVisuals.renderExecutionVisuals(vHost, prac.runResultRaw);
        else PBrainVisuals.clearVisualHost(vHost);
      }
    }
    if (activeSubTab === "sandbox" && dsSandbox.res && !dsSandbox.res.isHtmlPreview && typeof PBrainVisuals !== "undefined") {
      const svh = document.getElementById("dsSandboxVisualHost");
      if (svh) PBrainVisuals.renderExecutionVisuals(svh, dsSandbox.res);
    }
    if (activeSubTab === "compiler" && inlineCompiler.res && !inlineCompiler.res.isHtmlPreview && typeof PBrainVisuals !== "undefined") {
      const cvh = document.getElementById("chInlineCompilerVisualHost");
      if (cvh) PBrainVisuals.renderExecutionVisuals(cvh, inlineCompiler.res);
    }
    if (activeSubTab === "visuals" && typeof PBrainVisuals !== "undefined") {
      rVizExamples.forEach(ex => {
        const rState = rVizRunState[ex.id];
        if (rState && !rState.running && rState.res) {
          const vHost = document.getElementById(`rviz-host-${ex.id}`);
          if (vHost) PBrainVisuals.renderExecutionVisuals(vHost, rState.res);
        }
      });
    }
    if (activeSubTab === "lessons" && topicViewOpen && typeof PBrainVisuals !== "undefined") {
      const cur = currentFilteredLessons[selectedLessonIdx];
      const rState = cur ? lessonRunState[getActiveLessonKey(cur, selectedLessonIdx)] : null;
      const tvh = document.getElementById("chTopicVisualHost");
      if (tvh && rState && !rState.running && rState.res && !rState.res.isHtmlPreview) {
        PBrainVisuals.renderExecutionVisuals(tvh, rState.res);
      }
    }
    if (activeSubTab === "lessons" && !topicViewOpen) {
      clearLessonSearchDomInput();
    }
    if (focusId && (focusId === "chLessonSearchInput" || focusId === "chProgramSearchInput" || focusId === "chRPracticeSearchInput" || focusId === "chInterviewSearchInput" || focusId === "chLinuxCmdSearchInput")) {
      const inp = document.getElementById(focusId);
      if (inp) {
        inp.focus();
        if (focusSelStart !== null && typeof inp.setSelectionRange === "function") {
          inp.setSelectionRange(focusSelStart, focusSelStart);
        }
      }
    }
  }

  return {
    async open(trackId, targetLessonId, initialFilter, explicitTab, openTopicDirectly, options) {
      const t = resolveTrack(trackId);
      if (!t) {
        openLoadToken += 1;
        trackMeta = null;
        courseData = null;
        coursePracticeList = [];
        courseLoadState = "invalid_track";
        courseLoadError = `Unknown course ID: ${String(trackId || "")}`;
        lastOpenArgs = { trackId, targetLessonId, initialFilter, explicitTab, openTopicDirectly, options };
        syncLearnCatalogVisibility(true);
        const host = document.getElementById("lessonReaderCard");
        const modHost = document.getElementById("readerModules");
        if (host) host.style.display = "flex";
        const rTitle = document.getElementById("readerTitle");
        if (rTitle) rTitle.textContent = "Course Not Found";
        if (modHost) modHost.innerHTML = renderNoMatchingTopicsCard([], []);
        return;
      }
      const reqModuleFilter = options && options.moduleFilter ? normalizeModuleFilter(options.moduleFilter) : "";
      const reqLevelFilter = options && options.levelFilter ? normalizeLevelFilter(options.levelFilter) : "ALL";
      lastOpenArgs = { trackId: t.id, targetLessonId, initialFilter, explicitTab, openTopicDirectly, options: options || null };
      if (t.routeOverride) {
        openLoadToken += 1;
        trackMeta = null;
        courseData = null;
        coursePracticeList = [];
        courseLoadState = "idle";
        courseLoadError = "";
        if (typeof activeTrackId !== "undefined") activeTrackId = null;
        syncLearnCatalogVisibility(false);
        navigateTo(t.routeOverride);
        return;
      }
      const myToken = ++openLoadToken;
      ensureHubState();
      trackMeta = t;
      courseData = null;
      coursePracticeList = [];
      courseLoadState = t.dataFile ? "loading" : "loaded";
      courseLoadError = "";
      prac.diffFilter = "ALL";
      prac.rViewOpen = false;
      prac.searchQuery = "";
      prac.topicFilter = "ALL";
      prac.listScrollTop = 0;
      hydrateHubPracticeProblem(null);

      const isProgramDeepLink = explicitTab === "program" && !!targetLessonId;
      const isRPracticeDeepLink = explicitTab === "practice_detail" && !!targetLessonId;
      const normalizedExplicitTab = isProgramDeepLink ? "programs" : (isRPracticeDeepLink ? "practice" : explicitTab);

      // Default tab is Home unless Practice, explicitTab, or direct lesson/filter target is requested
      if (t.id === "lang_c") {
        if (normalizedExplicitTab === "lesson") activeSubTab = "lessons";
        else if (normalizedExplicitTab && isCTabAllowed(normalizedExplicitTab)) activeSubTab = normalizedExplicitTab;
        else if (targetLessonId || (initialFilter && initialFilter !== "__practice__")) activeSubTab = "lessons";
        else activeSubTab = "home";
      } else if (t.id === "lang_java") {
        if (normalizedExplicitTab === "lesson") activeSubTab = "lessons";
        else if (normalizedExplicitTab && isJavaTabAllowed(normalizedExplicitTab)) activeSubTab = normalizedExplicitTab;
        else if (initialFilter === "__practice__") activeSubTab = "practice";
        else if (targetLessonId || (initialFilter && initialFilter !== "__practice__")) activeSubTab = "lessons";
        else activeSubTab = "home";
      } else if (t.id === "lang_html_css") {
        if (normalizedExplicitTab === "lesson") activeSubTab = "lessons";
        else if (normalizedExplicitTab && isHtmlCssTabAllowed(normalizedExplicitTab)) activeSubTab = normalizedExplicitTab;
        else if (initialFilter === "__practice__") activeSubTab = "practice";
        else if (targetLessonId || (initialFilter && initialFilter !== "__practice__")) activeSubTab = "lessons";
        else activeSubTab = "home";
      } else if (t.id === "r_programming") {
        if (normalizedExplicitTab === "lesson") activeSubTab = "lessons";
        else if (normalizedExplicitTab && isRTabAllowed(normalizedExplicitTab)) activeSubTab = normalizedExplicitTab;
        else if (initialFilter === "__practice__") activeSubTab = "practice";
        else if (targetLessonId || (initialFilter && initialFilter !== "__practice__")) activeSubTab = "lessons";
        else activeSubTab = "home";
      } else {
        if (normalizedExplicitTab === "lesson") activeSubTab = "lessons";
        else if (normalizedExplicitTab) activeSubTab = normalizedExplicitTab;
        else if (initialFilter === "__practice__") activeSubTab = "practice";
        else if (targetLessonId || (initialFilter && initialFilter !== "__practice__")) activeSubTab = "lessons";
        else activeSubTab = "home";
      }

      topicViewOpen = activeSubTab === "lessons" && !isProgramDeepLink && !isRPracticeDeepLink && !!(openTopicDirectly || targetLessonId || normalizedExplicitTab === "lesson");

      rVizCatFilter = "ALL";
      selectedLessonIdx = 0;
      lessonSearch = initialFilter && initialFilter !== "__practice__" ? String(initialFilter).trim() : "";
      lessonLevelFilter = reqLevelFilter;
      lessonModuleFilter = "";
      lessonModuleIdFilter = "";
      lessonModuleFilters = [];
      lessonModuleKeywordFilters = [];
      pendingModuleFilter = reqModuleFilter;
      projectFilter = "ALL";
      programSearch = "";
      cProgramDiffFilter = "ALL";
      cProgramCatFilter = "ALL";
      cProgramPage = 1;
      cProgramViewOpen = false;
      cProgramSelectedId = "";
      cProgramListScrollTop = 0;
      cLessonsListScrollTop = 0;
      interviewSearch = "";
      quizFeedback = {};
      lessonMcqFeedback = {};
      testFillFeedback = {};
      inlineCompiler = { code: t.sampleCode || "", stdin: "", running: false, res: null };
      render();
      notifyRouteSync();
      const vp = document.getElementById("mainViewport");
      if (vp) vp.scrollTop = 0;

      if (t.dataFile) {
        try {
          const loadOpts = options && options.forceRefresh ? { forceRefresh: true } : undefined;
          const [loadedCourse, loadedCp] = await Promise.all([
            PBrainDataLoader.loadCourse(t.id, loadOpts),
            PBrainDataLoader.loadCoursePractice ? PBrainDataLoader.loadCoursePractice(loadOpts).catch(() => null) : Promise.resolve(null)
          ]);
          if (myToken !== openLoadToken) return;
          if (!loadedCourse || typeof loadedCourse !== "object") {
            throw new Error(`Empty or invalid course data returned for ${t.title}.`);
          }
          courseData = loadedCourse;
          courseLoadState = "loaded";
          courseLoadError = "";
          if (loadedCp && loadedCp.courses && loadedCp.courses[t.id] && Array.isArray(loadedCp.courses[t.id].problems)) {
            coursePracticeList = loadedCp.courses[t.id].problems;
            if (coursePracticeList.length) hydrateHubPracticeProblem(coursePracticeList[0]);
          }
          if (pendingModuleFilter && Array.isArray(courseData.lessons)) {
            applyResolvedModuleFilter(pendingModuleFilter, courseData.lessons);
            pendingModuleFilter = "";
          }
          if (isProgramDeepLink && Array.isArray(courseData.programs)) {
            const foundProg = courseData.programs.find(p => String(p.id || "") === String(targetLessonId));
            if (foundProg) {
              activeSubTab = "programs";
              cProgramSelectedId = String(foundProg.id);
              cProgramViewOpen = true;
            }
          } else if (isRPracticeDeepLink && Array.isArray(coursePracticeList)) {
            const foundPrac = coursePracticeList.find(p => String(p.id || "") === String(targetLessonId));
            if (foundPrac) {
              activeSubTab = "practice";
              hydrateHubPracticeProblem(foundPrac);
              prac.rViewOpen = true;
            }
          } else if (targetLessonId && Array.isArray(courseData.lessons)) {
            const cleanTarget = String(targetLessonId);
            const rawTarget = cleanTarget.includes("::") ? cleanTarget.split("::").pop() : cleanTarget;
            const foundIdx = courseData.lessons.findIndex((l, i) =>
              getLessonKey(t.id, l, i) === cleanTarget ||
              String(l.id || "") === cleanTarget ||
              String(l.id || "") === rawTarget ||
              String(l.number || "") === rawTarget
            );
            if (foundIdx >= 0) {
              // Ensure deep-linked lesson is visible even if a module/search filter was present
              if (hasAnyActiveModuleOrKeywordFilter() || lessonSearch || lessonLevelFilter !== "ALL") {
                const candidate = courseData.lessons[foundIdx];
                if (!filterLessonsList(courseData.lessons).includes(candidate)) {
                  resetAllLessonFilters();
                }
              }
              const activeList = filterLessonsList(courseData.lessons);
              const targetObj = courseData.lessons[foundIdx];
              const mappedIdx = activeList.indexOf(targetObj);
              selectedLessonIdx = mappedIdx >= 0 ? mappedIdx : foundIdx;
              topicViewOpen = true;
              rememberLastOpenedLesson(targetObj, foundIdx);
            }
          }
        } catch (err) {
          if (myToken !== openLoadToken) return;
          courseData = null;
          courseLoadState = "error";
          courseLoadError = (err && err.message) || String(err);
          const host = document.getElementById("readerModules");
          if (host) {
            host.innerHTML = renderNoMatchingTopicsCard([], []);
          }
          return;
        }
        if (myToken !== openLoadToken) return;
        render();
        notifyRouteSync(false);
      }
    },
    retryLoad() {
      const args = lastOpenArgs || (trackMeta ? { trackId: trackMeta.id } : null);
      if (!args || !args.trackId) return;
      if (typeof PBrainDataLoader !== "undefined" && PBrainDataLoader.invalidate && PBrainDataLoader.COURSE_FILE_MAP) {
        const resolvedId = PBrainDataLoader.resolveCourseId ? PBrainDataLoader.resolveCourseId(args.trackId) : args.trackId;
        const coursePath = PBrainDataLoader.COURSE_FILE_MAP[resolvedId];
        if (coursePath) PBrainDataLoader.invalidate(coursePath);
      }
      return this.open(args.trackId, args.targetLessonId, args.initialFilter, args.explicitTab, args.openTopicDirectly, { ...(args.options || {}), forceRefresh: true });
    },
    getState() {
      const activeLesson = currentFilteredLessons[selectedLessonIdx];
      const lessonKey = activeLesson ? (activeLesson.id || String(activeLesson.number || selectedLessonIdx + 1)) : null;
      return {
        trackId: trackMeta ? trackMeta.id : null,
        activeSubTab,
        tab: activeSubTab,
        topicViewOpen,
        lessonKey,
        moduleId: lessonModuleIdFilter || "",
        moduleFilter: lessonModuleFilter || "",
        courseLoadState,
        cProgramViewOpen,
        cProgramSelectedId,
        rPracticeViewOpen: !!prac.rViewOpen,
        rPracticeSelectedId: prac.selectedId || ""
      };
    },
    getDiagnostics() {
      const lessons = (courseData && Array.isArray(courseData.lessons)) ? courseData.lessons : [];
      return getLessonFilterDiagnostics(lessons, filterLessonsList(lessons));
    },
    setTab(t) {
      let nextTab = t === "lesson" ? "lessons" : t;
      if (trackMeta && trackMeta.id === "lang_c" && !isCTabAllowed(nextTab)) {
        nextTab = "home";
      }
      if (trackMeta && trackMeta.id === "lang_java" && !isJavaTabAllowed(nextTab)) {
        nextTab = "home";
      }
      if (trackMeta && trackMeta.id === "lang_html_css" && !isHtmlCssTabAllowed(nextTab)) {
        nextTab = "home";
      }
      if (trackMeta && trackMeta.id === "r_programming" && !isRTabAllowed(nextTab)) {
        nextTab = "home";
      }
      activeSubTab = nextTab;
      if (activeSubTab === "lessons") {
        topicViewOpen = false;
        resetAllLessonFilters();
      } else if (activeSubTab === "programs") {
        cProgramViewOpen = false;
        cProgramSelectedId = "";
      } else if (activeSubTab === "practice") {
        prac.rViewOpen = false;
      }
      const vp = document.getElementById("mainViewport");
      if (vp) vp.scrollTop = 0;
      render();
      if (activeSubTab === "lessons") clearLessonSearchDomInput();
      notifyRouteSync(true);
    },
    jumpToLessonIndex(idx) {
      activeSubTab = "lessons";
      topicViewOpen = true;
      resetAllLessonFilters();
      selectedLessonIdx = Math.max(0, Number(idx) || 0);
      if (courseData && Array.isArray(courseData.lessons) && courseData.lessons[selectedLessonIdx]) {
        rememberLastOpenedLesson(courseData.lessons[selectedLessonIdx], selectedLessonIdx);
      }
      const vp = document.getElementById("mainViewport");
      if (vp) vp.scrollTop = 0;
      render();
      notifyRouteSync(true);
    },
    openFilteredLessons(level) {
      activeSubTab = "lessons";
      topicViewOpen = false;
      resetAllLessonFilters();
      lessonLevelFilter = normalizeLevelFilter(level);
      render();
      clearLessonSearchDomInput();
      notifyRouteSync(true);
    },
    openModuleLessons(modName) {
      activeSubTab = "lessons";
      topicViewOpen = false;
      resetAllLessonFilters();
      const lessons = (courseData && Array.isArray(courseData.lessons)) ? courseData.lessons : [];
      applyResolvedModuleFilter(modName, lessons);
      render();
      clearLessonSearchDomInput();
      notifyRouteSync(true);
    },
    openModuleLessonsById(modId) {
      return this.openModuleLessons(modId);
    },
    clearModuleFilter() {
      resetAllLessonFilters();
      render();
      clearLessonSearchDomInput();
      notifyRouteSync();
    },
    resetTopicFilters() {
      resetAllLessonFilters();
      render();
      clearLessonSearchDomInput();
      notifyRouteSync();
    },
    setProjectFilter(pf) { projectFilter = pf || "ALL"; render(); },
    toggleProjectComplete(projId) {
      if (!trackMeta || !projId) return;
      ensureHubState();
      const key = `project::${trackMeta.id}::${projId}`;
      const idx = appState.completedLessonIds.indexOf(key);
      if (idx >= 0) {
        appState.completedLessonIds.splice(idx, 1);
      } else {
        appState.completedLessonIds.push(key);
        const pr = ((courseData && courseData.projects) || []).find(x => String(x.id) === String(projId));
        if (typeof recordActivity === "function") {
          recordActivity(`Completed ${trackMeta.short} Project: ${pr ? pr.title : projId}`);
        }
      }
      if (typeof saveAppState === "function") saveAppState();
      render();
    },
    openLinuxCurriculumModule(modId) {
      const lxMods = typeof PBrainLinux !== "undefined" && Array.isArray(PBrainLinux.LINUX_MODULES) ? PBrainLinux.LINUX_MODULES : [];
      const m = lxMods.find(x => x.id === modId);
      if (!m) return;
      if (m.action === "projects") { this.setTab("projects"); return; }
      if (m.action === "interviews") { this.setTab("interviews"); return; }
      if (m.action === "missions") { navigateTo("linux-terminal"); return; }
      activeSubTab = "lessons";
      topicViewOpen = false;
      const targetMods = Array.isArray(m.modules) ? m.modules.map(s => String(s || "").trim()).filter(Boolean) : [];
      lessonModuleFilter = targetMods.join(" / ");
      lessonModuleIdFilter = "";
      lessonModuleFilters = targetMods.map(s => normalizeModuleKey(s));
      lessonModuleKeywordFilters = Array.isArray(m.filterKeywords)
        ? m.filterKeywords.map(s => String(s || "").trim().toLowerCase()).filter(Boolean)
        : [];
      lessonLevelFilter = "ALL";
      lessonSearch = "";
      selectedLessonIdx = 0;
      render();
      clearLessonSearchDomInput();
      notifyRouteSync();
    },
    toggleCKannada() {
      ensureHubState();
      appState.cKannadaMode = !appState.cKannadaMode;
      if (typeof saveAppState === "function") saveAppState();
      render();
    },
    setAiModuleSearch(v) { aiModuleSearch = v || ""; render(); },

    // Java Frameworks Tab Controls
    setJavaFwCat(c) { javaFwCat = c || "ALL"; javaFwId = ""; render(); },
    selectJavaFw(id) { javaFwId = id; render(); },
    toggleJavaFwExplored(id) {
      ensureHubState();
      const idx = appState.exploredJavaFrameworkIds.indexOf(id);
      if (idx >= 0) appState.exploredJavaFrameworkIds.splice(idx, 1);
      else appState.exploredJavaFrameworkIds.push(id);
      if (typeof saveAppState === "function") saveAppState();
      render();
    },
    testJavaFwInCompiler(id) {
      const fw = ((courseData && courseData.frameworks) || []).find(f => f.id === id);
      if (fw && fw.codeExample) openCompilerWithCode("java", fw.codeExample, "");
    },

    // HTML/CSS Live Editor Tab Controls
    openCombinedTrioInEditor() {
      const ov = (courseData && courseData.overview) || {};
      htmlPresetIdx = -1;
      htmlEditorDoc.title = "PBrain Web Trio Card";
      htmlEditorDoc.html = ov.combinedTrioHtml || HTML_PRESETS[0].html;
      htmlEditorDoc.css = ov.combinedTrioCss || HTML_PRESETS[0].css;
      htmlEditorDoc.evalRes = null;
      activeSubTab = "editor";
      render();
      notifyRouteSync();
    },
    loadHtmlPreset(i) {
      const p = HTML_PRESETS[i];
      if (!p) return;
      htmlPresetIdx = i;
      htmlEditorDoc.title = p.title;
      htmlEditorDoc.html = p.html;
      htmlEditorDoc.css = p.css;
      htmlEditorDoc.evalRes = null;
      render();
    },
    loadSavedHtmlPage(id) {
      ensureHubState();
      const found = appState.savedHtmlPages.find(x => x.id === id);
      if (!found) return;
      htmlPresetIdx = -1;
      htmlEditorDoc.title = found.title;
      htmlEditorDoc.html = found.html;
      htmlEditorDoc.css = found.css;
      htmlEditorDoc.evalRes = null;
      render();
    },
    setHtmlEditorFile(file) { htmlEditorDoc.activeFile = file; render(); },
    onHtmlEditorInput(val) {
      if (htmlEditorDoc.activeFile === "css") htmlEditorDoc.css = val;
      else htmlEditorDoc.html = val;
      const frame = document.getElementById("hcLivePreviewFrame");
      if (frame && typeof PBrainHtmlCssEngine !== "undefined") {
        frame.srcdoc = PBrainHtmlCssEngine.buildCombinedDocument(htmlEditorDoc.html, htmlEditorDoc.css);
      }
    },
    setHtmlPreviewViewport(vp) {
      htmlEditorDoc.viewport = vp || "desktop";
      const fsFrame = document.getElementById("htmlFullscreenFrame");
      if (fsFrame) {
        fsFrame.style.width = vp === "mobile" ? "375px" : vp === "tablet" ? "768px" : "100%";
      }
      render();
    },
    validateHtmlEditor() {
      if (typeof PBrainHtmlCssEngine !== "undefined" && PBrainHtmlCssEngine.validate) {
        htmlEditorDoc.evalRes = PBrainHtmlCssEngine.validate(htmlEditorDoc.html, htmlEditorDoc.css);
      }
      render();
    },
    saveHtmlEditorPage() {
      ensureHubState();
      const inp = document.getElementById("hcEditorTitleInput");
      const title = (inp ? inp.value : htmlEditorDoc.title).trim() || `Web Page ${appState.savedHtmlPages.length + 1}`;
      htmlEditorDoc.title = title;
      const existing = appState.savedHtmlPages.find(x => x.title === title);
      if (existing) {
        existing.html = htmlEditorDoc.html;
        existing.css = htmlEditorDoc.css;
        existing.updatedAt = Date.now();
      } else {
        appState.savedHtmlPages.unshift({ id: `hp_${Date.now()}`, title, html: htmlEditorDoc.html, css: htmlEditorDoc.css, updatedAt: Date.now() });
      }
      if (typeof saveAppState === "function") saveAppState();
      if (typeof recordActivity === "function") recordActivity(`Saved HTML/CSS Page: ${title}`);
      render();
    },
    copyHtmlActiveCode() {
      const txt = htmlEditorDoc.activeFile === "css" ? htmlEditorDoc.css : htmlEditorDoc.html;
      if (navigator.clipboard) navigator.clipboard.writeText(txt || "");
    },
    resetHtmlEditor() { this.loadHtmlPreset(0); },
    clearHtmlEditor() { htmlEditorDoc.html = ""; htmlEditorDoc.css = ""; htmlEditorDoc.evalRes = null; render(); },
    openHtmlFullscreen() {
      const modal = document.getElementById("htmlFullscreenModal");
      const frame = document.getElementById("htmlFullscreenFrame");
      if (!modal || !frame) return;
      const doc = typeof PBrainHtmlCssEngine !== "undefined"
        ? PBrainHtmlCssEngine.buildCombinedDocument(htmlEditorDoc.html, htmlEditorDoc.css)
        : `<style>${htmlEditorDoc.css}</style>${htmlEditorDoc.html}`;
      frame.srcdoc = doc;
      frame.style.width = htmlEditorDoc.viewport === "mobile" ? "375px" : htmlEditorDoc.viewport === "tablet" ? "768px" : "100%";
      modal.classList.add("open");
    },
    closeHtmlFullscreen() {
      const modal = document.getElementById("htmlFullscreenModal");
      if (modal) modal.classList.remove("open");
    },

    // DS Analytics Sandbox Controls
    setDsSandboxLang(lg) {
      dsSandbox.lang = lg;
      const idx = DS_SANDBOX_SAMPLES.findIndex(s => s.lang === lg);
      if (idx >= 0) this.loadDsSandboxSample(idx);
      else render();
    },
    loadDsSandboxSample(idx) {
      const s = DS_SANDBOX_SAMPLES[idx];
      if (!s) return;
      dsSandbox.sampleIdx = idx;
      dsSandbox.lang = s.lang;
      dsSandbox.code = s.code;
      dsSandbox.stdin = s.stdin;
      dsSandbox.res = null;
      render();
    },
    runDsPipelineInSandbox() {
      const ov = (courseData && courseData.overview) || {};
      dsSandbox.lang = "python";
      dsSandbox.sampleIdx = -1;
      dsSandbox.code = ov.samplePipelinePython || DS_SANDBOX_SAMPLES[0].code;
      dsSandbox.stdin = "";
      dsSandbox.res = null;
      activeSubTab = "sandbox";
      render();
      this.runDsSandbox();
    },
    onDsSandboxCode(v) { dsSandbox.code = v; },
    onDsSandboxStdin(v) { dsSandbox.stdin = v; },
    clearDsSandboxOutput() { dsSandbox.res = null; render(); },
    async runDsSandbox() {
      if (dsSandbox.running) return;
      dsSandbox.running = true;
      dsSandbox.res = null;
      render();
      try {
        dsSandbox.res = await PBrainCompiler.execute(dsSandbox.lang, dsSandbox.code, dsSandbox.stdin);
        if (dsSandbox.res.success && typeof recordActivity === "function") {
          recordActivity(`Ran DS Analytics (${dsSandbox.lang.toUpperCase()})`);
        }
      } catch (e) {
        dsSandbox.res = { success: false, stderr: e.message || String(e), stdout: "" };
      }
      dsSandbox.running = false;
      render();
    },
    saveSandboxScript(courseId) {
      ensureHubState();
      const isLinux = courseId === "linux";
      const code = isLinux ? linuxTerm.code : dsSandbox.code;
      const lang = isLinux ? linuxTerm.lang : dsSandbox.lang;
      const stdin = isLinux ? linuxTerm.stdin : dsSandbox.stdin;
      const title = `${lang.toUpperCase()} Script #${appState.savedSandboxScripts.length + 1}`;
      appState.savedSandboxScripts.unshift({ id: `sc_${Date.now()}`, courseId, lang, title, code, stdin, updatedAt: Date.now() });
      if (typeof saveAppState === "function") saveAppState();
      if (typeof recordActivity === "function") recordActivity(`Saved ${title} locally`);
      render();
    },
    loadSavedSandboxScript(id) {
      ensureHubState();
      const sc = appState.savedSandboxScripts.find(x => x.id === id);
      if (!sc) return;
      if (sc.courseId === "linux") {
        linuxTerm.lang = sc.lang; linuxTerm.code = sc.code; linuxTerm.stdin = sc.stdin; linuxTerm.res = null;
      } else {
        dsSandbox.lang = sc.lang; dsSandbox.code = sc.code; dsSandbox.stdin = sc.stdin; dsSandbox.res = null;
      }
      render();
    },

    // Linux Commands & Terminal Controls
    setLinuxCmdSearch(v) { linuxCmdSearch = v || ""; render(); },
    setLinuxCmdCat(c) { linuxCmdCat = c || "ALL"; render(); },
    toggleLinuxQuickShell() { linuxQuickShellOpen = !linuxQuickShellOpen; render(); },
    runLinuxQuickCmd() {
      const inp = document.getElementById("chLinuxQuickInput");
      if (!inp) return;
      const cmd = inp.value.trim();
      if (!cmd) return;
      inp.value = "";
      let out = "Sandbox shell helper unavailable.";
      if (typeof PBrainLinux !== "undefined" && typeof PBrainLinux.execLine === "function") {
        out = PBrainLinux.execLine(cmd);
      }
      linuxQuickShellHistory = [...linuxQuickShellHistory, `$ ${cmd}`, String(out || "")].slice(-18);
      render();
    },
    setLinuxTermLang(lg) {
      linuxTerm.lang = lg;
      const idx = LINUX_TERM_SAMPLES.findIndex(s => s.lang === lg);
      if (idx >= 0) this.loadLinuxTermSample(idx);
      else render();
    },
    loadLinuxTermSample(idx) {
      const s = LINUX_TERM_SAMPLES[idx];
      if (!s) return;
      linuxTerm.sampleIdx = idx; linuxTerm.lang = s.lang; linuxTerm.code = s.code; linuxTerm.stdin = s.stdin; linuxTerm.res = null;
      render();
    },
    onLinuxTermCode(v) { linuxTerm.code = v; },
    onLinuxTermStdin(v) { linuxTerm.stdin = v; },
    async runLinuxTerm() {
      if (linuxTerm.running) return;
      linuxTerm.running = true;
      render();
      try {
        linuxTerm.res = await PBrainCompiler.execute(linuxTerm.lang, linuxTerm.code, linuxTerm.stdin);
        if (linuxTerm.res.success && typeof recordActivity === "function") {
          recordActivity(`Executed Linux ${linuxTerm.lang.toUpperCase()} script`);
        }
      } catch (e) {
        linuxTerm.res = { success: false, stderr: e.message || String(e), stdout: "" };
      }
      linuxTerm.running = false;
      render();
    },

    // Inline Course Compiler Controls
    loadInlineCompilerPreset(idx) {
      const langId = (trackMeta && trackMeta.langKey) || "python";
      const tpl = typeof COMPILER_TEMPLATES !== "undefined" && COMPILER_TEMPLATES[langId];
      const pr = tpl && tpl.presets && tpl.presets[idx];
      if (!pr) return;
      inlineCompiler.code = pr.code;
      inlineCompiler.res = null;
      render();
    },
    onInlineCompilerCode(v) { inlineCompiler.code = v; },
    onInlineCompilerStdin(v) { inlineCompiler.stdin = v; },
    resetInlineCompiler() {
      inlineCompiler.code = (trackMeta && trackMeta.sampleCode) || "";
      inlineCompiler.res = null;
      render();
    },
    async runInlineCompiler() {
      if (inlineCompiler.running || !trackMeta) return;
      const langId = trackMeta.langKey || "python";
      inlineCompiler.running = true;
      inlineCompiler.res = null;
      render();
      try {
        inlineCompiler.res = await PBrainCompiler.execute(langId, inlineCompiler.code, inlineCompiler.stdin);
        if (inlineCompiler.res.success && typeof recordActivity === "function") {
          recordActivity(`Compiled ${trackMeta.short} inline sample`);
        }
      } catch (e) {
        inlineCompiler.res = { success: false, stderr: e.message || String(e), stdout: "" };
      }
      inlineCompiler.running = false;
      render();
    },

    // Practice Zone Inside Course Hub
    setPracticeDiff(df) {
      prac.diffFilter = df || "ALL";
      const list = getFilteredCoursePractice();
      if (list.length && !list.some(p => String(p.id) === String(prac.selectedId))) {
        hydrateHubPracticeProblem(list[0]);
      }
      render();
    },
    selectPracticeProblem(id) {
      const list = getFilteredCoursePractice();
      const found = list.find(p => String(p.id) === String(id));
      if (!found) return;
      hydrateHubPracticeProblem(found);
      render();
    },
    openRPracticeById(id) {
      const all = Array.isArray(coursePracticeList) ? coursePracticeList : [];
      const found = all.find(p => String(p.id) === String(id));
      if (!found) return;
      const vp = document.getElementById("mainViewport");
      if (!prac.rViewOpen && vp) prac.listScrollTop = vp.scrollTop || 0;
      hydrateHubPracticeProblem(found);
      prac.rViewOpen = true;
      render();
      if (vp) vp.scrollTop = 0;
      notifyRouteSync(true);
    },
    backToRPractice() {
      prac.rViewOpen = false;
      render();
      const vp = document.getElementById("mainViewport");
      if (vp) vp.scrollTop = prac.listScrollTop || 0;
      notifyRouteSync("back");
    },
    setRPracticeSearch(v) {
      prac.searchQuery = String(v || "");
      render();
    },
    setRPracticeTopic(topic) {
      prac.topicFilter = topic || "ALL";
      render();
    },
    resetRPracticeFilters() {
      prac.diffFilter = "ALL";
      prac.searchQuery = "";
      prac.topicFilter = "ALL";
      render();
    },
    togglePracticeHint() { prac.showHint = !prac.showHint; render(); },
    togglePracticeSolution() { prac.showSolution = !prac.showSolution; render(); },
    loadPracticeSolution() {
      const cur = getActiveCoursePracticeProblem();
      if (!cur) return;
      if (cur.isDualHtmlCss) { prac.codeInput = cur.solutionHtml || ""; prac.cssInput = cur.solutionCss || ""; }
      else if (cur.solutionCode) prac.codeInput = cur.solutionCode;
      clearHubPracticeOutputs();
      render();
    },
    resetPracticeExercise() {
      const cur = getActiveCoursePracticeProblem();
      if (cur) hydrateHubPracticeProblem(cur);
      render();
    },
    async runPracticeExercise() {
      if (prac.isRunning || prac.isGrading) return;
      const ed = document.getElementById("chPracCodeEditor");
      if (ed) prac.codeInput = ed.value;
      const cssEd = document.getElementById("chPracCssEditor");
      if (cssEd) prac.cssInput = cssEd.value;
      const stEd = document.getElementById("chPracStdinInput");
      if (stEd) prac.stdinInput = stEd.value;

      const cur = getActiveCoursePracticeProblem();
      if (!cur || !trackMeta) return;
      if (cur.isDualHtmlCss && typeof PBrainHtmlCssEngine !== "undefined") {
        const ev = PBrainHtmlCssEngine.evaluateExercise(cur, prac.codeInput, prac.cssInput);
        prac.htmlCssEval = ev;
        if (ev.passed && typeof PBrainPracticeEngine !== "undefined") PBrainPracticeEngine.recordProblemSolved(trackMeta.id, cur, "html");
        render();
        return;
      }

      const langId = cur.language || trackMeta.langKey || "python";
      prac.isRunning = true;
      clearHubPracticeOutputs();
      prac.runOutputMessage = `Executing ${langId.toUpperCase()} via PBrainCompiler...`;
      render();

      try {
        const res = await PBrainCompiler.execute(langId, prac.codeInput, prac.stdinInput || "");
        const evalRes = typeof PBrainPracticeEngine !== "undefined"
          ? PBrainPracticeEngine.evaluateSingleRun(cur, prac.codeInput, res) : { passed: res.success, missingTokens: [] };
        const msg = [PBrainCompiler.formatResult(res)];
        if (evalRes.missingTokens && evalRes.missingTokens.length) msg.push(`\n⚠ Missing required constructs: ${evalRes.missingTokens.join(", ")}`);
        if (evalRes.passed) {
          msg.push("\n✓ Output verified!");
          if (typeof PBrainPracticeEngine !== "undefined") PBrainPracticeEngine.recordProblemSolved(trackMeta.id, cur, langId);
        }
        prac.isRunning = false;
        prac.runResultRaw = res;
        prac.runOutputIsError = !res.success || (evalRes.missingTokens && evalRes.missingTokens.length > 0);
        prac.runOutputMessage = msg.join("\n");
      } catch (err) {
        prac.isRunning = false;
        prac.runOutputIsError = true;
        prac.runOutputMessage = `Execution Error: ${(err && err.message) || String(err)}`;
      }
      render();
    },
    async gradePracticeExercise() {
      if (prac.isRunning || prac.isGrading || typeof PBrainPracticeEngine === "undefined") return;
      const ed = document.getElementById("chPracCodeEditor");
      if (ed) prac.codeInput = ed.value;
      const stEd = document.getElementById("chPracStdinInput");
      if (stEd) prac.stdinInput = stEd.value;
      const cur = getActiveCoursePracticeProblem();
      if (!cur || !trackMeta) return;
      const langId = cur.language || trackMeta.langKey || "python";

      prac.isGrading = true;
      clearHubPracticeOutputs();
      prac.gradeStatusText = `Grading ${cur.title}...`;
      prac.runOutputMessage = prac.gradeStatusText;
      render();

      try {
        const graded = await PBrainPracticeEngine.gradeTestCasesSequentially(
          cur, langId, prac.codeInput, prac.stdinInput || "",
          (_i, _tot, lbl) => {
            prac.gradeStatusText = lbl;
            const pill = document.getElementById("chPracGradeStatusPill");
            if (pill) pill.textContent = lbl;
          }
        );
        prac.isGrading = false;
        prac.gradeStatusText = "";
        prac.testResults = graded;
        prac.runResultRaw = graded.lastRawRes;
        prac.runOutputIsError = !graded.allPassed;
        prac.runOutputMessage = graded.allPassed
          ? `✓ All ${graded.passedCount}/${graded.totalCount} test cases passed!`
          : `${graded.passedCount}/${graded.totalCount} test cases passed.`;
        if (graded.allPassed) PBrainPracticeEngine.recordProblemSolved(trackMeta.id, cur, langId);
      } catch (err) {
        prac.isGrading = false;
        prac.gradeStatusText = "";
        prac.runOutputIsError = true;
        prac.runOutputMessage = `Grading Error: ${(err && err.message) || String(err)}`;
      }
      render();
    },
    setRVizCategory(cat) { rVizCatFilter = cat || "ALL"; render(); },
    openRVizInCompiler(id) {
      if (typeof PBrainVisuals === "undefined" || !Array.isArray(PBrainVisuals.R_GRAPH_EXAMPLES)) return;
      const ex = PBrainVisuals.R_GRAPH_EXAMPLES.find(x => x.id === id);
      if (ex) openCompilerWithCode("r", ex.code, ex.stdin || "");
    },
    async runRVizExample(id) {
      if (typeof PBrainVisuals === "undefined" || !Array.isArray(PBrainVisuals.R_GRAPH_EXAMPLES)) return;
      const ex = PBrainVisuals.R_GRAPH_EXAMPLES.find(x => x.id === id);
      if (!ex) return;
      rVizRunState[id] = { running: true, res: null };
      render();
      let res;
      try {
        res = await PBrainCompiler.execute("r", ex.code, ex.stdin || "");
      } catch (err) {
        const msg = (err && err.message) || String(err);
        res = {
          success: false,
          provider: "R Graphics Runner",
          stdout: "",
          compileError: "",
          runtimeError: `Failed to execute R graph script: ${msg}`,
          plotErrorMessage: `Graph rendering failed: ${msg}`,
          plots: [],
          plotlyCharts: [],
          dataTables: [],
          markdownTables: []
        };
      }
      rVizRunState[id] = { running: false, res };
      render();
      if (res.success && typeof recordActivity === "function") recordActivity(`Rendered R graph: ${ex.title}`);
    },
    setLessonSearch(v) { lessonSearch = String(v || ""); selectedLessonIdx = 0; render(); },
    setLessonLevel(lv) { lessonLevelFilter = normalizeLevelFilter(lv); selectedLessonIdx = 0; render(); },
    setLessonModule(modName) {
      const lessons = (courseData && Array.isArray(courseData.lessons)) ? courseData.lessons : [];
      applyResolvedModuleFilter(modName, lessons);
      selectedLessonIdx = 0;
      render();
      notifyRouteSync();
    },
    setLessonModuleById(modId) {
      return this.setLessonModule(modId);
    },
    getModuleGroups() {
      const lessons = (courseData && Array.isArray(courseData.lessons)) ? courseData.lessons : [];
      return groupLessonsByModule(lessons);
    },
    setProgramSearch(v) { programSearch = String(v || ""); cProgramPage = 1; cProgramViewOpen = false; cProgramSelectedId = ""; render(); },
    setCProgramDiff(df) { cProgramDiffFilter = df || "ALL"; cProgramPage = 1; cProgramViewOpen = false; cProgramSelectedId = ""; render(); },
    setCProgramCat(cat) { cProgramCatFilter = cat || "ALL"; cProgramPage = 1; cProgramViewOpen = false; cProgramSelectedId = ""; render(); },
    setCProgramPage(pg) {
      const next = Math.max(1, Number(pg) || 1);
      cProgramPage = next;
      const vp = document.getElementById("mainViewport");
      if (vp) vp.scrollTop = 0;
      render();
    },
    resetCProgramFilters() {
      programSearch = "";
      cProgramDiffFilter = "ALL";
      cProgramCatFilter = "ALL";
      cProgramPage = 1;
      cProgramViewOpen = false;
      cProgramSelectedId = "";
      const inp = typeof document !== "undefined" ? document.getElementById("chProgramSearchInput") : null;
      if (inp) inp.value = "";
      render();
    },
    openCProgramById(progId) {
      if (!courseData || !Array.isArray(courseData.programs) || !progId) return;
      const found = courseData.programs.find(p => String(p.id || "") === String(progId));
      if (!found) return;
      const vp = document.getElementById("mainViewport");
      if (!cProgramViewOpen && vp) cProgramListScrollTop = vp.scrollTop || 0;
      activeSubTab = "programs";
      cProgramSelectedId = String(found.id);
      cProgramViewOpen = true;
      if (vp) vp.scrollTop = 0;
      render();
      notifyRouteSync(true);
    },
    backToCPrograms() {
      cProgramViewOpen = false;
      cProgramSelectedId = "";
      activeSubTab = "programs";
      render();
      const vp = document.getElementById("mainViewport");
      if (vp) vp.scrollTop = cProgramListScrollTop || 0;
      notifyRouteSync("back");
    },
    runCProgramById(progId) {
      if (!courseData || !Array.isArray(courseData.programs)) return;
      const p = courseData.programs.find(x => String(x.id || "") === String(progId));
      if (!p) return;
      const isWeb = !!(p.htmlCode || p.cssCode);
      const code = isWeb
        ? (p.cssCode ? `<style>${p.cssCode}</style>\n${p.htmlCode || ""}` : (p.htmlCode || ""))
        : (p.sourceCode || p.code || p.workingProgram || "");
      if (!code) return;
      const stdin = p.sampleInput || p.sampleStdin || "";
      const langMeta = getProgramLangMeta(p);
      openCompilerWithCode(langMeta.compLang, code, stdin);
    },
    copyCProgramCode(progId) {
      if (!courseData || !Array.isArray(courseData.programs)) return;
      const p = courseData.programs.find(x => String(x.id || "") === String(progId));
      if (!p) return;
      const isWeb = !!(p.htmlCode || p.cssCode);
      const code = isWeb
        ? (p.cssCode ? `<style>${p.cssCode}</style>\n${p.htmlCode || ""}` : (p.htmlCode || ""))
        : (p.sourceCode || p.code || p.workingProgram || "");
      if (!code) return;
      const label = getProgramLangMeta(p).display;
      if (typeof navigator !== "undefined" && navigator.clipboard && typeof navigator.clipboard.writeText === "function") {
        navigator.clipboard.writeText(code).then(() => {
          if (typeof showToast === "function") showToast(`${label} source code copied!`);
        }).catch(() => {});
      }
    },
    selectLessonById(lessonId) {
      if (!trackMeta || !courseData || !Array.isArray(courseData.lessons)) return;
      const vp = document.getElementById("mainViewport");
      if (!topicViewOpen && vp) {
        cLessonsListScrollTop = vp.scrollTop || 0;
      }
      const list = currentFilteredLessons.length ? currentFilteredLessons : courseData.lessons;
      let idx = list.findIndex(l => String(l.id || "") === String(lessonId));
      if (idx < 0) {
        const allIdx = courseData.lessons.findIndex(l => String(l.id || "") === String(lessonId));
        if (allIdx < 0) return;
        resetAllLessonFilters();
        currentFilteredLessons = courseData.lessons;
        idx = allIdx;
      }
      selectedLessonIdx = idx;
      topicViewOpen = true;
      selectedDsLang = "primary";
      if (currentFilteredLessons[selectedLessonIdx]) {
        rememberLastOpenedLesson(currentFilteredLessons[selectedLessonIdx], selectedLessonIdx);
      }
      if (vp) vp.scrollTop = 0;
      render();
      notifyRouteSync(true);
    },
    selectLesson(idx) {
      const vp = document.getElementById("mainViewport");
      if (!topicViewOpen && vp) {
        cLessonsListScrollTop = vp.scrollTop || 0;
      }
      selectedLessonIdx = Math.max(0, Math.min(Math.max(0, currentFilteredLessons.length - 1), Number(idx) || 0));
      topicViewOpen = true;
      selectedDsLang = "primary";
      if (currentFilteredLessons[selectedLessonIdx]) {
        rememberLastOpenedLesson(currentFilteredLessons[selectedLessonIdx], selectedLessonIdx);
      }
      if (vp) vp.scrollTop = 0;
      render();
      notifyRouteSync(true);
    },
    backToTopics() {
      topicViewOpen = false;
      activeSubTab = "lessons";
      render();
      const vp = document.getElementById("mainViewport");
      if (vp) {
        vp.scrollTop = cLessonsListScrollTop || 0;
      }
      notifyRouteSync("back");
    },
    stepLesson(delta) {
      selectedLessonIdx = Math.max(0, Math.min(Math.max(0, currentFilteredLessons.length - 1), selectedLessonIdx + delta));
      topicViewOpen = true;
      selectedDsLang = "primary";
      if (currentFilteredLessons[selectedLessonIdx]) {
        rememberLastOpenedLesson(currentFilteredLessons[selectedLessonIdx], selectedLessonIdx);
      }
      const vp = document.getElementById("mainViewport");
      if (vp) vp.scrollTop = 0;
      render();
      notifyRouteSync();
    },
    onTopicCodeInput(val) {
      const cur = currentFilteredLessons[selectedLessonIdx];
      if (!cur) return;
      const rState = ensureTopicRunnerState(cur, selectedLessonIdx, false);
      if (rState) rState.code = val;
      if (cur.htmlCode || cur.cssCode) {
        const frame = document.getElementById("chTopicHtmlPreviewFrame");
        if (frame && typeof PBrainHtmlCssEngine !== "undefined") {
          frame.srcdoc = PBrainHtmlCssEngine.buildCombinedDocument(val, rState ? rState.cssCode : "");
        }
      }
    },
    onTopicCssInput(val) {
      const cur = currentFilteredLessons[selectedLessonIdx];
      if (!cur) return;
      const rState = ensureTopicRunnerState(cur, selectedLessonIdx, false);
      if (rState) rState.cssCode = val;
      const frame = document.getElementById("chTopicHtmlPreviewFrame");
      if (frame && typeof PBrainHtmlCssEngine !== "undefined") {
        frame.srcdoc = PBrainHtmlCssEngine.buildCombinedDocument(rState ? rState.code : "", val);
      }
    },
    onTopicStdinInput(val) {
      const cur = currentFilteredLessons[selectedLessonIdx];
      if (!cur) return;
      const rState = ensureTopicRunnerState(cur, selectedLessonIdx, false);
      if (rState) rState.stdin = val;
    },
    resetTopicEditorCode() {
      const cur = currentFilteredLessons[selectedLessonIdx];
      if (!cur) return;
      ensureTopicRunnerState(cur, selectedLessonIdx, true);
      render();
    },
    runTopicHtmlPreview() {
      const cur = currentFilteredLessons[selectedLessonIdx];
      if (!cur) return;
      const rState = ensureTopicRunnerState(cur, selectedLessonIdx, false);
      const htmlEl = document.getElementById("chTopicHtmlEditor");
      const cssEl = document.getElementById("chTopicCssEditor");
      if (htmlEl && rState) rState.code = htmlEl.value;
      if (cssEl && rState) rState.cssCode = cssEl.value;
      if (rState && typeof PBrainHtmlCssEngine !== "undefined") {
        const hCheck = PBrainHtmlCssEngine.validateHtml(rState.code);
        const cCheck = PBrainHtmlCssEngine.validateCss(rState.cssCode);
        rState.htmlEval = {
          valid: hCheck.valid && cCheck.valid,
          diagnostics: [...(hCheck.diagnostics || []), ...(cCheck.diagnostics || [])]
        };
      }
      if (typeof recordActivity === "function") {
        recordActivity(`Previewed HTML/CSS topic: ${cur.topicName || cur.title || ""}`);
      }
      render();
    },
    async runTopicEditorCode() {
      const cur = currentFilteredLessons[selectedLessonIdx];
      if (!cur || !trackMeta) return;
      const rState = ensureTopicRunnerState(cur, selectedLessonIdx, false);
      if (!rState || rState.running) return;
      const ed = document.getElementById("chTopicCodeEditor");
      const st = document.getElementById("chTopicStdinInput");
      if (ed) rState.code = ed.value;
      if (st) rState.stdin = st.value;
      rState.running = true;
      rState.res = null;
      render();
      try {
        rState.res = await PBrainCompiler.execute(rState.lang, rState.code, rState.stdin || "");
        if (rState.res && rState.res.success && typeof recordActivity === "function") {
          recordActivity(`Ran ${trackMeta.short} topic: ${cur.topicName || cur.title || ""}`, {
            id: `topic_run_${trackMeta.id}_${Date.now()}`,
            title: `${trackMeta.short}: ${cur.topicName || cur.title || "Topic"}`,
            languageId: rState.lang,
            languageLabel: rState.lang.toUpperCase(),
            status: "SUCCESS",
            detail: trackMeta.title
          });
        }
      } catch (e) {
        rState.res = { success: false, stdout: "", stderr: (e && e.message) || String(e), runtimeError: (e && e.message) || String(e) };
      }
      rState.running = false;
      render();
    },
    toggleCurrentLessonComplete() {
      if (!trackMeta) return;
      const cur = currentFilteredLessons[selectedLessonIdx];
      if (!cur) return;
      if (!Array.isArray(appState.completedLessonIds)) appState.completedLessonIds = [];
      const resolvedIdx = getResolvedLessonIdx(cur, selectedLessonIdx);
      const key = getLessonKey(trackMeta.id, cur, resolvedIdx);
      const exists = appState.completedLessonIds.includes(key);
      if (exists) {
        appState.completedLessonIds = appState.completedLessonIds.filter(k => k !== key);
        if ((appState.completedTrackIds || []).includes(trackMeta.id)) {
          appState.completedTrackIds = appState.completedTrackIds.filter(id => id !== trackMeta.id);
        }
        saveAppState();
      } else {
        appState.completedLessonIds.push(key);
        const lessons = (courseData && courseData.lessons) || [];
        const doneNow = getCourseDoneLessonCount(trackMeta.id, lessons);
        if (lessons.length && doneNow >= lessons.length && !(appState.completedTrackIds || []).includes(trackMeta.id)) {
          appState.completedTrackIds.push(trackMeta.id);
        }
        recordActivity(`Completed lesson: ${cur.topicName || cur.title || trackMeta.title}`, {
          id: `lesson_${trackMeta.id}_${Date.now()}`,
          title: `${trackMeta.short}: ${cur.topicName || cur.title || "Lesson"}`,
          languageId: trackMeta.langKey || trackMeta.id,
          languageLabel: trackMeta.short || trackMeta.title,
          status: "COMPLETED",
          detail: trackMeta.title
        });
      }
      render();
      if (typeof renderLearnPage === "function") renderLearnPage();
      if (typeof renderProgressAndProfile === "function") renderProgressAndProfile();
      if (typeof renderHomeStats === "function") renderHomeStats();
    },
    close(skipSync) {
      openLoadToken += 1;
      trackMeta = null;
      courseData = null;
      coursePracticeList = [];
      topicViewOpen = false;
      cProgramViewOpen = false;
      cProgramSelectedId = "";
      cProgramPage = 1;
      programSearch = "";
      cProgramDiffFilter = "ALL";
      cProgramCatFilter = "ALL";
      cProgramListScrollTop = 0;
      prac.rViewOpen = false;
      prac.searchQuery = "";
      prac.topicFilter = "ALL";
      prac.listScrollTop = 0;
      resetAllLessonFilters();
      syncLearnCatalogVisibility(false);
      const host = document.getElementById("lessonReaderCard");
      if (host) host.style.display = "none";
      if (!skipSync) notifyRouteSync();
    },
    setDsLang(which) {
      selectedDsLang = which;
      const cur = currentFilteredLessons[selectedLessonIdx];
      if (cur) ensureTopicRunnerState(cur, selectedLessonIdx, true);
      render();
    },
    runCurrentLessonCode(explicitLang) {
      const l = currentFilteredLessons[selectedLessonIdx];
      if (!l) return;
      const rState = ensureTopicRunnerState(l, selectedLessonIdx, false);
      if (l.htmlCode || l.cssCode) {
        const combined = rState && rState.cssCode ? `<style>${rState.cssCode}</style>\n${rState.code}` : (rState ? rState.code : "");
        openCompilerWithCode("html", combined, "");
        return;
      }
      const info = getLessonCodeAndLang(l);
      openCompilerWithCode(explicitLang || (rState ? rState.lang : info.lang), rState ? rState.code : info.code, rState ? rState.stdin : info.stdin);
    },
    runFilteredProgram(idx) {
      const p = currentFilteredPrograms[idx];
      if (!p) return;
      const isWeb = !!(p.htmlCode || p.cssCode);
      const code = isWeb ? (p.cssCode ? `<style>${p.cssCode}</style>\n${p.htmlCode || ""}` : (p.htmlCode || "")) : (p.code || p.sourceCode || p.workingProgram || "");
      const lang = isWeb ? "html" : mapProgramLang(p.language || p.codeLanguage, trackMeta?.langKey || "java");
      const stdin = p.sampleInput || p.sampleStdin || "";
      openCompilerWithCode(lang, code, stdin);
    },
    runProject(idx) {
      const pr = currentProjectsList[idx];
      if (!pr) return;
      const isWeb = !!(pr.htmlCode || pr.cssCode);
      const code = isWeb ? (pr.cssCode ? `<style>${pr.cssCode}</style>\n${pr.htmlCode || ""}` : (pr.htmlCode || "")) : (pr.code || pr.sourceCode || pr.starterCode || "");
      const lang = isWeb ? "html" : mapProgramLang(pr.language || pr.codeLanguage, trackMeta?.langKey || "java");
      const stdin = pr.sampleInput || pr.sampleStdin || "";
      if (code) openCompilerWithCode(lang, code, stdin);
    },
    runCommandDoc(idx) {
      const c = (courseData && courseData.commands && courseData.commands[idx]) || null;
      if (c && c.runnableExample) openCompilerWithCode("bash", c.runnableExample, c.sampleStdin || "");
    },
    runCodeDirect(lang, code, stdin) { openCompilerWithCode(lang, code, stdin || ""); },
    checkLessonMcq(fbKey, oi) {
      lessonMcqFeedback[fbKey] = oi;
      const cur = currentFilteredLessons[selectedLessonIdx];
      const mcqs = cur ? collectLessonMcqs(cur) : [];
      const mi = Number(String(fbKey).split("__")[1] || 0);
      const mcq = mcqs[mi];
      const corr = mcq ? Number(mcq.correctIndex ?? mcq.correctOptionIndex ?? 0) : -1;
      recordActivity("Checked course lesson MCQ");
      if (oi === corr && typeof PBrainProfile !== "undefined" && PBrainProfile.recordPracticeSolved) {
        PBrainProfile.recordPracticeSolved(
          `lmcq_${trackMeta?.id || "course"}_${fbKey}`,
          cur?.topicName || cur?.title || "Lesson Check",
          trackMeta?.langKey || trackMeta?.id || "python"
        );
      }
      render();
    },
    checkTest(idx, picked, correctIdx) {
      const msg = document.getElementById(`ct-msg-${idx}`);
      if (!msg) return;
      if (picked === correctIdx) {
        msg.style.color = "var(--accent-emerald-text)";
        msg.textContent = "✓ Correct!";
        recordActivity("Passed course test question");
        if (typeof PBrainProfile !== "undefined" && PBrainProfile.recordPracticeSolved) {
          PBrainProfile.recordPracticeSolved(
            `ctest_${trackMeta?.id || "course"}_${idx}`,
            `${trackMeta?.short || "Course"} Test #${idx + 1}`,
            trackMeta?.langKey || trackMeta?.id || "c"
          );
        }
      } else {
        msg.style.color = "var(--accent-rose-text)";
        msg.textContent = "Incorrect — try another option.";
      }
    },
    checkFillTest(idx) {
      const t = (courseData && courseData.tests && courseData.tests[idx]) || null;
      const inp = document.getElementById(`ct-fill-${idx}`);
      if (!t || !inp) return;
      const val = inp.value.trim().toLowerCase();
      const ans = String(t.fillBlankAnswer || "").trim().toLowerCase();
      const ok = val && ans && val === ans;
      testFillFeedback[idx] = {
        ok,
        text: ok ? `✓ Correct! ${t.explanation || ""}` : `Not quite — expected "${t.fillBlankAnswer}". ${t.explanation || ""}`
      };
      if (ok) {
        recordActivity("Completed fill-in-the-blank test");
        if (typeof PBrainProfile !== "undefined" && PBrainProfile.recordPracticeSolved) {
          PBrainProfile.recordPracticeSolved(
            `cfill_${trackMeta?.id || "course"}_${idx}`,
            `${trackMeta?.short || "Course"} Fill Test #${idx + 1}`,
            trackMeta?.langKey || trackMeta?.id || "c"
          );
        }
      }
      render();
    },
    runTestStarter(idx) {
      const t = (courseData && courseData.tests && courseData.tests[idx]) || null;
      if (t && t.starterCode) openCompilerWithCode(trackMeta?.langKey || "c", t.starterCode, "");
    },
    answerQuiz(qid, oi, correctIdx) {
      const hadSession = Object.keys(quizFeedback).length > 0;
      quizFeedback[qid] = oi;
      if (oi === correctIdx) {
        appState.quizScore += 5;
        recordActivity("Answered course quiz correctly");
        if (typeof PBrainProfile !== "undefined" && PBrainProfile.recordPracticeSolved) {
          PBrainProfile.recordPracticeSolved(
            `cquiz_${trackMeta?.id || "course"}_${qid}`,
            `${trackMeta?.short || "Course"} Quiz #${qid}`,
            trackMeta?.langKey || trackMeta?.id || "python"
          );
        }
      }
      if (trackMeta && courseData && typeof PBrainProfile !== "undefined" && PBrainProfile.recordSavedQuizAttempt) {
        const allQ = normalizeQuizzes(courseData.quizzes);
        let answered = 0;
        let correct = 0;
        allQ.forEach(q => {
          if (quizFeedback[q.id] !== undefined) {
            answered++;
            if (quizFeedback[q.id] === q.correctIndex) correct++;
          }
        });
        if (answered > 0) {
          const pct = Math.round((correct / answered) * 100);
          const map = PBrainProfile.resolveQuizMappings ? PBrainProfile.resolveQuizMappings(trackMeta.id) : { targetType: "COURSE", targetId: trackMeta.id, roadmapPathId: null };
          PBrainProfile.recordSavedQuizAttempt({
            targetType: "COURSE",
            targetId: trackMeta.id,
            roadmapPathId: map.roadmapPathId,
            title: `${trackMeta.title} Quiz`,
            correctAnswers: correct,
            totalQuestions: answered,
            scorePercent: pct,
            incrementAttempt: !hadSession
          });
        }
      }
      render();
    },
    setInterviewSearch(v) { interviewSearch = v || ""; render(); },
    refresh() { render(); }
  };
})();

if (typeof module !== "undefined" && module.exports) {
  module.exports = { PBrainCourseHub };
}
