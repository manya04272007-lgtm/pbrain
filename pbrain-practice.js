// PBrain Course-Specific Practice Zone + 1:1 Android CodingPracticeScreen.kt Parity
// Strict course isolation across all 14 PBrain courses + General mode, real execution via PBrainCompiler,
// sequential Test-Case Grader (Android CCourseViewModel parity), and HtmlCssCodeEngine validation + live preview.

const PBrainHtmlCssEngine = (() => {
  const VOID_TAGS = new Set([
    "area", "base", "br", "col", "embed", "hr", "img", "input",
    "link", "meta", "param", "source", "track", "wbr"
  ]);
  const DEPRECATED_TAGS = new Set(["font", "center", "marquee", "blink", "strike"]);

  function stripScriptTags(raw) {
    return String(raw || "")
      .replace(/<script\b[^>]*>[\s\S]*?<\/script>/gi, "")
      .replace(/<script\b[^>]*>/gi, "")
      .replace(/\son[a-z]+\s*=\s*("[^"]*"|'[^']*'|[^\s>]+)/gi, "");
  }

  function validateHtml(html) {
    const src = String(html || "");
    const diagnostics = [];
    if (!src.trim()) {
      return { valid: false, diagnostics: [{ level: "error", message: "HTML editor is empty. Add semantic HTML markup." }] };
    }

    const imgTags = src.match(/<img\b[^>]*>/gi) || [];
    imgTags.forEach(tag => {
      if (!/\balt\s*=/i.test(tag)) {
        diagnostics.push({ level: "warn", message: "Image tag <img> is missing an accessibility alt=\"...\" attribute." });
      }
    });

    const stack = [];
    const tagRe = /<!--[\s\S]*?-->|<\/?\s*([a-zA-Z][a-zA-Z0-9-]*)\b([^>]*)>/g;
    let m;
    while ((m = tagRe.exec(src)) !== null) {
      if (m[0].startsWith("<!--")) continue;
      const full = m[0];
      const tagName = m[1].toLowerCase();
      if (DEPRECATED_TAGS.has(tagName)) {
        diagnostics.push({ level: "warn", message: `Deprecated tag <${tagName}> found; prefer CSS styling instead.` });
      }
      const isClose = full.startsWith("</");
      const isSelfClosing = VOID_TAGS.has(tagName) || /\/\s*>$/.test(full);
      if (isClose) {
        if (!stack.length) {
          diagnostics.push({ level: "error", message: `Unexpected closing tag </${tagName}> with no matching opening tag.` });
        } else if (stack[stack.length - 1] === tagName) {
          stack.pop();
        } else {
          const idx = stack.lastIndexOf(tagName);
          if (idx >= 0) {
            const unclosed = stack.splice(idx + 1);
            stack.pop();
            diagnostics.push({ level: "warn", message: `Closed </${tagName}> before closing <${unclosed.join(">, <")}>.` });
          } else {
            diagnostics.push({ level: "error", message: `Stray closing tag </${tagName}>.` });
          }
        }
      } else if (!isSelfClosing) {
        stack.push(tagName);
      }
    }
    if (stack.length) {
      diagnostics.push({ level: "warn", message: `Unclosed HTML tag(s): ${stack.map(t => `<${t}>`).join(", ")}.` });
    }

    const hasError = diagnostics.some(d => d.level === "error");
    return { valid: !hasError, diagnostics };
  }

  function validateCss(css) {
    const src = String(css || "");
    const diagnostics = [];
    let braceDepth = 0;
    let inComment = false;
    let inQuote = null;

    for (let i = 0; i < src.length; i++) {
      const c = src[i];
      const next = src[i + 1] || "";
      if (inComment) {
        if (c === "*" && next === "/") { inComment = false; i++; }
        continue;
      }
      if (inQuote) {
        if (c === inQuote && src[i - 1] !== "\\") inQuote = null;
        continue;
      }
      if (c === "/" && next === "*") { inComment = true; i++; continue; }
      if (c === "'" || c === '"') { inQuote = c; continue; }
      if (c === "{") braceDepth++;
      else if (c === "}") {
        braceDepth--;
        if (braceDepth < 0) {
          diagnostics.push({ level: "error", message: "Unexpected closing brace '}' in CSS." });
          braceDepth = 0;
        }
      }
    }
    if (inComment) diagnostics.push({ level: "error", message: "Unclosed CSS block comment /* ... */." });
    if (braceDepth > 0) diagnostics.push({ level: "error", message: `Missing ${braceDepth} closing brace '}' in CSS.` });

    const blockRe = /\{([^}]*)\}/g;
    let bm;
    while ((bm = blockRe.exec(src)) !== null) {
      const body = bm[1].replace(/\/\*[\s\S]*?\*\//g, "").trim();
      if (!body) continue;
      const lines = body.split("\n").map(l => l.trim()).filter(l => l && !l.startsWith("@"));
      lines.forEach((line, idx) => {
        if (line.includes("{") || line.includes("}")) return;
        if (!line.includes(":")) {
          diagnostics.push({ level: "warn", message: `CSS declaration "${line.slice(0, 36)}" appears to miss ':'.` });
        } else if (idx < lines.length - 1 && !line.endsWith(";") && !line.endsWith(",")) {
          diagnostics.push({ level: "warn", message: `CSS declaration "${line.slice(0, 36)}" may be missing a trailing ';'.` });
        }
      });
    }

    const hasError = diagnostics.some(d => d.level === "error");
    return { valid: !hasError, diagnostics };
  }

  function buildCombinedDocument(html, css) {
    const safeHtml = stripScriptTags(html);
    const safeCss = String(css || "").replace(/<\/style>/gi, "");
    const bodyContent = safeHtml.trim() || "<p style='color:#64748b;font-family:sans-serif;'>Add HTML markup to preview.</p>";
    return `<!doctype html><html><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><style>body{font-family:system-ui,-apple-system,Segoe UI,Roboto,sans-serif;margin:12px;color:#0f172a;background:#ffffff;}\n${safeCss}</style></head><body>\n${bodyContent}\n</body></html>`;
  }

  function evaluateExercise(exercise, html, css) {
    const htmlCheck = validateHtml(html);
    const cssCheck = validateCss(css);
    const htmlLower = String(html || "").toLowerCase();
    const cssLower = String(css || "").toLowerCase();

    const reqHtml = Array.isArray(exercise && exercise.requiredHtmlTokens) ? exercise.requiredHtmlTokens : [];
    const reqCss = Array.isArray(exercise && exercise.requiredCssTokens) ? exercise.requiredCssTokens : [];

    const matchedHtmlTokens = [];
    const missingHtmlTokens = [];
    reqHtml.forEach(tok => {
      if (htmlLower.includes(String(tok).toLowerCase())) matchedHtmlTokens.push(tok);
      else missingHtmlTokens.push(tok);
    });

    const matchedCssTokens = [];
    const missingCssTokens = [];
    reqCss.forEach(tok => {
      if (cssLower.includes(String(tok).toLowerCase())) matchedCssTokens.push(tok);
      else missingCssTokens.push(tok);
    });

    const tokensOk = missingHtmlTokens.length === 0 && missingCssTokens.length === 0;
    const structureOk = htmlCheck.valid && cssCheck.valid;
    const passed = structureOk && tokensOk;
    const previewDoc = buildCombinedDocument(html, css);

    let summaryMessage = passed
      ? `✓ All ${reqHtml.length + reqCss.length} HTML/CSS checks passed with clean syntax!`
      : [
          !structureOk ? "Fix syntax/structure errors in HTML or CSS." : "",
          missingHtmlTokens.length ? `Missing HTML token(s): ${missingHtmlTokens.join(", ")}` : "",
          missingCssTokens.length ? `Missing CSS token(s): ${missingCssTokens.join(", ")}` : ""
        ].filter(Boolean).join(" • ");

    return {
      passed,
      structureOk,
      tokensOk,
      htmlDiagnostics: htmlCheck.diagnostics,
      cssDiagnostics: cssCheck.diagnostics,
      matchedHtmlTokens,
      missingHtmlTokens,
      matchedCssTokens,
      missingCssTokens,
      previewDoc,
      summaryMessage
    };
  }

  return {
    stripScriptTags,
    validateHtml,
    validateCss,
    buildCombinedDocument,
    evaluateExercise
  };
})();

const PBrainPracticeEngine = (() => {
  const COURSE_ORDER = [
    "all",
    "lang_c",
    "lang_cpp",
    "lang_python",
    "lang_java",
    "r_programming",
    "lang_html_css",
    "sql_dbms",
    "dsa",
    "linux",
    "cyber_security",
    "data_science",
    "machine_learning",
    "ai",
    "campus_prep"
  ];

  const COURSE_META = {
    all: { id: "all", label: "All / General", short: "All", color: "#2563EB", allowedLanguages: null, desc: "Cross-language coding challenges, Bug Hunts & Guess the Output" },
    lang_c: { id: "lang_c", label: "C Programming", short: "C", color: "#2563EB", allowedLanguages: ["c"], desc: "C pointers, loops, strings & algorithms" },
    lang_cpp: { id: "lang_cpp", label: "C++", short: "C++", color: "#7C3AED", allowedLanguages: ["cpp"], desc: "C++ STL vectors, maps, OOP & competitive coding" },
    lang_python: { id: "lang_python", label: "Python", short: "Py", color: "#059669", allowedLanguages: ["python"], desc: "Pythonic data structures, comprehensions & logic" },
    lang_java: { id: "lang_java", label: "Java", short: "Java", color: "#D97706", allowedLanguages: ["java"], desc: "Java OOP, Collections, strings & algorithms" },
    r_programming: { id: "r_programming", label: "R Programming", short: "R", color: "#0284C7", allowedLanguages: ["r"], desc: "R statistics, data frames & 12 plot visualizations" },
    lang_html_css: { id: "lang_html_css", label: "HTML & CSS", short: "Web", color: "#E11D48", allowedLanguages: ["html"], desc: "Live dual HTML5 + CSS3 exercises & DOM validator" },
    sql_dbms: { id: "sql_dbms", label: "SQL / DBMS", short: "SQL", color: "#0D9488", allowedLanguages: ["sql"], desc: "Real SQLite 3 queries: JOINs, GROUP BY, windows & transactions" },
    dsa: { id: "dsa", label: "DSA", short: "DSA", color: "#4F46E5", allowedLanguages: ["c", "cpp", "java", "python"], desc: "37 DSA problems across C, C++, Java & Python" },
    linux: { id: "linux", label: "Linux", short: "CLI", color: "#0284C7", allowedLanguages: ["bash", "c"], desc: "Bash CLI text pipelines & POSIX C systems coding" },
    cyber_security: { id: "cyber_security", label: "Cyber Security", short: "Sec", color: "#0F766E", allowedLanguages: ["python", "c", "java", "bash"], desc: "20 Python Security Labs & 23 Defensive Code Samples" },
    data_science: { id: "data_science", label: "Data Science", short: "DS", color: "#059669", allowedLanguages: ["python", "r", "sql"], desc: "Pandas/Matplotlib EDA, R stats & SQL cohort analytics" },
    machine_learning: { id: "machine_learning", label: "Machine Learning", short: "ML", color: "#E11D48", allowedLanguages: ["python"], desc: "Gradient descent, metrics, trees & neural math in Python" },
    ai: { id: "ai", label: "Artificial Intelligence", short: "AI", color: "#D97706", allowedLanguages: ["python"], desc: "Graph search (BFS/A*), minimax, attention & softmax in Python" },
    campus_prep: { id: "campus_prep", label: "Campus Interview Prep", short: "Prep", color: "#EA580C", allowedLanguages: ["python", "cpp", "java"], desc: "Placement coding rounds with multi-language solutions" }
  };

  const COURSE_ALIASES = {
    general: "all",
    c: "lang_c",
    cpp: "lang_cpp",
    "c++": "lang_cpp",
    python: "lang_python",
    py: "lang_python",
    java: "lang_java",
    html: "lang_html_css",
    html_css: "lang_html_css",
    css: "lang_html_css",
    r: "r_programming",
    sql: "sql_dbms",
    dbms: "sql_dbms",
    ds: "data_science",
    ml: "machine_learning",
    cyber: "cyber_security",
    interview: "campus_prep",
    interview_prep: "campus_prep"
  };

  function resolveCourseId(rawId) {
    if (!rawId) return "all";
    const clean = String(rawId).trim().toLowerCase();
    if (COURSE_META[clean]) return clean;
    if (COURSE_ALIASES[clean]) return COURSE_ALIASES[clean];
    return "all";
  }

  function normalizeOutput(raw) {
    return String(raw == null ? "" : raw)
      .replace(/\r\n/g, "\n")
      .split("\n")
      .map(line => line.replace(/[ \t]+$/g, ""))
      .join("\n")
      .trim();
  }

  function mapCyberLanguage(rawLang) {
    const s = String(rawLang || "python").toLowerCase();
    if (s.includes("bash") || s.includes("shell") || s.includes("sh")) return "bash";
    if (s.includes("c++") || s.includes("cpp")) return "cpp";
    if (s === "c") return "c";
    if (s.includes("java") && !s.includes("javascript")) return "java";
    if (s.includes("sql")) return "sql";
    return "python";
  }

  function isCourseProblemSolved(courseId, problemId) {
    const ids = (typeof appState !== "undefined" && appState.telemetry && Array.isArray(appState.telemetry.solvedPracticeIds))
      ? appState.telemetry.solvedPracticeIds : [];
    const targetIds = [
      String(problemId),
      `prac_${problemId}`,
      `prac_${courseId}_${problemId}`,
      `course_${courseId}_${problemId}`
    ];
    if (courseId === "dsa") {
      const m = String(problemId).match(/(\d+)/);
      if (m) {
        const num = Number(m[1]);
        targetIds.push(`dsa_${num}`);
        if (typeof appState !== "undefined" && Array.isArray(appState.solvedDsaNumbers) && appState.solvedDsaNumbers.includes(num)) {
          return true;
        }
      }
    }
    return targetIds.some(k => ids.includes(k));
  }

  function recordProblemSolved(courseId, problem, langId) {
    if (!problem) return;
    const solveKey = courseId === "all"
      ? `prac_${problem.id}`
      : courseId === "dsa"
        ? `dsa_${problem.number || problem.id}`
        : `prac_${courseId}_${problem.id}`;

    if (courseId === "dsa" && problem.number && typeof appState !== "undefined") {
      if (!Array.isArray(appState.solvedDsaNumbers)) appState.solvedDsaNumbers = [];
      if (!appState.solvedDsaNumbers.includes(problem.number)) {
        appState.solvedDsaNumbers.push(problem.number);
      }
    }

    if (typeof PBrainProfile !== "undefined" && PBrainProfile.recordPracticeSolved) {
      PBrainProfile.recordPracticeSolved(solveKey, `${problem.title}`, langId || problem.language || "python");
    } else if (typeof recordActivity === "function") {
      recordActivity(`Solved ${problem.title}`);
    }
    if (typeof renderHomeStats === "function") renderHomeStats();
    if (typeof PBrainProgress !== "undefined" && PBrainProgress.render) PBrainProgress.render();
  }

  function evaluateSingleRun(problem, code, res) {
    const reqTokens = Array.isArray(problem && problem.requiredTokens) ? problem.requiredTokens : [];
    const codeStr = String(code || "");
    const missingTokens = reqTokens.filter(tok => !codeStr.includes(String(tok)));
    const stdoutNorm = normalizeOutput(res && res.stdout);
    const candidates = [];
    if (problem && Array.isArray(problem.expectedVariants)) candidates.push(...problem.expectedVariants);
    if (problem && problem.sampleOutput) candidates.push(problem.sampleOutput);
    if (problem && problem.expectedOutput) candidates.push(problem.expectedOutput);

    const cleanCandidates = candidates.map(c => normalizeOutput(c)).filter(Boolean);
    const hasVisualOutput = !!(res && ((res.plots && res.plots.length) || (res.plotlyCharts && res.plotlyCharts.length) || (res.dataTables && res.dataTables.length)));

    const hasCompileErr = !!(res && res.compileError && String(res.compileError).trim());
    if (!res || !res.success || hasCompileErr) {
      return { passed: false, matchesExpected: false, missingTokens };
    }

    let matchesExpected = false;
    if (cleanCandidates.length > 0) {
      matchesExpected = cleanCandidates.some(exp => stdoutNorm === exp);
    } else if (hasVisualOutput || stdoutNorm.length > 0 || res.isHtmlPreview) {
      matchesExpected = missingTokens.length === 0;
    }

    return {
      passed: matchesExpected && missingTokens.length === 0,
      matchesExpected,
      missingTokens
    };
  }

  async function gradeTestCasesSequentially(problem, langId, code, fallbackStdin, onProgress) {
    const rawTests = Array.isArray(problem && problem.testCases) && problem.testCases.length
      ? problem.testCases
      : (problem && (problem.sampleOutput || problem.expectedOutput)
          ? [{ label: "Sample Test Case", stdin: problem.sampleInput != null ? problem.sampleInput : (fallbackStdin || ""), expectedOutput: problem.sampleOutput || problem.expectedOutput }]
          : []);

    if (!rawTests.length) {
      if (typeof onProgress === "function") onProgress(0, 1, "Executing verification...");
      const res = await PBrainCompiler.execute(langId, code, fallbackStdin || "");
      const evalRes = evaluateSingleRun(problem, code, res);
      const passed = !!evalRes.passed;
      const stderrText = res && res.runtimeError ? String(res.runtimeError).trim() : "";
      const compileText = res && res.compileError ? String(res.compileError).trim() : "";
      const item = {
        label: problem && problem.id === "ds_prac_07" ? "Visual Plot & DataFrame Check" : "Execution Verification",
        stdin: fallbackStdin || "",
        expectedOutput: "(Generated figure, table, or stdout with required constructs)",
        actualOutput: normalizeOutput(res.stdout) || (res.plots && res.plots.length ? `[Generated ${res.plots.length} plot(s)]` : ""),
        passed,
        error: passed
          ? ""
          : (compileText || stderrText || (evalRes.missingTokens.length ? `Missing required constructs: ${evalRes.missingTokens.join(", ")}` : (!res.success ? "Non-zero exit status" : ""))),
        stderrNote: passed ? stderrText : ""
      };
      return {
        allPassed: passed,
        passedCount: passed ? 1 : 0,
        totalCount: 1,
        firstErr: passed ? "" : item.error,
        results: [item],
        lastRawRes: res
      };
    }

    const results = [];
    let lastRawRes = null;
    let firstErr = "";
    const reqTokens = Array.isArray(problem && problem.requiredTokens) ? problem.requiredTokens : [];
    const missingTokens = reqTokens.filter(tok => !String(code || "").includes(String(tok)));

    const stdinCache = new Map();
    for (let i = 0; i < rawTests.length; i++) {
      const tc = rawTests[i];
      if (firstErr) {
        results.push({
          label: tc.label || `Test ${i + 1}`,
          stdin: tc.stdin || "",
          expectedOutput: normalizeOutput(tc.expectedOutput),
          actualOutput: "",
          passed: false,
          error: firstErr,
          stderrNote: ""
        });
        continue;
      }
      if (typeof onProgress === "function") {
        onProgress(i, rawTests.length, `Running ${tc.label || `Test #${i + 1}`} (${i + 1}/${rawTests.length})...`);
      }
      const stdinStr = tc.stdin != null ? String(tc.stdin) : "";
      let res;
      if (stdinCache.has(stdinStr)) {
        res = stdinCache.get(stdinStr);
      } else {
        res = await PBrainCompiler.execute(langId, code, stdinStr, { isBatchTest: true });
        stdinCache.set(stdinStr, res);
      }
      lastRawRes = res;

      const compileErr = res && res.compileError ? String(res.compileError).trim() : "";
      const runtimeErr = res && res.runtimeError ? String(res.runtimeError).trim() : "";

      if (compileErr || !res || !res.success) {
        firstErr = compileErr
          ? `Compilation Error: ${compileErr}`
          : (runtimeErr || `Execution failed (${(res && res.status) || "non-zero exit"})`);
        results.push({
          label: tc.label || `Test ${i + 1}`,
          stdin: tc.stdin || "",
          expectedOutput: normalizeOutput(tc.expectedOutput),
          actualOutput: normalizeOutput(res && res.stdout),
          passed: false,
          error: firstErr,
          stderrNote: ""
        });
        for (let k = i + 1; k < rawTests.length; k++) {
          results.push({
            label: rawTests[k].label || `Test ${k + 1}`,
            stdin: rawTests[k].stdin || "",
            expectedOutput: normalizeOutput(rawTests[k].expectedOutput),
            actualOutput: "",
            passed: false,
            error: firstErr,
            stderrNote: ""
          });
        }
        break;
      }

      const expectedNorm = normalizeOutput(tc.expectedOutput);
      const actualNorm = normalizeOutput(res.stdout);
      // Determine success by exit code (res.success), empty compile error, expected output match, and required tokens.
      const ok = !!(res.success && !compileErr && actualNorm === expectedNorm && missingTokens.length === 0);

      results.push({
        label: tc.label || `Test ${i + 1}`,
        stdin: tc.stdin || "",
        expectedOutput: expectedNorm,
        actualOutput: actualNorm,
        passed: ok,
        error: ok
          ? ""
          : (missingTokens.length ? `Missing required tokens: ${missingTokens.join(", ")}` : runtimeErr),
        stderrNote: ok ? runtimeErr : ""
      });

      if (i < rawTests.length - 1) {
        await new Promise(resolve => setTimeout(resolve, 250));
      }
    }

    const passedCount = results.filter(r => r.passed).length;
    return {
      allPassed: passedCount === results.length && results.length > 0,
      passedCount,
      totalCount: results.length,
      firstErr,
      results,
      lastRawRes
    };
  }

  return {
    COURSE_ORDER,
    COURSE_META,
    resolveCourseId,
    normalizeOutput,
    mapCyberLanguage,
    isCourseProblemSolved,
    recordProblemSolved,
    evaluateSingleRun,
    gradeTestCasesSequentially
  };
})();

const PBrainPractice = (() => {
  const PROBLEM_CHALLENGE_MAP = {
    p1: "code_b_two_sum",
    p2: "code_i_valid_parens",
    p3: "code_a_max_subarray"
  };

  const LANG_ORDER = ["c", "cpp", "java", "python", "r", "sql", "html", "bash", "kotlin", "javascript", "csharp", "go", "ruby", "php"];

  const state = {
    data: null,
    coursePracticeData: null,
    dsaData: null,
    cyberData: null,
    loadingSources: false,
    loadError: "",

    activeCourseId: "all", // "all" | any of 14 course IDs
    mode: "coding_problems", // "coding_problems" | "find_the_bug" | "guess_the_output"
    difficultyFilter: "ALL", // "ALL" | "EASY" | "MEDIUM" | "HARD"
    courseSubFilter: "ALL", // used for Cyber (ALL/LABS/SAMPLES) or R (PROBLEMS/PLOTS)

    activeProblemId: "p1",
    requestedProblemId: null,
    activeLang: "kotlin",
    activeCodeTab: 0, // 0 = Workspace / Editor, 1 = Reference Solution & Notes
    activeSolutionLang: "summary",
    showHint: false,

    codeInput: "",
    cssInput: "",
    stdinInput: "",
    isRunning: false,
    isGrading: false,
    gradeStatusText: "",
    runOutputMessage: null,
    runOutputIsError: false,
    runResultRaw: null,
    runExpectedPassed: false,
    testResults: null,
    htmlCssEval: null,

    copyCodeFlash: false,
    copyOutFlash: false,
    bugSelections: {},
    outputSelections: {}
  };

  function getOrderedLanguages() {
    const all = (typeof PBrainCompiler !== "undefined" && Array.isArray(PBrainCompiler.LANGUAGES))
      ? PBrainCompiler.LANGUAGES : [];
    const map = new Map(all.map(l => [l.id, l]));
    const ordered = LANG_ORDER.map(id => map.get(id)).filter(Boolean);
    all.forEach(l => { if (!LANG_ORDER.includes(l.id)) ordered.push(l); });
    return ordered;
  }

  function getLangSpec(langId) {
    const ordered = getOrderedLanguages();
    return ordered.find(l => l.id === langId) || ordered[0] || { id: "kotlin", name: "Kotlin", fileName: "Main.kt" };
  }

  function getGeneralProblemsList() {
    if (!state.data) return [];
    const hp = (state.data.homePractice && Array.isArray(state.data.homePractice.practiceProblems))
      ? state.data.homePractice.practiceProblems : [];
    const cc = Array.isArray(state.data.codingChallenges) ? state.data.codingChallenges : [];

    return hp.map(p => {
      const linked = cc.find(c => c.id === PROBLEM_CHALLENGE_MAP[p.id]);
      const byLang = {};
      if (p.starterCode) byLang.kotlin = p.starterCode;
      if (linked && linked.starterCodeByLang) {
        if (linked.starterCodeByLang.PYTHON) byLang.python = linked.starterCodeByLang.PYTHON;
        if (linked.starterCodeByLang.CPP) byLang.cpp = linked.starterCodeByLang.CPP;
        if (linked.starterCodeByLang.JAVA) byLang.java = linked.starterCodeByLang.JAVA;
      }
      const refByLang = {};
      if (linked && linked.referenceSolutionByLang) {
        Object.keys(linked.referenceSolutionByLang).forEach(k => {
          refByLang[k.toLowerCase()] = linked.referenceSolutionByLang[k];
        });
      }
      const expectedVariants = [p.sampleOutput];
      if (linked && linked.sampleOutput && !expectedVariants.includes(linked.sampleOutput)) {
        expectedVariants.push(linked.sampleOutput);
      }
      if (String(p.sampleOutput).toLowerCase() === "true") expectedVariants.push("True");
      return {
        ...p,
        courseId: "all",
        topicTag: p.topic,
        problemDescription: p.description,
        constraints: linked ? linked.constraints : "",
        hint: linked ? linked.hint : "",
        complexityAnalysis: linked ? linked.complexityAnalysis : "",
        starterByLang: byLang,
        referenceByLang: refByLang,
        expectedVariants: expectedVariants.filter(Boolean),
        testCases: p.sampleOutput ? [{ label: "Sample Test Case", stdin: p.sampleInput || "", expectedOutput: p.sampleOutput }] : []
      };
    });
  }

  function getCourseSpecificProblemsRaw(courseId) {
    if (courseId === "all") return getGeneralProblemsList();

    if (courseId === "dsa") {
      const list = (state.dsaData && Array.isArray(state.dsaData.practice)) ? state.dsaData.practice : [];
      return list.map(p => {
        const sMap = p.starterCodeByLanguage || {};
        const solMap = p.solutionCodeByLanguage || {};
        return {
          id: `dsa_${p.number}`,
          number: p.number,
          courseId: "dsa",
          title: `#${p.number} ${p.title}`,
          difficulty: String(p.difficulty || "MEDIUM").toUpperCase(),
          topicTag: p.category || "DSA",
          problemDescription: p.description || "",
          sampleInput: p.sampleInput || "",
          sampleOutput: p.expectedOutput || "",
          expectedOutput: p.expectedOutput || "",
          allowedLanguages: ["c", "cpp", "java", "python"],
          starterByLang: {
            c: sMap.C || "",
            cpp: sMap.CPP || "",
            java: sMap.JAVA || "",
            python: sMap.PYTHON || ""
          },
          referenceByLang: {
            c: solMap.C || "",
            cpp: solMap.CPP || "",
            java: solMap.JAVA || "",
            python: solMap.PYTHON || ""
          },
          solutionCode: solMap.JAVA || solMap.PYTHON || "",
          hint: p.hint || "",
          explanation: p.explanation || `Category: ${p.category || "DSA"} • Complexity target verified on Java, Python, C, and C++.`,
          testCases: p.expectedOutput ? [{ label: "Sample DSA Test", stdin: p.sampleInput || "", expectedOutput: p.expectedOutput }] : []
        };
      });
    }

    if (courseId === "campus_prep") {
      const cc = (state.data && Array.isArray(state.data.codingChallenges)) ? state.data.codingChallenges : [];
      return cc.map((c, idx) => {
        const starterByLang = {};
        if (c.starterCodeByLang) {
          Object.keys(c.starterCodeByLang).forEach(k => { starterByLang[k.toLowerCase()] = c.starterCodeByLang[k]; });
        }
        const referenceByLang = {};
        if (c.referenceSolutionByLang) {
          Object.keys(c.referenceSolutionByLang).forEach(k => { referenceByLang[k.toLowerCase()] = c.referenceSolutionByLang[k]; });
        }
        return {
          id: c.id || `campus_${idx + 1}`,
          number: idx + 1,
          courseId: "campus_prep",
          title: c.title,
          difficulty: String(c.difficulty || "MEDIUM").toUpperCase(),
          topicTag: c.topic || "Interview Coding",
          problemDescription: c.problemStatement || c.description || "",
          constraints: c.constraints || "",
          sampleInput: c.sampleInput || "",
          sampleOutput: c.sampleOutput || "",
          expectedOutput: c.sampleOutput || "",
          allowedLanguages: Object.keys(starterByLang).length ? Object.keys(starterByLang) : ["python", "cpp", "java"],
          starterByLang,
          referenceByLang,
          solutionCode: referenceByLang.python || referenceByLang.java || "",
          hint: c.hint || "",
          explanation: c.complexityAnalysis || "",
          testCases: c.sampleOutput ? [{ label: "Interview Sample Test", stdin: c.sampleInput || "", expectedOutput: c.sampleOutput }] : []
        };
      });
    }

    if (courseId === "cyber_security") {
      if (!state.cyberData) return [];
      const labs = (state.cyberData.pythonLabs || []).map((lab, idx) => ({
        id: `cyber_lab_${lab.number || idx + 1}`,
        number: lab.number || idx + 1,
        courseId: "cyber_security",
        practiceType: "SECURITY_LAB",
        language: "python",
        allowedLanguages: ["python"],
        title: lab.title,
        difficulty: String(lab.level || "INTERMEDIATE").toUpperCase(),
        topicTag: "Python Security Lab",
        problemDescription: lab.defenseGoal || lab.aim || lab.theory || "",
        instructions: Array.isArray(lab.securityTakeaways) ? lab.securityTakeaways : [],
        sampleInput: lab.sampleStdin || "",
        sampleOutput: lab.expectedOutput || "",
        expectedOutput: lab.expectedOutput || "",
        starterCode: lab.sourceCode || "",
        solutionCode: lab.sourceCode || "",
        hint: lab.algorithm || "",
        explanation: lab.theory || "",
        testCases: lab.expectedOutput ? [{ label: "Security Lab Verification", stdin: lab.sampleStdin || "", expectedOutput: lab.expectedOutput }] : []
      }));
      const samples = (state.cyberData.codeSamples || []).map((cs, idx) => {
        const lang = PBrainPracticeEngine.mapCyberLanguage(cs.language);
        const code = cs.code || cs.sourceCode || "";
        return {
          id: `cyber_sample_${idx + 1}`,
          number: idx + 1,
          courseId: "cyber_security",
          practiceType: "SECURITY_SAMPLE",
          language: lang,
          allowedLanguages: [lang],
          title: cs.title,
          difficulty: String(cs.difficulty || "INTERMEDIATE").toUpperCase(),
          topicTag: cs.domainCategory || "Defensive Code",
          problemDescription: cs.problemDescription || cs.purpose || cs.explanation || "",
          instructions: cs.learningObjective ? [cs.learningObjective] : [],
          sampleInput: cs.sampleInput || cs.sampleStdin || "",
          sampleOutput: cs.expectedOutput || "",
          expectedOutput: cs.expectedOutput || "",
          starterCode: code,
          solutionCode: code,
          hint: cs.learningObjective || "",
          explanation: cs.explanation || "",
          testCases: cs.expectedOutput ? [{ label: "Defensive Sample Output", stdin: cs.sampleInput || cs.sampleStdin || "", expectedOutput: cs.expectedOutput }] : []
        };
      });
      return [...labs, ...samples];
    }

    const cpCourse = state.coursePracticeData && state.coursePracticeData.courses && state.coursePracticeData.courses[courseId];
    const baseList = cpCourse && Array.isArray(cpCourse.problems) ? cpCourse.problems : [];

    if (courseId === "r_programming" && typeof PBrainVisuals !== "undefined" && Array.isArray(PBrainVisuals.R_GRAPH_EXAMPLES)) {
      const plotItems = PBrainVisuals.R_GRAPH_EXAMPLES.map((ex, i) => ({
        id: ex.id,
        number: baseList.length + i + 1,
        courseId: "r_programming",
        practiceType: "R_PLOT",
        language: "r",
        allowedLanguages: ["r"],
        title: `Graph Plot: ${ex.title}`,
        difficulty: "INTERMEDIATE",
        topicTag: ex.category || "R Visualization",
        problemDescription: ex.explanation || "",
        instructions: [
          `Sample Data: ${ex.sampleData || ""}`,
          `Expected Learning Outcome: ${ex.learningOutcome || ""}`
        ],
        sampleInput: ex.stdin || "",
        sampleOutput: "",
        starterCode: ex.code || "",
        solutionCode: ex.code || "",
        hint: `Packages used: ${(ex.packages || []).join(", ")}`,
        explanation: ex.learningOutcome || "",
        testCases: []
      }));
      return [...baseList, ...plotItems];
    }

    return baseList;
  }

  function getProblemsList() {
    let list = getCourseSpecificProblemsRaw(state.activeCourseId);

    if (state.activeCourseId === "cyber_security") {
      if (state.courseSubFilter === "LABS") list = list.filter(p => p.practiceType === "SECURITY_LAB");
      else if (state.courseSubFilter === "SAMPLES") list = list.filter(p => p.practiceType === "SECURITY_SAMPLE");
    } else if (state.activeCourseId === "r_programming") {
      if (state.courseSubFilter === "PROBLEMS") list = list.filter(p => p.practiceType !== "R_PLOT");
      else if (state.courseSubFilter === "PLOTS") list = list.filter(p => p.practiceType === "R_PLOT");
    }

    if (state.difficultyFilter !== "ALL") {
      const filtered = list.filter(p => {
        const d = String(p.difficulty || "").toUpperCase();
        if (state.difficultyFilter === "EASY") return d.includes("EASY") || d.includes("BEGINNER") || d.includes("BASIC");
        if (state.difficultyFilter === "MEDIUM") return d.includes("MEDIUM") || d.includes("INTERMEDIATE");
        if (state.difficultyFilter === "HARD") return d.includes("HARD") || d.includes("ADVANCED");
        return true;
      });
      if (filtered.length || list.length) list = filtered;
    }

    return list;
  }

  function getActiveProblem() {
    const list = getProblemsList();
    if (!list.length) return null;
    if (state.requestedProblemId) {
      const hit = list.find(p => String(p.id) === String(state.requestedProblemId));
      if (hit) return hit;
    }
    return list.find(p => String(p.id) === String(state.activeProblemId)) || list[0];
  }

  function getAllowedLanguagesFor(courseId, problem) {
    if (courseId === "all") return getOrderedLanguages();
    const meta = PBrainPracticeEngine.COURSE_META[courseId];
    let allowedIds = [];
    if (problem && Array.isArray(problem.allowedLanguages) && problem.allowedLanguages.length) {
      allowedIds = problem.allowedLanguages;
    } else if (problem && problem.language) {
      allowedIds = [String(problem.language).toLowerCase()];
    } else if (meta && Array.isArray(meta.allowedLanguages)) {
      allowedIds = meta.allowedLanguages;
    }
    const specs = allowedIds.map(id => getLangSpec(id)).filter(Boolean);
    return specs.length ? specs : [getLangSpec("python")];
  }

  function getDefaultStarterFor(problem, langId) {
    if (problem) {
      if (problem.starterByLang && problem.starterByLang[langId]) return problem.starterByLang[langId];
      if (problem.starterCode != null && (!problem.language || problem.language === langId)) return problem.starterCode;
      if (problem.isDualHtmlCss) return problem.starterHtml || "";
    }
    if (state.activeCourseId === "all" && typeof COMPILER_TEMPLATES !== "undefined" && COMPILER_TEMPLATES[langId] && COMPILER_TEMPLATES[langId].presets && COMPILER_TEMPLATES[langId].presets[0]) {
      return COMPILER_TEMPLATES[langId].presets[0].code;
    }
    return "";
  }

  function hydrateProblemIntoEditor(prob, forceReset) {
    if (!prob) {
      state.activeProblemId = "";
      state.codeInput = "";
      state.cssInput = "";
      state.stdinInput = "";
      return;
    }
    state.activeProblemId = prob.id;
    state.requestedProblemId = null;

    const allowedSpecs = getAllowedLanguagesFor(state.activeCourseId, prob);
    const allowedIds = allowedSpecs.map(s => s.id);

    if (forceReset || !allowedIds.includes(state.activeLang)) {
      state.activeLang = prob.language && allowedIds.includes(prob.language)
        ? prob.language
        : (state.activeCourseId === "all" ? (allowedIds.includes("kotlin") ? "kotlin" : allowedIds[0]) : allowedIds[0]);
    }

    if (prob.isDualHtmlCss) {
      state.activeLang = "html";
      state.codeInput = prob.starterHtml || "";
      state.cssInput = prob.starterCss || "";
      state.stdinInput = "";
      state.htmlCssEval = null;
    } else {
      state.codeInput = getDefaultStarterFor(prob, state.activeLang);
      state.cssInput = "";
      state.stdinInput = state.activeCourseId === "all" ? "" : (prob.sampleInput || "");
      state.htmlCssEval = null;
    }
    state.showHint = false;
    state.activeSolutionLang = "summary";
  }

  function clearRunOutputs() {
    state.runOutputMessage = null;
    state.runOutputIsError = false;
    state.runResultRaw = null;
    state.runExpectedPassed = false;
    state.testResults = null;
    state.htmlCssEval = null;
    state.gradeStatusText = "";
  }

  function isTemplateOrBlank(code, problem) {
    const trimmed = String(code || "").trim();
    if (!trimmed) return true;
    if (problem) {
      if (problem.starterCode && trimmed === String(problem.starterCode).trim()) return true;
      if (problem.starterByLang) {
        for (const k of Object.keys(problem.starterByLang)) {
          if (trimmed === String(problem.starterByLang[k] || "").trim()) return true;
        }
      }
    }
    if (typeof COMPILER_TEMPLATES !== "undefined") {
      for (const k of Object.keys(COMPILER_TEMPLATES)) {
        const presets = (COMPILER_TEMPLATES[k] && COMPILER_TEMPLATES[k].presets) || [];
        for (const pr of presets) {
          if (trimmed === String(pr.code || "").trim()) return true;
        }
      }
    }
    return false;
  }

  async function ensureAllSourcesLoaded() {
    if (state.loadingSources) return;
    if (state.data && state.coursePracticeData && state.dsaData && state.cyberData) return;
    state.loadingSources = true;
    try {
      const [ci, cp, dsa, cy] = await Promise.all([
        state.data ? Promise.resolve(state.data) : PBrainDataLoader.loadCareerInterview(),
        state.coursePracticeData ? Promise.resolve(state.coursePracticeData) : PBrainDataLoader.loadCoursePractice(),
        state.dsaData ? Promise.resolve(state.dsaData) : PBrainDataLoader.loadDsa(),
        state.cyberData ? Promise.resolve(state.cyberData) : PBrainDataLoader.loadCyber()
      ]);
      state.data = ci;
      state.coursePracticeData = cp;
      state.dsaData = dsa;
      state.cyberData = cy;
      state.loadError = "";
      if (!state.codeInput && !state.cssInput) {
        const prob = getActiveProblem();
        if (prob) hydrateProblemIntoEditor(prob, true);
      }
    } catch (err) {
      state.loadError = (err && err.message) || String(err);
    } finally {
      state.loadingSources = false;
    }
  }

  function selectCourse(courseId, opts) {
    const resolved = PBrainPracticeEngine.resolveCourseId(courseId);
    const options = opts || {};
    state.activeCourseId = resolved;
    state.difficultyFilter = "ALL";
    state.courseSubFilter = "ALL";
    state.activeCodeTab = 0;
    state.requestedProblemId = options.problemId || null;
    if (resolved === "cyber_security") {
      state.mode = "coding_problems";
    } else if (options.mode && ["coding_problems", "find_the_bug", "guess_the_output"].includes(options.mode)) {
      state.mode = options.mode;
    } else if (options.keepMode !== true) {
      state.mode = "coding_problems";
    }

    clearRunOutputs();
    const list = getCourseSpecificProblemsRaw(resolved);
    if (list.length) {
      const picked = state.requestedProblemId
        ? (list.find(p => String(p.id) === String(state.requestedProblemId)) || list[0])
        : list[0];
      hydrateProblemIntoEditor(picked, true);
    } else {
      state.activeProblemId = "";
      state.codeInput = "";
      state.cssInput = "";
      state.stdinInput = "";
    }
    render();
    if (typeof window !== "undefined") {
      if (typeof window.syncPBrainUrlHashPush === "function") window.syncPBrainUrlHashPush();
      else if (typeof window.syncPBrainUrlHash === "function") window.syncPBrainUrlHash();
    }
  }

  function setMode(modeId) {
    if (state.activeCourseId === "cyber_security") {
      state.mode = "coding_problems";
    } else {
      state.mode = ["coding_problems", "find_the_bug", "guess_the_output"].includes(modeId) ? modeId : "coding_problems";
    }
    render();
    if (typeof window !== "undefined") {
      if (typeof window.syncPBrainUrlHashPush === "function") window.syncPBrainUrlHashPush();
      else if (typeof window.syncPBrainUrlHash === "function") window.syncPBrainUrlHash();
    }
  }

  function setDifficultyFilter(diff) {
    state.difficultyFilter = diff || "ALL";
    const list = getProblemsList();
    if (list.length && !list.some(p => String(p.id) === String(state.activeProblemId))) {
      clearRunOutputs();
      hydrateProblemIntoEditor(list[0], true);
    }
    render();
    if (typeof window !== "undefined" && typeof window.syncPBrainUrlHash === "function") window.syncPBrainUrlHash();
  }

  function setCourseSubFilter(sub) {
    state.courseSubFilter = sub || "ALL";
    const list = getProblemsList();
    if (list.length) {
      clearRunOutputs();
      hydrateProblemIntoEditor(list[0], true);
    }
    render();
    if (typeof window !== "undefined" && typeof window.syncPBrainUrlHash === "function") window.syncPBrainUrlHash();
  }

  function selectProblem(problemId) {
    const list = getProblemsList();
    const prob = list.find(p => String(p.id) === String(problemId));
    if (!prob) return;
    clearRunOutputs();
    hydrateProblemIntoEditor(prob, true);
    render();
    if (typeof window !== "undefined") {
      if (typeof window.syncPBrainUrlHashPush === "function") window.syncPBrainUrlHashPush();
      else if (typeof window.syncPBrainUrlHash === "function") window.syncPBrainUrlHash();
    }
  }

  function selectLanguage(langId) {
    const prob = getActiveProblem();
    const allowedIds = getAllowedLanguagesFor(state.activeCourseId, prob).map(s => s.id);
    if (!allowedIds.includes(langId)) return;
    const prevCode = state.codeInput;
    state.activeLang = langId;
    if (isTemplateOrBlank(prevCode, prob)) {
      state.codeInput = getDefaultStarterFor(prob, langId);
    }
    clearRunOutputs();
    render();
  }

  function setCodeTab(idx) {
    state.activeCodeTab = idx === 1 ? 1 : 0;
    render();
  }

  function setSolutionLang(key) {
    state.activeSolutionLang = key;
    render();
  }

  function toggleHint() {
    state.showHint = !state.showHint;
    render();
  }

  function resetCode() {
    const prob = getActiveProblem();
    clearRunOutputs();
    hydrateProblemIntoEditor(prob, true);
    render();
  }

  function clearOutput() {
    clearRunOutputs();
    render();
  }

  function loadSolutionIntoEditor() {
    const prob = getActiveProblem();
    if (!prob) return;
    clearRunOutputs();
    if (prob.isDualHtmlCss) {
      state.codeInput = prob.solutionHtml || "";
      state.cssInput = prob.solutionCss || "";
      state.activeCodeTab = 0;
    } else {
      const sol = (prob.referenceByLang && prob.referenceByLang[state.activeLang])
        || prob.solutionCode
        || "";
      if (sol) {
        state.codeInput = sol;
        state.activeCodeTab = 0;
      }
    }
    render();
  }

  function openPlayground() {
    syncDomEditorsToState();
    const prob = getActiveProblem();
    if (prob && prob.isDualHtmlCss) {
      const combined = PBrainHtmlCssEngine.buildCombinedDocument(state.codeInput, state.cssInput);
      if (typeof openCompilerWithCode === "function") openCompilerWithCode("html", combined, "");
      return;
    }
    if (typeof openCompilerWithCode === "function") {
      const code = state.codeInput || getDefaultStarterFor(prob, state.activeLang);
      openCompilerWithCode(state.activeLang, code, state.stdinInput || "");
    } else if (typeof navigateTo === "function") {
      navigateTo("compiler");
    }
  }

  function openDsaPractice() {
    selectCourse("dsa", { mode: "coding_problems" });
    if (typeof navigateTo === "function") navigateTo("practice");
  }

  function syncDomEditorsToState() {
    const ta = document.getElementById("practiceCodeEditor");
    if (ta) state.codeInput = ta.value;
    const cssTa = document.getElementById("practiceCssEditor");
    if (cssTa) state.cssInput = cssTa.value;
    const stdinEl = document.getElementById("practiceStdinInput");
    if (stdinEl) state.stdinInput = stdinEl.value;
  }

  async function runCode() {
    if (state.isRunning || state.isGrading) return;
    syncDomEditorsToState();

    const prob = getActiveProblem();
    if (prob && prob.isDualHtmlCss) {
      const evalRes = PBrainHtmlCssEngine.evaluateExercise(prob, state.codeInput, state.cssInput);
      state.htmlCssEval = evalRes;
      state.runOutputIsError = !evalRes.passed;
      state.runOutputMessage = evalRes.summaryMessage;
      state.runExpectedPassed = evalRes.passed;
      state.runResultRaw = {
        success: evalRes.passed,
        isHtmlPreview: true,
        htmlContent: evalRes.previewDoc,
        provider: "Browser HTML5/CSS3 Validator",
        compilerVersion: "HtmlCssCodeEngine"
      };
      if (evalRes.passed) {
        PBrainPracticeEngine.recordProblemSolved(state.activeCourseId, prob, "html");
      }
      render();
      return;
    }

    const langSpec = getLangSpec(state.activeLang);
    const code = state.codeInput || "";
    if (!code.trim()) {
      state.runOutputIsError = true;
      state.runOutputMessage = "Validation Error: Source code cannot be empty before running.";
      state.runResultRaw = null;
      state.runExpectedPassed = false;
      render();
      return;
    }

    state.isRunning = true;
    state.runOutputIsError = false;
    state.runOutputMessage = `Executing ${langSpec.name} via PBrainCompiler...`;
    state.runResultRaw = null;
    state.runExpectedPassed = false;
    state.testResults = null;
    render();

    try {
      const res = await PBrainCompiler.execute(langSpec.id, code, state.stdinInput || "");
      const evalRes = PBrainPracticeEngine.evaluateSingleRun(prob, code, res);

      const msgParts = [PBrainCompiler.formatResult(res)];
      if (evalRes.missingTokens.length) {
        msgParts.push(`\n⚠ Missing required construct(s): ${evalRes.missingTokens.join(", ")}`);
      }
      if (prob && (prob.sampleOutput || prob.expectedOutput)) {
        const expStr = prob.sampleOutput || prob.expectedOutput;
        if (evalRes.passed) {
          msgParts.push(`\n✓ Matches expected sample output!`);
        } else if (res.success && !res.isHtmlPreview) {
          msgParts.push(`\nExpected Sample Output:\n${expStr}`);
        }
      }

      state.isRunning = false;
      state.runOutputIsError = !res.success || (evalRes.missingTokens.length > 0);
      state.runOutputMessage = msgParts.join("\n");
      state.runResultRaw = res;
      state.runExpectedPassed = evalRes.passed;

      if (evalRes.passed && prob) {
        PBrainPracticeEngine.recordProblemSolved(state.activeCourseId, prob, langSpec.id);
      }
    } catch (err) {
      state.isRunning = false;
      state.runOutputIsError = true;
      state.runOutputMessage = `Execution Error: ${(err && err.message) || String(err)}`;
      state.runResultRaw = null;
    }
    render();
  }

  async function submitAndGradeTests() {
    if (state.isRunning || state.isGrading) return;
    syncDomEditorsToState();
    const prob = getActiveProblem();
    if (!prob) return;

    if (prob.isDualHtmlCss) {
      return runCode();
    }

    const langSpec = getLangSpec(state.activeLang);
    const code = state.codeInput || "";
    if (!code.trim()) {
      state.runOutputIsError = true;
      state.runOutputMessage = "Validation Error: Source code cannot be empty before grading.";
      render();
      return;
    }

    state.isGrading = true;
    state.testResults = null;
    state.runResultRaw = null;
    state.runExpectedPassed = false;
    state.runOutputIsError = false;
    state.gradeStatusText = `Preparing ${langSpec.name} test suite...`;
    state.runOutputMessage = state.gradeStatusText;
    render();

    try {
      const graded = await PBrainPracticeEngine.gradeTestCasesSequentially(
        prob,
        langSpec.id,
        code,
        state.stdinInput || prob.sampleInput || "",
        (_idx, _tot, label) => {
          state.gradeStatusText = label;
          const el = document.getElementById("practiceGradeStatusPill");
          if (el) el.textContent = label;
        }
      );

      state.isGrading = false;
      state.gradeStatusText = "";
      state.testResults = graded;
      state.runResultRaw = graded.lastRawRes;
      state.runExpectedPassed = graded.allPassed;
      state.runOutputIsError = !graded.allPassed;
      state.runOutputMessage = graded.allPassed
        ? `✓ All ${graded.passedCount}/${graded.totalCount} test cases passed in ${langSpec.name}!`
        : `${graded.passedCount}/${graded.totalCount} test cases passed. Review per-case breakdown below.`;

      if (graded.allPassed) {
        PBrainPracticeEngine.recordProblemSolved(state.activeCourseId, prob, langSpec.id);
      }
    } catch (err) {
      state.isGrading = false;
      state.gradeStatusText = "";
      state.runOutputIsError = true;
      state.runOutputMessage = `Grading Error: ${(err && err.message) || String(err)}`;
    }
    render();
  }

  function getBugChallengesList() {
    const homeBugs = (state.data && state.data.homePractice && state.data.homePractice.bugChallenges) || [];
    const courseBugs = (state.coursePracticeData && state.coursePracticeData.bugChallenges) || [];
    if (state.activeCourseId === "all") {
      return [...homeBugs.map(x => ({ ...x, courseId: x.courseId || "all" })), ...courseBugs];
    }
    return courseBugs.filter(x => x.courseId === state.activeCourseId);
  }

  function getOutputChallengesList() {
    const homeOut = (state.data && state.data.homePractice && state.data.homePractice.outputChallenges) || [];
    const courseOut = (state.coursePracticeData && state.coursePracticeData.outputChallenges) || [];
    if (state.activeCourseId === "all") {
      return [...homeOut.map(x => ({ ...x, courseId: x.courseId || "all" })), ...courseOut];
    }
    return courseOut.filter(x => x.courseId === state.activeCourseId);
  }

  function pickBugOption(challengeId, idx) {
    const list = getBugChallengesList();
    const item = list.find(x => x.id === challengeId);
    if (!item) return;
    state.bugSelections[challengeId] = idx;
    if (idx === item.correctOptionIndex) {
      if (typeof PBrainProfile !== "undefined" && PBrainProfile.recordBugHunterSolved) {
        PBrainProfile.recordBugHunterSolved(challengeId, item.title, item.lang || item.language || "c", "Find the Bug");
      } else {
        const solveId = `prac_mcq_bugChallenges_${challengeId}`;
        const alreadySolved = (typeof appState !== "undefined" && appState.telemetry && Array.isArray(appState.telemetry.solvedPracticeIds))
          ? appState.telemetry.solvedPracticeIds.includes(solveId) : false;
        if (!alreadySolved && typeof PBrainProfile !== "undefined" && PBrainProfile.recordPracticeSolved) {
          PBrainProfile.recordPracticeSolved(solveId, item.title, item.lang || item.language || "c");
        } else if (typeof recordActivity === "function") {
          recordActivity(`Fixed bug: ${item.title}`);
        }
      }
      if (typeof renderHomeStats === "function") renderHomeStats();
      if (typeof PBrainProgress !== "undefined" && PBrainProgress.render) PBrainProgress.render();
    }
    render();
  }

  function pickOutputOption(challengeId, idx) {
    const list = getOutputChallengesList();
    const item = list.find(x => x.id === challengeId);
    if (!item) return;
    state.outputSelections[challengeId] = idx;
    if (idx === item.correctOptionIndex) {
      if (typeof PBrainProfile !== "undefined" && PBrainProfile.recordOutputMasterSolved) {
        PBrainProfile.recordOutputMasterSolved(challengeId, item.title, item.lang || item.language || "python");
      } else {
        const solveId = `prac_mcq_outputChallenges_${challengeId}`;
        const alreadySolved = (typeof appState !== "undefined" && appState.telemetry && Array.isArray(appState.telemetry.solvedPracticeIds))
          ? appState.telemetry.solvedPracticeIds.includes(solveId) : false;
        if (!alreadySolved && typeof PBrainProfile !== "undefined" && PBrainProfile.recordPracticeSolved) {
          PBrainProfile.recordPracticeSolved(solveId, item.title, item.lang || item.language || "python");
        } else if (typeof recordActivity === "function") {
          recordActivity(`Predicted output: ${item.title}`);
        }
      }
      if (typeof renderHomeStats === "function") renderHomeStats();
      if (typeof PBrainProgress !== "undefined" && PBrainProgress.render) PBrainProgress.render();
    }
    render();
  }

  function copyText(text, kind) {
    if (typeof navigator !== "undefined" && navigator.clipboard && navigator.clipboard.writeText) {
      navigator.clipboard.writeText(text).catch(() => {});
    }
    if (kind === "code") {
      state.copyCodeFlash = true;
      render();
      setTimeout(() => { state.copyCodeFlash = false; render(); }, 1300);
    } else {
      state.copyOutFlash = true;
      render();
      setTimeout(() => { state.copyOutFlash = false; render(); }, 1300);
    }
  }

  function insertTabIntoEditor() {
    const ta = document.getElementById("practiceCodeEditor");
    if (!ta) return;
    const start = ta.selectionStart || 0;
    const end = ta.selectionEnd || 0;
    const val = ta.value;
    state.codeInput = val.slice(0, start) + "  " + val.slice(end);
    ta.value = state.codeInput;
    ta.selectionStart = ta.selectionEnd = start + 2;
    syncLineNumbers();
    ta.focus();
  }

  function syncLineNumbers() {
    const ta = document.getElementById("practiceCodeEditor");
    const gutter = document.getElementById("practiceLineNumbers");
    if (!ta || !gutter) return;
    const count = (ta.value.match(/\n/g) || []).length + 1;
    const nums = [];
    for (let i = 1; i <= count; i++) nums.push(i);
    gutter.textContent = nums.join("\n");
  }

  function handleEditorKeydown(e) {
    const ta = e.target;
    if (e.key === "Tab") {
      e.preventDefault();
      insertTabIntoEditor();
      return;
    }
    if (e.key === "Enter") {
      const pos = ta.selectionStart || 0;
      const lineStart = ta.value.lastIndexOf("\n", pos - 1) + 1;
      const currentLine = ta.value.slice(lineStart, pos);
      const indentMatch = currentLine.match(/^\s*/);
      let indent = indentMatch ? indentMatch[0] : "";
      if (/[{(:]\s*$/.test(currentLine)) indent += "  ";
      if (indent) {
        e.preventDefault();
        const end = ta.selectionEnd || pos;
        state.codeInput = ta.value.slice(0, pos) + "\n" + indent + ta.value.slice(end);
        ta.value = state.codeInput;
        ta.selectionStart = ta.selectionEnd = pos + 1 + indent.length;
        syncLineNumbers();
      }
    }
  }

  function bindCodeEditorEvents() {
    const ta = document.getElementById("practiceCodeEditor");
    const gutter = document.getElementById("practiceLineNumbers");
    if (ta) {
      if (ta.value !== state.codeInput) ta.value = state.codeInput;
      ta.addEventListener("input", () => {
        state.codeInput = ta.value;
        if (state.runOutputIsError) state.runOutputIsError = false;
        syncLineNumbers();
        updateLiveHtmlIframeIfApplicable();
      });
      ta.addEventListener("keydown", handleEditorKeydown);
      ta.addEventListener("scroll", () => { if (gutter) gutter.scrollTop = ta.scrollTop; });
    }
    const cssTa = document.getElementById("practiceCssEditor");
    if (cssTa) {
      if (cssTa.value !== state.cssInput) cssTa.value = state.cssInput;
      cssTa.addEventListener("input", () => {
        state.cssInput = cssTa.value;
        updateLiveHtmlIframeIfApplicable();
      });
    }
    const stdinEl = document.getElementById("practiceStdinInput");
    if (stdinEl) {
      if (stdinEl.value !== state.stdinInput) stdinEl.value = state.stdinInput;
      stdinEl.addEventListener("input", () => { state.stdinInput = stdinEl.value; });
    }
  }

  function updateLiveHtmlIframeIfApplicable() {
    const iframe = document.getElementById("practiceLiveHtmlIframe");
    if (iframe) {
      iframe.srcdoc = PBrainHtmlCssEngine.buildCombinedDocument(state.codeInput, state.cssInput);
    }
  }

  function renderCodeSnippetView(code, labelText) {
    return `
      <div class="practice-snippet-card">
        <div class="practice-snippet-head">
          <div class="practice-dots" aria-hidden="true">
            <span class="p-dot red"></span><span class="p-dot amber"></span><span class="p-dot green"></span>
          </div>
          <span class="practice-snippet-label">${escapeHtml(labelText || "Code Preview")}</span>
        </div>
        <pre class="practice-snippet-pre">${escapeHtml(code || "")}</pre>
      </div>
    `;
  }

  function renderModeSwitcherAndBanner() {
    const courseMeta = PBrainPracticeEngine.COURSE_META[state.activeCourseId] || PBrainPracticeEngine.COURSE_META.all;
    const courseSwitcherHost = document.getElementById("practiceCourseSwitcher");
    if (courseSwitcherHost) {
      const chipsHtml = PBrainPracticeEngine.COURSE_ORDER.map(cid => {
        const m = PBrainPracticeEngine.COURSE_META[cid];
        const isSel = state.activeCourseId === cid;
        return `<button class="chip course-prac-chip ${isSel ? "active" : ""}" style="${isSel ? `background:${m.color};border-color:${m.color};color:#ffffff;` : ""}" data-testid="practice_course_${escapeHtml(cid)}" onclick="PBrainPractice.selectCourse('${escapeHtml(cid)}')" type="button">${escapeHtml(m.label)}</button>`;
      }).join("");

      const allProbs = getCourseSpecificProblemsRaw(state.activeCourseId);
      const solvedCount = allProbs.filter(p => PBrainPracticeEngine.isCourseProblemSolved(state.activeCourseId, p.id)).length;
      const bugCount = getBugChallengesList().length;
      const outCount = getOutputChallengesList().length;

      courseSwitcherHost.innerHTML = `
        <div class="card course-prac-scope-card" data-testid="practice_course_scope_card" style="border-left:4px solid ${escapeHtml(courseMeta.color)};">
          <div class="section-head" style="flex-wrap:wrap;gap:8px;">
            <div>
              <div class="section-title">${state.activeCourseId === "all" ? "Course Practice Switcher (14 Courses)" : `${escapeHtml(courseMeta.label)} — Dedicated Practice Zone`}</div>
              <div class="section-sub">${escapeHtml(courseMeta.desc)} • ${allProbs.length} exercises (${solvedCount} solved)${state.activeCourseId === "cyber_security" ? "" : ` • ${bugCount} bug hunts • ${outCount} output drills`}</div>
            </div>
            <div style="display:flex;gap:6px;flex-wrap:wrap;align-items:center;">
              ${state.activeCourseId !== "all" ? `<button class="btn btn-outline" style="min-height:36px;" onclick="PBrainPractice.selectCourse('all')" type="button">Show All Courses</button>` : ""}
              ${state.activeCourseId === "dsa" ? `<button class="btn btn-outline" style="min-height:36px;" onclick="navigateTo('java-algorithms')" type="button">Graph Lab (5) →</button>` : ""}
              ${state.activeCourseId === "linux" ? `<button class="btn btn-outline" style="min-height:36px;" onclick="navigateTo('linux-terminal')" type="button">Interactive CLI →</button>` : ""}
              ${state.activeCourseId === "cyber_security" ? `<button class="btn btn-outline" style="min-height:36px;" onclick="navigateTo('cyber-security')" type="button">Cyber Hub →</button>` : ""}
              ${state.activeCourseId === "campus_prep" ? `<button class="btn btn-outline" style="min-height:36px;" onclick="navigateTo('interview-prep')" type="button">Interview Prep →</button>` : ""}
              ${state.activeCourseId !== "all" && state.activeCourseId !== "sql_dbms" && state.activeCourseId !== "dsa" && state.activeCourseId !== "cyber_security" && state.activeCourseId !== "campus_prep"
                ? `<button class="btn btn-outline" style="min-height:36px;" onclick="openTrackInLearn('${escapeHtml(state.activeCourseId)}')" type="button">Open Course Hub →</button>` : ""}
            </div>
          </div>
          <div class="h-scroll-chips" data-testid="practice_course_chips_row">${chipsHtml}</div>
        </div>
      `;
    }

    const dsaCount = (state.dsaData && Array.isArray(state.dsaData.practice) && state.dsaData.practice.length) ? state.dsaData.practice.length : 37;
    const langsCount = getOrderedLanguages().length || 14;
    const modes = state.activeCourseId === "cyber_security"
      ? [{ id: "coding_problems", label: "Coding Problems" }]
      : [
          { id: "coding_problems", label: "Coding Problems" },
          { id: "find_the_bug", label: "Find the Bug" },
          { id: "guess_the_output", label: "Guess the Output" }
        ];

    const modeStripEl = document.getElementById("practiceModeChips");
    if (modeStripEl) {
      modeStripEl.innerHTML = modes.map(m =>
        `<button class="chip practice-mode-chip ${state.mode === m.id ? "active" : ""}" data-testid="practice_mode_${m.id}" onclick="PBrainPractice.setMode('${m.id}')" type="button">${m.id === state.mode ? "✓ " : ""}${m.label}</button>`
      ).join("") +
      `<button class="chip practice-shortcut-dsa" data-testid="practice_open_dsa_chip" onclick="PBrainPractice.openDsaPractice()" type="button">DSA Practice (${dsaCount})</button>` +
      `<button class="chip practice-shortcut-playground" data-testid="practice_open_playground_chip" onclick="PBrainPractice.openPlayground()" type="button">Code Playground (${langsCount} Langs)</button>`;
    }

    const dsaBannerEl = document.getElementById("practiceDsaBanner");
    if (dsaBannerEl) {
      dsaBannerEl.style.display = state.activeCourseId === "all" ? "block" : "none";
      if (state.activeCourseId === "all") {
        dsaBannerEl.innerHTML = `
          <button class="practice-dsa-banner" data-testid="practice_dsa_banner" onclick="PBrainPractice.openDsaPractice()" type="button">
            <span class="practice-dsa-banner-icon" aria-hidden="true">
              <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.1">
                <circle cx="6" cy="6" r="3"/><circle cx="18" cy="6" r="3"/><circle cx="12" cy="18" r="3"/>
                <path d="M8.5 7.5 11 15"/><path d="M15.5 7.5 13 15"/>
              </svg>
            </span>
            <span class="practice-dsa-banner-copy">
              <span class="practice-dsa-banner-title">DSA Coding Practice Zone (${dsaCount} Problems)</span>
              <span class="practice-dsa-banner-sub">Switch to isolated DSA Practice for Arrays, Strings, Trees &amp; Sorting in C, C++, Java &amp; Python</span>
            </span>
            <span class="practice-dsa-banner-arrow" aria-hidden="true">→</span>
          </button>
        `;
      }
    }

    const bugBannerEl = document.getElementById("practiceBugHunterBanner");
    if (bugBannerEl) {
      bugBannerEl.style.display = state.activeCourseId === "all" ? "block" : "none";
      if (state.activeCourseId === "all") {
        bugBannerEl.innerHTML = `
          <button class="practice-dsa-banner bh-launch-banner" data-testid="practice_bug_hunter_card" onclick="navigateTo('bug-hunter')" type="button">
            <span class="bh-launch-icon" aria-hidden="true">🐞</span>
            <span class="practice-dsa-banner-copy">
              <span class="practice-dsa-banner-title">Bug Hunter – Find &amp; Fix the Bug</span>
              <span class="practice-dsa-banner-sub">4 levels • Hints, Fix-the-Code editor &amp; live test grading (+20 XP)</span>
            </span>
            <span class="practice-dsa-banner-arrow" style="color:var(--accent-amber-text);" aria-hidden="true">→</span>
          </button>
        `;
      } else if (state.activeCourseId === "cyber_security") {
        bugBannerEl.innerHTML = "";
      }
    }

    const outBannerEl = document.getElementById("practiceOutputMasterBanner");
    if (outBannerEl) {
      outBannerEl.style.display = state.activeCourseId === "all" ? "block" : "none";
      if (state.activeCourseId === "all") {
        outBannerEl.innerHTML = `
          <button class="practice-dsa-banner om-launch-banner" data-testid="practice_output_master_card" onclick="navigateTo('output-master')" type="button">
            <span class="om-launch-icon" aria-hidden="true">⚡</span>
            <span class="practice-dsa-banner-copy">
              <span class="practice-dsa-banner-title">Output Master – Predict &amp; Run</span>
              <span class="practice-dsa-banner-sub">4 levels • 8 topics • Predict first, then run live (+15 XP)</span>
            </span>
            <span class="practice-dsa-banner-arrow" style="color:var(--accent-purple-text);" aria-hidden="true">→</span>
          </button>
        `;
      } else if (state.activeCourseId === "cyber_security") {
        outBannerEl.innerHTML = "";
      }
    }
  }

  function renderTestCaseResultsCard(graded) {
    if (!graded || !Array.isArray(graded.results) || !graded.results.length) return "";
    return `
      <div class="prac-testcase-card" data-testid="practice_testcase_results">
        <div class="prac-testcase-head">
          <strong>Test Case Results: ${graded.passedCount} / ${graded.totalCount} Passed</strong>
          <span class="diff-badge ${graded.allPassed ? "done" : ""}">${graded.allPassed ? "✓ All Passed" : "Review Failures"}</span>
        </div>
        <div class="prac-testcase-list">
          ${graded.results.map(tc => `
            <div class="prac-testcase-row ${tc.passed ? "is-pass" : "is-fail"}">
              <div class="prac-testcase-row-top">
                <span style="font-weight:800;">${tc.passed ? "✓" : "✕"} ${escapeHtml(tc.label)}</span>
                <span class="diff-badge ${tc.passed ? "done" : ""}">${tc.passed ? "PASS" : "FAIL"}</span>
              </div>
              ${tc.stdin ? `<div class="prac-tc-io"><strong>Input:</strong> <code>${escapeHtml(tc.stdin)}</code></div>` : ""}
              <div class="prac-tc-io"><strong>Expected:</strong> <code>${escapeHtml(tc.expectedOutput || "(none)")}</code></div>
              <div class="prac-tc-io"><strong>Actual:</strong> <code>${escapeHtml(tc.actualOutput || "(empty)")}</code></div>
              ${tc.error ? `<div class="prac-tc-err">${escapeHtml(tc.error)}</div>` : ""}
              ${tc.stderrNote ? `<div class="prac-tc-stderr-note">Stderr note (exit 0): ${escapeHtml(tc.stderrNote)}</div>` : ""}
            </div>
          `).join("")}
        </div>
      </div>
    `;
  }

  function renderCodingProblemsMode() {
    const problems = getProblemsList();
    const prob = getActiveProblem();
    if (!prob) {
      return `
        <div class="card">
          <div class="section-title">No exercises match filter "${escapeHtml(state.difficultyFilter)}"</div>
          <div class="chip-row" style="margin-top:8px;">
            <button class="btn btn-outline" onclick="PBrainPractice.setDifficultyFilter('ALL')" type="button">Show All Difficulties</button>
          </div>
        </div>
      `;
    }

    const allowedLangs = getAllowedLanguagesFor(state.activeCourseId, prob);
    if (!allowedLangs.some(l => l.id === state.activeLang)) {
      state.activeLang = allowedLangs[0].id;
    }
    const activeLangSpec = getLangSpec(state.activeLang);
    const solved = PBrainPracticeEngine.isCourseProblemSolved(state.activeCourseId, prob.id);

    const diffFilterHtml = state.activeCourseId !== "all" ? `
      <div style="display:flex;align-items:center;justify-content:space-between;gap:8px;flex-wrap:wrap;">
        <div class="chip-row" data-testid="practice_diff_filters">
          ${["ALL", "EASY", "MEDIUM", "HARD"].map(df =>
            `<button class="chip ${state.difficultyFilter === df ? "active" : ""}" onclick="PBrainPractice.setDifficultyFilter('${df}')" type="button">${df === "ALL" ? "All Levels" : df}</button>`
          ).join("")}
        </div>
        ${state.activeCourseId === "cyber_security" ? `
          <div class="chip-row">
            <button class="chip ${state.courseSubFilter === "ALL" ? "active" : ""}" onclick="PBrainPractice.setCourseSubFilter('ALL')" type="button">All (43)</button>
            <button class="chip ${state.courseSubFilter === "LABS" ? "active" : ""}" onclick="PBrainPractice.setCourseSubFilter('LABS')" type="button">Security Labs (20)</button>
            <button class="chip ${state.courseSubFilter === "SAMPLES" ? "active" : ""}" onclick="PBrainPractice.setCourseSubFilter('SAMPLES')" type="button">Code Samples (23)</button>
          </div>
        ` : (state.activeCourseId === "r_programming" ? `
          <div class="chip-row">
            <button class="chip ${state.courseSubFilter === "ALL" ? "active" : ""}" onclick="PBrainPractice.setCourseSubFilter('ALL')" type="button">All R (22)</button>
            <button class="chip ${state.courseSubFilter === "PROBLEMS" ? "active" : ""}" onclick="PBrainPractice.setCourseSubFilter('PROBLEMS')" type="button">R Problems (10)</button>
            <button class="chip ${state.courseSubFilter === "PLOTS" ? "active" : ""}" onclick="PBrainPractice.setCourseSubFilter('PLOTS')" type="button">R Plot Labs (12)</button>
          </div>
        ` : "")}
      </div>
    ` : "";

    const problemSelectorHtml = `
      ${diffFilterHtml}
      <div class="h-scroll-chips" data-testid="problems_chip_row">
        ${problems.map(p => {
          const isSel = String(p.id) === String(prob.id);
          const pSolved = PBrainPracticeEngine.isCourseProblemSolved(state.activeCourseId, p.id);
          return `<button class="chip ${isSel ? "active" : ""}" data-testid="chip_${escapeHtml(p.id)}" onclick="PBrainPractice.selectProblem('${escapeHtml(p.id)}')" type="button">${pSolved ? "✓ " : ""}${escapeHtml(p.title)} (${escapeHtml(p.difficulty || "CORE")})</button>`;
        }).join("")}
      </div>
    `;

    const instructionsList = Array.isArray(prob.instructions) && prob.instructions.length
      ? `<ul class="prac-instructions-list">${prob.instructions.map(x => `<li>${escapeHtml(x)}</li>`).join("")}</ul>`
      : "";

    const ioMetaHtml = (!prob.isDualHtmlCss && (prob.inputFormat || prob.outputFormat || prob.sampleInput || prob.sampleOutput || prob.expectedOutput)) ? `
      <div class="practice-sample-card">
        ${prob.inputFormat ? `<div><strong>Input Format:</strong> ${escapeHtml(prob.inputFormat)}</div>` : ""}
        ${prob.outputFormat ? `<div><strong>Output Format:</strong> ${escapeHtml(prob.outputFormat)}</div>` : ""}
        ${prob.sampleInput ? `<div style="margin-top:4px;"><strong>Sample Input:</strong> <code>${escapeHtml(prob.sampleInput)}</code></div>` : ""}
        ${(prob.sampleOutput || prob.expectedOutput) ? `<div style="font-weight:700;margin-top:4px;">Expected Output: <code>${escapeHtml(prob.sampleOutput || prob.expectedOutput)}</code></div>` : ""}
      </div>
    ` : "";

    const problemHeaderHtml = `
      <article class="card practice-problem-header" data-testid="problem_header_card">
        <div class="practice-problem-top">
          <h2 class="practice-problem-title">${escapeHtml(prob.title)}</h2>
          <div style="display:flex;align-items:center;gap:6px;flex-wrap:wrap;">
            ${solved ? `<span class="diff-badge done">✓ Solved</span>` : ""}
            ${prob.language ? `<span class="practice-diff-pill" style="background:var(--tint-blue);color:var(--blue);">${escapeHtml(String(prob.language).toUpperCase())}</span>` : ""}
            <span class="practice-diff-pill">${escapeHtml(prob.difficulty || "CORE")}</span>
          </div>
        </div>
        <div class="practice-problem-topic">Topic: ${escapeHtml(prob.topicTag || prob.topic || state.activeCourseId)}</div>
        <p class="practice-problem-desc">${escapeHtml(prob.problemDescription || prob.description || "")}</p>
        ${instructionsList}
        ${ioMetaHtml}
        ${prob.hint ? `
          <div style="display:flex;gap:8px;align-items:center;flex-wrap:wrap;">
            <button class="chip ${state.showHint ? "active" : ""}" onclick="PBrainPractice.toggleHint()" type="button">${state.showHint ? "Hide Hint" : "💡 Show Hint"}</button>
          </div>
          ${state.showHint ? `<div class="explain-box" style="margin-top:6px;"><span>💡</span><span>${escapeHtml(prob.hint)}</span></div>` : ""}
        ` : ""}
      </article>
    `;

    const tabsHtml = `
      <div class="practice-tab-bar" role="tablist" aria-label="Problem Workspace Tabs">
        <button class="practice-tab-btn ${state.activeCodeTab === 0 ? "active" : ""}" role="tab" aria-selected="${state.activeCodeTab === 0}" data-testid="tab_editor" onclick="PBrainPractice.setCodeTab(0)" type="button">${prob.isDualHtmlCss ? "HTML &amp; CSS Workspace" : "Code Editor"}</button>
        <button class="practice-tab-btn ${state.activeCodeTab === 1 ? "active" : ""}" role="tab" aria-selected="${state.activeCodeTab === 1}" data-testid="tab_solution" onclick="PBrainPractice.setCodeTab(1)" type="button">Optimal Solution &amp; Notes</button>
      </div>
    `;

    if (state.activeCodeTab === 0) {
      if (prob.isDualHtmlCss) {
        const previewDoc = PBrainHtmlCssEngine.buildCombinedDocument(state.codeInput, state.cssInput);
        const evalRes = state.htmlCssEval;
        return problemSelectorHtml + problemHeaderHtml + tabsHtml + `
          <div class="h-scroll-chips" data-testid="practice_languages_row">
            <span class="chip active" data-testid="practice_lang_html">HTML5 + CSS3 Dual Live Editor (Course-Locked)</span>
          </div>
          <div class="hc-dual-grid">
            <div class="practice-editor-card">
              <div class="practice-editor-topbar">
                <div class="practice-editor-title-wrap">
                  <div class="practice-dots" aria-hidden="true"><span class="p-dot red"></span><span class="p-dot amber"></span><span class="p-dot green"></span></div>
                  <span class="practice-editor-title">index.html</span>
                </div>
              </div>
              <textarea class="practice-code-textarea hc-textarea" id="practiceCodeEditor" data-testid="code_editor_input" spellcheck="false" placeholder="Write semantic HTML here...">${escapeHtml(state.codeInput)}</textarea>
            </div>
            <div class="practice-editor-card">
              <div class="practice-editor-topbar">
                <div class="practice-editor-title-wrap">
                  <div class="practice-dots" aria-hidden="true"><span class="p-dot red"></span><span class="p-dot amber"></span><span class="p-dot green"></span></div>
                  <span class="practice-editor-title">styles.css</span>
                </div>
              </div>
              <textarea class="practice-code-textarea hc-textarea" id="practiceCssEditor" data-testid="css_editor_input" spellcheck="false" placeholder="Write CSS rules here...">${escapeHtml(state.cssInput)}</textarea>
            </div>
          </div>
          <div class="practice-action-row">
            <button class="btn btn-primary practice-run-btn" id="practiceRunBtn" data-testid="run_code_button" onclick="PBrainPractice.runCode()" type="button">▶ Validate &amp; Check Requirements</button>
            <button class="btn btn-outline practice-reset-btn" data-testid="reset_code_button" onclick="PBrainPractice.resetCode()" type="button">↺ Reset</button>
            <button class="btn btn-outline" onclick="PBrainPractice.loadSolutionIntoEditor()" type="button">Load Solution</button>
          </div>
          <div class="card">
            <div class="section-head"><span class="section-title">Live Sandboxed Browser Preview</span><span class="diff-badge">Auto-Updates</span></div>
            <iframe class="html-preview-frame" id="practiceLiveHtmlIframe" sandbox="allow-scripts" srcdoc="${escapeHtml(previewDoc)}"></iframe>
          </div>
          ${evalRes ? `
            <div class="practice-console-card ${evalRes.passed ? "is-success" : "is-error"}" data-testid="console_output_card">
              <div class="practice-console-head">
                <span class="practice-status-pill ${evalRes.passed ? "is-success" : "is-error"}">${evalRes.passed ? "✓ Passed All Checks" : "⚠ Needs Fixes"}</span>
                <span class="practice-console-lang">HtmlCssCodeEngine</span>
              </div>
              <div style="font-size:0.82rem;font-weight:700;padding:4px 0;">${escapeHtml(evalRes.summaryMessage)}</div>
              ${(evalRes.htmlDiagnostics.length || evalRes.cssDiagnostics.length) ? `
                <div class="prac-diag-list">
                  ${evalRes.htmlDiagnostics.map(d => `<div class="prac-diag-item ${d.level}">[HTML ${d.level.toUpperCase()}] ${escapeHtml(d.message)}</div>`).join("")}
                  ${evalRes.cssDiagnostics.map(d => `<div class="prac-diag-item ${d.level}">[CSS ${d.level.toUpperCase()}] ${escapeHtml(d.message)}</div>`).join("")}
                </div>
              ` : ""}
              <div class="prac-token-chips">
                ${evalRes.matchedHtmlTokens.map(t => `<span class="diff-badge done">✓ HTML: ${escapeHtml(t)}</span>`).join("")}
                ${evalRes.missingHtmlTokens.map(t => `<span class="diff-badge" style="color:var(--accent-rose-text);">✕ HTML: ${escapeHtml(t)}</span>`).join("")}
                ${evalRes.matchedCssTokens.map(t => `<span class="diff-badge done">✓ CSS: ${escapeHtml(t)}</span>`).join("")}
                ${evalRes.missingCssTokens.map(t => `<span class="diff-badge" style="color:var(--accent-rose-text);">✕ CSS: ${escapeHtml(t)}</span>`).join("")}
              </div>
            </div>
          ` : ""}
        `;
      }

      const lineCount = (String(state.codeInput || "").match(/\n/g) || []).length + 1;
      const lineNums = Array.from({ length: lineCount }, (_, i) => i + 1).join("\n");
      const lockedBadge = allowedLangs.length === 1 && state.activeCourseId !== "all"
        ? `<span class="section-sub" style="margin-left:6px;font-weight:700;">🔒 Course-Locked Runtime</span>` : "";

      const langsHtml = `
        <div class="h-scroll-chips" data-testid="practice_languages_row" style="align-items:center;">
          ${allowedLangs.map(l => {
            const isSel = l.id === state.activeLang;
            return `<button class="chip ${isSel ? "active" : ""}" data-testid="practice_lang_${escapeHtml(l.id)}" onclick="PBrainPractice.selectLanguage('${escapeHtml(l.id)}')" type="button">${escapeHtml(l.name)}</button>`;
          }).join("")}${lockedBadge}
        </div>
      `;

      const editorCardHtml = `
        <div class="practice-editor-card">
          <div class="practice-editor-topbar">
            <div class="practice-editor-title-wrap">
              <div class="practice-dots" aria-hidden="true">
                <span class="p-dot red"></span><span class="p-dot amber"></span><span class="p-dot green"></span>
              </div>
              <span class="practice-editor-title">${escapeHtml(activeLangSpec.name)} • ${escapeHtml(prob.title)}</span>
            </div>
            <div class="practice-editor-tools">
              <button class="practice-tool-pill" onclick="PBrainPractice.insertTabIntoEditor()" type="button">Tab</button>
              <button class="practice-tool-pill ${state.copyCodeFlash ? "copied" : ""}" onclick="PBrainPractice.copyText(PBrainPractice.getCodeInput(), 'code')" type="button">${state.copyCodeFlash ? "Copied" : "Copy"}</button>
            </div>
          </div>
          <div class="practice-editor-surface">
            <pre class="practice-line-numbers" id="practiceLineNumbers" aria-hidden="true">${lineNums}</pre>
            <textarea class="practice-code-textarea" id="practiceCodeEditor" data-testid="code_editor_input" spellcheck="false" placeholder="Write ${escapeHtml(activeLangSpec.name)} code here...">${escapeHtml(state.codeInput)}</textarea>
          </div>
        </div>
      `;

      const stdinHtml = `
        <textarea class="practice-stdin-input" id="practiceStdinInput" data-testid="practice_stdin_input" rows="2" placeholder="Custom stdin input (pre-filled from sample input when available)..." spellcheck="false">${escapeHtml(state.stdinInput)}</textarea>
      `;

      const hasTestCases = (Array.isArray(prob.testCases) && prob.testCases.length > 0) || !!(prob.sampleOutput || prob.expectedOutput) || prob.id === "ds_prac_07";
      const actionsHtml = `
        <div class="practice-action-row">
          <button class="btn btn-primary practice-run-btn" id="practiceRunBtn" data-testid="run_code_button" onclick="PBrainPractice.runCode()" ${state.isRunning || state.isGrading ? "disabled" : ""} type="button">
            ${state.isRunning ? "⏳ Running..." : "▶ Run Code"}
          </button>
          ${hasTestCases ? `
            <button class="btn btn-emerald" id="practiceSubmitTestsBtn" data-testid="submit_tests_button" onclick="PBrainPractice.submitAndGradeTests()" ${state.isRunning || state.isGrading ? "disabled" : ""} type="button">
              ${state.isGrading ? "⏳ Grading..." : `✓ Submit & Grade (${(prob.testCases && prob.testCases.length) || 1})`}
            </button>
          ` : ""}
          <button class="btn btn-outline practice-reset-btn" id="practiceResetBtn" data-testid="reset_code_button" onclick="PBrainPractice.resetCode()" ${state.isRunning || state.isGrading ? "disabled" : ""} type="button">
            ↺ Reset
          </button>
        </div>
      `;

      let consoleCardHtml = "";
      if (state.runOutputMessage !== null || state.testResults) {
        const isErr = state.runOutputIsError;
        const raw = state.runResultRaw;
        const htmlPreviewBlock = raw && raw.isHtmlPreview
          ? `<div class="practice-html-preview-wrap"><iframe class="html-preview-frame" sandbox="allow-scripts" srcdoc="${escapeHtml(raw.htmlContent || "")}"></iframe></div>`
          : "";
        consoleCardHtml = `
          <div class="practice-console-card ${isErr ? "is-error" : "is-success"}" data-testid="console_output_card">
            <div class="practice-console-head">
              <span class="practice-status-pill ${isErr ? "is-error" : "is-success"}" id="practiceGradeStatusPill">
                ${state.isGrading ? escapeHtml(state.gradeStatusText || "Grading...") : (isErr ? "⚠ Needs Attention / Error" : "✓ Execution Complete")}
              </span>
              <span class="practice-console-lang">${escapeHtml(activeLangSpec.name)}</span>
              <button class="practice-console-action" data-testid="practice_copy_output_button" onclick="PBrainPractice.copyText(PBrainPractice.getRunOutputMessage(), 'output')" type="button">
                ${state.copyOutFlash ? "Copied" : "📋 Copy"}
              </button>
              <button class="practice-console-action" data-testid="practice_clear_output_button" onclick="PBrainPractice.clearOutput()" type="button">
                Clear
              </button>
            </div>
            <pre class="practice-console-text ${isErr ? "is-error" : ""}">${escapeHtml(state.runOutputMessage || "")}</pre>
            ${renderTestCaseResultsCard(state.testResults)}
            ${htmlPreviewBlock}
            <div id="practiceVisualHost" class="visual-host" data-testid="practice_visual_host"></div>
          </div>
        `;
      }

      return problemSelectorHtml + problemHeaderHtml + tabsHtml + langsHtml + editorCardHtml + stdinHtml + actionsHtml + consoleCardHtml;
    }

    // Tab 1: Reference Solution & Explanation
    const solTabs = [{ id: "summary", label: prob.isDualHtmlCss ? "HTML + CSS Solution" : "Approach & Notes" }];
    if (prob.starterByLang && prob.starterByLang.kotlin) solTabs.push({ id: "kotlin", label: "Kotlin" });
    if (prob.referenceByLang) {
      Object.keys(prob.referenceByLang).forEach(k => {
        const spec = getLangSpec(k);
        solTabs.push({ id: k, label: spec ? spec.name : k.toUpperCase() });
      });
    }
    const activeSolKey = solTabs.some(t => t.id === state.activeSolutionLang) ? state.activeSolutionLang : "summary";
    const snippetCode = prob.isDualHtmlCss
      ? `<!-- HTML Solution -->\n${prob.solutionHtml || ""}\n\n/* CSS Solution */\n${prob.solutionCss || ""}`
      : (activeSolKey === "summary"
          ? (prob.solutionCode || "")
          : activeSolKey === "kotlin"
            ? prob.starterByLang.kotlin
            : (prob.referenceByLang[activeSolKey] || prob.solutionCode || ""));
    const snippetLabel = activeSolKey === "summary"
      ? `${activeLangSpec.name} Reference Solution`
      : `${activeSolKey.toUpperCase()} Reference Solution`;

    return problemSelectorHtml + problemHeaderHtml + tabsHtml + `
      <article class="card practice-solution-card">
        <div class="practice-solution-title">Optimal Approach &amp; Explanation</div>
        <p class="practice-solution-desc">${escapeHtml(prob.explanation || prob.problemDescription || "")}</p>
        ${prob.complexityAnalysis ? `<div class="sample-box" style="font-size:0.78rem;"><strong>Complexity:</strong> ${escapeHtml(prob.complexityAnalysis)}</div>` : ""}
        ${prob.hint ? `<div class="explain-box"><span aria-hidden="true">💡</span><span><strong>Hint:</strong> ${escapeHtml(prob.hint)}</span></div>` : ""}
        <div style="display:flex;gap:8px;flex-wrap:wrap;align-items:center;">
          ${solTabs.length > 1 ? `<div class="chip-row">${solTabs.map(t => `<button class="chip ${activeSolKey === t.id ? "active" : ""}" onclick="PBrainPractice.setSolutionLang('${escapeHtml(t.id)}')" type="button">${escapeHtml(t.label)}</button>`).join("")}</div>` : ""}
          <button class="btn btn-primary" style="min-height:36px;" onclick="PBrainPractice.loadSolutionIntoEditor()" type="button">Load Solution into Editor →</button>
        </div>
        ${renderCodeSnippetView(snippetCode, snippetLabel)}
      </article>
    `;
  }

  function renderBugChallengesMode() {
    const list = getBugChallengesList();
    if (!list.length) return `<div class="card">No bug challenges available for this course yet.</div>`;

    return list.map(ch => {
      const picked = state.bugSelections[ch.id];
      const hasPicked = picked !== undefined && picked !== null;
      const langBadge = ch.lang || ch.language || "code";
      const cMeta = PBrainPracticeEngine.COURSE_META[ch.courseId];
      return `
        <article class="card practice-challenge-card" data-testid="bug_card_${escapeHtml(ch.id)}">
          <div class="practice-challenge-head">
            <h3 class="practice-challenge-title">${escapeHtml(ch.title)}</h3>
            <div style="display:flex;gap:6px;align-items:center;">
              ${state.activeCourseId === "all" && cMeta && cMeta.id !== "all" ? `<span class="diff-badge">${escapeHtml(cMeta.label)}</span>` : ""}
              <span class="practice-lang-badge bug">${escapeHtml(String(langBadge).toUpperCase())}</span>
            </div>
          </div>
          ${renderCodeSnippetView(ch.buggyCode || "", `${String(langBadge).toUpperCase()} Preview`)}
          <div class="practice-prompt-label">Spot the bug &amp; pick the right fix:</div>
          <div class="practice-options-stack">
            ${(ch.options || []).map((opt, idx) => {
              const isSelected = picked === idx;
              const isCorrect = idx === ch.correctOptionIndex;
              let cls = "practice-option-btn";
              if (hasPicked) {
                if (isCorrect) cls += " is-correct";
                else if (isSelected) cls += " is-wrong";
              }
              return `<button class="${cls}" onclick="PBrainPractice.pickBugOption('${escapeHtml(ch.id)}', ${idx})" type="button">
                <span class="practice-option-key">${String.fromCharCode(65 + idx)}.</span>
                <span class="practice-option-text">${escapeHtml(opt)}</span>
                ${hasPicked && isCorrect ? `<span class="practice-option-mark">✓</span>` : (hasPicked && isSelected ? `<span class="practice-option-mark">✕</span>` : "")}
              </button>`;
            }).join("")}
          </div>
          ${hasPicked ? `
            <div class="practice-explanation-box bug">
              <strong>${picked === ch.correctOptionIndex ? "✓ Correct!" : "Review:"}</strong> ${escapeHtml(ch.explanation || "")}
            </div>
          ` : ""}
        </article>
      `;
    }).join("");
  }

  function renderOutputChallengesMode() {
    const list = getOutputChallengesList();
    if (!list.length) return `<div class="card">No output challenges available for this course yet.</div>`;

    return list.map(ch => {
      const picked = state.outputSelections[ch.id];
      const hasPicked = picked !== undefined && picked !== null;
      const langBadge = ch.lang || ch.language || "code";
      const cMeta = PBrainPracticeEngine.COURSE_META[ch.courseId];
      return `
        <article class="card practice-challenge-card" data-testid="output_card_${escapeHtml(ch.id)}">
          <div class="practice-challenge-head">
            <h3 class="practice-challenge-title">${escapeHtml(ch.title)}</h3>
            <div style="display:flex;gap:6px;align-items:center;">
              ${state.activeCourseId === "all" && cMeta && cMeta.id !== "all" ? `<span class="diff-badge">${escapeHtml(cMeta.label)}</span>` : ""}
              <span class="practice-lang-badge output">${escapeHtml(String(langBadge).toUpperCase())}</span>
            </div>
          </div>
          ${renderCodeSnippetView(ch.code || "", `${String(langBadge).toUpperCase()} Preview`)}
          <div class="practice-prompt-label">What will be printed / returned?</div>
          <div class="practice-options-stack">
            ${(ch.options || []).map((opt, idx) => {
              const isSelected = picked === idx;
              const isCorrect = idx === ch.correctOptionIndex;
              let cls = "practice-option-btn mono";
              if (hasPicked) {
                if (isCorrect) cls += " is-correct";
                else if (isSelected) cls += " is-wrong";
              }
              return `<button class="${cls}" onclick="PBrainPractice.pickOutputOption('${escapeHtml(ch.id)}', ${idx})" type="button">
                <span class="practice-option-text">${escapeHtml(opt)}</span>
                ${hasPicked && isCorrect ? `<span class="practice-option-mark">✓</span>` : (hasPicked && isSelected ? `<span class="practice-option-mark">✕</span>` : "")}
              </button>`;
            }).join("")}
          </div>
          ${hasPicked ? `
            <div class="practice-explanation-box output">
              <strong>${picked === ch.correctOptionIndex ? "✓ Correct!" : "Explanation:"}</strong> ${escapeHtml(ch.explanation || "")}
            </div>
          ` : ""}
        </article>
      `;
    }).join("");
  }

  function render() {
    renderModeSwitcherAndBanner();
    const container = document.getElementById("practiceModeContent");
    if (!container) return;

    if (!state.data || !state.coursePracticeData) {
      if (state.loadError) {
        container.innerHTML = `<div class="card">Error loading Practice Zone data: ${escapeHtml(state.loadError)}</div>`;
      } else {
        container.innerHTML = `<div class="card">Loading Course-Specific Practice Zone problems, bug hunts &amp; output challenges...</div>`;
        ensureAllSourcesLoaded().then(() => {
          const probs = getCourseSpecificProblemsRaw(state.activeCourseId);
          if (probs.length && (!state.activeProblemId || !probs.some(p => String(p.id) === String(state.activeProblemId)))) {
            const target = state.requestedProblemId
              ? (probs.find(p => String(p.id) === String(state.requestedProblemId)) || probs[0])
              : probs[0];
            hydrateProblemIntoEditor(target, true);
          }
          render();
        });
      }
      return;
    }

    if (state.activeCourseId === "cyber_security" && state.mode !== "coding_problems") {
      state.mode = "coding_problems";
    }
    if (state.mode === "coding_problems") {
      container.innerHTML = renderCodingProblemsMode();
      bindCodeEditorEvents();
      const vHost = document.getElementById("practiceVisualHost");
      if (vHost && typeof PBrainVisuals !== "undefined") {
        if (state.runResultRaw && !state.runResultRaw.isHtmlPreview) {
          PBrainVisuals.renderExecutionVisuals(vHost, state.runResultRaw);
        } else {
          PBrainVisuals.clearVisualHost(vHost);
        }
      }
    } else if (state.mode === "find_the_bug") {
      container.innerHTML = renderBugChallengesMode();
    } else {
      container.innerHTML = renderOutputChallengesMode();
    }
  }

  return {
    render,
    selectCourse,
    setMode,
    setDifficultyFilter,
    setCourseSubFilter,
    selectProblem,
    selectLanguage,
    setCodeTab,
    setSolutionLang,
    toggleHint,
    runCode,
    submitAndGradeTests,
    resetCode,
    clearOutput,
    loadSolutionIntoEditor,
    openPlayground,
    openDsaPractice,
    pickBugOption,
    pickOutputOption,
    copyText,
    insertTabIntoEditor,
    getActiveCourseId: () => state.activeCourseId,
    getAllowedLanguages: () => getAllowedLanguagesFor(state.activeCourseId, getActiveProblem()).map(l => l.id),
    getProblems: () => getProblemsList(),
    getBugChallenges: () => getBugChallengesList(),
    getOutputChallenges: () => getOutputChallengesList(),
    getMode: () => state.mode,
    getCodeInput: () => state.codeInput,
    getCssInput: () => state.cssInput,
    getRunOutputMessage: () => state.runOutputMessage || "",
    getState: () => ({ ...state })
  };
})();

if (typeof window !== "undefined") {
  window.openCoursePractice = (courseId, problemId, mode) => {
    const resolved = PBrainPracticeEngine.resolveCourseId(courseId);
    if (typeof navigateTo === "function") navigateTo("practice");
    PBrainPractice.selectCourse(resolved, { problemId: problemId || null, mode: mode || "coding_problems" });
  };
}

if (typeof module !== "undefined" && module.exports) {
  module.exports = { PBrainHtmlCssEngine, PBrainPracticeEngine, PBrainPractice };
}
