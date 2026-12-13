// PBrain Practice Zone — 1:1 Android CodingPracticeScreen.kt Parity
// Modes: Coding Problems, Find the Bug, Guess the Output + DSA Banner + 13-Lang Compiler
const PBrainPractice = (() => {
  const PROBLEM_CHALLENGE_MAP = {
    p1: "code_b_two_sum",
    p2: "code_i_valid_parens",
    p3: "code_a_max_subarray"
  };

  // Language order matching Android CompilerLanguage + HTML/CSS Web preview
  const LANG_ORDER = ["c", "cpp", "java", "python", "kotlin", "javascript", "html", "csharp", "go", "ruby", "php", "r", "bash"];

  const state = {
    data: null,
    loadError: "",
    mode: "coding_problems", // "coding_problems" | "find_the_bug" | "guess_the_output"
    activeProblemId: "p1",
    activeLang: "kotlin",
    activeCodeTab: 0, // 0 = Code Editor, 1 = Optimal Solution & Notes
    activeSolutionLang: "summary",
    codeInput: "",
    stdinInput: "",
    isRunning: false,
    runOutputMessage: null,
    runOutputIsError: false,
    runResultRaw: null,
    runExpectedPassed: false,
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
    all.forEach(l => { if (!map.has(l.id) || !LANG_ORDER.includes(l.id)) ordered.push(l); });
    return ordered;
  }

  function getLangSpec(langId) {
    return getOrderedLanguages().find(l => l.id === langId) || getOrderedLanguages()[0] || { id: "kotlin", name: "Kotlin", fileName: "Main.kt" };
  }

  function getProblemsList() {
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
        constraints: linked ? linked.constraints : "",
        hint: linked ? linked.hint : "",
        complexityAnalysis: linked ? linked.complexityAnalysis : "",
        starterByLang: byLang,
        referenceByLang: refByLang,
        expectedVariants: expectedVariants.filter(Boolean)
      };
    });
  }

  function getActiveProblem() {
    const list = getProblemsList();
    return list.find(p => p.id === state.activeProblemId) || list[0] || null;
  }

  function getDefaultStarterFor(problem, langId) {
    if (problem && problem.starterByLang && problem.starterByLang[langId]) {
      return problem.starterByLang[langId];
    }
    if (typeof COMPILER_TEMPLATES !== "undefined" && COMPILER_TEMPLATES[langId] && COMPILER_TEMPLATES[langId].presets && COMPILER_TEMPLATES[langId].presets[0]) {
      return COMPILER_TEMPLATES[langId].presets[0].code;
    }
    return "";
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

  function isProblemSolved(problemId) {
    const ids = (typeof appState !== "undefined" && appState.telemetry && Array.isArray(appState.telemetry.solvedPracticeIds))
      ? appState.telemetry.solvedPracticeIds : [];
    return ids.includes(`prac_${problemId}`) || ids.includes(`prac_code_${PROBLEM_CHALLENGE_MAP[problemId] || problemId}`);
  }

  function hydrateInitialProblem() {
    const prob = getActiveProblem();
    if (prob && !state.codeInput) {
      state.activeProblemId = prob.id;
      state.activeLang = "kotlin";
      state.codeInput = getDefaultStarterFor(prob, "kotlin");
    }
  }

  async function loadData() {
    if (state.data) return state.data;
    const loaded = await PBrainDataLoader.loadCareerInterview();
    state.data = loaded;
    state.loadError = "";
    hydrateInitialProblem();
    return loaded;
  }

  function setMode(modeId) {
    state.mode = ["coding_problems", "find_the_bug", "guess_the_output"].includes(modeId) ? modeId : "coding_problems";
    render();
  }

  function selectProblem(problemId) {
    const list = getProblemsList();
    const prob = list.find(p => p.id === problemId);
    if (!prob) return;
    state.activeProblemId = prob.id;
    state.activeLang = "kotlin";
    state.codeInput = getDefaultStarterFor(prob, "kotlin");
    state.runOutputMessage = null;
    state.runOutputIsError = false;
    state.runResultRaw = null;
    state.runExpectedPassed = false;
    state.activeSolutionLang = "summary";
    render();
  }

  function selectLanguage(langId) {
    const prob = getActiveProblem();
    const prevCode = state.codeInput;
    state.activeLang = langId;
    if (isTemplateOrBlank(prevCode, prob)) {
      state.codeInput = getDefaultStarterFor(prob, langId);
    }
    state.runOutputMessage = null;
    state.runOutputIsError = false;
    state.runResultRaw = null;
    state.runExpectedPassed = false;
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

  function resetCode() {
    const prob = getActiveProblem();
    state.codeInput = getDefaultStarterFor(prob, state.activeLang);
    state.stdinInput = "";
    state.runOutputMessage = null;
    state.runOutputIsError = false;
    state.runResultRaw = null;
    state.runExpectedPassed = false;
    render();
  }

  function clearOutput() {
    state.runOutputMessage = null;
    state.runOutputIsError = false;
    state.runResultRaw = null;
    state.runExpectedPassed = false;
    render();
  }

  function openPlayground() {
    const ta = document.getElementById("practiceCodeEditor");
    if (ta) state.codeInput = ta.value;
    const stdinEl = document.getElementById("practiceStdinInput");
    if (stdinEl) state.stdinInput = stdinEl.value;
    if (typeof openCompilerWithCode === "function") {
      const prob = getActiveProblem();
      const code = state.codeInput || getDefaultStarterFor(prob, state.activeLang);
      openCompilerWithCode(state.activeLang, code, state.stdinInput || "");
    } else if (typeof navigateTo === "function") {
      navigateTo("compiler");
    }
  }

  function openDsaPractice() {
    if (typeof openDsaCat === "function") openDsaCat("All");
    else if (typeof navigateTo === "function") navigateTo("dsa");
  }

  function parseMarkdownTables(stdout) {
    const lines = String(stdout || "").split(/\r?\n/);
    const tables = [];
    let i = 0;
    while (i < lines.length - 1) {
      const cur = lines[i].trim();
      const next = lines[i + 1].trim();
      if (cur.startsWith("|") && cur.endsWith("|") && /^\|[\s:-]+(?:\|[\s:-]+)+\|$/.test(next)) {
        const splitRow = row => row.slice(1, -1).split("|").map(c => c.trim());
        const headers = splitRow(cur);
        const rows = [];
        let j = i + 2;
        while (j < lines.length && lines[j].trim().startsWith("|") && lines[j].trim().endsWith("|")) {
          rows.push(splitRow(lines[j].trim()));
          j++;
        }
        if (headers.length && rows.length) {
          tables.push({ title: `Output Table #${tables.length + 1}`, headers, rows });
        }
        i = j;
        continue;
      }
      i++;
    }
    return tables;
  }

  function extractInlineImages(stdout) {
    const matches = String(stdout || "").match(/data:image\/(?:png|jpeg|svg\+xml);base64,[A-Za-z0-9+/=]+/g);
    return matches ? Array.from(new Set(matches)) : [];
  }

  async function runCode() {
    if (state.isRunning) return;
    const ta = document.getElementById("practiceCodeEditor");
    if (ta) state.codeInput = ta.value;
    const stdinEl = document.getElementById("practiceStdinInput");
    if (stdinEl) state.stdinInput = stdinEl.value;

    const prob = getActiveProblem();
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
    render();

    try {
      const res = await PBrainCompiler.execute(langSpec.id, code, state.stdinInput || "");
      const stdoutTrim = String(res.stdout || "").trim();
      const variants = (prob && prob.expectedVariants) || [];
      const matched = !!(res.success && variants.length && variants.some(v => stdoutTrim === String(v).trim()));

      const msgParts = [PBrainCompiler.formatResult(res)];
      if (prob && prob.sampleOutput) {
        if (matched) {
          msgParts.push(`\n✓ Matches sample expected output (${prob.sampleOutput})`);
        } else if (res.success && !res.isHtmlPreview) {
          msgParts.push(`\nNote: Expected sample output is ${prob.sampleOutput}`);
        }
      }

      state.isRunning = false;
      state.runOutputIsError = !res.success;
      state.runOutputMessage = msgParts.join("\n");
      state.runResultRaw = res;
      state.runExpectedPassed = matched;

      if (res.success && matched && prob) {
        if (typeof PBrainProfile !== "undefined" && PBrainProfile.recordPracticeSolved) {
          PBrainProfile.recordPracticeSolved(`prac_${prob.id}`, prob.title, langSpec.id);
        } else if (typeof recordActivity === "function") {
          recordActivity(`Solved coding problem: ${prob.title}`);
        }
        if (typeof renderHomeStats === "function") renderHomeStats();
        if (typeof PBrainProgress !== "undefined" && PBrainProgress.render) PBrainProgress.render();
      }
    } catch (err) {
      state.isRunning = false;
      state.runOutputIsError = true;
      state.runOutputMessage = `Execution Error: ${(err && err.message) || String(err)}`;
      state.runResultRaw = null;
    }
    render();
  }

  function pickBugOption(challengeId, idx) {
    const list = (state.data && state.data.homePractice && state.data.homePractice.bugChallenges) || [];
    const item = list.find(x => x.id === challengeId);
    if (!item) return;
    state.bugSelections[challengeId] = idx;
    if (idx === item.correctOptionIndex) {
      const solveId = `prac_mcq_bugChallenges_${challengeId}`;
      const alreadySolved = (typeof appState !== "undefined" && appState.telemetry && Array.isArray(appState.telemetry.solvedPracticeIds))
        ? appState.telemetry.solvedPracticeIds.includes(solveId) : false;
      if (!alreadySolved) {
        if (typeof PBrainProfile !== "undefined" && PBrainProfile.recordPracticeSolved) {
          PBrainProfile.recordPracticeSolved(solveId, item.title, item.language || "c");
        } else if (typeof recordActivity === "function") {
          recordActivity(`Fixed bug: ${item.title}`);
        }
        if (typeof renderHomeStats === "function") renderHomeStats();
        if (typeof PBrainProgress !== "undefined" && PBrainProgress.render) PBrainProgress.render();
      }
    }
    render();
  }

  function pickOutputOption(challengeId, idx) {
    const list = (state.data && state.data.homePractice && state.data.homePractice.outputChallenges) || [];
    const item = list.find(x => x.id === challengeId);
    if (!item) return;
    state.outputSelections[challengeId] = idx;
    if (idx === item.correctOptionIndex) {
      const solveId = `prac_mcq_outputChallenges_${challengeId}`;
      const alreadySolved = (typeof appState !== "undefined" && appState.telemetry && Array.isArray(appState.telemetry.solvedPracticeIds))
        ? appState.telemetry.solvedPracticeIds.includes(solveId) : false;
      if (!alreadySolved) {
        if (typeof PBrainProfile !== "undefined" && PBrainProfile.recordPracticeSolved) {
          PBrainProfile.recordPracticeSolved(solveId, item.title, item.language || "python");
        } else if (typeof recordActivity === "function") {
          recordActivity(`Predicted output: ${item.title}`);
        }
        if (typeof renderHomeStats === "function") renderHomeStats();
        if (typeof PBrainProgress !== "undefined" && PBrainProgress.render) PBrainProgress.render();
      }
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
        if (state.runOutputIsError) {
          state.runOutputIsError = false;
        }
        syncLineNumbers();
      });
      ta.addEventListener("keydown", handleEditorKeydown);
      ta.addEventListener("scroll", () => {
        if (gutter) gutter.scrollTop = ta.scrollTop;
      });
    }
    const stdinEl = document.getElementById("practiceStdinInput");
    if (stdinEl) {
      if (stdinEl.value !== state.stdinInput) stdinEl.value = state.stdinInput;
      stdinEl.addEventListener("input", () => { state.stdinInput = stdinEl.value; });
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
    const dsaCount = (typeof cachedDsaPractice !== "undefined" && Array.isArray(cachedDsaPractice) && cachedDsaPractice.length)
      ? cachedDsaPractice.length : 37;
    const langsCount = getOrderedLanguages().length || 13;
    const modes = [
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
      `<button class="chip practice-shortcut-playground" data-testid="practice_open_playground_chip" onclick="PBrainPractice.openPlayground()" type="button">Code Playground (${langsCount} Langs)</button>` +
      `<button class="chip" onclick="navigateTo('java-algorithms')" type="button">Graph Lab (5)</button>` +
      `<button class="chip" onclick="navigateTo('linux-terminal')" type="button">Linux CLI (10)</button>` +
      `<button class="chip" onclick="navigateTo('cyber-security')" type="button">Cyber Drills</button>`;
    }

    const dsaBannerEl = document.getElementById("practiceDsaBanner");
    if (dsaBannerEl) {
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
            <span class="practice-dsa-banner-sub">Solve Arrays, Strings, Trees &amp; Sorting with C, C++, Java &amp; Python tests</span>
          </span>
          <span class="practice-dsa-banner-arrow" aria-hidden="true">→</span>
        </button>
      `;
    }
  }

  function renderCodingProblemsMode() {
    const problems = getProblemsList();
    const prob = getActiveProblem();
    if (!prob) {
      return `<div class="card">No practice problems found.</div>`;
    }

    const activeLangSpec = getLangSpec(state.activeLang);
    const solved = isProblemSolved(prob.id);
    const lineCount = (String(state.codeInput || "").match(/\n/g) || []).length + 1;
    const lineNums = Array.from({ length: lineCount }, (_, i) => i + 1).join("\n");

    const problemSelectorHtml = `
      <div class="h-scroll-chips" data-testid="problems_chip_row">
        ${problems.map(p => {
          const isSel = p.id === prob.id;
          const pSolved = isProblemSolved(p.id);
          return `<button class="chip ${isSel ? "active" : ""}" data-testid="chip_${escapeHtml(p.id)}" onclick="PBrainPractice.selectProblem('${escapeHtml(p.id)}')" type="button">${pSolved ? "✓ " : ""}${escapeHtml(p.title)} (${escapeHtml(p.difficulty)})</button>`;
        }).join("")}
      </div>
    `;

    const problemHeaderHtml = `
      <article class="card practice-problem-header" data-testid="problem_header_card">
        <div class="practice-problem-top">
          <h2 class="practice-problem-title">${escapeHtml(prob.title)}</h2>
          <div style="display:flex;align-items:center;gap:6px;flex-wrap:wrap;">
            ${solved ? `<span class="diff-badge done">✓ Solved</span>` : ""}
            <span class="practice-diff-pill">${escapeHtml(prob.difficulty)}</span>
          </div>
        </div>
        <div class="practice-problem-topic">Topic: ${escapeHtml(prob.topic)}</div>
        <p class="practice-problem-desc">${escapeHtml(prob.description)}</p>
        <div class="practice-sample-card">
          <div>Sample Input: ${escapeHtml(prob.sampleInput)}</div>
          <div style="font-weight:700;margin-top:4px;">Sample Output: ${escapeHtml(prob.sampleOutput)}</div>
        </div>
      </article>
    `;

    const tabsHtml = `
      <div class="practice-tab-bar" role="tablist" aria-label="Problem Workspace Tabs">
        <button class="practice-tab-btn ${state.activeCodeTab === 0 ? "active" : ""}" role="tab" aria-selected="${state.activeCodeTab === 0}" data-testid="tab_editor" onclick="PBrainPractice.setCodeTab(0)" type="button">Code Editor</button>
        <button class="practice-tab-btn ${state.activeCodeTab === 1 ? "active" : ""}" role="tab" aria-selected="${state.activeCodeTab === 1}" data-testid="tab_solution" onclick="PBrainPractice.setCodeTab(1)" type="button">Optimal Solution &amp; Notes</button>
      </div>
    `;

    if (state.activeCodeTab === 0) {
      const langsHtml = `
        <div class="h-scroll-chips" data-testid="practice_languages_row">
          ${getOrderedLanguages().map(l => {
            const isSel = l.id === state.activeLang;
            return `<button class="chip ${isSel ? "active" : ""}" data-testid="practice_lang_${escapeHtml(l.id)}" onclick="PBrainPractice.selectLanguage('${escapeHtml(l.id)}')" type="button">${escapeHtml(l.name)}</button>`;
          }).join("")}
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
        <textarea class="practice-stdin-input" id="practiceStdinInput" data-testid="practice_stdin_input" rows="1" placeholder="Optional stdin input..." spellcheck="false">${escapeHtml(state.stdinInput)}</textarea>
      `;

      const actionsHtml = `
        <div class="practice-action-row">
          <button class="btn btn-primary practice-run-btn" id="practiceRunBtn" data-testid="run_code_button" onclick="PBrainPractice.runCode()" ${state.isRunning ? "disabled" : ""} type="button">
            ${state.isRunning ? "⏳ Running..." : "▶ Run Code &amp; Test Cases"}
          </button>
          <button class="btn btn-outline practice-reset-btn" id="practiceResetBtn" data-testid="reset_code_button" onclick="PBrainPractice.resetCode()" ${state.isRunning ? "disabled" : ""} type="button">
            ↺ Reset
          </button>
        </div>
      `;

      let consoleCardHtml = "";
      if (state.runOutputMessage !== null) {
        const isErr = state.runOutputIsError;
        const raw = state.runResultRaw;
        const htmlPreviewBlock = raw && raw.isHtmlPreview
          ? `<div class="practice-html-preview-wrap"><iframe class="html-preview-frame" sandbox="allow-scripts" srcdoc="${escapeHtml(raw.htmlContent || "")}"></iframe></div>`
          : "";
        let fallbackVisualHtml = "";
        if (typeof PBrainVisuals === "undefined" && raw && !raw.isHtmlPreview) {
          const tables = raw.stdout ? parseMarkdownTables(raw.stdout) : [];
          const tablesHtml = tables.map(tbl => `
            <div class="practice-data-table-card" data-testid="generated_data_tables_card">
              <div class="practice-data-table-head">
                <strong>📊 ${escapeHtml(tbl.title)}</strong>
                <span class="diff-badge">${tbl.rows.length} rows × ${tbl.headers.length} cols</span>
              </div>
              <div class="practice-table-scroll">
                <table class="practice-data-table">
                  <thead><tr>${tbl.headers.map(h => `<th>${escapeHtml(h)}</th>`).join("")}</tr></thead>
                  <tbody>${tbl.rows.map(r => `<tr>${r.map(c => `<td>${escapeHtml(c)}</td>`).join("")}</tr>`).join("")}</tbody>
                </table>
              </div>
            </div>
          `).join("");
          const images = raw.stdout ? extractInlineImages(raw.stdout) : [];
          const imagesHtml = images.length
            ? `<div class="practice-plots-card" data-testid="generated_plots_preview_card">${images.map((src, i) => `<img src="${src}" alt="Generated Plot #${i + 1}" class="practice-plot-img" />`).join("")}</div>`
            : "";
          fallbackVisualHtml = imagesHtml + tablesHtml;
        }

        consoleCardHtml = `
          <div class="practice-console-card ${isErr ? "is-error" : "is-success"}" data-testid="console_output_card">
            <div class="practice-console-head">
              <span class="practice-status-pill ${isErr ? "is-error" : "is-success"}">
                ${isErr ? "⚠ Execution Error" : "✓ Execution Output"}
              </span>
              <span class="practice-console-lang">${escapeHtml(activeLangSpec.name)}</span>
              <button class="practice-console-action" data-testid="practice_copy_output_button" onclick="PBrainPractice.copyText(PBrainPractice.getRunOutputMessage(), 'output')" type="button">
                ${state.copyOutFlash ? "Copied" : "📋 Copy"}
              </button>
              <button class="practice-console-action" data-testid="practice_clear_output_button" onclick="PBrainPractice.clearOutput()" type="button">
                Clear
              </button>
            </div>
            <pre class="practice-console-text ${isErr ? "is-error" : ""}">${escapeHtml(state.runOutputMessage)}</pre>
            ${htmlPreviewBlock}
            <div id="practiceVisualHost" class="visual-host" data-testid="practice_visual_host"></div>
            ${fallbackVisualHtml}
          </div>
        `;
      }

      return problemSelectorHtml + problemHeaderHtml + tabsHtml + langsHtml + editorCardHtml + stdinHtml + actionsHtml + consoleCardHtml;
    }

    // Tab 1: Optimal Solution & Notes
    const solTabs = [
      { id: "summary", label: "Complexity & Notes" }
    ];
    if (prob.starterByLang && prob.starterByLang.kotlin) solTabs.push({ id: "kotlin", label: "Kotlin" });
    if (prob.referenceByLang) {
      Object.keys(prob.referenceByLang).forEach(k => {
        const spec = getLangSpec(k);
        solTabs.push({ id: k, label: spec ? spec.name : k.toUpperCase() });
      });
    }
    const activeSolKey = solTabs.some(t => t.id === state.activeSolutionLang) ? state.activeSolutionLang : "summary";
    const snippetCode = activeSolKey === "summary"
      ? (prob.solutionCode || "")
      : activeSolKey === "kotlin"
        ? prob.starterByLang.kotlin
        : (prob.referenceByLang[activeSolKey] || prob.solutionCode || "");
    const snippetLabel = activeSolKey === "summary" ? "Complexity Notes" : `${activeSolKey.toUpperCase()} Reference Solution`;

    return problemSelectorHtml + problemHeaderHtml + tabsHtml + `
      <article class="card practice-solution-card">
        <div class="practice-solution-title">Optimal Approach &amp; Complexity Analysis</div>
        <p class="practice-solution-desc">${escapeHtml(prob.explanation || "")}</p>
        ${prob.complexityAnalysis ? `<div class="sample-box" style="font-size:0.78rem;"><strong>Complexity:</strong> ${escapeHtml(prob.complexityAnalysis)}</div>` : ""}
        ${prob.hint ? `<div class="explain-box"><span aria-hidden="true">💡</span><span><strong>Hint:</strong> ${escapeHtml(prob.hint)}</span></div>` : ""}
        ${solTabs.length > 1 ? `<div class="chip-row">${solTabs.map(t => `<button class="chip ${activeSolKey === t.id ? "active" : ""}" onclick="PBrainPractice.setSolutionLang('${escapeHtml(t.id)}')" type="button">${escapeHtml(t.label)}</button>`).join("")}</div>` : ""}
        ${renderCodeSnippetView(snippetCode, snippetLabel)}
      </article>
    `;
  }

  function renderBugChallengesMode() {
    const list = (state.data && state.data.homePractice && state.data.homePractice.bugChallenges) || [];
    if (!list.length) return `<div class="card">No bug challenges available.</div>`;

    return list.map(ch => {
      const picked = state.bugSelections[ch.id];
      const hasPicked = picked !== undefined && picked !== null;
      return `
        <article class="card practice-challenge-card" data-testid="bug_card_${escapeHtml(ch.id)}">
          <div class="practice-challenge-head">
            <h3 class="practice-challenge-title">${escapeHtml(ch.title)}</h3>
            <span class="practice-lang-badge bug">${escapeHtml(ch.language || "")}</span>
          </div>
          ${renderCodeSnippetView(ch.buggyCode || "", `${ch.language || "Code"} Preview`)}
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
    const list = (state.data && state.data.homePractice && state.data.homePractice.outputChallenges) || [];
    if (!list.length) return `<div class="card">No output challenges available.</div>`;

    return list.map(ch => {
      const picked = state.outputSelections[ch.id];
      const hasPicked = picked !== undefined && picked !== null;
      return `
        <article class="card practice-challenge-card" data-testid="output_card_${escapeHtml(ch.id)}">
          <div class="practice-challenge-head">
            <h3 class="practice-challenge-title">${escapeHtml(ch.title)}</h3>
            <span class="practice-lang-badge output">${escapeHtml(ch.language || "")}</span>
          </div>
          ${renderCodeSnippetView(ch.code || "", `${ch.language || "Code"} Preview`)}
          <div class="practice-prompt-label">What will be printed?</div>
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

    if (!state.data) {
      if (state.loadError) {
        container.innerHTML = `<div class="card">Error loading Practice Zone data: ${escapeHtml(state.loadError)}</div>`;
      } else {
        container.innerHTML = `<div class="card">Loading Practice Zone problems, bug hunts &amp; output challenges...</div>`;
        loadData().then(() => render()).catch(err => {
          state.loadError = (err && err.message) || String(err);
          render();
        });
      }
      return;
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
    setMode,
    selectProblem,
    selectLanguage,
    setCodeTab,
    setSolutionLang,
    runCode,
    resetCode,
    clearOutput,
    openPlayground,
    openDsaPractice,
    pickBugOption,
    pickOutputOption,
    copyText,
    insertTabIntoEditor,
    getMode: () => state.mode,
    getCodeInput: () => state.codeInput,
    getRunOutputMessage: () => state.runOutputMessage || "",
    getState: () => ({ ...state })
  };
})();
