/**
 * PBrain Standalone AI Chat Module (#page-ai-chat)
 *
 * Security & Isolation Architecture:
 * - Zero API keys in frontend code, localStorage, sessionStorage, or URLs.
 * - Strict HTTPS origin allowlist reusing pbrain-config.js (PBRAIN_AI_ENDPOINT / PBRAIN_ALLOWED_AI_ORIGINS).
 * - Never sends client-supplied uid/userId/email in requests; backend verifies Firebase ID token.
 * - Never silently falls back to direct Gemini calls or fake responses.
 * - Strict per-user history isolation:
 *     * Authenticated Firebase UID -> Firestore /users/{uid}/aiChats/{chatId} + UID-scoped local cache
 *     * Unconfigured / Local Workspace -> separate device-only namespace ("local"), clearly labeled
 * - Cancels in-flight requests and wipes active memory state immediately on sign-out / account switch.
 * - Escapes all rendered markdown, code blocks, titles, and citations to prevent XSS.
 */
const PBrainAiChat = (() => {
  const ROOT_ID = "pbrainAiChatRoot";
  const CACHE_PREFIX_UID = "pbrain_ai_chat_history_v1_u_";
  const CACHE_KEY_LOCAL = "pbrain_ai_chat_history_v1_local";
  const MAX_THREADS_LOCAL = 40;
  const MAX_MESSAGES_PER_THREAD = 60;
  const MAX_CONTEXT_MESSAGES = 16;
  const REQUEST_TIMEOUT_MS = 45000;

  const MODELS = [
    { id: "gemini-3.5-flash-lite", label: "Gemini 3.5 Flash-Lite (Recommended)" },
    { id: "gemini-3.8-flash", label: "Gemini 3.8 Flash (Advanced)" }
  ];

  const ROLES = [
    { id: "pbrain_chat_tutor", label: "General Tutor" },
    { id: "code_debugger", label: "Debug & Errors" },
    { id: "study_helper", label: "Study Helper" }
  ];

  const LANGUAGES = [
    { id: "en", label: "English", short: "EN" },
    { id: "kn", label: "ಕನ್ನಡ (Kannada)", short: "ಕನ್ನಡ" },
    { id: "bi", label: "EN + ಕನ್ನಡ", short: "BI" }
  ];

  const STARTERS = [
    { title: "C Pointers", sub: "Simple memory diagram + example", prompt: "Explain pointers in C with a beginner-friendly example and expected output." },
    { title: "C++ OOP", sub: "Classes, objects & inheritance", prompt: "Explain C++ classes, constructors, and inheritance with a clean runnable example." },
    { title: "Java Debugging", sub: "Fix NullPointerException", prompt: "Why does NullPointerException happen in Java and how do I fix and prevent it?" },
    { title: "Python Basics", sub: "List comprehension vs loops", prompt: "Explain Python list comprehensions compared to for loops with 3 simple examples." },
    { title: "R Programming", sub: "Vectors, data frames & plots", prompt: "Explain data frames and how to create a bar plot in R with sample data." },
    { title: "HTML/CSS/JS", sub: "Flexbox & DOM events", prompt: "Explain CSS Flexbox centering and a simple JavaScript click event listener." },
    { title: "DBMS / SQL", sub: "Joins & normalization", prompt: "Compare INNER JOIN, LEFT JOIN, and normalization (1NF, 2NF, 3NF) in SQL with a table example." },
    { title: "Linux CLI", sub: "Essential commands & permissions", prompt: "Explain chmod permissions, grep, and piping in Linux with practical terminal examples." },
    { title: "DSA & Data Science", sub: "Binary search or Pandas intro", prompt: "Explain Binary Search step by step with time complexity and Python code." }
  ];

  // Runtime state (always wiped on auth scope switch)
  let currentScope = "local"; // "local" | "uid:<firebaseUid>"
  let currentUid = null;
  let threads = [];
  let activeThreadId = null;
  let searchQuery = "";
  let drawerOpen = false;
  let isSending = false;
  let statusBanner = null; // { kind: "ok"|"warn"|"error", text: string }
  let pendingConfirm = null; // { title, text, confirmLabel, onConfirm }
  let activeAbortController = null;
  let selectedModel = MODELS[0].id;
  let selectedRole = ROLES[0].id;
  let selectedLang = LANGUAGES[0].id;
  let cloudLoadedForUid = null;

  function escapeHtml(value) {
    return String(value == null ? "" : value)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function sanitizeSafeId(raw) {
    return String(raw || "").replace(/[^A-Za-z0-9_-]/g, "_").slice(0, 80);
  }

  function generateChatId() {
    const rand = Math.random().toString(36).slice(2, 10);
    return `chat_${Date.now().toString(36)}_${rand}`;
  }

  function safeStorageGet(key) {
    try {
      return typeof localStorage !== "undefined" ? localStorage.getItem(key) : null;
    } catch (_) {
      return null;
    }
  }

  function safeStorageSet(key, value) {
    try {
      if (typeof localStorage !== "undefined") localStorage.setItem(key, value);
    } catch (_) {}
  }

  function safeStorageRemove(key) {
    try {
      if (typeof localStorage !== "undefined") localStorage.removeItem(key);
    } catch (_) {}
  }

  function isFirebaseReady() {
    return typeof PBrainAuth !== "undefined" &&
      typeof PBrainAuth.isConfigured === "function" &&
      PBrainAuth.isConfigured();
  }

  function getVerifiedUser() {
    if (!isFirebaseReady()) return null;
    const user = typeof PBrainAuth.getCurrentUser === "function" ? PBrainAuth.getCurrentUser() : null;
    if (user && typeof user.uid === "string" && user.uid.trim()) return user;
    return null;
  }

  function getFirestoreDb() {
    try {
      if (typeof firebase !== "undefined" &&
          typeof firebase.firestore === "function" &&
          Array.isArray(firebase.apps) && firebase.apps.length > 0) {
        return firebase.firestore();
      }
    } catch (_) {}
    return null;
  }

  function getStorageKeyForScope(scope) {
    if (scope && scope.startsWith("uid:")) {
      return `${CACHE_PREFIX_UID}${sanitizeSafeId(scope.slice(4))}`;
    }
    return CACHE_KEY_LOCAL;
  }

  function getConfiguredEndpoint() {
    if (typeof window === "undefined" || !window.PBRAIN_AI_ENDPOINT) return "";
    return String(window.PBRAIN_AI_ENDPOINT).trim();
  }

  function getAllowedOrigins() {
    const set = new Set();
    const globalEp = getConfiguredEndpoint();
    if (globalEp) {
      try {
        const parsed = new URL(globalEp);
        if (parsed.protocol === "https:" && !parsed.username && !parsed.password) {
          set.add(parsed.origin);
        }
      } catch (_) {}
    }
    if (typeof window !== "undefined" && Array.isArray(window.PBRAIN_ALLOWED_AI_ORIGINS)) {
      window.PBRAIN_ALLOWED_AI_ORIGINS.forEach(raw => {
        try {
          const s = String(raw || "").trim();
          if (!s || s.includes("*")) return;
          const u = new URL(s);
          if (u.protocol === "https:" && !u.username && !u.password) set.add(u.origin);
        } catch (_) {}
      });
    }
    return set;
  }

  function isAllowedBackendUrl(rawUrl) {
    try {
      const trimmed = String(rawUrl || "").trim();
      if (!trimmed) return false;
      const u = new URL(trimmed);
      if (u.protocol !== "https:" || u.username || u.password) return false;
      return getAllowedOrigins().has(u.origin);
    } catch (_) {
      return false;
    }
  }

  function normalizeThread(raw, expectedUid) {
    if (!raw || typeof raw !== "object") return null;
    const id = sanitizeSafeId(raw.id);
    if (!id) return null;
    const docUid = raw.uid == null ? null : String(raw.uid);
    if (expectedUid && docUid !== expectedUid) return null;
    if (!expectedUid && docUid !== null && docUid !== "local") return null;

    const rawMsgs = Array.isArray(raw.messages) ? raw.messages : [];
    const messages = rawMsgs
      .filter(m => m && (m.role === "user" || m.role === "model" || m.role === "error") && typeof m.text === "string" && m.text.trim())
      .slice(-MAX_MESSAGES_PER_THREAD)
      .map(m => ({
        role: m.role,
        text: m.text.slice(0, 16000),
        ts: Number(m.ts) || Date.now(),
        model: m.model ? String(m.model).slice(0, 64) : undefined,
        citations: Array.isArray(m.citations)
          ? m.citations.filter(c => c && typeof c.uri === "string" && /^https?:\/\//i.test(c.uri)).slice(0, 8)
            .map(c => ({ title: String(c.title || c.uri).slice(0, 120), uri: c.uri }))
          : undefined,
        failedPrompt: m.failedPrompt ? String(m.failedPrompt).slice(0, 4000) : undefined
      }));

    const lang = LANGUAGES.some(l => l.id === raw.language) ? raw.language : "en";
    const model = MODELS.some(m => m.id === raw.model) ? raw.model : MODELS[0].id;
    const roleId = ROLES.some(r => r.id === raw.roleId) ? raw.roleId : ROLES[0].id;
    const title = String(raw.title || "New Chat").trim().slice(0, 120) || "New Chat";

    return {
      id,
      uid: expectedUid || "local",
      title,
      language: lang,
      model,
      roleId,
      messages,
      createdAt: Math.max(0, Math.round(Number(raw.createdAt) || Date.now())),
      updatedAt: Math.max(0, Math.round(Number(raw.updatedAt) || Date.now()))
    };
  }

  function sortThreads() {
    threads.sort((a, b) => (b.updatedAt || 0) - (a.updatedAt || 0));
  }

  function saveLocalCache() {
    const key = getStorageKeyForScope(currentScope);
    const trimmed = threads.slice(0, MAX_THREADS_LOCAL);
    safeStorageSet(key, JSON.stringify({
      version: 1,
      scope: currentScope,
      uid: currentUid || "local",
      threads: trimmed
    }));
  }

  function loadLocalCache(scope, expectedUid) {
    const key = getStorageKeyForScope(scope);
    const raw = safeStorageGet(key);
    if (!raw) return [];
    try {
      const parsed = JSON.parse(raw);
      if (!parsed || parsed.scope !== scope) return [];
      if (expectedUid && parsed.uid !== expectedUid) return [];
      if (!expectedUid && parsed.uid !== "local") return [];
      const arr = Array.isArray(parsed.threads) ? parsed.threads : [];
      return arr
        .map(item => normalizeThread(item, expectedUid))
        .filter(Boolean)
        .sort((a, b) => b.updatedAt - a.updatedAt)
        .slice(0, MAX_THREADS_LOCAL);
    } catch (_) {
      return [];
    }
  }

  async function saveThreadToCloud(thread) {
    const user = getVerifiedUser();
    const db = getFirestoreDb();
    if (!user || !db || !thread || thread.uid !== user.uid) return;
    try {
      const cleanMessages = thread.messages
        .filter(m => m.role === "user" || m.role === "model")
        .slice(-MAX_MESSAGES_PER_THREAD)
        .map(m => {
          const obj = { role: m.role, text: m.text.slice(0, 12000), ts: Math.max(0, Math.round(m.ts || Date.now())) };
          if (m.model) obj.model = m.model;
          if (Array.isArray(m.citations) && m.citations.length) obj.citations = m.citations;
          return obj;
        });

      await db.collection("users").doc(user.uid).collection("aiChats").doc(thread.id).set({
        id: thread.id,
        uid: user.uid,
        title: thread.title.slice(0, 120),
        language: thread.language,
        model: thread.model,
        roleId: thread.roleId,
        messages: cleanMessages,
        createdAt: Math.max(0, Math.round(thread.createdAt || Date.now())),
        updatedAt: Math.max(0, Math.round(thread.updatedAt || Date.now()))
      });
    } catch (_) {
      // Non-fatal: UID-scoped local cache preserves the conversation if offline or rules not yet deployed.
    }
  }

  async function deleteThreadFromCloud(chatId, uid) {
    const user = getVerifiedUser();
    const db = getFirestoreDb();
    if (!user || !db || !uid || user.uid !== uid) return;
    try {
      await db.collection("users").doc(uid).collection("aiChats").doc(chatId).delete();
    } catch (_) {}
  }

  async function loadCloudThreads(uid) {
    const user = getVerifiedUser();
    const db = getFirestoreDb();
    if (!user || !db || user.uid !== uid) return;
    try {
      const snap = await db.collection("users").doc(uid).collection("aiChats")
        .orderBy("updatedAt", "desc")
        .limit(MAX_THREADS_LOCAL)
        .get();

      // Guard against account switch while Firestore query was in flight
      if (currentUid !== uid) return;

      const byId = new Map();
      threads.forEach(t => { if (t.uid === uid) byId.set(t.id, t); });
      snap.forEach(doc => {
        const norm = normalizeThread({ ...(doc.data() || {}), id: doc.id }, uid);
        if (!norm) return;
        const existing = byId.get(norm.id);
        if (!existing || norm.updatedAt >= existing.updatedAt) {
          byId.set(norm.id, norm);
        }
      });
      threads = Array.from(byId.values()).sort((a, b) => b.updatedAt - a.updatedAt).slice(0, MAX_THREADS_LOCAL);
      if (activeThreadId && !threads.some(t => t.id === activeThreadId)) {
        activeThreadId = threads[0] ? threads[0].id : null;
      }
      cloudLoadedForUid = uid;
      saveLocalCache();
      render();
    } catch (_) {
      // Offline or Firestore rules not yet deployed — stay safely on UID-scoped cache.
    }
  }

  function syncScopeWithAuth(forceReload = false) {
    const user = getVerifiedUser();
    const targetUid = user ? user.uid : null;
    const targetScope = targetUid ? `uid:${targetUid}` : "local";

    if (!forceReload && targetScope === currentScope && targetUid === currentUid) {
      if (targetUid && cloudLoadedForUid !== targetUid) loadCloudThreads(targetUid);
      return;
    }

    // Cancel any in-flight request so User A's response can never leak into User B's scope
    if (activeAbortController) {
      try { activeAbortController.abort(); } catch (_) {}
      activeAbortController = null;
    }
    isSending = false;
    pendingConfirm = null;
    statusBanner = null;
    searchQuery = "";
    drawerOpen = false;

    // Wipe previous in-memory threads before loading new scope
    threads = [];
    activeThreadId = null;
    currentScope = targetScope;
    currentUid = targetUid;
    cloudLoadedForUid = null;

    threads = loadLocalCache(targetScope, targetUid);
    activeThreadId = threads[0] ? threads[0].id : null;

    if (targetUid) {
      loadCloudThreads(targetUid);
    }
  }

  function getActiveThread() {
    if (!activeThreadId) return null;
    return threads.find(t => t.id === activeThreadId) || null;
  }

  function createNewThread(options = {}) {
    const thread = {
      id: generateChatId(),
      uid: currentUid || "local",
      title: options.title ? String(options.title).slice(0, 120) : "New Chat",
      language: selectedLang,
      model: selectedModel,
      roleId: selectedRole,
      messages: [],
      createdAt: Date.now(),
      updatedAt: Date.now()
    };
    threads.unshift(thread);
    if (threads.length > MAX_THREADS_LOCAL) threads = threads.slice(0, MAX_THREADS_LOCAL);
    activeThreadId = thread.id;
    drawerOpen = false;
    statusBanner = null;
    saveLocalCache();
    if (options.focusInput !== false) {
      render();
      const input = document.getElementById("pbcPromptInput");
      if (input) input.focus();
    }
    return thread;
  }

  function deriveThreadTitle(promptText) {
    const cleaned = String(promptText || "").replace(/\s+/g, " ").trim();
    if (!cleaned) return "New Chat";
    return cleaned.length > 52 ? `${cleaned.slice(0, 50).trim()}…` : cleaned;
  }

  // Lightweight safe syntax highlighter (escapes HTML first, never executes untrusted text)
  function highlightCode(rawCode, langRaw) {
    const lang = String(langRaw || "").toLowerCase().trim();
    const code = String(rawCode || "");

    const kwSets = {
      js: /\b(const|let|var|function|return|if|else|for|while|do|switch|case|break|continue|class|extends|new|try|catch|finally|throw|async|await|import|export|default|from|true|false|null|undefined|typeof|instanceof|this)\b/,
      py: /\b(def|class|return|if|elif|else|for|while|break|continue|import|from|as|try|except|finally|raise|with|lambda|pass|True|False|None|and|or|not|in|is|yield|async|await|print)\b/,
      c: /\b(int|char|float|double|void|long|short|unsigned|signed|struct|typedef|return|if|else|for|while|do|switch|case|break|continue|const|static|sizeof|NULL|true|false|class|public|private|protected|virtual|template|namespace|using|new|delete|try|catch|throw|bool|string|auto)\b/,
      java: /\b(public|private|protected|class|interface|extends|implements|static|final|void|int|double|float|boolean|char|long|String|new|return|if|else|for|while|do|switch|case|break|continue|try|catch|finally|throw|throws|import|package|this|super|null|true|false)\b/,
      r: /\b(function|if|else|for|while|repeat|next|break|return|in|TRUE|FALSE|NULL|NA|Inf|NaN|library|require|c|data\.frame|list|matrix|ggplot|aes|print|cat)\b/,
      sql: /\b(SELECT|FROM|WHERE|JOIN|INNER|LEFT|RIGHT|FULL|ON|GROUP|BY|ORDER|HAVING|INSERT|INTO|VALUES|UPDATE|SET|DELETE|CREATE|TABLE|ALTER|DROP|PRIMARY|KEY|FOREIGN|REFERENCES|AS|AND|OR|NOT|NULL|DISTINCT|LIMIT|UNION)\b/i,
      bash: /\b(echo|cd|ls|grep|cat|chmod|chown|mkdir|rm|cp|mv|pwd|sudo|export|if|then|fi|for|do|done|while|case|esac|exit|return|find|awk|sed|curl|git)\b/
    };

    const isHtml = lang === "html" || lang === "xml" || lang === "svg";
    const isCss = lang === "css" || lang === "scss";
    const isPy = lang === "py" || lang === "python";
    const isR = lang === "r";
    const isSql = lang === "sql" || lang === "dbms" || lang === "mysql" || lang === "postgres";
    const isBash = lang === "bash" || lang === "sh" || lang === "shell" || lang === "linux";
    const kwRegex = isPy ? kwSets.py
      : isR ? kwSets.r
      : isSql ? kwSets.sql
      : isBash ? kwSets.bash
      : lang === "java" ? kwSets.java
      : (lang === "c" || lang === "cpp" || lang === "c++" || lang === "cc") ? kwSets.c
      : kwSets.js;

    const tokens = [];
    let i = 0;
    while (i < code.length) {
      const ch = code[i];
      const next = code[i + 1];

      // Comments
      if (isHtml && code.startsWith("<!--", i)) {
        const end = code.indexOf("-->", i + 4);
        const stop = end === -1 ? code.length : end + 3;
        tokens.push(`<span class="pbc-tok-com">${escapeHtml(code.slice(i, stop))}</span>`);
        i = stop; continue;
      }
      if (!isPy && !isR && !isBash && !isSql && ch === "/" && next === "/") {
        const end = code.indexOf("\n", i);
        const stop = end === -1 ? code.length : end;
        tokens.push(`<span class="pbc-tok-com">${escapeHtml(code.slice(i, stop))}</span>`);
        i = stop; continue;
      }
      if (!isPy && !isR && !isBash && ch === "/" && next === "*") {
        const end = code.indexOf("*/", i + 2);
        const stop = end === -1 ? code.length : end + 2;
        tokens.push(`<span class="pbc-tok-com">${escapeHtml(code.slice(i, stop))}</span>`);
        i = stop; continue;
      }
      if ((isPy || isR || isBash || (isCss && false)) && ch === "#") {
        const end = code.indexOf("\n", i);
        const stop = end === -1 ? code.length : end;
        tokens.push(`<span class="pbc-tok-com">${escapeHtml(code.slice(i, stop))}</span>`);
        i = stop; continue;
      }
      if (isSql && ch === "-" && next === "-") {
        const end = code.indexOf("\n", i);
        const stop = end === -1 ? code.length : end;
        tokens.push(`<span class="pbc-tok-com">${escapeHtml(code.slice(i, stop))}</span>`);
        i = stop; continue;
      }

      // Strings
      if (ch === "\"" || ch === "'" || ch === "`") {
        const q = ch;
        let j = i + 1;
        while (j < code.length) {
          if (code[j] === "\\" && j + 1 < code.length) { j += 2; continue; }
          if (code[j] === q) { j += 1; break; }
          if (q !== "`" && code[j] === "\n") break;
          j += 1;
        }
        tokens.push(`<span class="pbc-tok-str">${escapeHtml(code.slice(i, j))}</span>`);
        i = j; continue;
      }

      // HTML tags
      if (isHtml && ch === "<" && /[A-Za-z/!]/.test(next || "")) {
        let j = i + 1;
        while (j < code.length && code[j] !== ">" && !/[\s>]/.test(code[j])) j += 1;
        tokens.push(`<span class="pbc-tok-tag">${escapeHtml(code.slice(i, j))}</span>`);
        i = j; continue;
      }

      // Preprocessor directives in C/C++
      if ((lang === "c" || lang === "cpp" || lang === "c++") && ch === "#") {
        let j = i + 1;
        while (j < code.length && /[A-Za-z_]/.test(code[j])) j += 1;
        tokens.push(`<span class="pbc-tok-tag">${escapeHtml(code.slice(i, j))}</span>`);
        i = j; continue;
      }

      // Numbers
      if (/[0-9]/.test(ch) && (i === 0 || !/[A-Za-z_]/.test(code[i - 1]))) {
        let j = i + 1;
        while (j < code.length && /[0-9._xXa-fA-F]/.test(code[j])) j += 1;
        tokens.push(`<span class="pbc-tok-num">${escapeHtml(code.slice(i, j))}</span>`);
        i = j; continue;
      }

      // Identifiers / Keywords / Function calls
      if (/[A-Za-z_]/.test(ch)) {
        let j = i + 1;
        while (j < code.length && /[A-Za-z0-9_.]/.test(code[j])) {
          if (code[j] === "." && !isR) break;
          j += 1;
        }
        const word = code.slice(i, j);
        const escaped = escapeHtml(word);
        if (isCss && code[j] === ":") {
          tokens.push(`<span class="pbc-tok-fn">${escaped}</span>`);
        } else if (!isHtml && kwRegex.test(word) && word.match(kwRegex)[0] === word) {
          tokens.push(`<span class="pbc-tok-kw">${escaped}</span>`);
        } else if (code[j] === "(") {
          tokens.push(`<span class="pbc-tok-fn">${escaped}</span>`);
        } else if (/^[A-Z][A-Za-z0-9_]+$/.test(word) && !isSql) {
          tokens.push(`<span class="pbc-tok-type">${escaped}</span>`);
        } else {
          tokens.push(escaped);
        }
        i = j; continue;
      }

      tokens.push(escapeHtml(ch));
      i += 1;
    }
    return tokens.join("");
  }

  function renderInlineMd(text) {
    let html = escapeHtml(text);
    html = html.replace(/`([^`\n]+)`/g, (_, c) => `<code class="pbc-inline-code">${c}</code>`);
    html = html.replace(/\*\*([^*]+)\*\*/g, "<strong>$1</strong>");
    html = html.replace(/\*([^*\n]+)\*/g, "<em>$1</em>");
    return html;
  }

  function renderMarkdown(rawText) {
    const src = String(rawText || "").replace(/\r\n/g, "\n");
    const blocks = [];
    const fenceRe = /```([A-Za-z0-9_+-]*)\n?([\s\S]*?)```/g;
    let lastIdx = 0;
    let match;

    while ((match = fenceRe.exec(src)) !== null) {
      if (match.index > lastIdx) {
        blocks.push({ type: "text", content: src.slice(lastIdx, match.index) });
      }
      blocks.push({ type: "code", lang: match[1] || "code", content: match[2].replace(/\n$/, "") });
      lastIdx = fenceRe.lastIndex;
    }
    if (lastIdx < src.length) {
      blocks.push({ type: "text", content: src.slice(lastIdx) });
    }

    return blocks.map((b, idx) => {
      if (b.type === "code") {
        const langLabel = escapeHtml(b.lang || "code");
        const encoded = escapeHtml(b.content);
        const highlighted = highlightCode(b.content, b.lang);
        return (
          `<div class="pbc-code-wrap" data-code-idx="${idx}">` +
            `<div class="pbc-code-head">` +
              `<span class="pbc-code-lang">${langLabel}</span>` +
              `<button class="pbc-code-copy" type="button" data-copy-code="${encoded}" aria-label="Copy ${langLabel} code">Copy Code</button>` +
            `</div>` +
            `<pre class="pbc-code-pre"><code>${highlighted}</code></pre>` +
          `</div>`
        );
      }

      const lines = b.content.split("\n");
      const out = [];
      let listMode = null;
      const closeList = () => {
        if (listMode) { out.push(`</${listMode}>`); listMode = null; }
      };

      for (const rawLine of lines) {
        const line = rawLine.trim();
        if (!line) { closeList(); continue; }
        if (/^###\s+/.test(line)) {
          closeList();
          out.push(`<div class="pbc-md-h" style="font-size:0.95rem;">${renderInlineMd(line.replace(/^###\s+/, ""))}</div>`);
        } else if (/^#{1,2}\s+/.test(line)) {
          closeList();
          out.push(`<div class="pbc-md-h" style="font-size:1.02rem;">${renderInlineMd(line.replace(/^#{1,2}\s+/, ""))}</div>`);
        } else if (/^[-*]\s+/.test(line)) {
          if (listMode !== "ul") { closeList(); out.push('<ul class="pbc-md-ul">'); listMode = "ul"; }
          out.push(`<li>${renderInlineMd(line.replace(/^[-*]\s+/, ""))}</li>`);
        } else if (/^\d+\.\s+/.test(line)) {
          if (listMode !== "ol") { closeList(); out.push('<ol class="pbc-md-ol">'); listMode = "ol"; }
          out.push(`<li>${renderInlineMd(line.replace(/^\d+\.\s+/, ""))}</li>`);
        } else {
          closeList();
          out.push(`<p class="pbc-md-p">${renderInlineMd(rawLine)}</p>`);
        }
      }
      closeList();
      return out.join("");
    }).join("");
  }

  async function copyText(text, btnEl, defaultLabel, doneLabel) {
    let copied = false;
    try {
      if (navigator && navigator.clipboard && navigator.clipboard.writeText) {
        await navigator.clipboard.writeText(text);
        copied = true;
      }
    } catch (_) {}
    if (!copied) {
      try {
        const ta = document.createElement("textarea");
        ta.value = text;
        ta.style.position = "fixed";
        ta.style.opacity = "0";
        document.body.appendChild(ta);
        ta.select();
        copied = document.execCommand("copy");
        document.body.removeChild(ta);
      } catch (_) {}
    }
    if (btnEl) {
      const orig = defaultLabel || btnEl.textContent;
      btnEl.textContent = copied ? (doneLabel || "Copied!") : "Copy failed";
      setTimeout(() => { if (btnEl.isConnected) btnEl.textContent = orig; }, 1600);
    }
  }

  function decodeHtmlAttr(str) {
    const ta = document.createElement("textarea");
    ta.innerHTML = str;
    return ta.value;
  }

  function formatFriendlyError(status, serverError) {
    const msg = String(serverError || "").trim();
    if (status === 401) return "Your session expired or you are signed out. Please sign in to continue using AI Chat.";
    if (status === 403) return "This website origin is not allowlisted on the AI backend proxy.";
    if (status === 413) return "Your message or conversation payload is too large. Start a New Chat or shorten your prompt.";
    if (status === 429) return msg || "Too many requests. Please wait a minute before sending another message.";
    if (status === 503) return "AI backend proxy is not fully configured yet (missing secret or service binding).";
    if (status === 504) return "The AI model took too long to respond. Please retry your prompt.";
    return msg || "Could not reach PBrain AI Chat right now. Please check your connection and try again.";
  }

  async function callBackendProxy(thread, requestScope) {
    const endpoint = getConfiguredEndpoint();
    if (!endpoint || !isAllowedBackendUrl(endpoint)) {
      const err = new Error(
        "Live AI Chat requires a deployed HTTPS Cloudflare Worker URL set in window.PBRAIN_AI_ENDPOINT inside pbrain-config.js. " +
        "For your security, PBrain never stores Gemini API keys in browser code or makes unproxied API calls."
      );
      err.code = "NOT_CONFIGURED";
      throw err;
    }

    const user = getVerifiedUser();
    if (!isFirebaseReady() || !user) {
      const err = new Error(
        "Sign in with your PBrain Firebase account to send live AI Chat prompts. " +
        "You are currently in device-only Local Workspace mode."
      );
      err.code = "AUTH_REQUIRED";
      throw err;
    }

    let idToken = await PBrainAuth.getIdToken(false);
    if (!idToken) {
      const err = new Error("Could not verify your session token. Please sign in again.");
      err.code = "AUTH_REQUIRED";
      throw err;
    }

    const apiMessages = thread.messages
      .filter(m => m.role === "user" || m.role === "model")
      .slice(-MAX_CONTEXT_MESSAGES)
      .map(m => ({ role: m.role, text: String(m.text || "").slice(0, 4000) }));

    // Strictly NO client-supplied uid / userId / email / systemInstruction
    const bodyPayload = JSON.stringify({
      model: thread.model,
      roleId: thread.roleId,
      language: thread.language,
      messages: apiMessages
    });

    const controller = new AbortController();
    activeAbortController = controller;
    const timeoutId = setTimeout(() => controller.abort(), REQUEST_TIMEOUT_MS);

    try {
      const doFetch = token => fetch(endpoint, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          "Authorization": `Bearer ${token}`
        },
        body: bodyPayload,
        signal: controller.signal
      });

      let res = await doFetch(idToken);
      if (res.status === 401 && currentScope === requestScope) {
        const refreshed = await PBrainAuth.getIdToken(true).catch(() => "");
        if (refreshed) res = await doFetch(refreshed);
      }

      const data = await res.json().catch(() => ({}));
      if (!res.ok) {
        throw new Error(formatFriendlyError(res.status, data && data.error));
      }
      if (!data || typeof data.reply !== "string" || !data.reply.trim()) {
        throw new Error("AI returned an empty response. Please try again.");
      }

      return {
        reply: data.reply.trim(),
        model: typeof data.model === "string" ? data.model : thread.model,
        citations: Array.isArray(data.citations)
          ? data.citations.filter(c => c && typeof c.uri === "string" && /^https?:\/\//i.test(c.uri)).slice(0, 8)
          : [],
        remainingPerMin: Number.isFinite(data.remainingPerMin) ? data.remainingPerMin : null
      };
    } catch (err) {
      if (err && err.name === "AbortError") {
        const timeoutErr = new Error("Request cancelled or timed out. Please try again.");
        timeoutErr.code = "ABORTED";
        throw timeoutErr;
      }
      throw err;
    } finally {
      clearTimeout(timeoutId);
      if (activeAbortController === controller) activeAbortController = null;
    }
  }

  async function sendPrompt(overrideText) {
    if (isSending) return;
    syncScopeWithAuth(false);

    const inputEl = document.getElementById("pbcPromptInput");
    const rawText = overrideText != null ? String(overrideText) : (inputEl ? inputEl.value : "");
    const text = rawText.trim();
    if (!text) return;
    if (text.length > 4000) {
      statusBanner = { kind: "error", text: "Prompt exceeds the 4,000-character limit. Please shorten your message." };
      render();
      return;
    }

    let thread = getActiveThread();
    if (!thread) {
      thread = createNewThread({ title: deriveThreadTitle(text), focusInput: false });
    } else if (thread.messages.length === 0 || thread.title === "New Chat") {
      thread.title = deriveThreadTitle(text);
    }

    thread.language = selectedLang;
    thread.model = selectedModel;
    thread.roleId = selectedRole;
    thread.messages.push({ role: "user", text, ts: Date.now() });
    if (thread.messages.length > MAX_MESSAGES_PER_THREAD) {
      thread.messages = thread.messages.slice(-MAX_MESSAGES_PER_THREAD);
    }
    thread.updatedAt = Date.now();
    sortThreads();
    if (inputEl && overrideText == null) inputEl.value = "";

    const requestScope = currentScope;
    const requestThreadId = thread.id;
    isSending = true;
    statusBanner = null;
    saveLocalCache();
    render();
    scrollStreamToBottom();

    try {
      const result = await callBackendProxy(thread, requestScope);
      if (currentScope !== requestScope) return; // Account switched mid-request
      const targetThread = threads.find(t => t.id === requestThreadId);
      if (!targetThread) return;

      targetThread.messages.push({
        role: "model",
        text: result.reply,
        model: result.model,
        citations: result.citations,
        ts: Date.now()
      });
      targetThread.updatedAt = Date.now();
      sortThreads();
      saveLocalCache();
      await saveThreadToCloud(targetThread);
    } catch (err) {
      if (currentScope !== requestScope) return;
      const targetThread = threads.find(t => t.id === requestThreadId);
      if (!targetThread) return;
      targetThread.messages.push({
        role: "error",
        text: err && err.message ? err.message : "Failed to get a response from AI Chat.",
        failedPrompt: text,
        ts: Date.now()
      });
      targetThread.updatedAt = Date.now();
      saveLocalCache();
    } finally {
      if (currentScope === requestScope) {
        isSending = false;
        render();
        scrollStreamToBottom();
      }
    }
  }

  function retryLastFailed(failedPrompt, msgIdx) {
    const thread = getActiveThread();
    if (!thread || !failedPrompt || isSending) return;
    const idx = Number(msgIdx);
    if (Number.isInteger(idx) && idx >= 0 && thread.messages[idx] && thread.messages[idx].role === "error") {
      thread.messages.splice(idx, 1);
      if (idx > 0 && thread.messages[idx - 1] && thread.messages[idx - 1].role === "user" && thread.messages[idx - 1].text === failedPrompt) {
        thread.messages.splice(idx - 1, 1);
      }
      saveLocalCache();
    }
    sendPrompt(failedPrompt);
  }

  function requestClearCurrentChat() {
    const thread = getActiveThread();
    if (!thread || thread.messages.length === 0) return;
    pendingConfirm = {
      title: "Clear this conversation?",
      text: `All ${thread.messages.length} messages in "${thread.title}" will be permanently removed from this chat.`,
      confirmLabel: "Clear Chat",
      onConfirm: async () => {
        thread.messages = [];
        thread.title = "New Chat";
        thread.updatedAt = Date.now();
        saveLocalCache();
        if (currentUid) await saveThreadToCloud(thread);
        statusBanner = { kind: "ok", text: "Conversation cleared." };
        render();
      }
    };
    render();
  }

  function requestDeleteThread(chatId) {
    const target = threads.find(t => t.id === chatId);
    if (!target) return;
    pendingConfirm = {
      title: "Delete conversation?",
      text: `Delete "${target.title}" from your ${currentUid ? "account history" : "local device history"}?`,
      confirmLabel: "Delete",
      onConfirm: async () => {
        const uidSnapshot = currentUid;
        threads = threads.filter(t => t.id !== chatId);
        if (activeThreadId === chatId) {
          activeThreadId = threads[0] ? threads[0].id : null;
        }
        saveLocalCache();
        if (uidSnapshot) await deleteThreadFromCloud(chatId, uidSnapshot);
        render();
      }
    };
    render();
  }

  function requestClearAllHistory() {
    if (!threads.length) return;
    pendingConfirm = {
      title: "Clear all chat history?",
      text: currentUid
        ? "This deletes all AI Chat conversations stored for your signed-in account. Other users are unaffected."
        : "This deletes all AI Chat conversations stored locally on this device.",
      confirmLabel: "Clear All History",
      onConfirm: async () => {
        const uidSnapshot = currentUid;
        const ids = threads.map(t => t.id);
        threads = [];
        activeThreadId = null;
        safeStorageRemove(getStorageKeyForScope(currentScope));
        if (uidSnapshot) {
          await Promise.all(ids.map(id => deleteThreadFromCloud(id, uidSnapshot)));
        }
        statusBanner = { kind: "ok", text: "All conversations in this workspace were cleared." };
        render();
      }
    };
    render();
  }

  function scrollStreamToBottom() {
    setTimeout(() => {
      const el = document.getElementById("pbcStream");
      if (el) el.scrollTop = el.scrollHeight;
    }, 20);
  }

  function getLangShort(id) {
    const found = LANGUAGES.find(l => l.id === id);
    return found ? found.short : "EN";
  }

  function buildEnvironmentNotice() {
    const endpointOk = isAllowedBackendUrl(getConfiguredEndpoint());
    const user = getVerifiedUser();
    if (!endpointOk) {
      return {
        kind: "warn",
        text: "Backend proxy not configured: Set window.PBRAIN_AI_ENDPOINT in pbrain-config.js to your deployed Cloudflare Worker URL (GEMINI_API_KEY stays server-side). You can organize conversations locally right now."
      };
    }
    if (!user) {
      return {
        kind: "warn",
        text: "Device-Only Local Workspace: Sign in with your PBrain Firebase account to send live AI Chat prompts and sync private per-user history."
      };
    }
    return null;
  }

  function formatTimeShort(ts) {
    if (!ts) return "";
    try {
      const d = new Date(ts);
      return d.toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" });
    } catch (_) {
      return "";
    }
  }

  function render() {
    const root = document.getElementById(ROOT_ID);
    if (!root) return;

    const active = getActiveThread();
    const user = getVerifiedUser();
    const q = searchQuery.trim().toLowerCase();
    const filteredThreads = q
      ? threads.filter(t =>
          t.title.toLowerCase().includes(q) ||
          t.messages.some(m => m.text.toLowerCase().includes(q))
        )
      : threads;

    const envNotice = buildEnvironmentNotice();
    const banner = statusBanner || envNotice;

    const sidebarHtml =
      `<aside class="pbc-sidebar ${drawerOpen ? "open" : ""}" aria-label="AI Chat Conversations">` +
        `<div class="pbc-sidebar-top">` +
          `<div class="pbc-sidebar-head">` +
            `<div class="pbc-sidebar-brand">` +
              `<span class="pbc-sidebar-brand-dot" aria-hidden="true">✦</span>` +
              `<span>PBrain AI Chat</span>` +
            `</div>` +
            `<button class="pbc-drawer-close" type="button" id="pbcDrawerCloseBtn" aria-label="Close chat history">✕</button>` +
          `</div>` +
          `<button class="pbc-new-chat-btn" type="button" id="pbcNewChatBtn" data-testid="pbc_new_chat_btn">＋ New Chat</button>` +
          `<input class="pbc-history-search" id="pbcHistorySearch" type="search" value="${escapeHtml(searchQuery)}" placeholder="Search conversations..." aria-label="Search conversations" />` +
        `</div>` +
        `<div class="pbc-thread-list" role="list">` +
          (filteredThreads.length
            ? filteredThreads.map(t => {
                const isActive = active && active.id === t.id;
                const msgCount = t.messages.length;
                return (
                  `<div class="pbc-thread-item ${isActive ? "active" : ""}" role="listitem">` +
                    `<button class="pbc-thread-select" type="button" data-select-thread="${escapeHtml(t.id)}">` +
                      `<div class="pbc-thread-title">${escapeHtml(t.title)}</div>` +
                      `<div class="pbc-thread-meta">` +
                        `<span class="pbc-lang-tag">${escapeHtml(getLangShort(t.language))}</span>` +
                        `<span>${msgCount} msg${msgCount === 1 ? "" : "s"}</span>` +
                      `</div>` +
                    `</button>` +
                    `<button class="pbc-thread-del" type="button" data-delete-thread="${escapeHtml(t.id)}" aria-label="Delete conversation ${escapeHtml(t.title)}" title="Delete">🗑</button>` +
                  `</div>`
                );
              }).join("")
            : `<div class="pbc-thread-empty">${q ? "No matching conversations." : "No conversations yet.<br>Start a new chat to ask any programming doubt."}</div>`
          ) +
        `</div>` +
        `<div class="pbc-sidebar-foot">` +
          `<div class="pbc-scope-pill ${user ? "cloud" : "local"}">` +
            (user
              ? `🔒 Private Account Sync<br><span style="font-weight:500;opacity:0.9;">UID isolated (${escapeHtml(user.email || user.uid.slice(0, 10))})</span>`
              : `📱 Device-Only Local Workspace<br><span style="font-weight:500;opacity:0.9;">Not synced to any cloud account</span>`) +
          `</div>` +
          `<button class="pbc-clear-all-btn" type="button" id="pbcClearAllBtn" ${threads.length ? "" : "disabled"} data-testid="pbc_clear_all_btn">Clear All History</button>` +
        `</div>` +
      `</aside>`;

    const streamContent = active && active.messages.length
      ? active.messages.map((m, idx) => {
          if (m.role === "user") {
            return (
              `<div class="pbc-msg-row user">` +
                `<div class="pbc-bubble">${escapeHtml(m.text)}</div>` +
              `</div>`
            );
          }
          if (m.role === "error") {
            return (
              `<div class="pbc-msg-row error">` +
                `<div class="pbc-avatar bot" aria-hidden="true">!</div>` +
                `<div class="pbc-bubble">` +
                  `<div>${escapeHtml(m.text)}</div>` +
                  (m.failedPrompt
                    ? `<div class="pbc-msg-actions"><button class="pbc-msg-action-btn" type="button" data-retry-idx="${idx}" data-retry-prompt="${escapeHtml(m.failedPrompt)}">↻ Retry</button></div>`
                    : "") +
                `</div>` +
              `</div>`
            );
          }
          const citationsHtml = Array.isArray(m.citations) && m.citations.length
            ? `<div class="pbc-citations">` +
                m.citations.map(c =>
                  `<a class="pbc-cite-link" href="${escapeHtml(c.uri)}" target="_blank" rel="noopener noreferrer">${escapeHtml(c.title)}</a>`
                ).join("") +
              `</div>`
            : "";

          return (
            `<div class="pbc-msg-row model">` +
              `<div class="pbc-avatar bot" aria-hidden="true">✦</div>` +
              `<div class="pbc-bubble">` +
                renderMarkdown(m.text) +
                citationsHtml +
                `<div class="pbc-msg-actions">` +
                  `<button class="pbc-msg-action-btn" type="button" data-copy-response="${escapeHtml(m.text)}">Copy Response</button>` +
                  (m.model ? `<span style="font-size:0.68rem;color:var(--text-muted);">${escapeHtml(m.model)}</span>` : "") +
                  (m.ts ? `<span style="font-size:0.68rem;color:var(--text-muted);margin-left:auto;">${escapeHtml(formatTimeShort(m.ts))}</span>` : "") +
                `</div>` +
              `</div>` +
            `</div>`
          );
        }).join("") +
        (isSending
          ? `<div class="pbc-msg-row model"><div class="pbc-avatar bot" aria-hidden="true">✦</div><div class="pbc-bubble"><div class="pbc-typing" aria-label="AI is thinking"><span class="pbc-dot"></span><span class="pbc-dot"></span><span class="pbc-dot"></span><span style="font-size:0.8rem;color:var(--text-muted);margin-left:4px;">Thinking…</span></div></div></div>`
          : "")
      : `<div class="pbc-welcome">` +
          `<div class="pbc-welcome-icon" aria-hidden="true">✦</div>` +
          `<h2>Ask Anything About Coding &amp; CS</h2>` +
          `<p>Step-by-step explanations in <strong>English</strong> or <strong>ಕನ್ನಡ</strong> for C, C++, Java, Python, R, HTML, CSS, JavaScript, DBMS, Linux, DSA &amp; Data Science.</p>` +
          `<div class="pbc-starter-grid">` +
            STARTERS.map(s =>
              `<button class="pbc-starter-card" type="button" data-starter-prompt="${escapeHtml(s.prompt)}">` +
                `<span class="pbc-starter-title">${escapeHtml(s.title)}</span>` +
                `<span class="pbc-starter-sub">${escapeHtml(s.sub)}</span>` +
              `</button>`
            ).join("") +
          `</div>` +
        `</div>`;

    const modalHtml = pendingConfirm
      ? `<div class="pbc-modal-backdrop" id="pbcModalBackdrop" role="dialog" aria-modal="true" aria-labelledby="pbcModalTitle">` +
          `<div class="pbc-modal-card">` +
            `<div class="pbc-modal-title" id="pbcModalTitle">${escapeHtml(pendingConfirm.title)}</div>` +
            `<div class="pbc-modal-text">${escapeHtml(pendingConfirm.text)}</div>` +
            `<div class="pbc-modal-actions">` +
              `<button class="pbc-btn-ghost" type="button" id="pbcModalCancelBtn">Cancel</button>` +
              `<button class="pbc-btn-danger" type="button" id="pbcModalConfirmBtn" data-testid="pbc_modal_confirm_btn">${escapeHtml(pendingConfirm.confirmLabel || "Confirm")}</button>` +
            `</div>` +
          `</div>` +
        `</div>`
      : "";

    root.innerHTML =
      `<div class="pbc-drawer-backdrop ${drawerOpen ? "open" : ""}" id="pbcDrawerBackdrop"></div>` +
      `<div class="pbc-shell">` +
        sidebarHtml +
        `<div class="pbc-main">` +
          `<div class="pbc-toolbar">` +
            `<div class="pbc-toolbar-left">` +
              `<button class="pbc-menu-btn" type="button" id="pbcMenuBtn" aria-label="Open chat history" data-testid="pbc_menu_btn">☰</button>` +
              `<div class="pbc-active-heading">` +
                `<div class="pbc-active-title">${escapeHtml(active ? active.title : "New Chat")}</div>` +
                `<div class="pbc-active-sub">${escapeHtml(getLangShort(selectedLang))} • ${escapeHtml(selectedModel)}</div>` +
              `</div>` +
            `</div>` +
            `<div class="pbc-toolbar-controls">` +
              `<select class="pbc-select" id="pbcLangSelect" aria-label="Response Language">` +
                LANGUAGES.map(l => `<option value="${l.id}" ${selectedLang === l.id ? "selected" : ""}>${escapeHtml(l.label)}</option>`).join("") +
              `</select>` +
              `<select class="pbc-select" id="pbcRoleSelect" aria-label="Assistant Mode">` +
                ROLES.map(r => `<option value="${r.id}" ${selectedRole === r.id ? "selected" : ""}>${escapeHtml(r.label)}</option>`).join("") +
              `</select>` +
              `<select class="pbc-select" id="pbcModelSelect" aria-label="Gemini Model">` +
                MODELS.map(m => `<option value="${m.id}" ${selectedModel === m.id ? "selected" : ""}>${escapeHtml(m.label)}</option>`).join("") +
              `</select>` +
              `<button class="pbc-icon-action danger" type="button" id="pbcClearChatBtn" ${active && active.messages.length ? "" : "disabled"} data-testid="pbc_clear_chat_btn">Clear Chat</button>` +
            `</div>` +
          `</div>` +
          (banner ? `<div class="pbc-status-banner ${escapeHtml(banner.kind)}" role="status">${escapeHtml(banner.text)}</div>` : "") +
          `<div class="pbc-stream" id="pbcStream" aria-live="polite">${streamContent}</div>` +
          `<div class="pbc-composer">` +
            `<div class="pbc-composer-box">` +
              `<textarea class="pbc-textarea" id="pbcPromptInput" rows="1" maxlength="4000" placeholder="${selectedLang === "kn" ? "ನಿಮ್ಮ ಪ್ರೋಗ್ರಾಮಿಂಗ್ ಸಂದೇಹವನ್ನು ಕೇಳಿ..." : "Ask a coding doubt, paste code, or an error message..."}" ${isSending ? "disabled" : ""} data-testid="pbc_prompt_input"></textarea>` +
              `<button class="pbc-send-btn" type="button" id="pbcSendBtn" ${isSending ? "disabled" : ""} data-testid="pbc_send_btn">${isSending ? "…" : "Send"}</button>` +
            `</div>` +
            `<div class="pbc-composer-hint">` +
              `<span>Enter to send • Shift+Enter for new line</span>` +
              `<span>API key secured server-side • Never stored in browser</span>` +
            `</div>` +
          `</div>` +
        `</div>` +
      `</div>` +
      modalHtml;

    bindEvents(root);
  }

  function bindEvents(root) {
    const newBtn = root.querySelector("#pbcNewChatBtn");
    if (newBtn) newBtn.addEventListener("click", () => createNewThread({ focusInput: true }));

    const menuBtn = root.querySelector("#pbcMenuBtn");
    if (menuBtn) menuBtn.addEventListener("click", () => { drawerOpen = true; render(); });

    const closeBtn = root.querySelector("#pbcDrawerCloseBtn");
    if (closeBtn) closeBtn.addEventListener("click", () => { drawerOpen = false; render(); });

    const backdrop = root.querySelector("#pbcDrawerBackdrop");
    if (backdrop) backdrop.addEventListener("click", () => { drawerOpen = false; render(); });

    const searchInput = root.querySelector("#pbcHistorySearch");
    if (searchInput) {
      searchInput.addEventListener("input", e => {
        searchQuery = e.target.value || "";
        const cursor = e.target.selectionStart;
        render();
        const nextInput = document.getElementById("pbcHistorySearch");
        if (nextInput) {
          nextInput.focus();
          try { nextInput.setSelectionRange(cursor, cursor); } catch (_) {}
        }
      });
    }

    const langSelect = root.querySelector("#pbcLangSelect");
    if (langSelect) {
      langSelect.addEventListener("change", e => {
        selectedLang = LANGUAGES.some(l => l.id === e.target.value) ? e.target.value : "en";
        const active = getActiveThread();
        if (active) { active.language = selectedLang; saveLocalCache(); }
        render();
      });
    }

    const roleSelect = root.querySelector("#pbcRoleSelect");
    if (roleSelect) {
      roleSelect.addEventListener("change", e => {
        selectedRole = ROLES.some(r => r.id === e.target.value) ? e.target.value : ROLES[0].id;
        const active = getActiveThread();
        if (active) { active.roleId = selectedRole; saveLocalCache(); }
      });
    }

    const modelSelect = root.querySelector("#pbcModelSelect");
    if (modelSelect) {
      modelSelect.addEventListener("change", e => {
        selectedModel = MODELS.some(m => m.id === e.target.value) ? e.target.value : MODELS[0].id;
        const active = getActiveThread();
        if (active) { active.model = selectedModel; saveLocalCache(); }
        render();
      });
    }

    const clearChatBtn = root.querySelector("#pbcClearChatBtn");
    if (clearChatBtn) clearChatBtn.addEventListener("click", requestClearCurrentChat);

    const clearAllBtn = root.querySelector("#pbcClearAllBtn");
    if (clearAllBtn) clearAllBtn.addEventListener("click", requestClearAllHistory);

    const sendBtn = root.querySelector("#pbcSendBtn");
    if (sendBtn) sendBtn.addEventListener("click", () => sendPrompt());

    const promptInput = root.querySelector("#pbcPromptInput");
    if (promptInput) {
      promptInput.addEventListener("keydown", e => {
        if (e.key === "Enter" && !e.shiftKey && !e.isComposing) {
          e.preventDefault();
          sendPrompt();
        }
      });
    }

    root.querySelectorAll("[data-select-thread]").forEach(btn => {
      btn.addEventListener("click", () => {
        activeThreadId = btn.getAttribute("data-select-thread");
        const t = getActiveThread();
        if (t) {
          selectedLang = t.language;
          selectedModel = t.model;
          selectedRole = t.roleId;
        }
        drawerOpen = false;
        statusBanner = null;
        render();
        scrollStreamToBottom();
      });
    });

    root.querySelectorAll("[data-delete-thread]").forEach(btn => {
      btn.addEventListener("click", e => {
        e.stopPropagation();
        requestDeleteThread(btn.getAttribute("data-delete-thread"));
      });
    });

    root.querySelectorAll("[data-starter-prompt]").forEach(btn => {
      btn.addEventListener("click", () => {
        const prompt = decodeHtmlAttr(btn.getAttribute("data-starter-prompt") || "");
        if (prompt) sendPrompt(prompt);
      });
    });

    root.querySelectorAll("[data-copy-code]").forEach(btn => {
      btn.addEventListener("click", () => {
        const raw = decodeHtmlAttr(btn.getAttribute("data-copy-code") || "");
        copyText(raw, btn, "Copy Code", "Copied ✓");
      });
    });

    root.querySelectorAll("[data-copy-response]").forEach(btn => {
      btn.addEventListener("click", () => {
        const raw = decodeHtmlAttr(btn.getAttribute("data-copy-response") || "");
        copyText(raw, btn, "Copy Response", "Copied ✓");
      });
    });

    root.querySelectorAll("[data-retry-idx]").forEach(btn => {
      btn.addEventListener("click", () => {
        const idx = btn.getAttribute("data-retry-idx");
        const prompt = decodeHtmlAttr(btn.getAttribute("data-retry-prompt") || "");
        retryLastFailed(prompt, idx);
      });
    });

    const cancelBtn = root.querySelector("#pbcModalCancelBtn");
    if (cancelBtn) cancelBtn.addEventListener("click", () => { pendingConfirm = null; render(); });

    const modalBackdrop = root.querySelector("#pbcModalBackdrop");
    if (modalBackdrop) {
      modalBackdrop.addEventListener("click", e => {
        if (e.target === modalBackdrop) { pendingConfirm = null; render(); }
      });
    }

    const confirmBtn = root.querySelector("#pbcModalConfirmBtn");
    if (confirmBtn && pendingConfirm && typeof pendingConfirm.onConfirm === "function") {
      const fn = pendingConfirm.onConfirm;
      confirmBtn.addEventListener("click", () => {
        pendingConfirm = null;
        fn();
      });
    }
  }

  function onShow() {
    syncScopeWithAuth(false);
    render();
    scrollStreamToBottom();
  }

  function onAuthChanged() {
    syncScopeWithAuth(true);
    const pageEl = document.getElementById("page-ai-chat");
    if (pageEl && pageEl.classList.contains("active")) {
      render();
    }
  }

  // Test & diagnostic helpers (safe read-only metadata, never exposes secrets)
  function _debugState() {
    return {
      scope: currentScope,
      uid: currentUid,
      threadCount: threads.length,
      activeThreadId,
      storageKey: getStorageKeyForScope(currentScope),
      endpointConfigured: isAllowedBackendUrl(getConfiguredEndpoint()),
      isSending
    };
  }

  return {
    onShow,
    onAuthChanged,
    render,
    createNewThread,
    sendPrompt,
    renderMarkdown,
    highlightCode,
    isAllowedBackendUrl,
    _debugState
  };
})();
