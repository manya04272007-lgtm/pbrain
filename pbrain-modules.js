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
// 1. SECURE SERVER-BACKED AI STUDIO (ZERO BROWSER API KEYS / ZERO FAKE REPLIES)
// ============================================================================
const AiStudioModule = (() => {
  const BACKEND_URL_STORAGE = "pbrain_ai_backend_url";
  const REQUEST_TIMEOUT_MS = 45000;
  const MODELS = [
    { id: "gemini-2.5-flash", label: "Gemini 2.5 Flash" },
    { id: "gemini-2.5-pro", label: "Gemini 2.5 Pro" },
    { id: "gemini-2.0-flash", label: "Gemini 2.0 Flash" }
  ];
  const ROLES = [
    { id: "DSA Mentor", roleId: "dsa_mentor" },
    { id: "Code Reviewer", roleId: "code_reviewer" },
    { id: "Interview Coach", roleId: "interview_coach" },
    { id: "CS Tutor", roleId: "cs_tutor" }
  ];

  let model = "gemini-2.5-flash";
  let role = "DSA Mentor";
  let grounding = false;
  let sending = false;
  let statusNotice = "";
  let renderedCodeBlocks = [];

  // Purge any legacy client-side key from older builds
  try {
    if (typeof localStorage !== "undefined") localStorage.removeItem("pbrain_gemini_api_key");
  } catch (_) {}

  function getApprovedAiOrigins() {
    const origins = new Set();
    if (typeof window !== "undefined" && window.PBRAIN_AI_ENDPOINT) {
      try {
        const g = new URL(String(window.PBRAIN_AI_ENDPOINT).trim());
        if (g.protocol === "https:" && !g.username && !g.password) {
          origins.add(g.origin);
        }
      } catch (_) {}
    }
    if (typeof window !== "undefined" && Array.isArray(window.PBRAIN_ALLOWED_AI_ORIGINS)) {
      window.PBRAIN_ALLOWED_AI_ORIGINS.forEach(rawOrigin => {
        try {
          const o = new URL(String(rawOrigin || "").trim());
          if (o.protocol === "https:" && !o.username && !o.password) {
            origins.add(o.origin);
          }
        } catch (_) {}
      });
    }
    return origins;
  }

  function isAllowedBackendUrl(raw) {
    const val = String(raw || "").trim();
    if (!val) return false;
    // Allow strictly same-origin relative /api/ paths (reject protocol-relative //host paths)
    if (val.startsWith("/api/") && !val.startsWith("//") && !val.includes("\\")) {
      return true;
    }
    let u;
    try {
      u = new URL(val);
    } catch (_) {
      return false;
    }
    if (u.protocol !== "https:") return false;
    if (u.username || u.password || u.hash || u.search) return false;
    return getApprovedAiOrigins().has(u.origin);
  }

  function isTrustedAuthBackendUrl(raw) {
    return isAllowedBackendUrl(raw);
  }

  // Purge any unapproved localStorage backend override left over from earlier builds
  try {
    if (typeof localStorage !== "undefined") {
      const storedUrl = (localStorage.getItem(BACKEND_URL_STORAGE) || "").trim();
      if (storedUrl && !isAllowedBackendUrl(storedUrl)) {
        localStorage.removeItem(BACKEND_URL_STORAGE);
      }
    }
  } catch (_) {}

  function getBackendEndpoint() {
    if (typeof window !== "undefined" && window.PBRAIN_AI_ENDPOINT) {
      const globalEp = String(window.PBRAIN_AI_ENDPOINT).trim();
      if (isAllowedBackendUrl(globalEp)) return globalEp;
    }
    try {
      const stored = (localStorage.getItem(BACKEND_URL_STORAGE) || "").trim();
      if (isAllowedBackendUrl(stored)) return stored;
      if (stored) localStorage.removeItem(BACKEND_URL_STORAGE);
    } catch (_) {}
    return "";
  }

  function saveBackendEndpoint() {
    const inp = document.getElementById("aiBackendUrlInput");
    if (!inp) return;
    const val = inp.value.trim();
    if (!val) {
      clearBackendEndpoint();
      return;
    }
    if (!isAllowedBackendUrl(val)) {
      statusNotice = "Rejected: only HTTPS endpoints matching an origin allowlisted in pbrain-config.js (window.PBRAIN_AI_ENDPOINT / PBRAIN_ALLOWED_AI_ORIGINS) are permitted.";
      render();
      return;
    }
    try {
      localStorage.setItem(BACKEND_URL_STORAGE, val);
    } catch (_) {}
    inp.value = "";
    statusNotice = "Approved AI backend proxy endpoint saved.";
    render();
  }

  function clearBackendEndpoint() {
    try { localStorage.removeItem(BACKEND_URL_STORAGE); } catch (_) {}
    statusNotice = "AI backend proxy endpoint disconnected.";
    render();
  }

  function formatInlineMarkdown(escapedLine) {
    return escapedLine
      .replace(/`([^`]+)`/g, '<code class="ai-inline-code">$1</code>')
      .replace(/\*\*([^*]+)\*\*/g, "<strong>$1</strong>");
  }

  function formatProseSegment(segment) {
    const lines = String(segment || "").split(/\r?\n/);
    const out = [];
    let inList = false;

    const closeList = () => {
      if (inList) {
        out.push("</ul>");
        inList = false;
      }
    };

    for (const rawLine of lines) {
      const trimmed = rawLine.trim();
      if (!trimmed) {
        closeList();
        out.push('<div class="ai-md-gap"></div>');
        continue;
      }
      if (/^#{1,3}\s+/.test(trimmed)) {
        closeList();
        const headingText = trimmed.replace(/^#{1,3}\s+/, "");
        out.push(`<div class="ai-md-heading">${formatInlineMarkdown(escapeHtml(headingText))}</div>`);
        continue;
      }
      if (/^[-*]\s+/.test(trimmed)) {
        if (!inList) {
          out.push('<ul class="ai-md-list">');
          inList = true;
        }
        const itemText = trimmed.replace(/^[-*]\s+/, "");
        out.push(`<li>${formatInlineMarkdown(escapeHtml(itemText))}</li>`);
        continue;
      }
      closeList();
      out.push(`<div class="ai-md-line">${formatInlineMarkdown(escapeHtml(rawLine))}</div>`);
    }
    closeList();
    return out.join("");
  }

  function formatAiMarkdown(rawText) {
    const src = String(rawText || "");
    const fenceRe = /```([a-zA-Z0-9_+#.-]*)\r?\n([\s\S]*?)```/g;
    let html = "";
    let lastIdx = 0;
    let match;

    while ((match = fenceRe.exec(src)) !== null) {
      if (match.index > lastIdx) {
        html += formatProseSegment(src.slice(lastIdx, match.index));
      }
      const lang = (match[1] || "code").trim();
      const code = (match[2] || "").replace(/\s+$/, "");
      const blockIdx = renderedCodeBlocks.length;
      renderedCodeBlocks.push(code);
      html += `
        <div class="ai-code-block">
          <div class="ai-code-head">
            <span class="ai-code-lang">${escapeHtml(lang)}</span>
            <button class="ai-code-copy-btn" data-code-idx="${blockIdx}" onclick="AiStudioModule.copyCodeBlock(${blockIdx}, this)" type="button">Copy</button>
          </div>
          <pre class="ai-code-pre"><code>${escapeHtml(code)}</code></pre>
        </div>`;
      lastIdx = fenceRe.lastIndex;
    }

    if (lastIdx < src.length) {
      html += formatProseSegment(src.slice(lastIdx));
    }
    return html || escapeHtml(src);
  }

  function copyCodeBlock(idx, btnEl) {
    const code = renderedCodeBlocks[idx];
    if (code == null) return false;
    try {
      if (typeof navigator !== "undefined" && navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(code).catch(() => {});
      }
    } catch (_) {}
    if (btnEl) {
      const prev = btnEl.textContent;
      btnEl.textContent = "Copied!";
      setTimeout(() => { btnEl.textContent = prev || "Copy"; }, 1400);
    }
    return true;
  }

  async function callBackendProxy(promptText) {
    const endpoint = getBackendEndpoint();
    if (!endpoint || !isTrustedAuthBackendUrl(endpoint)) {
      throw new Error(
        "AI backend proxy is not configured on an approved HTTPS origin. Set window.PBRAIN_AI_ENDPOINT in pbrain-config.js to your deployed Cloudflare Worker URL."
      );
    }

    const fbConfigured = typeof PBrainAuth !== "undefined" && PBrainAuth.isConfigured && PBrainAuth.isConfigured();
    let idToken = "";
    if (fbConfigured && PBrainAuth.getIdToken) {
      idToken = await PBrainAuth.getIdToken(false);
      if (!idToken) {
        throw new Error("Please sign in with your PBrain Firebase account first to use live AI Studio.");
      }
    }

    const roleObj = ROLES.find(r => r.id === role) || ROLES[0];
    const recent = (appState.aiChats || [])
      .slice(-10)
      .filter(m => m.who === "user" || (m.who === "bot" && !m.isError));
    const messages = recent.map(m => ({
      role: m.who === "user" ? "user" : "model",
      text: m.text
    }));
    if (!messages.length || messages[messages.length - 1].role !== "user" || messages[messages.length - 1].text !== promptText) {
      messages.push({ role: "user", text: promptText });
    }

    const payload = {
      model,
      roleId: roleObj.roleId,
      messages,
      grounding: !!grounding
    };

    const sendRequest = async tokenToUse => {
      if (!isTrustedAuthBackendUrl(endpoint)) {
        throw new Error("Blocked sending credentials to unapproved AI backend origin.");
      }
      const controller = typeof AbortController !== "undefined" ? new AbortController() : null;
      const timeoutId = controller ? setTimeout(() => controller.abort(), REQUEST_TIMEOUT_MS) : null;
      const headers = { "Content-Type": "application/json" };
      if (tokenToUse && isTrustedAuthBackendUrl(endpoint)) headers.Authorization = `Bearer ${tokenToUse}`;
      try {
        const resp = await fetch(endpoint, {
          method: "POST",
          headers,
          body: JSON.stringify(payload),
          signal: controller ? controller.signal : undefined
        });
        if (typeof PBrainApiMonitor !== "undefined" && PBrainApiMonitor.recordHttpRequest) {
          PBrainApiMonitor.recordHttpRequest("ai_proxy", {
            failed: !resp.ok,
            status: resp.status,
            label: "ai_chat"
          });
        }
        return resp;
      } catch (err) {
        if (typeof PBrainApiMonitor !== "undefined" && PBrainApiMonitor.recordHttpRequest) {
          PBrainApiMonitor.recordHttpRequest("ai_proxy", {
            failed: true,
            status: 0,
            label: err && err.name === "AbortError" ? "ai_timeout" : "ai_network_error"
          });
        }
        if (err && err.name === "AbortError") {
          throw new Error("AI request timed out after 45 seconds. Check your backend endpoint and try again.");
        }
        throw new Error(`Network error reaching AI backend (${err && err.message ? err.message : "connection failed"}).`);
      } finally {
        if (timeoutId) clearTimeout(timeoutId);
      }
    };

    let res = await sendRequest(idToken);
    if (res.status === 401 && fbConfigured && PBrainAuth.getIdToken) {
      const refreshedToken = await PBrainAuth.getIdToken(true).catch(() => "");
      if (refreshedToken) {
        res = await sendRequest(refreshedToken);
      }
    }

    const data = await res.json().catch(() => ({}));
    if (!res.ok) {
      if (res.status === 429) {
        throw new Error("Rate limit reached (429). Please wait a moment before sending another AI request.");
      }
      if (res.status === 401) {
        throw new Error("Authentication required or expired (401). Please sign in again to continue.");
      }
      const msg = (data && (data.error && (data.error.message || data.error))) || `HTTP ${res.status}`;
      throw new Error(`AI Backend Error (${res.status}): ${msg}`);
    }

    let text = "";
    if (typeof data.reply === "string") text = data.reply;
    else if (typeof data.text === "string") text = data.text;
    else if (data.candidates && data.candidates[0] && data.candidates[0].content && Array.isArray(data.candidates[0].content.parts)) {
      text = data.candidates[0].content.parts.map(p => p.text || "").join("");
    }

    if (!text.trim()) {
      throw new Error("AI backend returned an empty response.");
    }

    const citations = Array.isArray(data.citations) ? data.citations : [];
    const chunks = data.candidates && data.candidates[0] && data.candidates[0].groundingMetadata && data.candidates[0].groundingMetadata.groundingChunks;
    if (!citations.length && Array.isArray(chunks)) {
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
    const endpoint = getBackendEndpoint();
    const isGlobal = !!(typeof window !== "undefined" && window.PBRAIN_AI_ENDPOINT && isAllowedBackendUrl(window.PBRAIN_AI_ENDPOINT));
    const fbConfigured = typeof PBrainAuth !== "undefined" && PBrainAuth.isConfigured && PBrainAuth.isConfigured();
    const fbUser = fbConfigured && PBrainAuth.getCurrentUser ? PBrainAuth.getCurrentUser() : null;
    const authHint = (endpoint && fbConfigured && !fbUser)
      ? " Sign in with your Firebase account to authorize AI requests."
      : "";
    const hasAllowlist = getApprovedAiOrigins().size > 0;
    const unconfiguredDetail = hasAllowlist
      ? "Enter an allowlisted HTTPS Cloudflare Worker URL below, or set window.PBRAIN_AI_ENDPOINT in pbrain-config.js. The Worker URL is a public endpoint (not an API key). GEMINI_API_KEY stays strictly server-side, and Firebase Authentication is required for live requests."
      : "Set window.PBRAIN_AI_ENDPOINT in pbrain-config.js to your deployed Cloudflare Worker HTTPS URL. This URL is a public endpoint, not an API key — GEMINI_API_KEY must stay strictly server-side in Cloudflare Worker secrets, and PBrain never requests API keys in the browser. (The URL input box stays hidden until an approved origin is configured in pbrain-config.js.)";
    box.innerHTML = `
      <div class="section-head">
        <div>
          <div style="font-weight:800;font-size:0.84rem;">${endpoint ? "✓ Approved AI Backend Connected" : "AI Backend Proxy Not Configured"}</div>
          <div class="section-sub">${endpoint
            ? `Routing requests through allowlisted HTTPS endpoint (${escapeHtml(endpoint)}) — credentials and tokens are never sent to untrusted hosts.${authHint}`
            : unconfiguredDetail}</div>
        </div>
        ${endpoint && !isGlobal ? `<button class="btn btn-outline" onclick="AiStudioModule.clearBackendEndpoint()" type="button">Disconnect</button>` : ""}
      </div>
      ${!isGlobal && hasAllowlist ? `
        <div style="display:flex;gap:8px;flex-wrap:wrap;margin-top:8px;">
          <input class="search-input" id="aiBackendUrlInput" type="url" style="flex:1;min-width:200px;" placeholder="Enter allowlisted https:// proxy URL..." />
          <button class="btn btn-primary" onclick="AiStudioModule.saveBackendEndpoint()" type="button">${endpoint ? "Update URL" : "Connect Proxy"}</button>
        </div>` : ""}
      ${statusNotice ? `<div class="section-sub" style="margin-top:6px;color:var(--blue);font-weight:700;">${escapeHtml(statusNotice)}</div>` : ""}
    `;
  }

  function render() {
    renderKeyBox();
    renderedCodeBlocks = [];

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
    const promptInp = document.getElementById("aiPromptInput");
    if (promptInp) {
      promptInp.disabled = sending;
    }

    const hasEndpoint = !!getBackendEndpoint();
    const hasAllowlist = getApprovedAiOrigins().size > 0;
    const msgs = appState.aiChats && appState.aiChats.length ? appState.aiChats : [
      {
        who: "bot",
        text: hasEndpoint
          ? "PBrain AI Studio is connected to your backend proxy! Ask any DSA, Debugging, or System Design question below."
          : (hasAllowlist
              ? "No AI backend proxy is connected yet. Enter an allowlisted Cloudflare Worker HTTPS URL in the status card above or set window.PBRAIN_AI_ENDPOINT in pbrain-config.js (public endpoint, not an API key). PBrain never fabricates AI responses."
              : "No AI backend proxy is configured yet. Set window.PBRAIN_AI_ENDPOINT in pbrain-config.js to your deployed Cloudflare Worker HTTPS URL (a public endpoint, not an API key). GEMINI_API_KEY stays strictly server-side, and PBrain never fabricates AI responses.")
      }
    ];

    const stream = document.getElementById("aiChatStream");
    if (stream) {
      const bubblesHtml = msgs.map(m => {
        const cites = Array.isArray(m.citations) && m.citations.length
          ? `<div class="ai-citations">${m.citations.slice(0, 6).map(c =>
              `<a class="ai-cite-pill" href="${escapeHtml(c.uri)}" target="_blank" rel="noopener noreferrer">${escapeHtml(c.title)} ↗</a>`
            ).join("")}</div>`
          : "";
        const retryHtml = m.isError && m.retryPrompt
          ? `<div class="ai-retry-row"><button class="btn btn-outline" style="min-height:32px;padding:4px 10px;font-size:0.74rem;" onclick="AiStudioModule.retryLast()" type="button">↻ Retry Prompt</button></div>`
          : "";
        const bodyHtml = m.who === "user" ? escapeHtml(m.text) : formatAiMarkdown(m.text);
        return `<div class="ai-msg ${m.who === "user" ? "user" : "bot"}${m.isError ? " error-msg" : ""}">${bodyHtml}${cites}${retryHtml}</div>`;
      }).join("");

      const loadingHtml = sending
        ? `<div class="ai-msg bot ai-typing-indicator" aria-live="polite"><span class="ai-dot"></span><span class="ai-dot"></span><span class="ai-dot"></span><span>Generating response (${escapeHtml(model)})...</span></div>`
        : "";

      stream.innerHTML = bubblesHtml + loadingHtml;
      stream.scrollTop = stream.scrollHeight;
    }
  }

  return {
    render,
    saveBackendEndpoint,
    clearBackendEndpoint,
    getBackendEndpoint,
    isAllowedBackendUrl,
    isTrustedAuthBackendUrl,
    copyCodeBlock,
    formatAiMarkdown,
    setModel(m) { model = m; render(); },
    setRole(r) { role = r; render(); },
    toggleGrounding() { grounding = !grounding; render(); },
    isSending: () => sending,
    async send(overrideText) {
      if (sending) return false;
      const input = document.getElementById("aiPromptInput");
      const text = (overrideText !== undefined ? overrideText : (input ? input.value : "")).trim();
      if (!text) return false;
      if (overrideText === undefined && input) input.value = "";

      if (!getBackendEndpoint()) {
        const hasAllowlist = getApprovedAiOrigins().size > 0;
        statusNotice = hasAllowlist
          ? "Connect an allowlisted Cloudflare Worker HTTPS URL above or set window.PBRAIN_AI_ENDPOINT in pbrain-config.js."
          : "Set window.PBRAIN_AI_ENDPOINT in pbrain-config.js to your Cloudflare Worker HTTPS URL (public endpoint, not an API key).";
        appState.aiChats.push({ who: "user", text });
        appState.aiChats.push({
          who: "bot",
          isError: true,
          retryPrompt: text,
          text: hasAllowlist
            ? "AI backend proxy is not connected yet. Enter an allowlisted Cloudflare Worker HTTPS URL in the status card above or set window.PBRAIN_AI_ENDPOINT in pbrain-config.js. That URL is a public endpoint, not an API key — GEMINI_API_KEY stays strictly server-side, and Firebase Authentication is required for live requests."
            : "AI backend proxy is not configured. Set window.PBRAIN_AI_ENDPOINT in pbrain-config.js to your deployed Cloudflare Worker HTTPS URL. That URL is a public endpoint, not an API key — GEMINI_API_KEY stays strictly server-side, and PBrain never stores API keys in browser code, bypasses auth, or generates fake AI answers."
        });
        if (appState.aiChats.length > 30) appState.aiChats = appState.aiChats.slice(-30);
        saveAppState();
        render();
        return false;
      }

      appState.aiChats.push({ who: "user", text });
      sending = true;
      statusNotice = "";
      render();

      try {
        const reply = await callBackendProxy(text);
        appState.aiChats.push({ who: "bot", text: reply.text, citations: reply.citations });
        if (appState.aiChats.length > 30) appState.aiChats = appState.aiChats.slice(-30);
        recordActivity(`AI Studio (${model}): ${text.slice(0, 32)}`);
        return true;
      } catch (err) {
        appState.aiChats.push({
          who: "bot",
          isError: true,
          retryPrompt: text,
          text: err && err.message ? err.message : "AI request failed."
        });
        saveAppState();
        return false;
      } finally {
        sending = false;
        render();
      }
    },
    async retryLast() {
      if (sending) return false;
      const chats = appState.aiChats || [];
      for (let i = chats.length - 1; i >= 0; i--) {
        if (chats[i].isError && chats[i].retryPrompt) {
          const prompt = chats[i].retryPrompt;
          appState.aiChats.splice(i, 1);
          // Also remove preceding duplicate user message so send() appends cleanly once
          if (i > 0 && appState.aiChats[i - 1] && appState.aiChats[i - 1].who === "user" && appState.aiChats[i - 1].text === prompt) {
            appState.aiChats.splice(i - 1, 1);
          }
          return this.send(prompt);
        }
      }
      return false;
    },
    clear() { appState.aiChats = []; statusNotice = ""; saveAppState(); render(); }
  };
})();

if (typeof window !== "undefined") {
  window.AiStudioModule = AiStudioModule;
  window.openAiWithPrompt = (prompt) => {
    navigateTo("ai-studio");
    AiStudioModule.send(prompt);
  };
}

// ============================================================================
// 2. CATEGORY-BASED QUIZ ZONE (12 Categories • 2,156 Qs) + TECH MCQs (53 Qs)
// ============================================================================
const QuizZoneModule = (() => {
  const DIFF_SECONDS = { EASY: 45, MEDIUM: 60, HARD: 75 };
  const PAGE_SIZE = 25;

  const QUIZ_CATEGORIES = [
    {
      id: "programming_basics",
      name: "Programming Basics",
      icon: "⌘",
      desc: "Variables, control flow, pointers, memory, syntax & core CS fundamentals.",
      fg: "#7DD3FC", bg: "rgba(56, 189, 248, 0.16)", border: "rgba(56, 189, 248, 0.42)", glow: "rgba(56, 189, 248, 0.25)"
    },
    {
      id: "oop_concepts",
      name: "OOP Concepts",
      icon: "◈",
      desc: "Classes, inheritance, polymorphism, encapsulation, abstraction & interfaces.",
      fg: "#A5B4FC", bg: "rgba(129, 140, 248, 0.16)", border: "rgba(129, 140, 248, 0.42)", glow: "rgba(129, 140, 248, 0.25)"
    },
    {
      id: "data_structures",
      name: "Data Structures",
      icon: "⬢",
      desc: "Arrays, strings, linked lists, stacks, queues, trees, heaps, graphs & maps.",
      fg: "#67E8F9", bg: "rgba(34, 211, 238, 0.16)", border: "rgba(34, 211, 238, 0.42)", glow: "rgba(34, 211, 238, 0.24)"
    },
    {
      id: "algorithms",
      name: "Algorithms",
      icon: "∑",
      desc: "Sorting, searching, recursion, DP, greedy, complexity & heuristic search.",
      fg: "#93C5FD", bg: "rgba(59, 130, 246, 0.18)", border: "rgba(96, 165, 250, 0.46)", glow: "rgba(59, 130, 246, 0.28)"
    },
    {
      id: "dbms",
      name: "DBMS",
      icon: "▤",
      desc: "SQL queries, joins, indexing, normalization, transactions, ACID & locking.",
      fg: "#6EE7B7", bg: "rgba(16, 185, 129, 0.16)", border: "rgba(52, 211, 153, 0.42)", glow: "rgba(16, 185, 129, 0.24)"
    },
    {
      id: "operating_systems",
      name: "Operating Systems",
      icon: "⚙",
      desc: "Processes, threads, scheduling, virtual memory, deadlocks & Linux systems.",
      fg: "#FCD34D", bg: "rgba(251, 191, 36, 0.15)", border: "rgba(251, 191, 36, 0.4)", glow: "rgba(251, 191, 36, 0.22)"
    },
    {
      id: "computer_networks",
      name: "Computer Networks",
      icon: "◎",
      desc: "OSI model, TCP/IP, HTTP/HTTPS, DNS, subnetting, ARP, DHCP & routing.",
      fg: "#38BDF8", bg: "rgba(14, 165, 233, 0.16)", border: "rgba(56, 189, 248, 0.44)", glow: "rgba(14, 165, 233, 0.26)"
    },
    {
      id: "cyber_security",
      name: "Cyber Security",
      icon: "🛡",
      desc: "Cryptography, AppSec, OWASP, incident response, identity & hardening.",
      fg: "#FDA4AF", bg: "rgba(251, 113, 133, 0.16)", border: "rgba(251, 113, 133, 0.42)", glow: "rgba(251, 113, 133, 0.24)"
    },
    {
      id: "r_programming",
      name: "R Programming",
      icon: "R",
      desc: "Vectors, data frames, tidyverse, apply family, ggplot2 & statistical R.",
      fg: "#C4B5FD", bg: "rgba(167, 139, 250, 0.16)", border: "rgba(167, 139, 250, 0.42)", glow: "rgba(167, 139, 250, 0.24)"
    },
    {
      id: "web_development",
      name: "Web Development",
      icon: "</>",
      desc: "HTML5 semantics, accessibility, CSS layout, Flexbox, Grid & JavaScript.",
      fg: "#5EEAD4", bg: "rgba(20, 184, 166, 0.16)", border: "rgba(45, 212, 191, 0.42)", glow: "rgba(20, 184, 166, 0.24)"
    },
    {
      id: "data_science",
      name: "Data Science",
      icon: "◫",
      desc: "EDA, probability, hypothesis testing, feature engineering & time series.",
      fg: "#7DD3FC", bg: "rgba(56, 189, 248, 0.18)", border: "rgba(125, 211, 252, 0.44)", glow: "rgba(56, 189, 248, 0.26)"
    },
    {
      id: "machine_learning",
      name: "Machine Learning",
      icon: "✦",
      desc: "Supervised & unsupervised ML, deep learning, transformers, LLMs & RAG.",
      fg: "#F9A8D4", bg: "rgba(244, 114, 182, 0.16)", border: "rgba(244, 114, 182, 0.42)", glow: "rgba(244, 114, 182, 0.24)"
    }
  ];

  const CATEGORY_BY_ID = Object.fromEntries(QUIZ_CATEGORIES.map(c => [c.id, c]));

  const LEGACY_CATEGORY_ALIASES = {
    all: "all",
    programming_basics: "programming_basics",
    c: "programming_basics", lang_c: "programming_basics", sub_c: "programming_basics", c_programming: "programming_basics",
    "c++": "programming_basics", cpp: "programming_basics", lang_cpp: "programming_basics", sub_cpp: "programming_basics",
    java: "programming_basics", lang_java: "programming_basics", sub_java: "programming_basics",
    py: "programming_basics", python: "programming_basics", lang_python: "programming_basics", sub_python: "programming_basics",
    cf: "programming_basics", cs: "programming_basics", computer_fundamentals: "programming_basics",
    oop: "oop_concepts", oop_concepts: "oop_concepts",
    dsa: "data_structures", sub_dsa: "data_structures", data_structures: "data_structures",
    algo: "algorithms", algorithms: "algorithms",
    sql: "dbms", dbms: "dbms", sql_dbms: "dbms",
    os: "operating_systems", sub_os: "operating_systems", operating_systems: "operating_systems",
    linux: "operating_systems", bash: "operating_systems", shell: "operating_systems", sub_linux: "operating_systems",
    cn: "computer_networks", networks: "computer_networks", computer_networks: "computer_networks",
    cyber: "cyber_security", sec: "cyber_security", security: "cyber_security", cyber_security: "cyber_security",
    r: "r_programming", r_prog: "r_programming", r_programming: "r_programming", sub_r: "r_programming",
    web: "web_development", web_development: "web_development",
    html: "web_development", html5: "web_development", css: "web_development", css3: "web_development",
    html_css: "web_development", "html/css": "web_development", lang_html_css: "web_development", sub_html_css: "web_development",
    js: "web_development", javascript: "web_development",
    ds: "data_science", data_science: "data_science",
    ml: "machine_learning", machine_learning: "machine_learning",
    ai: "machine_learning", sub_ai: "machine_learning", artificial_intelligence: "machine_learning"
  };

  function mapQuestionToCategory(q) {
    const cat = String((q && q.category) || "").toUpperCase();
    const topic = String((q && q.topic) || "").toLowerCase();
    const text = String((q && (q.questionText || q.prompt)) || "").toLowerCase();
    const combined = `${topic} ${text}`;

    if (cat === "DBMS" || cat === "SQL") return "dbms";
    if (cat === "R_PROGRAMMING") return "r_programming";
    if (cat === "CYBER_SECURITY") return "cyber_security";
    if (cat === "COMPUTER_NETWORKS") return "computer_networks";
    if (cat === "OPERATING_SYSTEMS" || cat === "LINUX") return "operating_systems";
    if (cat === "HTML" || cat === "CSS" || cat === "JAVASCRIPT") return "web_development";
    if (cat === "DATA_SCIENCE") return "data_science";

    if (cat === "DATA_STRUCTURES") {
      if (/(sort|search|dynamic programming|\bdp\b|complexity|big-?o|greedy|backtrack|dijkstra|shortest path|bellman|kruskal|prim|floyd|topo|bfs|dfs|algorithm|binary search|two pointer|sliding window|divide and conquer|recursion|memoiz|knapsack|lcs)/i.test(topic)) {
        return "algorithms";
      }
      return "data_structures";
    }

    if (cat === "ARTIFICIAL_INTELLIGENCE") {
      if (/(search|heuristic|a\*|minimax|alpha-beta|adversarial|csp|constraint|planning|backtrack|bfs|dfs|uniform cost|greedy|dijkstra)/i.test(topic)) {
        return "algorithms";
      }
      return "machine_learning";
    }

    if (cat === "MACHINE_LEARNING") return "machine_learning";

    if (cat === "COMPUTER_FUNDAMENTALS") {
      if (/(network|tcp|udp|http|dns|osi|ip|subnet|arp|dhcp|nat)/i.test(topic)) return "computer_networks";
      if (/(os|operating|virtual memory|deadlock|scheduling|process|thread|page|cpu|cache)/i.test(topic)) return "operating_systems";
      return "programming_basics";
    }

    if (cat === "C_PROGRAMMING" || cat === "CPP" || cat === "JAVA" || cat === "PYTHON") {
      if (/(oop|object[- ]oriented|class|object|inherit|polymorph|encapsul|abstract|interface|constructor|destructor|virtual|vtable|mro|dunder|magic method|raii|override|overload|diamond|super\(\)|getter|setter|enum|solid|design pattern|s3|s4|r6|method dispatch|value categor)/i.test(topic)) {
        return "oop_concepts";
      }
      if (/(algorithm|sort|search|recursion|recursive|complexity|big-?o|dynamic programming|greedy|backtrack|graph|bfs|dfs|dijkstra)/i.test(topic)) {
        return "algorithms";
      }
      if (/(array|string|linked list|stack|queue|tree|heap|hash|trie|vector|list|tuple|dict|dictionary|set|collection|stl|generic|container|iterator|pointer|slice|slicing|matrix)/i.test(topic)) {
        return "data_structures";
      }
      if (/(polymorphism|inheritance|encapsulation|abstraction|abstract class|interface |virtual function|constructor|destructor|vtable|method overriding|method overloading|\boop\b)/i.test(text)) {
        return "oop_concepts";
      }
      return "programming_basics";
    }

    if (/(sql|dbms|database|acid|normaliz|b\+ tree)/i.test(combined)) return "dbms";
    if (/(tcp|udp|http|dns|osi|network)/i.test(combined)) return "computer_networks";
    if (/(os|process|thread|deadlock|kernel|linux|bash)/i.test(combined)) return "operating_systems";
    if (/(encrypt|cipher|xss|csrf|owasp|security|malware|hash)/i.test(combined)) return "cyber_security";
    if (/(oop|class|inherit|polymorph|encapsul)/i.test(combined)) return "oop_concepts";
    if (/(algorithm|sort|search|dp|complexity)/i.test(combined)) return "algorithms";
    if (/(array|linked list|stack|queue|tree|heap|hash)/i.test(combined)) return "data_structures";
    return "programming_basics";
  }

  let quizData = null;
  let loadError = "";
  let loadPromise = null;
  let categoryCache = new Map(); // question.id -> category id
  let categoryCountsCache = {};

  let bankMode = "quizzone"; // quizzone (12 categories, 2,156 Qs) | techmcq (53 Qs)
  let stage = "dashboard"; // dashboard | category | active | result
  let selectedSubject = "all"; // category id or "all" or techmcq subject id
  let selectedTopic = "All Topics";
  let selectedDiff = "All";
  let searchQuery = "";
  let dashSearchQuery = "";
  let questionLimit = 10;
  let visibleBrowseCount = PAGE_SIZE;
  let revealedQuestionIds = new Set();
  let revealAllAnswers = false;
  let setupNotice = "";

  // Active session snapshot
  let activeBankMode = "quizzone";
  let activeSubjectKey = "all";
  let activeSubjectName = "All Questions";
  let activeTopicFilter = "All Topics";
  let activeDifficulty = "All";
  let questions = [];
  let qIndex = 0;
  let answers = {};
  let timerSec = 0;
  let totalDurationSec = 0;
  let timerHandle = null;
  let timerGeneration = 0;
  let submitConfirmOpen = false;
  let hasSubmittedSession = false;

  // Immutable result snapshot
  let lastResult = null;
  let reviewFilter = "ALL"; // ALL | WRONG | SKIPPED | CORRECT

  function indexCategories(data) {
    categoryCache = new Map();
    const counts = {};
    for (const c of QUIZ_CATEGORIES) counts[c.id] = 0;
    const qs = (data && Array.isArray(data.quizZoneQuestions)) ? data.quizZoneQuestions : [];
    for (const q of qs) {
      const cid = mapQuestionToCategory(q);
      categoryCache.set(q.id, cid);
      counts[cid] = (counts[cid] || 0) + 1;
    }
    categoryCountsCache = counts;
  }

  function getQuestionCategory(q) {
    if (!q) return "programming_basics";
    if (categoryCache.has(q.id)) return categoryCache.get(q.id);
    const cid = mapQuestionToCategory(q);
    categoryCache.set(q.id, cid);
    return cid;
  }

  function stopTimer() {
    timerGeneration++;
    if (timerHandle) {
      clearInterval(timerHandle);
      timerHandle = null;
    }
  }

  function startTimerInterval() {
    stopTimer();
    if (stage !== "active" || hasSubmittedSession || !questions.length || timerSec <= 0) return;
    const gen = ++timerGeneration;
    timerHandle = setInterval(() => {
      if (gen !== timerGeneration || stage !== "active" || hasSubmittedSession) {
        stopTimer();
        return;
      }
      if (submitConfirmOpen) return;
      timerSec = Math.max(0, timerSec - 1);
      updateTimerBadge();
      if (timerSec <= 0) QuizZoneModule.finish(true);
    }, 1000);
  }

  function resumeTimer() {
    if (timerHandle) return;
    if (stage !== "active" || hasSubmittedSession || !questions.length || timerSec <= 0) return;
    startTimerInterval();
  }

  function formatSeconds(sec) {
    const safe = Math.max(0, Math.floor(Number(sec) || 0));
    const m = String(Math.floor(safe / 60)).padStart(2, "0");
    const s = String(safe % 60).padStart(2, "0");
    return `${m}:${s}`;
  }

  function performanceFeedback(pct) {
    if (pct >= 90) return "Outstanding Mastery! Interview-ready command of the concepts.";
    if (pct >= 75) return "Strong Performance! Great accuracy across core and tricky questions.";
    if (pct >= 50) return "Good Effort! Review the missed explanations to sharpen weak areas.";
    return "Needs Practice — Study every detailed solution below and retake the quiz.";
  }

  function scrollViewportTop() {
    const vp = typeof document !== "undefined" ? document.getElementById("mainViewport") : null;
    if (vp) vp.scrollTop = 0;
  }

  function resolveSubjectKey(raw, mode = bankMode) {
    if (!raw) return "all";
    const trimmed = String(raw).trim();
    if (!trimmed || trimmed.toLowerCase() === "all") return "all";
    const lower = trimmed.toLowerCase();
    const norm = lower.replace(/[\s-]+/g, "_");

    if (mode === "techmcq") {
      if (quizData && Array.isArray(quizData.techMcqSubjects)) {
        const hit = quizData.techMcqSubjects.find(s =>
          String(s.id || "").toLowerCase() === lower ||
          String(s.name || s.title || "").toLowerCase() === lower
        );
        if (hit) return hit.id;
      }
      return "all";
    }

    if (CATEGORY_BY_ID[lower]) return lower;
    if (CATEGORY_BY_ID[norm]) return norm;
    if (LEGACY_CATEGORY_ALIASES[lower]) return LEGACY_CATEGORY_ALIASES[lower];
    if (LEGACY_CATEGORY_ALIASES[norm]) return LEGACY_CATEGORY_ALIASES[norm];
    return "all";
  }

  function getCategoryMeta(mode, subjKey) {
    if (mode === "techmcq") {
      if (!subjKey || subjKey === "all") {
        return {
          id: "all",
          name: "All Technical MCQs",
          icon: "◈",
          desc: "Complete preserved Technical MCQ bank across all 10 core subjects."
        };
      }
      const sub = quizData && Array.isArray(quizData.techMcqSubjects)
        ? quizData.techMcqSubjects.find(s => s.id === subjKey)
        : null;
      return {
        id: subjKey,
        name: (sub && (sub.name || sub.title)) || subjKey,
        icon: "◈",
        desc: "Technical MCQ subject bank with instant answer explanations."
      };
    }
    if (!subjKey || subjKey === "all") {
      return {
        id: "all",
        name: "All Questions",
        icon: "∞",
        desc: "Every verified MCQ across all 12 categories in one searchable bank."
      };
    }
    return CATEGORY_BY_ID[subjKey] || CATEGORY_BY_ID.programming_basics;
  }

  function getSubjectDisplayName(data, mode, subjKey) {
    return getCategoryMeta(mode, subjKey).name;
  }

  function matchesSearch(q, rawQuery) {
    const query = String(rawQuery || "").trim().toLowerCase();
    if (!query) return true;
    const catMeta = CATEGORY_BY_ID[getQuestionCategory(q)];
    const haystack = [
      q.questionText || q.prompt || "",
      q.topic || "",
      q.codeSnippet || "",
      q.category || "",
      catMeta ? catMeta.name : "",
      ...(Array.isArray(q.options) ? q.options : [])
    ].join(" ").toLowerCase();
    return haystack.includes(query);
  }

  function getMatchingPool(data, mode = bankMode, subjKey = selectedSubject, _topic = selectedTopic, diff = selectedDiff, query = searchQuery) {
    if (!data) return [];
    const rawPool = mode === "quizzone" ? (data.quizZoneQuestions || []) : (data.techMcqQuestions || []);
    return rawPool.filter(q => {
      const subOk = subjKey === "all" || (mode === "quizzone" ? getQuestionCategory(q) === subjKey : q.subjectId === subjKey);
      const diffOk = !diff || diff === "All" || String(q.difficulty || "").toUpperCase() === String(diff).toUpperCase();
      const searchOk = matchesSearch(q, query);
      return subOk && diffOk && searchOk;
    });
  }

  function computeCountChoices(maxCount) {
    if (maxCount <= 0) return [];
    const base = [5, 10, 15, 20, 30].filter(n => n <= maxCount);
    const combined = [...new Set([...base, maxCount])].sort((a, b) => a - b);
    return combined.length > 5 ? [...combined.slice(0, 4), maxCount] : combined;
  }

  function normalizeQuestionLimit(maxCount) {
    if (maxCount <= 0) return 0;
    if (questionLimit <= 0) return Math.min(10, maxCount);
    return Math.min(questionLimit, maxCount);
  }

  async function ensureLoaded() {
    if (quizData) return quizData;
    if (loadPromise) return loadPromise;
    loadPromise = PBrainDataLoader.loadQuizzes()
      .then(data => {
        quizData = data;
        indexCategories(data);
        loadError = "";
        return data;
      })
      .catch(e => {
        loadError = e && e.message ? e.message : "Failed to load quiz dataset.";
        return null;
      })
      .finally(() => {
        loadPromise = null;
      });
    return loadPromise;
  }

  function updateTimerBadge() {
    const badge = document.getElementById("qzTimerBadge");
    if (!badge) return;
    badge.textContent = `⏱ ${formatSeconds(timerSec)}`;
    badge.classList.remove("warn", "urgent");
    if (timerSec <= 15) badge.classList.add("urgent");
    else if (timerSec <= 60) badge.classList.add("warn");
  }

  function renderCategoryGrid() {
    const gridEl = document.getElementById("qzCategoryGrid");
    if (!gridEl) return;
    if (!quizData) {
      gridEl.innerHTML = `<div class="qz-panel">${escapeHtml(loadError || "Loading quiz categories and question banks...")}</div>`;
      return;
    }

    const q = dashSearchQuery.trim().toLowerCase();

    if (bankMode === "techmcq") {
      const subs = quizData.techMcqSubjects || [];
      const qs = quizData.techMcqQuestions || [];
      const filteredSubs = q
        ? subs.filter(s => `${s.name || s.title || s.id}`.toLowerCase().includes(q))
        : subs;
      const allCard = `<button class="qz-cat-card qz-cat-all" onclick="QuizZoneModule.openCategory('all')" type="button">
        <div class="qz-cat-all-left">
          <span class="qz-cat-icon" style="--cat-bg:rgba(56,189,248,0.2);--cat-border:rgba(125,211,252,0.5);--cat-fg:#E0F2FE;">∞</span>
          <div>
            <div class="qz-cat-title">All Technical MCQs</div>
            <div class="qz-cat-desc">Browse and practice all ${qs.length} preserved Technical MCQ questions.</div>
          </div>
        </div>
        <span class="qz-cat-count">${qs.length} Qs →</span>
      </button>`;
      gridEl.innerHTML = allCard + filteredSubs.map(s => {
        const count = qs.filter(item => item.subjectId === s.id).length;
        return `<button class="qz-cat-card" onclick="QuizZoneModule.openCategory('${escapeHtml(s.id)}')" type="button" style="--cat-fg:#7DD3FC;--cat-bg:rgba(56,189,248,0.16);--cat-border:rgba(56,189,248,0.38);--cat-glow:rgba(56,189,248,0.22);">
          <div class="qz-cat-card-top">
            <span class="qz-cat-icon">◈</span>
            <span class="qz-cat-count">${count} Qs</span>
          </div>
          <div class="qz-cat-title">${escapeHtml(s.name || s.title || s.id)}</div>
          <div class="qz-cat-desc">Browse MCQs, search keywords &amp; launch a quick quiz.</div>
          <div class="qz-cat-footer"><span>Explore MCQs</span><span>→</span></div>
        </button>`;
      }).join("");
      return;
    }

    const totalQs = (quizData.quizZoneQuestions || []).length;
    const filteredCats = q
      ? QUIZ_CATEGORIES.filter(c => `${c.name} ${c.desc}`.toLowerCase().includes(q))
      : QUIZ_CATEGORIES;

    const allCard = `<button class="qz-cat-card qz-cat-all" onclick="QuizZoneModule.openCategory('all')" type="button">
      <div class="qz-cat-all-left">
        <span class="qz-cat-icon" style="--cat-bg:rgba(56,189,248,0.24);--cat-border:rgba(125,211,252,0.52);--cat-fg:#FFFFFF;">∞</span>
        <div>
          <div class="qz-cat-title">All Questions</div>
          <div class="qz-cat-desc">Search, filter by difficulty, and quiz across every category combined (${totalQs.toLocaleString()} unique MCQs).</div>
        </div>
      </div>
      <span class="qz-cat-count">${totalQs.toLocaleString()} Qs →</span>
    </button>`;

    const catCards = filteredCats.map(c => {
      const count = categoryCountsCache[c.id] || 0;
      return `<button class="qz-cat-card" onclick="QuizZoneModule.openCategory('${c.id}')" type="button"
        style="--cat-fg:${c.fg};--cat-bg:${c.bg};--cat-border:${c.border};--cat-glow:${c.glow};">
        <div class="qz-cat-card-top">
          <span class="qz-cat-icon">${escapeHtml(c.icon)}</span>
          <span class="qz-cat-count">${count} Qs</span>
        </div>
        <div class="qz-cat-title">${escapeHtml(c.name)}</div>
        <div class="qz-cat-desc">${escapeHtml(c.desc)}</div>
        <div class="qz-cat-footer"><span>Open Questions</span><span>→</span></div>
      </button>`;
    }).join("");

    gridEl.innerHTML = (filteredCats.length || !q)
      ? catCards + allCard
      : `<div class="qz-panel" style="grid-column:1/-1;">
          <div class="qz-section-title">No matching category name</div>
          <div class="qz-section-sub">Press Enter or tap below to search all ${totalQs.toLocaleString()} questions for "${escapeHtml(dashSearchQuery)}".</div>
          <div><button class="qz-start-btn" onclick="QuizZoneModule.openAllWithSearch()" type="button">Search All Questions</button></div>
        </div>`;
  }

  function renderQuestionBrowser(matchingPool) {
    const listEl = document.getElementById("qzQuestionList");
    const metaEl = document.getElementById("qzQuestionCountMeta");
    const moreWrap = document.getElementById("qzLoadMoreWrap");
    const moreBtn = document.getElementById("qzShowMoreBtn");
    const toggleAllBtn = document.getElementById("qzToggleAnswersBtn");
    if (!listEl) return;

    if (toggleAllBtn) toggleAllBtn.textContent = revealAllAnswers ? "Hide Answers" : "Show Answers";

    if (!quizData) {
      if (metaEl) metaEl.textContent = loadError || "Loading questions...";
      listEl.innerHTML = `<div class="qz-panel">${escapeHtml(loadError || "Loading MCQ bank...")}</div>`;
      if (moreWrap) moreWrap.style.display = "none";
      return;
    }

    const total = matchingPool.length;
    const shown = Math.min(total, visibleBrowseCount);
    if (metaEl) {
      metaEl.textContent = total === 0
        ? "0 matching questions"
        : `Showing ${shown} of ${total} matching question${total === 1 ? "" : "s"}`;
    }

    if (!total) {
      listEl.innerHTML = `<div class="qz-empty-notice">
        <div>
          <div style="font-weight:800;font-size:0.88rem;">No matching questions found</div>
          <div style="font-size:0.8rem;opacity:0.9;margin-top:2px;">Try clearing your search or choosing "All" difficulty.</div>
        </div>
        <button class="qz-ghost-btn" onclick="QuizZoneModule.resetFilters()" type="button">Reset Filters</button>
      </div>`;
      if (moreWrap) moreWrap.style.display = "none";
      return;
    }

    listEl.innerHTML = matchingPool.slice(0, shown).map((q, idx) => {
      const isRevealed = revealAllAnswers || revealedQuestionIds.has(q.id);
      const diffRaw = String(q.difficulty || "MEDIUM").toUpperCase();
      const diffCls = diffRaw === "EASY" ? "easy" : (diffRaw === "HARD" ? "hard" : "medium");
      const diffText = diffRaw.charAt(0) + diffRaw.slice(1).toLowerCase();
      const catMeta = bankMode === "quizzone" ? CATEGORY_BY_ID[getQuestionCategory(q)] : null;
      const opts = Array.isArray(q.options) ? q.options : [];

      return `<article class="qz-browse-card">
        <div class="qz-browse-head">
          <div class="qz-browse-tags">
            <span class="qz-qtag">Q${idx + 1}</span>
            <span class="qz-mini-pill ${diffCls}">${diffText}</span>
            ${selectedSubject === "all" && catMeta ? `<span class="qz-mini-pill cat">${escapeHtml(catMeta.name)}</span>` : ""}
            ${q.topic ? `<span class="qz-mini-pill">${escapeHtml(q.topic)}</span>` : ""}
          </div>
          <button class="qz-reveal-btn" onclick="QuizZoneModule.toggleRevealQuestion('${escapeHtml(String(q.id))}')" type="button">${isRevealed ? "Hide Answer" : "Show Answer"}</button>
        </div>
        <div class="qz-browse-prompt">${escapeHtml(q.questionText || q.prompt || "")}</div>
        ${q.codeSnippet ? `<pre class="code-pre qz-code-pre">${escapeHtml(q.codeSnippet)}</pre>` : ""}
        <div class="qz-browse-opts">
          ${opts.map((opt, oi) => {
            const isRight = isRevealed && oi === q.correctIndex;
            return `<div class="qz-browse-opt ${isRight ? "correct" : ""}">
              <span class="qz-browse-opt-letter">${String.fromCharCode(65 + oi)}.</span>
              <span>${escapeHtml(opt)}${isRight ? " ✓" : ""}</span>
            </div>`;
          }).join("")}
        </div>
        ${isRevealed ? `<div class="qz-explain-box">
          <strong>Answer: ${String.fromCharCode(65 + q.correctIndex)}. ${escapeHtml(opts[q.correctIndex] || "")}</strong>
          ${q.explanation ? `<div style="margin-top:4px;">${escapeHtml(q.explanation)}</div>` : ""}
        </div>` : ""}
      </article>`;
    }).join("");

    if (moreWrap && moreBtn) {
      if (shown < total) {
        moreWrap.style.display = "flex";
        moreBtn.textContent = `Load More (${total - shown} remaining)`;
      } else {
        moreWrap.style.display = "none";
      }
    }
  }

  function render() {
    if (!quizData && !loadError) {
      ensureLoaded().then(() => render());
    }

    if (quizData && selectedSubject !== "all") {
      selectedSubject = resolveSubjectKey(selectedSubject, bankMode);
    }

    const qzCount = quizData ? (quizData.quizZoneQuestions || []).length : 2156;
    const tmCount = quizData ? (quizData.techMcqQuestions || []).length : 53;
    const hist = (typeof appState !== "undefined" && Array.isArray(appState.quizHistory)) ? appState.quizHistory : [];

    // Update hero stats
    const statTotal = document.getElementById("qzStatTotal");
    if (statTotal) statTotal.textContent = (bankMode === "quizzone" ? qzCount : tmCount).toLocaleString();
    const statAttempts = document.getElementById("qzStatAttempts");
    if (statAttempts) statAttempts.textContent = String(hist.length);
    const allCtaCount = document.getElementById("qzAllCtaCount");
    if (allCtaCount) allCtaCount.textContent = (bankMode === "quizzone" ? qzCount : tmCount).toLocaleString();
    const techBtn = document.getElementById("qzTechBankToggle");
    if (techBtn) {
      techBtn.textContent = bankMode === "techmcq" ? "← 12 Categories" : `Tech MCQs (${tmCount})`;
      techBtn.classList.toggle("active", bankMode === "techmcq");
    }
    const backBankBtn = document.getElementById("qzBackToMainBank");
    if (backBankBtn) backBankBtn.style.display = bankMode === "techmcq" ? "inline-flex" : "none";
    const gridHeading = document.getElementById("qzGridHeading");
    if (gridHeading) gridHeading.textContent = bankMode === "techmcq" ? "Technical MCQ Subjects" : "Quiz Categories";
    const gridSub = document.getElementById("qzGridSub");
    if (gridSub) gridSub.textContent = bankMode === "techmcq"
      ? `Preserved secondary bank across 10 subjects (${tmCount} MCQs)`
      : "Select any category to browse its MCQ bank and start a quiz";

    const dashInput = document.getElementById("qzDashSearch");
    if (dashInput && dashInput.value !== dashSearchQuery) dashInput.value = dashSearchQuery;
    const dashClear = document.getElementById("qzDashSearchClear");
    if (dashClear) dashClear.style.display = dashSearchQuery ? "inline-flex" : "none";

    // Sync top bar metadata
    const topTitleEl = document.getElementById("topBarTitle");
    const topSubEl = document.getElementById("topBarSubtitle");
    if (typeof appState !== "undefined" && appState.currentPage === "quiz-zone") {
      const catMeta = getCategoryMeta(bankMode, selectedSubject);
      if (stage === "active") {
        if (topTitleEl) topTitleEl.textContent = activeSubjectName;
        if (topSubEl) topSubEl.textContent = questions.length ? `Question ${qIndex + 1} of ${questions.length}` : "Active Quiz";
      } else if (stage === "result") {
        if (topTitleEl) topTitleEl.textContent = "Quiz Results & Review";
        if (topSubEl) topSubEl.textContent = lastResult ? `${lastResult.subject} Score Summary` : "Score Summary";
      } else if (stage === "category") {
        if (topTitleEl) topTitleEl.textContent = catMeta.name;
        if (topSubEl) topSubEl.textContent = "Browse MCQs, filter by difficulty & start a quiz";
      } else {
        if (topTitleEl) topTitleEl.textContent = "PBrain Quiz Zone";
        if (topSubEl) topSubEl.textContent = bankMode === "techmcq"
          ? `Technical MCQs • ${tmCount} Questions`
          : `12 Categories • ${qzCount.toLocaleString()} Verified MCQs`;
      }
    }

    // View visibility
    const hub = document.getElementById("qzHubView");
    const catView = document.getElementById("qzCategoryView");
    const act = document.getElementById("qzActiveView");
    const res = document.getElementById("qzResultView");
    if (hub) hub.style.display = stage === "dashboard" ? "flex" : "none";
    if (catView) catView.style.display = stage === "category" ? "flex" : "none";
    if (act) act.style.display = stage === "active" ? "flex" : "none";
    if (res) res.style.display = stage === "result" ? "flex" : "none";

    const isQuizZoneVisible = (typeof appState === "undefined" || !appState.currentPage || appState.currentPage === "quiz-zone");
    if (isQuizZoneVisible && stage === "active" && !hasSubmittedSession && timerSec > 0) {
      resumeTimer();
    }

    if (stage === "dashboard") {
      renderCategoryGrid();
    }

    // History card on dashboard
    const histEl = document.getElementById("qzHistoryList");
    const histCountEl = document.getElementById("qzHistoryCount");
    if (histCountEl) histCountEl.textContent = `${hist.length} Attempt${hist.length === 1 ? "" : "s"}`;
    if (histEl) {
      histEl.innerHTML = hist.length
        ? hist.slice(0, 8).map(h => {
          const detailParts = [`${h.score}/${h.total}`];
          if (typeof h.wrong === "number" && typeof h.skipped === "number") {
            detailParts.push(`${h.wrong} wrong • ${h.skipped} skipped`);
          }
          if (h.timedOut) detailParts.push("Timed out");
          return `<div class="qz-history-row">
            <div>
              <div style="font-weight:800;">${escapeHtml(h.subject)}</div>
              <div class="qz-history-row-sub">${escapeHtml(detailParts.join(" • "))}</div>
            </div>
            <span class="qz-score-pill ${h.pct >= 50 ? "pass" : ""}">${h.pct}%</span>
          </div>`;
        }).join("")
        : `<div class="qz-section-sub">No completed quizzes yet. Pick any category above to get started!</div>`;
    }

    // Category View rendering
    if (stage === "category") {
      const catMeta = getCategoryMeta(bankMode, selectedSubject);
      const basePool = quizData ? getMatchingPool(quizData, bankMode, selectedSubject, "All Topics", "All", "") : [];
      const matchingPool = quizData ? getMatchingPool(quizData, bankMode, selectedSubject, "All Topics", selectedDiff, searchQuery) : [];
      const availableCount = matchingPool.length;
      const effectiveLimit = quizData ? normalizeQuestionLimit(availableCount) : questionLimit;

      const iconEl = document.getElementById("qzCatBannerIcon");
      if (iconEl) iconEl.textContent = catMeta.icon;
      const titleEl = document.getElementById("qzCatBannerTitle");
      if (titleEl) titleEl.textContent = catMeta.name;
      const descEl = document.getElementById("qzCatBannerDesc");
      if (descEl) descEl.textContent = catMeta.desc;
      const badgeEl = document.getElementById("qzCatBannerCount");
      if (badgeEl) badgeEl.textContent = `${basePool.length.toLocaleString()} Qs`;

      const searchInput = document.getElementById("qzSearchInput");
      if (searchInput && searchInput.value !== searchQuery) searchInput.value = searchQuery;
      const searchClear = document.getElementById("qzSearchClear");
      if (searchClear) searchClear.style.display = searchQuery ? "inline-flex" : "none";

      const diffEl = document.getElementById("qzDiffChips");
      if (diffEl) {
        diffEl.innerHTML = ["All", "EASY", "MEDIUM", "HARD"].map(d => {
          const diffCount = quizData ? getMatchingPool(quizData, bankMode, selectedSubject, "All Topics", d, searchQuery).length : null;
          const label = d === "All" ? "All" : (d.charAt(0) + d.slice(1).toLowerCase());
          const suffix = diffCount !== null ? ` (${diffCount})` : "";
          return `<button class="qz-chip ${selectedDiff === d ? "active" : ""}" onclick="QuizZoneModule.setDiff('${d}')" type="button">${label}${suffix}</button>`;
        }).join("");
      }

      const countEl = document.getElementById("qzCountChips");
      if (countEl) {
        if (!quizData) {
          countEl.innerHTML = `<span class="qz-section-sub">Loading available questions...</span>`;
        } else if (availableCount === 0) {
          countEl.innerHTML = `<span class="qz-section-sub" style="color:#FDA4AF;font-weight:700;">0 matching questions</span>`;
        } else {
          const choices = computeCountChoices(availableCount);
          countEl.innerHTML = choices.map(n =>
            `<button class="qz-chip ${effectiveLimit === n ? "active" : ""}" onclick="QuizZoneModule.setLimit(${n})" type="button">${n} ${n === 1 ? "Q" : "Qs"}</button>`
          ).join("");
        }
      }

      const selLabel = document.getElementById("qzSelectedLabel");
      const diffLabel = selectedDiff === "All" ? "All Levels" : (selectedDiff.charAt(0) + selectedDiff.slice(1).toLowerCase());
      if (selLabel) {
        if (!quizData) selLabel.textContent = loadError || "Loading question bank...";
        else if (availableCount === 0) selLabel.textContent = `${catMeta.name} • ${diffLabel} • 0 matching questions`;
        else selLabel.textContent = `${catMeta.name} • ${diffLabel}${searchQuery ? ` • "${searchQuery}"` : ""} • Ready to quiz ${effectiveLimit} of ${availableCount} matching Q${availableCount === 1 ? "" : "s"}`;
      }

      const startBtn = document.getElementById("qzStartBtn");
      if (startBtn) {
        const canStart = !!quizData && availableCount > 0 && effectiveLimit > 0;
        startBtn.disabled = !canStart;
        startBtn.textContent = !quizData
          ? (loadError ? "Unavailable" : "Loading...")
          : canStart
            ? `▶ Start Quiz (${effectiveLimit})`
            : "No Matching Questions";
      }

      const noticeEl = document.getElementById("qzSetupNotice");
      if (noticeEl) {
        if (setupNotice) {
          noticeEl.style.display = "flex";
          noticeEl.className = "qz-empty-notice";
          noticeEl.innerHTML = `<div style="flex:1;">${escapeHtml(setupNotice)}</div>
            <button class="qz-ghost-btn" onclick="QuizZoneModule.resetFilters()" type="button">Reset Filters</button>`;
        } else {
          noticeEl.style.display = "none";
          noticeEl.innerHTML = "";
        }
      }

      renderQuestionBrowser(matchingPool);
    }

    // Active Timed Quiz view
    if (stage === "active" && questions[qIndex]) {
      const q = questions[qIndex];
      const answeredCount = questions.reduce((acc, item) => {
        const val = answers[item.id];
        return (typeof val === "number" && val >= 0 && val < (item.options || []).length) ? acc + 1 : acc;
      }, 0);
      const unansweredCount = questions.length - answeredCount;
      const counterEl = document.getElementById("qzCounter");
      if (counterEl) counterEl.textContent = `Question ${qIndex + 1} of ${questions.length}`;
      const ansMetaEl = document.getElementById("qzAnsweredMeta");
      if (ansMetaEl) ansMetaEl.textContent = `${answeredCount} of ${questions.length} answered • ${unansweredCount} remaining`;
      const diffBadge = document.getElementById("qzDiffBadge");
      if (diffBadge) {
        const rawDiff = String(q.difficulty || "MIXED").toUpperCase();
        diffBadge.textContent = rawDiff.charAt(0) + rawDiff.slice(1).toLowerCase();
      }
      updateTimerBadge();
      const progEl = document.getElementById("qzProgress");
      if (progEl) progEl.style.width = `${((qIndex + 1) / questions.length) * 100}%`;

      const paletteEl = document.getElementById("qzPalette");
      if (paletteEl) {
        paletteEl.innerHTML = questions.map((item, idx) => {
          const isCur = idx === qIndex;
          const picked = answers[item.id];
          const isAns = typeof picked === "number" && picked >= 0 && picked < (item.options || []).length;
          const cls = isCur ? "current" : (isAns ? (picked === item.correctIndex ? "correct" : "wrong") : "");
          return `<button class="qz-dot ${cls}" onclick="QuizZoneModule.jumpTo(${idx})" type="button" aria-label="Go to question ${idx + 1}${isAns ? ", answered" : ", unanswered"}">${idx + 1}</button>`;
        }).join("");
      }

      const topicPill = document.getElementById("qzTopicPill");
      if (topicPill) {
        if (q.topic) {
          topicPill.style.display = "inline-flex";
          topicPill.textContent = q.topic;
        } else {
          topicPill.style.display = "none";
        }
      }
      const qTag = document.getElementById("qzQuestionTag");
      if (qTag) qTag.textContent = `Q${qIndex + 1}`;
      const qTextEl = document.getElementById("qzQuestionText");
      if (qTextEl) qTextEl.textContent = q.questionText || q.prompt || "";
      const codeEl = document.getElementById("qzCodeSnippet");
      if (codeEl) {
        codeEl.style.display = q.codeSnippet ? "block" : "none";
        codeEl.textContent = q.codeSnippet || "";
      }
      const chosenIdx = answers[q.id];
      const isAnsweredNow = Number.isInteger(chosenIdx) && chosenIdx >= 0 && chosenIdx < (q.options || []).length;
      const isCorrectNow = isAnsweredNow && chosenIdx === q.correctIndex;
      const optsEl = document.getElementById("qzOptionsBox");
      if (optsEl) {
        optsEl.innerHTML = (q.options || []).map((o, idx) => {
          const selected = chosenIdx === idx;
          const isRight = idx === q.correctIndex;
          let stateCls = "";
          if (isAnsweredNow) {
            if (isRight) stateCls = "correct";
            else if (selected) stateCls = "wrong";
          } else if (selected) {
            stateCls = "selected";
          }
          const badge = isAnsweredNow && isRight ? " ✓" : (isAnsweredNow && selected && !isRight ? " ✕" : "");
          return `<button class="qz-option ${stateCls}" onclick="QuizZoneModule.choose(${idx})" type="button" aria-pressed="${selected}"${isAnsweredNow ? " disabled" : ""}>
            <span class="qz-option-letter">${String.fromCharCode(65 + idx)}</span>
            <span class="qz-option-text">${escapeHtml(o)}${badge}</span>
          </button>`;
        }).join("");
      }
      const fbEl = document.getElementById("qzFeedbackBox");
      if (fbEl) {
        if (!isAnsweredNow) {
          fbEl.style.display = "none";
          fbEl.className = "qz-feedback-card";
          fbEl.innerHTML = "";
        } else if (isCorrectNow) {
          fbEl.style.display = "flex";
          fbEl.className = "qz-feedback-card correct";
          fbEl.innerHTML = `<div class="qz-feedback-title">✓ Correct Answer</div>${q.explanation ? `<div>${escapeHtml(q.explanation)}</div>` : ""}`;
        } else {
          const correctLetter = String.fromCharCode(65 + q.correctIndex);
          const correctText = (q.options || [])[q.correctIndex] || "";
          fbEl.style.display = "flex";
          fbEl.className = "qz-feedback-card wrong";
          fbEl.innerHTML = `
            <div class="qz-feedback-title">✕ Incorrect</div>
            <div><strong>Correct Answer:</strong> ${correctLetter}. ${escapeHtml(correctText)}</div>
            ${q.explanation ? `<div><strong>Explanation:</strong> ${escapeHtml(q.explanation)}</div>` : ""}
          `;
        }
      }

      const prevBtn = document.getElementById("qzPrevBtn");
      if (prevBtn) prevBtn.disabled = qIndex <= 0;
      const nextBtn = document.getElementById("qzNextBtn");
      if (nextBtn) nextBtn.disabled = qIndex >= questions.length - 1;
      const submitBtn = document.getElementById("qzSubmitBtn");
      if (submitBtn) {
        submitBtn.className = `qz-start-btn ${qIndex === questions.length - 1 ? "emerald" : ""}`;
        submitBtn.textContent = "Submit Quiz";
      }

      const confirmEl = document.getElementById("qzSubmitConfirmBox");
      if (confirmEl) {
        if (submitConfirmOpen) {
          confirmEl.style.display = "flex";
          const note = unansweredCount > 0
            ? `${unansweredCount} question${unansweredCount === 1 ? " is" : "s are"} unanswered (scored as 0).`
            : "All questions answered! Ready to submit and review solutions?";
          confirmEl.innerHTML = `
            <div style="flex:1;min-width:190px;">
              <div style="font-weight:800;font-size:0.88rem;">Confirm Quiz Submission</div>
              <div style="font-size:0.79rem;margin-top:2px;">Answered ${answeredCount}/${questions.length}. ${escapeHtml(note)}</div>
            </div>
            <div style="display:flex;gap:8px;flex-wrap:wrap;">
              <button class="qz-ghost-btn" onclick="QuizZoneModule.cancelSubmit()" type="button">Keep Reviewing</button>
              <button class="qz-start-btn" onclick="QuizZoneModule.confirmSubmit()" type="button">Confirm Submit</button>
            </div>
          `;
        } else {
          confirmEl.style.display = "none";
          confirmEl.innerHTML = "";
        }
      }
    }

    // Result & Review view
    if (stage === "result" && lastResult) {
      const r = lastResult;
      const resTitle = document.getElementById("qzResultTitle");
      if (resTitle) resTitle.textContent = `${r.subject} Results`;
      const resScore = document.getElementById("qzResultScore");
      if (resScore) {
        const diffText = r.difficulty === "All" ? "All Levels" : r.difficulty;
        resScore.textContent = `${r.score} / ${r.total} (${r.pct}%) • ${diffText} • Time ${formatSeconds(r.timeTakenSec)}`;
      }
      const bannerEl = document.getElementById("qzResultBanner");
      if (bannerEl) {
        bannerEl.style.display = "flex";
        bannerEl.className = "qz-result-banner";
        const tone = r.pct >= 75 ? "emerald" : (r.pct >= 50 ? "blue" : "rose");
        bannerEl.setAttribute("data-tone", tone);
        bannerEl.innerHTML = `
          ${r.timedOut ? `<div class="qz-timeout-note">⏱ Time expired — your quiz was submitted automatically once.</div>` : ""}
          ${r.skipped > 0 ? `<div style="font-size:0.78rem;font-weight:700;color:#FDE68A;">Unanswered / Skipped: ${r.skipped}</div>` : ""}
          <div style="font-weight:700;font-size:0.86rem;">${escapeHtml(r.feedback)}</div>
        `;
      }
      const statsEl = document.getElementById("qzResultStats");
      if (statsEl) {
        statsEl.innerHTML = `
          <div class="qz-stat-pill purple"><strong>${r.total}</strong><span>Total</span></div>
          <div class="qz-stat-pill green"><strong>${r.correct}</strong><span>Correct</span></div>
          <div class="qz-stat-pill rose"><strong>${r.wrong}</strong><span>Wrong</span></div>
          <div class="qz-stat-pill blue"><strong>${r.score}/${r.total}</strong><span>Score</span></div>
        `;
      }
      const filtersEl = document.getElementById("qzReviewFilters");
      if (filtersEl) {
        const filterDefs = [
          ["ALL", `All (${r.reviews.length})`],
          ["WRONG", `Wrong (${r.wrong})`],
          ["SKIPPED", `Skipped (${r.skipped})`],
          ["CORRECT", `Correct (${r.correct})`]
        ];
        filtersEl.innerHTML = filterDefs.map(([key, label]) =>
          `<button class="qz-chip ${reviewFilter === key ? "active" : ""}" onclick="QuizZoneModule.setReviewFilter('${key}')" type="button">${label}</button>`
        ).join("");
      }
      const reviewEl = document.getElementById("qzReviewList");
      if (reviewEl) {
        const filtered = r.reviews.filter(item => reviewFilter === "ALL" ? true : item.status === reviewFilter);
        if (!filtered.length) {
          reviewEl.innerHTML = `<div class="qz-panel"><span class="qz-section-sub">No questions in this filter.</span></div>`;
        } else {
          reviewEl.innerHTML = filtered.map(item => {
            const badgeCls = item.status === "CORRECT" ? "correct" : (item.status === "SKIPPED" ? "skipped" : "wrong");
            const badgeTxt = item.status === "CORRECT" ? "Correct" : (item.status === "SKIPPED" ? "Skipped" : "Wrong");
            const optsHtml = (item.options || []).map((o, oi) => {
              const isCorrect = oi === item.correctIndex;
              const isChosenWrong = oi === item.selectedIndex && !isCorrect;
              const optCls = isCorrect ? "correct" : (isChosenWrong ? "wrong" : "");
              const tag = isCorrect && oi === item.selectedIndex
                ? "Your Correct Answer"
                : isCorrect
                  ? "Correct Answer"
                  : isChosenWrong
                    ? "Your Choice"
                    : "";
              return `<div class="qz-review-opt ${optCls}">
                <span class="qz-review-letter">${String.fromCharCode(65 + oi)}.</span>
                <span style="flex:1;">${escapeHtml(o)}</span>
                ${tag ? `<span class="qz-review-tag">${tag}</span>` : ""}
              </div>`;
            }).join("");
            return `<div class="qz-review-card ${badgeCls}">
              <div class="qz-review-head">
                <span class="qz-review-meta">Q${item.questionNumber}${item.topic ? ` • ${escapeHtml(item.topic)}` : ""} (${escapeHtml(item.difficulty)})</span>
                <span class="qz-status-badge ${badgeCls}">${badgeTxt}</span>
              </div>
              <div style="font-weight:700;font-size:0.88rem;color:#F8FAFC;">${escapeHtml(item.text)}</div>
              ${item.codeSnippet ? `<pre class="code-pre qz-code-pre">${escapeHtml(item.codeSnippet)}</pre>` : ""}
              <div class="qz-review-opts">${optsHtml}</div>
              ${item.explanation ? `<div class="qz-explain-box">${escapeHtml(item.explanation)}</div>` : ""}
            </div>`;
          }).join("");
        }
      }
    }
  }

  return {
    CATEGORIES: QUIZ_CATEGORIES,
    mapQuestionToCategory,
    render,
    stopTimer,
    resumeTimer,
    getCategoryCounts: () => ({ ...categoryCountsCache }),
    getState: () => ({
      bankMode,
      selectedSubject,
      selectedCategory: selectedSubject,
      selectedTopic,
      selectedDiff,
      searchQuery,
      dashSearchQuery,
      questionLimit,
      stage,
      timerSec,
      lastResult,
      currentIndex: qIndex,
      activeCount: questions.length,
      answeredCount: Object.keys(answers).length
    }),
    toggleTechMcqBank() {
      this.setBankMode(bankMode === "techmcq" ? "quizzone" : "techmcq");
    },
    setBankMode(m) {
      stopTimer();
      submitConfirmOpen = false;
      bankMode = m === "techmcq" ? "techmcq" : "quizzone";
      selectedSubject = "all";
      selectedTopic = "All Topics";
      selectedDiff = "All";
      searchQuery = "";
      dashSearchQuery = "";
      visibleBrowseCount = PAGE_SIZE;
      revealedQuestionIds = new Set();
      revealAllAnswers = false;
      setupNotice = "";
      stage = "dashboard";
      render();
      scrollViewportTop();
      if (typeof window !== "undefined" && typeof window.syncPBrainUrlHash === "function") window.syncPBrainUrlHash();
    },
    onDashSearch(val) {
      dashSearchQuery = String(val || "");
      renderCategoryGrid();
      const dashClear = document.getElementById("qzDashSearchClear");
      if (dashClear) dashClear.style.display = dashSearchQuery ? "inline-flex" : "none";
    },
    openAllWithSearch() {
      const q = dashSearchQuery.trim();
      selectedSubject = "all";
      selectedDiff = "All";
      searchQuery = q;
      visibleBrowseCount = PAGE_SIZE;
      revealedQuestionIds = new Set();
      revealAllAnswers = false;
      setupNotice = "";
      stage = "category";
      render();
      scrollViewportTop();
      if (typeof window !== "undefined") {
        if (typeof window.syncPBrainUrlHashPush === "function") window.syncPBrainUrlHashPush();
        else if (typeof window.syncPBrainUrlHash === "function") window.syncPBrainUrlHash();
      }
    },
    openCategory(catId, diff) {
      stopTimer();
      submitConfirmOpen = false;
      selectedSubject = resolveSubjectKey(catId, bankMode);
      selectedTopic = "All Topics";
      searchQuery = "";
      questionLimit = 10;
      visibleBrowseCount = PAGE_SIZE;
      revealedQuestionIds = new Set();
      revealAllAnswers = false;
      setupNotice = "";
      if (diff) {
        const up = String(diff).toUpperCase();
        selectedDiff = (up === "EASY" || up === "MEDIUM" || up === "HARD") ? up : "All";
      } else {
        selectedDiff = "All";
      }
      stage = "category";
      render();
      scrollViewportTop();
      if (typeof window !== "undefined") {
        if (typeof window.syncPBrainUrlHashPush === "function") window.syncPBrainUrlHashPush();
        else if (typeof window.syncPBrainUrlHash === "function") window.syncPBrainUrlHash();
      }
    },
    backToDashboard() {
      stopTimer();
      submitConfirmOpen = false;
      selectedSubject = "all";
      searchQuery = "";
      setupNotice = "";
      stage = "dashboard";
      render();
      scrollViewportTop();
      if (typeof window !== "undefined") {
        if (typeof window.syncPBrainUrlHashBackOrReplace === "function") window.syncPBrainUrlHashBackOrReplace();
        else if (typeof window.syncPBrainUrlHash === "function") window.syncPBrainUrlHash();
      }
    },
    pickSubject(raw) {
      if (!raw || String(raw).toLowerCase() === "all") {
        this.backToDashboard();
        return;
      }
      this.openCategory(raw);
    },
    openSubject(subjId, diff) {
      stopTimer();
      submitConfirmOpen = false;
      bankMode = "quizzone";
      if (!subjId || String(subjId).toLowerCase() === "all") {
        this.backToDashboard();
        return;
      }
      this.openCategory(subjId, diff);
    },
    setSearch(val) {
      searchQuery = String(val || "");
      visibleBrowseCount = PAGE_SIZE;
      setupNotice = "";
      render();
    },
    setDiff(d) {
      const up = String(d || "").toUpperCase();
      selectedDiff = (up === "EASY" || up === "MEDIUM" || up === "HARD") ? up : "All";
      visibleBrowseCount = PAGE_SIZE;
      setupNotice = "";
      render();
    },
    setTopic(t) {
      selectedTopic = String(t || "All Topics");
      render();
    },
    setLimit(n) {
      const parsed = Number(n);
      if (Number.isFinite(parsed) && parsed > 0) questionLimit = Math.floor(parsed);
      setupNotice = "";
      render();
    },
    resetFilters() {
      selectedDiff = "All";
      searchQuery = "";
      selectedTopic = "All Topics";
      questionLimit = 10;
      visibleBrowseCount = PAGE_SIZE;
      setupNotice = "";
      render();
    },
    showMoreQuestions() {
      visibleBrowseCount += PAGE_SIZE;
      render();
    },
    toggleRevealQuestion(id) {
      if (revealedQuestionIds.has(id)) revealedQuestionIds.delete(id);
      else revealedQuestionIds.add(id);
      render();
    },
    toggleRevealAll() {
      revealAllAnswers = !revealAllAnswers;
      render();
    },
    async start() {
      stopTimer();
      const data = await ensureLoaded();
      if (!data) {
        setupNotice = loadError || "Could not load quiz questions. Please retry.";
        stage = "category";
        render();
        return;
      }
      const pool = getMatchingPool(data, bankMode, selectedSubject, selectedTopic, selectedDiff, searchQuery);
      if (!pool.length) {
        setupNotice = "No questions match the selected category, difficulty, and search query.";
        stage = "category";
        render();
        return;
      }
      const targetCount = normalizeQuestionLimit(pool.length);
      if (targetCount <= 0) {
        setupNotice = "Select a valid number of questions to start.";
        render();
        return;
      }
      const seenStore = (appState && typeof appState.quizSeenIdsBySubject === "object" && appState.quizSeenIdsBySubject) || {};
      const seenKey = `${bankMode}:${selectedSubject}`;
      const seenSet = new Set(Array.isArray(seenStore[seenKey]) ? seenStore[seenKey] : []);
      const shuffleCopy = arr => {
        const copy = [...arr];
        for (let i = copy.length - 1; i > 0; i--) {
          const j = Math.floor(Math.random() * (i + 1));
          [copy[i], copy[j]] = [copy[j], copy[i]];
        }
        return copy;
      };
      const unseen = pool.filter(item => !seenSet.has(item.id));
      const seen = pool.filter(item => seenSet.has(item.id));
      const ordered = [...shuffleCopy(unseen), ...shuffleCopy(seen)];
      questions = ordered.slice(0, targetCount);

      if (typeof appState !== "undefined") {
        if (!appState.quizSeenIdsBySubject || typeof appState.quizSeenIdsBySubject !== "object") {
          appState.quizSeenIdsBySubject = {};
        }
        const mergedSeen = unseen.length >= targetCount
          ? [...new Set([...seenSet, ...questions.map(item => item.id)])]
          : questions.map(item => item.id);
        appState.quizSeenIdsBySubject[seenKey] = mergedSeen.slice(-Math.max(pool.length, 300));
        if (typeof saveAppState === "function") saveAppState();
      }

      activeBankMode = bankMode;
      activeSubjectKey = selectedSubject;
      activeSubjectName = getSubjectDisplayName(data, bankMode, selectedSubject);
      activeTopicFilter = selectedTopic;
      activeDifficulty = selectedDiff;
      qIndex = 0;
      answers = {};
      submitConfirmOpen = false;
      hasSubmittedSession = false;
      lastResult = null;
      reviewFilter = "ALL";
      setupNotice = "";
      stage = "active";

      const computedSec = questions.reduce((sum, q) => {
        const key = String(q.difficulty || "MEDIUM").toUpperCase();
        return sum + (DIFF_SECONDS[key] || 60);
      }, 0);
      totalDurationSec = Math.max(60, computedSec);
      timerSec = totalDurationSec;

      startTimerInterval();
      render();
      scrollViewportTop();
    },
    choose(idx) {
      if (stage !== "active" || hasSubmittedSession) return;
      const q = questions[qIndex];
      if (!q || !Array.isArray(q.options)) return;
      if (!Number.isInteger(idx) || idx < 0 || idx >= q.options.length) return;
      if (Object.prototype.hasOwnProperty.call(answers, q.id)) return;
      answers[q.id] = idx;
      render();
    },
    prev() {
      if (stage !== "active") return;
      if (qIndex > 0) {
        qIndex--;
        submitConfirmOpen = false;
        render();
      }
    },
    next() {
      if (stage !== "active") return;
      if (qIndex < questions.length - 1) {
        qIndex++;
        submitConfirmOpen = false;
        render();
      }
    },
    jumpTo(idx) {
      if (stage !== "active") return;
      if (Number.isInteger(idx) && idx >= 0 && idx < questions.length) {
        qIndex = idx;
        submitConfirmOpen = false;
        render();
      }
    },
    requestSubmit() {
      if (stage !== "active" || hasSubmittedSession || !questions.length) return;
      submitConfirmOpen = true;
      render();
    },
    cancelSubmit() {
      submitConfirmOpen = false;
      render();
    },
    confirmSubmit() {
      this.finish(false);
    },
    setReviewFilter(f) {
      reviewFilter = ["ALL", "WRONG", "SKIPPED", "CORRECT"].includes(f) ? f : "ALL";
      render();
    },
    retake() {
      bankMode = activeBankMode;
      selectedSubject = activeSubjectKey;
      selectedTopic = activeTopicFilter;
      selectedDiff = activeDifficulty;
      if (lastResult && lastResult.total > 0) questionLimit = lastResult.total;
      this.start();
    },
    finish(timedOut = false) {
      if (stage !== "active" || hasSubmittedSession || !questions.length) return;
      hasSubmittedSession = true;
      submitConfirmOpen = false;
      stopTimer();
      stage = "result";

      let correct = 0;
      let wrong = 0;
      let skipped = 0;
      const reviews = questions.map((q, idx) => {
        const opts = Array.isArray(q.options) ? q.options : [];
        const rawPicked = answers[q.id];
        const picked = (Number.isInteger(rawPicked) && rawPicked >= 0 && rawPicked < opts.length) ? rawPicked : null;
        let status = "SKIPPED";
        if (picked === null) {
          skipped++;
        } else if (picked === q.correctIndex) {
          correct++;
          status = "CORRECT";
        } else {
          wrong++;
          status = "WRONG";
        }
        const rawDiff = String(q.difficulty || "MIXED").toUpperCase();
        return {
          questionId: q.id,
          questionNumber: idx + 1,
          text: q.questionText || q.prompt || "",
          codeSnippet: q.codeSnippet || "",
          topic: q.topic || "",
          difficulty: rawDiff.charAt(0) + rawDiff.slice(1).toLowerCase(),
          options: opts,
          selectedIndex: picked,
          correctIndex: q.correctIndex,
          explanation: q.explanation || "",
          status
        };
      });

      const total = questions.length;
      const pct = Math.round((correct / Math.max(1, total)) * 100);
      const timeTakenSec = Math.max(0, Math.min(totalDurationSec, totalDurationSec - timerSec));
      const subjName = activeSubjectName || "Quiz Zone";
      const diffDisplay = activeDifficulty === "All" ? "All" : (activeDifficulty.charAt(0) + activeDifficulty.slice(1).toLowerCase());

      lastResult = {
        subject: subjName,
        bankMode: activeBankMode,
        subjectKey: activeSubjectKey,
        topicFilter: activeTopicFilter,
        difficulty: diffDisplay,
        total,
        correct,
        wrong,
        skipped,
        score: correct,
        pct,
        timeTakenSec,
        timedOut: !!timedOut,
        feedback: performanceFeedback(pct),
        reviews
      };
      reviewFilter = "ALL";

      appState.quizScore = (Number(appState.quizScore) || 0) + correct * 10;
      const hist = Array.isArray(appState.quizHistory) ? appState.quizHistory : [];
      appState.quizHistory = [{
        subject: subjName,
        score: correct,
        wrong,
        skipped,
        total,
        pct,
        timedOut: !!timedOut,
        timeTakenSec,
        timestampMillis: Date.now()
      }, ...hist].slice(0, 25);
      if (typeof saveAppState === "function") saveAppState();
      recordActivity(`Quiz Zone (${subjName}): ${correct}/${total} (${pct}%)`);
      if (typeof PBrainProfile !== "undefined") {
        if (PBrainProfile.recordSavedQuizAttempt && PBrainProfile.resolveQuizMappings) {
          const map = PBrainProfile.resolveQuizMappings(activeSubjectKey === "all" ? subjName : activeSubjectKey);
          PBrainProfile.recordSavedQuizAttempt({
            targetType: map.targetType,
            targetId: map.targetId,
            roadmapPathId: map.roadmapPathId,
            title: subjName,
            correctAnswers: correct,
            totalQuestions: total,
            scorePercent: pct,
            incrementAttempt: true
          });
        }
        if (PBrainProfile.recordQuizCompleted) {
          PBrainProfile.recordQuizCompleted(subjName, pct, activeSubjectKey);
        }
      }
      render();
      scrollViewportTop();
    },
    backToHub() {
      stopTimer();
      submitConfirmOpen = false;
      stage = "category";
      render();
      scrollViewportTop();
    }
  };
})();

// ============================================================================
// 3. COMPLETE CYBER SECURITY HUB (data/cyber.json + SOC Dashboard + Crypto Lab + Notes)
// ============================================================================
const CyberModule = (() => {
  let cyberData = null;
  let loadError = "";
  let activeTab = "info"; // info | dashboard | tools | networking | python | code | drills | quizzes
  let activeInfoTopicNumber = null; // null = lessons directory; number = dedicated full-page topic screen
  let pendingInfoTopicTarget = null;
  let infoSearchQuery = "";
  let infoLevelFilter = "ALL";
  let infoModuleFilter = "ALL";
  let infoExpandedIds = new Set();
  let selectedPyIdx = 0;
  let selectedPyLevel = "ALL"; // ALL | BEGINNER | INTERMEDIATE | ADVANCED
  let codeSampleViewIdx = -1;
  let codeSampleSearch = "";
  let selectedTopicIdx = 0;
  let selectedDrillIdx = 0;
  let cidrPrefix = 24;
  let cidrIpBase = "192.168.10.45";
  const revealedToolSimIds = new Set();
  let copiedToolIdx = -1;
  let pyRunOut = null;
  let pyRunIsErr = false;
  let pyRunning = false;
  let pyResultRaw = null;
  const sampleRunState = {};
  const cyberTopicRunState = {};

  // Interactive Cryptography Workbench state
  let cryptoInput = "PBrain-Defense-2025";
  let cryptoHashAlgo = "SHA-256";
  let cryptoHashHex = "";
  let cryptoB64DecodeInput = "";
  let cryptoCaesarShift = 3;
  let cryptoPwInput = "Winter2025!";

  // Step-by-step Cyber Quiz & Viva state
  let quizLevelFilter = "ALL";
  let quizTopicFilter = "All";
  let currentQuizIndex = 0;
  const quizSelections = {};
  const quizSubmittedIds = new Set();
  let qaSearchQuery = "";
  let qaCategoryFilter = "All";

  // Cyber Study Notes UI state
  let cyberNotesSearch = "";
  let noteEditorOpen = false;
  let editingNoteId = null;
  let noteTitleDraft = "";
  let noteTagDraft = "Concepts";
  let noteContentDraft = "";

  // Analytics Dashboard & Interactive Simulation Zone state
  const DASH_TIME_RANGES = [
    { id: "H24", label: "24H", scale: 1, labels: ["00h", "04h", "08h", "12h", "16h", "20h"] },
    { id: "D7", label: "7D", scale: 5, labels: ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat"] },
    { id: "D30", label: "30D", scale: 18, labels: ["W1", "W2", "W3", "W4", "W5", "W6"] }
  ];
  const DASH_CATEGORIES = [
    { id: "ALL", label: "All" },
    { id: "NETWORK", label: "Network" },
    { id: "THREATS", label: "Threats" },
    { id: "FIREWALL", label: "Firewall" },
    { id: "MALWARE", label: "Malware" },
    { id: "AUTH", label: "Auth & Login" }
  ];
  const DASH_SCENARIOS = [
    { id: "TRAFFIC_SPIKE", label: "Load Network Traffic", summary: "Simulates inbound/outbound bandwidth bursts across web & API gateways." },
    { id: "LOG_ANOMALY", label: "Analyze Security Logs", summary: "Injects simulated syslog auth failures and elevated HTTP 403/500 events." },
    { id: "SUSPICIOUS_LOGIN", label: "Suspicious Login Patterns", summary: "Simulates credential stuffing bursts from unknown subnets with MFA blocks." },
    { id: "THREAT_TRIAGE", label: "Classify Threat Events", summary: "Generates categorized simulated Phishing, Port Scan, and SQLi probes." },
    { id: "FIREWALL_SURGE", label: "Examine Firewall Events", summary: "Simulates blocked outbound C2 port probes vs allowed TLS 443 flows." },
    { id: "MALWARE_SCAN", label: "Malware Classification", summary: "Classifies safe vs suspicious educational sample hashes & risk levels." }
  ];

  function buildDashboardBaseline(timeRange = "H24", categoryFilter = "ALL") {
    const tr = DASH_TIME_RANGES.find(x => x.id === timeRange) || DASH_TIME_RANGES[0];
    const scale = tr.scale;
    const labels = tr.labels;
    const incomingBase = [140, 115, 230, 320, 290, 210];
    const outgoingBase = [95, 80, 170, 240, 205, 160];
    const allowedBase = [420, 390, 680, 910, 840, 610];
    const blockedBase = [28, 19, 54, 72, 61, 39];
    const successBase = [120, 95, 340, 480, 410, 260];
    const failedBase = [18, 14, 42, 65, 51, 29];
    const suspBase = [4, 3, 14, 24, 17, 9];

    return {
      timeRange: tr.id,
      categoryFilter,
      networkTraffic: labels.map((label, i) => ({ label, incomingMb: incomingBase[i] * scale, outgoingMb: outgoingBase[i] * scale })),
      threatDetection: [
        { category: "Phishing", detectedCount: 14 * scale, severityWeight: 3.2, highSeverityCount: 5 * scale },
        { category: "Brute Force", detectedCount: 22 * scale, severityWeight: 3.8, highSeverityCount: 9 * scale },
        { category: "Port Scan", detectedCount: 31 * scale, severityWeight: 2.4, highSeverityCount: 6 * scale },
        { category: "SQLi Probe", detectedCount: 9 * scale, severityWeight: 4.1, highSeverityCount: 6 * scale },
        { category: "Malware Hash", detectedCount: 12 * scale, severityWeight: 4.5, highSeverityCount: 8 * scale }
      ],
      attackStats: [
        { eventType: "Credential Stuffing", frequency: 28 * scale, trendDeltaPercent: 12 },
        { eventType: "XSS Payload Probe", frequency: 17 * scale, trendDeltaPercent: -4 },
        { eventType: "SQLi Pattern", frequency: 11 * scale, trendDeltaPercent: 6 },
        { eventType: "Recon / Port Sweep", frequency: 35 * scale, trendDeltaPercent: 9 },
        { eventType: "Phishing Link", frequency: 19 * scale, trendDeltaPercent: -3 }
      ],
      firewallActivity: labels.map((label, i) => ({ label, allowedCount: allowedBase[i] * scale, blockedCount: blockedBase[i] * scale })),
      malwareDistribution: [
        { label: "Safe Samples", count: 160 * scale, isSuspiciousOrThreat: false },
        { label: "Suspicious Heuristic", count: 26 * scale, isSuspiciousOrThreat: true },
        { label: "Quarantined Dropper", count: 14 * scale, isSuspiciousOrThreat: true },
        { label: "Adware / PUA", count: 18 * scale, isSuspiciousOrThreat: true }
      ],
      loginActivity: labels.map((label, i) => ({
        label,
        successCount: successBase[i] * scale,
        failedCount: failedBase[i] * scale,
        suspiciousCount: suspBase[i] * scale
      })),
      securityRisk: [
        { level: "Low", count: 48 * scale, weightMultiplier: 1 },
        { level: "Medium", count: 29 * scale, weightMultiplier: 2 },
        { level: "High", count: 16 * scale, weightMultiplier: 3 },
        { level: "Critical", count: 7 * scale, weightMultiplier: 4 }
      ],
      simulationEvents: [
        {
          id: "sim_init_1",
          timestamp: "T-05m",
          category: "SIMULATED DATA",
          summary: `Loaded baseline educational dataset (${tr.label}) — firewall blocked ${blockedBase[blockedBase.length - 1] * scale} simulated probes.`,
          severity: "INFO"
        },
        {
          id: "sim_init_2",
          timestamp: "T-02m",
          category: "DEMO LOG",
          summary: `Sample auth log audit: ${suspBase.reduce((a, b) => a + b, 0) * scale} suspicious login attempts isolated by MFA rate limiter.`,
          severity: "MEDIUM"
        }
      ]
    };
  }

  function clearDashboardSnapshot(timeRange = "H24", categoryFilter = "ALL") {
    const tr = DASH_TIME_RANGES.find(x => x.id === timeRange) || DASH_TIME_RANGES[0];
    const labels = tr.labels;
    return {
      timeRange: tr.id,
      categoryFilter,
      networkTraffic: labels.map(label => ({ label, incomingMb: 0, outgoingMb: 0 })),
      threatDetection: [
        { category: "Phishing", detectedCount: 0, severityWeight: 1, highSeverityCount: 0 },
        { category: "Brute Force", detectedCount: 0, severityWeight: 1, highSeverityCount: 0 },
        { category: "Port Scan", detectedCount: 0, severityWeight: 1, highSeverityCount: 0 },
        { category: "SQLi Probe", detectedCount: 0, severityWeight: 1, highSeverityCount: 0 },
        { category: "Malware Hash", detectedCount: 0, severityWeight: 1, highSeverityCount: 0 }
      ],
      attackStats: [
        { eventType: "Credential Stuffing", frequency: 0, trendDeltaPercent: 0 },
        { eventType: "XSS Payload Probe", frequency: 0, trendDeltaPercent: 0 },
        { eventType: "SQLi Pattern", frequency: 0, trendDeltaPercent: 0 },
        { eventType: "Recon / Port Sweep", frequency: 0, trendDeltaPercent: 0 },
        { eventType: "Phishing Link", frequency: 0, trendDeltaPercent: 0 }
      ],
      firewallActivity: labels.map(label => ({ label, allowedCount: 0, blockedCount: 0 })),
      malwareDistribution: [
        { label: "Safe Samples", count: 0, isSuspiciousOrThreat: false },
        { label: "Suspicious Heuristic", count: 0, isSuspiciousOrThreat: true },
        { label: "Quarantined Dropper", count: 0, isSuspiciousOrThreat: true },
        { label: "Adware / PUA", count: 0, isSuspiciousOrThreat: true }
      ],
      loginActivity: labels.map(label => ({ label, successCount: 0, failedCount: 0, suspiciousCount: 0 })),
      securityRisk: [
        { level: "Low", count: 0, weightMultiplier: 1 },
        { level: "Medium", count: 0, weightMultiplier: 2 },
        { level: "High", count: 0, weightMultiplier: 3 },
        { level: "Critical", count: 0, weightMultiplier: 4 }
      ],
      simulationEvents: [
        {
          id: "sim_cleared",
          timestamp: "NOW",
          category: "CLEARED",
          summary: "SIMULATED DATA cleared. Click Start Simulation or Reset to reload telemetry.",
          severity: "INFO"
        }
      ]
    };
  }

  function stepDashboardSimulation(current, scenario, tickNumber) {
    const netLen = Math.max(1, (current.networkTraffic || []).length);
    const slot = tickNumber % netLen;
    const net = current.networkTraffic.map((p, idx) => idx === slot ? {
      ...p,
      incomingMb: p.incomingMb + (scenario === "TRAFFIC_SPIKE" ? 115 : 42),
      outgoingMb: p.outgoingMb + (scenario === "TRAFFIC_SPIKE" ? 74 : 24)
    } : p);

    const thLen = Math.max(1, (current.threatDetection || []).length);
    const threats = current.threatDetection.map((m, idx) => {
      let boost = idx === 0 ? 2 : 1;
      if (scenario === "THREAT_TRIAGE" && idx === (tickNumber % thLen)) boost = 7;
      else if (scenario === "SUSPICIOUS_LOGIN" && m.category === "Brute Force") boost = 6;
      else if (scenario === "MALWARE_SCAN" && m.category === "Malware Hash") boost = 5;
      return {
        ...m,
        detectedCount: m.detectedCount + boost,
        highSeverityCount: m.highSeverityCount + Math.floor(boost / 2)
      };
    });

    const attLen = Math.max(1, (current.attackStats || []).length);
    const attacks = current.attackStats.map((a, idx) => idx === (tickNumber % attLen) ? {
      ...a,
      frequency: a.frequency + 5,
      trendDeltaPercent: a.trendDeltaPercent + 3
    } : a);

    const fw = current.firewallActivity.map((f, idx) => idx === slot ? {
      ...f,
      allowedCount: f.allowedCount + 40,
      blockedCount: f.blockedCount + (scenario === "FIREWALL_SURGE" ? 28 : 9)
    } : f);

    const malwareDist = current.malwareDistribution.map((s, idx) => {
      if (scenario === "MALWARE_SCAN" && idx === 1) return { ...s, count: s.count + 6 };
      if (scenario === "MALWARE_SCAN" && idx === 2) return { ...s, count: s.count + 3 };
      if (idx === 0) return { ...s, count: s.count + 8 };
      return s;
    });

    const logins = current.loginActivity.map((l, idx) => idx === slot ? {
      ...l,
      successCount: l.successCount + 25,
      failedCount: l.failedCount + (scenario === "SUSPICIOUS_LOGIN" ? 22 : 6),
      suspiciousCount: l.suspiciousCount + ((scenario === "SUSPICIOUS_LOGIN" || scenario === "LOG_ANOMALY") ? 11 : 3)
    } : l);

    const risk = current.securityRisk.map(r => {
      if (r.level === "High") return { ...r, count: r.count + (scenario === "THREAT_TRIAGE" ? 4 : 2) };
      if (r.level === "Critical") return { ...r, count: r.count + (scenario === "MALWARE_SCAN" || scenario === "FIREWALL_SURGE" ? 3 : 1) };
      if (r.level === "Medium") return { ...r, count: r.count + 3 };
      return { ...r, count: r.count + 4 };
    });

    const summaryMap = {
      TRAFFIC_SPIKE: `[SIMULATED DATA #${tickNumber}] Burst on ingress gateway: +115 MB HTTP/TLS sample frames inspected.`,
      LOG_ANOMALY: `[DEMO DATA #${tickNumber}] Syslog parser flagged repeated 401/sshd auth retries from 198.51.100.x lab range.`,
      SUSPICIOUS_LOGIN: `[SIMULATED DATA #${tickNumber}] Credential stuffing pattern: 11 suspicious login attempts blocked by MFA challenge.`,
      THREAT_TRIAGE: `[DEMO DATA #${tickNumber}] Classified 7 simulated threat probes across Phishing & SQLi test vectors.`,
      FIREWALL_SURGE: `[SIMULATED DATA #${tickNumber}] Host UFW/nftables simulator dropped 28 unauthorized outbound port 4444 packets.`,
      MALWARE_SCAN: `[DEMO DATA #${tickNumber}] SHA-256 signature + entropy scan flagged 9 suspicious sample artifacts safely.`
    };

    const newLog = {
      id: `sim_tick_${tickNumber}_${Date.now()}`,
      timestamp: `Step #${tickNumber}`,
      category: "SIMULATED DATA",
      summary: summaryMap[scenario] || summaryMap.TRAFFIC_SPIKE,
      severity: (scenario === "THREAT_TRIAGE" || scenario === "MALWARE_SCAN") ? "HIGH" : "MEDIUM"
    };

    return {
      ...current,
      networkTraffic: net,
      threatDetection: threats,
      attackStats: attacks,
      firewallActivity: fw,
      malwareDistribution: malwareDist,
      loginActivity: logins,
      securityRisk: risk,
      simulationEvents: [newLog, ...(current.simulationEvents || [])].slice(0, 12)
    };
  }

  function computeDashboardStats(snap) {
    const netTotal = (snap.networkTraffic || []).reduce((acc, p) => acc + Math.trunc((p.incomingMb || 0) + (p.outgoingMb || 0)), 0);
    const threatTotal = (snap.threatDetection || []).reduce((acc, m) => acc + (m.detectedCount || 0), 0);
    const blockedTotal = (snap.firewallActivity || []).reduce((acc, f) => acc + (f.blockedCount || 0), 0);
    const suspiciousLogins = (snap.loginActivity || []).reduce((acc, l) => acc + (l.suspiciousCount || 0), 0);
    const malwareTotal = (snap.malwareDistribution || []).reduce((acc, s) => acc + (s.count || 0), 0);
    const riskRawTotal = (snap.securityRisk || []).reduce((acc, r) => acc + (r.count || 0), 0);
    const weighted = (snap.securityRisk || []).reduce((acc, r) => acc + (r.count || 0) * (r.weightMultiplier || 1), 0);
    const score = riskRawTotal === 0 ? 0 : Math.max(0, Math.min(100, Math.trunc((weighted / (Math.max(1, riskRawTotal) * 4)) * 100)));
    const label = score === 0 ? "Idle (Cleared)" : score >= 70 ? "Critical" : score >= 50 ? "High" : score >= 28 ? "Medium" : "Low";
    return {
      totalNetworkEvents: netTotal,
      detectedThreats: threatTotal,
      blockedConnections: blockedTotal,
      suspiciousLoginEvents: suspiciousLogins,
      malwareSamplesAnalyzed: malwareTotal,
      overallRiskLabel: label,
      overallRiskScore: score
    };
  }

  let dashTimeRange = "H24";
  let dashCategory = "ALL";
  let dashScenario = "TRAFFIC_SPIKE";
  let dashSimActive = false;
  let dashSimTick = 0;
  let dashTimer = null;
  let dashSnapshot = buildDashboardBaseline("H24", "ALL");

  function stopDashboardSim() {
    if (dashTimer) {
      clearInterval(dashTimer);
      dashTimer = null;
    }
    dashSimActive = false;
  }

  function ensureCyberState() {
    if (typeof appState === "undefined") {
      return {
        completedCyberTopicIds: [],
        completedCyberToolIds: [],
        completedCyberLinuxIds: [],
        completedCyberNetworkIds: [],
        completedCyberCryptoIds: [],
        reviewedCyberQaIds: [],
        cyberStudyNotes: [],
        solvedPracticeIds: [],
        cyberBestQuizPct: 0
      };
    }
    if (!Array.isArray(appState.completedCyberTopicIds)) appState.completedCyberTopicIds = [];
    if (!Array.isArray(appState.completedCyberToolIds)) appState.completedCyberToolIds = [];
    if (!Array.isArray(appState.completedCyberLinuxIds)) appState.completedCyberLinuxIds = [];
    if (!Array.isArray(appState.completedCyberNetworkIds)) appState.completedCyberNetworkIds = [];
    if (!Array.isArray(appState.completedCyberCryptoIds)) appState.completedCyberCryptoIds = [];
    if (!Array.isArray(appState.reviewedCyberQaIds)) appState.reviewedCyberQaIds = [];
    if (!Array.isArray(appState.cyberStudyNotes)) appState.cyberStudyNotes = [];
    if (typeof appState.cyberBestQuizPct !== "number") appState.cyberBestQuizPct = 0;
    return appState;
  }

  function notifyCyberRouteSync(mode = false) {
    if (typeof window === "undefined") return;
    if (mode === "back" && typeof window.syncPBrainUrlHashBackOrReplace === "function") {
      window.syncPBrainUrlHashBackOrReplace();
    } else if (mode === true && typeof window.syncPBrainUrlHashPush === "function") {
      window.syncPBrainUrlHashPush();
    } else if (typeof window.syncPBrainUrlHash === "function") {
      window.syncPBrainUrlHash();
    }
  }

  function utf8ToBase64(text) {
    try {
      if (typeof TextEncoder !== "undefined" && typeof btoa === "function") {
        const bytes = new TextEncoder().encode(String(text || ""));
        let bin = "";
        bytes.forEach(b => { bin += String.fromCharCode(b); });
        return btoa(bin);
      }
      if (typeof Buffer !== "undefined") return Buffer.from(String(text || ""), "utf8").toString("base64");
    } catch (_) {}
    return "";
  }

  function base64ToUtf8(encoded) {
    const clean = String(encoded || "").trim();
    if (!clean) return "";
    try {
      if (typeof atob === "function" && typeof TextDecoder !== "undefined") {
        const bin = atob(clean);
        const bytes = new Uint8Array(bin.length);
        for (let i = 0; i < bin.length; i++) bytes[i] = bin.charCodeAt(i);
        return new TextDecoder("utf-8", { fatal: true }).decode(bytes);
      }
      if (typeof Buffer !== "undefined") {
        const buf = Buffer.from(clean, "base64");
        if (buf.toString("base64").replace(/=+$/, "") !== clean.replace(/=+$/, "")) return "Invalid Base64 input";
        return buf.toString("utf8");
      }
    } catch (_) {
      return "Invalid Base64 input";
    }
    return "Invalid Base64 input";
  }

  function applyCaesarShift(input, shift) {
    const s = ((Number(shift) % 26) + 26) % 26;
    return Array.from(String(input || "")).map(ch => {
      const c = ch.charCodeAt(0);
      if (c >= 97 && c <= 122) return String.fromCharCode(97 + ((c - 97 + s) % 26));
      if (c >= 65 && c <= 90) return String.fromCharCode(65 + ((c - 65 + s) % 26));
      return ch;
    }).join("");
  }

  function evaluatePasswordStrength(pw) {
    const str = String(pw || "");
    let pool = 0;
    if (/[a-z]/.test(str)) pool += 26;
    if (/[A-Z]/.test(str)) pool += 26;
    if (/[0-9]/.test(str)) pool += 10;
    if (/[^a-zA-Z0-9]/.test(str)) pool += 32;
    const bits = str.length && pool ? Math.round(str.length * Math.log2(pool)) : 0;
    const label = (str.length < 8 || bits < 40) ? "Weak" : (str.length < 12 || bits < 60) ? "Moderate" : bits < 85 ? "Strong" : "Very Strong";
    const hints = [];
    if (str.length < 12) hints.push("Use 12+ characters");
    if (!/[A-Z]/.test(str)) hints.push("Add uppercase");
    if (!/[0-9]/.test(str)) hints.push("Add digits");
    if (!/[^a-zA-Z0-9]/.test(str)) hints.push("Add symbols");
    const feedback = hints.length ? `Suggestions: ${hints.join(", ")}.` : "Meets strong passphrase length and character variety.";
    return { bits, pool, label, feedback };
  }

  async function refreshCryptoDigest() {
    try {
      if (typeof crypto !== "undefined" && crypto.subtle && typeof TextEncoder !== "undefined") {
        const algo = cryptoHashAlgo === "SHA-512" ? "SHA-512" : "SHA-256";
        const buf = await crypto.subtle.digest(algo, new TextEncoder().encode(cryptoInput));
        cryptoHashHex = Array.from(new Uint8Array(buf)).map(b => b.toString(16).padStart(2, "0")).join("");
      } else {
        cryptoHashHex = "WebCrypto unavailable in current environment";
      }
    } catch (e) {
      cryptoHashHex = "Hash error: " + e.message;
    }
    const out = document.getElementById("cyberWorkbenchHashOut");
    if (out) out.textContent = `${cryptoHashAlgo} Hex Digest:\n${cryptoHashHex}`;
  }

  function computeCidrInfo(prefix, ipStr) {
    const p = Math.max(8, Math.min(32, Number(prefix) || 24));
    const octets = String(ipStr || "192.168.10.45").split(".").map(x => {
      const n = parseInt(x, 10);
      return Number.isFinite(n) && n >= 0 && n <= 255 ? n : 0;
    });
    while (octets.length < 4) octets.push(0);
    const ipInt = (((octets[0] << 24) | (octets[1] << 16) | (octets[2] << 8) | octets[3]) >>> 0);
    const maskInt = p === 0 ? 0 : ((0xFFFFFFFF << (32 - p)) >>> 0);
    const wildcardInt = (~maskInt) >>> 0;
    const networkInt = (ipInt & maskInt) >>> 0;
    const broadcastInt = (networkInt | wildcardInt) >>> 0;
    const toIp = v => [(v >>> 24) & 255, (v >>> 16) & 255, (v >>> 8) & 255, v & 255].join(".");
    const totalHosts = Math.pow(2, 32 - p);
    const usableHosts = p === 32 ? 1 : p === 31 ? 2 : Math.max(0, totalHosts - 2);
    const ipClass = octets[0] < 128 ? "Class A" : octets[0] < 192 ? "Class B" : octets[0] < 224 ? "Class C" : "Multicast / Experimental";
    const isPrivate = (octets[0] === 10) || (octets[0] === 172 && octets[1] >= 16 && octets[1] <= 31) || (octets[0] === 192 && octets[1] === 168);
    return {
      prefix: p,
      ip: toIp(ipInt),
      mask: toIp(maskInt),
      wildcard: toIp(wildcardInt),
      network: toIp(networkInt),
      broadcast: toIp(broadcastInt),
      firstHost: p >= 31 ? toIp(networkInt) : toIp((networkInt + 1) >>> 0),
      lastHost: p >= 31 ? toIp(broadcastInt) : toIp((broadcastInt - 1) >>> 0),
      totalHosts,
      usableHosts,
      ipClass,
      scope: isPrivate ? "Private RFC1918" : "Public / Routable"
    };
  }

  function computeCyberProgress(data) {
    const st = ensureCyberState();
    const solvedSet = new Set(Array.isArray(appState?.solvedPracticeIds) ? appState.solvedPracticeIds : []);
    const totalTopics = (data?.infoTopics || []).length;
    const totalConcepts = (data?.concepts || []).length;
    const totalTools = (data?.tools || []).length;
    const totalLinux = (data?.linuxGuides || []).length;
    const totalNetwork = (data?.networkTopics || []).length;
    const totalCrypto = (data?.cryptoConcepts || []).length;
    const totalLabs = (data?.pythonLabs || []).length;
    const totalSamples = (data?.codeSamples || []).length;
    const totalQuizzes = (data?.quizzes || []).length;
    const totalQa = (data?.interviews || []).length;

    const doneTopics = st.completedCyberTopicIds.filter(x => String(x).startsWith("topic_")).length;
    const doneConcepts = st.completedCyberTopicIds.filter(x => String(x).startsWith("concept_")).length;
    const doneTools = st.completedCyberToolIds.length;
    const doneLinux = st.completedCyberLinuxIds.length;
    const doneNetwork = st.completedCyberNetworkIds.length;
    const doneCrypto = st.completedCyberCryptoIds.length;
    const doneQa = st.reviewedCyberQaIds.length;

    let doneLabs = 0;
    for (let i = 1; i <= totalLabs; i++) {
      if (solvedSet.has(`prac_cyber_security_cyber_lab_${i}`)) doneLabs++;
    }
    let doneSamples = 0;
    for (let i = 1; i <= totalSamples; i++) {
      if (solvedSet.has(`prac_cyber_security_cyber_sample_${i}`)) doneSamples++;
    }
    let doneQuizzes = 0;
    for (let i = 0; i < totalQuizzes; i++) {
      if (solvedSet.has(`cyber_q_${i}`)) doneQuizzes++;
    }

    const totalItems = totalTopics + totalConcepts + totalTools + totalLinux + totalNetwork + totalCrypto + totalLabs + totalSamples + totalQuizzes + totalQa;
    const doneItems = doneTopics + doneConcepts + doneTools + doneLinux + doneNetwork + doneCrypto + doneLabs + doneSamples + doneQuizzes + doneQa;
    const overallPct = totalItems > 0 ? Math.min(100, Math.round((doneItems / totalItems) * 100)) : 0;
    return {
      overallPct,
      totalTopics, doneTopics,
      totalConcepts, doneConcepts,
      totalTools, doneTools,
      totalLinux, doneLinux,
      totalNetwork, doneNetwork,
      totalCrypto, doneCrypto,
      totalLabs, doneLabs,
      totalSamples, doneSamples,
      totalQuizzes, doneQuizzes,
      totalQa, doneQa,
      notesCount: st.cyberStudyNotes.length,
      bestQuizPct: st.cyberBestQuizPct || 0
    };
  }

  function renderProgressStrip() {
    const host = document.getElementById("cyberProgressStripHost");
    if (!host) return;
    host.innerHTML = "";
    if (host.style) host.style.display = "none";
  }

  function resolvePendingTopic(data) {
    if (!data || pendingInfoTopicTarget === null) return;
    const topics = data.infoTopics || [];
    const targetStr = String(pendingInfoTopicTarget).replace(/^topic_/i, "");
    const found = topics.find((t, i) =>
      String(t.number || i + 1) === targetStr ||
      String(t.id || "") === String(pendingInfoTopicTarget) ||
      String(t.id || "") === targetStr
    );
    if (found) {
      activeInfoTopicNumber = Number(found.number || topics.indexOf(found) + 1);
      selectedTopicIdx = topics.indexOf(found);
      activeTab = "info";
    }
    pendingInfoTopicTarget = null;
  }

  async function ensureLoaded() {
    if (cyberData) {
      resolvePendingTopic(cyberData);
      return cyberData;
    }
    try {
      cyberData = await PBrainDataLoader.loadCyber();
      loadError = "";
      resolvePendingTopic(cyberData);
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
    const ev = evaluatePasswordStrength(inp.value);
    out.textContent = `Entropy: ${ev.bits} bits (pool N=${ev.pool}) • ${ev.label} • ${ev.feedback}`;
  }

  // --- SVG Chart Renderers for Security Analytics Dashboard ---
  function renderNetworkTrafficSvg(points) {
    const w = 440, h = 180, padL = 36, padR = 14, padT = 16, padB = 26;
    const pw = w - padL - padR, ph = h - padT - padB;
    const maxV = Math.max(10, ...points.flatMap(p => [p.incomingMb, p.outgoingMb]));
    const xs = points.map((_, i) => padL + (points.length > 1 ? (i / (points.length - 1)) * pw : pw / 2));
    const yOf = v => padT + ph - (v / maxV) * ph;
    const inPts = points.map((p, i) => `${xs[i].toFixed(1)},${yOf(p.incomingMb).toFixed(1)}`).join(" ");
    const outPts = points.map((p, i) => `${xs[i].toFixed(1)},${yOf(p.outgoingMb).toFixed(1)}`).join(" ");
    const inArea = points.length ? `${padL},${padT + ph} ${inPts} ${xs[xs.length - 1].toFixed(1)},${padT + ph}` : "";
    return `
      <div class="cyber-chart-card">
        <div class="section-head"><strong>Network Traffic (MB)</strong><span class="diff-badge">Incoming vs Outgoing</span></div>
        <svg class="cyber-chart-svg" viewBox="0 0 ${w} ${h}" role="img" aria-label="Network Traffic Chart">
          <line x1="${padL}" y1="${padT}" x2="${padL}" y2="${padT + ph}" stroke="var(--border-strong)" stroke-width="1"/>
          <line x1="${padL}" y1="${padT + ph}" x2="${w - padR}" y2="${padT + ph}" stroke="var(--border-strong)" stroke-width="1"/>
          <polygon points="${inArea}" fill="rgba(8,145,178,0.14)"/>
          <polyline fill="none" stroke="#0891B2" stroke-width="2.6" points="${inPts}"/>
          <polyline fill="none" stroke="#0D9488" stroke-width="2.2" stroke-dasharray="4 3" points="${outPts}"/>
          ${points.map((p, i) => `<circle cx="${xs[i].toFixed(1)}" cy="${yOf(p.incomingMb).toFixed(1)}" r="3.4" fill="#0891B2"/><text x="${xs[i].toFixed(1)}" y="${h - 8}" text-anchor="middle" font-size="10" fill="var(--text-muted)">${escapeHtml(p.label)}</text>`).join("")}
        </svg>
        <div class="cyber-chart-legend"><span style="color:var(--accent-cyan-text);">● Incoming MB</span><span style="color:var(--accent-teal-text);">● Outgoing MB</span></div>
      </div>
    `;
  }

  function renderThreatDetectionSvg(metrics) {
    const w = 440, h = 180, padL = 96, padR = 46, padT = 10, rowH = 30;
    const maxV = Math.max(10, ...metrics.map(m => m.detectedCount));
    const bw = w - padL - padR;
    return `
      <div class="cyber-chart-card">
        <div class="section-head"><strong>Threat Detection Breakdown</strong><span class="diff-badge">High Severity</span></div>
        <svg class="cyber-chart-svg" viewBox="0 0 ${w} ${h}" role="img" aria-label="Threat Detection Chart">
          ${metrics.map((m, i) => {
            const y = padT + i * rowH;
            const barW = Math.max(2, (m.detectedCount / maxV) * bw);
            const hiW = Math.max(0, (m.highSeverityCount / maxV) * bw);
            return `<text x="${padL - 8}" y="${y + 16}" text-anchor="end" font-size="10.5" font-weight="700" fill="var(--text-secondary)">${escapeHtml(m.category)}</text>
              <rect x="${padL}" y="${y + 5}" width="${barW.toFixed(1)}" height="16" rx="4" fill="#F59E0B"/>
              <rect x="${padL}" y="${y + 5}" width="${hiW.toFixed(1)}" height="16" rx="4" fill="#E11D48"/>
              <text x="${padL + barW + 6}" y="${y + 17}" font-size="10.5" font-weight="700" fill="var(--text-primary)">${m.detectedCount}</text>`;
          }).join("")}
        </svg>
        <div class="cyber-chart-legend"><span style="color:var(--accent-amber-text);">■ Total Detected</span><span style="color:var(--accent-rose-text);">■ High Severity</span></div>
      </div>
    `;
  }

  function renderAttackStatsSvg(stats) {
    const w = 440, h = 185, padL = 24, padR = 16, padT = 18, padB = 34;
    const ph = h - padT - padB;
    const maxV = Math.max(10, ...stats.map(s => s.frequency));
    const slotW = (w - padL - padR) / Math.max(1, stats.length);
    return `
      <div class="cyber-chart-card">
        <div class="section-head"><strong>Attack Vector Frequency &amp; Delta</strong><span class="diff-badge">Trend %</span></div>
        <svg class="cyber-chart-svg" viewBox="0 0 ${w} ${h}" role="img" aria-label="Attack Vector Frequency Chart">
          ${stats.map((s, i) => {
            const cx = padL + i * slotW + slotW / 2;
            const bh = Math.max(2, (s.frequency / maxV) * ph);
            const y = padT + ph - bh;
            const deltaColor = s.trendDeltaPercent >= 0 ? "var(--accent-rose-text)" : "var(--accent-emerald-text)";
            const deltaStr = `${s.trendDeltaPercent >= 0 ? "+" : ""}${s.trendDeltaPercent}%`;
            const shortLbl = s.eventType.split(" ")[0];
            return `<rect x="${(cx - 18).toFixed(1)}" y="${y.toFixed(1)}" width="36" height="${bh.toFixed(1)}" rx="6" fill="#6366F1"/>
              <text x="${cx.toFixed(1)}" y="${(y - 4).toFixed(1)}" text-anchor="middle" font-size="10" font-weight="800" fill="${deltaColor}">${deltaStr}</text>
              <text x="${cx.toFixed(1)}" y="${h - 16}" text-anchor="middle" font-size="9.5" fill="var(--text-secondary)">${escapeHtml(shortLbl)}</text>
              <text x="${cx.toFixed(1)}" y="${h - 4}" text-anchor="middle" font-size="9.5" font-weight="700" fill="var(--text-primary)">${s.frequency}</text>`;
          }).join("")}
        </svg>
      </div>
    `;
  }

  function renderFirewallSvg(points) {
    const w = 440, h = 180, padL = 24, padR = 14, padT = 16, padB = 26;
    const ph = h - padT - padB;
    const maxV = Math.max(10, ...points.map(p => p.allowedCount + p.blockedCount));
    const slotW = (w - padL - padR) / Math.max(1, points.length);
    return `
      <div class="cyber-chart-card">
        <div class="section-head"><strong>Firewall Allowed vs Blocked</strong><span class="diff-badge">Packet Rules</span></div>
        <svg class="cyber-chart-svg" viewBox="0 0 ${w} ${h}" role="img" aria-label="Firewall Activity Chart">
          ${points.map((p, i) => {
            const cx = padL + i * slotW + slotW / 2;
            const allowH = (p.allowedCount / maxV) * ph;
            const blkH = (p.blockedCount / maxV) * ph;
            const yAllow = padT + ph - allowH;
            const yBlk = yAllow - blkH;
            return `<rect x="${(cx - 15).toFixed(1)}" y="${yAllow.toFixed(1)}" width="30" height="${allowH.toFixed(1)}" rx="3" fill="#10B981"/>
              <rect x="${(cx - 15).toFixed(1)}" y="${yBlk.toFixed(1)}" width="30" height="${blkH.toFixed(1)}" rx="3" fill="#E11D48"/>
              <text x="${cx.toFixed(1)}" y="${h - 8}" text-anchor="middle" font-size="10" fill="var(--text-muted)">${escapeHtml(p.label)}</text>`;
          }).join("")}
        </svg>
        <div class="cyber-chart-legend"><span style="color:var(--accent-emerald-text);">■ Allowed</span><span style="color:var(--accent-rose-text);">■ Blocked</span></div>
      </div>
    `;
  }

  function renderMalwareDonutSvg(slices) {
    const colors = ["#10B981", "#F59E0B", "#E11D48", "#8B5CF6"];
    const total = slices.reduce((a, b) => a + b.count, 0);
    const r = 46, cx = 74, cy = 74, c = 2 * Math.PI * r;
    let offset = 0;
    const rings = total > 0 ? slices.map((s, idx) => {
      const len = (s.count / total) * c;
      const seg = `<circle cx="${cx}" cy="${cy}" r="${r}" fill="none" stroke="${colors[idx % colors.length]}" stroke-width="20" stroke-dasharray="${len.toFixed(2)} ${(c - len).toFixed(2)}" stroke-dashoffset="${(-offset).toFixed(2)}" transform="rotate(-90 ${cx} ${cy})"/>`;
      offset += len;
      return seg;
    }).join("") : `<circle cx="${cx}" cy="${cy}" r="${r}" fill="none" stroke="#e2e8f0" stroke-width="20"/>`;
    return `
      <div class="cyber-chart-card">
        <div class="section-head"><strong>Malware Sample Distribution</strong><span class="diff-badge">${total} Total</span></div>
        <div class="cyber-donut-wrap">
          <svg width="148" height="148" viewBox="0 0 148 148" role="img" aria-label="Malware Distribution Donut">
            ${rings}
            <text x="${cx}" y="${cy + 4}" text-anchor="middle" font-size="14" font-weight="800" fill="var(--text-primary)">${total}</text>
          </svg>
          <div style="display:flex;flex-direction:column;gap:5px;flex:1;font-size:0.76rem;">
            ${slices.map((s, idx) => `<div style="display:flex;justify-content:space-between;gap:8px;"><span><span style="color:${colors[idx % colors.length]};font-weight:900;">●</span> ${escapeHtml(s.label)}</span><strong>${s.count}</strong></div>`).join("")}
          </div>
        </div>
      </div>
    `;
  }

  function renderLoginActivitySvg(points) {
    const w = 440, h = 180, padL = 32, padR = 14, padT = 16, padB = 26;
    const pw = w - padL - padR, ph = h - padT - padB;
    const maxV = Math.max(10, ...points.flatMap(p => [p.successCount, p.failedCount, p.suspiciousCount]));
    const xs = points.map((_, i) => padL + (points.length > 1 ? (i / (points.length - 1)) * pw : pw / 2));
    const yOf = v => padT + ph - (v / maxV) * ph;
    const poly = (getter) => points.map((p, i) => `${xs[i].toFixed(1)},${yOf(getter(p)).toFixed(1)}`).join(" ");
    return `
      <div class="cyber-chart-card">
        <div class="section-head"><strong>Login Activity Telemetry</strong><span class="diff-badge">Auth Events</span></div>
        <svg class="cyber-chart-svg" viewBox="0 0 ${w} ${h}" role="img" aria-label="Login Activity Chart">
          <polyline fill="none" stroke="#10B981" stroke-width="2.4" points="${poly(p => p.successCount)}"/>
          <polyline fill="none" stroke="#F59E0B" stroke-width="2.2" points="${poly(p => p.failedCount)}"/>
          <polyline fill="none" stroke="#E11D48" stroke-width="2.4" points="${poly(p => p.suspiciousCount)}"/>
          ${points.map((p, i) => `<text x="${xs[i].toFixed(1)}" y="${h - 8}" text-anchor="middle" font-size="10" fill="var(--text-muted)">${escapeHtml(p.label)}</text>`).join("")}
        </svg>
        <div class="cyber-chart-legend"><span style="color:var(--accent-emerald-text);">● Success</span><span style="color:var(--accent-amber-text);">● Failed</span><span style="color:var(--accent-rose-text);">● Suspicious</span></div>
      </div>
    `;
  }

  function renderSecurityRiskSvg(slices, riskLabel, riskScore) {
    const colors = { Low: "#10B981", Medium: "#F59E0B", High: "#EA580C", Critical: "#E11D48" };
    const total = slices.reduce((a, b) => a + b.count, 0);
    const r = 46, cx = 74, cy = 74, c = 2 * Math.PI * r;
    let offset = 0;
    const rings = total > 0 ? slices.map(s => {
      const len = (s.count / total) * c;
      const seg = `<circle cx="${cx}" cy="${cy}" r="${r}" fill="none" stroke="${colors[s.level] || "#64748b"}" stroke-width="20" stroke-dasharray="${len.toFixed(2)} ${(c - len).toFixed(2)}" stroke-dashoffset="${(-offset).toFixed(2)}" transform="rotate(-90 ${cx} ${cy})"/>`;
      offset += len;
      return seg;
    }).join("") : `<circle cx="${cx}" cy="${cy}" r="${r}" fill="none" stroke="#e2e8f0" stroke-width="20"/>`;
    return `
      <div class="cyber-chart-card">
        <div class="section-head"><strong>Security Risk Score Gauge</strong><span class="diff-badge">${escapeHtml(riskLabel)}</span></div>
        <div class="cyber-donut-wrap">
          <svg width="148" height="148" viewBox="0 0 148 148" role="img" aria-label="Security Risk Donut">
            ${rings}
            <text x="${cx}" y="${cy}" text-anchor="middle" font-size="16" font-weight="900" fill="var(--text-primary)">${riskScore}</text>
            <text x="${cx}" y="${cy + 15}" text-anchor="middle" font-size="9.5" font-weight="700" fill="var(--text-muted)">/ 100</text>
          </svg>
          <div style="display:flex;flex-direction:column;gap:5px;flex:1;font-size:0.76rem;">
            ${slices.map(s => `<div style="display:flex;justify-content:space-between;gap:8px;"><span><span style="color:${colors[s.level] || "#64748b"};font-weight:900;">●</span> ${escapeHtml(s.level)}</span><strong>${s.count}</strong></div>`).join("")}
          </div>
        </div>
      </div>
    `;
  }

  function renderTabs(data) {
    const el = document.getElementById("cyberSubTabs");
    if (!el) return;
    const tabs = [
      { id: "info", label: `Lessons (${(data.infoTopics || []).length})` },
      { id: "dashboard", label: "SOC Dashboard" },
      { id: "tools", label: `Tools (${(data.tools || []).length}) & Linux` },
      { id: "networking", label: "CIDR & Crypto" },
      { id: "python", label: `Python Labs (${(data.pythonLabs || []).length})` },
      { id: "code", label: `Code Samples (${(data.codeSamples || []).length})` },
      { id: "drills", label: `Drills (${(data.practiceChallenges || []).length})` },
      { id: "quizzes", label: `Quiz (${(data.quizzes || []).length}) & Viva (${(data.interviews || []).length})` }
    ];
    el.innerHTML = tabs.map(t =>
      `<button class="chip ${activeTab === t.id ? "active" : ""}" onclick="CyberModule.setTab('${t.id}')" type="button">${escapeHtml(t.label)}</button>`
    ).join("");

    const toolsRow = document.getElementById("cyberToolsWidgetsRow");
    if (toolsRow) {
      toolsRow.style.display = ["info", "tools"].includes(activeTab) ? "grid" : "none";
    }
  }

  function renderBody(data) {
    const body = document.getElementById("cyberHubBody");
    if (!body) return;

    const activeEl = typeof document !== "undefined" ? document.activeElement : null;
    const focusId = activeEl && activeEl.id ? activeEl.id : null;
    const focusSel = focusId && typeof activeEl.selectionStart === "number" ? activeEl.selectionStart : null;

    const st = ensureCyberState();

    const validRenderTabs = ["info", "dashboard", "tools", "networking", "python", "code", "drills", "quizzes"];
    if (!validRenderTabs.includes(activeTab)) activeTab = "info";

    if (activeTab === "info") {
      const topics = data.infoTopics || [];
      const q = infoSearchQuery.trim().toLowerCase();
      const moduleVals = [...new Set(topics.map(t => String(t.module || "").trim()).filter(Boolean))];
      const hasTopicFilter = !!(q || infoLevelFilter !== "ALL" || infoModuleFilter !== "ALL");
      const filteredTopics = topics.filter(t => {
        if (infoLevelFilter !== "ALL" && String(t.level || "").toUpperCase() !== infoLevelFilter) return false;
        if (infoModuleFilter !== "ALL" && String(t.module || "").trim() !== infoModuleFilter) return false;
        if (!q) return true;
        return String(t.title || "").toLowerCase().includes(q) ||
          String(t.module || "").toLowerCase().includes(q) ||
          String(t.level || "").toLowerCase().includes(q) ||
          String(t.definition || "").toLowerCase().includes(q) ||
          String(t.explanation || "").toLowerCase().includes(q) ||
          (Array.isArray(t.learningObjectives) && t.learningObjectives.some(c => String(c).toLowerCase().includes(q))) ||
          (Array.isArray(t.importantConcepts) && t.importantConcepts.some(c => String(c).toLowerCase().includes(q)));
      });

      const renderTopicListCard = (lbl, arr) => Array.isArray(arr) && arr.length
        ? `<div class="topic-section-card"><div class="topic-section-heading"><span>${escapeHtml(lbl)}</span></div><ul class="topic-objectives-list">${arr.map(x => `<li>${escapeHtml(typeof x === "string" ? x : (x.title || x.name || ""))}</li>`).join("")}</ul></div>` : "";

      const activeTopicIdx = activeInfoTopicNumber !== null
        ? topics.findIndex((t, i) => Number(t.number || i + 1) === Number(activeInfoTopicNumber) || String(t.id || "") === String(activeInfoTopicNumber))
        : -1;

      if (activeInfoTopicNumber !== null && activeTopicIdx >= 0) {
        const curTopic = topics[activeTopicIdx];
        const tNum = Number(curTopic.number || activeTopicIdx + 1);
        const tKey = `topic_${tNum}`;
        const isDone = st.completedCyberTopicIds.includes(tKey);
        const prevT = activeTopicIdx > 0 ? topics[activeTopicIdx - 1] : null;
        const nextT = activeTopicIdx < topics.length - 1 ? topics[activeTopicIdx + 1] : null;

        // Match a relevant defensive code sample or Python security lab for hands-on execution
        const allSamples = data.codeSamples || [];
        const allLabs = data.pythonLabs || [];
        const kwTokens = `${curTopic.title || ""} ${(curTopic.importantConcepts || []).join(" ")}`.toLowerCase().split(/\W+/).filter(w => w.length > 3);
        const scoreItem = (txt) => kwTokens.reduce((acc, w) => acc + (txt.includes(w) ? 1 : 0), 0);
        let bestSample = null;
        let bestScore = 0;
        allSamples.forEach(cs => {
          const sc = scoreItem(`${cs.title || ""} ${cs.domainCategory || ""} ${cs.problemDescription || ""}`.toLowerCase());
          if (sc > bestScore) { bestScore = sc; bestSample = { kind: "sample", item: cs, idx: allSamples.indexOf(cs) }; }
        });
        allLabs.forEach(lb => {
          const sc = scoreItem(`${lb.title || ""} ${lb.defenseGoal || ""} ${lb.theory || ""}`.toLowerCase());
          if (sc > bestScore) { bestScore = sc; bestSample = { kind: "lab", item: lb, idx: allLabs.indexOf(lb) }; }
        });
        if (!bestSample && allLabs.length) {
          const lb = allLabs[activeTopicIdx % allLabs.length];
          bestSample = { kind: "lab", item: lb, idx: activeTopicIdx % allLabs.length };
        } else if (!bestSample && allSamples.length) {
          const cs = allSamples[activeTopicIdx % allSamples.length];
          bestSample = { kind: "sample", item: cs, idx: activeTopicIdx % allSamples.length };
        }

        if (bestSample && !cyberTopicRunState[tKey]) {
          const it = bestSample.item;
          const mappedLang = bestSample.kind === "lab"
            ? "python"
            : (typeof PBrainPracticeEngine !== "undefined" ? PBrainPracticeEngine.mapCyberLanguage(it.language) : String(it.language || "python").toLowerCase());
          cyberTopicRunState[tKey] = {
            lang: mappedLang,
            title: it.title || "Defensive Code Lab",
            code: it.sourceCode || it.code || "",
            stdin: it.sampleStdin || it.sampleInput || "",
            expectedOutput: it.expectedOutput || "",
            explanation: it.explanation || it.theory || it.defenseGoal || "",
            running: false,
            res: null,
            practiceTarget: bestSample.kind === "lab" ? `cyber_lab_${it.number || bestSample.idx + 1}` : `cyber_sample_${bestSample.idx + 1}`
          };
        }
        const rState = cyberTopicRunState[tKey] || null;
        const outText = rState && rState.res ? PBrainCompiler.formatResult(rState.res) : "";

        // Match topic-related quiz question from cyberData.quizzes
        const allQuizzes = data.quizzes || [];
        let matchedQuiz = allQuizzes[activeTopicIdx % Math.max(1, allQuizzes.length)] || null;
        let qScore = 0;
        allQuizzes.forEach(qz => {
          const sc = scoreItem(`${qz.question || ""} ${qz.topicTag || ""}`.toLowerCase());
          if (sc > qScore) { qScore = sc; matchedQuiz = qz; }
        });
        const qId = matchedQuiz ? String(matchedQuiz.id || allQuizzes.indexOf(matchedQuiz)) : "";
        const qPicked = qId ? quizSelections[qId] : undefined;
        const qSubmitted = qId ? quizSubmittedIds.has(qId) : false;

        const objectives = (Array.isArray(curTopic.learningObjectives) && curTopic.learningObjectives.length)
          ? [
              ...curTopic.learningObjectives,
              ...(rState ? [`Run and inspect the hands-on ${rState.lang.toUpperCase()} defensive example: ${rState.title}.`] : [])
            ]
          : [
              `Define ${curTopic.title} and its defensive security role.`,
              ...(Array.isArray(curTopic.importantConcepts) ? curTopic.importantConcepts.slice(0, 2).map(c => `Understand key principle: ${c}`) : []),
              ...(rState ? [`Run and inspect the hands-on ${rState.lang.toUpperCase()} defensive example: ${rState.title}.`] : [])
            ];

        body.innerHTML = `
          <div class="topic-full-page" data-testid="cyber_topic_full_page">
            <div class="topic-nav-bar">
              <div class="topic-nav-left">
                <button class="btn btn-outline" style="min-height:38px;" onclick="CyberModule.closeInfoTopic()" type="button">← Back to Lessons</button>
                <div class="topic-nav-crumbs">
                  <span class="diff-badge">Cyber Security</span>
                  <span class="section-sub">Lesson ${activeTopicIdx + 1} of ${topics.length}</span>
                </div>
              </div>
              <div class="topic-nav-actions">
                <button class="btn ${isDone ? "btn-emerald" : "btn-outline"}" style="min-height:38px;" onclick="CyberModule.toggleTopicDone('${tKey}')" type="button">
                  ${isDone ? "✓ Completed" : "Mark as Completed"}
                </button>
                <button class="btn btn-outline" style="min-height:38px;" ${!prevT ? "disabled" : ""} onclick="CyberModule.stepInfoTopic(-1)" type="button">← Prev</button>
                <button class="btn btn-primary" style="min-height:38px;" ${!nextT ? "disabled" : ""} onclick="CyberModule.stepInfoTopic(1)" type="button">Next →</button>
              </div>
            </div>

            <div class="topic-hero-card" style="border-left:5px solid #0F766E;">
              <div class="section-head" style="flex-wrap:wrap;gap:8px;">
                <div style="display:flex;gap:6px;flex-wrap:wrap;align-items:center;">
                  <span class="diff-badge" style="background:#0F766E;color:#fff;">Lesson #${tNum}</span>
                  ${curTopic.level ? `<span class="diff-badge">${escapeHtml(curTopic.level)}</span>` : ""}
                  ${curTopic.module ? `<span class="diff-badge">${escapeHtml(curTopic.module)}</span>` : `<span class="diff-badge">Defensive Security</span>`}
                </div>
                <span class="diff-badge ${isDone ? "done" : ""}">${isDone ? "✓ Studied" : "In Progress"}</span>
              </div>
              <h2 class="topic-page-title">${escapeHtml(curTopic.title)}</h2>
              ${curTopic.definition ? `<p class="topic-intro-text">${escapeHtml(curTopic.definition)}</p>` : ""}
            </div>

            <div class="topic-objectives-card">
              <div class="topic-section-heading"><span>🎯 Learning Objectives</span></div>
              <ul class="topic-objectives-list">
                ${objectives.map(o => `<li>${escapeHtml(o)}</li>`).join("")}
              </ul>
            </div>

            ${curTopic.explanation || curTopic.summary ? `
              <div class="topic-section-card">
                <div class="topic-section-heading"><span>Detailed Explanation</span></div>
                <p style="font-size:0.84rem;color:var(--text-secondary);line-height:1.6;white-space:pre-wrap;">${escapeHtml(curTopic.explanation || curTopic.summary)}</p>
              </div>` : ""}

            ${renderTopicListCard("Important Concepts & Security Principles", curTopic.importantConcepts || curTopic.keyPoints || curTopic.subtopics)}

            ${(Array.isArray(curTopic.features) && curTopic.features.length) || (Array.isArray(curTopic.advantages) && curTopic.advantages.length) ? `
              <div class="grid-2">
                ${renderTopicListCard("Key Characteristics & Features", curTopic.features)}
                ${renderTopicListCard("Defensive Advantages", curTopic.advantages)}
              </div>` : ""}

            ${renderTopicListCard("Real-World Educational Examples & Applications", [...(curTopic.realWorldExamples || []), ...(curTopic.applications || [])])}

            ${rState ? `
              <div class="topic-section-card topic-inline-runner" data-testid="cyber_topic_inline_runner">
                <div class="topic-section-heading">
                  <span>Practical Security Program: ${escapeHtml(rState.title)} (${escapeHtml(rState.lang.toUpperCase())})</span>
                  <button class="btn btn-outline" style="min-height:36px;" onclick="openCoursePractice('cyber_security', '${escapeHtml(rState.practiceTarget)}')" type="button">Practice Mode →</button>
                </div>
                ${rState.explanation ? `<p class="section-sub">${escapeHtml(rState.explanation)}</p>` : ""}
                <div class="practice-editor-shell">
                  <div class="practice-editor-head">
                    <span>Cyber Security • ${escapeHtml(rState.lang.toUpperCase())}</span>
                    <span class="practice-editor-meta">Editable Topic Sandbox</span>
                  </div>
                  <textarea id="cyberTopicCodeEditor" class="practice-code-textarea" style="min-height:200px;" spellcheck="false" oninput="CyberModule.onInfoTopicCodeInput(this.value)">${escapeHtml(rState.code)}</textarea>
                </div>
                <input id="cyberTopicStdinInput" class="practice-stdin-input" style="min-height:40px;" value="${escapeHtml(rState.stdin)}" placeholder="Optional stdin lines..." oninput="CyberModule.onInfoTopicStdinInput(this.value)" />
                <div class="practice-action-row">
                  <button class="btn btn-primary practice-run-btn" ${rState.running ? "disabled" : ""} onclick="CyberModule.runInfoTopicCode()" type="button">
                    ${rState.running ? `⏳ Running ${escapeHtml(rState.lang.toUpperCase())}...` : `▶ Run ${escapeHtml(rState.lang.toUpperCase())} Code`}
                  </button>
                  <button class="btn btn-outline practice-reset-btn" onclick="CyberModule.resetInfoTopicCode()" type="button">↺ Reset Code</button>
                  <button class="btn btn-outline practice-reset-btn" onclick="openCompilerWithCode('${escapeHtml(rState.lang)}', CyberModule.getActiveTopicCode(), CyberModule.getActiveTopicStdin())" type="button">Open in Full Compiler →</button>
                </div>
                ${rState.res ? `
                  <div class="practice-console-card ${rState.res.success ? "is-success" : "is-error"}">
                    <div class="practice-console-head">
                      <span class="practice-status-pill ${rState.res.success ? "is-success" : "is-error"}">${rState.res.success ? "✓ Execution Output" : "⚠ Execution Error"}</span>
                      <span class="practice-console-lang">${escapeHtml(rState.lang.toUpperCase())}</span>
                    </div>
                    <pre class="practice-console-text ${rState.res.success ? "" : "is-error"}">${escapeHtml(outText || "(No stdout)")}</pre>
                    <div id="cyberTopicVisualHost" class="visual-host"></div>
                  </div>` : ""}
                ${rState.expectedOutput ? `<div class="sample-box"><strong>Expected Output:</strong><pre style="white-space:pre-wrap;margin-top:4px;font-size:0.78rem;">${escapeHtml(rState.expectedOutput)}</pre></div>` : ""}
              </div>` : ""}

            ${matchedQuiz ? `
              <div class="topic-section-card">
                <div class="topic-section-heading"><span>Topic Quiz Check</span><span class="diff-badge">${escapeHtml(matchedQuiz.topicTag || matchedQuiz.level || "Cyber")}</span></div>
                <div style="font-weight:800;font-size:0.86rem;">${escapeHtml(matchedQuiz.question)}</div>
                <div class="practice-options-stack">
                  ${(matchedQuiz.options || []).map((o, oi) => {
                    let cls = "practice-option-btn";
                    if (qSubmitted) {
                      if (oi === matchedQuiz.correctIndex) cls += " is-correct";
                      else if (qPicked === oi) cls += " is-wrong";
                    } else if (qPicked === oi) cls += " active";
                    return `<button class="${cls}" ${qSubmitted ? "disabled" : ""} onclick="CyberModule.selectQuizOpt('${escapeHtml(qId)}', ${oi}); CyberModule.submitQuizAnswer('${escapeHtml(qId)}')" type="button">
                      <span class="practice-option-key">${String.fromCharCode(65 + oi)}.</span>
                      <span class="practice-option-text">${escapeHtml(o)}</span>
                    </button>`;
                  }).join("")}
                </div>
                ${qSubmitted ? `
                  <div class="practice-explanation-box ${qPicked === matchedQuiz.correctIndex ? "output" : "bug"}">
                    <strong>${qPicked === matchedQuiz.correctIndex ? "✓ Correct!" : `✕ Correct answer: ${String.fromCharCode(65 + (matchedQuiz.correctIndex || 0))}`}</strong>
                    <div style="margin-top:4px;">${escapeHtml(matchedQuiz.explanation || "")}</div>
                  </div>` : ""}
              </div>` : ""}

            <div class="topic-footer-nav">
              <button class="btn btn-outline" ${!prevT ? "disabled" : ""} onclick="CyberModule.stepInfoTopic(-1)" type="button">
                ${prevT ? `← Prev: ${escapeHtml(prevT.title)}` : "← Previous Topic"}
              </button>
              <div class="topic-footer-center">
                <button class="btn ${isDone ? "btn-emerald" : "btn-outline"}" onclick="CyberModule.toggleTopicDone('${tKey}')" type="button">
                  ${isDone ? "✓ Completed" : "Mark as Completed"}
                </button>
                <button class="btn btn-outline" onclick="CyberModule.closeInfoTopic()" type="button">All ${topics.length} Topics</button>
              </div>
              <button class="btn btn-primary" ${!nextT ? "disabled" : ""} onclick="CyberModule.stepInfoTopic(1)" type="button">
                ${nextT ? `Next: ${escapeHtml(nextT.title)} →` : "Next Topic →"}
              </button>
            </div>
          </div>`;
      } else {
        activeInfoTopicNumber = null;
        const levelChips = [
          { label: "All", active: infoLevelFilter === "ALL", onClick: "CyberModule.setInfoLevel('ALL')" },
          { label: "Beginner", active: infoLevelFilter === "BEGINNER", onClick: "CyberModule.setInfoLevel('BEGINNER')" },
          { label: "Intermediate", active: infoLevelFilter === "INTERMEDIATE", onClick: "CyberModule.setInfoLevel('INTERMEDIATE')" },
          { label: "Advanced", active: infoLevelFilter === "ADVANCED", onClick: "CyberModule.setInfoLevel('ADVANCED')" }
        ];
        const moduleChipsHtml = moduleVals.length > 1 ? `
          <div class="h-scroll-chips c-lessons-mod-chips">
            <button class="chip ${infoModuleFilter === "ALL" ? "active" : ""}" onclick="CyberModule.setInfoModule('ALL')" type="button">All Modules (${topics.length})</button>
            ${moduleVals.map(mv => {
              const safeMv = escapeHtml(mv.replace(/\\/g, "\\\\").replace(/'/g, "\\'"));
              const cnt = topics.filter(t => String(t.module || "").trim() === mv).length;
              return `<button class="chip ${infoModuleFilter === mv ? "active" : ""}" onclick="CyberModule.setInfoModule('${safeMv}')" type="button">${escapeHtml(mv)} (${cnt})</button>`;
            }).join("")}
          </div>` : "";
        body.innerHTML = `
          <div class="course-hero-banner" style="--hero-bg:#134E4A;--hero-bg-end:#0F766E;">
            <div class="course-hero-top">
              <span class="course-hero-pill">Cyber Security Mastery • Beginner to Advanced</span>
              <span class="course-hero-emblem" aria-hidden="true">Sec</span>
            </div>
            <h2 class="course-hero-title">Defensive Cyber Security &amp; AppSec Hub</h2>
            <p class="course-hero-sub">Master defensive security foundations, interactive SOC telemetry, network subnetting, WebCrypto hashing, authorized Linux hardening tools, and ${(data.pythonLabs || []).length} Python security visualizations.</p>
            <div class="course-hero-metrics">
              <span class="course-hero-metric">${topics.length} Lessons</span>
              <span class="course-hero-metric">${moduleVals.length} Modules</span>
              <span class="course-hero-metric">${(data.pythonLabs || []).length} Python Labs</span>
              <span class="course-hero-metric">${(data.codeSamples || []).length} Code Samples</span>
              <span class="course-hero-metric">${(data.quizzes || []).length} Quizzes</span>
            </div>
            <div class="course-hero-cta-row">
              <button class="course-continue-btn" onclick="CyberModule.setTab('code')" type="button">▶ Open Code Labs (${(data.codeSamples || []).length})</button>
              <button class="course-hero-ghost-btn" onclick="CyberModule.setTab('dashboard')" type="button">📊 SOC Dashboard →</button>
            </div>
          </div>

          <div class="course-section-heading"><span>Learning Workspace</span><span class="section-sub">Defensive labs, telemetry, and drills</span></div>
          <div class="workspace-tiles-grid">
            <button class="workspace-tile" onclick="CyberModule.setTab('dashboard')" type="button">
              <span class="workspace-tile-icon" style="background:rgba(15,118,110,0.14);color:var(--accent-teal-text);">📊</span>
              <span class="workspace-tile-copy">
                <strong class="workspace-tile-title">SOC Dashboard</strong>
                <span class="workspace-tile-sub">7 telemetry charts &amp; ${DASH_SCENARIOS.length} simulations</span>
              </span>
              <span class="workspace-tile-arrow">→</span>
            </button>
            <button class="workspace-tile" onclick="CyberModule.setTab('code')" type="button">
              <span class="workspace-tile-icon" style="background:rgba(15,118,110,0.14);color:var(--accent-teal-text);">🛡</span>
              <span class="workspace-tile-copy">
                <strong class="workspace-tile-title">Code Samples Lab</strong>
                <span class="workspace-tile-sub">${(data.codeSamples || []).length} runnable programs (Py, C, Java, Bash)</span>
              </span>
              <span class="workspace-tile-arrow">→</span>
            </button>
            <button class="workspace-tile" onclick="CyberModule.setTab('networking')" type="button">
              <span class="workspace-tile-icon" style="background:rgba(15,118,110,0.14);color:var(--accent-teal-text);">🔐</span>
              <span class="workspace-tile-copy">
                <strong class="workspace-tile-title">CIDR &amp; Crypto Lab</strong>
                <span class="workspace-tile-sub">Subnetting, SHA-256/512, Base64, Caesar</span>
              </span>
              <span class="workspace-tile-arrow">→</span>
            </button>
            <button class="workspace-tile" onclick="CyberModule.setTab('python')" type="button">
              <span class="workspace-tile-icon" style="background:rgba(15,118,110,0.14);color:var(--accent-teal-text);">🐍</span>
              <span class="workspace-tile-copy">
                <strong class="workspace-tile-title">Python Visual Labs</strong>
                <span class="workspace-tile-sub">${(data.pythonLabs || []).length} Matplotlib security labs</span>
              </span>
              <span class="workspace-tile-arrow">→</span>
            </button>
          </div>

          ${(typeof PBrainCLessonArt !== "undefined" && PBrainCLessonArt.renderSectionHeroHtml && PBrainCLessonArt.renderLessonCardHtml) ? `
            ${PBrainCLessonArt.renderSectionHeroHtml({
              testId: "cyber_lessons_header",
              badgeText: "Sec",
              heading: `Cyber Security – ${topics.length} Lessons`,
              subtitle: `${hasTopicFilter ? `Showing ${filteredTopics.length} of ${topics.length} lessons • ` : ""}${moduleVals.length} modules • Beginner to Advanced defensive security & incident response`,
              searchId: "cyberInfoSearchInput",
              searchName: "pbrain_cyber_topic_search",
              searchValue: infoSearchQuery,
              searchPlaceholder: `Search ${topics.length} Cyber Security lessons...`,
              onSearch: "CyberModule.setInfoSearch(this.value)",
              levelChips,
              levelAriaLabel: "Filter Cyber Security lessons by difficulty",
              moduleChipsHtml,
              hasFilter: hasTopicFilter,
              onReset: "CyberModule.resetInfoFilters()"
            })}
            ${filteredTopics.length ? `
              <div class="c-lesson-cards-grid" data-testid="cyber_topics_directory">
                ${filteredTopics.map((t, i) => {
                  const origIdx = topics.indexOf(t);
                  const resolvedIdx = origIdx >= 0 ? origIdx : i;
                  const tNum = Number(t.number || resolvedIdx + 1);
                  const isDone = st.completedCyberTopicIds.includes(`topic_${tNum}`);
                  return PBrainCLessonArt.renderLessonCardHtml({
                    courseKey: "cyber_security",
                    item: t,
                    idx: resolvedIdx,
                    accent: "#0F766E",
                    badgeText: `CYBER • LESSON #${tNum}`,
                    title: t.title,
                    isDone,
                    dataTestId: `cyber_topic_card_${tNum}`,
                    dataId: `topic_${tNum}`,
                    onClick: `CyberModule.openInfoTopic(${tNum})`
                  });
                }).join("")}
              </div>
              <div class="c-lessons-footer-bar">
                <span class="c-lessons-range-pill">${`1–${filteredTopics.length} of ${topics.length}`}</span>
              </div>` : `
              <div class="card">
                <div class="section-title">No Matching Lessons</div>
                <p class="section-sub">Clear your search or filters to view all ${topics.length} Cyber Security lessons.</p>
                <button class="btn btn-outline" style="align-self:flex-start;" onclick="CyberModule.resetInfoFilters()" type="button">Reset Filters</button>
              </div>`}
          ` : `
            <div class="card">
              <div class="section-head" style="flex-wrap:wrap;gap:8px;">
                <div>
                  <div class="section-title">Cyber Security Topic Directory (${topics.length} Topics)</div>
                  <div class="section-sub">Click any topic card to open its dedicated full-page learning screen with code lab &amp; quiz</div>
                </div>
                <span class="diff-badge done">${st.completedCyberTopicIds.filter(x => x.startsWith("topic_")).length}/${topics.length} Studied</span>
              </div>
              <input class="search-input" id="cyberInfoSearchInput" value="${escapeHtml(infoSearchQuery)}" placeholder="Search any of the ${topics.length} Cyber Security topics..." oninput="CyberModule.setInfoSearch(this.value)" />
            </div>

            <div class="topics-directory-grid" data-testid="cyber_topics_directory">
              ${filteredTopics.map((t, i) => {
                const origIdx = topics.indexOf(t);
                const tNum = Number(t.number || origIdx + 1);
                const tKey = `topic_${tNum}`;
                const isDone = st.completedCyberTopicIds.includes(tKey);
                return `
                  <button class="topic-directory-card ${isDone ? "is-done" : ""}" data-testid="cyber_topic_card_${tNum}" onclick="CyberModule.openInfoTopic(${tNum})" type="button">
                    <div class="topic-dir-card-top">
                      <span class="topic-dir-num" style="background:${isDone ? "#059669" : "#0F766E"};">#${tNum}</span>
                      <div class="topic-dir-badges">
                        <span class="diff-badge">Topic ${tNum}/${topics.length}</span>
                        <span class="diff-badge ${isDone ? "done" : ""}">${isDone ? "✓ Completed" : "Open →"}</span>
                      </div>
                    </div>
                    <div class="topic-dir-title">${escapeHtml(t.title)}</div>
                    ${t.definition ? `<div class="topic-dir-preview">${escapeHtml(t.definition)}</div>` : ""}
                    <div class="topic-dir-meta-pills">
                      ${Array.isArray(t.importantConcepts) && t.importantConcepts.length ? `<span class="topic-mini-pill">${t.importantConcepts.length} Concepts</span>` : ""}
                      <span class="topic-mini-pill">Code Lab &amp; Quiz</span>
                    </div>
                  </button>`;
              }).join("")}
            </div>
          `}
        `;
      }
    } else if (activeTab === "dashboard") {
      const stats = computeDashboardStats(dashSnapshot);
      const scenObj = DASH_SCENARIOS.find(s => s.id === dashScenario) || DASH_SCENARIOS[0];
      const riskAccent = stats.overallRiskLabel === "Critical" ? "var(--accent-rose-text)" : stats.overallRiskLabel === "High" ? "var(--accent-amber-text)" : stats.overallRiskLabel === "Medium" ? "var(--accent-amber-text)" : stats.overallRiskLabel === "Idle (Cleared)" ? "var(--text-muted)" : "var(--accent-emerald-text)";
      const kpis = [
        ["Total Network Events", `${stats.totalNetworkEvents} MB`, "var(--accent-cyan-text)"],
        ["Detected Threats", `${stats.detectedThreats}`, "var(--accent-amber-text)"],
        ["Blocked Connections", `${stats.blockedConnections}`, "var(--accent-emerald-text)"],
        ["Suspicious Login Events", `${stats.suspiciousLoginEvents}`, "var(--accent-rose-text)"],
        ["Malware Samples Analyzed", `${stats.malwareSamplesAnalyzed}`, "var(--accent-purple-text)"],
        ["Overall Security Risk", `${stats.overallRiskLabel} (${stats.overallRiskScore}/100)`, riskAccent]
      ];
      const charts = [];
      if (["ALL", "NETWORK", "FIREWALL"].includes(dashCategory)) charts.push(renderNetworkTrafficSvg(dashSnapshot.networkTraffic));
      if (["ALL", "THREATS", "MALWARE", "AUTH"].includes(dashCategory)) charts.push(renderThreatDetectionSvg(dashSnapshot.threatDetection));
      if (["ALL", "THREATS"].includes(dashCategory)) charts.push(renderAttackStatsSvg(dashSnapshot.attackStats));
      if (["ALL", "FIREWALL", "NETWORK"].includes(dashCategory)) charts.push(renderFirewallSvg(dashSnapshot.firewallActivity));
      if (["ALL", "MALWARE"].includes(dashCategory)) charts.push(renderMalwareDonutSvg(dashSnapshot.malwareDistribution));
      if (["ALL", "AUTH"].includes(dashCategory)) charts.push(renderLoginActivitySvg(dashSnapshot.loginActivity));
      charts.push(renderSecurityRiskSvg(dashSnapshot.securityRisk, stats.overallRiskLabel, stats.overallRiskScore));

      body.innerHTML = `
        <div class="card" data-testid="cyber_sim_disclaimer">
          <div class="section-head" style="flex-wrap:wrap;gap:8px;">
            <div>
              <div class="section-title" style="color:var(--accent-teal-text);">Security Analytics Dashboard</div>
              <div class="section-sub">DEMO DATA: Educational SOC telemetry generated from local defensive simulation datasets for safe learning and practice.</div>
            </div>
            <span class="cyber-sim-badge">SIMULATED DATA</span>
          </div>
        </div>

        <div class="cyber-dash-stats-grid">
          ${kpis.map(([lbl, val, col]) => `
            <div class="cyber-dash-kpi">
              <div class="cyber-dash-kpi-label">${escapeHtml(lbl)}</div>
              <div class="cyber-dash-kpi-val" style="color:${col};">${escapeHtml(val)}</div>
            </div>
          `).join("")}
        </div>

        <div class="card">
          <div class="section-title">Time Range &amp; Telemetry Filter</div>
          <div class="chip-row" style="margin-top:6px;">
            ${DASH_TIME_RANGES.map(tr => `<button class="chip ${dashTimeRange === tr.id ? "active" : ""}" onclick="CyberModule.selectDashTimeRange('${tr.id}')" type="button">${tr.label}</button>`).join("")}
          </div>
          <div class="h-scroll-chips" style="margin-top:6px;">
            ${DASH_CATEGORIES.map(c => `<button class="chip ${dashCategory === c.id ? "active" : ""}" onclick="CyberModule.selectDashCategory('${c.id}')" type="button">${escapeHtml(c.label)}</button>`).join("")}
          </div>
        </div>

        <div class="card" data-testid="cyber_simulation_zone_card">
          <div class="section-head">
            <div class="section-title">Interactive Simulation Zone</div>
            <span class="diff-badge ${dashSimActive ? "done" : ""}">${dashSimActive ? `LIVE SIM • TICK ${dashSimTick}` : `TICK ${dashSimTick}`}</span>
          </div>
          <div class="h-scroll-chips">
            ${DASH_SCENARIOS.map(sc => `<button class="chip ${dashScenario === sc.id ? "active" : ""}" onclick="CyberModule.selectDashScenario('${sc.id}')" type="button">${escapeHtml(sc.label)}</button>`).join("")}
          </div>
          <p class="section-sub" style="margin:6px 0;">${escapeHtml(scenObj.summary)}</p>
          <div style="display:flex;gap:8px;flex-wrap:wrap;">
            ${!dashSimActive
              ? `<button class="btn btn-emerald" onclick="CyberModule.startDashSim()" type="button">▶ Start Simulation</button>`
              : `<button class="btn" style="background:#BE123C;color:#fff;" onclick="CyberModule.stopDashSim()" type="button">⏹ Stop</button>`}
            <button class="btn btn-primary" onclick="CyberModule.stepDashSim()" type="button">⏭ Step</button>
            <button class="btn btn-outline" onclick="CyberModule.resetDashSim()" type="button">↺ Reset</button>
            <button class="btn btn-outline" style="color:var(--accent-rose-text);border-color:var(--rose-border);" onclick="CyberModule.clearDashSim()" type="button">🗑 Clear</button>
          </div>
          <div class="sample-box" style="margin-top:8px;">
            <div style="font-weight:800;font-size:0.76rem;color:var(--accent-teal-text);margin-bottom:6px;">Simulated Event Stream (DEMO DATA)</div>
            ${(dashSnapshot.simulationEvents || []).slice(0, 5).map(ev => `
              <div style="margin-bottom:5px;font-size:0.76rem;">
                <strong style="color:${ev.severity === "HIGH" ? "var(--accent-rose-text)" : ev.severity === "MEDIUM" ? "var(--accent-amber-text)" : "var(--accent-emerald-text)"};">[${escapeHtml(ev.timestamp)}] ${escapeHtml(ev.category)} • ${escapeHtml(ev.severity)}</strong>
                <div style="color:var(--text-secondary);">${escapeHtml(ev.summary)}</div>
              </div>
            `).join("")}
          </div>
        </div>

        <div class="cyber-dash-charts-grid">
          ${charts.join("")}
        </div>
      `;
    } else if (activeTab === "overview") {
      const roles = (data.roles || []).map(r => Array.isArray(r._pos) ? { title: r._pos[0], sub: r._pos[1], desc: r._pos[2] } : r);
      body.innerHTML = `
        <div class="grid-2">${(data.pillars || []).map(p => `
          <div class="sample-box"><div style="font-weight:800;color:var(--accent-teal-text);">${escapeHtml(p.title)}</div>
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
        <div class="grid-2">${(data.concepts || []).map((c, ci) => {
          const cKey = `concept_${c.number || ci + 1}`;
          const cDone = st.completedCyberTopicIds.includes(cKey);
          return `<div class="card">
            <div class="section-head"><div style="font-weight:800;font-size:0.88rem;">${c.number ? c.number + ". " : ""}${escapeHtml(c.title)}</div><span class="diff-badge">${escapeHtml(c.domainTag || c.level || "")}</span></div>
            <p style="font-size:0.78rem;color:var(--text-secondary);">${escapeHtml(c.definition || "")}</p>
            ${c.explanation ? `<p style="font-size:0.76rem;color:var(--text-secondary);">${escapeHtml(c.explanation)}</p>` : ""}
            ${Array.isArray(c.keyPrinciples) && c.keyPrinciples.length ? `<div class="sample-box" style="font-size:0.75rem;"><strong>Key Principles:</strong><ul style="padding-left:16px;margin-top:3px;">${c.keyPrinciples.map(k => `<li>${escapeHtml(k)}</li>`).join("")}</ul></div>` : ""}
            ${c.defensiveExample ? `<pre class="code-pre">${escapeHtml(c.defensiveExample)}</pre>` : ""}
            ${Array.isArray(c.commonMistakes) && c.commonMistakes.length ? `<div class="section-sub"><strong>Avoid:</strong> ${c.commonMistakes.map(escapeHtml).join(" • ")}</div>` : ""}
            <button class="btn ${cDone ? "btn-emerald" : "btn-outline"}" style="min-height:36px;" onclick="CyberModule.toggleTopicDone('${cKey}')" type="button">${cDone ? "✓ Concept Completed" : "Mark Concept Complete"}</button>
          </div>`;
        }).join("")}</div>
        <div class="grid-2">${roles.map(r => `<div class="card"><div style="font-weight:800;">${escapeHtml(r.title)}</div><div class="diff-badge">${escapeHtml(r.sub || "")}</div><p style="font-size:0.8rem;color:var(--text-secondary);">${escapeHtml(r.desc || "")}</p></div>`).join("")}</div>
      `;
    } else if (activeTab === "tools") {
      body.innerHTML = `
        <div class="card"><div class="section-title">Authorized Defensive Tools (${(data.tools || []).length})</div>
          <div class="grid-2">${(data.tools || []).map((t, ti) => {
            const tId = String(t.id || t.name || `tool_${ti}`);
            const isSim = revealedToolSimIds.has(tId);
            const isDone = st.completedCyberToolIds.includes(tId);
            const cmd = t.safeCommand || t.safeUsageExample || "";
            return `<div class="sample-box" style="display:flex;flex-direction:column;gap:6px;">
              <div class="section-head"><div style="font-weight:800;">${escapeHtml(t.name)}</div><span class="diff-badge">${escapeHtml(t.category || "")} • ${escapeHtml(t.level || "")}</span></div>
              <p style="font-size:0.78rem;color:var(--text-secondary);">${escapeHtml(t.purpose || "")}</p>
              ${cmd ? `<pre class="code-pre">${escapeHtml(cmd)}</pre>` : ""}
              <div style="display:flex;gap:6px;flex-wrap:wrap;">
                ${t.simulatedOutput ? `<button class="btn btn-primary" style="min-height:36px;font-size:0.75rem;" onclick="CyberModule.toggleToolSim('${escapeHtml(tId)}')" type="button">${isSim ? "Hide Output" : "▶ Simulate Output"}</button>` : ""}
                ${cmd ? `<button class="btn btn-outline" style="min-height:36px;font-size:0.75rem;" onclick="CyberModule.copyToolCmd(${ti})" type="button">${copiedToolIdx === ti ? "✓ Copied" : "Copy"}</button>` : ""}
                <button class="btn ${isDone ? "btn-emerald" : "btn-outline"}" style="min-height:36px;font-size:0.75rem;" onclick="CyberModule.toggleToolDone('${escapeHtml(tId)}')" type="button">${isDone ? "✓ Reviewed" : "Mark Done"}</button>
              </div>
              ${isSim && t.simulatedOutput ? `<div class="practice-console-card is-success"><div class="practice-console-head"><span class="practice-status-pill is-success">Simulated Safe Output</span></div><pre class="practice-console-text">${escapeHtml(t.simulatedOutput)}</pre></div>` : ""}
              ${t.safetyGuardrail ? `<div class="section-sub"><strong>Guardrail:</strong> ${escapeHtml(t.safetyGuardrail)}</div>` : ""}
            </div>`;
          }).join("")}</div>
        </div>
        <div class="card"><div class="section-title">Linux Security Guides (${(data.linuxGuides || []).length})</div>
          <div class="grid-2">${(data.linuxGuides || []).map((g, gi) => {
            const gId = String(g.id || `linux_${gi}`);
            const gDone = st.completedCyberLinuxIds.includes(gId);
            return `<div class="sample-box" style="display:flex;flex-direction:column;gap:6px;">
              <div class="section-head"><div style="font-weight:700;">${escapeHtml(g.title)}</div><span class="diff-badge">${escapeHtml(g.area || g.level || "")}</span></div>
              <p style="font-size:0.76rem;color:var(--text-secondary);">${escapeHtml(g.summary || "")}</p>
              ${(g.safeCommands || g.commands) ? `<pre class="code-pre">${escapeHtml(Array.isArray(g.safeCommands || g.commands) ? (g.safeCommands || g.commands).join("\n") : (g.safeCommands || g.commands))}</pre>` : ""}
              ${Array.isArray(g.hardeningChecklist) && g.hardeningChecklist.length ? `<ul style="padding-left:16px;font-size:0.74rem;color:var(--text-secondary);">${g.hardeningChecklist.map(h => `<li>${escapeHtml(h)}</li>`).join("")}</ul>` : ""}
              ${g.sampleOutput ? `<pre>${escapeHtml(g.sampleOutput)}</pre>` : ""}
              <button class="btn ${gDone ? "btn-emerald" : "btn-outline"}" style="min-height:36px;font-size:0.75rem;" onclick="CyberModule.toggleLinuxDone('${escapeHtml(gId)}')" type="button">${gDone ? "✓ Guide Reviewed" : "Mark Guide Reviewed"}</button>
            </div>`;
          }).join("")}</div>
        </div>
      `;
    } else if (activeTab === "networking") {
      const cidr = computeCidrInfo(cidrPrefix, cidrIpBase);
      const b64Enc = utf8ToBase64(cryptoInput);
      const b64Dec = cryptoB64DecodeInput.trim() ? base64ToUtf8(cryptoB64DecodeInput) : "";
      const caesarOut = applyCaesarShift(cryptoInput, cryptoCaesarShift);
      const pwEval = evaluatePasswordStrength(cryptoPwInput);

      body.innerHTML = `
        <div class="card">
          <div class="section-head">
            <div><div class="section-title">Safe Interactive Cryptography Workbench</div><div class="section-sub">Real WebCrypto SHA-256 / SHA-512, UTF-8 Base64 codec, Caesar cipher shift &amp; password entropy estimator</div></div>
          </div>
          <div class="grid-2" style="margin-top:6px;">
            <div class="sample-box" style="display:flex;flex-direction:column;gap:8px;">
              <label style="font-size:0.76rem;font-weight:800;">Plaintext Input</label>
              <input class="search-input" id="cyberCryptoPlainInput" value="${escapeHtml(cryptoInput)}" oninput="CyberModule.setCryptoInput(this.value)" placeholder="Enter plaintext payload..." />
              <div class="chip-row">
                <button class="chip ${cryptoHashAlgo === "SHA-256" ? "active" : ""}" onclick="CyberModule.setHashAlgo('SHA-256')" type="button">SHA-256</button>
                <button class="chip ${cryptoHashAlgo === "SHA-512" ? "active" : ""}" onclick="CyberModule.setHashAlgo('SHA-512')" type="button">SHA-512</button>
              </div>
              <pre class="code-pre" id="cyberWorkbenchHashOut">${escapeHtml(`${cryptoHashAlgo} Hex Digest:\n${cryptoHashHex || "Computing..."}`)}</pre>
              <pre class="code-pre" id="cyberWorkbenchB64Out">${escapeHtml(`Base64 Encoded (Encoding ≠ Encryption):\n${b64Enc}`)}</pre>
              <label style="font-size:0.76rem;font-weight:800;" id="cyberCaesarLabel">Classical Caesar Cipher Shift (+${cryptoCaesarShift}) — Educational Only</label>
              <input type="range" min="1" max="25" value="${cryptoCaesarShift}" oninput="CyberModule.setCaesarShift(this.value)" style="width:100%;accent-color:#0F766E;" />
              <div class="sample-box" id="cyberWorkbenchCaesarOut" style="font-family:monospace;font-size:0.78rem;">Shifted: ${escapeHtml(caesarOut)}</div>
            </div>
            <div class="sample-box" style="display:flex;flex-direction:column;gap:8px;">
              <label style="font-size:0.76rem;font-weight:800;">Decode Base64 Text</label>
              <input class="search-input" id="cyberCryptoB64DecodeInput" value="${escapeHtml(cryptoB64DecodeInput)}" oninput="CyberModule.setB64DecodeInput(this.value)" placeholder="Paste Base64 string to decode..." />
              <div class="sample-box" id="cyberWorkbenchB64DecOut" style="font-family:monospace;font-size:0.78rem;${cryptoB64DecodeInput.trim() ? "" : "display:none;"}">Decoded UTF-8: ${escapeHtml(b64Dec)}</div>
              <hr style="border:none;border-top:1px solid var(--border);margin:4px 0;"/>
              <label style="font-size:0.76rem;font-weight:800;">Password Strength &amp; Entropy Estimator</label>
              <input class="search-input" id="cyberPwStrengthInput" value="${escapeHtml(cryptoPwInput)}" oninput="CyberModule.setCryptoPwInput(this.value)" placeholder="Type passphrase to evaluate..." />
              <div class="result-box" id="cyberWorkbenchPwOut">
                <div><strong>Strength: ${escapeHtml(pwEval.label)}</strong> • ~${pwEval.bits} bits entropy (pool N=${pwEval.pool})</div>
                <div class="section-sub" style="margin-top:3px;">${escapeHtml(pwEval.feedback)}</div>
              </div>
            </div>
          </div>
        </div>

        <div class="card">
          <div class="section-head">
            <div><div class="section-title">Interactive CIDR &amp; Subnet Inspector (/8 – /32)</div><div class="section-sub">Adjust subnet prefix or sample IPv4 address to inspect masks, ranges &amp; usable host capacity</div></div>
            <span class="diff-badge done">/${cidr.prefix} • ${escapeHtml(cidr.scope)}</span>
          </div>
          <div style="display:flex;gap:8px;flex-wrap:wrap;align-items:center;">
            <input class="search-input" id="cyberCidrIpInput" style="flex:1;min-width:170px;" value="${escapeHtml(cidrIpBase)}" oninput="CyberModule.setCidrIp(this.value)" placeholder="192.168.10.45" />
            <button class="chip" onclick="CyberModule.setCidrPreset('10.0.0.5', 8)" type="button">10.0.0.0/8</button>
            <button class="chip" onclick="CyberModule.setCidrPreset('172.16.4.20', 12)" type="button">172.16.0.0/12</button>
            <button class="chip" onclick="CyberModule.setCidrPreset('192.168.10.45', 24)" type="button">192.168.10.0/24</button>
            <button class="chip" onclick="CyberModule.setCidrPreset('192.168.10.45', 28)" type="button">/28 Micro-Subnet</button>
          </div>
          <div style="margin:6px 0;">
            <div style="display:flex;justify-content:space-between;font-size:0.8rem;font-weight:700;"><span>CIDR Prefix Length: /${cidr.prefix}</span><span>Subnet Mask: ${cidr.mask}</span></div>
            <input type="range" min="8" max="32" value="${cidr.prefix}" oninput="CyberModule.setCidrPrefix(this.value)" style="width:100%;accent-color:#0F766E;" />
          </div>
          <div class="cyber-cidr-grid">
            <div class="sample-box"><strong>Network Address</strong><div class="section-sub">${cidr.network}/${cidr.prefix}</div></div>
            <div class="sample-box"><strong>Subnet Mask</strong><div class="section-sub">${cidr.mask}</div></div>
            <div class="sample-box"><strong>Wildcard Mask</strong><div class="section-sub">${cidr.wildcard}</div></div>
            <div class="sample-box"><strong>Broadcast Address</strong><div class="section-sub">${cidr.broadcast}</div></div>
            <div class="sample-box"><strong>Usable Host Range</strong><div class="section-sub">${cidr.firstHost} → ${cidr.lastHost}</div></div>
            <div class="sample-box"><strong>Usable Hosts (${cidr.ipClass})</strong><div class="section-sub">${cidr.usableHosts.toLocaleString()} usable / ${cidr.totalHosts.toLocaleString()} total</div></div>
          </div>
        </div>

        <div class="card"><div class="section-title">Networking Fundamentals (${(data.networkTopics || []).length})</div>
          <div class="grid-2">${(data.networkTopics || []).map((n, ni) => {
            const nId = String(n.id || `net_${ni}`);
            const nDone = st.completedCyberNetworkIds.includes(nId);
            return `<div class="sample-box" style="display:flex;flex-direction:column;gap:6px;">
              <div class="section-head"><div style="font-weight:700;">${escapeHtml(n.title)}</div><span class="diff-badge">${escapeHtml(n.protocolOrLayer || n.level || "")}</span></div>
              <p style="font-size:0.76rem;color:var(--text-secondary);">${escapeHtml(n.explanation || n.summary || "")}</p>
              ${Array.isArray(n.keyPorts) && n.keyPorts.length ? `<div class="section-sub"><strong>Key Ports:</strong> ${n.keyPorts.map(escapeHtml).join(", ")}</div>` : ""}
              ${n.inspectionExample ? `<pre class="code-pre">${escapeHtml(n.inspectionExample)}</pre>` : ""}
              ${Array.isArray(n.defensiveControls) && n.defensiveControls.length ? `<ul style="padding-left:16px;font-size:0.74rem;color:var(--text-secondary);">${n.defensiveControls.map(x => `<li>${escapeHtml(x)}</li>`).join("")}</ul>` : ""}
              <button class="btn ${nDone ? "btn-emerald" : "btn-outline"}" style="min-height:36px;font-size:0.75rem;" onclick="CyberModule.toggleNetworkDone('${escapeHtml(nId)}')" type="button">${nDone ? "✓ Topic Complete" : "Mark Network Topic Complete"}</button>
            </div>`;
          }).join("")}</div>
        </div>

        <div class="card"><div class="section-title">Cryptography Modules (${(data.cryptoConcepts || []).length})</div>
          <div class="grid-2">${(data.cryptoConcepts || []).map((c, ci) => {
            const cId = String(c.id || `crypto_${ci}`);
            const cDone = st.completedCyberCryptoIds.includes(cId);
            return `<div class="sample-box" style="display:flex;flex-direction:column;gap:6px;">
              <div class="section-head"><div style="font-weight:700;">${escapeHtml(c.title)}</div><span class="diff-badge">${escapeHtml(c.category || c.level || "")}</span></div>
              <p style="font-size:0.76rem;color:var(--text-secondary);">${escapeHtml(c.summary || c.description || "")}</p>
              ${Array.isArray(c.strengths) && c.strengths.length ? `<ul style="padding-left:16px;font-size:0.74rem;color:var(--accent-emerald-text);">${c.strengths.map(x => `<li>✓ ${escapeHtml(x)}</li>`).join("")}</ul>` : ""}
              ${Array.isArray(c.pitfallsToAvoid) && c.pitfallsToAvoid.length ? `<ul style="padding-left:16px;font-size:0.74rem;color:var(--accent-amber-text);">${c.pitfallsToAvoid.map(x => `<li>⚠ ${escapeHtml(x)}</li>`).join("")}</ul>` : ""}
              ${c.sampleUsage ? `<pre class="code-pre">${escapeHtml(c.sampleUsage)}</pre>` : ""}
              <button class="btn ${cDone ? "btn-emerald" : "btn-outline"}" style="min-height:36px;font-size:0.75rem;" onclick="CyberModule.toggleCryptoDone('${escapeHtml(cId)}')" type="button">${cDone ? "✓ Crypto Complete" : "Mark Crypto Topic Complete"}</button>
            </div>`;
          }).join("")}</div>
        </div>
      `;
      refreshCryptoDigest();
    } else if (activeTab === "python") {
      const allLabs = data.pythonLabs || [];
      const labs = selectedPyLevel === "ALL"
        ? allLabs
        : allLabs.filter(l => String(l.level || "").toUpperCase() === selectedPyLevel);
      const lab = allLabs[selectedPyIdx] || labs[0] || allLabs[0];
      const labDoneId = lab ? `prac_cyber_security_cyber_lab_${lab.number || selectedPyIdx + 1}` : "";
      const isLabDone = labDoneId && Array.isArray(appState?.solvedPracticeIds) && appState.solvedPracticeIds.includes(labDoneId);

      body.innerHTML = `
        <div class="card" style="margin-bottom:4px;">
          <div class="chip-row">
            ${["ALL", "BEGINNER", "INTERMEDIATE", "ADVANCED"].map(lv => `<button class="chip ${selectedPyLevel === lv ? "active" : ""}" onclick="CyberModule.setPyLevelFilter('${lv}')" type="button">${lv === "ALL" ? `All (${allLabs.length})` : lv}</button>`).join("")}
          </div>
        </div>
        <div class="grid-2">
          <div class="card" style="max-height:600px;overflow-y:auto;">
            <div class="section-title">Defensive Python Security Labs (${labs.length})</div>
            ${labs.map(l => {
              const origIdx = allLabs.indexOf(l);
              const lDone = Array.isArray(appState?.solvedPracticeIds) && appState.solvedPracticeIds.includes(`prac_cyber_security_cyber_lab_${l.number || origIdx + 1}`);
              return `<div class="dsa-list-item ${origIdx === selectedPyIdx ? "selected" : ""}" onclick="CyberModule.selectPyLab(${origIdx})">
                <div><div style="font-weight:700;font-size:0.82rem;">#${l.number || origIdx + 1} ${escapeHtml(l.title)}</div><div class="section-sub">${escapeHtml(l.level || "")}</div></div>
                <span class="diff-badge ${lDone ? "done" : ""}">${lDone ? "✓ Done" : "Lab"}</span>
              </div>`;
            }).join("")}
          </div>
          <div class="card" style="display:flex;flex-direction:column;gap:8px;">
            ${lab ? `
              <div class="section-head">
                <div class="section-title">${escapeHtml(lab.title)}</div>
                <div style="display:flex;gap:6px;align-items:center;">
                  <span class="diff-badge">${escapeHtml(lab.level || "")}</span>
                  <button class="btn ${isLabDone ? "btn-emerald" : "btn-outline"}" style="min-height:34px;font-size:0.74rem;" onclick="CyberModule.togglePyLabDone('${escapeHtml(labDoneId)}', '${escapeHtml(lab.title)}')" type="button">${isLabDone ? "✓ Completed" : "Mark Complete"}</button>
                </div>
              </div>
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
      const samples = data.codeSamples || [];
      const qCs = String(codeSampleSearch || "").trim().toLowerCase();
      const filteredSamples = samples.filter(cs => !qCs || `${cs.title || ""} ${cs.language || ""} ${cs.domainCategory || ""} ${cs.difficulty || ""} ${cs.problemDescription || ""} ${cs.explanation || ""}`.toLowerCase().includes(qCs));
      const useArt = typeof PBrainCLessonArt !== "undefined" && PBrainCLessonArt.renderProgramCardHtml && PBrainCLessonArt.renderSectionHeroHtml;
      if (useArt && codeSampleViewIdx >= 0 && samples[codeSampleViewIdx]) {
        const i = codeSampleViewIdx;
        const cs = samples[i];
        const mappedLang = typeof PBrainPracticeEngine !== "undefined" ? PBrainPracticeEngine.mapCyberLanguage(cs.language) : (cs.language || "python").toLowerCase();
        const sState = sampleRunState[i] || null;
        const dLow = String(cs.difficulty || "").toLowerCase();
        const diffCls = dLow === "beginner" || dLow === "easy" ? "is-easy" : (dLow === "intermediate" || dLow === "medium" ? "is-medium" : (dLow === "advanced" || dLow === "hard" ? "is-hard" : "is-core"));
        body.innerHTML = `
          <div class="c-prog-detail-shell" data-testid="cyber_program_detail_view">
            <div class="c-prog-detail-topbar">
              <button class="btn btn-outline c-prog-back-btn" onclick="CyberModule.backToCodeSamples()" type="button">← Back to Code Samples</button>
              <div class="c-prog-detail-topbar-right">
                <span class="c-prog-pos-pill">Sample ${i + 1} of ${samples.length}</span>
              </div>
            </div>
            <article class="card c-prog-detail-hero">
              <div class="c-prog-detail-badges">
                <span class="c-prog-num-badge">#${i + 1}</span>
                ${cs.difficulty ? `<span class="c-prog-diff-badge ${diffCls}">${escapeHtml(cs.difficulty)}</span>` : ""}
                <span class="c-prog-cat-badge">${escapeHtml(cs.language || "PYTHON")}</span>
                ${cs.domainCategory ? `<span class="c-prog-id-pill">${escapeHtml(cs.domainCategory)}</span>` : ""}
              </div>
              <h2 class="c-prog-detail-title">${escapeHtml(cs.title)}</h2>
              <div class="c-prog-detail-actions">
                <button class="btn btn-primary" onclick="CyberModule.runCodeSampleInline(${i}, '${escapeHtml(mappedLang)}')" ${sState && sState.running ? "disabled" : ""} type="button">${sState && sState.running ? "⏳ Running..." : "▶ Run Inline"}</button>
                <button class="btn btn-outline" onclick="openCoursePractice('cyber_security', 'cyber_sample_${i + 1}')" type="button">Practice Mode →</button>
              </div>
            </article>
            ${cs.problemDescription ? `<section class="card c-prog-detail-section"><div class="c-prog-sec-heading">Problem Statement</div><p class="c-prog-sec-body">${escapeHtml(cs.problemDescription)}</p></section>` : ""}
            ${cs.learningObjective ? `<section class="card c-prog-detail-section"><div class="c-prog-sec-heading">Learning Objective</div><p class="c-prog-sec-body">${escapeHtml(cs.learningObjective)}</p></section>` : ""}
            <section class="card c-prog-detail-section">
              <div class="c-prog-code-header">
                <div class="c-prog-sec-heading" style="margin:0;">${escapeHtml(cs.language || "PYTHON")} Source Code</div>
              </div>
              <pre class="code-pre c-prog-code-block">${escapeHtml(cs.code || cs.sourceCode || "")}</pre>
            </section>
            ${(cs.sampleInput || cs.expectedOutput) ? `
              <div class="c-prog-io-grid">
                <section class="card c-prog-detail-section c-prog-io-card"><div class="c-prog-sec-heading">Sample Input</div>${cs.sampleInput ? `<pre class="c-prog-io-pre">${escapeHtml(cs.sampleInput)}</pre>` : `<div class="c-prog-empty-note">No input required</div>`}</section>
                <section class="card c-prog-detail-section c-prog-io-card"><div class="c-prog-sec-heading">Expected Output</div>${cs.expectedOutput ? `<pre class="c-prog-io-pre is-output">${escapeHtml(cs.expectedOutput)}</pre>` : `<div class="c-prog-empty-note">No expected output recorded</div>`}</section>
              </div>` : ""}
            ${(cs.explanation || cs.purpose) ? `<section class="card c-prog-detail-section"><div class="c-prog-sec-heading">Explanation</div><p class="c-prog-sec-body">${escapeHtml(cs.explanation || cs.purpose)}</p></section>` : ""}
            ${sState && !sState.running && sState.out !== undefined ? `
              <div class="practice-console-card ${sState.isErr ? "is-error" : "is-success"}">
                <pre class="practice-console-text ${sState.isErr ? "is-error" : ""}">${escapeHtml(sState.out)}</pre>
              </div>` : ""}
            <div class="c-prog-detail-footer">
              <button class="btn btn-outline" type="button" ${i <= 0 ? "disabled" : ""} onclick="CyberModule.openCodeSample(${i - 1})">← Previous Sample</button>
              <button class="btn btn-outline" type="button" onclick="CyberModule.backToCodeSamples()">Back to Code Samples</button>
              <button class="btn btn-outline" type="button" ${i >= samples.length - 1 ? "disabled" : ""} onclick="CyberModule.openCodeSample(${i + 1})">Next Sample →</button>
            </div>
          </div>`;
      } else if (useArt) {
        body.innerHTML = `
          ${PBrainCLessonArt.renderSectionHeroHtml({
            isPrograms: true,
            testId: "cyber_programs_header",
            badgeText: "Sec",
            heading: `Cyber Security – ${samples.length} Code Samples`,
            subtitle: `${qCs ? `Showing ${filteredSamples.length} of ${samples.length} samples • ` : ""}Practical defensive security scripts with inline execution & practice mode`,
            searchId: "cyberCodeSearchInput",
            searchName: "pbrain_cyber_code_search",
            searchValue: codeSampleSearch,
            searchPlaceholder: `Search ${samples.length} Cyber Security samples...`,
            onSearch: "CyberModule.setCodeSampleSearch(this.value)",
            hasFilter: !!qCs,
            onReset: "CyberModule.setCodeSampleSearch('')"
          })}
          ${filteredSamples.length ? `
            <div class="c-lesson-cards-grid" data-testid="cyber_programs_grid">
              ${filteredSamples.map(cs => {
                const origIdx = samples.indexOf(cs);
                const dLow = String(cs.difficulty || "").toLowerCase();
                const diffCls = dLow === "beginner" || dLow === "easy" ? "is-easy" : (dLow === "intermediate" || dLow === "medium" ? "is-medium" : (dLow === "advanced" || dLow === "hard" ? "is-hard" : "is-core"));
                return PBrainCLessonArt.renderProgramCardHtml({
                  courseKey: "cyber_security",
                  item: cs,
                  idx: origIdx,
                  accent: "#0F766E",
                  badgeText: `${String(cs.language || "PY").toUpperCase()} SAMPLE • #${origIdx + 1}`,
                  diffLabel: cs.difficulty || "Core",
                  diffClass: diffCls,
                  title: cs.title,
                  shortDesc: cs.problemDescription || cs.explanation || cs.purpose || "",
                  actionLabel: "View Sample",
                  dataTestId: `cyber_sample_card_${origIdx + 1}`,
                  dataId: String(cs.id || `sample_${origIdx + 1}`),
                  onClick: `CyberModule.openCodeSample(${origIdx})`
                });
              }).join("")}
            </div>
            <div class="c-lessons-footer-bar">
              <span class="c-lessons-range-pill">${`1–${filteredSamples.length} of ${samples.length}`}</span>
            </div>` : `
            <div class="card">
              <div class="section-title">No Matching Code Samples</div>
              <p class="section-sub">Clear your search to view all ${samples.length} Cyber Security code samples.</p>
              <button class="btn btn-outline" style="align-self:flex-start;" onclick="CyberModule.setCodeSampleSearch('')" type="button">Reset Filters</button>
            </div>`}`;
      } else {
        body.innerHTML = `<div class="grid-2">${samples.map((cs, i) => {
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
      }
    } else if (activeTab === "drills") {
      const challenges = data.practiceChallenges || [];
      body.innerHTML = `
        <div class="card">
          <div class="section-title">Cyber Security Scenario Drills (${challenges.length})</div>
          <div class="section-sub">Analyze defensive artifacts, identify root causes, and choose the right remediation action.</div>
        </div>
        <div class="grid-2">${challenges.map((ch, ci) => `
          <div class="card"><div class="section-head"><div style="font-weight:800;font-size:0.88rem;">#${ch.number} ${escapeHtml(ch.title)}</div><span class="diff-badge">${escapeHtml(ch.level || "")}${ch.scenarioType ? " • " + escapeHtml(ch.scenarioType) : ""}</span></div>
          <p style="font-size:0.8rem;color:var(--text-secondary);">${escapeHtml(ch.scenarioPrompt || "")}</p>
          ${ch.artifactSnippet ? `<pre class="code-pre">${escapeHtml(ch.artifactSnippet)}</pre>` : ""}
          ${Array.isArray(ch.options) && ch.options.length ? `<div class="chip-row">${ch.options.map((o, oi) => `<button class="btn btn-outline" style="justify-content:flex-start;text-align:left;" onclick="CyberModule.checkChallengeMcq(${ci},${oi})" type="button">${String.fromCharCode(65 + oi)}. ${escapeHtml(o)}</button>`).join("")}</div><div id="cyber-ch-msg-${ci}" class="section-sub" style="font-weight:700;"></div>` : ""}
          ${ch.solutionExplanation || ch.remediationExplanation ? `<details><summary style="cursor:pointer;font-size:0.78rem;font-weight:700;color:var(--blue);">Show Root Cause &amp; Remediation</summary><div class="sample-box" style="margin-top:6px;font-size:0.78rem;">${escapeHtml(ch.remediationExplanation || ch.solutionExplanation)}</div></details>` : ""}
          </div>`).join("")}
        </div>
      `;
    } else if (activeTab === "quizzes") {
      const allQs = data.quizzes || [];
      const topicTags = ["All", ...new Set(allQs.map(q => q.topicTag).filter(Boolean))];
      const filteredQs = allQs.filter(q =>
        (quizLevelFilter === "ALL" || String(q.level || "").toUpperCase() === quizLevelFilter) &&
        (quizTopicFilter === "All" || q.topicTag === quizTopicFilter)
      );
      if (currentQuizIndex >= filteredQs.length) currentQuizIndex = Math.max(0, filteredQs.length - 1);
      const curQ = filteredQs[currentQuizIndex] || null;
      const curQId = curQ ? String(curQ.id || allQs.indexOf(curQ)) : "";
      const chosenOpt = curQ ? quizSelections[curQId] : undefined;
      const isSubmitted = curQ ? quizSubmittedIds.has(curQId) : false;
      const isCorrect = curQ && chosenOpt === curQ.correctIndex;
      const totalAns = quizSubmittedIds.size;
      const totalRight = allQs.filter(q => {
        const qId = String(q.id || allQs.indexOf(q));
        return quizSubmittedIds.has(qId) && quizSelections[qId] === q.correctIndex;
      }).length;

      const allQa = data.interviews || [];
      const qaCats = ["All", ...new Set(allQa.map(x => x.category).filter(Boolean))];
      const qaQuery = qaSearchQuery.trim().toLowerCase();
      const filteredQa = allQa.filter(iv => {
        const catOk = qaCategoryFilter === "All" || iv.category === qaCategoryFilter;
        const qOk = !qaQuery ||
          String(iv.question || "").toLowerCase().includes(qaQuery) ||
          String(iv.answer || "").toLowerCase().includes(qaQuery) ||
          String(iv.category || "").toLowerCase().includes(qaQuery);
        return catOk && qOk;
      });

      body.innerHTML = `
        <div class="card">
          <div class="section-head" style="flex-wrap:wrap;gap:8px;">
            <div>
              <div class="section-title">Cyber Security Quiz Zone (${allQs.length} Qs)</div>
              <div class="section-sub">Session Score: ${totalRight} / ${totalAns} answered • Best: ${st.cyberBestQuizPct}%</div>
            </div>
            <button class="btn btn-outline" style="min-height:36px;" onclick="CyberModule.retakeQuiz()" type="button">↺ Retake</button>
          </div>
          <div class="chip-row" style="margin-top:6px;">
            ${["ALL", "BEGINNER", "INTERMEDIATE", "ADVANCED"].map(lv => `<button class="chip ${quizLevelFilter === lv ? "active" : ""}" onclick="CyberModule.setQuizLevel('${lv}')" type="button">${lv === "ALL" ? `All (${allQs.length})` : lv}</button>`).join("")}
          </div>
          <div class="h-scroll-chips" style="margin-top:6px;">
            ${topicTags.map(tg => `<button class="chip ${quizTopicFilter === tg ? "active" : ""}" onclick="CyberModule.setQuizTopicTag('${escapeHtml(tg)}')" type="button">${escapeHtml(tg)}</button>`).join("")}
          </div>
        </div>

        ${curQ ? `
          <div class="card">
            <div class="section-head">
              <strong style="color:var(--accent-teal-text);font-size:0.84rem;">Question ${currentQuizIndex + 1} of ${filteredQs.length} • ${escapeHtml(curQ.topicTag || "General")}</strong>
              <span class="diff-badge">${escapeHtml(curQ.level || "")}</span>
            </div>
            <div style="font-weight:800;font-size:0.95rem;margin:6px 0;">${escapeHtml(curQ.question)}</div>
            <div class="practice-options-stack">
              ${(curQ.options || []).map((o, oi) => {
                const letter = ["A", "B", "C", "D"][oi] || String(oi + 1);
                const sel = chosenOpt === oi;
                let cls = "practice-option-btn";
                if (isSubmitted) {
                  if (oi === curQ.correctIndex) cls += " is-correct";
                  else if (sel) cls += " is-wrong";
                } else if (sel) {
                  cls += " active";
                }
                return `<button class="${cls}" ${isSubmitted ? "disabled" : ""} onclick="CyberModule.selectQuizOpt('${escapeHtml(curQId)}', ${oi})" type="button">
                  <span class="practice-option-key">${letter}.</span>
                  <span class="practice-option-text">${escapeHtml(o)}</span>
                  ${isSubmitted && oi === curQ.correctIndex ? `<span class="practice-option-mark">✓</span>` : (isSubmitted && sel ? `<span class="practice-option-mark">✕</span>` : "")}
                </button>`;
              }).join("")}
            </div>
            <div style="display:flex;gap:8px;margin-top:10px;flex-wrap:wrap;">
              <button class="btn btn-outline" ${currentQuizIndex <= 0 ? "disabled" : ""} onclick="CyberModule.setQuizIndex(${currentQuizIndex - 1})" type="button">← Prev</button>
              <button class="btn btn-primary" style="flex:1;" ${isSubmitted || chosenOpt === undefined ? "disabled" : ""} onclick="CyberModule.submitQuizAnswer('${escapeHtml(curQId)}')" type="button">${isSubmitted ? "Submitted" : "Check Answer"}</button>
              <button class="btn btn-outline" ${currentQuizIndex >= filteredQs.length - 1 ? "disabled" : ""} onclick="CyberModule.setQuizIndex(${currentQuizIndex + 1})" type="button">Next →</button>
            </div>
            ${isSubmitted ? `
              <div class="practice-explanation-box ${isCorrect ? "output" : "bug"}" style="margin-top:8px;">
                <strong>${isCorrect ? "✓ Correct!" : `✕ Incorrect — Correct: ${["A", "B", "C", "D"][curQ.correctIndex] || ""}`}</strong>
                <div style="margin-top:4px;">${escapeHtml(curQ.explanation || "")}</div>
              </div>
            ` : ""}
          </div>
        ` : `<div class="card"><div class="section-sub">No quiz questions match current level/topic filters.</div></div>`}

        ${(() => {
          const ivSum = (typeof PBrainInterview !== "undefined" && PBrainInterview.getCategorySummary)
            ? PBrainInterview.getCategorySummary("cyber_security")
            : { total: 50, solved: 0, pct: 0, accuracy: 0 };
          return `
            <div class="card iv-course-mcq-banner" style="--iv-accent:#0F766E;">
              <div class="section-head" style="flex-wrap:wrap;gap:10px;">
                <div>
                  <div class="iv-course-kicker">UPDATED CAMPUS INTERVIEW BANK</div>
                  <div class="section-title">🛡️ Cyber Security Interview MCQs (50 Verified Questions)</div>
                  <div class="section-sub">Topic &amp; difficulty filters, explanations, score tracker &amp; mastery (${ivSum.solved}/${ivSum.total} solved${ivSum.solved > 0 ? ` • ${ivSum.accuracy}% accuracy` : ""})</div>
                </div>
                <div style="display:flex;gap:8px;flex-wrap:wrap;">
                  <button class="btn btn-primary iv-touch-btn" data-testid="cyber_open_interview_mcq" onclick="openCampusInterviewCategory('cyber_security', 'all')" type="button">Practice 50 Interview MCQs →</button>
                  <button class="btn btn-outline iv-touch-btn" onclick="openCampusInterviewCategory('cyber_security', 'random')" type="button">🎲 Quick 15</button>
                </div>
              </div>
            </div>`;
        })()}

        <div class="card">
          <div class="section-head">
            <div class="section-title">Cyber Security Viva &amp; Interview Reference (${filteredQa.length} / ${allQa.length})</div>
            <span class="diff-badge done">${st.reviewedCyberQaIds.length} Reviewed</span>
          </div>
          <input class="search-input" id="cyberQaSearchInput" value="${escapeHtml(qaSearchQuery)}" placeholder="Search interview &amp; viva questions..." oninput="CyberModule.setQaSearch(this.value)" />
          <div class="h-scroll-chips" style="margin-top:6px;">
            ${qaCats.map(cat => `<button class="chip ${qaCategoryFilter === cat ? "active" : ""}" onclick="CyberModule.setQaCategory('${escapeHtml(cat)}')" type="button">${escapeHtml(cat)}</button>`).join("")}
          </div>
          <div style="display:flex;flex-direction:column;gap:8px;margin-top:10px;">
            ${filteredQa.map((iv, idx) => {
              const qaId = String(iv.id || `qa_${idx}`);
              const rev = st.reviewedCyberQaIds.includes(qaId);
              return `<div class="sample-box">
                <div class="section-head" style="gap:8px;flex-wrap:wrap;">
                  <div style="font-weight:800;font-size:0.84rem;flex:1;">Q${iv.number || idx + 1}. ${escapeHtml(iv.question)}</div>
                  <div style="display:flex;gap:6px;align-items:center;">
                    <span class="diff-badge">${escapeHtml(iv.category || iv.level || "")}</span>
                    <button class="btn ${rev ? "btn-emerald" : "btn-outline"}" style="min-height:34px;font-size:0.74rem;" onclick="CyberModule.toggleQaReviewed('${escapeHtml(qaId)}')" type="button">${rev ? "✓ Reviewed" : "Mark Reviewed"}</button>
                  </div>
                </div>
                <p style="font-size:0.78rem;color:var(--text-secondary);margin-top:4px;">${escapeHtml(iv.answer || iv.modelAnswer || "")}</p>
                ${iv.keyTakeaway ? `<div class="section-sub" style="margin-top:3px;"><strong>Takeaway:</strong> ${escapeHtml(iv.keyTakeaway)}</div>` : ""}
              </div>`;
            }).join("")}
          </div>
        </div>
      `;
    } else if (activeTab === "notes") {
      const nQuery = cyberNotesSearch.trim().toLowerCase();
      const sortedNotes = [...st.cyberStudyNotes].sort((a, b) => Number(!!b.isPinned) - Number(!!a.isPinned) || (b.updatedAt || 0) - (a.updatedAt || 0));
      const filteredNotes = sortedNotes.filter(n =>
        !nQuery ||
        String(n.title || "").toLowerCase().includes(nQuery) ||
        String(n.tag || "").toLowerCase().includes(nQuery) ||
        String(n.content || "").toLowerCase().includes(nQuery)
      );

      body.innerHTML = `
        <div class="card">
          <div class="cyber-notes-toolbar">
            <input class="search-input" id="cyberNotesSearchInput" style="flex:1;min-width:200px;" value="${escapeHtml(cyberNotesSearch)}" placeholder="Search saved security notes..." oninput="CyberModule.setNotesSearch(this.value)" />
            <button class="btn btn-primary" onclick="CyberModule.openNewNote()" type="button">+ Add Security Note</button>
          </div>
        </div>

        ${noteEditorOpen ? `
          <div class="card" data-testid="cyber_note_editor_card">
            <div class="section-title">${editingNoteId ? "Edit Security Note" : "New Security Note"}</div>
            <input class="search-input" id="cyberNoteTitleInput" value="${escapeHtml(noteTitleDraft)}" placeholder="Title (e.g., TLS 1.3 Checklist)" oninput="CyberModule.updateNoteDraft('title', this.value)" />
            <input class="search-input" id="cyberNoteTagInput" value="${escapeHtml(noteTagDraft)}" placeholder="Topic Tag (e.g., Linux, TLS, AppSec)" oninput="CyberModule.updateNoteDraft('tag', this.value)" />
            <textarea class="code-editor" id="cyberNoteContentInput" style="min-height:110px;" placeholder="Write hardening commands, port notes, or study summary..." oninput="CyberModule.updateNoteDraft('content', this.value)">${escapeHtml(noteContentDraft)}</textarea>
            <div style="display:flex;gap:8px;justify-content:flex-end;">
              <button class="btn btn-outline" onclick="CyberModule.cancelNoteEdit()" type="button">Cancel</button>
              <button class="btn btn-emerald" onclick="CyberModule.saveNote()" type="button">Save Note</button>
            </div>
          </div>
        ` : ""}

        ${filteredNotes.length ? filteredNotes.map(note => `
          <article class="card cyber-note-card ${note.isPinned ? "is-pinned" : ""}">
            <div class="section-head" style="gap:8px;flex-wrap:wrap;">
              <div>
                <div class="section-title">${escapeHtml(note.title || "Untitled Note")}</div>
                <span class="diff-badge">${escapeHtml(note.tag || "General")}${note.isPinned ? " • 📌 Pinned" : ""}</span>
              </div>
              <div style="display:flex;gap:6px;">
                <button class="btn ${note.isPinned ? "btn-indigo" : "btn-outline"}" style="min-height:34px;font-size:0.74rem;" onclick="CyberModule.togglePinNote('${escapeHtml(note.id)}')" type="button">${note.isPinned ? "Unpin" : "📌 Pin"}</button>
                <button class="btn btn-outline" style="min-height:34px;font-size:0.74rem;" onclick="CyberModule.editNote('${escapeHtml(note.id)}')" type="button">Edit</button>
                <button class="btn btn-outline" style="min-height:34px;font-size:0.74rem;color:var(--accent-rose-text);" onclick="CyberModule.deleteNote('${escapeHtml(note.id)}')" type="button">Delete</button>
              </div>
            </div>
            <p style="font-size:0.82rem;color:var(--text-secondary);white-space:pre-wrap;margin-top:6px;">${escapeHtml(note.content || "")}</p>
          </article>
        `).join("") : `
          <div class="card">
            <div class="section-title">No Cyber Security Notes Yet</div>
            <p class="section-sub">Save hardening commands, port reminders, TLS checklists, and study summaries right here.</p>
          </div>
        `}
      `;
    } else if (activeTab === "progress") {
      const p = computeCyberProgress(data);
      const metrics = [
        ["Info Zone Topics", p.doneTopics, p.totalTopics],
        ["Concepts & Fundamentals", p.doneConcepts, p.totalConcepts],
        ["Cyber Security Tools", p.doneTools, p.totalTools],
        ["Linux Security Guides", p.doneLinux, p.totalLinux],
        ["Networking Fundamentals", p.doneNetwork, p.totalNetwork],
        ["Cryptography Modules", p.doneCrypto, p.totalCrypto],
        ["Python Security Labs", p.doneLabs, p.totalLabs],
        ["Security Code Samples", p.doneSamples, p.totalSamples],
        ["Quiz Questions Answered", p.doneQuizzes, p.totalQuizzes],
        ["Viva & Interview Q&As", p.doneQa, p.totalQa]
      ];
      body.innerHTML = `
        <div class="card">
          <div class="section-head">
            <div><div class="section-title" style="color:var(--accent-teal-text);">Overall Cyber Security Mastery: ${p.overallPct}%</div><div class="section-sub">Best Quiz Score: ${p.bestQuizPct}% • Saved Study Notes: ${p.notesCount}</div></div>
            <button class="btn btn-outline" style="min-height:36px;" onclick="CyberModule.resetProgress()" type="button">Reset Cyber Progress</button>
          </div>
          <div class="progress-track"><div class="progress-fill" style="width:${p.overallPct}%;background:#0F766E;"></div></div>
        </div>
        <div class="grid-2">
          ${metrics.map(([lbl, done, tot]) => {
            const pct = Math.min(100, Math.round((done / Math.max(1, tot)) * 100));
            return `<div class="card">
              <div class="section-head"><strong>${escapeHtml(lbl)}</strong><span class="diff-badge ${done >= tot && tot > 0 ? "done" : ""}">${done} / ${tot}</span></div>
              <div class="progress-track"><div class="progress-fill" style="width:${pct}%;background:#0D9488;"></div></div>
            </div>`;
          }).join("")}
        </div>
      `;
    }

    if (focusId && ["cyberInfoSearchInput", "cyberQaSearchInput", "cyberNotesSearchInput", "cyberCidrIpInput"].includes(focusId)) {
      const el = document.getElementById(focusId);
      if (el) {
        el.focus();
        if (focusSel !== null && typeof el.setSelectionRange === "function") el.setSelectionRange(focusSel, focusSel);
      }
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
    renderProgressStrip(cyberData);
    renderTabs(cyberData);
    renderBody(cyberData);
    if (activeTab === "python" && pyResultRaw && !pyResultRaw.isHtmlPreview && typeof PBrainVisuals !== "undefined") {
      const vh = document.getElementById("cyberPyVisualHost");
      if (vh) PBrainVisuals.renderExecutionVisuals(vh, pyResultRaw);
    }
    if (activeTab === "info" && activeInfoTopicNumber !== null && typeof PBrainVisuals !== "undefined") {
      const rState = cyberTopicRunState[`topic_${activeInfoTopicNumber}`];
      const tvh = document.getElementById("cyberTopicVisualHost");
      if (tvh && rState && !rState.running && rState.res && !rState.res.isHtmlPreview) {
        PBrainVisuals.renderExecutionVisuals(tvh, rState.res);
      }
    }
  }

  return {
    render,
    computeSha256,
    checkPasswordEntropy,
    computeCidrInfo,
    applyCaesarShift,
    evaluatePasswordStrength,
    utf8ToBase64,
    base64ToUtf8,
    buildDashboardBaseline,
    clearDashboardSnapshot,
    stepDashboardSimulation,
    computeDashboardStats,
    getState: () => ({ activeTab, activeInfoTopicNumber, dashTimeRange, dashCategory, dashScenario, dashSimTick, dashSimActive }),
    setTab(t) {
      const normalized = t === "topics" ? "info" : t;
      const valid = ["info", "dashboard", "tools", "networking", "python", "code", "drills", "quizzes"];
      const nextTab = valid.includes(normalized) ? normalized : "info";
      if (activeTab === "dashboard" && nextTab !== "dashboard") stopDashboardSim();
      activeTab = nextTab;
      if (nextTab === "info") activeInfoTopicNumber = null;
      render();
      notifyCyberRouteSync(true);
    },
    openInfoTopic(numOrId) {
      activeTab = "info";
      if (!cyberData) {
        pendingInfoTopicTarget = numOrId;
        const parsed = Number(String(numOrId).replace(/^topic_/i, ""));
        if (Number.isFinite(parsed) && parsed > 0) activeInfoTopicNumber = parsed;
        render();
        notifyCyberRouteSync(true);
        return;
      }
      const topics = cyberData.infoTopics || [];
      const targetStr = String(numOrId || "").replace(/^topic_/i, "");
      const idx = topics.findIndex((t, i) =>
        String(t.number || i + 1) === targetStr || String(t.id || "") === String(numOrId) || String(t.id || "") === targetStr
      );
      const chosen = idx >= 0 ? topics[idx] : topics[0];
      if (chosen) {
        const chosenIdx = topics.indexOf(chosen);
        selectedTopicIdx = chosenIdx;
        activeInfoTopicNumber = Number(chosen.number || chosenIdx + 1);
      }
      const vp = document.getElementById("mainViewport");
      if (vp) vp.scrollTop = 0;
      render();
      notifyCyberRouteSync(true);
    },
    closeInfoTopic() {
      activeInfoTopicNumber = null;
      activeTab = "info";
      const vp = document.getElementById("mainViewport");
      if (vp) vp.scrollTop = 0;
      render();
      notifyCyberRouteSync("back");
    },
    stepInfoTopic(delta) {
      const topics = (cyberData && cyberData.infoTopics) || [];
      if (!topics.length) return;
      const curIdx = topics.findIndex((t, i) => Number(t.number || i + 1) === Number(activeInfoTopicNumber));
      const nextIdx = Math.max(0, Math.min(topics.length - 1, (curIdx >= 0 ? curIdx : 0) + delta));
      selectedTopicIdx = nextIdx;
      activeInfoTopicNumber = Number(topics[nextIdx].number || nextIdx + 1);
      const vp = document.getElementById("mainViewport");
      if (vp) vp.scrollTop = 0;
      render();
      notifyCyberRouteSync();
    },
    onInfoTopicCodeInput(val) {
      const rState = activeInfoTopicNumber !== null ? cyberTopicRunState[`topic_${activeInfoTopicNumber}`] : null;
      if (rState) rState.code = val;
    },
    onInfoTopicStdinInput(val) {
      const rState = activeInfoTopicNumber !== null ? cyberTopicRunState[`topic_${activeInfoTopicNumber}`] : null;
      if (rState) rState.stdin = val;
    },
    getActiveTopicCode() {
      const rState = activeInfoTopicNumber !== null ? cyberTopicRunState[`topic_${activeInfoTopicNumber}`] : null;
      return rState ? rState.code : "";
    },
    getActiveTopicStdin() {
      const rState = activeInfoTopicNumber !== null ? cyberTopicRunState[`topic_${activeInfoTopicNumber}`] : null;
      return rState ? rState.stdin : "";
    },
    resetInfoTopicCode() {
      if (activeInfoTopicNumber === null) return;
      delete cyberTopicRunState[`topic_${activeInfoTopicNumber}`];
      render();
    },
    async runInfoTopicCode() {
      if (activeInfoTopicNumber === null) return;
      const key = `topic_${activeInfoTopicNumber}`;
      const rState = cyberTopicRunState[key];
      if (!rState || rState.running) return;
      const ed = document.getElementById("cyberTopicCodeEditor");
      const stInp = document.getElementById("cyberTopicStdinInput");
      if (ed) rState.code = ed.value;
      if (stInp) rState.stdin = stInp.value;
      rState.running = true;
      rState.res = null;
      render();
      try {
        rState.res = await PBrainCompiler.execute(rState.lang || "python", rState.code, rState.stdin || "");
        if (rState.res && rState.res.success && typeof recordActivity === "function") {
          recordActivity(`Ran Cyber Security lab (${rState.lang.toUpperCase()}): ${rState.title}`);
        }
      } catch (e) {
        rState.res = { success: false, stdout: "", stderr: (e && e.message) || String(e), runtimeError: (e && e.message) || String(e) };
      }
      rState.running = false;
      render();
    },
    selectDashTimeRange(rangeId) {
      stopDashboardSim();
      dashTimeRange = rangeId || "H24";
      dashSimTick = 0;
      dashSnapshot = buildDashboardBaseline(dashTimeRange, dashCategory);
      render();
    },
    selectDashCategory(catId) {
      dashCategory = catId || "ALL";
      dashSnapshot = { ...dashSnapshot, categoryFilter: dashCategory };
      render();
    },
    selectDashScenario(scId) {
      dashScenario = scId || "TRAFFIC_SPIKE";
      render();
    },
    stepDashSim() {
      dashSimTick += 1;
      dashSnapshot = stepDashboardSimulation(dashSnapshot, dashScenario, dashSimTick);
      render();
    },
    startDashSim() {
      if (dashSimActive) return;
      dashSimActive = true;
      dashSimTick += 1;
      dashSnapshot = stepDashboardSimulation(dashSnapshot, dashScenario, dashSimTick);
      render();
      let remaining = 5;
      dashTimer = setInterval(() => {
        if (!dashSimActive || remaining <= 0) {
          stopDashboardSim();
          render();
          return;
        }
        remaining -= 1;
        dashSimTick += 1;
        dashSnapshot = stepDashboardSimulation(dashSnapshot, dashScenario, dashSimTick);
        render();
      }, 1400);
    },
    stopDashSim() {
      stopDashboardSim();
      render();
    },
    resetDashSim() {
      stopDashboardSim();
      dashSimTick = 0;
      dashSnapshot = buildDashboardBaseline(dashTimeRange, dashCategory);
      render();
    },
    clearDashSim() {
      stopDashboardSim();
      dashSimTick = 0;
      dashSnapshot = clearDashboardSnapshot(dashTimeRange, dashCategory);
      render();
    },
    setCryptoInput(val) {
      cryptoInput = val || "";
      const b64Out = document.getElementById("cyberWorkbenchB64Out");
      if (b64Out) b64Out.textContent = `Base64 Encoded (Encoding ≠ Encryption):\n${utf8ToBase64(cryptoInput)}`;
      const cOut = document.getElementById("cyberWorkbenchCaesarOut");
      if (cOut) cOut.textContent = `Shifted: ${applyCaesarShift(cryptoInput, cryptoCaesarShift)}`;
      refreshCryptoDigest();
    },
    setHashAlgo(algo) {
      cryptoHashAlgo = algo === "SHA-512" ? "SHA-512" : "SHA-256";
      renderBody(cyberData);
    },
    setB64DecodeInput(val) {
      cryptoB64DecodeInput = val || "";
      const out = document.getElementById("cyberWorkbenchB64DecOut");
      if (out) {
        if (cryptoB64DecodeInput.trim()) {
          out.style.display = "block";
          out.textContent = `Decoded UTF-8: ${base64ToUtf8(cryptoB64DecodeInput)}`;
        } else {
          out.style.display = "none";
        }
      }
    },
    setCaesarShift(val) {
      cryptoCaesarShift = Math.max(1, Math.min(25, parseInt(val, 10) || 3));
      const lbl = document.getElementById("cyberCaesarLabel");
      if (lbl) lbl.textContent = `Classical Caesar Cipher Shift (+${cryptoCaesarShift}) — Educational Only`;
      const cOut = document.getElementById("cyberWorkbenchCaesarOut");
      if (cOut) cOut.textContent = `Shifted: ${applyCaesarShift(cryptoInput, cryptoCaesarShift)}`;
    },
    setCryptoPwInput(val) {
      cryptoPwInput = val || "";
      const out = document.getElementById("cyberWorkbenchPwOut");
      if (out) {
        const pwEval = evaluatePasswordStrength(cryptoPwInput);
        out.innerHTML = `<div><strong>Strength: ${escapeHtml(pwEval.label)}</strong> • ~${pwEval.bits} bits entropy (pool N=${pwEval.pool})</div><div class="section-sub" style="margin-top:3px;">${escapeHtml(pwEval.feedback)}</div>`;
      }
    },
    setInfoSearch(q) { infoSearchQuery = q || ""; render(); },
    setInfoLevel(lv) { infoLevelFilter = lv || "ALL"; render(); },
    setInfoModule(mod) { infoModuleFilter = mod || "ALL"; render(); },
    resetInfoFilters() { infoSearchQuery = ""; infoLevelFilter = "ALL"; infoModuleFilter = "ALL"; render(); },
    setCodeSampleSearch(q) { codeSampleSearch = q || ""; render(); },
    openCodeSample(idx) {
      codeSampleViewIdx = Number(idx);
      render();
      const vp = document.getElementById("mainViewport");
      if (vp) vp.scrollTop = 0;
    },
    backToCodeSamples() {
      codeSampleViewIdx = -1;
      render();
    },
    toggleTopicExpand(key, idx) {
      selectedTopicIdx = idx;
      if (infoExpandedIds.has(key)) infoExpandedIds.delete(key);
      else infoExpandedIds.add(key);
      render();
    },
    toggleTopicDone(key) {
      const st = ensureCyberState();
      if (st.completedCyberTopicIds.includes(key)) {
        st.completedCyberTopicIds = st.completedCyberTopicIds.filter(x => x !== key);
      } else {
        st.completedCyberTopicIds.push(key);
      }
      if (typeof saveAppState === "function") saveAppState();
      render();
    },
    toggleToolSim(id) {
      if (revealedToolSimIds.has(id)) revealedToolSimIds.delete(id);
      else revealedToolSimIds.add(id);
      render();
    },
    copyToolCmd(idx) {
      const t = (cyberData?.tools || [])[idx];
      const cmd = t ? (t.safeCommand || t.safeUsageExample || "") : "";
      if (cmd && typeof navigator !== "undefined" && navigator.clipboard) {
        navigator.clipboard.writeText(cmd);
      }
      copiedToolIdx = idx;
      render();
      setTimeout(() => { copiedToolIdx = -1; render(); }, 1200);
    },
    toggleToolDone(id) {
      const st = ensureCyberState();
      if (st.completedCyberToolIds.includes(id)) {
        st.completedCyberToolIds = st.completedCyberToolIds.filter(x => x !== id);
      } else {
        st.completedCyberToolIds.push(id);
      }
      if (typeof saveAppState === "function") saveAppState();
      render();
    },
    toggleLinuxDone(id) {
      const st = ensureCyberState();
      if (st.completedCyberLinuxIds.includes(id)) {
        st.completedCyberLinuxIds = st.completedCyberLinuxIds.filter(x => x !== id);
      } else {
        st.completedCyberLinuxIds.push(id);
      }
      if (typeof saveAppState === "function") saveAppState();
      render();
    },
    toggleNetworkDone(id) {
      const st = ensureCyberState();
      if (st.completedCyberNetworkIds.includes(id)) {
        st.completedCyberNetworkIds = st.completedCyberNetworkIds.filter(x => x !== id);
      } else {
        st.completedCyberNetworkIds.push(id);
      }
      if (typeof saveAppState === "function") saveAppState();
      render();
    },
    toggleCryptoDone(id) {
      const st = ensureCyberState();
      if (st.completedCyberCryptoIds.includes(id)) {
        st.completedCyberCryptoIds = st.completedCyberCryptoIds.filter(x => x !== id);
      } else {
        st.completedCyberCryptoIds.push(id);
      }
      if (typeof saveAppState === "function") saveAppState();
      render();
    },
    setCidrPrefix(val) { cidrPrefix = Math.max(8, Math.min(32, parseInt(val, 10) || 24)); render(); },
    setCidrIp(val) { cidrIpBase = val; render(); },
    setCidrPreset(ip, prefix) { cidrIpBase = ip; cidrPrefix = prefix; render(); },
    setPyLevelFilter(lv) {
      selectedPyLevel = lv || "ALL";
      const allLabs = cyberData?.pythonLabs || [];
      const matching = selectedPyLevel === "ALL" ? allLabs : allLabs.filter(l => String(l.level || "").toUpperCase() === selectedPyLevel);
      if (matching.length && !matching.includes(allLabs[selectedPyIdx])) {
        selectedPyIdx = allLabs.indexOf(matching[0]);
        pyRunOut = null; pyResultRaw = null; pyRunIsErr = false;
      }
      render();
    },
    togglePyLabDone(solveId, title) {
      if (typeof appState === "undefined") return;
      if (!Array.isArray(appState.solvedPracticeIds)) appState.solvedPracticeIds = [];
      if (appState.solvedPracticeIds.includes(solveId)) {
        appState.solvedPracticeIds = appState.solvedPracticeIds.filter(x => x !== solveId);
        if (typeof saveAppState === "function") saveAppState();
      } else if (typeof PBrainProfile !== "undefined" && PBrainProfile.recordPracticeSolved) {
        PBrainProfile.recordPracticeSolved(solveId, title || "Python Security Lab", "python");
      } else {
        appState.solvedPracticeIds.push(solveId);
        if (typeof saveAppState === "function") saveAppState();
      }
      render();
    },
    setQuizLevel(lv) { quizLevelFilter = lv || "ALL"; currentQuizIndex = 0; render(); },
    setQuizTopicTag(tg) { quizTopicFilter = tg || "All"; currentQuizIndex = 0; render(); },
    setQuizIndex(idx) { currentQuizIndex = Math.max(0, Number(idx) || 0); render(); },
    selectQuizOpt(qId, optIdx) {
      if (quizSubmittedIds.has(qId)) return;
      quizSelections[qId] = optIdx;
      render();
    },
    submitQuizAnswer(qId) {
      if (quizSelections[qId] === undefined) return;
      quizSubmittedIds.add(qId);
      const allQs = cyberData?.quizzes || [];
      const qi = allQs.findIndex(q => String(q.id || allQs.indexOf(q)) === qId);
      const q = allQs[qi];
      const st = ensureCyberState();
      if (q && quizSelections[qId] === q.correctIndex) {
        if (typeof recordActivity === "function") recordActivity(`Answered Cyber Security quiz #${qi + 1}`);
        if (typeof PBrainProfile !== "undefined" && PBrainProfile.recordPracticeSolved) {
          PBrainProfile.recordPracticeSolved(`cyber_q_${qi}`, `Cyber Quiz #${qi + 1}`, "python");
        }
      }
      const totalAns = Math.max(1, quizSubmittedIds.size);
      const totalRight = allQs.filter(item => {
        const id = String(item.id || allQs.indexOf(item));
        return quizSubmittedIds.has(id) && quizSelections[id] === item.correctIndex;
      }).length;
      const pct = Math.min(100, Math.round((totalRight / totalAns) * 100));
      st.cyberBestQuizPct = Math.max(st.cyberBestQuizPct || 0, pct);
      if (typeof saveAppState === "function") saveAppState();
      render();
    },
    retakeQuiz() {
      currentQuizIndex = 0;
      Object.keys(quizSelections).forEach(k => delete quizSelections[k]);
      quizSubmittedIds.clear();
      render();
    },
    setQaSearch(q) { qaSearchQuery = q || ""; render(); },
    setQaCategory(c) { qaCategoryFilter = c || "All"; render(); },
    toggleQaReviewed(id) {
      const st = ensureCyberState();
      if (st.reviewedCyberQaIds.includes(id)) {
        st.reviewedCyberQaIds = st.reviewedCyberQaIds.filter(x => x !== id);
      } else {
        st.reviewedCyberQaIds.push(id);
      }
      if (typeof saveAppState === "function") saveAppState();
      render();
    },
    setNotesSearch(q) { cyberNotesSearch = q || ""; render(); },
    openNewNote() {
      noteEditorOpen = true;
      editingNoteId = null;
      noteTitleDraft = "";
      noteTagDraft = "Concepts";
      noteContentDraft = "";
      render();
    },
    editNote(id) {
      const st = ensureCyberState();
      const note = st.cyberStudyNotes.find(n => n.id === id);
      if (!note) return;
      noteEditorOpen = true;
      editingNoteId = note.id;
      noteTitleDraft = note.title || "";
      noteTagDraft = note.tag || "General";
      noteContentDraft = note.content || "";
      render();
    },
    cancelNoteEdit() {
      noteEditorOpen = false;
      editingNoteId = null;
      render();
    },
    updateNoteDraft(field, val) {
      if (field === "title") noteTitleDraft = val || "";
      else if (field === "tag") noteTagDraft = val || "";
      else if (field === "content") noteContentDraft = val || "";
    },
    saveNote() {
      const st = ensureCyberState();
      if (!noteTitleDraft.trim() && !noteContentDraft.trim()) return;
      const now = Date.now();
      if (editingNoteId) {
        st.cyberStudyNotes = st.cyberStudyNotes.map(n => n.id === editingNoteId ? {
          ...n,
          title: noteTitleDraft.trim() || "Untitled Note",
          tag: noteTagDraft.trim() || "General",
          content: noteContentDraft.trim(),
          updatedAt: now
        } : n);
      } else {
        st.cyberStudyNotes.unshift({
          id: `cyber_note_${now}`,
          title: noteTitleDraft.trim() || "Untitled Note",
          tag: noteTagDraft.trim() || "General",
          content: noteContentDraft.trim(),
          isPinned: false,
          updatedAt: now
        });
      }
      noteEditorOpen = false;
      editingNoteId = null;
      if (typeof saveAppState === "function") saveAppState();
      render();
    },
    togglePinNote(id) {
      const st = ensureCyberState();
      st.cyberStudyNotes = st.cyberStudyNotes.map(n => n.id === id ? { ...n, isPinned: !n.isPinned } : n);
      if (typeof saveAppState === "function") saveAppState();
      render();
    },
    deleteNote(id) {
      const st = ensureCyberState();
      if (typeof PBrainAuth !== "undefined" && PBrainAuth.markSavedItemDeleted) {
        PBrainAuth.markSavedItemDeleted(id);
      }
      st.cyberStudyNotes = st.cyberStudyNotes.filter(n => n.id !== id);
      if (typeof saveAppState === "function") saveAppState();
      render();
    },
    resetProgress() {
      const st = ensureCyberState();
      if (typeof PBrainAuth !== "undefined" && PBrainAuth.markSavedItemDeleted) {
        (st.cyberStudyNotes || []).forEach(n => { if (n && n.id) PBrainAuth.markSavedItemDeleted(n.id); });
      }
      st.completedCyberTopicIds = [];
      st.completedCyberToolIds = [];
      st.completedCyberLinuxIds = [];
      st.completedCyberNetworkIds = [];
      st.completedCyberCryptoIds = [];
      st.reviewedCyberQaIds = [];
      st.cyberStudyNotes = [];
      st.cyberBestQuizPct = 0;
      this.retakeQuiz();
      if (typeof saveAppState === "function") saveAppState();
      render();
    },
    selectTopic(i) {
      selectedTopicIdx = i;
      const topics = (cyberData && cyberData.infoTopics) || [];
      if (topics[i]) {
        activeInfoTopicNumber = Number(topics[i].number || i + 1);
      }
      render();
      notifyCyberRouteSync(true);
    },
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
        if (typeof recordActivity === "function") recordActivity(`Solved Cyber Challenge #${ch.number || ci + 1}`);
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
        if (typeof recordActivity === "function") recordActivity(`Completed Cyber Domain drill: ${dom.title}`);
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
      if (!q) return;
      const qId = String(q.id || qi);
      this.selectQuizOpt(qId, oi);
      this.submitQuizAnswer(qId);
    }
  };
})();

// ============================================================================
// 4. CAMPUS INTERVIEW PREP & CAREER ROADMAPS (data/career_interview.json)
// ============================================================================
const InterviewModule = (() => {
  let data = null;
  let tab = "mcq"; // mcq | faq_guides | coding
  let guideSubFilter = "all"; // all | technical | hr
  let activeChallengeIdx = 0;
  let activeLang = "PYTHON";
  let selectedItemKey = null; // null = directory grid; string = dedicated full-page topic view
  let searchQ = "";
  let difficultyFilter = "ALL";
  let ivChallengeRes = null;

  async function ensureLoaded() {
    if (data) return data;
    data = await PBrainDataLoader.loadCareerInterview();
    return data;
  }

  function ensureCampusState() {
    if (typeof appState === "undefined") return [];
    if (!Array.isArray(appState.completedCampusTopicIds)) appState.completedCampusTopicIds = [];
    return appState.completedCampusTopicIds;
  }

  function mapLangKey(raw) {
    const low = String(raw || "").toLowerCase();
    if (low.includes("python")) return "python";
    if (low.includes("cpp") || low.includes("c++")) return "cpp";
    if (low.includes("java")) return "java";
    if (low.includes("c")) return "c";
    return "python";
  }

  function getFilteredItems(targetTab) {
    const all = (data && data.interviewTechnicalHr) || [];
    const byTab = (!targetTab || targetTab === "all")
      ? all
      : all.filter(item => String(item.tab || "technical").toLowerCase().includes(targetTab));
    const q = searchQ.trim().toLowerCase();
    return byTab.filter(item => {
      const diffOk = difficultyFilter === "ALL" || String(item.difficulty || "").toUpperCase().includes(difficultyFilter);
      const qOk = !q ||
        String(item.question || "").toLowerCase().includes(q) ||
        String(item.topic || "").toLowerCase().includes(q) ||
        String(item.modelAnswer || item.answer || "").toLowerCase().includes(q);
      return diffOk && qOk;
    });
  }

  function syncTabs() {
    const ivState = (typeof PBrainInterview !== "undefined" && PBrainInterview.getState) ? PBrainInterview.getState() : null;
    const activeCat = tab === "mcq" && ivState ? ivState.activeCategoryId : null;

    const tabsEl = document.getElementById("interviewTabs");
    if (tabsEl) {
      const faqCount = (data && data.interviewTechnicalHr ? data.interviewTechnicalHr.length : 14);
      const chalCount = (data && data.codingChallenges ? data.codingChallenges.length : 3);
      const isMcqDirOrOther = tab === "mcq" && !["technical_interview", "hr_interview", "company_prep"].includes(activeCat);
      tabsEl.innerHTML = [
        { id: "mcq", label: "MCQ Bank (1,250)", active: isMcqDirOrOther, action: "InterviewModule.openDirectory('all')" },
        { id: "technical_interview", label: "Technical Round (50)", active: activeCat === "technical_interview", action: "InterviewModule.openMcqCategory('technical_interview')" },
        { id: "hr_interview", label: "HR Round (50)", active: activeCat === "hr_interview", action: "InterviewModule.openMcqCategory('hr_interview')" },
        { id: "company_prep", label: "Company Prep (50)", active: activeCat === "company_prep", action: "InterviewModule.openMcqCategory('company_prep')" },
        { id: "faq_guides", label: `FAQ & STAR Guides (${faqCount})`, active: tab === "faq_guides", action: "InterviewModule.setTab('faq_guides', 'all')" },
        { id: "coding", label: `Coding Challenges (${chalCount})`, active: tab === "coding", action: "InterviewModule.setTab('coding')" }
      ].map(t => `<button class="chip ${t.active ? "active" : ""}" data-testid="iv_tab_${t.id}" onclick="${t.action}" type="button">${escapeHtml(t.label)}</button>`).join("")
      + `<button class="chip practice-shortcut-dsa" onclick="openCoursePractice('campus_prep')" type="button">⚡ Campus Practice Zone →</button>`;
    }
  }

  function render() {
    syncTabs();

    const body = document.getElementById("interviewBody");
    if (!body) return;

    if (tab === "mcq") {
      selectedItemKey = null;
      if (typeof PBrainInterview !== "undefined" && PBrainInterview.render) {
        PBrainInterview.render(body);
        if (!data) ensureLoaded().then(() => {
          const chChip = document.querySelector("[data-testid='iv_tab_coding']");
          if (chChip && data && data.codingChallenges) chChip.textContent = `Coding Challenges (${data.codingChallenges.length})`;
          const fqChip = document.querySelector("[data-testid='iv_tab_faq_guides']");
          if (fqChip && data && data.interviewTechnicalHr) fqChip.textContent = `FAQ & STAR Guides (${data.interviewTechnicalHr.length})`;
        }).catch(() => {});
      } else {
        body.innerHTML = `<div class="card">Campus MCQ Bank module is loading...</div>`;
      }
      return;
    }

    if (!data) {
      ensureLoaded().then(() => render()).catch(() => {});
      body.innerHTML = `<div class="card">Loading interview &amp; coding preparation bank...</div>`;
      return;
    }

    const activeEl = typeof document !== "undefined" ? document.activeElement : null;
    const focusId = activeEl && activeEl.id ? activeEl.id : null;
    const focusSel = focusId && typeof activeEl.selectionStart === "number" ? activeEl.selectionStart : null;

    if (tab === "coding") {
      selectedItemKey = null;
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
            <button class="btn btn-outline" ${activeChallengeIdx <= 0 ? "disabled" : ""} onclick="InterviewModule.stepChallenge(-1)" type="button">← Prev</button>
            <button class="btn btn-primary" id="ivRunBtn" onclick="InterviewModule.runChallenge()" type="button">▶ Execute &amp; Check</button>
            <button class="btn btn-outline" onclick="InterviewModule.loadSolution()" type="button">Show Reference Solution</button>
            <button class="btn btn-outline" ${activeChallengeIdx >= list.length - 1 ? "disabled" : ""} onclick="InterviewModule.stepChallenge(1)" type="button">Next →</button>
          </div>
          <div class="output-box" id="ivOutBox" style="display:none;">
            <div class="output-label">Compiler Result</div>
            <div id="ivOutTxt"></div>
            <div id="ivVisualHost" class="visual-host"></div>
          </div>
        </div>
      `;
    } else {
      const targetTab = guideSubFilter === "hr" ? "hr" : (guideSubFilter === "technical" ? "technical" : "all");
      const allTabItems = targetTab === "all"
        ? (data.interviewTechnicalHr || [])
        : (data.interviewTechnicalHr || []).filter(item => String(item.tab || "technical").toLowerCase().includes(targetTab));
      const filtered = getFilteredItems(targetTab);
      const doneList = ensureCampusState();

      if (selectedItemKey !== null) {
        const curIdx = filtered.findIndex((it, i) => String(it.id || `${targetTab}_${i}`) === String(selectedItemKey));
        const activeIdx = curIdx >= 0 ? curIdx : allTabItems.findIndex((it, i) => String(it.id || `${targetTab}_${i}`) === String(selectedItemKey));
        const listRef = curIdx >= 0 ? filtered : allTabItems;
        const item = listRef[activeIdx];
        if (item) {
          const itemKey = String(item.id || `${targetTab}_${activeIdx}`);
          const itemIsHr = String(item.tab || "").toLowerCase().includes("hr");
          const isDone = doneList.includes(itemKey);
          const prevIt = activeIdx > 0 ? listRef[activeIdx - 1] : null;
          const nextIt = activeIdx < listRef.length - 1 ? listRef[activeIdx + 1] : null;
          const objectives = [
            `Articulate a clear, structured ${itemIsHr ? "behavioral STAR" : "technical"} explanation for: ${item.question}`,
            ...(Array.isArray(item.expectedPoints) ? item.expectedPoints.slice(0, 3).map(pt => `Cover key point: ${pt}`) : [])
          ];
          body.innerHTML = `
            <div class="topic-full-page" data-testid="campus_topic_full_page">
              <div class="topic-nav-bar">
                <div class="topic-nav-left">
                  <button class="btn btn-outline" style="min-height:38px;" onclick="InterviewModule.closeItem()" type="button">← Back to Topics</button>
                  <div class="topic-nav-crumbs">
                    <span class="diff-badge">${targetTab === "hr" ? "HR Behavioral" : "Technical FAQ"}</span>
                    <span class="section-sub">Topic ${activeIdx + 1} of ${listRef.length}</span>
                  </div>
                </div>
                <div class="topic-nav-actions">
                  <button class="btn ${isDone ? "btn-emerald" : "btn-outline"}" style="min-height:38px;" onclick="InterviewModule.toggleItemStudied('${escapeHtml(itemKey)}')" type="button">
                    ${isDone ? "✓ Completed" : "Mark as Completed"}
                  </button>
                  <button class="btn btn-outline" style="min-height:38px;" ${!prevIt ? "disabled" : ""} onclick="InterviewModule.stepItem(-1)" type="button">← Prev</button>
                  <button class="btn btn-primary" style="min-height:38px;" ${!nextIt ? "disabled" : ""} onclick="InterviewModule.stepItem(1)" type="button">Next →</button>
                </div>
              </div>

              <div class="topic-hero-card" style="border-left:5px solid #4F46E5;">
                <div class="section-head" style="flex-wrap:wrap;gap:8px;">
                  <div style="display:flex;gap:6px;flex-wrap:wrap;align-items:center;">
                    <span class="diff-badge" style="background:#4F46E5;color:#fff;">Topic #${activeIdx + 1}</span>
                    ${item.topic ? `<span class="diff-badge">${escapeHtml(item.topic)}</span>` : ""}
                    ${item.difficulty ? `<span class="diff-badge">${escapeHtml(item.difficulty)}</span>` : ""}
                  </div>
                  <span class="diff-badge ${isDone ? "done" : ""}">${isDone ? "✓ Studied" : "In Progress"}</span>
                </div>
                <h2 class="topic-page-title">${escapeHtml(item.question)}</h2>
              </div>

              <div class="topic-objectives-card">
                <div class="topic-section-heading"><span>🎯 Interview Goals &amp; Rubric</span></div>
                <ul class="topic-objectives-list">
                  ${objectives.map(o => `<li>${escapeHtml(o)}</li>`).join("")}
                </ul>
              </div>

              <div class="topic-section-card">
                <div class="topic-section-heading"><span>Detailed Explanation &amp; Model Answer</span></div>
                <p style="font-size:0.85rem;color:var(--text-secondary);line-height:1.62;white-space:pre-wrap;">${escapeHtml(item.modelAnswer || item.answer || "")}</p>
              </div>

              ${Array.isArray(item.expectedPoints) && item.expectedPoints.length ? `
                <div class="topic-section-card">
                  <div class="topic-section-heading"><span>Key Concepts &amp; Buzzwords Interviewers Look For</span></div>
                  <div class="chip-row">${item.expectedPoints.map(pt => `<span class="topic-mini-pill">${escapeHtml(pt)}</span>`).join("")}</div>
                </div>` : ""}

              ${item.keyTakeaway ? `
                <div class="explain-box">
                  <span>💡</span>
                  <div><strong>Key Takeaway:</strong> ${escapeHtml(item.keyTakeaway)}</div>
                </div>` : ""}

              <div class="card" style="flex-direction:row;align-items:center;justify-content:space-between;flex-wrap:wrap;gap:10px;">
                <div>
                  <div style="font-weight:800;font-size:0.86rem;">Want Hands-On Coding Practice?</div>
                  <div class="section-sub">Switch to Coding Challenges or open the dedicated Campus Practice Zone.</div>
                </div>
                <div style="display:flex;gap:8px;flex-wrap:wrap;">
                  <button class="btn btn-outline" onclick="InterviewModule.setTab('coding')" type="button">Coding Challenges →</button>
                  <button class="btn btn-primary" onclick="openCoursePractice('campus_prep')" type="button">⚡ Campus Practice Zone →</button>
                </div>
              </div>

              <div class="topic-footer-nav">
                <button class="btn btn-outline" ${!prevIt ? "disabled" : ""} onclick="InterviewModule.stepItem(-1)" type="button">← Previous Topic</button>
                <div class="topic-footer-center">
                  <button class="btn ${isDone ? "btn-emerald" : "btn-outline"}" onclick="InterviewModule.toggleItemStudied('${escapeHtml(itemKey)}')" type="button">
                    ${isDone ? "✓ Completed" : "Mark as Completed"}
                  </button>
                  <button class="btn btn-outline" onclick="InterviewModule.closeItem()" type="button">All ${listRef.length} Topics</button>
                </div>
                <button class="btn btn-primary" ${!nextIt ? "disabled" : ""} onclick="InterviewModule.stepItem(1)" type="button">Next Topic →</button>
              </div>
            </div>`;
          return;
        }
        selectedItemKey = null;
      }

      const doneInTab = allTabItems.filter((it, i) => doneList.includes(String(it.id || `${targetTab}_${i}`))).length;
      body.innerHTML = `
        <div class="card">
          <div class="section-head" style="flex-wrap:wrap;gap:8px;">
            <div>
              <div class="section-title">Interview FAQ &amp; HR STAR Study Guides (${allTabItems.length})</div>
              <div class="section-sub">In-depth model answers, interviewer rubrics &amp; STAR frameworks (${doneInTab}/${allTabItems.length} studied)</div>
            </div>
            <div style="display:flex;gap:8px;flex-wrap:wrap;align-items:center;">
              <button class="btn btn-primary iv-touch-btn" onclick="InterviewModule.openMcqCategory('${targetTab === "hr" ? "hr_interview" : "technical_interview"}')" type="button">🎯 Practice ${targetTab === "hr" ? "HR" : "Technical"} 50-MCQ Round →</button>
              <span class="diff-badge done">${doneInTab}/${allTabItems.length} Completed</span>
            </div>
          </div>
          <div class="chip-row" style="margin-top:8px;">
            <button class="chip ${guideSubFilter === "all" ? "active" : ""}" onclick="InterviewModule.setGuideSubFilter('all')" type="button">All Guides (${(data.interviewTechnicalHr || []).length})</button>
            <button class="chip ${guideSubFilter === "technical" ? "active" : ""}" onclick="InterviewModule.setGuideSubFilter('technical')" type="button">Technical FAQs</button>
            <button class="chip ${guideSubFilter === "hr" ? "active" : ""}" onclick="InterviewModule.setGuideSubFilter('hr')" type="button">HR Behavioral (STAR)</button>
          </div>
          <div style="display:flex;gap:8px;flex-wrap:wrap;align-items:center;margin-top:8px;">
            <input class="search-input" id="ivTopicSearchInput" style="flex:1;min-width:200px;" value="${escapeHtml(searchQ)}" placeholder="Search FAQ &amp; STAR interview study guides..." oninput="InterviewModule.setSearch(this.value)" />
            <div class="chip-row">
              ${["ALL", "BEGINNER", "INTERMEDIATE", "ADVANCED"].map(df => `<button class="chip ${difficultyFilter === df ? "active" : ""}" onclick="InterviewModule.setDifficulty('${df}')" type="button">${df}</button>`).join("")}
            </div>
          </div>
        </div>
        <div class="topics-directory-grid" data-testid="campus_topics_directory">
          ${filtered.map((item, idx) => {
            const origIdx = allTabItems.indexOf(item);
            const itemKey = String(item.id || `${targetTab}_${origIdx >= 0 ? origIdx : idx}`);
            const isDone = doneList.includes(itemKey);
            return `
              <button class="topic-directory-card ${isDone ? "is-done" : ""}" data-testid="campus_topic_card_${escapeHtml(itemKey)}" onclick="InterviewModule.openItem('${escapeHtml(targetTab)}', '${escapeHtml(itemKey)}')" type="button">
                <div class="topic-dir-card-top">
                  <span class="topic-dir-num" style="background:${isDone ? "#059669" : "#4F46E5"};">#${(origIdx >= 0 ? origIdx : idx) + 1}</span>
                  <div class="topic-dir-badges">
                    ${item.difficulty ? `<span class="diff-badge">${escapeHtml(item.difficulty)}</span>` : ""}
                    <span class="diff-badge ${isDone ? "done" : ""}">${isDone ? "✓ Completed" : "Open →"}</span>
                  </div>
                </div>
                <div class="topic-dir-title">${escapeHtml(item.question)}</div>
                ${item.topic ? `<div class="topic-dir-mod">${escapeHtml(item.topic)}</div>` : ""}
                ${item.keyTakeaway || item.modelAnswer ? `<div class="topic-dir-preview">${escapeHtml(item.keyTakeaway || item.modelAnswer)}</div>` : ""}
              </button>`;
          }).join("")}
        </div>`;
    }

    if (focusId && focusId === "ivTopicSearchInput") {
      const el = document.getElementById(focusId);
      if (el) {
        el.focus();
        if (focusSel !== null && typeof el.setSelectionRange === "function") el.setSelectionRange(focusSel, focusSel);
      }
    }
  }

  return {
    render,
    syncTabs,
    getState: () => {
      const ivState = typeof PBrainInterview !== "undefined" && PBrainInterview.getState ? PBrainInterview.getState() : null;
      return {
        tab,
        guideSubFilter,
        selectedItemKey,
        selectedGroup: tab === "mcq" && ivState ? ivState.selectedGroup : "all",
        activeMcqCategory: tab === "mcq" && ivState ? ivState.activeCategoryId : null,
        inMcqSession: tab === "mcq" && ivState ? !!ivState.inSession : false
      };
    },
    openDirectory(groupId) {
      tab = "mcq";
      selectedItemKey = null;
      if (typeof PBrainInterview !== "undefined" && PBrainInterview.openGroup) {
        PBrainInterview.openGroup(groupId || "all");
      }
      render();
      if (typeof window !== "undefined") {
        if (typeof window.syncPBrainUrlHashPush === "function") window.syncPBrainUrlHashPush();
        else if (typeof window.syncPBrainUrlHash === "function") window.syncPBrainUrlHash();
      }
    },
    setGroup(groupId) {
      this.openDirectory(groupId);
    },
    setGuideSubFilter(sub) {
      guideSubFilter = ["all", "technical", "hr"].includes(sub) ? sub : "all";
      selectedItemKey = null;
      render();
    },
    setTab(t, sub) {
      const key = String(t || "mcq").trim().toLowerCase();
      if (key === "technical") {
        this.openMcqCategory("technical_interview", { mode: "all" });
        return;
      }
      if (key === "hr") {
        this.openMcqCategory("hr_interview", { mode: "all" });
        return;
      }
      if (key === "languages" || key === "placement" || key === "tech_subjects") {
        this.openDirectory(key === "tech_subjects" ? "technical" : key);
        return;
      }
      if (key === "faq_guides" || key === "technical_faq" || key === "hr_faq") {
        tab = "faq_guides";
        guideSubFilter = key === "hr_faq" ? "hr" : (key === "technical_faq" ? "technical" : (sub || "all"));
        selectedItemKey = null;
        render();
        if (typeof window !== "undefined") {
          if (typeof window.syncPBrainUrlHashPush === "function") window.syncPBrainUrlHashPush();
          else if (typeof window.syncPBrainUrlHash === "function") window.syncPBrainUrlHash();
        }
        return;
      }
      if (key === "coding") {
        tab = "coding";
        selectedItemKey = null;
        render();
        if (typeof window !== "undefined") {
          if (typeof window.syncPBrainUrlHashPush === "function") window.syncPBrainUrlHashPush();
          else if (typeof window.syncPBrainUrlHash === "function") window.syncPBrainUrlHash();
        }
        return;
      }
      const resolvedCat = (typeof PBrainInterview !== "undefined" && PBrainInterview.resolveCategoryId)
        ? PBrainInterview.resolveCategoryId(t)
        : null;
      if (resolvedCat) {
        this.openMcqCategory(resolvedCat, { mode: "all" });
        return;
      }
      tab = "mcq";
      selectedItemKey = null;
      render();
      if (typeof window !== "undefined") {
        if (typeof window.syncPBrainUrlHashPush === "function") window.syncPBrainUrlHashPush();
        else if (typeof window.syncPBrainUrlHash === "function") window.syncPBrainUrlHash();
      }
    },
    openMcqCategory(catId, opts) {
      const resolved = (typeof PBrainInterview !== "undefined" && PBrainInterview.resolveCategoryId)
        ? (PBrainInterview.resolveCategoryId(catId) || catId)
        : catId;
      tab = "mcq";
      selectedItemKey = null;
      if (typeof PBrainInterview !== "undefined" && PBrainInterview.openCategory) {
        PBrainInterview.openCategory(resolved, opts || { mode: "all" });
      }
      render();
      if (typeof window !== "undefined") {
        if (typeof window.syncPBrainUrlHashPush === "function") window.syncPBrainUrlHashPush();
        else if (typeof window.syncPBrainUrlHash === "function") window.syncPBrainUrlHash();
      }
    },
    setSearch(q) { searchQ = q || ""; render(); },
    setDifficulty(df) { difficultyFilter = df || "ALL"; render(); },
    openItem(tabName, itemKey) {
      if (tabName === "mcq" && typeof PBrainInterview !== "undefined" && PBrainInterview.openCategory) {
        this.openMcqCategory(itemKey);
        return;
      }
      tab = "faq_guides";
      if (tabName === "hr" || tabName === "technical") guideSubFilter = tabName;
      else guideSubFilter = "all";
      selectedItemKey = itemKey || null;
      const vp = document.getElementById("mainViewport");
      if (vp) vp.scrollTop = 0;
      render();
      if (typeof window !== "undefined") {
        if (typeof window.syncPBrainUrlHashPush === "function") window.syncPBrainUrlHashPush();
        else if (typeof window.syncPBrainUrlHash === "function") window.syncPBrainUrlHash();
      }
    },
    closeItem() {
      if (tab === "mcq" && typeof PBrainInterview !== "undefined" && PBrainInterview.closeSession) {
        PBrainInterview.closeSession();
        render();
        return;
      }
      selectedItemKey = null;
      const vp = document.getElementById("mainViewport");
      if (vp) vp.scrollTop = 0;
      render();
      if (typeof window !== "undefined") {
        if (typeof window.syncPBrainUrlHashBackOrReplace === "function") window.syncPBrainUrlHashBackOrReplace();
        else if (typeof window.syncPBrainUrlHash === "function") window.syncPBrainUrlHash();
      }
    },
    stepItem(delta) {
      const targetTab = guideSubFilter === "hr" ? "hr" : (guideSubFilter === "technical" ? "technical" : "all");
      const list = getFilteredItems(targetTab);
      if (!list.length) return;
      const curIdx = list.findIndex((it, i) => String(it.id || `${targetTab}_${i}`) === String(selectedItemKey));
      const nextIdx = Math.max(0, Math.min(list.length - 1, (curIdx >= 0 ? curIdx : 0) + delta));
      const nextIt = list[nextIdx];
      selectedItemKey = String(nextIt.id || `${targetTab}_${nextIdx}`);
      const vp = document.getElementById("mainViewport");
      if (vp) vp.scrollTop = 0;
      render();
      if (typeof window !== "undefined" && typeof window.syncPBrainUrlHash === "function") window.syncPBrainUrlHash();
    },
    toggleItemStudied(itemKey) {
      const list = ensureCampusState();
      if (list.includes(itemKey)) {
        appState.completedCampusTopicIds = list.filter(x => x !== itemKey);
      } else {
        appState.completedCampusTopicIds.push(itemKey);
        if (typeof recordActivity === "function") recordActivity(`Completed Campus Prep topic (${itemKey})`);
      }
      if (typeof saveAppState === "function") saveAppState();
      render();
    },
    selectChallenge(i) { activeChallengeIdx = i; ivChallengeRes = null; render(); },
    stepChallenge(delta) {
      const list = (data && data.codingChallenges) || [];
      if (!list.length) return;
      activeChallengeIdx = Math.max(0, Math.min(list.length - 1, activeChallengeIdx + delta));
      ivChallengeRes = null;
      render();
    },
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
      const vh = document.getElementById("ivVisualHost");
      const btn = document.getElementById("ivRunBtn");
      if (!ch || !box || !outBox || !outTxt) return;
      outBox.style.display = "block";
      outTxt.textContent = "Executing against sandbox/compiler backend...";
      if (vh && typeof PBrainVisuals !== "undefined") PBrainVisuals.clearVisualHost(vh);
      if (btn) btn.disabled = true;
      const res = await PBrainCompiler.execute(mapLangKey(activeLang), box.value, "");
      if (btn) btn.disabled = false;
      ivChallengeRes = res;
      const formatted = PBrainCompiler.formatResult(res);
      const passed = res.success && ch.sampleOutput && res.stdout.trim() === ch.sampleOutput.trim();
      outTxt.textContent = `${formatted}${passed ? "\n\n✓ Exact match with expected output!" : ""}`;
      if (vh && typeof PBrainVisuals !== "undefined" && !res.isHtmlPreview) {
        PBrainVisuals.renderExecutionVisuals(vh, res);
      }
      if (passed) {
        recordActivity(`Solved Interview Challenge: ${ch.title}`);
        if (typeof PBrainProfile !== "undefined" && PBrainProfile.recordPracticeSolved) {
          PBrainProfile.recordPracticeSolved(`iv_${ch.id || activeChallengeIdx}`, ch.title, mapLangKey(activeLang));
        }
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
    getState: () => ({ activePathId }),
    selectPath(id) {
      activePathId = id;
      render();
      if (typeof window !== "undefined") {
        if (typeof window.syncPBrainUrlHashPush === "function") window.syncPBrainUrlHashPush();
        else if (typeof window.syncPBrainUrlHash === "function") window.syncPBrainUrlHash();
      }
    },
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

if (typeof module !== "undefined" && module.exports) {
  module.exports = { AiStudioModule, QuizZoneModule, CyberModule, InterviewModule, CareerRoadmapModule };
}
