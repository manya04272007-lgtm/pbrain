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

  function normalizeLevel(raw) {
    const u = String(raw || "").toUpperCase();
    if (u.includes("BEGINNER") || u.includes("BASIC")) return "BEGINNER";
    if (u.includes("INTERMEDIATE")) return "INTERMEDIATE";
    if (u.includes("ADVANCED")) return "ADVANCED";
    return u || "CORE";
  }

  function normalizeQuizzes(rawList) {
    const out = [];
    (rawList || []).forEach((q, idx) => {
      if (!q) return;
      if (Array.isArray(q._pos)) {
        const p = q._pos;
        if (Array.isArray(q.options) && q.options.length > 0 && p.length >= 4) {
          // ml.json format: options/correctIndex/explanation on obj, [id, level, topicTag, question] in _pos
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
          // linux.json format: [id, number, level, topicTag, question, codeSnippet, options, correctIndex, explanation]
          if (Array.isArray(p[6]) && p[6].length) {
            out.push({
              id: p[0], level: normalizeLevel(p[2]), topicTag: p[3] || "",
              question: p[4] || "", codeSnippet: p[5] || null,
              options: p[6], correctIndex: Number(p[7]) || 0, explanation: p[8] || ""
            });
          }
        } else if (p.length >= 8 && Array.isArray(p[5])) {
          // c.json, r.json, ai.json format: [id, level, topicTag, question, codeSnippet, options, correctIndex, explanation]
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
          // linux.json: [id, number, category, level, question, answer, commandExample, takeaway]
          out.push({
            id: p[0], number: p[1], category: p[2], level: p[3],
            question: p[4], answer: p[5], code: p[6], takeaway: p[7]
          });
        } else if (p.length >= 5) {
          // c.json: [id, number, category, question, answer, codeSnippet?]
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
        question: item.question,
        answer: item.answer,
        code: item.codeSnippet || item.commandExample || item.htmlSnippet || null,
        cssSnippet: item.cssSnippet || null
      });
    });
    return out;
  }

  function renderBullets(title, items) {
    if (!items || !items.length) return "";
    return `<div class="sample-box"><div style="font-weight:800;font-size:0.8rem;margin-bottom:4px;">${escapeHtml(title)}</div>
      <ul style="padding-left:18px;font-size:0.78rem;color:var(--text-secondary);line-height:1.5;">
        ${items.map(x => `<li>${escapeHtml(typeof x === "string" ? x : (x.title || x.name || JSON.stringify(x)))}</li>`).join("")}
      </ul></div>`;
  }

  function mapDsLang(raw) {
    const s = String(raw || "").toLowerCase();
    if (s.includes("r")) return "r";
    if (s.includes("sql")) return "python";
    return "python";
  }

  function renderLessonDetail(l, filteredLen, trackLangKey) {
    if (!l) return `<div class="card">No matching lessons. Clear filters to view all topics.</div>`;
    const title = l.topicName || l.title || `Lesson ${l.number || ""}`;
    const level = normalizeLevel(l.level);
    const sec = l.sectionTag || l.module || "";
    const detailText = l.detailedExplanation || l.completeConceptInfo || l.summary || "";
    const steps = l.lineByLineExplanation || l.stepByStepExplanation || [];
    const pts = l.importantPoints || l.importantConcepts || [];
    const stdin = l.sampleStdin || l.expectedInput || l.sampleInput || "";
    const expOut = l.expectedOutput || l.expectedBrowserPreview || "";

    // Determine code snippet / HTML live preview / DS dual code
    let codeBlockHtml = "";
    let runLang = trackLangKey || "java";
    let runCode = "";
    if (l.htmlCode || l.cssCode) {
      const fullHtml = l.cssCode ? `<style>${l.cssCode}</style>\n${l.htmlCode || ""}` : (l.htmlCode || "");
      runLang = "html";
      runCode = fullHtml;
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
      runLang = mapDsLang(langLbl);
      runCode = code;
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
      runCode = l.workingProgram;
      codeBlockHtml = `
        <div class="sample-box">
          <div class="section-head">
            <span style="font-weight:800;font-size:0.8rem;">Working Program${l.exampleSummary ? " — " + escapeHtml(l.exampleSummary) : ""}</span>
            <button class="btn btn-primary" style="min-height:34px;" onclick="PBrainCourseHub.runCurrentLessonCode('${runLang}')" type="button">▶ Run in Compiler</button>
          </div>
          <pre class="code-pre" style="margin-top:6px;">${escapeHtml(l.workingProgram)}</pre>
          ${stdin ? `<div class="section-sub" style="margin-top:4px;"><strong>Sample Stdin:</strong> <code>${escapeHtml(stdin)}</code></div>` : ""}
        </div>`;
    }

    const mcq = l.mcq;
    const mcqFeedback = mcq ? lessonMcqFeedback[l.id] : null;
    const mcqHtml = (mcq && Array.isArray(mcq.options)) ? `
      <div class="sample-box" style="border-left:4px solid var(--indigo);">
        <div style="font-weight:800;font-size:0.82rem;margin-bottom:6px;">Quick Lesson Check: ${escapeHtml(mcq.question || mcq.prompt || "")}</div>
        <div class="chip-row">${mcq.options.map((o, oi) =>
          `<button class="btn ${mcqFeedback === oi ? (oi === (mcq.correctIndex ?? 0) ? "btn-emerald" : "btn-outline") : "btn-outline"}" style="justify-content:flex-start;text-align:left;" onclick="PBrainCourseHub.checkLessonMcq('${escapeHtml(l.id)}',${oi})" type="button">${String.fromCharCode(65 + oi)}. ${escapeHtml(o)}</button>`
        ).join("")}</div>
        ${mcqFeedback !== undefined && mcqFeedback !== null ? `<div class="section-sub" style="margin-top:6px;font-weight:700;color:${mcqFeedback === (mcq.correctIndex ?? 0) ? "#059669" : "#d97706"};">${mcqFeedback === (mcq.correctIndex ?? 0) ? "✓ Correct! " : "Try again — "}${escapeHtml(mcq.explanation || "")}</div>` : ""}
      </div>` : "";

    return `
      <div class="card">
        <div class="section-head">
          <div>
            <div class="section-title">#${l.number || selectedLessonIdx + 1} ${escapeHtml(title)}</div>
            <div class="section-sub">${escapeHtml(level)}${sec ? " • " + escapeHtml(sec) : ""}</div>
          </div>
          <div style="display:flex;gap:6px;">
            <button class="btn btn-outline" style="min-height:36px;" ${selectedLessonIdx <= 0 ? "disabled" : ""} onclick="PBrainCourseHub.stepLesson(-1)" type="button">← Prev</button>
            <button class="btn btn-outline" style="min-height:36px;" ${selectedLessonIdx >= filteredLen - 1 ? "disabled" : ""} onclick="PBrainCourseHub.stepLesson(1)" type="button">Next →</button>
          </div>
        </div>
        ${l.introduction ? `<p style="font-size:0.84rem;color:var(--text-primary);line-height:1.5;">${escapeHtml(l.introduction)}</p>` : ""}
        ${l.definition ? `<div class="explain-box"><span>📘</span><div><strong>Definition:</strong> ${escapeHtml(l.definition)}</div></div>` : ""}
        ${detailText ? `<p style="font-size:0.81rem;color:var(--text-secondary);line-height:1.55;white-space:pre-wrap;">${escapeHtml(detailText)}</p>` : ""}
        ${l.syntax ? `<div class="sample-box"><div style="font-weight:800;font-size:0.78rem;margin-bottom:4px;">Syntax</div><pre>${escapeHtml(l.syntax)}</pre></div>` : ""}
        ${codeBlockHtml}
        ${expOut ? `<div class="result-box"><div style="font-weight:800;margin-bottom:2px;">Expected Output</div><pre style="white-space:pre-wrap;font-family:ui-monospace,monospace;font-size:0.75rem;">${escapeHtml(expOut)}</pre></div>` : ""}
        ${renderBullets("Line-by-Line Walkthrough", steps)}
        ${renderBullets("Important Points", pts)}
        ${renderBullets("Advantages", l.advantages)}
        ${renderBullets("Disadvantages", l.disadvantages)}
        ${renderBullets("Real-World Applications", l.realWorldApplications)}
        ${renderBullets("Common Errors & Troubleshooting", l.commonErrors || l.troubleshooting)}
        ${renderBullets("Practice Questions", l.practiceQuestions)}
        ${mcqHtml}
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
    const frameworks = courseData.frameworks || [];
    const tests = courseData.tests || [];
    const commands = courseData.commands || [];
    const quizzes = normalizeQuizzes(courseData.quizzes);
    const interviews = normalizeInterviews(courseData.interviews);
    const hasOverview = !!(courseData.overview || (courseData.history && courseData.history.length) || (courseData.modules && courseData.modules.length));

    const tabs = [];
    if (hasOverview) tabs.push({ id: "overview", label: "Overview & Modules" });
    if (lessons.length) tabs.push({ id: "lessons", label: `Lessons (${lessons.length})` });
    if (programs.length) tabs.push({ id: "programs", label: `Programs (${programs.length})` });
    if (projects.length || frameworks.length || tests.length || commands.length) {
      const cnt = projects.length + frameworks.length + tests.length + commands.length;
      tabs.push({ id: "projects", label: `Projects & Extras (${cnt})` });
    }
    if (quizzes.length) tabs.push({ id: "quizzes", label: `Quizzes (${quizzes.length})` });
    if (interviews.length) tabs.push({ id: "interviews", label: `Interviews (${interviews.length})` });

    if (!tabs.some(t => t.id === activeSubTab) && tabs.length) activeSubTab = tabs[0].id;

    let bodyHtml = `<div class="chip-row" style="margin-bottom:8px;">${tabs.map(t =>
      `<button class="chip ${activeSubTab === t.id ? "active" : ""}" onclick="PBrainCourseHub.setTab('${t.id}')" type="button">${escapeHtml(t.label)}</button>`
    ).join("")}</div>`;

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
    } else if (activeSubTab === "lessons") {
      const q = lessonSearch.trim().toLowerCase();
      const filtered = lessons.filter(l => {
        const lvlOk = lessonLevelFilter === "ALL" || normalizeLevel(l.level) === lessonLevelFilter;
        const txt = `${l.topicName || l.title || ""} ${l.sectionTag || l.module || ""}`.toLowerCase();
        return lvlOk && (!q || txt.includes(q));
      });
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
            ${filtered.map((l, idx) => `<div class="dsa-list-item ${idx === selectedLessonIdx ? "selected" : ""}" onclick="PBrainCourseHub.selectLesson(${idx})">
              <div><div style="font-weight:700;font-size:0.8rem;">#${l.number || idx + 1} ${escapeHtml(l.topicName || l.title || "Topic")}</div>
              <div class="section-sub">${escapeHtml(normalizeLevel(l.level))}${l.sectionTag || l.module ? " • " + escapeHtml(l.sectionTag || l.module) : ""}</div></div>
              <span class="diff-badge">Read</span>
            </div>`).join("")}
          </div>
          <div>${renderLessonDetail(cur, filtered.length, trackMeta.langKey)}</div>
        </div>`;
    } else if (activeSubTab === "programs") {
      const q = programSearch.trim().toLowerCase();
      const filtered = programs.filter(p => !q || JSON.stringify(p).toLowerCase().includes(q)).slice(0, 60);
      bodyHtml += `
        <input class="search-input" style="margin-bottom:8px;" value="${escapeHtml(programSearch)}" placeholder="Search programs (showing up to 60 of ${programs.length})..." oninput="PBrainCourseHub.setProgramSearch(this.value)" />
        <div class="grid-2">${filtered.map((p, i) => {
          const code = p.code || p.sourceCode || p.workingProgram || p.htmlCode || "";
          const lang = trackMeta.langKey || "java";
          return `<div class="card">
            <div class="section-head"><div style="font-weight:800;font-size:0.86rem;">#${p.number || i + 1} ${escapeHtml(p.title || p.name || "Program")}</div><span class="diff-badge">${escapeHtml(normalizeLevel(p.level))}</span></div>
            <p style="font-size:0.78rem;color:var(--text-secondary);">${escapeHtml(p.description || p.aim || p.summary || "")}</p>
            ${code ? `<pre class="code-pre">${escapeHtml(code)}</pre>
            <button class="btn btn-primary" onclick="PBrainCourseHub.runCodeDirect('${lang}', ${JSON.stringify(code)}, ${JSON.stringify(p.sampleInput || p.sampleStdin || "")})" type="button">▶ Run in Compiler</button>` : ""}
            ${p.expectedOutput ? `<div class="sample-box"><pre>${escapeHtml(p.expectedOutput)}</pre></div>` : ""}
          </div>`;
        }).join("")}</div>`;
    } else if (activeSubTab === "projects") {
      bodyHtml += `<div style="display:flex;flex-direction:column;gap:12px;">`;
      if (projects.length) {
        bodyHtml += `<div class="section-title">Mini-Projects (${projects.length})</div><div class="grid-2">${projects.map((pr, i) => {
          const code = pr.code || pr.sourceCode || pr.starterCode || "";
          return `<div class="card"><div style="font-weight:800;">#${pr.number || i + 1} ${escapeHtml(pr.title || pr.name)}</div>
            <p style="font-size:0.78rem;color:var(--text-secondary);">${escapeHtml(pr.description || pr.summary || pr.goal || "")}</p>
            ${code ? `<pre class="code-pre">${escapeHtml(code)}</pre>` : ""}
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
        bodyHtml += `<div class="section-title">Module Practice Tests (${tests.length})</div><div class="grid-2">${tests.map((t, i) => `
          <div class="sample-box"><div style="font-weight:700;font-size:0.82rem;">${i + 1}. ${escapeHtml(t.prompt)}</div>
          ${t.kannadaHint ? `<div class="section-sub" style="margin:3px 0;color:var(--indigo);">${escapeHtml(t.kannadaHint)}</div>` : ""}
          <div class="chip-row" style="margin-top:6px;">${(t.options || []).map((o, oi) => `<button class="btn btn-outline" onclick="PBrainCourseHub.checkTest(${i},${oi},${t.correctOptionIndex})" type="button">${escapeHtml(o)}</button>`).join("")}</div>
          <div id="ct-msg-${i}" class="section-sub" style="margin-top:4px;font-weight:700;"></div></div>`).join("")}</div>`;
      }
      if (commands.length) {
        bodyHtml += `<div class="section-title">Linux Command Reference (${commands.length})</div><div class="grid-3">${commands.map(c => `
          <div class="sample-box"><div style="font-weight:800;color:var(--blue);">${escapeHtml(c.command || c.name || c.title)}</div>
          <div style="font-size:0.76rem;color:var(--text-secondary);">${escapeHtml(c.description || c.purpose || c.summary || "")}</div>
          ${c.syntax || c.example ? `<pre style="margin-top:4px;">${escapeHtml(c.syntax || c.example)}</pre>` : ""}</div>`).join("")}</div>`;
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
        ${iv.takeaway ? `<div class="section-sub" style="margin-top:4px;"><strong>Takeaway:</strong> ${escapeHtml(iv.takeaway)}</div>` : ""}</div>`).join("")}</div>`;
    }

    modHost.innerHTML = bodyHtml;
  }

  return {
    async open(trackId, targetLessonId) {
      const t = TRACKS.find(x => x.id === trackId || x.dataFile === trackId);
      if (!t) return;
      if (t.routeOverride) { navigateTo(t.routeOverride); return; }
      trackMeta = t;
      courseData = null;
      activeSubTab = "lessons";
      selectedLessonIdx = 0;
      lessonSearch = "";
      lessonLevelFilter = "ALL";
      programSearch = "";
      quizFeedback = {};
      lessonMcqFeedback = {};
      render();
      document.getElementById("mainViewport").scrollTop = 0;

      if (t.dataFile) {
        try {
          courseData = await PBrainDataLoader.loadCourse(t.dataFile);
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
    setLessonSearch(v) { lessonSearch = v; selectedLessonIdx = 0; render(); },
    setLessonLevel(lv) { lessonLevelFilter = lv; selectedLessonIdx = 0; render(); },
    setProgramSearch(v) { programSearch = v; render(); },
    selectLesson(idx) { selectedLessonIdx = idx; selectedDsLang = "primary"; render(); },
    stepLesson(delta) { selectedLessonIdx = Math.max(0, selectedLessonIdx + delta); selectedDsLang = "primary"; render(); },
    setDsLang(which) { selectedDsLang = which; render(); },
    runCurrentLessonCode(lang) {
      const q = lessonSearch.trim().toLowerCase();
      const filtered = (courseData?.lessons || []).filter(l => {
        const lvlOk = lessonLevelFilter === "ALL" || normalizeLevel(l.level) === lessonLevelFilter;
        const txt = `${l.topicName || l.title || ""} ${l.sectionTag || l.module || ""}`.toLowerCase();
        return lvlOk && (!q || txt.includes(q));
      });
      const l = filtered[selectedLessonIdx];
      if (!l) return;
      let code = l.workingProgram || "";
      if (l.htmlCode || l.cssCode) code = l.cssCode ? `<style>${l.cssCode}</style>\n${l.htmlCode || ""}` : l.htmlCode;
      else if (l.primaryCode || l.secondaryCode) code = (selectedDsLang === "secondary" && l.secondaryCode) ? l.secondaryCode : l.primaryCode;
      const stdin = l.sampleStdin || l.expectedInput || l.sampleInput || "";
      openCompilerWithCode(lang || trackMeta?.langKey || "java", code, stdin);
    },
    runCodeDirect(lang, code, stdin) { openCompilerWithCode(lang, code, stdin); },
    checkLessonMcq(lessonId, oi) {
      lessonMcqFeedback[lessonId] = oi;
      recordActivity("Checked course lesson MCQ");
      render();
    },
    checkTest(idx, picked, correctIdx) {
      const msg = document.getElementById(`ct-msg-${idx}`);
      if (!msg) return;
      if (picked === correctIdx) { msg.style.color = "#059669"; msg.textContent = "✓ Correct!"; recordActivity("Passed C module test question"); }
      else { msg.style.color = "#e11d48"; msg.textContent = "Incorrect — try another option."; }
    },
    answerQuiz(qid, oi, correctIdx) {
      quizFeedback[qid] = oi;
      if (oi === correctIdx) { appState.quizScore += 5; recordActivity("Answered course quiz correctly"); }
      render();
    },
    refresh() { render(); }
  };
})();
