// PBrain Complete Developer Profile, Avatar Persistence, Live Telemetry,
// Achievements, Theme Engine (System/Light/Dark), Privacy/SHA-256 PIN & Sync
const PBrainProfile = (() => {
  const ACCOUNT_SNAPSHOTS_KEY = "pbrain_account_snapshots_v1";
  const DEFAULT_USER_ID = "PB-6BB7-24D5";
  const MAX_RECENT_ITEMS = 25;

  let personalInfoExpanded = true;
  let sessionPinUnlocked = false;
  let sessionPinLockedManually = false;
  let toastTimer = null;
  let initialized = false;
  let lastActiveInteractAt = Date.now();
  let practiceTickerId = null;

  // Compact pure-JS SHA-256 fallback (used only when WebCrypto crypto.subtle is unavailable on non-HTTPS origins)
  function fallbackSha256Hex(ascii) {
    const rightRotate = (v, a) => (v >>> a) | (v << (32 - a));
    const mathPow = Math.pow;
    const maxWord = mathPow(2, 32);
    let result = "";
    const words = [];
    const utf8 = unescape(encodeURIComponent(ascii));
    const asciiBitLength = utf8.length * 8;
    const hash = [];
    const k = [];
    let primeCounter = 0;
    const isComposite = {};
    for (let candidate = 2; primeCounter < 64; candidate++) {
      if (!isComposite[candidate]) {
        for (let i = 0; i < 313; i += candidate) isComposite[i] = candidate;
        hash[primeCounter] = (mathPow(candidate, 0.5) * maxWord) | 0;
        k[primeCounter++] = (mathPow(candidate, 1 / 3) * maxWord) | 0;
      }
    }
    const msg = utf8 + "\x80";
    let padded = msg;
    while ((padded.length % 64) - 56) padded += "\x00";
    for (let i = 0; i < padded.length; i++) {
      const j = padded.charCodeAt(i);
      words[i >> 2] |= j << (((3 - i) % 4) * 8);
    }
    words[words.length] = (asciiBitLength / maxWord) | 0;
    words[words.length] = asciiBitLength | 0;
    for (let j = 0; j < words.length; j += 16) {
      const w = words.slice(j, j + 16);
      const oldHash = hash.slice(0);
      for (let i = 0; i < 64; i++) {
        if (i >= 16) {
          const w15 = w[i - 15], w2 = w[i - 2];
          const s0 = rightRotate(w15, 7) ^ rightRotate(w15, 18) ^ (w15 >>> 3);
          const s1 = rightRotate(w2, 17) ^ rightRotate(w2, 19) ^ (w2 >>> 10);
          w[i] = (w[i - 16] + s0 + w[i - 7] + s1) | 0;
        }
        const a = hash[0], e = hash[4];
        const temp1 = (hash[7] + (rightRotate(e, 6) ^ rightRotate(e, 11) ^ rightRotate(e, 25)) + ((e & hash[5]) ^ (~e & hash[6])) + k[i] + w[i]) | 0;
        const temp2 = ((rightRotate(a, 2) ^ rightRotate(a, 13) ^ rightRotate(a, 22)) + ((a & hash[1]) ^ (a & hash[2]) ^ (hash[1] & hash[2]))) | 0;
        hash.unshift((temp1 + temp2) | 0);
        hash.pop();
        hash[4] = (hash[4] + temp1) | 0;
      }
      for (let i = 0; i < 8; i++) hash[i] = (hash[i] + oldHash[i]) | 0;
    }
    for (let i = 0; i < 8; i++) {
      for (let j = 3; j >= 0; j--) {
        const b = (hash[i] >> (j * 8)) & 255;
        result += (b < 16 ? "0" : "") + b.toString(16);
      }
    }
    return result;
  }

  async function computeSha256(text) {
    try {
      if (typeof crypto !== "undefined" && crypto.subtle && typeof TextEncoder !== "undefined") {
        const buf = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(String(text)));
        return Array.from(new Uint8Array(buf)).map(b => b.toString(16).padStart(2, "0")).join("");
      }
    } catch (_) {}
    return fallbackSha256Hex(String(text));
  }

  async function hashPin(pin) {
    return computeSha256(`pbrain:${String(pin).trim()}`);
  }

  const LEGACY_WEB_BUG_PREFIX = "prac_mcq_bugchallenges_";
  const LEGACY_WEB_OUTPUT_PREFIX = "prac_mcq_outputchallenges_";

  const PBrainXpCalculator = {
    XP_PER_PRACTICE_PROBLEM: 25,
    XP_PER_BUG_HUNTER: 20,
    XP_PER_OUTPUT_MASTER: 15,
    XP_PER_SUCCESSFUL_RUN: 5,
    MAX_RUN_XP_COUNT: 20,

    normalizeId(raw) {
      return raw == null ? "" : String(raw).trim().toLowerCase();
    },

    isBugLegacyId(normalizedId) {
      const s = this.normalizeId(normalizedId);
      if (!s) return false;
      if (s.startsWith(LEGACY_WEB_BUG_PREFIX) || s.startsWith("bug_") || s.startsWith("bh_")) return true;
      return s.startsWith("bug") && s.length > 3 && /^\d+$/.test(s.slice(3));
    },

    isOutputLegacyId(normalizedId) {
      const s = this.normalizeId(normalizedId);
      if (!s) return false;
      if (s.startsWith(LEGACY_WEB_OUTPUT_PREFIX) || s.startsWith("out_") || s.startsWith("om_")) return true;
      return s.startsWith("out") && s.length > 3 && /^\d+$/.test(s.slice(3));
    },

    canonicalBugId(raw) {
      const norm = this.normalizeId(raw);
      if (!norm) return "";
      return norm.startsWith(LEGACY_WEB_BUG_PREFIX) ? norm.slice(LEGACY_WEB_BUG_PREFIX.length) : norm;
    },

    canonicalOutputId(raw) {
      const norm = this.normalizeId(raw);
      if (!norm) return "";
      return norm.startsWith(LEGACY_WEB_OUTPUT_PREFIX) ? norm.slice(LEGACY_WEB_OUTPUT_PREFIX.length) : norm;
    },

    extractLegacyBugIds(solvedPracticeIds) {
      const out = new Set();
      (Array.isArray(solvedPracticeIds) ? solvedPracticeIds : []).forEach(raw => {
        const norm = this.normalizeId(raw);
        if (norm && this.isBugLegacyId(norm)) {
          const canon = this.canonicalBugId(norm);
          if (canon) out.add(canon);
        }
      });
      return Array.from(out);
    },

    extractLegacyOutputIds(solvedPracticeIds) {
      const out = new Set();
      (Array.isArray(solvedPracticeIds) ? solvedPracticeIds : []).forEach(raw => {
        const norm = this.normalizeId(raw);
        if (norm && this.isOutputLegacyId(norm)) {
          const canon = this.canonicalOutputId(norm);
          if (canon) out.add(canon);
        }
      });
      return Array.from(out);
    },

    computeBreakdown(solvedPracticeIds, bugHunterSolvedIds, outputMasterSolvedIds, successfulPrograms) {
      const normPractice = new Set();
      (Array.isArray(solvedPracticeIds) ? solvedPracticeIds : []).forEach(raw => {
        const n = this.normalizeId(raw);
        if (n) normPractice.add(n);
      });
      const purePractice = new Set();
      const uniqueBugs = new Set();
      const uniqueOutputs = new Set();

      normPractice.forEach(id => {
        if (this.isBugLegacyId(id)) {
          const c = this.canonicalBugId(id);
          if (c) uniqueBugs.add(c);
        } else if (this.isOutputLegacyId(id)) {
          const c = this.canonicalOutputId(id);
          if (c) uniqueOutputs.add(c);
        } else {
          purePractice.add(id);
        }
      });

      (Array.isArray(bugHunterSolvedIds) ? bugHunterSolvedIds : []).forEach(raw => {
        const c = this.canonicalBugId(raw);
        if (c) uniqueBugs.add(c);
      });
      (Array.isArray(outputMasterSolvedIds) ? outputMasterSolvedIds : []).forEach(raw => {
        const c = this.canonicalOutputId(raw);
        if (c) uniqueOutputs.add(c);
      });

      const cappedRuns = Math.max(0, Math.min(this.MAX_RUN_XP_COUNT, Math.floor(Number(successfulPrograms) || 0)));
      const practiceXp = purePractice.size * this.XP_PER_PRACTICE_PROBLEM;
      const bugHunterXp = uniqueBugs.size * this.XP_PER_BUG_HUNTER;
      const outputMasterXp = uniqueOutputs.size * this.XP_PER_OUTPUT_MASTER;
      const runXp = cappedRuns * this.XP_PER_SUCCESSFUL_RUN;

      return {
        practiceSolvedCount: purePractice.size,
        bugHunterSolvedCount: uniqueBugs.size,
        outputMasterSolvedCount: uniqueOutputs.size,
        cappedSuccessfulRuns: cappedRuns,
        practiceXp,
        bugHunterXp,
        outputMasterXp,
        runXp,
        totalXp: practiceXp + bugHunterXp + outputMasterXp + runXp
      };
    }
  };

  if (typeof window !== "undefined") {
    window.PBrainXpCalculator = PBrainXpCalculator;
  }

  function createEmptyTelemetry() {
    return {
      totalProgramsExecuted: 0,
      successfulPrograms: 0,
      failedPrograms: 0,
      totalPracticeSeconds: 0,
      perLanguageTotalRuns: {},
      perLanguageSuccessfulRuns: {},
      activeDatesIso: [],
      quizAttemptsCount: 0,
      quizScoreSumPercent: 0,
      solvedPracticeIds: [],
      bugHunterSolvedIds: [],
      outputMasterSolvedIds: [],
      recentActivity: []
    };
  }

  function ensureStateShape() {
    if (typeof appState === "undefined") return null;
    if (!appState.userId || !String(appState.userId).trim()) {
      appState.userId = (typeof PBrainAuth !== "undefined" && PBrainAuth.generateUniqueUserId)
        ? PBrainAuth.generateUniqueUserId()
        : DEFAULT_USER_ID;
    }
    if (!appState.studentName || appState.studentName === "PBrain Student") {
      if (!appState._migratedDefaultName) appState.studentName = appState.studentName || "Pbrain Developer";
    }
    if (appState.studentEmail == null) appState.studentEmail = "student@pbrain.dev";
    if (appState.college == null) appState.college = "";
    if (!appState.degree) appState.degree = "Computer Science & Engineering";
    if (!appState.targetRole) appState.targetRole = "Software & AI Engineer";
    if (!appState.bio) {
      appState.bio = "Building problem-solving fluency across algorithms, systems, and data science.";
    }
    if (!appState.learningGoal) {
      appState.learningGoal = "Learn, practice, and build rock-solid programming logic";
    }
    if (!appState.themeMode) {
      appState.themeMode = appState.darkMode ? "dark" : "system";
    }
    if (!Array.isArray(appState.bookmarkedTrackIds)) appState.bookmarkedTrackIds = [];
    if (!Array.isArray(appState.completedLessonIds)) appState.completedLessonIds = [];
    if (!appState.accountSettings) {
      appState.accountSettings = { autoSaveCodeHistory: true, dailyPracticeReminders: true };
    } else {
      if (typeof appState.accountSettings.autoSaveCodeHistory !== "boolean") appState.accountSettings.autoSaveCodeHistory = true;
      if (typeof appState.accountSettings.dailyPracticeReminders !== "boolean") appState.accountSettings.dailyPracticeReminders = true;
    }
    if (!appState.privacySettings) {
      appState.privacySettings = {
        hideEmailInHeader: false,
        privateActivityMode: false,
        telemetryEnabled: true,
        securityPinEnabled: false,
        securityPinHash: ""
      };
    } else {
      appState.privacySettings = {
        hideEmailInHeader: !!appState.privacySettings.hideEmailInHeader,
        privateActivityMode: !!appState.privacySettings.privateActivityMode,
        telemetryEnabled: appState.privacySettings.telemetryEnabled !== false,
        securityPinEnabled: !!appState.privacySettings.securityPinEnabled,
        securityPinHash: appState.privacySettings.securityPinHash || ""
      };
    }
    const emptyT = createEmptyTelemetry();
    const curT = appState.telemetry || {};
    const solvedPractice = Array.isArray(curT.solvedPracticeIds) ? curT.solvedPracticeIds : [];
    const mergedBugIds = Array.from(new Set([
      ...(Array.isArray(curT.bugHunterSolvedIds) ? curT.bugHunterSolvedIds.map(x => PBrainXpCalculator.canonicalBugId(x)).filter(Boolean) : []),
      ...PBrainXpCalculator.extractLegacyBugIds(solvedPractice)
    ]));
    const mergedOutIds = Array.from(new Set([
      ...(Array.isArray(curT.outputMasterSolvedIds) ? curT.outputMasterSolvedIds.map(x => PBrainXpCalculator.canonicalOutputId(x)).filter(Boolean) : []),
      ...PBrainXpCalculator.extractLegacyOutputIds(solvedPractice)
    ]));
    appState.telemetry = {
      ...emptyT,
      ...curT,
      perLanguageTotalRuns: { ...(curT.perLanguageTotalRuns || {}) },
      perLanguageSuccessfulRuns: { ...(curT.perLanguageSuccessfulRuns || {}) },
      activeDatesIso: Array.isArray(curT.activeDatesIso) ? curT.activeDatesIso : [],
      solvedPracticeIds: solvedPractice,
      bugHunterSolvedIds: mergedBugIds,
      outputMasterSolvedIds: mergedOutIds,
      recentActivity: Array.isArray(curT.recentActivity) ? curT.recentActivity : []
    };

    if (!appState.quizScoresByKey || typeof appState.quizScoresByKey !== "object" || Array.isArray(appState.quizScoresByKey)) {
      appState.quizScoresByKey = {};
    }
    // Preserve prior user quizHistory by migrating unmapped historical entries once without wiping existing data
    if (Array.isArray(appState.quizHistory) && appState.quizHistory.length > 0 && Object.keys(appState.quizScoresByKey).length === 0) {
      for (let i = appState.quizHistory.length - 1; i >= 0; i--) {
        const h = appState.quizHistory[i];
        if (!h || !h.subject) continue;
        const map = resolveQuizMappings(h.subject);
        const key = `${map.targetType}_${map.targetId}`;
        const prev = appState.quizScoresByKey[key];
        const pct = Math.max(0, Math.min(100, Math.round(Number(h.pct) || 0)));
        const corr = Math.max(0, Number(h.score) || 0);
        const tot = Math.max(1, Number(h.total) || 1);
        appState.quizScoresByKey[key] = {
          quizKey: key,
          targetType: map.targetType,
          targetId: map.targetId,
          roadmapPathId: map.roadmapPathId || null,
          title: h.subject,
          correctAnswers: corr,
          totalQuestions: tot,
          latestScorePercent: pct,
          bestScorePercent: Math.max(prev ? prev.bestScorePercent : 0, pct),
          attemptsCount: (prev ? prev.attemptsCount : 0) + 1,
          lastAttemptAtMillis: prev ? prev.lastAttemptAtMillis : Date.now()
        };
      }
    }
    return appState;
  }

  function formatIsoFromDate(d) {
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, "0");
    const day = String(d.getDate()).padStart(2, "0");
    return `${y}-${m}-${day}`;
  }

  function computeStreakDays(activeDatesIso) {
    const valid = Array.isArray(activeDatesIso)
      ? Array.from(new Set(activeDatesIso.filter(s => /^\d{4}-\d{2}-\d{2}$/.test(String(s)))))
      : [];
    if (!valid.length) return 0;
    const dateSet = new Set(valid);
    const cursor = new Date();
    cursor.setHours(12, 0, 0, 0);
    const todayStr = formatIsoFromDate(cursor);
    if (!dateSet.has(todayStr)) {
      cursor.setDate(cursor.getDate() - 1);
      if (!dateSet.has(formatIsoFromDate(cursor))) {
        return 0;
      }
    }
    let streak = 0;
    while (dateSet.has(formatIsoFromDate(cursor))) {
      streak += 1;
      cursor.setDate(cursor.getDate() - 1);
    }
    return streak;
  }

  function resolveQuizMappings(subjectRaw) {
    const s = String(subjectRaw || "").trim().toLowerCase();
    let courseId = "";
    let roadmapPathId = "";

    if (s === "c" || s === "c_programming" || s === "sub_c" || s.includes("c programming")) {
      courseId = "lang_c"; roadmapPathId = "systems_dsa";
    } else if (s === "cpp" || s === "c++" || s === "sub_cpp" || s.includes("c++")) {
      courseId = "lang_cpp"; roadmapPathId = "systems_dsa";
    } else if (s === "html" || s === "css" || s === "javascript" || s === "js" || s === "sub_html_css" || s.includes("html") || s.includes("css") || s.includes("javascript")) {
      courseId = "lang_html_css"; roadmapPathId = "full_stack";
    } else if (s === "java" || s === "sub_java" || s.includes("java")) {
      courseId = "lang_java"; roadmapPathId = "systems_dsa";
    } else if (s === "python" || s === "py" || s === "sub_python" || s.includes("python")) {
      courseId = "lang_python"; roadmapPathId = "ai_engineer";
    } else if (s === "r" || s === "r_programming" || s === "sub_r" || s.includes("r programming")) {
      courseId = "r_programming"; roadmapPathId = "data_scientist";
    } else if (s === "dsa" || s === "data_structures" || s === "sub_dsa" || s.includes("data structures")) {
      courseId = "dsa"; roadmapPathId = "systems_dsa";
    } else if (s === "linux" || s === "sub_linux" || s.includes("linux") || s === "os" || s === "operating_systems" || s === "sub_os" || s.includes("operating system")) {
      courseId = "linux"; roadmapPathId = "systems_dsa";
    } else if (s === "ds" || s === "data_science" || s.includes("data science") || s === "sql" || s === "dbms") {
      courseId = "data_science"; roadmapPathId = "data_scientist";
    } else if (s === "ml" || s === "machine_learning" || s.includes("machine learning")) {
      courseId = "machine_learning"; roadmapPathId = "ai_engineer";
    } else if (s === "ai" || s === "artificial_intelligence" || s === "sub_ai" || s.includes("artificial intelligence")) {
      courseId = "ai"; roadmapPathId = "ai_engineer";
    } else if (s.includes("cyber")) {
      courseId = "cyber_security"; roadmapPathId = "systems_dsa";
    } else if (s === "cn" || s === "computer_networks" || s.includes("computer network") || s === "cf" || s === "cs" || s === "computer_fundamentals" || s.includes("computer fundamental")) {
      roadmapPathId = "systems_dsa";
    } else if (s.includes("full") && s.includes("stack")) {
      roadmapPathId = "full_stack";
    }

    if (courseId) {
      return { targetType: "COURSE", targetId: courseId, roadmapPathId: roadmapPathId || null };
    }
    if (roadmapPathId) {
      return { targetType: "ROADMAP", targetId: roadmapPathId, roadmapPathId };
    }
    const slug = s.replace(/[^a-z0-9]+/g, "_").replace(/^_|_$/g, "") || "all";
    return { targetType: "QUIZ_ZONE", targetId: slug, roadmapPathId: null };
  }

  function recordSavedQuizAttempt({ targetType, targetId, roadmapPathId, title, correctAnswers, totalQuestions, scorePercent, incrementAttempt = true }) {
    ensureStateShape();
    const t = appState.telemetry;
    const today = todayIso();
    if (!t.activeDatesIso.includes(today)) t.activeDatesIso.push(today);

    const safeTotal = Math.max(1, Math.round(Number(totalQuestions) || 1));
    const safeCorrect = Math.max(0, Math.min(safeTotal, Math.round(Number(correctAnswers) || 0)));
    const safePct = Math.max(0, Math.min(100, Math.round(Number(scorePercent) || Math.round((safeCorrect / safeTotal) * 100))));
    const key = `${targetType || "QUIZ_ZONE"}_${targetId || "all"}`;
    const prev = appState.quizScoresByKey[key];

    appState.quizScoresByKey[key] = {
      quizKey: key,
      targetType: targetType || (prev ? prev.targetType : "QUIZ_ZONE"),
      targetId: targetId || (prev ? prev.targetId : "all"),
      roadmapPathId: roadmapPathId || (prev ? prev.roadmapPathId : null),
      title: title || (prev ? prev.title : "Quiz"),
      correctAnswers: safeCorrect,
      totalQuestions: safeTotal,
      latestScorePercent: safePct,
      bestScorePercent: Math.max(prev ? (prev.bestScorePercent || 0) : 0, safePct),
      attemptsCount: incrementAttempt ? ((prev ? prev.attemptsCount : 0) + 1) : Math.max(1, prev ? prev.attemptsCount : 1),
      lastAttemptAtMillis: Date.now()
    };

    if (typeof saveAppState === "function") saveAppState();
    refreshIfVisible();
    if (typeof renderHomeStats === "function") renderHomeStats();
  }

  function todayIso() {
    const d = new Date();
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, "0");
    const day = String(d.getDate()).padStart(2, "0");
    return `${y}-${m}-${day}`;
  }

  function formatDuration(secRaw) {
    const sec = Math.max(0, Math.floor(Number(secRaw) || 0));
    if (sec <= 0) return "0m";
    const hrs = Math.floor(sec / 3600);
    const mins = Math.floor((sec % 3600) / 60);
    const rem = sec % 60;
    if (hrs > 0) return `${hrs}h ${mins}m`;
    if (mins > 0) return `${mins}m ${rem}s`;
    return `${rem}s`;
  }

  function formatRelativeTime(ts) {
    if (!ts) return "Just now";
    const diffSec = Math.max(0, Math.floor((Date.now() - ts) / 1000));
    if (diffSec < 60) return "Just now";
    if (diffSec < 3600) return `${Math.floor(diffSec / 60)}m ago`;
    if (diffSec < 86400) return `${Math.floor(diffSec / 3600)}h ago`;
    return `${Math.floor(diffSec / 86400)}d ago`;
  }

  function getInitials(name) {
    const parts = String(name || "PBrain Developer").trim().split(/\s+/).filter(Boolean);
    if (!parts.length) return "PD";
    if (parts.length === 1) return parts[0].slice(0, 2).toUpperCase();
    return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase();
  }

  function maskEmailForPrivacy(email) {
    const s = String(email || "").trim();
    const at = s.indexOf("@");
    if (at <= 1) {
      const dom = at >= 0 ? s.slice(at) : "";
      return `••••${dom}`;
    }
    return `${s.slice(0, 2)}••••${s.slice(at)}`;
  }

  function showToast(msg) {
    const el = document.getElementById("profileToastBanner");
    if (!el || !msg) return;
    el.textContent = msg;
    el.style.display = "block";
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => { el.style.display = "none"; }, 2800);
  }

  // Persist account-keyed snapshots safely using Firebase UID first or explicit non-default email (never shared PB-6BB7-24D5)
  function saveAccountSnapshot() {
    ensureStateShape();
    if (!appState) return;
    if (typeof PBrainAuth !== "undefined" && PBrainAuth.saveSafeAccountSnapshot) {
      PBrainAuth.saveSafeAccountSnapshot(appState.firebaseUid);
      return;
    }
    try {
      const emailKey = String(appState.studentEmail || "").trim().toLowerCase();
      if (!emailKey || emailKey === "student@pbrain.dev") return;
      const raw = localStorage.getItem(ACCOUNT_SNAPSHOTS_KEY);
      const map = raw ? JSON.parse(raw) : {};
      map[`email:${emailKey}`] = {
        userId: appState.userId,
        studentName: appState.studentName,
        studentEmail: appState.studentEmail,
        college: appState.college,
        degree: appState.degree,
        targetRole: appState.targetRole,
        bio: appState.bio,
        learningGoal: appState.learningGoal,
        avatarDataUrl: appState.avatarDataUrl || null,
        updatedAt: Date.now()
      };
      localStorage.setItem(ACCOUNT_SNAPSHOTS_KEY, JSON.stringify(map));
    } catch (_) {}
  }

  function restoreAccountSnapshotIfMatches(email, userId) {
    if (typeof PBrainAuth !== "undefined" && PBrainAuth.restoreSafeAccountSnapshot) {
      return PBrainAuth.restoreSafeAccountSnapshot(appState && appState.firebaseUid ? appState.firebaseUid : null, email);
    }
    try {
      const raw = localStorage.getItem(ACCOUNT_SNAPSHOTS_KEY);
      if (!raw) return false;
      const map = JSON.parse(raw);
      const eKey = email && email !== "student@pbrain.dev" ? `email:${String(email).trim().toLowerCase()}` : "";
      const snap = (eKey && map[eKey]) || null;
      if (!snap) return false;
      const safeSnapAvatar = sanitizeAvatarDataUrl(snap.avatarDataUrl);
      if (safeSnapAvatar) appState.avatarDataUrl = safeSnapAvatar;
      if (snap.userId && snap.userId !== DEFAULT_USER_ID && typeof snap.userId === "string" && snap.userId.length <= 32) appState.userId = snap.userId;
      if (snap.college && typeof snap.college === "string") appState.college = snap.college.slice(0, 160);
      if (snap.degree && typeof snap.degree === "string") appState.degree = snap.degree.slice(0, 120);
      if (snap.targetRole && typeof snap.targetRole === "string") appState.targetRole = snap.targetRole.slice(0, 120);
      if (snap.bio && typeof snap.bio === "string") appState.bio = snap.bio.slice(0, 500);
      if (snap.learningGoal && typeof snap.learningGoal === "string") appState.learningGoal = snap.learningGoal.slice(0, 300);
      return true;
    } catch (_) { return false; }
  }

  // Theme management: system | light | dark
  function resolveDarkTheme(mode) {
    if (mode === "dark") return true;
    if (mode === "light") return false;
    try {
      return !!(window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches);
    } catch (_) { return false; }
  }

  function applyThemeMode(mode, shouldSave = true) {
    ensureStateShape();
    const valid = mode === "dark" || mode === "light" || mode === "system" ? mode : "system";
    appState.themeMode = valid;
    appState.darkMode = resolveDarkTheme(valid);
    if (typeof document !== "undefined" && document.body) {
      document.body.classList.toggle("dark", !!appState.darkMode);
    }
    if (shouldSave && typeof saveAppState === "function") saveAppState();
    renderThemeSelectors();
  }

  function cycleThemeMode() {
    ensureStateShape();
    const cur = appState.themeMode || "system";
    const next = cur === "system" ? "light" : cur === "light" ? "dark" : "system";
    applyThemeMode(next, true);
    showToast(`Theme set to ${next.charAt(0).toUpperCase() + next.slice(1)}`);
  }

  function normalizeLangKey(raw) {
    const s = String(raw || "").trim().toLowerCase();
    if (!s) return "python";
    if (s === "c++" || s === "cpp") return "cpp";
    if (s === "c_programming" || s === "c") return "c";
    if (s.includes("python") || s.includes("artificial_intelligence") || s.includes("machine_learning") || s.includes("data_science")) return "python";
    if (s.includes("java") && !s.includes("script")) return "java";
    if (s.includes("javascript") || s === "js") return "javascript";
    if (s === "css") return "css";
    if (s.includes("html")) return "html";
    if (s === "r_programming" || s === "r") return "r";
    if (s === "sql") return "sql";
    if (s === "dbms") return "dbms";
    if (s.includes("data_structures") || s === "dsa" || s.includes("computer_fundamentals")) return "dsa";
    if (s.includes("kotlin")) return "kotlin";
    if (s.includes("linux") || s.includes("bash") || s.includes("shell")) return "bash";
    if (s.includes("csharp") || s === "c#") return "csharp";
    if (s === "go") return "go";
    if (s === "ruby") return "ruby";
    if (s === "php") return "php";
    return s;
  }

  function langDisplayName(id) {
    const map = {
      c: "C", cpp: "C++", java: "Java", python: "Python", html: "HTML", css: "CSS",
      r: "R Programming", sql: "SQL", dbms: "DBMS", dsa: "DSA", javascript: "JavaScript",
      kotlin: "Kotlin", bash: "Linux / Bash", csharp: "C#", go: "Go", ruby: "Ruby", php: "PHP", quiz: "Quiz"
    };
    return map[id] || id.toUpperCase();
  }

  function pushRecentActivity(entry) {
    ensureStateShape();
    const shouldSaveHistory = appState.accountSettings.autoSaveCodeHistory && !appState.privacySettings.privateActivityMode;
    if (!shouldSaveHistory) return;
    appState.telemetry.recentActivity = [entry, ...appState.telemetry.recentActivity].slice(0, MAX_RECENT_ITEMS);
  }

  // Real Telemetry Hooks
  function recordCodeExecution(langId, code, res, titleOverride) {
    ensureStateShape();
    if (!appState.privacySettings.telemetryEnabled) return;

    const resolvedLang = normalizeLangKey(langId || appState.defaultLang);
    const t = appState.telemetry;
    const today = todayIso();
    const parsedTime = res && res.time ? parseFloat(String(res.time).replace(/[^\d.]/g, "")) : NaN;
    const addedSec = (!isNaN(parsedTime) && parsedTime >= 1) ? Math.min(300, Math.round(parsedTime)) : 5;
    const isSuccess = !!(res && res.success);

    t.totalProgramsExecuted += 1;
    if (isSuccess) t.successfulPrograms += 1;
    else t.failedPrograms += 1;
    t.totalPracticeSeconds += addedSec;
    if (!t.activeDatesIso.includes(today)) t.activeDatesIso.push(today);

    t.perLanguageTotalRuns[resolvedLang] = (t.perLanguageTotalRuns[resolvedLang] || 0) + 1;
    if (isSuccess) {
      t.perLanguageSuccessfulRuns[resolvedLang] = (t.perLanguageSuccessfulRuns[resolvedLang] || 0) + 1;
    }

    // If HTML program contains CSS rules or <style>, credit CSS skill too
    if (resolvedLang === "html" && /(<style\b|style=|@media|\{[^}]*:[^}]*\})/i.test(code || "")) {
      t.perLanguageTotalRuns.css = (t.perLanguageTotalRuns.css || 0) + 1;
      if (isSuccess) t.perLanguageSuccessfulRuns.css = (t.perLanguageSuccessfulRuns.css || 0) + 1;
    }

    const firstLine = String(code || "")
      .split(/\r?\n/)
      .map(s => s.trim())
      .find(s => s && !s.startsWith("#") && !s.startsWith("//") && !s.startsWith("/*")) || `${langDisplayName(resolvedLang)} Program`;
    const title = titleOverride || `${langDisplayName(resolvedLang)}: ${firstLine.slice(0, 42)}`;

    pushRecentActivity({
      id: `exec_${Date.now()}_${t.totalProgramsExecuted}`,
      title,
      languageId: resolvedLang,
      languageLabel: langDisplayName(resolvedLang),
      status: isSuccess ? "SUCCESS" : "FAILED",
      durationSeconds: res && res.time ? res.time : `${addedSec}s`,
      detail: isSuccess ? (res.provider || "Accepted") : ((res && (res.compileError || res.runtimeError)) ? "Error" : "Failed"),
      timestampMillis: Date.now()
    });

    if (typeof saveAppState === "function") saveAppState();
    refreshIfVisible();
  }

  function recordPracticeSolved(problemId, title, langId) {
    ensureStateShape();
    if (!appState.privacySettings.telemetryEnabled) return;
    const t = appState.telemetry;
    const today = todayIso();
    const resolvedLang = normalizeLangKey(langId || "dsa");
    if (!t.solvedPracticeIds.includes(problemId)) {
      t.solvedPracticeIds.push(problemId);
      t.perLanguageSuccessfulRuns[resolvedLang] = (t.perLanguageSuccessfulRuns[resolvedLang] || 0) + 1;
      t.perLanguageTotalRuns[resolvedLang] = (t.perLanguageTotalRuns[resolvedLang] || 0) + 1;
    }
    if (!t.activeDatesIso.includes(today)) t.activeDatesIso.push(today);
    pushRecentActivity({
      id: `solve_${problemId}_${Date.now()}`,
      title: `Solved: ${title}`,
      languageId: resolvedLang,
      languageLabel: langDisplayName(resolvedLang),
      status: "PRACTICED",
      durationSeconds: null,
      detail: "Practice challenge accepted",
      timestampMillis: Date.now()
    });
    if (typeof saveAppState === "function") saveAppState();
    refreshIfVisible();
  }

  function recordBugHunterSolved(challengeId, title, langId, modeLabel) {
    ensureStateShape();
    if (!appState.privacySettings.telemetryEnabled) return false;
    const canonId = PBrainXpCalculator.canonicalBugId(challengeId);
    if (!canonId) return false;
    const t = appState.telemetry;
    const today = todayIso();
    const resolvedLang = normalizeLangKey(langId || "python");
    const alreadySolved = t.bugHunterSolvedIds.some(id => PBrainXpCalculator.canonicalBugId(id) === canonId) ||
      t.solvedPracticeIds.some(id => PBrainXpCalculator.isBugLegacyId(PBrainXpCalculator.normalizeId(id)) && PBrainXpCalculator.canonicalBugId(id) === canonId);
    if (!t.bugHunterSolvedIds.includes(canonId)) {
      t.bugHunterSolvedIds.push(canonId);
    }
    if (!t.activeDatesIso.includes(today)) t.activeDatesIso.push(today);
    if (!alreadySolved) {
      pushRecentActivity({
        id: `bh_${canonId}_${Date.now()}`,
        title: `Bug Hunter: ${title}`,
        languageId: resolvedLang,
        languageLabel: langDisplayName(resolvedLang),
        status: "COMPLETED",
        durationSeconds: null,
        detail: `${modeLabel || "Debugged"} (+${PBrainXpCalculator.XP_PER_BUG_HUNTER} XP)`,
        timestampMillis: Date.now()
      });
    }
    if (typeof saveAppState === "function") saveAppState();
    refreshIfVisible();
    if (typeof renderHomeStats === "function") renderHomeStats();
    return !alreadySolved;
  }

  function recordOutputMasterSolved(challengeId, title, langId) {
    ensureStateShape();
    if (!appState.privacySettings.telemetryEnabled) return false;
    const canonId = PBrainXpCalculator.canonicalOutputId(challengeId);
    if (!canonId) return false;
    const t = appState.telemetry;
    const today = todayIso();
    const resolvedLang = normalizeLangKey(langId || "python");
    const alreadySolved = t.outputMasterSolvedIds.some(id => PBrainXpCalculator.canonicalOutputId(id) === canonId) ||
      t.solvedPracticeIds.some(id => PBrainXpCalculator.isOutputLegacyId(PBrainXpCalculator.normalizeId(id)) && PBrainXpCalculator.canonicalOutputId(id) === canonId);
    if (!t.outputMasterSolvedIds.includes(canonId)) {
      t.outputMasterSolvedIds.push(canonId);
    }
    if (!t.activeDatesIso.includes(today)) t.activeDatesIso.push(today);
    if (!alreadySolved) {
      pushRecentActivity({
        id: `om_${canonId}_${Date.now()}`,
        title: `Output Master: ${title}`,
        languageId: resolvedLang,
        languageLabel: langDisplayName(resolvedLang),
        status: "COMPLETED",
        durationSeconds: null,
        detail: `Prediction verified (+${PBrainXpCalculator.XP_PER_OUTPUT_MASTER} XP)`,
        timestampMillis: Date.now()
      });
    }
    if (typeof saveAppState === "function") saveAppState();
    refreshIfVisible();
    if (typeof renderHomeStats === "function") renderHomeStats();
    return !alreadySolved;
  }

  function computeXpBreakdown(telemetryOverride) {
    ensureStateShape();
    const t = telemetryOverride || appState.telemetry || createEmptyTelemetry();
    return PBrainXpCalculator.computeBreakdown(
      t.solvedPracticeIds,
      t.bugHunterSolvedIds,
      t.outputMasterSolvedIds,
      t.successfulPrograms
    );
  }

  function recordQuizCompleted(title, pct, subjectHint) {
    ensureStateShape();
    if (!appState.privacySettings.telemetryEnabled) return;
    const t = appState.telemetry;
    const clamped = Math.max(0, Math.min(100, Math.round(Number(pct) || 0)));
    const today = todayIso();
    t.quizAttemptsCount += 1;
    t.quizScoreSumPercent += clamped;
    if (!t.activeDatesIso.includes(today)) t.activeDatesIso.push(today);

    const hintKey = subjectHint && subjectHint !== "all" ? normalizeLangKey(subjectHint) : "";
    if (hintKey) {
      t.perLanguageTotalRuns[hintKey] = (t.perLanguageTotalRuns[hintKey] || 0) + 1;
      if (clamped >= 50) {
        t.perLanguageSuccessfulRuns[hintKey] = (t.perLanguageSuccessfulRuns[hintKey] || 0) + 1;
      }
    }

    pushRecentActivity({
      id: `quiz_${Date.now()}`,
      title: `${title} (${clamped}%)`,
      languageId: hintKey || "quiz",
      languageLabel: hintKey ? langDisplayName(hintKey) : "Quiz",
      status: "COMPLETED",
      durationSeconds: null,
      detail: "Quiz score recorded",
      timestampMillis: Date.now()
    });
    if (typeof saveAppState === "function") saveAppState();
    refreshIfVisible();
  }

  function recordTrackRunSkill(langId, title, status = "PRACTICED") {
    ensureStateShape();
    if (!appState.privacySettings.telemetryEnabled) return;
    const t = appState.telemetry;
    const key = normalizeLangKey(langId);
    const today = todayIso();
    t.totalProgramsExecuted += 1;
    t.successfulPrograms += 1;
    t.totalPracticeSeconds += 10;
    t.perLanguageTotalRuns[key] = (t.perLanguageTotalRuns[key] || 0) + 1;
    t.perLanguageSuccessfulRuns[key] = (t.perLanguageSuccessfulRuns[key] || 0) + 1;
    if (!t.activeDatesIso.includes(today)) t.activeDatesIso.push(today);
    pushRecentActivity({
      id: `act_${Date.now()}`,
      title,
      languageId: key,
      languageLabel: langDisplayName(key),
      status,
      durationSeconds: "10s",
      detail: "Visual Lab executed",
      timestampMillis: Date.now()
    });
    if (typeof saveAppState === "function") saveAppState();
    refreshIfVisible();
  }

  function toggleBookmark(trackId) {
    ensureStateShape();
    if (!trackId) return false;
    const list = appState.bookmarkedTrackIds;
    const idx = list.indexOf(trackId);
    if (idx >= 0) {
      list.splice(idx, 1);
      showToast("Removed from Bookmarked Tracks");
    } else {
      list.push(trackId);
      const tr = (typeof TRACKS !== "undefined" ? TRACKS : []).find(x => x.id === trackId);
      showToast(`Bookmarked ${tr ? tr.title : trackId}`);
    }
    if (typeof saveAppState === "function") saveAppState();
    refreshIfVisible();
    if (typeof renderLearnPage === "function") renderLearnPage();
    return list.includes(trackId);
  }

  // Exact display stat resolution (Sample Preview only when ZERO live activity exists)
  function resolveDisplayStats() {
    ensureStateShape();
    const t = appState.telemetry;
    const cDone = (appState.completedTrackIds || []).length;
    const dSolved = (appState.solvedDsaNumbers || []).length;
    const gDone = (appState.ranAlgoIds || []).length;
    const mDone = (appState.completedMissions || []).length;
    const rDone = (appState.completedMilestones || []).length;
    const totalSolved = new Set([...(t.solvedPracticeIds || []), ...(appState.solvedDsaNumbers || []).map(n => `dsa_${n}`)]).size;

    const hasLive = t.totalProgramsExecuted > 0 ||
      t.totalPracticeSeconds > 0 ||
      totalSolved > 0 ||
      t.quizAttemptsCount > 0 ||
      cDone > 0 ||
      (appState.completedLessonIds || []).length > 0 ||
      gDone > 0 ||
      mDone > 0 ||
      rDone > 0;

    if (!hasLive) {
      return {
        isSamplePreview: true,
        programsExecuted: 18,
        successfulPrograms: 16,
        failedPrograms: 2,
        practiceTimeLabel: "4h 20m",
        passRatePct: 89,
        passRateLabel: "89% (16/18 Sample)",
        activeDays: 7,
        solvedCount: 14,
        completedCoursesCount: 4,
        quizAvgPercent: 88
      };
    }

    const total = t.totalProgramsExecuted;
    const succ = t.successfulPrograms;
    const passRatePct = total > 0 ? Math.min(100, Math.round((succ / total) * 100)) : 0;
    const passRateLabel = total > 0 ? `${passRatePct}% (${succ}/${total})` : "0% (No runs yet)";
    const quizAvg = t.quizAttemptsCount > 0
      ? Math.min(100, Math.round(t.quizScoreSumPercent / t.quizAttemptsCount))
      : ((appState.quizHistory && appState.quizHistory.length)
        ? Math.round(appState.quizHistory.reduce((s, x) => s + x.pct, 0) / appState.quizHistory.length)
        : 0);

    return {
      isSamplePreview: false,
      programsExecuted: total,
      successfulPrograms: succ,
      failedPrograms: t.failedPrograms,
      practiceTimeLabel: formatDuration(t.totalPracticeSeconds),
      passRatePct,
      passRateLabel,
      activeDays: Math.max(t.activeDatesIso.length, hasLive ? 1 : 0),
      solvedCount: totalSolved,
      completedCoursesCount: cDone,
      quizAvgPercent: quizAvg
    };
  }

  function computeLanguageSkills() {
    ensureStateShape();
    const t = appState.telemetry;
    const doneSet = new Set(appState.completedTrackIds || []);
    const dsaCount = (appState.solvedDsaNumbers || []).length + (appState.ranAlgoIds || []).length;

    const skillDefs = [
      { id: "c", name: "C", trackId: "lang_c", color: "#4f46e5", action: () => openTrackInLearn("lang_c") },
      { id: "cpp", name: "C++", trackId: "lang_cpp", color: "#7c3aed", action: () => openTrackInLearn("lang_cpp") },
      { id: "java", name: "Java", trackId: "lang_java", color: "#d97706", action: () => openTrackInLearn("lang_java") },
      { id: "python", name: "Python", trackId: "lang_python", color: "#2563eb", action: () => openTrackInLearn("lang_python") },
      { id: "html", name: "HTML", trackId: "lang_html_css", color: "#e11d48", action: () => openTrackInLearn("lang_html_css") },
      { id: "css", name: "CSS", trackId: "lang_html_css", color: "#0284c7", action: () => openTrackInLearn("lang_html_css", null, "CSS") },
      { id: "r", name: "R Programming", trackId: "r_programming", color: "#059669", action: () => openTrackInLearn("r_programming") },
      { id: "sql", name: "SQL", trackId: "data_science", color: "#0f766e", action: () => openCampusInterviewCategory("sql", "all") },
      { id: "dbms", name: "DBMS", trackId: null, color: "#6366f1", action: () => openCampusInterviewCategory("dbms", "all") },
      { id: "dsa", name: "DSA", trackId: "dsa", color: "#0d9488", action: () => navigateTo("dsa") },
      { id: "javascript", name: "JavaScript", trackId: null, color: "#eab308", action: () => openCompilerWithCode("javascript", COMPILER_TEMPLATES.javascript.presets[0].code) },
      { id: "bash", name: "Linux / Bash", trackId: "linux", color: "#334155", action: () => navigateTo("linux-terminal") }
    ];

    return skillDefs.map(def => {
      const baseRuns = t.perLanguageTotalRuns[def.id] || 0;
      const baseSucc = t.perLanguageSuccessfulRuns[def.id] || 0;
      const extraSolved = def.id === "dsa" ? dsaCount : def.id === "bash" ? (appState.completedMissions || []).length : 0;
      const runs = baseRuns + extraSolved;
      const succ = baseSucc + extraSolved;
      const completedCourse = def.trackId && doneSet.has(def.trackId) ? 1 : 0;
      const fraction = Math.max(0, Math.min(1, (succ * 0.10) + (runs * 0.02) + (completedCourse * 0.25)));
      const level = fraction >= 0.8 ? "Proficient" : fraction >= 0.45 ? "Intermediate" : (runs > 0 || completedCourse > 0) ? "Practicing" : "Not started";
      return {
        ...def,
        runsCount: runs,
        successfulRuns: succ,
        pct: Math.round(fraction * 100),
        level
      };
    });
  }

  function computeAchievements(skills) {
    ensureStateShape();
    const t = appState.telemetry;
    const stats = resolveDisplayStats();
    const activeLanguages = skills.filter(s => s.successfulRuns > 0).length;
    const cDone = (appState.completedTrackIds || []).length;
    const solvedTotal = stats.isSamplePreview ? 0 : stats.solvedCount;
    const missionsDone = (appState.completedMissions || []).length;

    return [
      { id: "first_run", title: "First Execution", desc: "Run your first program cleanly", unlocked: t.successfulPrograms >= 1, progress: `${Math.min(1, t.successfulPrograms)}/1` },
      { id: "code_runner_10", title: "Compiler Veteran", desc: "Execute 10 programs across tracks", unlocked: t.totalProgramsExecuted >= 10, progress: `${Math.min(10, t.totalProgramsExecuted)}/10` },
      { id: "polyglot_3", title: "Polyglot Coder", desc: "Succeed in 3+ programming tracks", unlocked: activeLanguages >= 3, progress: `${Math.min(3, activeLanguages)}/3` },
      { id: "problem_solver_5", title: "Problem Solver", desc: "Solve 5 DSA or coding challenges", unlocked: solvedTotal >= 5, progress: `${Math.min(5, solvedTotal)}/5` },
      { id: "quiz_master", title: "Quiz Explorer", desc: "Complete 1+ technical quiz", unlocked: t.quizAttemptsCount >= 1, progress: `${Math.min(1, t.quizAttemptsCount)}/1` },
      { id: "course_finisher", title: "Track Finisher", desc: "Complete a structured course", unlocked: cDone >= 1, progress: `${Math.min(1, cDone)}/1` },
      { id: "linux_operator", title: "Shell Operator", desc: "Complete 3+ Linux CLI missions", unlocked: missionsDone >= 3, progress: `${Math.min(3, missionsDone)}/3` },
      { id: "milestone_builder", title: "Roadmap Builder", desc: "Complete 2+ Career Roadmap milestones", unlocked: (appState.completedMilestones || []).length >= 2, progress: `${Math.min(2, (appState.completedMilestones || []).length)}/2` }
    ];
  }

  const ALLOWED_AVATAR_MIMES = new Set(["image/jpeg", "image/png", "image/webp"]);
  const MAX_AVATAR_FILE_BYTES = 5 * 1024 * 1024;
  const MAX_AVATAR_DATA_URL_CHARS = 220000;
  const MAX_AVATAR_DECODED_BYTES = 165000;

  function sanitizeAvatarDataUrl(raw) {
    if (typeof raw !== "string") return null;
    const val = raw.trim();
    if (!val || val.length > MAX_AVATAR_DATA_URL_CHARS) return null;
    const m = val.match(/^data:image\/(jpeg|png|webp);base64,([A-Za-z0-9+/=]+)$/);
    if (!m) return null;
    const kind = m[1];
    const b64 = m[2];
    const pad = b64.endsWith("==") ? 2 : (b64.endsWith("=") ? 1 : 0);
    const byteLen = Math.max(0, Math.floor((b64.length * 3) / 4) - pad);
    if (byteLen <= 0 || byteLen > MAX_AVATAR_DECODED_BYTES) return null;
    try {
      const head = atob(b64.slice(0, 24));
      if (kind === "jpeg") {
        if (head.length < 3 || head.charCodeAt(0) !== 0xFF || head.charCodeAt(1) !== 0xD8 || head.charCodeAt(2) !== 0xFF) return null;
      } else if (kind === "png") {
        if (head.length < 8 || head.charCodeAt(0) !== 0x89 || head.slice(1, 4) !== "PNG") return null;
      } else if (kind === "webp") {
        if (head.length < 12 || head.slice(0, 4) !== "RIFF" || head.slice(8, 12) !== "WEBP") return null;
      } else {
        return null;
      }
    } catch (_) {
      return null;
    }
    return `data:image/${kind};base64,${b64}`;
  }

  // Avatar Upload & Compression (Max 256x256 JPEG data URL validated for MIME, size, and magic bytes)
  function processAvatarFile(file) {
    if (!file) return;
    if (!ALLOWED_AVATAR_MIMES.has(String(file.type || "").toLowerCase())) {
      showToast("Please select a valid JPEG, PNG, or WebP image.");
      return;
    }
    if (typeof file.size === "number" && file.size > MAX_AVATAR_FILE_BYTES) {
      showToast("Image must be 5 MB or smaller before compression.");
      return;
    }
    const reader = new FileReader();
    reader.onload = () => {
      const rawUrl = reader.result;
      if (typeof rawUrl !== "string") return;
      if (!sanitizeAvatarDataUrl(rawUrl) && typeof Image === "undefined") {
        showToast("Selected image exceeds safe avatar limits or is invalid.");
        return;
      }
      if (typeof Image === "undefined" || typeof document === "undefined") {
        saveAvatarDataUrl(rawUrl);
        return;
      }
      const img = new Image();
      img.onload = () => {
        try {
          const canvas = document.createElement("canvas");
          const size = Math.max(1, Math.min(img.width, img.height));
          const sx = Math.max(0, Math.floor((img.width - size) / 2));
          const sy = Math.max(0, Math.floor((img.height - size) / 2));
          const target = 256;
          canvas.width = target;
          canvas.height = target;
          const ctx = canvas.getContext("2d");
          ctx.drawImage(img, sx, sy, size, size, 0, 0, target, target);
          let compressed = "";
          for (const quality of [0.84, 0.68, 0.52]) {
            const candidate = canvas.toDataURL("image/jpeg", quality);
            const safeCandidate = sanitizeAvatarDataUrl(candidate);
            if (safeCandidate) { compressed = safeCandidate; break; }
          }
          if (!compressed) {
            showToast("Compressed photo is still too large. Please pick a simpler image.");
            return;
          }
          saveAvatarDataUrl(compressed);
        } catch (_) {
          showToast("Could not safely process selected image.");
        }
      };
      img.onerror = () => showToast("Could not load selected image.");
      img.src = rawUrl;
    };
    reader.readAsDataURL(file);
  }

  function isProfileLockedOrSignedOut() {
    if (typeof appState === "undefined") return true;
    const isFb = typeof PBrainAuth !== "undefined" && PBrainAuth.isConfigured && PBrainAuth.isConfigured();
    const isAuth = isFb
      ? !!(PBrainAuth.getCurrentUser && PBrainAuth.getCurrentUser())
      : (appState.isLoggedIn === true && appState.authMode === "local" && !appState.firebaseUid);
    if (!isAuth) return true;
    if (appState.privacySettings && appState.privacySettings.securityPinEnabled && sessionPinLockedManually && !sessionPinUnlocked) {
      return true;
    }
    return false;
  }

  function sanitizeControlChars(raw) {
    return String(raw == null ? "" : raw).replace(/[\u0000-\u001F\u007F]/g, "").trim();
  }

  function validateProfileFields(fields, options = {}) {
    const isFirebase = !!options.isFirebase;
    const name = sanitizeControlChars(fields.name);
    const email = sanitizeControlChars(fields.email);
    const userId = sanitizeControlChars(fields.userId).toUpperCase();
    const college = sanitizeControlChars(fields.college);
    const degree = sanitizeControlChars(fields.degree);
    const targetRole = sanitizeControlChars(fields.targetRole);
    const bio = String(fields.bio == null ? "" : fields.bio).replace(/[\u0000-\u0008\u000B\u000C\u000E-\u001F\u007F]/g, "").trim();
    const learningGoal = sanitizeControlChars(fields.learningGoal);

    if (name.length < 2 || name.length > 80) {
      return { ok: false, error: "Full name must be between 2 and 80 characters." };
    }
    if (!isFirebase && email) {
      if (email.length > 160 || !/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(email)) {
        return { ok: false, error: "Please enter a valid email address." };
      }
    }
    if (userId && (userId.length < 4 || userId.length > 32 || !/^[A-Z0-9-]+$/.test(userId))) {
      return { ok: false, error: "Developer ID must be 4–32 characters using only letters, numbers, and hyphens." };
    }
    if (college.length > 160) return { ok: false, error: "College / Organization must be 160 characters or fewer." };
    if (degree.length > 120) return { ok: false, error: "Degree / Track must be 120 characters or fewer." };
    if (targetRole.length > 120) return { ok: false, error: "Target Role must be 120 characters or fewer." };
    if (bio.length > 500) return { ok: false, error: "Developer bio must be 500 characters or fewer." };
    if (learningGoal.length > 300) return { ok: false, error: "Learning goal must be 300 characters or fewer." };

    return {
      ok: true,
      sanitized: { name, email, userId, college, degree, targetRole, bio, learningGoal }
    };
  }

  function saveAvatarDataUrl(dataUrl) {
    ensureStateShape();
    if (isProfileLockedOrSignedOut()) {
      showToast("Sign in and unlock your profile before changing the photo.");
      return false;
    }
    if (dataUrl === null || dataUrl === undefined || dataUrl === "") {
      appState.avatarDataUrl = null;
    } else {
      const safe = sanitizeAvatarDataUrl(dataUrl);
      if (!safe) {
        showToast("Rejected invalid or oversized avatar image (allowed: JPEG/PNG/WebP ≤ 220 KB).");
        return false;
      }
      appState.avatarDataUrl = safe;
    }
    if (typeof saveAppState === "function") saveAppState();
    saveAccountSnapshot();
    render();
    syncEditModalAvatarPreview();
    showToast(appState.avatarDataUrl ? "Profile photo updated and saved" : "Profile photo removed");
    return true;
  }

  function syncEditModalAvatarPreview() {
    const img = document.getElementById("editModalAvatarImg");
    const ini = document.getElementById("editModalAvatarInitials");
    const remBtn = document.getElementById("editModalRemovePhotoBtn");
    if (!img || !ini) return;
    const safeUrl = sanitizeAvatarDataUrl(appState.avatarDataUrl);
    if (appState.avatarDataUrl && !safeUrl) appState.avatarDataUrl = null;
    const hasPhoto = !!safeUrl;
    img.style.display = hasPhoto ? "block" : "none";
    if (hasPhoto) img.src = safeUrl;
    else img.removeAttribute("src");
    ini.style.display = hasPhoto ? "none" : "block";
    ini.textContent = getInitials(appState.studentName);
    if (remBtn) remBtn.style.display = hasPhoto ? "inline-flex" : "none";
  }

  function renderThemeSelectors() {
    ensureStateShape();
    const cur = appState.themeMode || "system";
    const opts = [
      { id: "system", label: "System", icon: "🌗" },
      { id: "light", label: "Light", icon: "☀️" },
      { id: "dark", label: "Dark", icon: "🌙" }
    ];
    const html = opts.map(o =>
      `<button class="theme-mode-btn ${cur === o.id ? "active" : ""}" onclick="PBrainProfile.setThemeMode('${o.id}')" type="button">
        <span style="font-size:1.1rem;">${o.icon}</span><span>${o.label}</span>
      </button>`
    ).join("");
    ["profileThemeSelector", "signedOutThemeSelector", "loginThemeSelector", "signupThemeSelector", "forgotThemeSelector"].forEach(id => {
      const host = document.getElementById(id);
      if (host) host.innerHTML = html;
    });
  }

  let verifyCooldownUntil = 0;

  function renderAccountSecurity() {
    const fbConfigured = typeof PBrainAuth !== "undefined" && PBrainAuth.isConfigured && PBrainAuth.isConfigured();
    const fbUser = fbConfigured && PBrainAuth.getCurrentUser ? PBrainAuth.getCurrentUser() : null;
    const localNotice = document.getElementById("accountSecurityLocalNotice");
    const fbPanel = document.getElementById("accountSecurityFirebasePanel");
    const modeSub = document.getElementById("profileSessionModeSub");

    if (fbUser) {
      if (localNotice) localNotice.style.display = "none";
      if (fbPanel) fbPanel.style.display = "flex";
      if (modeSub) modeSub.textContent = "Signed in with Firebase Authentication. Signing out clears active session data from memory while keeping your UID snapshot isolated.";
      const verified = typeof PBrainAuth.isEmailVerified === "function" ? PBrainAuth.isEmailVerified(fbUser) : !!fbUser.emailVerified;
      const badge = document.getElementById("emailVerifyBadge");
      const sub = document.getElementById("emailVerifySub");
      const resendBtn = document.getElementById("resendVerifyEmailBtn");
      if (badge) {
        badge.textContent = verified ? "✓ Verified" : "Not Verified";
        badge.className = `acct-status-badge ${verified ? "verified" : "unverified"}`;
      }
      if (sub) {
        sub.textContent = verified
          ? `Your email (${fbUser.email || ""}) is verified.`
          : `Please verify ${fbUser.email || "your email address"} to protect account recovery.`;
      }
      if (resendBtn) {
        resendBtn.style.display = verified ? "none" : "inline-flex";
      }
      const hasPw = typeof PBrainAuth.hasPasswordProvider === "function" ? PBrainAuth.hasPasswordProvider(fbUser) : true;
      const pwSub = document.getElementById("passwordProviderSub");
      const pwBtn = document.getElementById("openChangePasswordBtn");
      if (pwSub) {
        pwSub.textContent = hasPw
          ? "Update your account password (requires current password)"
          : "Managed by your Google account — password changes are handled in Google settings.";
      }
      if (pwBtn) {
        pwBtn.disabled = !hasPw;
        pwBtn.style.display = hasPw ? "inline-flex" : "none";
      }
    } else {
      if (localNotice) localNotice.style.display = "block";
      if (fbPanel) fbPanel.style.display = "none";
      if (modeSub) modeSub.textContent = "Local Workspace mode — data stays on this device until you connect Firebase Authentication.";
    }
  }

  function render() {
    ensureStateShape();
    const fbConfigured = typeof PBrainAuth !== "undefined" && PBrainAuth.isConfigured && PBrainAuth.isConfigured();
    const fbUser = fbConfigured && PBrainAuth.getCurrentUser ? PBrainAuth.getCurrentUser() : null;
    const loggedIn = fbConfigured
      ? !!fbUser
      : (appState.isLoggedIn === true && appState.authMode === "local" && !appState.firebaseUid);
    const pinLocked = loggedIn && appState.privacySettings.securityPinEnabled && sessionPinLockedManually && !sessionPinUnlocked;

    const pinGate = document.getElementById("profilePinLockCard");
    const signedOutCard = document.getElementById("profileSignedOutCard");
    const signedInWrap = document.getElementById("profileSignedInWrap");
    if (pinGate) pinGate.style.display = pinLocked ? "flex" : "none";
    if (signedOutCard) signedOutCard.style.display = !loggedIn ? "flex" : "none";
    if (signedInWrap) signedInWrap.style.display = (loggedIn && !pinLocked) ? "flex" : "none";

    // Top bar subtitle sync if currently viewing profile
    if (appState.currentPage === "profile") {
      const subEl = document.getElementById("topBarSubtitle");
      if (subEl) subEl.textContent = loggedIn ? `${appState.userId} • Achievements, Security & Sync` : "Signed out";
    }

    // Signed-out avatar preview (always neutral logo when signed out to prevent leaking prior user's photo)
    const soAvatar = document.getElementById("signedOutAvatarPreview");
    if (soAvatar) {
      soAvatar.textContent = "";
      const soImg = document.createElement("img");
      soImg.src = "./pbrain-logo.png";
      soImg.alt = "PBrain Logo";
      soAvatar.appendChild(soImg);
    }
    const soSub = document.getElementById("profileSignedOutSubtitle");
    if (soSub) {
      soSub.textContent = fbConfigured
        ? "Sign in or create a PBrain account to access your synced courses, coding stats, and progress."
        : "Open the Sign In screen to continue in Local Workspace mode, or configure Firebase Authentication for cloud accounts.";
    }

    renderThemeSelectors();
    if (!loggedIn || pinLocked) return;
    renderAccountSecurity();

    const skills = computeLanguageSkills();
    const badges = computeAchievements(skills);
    const unlockedCount = badges.filter(b => b.unlocked).length;
    const stats = resolveDisplayStats();

    // 1. Hero Header
    const avatarImg = document.getElementById("profileAvatarImg");
    const avatarIni = document.getElementById("profileAvatarInitials");
    if (avatarImg && avatarIni) {
      const safeHeroAvatar = sanitizeAvatarDataUrl(appState.avatarDataUrl);
      if (appState.avatarDataUrl && !safeHeroAvatar) appState.avatarDataUrl = null;
      if (safeHeroAvatar) {
        avatarImg.src = safeHeroAvatar;
        avatarImg.style.display = "block";
        avatarIni.style.display = "none";
      } else {
        avatarImg.removeAttribute("src");
        avatarImg.style.display = "none";
        avatarIni.style.display = "block";
        avatarIni.textContent = getInitials(appState.studentName);
      }
    }
    const nameEl = document.getElementById("profileStudentName");
    if (nameEl) nameEl.textContent = appState.studentName || "Pbrain Developer";
    const emailEl = document.getElementById("profileStudentEmail");
    if (emailEl) {
      const em = (appState.studentEmail || "").trim();
      emailEl.textContent = !em ? "Add email in Edit Profile" : (appState.privacySettings.hideEmailInHeader ? maskEmailForPrivacy(em) : em);
    }
    const uidEl = document.getElementById("profileUserIdText");
    if (uidEl) uidEl.textContent = `ID: ${appState.userId}`;
    const roleEl = document.getElementById("profileRolePill");
    if (roleEl) roleEl.textContent = appState.targetRole || "Software & AI Engineer";
    const badgesPill = document.getElementById("profileBadgesCountPill");
    if (badgesPill) badgesPill.textContent = `${unlockedCount} Badges`;
    const streakPill = document.getElementById("profileStreakPill");
    if (streakPill) streakPill.textContent = `${stats.activeDays} Active Days`;
    const eduEl = document.getElementById("profileEducationLine");
    if (eduEl) eduEl.textContent = appState.college ? `${appState.degree} • ${appState.college}` : appState.degree;

    // 2. Programming Statistics
    const statsSub = document.getElementById("profileStatsSubtitle");
    const statsBadge = document.getElementById("profileStatsModeBadge");
    if (statsSub) {
      statsSub.textContent = stats.isSamplePreview
        ? "Sample preview until your first code run or quiz"
        : "Live metrics tracked from your actual runs & coding time";
    }
    if (statsBadge) {
      statsBadge.textContent = stats.isSamplePreview ? "Sample Preview" : "Live Synced";
      statsBadge.className = `profile-mode-badge ${stats.isSamplePreview ? "sample" : "live"}`;
    }

    const statCards = [
      { label: "Programs Executed", val: String(stats.programsExecuted), icon: "&gt;_", bg: "var(--tint-blue)", fg: "#2563eb" },
      { label: "Successful Runs", val: String(stats.successfulPrograms), icon: "✓", bg: "var(--tint-green)", fg: "#059669" },
      { label: "Failed Runs", val: String(stats.failedPrograms), icon: "!", bg: "var(--tint-rose)", fg: "#e11d48" },
      { label: "Practice Time", val: stats.practiceTimeLabel, icon: "⏱", bg: "var(--tint-purple)", fg: "#7c3aed" }
    ];
    const statsGridEl = document.getElementById("profileStatsGrid");
    if (statsGridEl) {
      statsGridEl.innerHTML = statCards.map(c =>
        `<div class="profile-stat-card">
          <div class="profile-stat-icon" style="background:${c.bg};color:${c.fg};">${c.icon}</div>
          <div class="profile-stat-value">${escapeHtml(c.val)}</div>
          <div class="profile-stat-label">${escapeHtml(c.label)}</div>
        </div>`
      ).join("");
    }
    const passLbl = document.getElementById("profilePassRateLabel");
    const passBar = document.getElementById("profilePassRateBar");
    if (passLbl) passLbl.textContent = stats.passRateLabel;
    if (passBar) passBar.style.width = `${stats.passRatePct}%`;

    const miniHost = document.getElementById("profileMiniMetricChips");
    if (miniHost) {
      const chips = [
        { txt: `🔥 ${stats.activeDays} Active Days`, bg: "var(--tint-amber)", fg: "#d97706" },
        { txt: `</> ${stats.solvedCount} Solved`, bg: "var(--tint-blue)", fg: "#2563eb" },
        { txt: `🏆 ${stats.completedCoursesCount} Courses Done`, bg: "var(--tint-purple)", fg: "#7c3aed" },
        { txt: `★ ${stats.quizAvgPercent}% Quiz Avg`, bg: "var(--tint-green)", fg: "#059669" }
      ];
      miniHost.innerHTML = chips.map(ch => `<span class="mini-metric-chip" style="background:${ch.bg};color:${ch.fg};">${ch.txt}</span>`).join("");
    }

    // 3. Completed Courses
    const allTracks = typeof TRACKS !== "undefined" ? TRACKS : [];
    const liveCompleted = allTracks.filter(t => (appState.completedTrackIds || []).includes(t.id));
    const coursesIsSample = liveCompleted.length === 0;
    const shownCourses = coursesIsSample
      ? ["lang_python", "dsa", "lang_c", "cyber_security"].map(id => allTracks.find(t => t.id === id)).filter(Boolean)
      : liveCompleted;

    const ccTitle = document.getElementById("profileCompletedTitle");
    const ccSub = document.getElementById("profileCompletedSubtitle");
    const ccBadge = document.getElementById("profileCompletedModeBadge");
    if (ccTitle) ccTitle.textContent = `Completed Courses (${shownCourses.length})`;
    if (ccSub) {
      ccSub.textContent = coursesIsSample
        ? "Sample showcase — mark or complete any PBrain course to show real progress"
        : `${liveCompleted.length} of ${allTracks.length} PBrain tracks mastered`;
    }
    if (ccBadge) {
      ccBadge.textContent = coursesIsSample ? "Sample Preview" : "Live Synced";
      ccBadge.className = `profile-mode-badge ${coursesIsSample ? "sample" : "live"}`;
    }
    const ccList = document.getElementById("profileCompletedCourses");
    if (ccList) {
      ccList.innerHTML = shownCourses.map(t => `
        <button class="profile-course-item" onclick="openTrackInLearn('${t.id}')" type="button">
          <div style="display:flex;align-items:center;gap:10px;width:100%;">
            <span class="profile-icon-badge badge-emerald" style="width:34px;height:34px;font-size:0.9rem;">✓</span>
            <div style="flex:1;min-width:0;">
              <div style="font-weight:800;font-size:0.88rem;">${escapeHtml(t.title)}</div>
              <div class="section-sub">${escapeHtml(t.category)} • ${t.lessons} lessons</div>
            </div>
            <span class="diff-badge done">100%</span>
          </div>
          <div class="progress-track" style="height:6px;"><div class="progress-fill" style="width:100%;background:var(--emerald);"></div></div>
        </button>`).join("");
    }

    // 4. Programming Language Skills
    const skillsHost = document.getElementById("profileSkillsList");
    if (skillsHost) {
      window._pbrainSkillActions = skills.map(s => s.action);
      skillsHost.innerHTML = skills.map((s, idx) => `
        <button class="profile-skill-row" onclick="PBrainProfile.openSkill(${idx})" type="button">
          <div class="profile-skill-top">
            <span style="font-weight:800;">${escapeHtml(s.name)}</span>
            <span class="section-sub">${s.pct}% • ${s.runsCount} runs (${escapeHtml(s.level)})</span>
          </div>
          <div class="progress-track" style="height:7px;"><div class="progress-fill" style="width:${s.pct}%;background:${s.color};"></div></div>
        </button>`).join("");
    }

    // 5. Achievements & Milestones
    const achSub = document.getElementById("profileAchievementsSubtitle");
    if (achSub) achSub.textContent = `${unlockedCount} of ${badges.length} developer milestones unlocked`;
    const badgesHost = document.getElementById("profileBadgesGrid");
    if (badgesHost) {
      badgesHost.innerHTML = badges.map(b => `
        <div class="profile-badge-tile ${b.unlocked ? "unlocked" : ""}">
          <span style="font-size:1.15rem;">${b.unlocked ? "🏆" : "🔒"}</span>
          <div style="flex:1;min-width:0;">
            <div style="font-weight:800;font-size:0.82rem;color:${b.unlocked ? "var(--indigo)" : "var(--text-secondary)"};">${escapeHtml(b.title)} (${escapeHtml(b.progress)})</div>
            <div class="section-sub">${escapeHtml(b.desc)}</div>
          </div>
        </div>`).join("");
    }

    // 6. Recent Coding Activity
    const acts = appState.telemetry.recentActivity || [];
    const actSub = document.getElementById("profileRecentActivitySub");
    const clearBtn = document.getElementById("clearRecentActivityBtn");
    const actHost = document.getElementById("profileRecentActivityList");
    if (actSub) {
      actSub.textContent = appState.privacySettings.privateActivityMode
        ? "Private mode active — logging paused"
        : "Latest runs, quizzes & challenges";
    }
    if (clearBtn) clearBtn.style.display = acts.length ? "inline-flex" : "none";
    if (actHost) {
      if (!acts.length) {
        actHost.innerHTML = `
          <div class="sample-box" style="text-align:center;display:flex;flex-direction:column;align-items:center;gap:8px;padding:16px;">
            <div style="font-weight:800;font-size:0.88rem;">No coding sessions recorded yet.</div>
            <div class="section-sub">Execute code in Python, C, C++, Java, R or HTML/CSS to build your live coding timeline.</div>
            <button class="profile-gradient-cta" style="max-width:240px;min-height:42px;" onclick="navigateTo('compiler')" type="button">▶ Open Code Runner</button>
          </div>`;
      } else {
        const dotMap = { SUCCESS: "#059669", FAILED: "#e11d48", PRACTICED: "#2563eb", COMPLETED: "#7c3aed" };
        actHost.innerHTML = `<div class="profile-activity-list">${acts.slice(0, 6).map(a => {
          const c = dotMap[a.status] || "#2563eb";
          const meta = [a.languageLabel, a.detail, a.durationSeconds, formatRelativeTime(a.timestampMillis)].filter(Boolean).join(" • ");
          return `<div class="profile-activity-item">
            <span class="profile-activity-dot" style="background:${c};"></span>
            <div style="flex:1;min-width:0;">
              <div style="font-weight:700;font-size:0.84rem;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">${escapeHtml(a.title)}</div>
              <div class="section-sub" style="white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">${escapeHtml(meta)}</div>
            </div>
            <span class="profile-activity-badge" style="background:${c}20;color:${c};">${escapeHtml(a.status || "DONE")}</span>
          </div>`;
        }).join("")}</div>`;
      }
    }

    // 7. Personal Information (Collapsible)
    const infoBody = document.getElementById("personalInfoBody");
    const chevron = document.getElementById("personalInfoChevron");
    if (chevron) chevron.style.transform = personalInfoExpanded ? "rotate(0deg)" : "rotate(-90deg)";
    if (infoBody) {
      infoBody.style.display = personalInfoExpanded ? "flex" : "none";
      infoBody.innerHTML = `
        <div class="profile-info-row"><span class="profile-info-k">Email</span><span class="profile-info-v">${escapeHtml(appState.studentEmail || "Not set")}</span></div>
        <div class="profile-info-row"><span class="profile-info-k">College / Organization</span><span class="profile-info-v">${escapeHtml(appState.college || "Add college or company")}</span></div>
        <div class="profile-info-row"><span class="profile-info-k">Program &amp; Role Target</span><span class="profile-info-v">${escapeHtml(`${appState.degree} • ${appState.targetRole}`)}</span></div>
        <div class="profile-info-row"><span class="profile-info-k">Developer Bio</span><span class="profile-info-v">${escapeHtml(appState.bio)}</span></div>
        <div class="profile-info-row"><span class="profile-info-k">Learning Goal</span><span class="profile-info-v">${escapeHtml(appState.learningGoal)}</span></div>
        <button class="btn btn-outline" onclick="PBrainProfile.openEditModal()" type="button" style="align-self:flex-start;">Edit Personal Information</button>`;
    }

    // 9. Account Settings
    const langChipsHost = document.getElementById("accountDefaultLangChips");
    if (langChipsHost) {
      const langs = [
        { id: "python", label: "Python" }, { id: "c", label: "C" }, { id: "cpp", label: "C++" },
        { id: "java", label: "Java" }, { id: "r", label: "R" }, { id: "html", label: "HTML/CSS" },
        { id: "javascript", label: "JS" }
      ];
      const curLang = normalizeLangKey(appState.defaultLang);
      langChipsHost.innerHTML = langs.map(l =>
        `<button class="chip ${curLang === l.id ? "active" : ""}" onclick="PBrainProfile.setDefaultLang('${l.id}')" type="button">${l.label}</button>`
      ).join("");
    }
    const autoSaveEl = document.getElementById("toggleAutoSaveHistory");
    if (autoSaveEl) autoSaveEl.checked = !!appState.accountSettings.autoSaveCodeHistory;
    const remEl = document.getElementById("toggleDailyReminders");
    if (remEl) remEl.checked = !!appState.accountSettings.dailyPracticeReminders;

    // 10. Privacy & Security
    const hideEmailEl = document.getElementById("toggleHideEmail");
    if (hideEmailEl) hideEmailEl.checked = !!appState.privacySettings.hideEmailInHeader;
    const privModeEl = document.getElementById("togglePrivateMode");
    if (privModeEl) privModeEl.checked = !!appState.privacySettings.privateActivityMode;
    const telEl = document.getElementById("toggleTelemetry");
    if (telEl) telEl.checked = !!appState.privacySettings.telemetryEnabled;

    const pinOn = !!appState.privacySettings.securityPinEnabled;
    const pinTxt = document.getElementById("securityPinStatusText");
    const pinBtn = document.getElementById("openPinModalBtn");
    const lockBtn = document.getElementById("lockProfileNowBtn");
    if (pinTxt) pinTxt.textContent = pinOn ? "4-digit PIN Lock active (SHA-256 protected)" : "Add a 4-digit local lock PIN";
    if (pinBtn) pinBtn.textContent = pinOn ? "Manage PIN" : "Enable PIN";
    if (lockBtn) lockBtn.style.display = pinOn ? "inline-flex" : "none";

    // 11. Storage Breakdown & Pre-Migration Recovery Backups
    const storageEl = document.getElementById("profileStorageInfo");
    if (storageEl && typeof measureLocalStorageKb === "function") {
      const loaderStats = typeof PBrainDataLoader !== "undefined" ? PBrainDataLoader.getStats() : { loadedCount: 0 };
      const avatarKb = appState.avatarDataUrl ? (appState.avatarDataUrl.length * 2 / 1024).toFixed(1) : "0.0";
      storageEl.textContent = `localStorage used: ${measureLocalStorageKb()} KB (Photo: ${avatarKb} KB) • Datasets cached: ${loaderStats.loadedCount} files`;
    }
    const preMigSec = document.getElementById("preMigrationBackupSection");
    const preMigList = document.getElementById("preMigrationBackupsList");
    if (preMigSec && preMigList) {
      const backups = (typeof PBrainAuth !== "undefined" && PBrainAuth.listPreMigrationBackups)
        ? PBrainAuth.listPreMigrationBackups()
        : [];
      if (backups.length) {
        preMigSec.style.display = "block";
        preMigList.innerHTML = backups.map((b, idx) => {
          const tsLabel = b.createdAtIso ? new Date(b.createdAtIso).toLocaleString() : `Backup #${idx + 1}`;
          const lessonsCount = Array.isArray(b.payload && b.payload.completedLessonIds) ? b.payload.completedLessonIds.length : 0;
          const dsaCount = Array.isArray(b.payload && b.payload.solvedDsaNumbers) ? b.payload.solvedDsaNumbers.length : 0;
          return `
            <div class="pre-mig-item">
              <div class="pre-mig-meta">
                <strong>${escapeHtml(tsLabel)}</strong>
                <span class="section-sub">${lessonsCount} lessons • ${dsaCount} DSA solved</span>
              </div>
              <button class="btn btn-outline" data-pre-mig-idx="${idx}" style="min-height:36px;padding:6px 12px;" type="button">Restore</button>
            </div>`;
        }).join("");
      } else {
        preMigSec.style.display = "none";
        preMigList.innerHTML = "";
      }
    }

    // 12. Bookmarked Tracks
    const bmIds = appState.bookmarkedTrackIds || [];
    const bmTracks = allTracks.filter(t => bmIds.includes(t.id));
    const bmTitle = document.getElementById("profileBookmarksTitle");
    const bmList = document.getElementById("profileBookmarksList");
    if (bmTitle) bmTitle.textContent = `Bookmarked Tracks (${bmTracks.length})`;
    if (bmList) {
      bmList.innerHTML = bmTracks.length
        ? `<div class="profile-completed-list">${bmTracks.map(t => `
            <button class="profile-course-item" onclick="openTrackInLearn('${t.id}')" type="button">
              <div style="display:flex;align-items:center;gap:10px;width:100%;">
                <span style="font-size:1.1rem;">🔖</span>
                <div style="flex:1;min-width:0;">
                  <div style="font-weight:800;font-size:0.86rem;">${escapeHtml(t.title)}</div>
                  <div class="section-sub">${escapeHtml(t.summary || "")}</div>
                </div>
                <span style="font-weight:900;color:var(--blue);">→</span>
              </div>
            </button>`).join("")}</div>`
        : `<div class="section-sub">No tracks bookmarked yet. Open any course on the Learn tab and tap Bookmark.</div>`;
    }
  }

  function refreshIfVisible() {
    if (typeof appState !== "undefined" && (appState.currentPage === "profile" || appState.currentPage === "progress")) {
      if (typeof renderProgressAndProfile === "function") renderProgressAndProfile();
      else render();
    }
  }

  // Modal Open/Save Controllers
  function openEditModal() {
    ensureStateShape();
    if (isProfileLockedOrSignedOut()) {
      showToast("Sign in and unlock your profile to edit details.");
      return;
    }
    const fbUser = (typeof PBrainAuth !== "undefined" && PBrainAuth.getCurrentUser) ? PBrainAuth.getCurrentUser() : null;
    const emailInp = document.getElementById("editEmailInput");
    const emailNote = document.getElementById("editEmailLockNote");
    const errEl = document.getElementById("editProfileModalError");
    if (errEl) { errEl.style.display = "none"; errEl.textContent = ""; }
    document.getElementById("editNameInput").value = appState.studentName || "";
    if (emailInp) {
      emailInp.value = fbUser && fbUser.email ? fbUser.email : (appState.studentEmail || "");
      emailInp.readOnly = !!fbUser;
      emailInp.disabled = !!fbUser;
    }
    if (emailNote) emailNote.style.display = fbUser ? "block" : "none";
    document.getElementById("editUserIdInput").value = appState.userId || DEFAULT_USER_ID;
    document.getElementById("editCollegeInput").value = appState.college || "";
    document.getElementById("editDegreeInput").value = appState.degree || "";
    document.getElementById("editTargetRoleInput").value = appState.targetRole || "";
    document.getElementById("editBioInput").value = appState.bio || "";
    document.getElementById("editGoalInput").value = appState.learningGoal || "";
    syncEditModalAvatarPreview();
    document.getElementById("editProfileModal").classList.add("open");
  }

  function saveEditModal() {
    ensureStateShape();
    const errEl = document.getElementById("editProfileModalError");
    if (errEl) { errEl.style.display = "none"; errEl.textContent = ""; }
    if (isProfileLockedOrSignedOut()) {
      if (errEl) { errEl.textContent = "Sign in and unlock your profile before saving changes."; errEl.style.display = "block"; }
      return false;
    }
    const fbUser = (typeof PBrainAuth !== "undefined" && PBrainAuth.getCurrentUser) ? PBrainAuth.getCurrentUser() : null;
    const res = validateProfileFields({
      name: document.getElementById("editNameInput").value,
      email: fbUser && fbUser.email ? fbUser.email : document.getElementById("editEmailInput").value,
      userId: document.getElementById("editUserIdInput").value,
      college: document.getElementById("editCollegeInput").value,
      degree: document.getElementById("editDegreeInput").value,
      targetRole: document.getElementById("editTargetRoleInput").value,
      bio: document.getElementById("editBioInput").value,
      learningGoal: document.getElementById("editGoalInput").value
    }, { isFirebase: !!fbUser });

    if (!res.ok) {
      if (errEl) { errEl.textContent = res.error; errEl.style.display = "block"; }
      return false;
    }

    const s = res.sanitized;
    appState.studentName = s.name;
    appState.studentEmail = fbUser && fbUser.email ? fbUser.email : s.email;
    if (s.userId) appState.userId = s.userId;
    appState.college = s.college;
    appState.degree = s.degree || "Computer Science & Engineering";
    appState.targetRole = s.targetRole || "Software & AI Engineer";
    appState.bio = s.bio;
    appState.learningGoal = s.learningGoal;

    if (typeof saveAppState === "function") saveAppState();
    saveAccountSnapshot();
    document.getElementById("editProfileModal").classList.remove("open");
    render();
    showToast("Profile updated");
    return true;
  }

  function openPinModal() {
    ensureStateShape();
    const pinOn = !!appState.privacySettings.securityPinEnabled;
    document.getElementById("pinCurrentWrap").style.display = pinOn ? "block" : "none";
    document.getElementById("disablePinBtn").style.display = pinOn ? "inline-flex" : "none";
    document.getElementById("pinNewLabel").textContent = pinOn ? "New 4-Digit PIN" : "Set 4-Digit PIN";
    document.getElementById("pinCurrentInput").value = "";
    document.getElementById("pinNewInput").value = "";
    document.getElementById("pinConfirmInput").value = "";
    const errEl = document.getElementById("pinModalError");
    errEl.style.display = "none";
    document.getElementById("securityPinModal").classList.add("open");
  }

  async function handleSavePin() {
    ensureStateShape();
    const errEl = document.getElementById("pinModalError");
    const curPin = document.getElementById("pinCurrentInput").value.trim();
    const newPin = document.getElementById("pinNewInput").value.trim();
    const confPin = document.getElementById("pinConfirmInput").value.trim();

    if (appState.privacySettings.securityPinEnabled) {
      if (!/^\d{4}$/.test(curPin) || (await hashPin(curPin)) !== appState.privacySettings.securityPinHash) {
        errEl.textContent = "Current 4-digit PIN is incorrect.";
        errEl.style.display = "block";
        return;
      }
    }
    if (!/^\d{4}$/.test(newPin)) {
      errEl.textContent = "Please enter an exact 4-digit numeric PIN.";
      errEl.style.display = "block";
      return;
    }
    if (newPin !== confPin) {
      errEl.textContent = "PINs do not match.";
      errEl.style.display = "block";
      return;
    }

    appState.privacySettings.securityPinEnabled = true;
    appState.privacySettings.securityPinHash = await hashPin(newPin);
    sessionPinUnlocked = true;
    sessionPinLockedManually = false;
    document.getElementById("pinCurrentInput").value = "";
    document.getElementById("pinNewInput").value = "";
    document.getElementById("pinConfirmInput").value = "";
    if (typeof saveAppState === "function") saveAppState();
    document.getElementById("securityPinModal").classList.remove("open");
    render();
    showToast("4-digit Security PIN saved (SHA-256 protected)");
  }

  async function handleDisablePin() {
    ensureStateShape();
    const errEl = document.getElementById("pinModalError");
    const curPin = document.getElementById("pinCurrentInput").value.trim();
    if (!/^\d{4}$/.test(curPin) || (await hashPin(curPin)) !== appState.privacySettings.securityPinHash) {
      errEl.textContent = "Enter your current 4-digit PIN above to disable PIN lock.";
      errEl.style.display = "block";
      return;
    }
    appState.privacySettings.securityPinEnabled = false;
    appState.privacySettings.securityPinHash = "";
    sessionPinUnlocked = false;
    sessionPinLockedManually = false;
    document.getElementById("pinCurrentInput").value = "";
    if (typeof saveAppState === "function") saveAppState();
    document.getElementById("securityPinModal").classList.remove("open");
    render();
    showToast("Security PIN removed");
  }

  async function verifyAndUnlockProfile() {
    ensureStateShape();
    const inp = document.getElementById("profileUnlockPinInput");
    const errEl = document.getElementById("profileUnlockPinError");
    const pin = (inp ? inp.value : "").trim();
    if (!/^\d{4}$/.test(pin) || (await hashPin(pin)) !== appState.privacySettings.securityPinHash) {
      if (errEl) {
        errEl.textContent = "Incorrect 4-digit PIN.";
        errEl.style.display = "block";
      }
      return false;
    }
    if (inp) inp.value = "";
    if (errEl) errEl.style.display = "none";
    sessionPinUnlocked = true;
    sessionPinLockedManually = false;
    render();
    showToast("Profile unlocked");
    return true;
  }

  // Strict allowlisted portable backup schema (never exports or imports auth identity or security PIN state)
  const MAX_BACKUP_JSON_CHARS = 2 * 1024 * 1024;
  const BACKUP_ENVELOPE_KEYS = new Set(["format", "exportedAt", "sha256", "payload"]);
  const BACKUP_STRING_LIMITS = {
    userId: 32,
    studentName: 80,
    studentEmail: 160,
    college: 160,
    degree: 120,
    targetRole: 120,
    bio: 500,
    learningGoal: 300,
    studentTrack: 120,
    defaultLang: 32
  };
  const BACKUP_BOOL_FIELDS = new Set(["darkMode", "cKannadaMode", "_migratedDefaultName"]);
  const BACKUP_STRING_ARRAY_LIMITS = {
    completedTrackIds: 200,
    completedLessonIds: 2500,
    bookmarkedTrackIds: 200,
    completedMilestones: 300,
    completedDsaTopicIds: 400,
    completedDsaNotesQuestionIds: 1200,
    bookmarkedDsaNotesQuestionIds: 1200,
    completedDsaNotesTopicIds: 400,
    ranAlgoIds: 300,
    completedMissions: 300,
    completedCyberTopicIds: 300,
    completedCyberToolIds: 300,
    completedCyberLinuxIds: 300,
    completedCyberNetworkIds: 300,
    completedCyberCryptoIds: 300,
    reviewedCyberQaIds: 600,
    exploredJavaFrameworkIds: 300,
    solvedPracticeIds: 1200,
    completedCampusTopicIds: 1800
  };
  const BACKUP_OBJ_ARRAY_LIMITS = {
    savedHtmlPages: 150,
    savedSandboxScripts: 150,
    cyberStudyNotes: 200,
    quizHistory: 200,
    aiChats: 100,
    activities: 100
  };
  const BACKUP_FORBIDDEN_KEYS = new Set([
    "__proto__", "constructor", "prototype",
    "isLoggedIn", "firebaseUid", "sessionAuthVersion",
    "localMigratedAt", "resetEpochMillis", "localUpdatedAt",
    "currentPage", "historyStack", "securityPinEnabled", "securityPinHash"
  ]);
  const BACKUP_ALLOWED_FIELDS = new Set([
    ...Object.keys(BACKUP_STRING_LIMITS),
    "themeMode",
    "avatarDataUrl",
    ...BACKUP_BOOL_FIELDS,
    "cyberBestQuizPct",
    "quizScore",
    ...Object.keys(BACKUP_STRING_ARRAY_LIMITS),
    "solvedDsaNumbers",
    ...Object.keys(BACKUP_OBJ_ARRAY_LIMITS),
    "lastOpenedLessonByTrack",
    "quizScoresByKey",
    "deletedSavedItemIds",
    "accountSettings",
    "privacySettings",
    "telemetry"
  ]);
  const ALLOWED_TELEMETRY_KEYS = new Set([
    "totalProgramsExecuted", "successfulPrograms", "failedPrograms",
    "totalPracticeSeconds", "perLanguageTotalRuns", "perLanguageSuccessfulRuns",
    "activeDatesIso", "quizAttemptsCount", "quizScoreSumPercent",
    "solvedPracticeIds", "bugHunterSolvedIds", "outputMasterSolvedIds", "recentActivity"
  ]);

  function isPlainObject(v) {
    return !!v && typeof v === "object" && !Array.isArray(v) && Object.getPrototypeOf(v) === Object.prototype;
  }

  function hasDangerousKeyDeep(obj, depth = 0) {
    if (depth > 8 || !obj || typeof obj !== "object") return false;
    if (Array.isArray(obj)) {
      return obj.some(item => hasDangerousKeyDeep(item, depth + 1));
    }
    const keys = Object.keys(obj);
    for (const k of keys) {
      if (k === "__proto__" || k === "constructor" || k === "prototype") return true;
      if (hasDangerousKeyDeep(obj[k], depth + 1)) return true;
    }
    return false;
  }

  function validateStringArray(val, maxItems, maxItemLen = 160) {
    if (!Array.isArray(val) || val.length > maxItems) return null;
    const out = [];
    for (const item of val) {
      if (typeof item !== "string" || item.length > maxItemLen) return null;
      out.push(item);
    }
    return out;
  }

  function validateNumOrStrArray(val, maxItems) {
    if (!Array.isArray(val) || val.length > maxItems) return null;
    const out = [];
    for (const item of val) {
      if (typeof item === "number" && Number.isFinite(item) && item >= 0) out.push(item);
      else if (typeof item === "string" && item.length <= 40) out.push(item);
      else return null;
    }
    return out;
  }

  function validateNonNegNumMap(val, maxEntries) {
    if (!isPlainObject(val)) return null;
    const keys = Object.keys(val);
    if (keys.length > maxEntries) return null;
    const out = {};
    for (const k of keys) {
      if (k.length > 80 || k === "__proto__" || k === "constructor" || k === "prototype") return null;
      const n = val[k];
      if (typeof n !== "number" || !Number.isFinite(n) || n < 0) return null;
      out[k] = n;
    }
    return out;
  }

  function validateTelemetryPayload(val) {
    if (!isPlainObject(val)) return null;
    const out = {};
    for (const key of Object.keys(val)) {
      if (!ALLOWED_TELEMETRY_KEYS.has(key)) return { error: `Unexpected telemetry field: ${key}` };
      const v = val[key];
      if (["totalProgramsExecuted", "successfulPrograms", "failedPrograms", "totalPracticeSeconds", "quizAttemptsCount", "quizScoreSumPercent"].includes(key)) {
        if (typeof v !== "number" || !Number.isFinite(v) || v < 0) return { error: `Invalid numeric telemetry field: ${key}` };
        out[key] = Math.floor(v);
      } else if (key === "perLanguageTotalRuns" || key === "perLanguageSuccessfulRuns") {
        const map = validateNonNegNumMap(v, 40);
        if (!map) return { error: `Invalid map telemetry field: ${key}` };
        out[key] = map;
      } else if (key === "activeDatesIso") {
        const arr = validateStringArray(v, 1095, 20);
        if (!arr) return { error: "Invalid telemetry.activeDatesIso list." };
        out[key] = arr;
      } else if (key === "solvedPracticeIds" || key === "bugHunterSolvedIds" || key === "outputMasterSolvedIds") {
        const arr = validateStringArray(v, 1200, 120);
        if (!arr) return { error: `Invalid telemetry.${key} list.` };
        out[key] = arr;
      } else if (key === "recentActivity") {
        if (!Array.isArray(v) || v.length > MAX_RECENT_ITEMS || !v.every(isPlainObject)) {
          return { error: "Invalid telemetry.recentActivity entries." };
        }
        out[key] = v;
      }
    }
    return { data: out };
  }

  function validateBackupEnvelope(parsed) {
    if (!isPlainObject(parsed)) {
      return { ok: false, message: "Rejected: Backup must be a JSON object." };
    }
    let serializedLen = 0;
    try {
      serializedLen = JSON.stringify(parsed).length;
    } catch (_) {
      return { ok: false, message: "Rejected: Backup could not be serialized safely." };
    }
    if (serializedLen > MAX_BACKUP_JSON_CHARS) {
      return { ok: false, message: "Rejected: Backup exceeds maximum allowed size (2 MB)." };
    }
    for (const k of Object.keys(parsed)) {
      if (!BACKUP_ENVELOPE_KEYS.has(k)) {
        return { ok: false, message: `Rejected: Unexpected envelope field "${k}".` };
      }
    }
    if (parsed.format !== "pbrain-backup-v1" || typeof parsed.sha256 !== "string" || !/^[a-f0-9]{64}$/i.test(parsed.sha256)) {
      return { ok: false, message: "Rejected: Invalid pbrain-backup-v1 envelope." };
    }
    const incoming = parsed.payload;
    if (!isPlainObject(incoming)) {
      return { ok: false, message: "Rejected: Backup payload must be a plain object." };
    }
    if (hasDangerousKeyDeep(incoming)) {
      return { ok: false, message: "Rejected: Backup contains forbidden prototype keys." };
    }

    const sanitized = {};
    for (const key of Object.keys(incoming)) {
      if (BACKUP_FORBIDDEN_KEYS.has(key)) {
        return { ok: false, message: `Rejected: Backup may not modify protected auth/security field "${key}".` };
      }
      if (!BACKUP_ALLOWED_FIELDS.has(key)) {
        return { ok: false, message: `Rejected: Unexpected backup field "${key}".` };
      }
      const val = incoming[key];
      if (Object.prototype.hasOwnProperty.call(BACKUP_STRING_LIMITS, key)) {
        if (typeof val !== "string" || val.length > BACKUP_STRING_LIMITS[key]) {
          return { ok: false, message: `Rejected: Invalid value for "${key}".` };
        }
        sanitized[key] = val;
      } else if (key === "themeMode") {
        if (val !== "system" && val !== "light" && val !== "dark") {
          return { ok: false, message: 'Rejected: Invalid "themeMode" value.' };
        }
        sanitized[key] = val;
      } else if (key === "avatarDataUrl") {
        if (val === null) {
          sanitized[key] = null;
        } else {
          const safeAv = sanitizeAvatarDataUrl(val);
          if (!safeAv) return { ok: false, message: "Rejected: Invalid or unsafe avatarDataUrl in backup." };
          sanitized[key] = safeAv;
        }
      } else if (BACKUP_BOOL_FIELDS.has(key)) {
        if (typeof val !== "boolean") return { ok: false, message: `Rejected: "${key}" must be boolean.` };
        sanitized[key] = val;
      } else if (key === "cyberBestQuizPct") {
        if (typeof val !== "number" || !Number.isFinite(val) || val < 0 || val > 100) {
          return { ok: false, message: 'Rejected: Invalid "cyberBestQuizPct" range.' };
        }
        sanitized[key] = Math.round(val);
      } else if (key === "quizScore") {
        if (typeof val !== "number" || !Number.isFinite(val) || val < 0) {
          return { ok: false, message: 'Rejected: Invalid "quizScore".' };
        }
        sanitized[key] = Math.floor(val);
      } else if (Object.prototype.hasOwnProperty.call(BACKUP_STRING_ARRAY_LIMITS, key)) {
        const arr = validateStringArray(val, BACKUP_STRING_ARRAY_LIMITS[key], 180);
        if (!arr) return { ok: false, message: `Rejected: Invalid list format for "${key}".` };
        sanitized[key] = arr;
      } else if (key === "solvedDsaNumbers") {
        const arr = validateNumOrStrArray(val, 600);
        if (!arr) return { ok: false, message: 'Rejected: Invalid "solvedDsaNumbers" list.' };
        sanitized[key] = arr;
      } else if (Object.prototype.hasOwnProperty.call(BACKUP_OBJ_ARRAY_LIMITS, key)) {
        if (!Array.isArray(val) || val.length > BACKUP_OBJ_ARRAY_LIMITS[key] || !val.every(isPlainObject)) {
          return { ok: false, message: `Rejected: Invalid entries in "${key}".` };
        }
        sanitized[key] = val;
      } else if (key === "lastOpenedLessonByTrack") {
        if (!isPlainObject(val) || Object.keys(val).length > 60) {
          return { ok: false, message: 'Rejected: Invalid "lastOpenedLessonByTrack" map.' };
        }
        for (const tk of Object.keys(val)) {
          const tv = val[tk];
          if (typeof tv !== "string" && !isPlainObject(tv) && typeof tv !== "number") {
            return { ok: false, message: 'Rejected: Invalid entry in "lastOpenedLessonByTrack".' };
          }
        }
        sanitized[key] = val;
      } else if (key === "quizScoresByKey") {
        if (!isPlainObject(val) || Object.keys(val).length > 250 || !Object.values(val).every(isPlainObject)) {
          return { ok: false, message: 'Rejected: Invalid "quizScoresByKey" map.' };
        }
        sanitized[key] = val;
      } else if (key === "deletedSavedItemIds") {
        const map = validateNonNegNumMap(val, 250);
        if (!map) return { ok: false, message: 'Rejected: Invalid "deletedSavedItemIds" map.' };
        sanitized[key] = map;
      } else if (key === "accountSettings") {
        if (!isPlainObject(val)) return { ok: false, message: 'Rejected: Invalid "accountSettings".' };
        const cleanAcc = {};
        for (const ak of Object.keys(val)) {
          if (ak !== "autoSaveCodeHistory" && ak !== "dailyPracticeReminders") {
            return { ok: false, message: `Rejected: Unexpected accountSettings field "${ak}".` };
          }
          if (typeof val[ak] !== "boolean") return { ok: false, message: `Rejected: "${ak}" must be boolean.` };
          cleanAcc[ak] = val[ak];
        }
        sanitized[key] = cleanAcc;
      } else if (key === "privacySettings") {
        if (!isPlainObject(val)) return { ok: false, message: 'Rejected: Invalid "privacySettings".' };
        const cleanPriv = {};
        for (const pk of Object.keys(val)) {
          if (pk === "securityPinEnabled" || pk === "securityPinHash") {
            return { ok: false, message: `Rejected: Backup may not modify protected security field "${pk}".` };
          }
          if (pk !== "hideEmailInHeader" && pk !== "privateActivityMode" && pk !== "telemetryEnabled") {
            return { ok: false, message: `Rejected: Unexpected privacySettings field "${pk}".` };
          }
          if (typeof val[pk] !== "boolean") return { ok: false, message: `Rejected: "${pk}" must be boolean.` };
          cleanPriv[pk] = val[pk];
        }
        sanitized[key] = cleanPriv;
      } else if (key === "telemetry") {
        const tRes = validateTelemetryPayload(val);
        if (!tRes || tRes.error) return { ok: false, message: `Rejected: ${tRes ? tRes.error : "Invalid telemetry."}` };
        sanitized[key] = tRes.data;
      }
    }

    return { ok: true, sanitized };
  }

  // SHA-256 Verified Export Envelope & Sync Bundle (strictly excludes auth identity & security PIN fields)
  function buildPortablePayload() {
    ensureStateShape();
    const out = {};
    for (const key of BACKUP_ALLOWED_FIELDS) {
      if (key === "privacySettings") {
        out.privacySettings = {
          hideEmailInHeader: !!appState.privacySettings.hideEmailInHeader,
          privateActivityMode: !!appState.privacySettings.privateActivityMode,
          telemetryEnabled: !!appState.privacySettings.telemetryEnabled
        };
      } else if (key === "accountSettings") {
        out.accountSettings = {
          autoSaveCodeHistory: appState.accountSettings.autoSaveCodeHistory !== false,
          dailyPracticeReminders: appState.accountSettings.dailyPracticeReminders !== false
        };
      } else if (key === "avatarDataUrl") {
        out.avatarDataUrl = sanitizeAvatarDataUrl(appState.avatarDataUrl) || null;
      } else if (Object.prototype.hasOwnProperty.call(appState, key) && appState[key] !== undefined) {
        out[key] = appState[key];
      }
    }
    return out;
  }

  async function buildSignedBackupEnvelope() {
    const payload = buildPortablePayload();
    const sha256 = await computeSha256(JSON.stringify(payload));
    return {
      format: "pbrain-backup-v1",
      exportedAt: new Date().toISOString(),
      sha256,
      payload
    };
  }

  async function applyVerifiedEnvelope(parsed) {
    const validation = validateBackupEnvelope(parsed);
    if (!validation.ok) {
      return validation;
    }
    const computed = await computeSha256(JSON.stringify(parsed.payload));
    if (computed !== parsed.sha256.toLowerCase()) {
      return { ok: false, message: "Rejected: SHA-256 checksum mismatch! Payload may be corrupted." };
    }
    const safe = validation.sanitized;

    // Preserve live authentication identity and security PIN state — backups can never overwrite these.
    const preservedAuth = {
      currentPage: appState.currentPage,
      isLoggedIn: appState.isLoggedIn === true,
      firebaseUid: appState.firebaseUid || null,
      sessionAuthVersion: appState.sessionAuthVersion,
      localMigratedAt: appState.localMigratedAt || null,
      resetEpochMillis: appState.resetEpochMillis || 0,
      localUpdatedAt: Date.now()
    };
    const prevPin = {
      securityPinEnabled: !!appState.privacySettings.securityPinEnabled,
      securityPinHash: appState.privacySettings.securityPinHash || ""
    };

    for (const key of BACKUP_ALLOWED_FIELDS) {
      if (!Object.prototype.hasOwnProperty.call(safe, key)) continue;
      if (key === "privacySettings") {
        appState.privacySettings = {
          hideEmailInHeader: !!safe.privacySettings.hideEmailInHeader,
          privateActivityMode: !!safe.privacySettings.privateActivityMode,
          telemetryEnabled: safe.privacySettings.telemetryEnabled !== false,
          securityPinEnabled: prevPin.securityPinEnabled,
          securityPinHash: prevPin.securityPinHash
        };
      } else if (key === "accountSettings") {
        appState.accountSettings = {
          autoSaveCodeHistory: safe.accountSettings.autoSaveCodeHistory !== false,
          dailyPracticeReminders: safe.accountSettings.dailyPracticeReminders !== false
        };
      } else {
        appState[key] = safe[key];
      }
    }

    appState.historyStack = [];
    appState.currentPage = preservedAuth.currentPage;
    appState.isLoggedIn = preservedAuth.isLoggedIn;
    appState.firebaseUid = preservedAuth.firebaseUid;
    appState.sessionAuthVersion = preservedAuth.sessionAuthVersion;
    appState.localMigratedAt = preservedAuth.localMigratedAt;
    appState.resetEpochMillis = preservedAuth.resetEpochMillis;
    appState.localUpdatedAt = preservedAuth.localUpdatedAt;
    ensureStateShape();
    appState.privacySettings.securityPinEnabled = prevPin.securityPinEnabled;
    appState.privacySettings.securityPinHash = prevPin.securityPinHash;

    applyThemeMode(appState.themeMode || "system", false);
    if (typeof saveAppState === "function") saveAppState();
    saveAccountSnapshot();
    if (typeof renderHomePage === "function") renderHomePage();
    if (typeof renderLearnPage === "function") renderLearnPage();
    render();
    if (typeof PBrainProgress !== "undefined" && PBrainProgress.render) PBrainProgress.render();
    return { ok: true, checksum: computed };
  }

  function buildPlaintextSummary() {
    ensureStateShape();
    const stats = resolveDisplayStats();
    const skills = computeLanguageSkills().filter(s => s.runsCount > 0 || s.pct > 0);
    const lines = [
      "PBrain Developer Profile Summary",
      `Developer ID: ${appState.userId}`,
      `Name: ${appState.studentName}`,
      (!appState.privacySettings.hideEmailInHeader && appState.studentEmail) ? `Email: ${appState.studentEmail}` : null,
      appState.college ? `Organization: ${appState.college}` : null,
      `Role Target: ${appState.targetRole}`,
      `Programs Executed: ${stats.programsExecuted} (${stats.successfulPrograms} Passed / ${stats.failedPrograms} Failed • ${stats.passRateLabel})`,
      `Coding Practice Time: ${stats.practiceTimeLabel}`,
      `Completed Courses: ${(appState.completedTrackIds || []).length} | Solved Problems: ${stats.solvedCount}`,
      skills.length ? `Active Skills: ${skills.map(s => `${s.name} ${s.pct}%`).join(", ")}` : null
    ].filter(Boolean);
    return lines.join("\n");
  }

  function bindEventsOnce() {
    if (initialized) return;
    initialized = true;
    ensureStateShape();
    applyThemeMode(appState.themeMode || "system", false);

    // Follow OS theme changes when themeMode === "system"
    try {
      if (window.matchMedia) {
        const mq = window.matchMedia("(prefers-color-scheme: dark)");
        const onSysChange = () => { if (appState.themeMode === "system") applyThemeMode("system", false); };
        if (mq.addEventListener) mq.addEventListener("change", onSysChange);
        else if (mq.addListener) mq.addListener(onSysChange);
      }
    } catch (_) {}

    // Track real active study time every 15s on interactive coding/learning pages
    const markInteract = () => { lastActiveInteractAt = Date.now(); };
    if (typeof window !== "undefined") {
      ["pointerdown", "keydown", "input"].forEach(ev => window.addEventListener(ev, markInteract, { passive: true }));
      if (!practiceTickerId) {
        let unsyncedPracticeTicks = 0;
        practiceTickerId = setInterval(() => {
          if (typeof document !== "undefined" && document.hidden) return;
          if (!appState || !appState.privacySettings || !appState.privacySettings.telemetryEnabled) return;
          const activeScreens = ["learn", "practice", "bug-hunter", "output-master", "dsa", "compiler", "java-algorithms", "cyber-security", "linux-terminal", "interview-prep"];
          if (!activeScreens.includes(appState.currentPage)) return;
          if ((Date.now() - lastActiveInteractAt) > 90000) return;
          const today = todayIso();
          appState.telemetry.totalPracticeSeconds += 15;
          if (!appState.telemetry.activeDatesIso.includes(today)) appState.telemetry.activeDatesIso.push(today);
          unsyncedPracticeTicks++;
          // Persist locally every 15s so study time is never lost, but sync to Firestore every 2 minutes.
          const shouldSyncCloud = unsyncedPracticeTicks >= 8;
          if (shouldSyncCloud) unsyncedPracticeTicks = 0;
          if (typeof saveAppState === "function") saveAppState({ syncCloud: shouldSyncCloud });
        }, 15000);
      }
    }

    const bind = (id, ev, fn) => { const el = document.getElementById(id); if (el) el.addEventListener(ev, fn); };

    // Avatar triggers
    const openPicker = () => document.getElementById("profileAvatarFileInput")?.click();
    bind("profileAvatarTrigger", "click", openPicker);
    bind("profileCameraFab", "click", openPicker);
    bind("editModalUploadPhotoBtn", "click", openPicker);
    bind("editModalRemovePhotoBtn", "click", () => saveAvatarDataUrl(null));
    bind("profileAvatarFileInput", "change", e => {
      const f = e.target.files && e.target.files[0];
      if (f) processAvatarFile(f);
      e.target.value = "";
    });

    // Copy Developer ID
    bind("copyUserIdBtn", "click", () => {
      if (typeof navigator !== "undefined" && navigator.clipboard) {
        navigator.clipboard.writeText(appState.userId).catch(() => {});
      }
      showToast(`Copied Developer ID: ${appState.userId}`);
    });

    // Edit Profile Modal
    bind("editProfileBtn", "click", openEditModal);
    bind("closeEditProfileModalBtn", "click", () => document.getElementById("editProfileModal").classList.remove("open"));
    bind("cancelEditProfileBtn", "click", () => document.getElementById("editProfileModal").classList.remove("open"));
    bind("saveEditProfileBtn", "click", saveEditModal);
    bind("editProfileModal", "click", e => { if (e.target.id === "editProfileModal") e.target.classList.remove("open"); });

    // Collapsible Personal Info
    bind("personalInfoToggleBtn", "click", () => {
      personalInfoExpanded = !personalInfoExpanded;
      const btn = document.getElementById("personalInfoToggleBtn");
      if (btn) btn.setAttribute("aria-expanded", String(personalInfoExpanded));
      render();
    });

    // Recent Activity Clear
    bind("clearRecentActivityBtn", "click", () => {
      appState.telemetry.recentActivity = [];
      appState.activities = [];
      if (typeof saveAppState === "function") saveAppState();
      render();
      if (typeof PBrainProgress !== "undefined" && PBrainProgress.render) PBrainProgress.render();
      showToast("Recent coding activity cleared");
    });

    // Account Switches & Summary
    bind("toggleAutoSaveHistory", "change", e => {
      appState.accountSettings.autoSaveCodeHistory = !!e.target.checked;
      if (typeof saveAppState === "function") saveAppState();
    });
    bind("toggleDailyReminders", "change", e => {
      appState.accountSettings.dailyPracticeReminders = !!e.target.checked;
      if (typeof saveAppState === "function") saveAppState();
      showToast(e.target.checked ? "Daily practice nudges enabled" : "Daily practice nudges paused");
    });
    bind("copyProfileSummaryBtn", "click", () => {
      const sum = buildPlaintextSummary();
      if (typeof navigator !== "undefined" && navigator.clipboard) {
        navigator.clipboard.writeText(sum).catch(() => {});
      }
      showToast("Profile summary copied to clipboard");
    });

    // Privacy & PIN Controls
    bind("toggleHideEmail", "change", e => {
      appState.privacySettings.hideEmailInHeader = !!e.target.checked;
      if (typeof saveAppState === "function") saveAppState();
      render();
    });
    bind("togglePrivateMode", "change", e => {
      appState.privacySettings.privateActivityMode = !!e.target.checked;
      if (typeof saveAppState === "function") saveAppState();
      render();
      showToast(e.target.checked ? "Private Coding Mode active: timeline paused" : "Activity logging resumed");
    });
    bind("toggleTelemetry", "change", e => {
      appState.privacySettings.telemetryEnabled = !!e.target.checked;
      if (typeof saveAppState === "function") saveAppState();
      showToast(e.target.checked ? "Real-time skill telemetry enabled" : "Skill telemetry paused");
    });
    bind("openPinModalBtn", "click", openPinModal);
    bind("lockProfileNowBtn", "click", () => {
      sessionPinLockedManually = true;
      sessionPinUnlocked = false;
      render();
    });
    bind("profileUnlockPinBtn", "click", verifyAndUnlockProfile);
    bind("closePinModalBtn", "click", () => document.getElementById("securityPinModal").classList.remove("open"));
    bind("cancelPinModalBtn", "click", () => document.getElementById("securityPinModal").classList.remove("open"));
    bind("savePinModalBtn", "click", handleSavePin);
    bind("disablePinBtn", "click", handleDisablePin);
    bind("securityPinModal", "click", e => { if (e.target.id === "securityPinModal") e.target.classList.remove("open"); });

    // Signed-out Profile card routes to dedicated Login / Sign Up screens
    bind("profileGoLoginBtn", "click", () => {
      if (typeof navigateTo === "function") navigateTo("login", true);
    });
    bind("profileGoSignupBtn", "click", () => {
      if (typeof navigateTo === "function") navigateTo("signup", true);
    });

    // Email Verification Controls (Firebase accounts)
    bind("refreshVerifyStatusBtn", "click", async () => {
      const msgEl = document.getElementById("accountVerifyMsg");
      if (msgEl) { msgEl.style.display = "none"; msgEl.textContent = ""; }
      if (typeof PBrainAuth === "undefined" || !PBrainAuth.reloadUser) return;
      const btn = document.getElementById("refreshVerifyStatusBtn");
      if (btn) btn.disabled = true;
      try {
        const u = await PBrainAuth.reloadUser();
        renderAccountSecurity();
        if (msgEl) {
          const verified = !!(u && u.emailVerified);
          msgEl.style.color = verified ? "var(--emerald)" : "var(--text-secondary)";
          msgEl.textContent = verified ? "✓ Email verified! Your account status is up to date." : "Still not verified. Check your inbox or click Resend Email.";
          msgEl.style.display = "block";
        }
      } catch (err) {
        if (msgEl) {
          msgEl.style.color = "var(--rose)";
          msgEl.textContent = err && err.message ? err.message : "Could not refresh verification status.";
          msgEl.style.display = "block";
        }
      } finally {
        if (btn) btn.disabled = false;
      }
    });

    bind("resendVerifyEmailBtn", "click", async () => {
      const msgEl = document.getElementById("accountVerifyMsg");
      const btn = document.getElementById("resendVerifyEmailBtn");
      if (typeof PBrainAuth === "undefined" || !PBrainAuth.resendVerificationEmail) return;
      const now = Date.now();
      if (now < verifyCooldownUntil) {
        const waitSec = Math.ceil((verifyCooldownUntil - now) / 1000);
        if (msgEl) {
          msgEl.style.color = "var(--text-secondary)";
          msgEl.textContent = `Please wait ${waitSec}s before requesting another verification email.`;
          msgEl.style.display = "block";
        }
        return;
      }
      if (btn) btn.disabled = true;
      try {
        const res = await PBrainAuth.resendVerificationEmail();
        verifyCooldownUntil = Date.now() + 30000;
        if (msgEl) {
          msgEl.style.color = "var(--emerald)";
          msgEl.textContent = res.message || "Verification email sent.";
          msgEl.style.display = "block";
        }
        renderAccountSecurity();
      } catch (err) {
        if (msgEl) {
          msgEl.style.color = "var(--rose)";
          msgEl.textContent = err && err.message ? err.message : "Could not send verification email.";
          msgEl.style.display = "block";
        }
      } finally {
        if (btn) btn.disabled = false;
      }
    });

    // Change Password Modal
    const cpModal = document.getElementById("changePasswordModal");
    const closeCpModal = () => {
      if (!cpModal) return;
      cpModal.classList.remove("open");
      ["cpCurrentInput", "cpNewInput", "cpConfirmInput"].forEach(id => {
        const el = document.getElementById(id);
        if (el) { el.value = ""; el.type = "password"; }
      });
      const err = document.getElementById("changePasswordError");
      const ok = document.getElementById("changePasswordSuccess");
      if (err) { err.style.display = "none"; err.textContent = ""; }
      if (ok) { ok.style.display = "none"; ok.textContent = ""; }
    };
    bind("openChangePasswordBtn", "click", () => {
      if (isProfileLockedOrSignedOut()) return;
      closeCpModal();
      if (cpModal) cpModal.classList.add("open");
    });
    bind("closeChangePasswordModalBtn", "click", closeCpModal);
    bind("cancelChangePasswordBtn", "click", closeCpModal);
    bind("changePasswordModal", "click", e => { if (e.target.id === "changePasswordModal") closeCpModal(); });
    bind("changePasswordForm", "submit", async e => {
      e.preventDefault();
      const errEl = document.getElementById("changePasswordError");
      const okEl = document.getElementById("changePasswordSuccess");
      const submitBtn = document.getElementById("submitChangePasswordBtn");
      if (errEl) { errEl.style.display = "none"; errEl.textContent = ""; }
      if (okEl) { okEl.style.display = "none"; okEl.textContent = ""; }

      const curPw = document.getElementById("cpCurrentInput")?.value || "";
      const newPw = document.getElementById("cpNewInput")?.value || "";
      const confPw = document.getElementById("cpConfirmInput")?.value || "";
      if (!curPw) {
        if (errEl) { errEl.textContent = "Please enter your current password."; errEl.style.display = "block"; }
        return;
      }
      if (newPw.length < 8) {
        if (errEl) { errEl.textContent = "New password must be at least 8 characters long."; errEl.style.display = "block"; }
        return;
      }
      if (newPw !== confPw) {
        if (errEl) { errEl.textContent = "New passwords do not match."; errEl.style.display = "block"; }
        return;
      }
      if (typeof PBrainAuth === "undefined" || !PBrainAuth.changePassword) return;
      if (submitBtn) { submitBtn.disabled = true; submitBtn.textContent = "Updating..."; }
      try {
        await PBrainAuth.changePassword(curPw, newPw);
        ["cpCurrentInput", "cpNewInput", "cpConfirmInput"].forEach(id => {
          const el = document.getElementById(id);
          if (el) el.value = "";
        });
        if (okEl) { okEl.textContent = "✓ Password updated successfully."; okEl.style.display = "block"; }
        showToast("Account password updated");
      } catch (err) {
        if (errEl) {
          errEl.textContent = err && err.message ? err.message : "Could not update password.";
          errEl.style.display = "block";
        }
      } finally {
        if (submitBtn) { submitBtn.disabled = false; submitBtn.textContent = "Update Password"; }
      }
    });

    // Delete Account Modal (Reauthentication + explicit confirmation)
    const delModal = document.getElementById("deleteAccountModal");
    const closeDelModal = () => {
      if (!delModal) return;
      delModal.classList.remove("open");
      const pw = document.getElementById("deleteAccountPasswordInput");
      if (pw) { pw.value = ""; pw.type = "password"; }
      const word = document.getElementById("deleteAccountConfirmWord");
      if (word) word.value = "";
      const cb = document.getElementById("deleteAccountConfirmCheck");
      if (cb) cb.checked = false;
      const err = document.getElementById("deleteAccountError");
      if (err) { err.style.display = "none"; err.textContent = ""; }
    };
    bind("openDeleteAccountBtn", "click", () => {
      if (isProfileLockedOrSignedOut()) return;
      closeDelModal();
      const fbUser = typeof PBrainAuth !== "undefined" && PBrainAuth.getCurrentUser ? PBrainAuth.getCurrentUser() : null;
      const hasPw = fbUser && typeof PBrainAuth.hasPasswordProvider === "function" ? PBrainAuth.hasPasswordProvider(fbUser) : false;
      const pwWrap = document.getElementById("deleteAccountPasswordWrap");
      const gNote = document.getElementById("deleteAccountGoogleNote");
      if (pwWrap) pwWrap.style.display = hasPw ? "flex" : "none";
      if (gNote) gNote.style.display = (!hasPw && fbUser) ? "block" : "none";
      if (delModal) delModal.classList.add("open");
    });
    bind("closeDeleteAccountModalBtn", "click", closeDelModal);
    bind("cancelDeleteAccountBtn", "click", closeDelModal);
    bind("deleteAccountModal", "click", e => { if (e.target.id === "deleteAccountModal") closeDelModal(); });
    bind("deleteAccountForm", "submit", async e => {
      e.preventDefault();
      const errEl = document.getElementById("deleteAccountError");
      const submitBtn = document.getElementById("submitDeleteAccountBtn");
      if (errEl) { errEl.style.display = "none"; errEl.textContent = ""; }

      const word = (document.getElementById("deleteAccountConfirmWord")?.value || "").trim();
      const checked = !!document.getElementById("deleteAccountConfirmCheck")?.checked;
      const pw = document.getElementById("deleteAccountPasswordInput")?.value || "";
      const fbUser = typeof PBrainAuth !== "undefined" && PBrainAuth.getCurrentUser ? PBrainAuth.getCurrentUser() : null;
      const hasPw = fbUser && typeof PBrainAuth.hasPasswordProvider === "function" ? PBrainAuth.hasPasswordProvider(fbUser) : false;

      if (word !== "DELETE") {
        if (errEl) { errEl.textContent = 'Please type DELETE in uppercase to confirm account deletion.'; errEl.style.display = "block"; }
        return;
      }
      if (!checked) {
        if (errEl) { errEl.textContent = "Please check the confirmation box before deleting your account."; errEl.style.display = "block"; }
        return;
      }
      if (hasPw && !pw) {
        if (errEl) { errEl.textContent = "Please enter your current password to reauthenticate."; errEl.style.display = "block"; }
        return;
      }
      if (typeof PBrainAuth === "undefined" || !PBrainAuth.deleteAccount) return;
      if (submitBtn) { submitBtn.disabled = true; submitBtn.textContent = "Deleting Account..."; }
      try {
        await PBrainAuth.deleteAccount({ password: pw, useGoogleReauth: !hasPw });
        sessionPinUnlocked = false;
        sessionPinLockedManually = false;
        closeDelModal();
        render();
        if (typeof navigateTo === "function") navigateTo("login", false);
      } catch (err) {
        if (errEl) {
          errEl.textContent = err && err.message ? err.message : "Account deletion failed. Your account data was not wiped.";
          errEl.style.display = "block";
        }
      } finally {
        if (submitBtn) { submitBtn.disabled = false; submitBtn.textContent = "Delete Account Permanently"; }
      }
    });

    // Logout Confirmation Modal
    bind("logoutProfileBtn", "click", () => {
      const cb = document.getElementById("logoutClearActivityCheckbox");
      if (cb) cb.checked = false;
      document.getElementById("logoutConfirmModal").classList.add("open");
    });
    const closeLogout = () => document.getElementById("logoutConfirmModal").classList.remove("open");
    bind("closeLogoutModalBtn", "click", closeLogout);
    bind("cancelLogoutBtn", "click", closeLogout);
    bind("logoutConfirmModal", "click", e => { if (e.target.id === "logoutConfirmModal") closeLogout(); });
    bind("confirmLogoutBtn", "click", async () => {
      const clearAct = !!document.getElementById("logoutClearActivityCheckbox")?.checked;
      if (clearAct && appState && appState.telemetry) {
        appState.telemetry.recentActivity = [];
        appState.activities = [];
      }
      ["loginPasswordInput", "signupPasswordInput", "signupConfirmPasswordInput", "cpCurrentInput", "cpNewInput", "cpConfirmInput", "deleteAccountPasswordInput"].forEach(id => {
        const el = document.getElementById(id);
        if (el) { el.value = ""; el.type = "password"; }
      });

      const usingFirebase = typeof PBrainAuth !== "undefined" && ((PBrainAuth.getCurrentUser && PBrainAuth.getCurrentUser()) || appState.firebaseUid);
      if (usingFirebase && PBrainAuth.signOut) {
        await PBrainAuth.signOut({ clearActiveState: true });
      } else {
        appState.isLoggedIn = false;
        appState.authMode = null;
        appState.historyStack = [];
        if (typeof saveAppState === "function") saveAppState({ syncCloud: false });
      }
      sessionPinUnlocked = false;
      sessionPinLockedManually = false;

      // Clear stale input values so previous user email/name never leaks on the Login/Signup forms
      ["loginEmailInput", "signupNameInput", "signupEmailInput", "forgotEmailInput"].forEach(id => {
        const el = document.getElementById(id);
        if (el) el.value = "";
      });
      closeLogout();
      render();
      if (typeof navigateTo === "function") {
        navigateTo("login", false);
      }
    });

    // Reset Stats Confirmation Modal (23-field reset + Firestore sync when signed in)
    bind("resetProgressBtn", "click", () => {
      if (isProfileLockedOrSignedOut()) { showToast("Sign in and unlock your profile first."); return; }
      document.getElementById("resetStatsConfirmModal").classList.add("open");
    });
    const closeReset = () => document.getElementById("resetStatsConfirmModal").classList.remove("open");
    bind("closeResetModalBtn", "click", closeReset);
    bind("cancelResetStatsBtn", "click", closeReset);
    bind("resetStatsConfirmModal", "click", e => { if (e.target.id === "resetStatsConfirmModal") closeReset(); });
    bind("confirmResetStatsBtn", "click", async () => {
      if (isProfileLockedOrSignedOut()) { showToast("Sign in and unlock your profile first."); closeReset(); return; }
      if (typeof PBrainAuth !== "undefined" && PBrainAuth.syncResetState) {
        await PBrainAuth.syncResetState({ clearSavedItems: false });
      } else {
        appState.completedTrackIds = [];
        appState.completedLessonIds = [];
        appState.lastOpenedLessonByTrack = {};
        appState.bookmarkedTrackIds = [];
        appState.completedMilestones = [];
        appState.solvedDsaNumbers = [];
        appState.completedDsaTopicIds = [];
        appState.completedDsaNotesQuestionIds = [];
        appState.bookmarkedDsaNotesQuestionIds = [];
        appState.completedDsaNotesTopicIds = [];
        appState.ranAlgoIds = [];
        appState.exploredJavaFrameworkIds = [];
        appState.completedMissions = [];
        appState.completedCyberTopicIds = [];
        appState.completedCyberToolIds = [];
        appState.completedCyberLinuxIds = [];
        appState.completedCyberNetworkIds = [];
        appState.completedCyberCryptoIds = [];
        appState.reviewedCyberQaIds = [];
        appState.solvedPracticeIds = [];
        appState.completedCampusTopicIds = [];
        appState.cyberBestQuizPct = 0;
        appState.quizScore = 0;
        appState.quizHistory = [];
        appState.quizScoresByKey = {};
        appState.activities = [];
        appState.telemetry = createEmptyTelemetry();
        if (typeof saveAppState === "function") saveAppState();
      }
      closeReset();
      if (typeof renderHomePage === "function") renderHomePage();
      if (typeof renderLearnPage === "function") renderLearnPage();
      render();
      if (typeof PBrainProgress !== "undefined" && PBrainProgress.render) PBrainProgress.render();
      showToast("Coding statistics reset");
    });

    // Pre-Migration Recovery Backups
    bind("preMigrationBackupsList", "click", async e => {
      const btn = e.target && e.target.closest ? e.target.closest("[data-pre-mig-idx]") : null;
      if (!btn || typeof PBrainAuth === "undefined" || !PBrainAuth.restorePreMigrationBackup) return;
      const idx = Number(btn.getAttribute("data-pre-mig-idx"));
      const msg = document.getElementById("backupStatusMsg");
      const res = await PBrainAuth.restorePreMigrationBackup(idx);
      if (msg) {
        msg.style.color = res.ok ? "#059669" : "#e11d48";
        msg.textContent = res.ok
          ? `✓ Restored pre-migration backup (${res.restoredFrom || "recovery point"}).`
          : (res.message || "Restore failed.");
      }
      if (res.ok) {
        if (typeof renderHomePage === "function") renderHomePage();
        if (typeof renderLearnPage === "function") renderLearnPage();
        render();
        if (typeof PBrainProgress !== "undefined" && PBrainProgress.render) PBrainProgress.render();
      }
    });

    // Backup & Sync Bundle Modal
    bind("clearCacheBtn", "click", () => {
      if (typeof PBrainDataLoader !== "undefined") PBrainDataLoader.clearCache();
      render();
      const msg = document.getElementById("backupStatusMsg");
      if (msg) msg.textContent = "Cleared in-memory dataset cache.";
    });
    bind("exportBackupBtn", "click", async () => {
      const envelope = await buildSignedBackupEnvelope();
      const blob = new Blob([JSON.stringify(envelope, null, 2)], { type: "application/json" });
      const a = document.createElement("a");
      a.href = URL.createObjectURL(blob);
      a.download = "pbrain-verified-backup.json";
      a.click();
      const msg = document.getElementById("backupStatusMsg");
      if (msg) {
        msg.style.color = "var(--emerald)";
        msg.textContent = `✓ Exported SHA-256 verified backup (${envelope.sha256.slice(0, 12)}...).`;
      }
    });
    bind("importBackupInput", "change", async e => {
      const file = e.target.files && e.target.files[0];
      const msg = document.getElementById("backupStatusMsg");
      if (!file) return;
      try {
        const parsed = JSON.parse(await file.text());
        const res = await applyVerifiedEnvelope(parsed);
        if (msg) {
          msg.style.color = res.ok ? "#059669" : "#e11d48";
          msg.textContent = res.ok ? `✓ Verified SHA-256 (${res.checksum.slice(0, 12)}...) and restored PBrain profile & photo!` : res.message;
        }
      } catch (err) {
        if (msg) {
          msg.style.color = "#e11d48";
          msg.textContent = `Import error: ${err.message}`;
        }
      } finally { e.target.value = ""; }
    });

    // Sync Bundle Modal
    const syncModal = document.getElementById("syncBundleModal");
    const closeSync = () => syncModal && syncModal.classList.remove("open");
    bind("openSyncBundleBtn", "click", () => {
      document.getElementById("syncBundleInput").value = "";
      document.getElementById("syncBundleStatusMsg").textContent = "";
      syncModal.classList.add("open");
    });
    bind("closeSyncModalBtn", "click", closeSync);
    bind("closeSyncFooterBtn", "click", closeSync);
    bind("syncBundleModal", "click", e => { if (e.target.id === "syncBundleModal") closeSync(); });
    bind("copySyncBundleBtn", "click", async () => {
      const env = await buildSignedBackupEnvelope();
      const raw = JSON.stringify(env);
      const inp = document.getElementById("syncBundleInput");
      if (inp) inp.value = raw;
      if (typeof navigator !== "undefined" && navigator.clipboard) {
        navigator.clipboard.writeText(raw).catch(() => {});
      }
      const st = document.getElementById("syncBundleStatusMsg");
      if (st) {
        st.style.color = "#059669";
        st.textContent = `✓ Sync Bundle copied (${(raw.length / 1024).toFixed(1)} KB, SHA-256 ${env.sha256.slice(0, 10)}...). Paste on GitHub Pages or AI Studio to sync photo & stats!`;
      }
    });
    bind("applySyncBundleBtn", "click", async () => {
      const raw = (document.getElementById("syncBundleInput")?.value || "").trim();
      const st = document.getElementById("syncBundleStatusMsg");
      if (!raw) {
        if (st) { st.style.color = "#e11d48"; st.textContent = "Paste a PBrain Sync Bundle first."; }
        return;
      }
      try {
        const res = await applyVerifiedEnvelope(JSON.parse(raw));
        if (st) {
          st.style.color = res.ok ? "#059669" : "#e11d48";
          st.textContent = res.ok ? `✓ Verified & applied! Uploaded photo, ID (${appState.userId}) and progress synced.` : res.message;
        }
      } catch (err) {
        if (st) { st.style.color = "#e11d48"; st.textContent = `Invalid Sync Bundle: ${err.message}`; }
      }
    });
  }

  return {
    init() {
      ensureStateShape();
      bindEventsOnce();
      render();
    },
    render,
    ensureStateShape,
    setThemeMode(mode) { applyThemeMode(mode, true); },
    cycleThemeMode,
    setDefaultLang(langId) {
      ensureStateShape();
      appState.defaultLang = normalizeLangKey(langId);
      if (typeof compilerLang !== "undefined") compilerLang = appState.defaultLang;
      if (typeof saveAppState === "function") saveAppState();
      if (typeof renderCompilerControls === "function") renderCompilerControls();
      render();
      showToast(`Default sandbox language: ${langDisplayName(appState.defaultLang)}`);
    },
    openEditModal,
    openSkill(idx) {
      const fn = (window._pbrainSkillActions || [])[idx];
      if (typeof fn === "function") fn();
    },
    toggleBookmark,
    recordCodeExecution,
    recordPracticeSolved,
    recordBugHunterSolved,
    recordOutputMasterSolved,
    computeXpBreakdown,
    xpCalculator: PBrainXpCalculator,
    recordQuizCompleted,
    recordSavedQuizAttempt,
    resolveQuizMappings,
    recordTrackRunSkill,
    resolveDisplayStats,
    computeStreakDays,
    computeLanguageSkills,
    computeAchievements,
    formatRelativeTime,
    langDisplayName,
    normalizeLangKey,
    processAvatarFile,
    saveAvatarDataUrl,
    restoreAccountSnapshotIfMatches,
    buildSignedBackupEnvelope,
    applyVerifiedEnvelope,
    buildPlaintextSummary,
    hashPin,
    maskEmailForPrivacy,
    // Security helpers exposed for reuse & automated verification
    sanitizeAvatarDataUrl,
    validateBackupEnvelope,
    validateProfileFields,
    isProfileLockedOrSignedOut,
    renderAccountSecurity
  };
})();

if (typeof module !== "undefined" && module.exports) {
  module.exports = { PBrainProfile, PBrainXpCalculator: PBrainProfile.xpCalculator };
}
