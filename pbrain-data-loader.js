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

  const INTERVIEW_BANK_FILES = [
    "./data/interview_languages_core.json",
    "./data/interview_languages_web_db.json",
    "./data/interview_tech_sys.json",
    "./data/interview_tech_data_sec.json",
    "./data/interview_placement_apt.json",
    "./data/interview_placement_rounds.json"
  ];
  let interviewBankPromise = null;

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

  async function loadInterviewBank() {
    if (interviewBankPromise) return interviewBankPromise;
    interviewBankPromise = Promise.all(INTERVIEW_BANK_FILES.map(loadJson)).then(chunks => {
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
    INTERVIEW_BANK_FILES,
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
    loadDsaLessons() { return loadJson("./data/dsa_lessons.json"); },
    loadCyber() { return loadJson("./data/cyber.json"); },
    loadQuizzes() { return loadJson("./data/quizzes.json"); },
    loadCareerInterview() { return loadJson("./data/career_interview.json"); },
    loadInterviewBank,
    loadLinux() { return loadJson("./data/linux.json"); },
    loadCoursePractice() { return loadJson("./data/course_practice.json"); },
    loadSearchIndex() { return loadJson("./data/search_index.json"); },
    clearCache() {
      cache.clear();
      interviewBankPromise = null;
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
