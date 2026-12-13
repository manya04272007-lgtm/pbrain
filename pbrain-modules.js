// PBrain Specialized Feature Modules:
// 1. Real Gemini AI Studio (REST API + User API Key + Google Search Grounding)
// 2. 16-Subject Quiz Zone (480 Qs) + 10-Subject Tech MCQs (53 Qs)
// 3. Complete Cyber Security Lab (data/cyber.json + SHA-256 + Entropy Analyzer)
// 4. Campus Interview Prep & Coding Challenges (data/career_interview.json)
// 5. Career Learning Roadmaps (data/career_interview.json + fallback)
// Note: 3D Lab is in pbrain-3d.js, Mind Fresh in pbrain-mindfresh.js, Linux in pbrain-linux.js

// Helper to normalize Kotlin/Node exported objects & _pos tuples safely
function normCleanText(v) {
  return v == null ? "" : String(v);
}

// ============================================================================
// 1. REAL GEMINI AI STUDIO (ZERO FAKE REPLIES)
// ============================================================================
const AiStudioModule = (() => {
  const KEY_STORAGE = "pbrain_gemini_api_key";
  const MODELS = [
    { id: "gemini-2.5-flash", label: "Gemini 2.5 Flash" },
    { id: "gemini-2.5-pro", label: "Gemini 2.5 Pro" },
    { id: "gemini-2.0-flash", label: "Gemini 2.0 Flash" }
  ];
  const ROLES = [
    { id: "DSA Mentor", prompt: "You are PBrain's DSA Mentor. Explain algorithms clearly with time/space complexity, step-by-step trace, and clean Java/Python/C++ examples." },
    { id: "Code Reviewer", prompt: "You are PBrain's Code Reviewer. Diagnose bugs, edge cases, off-by-one errors, security flaws, and propose clean refactored code." },
    { id: "Interview Coach", prompt: "You are PBrain's Campus Interview Coach. Structure answers concisely for technical interviews, trade-offs, and follow-up questions." },
    { id: "CS Tutor", prompt: "You are PBrain's Computer Science Tutor covering C, C++, Java, Python, Web, R, Data Science, ML, AI, Cyber Security, and Linux." }
  ];

  let model = "gemini-2.5-flash";
  let role = "DSA Mentor";
  let grounding = false;
  let sending = false;
  let statusNotice = "";

  function getApiKey() {
    try { return (localStorage.getItem(KEY_STORAGE) || "").trim(); } catch (_) { return ""; }
  }

  function saveApiKey() {
    const inp = document.getElementById("aiApiKeyInput");
    if (!inp) return;
    const val = inp.value.trim();
    try {
      if (val) localStorage.setItem(KEY_STORAGE, val);
      else localStorage.removeItem(KEY_STORAGE);
    } catch (_) {}
    inp.value = "";
    statusNotice = val ? "Gemini API key saved in browser localStorage." : "Gemini API key cleared.";
    render();
  }

  function clearApiKey() {
    try { localStorage.removeItem(KEY_STORAGE); } catch (_) {}
    statusNotice = "Gemini API key removed from browser localStorage.";
    render();
  }

  async function callGemini(promptText) {
    const apiKey = getApiKey();
    if (!apiKey) {
      throw new Error("Gemini API key required. Enter your Gemini API key above to send real prompts to Google's Gemini API.");
    }

    const roleObj = ROLES.find(r => r.id === role) || ROLES[0];
    const recent = (appState.aiChats || []).slice(-10).filter(m => m.who === "user" || (m.who === "bot" && !m.isError));
    const contents = recent.map(m => ({
      role: m.who === "user" ? "user" : "model",
      parts: [{ text: m.text }]
    }));
    // Append current prompt if not already last
    if (!contents.length || contents[contents.length - 1].role !== "user" || contents[contents.length - 1].parts[0].text !== promptText) {
      contents.push({ role: "user", parts: [{ text: promptText }] });
    }

    const body = {
      system_instruction: { parts: [{ text: roleObj.prompt }] },
      contents,
      generationConfig: { temperature: 0.4, maxOutputTokens: 2048 }
    };
    if (grounding) {
      body.tools = [{ google_search: {} }];
    }

    const endpoint = `https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(model)}:generateContent?key=${encodeURIComponent(apiKey)}`;
    const res = await fetch(endpoint, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(body)
    });

    const data = await res.json().catch(() => ({}));
    if (!res.ok) {
      const msg = (data && data.error && data.error.message) || `HTTP ${res.status}`;
      throw new Error(`Gemini API Error (${res.status}): ${msg}`);
    }

    const cand = data && data.candidates && data.candidates[0];
    const text = cand && cand.content && Array.isArray(cand.content.parts)
      ? cand.content.parts.map(p => p.text || "").join("")
      : "";
    if (!text.trim()) {
      throw new Error("Gemini API returned an empty candidate response.");
    }

    const citations = [];
    const chunks = cand && cand.groundingMetadata && cand.groundingMetadata.groundingChunks;
    if (Array.isArray(chunks)) {
      chunks.forEach(ch => {
        if (ch && ch.web && ch.web.uri) {
          citations.push({ title: ch.web.title || ch.web.uri, uri: ch.web.uri });
        }
      });
    }
    return { text: text.trim(), citations };
  }

  function renderKeyBox() {
    const box = document.getElementById("aiKeyStatusCard");
    if (!box) return;
    const key = getApiKey();
    const masked = key ? `${key.slice(0, 6)}••••••${key.slice(-4)}` : "";
    box.innerHTML = `
      <div class="section-head">
        <div>
          <div style="font-weight:800;font-size:0.84rem;">${key ? "✓ Gemini API Connected" : "Connect Your Gemini API Key"}</div>
          <div class="section-sub">${key
            ? `Stored locally in this browser (${escapeHtml(masked)}) — calls sent directly to Google Gemini API.`
            : "No simulated/fake AI replies: configure a Gemini API key from Google AI Studio to chat with live Gemini models."}</div>
        </div>
        ${key ? `<button class="btn btn-outline" onclick="AiStudioModule.clearApiKey()" type="button">Disconnect</button>` : ""}
      </div>
      <div style="display:flex;gap:8px;flex-wrap:wrap;margin-top:6px;">
        <input class="search-input" id="aiApiKeyInput" type="password" style="flex:1;min-width:200px;" placeholder="${key ? "Paste new key to replace..." : "Paste AIza... Gemini API Key"}" />
        <button class="btn btn-primary" onclick="AiStudioModule.saveApiKey()" type="button">${key ? "Update Key" : "Save Key"}</button>
      </div>
      ${statusNotice ? `<div class="section-sub" style="margin-top:4px;color:var(--blue);font-weight:700;">${escapeHtml(statusNotice)}</div>` : ""}
    `;
  }

  function render() {
    renderKeyBox();
    const modelChips = document.getElementById("aiModelChips");
    if (modelChips) {
      modelChips.innerHTML = MODELS.map(m =>
        `<button class="chip ${model === m.id ? "active" : ""}" onclick="AiStudioModule.setModel('${m.id}')" type="button">${escapeHtml(m.label)}</button>`
      ).join("");
    }
    const roleChips = document.getElementById("aiRoleChips");
    if (roleChips) {
      roleChips.innerHTML = ROLES.map(r =>
        `<button class="chip ${role === r.id ? "active" : ""}" onclick="AiStudioModule.setRole('${r.id}')" type="button">${escapeHtml(r.id)}</button>`
      ).join("");
    }
    const gBtn = document.getElementById("aiGroundBtn");
    if (gBtn) {
      gBtn.className = grounding ? "chip active" : "chip";
      gBtn.textContent = grounding ? "Google Search Grounding: ON" : "Google Search Grounding: OFF";
    }

    const sendBtn = document.getElementById("aiSendBtn");
    if (sendBtn) {
      sendBtn.disabled = sending;
      sendBtn.textContent = sending ? "Thinking..." : "Send Prompt";
    }

    const msgs = appState.aiChats && appState.aiChats.length ? appState.aiChats : [
      { who: "bot", text: getApiKey()
        ? "PBrain AI Studio is ready with live Google Gemini! Ask any CS, DSA, Debugging, or System Design question below."
        : "Enter your Google Gemini API key above to activate real AI chat, code debugging, and Search-grounded answers." }
    ];
    const stream = document.getElementById("aiChatStream");
    if (stream) {
      stream.innerHTML = msgs.map(m => {
        const cites = Array.isArray(m.citations) && m.citations.length
          ? `<div class="ai-citations">${m.citations.slice(0, 6).map(c =>
              `<a class="ai-cite-pill" href="${escapeHtml(c.uri)}" target="_blank" rel="noopener noreferrer">${escapeHtml(c.title)} ↗</a>`
            ).join("")}</div>`
          : "";
        return `<div class="ai-msg ${m.who === "user" ? "user" : "bot"}${m.isError ? " error-msg" : ""}">${escapeHtml(m.text)}${cites}</div>`;
      }).join("");
      stream.scrollTop = stream.scrollHeight;
    }
  }

  return {
    render,
    saveApiKey,
    clearApiKey,
    setModel(m) { model = m; render(); },
    setRole(r) { role = r; render(); },
    toggleGrounding() { grounding = !grounding; render(); },
    async send(overrideText) {
      if (sending) return;
      const input = document.getElementById("aiPromptInput");
      const text = (overrideText !== undefined ? overrideText : (input ? input.value : "")).trim();
      if (!text) return;
      if (overrideText === undefined && input) input.value = "";

      if (!getApiKey()) {
        statusNotice = "Please enter and save a valid Gemini API key above first.";
        appState.aiChats.push({ who: "user", text });
        appState.aiChats.push({
          who: "bot",
          isError: true,
          text: "No Gemini API key configured. Paste your key in 'Connect Your Gemini API Key' above — PBrain never fabricates AI responses."
        });
        saveAppState();
        render();
        return;
      }

      appState.aiChats.push({ who: "user", text });
      sending = true;
      statusNotice = "";
      render();

      try {
        const reply = await callGemini(text);
        appState.aiChats.push({ who: "bot", text: reply.text, citations: reply.citations });
        if (appState.aiChats.length > 30) appState.aiChats = appState.aiChats.slice(-30);
        recordActivity(`AI Studio (${model}): ${text.slice(0, 32)}`);
      } catch (err) {
        appState.aiChats.push({ who: "bot", isError: true, text: err.message });
        saveAppState();
      } finally {
        sending = false;
        render();
      }
    },
    clear() { appState.aiChats = []; statusNotice = ""; saveAppState(); render(); }
  };
})();

window.openAiWithPrompt = (prompt) => {
  navigateTo("ai-studio");
  AiStudioModule.send(prompt);
};

// ============================================================================
// 2. 16-SUBJECT QUIZ ZONE (480 Qs) + TECHNICAL MCQs (10 SUBJECTS • 53 Qs)
// ============================================================================
const QuizZoneModule = (() => {
  let quizData = null;
  let loadError = "";
  let bankMode = "quizzone"; // quizzone (480 Qs) | techmcq (53 Qs)
  let stage = "hub"; // hub | active | result
  let selectedSubject = "all";
  let selectedDiff = "All";
  let questionLimit = 10;
  let questions = [];
  let qIndex = 0;
  let answers = {};
  let timerSec = 0;
  let timerHandle = null;

  function stopTimer() { if (timerHandle) { clearInterval(timerHandle); timerHandle = null; } }

  function resolveSubjectKey(raw) {
    if (!raw || raw === "all") return "all";
    const found = QUIZ_ZONE_SUBJECTS.find(s => s.id === raw || s.enumName === raw);
    if (found) return bankMode === "quizzone" ? found.enumName : raw;
    return raw;
  }

  async function ensureLoaded() {
    if (quizData) return quizData;
    try {
      quizData = await PBrainDataLoader.loadQuizzes();
      loadError = "";
    } catch (e) {
      loadError = e.message;
    }
    return quizData;
  }

  function renderSubjectGrid() {
    const gridEl = document.getElementById("qzSubjectGrid");
    if (!gridEl) return;
    if (!quizData) {
      gridEl.innerHTML = `<div class="card">${loadError ? escapeHtml(loadError) : "Loading 480 Quiz Zone & 53 Technical MCQ questions..."}</div>`;
      return;
    }

    if (bankMode === "quizzone") {
      const cats = quizData.quizZoneCategories || [];
      const qs = quizData.quizZoneQuestions || [];
      gridEl.innerHTML = cats.map(c => {
        const count = qs.filter(q => q.category === c.enumName).length;
        const active = selectedSubject === c.enumName || selectedSubject === c.id;
        const subjMeta = QUIZ_ZONE_SUBJECTS.find(s => s.enumName === c.enumName);
        const color = subjMeta ? subjMeta.color : "#4F46E5";
        return `<button class="quick-tile" style="${active ? `border-color:${color};background:rgba(37,99,235,0.08);` : ""}" onclick="QuizZoneModule.pickSubject('${c.enumName}')" type="button">
          <span class="tile-badge" style="background:${color}20;color:${color};">${escapeHtml(c.shortTag || c.displayName.slice(0,2))}</span>
          <span class="tile-title">${escapeHtml(c.displayName)}</span>
          <span class="tile-sub">${count} Qs • ${escapeHtml(c.subtitle || "")}</span>
        </button>`;
      }).join("");
    } else {
      const subs = quizData.techMcqSubjects || [];
      const qs = quizData.techMcqQuestions || [];
      gridEl.innerHTML = subs.map(s => {
        const count = qs.filter(q => q.subjectId === s.id).length;
        const active = selectedSubject === s.id;
        return `<button class="quick-tile" style="${active ? "border-color:#4F46E5;background:rgba(79,70,229,0.08);" : ""}" onclick="QuizZoneModule.pickSubject('${s.id}')" type="button">
          <span class="tile-badge" style="background:#EEF2FF;color:#4F46E5;">MCQ</span>
          <span class="tile-title">${escapeHtml(s.name || s.title || s.id)}</span>
          <span class="tile-sub">${count} questions</span>
        </button>`;
      }).join("");
    }
  }

  function render() {
    if (!quizData && !loadError) {
      ensureLoaded().then(() => render());
    }

    const modeChips = document.getElementById("qzModeChips");
    if (modeChips) {
      modeChips.innerHTML = `
        <button class="chip ${bankMode === "quizzone" ? "active" : ""}" onclick="QuizZoneModule.setBankMode('quizzone')" type="button">16 Subjects Quiz Zone (480 Qs)</button>
        <button class="chip ${bankMode === "techmcq" ? "active" : ""}" onclick="QuizZoneModule.setBankMode('techmcq')" type="button">Technical MCQs (10 Subjects • 53 Qs)</button>
      `;
    }

    renderSubjectGrid();

    const hub = document.getElementById("qzHubView");
    const act = document.getElementById("qzActiveView");
    const res = document.getElementById("qzResultView");
    if (hub) hub.style.display = stage === "hub" ? "flex" : "none";
    if (act) act.style.display = stage === "active" ? "flex" : "none";
    if (res) res.style.display = stage === "result" ? "flex" : "none";

    const diffEl = document.getElementById("qzDiffChips");
    if (diffEl) {
      diffEl.innerHTML = ["All", "EASY", "MEDIUM", "HARD"].map(d =>
        `<button class="chip ${selectedDiff === d ? "active" : ""}" onclick="QuizZoneModule.setDiff('${d}')" type="button">${d === "All" ? "All Levels" : d}</button>`
      ).join("") + `<span style="margin-left:auto;"></span>` + [5, 10, 20, 30].map(n =>
        `<button class="chip ${questionLimit === n ? "active" : ""}" onclick="QuizZoneModule.setLimit(${n})" type="button">${n} Qs</button>`
      ).join("");
    }

    let subjName = bankMode === "quizzone" ? "All 16 Subjects (480 Qs)" : "All 10 Technical Subjects (53 Qs)";
    if (quizData && selectedSubject !== "all") {
      if (bankMode === "quizzone") {
        const c = (quizData.quizZoneCategories || []).find(x => x.enumName === selectedSubject || x.id === selectedSubject);
        if (c) subjName = c.displayName;
      } else {
        const s = (quizData.techMcqSubjects || []).find(x => x.id === selectedSubject);
        if (s) subjName = s.name || s.title;
      }
    }
    const selLabel = document.getElementById("qzSelectedLabel");
    if (selLabel) selLabel.textContent = `${subjName} • Difficulty: ${selectedDiff} • ${questionLimit} Questions`;

    const histEl = document.getElementById("qzHistoryList");
    if (histEl) {
      histEl.innerHTML = appState.quizHistory.length
        ? appState.quizHistory.slice(0, 8).map(h => `<div class="dsa-list-item"><span><strong>${escapeHtml(h.subject)}</strong> (${h.score}/${h.total})</span><span class="diff-badge done">${h.pct}%</span></div>`).join("")
        : `<div class="section-sub">No completed quizzes yet. Pick a subject or start a Timed Quiz!</div>`;
    }

    if (stage === "active" && questions[qIndex]) {
      const q = questions[qIndex];
      document.getElementById("qzCounter").textContent = `Question ${qIndex + 1} / ${questions.length} • ${q.difficulty || "MIXED"}${q.topic ? " • " + q.topic : ""}`;
      document.getElementById("qzTimerBadge").textContent = `⏱ ${timerSec}s`;
      document.getElementById("qzProgress").style.width = `${((qIndex + 1) / questions.length) * 100}%`;
      document.getElementById("qzQuestionText").textContent = q.questionText || q.prompt;
      const codeEl = document.getElementById("qzCodeSnippet");
      codeEl.style.display = q.codeSnippet ? "block" : "none";
      codeEl.textContent = q.codeSnippet || "";
      document.getElementById("qzOptionsBox").innerHTML = (q.options || []).map((o, idx) =>
        `<button class="btn ${answers[q.id] === idx ? "btn-indigo" : "btn-outline"}" style="justify-content:flex-start;text-align:left;" onclick="QuizZoneModule.choose(${idx})" type="button">${String.fromCharCode(65 + idx)}. ${escapeHtml(o)}</button>`
      ).join("");
      document.getElementById("qzNextBtn").textContent = qIndex === questions.length - 1 ? "Submit Quiz" : "Next →";
    }

    if (stage === "result") {
      let score = 0;
      questions.forEach(q => { if (answers[q.id] === q.correctIndex) score++; });
      const pct = Math.round((score / Math.max(1, questions.length)) * 100);
      document.getElementById("qzResultScore").textContent = `${score} / ${questions.length} (${pct}%)`;
      document.getElementById("qzReviewList").innerHTML = questions.map((q, idx) => {
        const picked = answers[q.id];
        const ok = picked === q.correctIndex;
        return `<div class="sample-box" style="border-left:4px solid ${ok ? "#059669" : "#e11d48"};">
          <div style="font-weight:700;font-size:0.84rem;">${idx + 1}. ${escapeHtml(q.questionText || q.prompt)}</div>
          ${q.codeSnippet ? `<pre class="code-pre" style="margin:6px 0;">${escapeHtml(q.codeSnippet)}</pre>` : ""}
          <div class="section-sub" style="margin:4px 0;">Your answer: <strong>${picked !== undefined ? escapeHtml(q.options[picked]) : "Skipped"}</strong> | Correct: <strong>${escapeHtml(q.options[q.correctIndex])}</strong></div>
          <div style="font-size:0.76rem;color:var(--text-secondary);">${escapeHtml(q.explanation || "")}</div>
        </div>`;
      }).join("");
    }
  }

  return {
    render,
    setBankMode(m) { bankMode = m; selectedSubject = "all"; stage = "hub"; render(); },
    pickSubject(raw) {
      const mapped = resolveSubjectKey(raw);
      selectedSubject = selectedSubject === mapped ? "all" : mapped;
      render();
    },
    openSubject(subjId, diff) {
      bankMode = "quizzone";
      stage = "hub";
      selectedSubject = (!subjId || String(subjId).toLowerCase() === "all") ? "all" : resolveSubjectKey(subjId);
      if (diff) {
        const up = String(diff).toUpperCase();
        selectedDiff = (up === "ALL") ? "All" : (up === "EASY" || up === "MEDIUM" || up === "HARD") ? up : "All";
      }
      render();
    },
    setDiff(d) {
      const up = String(d || "").toUpperCase();
      selectedDiff = (up === "ALL") ? "All" : (up === "EASY" || up === "MEDIUM" || up === "HARD") ? up : "All";
      render();
    },
    setLimit(n) { questionLimit = n; render(); },
    async start() {
      const data = await ensureLoaded();
      if (!data) { render(); return; }
      const rawPool = bankMode === "quizzone" ? (data.quizZoneQuestions || []) : (data.techMcqQuestions || []);
      let pool = rawPool.filter(q => {
        const subOk = selectedSubject === "all" || (bankMode === "quizzone" ? q.category === selectedSubject : q.subjectId === selectedSubject);
        const diffOk = selectedDiff === "All" || (q.difficulty || "").toUpperCase() === selectedDiff;
        return subOk && diffOk;
      });
      if (!pool.length) pool = rawPool.slice(0, questionLimit);
      // Fisher-Yates shuffle on copy
      const shuffled = [...pool];
      for (let i = shuffled.length - 1; i > 0; i--) {
        const j = Math.floor(Math.random() * (i + 1));
        [shuffled[i], shuffled[j]] = [shuffled[j], shuffled[i]];
      }
      questions = shuffled.slice(0, Math.min(questionLimit, shuffled.length));
      qIndex = 0; answers = {}; stage = "active";
      timerSec = questions.length * 35;
      stopTimer();
      timerHandle = setInterval(() => {
        timerSec--;
        const badge = document.getElementById("qzTimerBadge");
        if (badge) badge.textContent = `⏱ ${Math.max(0, timerSec)}s`;
        if (timerSec <= 0) QuizZoneModule.finish();
      }, 1000);
      render();
    },
    choose(idx) {
      if (questions[qIndex]) answers[questions[qIndex].id] = idx;
      render();
    },
    next() {
      if (qIndex < questions.length - 1) { qIndex++; render(); }
      else this.finish();
    },
    finish() {
      stopTimer();
      stage = "result";
      let score = 0;
      questions.forEach(q => { if (answers[q.id] === q.correctIndex) score++; });
      const pct = Math.round((score / Math.max(1, questions.length)) * 100);
      const label = document.getElementById("qzSelectedLabel");
      const subjName = label ? label.textContent.split("•")[0].trim() : "Quiz Zone";
      appState.quizScore += score * 10;
      appState.quizHistory = [{ subject: subjName, score, total: questions.length, pct }, ...appState.quizHistory].slice(0, 25);
      recordActivity(`Quiz Zone (${subjName}): ${score}/${questions.length} (${pct}%)`);
      if (typeof PBrainProfile !== "undefined") {
        if (PBrainProfile.recordSavedQuizAttempt && PBrainProfile.resolveQuizMappings) {
          const map = PBrainProfile.resolveQuizMappings(selectedSubject === "all" ? subjName : selectedSubject);
          PBrainProfile.recordSavedQuizAttempt({
            targetType: map.targetType,
            targetId: map.targetId,
            roadmapPathId: map.roadmapPathId,
            title: subjName,
            correctAnswers: score,
            totalQuestions: questions.length,
            scorePercent: pct,
            incrementAttempt: true
          });
        }
        if (PBrainProfile.recordQuizCompleted) {
          PBrainProfile.recordQuizCompleted(subjName, pct, selectedSubject);
        }
      }
      render();
    },
    backToHub() { stopTimer(); stage = "hub"; render(); }
  };
})();

// ============================================================================
// 3. COMPLETE CYBER SECURITY HUB (data/cyber.json + SHA-256 + Entropy)
// ============================================================================
const CyberModule = (() => {
  let cyberData = null;
  let loadError = "";
  let activeTab = "overview"; // overview | topics | python | code | drills | tools | quizzes
  let selectedPyIdx = 0;
  let selectedTopicIdx = 0;
  let selectedDrillIdx = 0;
  let pyRunOut = null;
  let pyRunIsErr = false;
  let pyRunning = false;
  let pyResultRaw = null;
  const sampleRunState = {};

  async function ensureLoaded() {
    if (cyberData) return cyberData;
    try {
      cyberData = await PBrainDataLoader.loadCyber();
      loadError = "";
    } catch (e) { loadError = e.message; }
    return cyberData;
  }

  async function computeSha256() {
    const inp = document.getElementById("cyberHashInput");
    const out = document.getElementById("cyberHashOut");
    if (!inp || !out) return;
    try {
      const buf = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(inp.value));
      const hex = Array.from(new Uint8Array(buf)).map(b => b.toString(16).padStart(2, "0")).join("");
      out.textContent = `SHA-256 Digest:\n${hex}`;
      recordActivity("Computed WebCrypto SHA-256 digest in Cyber Security Lab");
    } catch (e) { out.textContent = "WebCrypto error: " + e.message; }
  }

  function checkPasswordEntropy() {
    const inp = document.getElementById("cyberPwInput");
    const out = document.getElementById("cyberPwResult");
    if (!inp || !out) return;
    const pw = inp.value;
    let pool = 0;
    if (/[a-z]/.test(pw)) pool += 26;
    if (/[A-Z]/.test(pw)) pool += 26;
    if (/[0-9]/.test(pw)) pool += 10;
    if (/[^a-zA-Z0-9]/.test(pw)) pool += 32;
    const bits = pw.length && pool ? Math.round(pw.length * Math.log2(pool)) : 0;
    const rating = bits >= 80 ? "Strong (Zero-Trust Grade)" : bits >= 58 ? "Moderate (Add length/symbols)" : "Weak / Critical";
    out.textContent = `Entropy: ${bits} bits (pool N=${pool}) • ${rating}`;
  }

  function renderTabs(data) {
    const el = document.getElementById("cyberSubTabs");
    if (!el) return;
    const tabs = [
      { id: "overview", label: "Overview & CIA" },
      { id: "topics", label: `Info (${(data.infoTopics || []).length}) & Concepts (${(data.concepts || []).length})` },
      { id: "python", label: `Python Security Labs (${(data.pythonLabs || []).length})` },
      { id: "code", label: `Code Samples (${(data.codeSamples || []).length})` },
      { id: "drills", label: `Domains (${(data.practiceDomains || []).length}) & Drills (${(data.practiceChallenges || []).length})` },
      { id: "tools", label: `Tools (${(data.tools || []).length}) & Hardening` },
      { id: "quizzes", label: `Quizzes (${(data.quizzes || []).length}) & Viva (${(data.interviews || []).length})` }
    ];
    el.innerHTML = tabs.map(t =>
      `<button class="chip ${activeTab === t.id ? "active" : ""}" onclick="CyberModule.setTab('${t.id}')" type="button">${escapeHtml(t.label)}</button>`
    ).join("") + `<button class="chip practice-shortcut-dsa" onclick="openCoursePractice('cyber_security')" type="button">⚡ Cyber Practice Zone (43) →</button>`;
  }

  function renderBody(data) {
    const body = document.getElementById("cyberHubBody");
    if (!body) return;

    if (activeTab === "overview") {
      const roles = (data.roles || []).map(r => Array.isArray(r._pos) ? { title: r._pos[0], sub: r._pos[1], desc: r._pos[2] } : r);
      body.innerHTML = `
        <div class="grid-2">${(data.pillars || []).map(p => `
          <div class="sample-box"><div style="font-weight:800;color:#0f766e;">${escapeHtml(p.title)}</div>
          <div class="section-sub" style="margin-bottom:4px;">${escapeHtml(p.subtitle || "")}</div>
          <div style="font-size:0.8rem;color:var(--text-secondary);">${escapeHtml(p.description || "")}</div></div>`).join("")}
        </div>
        <div class="card"><div class="section-title">3-Stage Defensive Roadmap</div>
          ${(data.stages || []).map(s => `<div class="sample-box">
            <div style="font-weight:800;">Stage ${s.stageNumber}: ${escapeHtml(s.title)}</div>
            <div class="section-sub" style="margin:4px 0;">${(s.focusTopics || []).map(escapeHtml).join(" • ")}</div>
            ${s.outcome ? `<div style="font-size:0.78rem;color:var(--text-secondary);">${escapeHtml(s.outcome)}</div>` : ""}
          </div>`).join("")}
        </div>
        <div class="grid-2">${roles.map(r => `<div class="card"><div style="font-weight:800;">${escapeHtml(r.title)}</div><div class="diff-badge">${escapeHtml(r.sub || "")}</div><p style="font-size:0.8rem;color:var(--text-secondary);">${escapeHtml(r.desc || "")}</p></div>`).join("")}</div>
      `;
    } else if (activeTab === "topics") {
      const topics = data.infoTopics || [];
      const cur = topics[selectedTopicIdx] || topics[0];
      const renderList = (lbl, arr) => Array.isArray(arr) && arr.length
        ? `<div class="sample-box" style="margin-top:6px;"><div style="font-weight:800;font-size:0.78rem;margin-bottom:3px;">${escapeHtml(lbl)}</div><ul style="padding-left:18px;font-size:0.78rem;color:var(--text-secondary);line-height:1.45;">${arr.map(x => `<li>${escapeHtml(typeof x === "string" ? x : JSON.stringify(x))}</li>`).join("")}</ul></div>` : "";
      body.innerHTML = `
        <div class="grid-2">
          <div class="card" style="max-height:560px;overflow-y:auto;">
            <div class="section-title">16 Info Topics</div>
            ${topics.map((t, i) => `<div class="dsa-list-item ${i === selectedTopicIdx ? "selected" : ""}" onclick="CyberModule.selectTopic(${i})">
              <span style="font-weight:700;font-size:0.82rem;">${t.number || i + 1}. ${escapeHtml(t.title)}</span><span class="diff-badge">Read</span>
            </div>`).join("")}
          </div>
          <div class="card">
            ${cur ? `
              <div class="section-title">${cur.number || ""}. ${escapeHtml(cur.title)}</div>
              ${cur.definition ? `<div class="explain-box"><span>🛡️</span><div><strong>Definition:</strong> ${escapeHtml(cur.definition)}</div></div>` : ""}
              ${cur.explanation || cur.summary ? `<p style="font-size:0.82rem;color:var(--text-secondary);line-height:1.5;white-space:pre-wrap;">${escapeHtml(cur.explanation || cur.summary)}</p>` : ""}
              ${cur.importance ? `<div class="sample-box"><strong>Why It Matters:</strong> ${escapeHtml(cur.importance)}</div>` : ""}
              ${renderList("Key Concepts & Principles", cur.importantConcepts || cur.keyPoints || cur.subtopics)}
              ${renderList("Core Features", cur.features)}
              ${renderList("Advantages", cur.advantages)}
              ${renderList("Real-World Examples & Applications", [...(cur.realWorldExamples || []), ...(cur.applications || [])])}
              ${cur.codeExample || cur.example ? `<pre class="code-pre">${escapeHtml(cur.codeExample || cur.example)}</pre>` : ""}
            ` : ""}
          </div>
        </div>
        <div class="grid-2">${(data.concepts || []).map(c => `<div class="card">
          <div class="section-head"><div style="font-weight:800;font-size:0.88rem;">${c.number ? c.number + ". " : ""}${escapeHtml(c.title)}</div><span class="diff-badge">${escapeHtml(c.domainTag || c.level || "")}</span></div>
          <p style="font-size:0.78rem;color:var(--text-secondary);">${escapeHtml(c.definition || "")}</p>
          ${c.explanation ? `<p style="font-size:0.76rem;color:var(--text-secondary);">${escapeHtml(c.explanation)}</p>` : ""}
          ${Array.isArray(c.keyPrinciples) && c.keyPrinciples.length ? `<div class="sample-box" style="font-size:0.75rem;"><strong>Key Principles:</strong><ul style="padding-left:16px;margin-top:3px;">${c.keyPrinciples.map(k => `<li>${escapeHtml(k)}</li>`).join("")}</ul></div>` : ""}
          ${c.defensiveExample ? `<pre class="code-pre">${escapeHtml(c.defensiveExample)}</pre>` : ""}
          ${Array.isArray(c.commonMistakes) && c.commonMistakes.length ? `<div class="section-sub"><strong>Avoid:</strong> ${c.commonMistakes.map(escapeHtml).join(" • ")}</div>` : ""}
        </div>`).join("")}</div>
      `;
    } else if (activeTab === "python") {
      const labs = data.pythonLabs || [];
      const lab = labs[selectedPyIdx] || labs[0];
      body.innerHTML = `
        <div class="grid-2">
          <div class="card" style="max-height:600px;overflow-y:auto;">
            <div class="section-title">20 Defensive Python Security Labs</div>
            ${labs.map((l, i) => `<div class="dsa-list-item ${i === selectedPyIdx ? "selected" : ""}" onclick="CyberModule.selectPyLab(${i})">
              <div><div style="font-weight:700;font-size:0.82rem;">#${l.number || i + 1} ${escapeHtml(l.title)}</div><div class="section-sub">${escapeHtml(l.level || "")}</div></div>
              <span class="diff-badge">Lab</span>
            </div>`).join("")}
          </div>
          <div class="card" style="display:flex;flex-direction:column;gap:8px;">
            ${lab ? `
              <div class="section-head"><div class="section-title">${escapeHtml(lab.title)}</div><span class="diff-badge">${escapeHtml(lab.level || "")}</span></div>
              <p style="font-size:0.82rem;color:var(--text-secondary);">${escapeHtml(lab.defenseGoal || lab.aim || "")}</p>
              <div class="sample-box"><strong>Theory:</strong> ${escapeHtml(lab.theory || "")}</div>
              ${lab.algorithm ? `<div class="sample-box" style="font-size:0.78rem;"><strong>Algorithm:</strong> ${escapeHtml(lab.algorithm)}</div>` : ""}
              ${lab.sampleInputDescription ? `<div class="section-sub"><strong>Input Format:</strong> ${escapeHtml(lab.sampleInputDescription)}</div>` : ""}
              <textarea class="code-editor" id="cyberPyCodeEditor" style="min-height:220px;" spellcheck="false">${escapeHtml(lab.sourceCode || "")}</textarea>
              <textarea class="practice-stdin-input" id="cyberPyStdinInput" rows="2" placeholder="Sample stdin..." spellcheck="false">${escapeHtml(lab.sampleStdin || "")}</textarea>
              ${lab.expectedOutput ? `<div class="result-box"><strong>Expected Console Output:</strong><pre style="white-space:pre-wrap;margin-top:2px;">${escapeHtml(lab.expectedOutput)}</pre></div>` : ""}
              ${lab.graphicalOutputSummary ? `<div class="sample-box" style="font-size:0.76rem;"><strong>Visual Output Note:</strong> ${escapeHtml(lab.graphicalOutputSummary)}</div>` : ""}
              ${Array.isArray(lab.securityTakeaways) && lab.securityTakeaways.length ? `<div class="sample-box" style="font-size:0.76rem;"><strong>Security Takeaways:</strong><ul style="padding-left:16px;margin-top:3px;">${lab.securityTakeaways.map(s => `<li>${escapeHtml(s)}</li>`).join("")}</ul></div>` : ""}
              <div style="display:flex;gap:8px;flex-wrap:wrap;">
                <button class="btn btn-primary" onclick="CyberModule.runPyLabInline(${selectedPyIdx})" ${pyRunning ? "disabled" : ""} type="button">${pyRunning ? "⏳ Executing..." : "▶ Run Python Lab"}</button>
                <button class="btn btn-outline" onclick="CyberModule.resetPyLabInline(${selectedPyIdx})" type="button">↺ Reset</button>
                <button class="btn btn-outline" onclick="openCoursePractice('cyber_security', 'cyber_lab_${lab.number || selectedPyIdx + 1}')" type="button">Open in Practice Zone →</button>
              </div>
              ${pyRunOut !== null ? `
                <div class="practice-console-card ${pyRunIsErr ? "is-error" : "is-success"}">
                  <div class="practice-console-head">
                    <span class="practice-status-pill ${pyRunIsErr ? "is-error" : "is-success"}">${pyRunIsErr ? "⚠ Execution Error" : "✓ Python Security Output"}</span>
                    <span class="practice-console-lang">Python 3</span>
                  </div>
                  <pre class="practice-console-text ${pyRunIsErr ? "is-error" : ""}">${escapeHtml(pyRunOut)}</pre>
                  <div id="cyberPyVisualHost" class="visual-host"></div>
                </div>
              ` : ""}
            ` : ""}
          </div>
        </div>
      `;
    } else if (activeTab === "code") {
      body.innerHTML = `<div class="grid-2">${(data.codeSamples || []).map((cs, i) => {
        const mappedLang = typeof PBrainPracticeEngine !== "undefined" ? PBrainPracticeEngine.mapCyberLanguage(cs.language) : (cs.language || "python").toLowerCase();
        const sState = sampleRunState[i] || null;
        return `
        <div class="card" style="display:flex;flex-direction:column;gap:8px;">
          <div class="section-head"><div style="font-weight:800;font-size:0.88rem;">${escapeHtml(cs.title)}</div><span class="diff-badge">${escapeHtml(cs.language || "PYTHON")} • ${escapeHtml(cs.difficulty || "")}</span></div>
          <div class="section-sub">${escapeHtml(cs.domainCategory || "")}</div>
          ${cs.problemDescription ? `<p style="font-size:0.78rem;color:var(--text-primary);">${escapeHtml(cs.problemDescription)}</p>` : ""}
          ${cs.learningObjective ? `<div class="explain-box" style="font-size:0.76rem;"><span>🎯</span><span>${escapeHtml(cs.learningObjective)}</span></div>` : ""}
          <p style="font-size:0.78rem;color:var(--text-secondary);">${escapeHtml(cs.explanation || cs.purpose || "")}</p>
          <pre class="code-pre">${escapeHtml(cs.code || cs.sourceCode || "")}</pre>
          ${cs.expectedOutput ? `<div class="sample-box" style="font-size:0.74rem;"><strong>Expected:</strong><pre>${escapeHtml(cs.expectedOutput)}</pre></div>` : ""}
          <div style="display:flex;gap:8px;flex-wrap:wrap;">
            <button class="btn btn-primary" onclick="CyberModule.runCodeSampleInline(${i}, '${escapeHtml(mappedLang)}')" ${sState && sState.running ? "disabled" : ""} type="button">${sState && sState.running ? "⏳ Running..." : "▶ Run Inline"}</button>
            <button class="btn btn-outline" onclick="openCoursePractice('cyber_security', 'cyber_sample_${i + 1}')" type="button">Practice Mode →</button>
          </div>
          ${sState && !sState.running && sState.out !== undefined ? `
            <div class="practice-console-card ${sState.isErr ? "is-error" : "is-success"}">
              <pre class="practice-console-text ${sState.isErr ? "is-error" : ""}">${escapeHtml(sState.out)}</pre>
            </div>
          ` : ""}
        </div>`;
      }).join("")}</div>`;
    } else if (activeTab === "drills") {
      const domains = data.practiceDomains || [];
      const curD = domains[selectedDrillIdx] || domains[0];
      body.innerHTML = `
        <div class="card"><div class="section-title">15 Cyber Domains Interactive Exercises</div>
          <div class="chip-row">${domains.map((d, i) => `<button class="chip ${i === selectedDrillIdx ? "active" : ""}" onclick="CyberModule.selectDrill(${i})" type="button">${d.number}. ${escapeHtml(d.title)}</button>`).join("")}</div>
          ${curD ? `
            <div class="sample-box" style="margin-top:8px;">
              <div style="font-weight:800;">${escapeHtml(curD.title)} (${escapeHtml(curD.difficulty || "")})</div>
              <p style="font-size:0.8rem;color:var(--text-secondary);margin:4px 0;">${escapeHtml(curD.introduction || "")}</p>
              ${curD.detailedExplanation ? `<p style="font-size:0.78rem;color:var(--text-secondary);margin:4px 0;">${escapeHtml(curD.detailedExplanation)}</p>` : ""}
              ${curD.exerciseQuestion ? `<div style="font-weight:700;font-size:0.84rem;margin:8px 0 6px;">${escapeHtml(curD.exerciseQuestion)}</div>
                <div class="chip-row">${(curD.exerciseOptions || []).map((o, oi) => `<button class="btn btn-outline" onclick="CyberModule.checkDomainMcq(${oi})" type="button">${escapeHtml(o)}</button>`).join("")}</div>
                <div id="cyberDomainMcqMsg" class="section-sub" style="margin-top:6px;font-weight:700;"></div>` : ""}
            </div>
          ` : ""}
        </div>
        <div class="grid-2">${(data.practiceChallenges || []).map((ch, ci) => `
          <div class="card"><div class="section-head"><div style="font-weight:800;font-size:0.88rem;">#${ch.number} ${escapeHtml(ch.title)}</div><span class="diff-badge">${escapeHtml(ch.level || "")}${ch.scenarioType ? " • " + escapeHtml(ch.scenarioType) : ""}</span></div>
          <p style="font-size:0.8rem;color:var(--text-secondary);">${escapeHtml(ch.scenarioPrompt || "")}</p>
          ${ch.artifactSnippet ? `<pre class="code-pre">${escapeHtml(ch.artifactSnippet)}</pre>` : ""}
          ${Array.isArray(ch.options) && ch.options.length ? `<div class="chip-row">${ch.options.map((o, oi) => `<button class="btn btn-outline" style="justify-content:flex-start;text-align:left;" onclick="CyberModule.checkChallengeMcq(${ci},${oi})" type="button">${String.fromCharCode(65 + oi)}. ${escapeHtml(o)}</button>`).join("")}</div><div id="cyber-ch-msg-${ci}" class="section-sub" style="font-weight:700;"></div>` : ""}
          ${ch.solutionExplanation || ch.remediationExplanation ? `<details><summary style="cursor:pointer;font-size:0.78rem;font-weight:700;color:var(--blue);">Show Root Cause &amp; Remediation</summary><div class="sample-box" style="margin-top:6px;font-size:0.78rem;">${escapeHtml(ch.remediationExplanation || ch.solutionExplanation)}</div></details>` : ""}
          </div>`).join("")}
        </div>
      `;
    } else if (activeTab === "tools") {
      body.innerHTML = `
        <div class="card"><div class="section-title">Authorized Defensive Tools (${(data.tools || []).length})</div>
          <div class="grid-2">${(data.tools || []).map(t => `<div class="sample-box">
            <div class="section-head"><div style="font-weight:800;">${escapeHtml(t.name)}</div><span class="diff-badge">${escapeHtml(t.category || "")} • ${escapeHtml(t.level || "")}</span></div>
            <p style="font-size:0.78rem;color:var(--text-secondary);margin:4px 0;">${escapeHtml(t.purpose || "")}</p>
            ${(t.safeCommand || t.safeUsageExample) ? `<pre class="code-pre">${escapeHtml(t.safeCommand || t.safeUsageExample)}</pre>` : ""}
            ${t.safetyGuardrail ? `<div class="section-sub" style="margin-top:4px;"><strong>Guardrail:</strong> ${escapeHtml(t.safetyGuardrail)}</div>` : ""}
            ${t.simulatedOutput ? `<pre style="margin-top:4px;">${escapeHtml(t.simulatedOutput)}</pre>` : ""}
          </div>`).join("")}</div>
        </div>
        <div class="grid-2">
          <div class="card"><div class="section-title">Linux Security Guides (${(data.linuxGuides || []).length})</div>${(data.linuxGuides || []).map(g => `<div class="sample-box">
            <div class="section-head"><div style="font-weight:700;">${escapeHtml(g.title)}</div><span class="diff-badge">${escapeHtml(g.area || g.level || "")}</span></div>
            <p style="font-size:0.76rem;color:var(--text-secondary);margin:4px 0;">${escapeHtml(g.summary || "")}</p>
            ${(g.safeCommands || g.commands) ? `<pre class="code-pre">${escapeHtml(Array.isArray(g.safeCommands || g.commands) ? (g.safeCommands || g.commands).join("\n") : (g.safeCommands || g.commands))}</pre>` : ""}
            ${Array.isArray(g.hardeningChecklist) && g.hardeningChecklist.length ? `<ul style="padding-left:16px;font-size:0.74rem;color:var(--text-secondary);margin-top:4px;">${g.hardeningChecklist.map(h => `<li>${escapeHtml(h)}</li>`).join("")}</ul>` : ""}
            ${g.sampleOutput ? `<pre style="margin-top:4px;">${escapeHtml(g.sampleOutput)}</pre>` : ""}
          </div>`).join("")}</div>
          <div class="card"><div class="section-title">Network &amp; Cryptography (${(data.networkTopics || []).length + (data.cryptoConcepts || []).length})</div>${[...(data.networkTopics || []), ...(data.cryptoConcepts || [])].map(n => `<div class="sample-box">
            <div class="section-head"><div style="font-weight:700;">${escapeHtml(n.title)}</div><span class="diff-badge">${escapeHtml(n.protocolOrLayer || n.category || n.level || "")}</span></div>
            <p style="font-size:0.76rem;color:var(--text-secondary);margin:4px 0;">${escapeHtml(n.explanation || n.summary || n.description || "")}</p>
            ${Array.isArray(n.keyPorts) && n.keyPorts.length ? `<div class="section-sub"><strong>Key Ports:</strong> ${n.keyPorts.map(escapeHtml).join(", ")}</div>` : ""}
            ${(n.inspectionExample || n.sampleUsage) ? `<pre class="code-pre" style="margin-top:4px;">${escapeHtml(n.inspectionExample || n.sampleUsage)}</pre>` : ""}
            ${Array.isArray(n.defensiveControls || n.strengths) && (n.defensiveControls || n.strengths).length ? `<ul style="padding-left:16px;font-size:0.74rem;color:var(--text-secondary);margin-top:4px;">${(n.defensiveControls || n.strengths).map(x => `<li>${escapeHtml(x)}</li>`).join("")}</ul>` : ""}
          </div>`).join("")}</div>
        </div>
      `;
    } else if (activeTab === "quizzes") {
      body.innerHTML = `
        <div class="card"><div class="section-title">Cyber Security Knowledge Check (${(data.quizzes || []).length} Qs)</div>
          ${(data.quizzes || []).map((q, qi) => `<div class="sample-box">
            <div style="font-weight:700;font-size:0.84rem;">${qi + 1}. ${escapeHtml(q.question)}</div>
            <div class="chip-row" style="margin-top:6px;">${(q.options || []).map((o, oi) => `<button class="btn btn-outline" onclick="CyberModule.checkQuiz(${qi},${oi})" type="button">${escapeHtml(o)}</button>`).join("")}</div>
            <div id="cyber-q-msg-${qi}" class="section-sub" style="margin-top:4px;font-weight:700;"></div>
          </div>`).join("")}
        </div>
        <div class="card"><div class="section-title">Cyber Security Interview &amp; Viva (${(data.interviews || []).length})</div>
          ${(data.interviews || []).map((iv, i) => `<div class="sample-box"><div style="font-weight:800;font-size:0.84rem;">${i + 1}. ${escapeHtml(iv.question)}</div><p style="font-size:0.78rem;color:var(--text-secondary);margin-top:4px;">${escapeHtml(iv.answer || iv.modelAnswer || "")}</p>${iv.keyTakeaway ? `<div class="section-sub" style="margin-top:3px;"><strong>Takeaway:</strong> ${escapeHtml(iv.keyTakeaway)}</div>` : ""}</div>`).join("")}
        </div>
      `;
    }
  }

  function render() {
    if (!cyberData && !loadError) {
      ensureLoaded().then(() => render());
      const b = document.getElementById("cyberHubBody");
      if (b) b.innerHTML = `<div class="card">Loading complete Cyber Security dataset...</div>`;
      return;
    }
    if (!cyberData) {
      const b = document.getElementById("cyberHubBody");
      if (b) b.innerHTML = `<div class="card">Failed to load cyber.json: ${escapeHtml(loadError)}</div>`;
      return;
    }
    renderTabs(cyberData);
    renderBody(cyberData);
    if (activeTab === "python" && pyResultRaw && !pyResultRaw.isHtmlPreview && typeof PBrainVisuals !== "undefined") {
      const vh = document.getElementById("cyberPyVisualHost");
      if (vh) PBrainVisuals.renderExecutionVisuals(vh, pyResultRaw);
    }
  }

  return {
    render,
    computeSha256,
    checkPasswordEntropy,
    setTab(t) { activeTab = t; render(); },
    selectTopic(i) { selectedTopicIdx = i; render(); },
    selectPyLab(i) { selectedPyIdx = i; pyRunOut = null; pyResultRaw = null; pyRunIsErr = false; render(); },
    selectDrill(i) { selectedDrillIdx = i; render(); },
    getLabCode(i) { return ((cyberData && cyberData.pythonLabs && cyberData.pythonLabs[i]) || {}).sourceCode || ""; },
    getLabStdin(i) { return ((cyberData && cyberData.pythonLabs && cyberData.pythonLabs[i]) || {}).sampleStdin || ""; },
    resetPyLabInline(i) {
      const ed = document.getElementById("cyberPyCodeEditor");
      const st = document.getElementById("cyberPyStdinInput");
      if (ed) ed.value = this.getLabCode(i);
      if (st) st.value = this.getLabStdin(i);
      pyRunOut = null; pyResultRaw = null; pyRunIsErr = false;
      render();
    },
    async runPyLabInline(i) {
      if (pyRunning) return;
      const lab = (cyberData && cyberData.pythonLabs && cyberData.pythonLabs[i]) || null;
      const ed = document.getElementById("cyberPyCodeEditor");
      const st = document.getElementById("cyberPyStdinInput");
      const code = ed ? ed.value : (lab ? lab.sourceCode : "");
      const stdin = st ? st.value : (lab ? lab.sampleStdin || "" : "");
      pyRunning = true; pyRunOut = "Executing Python Security Lab..."; pyRunIsErr = false; pyResultRaw = null;
      render();
      try {
        const res = await PBrainCompiler.execute("python", code, stdin);
        pyRunning = false;
        pyResultRaw = res;
        pyRunIsErr = !res.success;
        pyRunOut = PBrainCompiler.formatResult(res);
        if (res.success && lab && typeof PBrainProfile !== "undefined" && PBrainProfile.recordPracticeSolved) {
          PBrainProfile.recordPracticeSolved(`prac_cyber_security_cyber_lab_${lab.number || i + 1}`, lab.title, "python");
        }
      } catch (e) {
        pyRunning = false; pyRunIsErr = true; pyRunOut = (e && e.message) || String(e);
      }
      render();
    },
    async runCodeSampleInline(i, langId) {
      const code = this.getSampleCode(i);
      const stdin = this.getSampleStdin(i);
      sampleRunState[i] = { running: true };
      render();
      try {
        const res = await PBrainCompiler.execute(langId || "python", code, stdin);
        sampleRunState[i] = { running: false, isErr: !res.success, out: PBrainCompiler.formatResult(res) };
        if (res.success && typeof PBrainProfile !== "undefined" && PBrainProfile.recordPracticeSolved) {
          PBrainProfile.recordPracticeSolved(`prac_cyber_security_cyber_sample_${i + 1}`, `Cyber Sample #${i + 1}`, langId || "python");
        }
      } catch (e) {
        sampleRunState[i] = { running: false, isErr: true, out: (e && e.message) || String(e) };
      }
      render();
    },
    getSampleCode(i) {
      const cs = (cyberData && cyberData.codeSamples && cyberData.codeSamples[i]) || {};
      return cs.code || cs.sourceCode || "";
    },
    getSampleStdin(i) {
      const cs = (cyberData && cyberData.codeSamples && cyberData.codeSamples[i]) || {};
      return cs.sampleInput || cs.sampleStdin || "";
    },
    checkChallengeMcq(ci, oi) {
      const ch = cyberData && cyberData.practiceChallenges && cyberData.practiceChallenges[ci];
      const msg = document.getElementById(`cyber-ch-msg-${ci}`);
      if (!ch || !msg) return;
      if (oi === ch.correctIndex) {
        msg.style.color = "#059669";
        msg.textContent = `✓ Correct! ${ch.remediationExplanation || ""}`;
        recordActivity(`Solved Cyber Challenge #${ch.number || ci + 1}`);
        if (typeof PBrainProfile !== "undefined" && PBrainProfile.recordPracticeSolved) {
          PBrainProfile.recordPracticeSolved(`cyber_ch_${ci}`, ch.title || `Cyber Challenge #${ci + 1}`, "python");
        }
      } else {
        msg.style.color = "#d97706";
        msg.textContent = `Try again — ${ch.remediationExplanation || "Inspect the artifact snippet carefully."}`;
      }
    },
    checkDomainMcq(oi) {
      const dom = cyberData && cyberData.practiceDomains && cyberData.practiceDomains[selectedDrillIdx];
      const msg = document.getElementById("cyberDomainMcqMsg");
      if (!dom || !msg) return;
      if (oi === dom.correctOptionIndex) {
        msg.style.color = "#059669";
        msg.textContent = `✓ Correct! ${dom.exerciseExplanation || ""}`;
        recordActivity(`Completed Cyber Domain drill: ${dom.title}`);
        if (typeof PBrainProfile !== "undefined" && PBrainProfile.recordPracticeSolved) {
          PBrainProfile.recordPracticeSolved(`cyber_dom_${selectedDrillIdx}`, dom.title || "Cyber Domain Drill", "python");
        }
      } else {
        msg.style.color = "#d97706";
        msg.textContent = `Try again — ${dom.exerciseExplanation || "Check another option."}`;
      }
    },
    checkQuiz(qi, oi) {
      const q = cyberData && cyberData.quizzes && cyberData.quizzes[qi];
      const msg = document.getElementById(`cyber-q-msg-${qi}`);
      if (!q || !msg) return;
      if (oi === q.correctIndex) {
        msg.style.color = "#059669";
        msg.textContent = `✓ Correct! ${q.explanation || ""}`;
        recordActivity(`Answered Cyber Security quiz #${qi + 1}`);
        if (typeof PBrainProfile !== "undefined" && PBrainProfile.recordPracticeSolved) {
          PBrainProfile.recordPracticeSolved(`cyber_q_${qi}`, `Cyber Quiz #${qi + 1}`, "python");
        }
      } else {
        msg.style.color = "#e11d48";
        msg.textContent = `Incorrect — ${q.explanation || ""}`;
      }
    }
  };
})();

// ============================================================================
// 4. CAMPUS INTERVIEW PREP & CAREER ROADMAPS (data/career_interview.json)
// ============================================================================
const InterviewModule = (() => {
  let data = null;
  let tab = "technical"; // technical | hr | aptitude | coding
  let activeChallengeIdx = 0;
  let activeLang = "PYTHON";

  async function ensureLoaded() {
    if (data) return data;
    data = await PBrainDataLoader.loadCareerInterview();
    return data;
  }

  function mapLangKey(raw) {
    const low = String(raw || "").toLowerCase();
    if (low.includes("python")) return "python";
    if (low.includes("cpp") || low.includes("c++")) return "cpp";
    if (low.includes("java")) return "java";
    if (low.includes("c")) return "c";
    return "python";
  }

  function render() {
    if (!data) {
      ensureLoaded().then(() => render()).catch(() => {});
      const b = document.getElementById("interviewBody");
      if (b) b.innerHTML = `<div class="card">Loading interview &amp; coding preparation bank...</div>`;
      return;
    }

    const tabsEl = document.getElementById("interviewTabs");
    if (tabsEl) {
      tabsEl.innerHTML = [
        { id: "technical", label: "Technical FAQs" },
        { id: "hr", label: "HR Behavioral" },
        { id: "aptitude", label: `Aptitude (${(data.aptitude || []).length})` },
        { id: "coding", label: `Coding Challenges (${(data.codingChallenges || []).length})` }
      ].map(t => `<button class="chip ${tab === t.id ? "active" : ""}" onclick="InterviewModule.setTab('${t.id}')" type="button">${escapeHtml(t.label)}</button>`).join("")
      + `<button class="chip practice-shortcut-dsa" onclick="openCoursePractice('campus_prep')" type="button">⚡ Campus Practice Zone →</button>`;
    }

    const body = document.getElementById("interviewBody");
    if (!body) return;

    if (tab === "aptitude") {
      body.innerHTML = (data.aptitude || []).map((q, qi) =>
        `<div class="card"><div style="font-weight:700;font-size:0.86rem;">Q${qi + 1}. ${escapeHtml(q.question || q.prompt)}</div>
        <div class="chip-row">${(q.options || []).map((o, oi) => `<button class="btn btn-outline" onclick="InterviewModule.checkApt(${qi},${oi})" type="button">${escapeHtml(o)}</button>`).join("")}</div>
        <div id="apt-msg-${qi}" class="section-sub" style="font-weight:700;"></div></div>`
      ).join("");
    } else if (tab === "coding") {
      const list = data.codingChallenges || [];
      const ch = list[activeChallengeIdx] || list[0];
      if (!ch) { body.innerHTML = `<div class="card">No coding challenges found.</div>`; return; }
      const langKeys = Object.keys(ch.starterCodeByLang || {});
      if (!langKeys.includes(activeLang) && langKeys.length) activeLang = langKeys[0];
      const starter = (ch.starterCodeByLang || {})[activeLang] || "";
      body.innerHTML = `
        <div class="card">
          <div class="chip-row">${list.map((c, i) => `<button class="chip ${i === activeChallengeIdx ? "active" : ""}" onclick="InterviewModule.selectChallenge(${i})" type="button">${i + 1}. ${escapeHtml(c.title)}</button>`).join("")}</div>
          <div class="section-head"><div class="section-title">${escapeHtml(ch.title)}</div><span class="diff-badge">${escapeHtml(ch.difficulty || "")} • ${escapeHtml(ch.topic || "")}</span></div>
          <p style="font-size:0.82rem;color:var(--text-secondary);">${escapeHtml(ch.problemStatement || "")}</p>
          <div class="sample-box"><div><strong>Input:</strong> ${escapeHtml(ch.sampleInput || "")}</div><div><strong>Expected Output:</strong> ${escapeHtml(ch.sampleOutput || "")}</div></div>
          <div class="chip-row">${langKeys.map(k => `<button class="chip ${k === activeLang ? "active" : ""}" onclick="InterviewModule.setLang('${k}')" type="button">${escapeHtml(k.replace("CompilerLanguage.", ""))}</button>`).join("")}</div>
          <textarea class="code-editor" id="ivCodeBox" style="min-height:190px;" spellcheck="false">${escapeHtml(starter)}</textarea>
          <div style="display:flex;gap:8px;flex-wrap:wrap;">
            <button class="btn btn-primary" id="ivRunBtn" onclick="InterviewModule.runChallenge()" type="button">▶ Execute &amp; Check</button>
            <button class="btn btn-outline" onclick="InterviewModule.loadSolution()" type="button">Show Reference Solution</button>
          </div>
          <div class="output-box" id="ivOutBox" style="display:none;"><div class="output-label">Compiler Result</div><div id="ivOutTxt"></div></div>
        </div>
      `;
    } else {
      const targetTab = tab === "hr" ? "hr" : "technical";
      const filtered = (data.interviewTechnicalHr || []).filter(item =>
        String(item.tab || "technical").toLowerCase().includes(targetTab)
      );
      body.innerHTML = filtered.map((item, idx) =>
        `<div class="card"><div class="section-head"><div style="font-weight:800;font-size:0.88rem;">${idx + 1}. ${escapeHtml(item.question)}</div><span class="diff-badge">${escapeHtml(item.topic || item.difficulty || "")}</span></div>
        <div class="sample-box" style="font-size:0.8rem;color:var(--text-secondary);white-space:pre-wrap;">${escapeHtml(item.modelAnswer || item.answer || "")}</div>
        ${item.keyTakeaway ? `<div class="section-sub"><strong>Key Takeaway:</strong> ${escapeHtml(item.keyTakeaway)}</div>` : ""}
        </div>`
      ).join("");
    }
  }

  return {
    render,
    setTab(t) { tab = t; render(); },
    selectChallenge(i) { activeChallengeIdx = i; render(); },
    setLang(k) { activeLang = k; render(); },
    loadSolution() {
      const ch = data && data.codingChallenges && data.codingChallenges[activeChallengeIdx];
      const box = document.getElementById("ivCodeBox");
      if (!ch || !box) return;
      const sol = (ch.referenceSolutionByLang && ch.referenceSolutionByLang[activeLang]) || Object.values(ch.referenceSolutionByLang || {})[0];
      if (sol) box.value = sol;
    },
    async runChallenge() {
      const ch = data && data.codingChallenges && data.codingChallenges[activeChallengeIdx];
      const box = document.getElementById("ivCodeBox");
      const outBox = document.getElementById("ivOutBox");
      const outTxt = document.getElementById("ivOutTxt");
      const btn = document.getElementById("ivRunBtn");
      if (!ch || !box || !outBox || !outTxt) return;
      outBox.style.display = "block";
      outTxt.textContent = "Executing against sandbox/compiler backend...";
      if (btn) btn.disabled = true;
      const res = await PBrainCompiler.execute(mapLangKey(activeLang), box.value, "");
      if (btn) btn.disabled = false;
      const formatted = PBrainCompiler.formatResult(res);
      const passed = res.success && ch.sampleOutput && res.stdout.trim() === ch.sampleOutput.trim();
      outTxt.textContent = `${formatted}${passed ? "\n\n✓ Exact match with expected output!" : ""}`;
      if (passed) {
        recordActivity(`Solved Interview Challenge: ${ch.title}`);
        if (typeof PBrainProfile !== "undefined" && PBrainProfile.recordPracticeSolved) {
          PBrainProfile.recordPracticeSolved(`iv_${ch.id || activeChallengeIdx}`, ch.title, mapLangKey(activeLang));
        }
      }
    },
    checkApt(qi, oi) {
      const q = data && data.aptitude && data.aptitude[qi];
      const msg = document.getElementById(`apt-msg-${qi}`);
      if (!q || !msg) return;
      if (oi === q.correctIndex) {
        msg.style.color = "#059669";
        msg.textContent = `✓ Correct! ${q.explanation || ""}`;
        recordActivity("Solved Campus Aptitude drill");
        if (typeof PBrainProfile !== "undefined" && PBrainProfile.recordPracticeSolved) {
          PBrainProfile.recordPracticeSolved(`apt_${qi}`, `Campus Aptitude #${qi + 1}`, "dsa");
        }
      } else {
        msg.style.color = "#e11d48";
        msg.textContent = `Incorrect — ${q.explanation || ("Answer: " + q.options[q.correctIndex])}`;
      }
    }
  };
})();

const CareerRoadmapModule = (() => {
  let activePathId = "full_stack";
  let loadedPaths = null;

  function render() {
    if (!loadedPaths) {
      PBrainDataLoader.loadCareerInterview().then(d => {
        if (d && Array.isArray(d.roadmaps) && d.roadmaps.length) {
          loadedPaths = d.roadmaps;
          render();
        }
      }).catch(() => {});
    }
    const roadmaps = loadedPaths || CAREER_ROADMAPS;
    const path = roadmaps.find(p => p.id === activePathId) || roadmaps[0];
    document.getElementById("roadmapPathChips").innerHTML = roadmaps.map(p =>
      `<button class="chip ${p.id === path.id ? "active" : ""}" onclick="CareerRoadmapModule.selectPath('${p.id}')" type="button">${escapeHtml(p.title)}</button>`
    ).join("");

    const allMilestones = (path.stages || []).flatMap(s => s.milestones || []);
    const doneCount = allMilestones.filter(m => (appState.completedMilestones || []).includes(m.id)).length;
    const pct = Math.round((doneCount / Math.max(1, allMilestones.length)) * 100);

    document.getElementById("roadmapSummaryCard").innerHTML = `
      <div class="section-head">
        <div><div class="section-title" style="color:${path.accent || "#2563EB"};">${escapeHtml(path.title)}</div>
        <div class="section-sub">${escapeHtml(path.badge || "")} • ${escapeHtml(path.estimatedWeeks || "")} • ${doneCount}/${allMilestones.length} milestones completed</div></div>
        <span class="diff-badge done">${pct}%</span>
      </div>
      <p style="font-size:0.82rem;color:var(--text-secondary);">${escapeHtml(path.summary || "")}</p>
      <div class="progress-track"><div class="progress-fill" style="width:${pct}%;background:${path.accent || "#2563EB"};"></div></div>
    `;

    document.getElementById("roadmapStagesList").innerHTML = (path.stages || []).map(st => `
      <div class="card">
        <div class="section-head">
          <div><div class="section-title">Stage ${st.stageNumber}: ${escapeHtml(st.title)}</div><div class="section-sub">${escapeHtml(st.subtitle || "")}</div></div>
        </div>
        ${(st.milestones || []).map(m => {
          const done = (appState.completedMilestones || []).includes(m.id);
          const lang = (m.lang || m.compilerLang || "").toLowerCase();
          return `<div class="sample-box" style="display:flex;flex-direction:column;gap:8px;border-left:4px solid ${done ? "#059669" : (path.accent || "#2563EB")};">
            <div class="section-head">
              <div style="font-weight:800;font-size:0.86rem;">${escapeHtml(m.title)}</div>
              <span class="diff-badge ${done ? "done" : ""}">${done ? "✓ Completed" : escapeHtml(m.hours || "")}</span>
            </div>
            <p style="font-size:0.78rem;color:var(--text-secondary);">${escapeHtml(m.summary || "")}</p>
            <div class="chip-row">${(m.skills || []).map(sk => `<span class="diff-badge">${escapeHtml(sk)}</span>`).join("")}</div>
            <div style="display:flex;gap:8px;flex-wrap:wrap;">
              <button class="btn ${done ? "btn-outline" : "btn-emerald"}" onclick="CareerRoadmapModule.toggleMilestone('${m.id}')" type="button">${done ? "Completed ✓" : "Mark Milestone Done"}</button>
              ${m.trackId ? `<button class="btn btn-outline" onclick="openTrackInLearn('${m.trackId}')" type="button">Open Course →</button>` : ""}
              ${lang && COMPILER_TEMPLATES[lang] ? `<button class="btn btn-primary" onclick="openCompilerWithCode('${lang}', COMPILER_TEMPLATES['${lang}'].presets[0].code)" type="button">Practice Code →</button>` : ""}
            </div>
          </div>`;
        }).join("")}
      </div>
    `).join("");
  }

  return {
    render,
    selectPath(id) { activePathId = id; render(); },
    toggleMilestone(id) {
      if (!appState.completedMilestones) appState.completedMilestones = [];
      if (appState.completedMilestones.includes(id)) {
        appState.completedMilestones = appState.completedMilestones.filter(x => x !== id);
        saveAppState();
      } else {
        appState.completedMilestones.push(id);
        const roadmaps = loadedPaths || CAREER_ROADMAPS;
        const mObj = roadmaps.flatMap(p => (p.stages || []).flatMap(s => s.milestones || [])).find(m => m.id === id);
        recordActivity(`Completed roadmap milestone (${id})`, {
          id: `ms_${id}_${Date.now()}`,
          title: `Milestone: ${(mObj && mObj.title) || id}`,
          languageId: "roadmap",
          languageLabel: "Roadmap",
          status: "COMPLETED",
          detail: "Career Roadmap milestone"
        });
      }
      render();
      renderProgressAndProfile();
    }
  };
})();
