// PBrain Data Loader — Lazy-loads extracted curriculum, DSA, Cyber, Quizzes, Career & Search JSON datasets
const PBrainDataLoader = (() => {
  const cache = new Map();
  let stats = { requests: 0, cachedKeys: [], lastError: null };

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

  async function loadJson(path) {
    if (cache.has(path)) return cache.get(path);
    stats.requests++;
    const promise = (async () => {
      try {
        const res = await fetch(path, { cache: "default" });
        if (!res.ok) throw new Error(`HTTP ${res.status} fetching ${path}`);
        const data = await res.json();
        if (!stats.cachedKeys.includes(path)) stats.cachedKeys.push(path);
        stats.lastError = null;
        return data;
      } catch (err) {
        cache.delete(path);
        stats.lastError = err.message || String(err);
        throw err;
      }
    })();
    cache.set(path, promise);
    return promise;
  }

  return {
    COURSE_FILE_MAP,
    loadJson,
    loadCourse(courseId) {
      let path = COURSE_FILE_MAP[courseId];
      if (!path && courseId) {
        const suffix = `/${courseId}.json`;
        path = Object.values(COURSE_FILE_MAP).find(p => p.endsWith(suffix));
      }
      if (!path) return Promise.reject(new Error(`Unknown course ID: ${courseId}`));
      return loadJson(path);
    },
    loadDsa() { return loadJson("./data/dsa.json"); },
    loadCyber() { return loadJson("./data/cyber.json"); },
    loadQuizzes() { return loadJson("./data/quizzes.json"); },
    loadCareerInterview() { return loadJson("./data/career_interview.json"); },
    loadLinux() { return loadJson("./data/linux.json"); },
    loadCoursePractice() { return loadJson("./data/course_practice.json"); },
    loadSearchIndex() { return loadJson("./data/search_index.json"); },
    clearCache() {
      cache.clear();
      stats.cachedKeys = [];
      stats.lastError = null;
    },
    getStats() {
      return {
        loadedCount: stats.cachedKeys.length,
        cachedFiles: [...stats.cachedKeys],
        totalRequests: stats.requests,
        lastError: stats.lastError
      };
    }
  };
})();
