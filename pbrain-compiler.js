// PBrain Real Multi-Language Code Runner
// Supports HTML/CSS live iframe, Browser Web Worker JS, Judge0 CE/Extra-CE, Wandbox & Codapi failover.
// ZERO fake regex/template output simulation.
const PBrainCompiler = (() => {
  const CONFIG_KEY = "pbrain_compiler_config_v1";
  const DEFAULT_JUDGE0_URL = "https://ce.judge0.com";
  const EXTRA_JUDGE0_URL = "https://extra-ce.judge0.com";
  const WANDBOX_BASE_URL = "https://wandbox.org";
  const CODAPI_EXEC_URL = "https://api.codapi.org/v1/exec";

  const LANGUAGES = [
    { id: "java", name: "Java", version: "Java (JDK 17)", judge0Id: 91, extraJudge0Id: 4, fileName: "Main.java", codapi: "java" },
    { id: "python", name: "Python", version: "Python 3", judge0Id: 113, extraJudge0Id: 31, fileName: "main.py", codapi: "python" },
    { id: "c", name: "C", version: "C (GCC)", judge0Id: 103, extraJudge0Id: 1, fileName: "main.c", codapi: "c" },
    { id: "cpp", name: "C++", version: "C++ 17/20", judge0Id: 105, extraJudge0Id: 2, fileName: "main.cpp", codapi: "cpp" },
    { id: "kotlin", name: "Kotlin", version: "Kotlin 2.x", judge0Id: 111, extraJudge0Id: null, fileName: "Main.kt", codapi: "kotlin" },
    { id: "javascript", name: "JavaScript", version: "Browser / Node 22", judge0Id: 102, extraJudge0Id: null, fileName: "main.js", codapi: "javascript" },
    { id: "html", name: "HTML & CSS", version: "HTML5 + CSS3 Live", judge0Id: null, extraJudge0Id: null, fileName: "index.html", codapi: null },
    { id: "csharp", name: "C#", version: "C# (.NET/Mono)", judge0Id: 51, extraJudge0Id: 29, fileName: "Main.cs", codapi: "dotnet" },
    { id: "go", name: "Go", version: "Go 1.23", judge0Id: 107, extraJudge0Id: null, fileName: "main.go", codapi: "go" },
    { id: "ruby", name: "Ruby", version: "Ruby", judge0Id: 72, extraJudge0Id: null, fileName: "main.rb", codapi: "ruby" },
    { id: "php", name: "PHP", version: "PHP 8", judge0Id: 98, extraJudge0Id: null, fileName: "main.php", codapi: "php" },
    { id: "r", name: "R", version: "R Stats", judge0Id: 80, extraJudge0Id: 25, fileName: "main.R", codapi: "r" },
    { id: "bash", name: "Bash", version: "Bash 5", judge0Id: 46, extraJudge0Id: null, fileName: "script.sh", codapi: "sh" }
  ];

  let wandboxCatalog = null;
  let wandboxFetchedAt = 0;
  const listeners = [];

  function onAfterExecute(fn) {
    if (typeof fn === "function" && !listeners.includes(fn)) listeners.push(fn);
  }

  function notifyExecuted(langId, code, res) {
    listeners.forEach(fn => {
      try { fn(langId, code, res); } catch (_) {}
    });
  }

  function getConfig() {
    try {
      const raw = localStorage.getItem(CONFIG_KEY);
      return raw ? { judge0Url: DEFAULT_JUDGE0_URL, rapidApiKey: "", codapiApiKey: "", forceRemoteJs: false, ...JSON.parse(raw) } : { judge0Url: DEFAULT_JUDGE0_URL, rapidApiKey: "", codapiApiKey: "", forceRemoteJs: false };
    } catch (_) {
      return { judge0Url: DEFAULT_JUDGE0_URL, rapidApiKey: "", codapiApiKey: "", forceRemoteJs: false };
    }
  }

  function saveConfig(cfg) {
    try { localStorage.setItem(CONFIG_KEY, JSON.stringify(cfg)); } catch (_) {}
  }

  function needsExtraCeRuntime(langId, code) {
    if (langId === "python") {
      return /\b(numpy|pandas|matplotlib|sklearn|scikit-learn|scipy|seaborn|torch|tensorflow|cv2|PIL)\b/.test(code);
    }
    if (langId === "r") {
      return /\b(ggplot2|dplyr|tidyr|plot\(|hist\(|boxplot\(|barplot\()\b/.test(code);
    }
    return false;
  }

  function needsRemoteNodeJs(code, cfg) {
    return !!(cfg.forceRemoteJs || /\b(require\s*\(|process\.|fs\.|import\s+.*\s+from\s+['"]fs['"])/.test(code));
  }

  async function executeJavaScriptWorker(code, stdin) {
    return new Promise((resolve) => {
      const workerBody = `
        self.onmessage = function(ev) {
          const logs = [];
          const fmt = (a) => {
            if (typeof a === "string") return a;
            try { return JSON.stringify(a); } catch (_) { return String(a); }
          };
          const fakeConsole = {
            log: (...args) => logs.push(args.map(fmt).join(" ")),
            info: (...args) => logs.push(args.map(fmt).join(" ")),
            warn: (...args) => logs.push("[WARN] " + args.map(fmt).join(" ")),
            error: (...args) => logs.push("[ERROR] " + args.map(fmt).join(" "))
          };
          const STDIN = ev.data.stdin || "";
          try {
            const fn = new Function("console", "STDIN", ev.data.code);
            const t0 = performance.now();
            fn(fakeConsole, STDIN);
            const dt = ((performance.now() - t0) / 1000).toFixed(3);
            self.postMessage({ ok: true, stdout: logs.join("\\n"), stderr: "", time: dt });
          } catch (err) {
            self.postMessage({ ok: false, stdout: logs.join("\\n"), stderr: (err && (err.stack || err.message)) || String(err), time: "0.000" });
          }
        };
      `;
      let url = null;
      let worker = null;
      let settled = false;
      const finish = (res) => {
        if (settled) return;
        settled = true;
        clearTimeout(timer);
        if (worker) try { worker.terminate(); } catch (_) {}
        if (url) try { URL.revokeObjectURL(url); } catch (_) {}
        resolve(res);
      };
      const timer = setTimeout(() => {
        finish({
          success: false,
          provider: "Browser Web Worker JS",
          compilerVersion: "Browser JS Engine",
          stdout: "",
          compileError: "",
          runtimeError: "Execution timed out after 4.0 seconds (possible infinite loop).",
          time: "4.000s"
        });
      }, 4000);

      try {
        url = URL.createObjectURL(new Blob([workerBody], { type: "application/javascript" }));
        worker = new Worker(url);
        worker.onmessage = (e) => {
          const d = e.data || {};
          finish({
            success: !!d.ok,
            provider: "Browser Web Worker JS",
            compilerVersion: "Browser JS (ES2023)",
            stdout: d.stdout || (d.ok ? "(Executed cleanly — no console output)" : ""),
            compileError: "",
            runtimeError: d.stderr || "",
            time: `${d.time || "0.001"}s`
          });
        };
        worker.onerror = (e) => {
          finish({
            success: false,
            provider: "Browser Web Worker JS",
            compilerVersion: "Browser JS (ES2023)",
            stdout: "",
            compileError: e.message || "Syntax / Worker Error",
            runtimeError: "",
            time: "0.000s"
          });
        };
        worker.postMessage({ code, stdin: stdin || "" });
      } catch (err) {
        finish({
          success: false,
          provider: "Browser JS",
          compilerVersion: "Browser JS",
          stdout: "",
          compileError: "",
          runtimeError: "Browser Worker init failed: " + (err.message || err),
          time: "0.000s"
        });
      }
    });
  }

  async function fetchWithTimeout(url, options, timeoutMs = 15000) {
    const ctrl = new AbortController();
    const id = setTimeout(() => ctrl.abort(), timeoutMs);
    try {
      return await fetch(url, { ...options, signal: ctrl.signal });
    } finally {
      clearTimeout(id);
    }
  }

  async function tryJudge0(baseUrl, languageId, code, stdin, cfg, providerName) {
    const cleanBase = baseUrl.replace(/\/+$/, "");
    const headers = { "Content-Type": "application/json" };
    if (cfg.rapidApiKey && cleanBase.includes("rapidapi")) {
      headers["X-RapidAPI-Key"] = cfg.rapidApiKey.trim();
      try { headers["X-RapidAPI-Host"] = new URL(cleanBase).host; } catch (_) {}
    }

    const resp = await fetchWithTimeout(`${cleanBase}/submissions?base64_encoded=false&wait=true`, {
      method: "POST",
      headers,
      body: JSON.stringify({
        language_id: languageId,
        source_code: code,
        stdin: stdin || ""
      })
    }, 18000);

    if (!resp.ok) {
      throw new Error(`${providerName} HTTP ${resp.status}`);
    }

    let data = await resp.json();
    if (data && data.token && (!data.status || data.status.id <= 2)) {
      for (let i = 0; i < 10; i++) {
        await new Promise(r => setTimeout(r, 850));
        const poll = await fetchWithTimeout(`${cleanBase}/submissions/${encodeURIComponent(data.token)}?base64_encoded=false`, { headers }, 10000);
        if (!poll.ok) break;
        data = await poll.json();
        if (data.status && data.status.id > 2) break;
      }
    }

    const statusId = data?.status?.id || 0;
    const statusDesc = data?.status?.description || "Completed";
    const stdout = data?.stdout || "";
    const compileError = data?.compile_output || "";
    const runtimeError = [data?.stderr || "", data?.message || ""].filter(Boolean).join("\n");
    const ok = statusId === 3 && !compileError;

    return {
      success: ok,
      provider: providerName,
      compilerVersion: statusDesc,
      stdout,
      compileError,
      runtimeError,
      time: data?.time ? `${data.time}s` : null,
      memoryKb: data?.memory || null
    };
  }

  function pickWandboxCompiler(catalog, langId) {
    const matchNames = {
      c: x => x.language?.toLowerCase() === "c" && x.name.startsWith("gcc-"),
      cpp: x => x.language?.toLowerCase() === "c++" && x.name.startsWith("gcc-"),
      java: x => x.language?.toLowerCase() === "java",
      python: x => x.language?.toLowerCase() === "python" && x.name.startsWith("cpython-3"),
      kotlin: x => x.language?.toLowerCase() === "kotlin" || x.name.startsWith("kotlin"),
      javascript: x => x.language?.toLowerCase() === "javascript" || x.name.startsWith("nodejs"),
      csharp: x => x.language?.toLowerCase() === "c#" || x.name.startsWith("mono") || x.name.startsWith("dotnet"),
      go: x => x.language?.toLowerCase() === "go",
      ruby: x => x.language?.toLowerCase() === "ruby",
      php: x => x.language?.toLowerCase() === "php",
      r: x => x.language?.toLowerCase() === "r",
      bash: x => (x.language || "").toLowerCase().includes("bash") || x.name === "bash"
    };
    const pred = matchNames[langId];
    if (!pred) return null;
    const list = catalog.filter(pred).sort((a, b) => {
      const aHead = a.name.includes("head") ? 1 : 0;
      const bHead = b.name.includes("head") ? 1 : 0;
      return aHead - bHead;
    });
    return list[0] || null;
  }

  async function tryWandbox(langId, code, stdin) {
    if (!wandboxCatalog || (Date.now() - wandboxFetchedAt) > 10 * 60 * 1000) {
      const catResp = await fetchWithTimeout(`${WANDBOX_BASE_URL}/api/list.json`, { method: "GET" }, 10000);
      if (!catResp.ok) throw new Error(`Wandbox catalog HTTP ${catResp.status}`);
      wandboxCatalog = await catResp.json();
      wandboxFetchedAt = Date.now();
    }
    const compiler = pickWandboxCompiler(wandboxCatalog, langId);
    if (!compiler) throw new Error(`Wandbox does not list ${langId}`);

    let prepared = code;
    if (langId === "java") {
      prepared = code.replace(/^(\s*)public\s+((?:(?:abstract|final|sealed|non-sealed|static)\s+)*class\s+Main\b)/m, "$1$2");
    }
    const resp = await fetchWithTimeout(`${WANDBOX_BASE_URL}/api/compile.json`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ compiler: compiler.name, code: prepared, stdin: stdin || "" })
    }, 18000);
    if (!resp.ok) throw new Error(`Wandbox compile HTTP ${resp.status}`);
    const body = await resp.json();
    const ok = (body.status === "0" || (!body.status && !body.signal && !body.compiler_error && !body.program_error));
    return {
      success: ok,
      provider: "Wandbox Backup",
      compilerVersion: compiler["display-name"] || compiler.name,
      stdout: body.program_output || "",
      compileError: [body.compiler_error || "", body.compiler_message || ""].filter(Boolean).join("\n"),
      runtimeError: [body.program_error || "", body.program_message || "", body.signal ? `Signal: ${body.signal}` : ""].filter(Boolean).join("\n"),
      time: null
    };
  }

  async function tryCodapi(langSpec, code, stdin, cfg) {
    if (!langSpec.codapi) throw new Error(`Codapi unsupported for ${langSpec.id}`);
    if (stdin && stdin.trim() && langSpec.id !== "python") {
      throw new Error("Codapi skipped: custom stdin stream not supported for non-Python sandboxes.");
    }
    let prepared = code;
    if (langSpec.id === "python" && stdin && stdin.trim()) {
      prepared = `import sys as _pb_sys, io as _pb_io\n_pb_sys.stdin = _pb_io.StringIO(${JSON.stringify(stdin)})\n` + code;
    }
    const fileKey = langSpec.id === "java" ? "Main.java" : langSpec.id === "kotlin" ? "Main.kt" : "";
    const headers = { "Content-Type": "application/json" };
    if (cfg.codapiApiKey && cfg.codapiApiKey.trim()) headers["Authorization"] = `Bearer ${cfg.codapiApiKey.trim()}`;

    const resp = await fetchWithTimeout(CODAPI_EXEC_URL, {
      method: "POST",
      headers,
      body: JSON.stringify({ sandbox: langSpec.codapi, command: "run", files: { [fileKey]: prepared } })
    }, 18000);
    if (!resp.ok) throw new Error(`Codapi HTTP ${resp.status}`);
    const body = await resp.json();
    const ok = !!body.ok;
    return {
      success: ok,
      provider: "Codapi Backup",
      compilerVersion: `Codapi (${langSpec.codapi})`,
      stdout: body.stdout || "",
      compileError: !ok && /(error:|syntax error|cannot find symbol)/i.test(body.stderr || "") ? (body.stderr || "") : "",
      runtimeError: ok ? (body.stderr || "") : (!/(error:|syntax error|cannot find symbol)/i.test(body.stderr || "") ? (body.stderr || "") : ""),
      time: body.duration != null ? `${(body.duration / 1000).toFixed(3)}s` : null
    };
  }

  async function executeInternal(langSpec, code, stdin) {
    if (langSpec.id === "html") {
      return {
        success: true,
        isHtmlPreview: true,
        htmlContent: code,
        provider: "Browser HTML5/CSS3 Renderer",
        compilerVersion: "Sandboxed Live Preview",
        stdout: "Live HTML & CSS rendered cleanly below.",
        compileError: "",
        runtimeError: "",
        time: "0.001s"
      };
    }

    const cfg = getConfig();
    if (langSpec.id === "javascript" && !needsRemoteNodeJs(code, cfg)) {
      return await executeJavaScriptWorker(code, stdin);
    }

    const errors = [];
    const primaryUrl = (cfg.judge0Url && cfg.judge0Url.trim()) || DEFAULT_JUDGE0_URL;
    const useExtraCe = needsExtraCeRuntime(langSpec.id, code) && langSpec.extraJudge0Id;

    if (useExtraCe && primaryUrl === DEFAULT_JUDGE0_URL) {
      try {
        return await tryJudge0(EXTRA_JUDGE0_URL, langSpec.extraJudge0Id, code, stdin, cfg, "Judge0 Extra CE");
      } catch (e) { errors.push(e.message || String(e)); }
    }

    if (langSpec.judge0Id) {
      try {
        return await tryJudge0(primaryUrl, langSpec.judge0Id, code, stdin, cfg, primaryUrl === DEFAULT_JUDGE0_URL ? "Judge0 CE" : "Custom Judge0");
      } catch (e) { errors.push(e.message || String(e)); }
    }

    try {
      return await tryWandbox(langSpec.id, code, stdin);
    } catch (e) { errors.push(e.message || String(e)); }

    try {
      return await tryCodapi(langSpec, code, stdin, cfg);
    } catch (e) { errors.push(e.message || String(e)); }

    return {
      success: false,
      isInfraError: true,
      provider: "No Execution Backend Reachable",
      compilerVersion: langSpec.version,
      stdout: "",
      compileError: "",
      runtimeError: `Live execution could not reach external compiler APIs (${errors.join(" | ")}).\n\nPossible causes:\n• Browser offline or network firewall blocking public compiler APIs (ce.judge0.com, wandbox.org, api.codapi.org)\n• Public API rate limit (429) or CORS restriction from your origin\n\nTip: Configure a personal RapidAPI / self-hosted Judge0 endpoint in Compiler API Settings below, or use HTML/CSS & Browser JS which run 100% locally.`,
      time: null
    };
  }

  async function execute(langId, code, stdin = "") {
    const langSpec = LANGUAGES.find(l => l.id === langId) || LANGUAGES[0];
    const res = await executeInternal(langSpec, code, stdin);
    notifyExecuted(langSpec.id, code, res);
    return res;
  }

  function formatResult(res) {
    const parts = [];
    const statusLine = `[${res.provider}${res.compilerVersion ? " • " + res.compilerVersion : ""}${res.time ? " • " + res.time : ""}${res.memoryKb ? " • " + res.memoryKb + " KB" : ""}]`;
    parts.push(statusLine);
    if (res.compileError && res.compileError.trim()) {
      parts.push("\n--- Compilation Error ---\n" + res.compileError.trim());
    }
    if (res.stdout && res.stdout.trim()) {
      parts.push("\n--- Output ---\n" + res.stdout.trimEnd());
    } else if (res.success && !res.isHtmlPreview) {
      parts.push("\n--- Output ---\n(Program finished with exit code 0 and empty stdout)");
    }
    if (res.runtimeError && res.runtimeError.trim()) {
      parts.push("\n--- Runtime / Diagnostics ---\n" + res.runtimeError.trim());
    }
    return parts.join("\n");
  }

  return {
    LANGUAGES,
    getConfig,
    saveConfig,
    onAfterExecute,
    execute,
    formatResult
  };
})();
