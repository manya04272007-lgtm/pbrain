// PBrain Verbatim Course Hub (C 138, C++ 82, Python 106, Java 188, HTML/CSS 106, R 94, DS 50, ML 100, AI 222, Linux 358)
const PBrainCourseHub = (() => {
  let trackMeta = null;
  let courseData = null;
  let activeSubTab = "lessons"; // overview | lessons | programs | projects | quizzes | interviews
  let selectedLessonIdx = 0;
  let selectedDsLang = "primary"; // primary | secondary
  let lessonSearch = "";
  let lessonLevelFilter = "ALL";
  let programSearch = "";
  let quizFeedback = {};
  let lessonMcqFeedback = {};
  let testFillFeedback = {};
  let currentFilteredLessons = [];
  let currentFilteredPrograms = [];
  let currentProjectsList = [];
  let rVizCatFilter = "ALL";
  const rVizRunState = {};
  let coursePracticeList = [];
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
    htmlCssEval: null
  };

  function normalizeLevel(raw) {
    const u = String(raw || "").toUpperCase();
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
    if (arr.length) {
      return arr.filter((l, i) => doneSet.has(getLessonKey(trackId, l, i))).length;
    }
    const prefix = `${trackId}::`;
    return (appState.completedLessonIds || []).filter(k => String(k).startsWith(prefix)).length;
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

  function normalizeQuizzes(rawList) {
    const out = [];
    (rawList || []).forEach((q, idx) => {
      if (!q) return;
      if (Array.isArray(q._pos)) {
        const p = q._pos;
        if (Array.isArray(q.options) && q.options.length > 0 && p.length >= 4) {
          out.push({
            id: p[0] || `q_${idx}`,
            level: normalizeLevel(p[1]),
            topicTag: p[2] || "",
            question: p[3] || "",
            codeSnippet: q.codeSnippet || null,
            options: q.options,
            correctIndex: Number(q.correctIndex) || 0,
            explanation: q.explanation || ""
          });
        } else if (typeof p[1] === "number" && p.length >= 9) {
          if (Array.isArray(p[6]) && p[6].length) {
            out.push({
              id: p[0], level: normalizeLevel(p[2]), topicTag: p[3] || "",
              question: p[4] || "", codeSnippet: p[5] || null,
              options: p[6], correctIndex: Number(p[7]) || 0, explanation: p[8] || ""
            });
          }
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
        id: q.id || `q_${idx}`,
        level: normalizeLevel(q.level || q.difficulty),
        topicTag: q.topicTag || q.topic || "",
        question: qText,
        codeSnippet: q.codeSnippet || null,
        options: q.options,
        correctIndex: Number(q.correctIndex ?? q.correctOptionIndex ?? 0),
        explanation: q.explanation || ""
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
          out.push({
            id: p[0], number: p[1], category: p[2], level: p[3],
            question: p[4], answer: p[5], code: p[6], takeaway: p[7]
          });
        } else if (p.length >= 5) {
          out.push({
            id: p[0], number: p[1], category: p[2],
            question: p[3], answer: p[4], code: p[5] || null
          });
        }
        return;
      }
      if (!item.question || !item.answer || item.answer === "answer") return;
      out.push({
        id: item.id || `iq_${idx}`,
        number: item.number || idx + 1,
        category: item.category || item.tech || "Core",
        level: item.level || "",
        question: item.question,
        answer: item.answer,
        code: item.codeExample || item.commandOrCodeExample || item.codeSnippet || item.commandExample || item.htmlSnippet || null,
        cssSnippet: item.cssSnippet || null,
        takeaway: item.keyTakeaway || null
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
        ${items.map(x => `<li>${escapeHtml(typeof x === "string" ? x : (x.title || x.name || (x.term ? x.term + ": " + (x.definition || x.meaning || "") : "") || (x.flag ? x.flag + " — " + (x.description || x.meaning || "") : "") || JSON.stringify(x)))}</li>`).join("")}
      </ul></div>`;
  }

  function mapDsLang(raw) {
    const s = String(raw || "").toLowerCase();
    if (s === "r" || /\br\b/.test(s)) return "r";
    if (s.includes("sql")) return "sql";
    return "python";
  }

  function getFilteredCoursePractice() {
    const list = Array.isArray(coursePracticeList) ? coursePracticeList : [];
    if (prac.diffFilter === "ALL") return list;
    return list.filter(p => {
      const d = String(p.difficulty || "").toUpperCase();
      if (prac.diffFilter === "EASY") return d.includes("EASY") || d.includes("BEGINNER") || d.includes("BASIC");
      if (prac.diffFilter === "MEDIUM") return d.includes("MEDIUM") || d.includes("INTERMEDIATE");
      if (prac.diffFilter === "HARD") return d.includes("HARD") || d.includes("ADVANCED");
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
      prac.selectedId = "";
      prac.codeInput = "";
      prac.cssInput = "";
      prac.stdinInput = "";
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

  function renderCoursePracticeTab() {
    const filtered = getFilteredCoursePractice();
    const cur = getActiveCoursePracticeProblem();
    if (!cur) {
      return `
        <div class="card">
          <div class="section-title">No practice problems match difficulty "${escapeHtml(prac.diffFilter)}"</div>
          <div class="chip-row" style="margin-top:8px;">
            <button class="btn btn-outline" onclick="PBrainCourseHub.setPracticeDiff('ALL')" type="button">Show All Exercises</button>
          </div>
        </div>
      `;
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
          <button class="chip" onclick="openCoursePractice('${escapeHtml(trackId)}', '${escapeHtml(cur.id)}')" type="button">⚡ Full Practice Zone (Incl. Bug &amp; Output Drills) →</button>
        </div>
      </div>
    `;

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
      </div>
    `;

    const instructionsHtml = Array.isArray(cur.instructions) && cur.instructions.length
      ? `<ul class="prac-instructions-list">${cur.instructions.map(x => `<li>${escapeHtml(x)}</li>`).join("")}</ul>` : "";

    const ioSummary = (!cur.isDualHtmlCss && (cur.inputFormat || cur.outputFormat || cur.sampleInput || cur.sampleOutput || cur.expectedOutput)) ? `
      <div class="sample-box" style="font-size:0.78rem;">
        ${cur.inputFormat ? `<div><strong>Input Format:</strong> ${escapeHtml(cur.inputFormat)}</div>` : ""}
        ${cur.outputFormat ? `<div><strong>Output Format:</strong> ${escapeHtml(cur.outputFormat)}</div>` : ""}
        ${cur.sampleInput ? `<div style="margin-top:3px;"><strong>Sample Input:</strong> <code>${escapeHtml(cur.sampleInput)}</code></div>` : ""}
        ${(cur.sampleOutput || cur.expectedOutput) ? `<div style="margin-top:3px;"><strong>Expected Output:</strong> <code>${escapeHtml(cur.sampleOutput || cur.expectedOutput)}</code></div>` : ""}
      </div>
    ` : "";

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
              ${ev.missingHtmlTokens.map(t => `<span class="diff-badge" style="color:#e11d48;">✕ HTML: ${escapeHtml(t)}</span>`).join("")}
              ${ev.matchedCssTokens.map(t => `<span class="diff-badge done">✓ CSS: ${escapeHtml(t)}</span>`).join("")}
              ${ev.missingCssTokens.map(t => `<span class="diff-badge" style="color:#e11d48;">✕ CSS: ${escapeHtml(t)}</span>`).join("")}
            </div>
          </div>
        ` : ""}
      `;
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
              </div>
            `).join("")}
          </div>
        </div>
      ` : "";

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
          </div>
        ` : ""}
        ${(prac.runOutputMessage !== null || prac.testResults) ? `
          <div class="practice-console-card ${prac.runOutputIsError ? "is-error" : "is-success"}">
            <div class="practice-console-head">
              <span class="practice-status-pill ${prac.runOutputIsError ? "is-error" : "is-success"}" id="chPracGradeStatusPill">${prac.isGrading ? escapeHtml(prac.gradeStatusText || "Grading...") : (prac.runOutputIsError ? "⚠ Needs Attention / Error" : "✓ Output")}</span>
              <span class="practice-console-lang">${escapeHtml(langSpec.name)}</span>
            </div>
            <pre class="practice-console-text ${prac.runOutputIsError ? "is-error" : ""}">${escapeHtml(prac.runOutputMessage || "")}</pre>
            ${tcHtml}
            <div id="chPracVisualHost" class="visual-host"></div>
          </div>
        ` : ""}
      `;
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
      </div>
    `;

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

  function renderLessonDetail(l, filteredLen, trackLangKey) {
    if (!l) return `<div class="card">No matching lessons. Clear filters to view all topics.</div>`;
    const title = l.topicName || l.title || `Lesson ${l.number || ""}`;
    const level = normalizeLevel(l.level);
    const sec = [l.tech, l.sectionTag || l.module].filter(Boolean).join(" • ");
    const detailText = l.detailedExplanation || l.completeConceptInfo || l.summary || "";
    const extraConceptInfo = (l.completeConceptInfo && l.detailedExplanation && l.completeConceptInfo !== l.detailedExplanation) ? l.completeConceptInfo : "";
    const steps = l.lineByLineExplanation || l.stepByStepExplanation || [];
    const pts = l.importantPoints || l.importantConcepts || [];
    const stdin = l.sampleStdin || l.expectedInput || l.sampleInput || "";
    const expOut = l.expectedOutput || l.expectedBrowserPreview || "";

    let codeBlockHtml = "";
    if (l.htmlCode || l.cssCode) {
      const fullHtml = l.cssCode ? `<style>${l.cssCode}</style>\n${l.htmlCode || ""}` : (l.htmlCode || "");
      codeBlockHtml = `
        <div class="sample-box">
          <div class="section-head"><span style="font-weight:800;font-size:0.8rem;">Live Rendered Browser Preview</span>
            <button class="top-pill-btn accent" onclick="PBrainCourseHub.runCurrentLessonCode('html')" type="button">Edit &amp; Preview in Compiler →</button>
          </div>
          <iframe class="html-preview-frame" style="height:170px;margin-top:6px;" sandbox="allow-scripts" srcdoc="${escapeHtml(fullHtml)}"></iframe>
          ${l.htmlCode ? `<pre class="code-pre" style="margin-top:6px;">${escapeHtml(l.htmlCode)}</pre>` : ""}
          ${l.cssCode ? `<pre class="code-pre" style="margin-top:6px;">/* CSS */\n${escapeHtml(l.cssCode)}</pre>` : ""}
        </div>`;
    } else if (l.primaryCode || l.secondaryCode) {
      const useSec = selectedDsLang === "secondary" && l.secondaryCode;
      const code = useSec ? l.secondaryCode : (l.primaryCode || l.workingProgram || "");
      const langLbl = useSec ? (l.secondaryLanguage || "Secondary") : (l.primaryLanguage || "Python");
      const runLang = mapDsLang(langLbl);
      codeBlockHtml = `
        <div class="sample-box">
          <div class="section-head">
            <span style="font-weight:800;font-size:0.8rem;">Code Example (${escapeHtml(langLbl)})</span>
            <div class="chip-row">
              ${l.primaryCode ? `<button class="chip ${!useSec ? "active" : ""}" onclick="PBrainCourseHub.setDsLang('primary')" type="button">${escapeHtml(l.primaryLanguage || "Primary")}</button>` : ""}
              ${l.secondaryCode ? `<button class="chip ${useSec ? "active" : ""}" onclick="PBrainCourseHub.setDsLang('secondary')" type="button">${escapeHtml(l.secondaryLanguage || "Secondary")}</button>` : ""}
              <button class="btn btn-primary" style="min-height:34px;" onclick="PBrainCourseHub.runCurrentLessonCode('${runLang}')" type="button">▶ Run in Compiler</button>
            </div>
          </div>
          <pre class="code-pre" style="margin-top:6px;">${escapeHtml(code)}</pre>
        </div>`;
    } else if (l.workingProgram) {
      const resolvedLang = mapProgramLang(l.codeLanguage, trackLangKey || "java");
      codeBlockHtml = `
        <div class="sample-box">
          <div class="section-head">
            <span style="font-weight:800;font-size:0.8rem;">Working Program${l.codeLanguage ? " (" + escapeHtml(l.codeLanguage) + ")" : ""}${l.exampleSummary ? " — " + escapeHtml(l.exampleSummary) : ""}</span>
            <button class="btn btn-primary" style="min-height:34px;" onclick="PBrainCourseHub.runCurrentLessonCode('${resolvedLang}')" type="button">▶ Run in Compiler</button>
          </div>
          <pre class="code-pre" style="margin-top:6px;">${escapeHtml(l.workingProgram)}</pre>
          ${stdin ? `<div class="section-sub" style="margin-top:4px;"><strong>Sample Stdin:</strong> <code>${escapeHtml(stdin)}</code></div>` : ""}
        </div>`;
    }

    const lessonMcqs = collectLessonMcqs(l);
    const mcqsHtml = lessonMcqs.map((mcq, mi) => {
      const fbKey = `${l.id}__${mi}`;
      const picked = lessonMcqFeedback[fbKey];
      const corr = Number(mcq.correctIndex ?? mcq.correctOptionIndex ?? 0);
      return `<div class="sample-box" style="border-left:4px solid var(--indigo);">
        <div style="font-weight:800;font-size:0.82rem;margin-bottom:6px;">Quick Lesson Check${lessonMcqs.length > 1 ? " #" + (mi + 1) : ""}: ${escapeHtml(mcq.question || mcq.prompt || "")}</div>
        <div class="chip-row">${mcq.options.map((o, oi) =>
          `<button class="btn ${picked === oi ? (oi === corr ? "btn-emerald" : "btn-outline") : "btn-outline"}" style="justify-content:flex-start;text-align:left;" onclick="PBrainCourseHub.checkLessonMcq('${escapeHtml(fbKey)}',${oi})" type="button">${String.fromCharCode(65 + oi)}. ${escapeHtml(o)}</button>`
        ).join("")}</div>
        ${picked !== undefined && picked !== null ? `<div class="section-sub" style="margin-top:6px;font-weight:700;color:${picked === corr ? "#059669" : "#d97706"};">${picked === corr ? "✓ Correct! " : "Try again — "}${escapeHtml(mcq.explanation || "")}</div>` : ""}
      </div>`;
    }).join("");

    const isDone = trackMeta ? isLessonDone(trackMeta.id, l, selectedLessonIdx) : false;

    return `
      <div class="card">
        <div class="section-head" style="flex-wrap:wrap;gap:8px;">
          <div>
            <div class="section-title">#${l.number || selectedLessonIdx + 1} ${escapeHtml(title)}</div>
            <div class="section-sub">${escapeHtml(level)}${sec ? " • " + escapeHtml(sec) : ""}</div>
          </div>
          <div style="display:flex;gap:6px;flex-wrap:wrap;align-items:center;">
            <button class="btn ${isDone ? "btn-emerald" : "btn-outline"}" style="min-height:36px;" onclick="PBrainCourseHub.toggleCurrentLessonComplete()" type="button">${isDone ? "✓ Lesson Done" : "✓ Complete Lesson"}</button>
            <button class="btn btn-outline" style="min-height:36px;" ${selectedLessonIdx <= 0 ? "disabled" : ""} onclick="PBrainCourseHub.stepLesson(-1)" type="button">← Prev</button>
            <button class="btn btn-outline" style="min-height:36px;" ${selectedLessonIdx >= filteredLen - 1 ? "disabled" : ""} onclick="PBrainCourseHub.stepLesson(1)" type="button">Next →</button>
          </div>
        </div>
        ${l.introduction ? `<p style="font-size:0.84rem;color:var(--text-primary);line-height:1.5;">${escapeHtml(l.introduction)}</p>` : ""}
        ${l.definition ? `<div class="explain-box"><span>📘</span><div><strong>Definition:</strong> ${escapeHtml(l.definition)}</div></div>` : ""}
        ${detailText ? `<p style="font-size:0.81rem;color:var(--text-secondary);line-height:1.55;white-space:pre-wrap;">${escapeHtml(detailText)}</p>` : ""}
        ${extraConceptInfo ? `<div class="sample-box" style="font-size:0.8rem;color:var(--text-secondary);white-space:pre-wrap;"><strong>Complete Concept Overview:</strong>\n${escapeHtml(extraConceptInfo)}</div>` : ""}
        ${l.commandDescription ? `<div class="sample-box" style="font-size:0.8rem;color:var(--text-secondary);"><strong>Command Purpose:</strong> ${escapeHtml(l.commandDescription)}</div>` : ""}
        ${l.syntax ? `<div class="sample-box"><div style="font-weight:800;font-size:0.78rem;margin-bottom:4px;">Syntax</div><pre>${escapeHtml(l.syntax)}</pre></div>` : ""}
        ${codeBlockHtml}
        ${expOut ? `<div class="result-box"><div style="font-weight:800;margin-bottom:2px;">Expected Output</div><pre style="white-space:pre-wrap;font-family:ui-monospace,monospace;font-size:0.75rem;">${escapeHtml(expOut)}</pre></div>` : ""}
        ${l.executionInstructions ? `<div class="sample-box" style="font-size:0.78rem;"><strong>Execution Notes:</strong> ${escapeHtml(l.executionInstructions)}</div>` : ""}
        ${renderBullets("Line-by-Line Walkthrough", steps)}
        ${renderBullets("Working Principles", l.workingPrinciples)}
        ${renderBullets("Architecture & Components", l.architectureComponents || l.architectureSummary)}
        ${renderBullets("Types & Classifications", l.typesAndClassifications || l.classifications)}
        ${renderBullets("Command Options & Flags", l.commandOptions)}
        ${renderBullets("Important Points", pts)}
        ${renderBullets("Important Notes", l.importantNotes)}
        ${renderBullets("Key Terminology", l.importantTerminology)}
        ${renderBullets("Required Libraries", l.requiredLibraries)}
        ${renderBullets("Advantages", l.advantages)}
        ${renderBullets("Disadvantages", l.disadvantages)}
        ${renderBullets("Practical Use Cases", l.practicalUseCases)}
        ${renderBullets("Real-World Applications", l.realWorldApplications)}
        ${renderBullets("Common Errors & Troubleshooting", l.commonErrors || l.troubleshooting)}
        ${renderBullets("Practice Questions", l.practiceQuestions)}
        ${mcqsHtml}
      </div>`;
  }

  function render() {
    const host = document.getElementById("lessonReaderCard");
    if (!host || !trackMeta) return;
    host.style.display = "flex";
    document.getElementById("readerTitle").textContent = trackMeta.title;
    document.getElementById("readerCategory").textContent = `${trackMeta.category} • ${trackMeta.level} • ${trackMeta.lessons} Lessons`;
    document.getElementById("readerBody").textContent = trackMeta.summary;

    const done = appState.completedTrackIds.includes(trackMeta.id);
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
      modHost.innerHTML = `<div class="sample-box">Loading complete ${escapeHtml(trackMeta.title)} curriculum &amp; interactive exercises...</div>`;
      return;
    }

    const lessons = courseData.lessons || [];
    const programs = courseData.programs || [];
    const projects = courseData.projects || [];
    currentProjectsList = projects;
    const frameworks = courseData.frameworks || [];
    const tests = courseData.tests || [];
    const commands = courseData.commands || [];
    const quizzes = normalizeQuizzes(courseData.quizzes);
    const interviews = normalizeInterviews(courseData.interviews);
    const hasOverview = !!(courseData.overview || (courseData.history && courseData.history.length) || (courseData.modules && courseData.modules.length));

    const rVizExamples = (trackMeta.id === "r_programming" && typeof PBrainVisuals !== "undefined" && Array.isArray(PBrainVisuals.R_GRAPH_EXAMPLES))
      ? PBrainVisuals.R_GRAPH_EXAMPLES
      : [];

    const tabs = [];
    if (hasOverview) tabs.push({ id: "overview", label: "Overview & Modules" });
    if (lessons.length) tabs.push({ id: "lessons", label: `Lessons (${lessons.length})` });
    if (coursePracticeList.length) tabs.push({ id: "practice", label: `Practice Zone (${coursePracticeList.length})` });
    if (rVizExamples.length) tabs.push({ id: "visuals", label: `Graphs & ggplot2 (${rVizExamples.length})` });
    if (programs.length) tabs.push({ id: "programs", label: `Programs (${programs.length})` });
    if (projects.length || frameworks.length || tests.length || commands.length) {
      const cnt = projects.length + frameworks.length + tests.length + commands.length;
      tabs.push({ id: "projects", label: `Projects & Extras (${cnt})` });
    }
    if (quizzes.length) tabs.push({ id: "quizzes", label: `Quizzes (${quizzes.length})` });
    if (interviews.length) tabs.push({ id: "interviews", label: `Interviews (${interviews.length})` });

    if (!tabs.some(t => t.id === activeSubTab) && tabs.length) activeSubTab = tabs[0].id;

    const totalLessonsCount = lessons.length || trackMeta.lessons || 1;
    const doneLessonsCount = getCourseDoneLessonCount(trackMeta.id, lessons);
    const coursePct = Math.min(100, Math.round((doneLessonsCount / Math.max(1, totalLessonsCount)) * 100));

    let bodyHtml = `
      <div class="learn-hub-progress-strip">
        <div class="learn-hub-progress-top">
          <span><strong>Course Progress:</strong> ${doneLessonsCount} / ${totalLessonsCount} Lessons Completed</span>
          <span class="learn-hub-pct">${coursePct}%</span>
        </div>
        <div class="progress-track"><div class="progress-fill" style="width:${coursePct}%;background:${escapeHtml(trackMeta.color || "var(--blue)")};"></div></div>
        <div class="learn-hub-stats-row">
          ${lessons.length ? `<span>📘 ${lessons.length} Lessons</span>` : ""}
          ${coursePracticeList.length ? `<span>⚡ ${coursePracticeList.length} Practice Exercises</span>` : ""}
          ${rVizExamples.length ? `<span>📈 ${rVizExamples.length} Graph Labs</span>` : ""}
          ${programs.length ? `<span>💻 ${programs.length} Programs</span>` : ""}
          ${projects.length ? `<span>🚀 ${projects.length} Projects</span>` : ""}
          ${quizzes.length ? `<span>❓ ${quizzes.length} Quizzes</span>` : ""}
          ${interviews.length ? `<span>🎯 ${interviews.length} Interviews</span>` : ""}
        </div>
      </div>
      <div class="chip-row" style="margin-bottom:8px;">${tabs.map(t =>
      `<button class="chip ${activeSubTab === t.id ? "active" : ""}" onclick="PBrainCourseHub.setTab('${t.id}')" type="button">${escapeHtml(t.label)}</button>`
    ).join("")}<button class="chip practice-shortcut-dsa" onclick="openCoursePractice('${escapeHtml(trackMeta.id)}')" type="button">⚡ Full ${escapeHtml(trackMeta.short)} Practice →</button></div>`;

    if (activeSubTab === "overview") {
      if (courseData.overview) {
        const ov = courseData.overview;
        bodyHtml += `<div class="sample-box"><pre style="white-space:pre-wrap;color:var(--text-primary);font-family:inherit;font-size:0.82rem;">${escapeHtml(typeof ov === "string" ? ov : JSON.stringify(ov, null, 2))}</pre></div>`;
      }
      if (Array.isArray(courseData.history) && courseData.history.length) {
        bodyHtml += `<div class="grid-2">${courseData.history.map(h => `<div class="sample-box">
          <div style="font-weight:800;">${h.number || ""}. ${escapeHtml(h.title || "")}</div>
          <p style="font-size:0.78rem;color:var(--text-secondary);margin:4px 0;">${escapeHtml(h.summary || "")}</p>
          ${renderBullets("Key Points", h.keyPoints)}
        </div>`).join("")}</div>`;
      }
      if (Array.isArray(courseData.modules) && courseData.modules.length) {
        bodyHtml += courseData.modules.map(m => `<div class="card">
          <div style="font-weight:800;font-size:0.9rem;">Module ${m.number || ""}: ${escapeHtml(m.title)}</div>
          <div class="section-sub">${escapeHtml(m.kannadaTitle || "")} — ${escapeHtml(m.summary || "")}</div>
          ${(m.topics || []).map(tp => `<div class="sample-box"><div style="font-weight:700;font-size:0.82rem;">${escapeHtml(tp.title)}</div>
            <div style="font-size:0.78rem;color:var(--text-secondary);margin-top:2px;">${escapeHtml(tp.englishExplanation || "")}</div>
            ${tp.kannadaMeaning ? `<div style="font-size:0.76rem;color:var(--indigo);margin-top:3px;">${escapeHtml(tp.kannadaMeaning)}</div>` : ""}
            ${tp.codeExample ? `<pre class="code-pre" style="margin-top:6px;">${escapeHtml(tp.codeExample)}</pre>` : ""}
          </div>`).join("")}
        </div>`).join("");
      }
    } else if (activeSubTab === "practice") {
      bodyHtml += renderCoursePracticeTab();
    } else if (activeSubTab === "lessons") {
      const q = lessonSearch.trim().toLowerCase();
      const filtered = lessons.filter(l => {
        const lvlOk = lessonLevelFilter === "ALL" || normalizeLevel(l.level) === lessonLevelFilter;
        const txt = `${l.topicName || l.title || ""} ${l.sectionTag || l.module || ""} ${l.tech || ""}`.toLowerCase();
        return lvlOk && (!q || txt.includes(q));
      });
      currentFilteredLessons = filtered;
      if (selectedLessonIdx >= filtered.length) selectedLessonIdx = 0;
      const cur = filtered[selectedLessonIdx];
      bodyHtml += `
        <div style="display:flex;gap:8px;flex-wrap:wrap;align-items:center;margin-bottom:8px;">
          <input class="search-input" style="flex:1;min-width:180px;" value="${escapeHtml(lessonSearch)}" placeholder="Filter lessons..." oninput="PBrainCourseHub.setLessonSearch(this.value)" />
          <div class="chip-row">${["ALL", "BEGINNER", "INTERMEDIATE", "ADVANCED"].map(lv =>
            `<button class="chip ${lessonLevelFilter === lv ? "active" : ""}" onclick="PBrainCourseHub.setLessonLevel('${lv}')" type="button">${lv}</button>`
          ).join("")}</div>
        </div>
        <div class="grid-2">
          <div class="card" style="max-height:580px;overflow-y:auto;">
            <div class="section-head"><span class="section-title">Topics (${filtered.length})</span><span class="diff-badge">${escapeHtml(trackMeta.short)}</span></div>
            ${filtered.map((l, idx) => {
              const rowDone = trackMeta ? isLessonDone(trackMeta.id, l, idx) : false;
              return `<div class="dsa-list-item ${idx === selectedLessonIdx ? "selected" : ""}" onclick="PBrainCourseHub.selectLesson(${idx})">
              <div><div style="font-weight:700;font-size:0.8rem;">#${l.number || idx + 1} ${escapeHtml(l.topicName || l.title || "Topic")}</div>
              <div class="section-sub">${escapeHtml(normalizeLevel(l.level))}${l.tech ? " • " + escapeHtml(l.tech) : ""}${l.sectionTag || l.module ? " • " + escapeHtml(l.sectionTag || l.module) : ""}</div></div>
              <span class="diff-badge ${rowDone ? "done" : ""}">${rowDone ? "✓ Done" : "Read"}</span>
            </div>`;
            }).join("")}
          </div>
          <div>${renderLessonDetail(cur, filtered.length, trackMeta.langKey)}</div>
        </div>`;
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
                  <div class="r-viz-meta-item">
                    <div class="r-viz-meta-label">Sample Data</div>
                    <div class="r-viz-meta-val"><code>${escapeHtml(ex.sampleData)}</code></div>
                  </div>
                  <div class="r-viz-meta-item">
                    <div class="r-viz-meta-label">Explanation</div>
                    <div class="r-viz-meta-val">${escapeHtml(ex.explanation)}</div>
                  </div>
                  <div class="r-viz-meta-item">
                    <div class="r-viz-meta-label">Expected Learning Outcome</div>
                    <div class="r-viz-meta-val">${escapeHtml(ex.learningOutcome)}</div>
                  </div>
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
                    <div id="rviz-host-${escapeHtml(ex.id)}" class="visual-host"></div>
                  </div>
                ` : ""}
              </article>
            `;
          }).join("")}
        </div>`;
    } else if (activeSubTab === "programs") {
      const q = programSearch.trim().toLowerCase();
      const filtered = programs.filter(p => !q || JSON.stringify(p).toLowerCase().includes(q)).slice(0, 60);
      currentFilteredPrograms = filtered;
      bodyHtml += `
        <input class="search-input" style="margin-bottom:8px;" value="${escapeHtml(programSearch)}" placeholder="Search programs (showing up to 60 of ${programs.length})..." oninput="PBrainCourseHub.setProgramSearch(this.value)" />
        <div class="grid-2">${filtered.map((p, i) => {
          const isWeb = !!(p.htmlCode || p.cssCode);
          const fullHtml = isWeb ? (p.cssCode ? `<style>${p.cssCode}</style>\n${p.htmlCode || ""}` : (p.htmlCode || "")) : "";
          const code = isWeb ? fullHtml : (p.code || p.sourceCode || p.workingProgram || "");
          const stdin = p.sampleInput || p.sampleStdin || "";
          const desc = p.problemDescription || p.description || p.aim || p.summary || "";
          const expOut = p.expectedOutput || p.expectedBrowserPreview || "";
          return `<div class="card">
            <div class="section-head"><div style="font-weight:800;font-size:0.86rem;">#${p.number || i + 1} ${escapeHtml(p.title || p.name || "Program")}</div><span class="diff-badge">${escapeHtml(normalizeLevel(p.level || p.difficulty))}</span></div>
            ${desc ? `<p style="font-size:0.78rem;color:var(--text-secondary);">${escapeHtml(desc)}</p>` : ""}
            ${isWeb ? `<iframe class="html-preview-frame" style="height:150px;" sandbox="allow-scripts" srcdoc="${escapeHtml(fullHtml)}"></iframe>` : ""}
            ${p.htmlCode ? `<pre class="code-pre">${escapeHtml(p.htmlCode)}</pre>` : ""}
            ${p.cssCode ? `<pre class="code-pre">/* CSS */\n${escapeHtml(p.cssCode)}</pre>` : ""}
            ${!isWeb && code ? `<pre class="code-pre">${escapeHtml(code)}</pre>` : ""}
            ${stdin ? `<div class="section-sub"><strong>Sample Stdin:</strong> <code>${escapeHtml(stdin)}</code></div>` : ""}
            ${code ? `<button class="btn btn-primary" onclick="PBrainCourseHub.runFilteredProgram(${i})" type="button">▶ ${isWeb ? "Open & Preview Live" : "Run in Compiler"}</button>` : ""}
            ${p.explanation ? `<div style="font-size:0.76rem;color:var(--text-secondary);"><strong>Explanation:</strong> ${escapeHtml(p.explanation)}</div>` : ""}
            ${expOut ? `<div class="sample-box"><pre>${escapeHtml(expOut)}</pre></div>` : ""}
          </div>`;
        }).join("")}</div>`;
    } else if (activeSubTab === "projects") {
      bodyHtml += `<div style="display:flex;flex-direction:column;gap:12px;">`;
      if (projects.length) {
        bodyHtml += `<div class="section-title">Mini-Projects (${projects.length})</div><div class="grid-2">${projects.map((pr, i) => {
          const isWeb = !!(pr.htmlCode || pr.cssCode);
          const fullHtml = isWeb ? (pr.cssCode ? `<style>${pr.cssCode}</style>\n${pr.htmlCode || ""}` : (pr.htmlCode || "")) : "";
          const code = isWeb ? fullHtml : (pr.code || pr.sourceCode || pr.starterCode || "");
          const desc = pr.projectDescription || pr.description || pr.overview || pr.projectIntroduction || pr.problemStatement || pr.summary || pr.goal || "";
          const obj = pr.objective || pr.projectObjective || pr.businessImpact || "";
          const expOut = pr.expectedOutput || pr.expectedResult || pr.projectResult || pr.expectedPreview || "";
          return `<div class="card">
            <div class="section-head"><div style="font-weight:800;">#${pr.number || i + 1} ${escapeHtml(pr.title || pr.name)}</div><span class="diff-badge">${escapeHtml(normalizeLevel(pr.difficulty || pr.level))}</span></div>
            ${desc ? `<p style="font-size:0.78rem;color:var(--text-secondary);white-space:pre-wrap;">${escapeHtml(desc)}</p>` : ""}
            ${obj ? `<div class="explain-box" style="font-size:0.76rem;"><span>🎯</span><div><strong>Objective:</strong> ${escapeHtml(obj)}</div></div>` : ""}
            ${renderBullets("Requirements & Tools", pr.requirements || pr.pipelineSteps || pr.requiredLibraries || pr.toolsUsed || pr.requiredTools)}
            ${isWeb ? `<iframe class="html-preview-frame" style="height:160px;" sandbox="allow-scripts" srcdoc="${escapeHtml(fullHtml)}"></iframe>` : ""}
            ${pr.htmlCode ? `<pre class="code-pre">${escapeHtml(pr.htmlCode)}</pre>` : ""}
            ${pr.cssCode ? `<pre class="code-pre">/* CSS */\n${escapeHtml(pr.cssCode)}</pre>` : ""}
            ${!isWeb && code ? `<pre class="code-pre">${escapeHtml(code)}</pre>` : ""}
            ${code ? `<button class="btn btn-primary" onclick="PBrainCourseHub.runProject(${i})" type="button">▶ ${isWeb ? "Open & Preview Project" : "Run Project in Compiler"}</button>` : ""}
            ${renderBullets("Step-by-Step Guide", pr.stepByStepExplanation || pr.codeExplanation)}
            ${expOut ? `<div class="result-box"><pre style="white-space:pre-wrap;font-size:0.74rem;">${escapeHtml(expOut)}</pre></div>` : ""}
          </div>`;
        }).join("")}</div>`;
      }
      if (frameworks.length) {
        bodyHtml += `<div class="section-title">Java Frameworks (${frameworks.length})</div><div class="grid-2">${frameworks.map(fw => `
          <div class="card"><div class="section-head"><div style="font-weight:800;">${fw.number}. ${escapeHtml(fw.name)}</div><span class="diff-badge">${escapeHtml(fw.category || "")}</span></div>
          <p style="font-size:0.78rem;color:var(--text-secondary);">${escapeHtml(fw.summary || "")}</p>
          <div class="sample-box" style="font-size:0.76rem;"><strong>Use when:</strong> ${escapeHtml(fw.whenToUse || fw.whatItDoes || "")}</div>
          ${fw.codeExample ? `<pre class="code-pre">${escapeHtml(fw.codeExample)}</pre>` : ""}</div>`).join("")}</div>`;
      }
      if (tests.length) {
        bodyHtml += `<div class="section-title">Module Practice Tests (${tests.length})</div><div class="grid-2">${tests.map((t, i) => {
          const isFill = t.type === "FILL_BLANK";
          const isCoding = t.type === "CODING_CHALLENGE" || (!isFill && (!Array.isArray(t.options) || !t.options.length));
          const fillMsg = testFillFeedback[i];
          return `<div class="sample-box"><div style="font-weight:700;font-size:0.82rem;white-space:pre-wrap;">${i + 1}. ${escapeHtml(t.prompt)}</div>
            ${t.kannadaHint ? `<div class="section-sub" style="margin:3px 0;color:var(--indigo);">${escapeHtml(t.kannadaHint)}</div>` : ""}
            ${t.codeSnippet || t.starterCode ? `<pre class="code-pre" style="margin:6px 0;">${escapeHtml(t.codeSnippet || t.starterCode)}</pre>` : ""}
            ${isFill
              ? `<div style="display:flex;gap:8px;margin-top:6px;flex-wrap:wrap;">
                   <input class="search-input" id="ct-fill-${i}" style="flex:1;min-width:140px;min-height:38px;" placeholder="Type exact answer..." />
                   <button class="btn btn-primary" style="min-height:38px;" onclick="PBrainCourseHub.checkFillTest(${i})" type="button">Check Answer</button>
                 </div>
                 ${fillMsg ? `<div class="section-sub" style="margin-top:4px;font-weight:700;color:${fillMsg.ok ? "#059669" : "#d97706"};">${escapeHtml(fillMsg.text)}</div>` : ""}`
              : isCoding
                ? `<div style="display:flex;gap:8px;align-items:center;flex-wrap:wrap;margin-top:6px;">
                     ${t.starterCode ? `<button class="btn btn-primary" style="min-height:36px;" onclick="PBrainCourseHub.runTestStarter(${i})" type="button">▶ Solve in Compiler</button>` : ""}
                     ${t.expectedSampleOutput ? `<span class="section-sub"><strong>Expected:</strong> <code>${escapeHtml(t.expectedSampleOutput)}</code></span>` : ""}
                   </div>
                   ${t.explanation ? `<div class="section-sub" style="margin-top:4px;">${escapeHtml(t.explanation)}</div>` : ""}`
                : `<div class="chip-row" style="margin-top:6px;">${(t.options || []).map((o, oi) => `<button class="btn btn-outline" onclick="PBrainCourseHub.checkTest(${i},${oi},${t.correctOptionIndex})" type="button">${escapeHtml(o)}</button>`).join("")}</div>
                   <div id="ct-msg-${i}" class="section-sub" style="margin-top:4px;font-weight:700;"></div>`}
          </div>`;
        }).join("")}</div>`;
      }
      if (commands.length) {
        bodyHtml += `<div class="section-title">Linux Command Reference (${commands.length})</div><div class="grid-3">${commands.map((c, idx) => `
          <div class="sample-box"><div style="font-weight:800;color:var(--blue);">${escapeHtml(c.command || c.name || c.title)}</div>
          <div style="font-size:0.76rem;color:var(--text-secondary);">${escapeHtml(c.description || c.purpose || c.summary || "")}</div>
          ${c.syntax || c.example ? `<pre style="margin-top:4px;">${escapeHtml(c.syntax || c.example)}</pre>` : ""}
          ${c.runnableExample ? `<button class="btn btn-outline" style="min-height:32px;margin-top:6px;" onclick="PBrainCourseHub.runCommandDoc(${idx})" type="button">▶ Run in Bash</button>` : ""}</div>`).join("")}</div>`;
      }
      bodyHtml += `</div>`;
    } else if (activeSubTab === "quizzes") {
      bodyHtml += `<div style="display:flex;flex-direction:column;gap:10px;">${quizzes.map((q, qi) => {
        const picked = quizFeedback[q.id];
        return `<div class="sample-box"><div style="font-weight:700;font-size:0.84rem;">${qi + 1}. ${escapeHtml(q.question)}</div>
          ${q.codeSnippet ? `<pre class="code-pre" style="margin:6px 0;">${escapeHtml(q.codeSnippet)}</pre>` : ""}
          <div class="chip-row" style="margin-top:6px;">${q.options.map((o, oi) => `<button class="btn ${picked === oi && oi === q.correctIndex ? "btn-emerald" : "btn-outline"}" onclick="PBrainCourseHub.answerQuiz('${escapeHtml(q.id)}',${oi},${q.correctIndex})" type="button">${escapeHtml(o)}</button>`).join("")}</div>
          ${picked !== undefined ? `<div class="section-sub" style="margin-top:4px;font-weight:700;color:${picked === q.correctIndex ? "#059669" : "#e11d48"};">${picked === q.correctIndex ? "✓ Correct! " : "Incorrect — "}${escapeHtml(q.explanation)}</div>` : ""}
        </div>`;
      }).join("")}</div>`;
    } else if (activeSubTab === "interviews") {
      bodyHtml += `<div style="display:flex;flex-direction:column;gap:10px;">${interviews.map((iv, idx) => `
        <div class="sample-box"><div class="section-head"><div style="font-weight:800;font-size:0.86rem;">${idx + 1}. ${escapeHtml(iv.question)}</div><span class="diff-badge">${escapeHtml(iv.category)}</span></div>
        <p style="font-size:0.8rem;color:var(--text-secondary);margin-top:4px;white-space:pre-wrap;">${escapeHtml(iv.answer)}</p>
        ${iv.code ? `<pre class="code-pre" style="margin-top:6px;">${escapeHtml(iv.code)}</pre>` : ""}
        ${iv.cssSnippet ? `<pre class="code-pre" style="margin-top:6px;">/* CSS */\n${escapeHtml(iv.cssSnippet)}</pre>` : ""}
        ${iv.takeaway ? `<div class="section-sub" style="margin-top:4px;"><strong>Takeaway:</strong> ${escapeHtml(iv.takeaway)}</div>` : ""}</div>`).join("")}</div>`;
    }

    modHost.innerHTML = bodyHtml;

    if (activeSubTab === "practice") {
      bindHubPracticeEditorEvents();
      const vHost = document.getElementById("chPracVisualHost");
      if (vHost && typeof PBrainVisuals !== "undefined") {
        if (prac.runResultRaw && !prac.runResultRaw.isHtmlPreview) {
          PBrainVisuals.renderExecutionVisuals(vHost, prac.runResultRaw);
        } else {
          PBrainVisuals.clearVisualHost(vHost);
        }
      }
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
  }

  return {
    async open(trackId, targetLessonId, initialFilter) {
      const t = TRACKS.find(x => x.id === trackId || x.dataFile === trackId);
      if (!t) return;
      if (t.routeOverride) { navigateTo(t.routeOverride); return; }
      trackMeta = t;
      courseData = null;
      coursePracticeList = [];
      prac.diffFilter = "ALL";
      hydrateHubPracticeProblem(null);
      activeSubTab = initialFilter === "__practice__" ? "practice" : "lessons";
      rVizCatFilter = "ALL";
      selectedLessonIdx = 0;
      lessonSearch = initialFilter && initialFilter !== "__practice__" ? initialFilter : "";
      lessonLevelFilter = "ALL";
      programSearch = "";
      quizFeedback = {};
      lessonMcqFeedback = {};
      testFillFeedback = {};
      render();
      const vp = document.getElementById("mainViewport");
      if (vp) vp.scrollTop = 0;

      if (t.dataFile) {
        try {
          const [loadedCourse, loadedCp] = await Promise.all([
            PBrainDataLoader.loadCourse(t.id),
            PBrainDataLoader.loadCoursePractice ? PBrainDataLoader.loadCoursePractice().catch(() => null) : Promise.resolve(null)
          ]);
          courseData = loadedCourse;
          if (loadedCp && loadedCp.courses && loadedCp.courses[t.id] && Array.isArray(loadedCp.courses[t.id].problems)) {
            coursePracticeList = loadedCp.courses[t.id].problems;
            if (coursePracticeList.length) hydrateHubPracticeProblem(coursePracticeList[0]);
          }
          if (targetLessonId && Array.isArray(courseData.lessons)) {
            const foundIdx = courseData.lessons.findIndex(l => l.id === targetLessonId);
            if (foundIdx >= 0) selectedLessonIdx = foundIdx;
          }
        } catch (err) {
          document.getElementById("readerModules").innerHTML = `<div class="card">Error loading course JSON: ${escapeHtml(err.message)}</div>`;
          return;
        }
        render();
      }
    },
    setTab(t) { activeSubTab = t; render(); },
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
    togglePracticeHint() { prac.showHint = !prac.showHint; render(); },
    togglePracticeSolution() { prac.showSolution = !prac.showSolution; render(); },
    loadPracticeSolution() {
      const cur = getActiveCoursePracticeProblem();
      if (!cur) return;
      if (cur.isDualHtmlCss) {
        prac.codeInput = cur.solutionHtml || "";
        prac.cssInput = cur.solutionCss || "";
      } else if (cur.solutionCode) {
        prac.codeInput = cur.solutionCode;
      }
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
        if (ev.passed && typeof PBrainPracticeEngine !== "undefined") {
          PBrainPracticeEngine.recordProblemSolved(trackMeta.id, cur, "html");
        }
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
          ? PBrainPracticeEngine.evaluateSingleRun(cur, prac.codeInput, res)
          : { passed: res.success, missingTokens: [] };
        const msg = [PBrainCompiler.formatResult(res)];
        if (evalRes.missingTokens && evalRes.missingTokens.length) {
          msg.push(`\n⚠ Missing required constructs: ${evalRes.missingTokens.join(", ")}`);
        }
        if (evalRes.passed) {
          msg.push("\n✓ Output verified!");
          if (typeof PBrainPracticeEngine !== "undefined") {
            PBrainPracticeEngine.recordProblemSolved(trackMeta.id, cur, langId);
          }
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
        if (graded.allPassed) {
          PBrainPracticeEngine.recordProblemSolved(trackMeta.id, cur, langId);
        }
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
      const res = await PBrainCompiler.execute("r", ex.code, ex.stdin || "");
      rVizRunState[id] = { running: false, res };
      render();
      if (res.success && typeof recordActivity === "function") {
        recordActivity(`Rendered R graph: ${ex.title}`);
      }
    },
    setLessonSearch(v) { lessonSearch = v; selectedLessonIdx = 0; render(); },
    setLessonLevel(lv) { lessonLevelFilter = lv; selectedLessonIdx = 0; render(); },
    setProgramSearch(v) { programSearch = v; render(); },
    selectLesson(idx) { selectedLessonIdx = idx; selectedDsLang = "primary"; render(); },
    stepLesson(delta) { selectedLessonIdx = Math.max(0, Math.min(Math.max(0, currentFilteredLessons.length - 1), selectedLessonIdx + delta)); selectedDsLang = "primary"; render(); },
    toggleCurrentLessonComplete() {
      if (!trackMeta) return;
      const cur = currentFilteredLessons[selectedLessonIdx];
      if (!cur) return;
      if (!Array.isArray(appState.completedLessonIds)) appState.completedLessonIds = [];
      const key = getLessonKey(trackMeta.id, cur, selectedLessonIdx);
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
    close() {
      trackMeta = null;
      const host = document.getElementById("lessonReaderCard");
      if (host) host.style.display = "none";
    },
    setDsLang(which) { selectedDsLang = which; render(); },
    runCurrentLessonCode(explicitLang) {
      const l = currentFilteredLessons[selectedLessonIdx];
      if (!l) return;
      const info = getLessonCodeAndLang(l);
      openCompilerWithCode(explicitLang || info.lang, info.code, info.stdin);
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
        msg.style.color = "#059669";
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
        msg.style.color = "#e11d48";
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
    refresh() { render(); }
  };
})();
