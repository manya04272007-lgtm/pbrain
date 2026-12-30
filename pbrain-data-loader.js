// PBrain API Monitor (dev-only diagnostics) + Shared Data Loader with Caching & Deduplication
const PBrainApiMonitor = (() => {
  const MAX_EVENTS = 50;

  function isDevMode() {
    try {
      if (typeof window !== "undefined" && window.PBRAIN_DEV_DIAGNOSTICS === true) return true;
      if (typeof window !== "undefined" && window.PBRAIN_DEV_DIAGNOSTICS === false) return false;
      if (typeof location === "undefined") return true;
      const host = String(location.hostname || "").toLowerCase();
      return (
        host === "localhost" ||
        host === "127.0.0.1" ||
        host === "::1" ||
        host === "[::1]" ||
        host.endsWith(".run.app") ||
        location.protocol === "file:"
      );
    } catch (_) {
      return false;
    }
  }

  function createEmptyState() {
    return {
      totalHttpRequests: 0,
      requestsByService: Object.create(null),
      jsonFetches: 0,
      jsonCacheHits: 0,
      duplicateJsonFetchesAvoided: 0,
      compilerSubmissions: 0,
      compilerDuplicateSubmissionsBlocked: 0,
      compilerThrottledRequests: 0,
      compilerCancelledRequests: 0,
      failedRequests: 0,
      rateLimit429Count: 0,
      firestoreDocsReadObserved: 0,
      firestoreDocsWrittenObserved: 0,
      firestoreDocsDeletedObserved: 0,
      firestoreBatchesCommitted: 0,
      firestoreWritesSkippedByDiff: 0,
      firestoreWritesSkippedOffline: 0,
      recentEvents: []
    };
  }

  let state = createEmptyState();

  function pushEvent(type, service, detail) {
    if (!isDevMode()) return;
    // Never record tokens, keys, passwords, source code, or stdin.
    const safeDetail = String(detail || "").slice(0, 120);
    state.recentEvents.push({
      ts: Date.now(),
      type: String(type || "event"),
      service: String(service || "unknown"),
      detail: safeDetail
    });
    if (state.recentEvents.length > MAX_EVENTS) {
      state.recentEvents.shift();
    }
  }

  function bumpService(service) {
    const key = String(service || "other");
    state.requestsByService[key] = (state.requestsByService[key] || 0) + 1;
  }

  function recordHttpRequest(service, meta = {}) {
    state.totalHttpRequests++;
    bumpService(service);
    if (meta.status === 429) {
      state.rateLimit429Count++;
      state.failedRequests++;
      pushEvent("rate_limit_429", service, meta.label || "HTTP 429");
      return;
    }
    if (meta.failed) {
      state.failedRequests++;
      pushEvent("http_error", service, meta.label || `HTTP ${meta.status || "ERR"}`);
      return;
    }
    pushEvent("http_request", service, meta.label || "");
  }

  function recordJsonCacheHit(path, wasInFlight = false) {
    state.jsonCacheHits++;
    state.duplicateJsonFetchesAvoided++;
    pushEvent(wasInFlight ? "json_dedupe_inflight" : "json_cache_hit", "json_data", path);
  }

  function recordJsonFetch(path, failed = false, status = 200) {
    state.jsonFetches++;
    recordHttpRequest("json_data", { failed, status, label: path });
  }

  function recordCompilerSubmission(service, status = 200, failed = false) {
    state.compilerSubmissions++;
    recordHttpRequest(service, { failed, status, label: "compile_submit" });
  }

  function recordCompilerDuplicateBlocked(service) {
    state.compilerDuplicateSubmissionsBlocked++;
    pushEvent("compiler_dedupe_blocked", service || "compiler", "Identical in-flight run reused");
  }

  function recordCompilerThrottled(service, waitMs = 0) {
    state.compilerThrottledRequests++;
    pushEvent("compiler_throttled", service || "compiler", `Cooldown/throttle ${Math.round(waitMs)}ms`);
  }

  function recordCompilerCancelled(service) {
    state.compilerCancelledRequests++;
    pushEvent("compiler_cancelled", service || "compiler", "Cancelled by user/caller");
  }

  function recordFirestoreRead(count = 1, label = "get") {
    const n = Math.max(0, Math.round(Number(count) || 0));
    state.firestoreDocsReadObserved += n;
    bumpService("firestore_read");
    pushEvent("firestore_read", "firestore", `${label} (${n} op/doc est.)`);
  }

  function recordFirestoreWrite(docsCount = 1, deletesCount = 0, usedBatch = false, label = "write") {
    const w = Math.max(0, Math.round(Number(docsCount) || 0));
    const d = Math.max(0, Math.round(Number(deletesCount) || 0));
    state.firestoreDocsWrittenObserved += w;
    state.firestoreDocsDeletedObserved += d;
    if (usedBatch) state.firestoreBatchesCommitted++;
    bumpService("firestore_write");
    pushEvent("firestore_write", "firestore", `${label} (+${w}w/-${d}d${usedBatch ? " batch" : ""})`);
  }

  function recordFirestoreSkipped(reason = "diff", count = 1) {
    const n = Math.max(0, Math.round(Number(count) || 0));
    if (reason === "offline") {
      state.firestoreWritesSkippedOffline += n;
      pushEvent("firestore_skipped_offline", "firestore", `Skipped ${n} offline`);
    } else {
      state.firestoreWritesSkippedByDiff += n;
      pushEvent("firestore_skipped_diff", "firestore", `Skipped ${n} unchanged`);
    }
  }

  function getReport() {
    if (!isDevMode()) {
      return {
        enabled: false,
        note: "API diagnostics disabled in production. Set window.PBRAIN_DEV_DIAGNOSTICS = true to inspect."
      };
    }
    const loaderStats = typeof PBrainDataLoader !== "undefined" && PBrainDataLoader.getStats
      ? PBrainDataLoader.getStats()
      : null;
    const totalAttempts = state.jsonFetches + state.jsonCacheHits;
    const cacheHitPct = totalAttempts > 0 ? Math.round((state.jsonCacheHits / totalAttempts) * 100) : 0;

    return {
      enabled: true,
      generatedAt: new Date().toISOString(),
      measured: {
        totalHttpRequests: state.totalHttpRequests,
        requestsByService: { ...state.requestsByService },
        jsonFetches: state.jsonFetches,
        jsonCacheHits: state.jsonCacheHits,
        duplicateJsonFetchesAvoided: state.duplicateJsonFetchesAvoided,
        jsonCacheHitRatePct: cacheHitPct,
        cachedJsonFilesCount: loaderStats ? loaderStats.loadedCount : 0,
        compilerSubmissions: state.compilerSubmissions,
        compilerDuplicateSubmissionsBlocked: state.compilerDuplicateSubmissionsBlocked,
        compilerThrottledRequests: state.compilerThrottledRequests,
        compilerCancelledRequests: state.compilerCancelledRequests,
        failedRequests: state.failedRequests,
        rateLimit429Count: state.rateLimit429Count,
        firestoreDocsWrittenObserved: state.firestoreDocsWrittenObserved,
        firestoreDocsDeletedObserved: state.firestoreDocsDeletedObserved,
        firestoreBatchesCommitted: state.firestoreBatchesCommitted,
        firestoreWritesSkippedByDiff: state.firestoreWritesSkippedByDiff,
        firestoreWritesSkippedOffline: state.firestoreWritesSkippedOffline
      },
      estimates: {
        firestoreReadsObservedOps: state.firestoreDocsReadObserved,
        firestoreReadsNote: "Estimated client-side minimum ops; actual billed Firestore reads depend on returned savedItems document count and Firebase Console metrics.",
        firestoreWritesAvoidedNote: `At least ${state.firestoreWritesSkippedByDiff} unchanged document/sync writes skipped via change detection and ${state.firestoreWritesSkippedOffline} deferred while offline.`,
        compilerRateLimitNote: "Public free compiler endpoints (ce.judge0.com, extra-ce.judge0.com, wandbox.org, api.codapi.org) enforce undocumented shared rate limits."
      },
      recentEvents: [...state.recentEvents]
    };
  }

  function reset() {
    state = createEmptyState();
  }

  return {
    isDevMode,
    recordHttpRequest,
    recordJsonCacheHit,
    recordJsonFetch,
    recordCompilerSubmission,
    recordCompilerDuplicateBlocked,
    recordCompilerThrottled,
    recordCompilerCancelled,
    recordFirestoreRead,
    recordFirestoreWrite,
    recordFirestoreSkipped,
    getReport,
    reset
  };
})();

if (typeof window !== "undefined") {
  window.PBrainApiMonitor = PBrainApiMonitor;
}

const PBrainDataLoader = (() => {
  const cache = new Map();
  const inFlight = new Set();
  const fetchedAt = new Map();
  let stats = { requests: 0, cacheHits: 0, dedupedInFlight: 0, cachedKeys: [], lastError: null };

  const COURSE_FILE_MAP = {
    lang_c: "./data/c.json",
    lang_cpp: "./data/cpp.json",
    lang_python: "./data/python.json",
    lang_java: "./data/java.json",
    lang_html_css: "./data/html_css.json",
    r_programming: "./data/r.json",
    data_science: "./data/ds.json",
    machine_learning: "./data/ml.json",
    ai: "./data/ai.json",
    linux: "./data/linux.json",
    dsa: "./data/dsa.json",
    cyber_security: "./data/cyber.json",
    campus_prep: "./data/career_interview.json"
  };

  const COURSE_ID_ALIASES = {
    c: "lang_c",
    c_prog: "lang_c",
    cpp: "lang_cpp",
    "c++": "lang_cpp",
    cpp_prog: "lang_cpp",
    python: "lang_python",
    py: "lang_python",
    python_prog: "lang_python",
    java: "lang_java",
    java_prog: "lang_java",
    html: "lang_html_css",
    css: "lang_html_css",
    html_css: "lang_html_css",
    "html-css": "lang_html_css",
    web: "lang_html_css",
    r: "r_programming",
    r_prog: "r_programming",
    ds: "data_science",
    ml: "machine_learning",
    linux_cli: "linux",
    bash: "linux",
    cyber: "cyber_security",
    cybersecurity: "cyber_security",
    security: "cyber_security",
    interview: "campus_prep",
    placement: "campus_prep"
  };

  function resolveCourseId(rawId) {
    const cleaned = String(rawId || "").trim();
    if (!cleaned) return "";
    if (COURSE_FILE_MAP[cleaned]) return cleaned;
    const low = cleaned.toLowerCase();
    if (COURSE_FILE_MAP[low]) return low;
    if (COURSE_ID_ALIASES[low]) return COURSE_ID_ALIASES[low];
    const suffix = `/${low}.json`;
    const matched = Object.entries(COURSE_FILE_MAP).find(([, p]) => p.toLowerCase().endsWith(suffix));
    return matched ? matched[0] : "";
  }

  function resolveDataUrl(path, forceRefresh = false) {
    const raw = String(path || "").trim();
    let target = raw;
    try {
      if (typeof window !== "undefined" && window.location && /^https?:$/i.test(window.location.protocol)) {
        const baseHref = window.location.href.split("#")[0].split("?")[0];
        const dirBase = baseHref.endsWith("/") ? baseHref : baseHref.replace(/[^/]*$/, "");
        target = new URL(raw.replace(/^\.\//, ""), dirBase).toString();
      }
    } catch (_) {
      target = raw;
    }
    if (forceRefresh) {
      const sep = target.includes("?") ? "&" : "?";
      target = `${target}${sep}_cb=${Date.now()}`;
    }
    return target;
  }

  const INTERVIEW_BANK_FILES = [
    "./data/interview_languages_core.json",
    "./data/interview_languages_web_db.json",
    "./data/interview_tech_sys.json",
    "./data/interview_tech_data_sec.json",
    "./data/interview_placement_apt.json",
    "./data/interview_placement_rounds.json"
  ];
  let interviewBankPromise = null;

  async function loadJson(path, options = {}) {
    const forceRefresh = !!(options && options.forceRefresh);
    const ttlMs = options && typeof options.ttlMs === "number" ? options.ttlMs : 0;

    if (!forceRefresh && cache.has(path)) {
      const age = Date.now() - (fetchedAt.get(path) || 0);
      if (ttlMs <= 0 || age <= ttlMs || inFlight.has(path)) {
        const wasInFlight = inFlight.has(path);
        stats.cacheHits++;
        if (wasInFlight) stats.dedupedInFlight++;
        if (typeof PBrainApiMonitor !== "undefined" && PBrainApiMonitor.recordJsonCacheHit) {
          PBrainApiMonitor.recordJsonCacheHit(path, wasInFlight);
        }
        return cache.get(path);
      }
    }

    stats.requests++;
    inFlight.add(path);
    const promise = (async () => {
      try {
        const fetchOpts = forceRefresh ? { cache: "no-store" } : { cache: "default" };
        const fetchUrl = resolveDataUrl(path, forceRefresh);
        const res = await fetch(fetchUrl, fetchOpts);
        if (!res.ok) {
          if (typeof PBrainApiMonitor !== "undefined" && PBrainApiMonitor.recordJsonFetch) {
            PBrainApiMonitor.recordJsonFetch(path, true, res.status);
          }
          throw new Error(`HTTP ${res.status} fetching ${path}`);
        }
        const data = await res.json();
        if (!data || typeof data !== "object") {
          throw new Error(`Invalid JSON payload returned for ${path}`);
        }
        fetchedAt.set(path, Date.now());
        if (!stats.cachedKeys.includes(path)) stats.cachedKeys.push(path);
        stats.lastError = null;
        if (typeof PBrainApiMonitor !== "undefined" && PBrainApiMonitor.recordJsonFetch) {
          PBrainApiMonitor.recordJsonFetch(path, false, res.status || 200);
        }
        return data;
      } catch (err) {
        cache.delete(path);
        fetchedAt.delete(path);
        stats.lastError = err.message || String(err);
        if (typeof PBrainApiMonitor !== "undefined" && PBrainApiMonitor.recordJsonFetch && !/^HTTP \d+/.test(stats.lastError)) {
          PBrainApiMonitor.recordJsonFetch(path, true, 0);
        }
        throw err;
      } finally {
        inFlight.delete(path);
      }
    })();
    cache.set(path, promise);
    return promise;
  }

  async function loadInterviewBank(options = {}) {
    if (!options.forceRefresh && interviewBankPromise) return interviewBankPromise;
    interviewBankPromise = Promise.all(INTERVIEW_BANK_FILES.map(p => loadJson(p, options))).then(chunks => {
      const catMap = new Map();
      const qMap = new Map();
      const byCategory = Object.create(null);
      chunks.forEach(chunk => {
        (chunk && Array.isArray(chunk.categories) ? chunk.categories : []).forEach(c => {
          if (c && c.id && !catMap.has(c.id)) catMap.set(c.id, c);
        });
        (chunk && Array.isArray(chunk.questions) ? chunk.questions : []).forEach(q => {
          if (q && q.id && !qMap.has(q.id)) {
            qMap.set(q.id, q);
            if (!byCategory[q.category]) byCategory[q.category] = [];
            byCategory[q.category].push(q);
          }
        });
      });
      return {
        categories: Array.from(catMap.values()),
        questions: Array.from(qMap.values()),
        byCategory
      };
    }).catch(err => {
      interviewBankPromise = null;
      throw err;
    });
    return interviewBankPromise;
  }

  return {
    COURSE_FILE_MAP,
    COURSE_ID_ALIASES,
    INTERVIEW_BANK_FILES,
    resolveCourseId,
    resolveDataUrl,
    loadJson,
    loadCourse(courseId, options) {
      const resolved = resolveCourseId(courseId);
      const path = resolved ? COURSE_FILE_MAP[resolved] : null;
      if (!path) return Promise.reject(new Error(`Unknown course ID: ${courseId}`));
      return loadJson(path, options);
    },
    loadDsa(options) { return loadJson("./data/dsa.json", options); },
    loadDsaLessons(options) { return loadJson("./data/dsa_lessons.json", options); },
    loadCyber(options) { return loadJson("./data/cyber.json", options); },
    loadQuizzes(options) { return loadJson("./data/quizzes.json", options); },
    loadCareerInterview(options) { return loadJson("./data/career_interview.json", options); },
    loadInterviewBank,
    loadLinux(options) { return loadJson("./data/linux.json", options); },
    loadCoursePractice(options) { return loadJson("./data/course_practice.json", options); },
    loadBugHunter(options) { return loadJson("./data/bug_hunter.json", options); },
    loadOutputMaster(options) { return loadJson("./data/output_master.json", options); },
    loadSearchIndex(options) { return loadJson("./data/search_index.json", options); },
    invalidate(path) {
      cache.delete(path);
      fetchedAt.delete(path);
      stats.cachedKeys = stats.cachedKeys.filter(k => k !== path);
      if (INTERVIEW_BANK_FILES.includes(path)) interviewBankPromise = null;
    },
    clearCache() {
      cache.clear();
      inFlight.clear();
      fetchedAt.clear();
      interviewBankPromise = null;
      stats.cachedKeys = [];
      stats.lastError = null;
    },
    getStats() {
      return {
        loadedCount: stats.cachedKeys.length,
        cachedFiles: [...stats.cachedKeys],
        totalRequests: stats.requests,
        cacheHits: stats.cacheHits,
        dedupedInFlight: stats.dedupedInFlight,
        lastError: stats.lastError
      };
    }
  };
})();
