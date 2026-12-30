// PBrain Real Multi-Language Code Runner & Universal Visual Extraction Engine
// Supports HTML/CSS live iframe, Browser Web Worker JS (with PBrainViz), Judge0 CE/Extra-CE (base64),
// Wandbox & Codapi failover, Headless Python Matplotlib/Seaborn/Plotly/Pandas & Headless R Cairo/ggplot2/Lattice.
// ZERO fake outputs or fabricated graph images.
const PBrainCompiler = (() => {
  const CONFIG_KEY = "pbrain_compiler_config_v1";
  const DEFAULT_JUDGE0_URL = "https://ce.judge0.com";
  const EXTRA_JUDGE0_URL = "https://extra-ce.judge0.com";
  const WANDBOX_BASE_URL = "https://wandbox.org";
  const CODAPI_EXEC_URL = "https://api.codapi.org/v1/exec";

  const PYTHON_ML_DS_ID = 31; // Python for ML (3.12.5) on extra-ce.judge0.com
  const PYTHON_ML_DL_ID = 25; // Python for ML (3.11.2 - TF/PyTorch) on extra-ce.judge0.com
  const PYODIDE_CDN_JS = "https://cdn.jsdelivr.net/pyodide/v0.26.4/full/pyodide.js";
  const PYODIDE_CDN_SRI = "sha384-i3R37b3tF+HWudsUf1VSEOY2YxwSNMqY8DQa9Z0O3xh+NkJ9o+yjcGyIi5huj+nB";
  const PYODIDE_INDEX_URL = "https://cdn.jsdelivr.net/pyodide/v0.26.4/full/";
  const SQLJS_CDN_BASE = "https://cdnjs.cloudflare.com/ajax/libs/sql.js/1.10.3/";
  const SQLJS_WASM_JS_SRI = "sha384-8D3Rsfo535FqoC1pHCCQMrNf75UgzyoG/HQm9zOzITRrz3QKzecc2E7JXKGCXoWu";

  // Strict exact-hostname allowlist for remote compiler endpoints (HTTPS only, no credentials/keys in browser).
  const APPROVED_COMPILER_HOSTS = new Set([
    "ce.judge0.com",
    "extra-ce.judge0.com",
    "wandbox.org",
    "api.codapi.org"
  ]);
  const MAX_SVG_BYTES = 2 * 1024 * 1024;
  const MAX_EPS_BYTES = 2 * 1024 * 1024;
  const MAX_PLOT_BINARY_BYTES = 4 * 1024 * 1024;

  let pyodideInstancePromise = null;
  let sqlJsPromise = null;

  const PLOT_MARKER_PREFIX = "__PBRAIN_PLOT_PNG__:";
  const PLOT_JPEG_MARKER_PREFIX = "__PBRAIN_PLOT_JPEG__:";
  const PLOT_SVG_MARKER_PREFIX = "__PBRAIN_PLOT_SVG__:";
  const PLOT_EPS_MARKER_PREFIX = "__PBRAIN_PLOT_EPS__:";
  const PLOT_EPSZ_MARKER_PREFIX = "__PBRAIN_PLOT_EPSZ__:";
  const PLOT_ERROR_MARKER_PREFIX = "__PBRAIN_PLOT_ERR__:";
  const PLOTLY_MARKER_PREFIX = "__PBRAIN_PLOTLY_JSON__:";
  const TABLE_MARKER_PREFIX = "__PBRAIN_TABLE_JSON__:";

  const MAX_CAPTURED_PLOTS = 8;
  const MAX_CAPTURED_PLOTLY_CHARTS = 8;
  const MAX_CAPTURED_TABLES = 8;
  const MAX_PLOTLY_JSON_CHARS = 1500000;
  const MAX_CLEAN_STDOUT_CHARS = 32000;

  const LANGUAGES = [
    { id: "java", name: "Java", version: "Java (JDK 17)", judge0Id: 91, extraJudge0Id: 4, fileName: "Main.java", codapi: "java" },
    { id: "python", name: "Python", version: "Python 3", judge0Id: 113, extraJudge0Id: PYTHON_ML_DS_ID, fileName: "main.py", codapi: "python" },
    { id: "c", name: "C", version: "C (GCC)", judge0Id: 103, extraJudge0Id: 1, fileName: "main.c", codapi: "c" },
    { id: "cpp", name: "C++", version: "C++ 17/20", judge0Id: 105, extraJudge0Id: 2, fileName: "main.cpp", codapi: "cpp" },
    { id: "kotlin", name: "Kotlin", version: "Kotlin 2.x", judge0Id: 111, extraJudge0Id: null, fileName: "Main.kt", codapi: "kotlin" },
    { id: "javascript", name: "JavaScript", version: "Browser / Node 22", judge0Id: 102, extraJudge0Id: null, fileName: "main.js", codapi: "javascript" },
    { id: "html", name: "HTML & CSS", version: "HTML5 + CSS3 Live", judge0Id: null, extraJudge0Id: null, fileName: "index.html", codapi: null },
    { id: "csharp", name: "C#", version: "C# (.NET/Mono)", judge0Id: 51, extraJudge0Id: 29, fileName: "Main.cs", codapi: "dotnet" },
    { id: "go", name: "Go", version: "Go 1.23", judge0Id: 107, extraJudge0Id: null, fileName: "main.go", codapi: "go" },
    { id: "ruby", name: "Ruby", version: "Ruby", judge0Id: 72, extraJudge0Id: null, fileName: "main.rb", codapi: "ruby" },
    { id: "php", name: "PHP", version: "PHP 8", judge0Id: 98, extraJudge0Id: null, fileName: "main.php", codapi: "php" },
    { id: "r", name: "R", version: "R (4.0.0 Stats & Graphics)", judge0Id: 80, extraJudge0Id: null, fileName: "main.R", codapi: "r" },
    { id: "bash", name: "Bash", version: "Bash 5", judge0Id: 46, extraJudge0Id: null, fileName: "script.sh", codapi: "sh" },
    { id: "sql", name: "SQL", version: "SQLite 3", judge0Id: 82, extraJudge0Id: null, fileName: "query.sql", codapi: "sqlite" }
  ];

  const SQL_SPEC = LANGUAGES.find(l => l.id === "sql");

  function getLanguageSpec(langId) {
    const cleanId = String(langId || "java").toLowerCase();
    return LANGUAGES.find(l => l.id === cleanId) || LANGUAGES[0];
  }

  let wandboxCatalog = null;
  let wandboxFetchedAt = 0;
  const listeners = [];

  // ============================================================================
  // UTF-8 Safe Chunked Base64 Helpers
  // ============================================================================
  function utf8ToBase64(str) {
    const text = String(str ?? "");
    if (typeof TextEncoder !== "undefined") {
      const bytes = new TextEncoder().encode(text);
      const chunks = [];
      const CHUNK = 0x8000;
      for (let i = 0; i < bytes.length; i += CHUNK) {
        chunks.push(String.fromCharCode.apply(null, bytes.subarray(i, i + CHUNK)));
      }
      return btoa(chunks.join(""));
    }
    return btoa(unescape(encodeURIComponent(text)));
  }

  function base64ToUtf8(b64) {
    const clean = String(b64 ?? "").replace(/[\r\n\s]/g, "");
    if (!clean) return "";
    try {
      const bin = atob(clean);
      const bytes = new Uint8Array(bin.length);
      for (let i = 0; i < bin.length; i++) bytes[i] = bin.charCodeAt(i);
      if (typeof TextDecoder !== "undefined") {
        return new TextDecoder("utf-8", { fatal: false }).decode(bytes);
      }
      let out = "";
      for (let i = 0; i < bytes.length; i++) out += String.fromCharCode(bytes[i]);
      return decodeURIComponent(escape(out));
    } catch (_) {
      return "";
    }
  }

  function decodeBase64BytesLength(b64) {
    const s = String(b64 || "").replace(/[\r\n\s]/g, "");
    if (!s) return 0;
    const pad = s.endsWith("==") ? 2 : (s.endsWith("=") ? 1 : 0);
    return Math.max(0, Math.floor((s.length * 3) / 4) - pad);
  }

  function onAfterExecute(fn) {
    if (typeof fn === "function" && !listeners.includes(fn)) listeners.push(fn);
  }

  function notifyExecuted(langId, code, res) {
    listeners.forEach(fn => {
      try { fn(langId, code, res); } catch (_) {}
    });
  }

  function getConfiguredProxyHost() {
    if (typeof window === "undefined" || !window.PBRAIN_COMPILER_PROXY_URL) return "";
    try {
      const u = new URL(String(window.PBRAIN_COMPILER_PROXY_URL).trim());
      if (u.protocol !== "https:" || u.username || u.password) return "";
      return u.hostname.toLowerCase();
    } catch (_) {
      return "";
    }
  }

  function validateCompilerEndpoint(rawUrl) {
    const val = String(rawUrl || "").trim();
    if (!val) return { ok: true, url: DEFAULT_JUDGE0_URL };
    let u;
    try {
      u = new URL(val);
    } catch (_) {
      return { ok: false, error: "Invalid compiler URL format." };
    }
    if (u.protocol !== "https:") {
      return { ok: false, error: "Compiler endpoint must use HTTPS." };
    }
    if (u.username || u.password) {
      return { ok: false, error: "Compiler URL must not contain embedded credentials." };
    }
    if (u.search || u.hash) {
      return { ok: false, error: "Compiler URL must not include query strings or fragments." };
    }
    const host = u.hostname.toLowerCase();
    const proxyHost = getConfiguredProxyHost();
    const isApproved = APPROVED_COMPILER_HOSTS.has(host) || (!!proxyHost && host === proxyHost);
    if (!isApproved) {
      return {
        ok: false,
        error: `Unapproved compiler host (${host}). Use ce.judge0.com, extra-ce.judge0.com, or a server-configured proxy in pbrain-config.js.`
      };
    }
    const cleanPath = u.pathname.replace(/\/+$/, "");
    return { ok: true, url: `${u.origin}${cleanPath}` };
  }

  function getConfig() {
    const defaults = { judge0Url: DEFAULT_JUDGE0_URL, forceRemoteJs: false };
    try {
      const raw = localStorage.getItem(CONFIG_KEY);
      if (!raw) return defaults;
      const parsed = JSON.parse(raw);
      // Immediately strip any legacy plaintext API keys from browser storage.
      const hadLegacyKeys = parsed && (
        Object.prototype.hasOwnProperty.call(parsed, "rapidApiKey") ||
        Object.prototype.hasOwnProperty.call(parsed, "codapiApiKey")
      );
      const checked = validateCompilerEndpoint(parsed && parsed.judge0Url);
      const clean = {
        judge0Url: checked.ok ? checked.url : DEFAULT_JUDGE0_URL,
        forceRemoteJs: !!(parsed && parsed.forceRemoteJs)
      };
      if (hadLegacyKeys || !checked.ok) {
        try { localStorage.setItem(CONFIG_KEY, JSON.stringify(clean)); } catch (_) {}
      }
      return clean;
    } catch (_) {
      return defaults;
    }
  }

  function saveConfig(cfg) {
    const checked = validateCompilerEndpoint(cfg && cfg.judge0Url);
    if (!checked.ok) {
      return { ok: false, error: checked.error };
    }
    const clean = {
      judge0Url: checked.url,
      forceRemoteJs: !!(cfg && cfg.forceRemoteJs)
    };
    try { localStorage.setItem(CONFIG_KEY, JSON.stringify(clean)); } catch (_) {}
    return { ok: true, config: clean };
  }

  // ============================================================================
  // SVG / Raster Output Sanitization Helpers
  // ============================================================================
  const SAFE_SVG_TAGS = new Set([
    "svg", "g", "path", "rect", "circle", "ellipse", "line", "polyline", "polygon",
    "text", "tspan", "defs", "clippath", "mask", "pattern", "lineargradient",
    "radialgradient", "stop", "title", "desc", "symbol", "use", "style", "marker",
    "filter", "fegaussianblur", "feoffset", "feblend", "fecolormatrix", "femerge", "femergenode"
  ]);

  const SAFE_SVG_ATTRS = new Set([
    "id", "class", "xmlns", "xmlns:xlink", "version", "viewbox", "preserveaspectratio",
    "width", "height", "x", "y", "x1", "y1", "x2", "y2", "cx", "cy", "r", "rx", "ry",
    "d", "points", "transform", "fill", "fill-opacity", "fill-rule", "stroke",
    "stroke-width", "stroke-opacity", "stroke-linecap", "stroke-linejoin",
    "stroke-dasharray", "stroke-dashoffset", "stroke-miterlimit", "opacity",
    "clip-path", "clip-rule", "mask", "filter", "color", "font-family", "font-size",
    "font-style", "font-weight", "text-anchor", "dominant-baseline", "alignment-baseline",
    "letter-spacing", "word-spacing", "dx", "dy", "rotate", "offset", "stop-color",
    "stop-opacity", "gradientunits", "gradienttransform", "spreadmethod", "fx", "fy",
    "patternunits", "patterncontentunits", "patterntransform", "markerwidth", "markerheight",
    "refx", "refy", "orient", "markerunits", "marker-start", "marker-mid", "marker-end",
    "visibility", "display", "shape-rendering", "text-rendering", "vector-effect",
    "aria-label", "role", "style", "href", "xlink:href", "stddeviation", "in", "in2",
    "result", "mode", "type", "values"
  ]);

  function sanitizeSvgStyleText(cssText) {
    let clean = String(cssText || "");
    clean = clean.replace(/\/\*[\s\S]*?\*\//g, "");
    clean = clean.replace(/@import[\s\S]*?;/gi, "");
    clean = clean.replace(/expression\s*\([^)]*\)/gi, "");
    clean = clean.replace(/javascript\s*:/gi, "");
    clean = clean.replace(/vbscript\s*:/gi, "");
    clean = clean.replace(/behavior\s*:[^;"]*/gi, "");
    // Allow internal fragment url(#id) only; strip external/data url(...) references.
    clean = clean.replace(/url\s*\(\s*(['"]?)([^'")]+)\1\s*\)/gi, (_, _q, target) => {
      return /^#[A-Za-z0-9_:-]+$/.test(String(target || "").trim()) ? `url(${String(target).trim()})` : "none";
    });
    return clean;
  }

  function sanitizeSvgAttrValue(attrLower, val) {
    const raw = String(val ?? "");
    if (attrLower.startsWith("on")) return null;
    if (attrLower === "href" || attrLower === "xlink:href") {
      return /^#[A-Za-z0-9_:-]+$/.test(raw.trim()) ? raw.trim() : null;
    }
    if (attrLower === "style") {
      return sanitizeSvgStyleText(raw);
    }
    if (/javascript\s*:|vbscript\s*:|data\s*:text\/html|data\s*:image\/svg/i.test(raw)) {
      return null;
    }
    if (/url\s*\(/i.test(raw)) {
      return sanitizeSvgStyleText(raw);
    }
    return raw;
  }

  function sanitizeSvgText(rawSvg) {
    const src = String(rawSvg || "").trim();
    if (!src || src.length > MAX_SVG_BYTES) return "";
    if (/<!DOCTYPE|<!ENTITY|<\?xml-stylesheet/i.test(src)) return "";
    if (!/<svg[\s>]/i.test(src)) return "";

    if (typeof DOMParser !== "undefined" && typeof XMLSerializer !== "undefined") {
      try {
        const doc = new DOMParser().parseFromString(src, "image/svg+xml");
        if (doc.querySelector("parsererror")) return "";
        const root = doc.documentElement;
        if (!root || String(root.localName || root.tagName).toLowerCase() !== "svg") return "";

        const cleanNode = (node) => {
          const children = Array.from(node.childNodes || []);
          for (const child of children) {
            if (child.nodeType === 1) {
              const tag = String(child.localName || child.tagName || "").toLowerCase();
              if (!SAFE_SVG_TAGS.has(tag)) {
                node.removeChild(child);
                continue;
              }
              if (tag === "style") {
                child.textContent = sanitizeSvgStyleText(child.textContent || "");
              }
              const attrs = Array.from(child.attributes || []);
              for (const attr of attrs) {
                const nameLower = String(attr.name || "").toLowerCase();
                if (!SAFE_SVG_ATTRS.has(nameLower)) {
                  child.removeAttribute(attr.name);
                  continue;
                }
                const sanitized = sanitizeSvgAttrValue(nameLower, attr.value);
                if (sanitized === null) child.removeAttribute(attr.name);
                else if (sanitized !== attr.value) child.setAttribute(attr.name, sanitized);
              }
              cleanNode(child);
            } else if (child.nodeType === 7 || child.nodeType === 10) {
              node.removeChild(child);
            }
          }
        };

        const rootAttrs = Array.from(root.attributes || []);
        for (const attr of rootAttrs) {
          const nameLower = String(attr.name || "").toLowerCase();
          if (!SAFE_SVG_ATTRS.has(nameLower)) {
            root.removeAttribute(attr.name);
            continue;
          }
          const sanitized = sanitizeSvgAttrValue(nameLower, attr.value);
          if (sanitized === null) root.removeAttribute(attr.name);
          else if (sanitized !== attr.value) root.setAttribute(attr.name, sanitized);
        }
        if (!root.getAttribute("xmlns")) root.setAttribute("xmlns", "http://www.w3.org/2000/svg");
        cleanNode(root);
        const serialized = new XMLSerializer().serializeToString(root);
        return serialized.length <= MAX_SVG_BYTES ? serialized : "";
      } catch (_) {
        return "";
      }
    }

    // Strict non-DOM fallback (e.g., headless unit tests without DOMParser):
    // Strip dangerous container elements, void dangerous tags, inline handlers, and unsafe URLs.
    let out = src;
    const dangerousPairs = ["script", "foreignObject", "iframe", "object", "embed", "applet", "style", "form", "audio", "video"];
    for (const tag of dangerousPairs) {
      out = out.replace(new RegExp(`<\\s*${tag}\\b[\\s\\S]*?<\\s*\\/\\s*${tag}\\s*>`, "gi"), "");
      out = out.replace(new RegExp(`<\\s*${tag}\\b[^>]*\\/?>`, "gi"), "");
    }
    out = out.replace(/<\s*(image|link|meta|base|handler|a)\b[^>]*\/?>/gi, "");
    out = out.replace(/\s+on[a-z0-9_-]*\s*=\s*(?:"[^"]*"|'[^']*'|[^\s>]+)/gi, "");
    out = out.replace(/\s+(?:xlink:)?href\s*=\s*(?:"(?!#[^"]*")[^"]*"|'(?!#[^']*')[^']*')/gi, "");
    out = out.replace(/\s+style\s*=\s*(?:"([^"]*)"|'([^']*)')/gi, (_, dq, sq) => {
      return ` style="${sanitizeSvgStyleText(dq !== undefined ? dq : sq).replace(/"/g, "")}"`;
    });
    const startIdx = out.search(/<svg[\s>]/i);
    const endIdx = out.toLowerCase().lastIndexOf("</svg>");
    if (startIdx < 0 || endIdx < startIdx) return "";
    out = out.slice(startIdx, endIdx + 6);
    if (/<\s*(script|foreignObject|iframe|object|embed)\b|\son[a-z]+\s*=|javascript\s*:/i.test(out)) return "";
    return out.length <= MAX_SVG_BYTES ? out : "";
  }

  function isCleanBase64(b64, maxBytes = MAX_PLOT_BINARY_BYTES) {
    const clean = String(b64 || "").replace(/[\r\n\s]/g, "");
    if (!clean || !/^[A-Za-z0-9+/=]+$/.test(clean)) return false;
    const len = decodeBase64BytesLength(clean);
    return len > 0 && len <= maxBytes;
  }

  function hasExpectedMagicBytes(b64, kind) {
    const clean = String(b64 || "").replace(/[\r\n\s]/g, "");
    if (!clean) return false;
    try {
      const prefixBin = atob(clean.slice(0, 16));
      if (kind === "png") {
        return prefixBin.length >= 4 &&
          prefixBin.charCodeAt(0) === 0x89 && prefixBin.charCodeAt(1) === 0x50 &&
          prefixBin.charCodeAt(2) === 0x4E && prefixBin.charCodeAt(3) === 0x47;
      }
      if (kind === "jpeg") {
        return prefixBin.length >= 3 &&
          prefixBin.charCodeAt(0) === 0xFF && prefixBin.charCodeAt(1) === 0xD8 &&
          prefixBin.charCodeAt(2) === 0xFF;
      }
      return false;
    } catch (_) {
      return false;
    }
  }

  // ============================================================================
  // Native R PostScript (EPS) -> Safe Vector SVG Converter (Zero PDF, Zero Deps)
  // Handles R's grDevices::postscript() vector output (base R, lattice, ggplot2)
  // ============================================================================
  const PS_SYMBOL_MAP = {
    0x2d: "\u2212", 0x61: "\u03b1", 0x62: "\u03b2", 0x63: "\u03c7", 0x64: "\u03b4",
    0x65: "\u03b5", 0x66: "\u03d5", 0x67: "\u03b3", 0x68: "\u03b7", 0x69: "\u03b9",
    0x6a: "\u03c6", 0x6b: "\u03ba", 0x6c: "\u03bb", 0x6d: "\u03bc", 0x6e: "\u03bd",
    0x6f: "\u03bf", 0x70: "\u03c0", 0x71: "\u03b8", 0x72: "\u03c1", 0x73: "\u03c3",
    0x74: "\u03c4", 0x75: "\u03c5", 0x77: "\u03c9", 0x78: "\u03be", 0x79: "\u03c8",
    0x7a: "\u03b6", 0x44: "\u0394", 0x47: "\u0393", 0x4c: "\u039b", 0x50: "\u03a0",
    0x51: "\u0398", 0x53: "\u03a3", 0x57: "\u03a9", 0xa3: "\u2264", 0xb0: "\u00b0",
    0xb1: "\u00b1", 0xb3: "\u2265", 0xb4: "\u00d7", 0xb5: "\u221d", 0xb8: "\u00f7",
    0xb9: "\u2260", 0xba: "\u2261", 0xbb: "\u2248", 0xc5: "\u2295", 0xc4: "\u2297",
    0xd0: "\u2220", 0xd6: "\u221a", 0xd7: "\u00b7"
  };

  function decodePsByteCode(code, isSymbol) {
    if (isSymbol && PS_SYMBOL_MAP[code]) return PS_SYMBOL_MAP[code];
    if (code === 0x96) return "\u2013"; // en-dash (Win-1252)
    if (code === 0x97) return "\u2014"; // em-dash (Win-1252)
    if (code === 0x91) return "\u2018";
    if (code === 0x92) return "\u2019";
    if (code === 0x93) return "\u201c";
    if (code === 0x94) return "\u201d";
    if (code === 0x85) return "\u2026";
    if (code === 0x95) return "\u2022";
    return String.fromCharCode(code);
  }

  function decodePsString(raw, isSymbol) {
    let out = "";
    for (let i = 0; i < raw.length; i++) {
      const ch = raw[i];
      if (ch === "\\" && i + 1 < raw.length) {
        const next = raw[i + 1];
        if (next === "n") { out += " "; i++; }
        else if (next === "r") { out += " "; i++; }
        else if (next === "t") { out += " "; i++; }
        else if (next === "b" || next === "f") { i++; }
        else if (next === "(" || next === ")" || next === "\\") { out += next; i++; }
        else if (next === "\n") { i++; }
        else if (next === "\r") { if (raw[i + 2] === "\n") i += 2; else i++; }
        else if (next >= "0" && next <= "7") {
          let oct = next;
          if (i + 2 < raw.length && raw[i + 2] >= "0" && raw[i + 2] <= "7") {
            oct += raw[i + 2];
            if (i + 3 < raw.length && raw[i + 3] >= "0" && raw[i + 3] <= "7") oct += raw[i + 3];
          }
          out += decodePsByteCode(parseInt(oct, 8) & 0xFF, isSymbol);
          i += oct.length;
        } else {
          out += next;
          i++;
        }
      } else {
        out += decodePsByteCode(ch.charCodeAt(0) & 0xFF, isSymbol);
      }
    }
    return out;
  }

  function escapeSvgAttr(v) {
    return String(v ?? "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;");
  }

  function escapeSvgText(v) {
    return String(v ?? "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;");
  }

  function psFmtNum(n) {
    if (!Number.isFinite(n)) return "0";
    const r = Math.round(n * 10) / 10;
    return Number.isInteger(r) ? String(r) : r.toFixed(1).replace(/\.0$/, "");
  }

  function psRgbToHex(r, g, b) {
    const clamp = v => Math.max(0, Math.min(255, Math.round((Number.isFinite(v) ? v : 0) * 255)));
    const h = v => clamp(v).toString(16).padStart(2, "0");
    return `#${h(r)}${h(g)}${h(b)}`;
  }

  function tokenizePsBody(body) {
    const tokens = [];
    const n = body.length;
    let i = 0;
    while (i < n) {
      const ch = body[i];
      if (ch <= " ") { i++; continue; }
      if (ch === "%") {
        while (i < n && body[i] !== "\n" && body[i] !== "\r") i++;
        continue;
      }
      if (ch === "(") {
        let depth = 1;
        let start = i + 1;
        i++;
        while (i < n && depth > 0) {
          const c = body[i];
          if (c === "\\") { i += 2; continue; }
          if (c === "(") depth++;
          else if (c === ")") depth--;
          i++;
        }
        tokens.push({ t: "str", v: body.slice(start, Math.max(start, i - 1)) });
        continue;
      }
      if (ch === "[" || ch === "]" || ch === "{" || ch === "}") {
        tokens.push({ t: "sym", v: ch });
        i++;
        continue;
      }
      if (ch === "/") {
        let start = i + 1;
        i++;
        while (i < n && body[i] > " " && !"[]{}()/%".includes(body[i])) i++;
        tokens.push({ t: "name", v: body.slice(start, i) });
        continue;
      }
      let start = i;
      while (i < n && body[i] > " " && !"[]{}()/%".includes(body[i])) i++;
      const word = body.slice(start, i);
      if (!word) { i++; continue; }
      if (/^[+-]?(?:\d+\.?\d*|\.\d+)(?:[eE][+-]?\d+)?$/.test(word)) {
        tokens.push({ t: "num", v: parseFloat(word) });
      } else {
        tokens.push({ t: "op", v: word });
      }
    }
    return tokens;
  }

  function convertREpsToSvg(epsText, targetWidthPx, targetHeightPx) {
    if (typeof epsText !== "string") return { svg: "", detectedTitle: "", warning: "Empty PostScript payload." };
    const text = epsText.trim();
    if (!text.startsWith("%!PS-Adobe-")) return { svg: "", detectedTitle: "", warning: "Invalid PostScript header." };
    if (text.length > MAX_EPS_BYTES) return { svg: "", detectedTitle: "", warning: "EPS figure exceeded safe size limit." };

    let llx = 0, lly = 0, urx = 504, ury = 360;
    const bbMatch = text.match(/%%BoundingBox:\s*([-\d.]+)\s+([-\d.]+)\s+([-\d.]+)\s+([-\d.]+)/);
    if (bbMatch) {
      llx = parseFloat(bbMatch[1]); lly = parseFloat(bbMatch[2]);
      urx = parseFloat(bbMatch[3]); ury = parseFloat(bbMatch[4]);
    }
    const vbW = Math.max(1, urx - llx);
    const vbH = Math.max(1, ury - lly);
    const outW = Math.max(240, Math.min(2000, parseInt(targetWidthPx, 10) || Math.round(vbW * 2)));
    const outH = Math.max(180, Math.min(1600, parseInt(targetHeightPx, 10) || Math.round(vbH * 2)));

    const endPrologIdx = text.indexOf("%%EndProlog");
    const firstPageIdx = text.indexOf("%%Page:");
    const bodyStart = endPrologIdx >= 0
      ? endPrologIdx + "%%EndProlog".length
      : (firstPageIdx >= 0 ? firstPageIdx : 0);
    const body = text.slice(bodyStart);

    let hasUnsupportedRaster = false;
    // Strip ASCIIHexDecode image blocks cleanly if rasterImage() was used.
    const cleanedBody = body.replace(
      /gsave\s+[\d.\s-]+translate\s+[\d.\s-]+scale[\s\S]*?\/ASCIIHexDecode\s+filter\s+def[\s\S]*?>\s*grestore/g,
      () => { hasUnsupportedRaster = true; return ""; }
    );

    const tokens = tokenizePsBody(cleanedBody);
    const stack = [];
    const stateStack = [];
    const defs = [];
    const elements = [];
    const clipCache = new Map();
    let clipSeq = 0;
    let openClipId = null;

    const makeState = () => ({
      strokeColor: "#000000",
      bgColor: "#ffffff",
      lineWidth: 0.75,
      dash: [],
      dashOffset: 0,
      lineCap: "round",
      lineJoin: "round",
      miterLimit: 10,
      fontFamily: "Helvetica, Arial, sans-serif",
      fontSize: 12,
      fontWeight: "normal",
      fontStyle: "normal",
      isSymbol: false,
      clipId: null
    });
    let st = makeState();
    let pathCmds = [];
    let pathMeta = null; // { kind: "rect"|"circle", x, y, w, h, r }
    let curX = 0, curY = 0;
    let textRun = null;
    let detectedTitle = "";
    let detectedTitleScore = -Infinity;
    let currentFontTag = "Font1";

    const capMap = { 0: "butt", 1: "round", 2: "square" };
    const joinMap = { 0: "miter", 1: "round", 2: "bevel" };
    const fontMap = {
      Font1: { family: "Helvetica, Arial, sans-serif", weight: "normal", style: "normal", sym: false },
      Font2: { family: "Helvetica, Arial, sans-serif", weight: "700", style: "normal", sym: false },
      Font3: { family: "Helvetica, Arial, sans-serif", weight: "normal", style: "italic", sym: false },
      Font4: { family: "Helvetica, Arial, sans-serif", weight: "700", style: "italic", sym: false },
      Font5: { family: "Symbol, 'DejaVu Sans', sans-serif", weight: "normal", style: "normal", sym: true },
      Helvetica: { family: "Helvetica, Arial, sans-serif", weight: "normal", style: "normal", sym: false },
      "Helvetica-Bold": { family: "Helvetica, Arial, sans-serif", weight: "700", style: "normal", sym: false },
      "Helvetica-Oblique": { family: "Helvetica, Arial, sans-serif", weight: "normal", style: "italic", sym: false },
      "Helvetica-BoldOblique": { family: "Helvetica, Arial, sans-serif", weight: "700", style: "italic", sym: false },
      Symbol: { family: "Symbol, 'DejaVu Sans', sans-serif", weight: "normal", style: "normal", sym: true }
    };

    const sx = x => x - llx;
    const sy = y => ury - y;

    const ensureClipGroup = (cid) => {
      if (cid === openClipId) return;
      if (openClipId !== null) {
        elements.push("</g>");
        openClipId = null;
      }
      if (cid !== null) {
        elements.push(`<g clip-path="url(#${cid})">`);
        openClipId = cid;
      }
    };

    const pushEl = (markup) => {
      if (!markup) return;
      ensureClipGroup(st.clipId);
      elements.push(markup);
    };

    const strokeAttrs = () => {
      const a = [`stroke="${st.strokeColor}"`, `stroke-width="${psFmtNum(st.lineWidth)}"`];
      if (st.lineCap !== "butt") a.push(`stroke-linecap="${st.lineCap}"`);
      if (st.lineJoin !== "miter") a.push(`stroke-linejoin="${st.lineJoin}"`);
      if (st.lineJoin === "miter" && st.miterLimit !== 4) a.push(`stroke-miterlimit="${psFmtNum(st.miterLimit)}"`);
      if (st.dash.length) {
        a.push(`stroke-dasharray="${st.dash.map(psFmtNum).join(" ")}"`);
        if (st.dashOffset) a.push(`stroke-dashoffset="${psFmtNum(st.dashOffset)}"`);
      }
      return a.join(" ");
    };

    const paintCurrentPath = (mode) => {
      // mode: "stroke" | "fillBg" | "fillStrokeBg" | "eofillBg" | "eofillStrokeBg" | "fillStrokeColor" | "eofillStrokeColor"
      const doStroke = mode === "stroke" || mode === "fillStrokeBg" || mode === "eofillStrokeBg";
      const doFill = mode !== "stroke";
      const fillCol = (mode === "fillStrokeColor" || mode === "eofillStrokeColor") ? st.strokeColor : st.bgColor;
      const evenOdd = mode === "eofillBg" || mode === "eofillStrokeBg" || mode === "eofillStrokeColor";

      if (pathMeta && pathMeta.kind === "rect") {
        const { x, y, w, h } = pathMeta;
        if (w > 0 || h > 0) {
          const fAttr = doFill ? `fill="${fillCol}"` : `fill="none"`;
          const sAttr = doStroke ? strokeAttrs() : `stroke="none"`;
          pushEl(`<rect x="${psFmtNum(x)}" y="${psFmtNum(y)}" width="${psFmtNum(w)}" height="${psFmtNum(h)}" ${fAttr} ${sAttr}/>`);
        }
      } else if (pathMeta && pathMeta.kind === "circle") {
        const { x, y, r } = pathMeta;
        if (r > 0) {
          const fAttr = doFill ? `fill="${fillCol}"` : `fill="none"`;
          const sAttr = doStroke ? strokeAttrs() : `stroke="none"`;
          pushEl(`<circle cx="${psFmtNum(x)}" cy="${psFmtNum(y)}" r="${psFmtNum(r)}" ${fAttr} ${sAttr}/>`);
        }
      } else if (pathCmds.length) {
        if (mode === "stroke" && pathCmds.length === 2 && pathCmds[0].op === "M" && pathCmds[1].op === "L") {
          pushEl(`<line x1="${psFmtNum(pathCmds[0].x)}" y1="${psFmtNum(pathCmds[0].y)}" x2="${psFmtNum(pathCmds[1].x)}" y2="${psFmtNum(pathCmds[1].y)}" ${strokeAttrs()}/>`);
        } else {
          const d = pathCmds.map(c => c.op === "Z" ? "Z" : `${c.op}${psFmtNum(c.x)} ${psFmtNum(c.y)}`).join("");
          const fAttr = doFill ? `fill="${fillCol}"${evenOdd ? ' fill-rule="evenodd"' : ""}` : `fill="none"`;
          const sAttr = doStroke ? strokeAttrs() : `stroke="none"`;
          pushEl(`<path d="${d}" ${fAttr} ${sAttr}/>`);
        }
      }
      pathCmds = [];
      pathMeta = null;
    };

    const emitTextEl = (xPs, yPs, strText, hadj, rot, fInfo) => {
      const clean = String(strText || "");
      if (!clean) return;
      const x = sx(xPs), y = sy(yPs);
      const attrs = [
        `x="${psFmtNum(x)}"`,
        `y="${psFmtNum(y)}"`,
        `font-family="${escapeSvgAttr(fInfo.fontFamily)}"`,
        `font-size="${psFmtNum(fInfo.fontSize)}"`,
        `fill="${fInfo.fill}"`
      ];
      if (fInfo.fontWeight && fInfo.fontWeight !== "normal") attrs.push(`font-weight="${fInfo.fontWeight}"`);
      if (fInfo.fontStyle && fInfo.fontStyle !== "normal") attrs.push(`font-style="${fInfo.fontStyle}"`);
      if (Math.abs(hadj - 0.5) < 0.05) attrs.push('text-anchor="middle"');
      else if (Math.abs(hadj - 1) < 0.05) attrs.push('text-anchor="end"');
      if (Math.abs(rot) > 0.05) attrs.push(`transform="rotate(${psFmtNum(-rot)} ${psFmtNum(x)} ${psFmtNum(y)})"`);
      ensureClipGroup(fInfo.clipId);
      elements.push(`<text ${attrs.join(" ")}>${escapeSvgText(clean)}</text>`);
      if (fInfo.fontWeight === "700" && y < vbH * 0.25 && clean.trim().length > 1) {
        const score = (Number(fInfo.fontSize) || 12) * 100 - y;
        if (score > detectedTitleScore) {
          detectedTitleScore = score;
          detectedTitle = clean.trim().slice(0, 140);
        }
      }
    };

    const flushTextRun = () => {
      if (!textRun) return;
      const joined = textRun.parts.join("");
      emitTextEl(textRun.x, textRun.y, joined, 0, textRun.rot, textRun);
      textRun = null;
    };

    const cloneState = s => ({ ...s, dash: s.dash.slice() });

    let inProc = 0;
    let procTokens = [];
    let pendingName = null;
    let inArray = false;
    let arrayItems = [];

    for (let i = 0; i < tokens.length; i++) {
      const tok = tokens[i];

      if (tok.t === "sym" && tok.v === "{") {
        inProc++;
        if (inProc === 1) { procTokens = []; continue; }
      }
      if (inProc > 0) {
        if (tok.t === "sym" && tok.v === "}") {
          inProc--;
          if (inProc === 0) {
            stack.push({ t: "proc", v: procTokens });
            continue;
          }
        }
        procTokens.push(tok);
        continue;
      }

      if (tok.t === "sym" && tok.v === "[") { inArray = true; arrayItems = []; continue; }
      if (inArray) {
        if (tok.t === "sym" && tok.v === "]") {
          inArray = false;
          stack.push({ t: "arr", v: arrayItems });
        } else if (tok.t === "num") {
          arrayItems.push(tok.v);
        }
        continue;
      }

      if (tok.t === "num" || tok.t === "str" || tok.t === "name") {
        stack.push(tok);
        continue;
      }

      if (tok.t !== "op") continue;
      const op = tok.v;

      if (op === "def") {
        const val = stack.pop();
        const nm = stack.pop();
        if (nm && nm.t === "name" && nm.v === "bg" && val && val.t === "proc") {
          const nums = val.v.filter(x => x.t === "num").map(x => x.v);
          if (nums.length >= 3) st.bgColor = psRgbToHex(nums[0], nums[1], nums[2]);
          else if (nums.length === 1) st.bgColor = psRgbToHex(nums[0], nums[0], nums[0]);
        }
        pendingName = null;
        continue;
      }

      switch (op) {
        case "bp":
          stateStack.length = 0;
          st = makeState();
          pathCmds = [];
          pathMeta = null;
          textRun = null;
          break;
        case "ep":
          flushTextRun();
          ensureClipGroup(null);
          break;
        case "gs":
          stateStack.push(cloneState(st));
          break;
        case "gr":
          flushTextRun();
          if (stateStack.length) st = stateStack.pop();
          break;
        case "np":
          pathCmds = [];
          pathMeta = null;
          break;
        case "cp":
          if (!pathMeta && pathCmds.length) pathCmds.push({ op: "Z" });
          break;
        case "m": {
          const y = stack.pop(), x = stack.pop();
          if (x && y) {
            curX = x.v; curY = y.v;
            pathMeta = null;
            pathCmds.push({ op: "M", x: sx(curX), y: sy(curY) });
          }
          break;
        }
        case "l": {
          const dy = stack.pop(), dx = stack.pop();
          if (dx && dy) {
            curX += dx.v; curY += dy.v;
            pathMeta = null;
            pathCmds.push({ op: "L", x: sx(curX), y: sy(curY) });
          }
          break;
        }
        case "lineto": {
          const y = stack.pop(), x = stack.pop();
          if (x && y) {
            curX = x.v; curY = y.v;
            pathMeta = null;
            pathCmds.push({ op: "L", x: sx(curX), y: sy(curY) });
          }
          break;
        }
        case "r": {
          const h = stack.pop(), w = stack.pop(), y = stack.pop(), x = stack.pop();
          if (x && y && w && h) {
            const minX = Math.min(x.v, x.v + w.v);
            const maxX = Math.max(x.v, x.v + w.v);
            const minY = Math.min(y.v, y.v + h.v);
            const maxY = Math.max(y.v, y.v + h.v);
            pathCmds = [];
            pathMeta = { kind: "rect", x: sx(minX), y: sy(maxY), w: maxX - minX, h: maxY - minY };
          }
          break;
        }
        case "c": {
          const rad = stack.pop(), y = stack.pop(), x = stack.pop();
          if (x && y && rad) {
            pathCmds = [];
            pathMeta = { kind: "circle", x: sx(x.v), y: sy(y.v), r: Math.abs(rad.v) };
          }
          break;
        }
        case "o":
        case "p1": paintCurrentPath("stroke"); break;
        case "p2": paintCurrentPath("fillBg"); break;
        case "p3": paintCurrentPath("fillStrokeBg"); break;
        case "p6": paintCurrentPath("eofillBg"); break;
        case "p7": paintCurrentPath("eofillStrokeBg"); break;
        case "f": paintCurrentPath("fillStrokeColor"); break;
        case "ef":
        case "eofill": paintCurrentPath("eofillStrokeColor"); break;
        case "cl": {
          flushTextRun();
          const y1 = stack.pop(), x1 = stack.pop(), y0 = stack.pop(), x0 = stack.pop();
          if (x0 && y0 && x1 && y1) {
            const minX = Math.min(x0.v, x1.v), maxX = Math.max(x0.v, x1.v);
            const minY = Math.min(y0.v, y1.v), maxY = Math.max(y0.v, y1.v);
            const rx = sx(minX), ry = sy(maxY), rw = maxX - minX, rh = maxY - minY;
            if (rx <= 0.5 && ry <= 0.5 && rw >= vbW - 1 && rh >= vbH - 1) {
              st.clipId = null;
            } else {
              const key = `${psFmtNum(rx)},${psFmtNum(ry)},${psFmtNum(rw)},${psFmtNum(rh)}`;
              let cid = clipCache.get(key);
              if (!cid) {
                cid = `pb-cp${++clipSeq}`;
                clipCache.set(key, cid);
                defs.push(`<clipPath id="${cid}"><rect x="${psFmtNum(rx)}" y="${psFmtNum(ry)}" width="${psFmtNum(rw)}" height="${psFmtNum(rh)}"/></clipPath>`);
              }
              st.clipId = cid;
            }
          }
          pathCmds = [];
          pathMeta = null;
          break;
        }
        case "srgb":
        case "rgb": {
          const b = stack.pop(), g = stack.pop(), r = stack.pop();
          if (r && g && b) st.strokeColor = psRgbToHex(r.v, g.v, b.v);
          break;
        }
        case "setgray": {
          const g = stack.pop();
          if (g) st.strokeColor = psRgbToHex(g.v, g.v, g.v);
          break;
        }
        case "setlinewidth": {
          const lw = stack.pop();
          if (lw) st.lineWidth = Math.max(0.2, lw.v);
          break;
        }
        case "setdash": {
          const off = stack.pop(), arr = stack.pop();
          if (arr && arr.t === "arr") st.dash = arr.v.slice();
          if (off) st.dashOffset = off.v || 0;
          break;
        }
        case "setlinecap": {
          const lc = stack.pop();
          if (lc) st.lineCap = capMap[Math.round(lc.v)] || "round";
          break;
        }
        case "setlinejoin": {
          const lj = stack.pop();
          if (lj) st.lineJoin = joinMap[Math.round(lj.v)] || "round";
          break;
        }
        case "setmiterlimit": {
          const ml = stack.pop();
          if (ml) st.miterLimit = Math.max(1, ml.v);
          break;
        }
        case "findfont": {
          const fn = stack.pop();
          currentFontTag = fn && fn.t === "name" ? fn.v : "Font1";
          const spec = fontMap[currentFontTag] || fontMap.Font1;
          st.fontFamily = spec.family;
          st.fontWeight = spec.weight;
          st.fontStyle = spec.style;
          st.isSymbol = spec.sym;
          break;
        }
        case "s": {
          const sz = stack.pop();
          if (sz) st.fontSize = Math.max(4, sz.v);
          break;
        }
        case "t": {
          flushTextRun();
          const rot = stack.pop(), hadj = stack.pop(), str = stack.pop(), y = stack.pop(), x = stack.pop();
          if (x && y && str && str.t === "str") {
            emitTextEl(
              x.v, y.v, decodePsString(str.v, st.isSymbol),
              hadj ? hadj.v : 0, rot ? rot.v : 0,
              { fontFamily: st.fontFamily, fontSize: st.fontSize, fontWeight: st.fontWeight, fontStyle: st.fontStyle, fill: st.strokeColor, clipId: st.clipId }
            );
          }
          break;
        }
        case "ta": {
          flushTextRun();
          const rot = stack.pop(), str = stack.pop(), y = stack.pop(), x = stack.pop();
          stateStack.push(cloneState(st));
          if (x && y && str && str.t === "str") {
            textRun = {
              x: x.v, y: y.v, rot: rot ? rot.v : 0,
              parts: [decodePsString(str.v, st.isSymbol)],
              fontFamily: st.fontFamily, fontSize: st.fontSize,
              fontWeight: st.fontWeight, fontStyle: st.fontStyle,
              isSymbol: st.isSymbol, fill: st.strokeColor, clipId: st.clipId
            };
          }
          break;
        }
        case "tb": {
          const str = stack.pop();
          stack.pop(); // kerning dx (intentionally joined smoothly in SVG)
          if (textRun && str && str.t === "str") {
            textRun.parts.push(decodePsString(str.v, textRun.isSymbol));
          }
          break;
        }
        default:
          break;
      }
      pendingName = null;
    }

    flushTextRun();
    ensureClipGroup(null);

    if (!elements.length) {
      return { svg: "", detectedTitle: "", warning: "PostScript output contained no drawable graphics elements." };
    }
    const defsBlock = defs.length ? `<defs>${defs.join("")}</defs>` : "";
    const svg = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${psFmtNum(vbW)} ${psFmtNum(vbH)}" width="${outW}" height="${outH}" preserveAspectRatio="xMidYMid meet" role="img">${defsBlock}${elements.join("")}</svg>`;
    return {
      svg,
      detectedTitle,
      warning: hasUnsupportedRaster ? "A rasterImage() call used an embedded PostScript bitmap that could not be converted to inline SVG." : ""
    };
  }

  const INTERNAL_MARKER_PREFIXES = [
    PLOT_EPSZ_MARKER_PREFIX,
    PLOT_EPS_MARKER_PREFIX,
    PLOT_MARKER_PREFIX,
    PLOT_JPEG_MARKER_PREFIX,
    PLOT_SVG_MARKER_PREFIX,
    PLOT_ERROR_MARKER_PREFIX,
    PLOTLY_MARKER_PREFIX,
    TABLE_MARKER_PREFIX
  ];
  const ANY_INTERNAL_MARKER_LINE_RE = /__PBRAIN_(?:PLOT(?:_[A-Z]+)?|PLOTLY(?:_[A-Z]+)?|TABLE(?:_[A-Z]+)?)(?:__)?(?::[^\r\n]*)?/g;
  const RAW_EPS_BLOCK_RE = /%!PS-Adobe-[\s\S]*?(?:%%EOF\s*|$)/g;

  function startsWithInternalMarker(line) {
    const trimmed = String(line || "").trimStart();
    for (let i = 0; i < INTERNAL_MARKER_PREFIXES.length; i++) {
      if (trimmed.startsWith(INTERNAL_MARKER_PREFIXES[i])) return true;
    }
    return false;
  }

  function isTruncatedInternalMarker(line) {
    const trimmed = String(line || "").trimStart();
    return /^__PBRAIN_(?:PLOT|PLOTLY|TABLE)/.test(trimmed) && !startsWithInternalMarker(trimmed);
  }

  function splitInlineInternalMarkers(rawText) {
    const raw = String(rawText || "");
    if (!raw.includes("__PBRAIN_")) return raw;
    return raw.replace(
      /([^\r\n])(__PBRAIN_(?:PLOT_EPSZ|PLOT_EPS|PLOT_PNG|PLOT_JPEG|PLOT_SVG|PLOT_ERR|PLOTLY_JSON|TABLE_JSON)__:)/g,
      "$1\n$2"
    ).replace(
      /([^\r\n])(__PBRAIN_(?:PLOT_EPSZ|PLOT_EPS|PLOT_PNG|PLOT_JPEG|PLOT_SVG|PLOT_ERR|PLOTLY_JSON|TABLE_JSON)(?:__)?(?=$|[\r\n]))/g,
      "$1\n$2"
    );
  }

  function extractAndStripInternalMarkers(rawText) {
    const raw = String(rawText || "");
    if (!raw.includes("__PBRAIN_") && !raw.includes("%!PS-Adobe-")) {
      return { cleanText: raw, markers: [] };
    }
    const normalized = splitInlineInternalMarkers(raw.replace(RAW_EPS_BLOCK_RE, ""));
    const lines = normalized.split(/\r?\n/);
    const cleanLines = [];
    const markers = [];
    for (let i = 0; i < lines.length; i++) {
      const line = lines[i];
      const trimmed = line.trimStart();
      if (startsWithInternalMarker(trimmed)) {
        markers.push(trimmed);
      } else if (isTruncatedInternalMarker(trimmed)) {
        // Drop truncated internal marker fragments without leaking Base64 or marker tokens.
        continue;
      } else if (line.includes("__PBRAIN_")) {
        const cleaned = line.replace(ANY_INTERNAL_MARKER_LINE_RE, "");
        if (cleaned.length) cleanLines.push(cleaned);
      } else {
        cleanLines.push(line);
      }
    }
    return { cleanText: cleanLines.join("\n"), markers };
  }

  function stripInternalPlotArtifacts(rawText) {
    const raw = String(rawText || "");
    if (!raw) return "";
    if (!raw.includes("__PBRAIN_") && !raw.includes("%!PS-Adobe-")) return raw;
    const withoutEps = raw.replace(RAW_EPS_BLOCK_RE, "");
    const normalized = splitInlineInternalMarkers(withoutEps);
    const out = [];
    const lines = normalized.split(/\r?\n/);
    for (let i = 0; i < lines.length; i++) {
      const line = lines[i];
      const trimmed = line.trimStart();
      if (startsWithInternalMarker(trimmed) || isTruncatedInternalMarker(trimmed)) continue;
      if (line.includes("__PBRAIN_")) {
        const cleaned = line.replace(ANY_INTERNAL_MARKER_LINE_RE, "");
        if (cleaned.trim()) out.push(cleaned);
        continue;
      }
      out.push(line);
    }
    return out.join("\n");
  }

  async function inflateGzipEpsMarkers(stdout) {
    const raw = String(stdout || "");
    if (!raw.includes("__PBRAIN_PLOT_EPSZ")) return raw;
    const normalized = splitInlineInternalMarkers(raw);
    const lines = normalized.split(/\r?\n/);
    const out = [];
    const seenEpsz = new Set();
    for (let i = 0; i < lines.length; i++) {
      const line = lines[i];
      const trimmed = line.trimStart();
      if (!trimmed.startsWith(PLOT_EPSZ_MARKER_PREFIX)) {
        if (/^__PBRAIN_PLOT_EPSZ\b/.test(trimmed)) {
          out.push(`${PLOT_ERROR_MARKER_PREFIX}${utf8ToBase64("Could not decode compressed R graph output (marker was truncated or malformed).")}`);
          continue;
        }
        out.push(line);
        continue;
      }
      if (seenEpsz.has(trimmed)) continue;
      seenEpsz.add(trimmed);
      const rest = trimmed.slice(PLOT_EPSZ_MARKER_PREFIX.length);
      const p1 = rest.indexOf(":");
      const p2 = p1 >= 0 ? rest.indexOf(":", p1 + 1) : -1;
      const p3 = p2 >= 0 ? rest.indexOf(":", p2 + 1) : -1;
      if (p1 < 0 || p2 <= p1 || p3 <= p2) {
        out.push(`${PLOT_ERROR_MARKER_PREFIX}${utf8ToBase64("Could not decode compressed R graph output (marker was malformed or truncated).")}`);
        continue;
      }
      const metaPrefix = rest.slice(0, p3 + 1);
      const gzB64 = rest.slice(p3 + 1).replace(/[\r\n\s]/g, "");
      if (!isCleanBase64(gzB64, MAX_EPS_BYTES)) {
        out.push(`${PLOT_ERROR_MARKER_PREFIX}${utf8ToBase64("Could not decode compressed R graph output (invalid or oversized Base64 payload).")}`);
        continue;
      }
      if (typeof DecompressionStream !== "function") {
        out.push(`${PLOT_ERROR_MARKER_PREFIX}${utf8ToBase64("Browser does not support DecompressionStream for compressed R figures.")}`);
        continue;
      }
      try {
        const bin = atob(gzB64);
        const bytes = new Uint8Array(bin.length);
        for (let j = 0; j < bin.length; j++) bytes[j] = bin.charCodeAt(j);
        // R's memCompress(raw, type = "gzip") emits RFC 1950 zlib ("deflate"), not RFC 1952 gzip (1f 8b).
        const fmt = (bytes.length >= 2 && bytes[0] === 0x1f && bytes[1] === 0x8b) ? "gzip" : "deflate";
        const ds = new DecompressionStream(fmt);
        const writer = ds.writable.getWriter();
        const readPromise = new Response(ds.readable).arrayBuffer();
        const writePromise = writer.write(bytes).then(() => writer.close()).catch(() => {});
        const [decompressed] = await Promise.all([readPromise, writePromise]);
        if (decompressed.byteLength > 0 && decompressed.byteLength <= MAX_EPS_BYTES) {
          const decBytes = new Uint8Array(decompressed);
          let binStr = "";
          for (let j = 0; j < decBytes.length; j += 8192) {
            binStr += String.fromCharCode.apply(null, decBytes.subarray(j, j + 8192));
          }
          out.push(`${PLOT_EPS_MARKER_PREFIX}${metaPrefix}${btoa(binStr)}`);
        } else {
          out.push(`${PLOT_ERROR_MARKER_PREFIX}${utf8ToBase64("Decompressed R vector figure exceeded safe size limit.")}`);
        }
      } catch (err) {
        const rawMsg = (err && err.message) ? String(err.message) : "invalid compressed stream";
        const safeMsg = stripInternalPlotArtifacts(rawMsg).slice(0, 180) || "invalid compressed stream";
        out.push(`${PLOT_ERROR_MARKER_PREFIX}${utf8ToBase64("Failed to decompress R vector figure: " + safeMsg)}`);
      }
    }
    return out.join("\n");
  }

  // ============================================================================
  // Language Detection & Runtime Routing (Python ML/DL vs R Stats vs Java)
  // ============================================================================
  function stripPythonComments(code) {
    const src = String(code || "");
    let out = "";
    let i = 0;
    const n = src.length;
    while (i < n) {
      const ch = src[i];
      if (ch === "#") {
        while (i < n && src[i] !== "\n") { out += " "; i++; }
      } else if ((ch === '"' || ch === "'") && i + 2 < n && src[i + 1] === ch && src[i + 2] === ch) {
        const q = ch;
        out += q + q + q;
        i += 3;
        while (i < n) {
          if (src[i] === "\\" && i + 1 < n) { out += src[i] + src[i + 1]; i += 2; continue; }
          if (src[i] === q && i + 2 < n && src[i + 1] === q && src[i + 2] === q) { out += q + q + q; i += 3; break; }
          out += src[i];
          i++;
        }
      } else if (ch === '"' || ch === "'") {
        const q = ch;
        out += q;
        i++;
        while (i < n) {
          if (src[i] === "\\" && i + 1 < n) { out += src[i] + src[i + 1]; i += 2; continue; }
          const c = src[i];
          out += c;
          i++;
          if (c === q || c === "\n") break;
        }
      } else {
        out += ch;
        i++;
      }
    }
    return out;
  }

  function extractImportedRootModules(code) {
    const found = new Set();
    if (!code || !code.trim()) return found;
    const lines = stripPythonComments(code).split("\n");
    for (const rawLine of lines) {
      const trimmed = rawLine.trim();
      if (!trimmed) continue;
      for (const rawStmt of trimmed.split(";")) {
        const stmt = rawStmt.trim();
        const fromMatch = stmt.match(/^\s*from\s+([A-Za-z_][A-Za-z0-9_]*)(?:\.[A-Za-z0-9_]+)*\s+import\b/);
        if (fromMatch) {
          found.add(fromMatch[1].toLowerCase());
          continue;
        }
        const impMatch = stmt.match(/^\s*import\s+(.+)$/);
        if (impMatch) {
          impMatch[1].split(",").forEach(part => {
            const pkg = part.trim().split(/\s+as\s+/)[0].split(".")[0].trim().toLowerCase();
            if (pkg && /^[a-z_]/.test(pkg)) found.add(pkg);
          });
        }
      }
    }
    return found;
  }

  const PYTHON_DL_MODULES = new Set(["torch", "tensorflow", "keras"]);
  const PYTHON_DS_MODULES = new Set([
    "numpy", "pandas", "scipy", "matplotlib", "seaborn", "plotly",
    "sklearn", "scikit_learn", "openpyxl", "pylab", "mpl_toolkits", "cv2", "pil", "statsmodels"
  ]);

  function analyzePythonCode(code) {
    const mods = extractImportedRootModules(code);
    let hasDl = false;
    let hasDs = false;
    for (const m of mods) {
      if (PYTHON_DL_MODULES.has(m)) hasDl = true;
      if (PYTHON_DS_MODULES.has(m)) hasDs = true;
    }
    return {
      modules: Array.from(mods),
      requiresMlRuntime: hasDl || hasDs,
      extraJudge0Id: hasDl ? PYTHON_ML_DL_ID : (hasDs ? PYTHON_ML_DS_ID : null),
      runtimeLabel: hasDl ? "Python for ML 3.11 (DL)" : (hasDs ? "Python for ML 3.12 (DS)" : "Python 3")
    };
  }

  function usesMatplotlibPlotting(code) {
    const mods = extractImportedRootModules(code);
    if (mods.has("matplotlib") || mods.has("seaborn") || mods.has("pylab") || mods.has("mpl_toolkits")) return true;
    return mods.has("pandas") && /(\.\s*(?:plot|hist|boxplot|pie)\s*\(|\bscatter_matrix\s*\()/.test(stripPythonComments(code));
  }

  function usesPlotlyPlotting(code) {
    return extractImportedRootModules(code).has("plotly");
  }

  function usesPandasDataFrames(code) {
    return extractImportedRootModules(code).has("pandas");
  }

  function stripRCommentsAndStrings(code) {
    const src = String(code || "");
    let out = "";
    let i = 0;
    const n = src.length;
    while (i < n) {
      const ch = src[i];
      if (ch === "#") {
        while (i < n && src[i] !== "\n") { out += " "; i++; }
      } else if (ch === '"' || ch === "'") {
        const q = ch;
        out += " ";
        i++;
        while (i < n) {
          if (src[i] === "\\" && i + 1 < n) { out += "  "; i += 2; continue; }
          const c = src[i];
          out += (c === "\n" ? "\n" : " ");
          i++;
          if (c === q) break;
        }
      } else {
        out += ch;
        i++;
      }
    }
    return out;
  }

  const R_PLOTTING_CALL_RE = /\b(?:plot|plot\.default|plot\.ts|ts\.plot|barplot|pie|hist|boxplot|dotchart|stripchart|matplot|curve|coplot|pairs|mosaicplot|assocplot|sunflowerplot|symbols|contour|filled\.contour|image|heatmap|persp|stars|qqnorm|qqplot|acf|pacf|interaction\.plot|spineplot|cdplot|fourfoldplot|biplot|screeplot|abline|lines|points|polygon|legend|par|layout|png|jpeg|bmp|tiff|svg|X11|x11|windows|quartz|dev\.new|ggplot|qplot|ggsave|xyplot|barchart|bwplot|densityplot|histogram|levelplot|contourplot|wireframe|cloud|splom|parallelplot|dotplot|stripplot|grid\.newpage|grid\.draw|corrplot|plot_ly)\s*\(/i;
  const R_PLOTTING_LIB_RE = /\b(?:library|require|requireNamespace)\s*\(\s*["']?(?:ggplot2|lattice|graphics|grDevices|grid|corrplot|plotly)["']?/i;
  const R_PLOTTING_NS_RE = /\b(?:ggplot2|lattice|graphics|grDevices|grid|corrplot|plotly)::[A-Za-z0-9_.]+/;

  function usesRPlotting(code) {
    if (!code || !String(code).trim()) return false;
    const stripped = stripRCommentsAndStrings(code);
    return R_PLOTTING_CALL_RE.test(stripped) || R_PLOTTING_LIB_RE.test(stripped) || R_PLOTTING_NS_RE.test(stripped);
  }

  function usesGgplot2(code) {
    const stripped = stripRCommentsAndStrings(code);
    return /\b(?:ggplot|qplot|ggsave)\s*\(/.test(stripped) ||
      /\b(?:library|require)\s*\(\s*["']?ggplot2["']?/.test(stripped) ||
      stripped.includes("ggplot2::");
  }

  function usesJsVisuals(code) {
    return /\bPBrainViz\s*\./.test(String(code || ""));
  }

  function expectingGraphOutput(langId, code) {
    if (langId === "python") return usesMatplotlibPlotting(code) || usesPlotlyPlotting(code);
    if (langId === "r") return usesRPlotting(code);
    if (langId === "javascript") return usesJsVisuals(code);
    return false;
  }

  function needsExtraCeRuntime(langId, code) {
    if (langId === "python") return analyzePythonCode(code).requiresMlRuntime;
    return false; // R always executes on Judge0 CE (ID 80 - R 4.0.0) or Wandbox/Codapi
  }

  function needsRemoteNodeJs(code, cfg) {
    return !!(cfg.forceRemoteJs || /\b(require\s*\(|process\.|fs\.|import\s+.*\s+from\s+['"]fs['"])/.test(code));
  }

  // ============================================================================
  // Java Main-Class Normalization for Judge0/Wandbox (Main.java)
  // ============================================================================
  function prepareJavaSourceForJudge0(code) {
    const src = String(code || "");
    if (!src.trim()) return src;
    const hasMainClass = /\bclass\s+Main\b/.test(src);
    if (hasMainClass) {
      return src.replace(/\bpublic\s+(?=(?:(?:final|abstract|sealed|non-sealed)\s+)?(class|interface|enum)\s+(?!Main\b)[A-Za-z_])/g, "");
    }
    const pubClsMatch = src.match(/\bpublic\s+(?:(?:final|abstract|sealed|non-sealed)\s+)?class\s+([A-Za-z_][A-Za-z0-9_]*)\b/);
    const anyMainOwnerMatch = !pubClsMatch ? src.match(/\bclass\s+([A-Za-z_][A-Za-z0-9_]*)\b[\s\S]*?\bpublic\s+static\s+void\s+main\s*\(/) : null;
    const targetCls = (pubClsMatch && pubClsMatch[1]) || (anyMainOwnerMatch && anyMainOwnerMatch[1]);
    if (!targetCls || targetCls === "Main") return src;
    let normalized = src.replace(/\bpublic\s+(?=(?:(?:final|abstract|sealed|non-sealed)\s+)?(class|interface|enum)\s+[A-Za-z_])/g, "");
    if (/\bpublic\s+static\s+void\s+main\s*\(/.test(normalized)) {
      normalized += `\n\npublic class Main { public static void main(String[] _pbArgs) throws Exception { ${targetCls}.main(_pbArgs); } }\n`;
    }
    return normalized;
  }

  // ============================================================================
  // Headless Python Wrapper (Matplotlib + Plotly + Pandas)
  // ============================================================================
  function preparePythonSourceForExecution(code) {
    const wrapMpl = usesMatplotlibPlotting(code);
    const wrapPlotly = usesPlotlyPlotting(code);
    const wrapPandas = usesPandasDataFrames(code);
    if (!wrapMpl && !wrapPlotly && !wrapPandas) return code;

    const userCodeBase64 = utf8ToBase64(code);
    const lines = [];
    lines.push("import io as _pb_io, base64 as _pb_b64, sys as _pb_sys, builtins as _pb_builtins, os as _pb_os, glob as _pb_glob, tempfile as _pb_tempfile");
    if (wrapMpl) {
      lines.push('_pb_os.environ["MPLBACKEND"] = "Agg"');
      lines.push('_pb_os.environ.pop("DISPLAY", None)');
    }
    lines.push("_pb_orig_print = _pb_builtins.print");
    lines.push("_pb_orig_displayhook = _pb_sys.displayhook");
    lines.push("_pb_plots_emitted = 0");
    lines.push(`_PB_MAX_PLOTS = ${MAX_CAPTURED_PLOTS}`);
    lines.push("_pb_mpl_seen = set()");
    lines.push("_pb_plot_errors = []");
    lines.push("_pb_plotly_emitted = 0");
    lines.push(`_PB_MAX_PLOTLY = ${MAX_CAPTURED_PLOTLY_CHARTS}`);
    lines.push("_pb_plotly_seen = set()");
    lines.push("_pb_tables_emitted = 0");
    lines.push(`_PB_MAX_TABLES = ${MAX_CAPTURED_TABLES}`);
    lines.push("_pb_plt = None");
    lines.push("_pb_go = None");
    lines.push("_pb_pd = None");

    if (wrapMpl) {
      lines.push('_pb_wd_pngs_before = set(_pb_glob.glob("*.png"))');
      lines.push('_pb_tmp_pngs_before = set(_pb_glob.glob(_pb_os.path.join(_pb_tempfile.gettempdir(), "*.png")))');
      lines.push(`try:
    import matplotlib as _pb_mpl
    _pb_mpl.use("Agg", force=True)
    import matplotlib.pyplot as _pb_plt
    import matplotlib.figure as _pb_mpl_fig_mod
    try:
        _pb_plt.ioff()
    except Exception:
        pass
    _pb_orig_mpl_use = _pb_mpl.use
    _pb_orig_switch_backend = getattr(_pb_plt, "switch_backend", None)
    _pb_gui_backends = {"tkagg", "qt5agg", "qtagg", "wxagg", "macosx", "gtk3agg", "gtk4agg", "webagg", "nbagg"}
    def _pb_safe_use(backend, *args, **kwargs):
        if isinstance(backend, str) and backend.lower().strip() in _pb_gui_backends:
            return _pb_orig_mpl_use("Agg")
        return _pb_orig_mpl_use(backend, *args, **kwargs)
    def _pb_safe_switch_backend(newbackend):
        if isinstance(newbackend, str) and newbackend.lower().strip() in _pb_gui_backends:
            return _pb_orig_switch_backend("Agg") if _pb_orig_switch_backend is not None else None
        return _pb_orig_switch_backend(newbackend) if _pb_orig_switch_backend is not None else None
    _pb_mpl.use = _pb_safe_use
    if _pb_orig_switch_backend is not None:
        _pb_plt.switch_backend = _pb_safe_switch_backend
    def _pb_fig_has_content(fig):
        return bool(fig.axes or fig.images or fig.lines or fig.patches or fig.texts)
    def _pb_emit_png_bytes(_pb_png, _pb_title="", _pb_w_hint=640, _pb_h_hint=480):
        global _pb_plots_emitted
        if not _pb_png or _pb_plots_emitted >= _PB_MAX_PLOTS:
            return
        if len(_pb_png) < 24 or _pb_png[:8] != b"\\x89PNG\\r\\n\\x1a\\n":
            _pb_plot_errors.append("Generated Matplotlib output was not a valid PNG image.")
            return
        _pb_plots_emitted += 1
        _pb_w = _pb_w_hint
        _pb_h = _pb_h_hint
        try:
            _pb_w = int.from_bytes(_pb_png[16:20], "big") or _pb_w_hint
            _pb_h = int.from_bytes(_pb_png[20:24], "big") or _pb_h_hint
        except Exception:
            pass
        _pb_t_b64 = _pb_b64.b64encode((_pb_title or f"Figure {_pb_plots_emitted}").encode("utf-8")).decode("ascii")
        _pb_p_b64 = _pb_b64.b64encode(_pb_png).decode("ascii")
        _pb_sys.stdout.flush()
        _pb_orig_print(f"${PLOT_MARKER_PREFIX}{_pb_plots_emitted}:{_pb_w}x{_pb_h}:{_pb_t_b64}:{_pb_p_b64}", flush=True)
    def _pb_emit_png_file(_pb_path):
        try:
            with open(_pb_path, "rb") as _pb_fp:
                _pb_raw = _pb_fp.read()
            _pb_name = _pb_os.path.splitext(_pb_os.path.basename(_pb_path))[0]
            _pb_emit_png_bytes(_pb_raw, _pb_title=_pb_name)
        except Exception as _pb_file_err:
            _pb_plot_errors.append(f"Failed reading saved plot '{_pb_path}': {_pb_file_err}")
    def _pb_emit_fig(fig):
        if fig is None or id(fig) in _pb_mpl_seen or _pb_plots_emitted >= _PB_MAX_PLOTS or not _pb_fig_has_content(fig):
            return
        _pb_mpl_seen.add(id(fig))
        try:
            fig.patch.set_facecolor("white")
            for _pb_ax in fig.axes:
                _pb_fc = _pb_ax.patch.get_facecolor()
                if _pb_fc is None or (len(_pb_fc) == 4 and _pb_fc[3] == 0):
                    _pb_ax.set_facecolor("white")
        except Exception:
            pass
        try:
            fig.canvas.draw()
        except Exception:
            pass
        _pb_title = ""
        try:
            if getattr(fig, "_suptitle", None) is not None:
                _pb_title = fig._suptitle.get_text().strip()
            if not _pb_title and fig.axes:
                for _pb_ax in fig.axes:
                    _pb_t = _pb_ax.get_title().strip()
                    if _pb_t:
                        _pb_title = _pb_t
                        break
        except Exception:
            _pb_title = ""
        _pb_png = b""
        try:
            _pb_buf = _pb_io.BytesIO()
            fig.savefig(_pb_buf, format="png", dpi=110, bbox_inches="tight", facecolor="white")
            _pb_png = _pb_buf.getvalue()
            _pb_buf.close()
        except Exception as _pb_save_err:
            try:
                _pb_buf_fb = _pb_io.BytesIO()
                fig.savefig(_pb_buf_fb, format="png", dpi=100, facecolor="white")
                _pb_png = _pb_buf_fb.getvalue()
                _pb_buf_fb.close()
            except Exception as _pb_fb_err:
                _pb_plot_errors.append(f"Matplotlib figure render error: {_pb_fb_err or _pb_save_err}")
                _pb_png = b""
        if len(_pb_png) > 900000:
            try:
                _pb_buf2 = _pb_io.BytesIO()
                fig.savefig(_pb_buf2, format="png", dpi=72, bbox_inches="tight", facecolor="white")
                _pb_png = _pb_buf2.getvalue()
                _pb_buf2.close()
            except Exception:
                pass
        if _pb_png:
            _pb_w = int(round(fig.get_figwidth() * fig.dpi))
            _pb_h = int(round(fig.get_figheight() * fig.dpi))
            _pb_emit_png_bytes(_pb_png, _pb_title=_pb_title, _pb_w_hint=_pb_w, _pb_h_hint=_pb_h)
    _pb_orig_plt_close = _pb_plt.close
    def _pb_wrapped_close(fig=None):
        try:
            if fig is None:
                if _pb_plt.get_fignums():
                    _pb_emit_fig(_pb_plt.gcf())
            elif fig == "all":
                for _pb_num in list(_pb_plt.get_fignums()):
                    _pb_emit_fig(_pb_plt.figure(_pb_num))
            elif isinstance(fig, int):
                if fig in _pb_plt.get_fignums():
                    _pb_emit_fig(_pb_plt.figure(fig))
            elif isinstance(fig, _pb_mpl_fig_mod.Figure):
                _pb_emit_fig(fig)
        except Exception as _pb_close_err:
            _pb_plot_errors.append(f"Matplotlib close/capture error: {_pb_close_err}")
        return _pb_orig_plt_close(fig)
    def _pb_show(*args, **kwargs):
        for _pb_num in list(_pb_plt.get_fignums()):
            _pb_fig = _pb_plt.figure(_pb_num)
            _pb_emit_fig(_pb_fig)
            _pb_orig_plt_close(_pb_fig)
    def _pb_fig_show(self, *args, **kwargs):
        _pb_emit_fig(self)
    _pb_plt.close = _pb_wrapped_close
    _pb_plt.show = _pb_show
    _pb_mpl_fig_mod.Figure.show = _pb_fig_show
except Exception as _pb_init_err:
    _pb_plt = None
    def _pb_emit_png_file(_pb_path):
        pass
    _pb_plot_errors.append(f"Matplotlib initialization error: {_pb_init_err}")`);
    }

    if (wrapPlotly) {
      lines.push(`try:
    import re as _pb_re
    import plotly.graph_objects as _pb_go
    import plotly.io as _pb_pio
    try:
        _pb_pio.renderers.default = "json"
    except Exception:
        pass
    def _pb_emit_plotly(fig):
        global _pb_plotly_emitted
        if _pb_plotly_emitted >= _PB_MAX_PLOTLY or fig is None or not isinstance(fig, _pb_go.Figure):
            return
        _pb_plotly_seen.add(id(fig))
        _pb_raw_title = ""
        try:
            _pb_raw_title = str(getattr(getattr(fig.layout, "title", None), "text", None) or "")
            _pb_raw_title = _pb_re.sub(r"<[^>]+>", "", _pb_raw_title).strip()
        except Exception:
            _pb_raw_title = ""
        try:
            _pb_fig_json = fig.to_json(validate=False)
        except Exception:
            _pb_fig_json = fig.to_json()
        if not _pb_fig_json or len(_pb_fig_json) > ${MAX_PLOTLY_JSON_CHARS}:
            return
        _pb_plotly_emitted += 1
        _pb_t_b64 = _pb_b64.b64encode((_pb_raw_title or f"Interactive Chart {_pb_plotly_emitted}").encode("utf-8")).decode("ascii")
        _pb_j_b64 = _pb_b64.b64encode(_pb_fig_json.encode("utf-8")).decode("ascii")
        _pb_sys.stdout.flush()
        _pb_orig_print(f"${PLOTLY_MARKER_PREFIX}{_pb_plotly_emitted}:{_pb_t_b64}:{_pb_j_b64}", flush=True)
    def _pb_plotly_fig_show(self, *args, **kwargs):
        _pb_emit_plotly(self)
    def _pb_plotly_pio_show(fig, *args, **kwargs):
        _pb_emit_plotly(fig)
    _pb_go.Figure.show = _pb_plotly_fig_show
    _pb_pio.show = _pb_plotly_pio_show
except Exception:
    _pb_go = None`);
    }

    if (wrapPandas) {
      lines.push(`try:
    import json as _pb_json_mod
    import pandas as _pb_pd
    def _pb_cell_str(val):
        try:
            if val is None or (isinstance(val, float) and _pb_pd.isna(val)):
                return "NaN"
            if isinstance(val, float):
                return f"{val:.4g}"
            s = str(val)
            return s if len(s) <= 60 else (s[:57] + "...")
        except Exception:
            return str(val)[:60]
    def _pb_emit_table(df, title=""):
        global _pb_tables_emitted
        if _pb_tables_emitted >= _PB_MAX_TABLES or df is None or not isinstance(df, _pb_pd.DataFrame):
            return
        _pb_total_r, _pb_total_c = df.shape
        _pb_max_r, _pb_max_c = 50, 15
        _pb_sub = df.iloc[:_pb_max_r, :_pb_max_c]
        _pb_include_idx = (not isinstance(df.index, _pb_pd.RangeIndex)) or (df.index.name is not None) or (df.index.start != 0) or (df.index.step != 1)
        _pb_cols = []
        if _pb_include_idx:
            _pb_cols.append(str(df.index.name) if df.index.name is not None else "index")
        _pb_cols.extend([str(c) for c in _pb_sub.columns.tolist()])
        _pb_rows = []
        for _pb_idx_val, (_, _pb_row) in zip(_pb_sub.index.tolist(), _pb_sub.iterrows()):
            _pb_r = [_pb_cell_str(_pb_idx_val)] if _pb_include_idx else []
            for _pb_cell in _pb_row.tolist():
                _pb_r.append(_pb_cell_str(_pb_cell))
            _pb_rows.append(_pb_r)
        _pb_tables_emitted += 1
        _pb_payload = {
            "title": (title or f"DataFrame {_pb_tables_emitted}").strip(),
            "columns": _pb_cols,
            "rows": _pb_rows,
            "totalRows": int(_pb_total_r),
            "totalCols": int(_pb_total_c),
            "truncated": bool(_pb_total_r > _pb_max_r or _pb_total_c > _pb_max_c),
        }
        _pb_j_b64 = _pb_b64.b64encode(_pb_json_mod.dumps(_pb_payload, ensure_ascii=False).encode("utf-8")).decode("ascii")
        _pb_sys.stdout.flush()
        _pb_orig_print(f"${TABLE_MARKER_PREFIX}{_pb_tables_emitted}:{_pb_j_b64}", flush=True)
    def _pb_wrapped_print(*args, **kwargs):
        _pb_pending_label = ""
        for _pb_arg in args:
            if isinstance(_pb_arg, str):
                _pb_s = _pb_arg.strip()
                if _pb_s and "\\n" not in _pb_s and len(_pb_s) <= 64:
                    _pb_pending_label = _pb_s.rstrip(":")
            elif isinstance(_pb_arg, _pb_pd.DataFrame):
                try:
                    _pb_emit_table(_pb_arg, _pb_pending_label)
                except Exception:
                    pass
                _pb_pending_label = ""
        return _pb_orig_print(*args, **kwargs)
    def _pb_wrapped_displayhook(val):
        if isinstance(val, _pb_pd.DataFrame):
            try:
                _pb_emit_table(val)
            except Exception:
                pass
        return _pb_orig_displayhook(val)
    _pb_builtins.print = _pb_wrapped_print
    _pb_sys.displayhook = _pb_wrapped_displayhook
except Exception:
    _pb_pd = None`);
    }

    lines.push(`_pb_user_src = _pb_b64.b64decode("${userCodeBase64}").decode("utf-8")`);
    lines.push('_pb_globs = {"__name__": "__main__", "__file__": "main.py"}');
    if (wrapPandas || wrapPlotly) {
      lines.push(`def _pb_display(*_pb_objs):
    for _pb_o in _pb_objs:
        if _pb_go is not None and isinstance(_pb_o, _pb_go.Figure):
            _pb_emit_plotly(_pb_o)
        elif _pb_pd is not None and isinstance(_pb_o, _pb_pd.DataFrame):
            _pb_emit_table(_pb_o)
            _pb_orig_print(_pb_o)
        else:
            _pb_orig_print(_pb_o)
_pb_globs["display"] = _pb_display`);
    }

    lines.push("try:");
    lines.push('    _pb_code_obj = compile(_pb_user_src, "main.py", "exec")');
    lines.push("    exec(_pb_code_obj, _pb_globs, _pb_globs)");
    lines.push("finally:");
    lines.push("    _pb_builtins.print = _pb_orig_print");
    lines.push("    _pb_sys.displayhook = _pb_orig_displayhook");

    if (wrapMpl) {
      lines.push(`    if _pb_plt is not None:
        try:
            for _pb_num in list(_pb_plt.get_fignums()):
                _pb_fig = _pb_plt.figure(_pb_num)
                _pb_emit_fig(_pb_fig)
                _pb_orig_plt_close(_pb_fig)
        except Exception as _pb_fin_err:
            _pb_plot_errors.append(f"Matplotlib finalize error: {_pb_fin_err}")
    try:
        _pb_wd_pngs_after = sorted(set(_pb_glob.glob("*.png")) - _pb_wd_pngs_before)
        _pb_tmp_pngs_after = sorted(set(_pb_glob.glob(_pb_os.path.join(_pb_tempfile.gettempdir(), "*.png"))) - _pb_tmp_pngs_before)
        if _pb_plots_emitted == 0:
            for _pb_png_path in (_pb_wd_pngs_after + _pb_tmp_pngs_after):
                if _pb_plots_emitted >= _PB_MAX_PLOTS:
                    break
                _pb_emit_png_file(_pb_png_path)
        for _pb_tmp_png in _pb_tmp_pngs_after:
            try:
                _pb_os.remove(_pb_tmp_png)
            except Exception:
                pass
    except Exception:
        pass`);
    }

    if (wrapPlotly) {
      lines.push(`    if _pb_go is not None:
        try:
            for _pb_k, _pb_v in list(_pb_globs.items()):
                if isinstance(_pb_k, str) and _pb_k.startswith('_'):
                    continue
                if isinstance(_pb_v, _pb_go.Figure) and id(_pb_v) not in _pb_plotly_seen:
                    _pb_emit_plotly(_pb_v)
        except Exception:
            pass`);
    }

    if (wrapPandas) {
      lines.push(`    if _pb_pd is not None and _pb_tables_emitted == 0 and _pb_plots_emitted == 0 and _pb_plotly_emitted == 0:
        try:
            _pb_fallback_dfs = [(k, v) for k, v in _pb_globs.items() if isinstance(k, str) and not k.startswith('_') and isinstance(v, _pb_pd.DataFrame) and not v.empty]
            for _pb_name, _pb_df in _pb_fallback_dfs[-2:]:
                _pb_emit_table(_pb_df, title=_pb_name)
        except Exception:
            pass`);
    }

    if (wrapMpl) {
      lines.push(`    if _pb_plot_errors and _pb_plots_emitted == 0:
        for _pb_err in _pb_plot_errors[:3]:
            _pb_e_b64 = _pb_b64.b64encode(_pb_err.encode('utf-8')).decode('ascii')
            _pb_sys.stdout.flush()
            _pb_orig_print(f"${PLOT_ERROR_MARKER_PREFIX}{_pb_e_b64}", flush=True)`);
    }

    return lines.join("\n");
  }

  // ============================================================================
  // Pure-R ggplot2 Compatibility Layer + Headless R Graphics Pipeline
  // ============================================================================
  const GGPLOT2_COMPAT_R_CODE = `
if (!requireNamespace("ggplot2", quietly = TRUE)) {
  .pb_orig_library <- base::library
  .pb_orig_require <- base::require

  .pb_gg_env <- new.env(parent = globalenv())
  .pb_gg_state <- new.env(parent = emptyenv())
  .pb_gg_state$last_plot <- NULL

  .pb_gg_palette <- c(
    "#2563EB", "#10B981", "#F59E0B", "#EF4444",
    "#8B5CF6", "#06B6D4", "#EC4899", "#84CC16"
  )

  .pb_gg_brewer_palettes <- list(
    Set1 = c("#E41A1C", "#377EB8", "#4DAF4A", "#984EA3", "#FF7F00", "#A65628", "#F781BF"),
    Set2 = c("#66C2A5", "#FC8D62", "#8DA0CB", "#E78AC3", "#A6D854", "#FFD92F", "#E5C494"),
    Dark2 = c("#1B9E77", "#D95F02", "#7570B3", "#E7298A", "#66A61E", "#E6AB02", "#A6761D"),
    Paired = c("#A6CEE3", "#1F78B4", "#B2DF8A", "#33A02C", "#FB9A99", "#E31A1C", "#FDBF6F")
  )

  .pb_gg_eval_aes <- function(mapping, df) {
    out <- list()
    if (is.null(mapping) || length(mapping) == 0L) return(out)
    for (nm in names(mapping)) {
      expr <- mapping[[nm]]
      out[[nm]] <- tryCatch(
        eval(expr, envir = df, enclos = .GlobalEnv),
        error = function(e) stop(paste0("ggplot2 aes(", nm, ") error: ", conditionMessage(e)))
      )
    }
    out
  }

  .pb_gg_aes_label <- function(mapping, nm) {
    if (is.null(mapping) || is.null(mapping[[nm]])) return(NULL)
    paste(deparse(mapping[[nm]]), collapse = " ")
  }

  .pb_gg_merge_mapping <- function(base_map, layer_map) {
    res <- if (is.null(base_map)) list() else base_map
    if (!is.null(layer_map)) {
      for (nm in names(layer_map)) res[[nm]] <- layer_map[[nm]]
    }
    structure(res, class = "pb_aes")
  }

  .pb_gg_assign_colors <- function(vals, manual_vals = NULL, pal_name = NULL) {
    f <- factor(vals)
    lvls <- levels(f)
    n <- length(lvls)
    pal <- if (!is.null(manual_vals)) {
      if (!is.null(names(manual_vals)) && all(lvls %in% names(manual_vals))) {
        unname(manual_vals[lvls])
      } else {
        rep(manual_vals, length.out = n)
      }
    } else if (!is.null(pal_name) && pal_name %in% names(.pb_gg_brewer_palettes)) {
      rep(.pb_gg_brewer_palettes[[pal_name]], length.out = n)
    } else {
      rep(.pb_gg_palette, length.out = n)
    }
    list(cols = pal[as.integer(f)], levels = lvls, palette = pal)
  }

  .pb_gg_theme_spec <- function(name = "minimal") {
    switch(name,
      dark = list(name = "dark", plot_bg = "#0F172A", panel_bg = "#1E293B", text_col = "#F8FAFC", axis_col = "#94A3B8", grid_col = "#334155", show_grid = TRUE, box_border = TRUE),
      bw = list(name = "bw", plot_bg = "#FFFFFF", panel_bg = "#FFFFFF", text_col = "#0F172A", axis_col = "#334155", grid_col = "#CBD5E1", show_grid = TRUE, box_border = TRUE),
      classic = list(name = "classic", plot_bg = "#FFFFFF", panel_bg = "#FFFFFF", text_col = "#0F172A", axis_col = "#0F172A", grid_col = NA, show_grid = FALSE, box_border = FALSE),
      light = list(name = "light", plot_bg = "#FFFFFF", panel_bg = "#F8FAFC", text_col = "#0F172A", axis_col = "#475569", grid_col = "#E2E8F0", show_grid = TRUE, box_border = TRUE),
      gray = , grey = list(name = "gray", plot_bg = "#FFFFFF", panel_bg = "#EBEBEB", text_col = "#0F172A", axis_col = "#334155", grid_col = "#FFFFFF", show_grid = TRUE, box_border = FALSE),
      void = list(name = "void", plot_bg = "#FFFFFF", panel_bg = "#FFFFFF", text_col = "#0F172A", axis_col = NA, grid_col = NA, show_grid = FALSE, box_border = FALSE),
      list(name = "minimal", plot_bg = "#FFFFFF", panel_bg = "#FFFFFF", text_col = "#0F172A", axis_col = "#475569", grid_col = "#E2E8F0", show_grid = TRUE, box_border = FALSE)
    )
  }

  \`%||%\` <- function(a, b) if (!is.null(a)) a else b

  .pb_gg_render_panel <- function(p, panel_df, panel_title = NULL, xlim_ov = NULL, ylim_ov = NULL) {
    th <- p$theme
    layers <- p$layers
    if (length(layers) == 0L) { plot.new(); return(invisible(NULL)) }
    first_layer <- layers[[1L]]
    df0 <- if (!is.null(first_layer$data)) first_layer$data else panel_df
    if (is.null(df0)) df0 <- data.frame(row.names = 1L)
    map0 <- .pb_gg_merge_mapping(p$mapping, first_layer$mapping)
    aes0 <- .pb_gg_eval_aes(map0, df0)

    x_title <- p$labels$x %||% .pb_gg_aes_label(map0, "x") %||% ""
    y_title <- p$labels$y %||% .pb_gg_aes_label(map0, "y") %||% ""
    main_title <- panel_title %||% p$labels$title %||% ""

    col_key <- aes0$colour %||% aes0$color
    fill_key <- aes0$fill
    legend_title <- p$labels$colour %||% p$labels$color %||% p$labels$fill %||%
      .pb_gg_aes_label(map0, "colour") %||% .pb_gg_aes_label(map0, "color") %||% .pb_gg_aes_label(map0, "fill")

    legend_info <- NULL
    if (!is.null(col_key)) {
      legend_info <- .pb_gg_assign_colors(col_key, p$scales$color_manual, p$scales$color_brewer)
    } else if (!is.null(fill_key)) {
      legend_info <- .pb_gg_assign_colors(fill_key, p$scales$fill_manual, p$scales$fill_brewer)
    }
    draw_legend_inside <- !is.null(legend_info) && !identical(p$theme_mods$legend.position, "none")
    g_type <- first_layer$geom

    if (g_type %in% c("bar", "col")) {
      xv <- aes0$x
      if (is.null(xv)) stop(paste0("geom_", g_type, "() requires x aesthetic."))
      if (g_type == "col" || identical(first_layer$params$stat, "identity")) {
        yv <- as.numeric(aes0$y)
        if (is.null(yv)) stop("geom_col() requires y aesthetic.")
        if (!is.null(fill_key) && !identical(as.character(fill_key), as.character(xv))) {
          tab <- tapply(yv, list(factor(fill_key), factor(xv)), sum, default = 0)
          beside_flag <- identical(first_layer$params$position, "dodge")
          bar_cols <- .pb_gg_assign_colors(rownames(tab), p$scales$fill_manual, p$scales$fill_brewer)$palette
          ylim_use <- ylim_ov %||% c(0, max(if (beside_flag) tab else colSums(tab), na.rm = TRUE) * 1.15)
          barplot(
            tab, beside = beside_flag, col = adjustcolor(bar_cols, alpha.f = first_layer$params$alpha %||% 0.9),
            border = first_layer$params$color %||% NA,
            main = main_title, xlab = if (p$coord_flip) y_title else x_title,
            ylab = if (p$coord_flip) x_title else y_title,
            horiz = isTRUE(p$coord_flip),
            ylim = if (!p$coord_flip) ylim_use else NULL,
            xlim = if (p$coord_flip) ylim_use else NULL,
            col.main = th$text_col, col.lab = th$text_col, col.axis = th$axis_col, las = 1
          )
          if (th$show_grid) grid(nx = NA, ny = NULL, col = th$grid_col, lty = "dotted")
          if (draw_legend_inside) legend("topright", legend = rownames(tab), fill = bar_cols, bty = "n", cex = 0.8, text.col = th$text_col)
        } else {
          agg <- aggregate(yv ~ factor(xv, levels = unique(as.character(xv))), FUN = sum)
          bar_cols <- if (!is.null(fill_key)) .pb_gg_assign_colors(agg[[1L]], p$scales$fill_manual, p$scales$fill_brewer)$cols else rep(first_layer$params$fill %||% "#2563EB", nrow(agg))
          ylim_use <- ylim_ov %||% c(0, max(agg[[2L]], na.rm = TRUE) * 1.15)
          barplot(
            agg[[2L]], names.arg = as.character(agg[[1L]]),
            col = adjustcolor(bar_cols, alpha.f = first_layer$params$alpha %||% 0.9),
            border = first_layer$params$color %||% NA,
            main = main_title, xlab = if (p$coord_flip) y_title else x_title,
            ylab = if (p$coord_flip) x_title else y_title,
            horiz = isTRUE(p$coord_flip),
            ylim = if (!p$coord_flip) ylim_use else NULL,
            xlim = if (p$coord_flip) ylim_use else NULL,
            col.main = th$text_col, col.lab = th$text_col, col.axis = th$axis_col, las = 1
          )
          if (th$show_grid) grid(nx = NA, ny = NULL, col = th$grid_col, lty = "dotted")
        }
      } else {
        if (!is.null(fill_key) && !identical(as.character(fill_key), as.character(xv))) {
          tab <- table(factor(fill_key), factor(xv))
          beside_flag <- identical(first_layer$params$position, "dodge")
          bar_cols <- .pb_gg_assign_colors(rownames(tab), p$scales$fill_manual, p$scales$fill_brewer)$palette
          barplot(tab, beside = beside_flag, col = adjustcolor(bar_cols, alpha.f = first_layer$params$alpha %||% 0.9),
            border = first_layer$params$color %||% NA, main = main_title,
            xlab = if (p$coord_flip) "Count" else x_title, ylab = if (p$coord_flip) x_title else "Count",
            horiz = isTRUE(p$coord_flip), col.main = th$text_col, col.lab = th$text_col, col.axis = th$axis_col, las = 1)
          if (draw_legend_inside) legend("topright", legend = rownames(tab), fill = bar_cols, bty = "n", cex = 0.8, text.col = th$text_col)
        } else {
          tab <- table(factor(xv))
          bar_cols <- if (!is.null(fill_key)) .pb_gg_assign_colors(names(tab), p$scales$fill_manual, p$scales$fill_brewer)$cols else rep(first_layer$params$fill %||% "#2563EB", length(tab))
          barplot(tab, col = adjustcolor(bar_cols, alpha.f = first_layer$params$alpha %||% 0.9),
            border = first_layer$params$color %||% NA, main = main_title,
            xlab = if (p$coord_flip) "Count" else x_title, ylab = if (p$coord_flip) x_title else "Count",
            horiz = isTRUE(p$coord_flip), ylim = if (!p$coord_flip) (ylim_ov %||% c(0, max(tab) * 1.15)) else NULL,
            col.main = th$text_col, col.lab = th$text_col, col.axis = th$axis_col, las = 1)
          if (th$show_grid) grid(nx = NA, ny = NULL, col = th$grid_col, lty = "dotted")
        }
      }
      return(invisible(NULL))
    }

    if (g_type == "histogram") {
      xv <- as.numeric(aes0$x); xv <- xv[is.finite(xv)]
      if (length(xv) == 0L) stop("geom_histogram() requires finite x values.")
      bins <- first_layer$params$bins %||% 15L
      bw <- first_layer$params$binwidth
      brks <- if (!is.null(bw) && is.numeric(bw) && bw > 0) seq(floor(min(xv)), ceiling(max(xv)) + bw, by = bw) else bins
      hist(xv, breaks = brks, col = adjustcolor(first_layer$params$fill %||% "#2563EB", alpha.f = first_layer$params$alpha %||% 0.8),
        border = first_layer$params$color %||% "#FFFFFF", main = main_title, xlab = x_title,
        ylab = if (nzchar(y_title)) y_title else "Count", xlim = xlim_ov, ylim = ylim_ov,
        col.main = th$text_col, col.lab = th$text_col, col.axis = th$axis_col, las = 1)
      if (th$show_grid) grid(col = th$grid_col, lty = "dotted")
      return(invisible(NULL))
    }

    if (g_type == "density") {
      xv <- as.numeric(aes0$x)
      grp <- col_key %||% fill_key
      adj <- first_layer$params$adjust %||% 1
      alp <- first_layer$params$alpha %||% 0.35
      if (!is.null(grp)) {
        lvls <- levels(factor(grp))
        pal <- .pb_gg_assign_colors(lvls, p$scales$color_manual %||% p$scales$fill_manual, p$scales$color_brewer)$palette
        dens_list <- lapply(lvls, function(lv) { sub_x <- xv[as.character(grp) == lv]; sub_x <- sub_x[is.finite(sub_x)]; if (length(sub_x) >= 2L) density(sub_x, adjust = adj) else NULL })
        dens_valid <- Filter(Negate(is.null), dens_list)
        xr <- xlim_ov %||% range(unlist(lapply(dens_valid, function(d) d$x)))
        yr <- ylim_ov %||% c(0, max(unlist(lapply(dens_valid, function(d) d$y))) * 1.12)
        plot(xr, yr, type = "n", main = main_title, xlab = x_title, ylab = if (nzchar(y_title)) y_title else "Density",
          col.main = th$text_col, col.lab = th$text_col, col.axis = th$axis_col, las = 1)
        if (th$show_grid) grid(col = th$grid_col, lty = "dotted")
        for (i in seq_along(dens_list)) {
          d <- dens_list[[i]]
          if (!is.null(d)) {
            polygon(c(d$x, rev(d$x)), c(d$y, rep(0, length(d$y))), col = adjustcolor(pal[i], alpha.f = alp), border = NA)
            lines(d, col = pal[i], lwd = first_layer$params$linewidth %||% 2.2)
          }
        }
        if (draw_legend_inside) legend("topright", legend = lvls, fill = adjustcolor(pal, alpha.f = alp), border = pal, title = legend_title, bty = "n", cex = 0.8, text.col = th$text_col)
      } else {
        xv <- xv[is.finite(xv)]; d <- density(xv, adjust = adj)
        fcol <- first_layer$params$fill %||% "#2563EB"; ccol <- first_layer$params$color %||% "#1D4ED8"
        plot(d, main = main_title, xlab = x_title, ylab = if (nzchar(y_title)) y_title else "Density",
          xlim = xlim_ov, ylim = ylim_ov, col = ccol, lwd = first_layer$params$linewidth %||% 2.4,
          col.main = th$text_col, col.lab = th$text_col, col.axis = th$axis_col, las = 1)
        if (th$show_grid) grid(col = th$grid_col, lty = "dotted")
        polygon(c(d$x, rev(d$x)), c(d$y, rep(0, length(d$y))), col = adjustcolor(fcol, alpha.f = alp), border = ccol)
      }
      return(invisible(NULL))
    }

    if (g_type == "boxplot") {
      yv <- as.numeric(aes0$y %||% aes0$x)
      xv <- if (!is.null(aes0$y) && !is.null(aes0$x)) factor(aes0$x) else NULL
      alp <- first_layer$params$alpha %||% 0.8
      if (!is.null(xv)) {
        bcols <- if (!is.null(fill_key)) .pb_gg_assign_colors(levels(xv), p$scales$fill_manual, p$scales$fill_brewer)$palette else rep(first_layer$params$fill %||% "#60A5FA", length(levels(xv)))
        boxplot(yv ~ xv, col = adjustcolor(bcols, alpha.f = alp), border = first_layer$params$color %||% th$text_col,
          main = main_title, xlab = x_title, ylab = y_title, ylim = ylim_ov, horizontal = isTRUE(p$coord_flip),
          col.main = th$text_col, col.lab = th$text_col, col.axis = th$axis_col, las = 1)
      } else {
        boxplot(yv, col = adjustcolor(first_layer$params$fill %||% "#60A5FA", alpha.f = alp), border = first_layer$params$color %||% th$text_col,
          main = main_title, ylab = y_title, ylim = ylim_ov, horizontal = isTRUE(p$coord_flip),
          col.main = th$text_col, col.lab = th$text_col, col.axis = th$axis_col, las = 1)
      }
      if (th$show_grid) grid(nx = NA, ny = NULL, col = th$grid_col, lty = "dotted")
      return(invisible(NULL))
    }

    all_x <- numeric(0); all_y <- numeric(0); x_levels <- NULL
    for (ly in layers) {
      dfl <- if (!is.null(ly$data)) ly$data else panel_df
      if (is.null(dfl)) next
      mpl <- .pb_gg_merge_mapping(p$mapping, ly$mapping)
      ael <- .pb_gg_eval_aes(mpl, dfl)
      if (!is.null(ael$x)) {
        if (is.factor(ael$x) || is.character(ael$x)) {
          x_levels <- unique(c(x_levels, as.character(ael$x)))
          all_x <- c(all_x, seq_along(x_levels))
        } else {
          all_x <- c(all_x, as.numeric(ael$x))
        }
      }
      if (!is.null(ael$y)) all_y <- c(all_y, as.numeric(ael$y))
    }
    all_x <- all_x[is.finite(all_x)]; all_y <- all_y[is.finite(all_y)]
    xr <- xlim_ov %||% if (length(all_x)) range(all_x) else c(0, 1)
    yr <- ylim_ov %||% if (length(all_y)) range(all_y) else c(0, 1)
    if (diff(xr) == 0) xr <- xr + c(-0.5, 0.5)
    if (diff(yr) == 0) yr <- yr + c(-0.5, 0.5)

    plot(xr, yr, type = "n", main = main_title, xlab = x_title, ylab = y_title,
      xaxt = if (!is.null(x_levels)) "n" else "s", bty = if (th$box_border) "o" else "l",
      col.main = th$text_col, col.lab = th$text_col, col.axis = th$axis_col, las = 1)
    rect(par("usr")[1], par("usr")[3], par("usr")[2], par("usr")[4], col = th$panel_bg, border = NA)
    if (th$box_border) box(col = th$axis_col)
    if (!is.null(x_levels)) axis(1, at = seq_along(x_levels), labels = x_levels, col.axis = th$axis_col)
    if (th$show_grid) grid(col = th$grid_col, lty = "dotted")

    for (ly in layers) {
      dfl <- if (!is.null(ly$data)) ly$data else panel_df
      mpl <- .pb_gg_merge_mapping(p$mapping, ly$mapping)
      ael <- if (!is.null(dfl)) .pb_gg_eval_aes(mpl, dfl) else list()
      xv_raw <- ael$x
      xv <- if (!is.null(x_levels) && !is.null(xv_raw)) match(as.character(xv_raw), x_levels) else as.numeric(xv_raw)
      yv <- as.numeric(ael$y)
      ck <- ael$colour %||% ael$color %||% ael$fill
      cols <- if (!is.null(ck)) .pb_gg_assign_colors(ck, p$scales$color_manual %||% p$scales$fill_manual, p$scales$color_brewer)$cols else rep(ly$params$color %||% ly$params$colour %||% ly$params$fill %||% "#2563EB", length(xv))
      alp <- ly$params$alpha %||% 0.9

      if (ly$geom == "point") {
        points(xv, yv, col = adjustcolor(cols, alpha.f = alp), pch = ly$params$shape %||% 19, cex = (ly$params$size %||% 2.5) * 0.55)
      } else if (ly$geom == "line") {
        grp <- ael$group %||% ck
        lwd_val <- ly$params$linewidth %||% ly$params$size %||% 2.2
        lty_val <- ly$params$linetype %||% 1
        if (!is.null(grp)) {
          lvls <- levels(factor(grp))
          pal <- .pb_gg_assign_colors(lvls, p$scales$color_manual, p$scales$color_brewer)$palette
          for (i in seq_along(lvls)) {
            idx <- which(as.character(grp) == lvls[i]); ord <- idx[order(xv[idx])]
            lines(xv[ord], yv[ord], col = adjustcolor(pal[i], alpha.f = alp), lwd = lwd_val, lty = lty_val)
          }
        } else {
          ord <- order(xv)
          lines(xv[ord], yv[ord], col = adjustcolor(cols[1L], alpha.f = alp), lwd = lwd_val, lty = lty_val)
        }
      } else if (ly$geom == "area") {
        ord <- order(xv); xo <- xv[ord]; yo <- yv[ord]
        fcol <- ly$params$fill %||% cols[1L]; ccol <- ly$params$color %||% fcol
        polygon(c(xo, rev(xo)), c(yo, rep(0, length(yo))), col = adjustcolor(fcol, alpha.f = ly$params$alpha %||% 0.4), border = NA)
        lines(xo, yo, col = ccol, lwd = 2)
      } else if (ly$geom == "smooth") {
        ok <- is.finite(xv) & is.finite(yv)
        if (sum(ok) >= 2L) {
          xs <- xv[ok]; ys <- yv[ok]; grp <- ck
          if (!is.null(grp)) {
            lvls <- levels(factor(grp[ok]))
            pal <- .pb_gg_assign_colors(lvls, p$scales$color_manual, p$scales$color_brewer)$palette
            for (i in seq_along(lvls)) {
              sel <- as.character(grp[ok]) == lvls[i]
              if (sum(sel) >= 2L) {
                fit <- lm(ys[sel] ~ xs[sel]); xseq <- seq(min(xs[sel]), max(xs[sel]), length.out = 50)
                lines(xseq, predict(fit, newdata = list(xs = xseq)), col = pal[i], lwd = 2.2)
              }
            }
          } else {
            fit <- lm(ys ~ xs); xseq <- seq(min(xs), max(xs), length.out = 60)
            lines(xseq, coef(fit)[1] + coef(fit)[2] * xseq, col = ly$params$color %||% "#DC2626", lwd = 2.4)
          }
        }
      } else if (ly$geom == "hline") {
        abline(h = ly$params$yintercept, col = ly$params$color %||% "#475569", lty = ly$params$linetype %||% 2, lwd = ly$params$linewidth %||% 1.5)
      } else if (ly$geom == "vline") {
        abline(v = ly$params$xintercept, col = ly$params$color %||% "#475569", lty = ly$params$linetype %||% 2, lwd = ly$params$linewidth %||% 1.5)
      } else if (ly$geom == "abline") {
        abline(a = ly$params$intercept %||% 0, b = ly$params$slope %||% 1, col = ly$params$color %||% "#475569", lty = ly$params$linetype %||% 2, lwd = ly$params$linewidth %||% 1.5)
      } else if (ly$geom == "text") {
        lbls <- as.character(ael$label)
        if (!is.null(lbls)) text(xv, yv, labels = lbls, col = cols, cex = (ly$params$size %||% 3.5) / 3.5)
      }
    }

    if (draw_legend_inside) {
      legend("topright", legend = legend_info$levels, col = legend_info$palette, pch = 19, title = legend_title, bty = "n", cex = 0.85, text.col = th$text_col)
    }
  }

  .pb_gg_env$ggplot <- function(data = NULL, mapping = NULL) {
    obj <- list(
      data = data, mapping = mapping, layers = list(),
      labels = list(title = NULL, subtitle = NULL, x = NULL, y = NULL, color = NULL, colour = NULL, fill = NULL),
      facet = NULL, theme = .pb_gg_theme_spec("minimal"), theme_mods = list(),
      scales = list(color_manual = NULL, fill_manual = NULL, color_brewer = NULL, fill_brewer = NULL),
      coord_flip = FALSE, xlim = NULL, ylim = NULL
    )
    class(obj) <- c("pb_gg", "ggplot")
    .pb_gg_state$last_plot <- obj
    obj
  }

  .pb_gg_env$qplot <- function(x, y = NULL, data = NULL, geom = NULL, main = NULL, xlab = NULL, ylab = NULL, ...) {
    df <- if (!is.null(data)) data else if (!is.null(y)) data.frame(x = x, y = y) else data.frame(x = x)
    p <- if (!is.null(y) || (!is.null(data) && "y" %in% names(df))) .pb_gg_env$ggplot(df, .pb_gg_env$aes(x = x, y = y)) else .pb_gg_env$ggplot(df, .pb_gg_env$aes(x = x))
    g <- if (!is.null(geom)) geom[1L] else if (!is.null(y)) "point" else "histogram"
    p <- p + switch(g, line = .pb_gg_env$geom_line(), bar = .pb_gg_env$geom_bar(), histogram = .pb_gg_env$geom_histogram(), .pb_gg_env$geom_point())
    if (!is.null(main) || !is.null(xlab) || !is.null(ylab)) p <- p + .pb_gg_env$labs(title = main, x = xlab, y = ylab)
    p
  }

  .pb_gg_env$aes <- function(...) {
    mc <- as.list(match.call())[-1L]
    nms <- names(mc); if (is.null(nms)) nms <- rep("", length(mc))
    pos_idx <- 1L
    for (i in seq_along(mc)) {
      if (!nzchar(nms[i])) {
        if (pos_idx == 1L && !("x" %in% nms)) nms[i] <- "x"
        else if (pos_idx == 2L && !("y" %in% nms)) nms[i] <- "y"
        pos_idx <- pos_idx + 1L
      }
    }
    names(mc) <- nms
    structure(mc, class = "pb_aes")
  }

  .pb_gg_env$vars <- function(...) { mc <- as.list(match.call())[-1L]; vapply(mc, deparse, character(1L)) }
  .pb_gg_make_layer <- function(geom_name, mapping = NULL, data = NULL, params = list()) structure(list(geom = geom_name, mapping = mapping, data = data, params = params), class = "pb_gg_component")

  .pb_gg_env$geom_bar <- function(mapping = NULL, data = NULL, stat = "count", position = "stack", fill = NULL, color = NULL, colour = NULL, width = 0.75, alpha = 0.9, ...) .pb_gg_make_layer("bar", mapping, data, list(stat = stat, position = position, fill = fill, color = color %||% colour, width = width, alpha = alpha))
  .pb_gg_env$geom_col <- function(mapping = NULL, data = NULL, position = "stack", fill = NULL, color = NULL, colour = NULL, width = 0.75, alpha = 0.9, ...) .pb_gg_make_layer("col", mapping, data, list(stat = "identity", position = position, fill = fill, color = color %||% colour, width = width, alpha = alpha))
  .pb_gg_env$geom_point <- function(mapping = NULL, data = NULL, color = NULL, colour = NULL, fill = NULL, size = 2.5, shape = 19, alpha = 0.85, ...) .pb_gg_make_layer("point", mapping, data, list(color = color %||% colour, fill = fill, size = size, shape = shape, alpha = alpha))
  .pb_gg_env$geom_line <- function(mapping = NULL, data = NULL, color = NULL, colour = NULL, linetype = 1, linewidth = 2.2, size = NULL, alpha = 1, ...) .pb_gg_make_layer("line", mapping, data, list(color = color %||% colour, linetype = linetype, linewidth = linewidth, size = size, alpha = alpha))
  .pb_gg_env$geom_area <- function(mapping = NULL, data = NULL, fill = NULL, color = NULL, colour = NULL, alpha = 0.4, ...) .pb_gg_make_layer("area", mapping, data, list(fill = fill, color = color %||% colour, alpha = alpha))
  .pb_gg_env$geom_histogram <- function(mapping = NULL, data = NULL, bins = 15, binwidth = NULL, fill = NULL, color = NULL, colour = NULL, alpha = 0.85, ...) .pb_gg_make_layer("histogram", mapping, data, list(bins = bins, binwidth = binwidth, fill = fill, color = color %||% colour, alpha = alpha))
  .pb_gg_env$geom_boxplot <- function(mapping = NULL, data = NULL, fill = NULL, color = NULL, colour = NULL, alpha = 0.8, ...) .pb_gg_make_layer("boxplot", mapping, data, list(fill = fill, color = color %||% colour, alpha = alpha))
  .pb_gg_env$geom_density <- function(mapping = NULL, data = NULL, fill = NULL, color = NULL, colour = NULL, adjust = 1, alpha = 0.35, linewidth = 2.2, ...) .pb_gg_make_layer("density", mapping, data, list(fill = fill, color = color %||% colour, adjust = adjust, alpha = alpha, linewidth = linewidth))
  .pb_gg_env$geom_smooth <- function(mapping = NULL, data = NULL, method = "lm", se = TRUE, color = NULL, colour = NULL, fill = NULL, ...) .pb_gg_make_layer("smooth", mapping, data, list(method = method, se = se, color = color %||% colour, fill = fill))
  .pb_gg_env$geom_hline <- function(yintercept, color = NULL, colour = NULL, linetype = 2, linewidth = 1.5, ...) .pb_gg_make_layer("hline", NULL, NULL, list(yintercept = yintercept, color = color %||% colour, linetype = linetype, linewidth = linewidth))
  .pb_gg_env$geom_vline <- function(xintercept, color = NULL, colour = NULL, linetype = 2, linewidth = 1.5, ...) .pb_gg_make_layer("vline", NULL, NULL, list(xintercept = xintercept, color = color %||% colour, linetype = linetype, linewidth = linewidth))
  .pb_gg_env$geom_abline <- function(slope = 1, intercept = 0, color = NULL, colour = NULL, linetype = 2, linewidth = 1.5, ...) .pb_gg_make_layer("abline", NULL, NULL, list(slope = slope, intercept = intercept, color = color %||% colour, linetype = linetype, linewidth = linewidth))
  .pb_gg_env$geom_text <- function(mapping = NULL, data = NULL, size = 3.5, color = NULL, colour = NULL, ...) .pb_gg_make_layer("text", mapping, data, list(size = size, color = color %||% colour))

  .pb_gg_env$labs <- function(...) structure(list(type = "labs", values = list(...)), class = "pb_gg_component")
  .pb_gg_env$ggtitle <- function(label, subtitle = NULL) .pb_gg_env$labs(title = label, subtitle = subtitle)
  .pb_gg_env$xlab <- function(label) .pb_gg_env$labs(x = label)
  .pb_gg_env$ylab <- function(label) .pb_gg_env$labs(y = label)
  .pb_gg_env$facet_wrap <- function(facets, nrow = NULL, ncol = NULL, scales = "fixed") {
    vars_chr <- if (inherits(facets, "formula")) all.vars(facets) else as.character(facets)
    structure(list(type = "facet_wrap", vars = vars_chr, nrow = nrow, ncol = ncol, scales = scales), class = "pb_gg_component")
  }
  .pb_gg_env$facet_grid <- function(rows = NULL, cols = NULL, scales = "fixed") {
    vars_chr <- if (inherits(rows, "formula")) all.vars(rows) else c(as.character(rows), as.character(cols))
    vars_chr <- vars_chr[vars_chr != "."]
    structure(list(type = "facet_grid", vars = vars_chr, scales = scales), class = "pb_gg_component")
  }

  .pb_gg_env$theme_minimal <- function(...) structure(list(type = "theme_preset", name = "minimal"), class = "pb_gg_component")
  .pb_gg_env$theme_bw <- function(...) structure(list(type = "theme_preset", name = "bw"), class = "pb_gg_component")
  .pb_gg_env$theme_classic <- function(...) structure(list(type = "theme_preset", name = "classic"), class = "pb_gg_component")
  .pb_gg_env$theme_dark <- function(...) structure(list(type = "theme_preset", name = "dark"), class = "pb_gg_component")
  .pb_gg_env$theme_light <- function(...) structure(list(type = "theme_preset", name = "light"), class = "pb_gg_component")
  .pb_gg_env$theme_gray <- function(...) structure(list(type = "theme_preset", name = "gray"), class = "pb_gg_component")
  .pb_gg_env$theme_grey <- .pb_gg_env$theme_gray
  .pb_gg_env$theme_void <- function(...) structure(list(type = "theme_preset", name = "void"), class = "pb_gg_component")
  .pb_gg_env$theme <- function(...) structure(list(type = "theme_mod", mods = list(...)), class = "pb_gg_component")
  .pb_gg_env$element_text <- function(...) list(...)
  .pb_gg_env$element_rect <- function(...) list(...)
  .pb_gg_env$element_line <- function(...) list(...)
  .pb_gg_env$element_blank <- function() "blank"

  .pb_gg_env$scale_color_manual <- function(values, ...) structure(list(type = "scale", target = "color_manual", values = values), class = "pb_gg_component")
  .pb_gg_env$scale_colour_manual <- .pb_gg_env$scale_color_manual
  .pb_gg_env$scale_fill_manual <- function(values, ...) structure(list(type = "scale", target = "fill_manual", values = values), class = "pb_gg_component")
  .pb_gg_env$scale_color_brewer <- function(palette = "Set1", ...) structure(list(type = "scale", target = "color_brewer", values = palette), class = "pb_gg_component")
  .pb_gg_env$scale_colour_brewer <- .pb_gg_env$scale_color_brewer
  .pb_gg_env$scale_fill_brewer <- function(palette = "Set1", ...) structure(list(type = "scale", target = "fill_brewer", values = palette), class = "pb_gg_component")
  .pb_gg_env$scale_color_discrete <- function(...) structure(list(type = "noop"), class = "pb_gg_component")
  .pb_gg_env$scale_fill_discrete <- function(...) structure(list(type = "noop"), class = "pb_gg_component")
  .pb_gg_env$coord_flip <- function() structure(list(type = "coord_flip"), class = "pb_gg_component")
  .pb_gg_env$coord_cartesian <- function(xlim = NULL, ylim = NULL) structure(list(type = "coord_lim", xlim = xlim, ylim = ylim), class = "pb_gg_component")
  .pb_gg_env$xlim <- function(...) structure(list(type = "coord_lim", xlim = c(...), ylim = NULL), class = "pb_gg_component")
  .pb_gg_env$ylim <- function(...) structure(list(type = "coord_lim", xlim = NULL, ylim = c(...)), class = "pb_gg_component")
  .pb_gg_env$guides <- function(...) structure(list(type = "noop"), class = "pb_gg_component")
  .pb_gg_env$last_plot <- function() .pb_gg_state$last_plot

  .pb_gg_env$ggsave <- function(filename, plot = .pb_gg_state$last_plot, width = 7, height = 5, dpi = 144, ...) {
    w_px <- max(360L, min(2000L, as.integer(round(width * dpi))))
    h_px <- max(280L, min(1600L, as.integer(round(height * dpi))))
    if (exists(".pb_open_png_device", mode = "function")) {
      .pb_open_png_device(filename, w_px, h_px, dpi = dpi)
    } else if (isTRUE(capabilities("cairo"))) {
      ok_c <- tryCatch({ grDevices::png(filename = filename, width = w_px, height = h_px, res = dpi, type = "cairo"); TRUE }, error = function(e) FALSE)
      if (!isTRUE(ok_c)) grDevices::png(filename = filename, width = w_px, height = h_px, res = dpi)
    } else {
      grDevices::png(filename = filename, width = w_px, height = h_px, res = dpi)
    }
    on.exit(grDevices::dev.off(), add = TRUE)
    print(plot)
    invisible(filename)
  }

  \`+.pb_gg\` <- function(e1, e2) {
    if (is.null(e2)) return(e1)
    if (!is.null(e2$geom)) {
      e1$layers <- c(e1$layers, list(e2))
    } else if (identical(e2$type, "labs")) {
      for (nm in names(e2$values)) e1$labels[[nm]] <- e2$values[[nm]]
    } else if (identical(e2$type, "theme_preset")) {
      e1$theme <- .pb_gg_theme_spec(e2$name)
    } else if (identical(e2$type, "theme_mod")) {
      for (nm in names(e2$mods)) e1$theme_mods[[nm]] <- e2$mods[[nm]]
    } else if (identical(e2$type, "scale")) {
      e1$scales[[e2$target]] <- e2$values
    } else if (identical(e2$type, "coord_flip")) {
      e1$coord_flip <- TRUE
    } else if (identical(e2$type, "coord_lim")) {
      if (!is.null(e2$xlim)) e1$xlim <- e2$xlim
      if (!is.null(e2$ylim)) e1$ylim <- e2$ylim
    } else if (identical(e2$type, "facet_wrap") || identical(e2$type, "facet_grid")) {
      e1$facet <- e2
    }
    .pb_gg_state$last_plot <- e1
    e1
  }

  print.pb_gg <- function(x, ...) {
    .pb_gg_state$last_plot <- x
    if (exists(".pb_push_title", mode = "function") && !is.null(x$labels$title)) .pb_push_title(x$labels$title)
    if (exists(".pb_is_struct_active", mode = "function") && isTRUE(.pb_is_struct_active()) && exists(".pb_gg_to_plotly", mode = "function")) {
      spec <- tryCatch(.pb_gg_to_plotly(x), error = function(e) NULL)
      if (!is.null(spec) && length(spec$data) > 0L) {
        .pb_new_fig(spec$title, "", "", spec$data, spec$layout)
        return(invisible(x))
      }
    }
    op <- par(no.readonly = TRUE)
    on.exit(par(op), add = TRUE)
    par(bg = x$theme$plot_bg, mar = c(4.2, 4.2, 3.2, 1.5))
    if (!is.null(x$facet) && length(x$facet$vars) > 0L && !is.null(x$data)) {
      fvar <- x$facet$vars[1L]
      if (!fvar %in% names(x$data)) stop(paste0("Facet variable '", fvar, "' not found in data."))
      f_col <- factor(x$data[[fvar]])
      lvls <- levels(f_col)
      n_pan <- length(lvls)
      nc <- x$facet$ncol %||% ceiling(sqrt(n_pan))
      nr <- x$facet$nrow %||% ceiling(n_pan / nc)
      par(mfrow = c(nr, nc), oma = c(0, 0, if (!is.null(x$labels$title)) 2.2 else 0, 0))
      for (lv in lvls) {
        sub_df <- x$data[as.character(f_col) == lv, , drop = FALSE]
        .pb_gg_render_panel(x, sub_df, panel_title = paste0(fvar, ": ", lv), xlim_ov = x$xlim, ylim_ov = x$ylim)
      }
      if (!is.null(x$labels$title)) mtext(x$labels$title, outer = TRUE, cex = 1.15, font = 2, col = x$theme$text_col)
    } else {
      .pb_gg_render_panel(x, x$data, panel_title = x$labels$title, xlim_ov = x$xlim, ylim_ov = x$ylim)
    }
    invisible(x)
  }

  plot.pb_gg <- print.pb_gg
  registerS3method("+", "pb_gg", \`+.pb_gg\`, envir = .GlobalEnv)
  registerS3method("print", "pb_gg", print.pb_gg, envir = .GlobalEnv)
  registerS3method("plot", "pb_gg", plot.pb_gg, envir = .GlobalEnv)

  library <- function(package, help, pos = 2, lib.loc = NULL, character.only = FALSE, ...) {
    pkg_name <- if (character.only) as.character(package) else as.character(substitute(package))
    if (identical(pkg_name, "ggplot2")) {
      if (!("pbrain:ggplot2" %in% search())) attach(.pb_gg_env, name = "pbrain:ggplot2", warn.conflicts = FALSE)
      return(invisible(search()))
    }
    do.call(.pb_orig_library, list(package = pkg_name, character.only = TRUE, lib.loc = lib.loc, ...))
  }

  require <- function(package, lib.loc = NULL, quietly = FALSE, warn.conflicts = TRUE, character.only = FALSE, ...) {
    pkg_name <- if (character.only) as.character(package) else as.character(substitute(package))
    if (identical(pkg_name, "ggplot2")) {
      if (!("pbrain:ggplot2" %in% search())) attach(.pb_gg_env, name = "pbrain:ggplot2", warn.conflicts = FALSE)
      return(invisible(TRUE))
    }
    do.call(.pb_orig_require, list(package = pkg_name, character.only = TRUE, lib.loc = lib.loc, quietly = quietly, warn.conflicts = warn.conflicts, ...))
  }

  if (!("pbrain:ggplot2" %in% search())) attach(.pb_gg_env, name = "pbrain:ggplot2", warn.conflicts = FALSE)
} else {
  suppressPackageStartupMessages(library(ggplot2))
}
`;

  // Pure-R Structured Plot-Data Collector -> Browser-Side Plotly JSON
  // Zero dependency on PNG, SVG, JPEG, X11, Cairo, Ghostscript, jsonlite, or base64enc.
  const R_STRUCTURED_PLOT_CAPTURE_CODE = `
.pb_json_esc <- function(s) {
  s <- as.character(s)
  if (length(s) == 0L || is.na(s[1L])) return("null")
  s <- s[1L]
  s <- gsub("\\\\", "\\\\\\\\", s, fixed = TRUE)
  s <- gsub('"', '\\\\"', s, fixed = TRUE)
  s <- gsub("\\r", "\\\\r", s, fixed = TRUE)
  s <- gsub("\\n", "\\\\n", s, fixed = TRUE)
  s <- gsub("\\t", "\\\\t", s, fixed = TRUE)
  s <- gsub("[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f]", "", s, perl = TRUE)
  paste0('"', s, '"')
}
.pb_scalar <- function(v) structure(v, class = "pb_json_scalar")
.pb_to_json <- function(x) {
  if (is.null(x)) return("null")
  if (inherits(x, "pb_json_raw")) return(as.character(x)[1L])
  if (inherits(x, "pb_json_scalar")) {
    v <- unclass(x)
    if (length(v) == 0L || is.na(v[1L])) return("null")
    v1 <- v[1L]
    if (is.logical(v1)) return(if (isTRUE(v1)) "true" else "false")
    if (is.numeric(v1)) return(if (is.finite(v1)) format(round(as.numeric(v1), 6), scientific = FALSE, trim = TRUE) else "null")
    return(.pb_json_esc(v1))
  }
  if (is.matrix(x)) {
    nr <- nrow(x); nc <- ncol(x)
    if (nr == 0L) return("[]")
    rows <- vapply(seq_len(nr), function(ri) {
      if (nc == 0L) return("[]")
      .pb_to_json(as.vector(x[ri, ]))
    }, character(1L))
    return(paste0("[", paste(rows, collapse = ","), "]"))
  }
  if (is.list(x)) {
    n <- length(x)
    if (n == 0L) return(if (!is.null(names(x))) "{}" else "[]")
    nms <- names(x)
    if (!is.null(nms)) {
      parts <- vapply(seq_len(n), function(i) {
        paste0(.pb_json_esc(nms[i]), ":", .pb_to_json(x[[i]]))
      }, character(1L))
      return(paste0("{", paste(parts, collapse = ","), "}"))
    }
    parts <- vapply(seq_len(n), function(i) .pb_to_json(x[[i]]), character(1L))
    return(paste0("[", paste(parts, collapse = ","), "]"))
  }
  n <- length(x)
  if (n == 0L) return("[]")
  if (is.logical(x)) {
    vals <- vapply(x, function(v) if (is.na(v)) "null" else if (isTRUE(v)) "true" else "false", character(1L))
    return(paste0("[", paste(vals, collapse = ","), "]"))
  }
  if (is.numeric(x) || is.integer(x)) {
    vals <- vapply(as.numeric(x), function(v) if (is.finite(v)) format(round(v, 6), scientific = FALSE, trim = TRUE) else "null", character(1L))
    return(paste0("[", paste(vals, collapse = ","), "]"))
  }
  vals <- vapply(as.character(x), .pb_json_esc, character(1L))
  paste0("[", paste(vals, collapse = ","), "]")
}
.pb_norm_col <- function(cl, fallback = "#2563EB") {
  if (is.null(cl) || length(cl) == 0L) return(fallback)
  out <- vapply(seq_along(cl), function(i) {
    v <- cl[[i]]
    if (is.na(v)) return(fallback)
    if (is.numeric(v) || is.integer(v)) {
      pal <- tryCatch(grDevices::palette(), error = function(e) c("#0F172A","#DC2626","#16A34A","#2563EB","#0891B2","#C026D3","#CA8A04","#64748B"))
      idx <- ((as.integer(v) - 1L) %% length(pal)) + 1L
      v <- pal[idx]
    }
    vs <- trimws(as.character(v))
    if (!nzchar(vs) || identical(tolower(vs), "transparent")) return("rgba(0,0,0,0)")
    rgba <- tryCatch(as.numeric(grDevices::col2rgb(vs, alpha = TRUE)[, 1L]), error = function(e) NULL)
    if (is.null(rgba)) return(fallback)
    if (rgba[4L] >= 254) sprintf("#%02X%02X%02X", as.integer(rgba[1L]), as.integer(rgba[2L]), as.integer(rgba[3L]))
    else sprintf("rgba(%d,%d,%d,%.3f)", as.integer(rgba[1L]), as.integer(rgba[2L]), as.integer(rgba[3L]), rgba[4L] / 255)
  }, character(1L))
  out
}
.pb_norm_col1 <- function(cl, fallback = "#2563EB") {
  if (is.null(cl) || length(cl) == 0L) return(fallback)
  .pb_norm_col(cl[1L], fallback)[1L]
}
.pb_lty_to_dash <- function(lty) {
  if (is.null(lty) || length(lty) == 0L || is.na(lty[1L])) return("solid")
  v <- lty[1L]
  if (is.character(v)) {
    return(switch(tolower(v), dashed = "dash", dotted = "dot", dotdash = "dashdot", longdash = "longdash", twodash = "longdashdot", "solid"))
  }
  switch(as.character(as.integer(v)), "2" = "dash", "3" = "dot", "4" = "dashdot", "5" = "longdash", "6" = "longdashdot", "solid")
}
.pb_mk_colorscale <- function(cols) {
  if (is.null(cols) || length(cols) < 2L) {
    cols <- c("#2563EB", "#F8FAFC", "#DC2626")
  }
  hexes <- .pb_norm_col(cols, "#2563EB")
  n <- length(hexes)
  if (n > 17L) {
    idx <- unique(as.integer(round(seq(1, n, length.out = 17))))
    hexes <- hexes[idx]
    n <- length(hexes)
  }
  lapply(seq_len(n), function(i) list(.pb_scalar((i - 1) / max(1, n - 1)), .pb_scalar(hexes[i])))
}
.pb_figs <- list()
.pb_fig_active <- 0L
.pb_in_multipanel <- FALSE
.pb_fig_bg <- "#FFFFFF"
.pb_fig_has_grid <- FALSE
.pb_new_fig <- function(title = "", xlab = "", ylab = "", traces = list(), layout_extra = list(), meta = list()) {
  if (length(.pb_figs) >= ${MAX_CAPTURED_PLOTLY_CHARTS}L) return(invisible(.pb_fig_active))
  ttl <- if (!is.null(title) && length(title) > 0L && !is.na(title[1L])) as.character(title[1L]) else ""
  xl <- if (!is.null(xlab) && length(xlab) > 0L && !is.na(xlab[1L])) as.character(xlab[1L]) else ""
  yl <- if (!is.null(ylab) && length(ylab) > 0L && !is.na(ylab[1L])) as.character(ylab[1L]) else ""
  lay <- list(
    title = list(text = .pb_scalar(ttl)),
    xaxis = list(title = list(text = .pb_scalar(xl)), showgrid = .pb_scalar(TRUE), gridcolor = .pb_scalar("#E2E8F0")),
    yaxis = list(title = list(text = .pb_scalar(yl)), showgrid = .pb_scalar(TRUE), gridcolor = .pb_scalar("#E2E8F0")),
    paper_bgcolor = .pb_scalar(.pb_fig_bg),
    plot_bgcolor = .pb_scalar("#FFFFFF"),
    font = list(color = .pb_scalar("#0F172A")),
    showlegend = .pb_scalar(FALSE)
  )
  for (nm in names(layout_extra)) {
    if (is.list(layout_extra[[nm]]) && is.list(lay[[nm]])) {
      for (snm in names(layout_extra[[nm]])) lay[[nm]][[snm]] <- layout_extra[[nm]][[snm]]
    } else {
      lay[[nm]] <- layout_extra[[nm]]
    }
  }
  idx <- length(.pb_figs) + 1L
  .pb_figs[[idx]] <<- list(title = ttl, data = traces, layout = lay, meta = meta)
  .pb_fig_active <<- idx
  if (nzchar(ttl)) .pb_push_title(ttl)
  invisible(idx)
}
.pb_add_trace <- function(tr) {
  if (.pb_fig_active < 1L || .pb_fig_active > length(.pb_figs)) return(invisible(FALSE))
  f <- .pb_figs[[.pb_fig_active]]
  f$data[[length(f$data) + 1L]] <- tr
  .pb_figs[[.pb_fig_active]] <<- f
  invisible(TRUE)
}
.pb_append_annotations <- function(x, y, labels, col = "#0F172A") {
  if (.pb_fig_active < 1L || .pb_fig_active > length(.pb_figs)) return(invisible(FALSE))
  f <- .pb_figs[[.pb_fig_active]]
  anns <- if (is.list(f$layout$annotations)) f$layout$annotations else list()
  n <- max(length(x), length(y), length(labels))
  if (n == 0L) return(invisible(FALSE))
  xr <- rep(as.numeric(x), length.out = n)
  yr <- rep(as.numeric(y), length.out = n)
  lr <- rep(as.character(labels), length.out = n)
  cr <- rep(.pb_norm_col(col, "#0F172A"), length.out = n)
  for (i in seq_len(n)) {
    if (!is.finite(xr[i]) || !is.finite(yr[i]) || is.na(lr[i])) next
    if (length(anns) >= 120L) break
    anns[[length(anns) + 1L]] <- list(
      x = .pb_scalar(xr[i]), y = .pb_scalar(yr[i]), text = .pb_scalar(lr[i]),
      showarrow = .pb_scalar(FALSE),
      font = list(color = .pb_scalar(cr[i]), size = .pb_scalar(11))
    )
  }
  f$layout$annotations <- anns
  .pb_figs[[.pb_fig_active]] <<- f
  invisible(TRUE)
}
.pb_is_struct_active <- function() isTRUE(.pb_no_native_gfx) && !isTRUE(.pb_in_multipanel)
.pb_cap_xy <- function(x, y, max_pts = 1500L) {
  n <- min(length(x), length(y))
  if (n <= max_pts) return(list(x = x[seq_len(n)], y = y[seq_len(n)]))
  idx <- unique(as.integer(round(seq(1, n, length.out = max_pts))))
  list(x = x[idx], y = y[idx])
}
.pb_gg_to_plotly <- function(p) {
  th <- p$theme
  layers <- p$layers
  if (is.null(layers) || length(layers) == 0L) return(NULL)
  ttl <- p$labels$title %||% ""
  xl <- p$labels$x %||% ""
  yl <- p$labels$y %||% ""
  is_dark <- identical(th$name, "dark")
  paper_bg <- th$plot_bg %||% "#FFFFFF"
  plot_bg <- th$panel_bg %||% "#FFFFFF"
  txt_col <- th$text_col %||% "#0F172A"
  grid_col <- if (!is.null(th$grid_col) && !is.na(th$grid_col)) th$grid_col else "#E2E8F0"

  # Handle facet_wrap / facet_grid cleanly as side-by-side Plotly subplots
  if (!is.null(p$facet) && length(p$facet$vars) > 0L && !is.null(p$data)) {
    fvar <- p$facet$vars[1L]
    if (fvar %in% names(p$data)) {
      lvls <- levels(factor(p$data[[fvar]]))
      n_pan <- length(lvls)
      if (n_pan >= 1L && n_pan <= 6L) {
        nc <- min(n_pan, as.integer(p$facet$ncol %||% ceiling(sqrt(n_pan))))
        nr <- as.integer(p$facet$nrow %||% ceiling(n_pan / nc))
        traces <- list()
        lay_extra <- list(
          paper_bgcolor = .pb_scalar(paper_bg), plot_bgcolor = .pb_scalar(plot_bg),
          font = list(color = .pb_scalar(txt_col)), showlegend = .pb_scalar(TRUE)
        )
        anns <- list()
        gap_x <- if (nc > 1L) 0.06 else 0
        gap_y <- if (nr > 1L) 0.14 else 0
        w_pan <- (1 - gap_x * (nc - 1L)) / nc
        h_pan <- (1 - gap_y * (nr - 1L)) / nr
        for (pi in seq_along(lvls)) {
          lv <- lvls[pi]
          sub_df <- p$data[as.character(p$data[[fvar]]) == lv, , drop = FALSE]
          c_i <- ((pi - 1L) %% nc) + 1L
          r_i <- floor((pi - 1L) / nc) + 1L
          x0 <- (c_i - 1L) * (w_pan + gap_x); x1 <- x0 + w_pan
          y1 <- 1 - (r_i - 1L) * (h_pan + gap_y); y0 <- y1 - h_pan
          ax_suf <- if (pi == 1L) "" else as.character(pi)
          x_ref <- if (pi == 1L) "x" else paste0("x", pi)
          y_ref <- if (pi == 1L) "y" else paste0("y", pi)
          lay_extra[[paste0("xaxis", ax_suf)]] <- list(
            domain = c(round(x0, 4), round(x1, 4)), anchor = .pb_scalar(y_ref),
            title = list(text = .pb_scalar(xl)), showgrid = .pb_scalar(isTRUE(th$show_grid)), gridcolor = .pb_scalar(grid_col)
          )
          lay_extra[[paste0("yaxis", ax_suf)]] <- list(
            domain = c(round(y0, 4), round(y1, 4)), anchor = .pb_scalar(x_ref),
            title = list(text = .pb_scalar(if (c_i == 1L) yl else "")), showgrid = .pb_scalar(isTRUE(th$show_grid)), gridcolor = .pb_scalar(grid_col)
          )
          anns[[length(anns) + 1L]] <- list(
            text = .pb_scalar(paste0(fvar, ": ", lv)),
            x = .pb_scalar((x0 + x1) / 2), y = .pb_scalar(min(1.02, y1 + 0.02)),
            xref = .pb_scalar("paper"), yref = .pb_scalar("paper"),
            showarrow = .pb_scalar(FALSE), font = list(color = .pb_scalar(txt_col), size = .pb_scalar(11))
          )
          for (ly in layers) {
            dfl <- if (!is.null(ly$data)) ly$data else sub_df
            mpl <- .pb_gg_merge_mapping(p$mapping, ly$mapping)
            ael <- if (!is.null(dfl)) .pb_gg_eval_aes(mpl, dfl) else list()
            xv <- ael$x; yv <- ael$y
            if (is.null(xv) && is.null(yv)) next
            col_use <- .pb_gg_assign_colors(rep(lv, max(1L, length(xv))), p$scales$color_manual %||% p$scales$fill_manual, p$scales$color_brewer)$palette[1L]
            if (ly$geom == "point") {
              traces[[length(traces) + 1L]] <- list(
                type = .pb_scalar("scatter"), mode = .pb_scalar("markers"),
                x = as.numeric(xv), y = as.numeric(yv),
                xaxis = .pb_scalar(x_ref), yaxis = .pb_scalar(y_ref),
                name = .pb_scalar(paste0(fvar, ": ", lv)),
                marker = list(color = .pb_scalar(ly$params$color %||% col_use), size = .pb_scalar(max(6, (ly$params$size %||% 2.5) * 3)))
              )
            } else if (ly$geom == "line") {
              ord <- order(as.numeric(xv))
              traces[[length(traces) + 1L]] <- list(
                type = .pb_scalar("scatter"), mode = .pb_scalar("lines"),
                x = as.numeric(xv)[ord], y = as.numeric(yv)[ord],
                xaxis = .pb_scalar(x_ref), yaxis = .pb_scalar(y_ref),
                name = .pb_scalar(paste0(fvar, ": ", lv)),
                line = list(color = .pb_scalar(ly$params$color %||% col_use), width = .pb_scalar(2.4))
              )
            } else if (ly$geom == "smooth") {
              ok <- is.finite(as.numeric(xv)) & is.finite(as.numeric(yv))
              if (sum(ok) >= 2L) {
                xs <- as.numeric(xv)[ok]; ys <- as.numeric(yv)[ok]
                fit <- stats::lm(ys ~ xs); xseq <- seq(min(xs), max(xs), length.out = 40)
                traces[[length(traces) + 1L]] <- list(
                  type = .pb_scalar("scatter"), mode = .pb_scalar("lines"),
                  x = xseq, y = stats::coef(fit)[1L] + stats::coef(fit)[2L] * xseq,
                  xaxis = .pb_scalar(x_ref), yaxis = .pb_scalar(y_ref),
                  name = .pb_scalar(paste0("Trend (", lv, ")")),
                  showlegend = .pb_scalar(FALSE),
                  line = list(color = .pb_scalar(ly$params$color %||% col_use), width = .pb_scalar(2.2), dash = .pb_scalar("dash"))
                )
              }
            }
          }
        }
        lay_extra$annotations <- anns
        return(list(title = ttl, data = traces, layout = lay_extra))
      }
    }
  }

  first_ly <- layers[[1L]]
  df0 <- if (!is.null(first_ly$data)) first_ly$data else p$data
  if (is.null(df0)) df0 <- data.frame(row.names = 1L)
  map0 <- .pb_gg_merge_mapping(p$mapping, first_ly$mapping)
  aes0 <- .pb_gg_eval_aes(map0, df0)
  if (!nzchar(xl)) xl <- .pb_gg_aes_label(map0, "x") %||% ""
  if (!nzchar(yl)) yl <- .pb_gg_aes_label(map0, "y") %||% ""
  traces <- list()
  show_leg <- FALSE
  lay_extra <- list(
    paper_bgcolor = .pb_scalar(paper_bg), plot_bgcolor = .pb_scalar(plot_bg),
    font = list(color = .pb_scalar(txt_col)),
    xaxis = list(title = list(text = .pb_scalar(if (isTRUE(p$coord_flip)) yl else xl)), showgrid = .pb_scalar(isTRUE(th$show_grid)), gridcolor = .pb_scalar(grid_col)),
    yaxis = list(title = list(text = .pb_scalar(if (isTRUE(p$coord_flip)) xl else yl)), showgrid = .pb_scalar(isTRUE(th$show_grid)), gridcolor = .pb_scalar(grid_col))
  )
  if (!is.null(p$xlim) && length(p$xlim) == 2L) lay_extra$xaxis$range <- as.numeric(p$xlim)
  if (!is.null(p$ylim) && length(p$ylim) == 2L) lay_extra$yaxis$range <- as.numeric(p$ylim)

  g0 <- first_ly$geom
  if (g0 %in% c("bar", "col")) {
    xv <- aes0$x; fill_key <- aes0$fill
    if (g0 == "col" || identical(first_ly$params$stat, "identity")) {
      yv <- as.numeric(aes0$y)
      if (!is.null(fill_key) && !identical(as.character(fill_key), as.character(xv))) {
        tab <- tapply(yv, list(factor(fill_key), factor(xv)), sum, default = 0)
        pal <- .pb_gg_assign_colors(rownames(tab), p$scales$fill_manual, p$scales$fill_brewer)$palette
        lay_extra$barmode <- .pb_scalar(if (identical(first_ly$params$position, "dodge")) "group" else "stack")
        show_leg <- TRUE
        for (ri in seq_len(nrow(tab))) {
          tr <- list(type = .pb_scalar("bar"), name = .pb_scalar(rownames(tab)[ri]), marker = list(color = .pb_scalar(pal[ri])))
          if (isTRUE(p$coord_flip)) { tr$y <- colnames(tab); tr$x <- as.numeric(tab[ri, ]); tr$orientation <- .pb_scalar("h") }
          else { tr$x <- colnames(tab); tr$y <- as.numeric(tab[ri, ]) }
          traces[[length(traces) + 1L]] <- tr
        }
      } else {
        agg <- stats::aggregate(yv ~ factor(xv, levels = unique(as.character(xv))), FUN = sum)
        bcols <- if (!is.null(fill_key)) .pb_gg_assign_colors(agg[[1L]], p$scales$fill_manual, p$scales$fill_brewer)$cols else rep(first_ly$params$fill %||% "#2563EB", nrow(agg))
        tr <- list(type = .pb_scalar("bar"), name = .pb_scalar(ttl), marker = list(color = .pb_norm_col(bcols)))
        if (isTRUE(p$coord_flip)) { tr$y <- as.character(agg[[1L]]); tr$x <- as.numeric(agg[[2L]]); tr$orientation <- .pb_scalar("h") }
        else { tr$x <- as.character(agg[[1L]]); tr$y <- as.numeric(agg[[2L]]) }
        traces[[1L]] <- tr
      }
    } else {
      tab <- table(factor(xv))
      bcols <- if (!is.null(fill_key)) .pb_gg_assign_colors(names(tab), p$scales$fill_manual, p$scales$fill_brewer)$cols else rep(first_ly$params$fill %||% "#2563EB", length(tab))
      tr <- list(type = .pb_scalar("bar"), marker = list(color = .pb_norm_col(bcols)))
      if (isTRUE(p$coord_flip)) { tr$y <- names(tab); tr$x <- as.numeric(tab); tr$orientation <- .pb_scalar("h") }
      else { tr$x <- names(tab); tr$y <- as.numeric(tab) }
      traces[[1L]] <- tr
    }
    lay_extra$showlegend <- .pb_scalar(show_leg)
    return(list(title = ttl, data = traces, layout = lay_extra))
  }

  if (g0 == "histogram") {
    xv <- as.numeric(aes0$x); xv <- xv[is.finite(xv)]
    bins <- first_ly$params$bins %||% 15L
    bw <- first_ly$params$binwidth
    brks <- if (!is.null(bw) && is.numeric(bw) && bw > 0) seq(floor(min(xv)), ceiling(max(xv)) + bw, by = bw) else bins
    h <- graphics::hist(xv, breaks = brks, plot = FALSE)
    traces[[1L]] <- list(
      type = .pb_scalar("bar"), x = as.numeric(h$mids), y = as.numeric(h$counts),
      width = as.numeric(diff(h$breaks)), name = .pb_scalar("Count"),
      marker = list(color = .pb_scalar(.pb_norm_col1(first_ly$params$fill, "#2563EB")), line = list(color = .pb_scalar("#FFFFFF"), width = .pb_scalar(1)))
    )
    lay_extra$bargap <- .pb_scalar(0)
    if (!nzchar(yl)) lay_extra$yaxis$title$text <- .pb_scalar("Count")
    lay_extra$showlegend <- .pb_scalar(FALSE)
    return(list(title = ttl, data = traces, layout = lay_extra))
  }

  if (g0 == "density") {
    xv <- as.numeric(aes0$x); grp <- aes0$colour %||% aes0$color %||% aes0$fill
    adj <- first_ly$params$adjust %||% 1
    if (!is.null(grp)) {
      lvls <- levels(factor(grp))
      pal <- .pb_gg_assign_colors(lvls, p$scales$color_manual %||% p$scales$fill_manual, p$scales$color_brewer)$palette
      for (i in seq_along(lvls)) {
        sx <- xv[as.character(grp) == lvls[i]]; sx <- sx[is.finite(sx)]
        if (length(sx) >= 2L) {
          d <- stats::density(sx, adjust = adj)
          traces[[length(traces) + 1L]] <- list(
            type = .pb_scalar("scatter"), mode = .pb_scalar("lines"), fill = .pb_scalar("tozeroy"),
            x = as.numeric(d$x), y = as.numeric(d$y), name = .pb_scalar(lvls[i]),
            line = list(color = .pb_scalar(pal[i]), width = .pb_scalar(2.4)),
            fillcolor = .pb_scalar(.pb_norm_col1(grDevices::adjustcolor(pal[i], alpha.f = first_ly$params$alpha %||% 0.3)))
          )
        }
      }
      show_leg <- TRUE
    } else {
      xv <- xv[is.finite(xv)]; d <- stats::density(xv, adjust = adj)
      ccol <- .pb_norm_col1(first_ly$params$color, "#1D4ED8")
      fcol <- .pb_norm_col1(grDevices::adjustcolor(first_ly$params$fill %||% "#2563EB", alpha.f = first_ly$params$alpha %||% 0.35))
      traces[[1L]] <- list(
        type = .pb_scalar("scatter"), mode = .pb_scalar("lines"), fill = .pb_scalar("tozeroy"),
        x = as.numeric(d$x), y = as.numeric(d$y), name = .pb_scalar("Density"),
        line = list(color = .pb_scalar(ccol), width = .pb_scalar(2.4)), fillcolor = .pb_scalar(fcol)
      )
    }
    if (!nzchar(yl)) lay_extra$yaxis$title$text <- .pb_scalar("Density")
    lay_extra$showlegend <- .pb_scalar(show_leg)
    return(list(title = ttl, data = traces, layout = lay_extra))
  }

  if (g0 == "boxplot") {
    yv <- as.numeric(aes0$y %||% aes0$x)
    gx <- if (!is.null(aes0$y) && !is.null(aes0$x)) factor(aes0$x) else NULL
    if (!is.null(gx)) {
      lvls <- levels(gx)
      pal <- .pb_gg_assign_colors(lvls, p$scales$fill_manual, p$scales$fill_brewer)$palette
      for (i in seq_along(lvls)) {
        sy <- yv[as.character(gx) == lvls[i]]; sy <- sy[is.finite(sy)]
        bp <- graphics::boxplot(sy, plot = FALSE)
        st <- bp$stats[, 1L]
        tr <- list(
          type = .pb_scalar("box"), name = .pb_scalar(lvls[i]),
          lowerfence = c(st[1L]), q1 = c(st[2L]), median = c(st[3L]), q3 = c(st[4L]), upperfence = c(st[5L]),
          marker = list(color = .pb_scalar(pal[i]))
        )
        if (isTRUE(p$coord_flip)) { tr$y <- c(lvls[i]); tr$orientation <- .pb_scalar("h") } else { tr$x <- c(lvls[i]) }
        traces[[length(traces) + 1L]] <- tr
      }
      show_leg <- TRUE
    } else {
      bp <- graphics::boxplot(yv[is.finite(yv)], plot = FALSE)
      st <- bp$stats[, 1L]
      traces[[1L]] <- list(
        type = .pb_scalar("box"), name = .pb_scalar(if (nzchar(yl)) yl else "Values"),
        x = c(if (nzchar(xl)) xl else "Distribution"),
        lowerfence = c(st[1L]), q1 = c(st[2L]), median = c(st[3L]), q3 = c(st[4L]), upperfence = c(st[5L]),
        marker = list(color = .pb_scalar(.pb_norm_col1(first_ly$params$fill, "#60A5FA")))
      )
    }
    lay_extra$showlegend <- .pb_scalar(show_leg)
    return(list(title = ttl, data = traces, layout = lay_extra))
  }

  for (ly in layers) {
    dfl <- if (!is.null(ly$data)) ly$data else p$data
    mpl <- .pb_gg_merge_mapping(p$mapping, ly$mapping)
    ael <- if (!is.null(dfl)) .pb_gg_eval_aes(mpl, dfl) else list()
    xv <- ael$x; yv <- ael$y
    ck <- ael$colour %||% ael$color %||% ael$fill
    if (ly$geom == "point" && !is.null(xv) && !is.null(yv)) {
      if (!is.null(ck)) {
        lvls <- levels(factor(ck))
        pal <- .pb_gg_assign_colors(lvls, p$scales$color_manual %||% p$scales$fill_manual, p$scales$color_brewer)$palette
        for (i in seq_along(lvls)) {
          sel <- as.character(ck) == lvls[i]
          traces[[length(traces) + 1L]] <- list(
            type = .pb_scalar("scatter"), mode = .pb_scalar("markers"),
            x = if (is.numeric(xv)) as.numeric(xv[sel]) else as.character(xv[sel]),
            y = as.numeric(yv[sel]), name = .pb_scalar(lvls[i]),
            marker = list(color = .pb_scalar(pal[i]), size = .pb_scalar(max(6, (ly$params$size %||% 2.5) * 3)))
          )
        }
        show_leg <- TRUE
      } else {
        traces[[length(traces) + 1L]] <- list(
          type = .pb_scalar("scatter"), mode = .pb_scalar("markers"),
          x = if (is.numeric(xv)) as.numeric(xv) else as.character(xv),
          y = as.numeric(yv), name = .pb_scalar("Points"),
          marker = list(color = .pb_scalar(.pb_norm_col1(ly$params$color, "#2563EB")), size = .pb_scalar(max(6, (ly$params$size %||% 2.5) * 3)))
        )
      }
    } else if (ly$geom == "line" && !is.null(xv) && !is.null(yv)) {
      grp <- ael$group %||% ck
      if (!is.null(grp)) {
        lvls <- levels(factor(grp))
        pal <- .pb_gg_assign_colors(lvls, p$scales$color_manual, p$scales$color_brewer)$palette
        for (i in seq_along(lvls)) {
          sel <- which(as.character(grp) == lvls[i]); ord <- sel[order(as.numeric(xv[sel]))]
          traces[[length(traces) + 1L]] <- list(
            type = .pb_scalar("scatter"), mode = .pb_scalar("lines"),
            x = if (is.numeric(xv)) as.numeric(xv[ord]) else as.character(xv[ord]),
            y = as.numeric(yv[ord]), name = .pb_scalar(lvls[i]),
            line = list(color = .pb_scalar(pal[i]), width = .pb_scalar(2.4), dash = .pb_scalar(.pb_lty_to_dash(ly$params$linetype)))
          )
        }
        show_leg <- TRUE
      } else {
        ord <- order(if (is.numeric(xv)) as.numeric(xv) else seq_along(xv))
        traces[[length(traces) + 1L]] <- list(
          type = .pb_scalar("scatter"), mode = .pb_scalar("lines"),
          x = if (is.numeric(xv)) as.numeric(xv[ord]) else as.character(xv[ord]),
          y = as.numeric(yv[ord]), name = .pb_scalar("Line"),
          line = list(color = .pb_scalar(.pb_norm_col1(ly$params$color, "#2563EB")), width = .pb_scalar(2.4), dash = .pb_scalar(.pb_lty_to_dash(ly$params$linetype)))
        )
      }
    } else if (ly$geom == "area" && !is.null(xv) && !is.null(yv)) {
      ord <- order(as.numeric(xv))
      fcol <- .pb_norm_col1(ly$params$fill, "#2563EB")
      traces[[length(traces) + 1L]] <- list(
        type = .pb_scalar("scatter"), mode = .pb_scalar("lines"), fill = .pb_scalar("tozeroy"),
        x = as.numeric(xv[ord]), y = as.numeric(yv[ord]), name = .pb_scalar("Area"),
        line = list(color = .pb_scalar(.pb_norm_col1(ly$params$color, fcol)), width = .pb_scalar(2)),
        fillcolor = .pb_scalar(.pb_norm_col1(grDevices::adjustcolor(fcol, alpha.f = ly$params$alpha %||% 0.35)))
      )
    } else if (ly$geom == "smooth" && !is.null(xv) && !is.null(yv)) {
      ok <- is.finite(as.numeric(xv)) & is.finite(as.numeric(yv))
      if (sum(ok) >= 2L) {
        xs <- as.numeric(xv)[ok]; ys <- as.numeric(yv)[ok]
        fit <- stats::lm(ys ~ xs); xseq <- seq(min(xs), max(xs), length.out = 50)
        traces[[length(traces) + 1L]] <- list(
          type = .pb_scalar("scatter"), mode = .pb_scalar("lines"),
          x = xseq, y = stats::coef(fit)[1L] + stats::coef(fit)[2L] * xseq,
          name = .pb_scalar("Trend (LM)"),
          line = list(color = .pb_scalar(.pb_norm_col1(ly$params$color, "#DC2626")), width = .pb_scalar(2.4))
        )
        show_leg <- TRUE
      }
    }
  }
  if (!length(traces)) return(NULL)
  lay_extra$showlegend <- .pb_scalar(show_leg)
  list(title = ttl, data = traces, layout = lay_extra)
}
`;

  function prepareRSourceForExecution(code) {
    if (!usesRPlotting(code)) return code;
    const userCodeBase64 = utf8ToBase64(code);
    const includeGgplotCompat = usesGgplot2(code);
    const lines = [
      'suppressWarnings(try({ if (isTRUE(capabilities("cairo"))) options(bitmapType = "cairo") }, silent = TRUE))',
      "options(warn = 1)",
      '.pb_b64_chars <- c(LETTERS, letters, as.character(0:9), "+", "/")',
      ".pb_b64_decode <- function(s) {",
      '  s <- gsub("[^A-Za-z0-9+/=]", "", as.character(s)[1L])',
      '  n <- nchar(s, type = "bytes")',
      "  if (n == 0L || (n %% 4L) != 0L) return(raw(0))",
      "  pad <- 0L",
      '  if (n >= 1L && substr(s, n, n) == "=") pad <- pad + 1L',
      '  if (n >= 2L && substr(s, n - 1L, n - 1L) == "=") pad <- pad + 1L',
      '  idx <- match(strsplit(s, "", fixed = TRUE)[[1L]], .pb_b64_chars) - 1L',
      "  idx[is.na(idx)] <- 0L",
      "  m <- matrix(as.integer(idx), nrow = 4L)",
      "  b1 <- bitwOr(bitwShiftL(m[1L, ], 2L), bitwShiftR(m[2L, ], 4L))",
      "  b2 <- bitwOr(bitwShiftL(bitwAnd(m[2L, ], 15L), 4L), bitwShiftR(m[3L, ], 2L))",
      "  b3 <- bitwOr(bitwShiftL(bitwAnd(m[3L, ], 3L), 6L), m[4L, ])",
      "  out <- as.raw(as.vector(rbind(b1, b2, b3)))",
      "  if (pad > 0L) out <- out[seq_len(length(out) - pad)]",
      "  out",
      "}",
      ".pb_b64_encode <- function(r) {",
      "  r <- as.raw(r)",
      "  n <- length(r)",
      '  if (n == 0L) return("")',
      "  vals <- as.integer(r)",
      "  rem <- n %% 3L",
      "  pad <- if (rem == 0L) 0L else 3L - rem",
      "  if (pad > 0L) vals <- c(vals, rep(0L, pad))",
      "  m <- matrix(vals, nrow = 3L)",
      "  i1 <- bitwShiftR(m[1L, ], 2L)",
      "  i2 <- bitwOr(bitwShiftL(bitwAnd(m[1L, ], 3L), 4L), bitwShiftR(m[2L, ], 4L))",
      "  i3 <- bitwOr(bitwShiftL(bitwAnd(m[2L, ], 15L), 2L), bitwShiftR(m[3L, ], 6L))",
      "  i4 <- bitwAnd(m[3L, ], 63L)",
      "  enc <- .pb_b64_chars[as.vector(rbind(i1, i2, i3, i4)) + 1L]",
      '  if (pad > 0L) { len_e <- length(enc); enc[(len_e - pad + 1L):len_e] <- "=" }',
      '  paste0(enc, collapse = "")',
      "}",
      ".pb_svg_fallback_seq <- 0L",
      ".pb_jpg_fallback_seq <- 0L",
      ".pb_ps_fallback_seq <- 0L",
      ".pb_ps_active <- FALSE",
      ".pb_has_cairo <- isTRUE(capabilities('cairo'))",
      ".pb_has_png <- isTRUE(capabilities('png'))",
      ".pb_has_jpeg <- isTRUE(capabilities('jpeg'))",
      ".pb_has_gs <- nzchar(Sys.which('gs'))",
      ".pb_no_native_gfx <- !(.pb_has_cairo || .pb_has_png || .pb_has_jpeg || .pb_has_gs)",
      ".pb_preferred_dev <- NULL",
      ".pb_ps_failed <- FALSE",
      ".pb_flatten_hex_alpha <- function(cols, bg = '#FFFFFF') {",
      "  if (is.null(cols) || length(cols) == 0L) return(cols)",
      "  bg_rgb <- tryCatch(as.numeric(grDevices::col2rgb(bg)[, 1L]) / 255, error = function(e) c(1, 1, 1))",
      "  vapply(cols, function(cl) {",
      "    if (is.na(cl)) return(NA_character_)",
      '    if (identical(as.character(cl), "transparent")) return("transparent")',
      "    rgba <- tryCatch(as.numeric(grDevices::col2rgb(cl, alpha = TRUE)[, 1L]) / 255, error = function(e) NULL)",
      "    if (is.null(rgba) || rgba[4L] >= 0.999) return(as.character(cl))",
      "    a <- max(0, min(1, rgba[4L]))",
      '    if (a <= 0.001) return("transparent")',
      "    r <- as.integer(round((rgba[1L] * a + bg_rgb[1L] * (1 - a)) * 255))",
      "    g <- as.integer(round((rgba[2L] * a + bg_rgb[2L] * (1 - a)) * 255))",
      "    b <- as.integer(round((rgba[3L] * a + bg_rgb[3L] * (1 - a)) * 255))",
      '    sprintf("#%02X%02X%02X", max(0L, min(255L, r)), max(0L, min(255L, g)), max(0L, min(255L, b)))',
      "  }, character(1L), USE.NAMES = FALSE)",
      "}",
      ".pb_emit_err <- function(msg) {",
      "  safe <- tryCatch(as.character(msg)[[1L]], error = function(e) 'Graphics error')",
      "  if (!nzchar(trimws(safe))) return(invisible(NULL))",
      `  cat(sprintf("${PLOT_ERROR_MARKER_PREFIX}%s\\n", .pb_b64_encode(charToRaw(enc2utf8(safe)))))`,
      "  flush(stdout())",
      "}",
      ".pb_open_png_device <- function(pat, w_px, h_px, dpi = 144) {",
      '  if (!is.null(.pb_preferred_dev)) {',
      '    if (identical(.pb_preferred_dev, "none")) return(invisible(FALSE))',
      '    if (identical(.pb_preferred_dev, "cairo_png")) {',
      '      ok <- tryCatch({ grDevices::png(filename = pat, width = w_px, height = h_px, res = dpi, type = "cairo"); TRUE }, error = function(e) FALSE)',
      '      if (isTRUE(ok)) { .pb_ps_active <<- FALSE; return(invisible(TRUE)) }',
      '    } else if (identical(.pb_preferred_dev, "png")) {',
      '      ok <- tryCatch({ grDevices::png(filename = pat, width = w_px, height = h_px, res = dpi); TRUE }, error = function(e) FALSE)',
      '      if (isTRUE(ok)) { .pb_ps_active <<- FALSE; return(invisible(TRUE)) }',
      '    } else if (identical(.pb_preferred_dev, "ps") && !isTRUE(.pb_ps_failed)) {',
      '      .pb_ps_fallback_seq <<- .pb_ps_fallback_seq + 1L',
      '      ps_pat <- file.path(.pb_plot_dir, sprintf("pb_fallback_%03d_%%03d_%dx%d.eps", .pb_ps_fallback_seq, as.integer(w_px), as.integer(h_px)))',
      '      ok_ps <- tryCatch({ grDevices::postscript(file = ps_pat, width = max(3.5, w_px / dpi), height = max(2.5, h_px / dpi), onefile = FALSE, horizontal = FALSE, paper = "special", colormodel = "srgb", bg = "white", family = "Helvetica"); TRUE }, error = function(e) FALSE)',
      '      if (isTRUE(ok_ps)) { .pb_ps_active <<- TRUE; return(invisible(TRUE)) }',
      '      .pb_ps_failed <<- TRUE; .pb_preferred_dev <<- "none"; return(invisible(FALSE))',
      '    }',
      '  }',
      '  if (isTRUE(.pb_has_cairo)) {',
      '    ok_cairo <- tryCatch({ grDevices::png(filename = pat, width = w_px, height = h_px, res = dpi, type = "cairo"); TRUE }, error = function(e) FALSE)',
      '    if (isTRUE(ok_cairo)) { .pb_preferred_dev <<- "cairo_png"; .pb_ps_active <<- FALSE; return(invisible(TRUE)) }',
      '    .pb_has_cairo <<- FALSE',
      '  }',
      '  if (isTRUE(.pb_has_png)) {',
      '    ok_png <- tryCatch({ grDevices::png(filename = pat, width = w_px, height = h_px, res = dpi); TRUE }, error = function(e) FALSE)',
      '    if (isTRUE(ok_png)) { .pb_preferred_dev <<- "png"; .pb_ps_active <<- FALSE; return(invisible(TRUE)) }',
      '    .pb_has_png <<- FALSE',
      '  }',
      '  if (isTRUE(.pb_has_cairo)) {',
      '    .pb_svg_fallback_seq <<- .pb_svg_fallback_seq + 1L',
      '    svg_pat <- file.path(.pb_plot_dir, sprintf("pb_fallback_%03d_%%03d_%dx%d.svg", .pb_svg_fallback_seq, as.integer(w_px), as.integer(h_px)))',
      '    ok_svg <- tryCatch({ grDevices::svg(filename = svg_pat, width = max(3.5, w_px / dpi), height = max(2.5, h_px / dpi), onefile = FALSE); TRUE }, error = function(e) FALSE)',
      '    if (isTRUE(ok_svg)) { .pb_preferred_dev <<- "cairo_svg"; .pb_ps_active <<- FALSE; return(invisible(TRUE)) }',
      '  }',
      '  if (isTRUE(.pb_has_jpeg)) {',
      '    .pb_jpg_fallback_seq <<- .pb_jpg_fallback_seq + 1L',
      '    jpg_pat <- file.path(.pb_plot_dir, sprintf("pb_fallback_%03d_%%03d_%dx%d.jpg", .pb_jpg_fallback_seq, as.integer(w_px), as.integer(h_px)))',
      '    ok_jpg <- tryCatch({ grDevices::jpeg(filename = jpg_pat, width = w_px, height = h_px, res = dpi, quality = 92); TRUE }, error = function(e) FALSE)',
      '    if (isTRUE(ok_jpg)) { .pb_preferred_dev <<- "jpeg"; .pb_ps_active <<- FALSE; return(invisible(TRUE)) }',
      '    .pb_has_jpeg <<- FALSE',
      '  }',
      '  if (isTRUE(.pb_has_gs)) {',
      '    ok_bmp_gs <- tryCatch({ grDevices::bitmap(file = pat, type = "png16m", width = max(3.5, w_px / dpi), height = max(2.5, h_px / dpi), res = dpi); TRUE }, error = function(e) FALSE)',
      '    if (isTRUE(ok_bmp_gs)) { .pb_preferred_dev <<- "gs"; .pb_ps_active <<- FALSE; return(invisible(TRUE)) }',
      '    .pb_has_gs <<- FALSE',
      '  }',
      '  if (!isTRUE(.pb_ps_failed)) {',
      '    .pb_ps_fallback_seq <<- .pb_ps_fallback_seq + 1L',
      '    ps_pat <- file.path(.pb_plot_dir, sprintf("pb_fallback_%03d_%%03d_%dx%d.eps", .pb_ps_fallback_seq, as.integer(w_px), as.integer(h_px)))',
      '    ok_ps <- tryCatch({',
      '      grDevices::postscript(file = ps_pat, width = max(3.5, w_px / dpi), height = max(2.5, h_px / dpi), onefile = FALSE, horizontal = FALSE, paper = "special", colormodel = "srgb", bg = "white", family = "Helvetica")',
      '      TRUE',
      '    }, error = function(e) FALSE)',
      '    if (isTRUE(ok_ps)) { .pb_preferred_dev <<- "ps"; .pb_ps_active <<- TRUE; return(invisible(TRUE)) }',
      '    .pb_ps_failed <<- TRUE',
      '  }',
      '  .pb_preferred_dev <<- "none"',
      '  .pb_ps_active <<- FALSE',
      '  invisible(FALSE)',
      "}",
      '.pb_plot_dir <- tempfile("pb_r_plots_")',
      "dir.create(.pb_plot_dir, recursive = TRUE, showWarnings = FALSE)",
      "on.exit(try(unlink(.pb_plot_dir, recursive = TRUE, force = TRUE), silent = TRUE), add = TRUE)",
      ".pb_plot_titles <- character(0)",
      ".pb_push_title <- function(t) {",
      "  if (!is.null(t) && length(t) > 0L) {",
      "    s <- trimws(as.character(t[[1L]]))",
      "    if (nzchar(s)) .pb_plot_titles <<- c(.pb_plot_titles, s)",
      "  }",
      "}",
      R_STRUCTURED_PLOT_CAPTURE_CODE,
      '.pb_img_pat <- "\\\\.(png|jpe?g|svg)$"',
      ".pb_wd_imgs_before <- list.files(getwd(), pattern = .pb_img_pat, full.names = TRUE, ignore.case = TRUE)",
      ".pb_tmp_imgs_before <- list.files(tempdir(), pattern = .pb_img_pat, full.names = TRUE, ignore.case = TRUE)",
      ".pb_custom_dev_seq <- 0L",
      ".pb_dev_env <- new.env(parent = emptyenv())",
      ".pb_dev_env$X11 <- function(...) grDevices::dev.new(...)",
      ".pb_dev_env$x11 <- function(...) grDevices::dev.new(...)",
      ".pb_dev_env$windows <- function(...) grDevices::dev.new(...)",
      ".pb_dev_env$quartz <- function(...) grDevices::dev.new(...)",
      ".pb_dev_env$adjustcolor <- function(col, alpha.f = 1, red.f = 1, green.f = 1, blue.f = 1, offset = c(0, 0, 0, 0), transform = diag(c(red.f, green.f, blue.f, alpha.f))) {",
      "  res <- grDevices::adjustcolor(col, alpha.f = alpha.f, red.f = red.f, green.f = green.f, blue.f = blue.f, offset = offset, transform = transform)",
      '  if (isTRUE(.pb_ps_active)) .pb_flatten_hex_alpha(res, bg = tryCatch({ b <- graphics::par("bg"); if (is.null(b) || !length(b) || is.na(b[1L]) || identical(b[1L], "transparent")) "#FFFFFF" else b[1L] }, error = function(e) "#FFFFFF")) else res',
      "}",
      ".pb_dev_env$rgb <- function(...) {",
      "  res <- grDevices::rgb(...)",
      '  if (isTRUE(.pb_ps_active)) .pb_flatten_hex_alpha(res, bg = tryCatch({ b <- graphics::par("bg"); if (is.null(b) || !length(b) || is.na(b[1L]) || identical(b[1L], "transparent")) "#FFFFFF" else b[1L] }, error = function(e) "#FFFFFF")) else res',
      "}",
      '.pb_dev_env$png <- function(filename = "Rplot%03d.png", width = 480, height = 480, units = "px", res = 144, ...) {',
      '  w_px <- if (identical(units, "in")) as.integer(round(width * res)) else as.integer(round(width))',
      '  h_px <- if (identical(units, "in")) as.integer(round(height * res)) else as.integer(round(height))',
      "  w_px <- max(360L, min(2000L, if (is.na(w_px) || w_px <= 0L) 720L else w_px))",
      "  h_px <- max(280L, min(1600L, if (is.na(h_px) || h_px <= 0L) 540L else h_px))",
      "  args <- list(...)",
      '  if (isTRUE(.pb_has_cairo) && is.null(args$type)) {',
      '    ok_c <- tryCatch({ do.call(grDevices::png, c(list(filename = filename, width = width, height = height, units = units, res = res, type = "cairo"), args)); TRUE }, error = function(e) FALSE)',
      "    if (isTRUE(ok_c)) return(invisible(NULL))",
      "  }",
      "  .pb_open_png_device(filename, w_px, h_px, dpi = if (is.na(res)) 144 else res)",
      "}",
      '.pb_dev_env$jpeg <- function(filename = "Rplot%03d.jpg", width = 720, height = 540, units = "px", res = 144, quality = 92, ...) {',
      "  args <- list(...)",
      '  if (isTRUE(.pb_has_jpeg)) {',
      "    ok_j <- tryCatch({ do.call(grDevices::jpeg, c(list(filename = filename, width = width, height = height, units = units, res = res, quality = quality), args)); TRUE }, error = function(e) FALSE)",
      "    if (isTRUE(ok_j)) return(invisible(NULL))",
      "  }",
      '  w_px <- if (identical(units, "in")) as.integer(round(width * res)) else as.integer(round(width))',
      '  h_px <- if (identical(units, "in")) as.integer(round(height * res)) else as.integer(round(height))',
      "  .pb_open_png_device(sub(\"\\\\.jpe?g$\", \".png\", filename, ignore.case = TRUE), max(360L, min(2000L, w_px)), max(280L, min(1600L, h_px)), dpi = if (is.na(res)) 144 else res)",
      "}",
      '.pb_dev_env$svg <- function(filename = "Rplot%03d.svg", width = 7, height = 5, onefile = FALSE, ...) {',
      '  if (isTRUE(.pb_has_cairo)) {',
      "    ok_s <- tryCatch({ grDevices::svg(filename = filename, width = width, height = height, onefile = onefile, ...); TRUE }, error = function(e) FALSE)",
      "    if (isTRUE(ok_s)) return(invisible(NULL))",
      "  }",
      "  w_px <- max(360L, min(2000L, as.integer(round(as.numeric(width) * 144))))",
      "  h_px <- max(280L, min(1600L, as.integer(round(as.numeric(height) * 144))))",
      "  .pb_open_png_device(sub(\"\\\\.svg$\", \".png\", filename, ignore.case = TRUE), w_px, h_px, dpi = 144)",
      "}",
      // Client-side structured capture wrappers (active when native raster/vector libs are missing)
      ".pb_dev_env$par <- function(..., no.readonly = FALSE) {",
      "  args <- list(...)",
      "  if (!is.null(args$bg) && length(args$bg) > 0L && !is.na(args$bg[1L])) .pb_fig_bg <<- .pb_norm_col1(args$bg[1L], '#FFFFFF')",
      "  if (!is.null(args$mfrow) || !is.null(args$mfcol)) {",
      "    mf <- args$mfrow; if (is.null(mf)) mf <- args$mfcol",
      "    was_multi <- isTRUE(.pb_in_multipanel)",
      "    now_multi <- (length(mf) >= 2L && (as.integer(mf[1L]) * as.integer(mf[2L])) > 1L)",
      "    .pb_in_multipanel <<- now_multi",
      "    if (was_multi && !now_multi) { try({ if (grDevices::dev.cur() > 1L) grDevices::dev.off() }, silent = TRUE) }",
      "  }",
      "  if (isTRUE(.pb_is_struct_active()) && grDevices::dev.cur() <= 1L) {",
      "    if (isTRUE(no.readonly)) return(invisible(list(bg = .pb_fig_bg, mar = c(4, 4, 3, 1), mfrow = c(1L, 1L))))",
      "    return(invisible(list(bg = .pb_fig_bg, mar = c(4, 4, 3, 1), mfrow = c(1L, 1L))))",
      "  }",
      "  if (isTRUE(no.readonly)) return(graphics::par(no.readonly = TRUE))",
      "  do.call(graphics::par, args)",
      "}",
      ".pb_dev_env$grid <- function(...) {",
      "  if (isTRUE(.pb_is_struct_active()) && .pb_fig_active >= 1L) {",
      "    f <- .pb_figs[[.pb_fig_active]]",
      "    f$layout$xaxis$showgrid <- .pb_scalar(TRUE)",
      "    f$layout$yaxis$showgrid <- .pb_scalar(TRUE)",
      "    .pb_figs[[.pb_fig_active]] <<- f",
      "    return(invisible(NULL))",
      "  }",
      "  graphics::grid(...)",
      "}",
      ".pb_dev_env$box <- function(...) {",
      "  if (isTRUE(.pb_is_struct_active()) && grDevices::dev.cur() <= 1L) return(invisible(NULL))",
      "  graphics::box(...)",
      "}",
      ".pb_dev_env$legend <- function(...) {",
      "  args <- list(...)",
      "  if (isTRUE(.pb_is_struct_active()) && .pb_fig_active >= 1L) {",
      "    f <- .pb_figs[[.pb_fig_active]]",
      "    lg <- args$legend",
      "    if (!is.null(lg) && length(lg) > 0L) {",
      "      cols <- args$col; if (is.null(cols)) cols <- args$fill",
      "      # Enrich single-trace legends cleanly when labels are provided",
      "      if (length(f$data) > 1L) f$layout$showlegend <- .pb_scalar(TRUE)",
      "    }",
      "    .pb_figs[[.pb_fig_active]] <<- f",
      "    return(invisible(NULL))",
      "  }",
      "  graphics::legend(...)",
      "}",
      ".pb_dev_env$axis <- function(side, at = NULL, labels = TRUE, ...) {",
      "  if (isTRUE(.pb_is_struct_active()) && .pb_fig_active >= 1L) {",
      "    f <- .pb_figs[[.pb_fig_active]]",
      "    ax_nm <- if (identical(as.integer(side), 1L) || identical(as.integer(side), 3L)) 'xaxis' else 'yaxis'",
      "    if (!is.null(at)) {",
      "      f$layout[[ax_nm]]$tickmode <- .pb_scalar('array')",
      "      f$layout[[ax_nm]]$tickvals <- as.numeric(at)",
      "      if (is.character(labels) || is.factor(labels)) f$layout[[ax_nm]]$ticktext <- as.character(labels)",
      "      else if (is.numeric(labels)) f$layout[[ax_nm]]$ticktext <- as.character(labels)",
      "      else f$layout[[ax_nm]]$ticktext <- as.character(at)",
      "    }",
      "    .pb_figs[[.pb_fig_active]] <<- f",
      "    return(invisible(at))",
      "  }",
      "  graphics::axis(side, at = at, labels = labels, ...)",
      "}",
      ".pb_dev_env$text <- function(x, y = NULL, labels = seq_along(x), col = '#0F172A', ...) {",
      "  if (isTRUE(.pb_is_struct_active()) && .pb_fig_active >= 1L) {",
      "    if (is.null(y) && is.list(x)) { y <- x$y; x <- x$x }",
      "    .pb_append_annotations(x, y, labels, col = col)",
      "    return(invisible(NULL))",
      "  }",
      "  graphics::text(x, y = y, labels = labels, col = col, ...)",
      "}",
      ".pb_dev_env$plot <- function(x, y = NULL, type = 'p', main = '', xlab = NULL, ylab = NULL, col = '#2563EB', pch = 19, lty = 1, lwd = 2, xlim = NULL, ylim = NULL, xaxt = 's', yaxt = 's', data = NULL, ...) {",
      "  if (inherits(x, c('pb_gg', 'ggplot', 'gg'))) { return(print(x)) }",
      "  if (!isTRUE(.pb_is_struct_active())) { return(graphics::plot(x, y, type = type, main = main, xlab = xlab, ylab = ylab, col = col, pch = pch, lty = lty, lwd = lwd, xlim = xlim, ylim = ylim, xaxt = xaxt, yaxt = yaxt, ...)) }",
      "  args <- list(...)",
      "  x_name <- tryCatch(deparse(substitute(x))[1L], error = function(e) 'Index')",
      "  y_name <- tryCatch(deparse(substitute(y))[1L], error = function(e) '')",
      "  xl <- if (!is.null(xlab)) as.character(xlab)[1L] else if (is.null(y)) 'Index' else x_name",
      "  yl <- if (!is.null(ylab)) as.character(ylab)[1L] else if (is.null(y)) x_name else y_name",
      "  lay_ex <- list()",
      "  if (!is.null(xlim) && length(xlim) == 2L) lay_ex$xaxis <- list(range = as.numeric(xlim))",
      "  if (!is.null(ylim) && length(ylim) == 2L) lay_ex$yaxis <- list(range = as.numeric(ylim))",
      "  if (inherits(x, 'density')) {",
      "    cp <- .pb_cap_xy(as.numeric(x$x), as.numeric(x$y))",
      "    ccol <- .pb_norm_col1(col, '#2563EB')",
      "    fcol <- .pb_norm_col1(grDevices::adjustcolor(ccol, alpha.f = 0.28))",
      "    tr <- list(type = .pb_scalar('scatter'), mode = .pb_scalar('lines'), fill = .pb_scalar('tozeroy'), x = cp$x, y = cp$y, name = .pb_scalar('Density'), line = list(color = .pb_scalar(ccol), width = .pb_scalar(max(2, lwd))), fillcolor = .pb_scalar(fcol))",
      "    .pb_new_fig(if (nzchar(main)) main else paste('Density of', x_name), if (!is.null(xlab)) xl else 'Value', if (!is.null(ylab)) yl else 'Density', list(tr), lay_ex)",
      "    return(invisible(NULL))",
      "  }",
      "  if (inherits(x, 'ts')) {",
      "    tx <- as.numeric(stats::time(x)); ty <- as.numeric(x)",
      "    cp <- .pb_cap_xy(tx, ty)",
      "    ccol <- .pb_norm_col1(col, '#0284C7')",
      "    tr <- list(type = .pb_scalar('scatter'), mode = .pb_scalar('lines'), x = cp$x, y = cp$y, name = .pb_scalar(x_name), line = list(color = .pb_scalar(ccol), width = .pb_scalar(max(1.8, lwd)), dash = .pb_scalar(.pb_lty_to_dash(lty))))",
      "    .pb_new_fig(main, if (!is.null(xlab)) xl else 'Time', if (!is.null(ylab)) yl else x_name, list(tr), lay_ex)",
      "    return(invisible(NULL))",
      "  }",
      "  if (inherits(x, 'formula')) {",
      "    mf <- stats::model.frame(x, data = if (!is.null(data)) data else parent.frame())",
      "    yv <- as.numeric(mf[[1L]]); xv <- mf[[2L]]",
      "    xl <- if (!is.null(xlab)) as.character(xlab)[1L] else names(mf)[2L]",
      "    yl <- if (!is.null(ylab)) as.character(ylab)[1L] else names(mf)[1L]",
      "    x <- xv; y <- yv",
      "  }",
      "  if (identical(type, 'n')) {",
      "    .pb_new_fig(main, xl, yl, list(), lay_ex)",
      "    return(invisible(NULL))",
      "  }",
      "  if (is.null(y)) {",
      "    yv <- as.numeric(x); xv <- seq_along(yv)",
      "  } else {",
      "    xv <- x; yv <- as.numeric(y)",
      "  }",
      "  is_num_x <- is.numeric(xv) || is.integer(xv)",
      "  xv_out <- if (is_num_x) as.numeric(xv) else as.character(xv)",
      "  cp <- .pb_cap_xy(xv_out, yv)",
      "  cols <- .pb_norm_col(col, '#2563EB')",
      "  if (length(cols) > 1L) cols <- rep(cols, length.out = length(cp$x))",
      "  if (identical(type, 'h')) {",
      "    tr <- list(type = .pb_scalar('bar'), x = cp$x, y = cp$y, name = .pb_scalar(yl), marker = list(color = if (length(cols) > 1L) cols else .pb_scalar(cols[1L])))",
      "    .pb_new_fig(main, xl, yl, list(tr), lay_ex)",
      "    return(invisible(NULL))",
      "  }",
      "  mode_str <- if (type %in% c('l', 's', 'S', 'c')) 'lines' else if (type %in% c('o', 'b')) 'lines+markers' else 'markers'",
      "  tr <- list(type = .pb_scalar('scatter'), mode = .pb_scalar(mode_str), x = cp$x, y = cp$y, name = .pb_scalar(if (nzchar(yl)) yl else 'Series'))",
      "  if (grepl('lines', mode_str)) tr$line <- list(color = .pb_scalar(cols[1L]), width = .pb_scalar(max(1.8, as.numeric(lwd)[1L])), dash = .pb_scalar(.pb_lty_to_dash(lty)))",
      "  if (grepl('markers', mode_str)) tr$marker <- list(color = if (length(cols) > 1L) cols else .pb_scalar(cols[1L]), size = .pb_scalar(7))",
      "  .pb_new_fig(main, xl, yl, list(tr), lay_ex)",
      "  invisible(NULL)",
      "}",
      ".pb_dev_env$lines <- function(x, y = NULL, type = 'l', col = '#2563EB', lwd = 2, lty = 1, pch = 19, ...) {",
      "  if (!isTRUE(.pb_is_struct_active()) || .pb_fig_active < 1L) return(graphics::lines(x, y = y, type = type, col = col, lwd = lwd, lty = lty, pch = pch, ...))",
      "  if (inherits(x, 'density')) { y <- as.numeric(x$y); x <- as.numeric(x$x) }",
      "  else if (is.null(y) && is.list(x) && !is.null(x$x) && !is.null(x$y)) { y <- as.numeric(x$y); x <- x$x }",
      "  else if (is.null(y)) { y <- as.numeric(x); x <- seq_along(y) }",
      "  xv <- if (is.numeric(x) || is.integer(x)) as.numeric(x) else as.character(x)",
      "  cp <- .pb_cap_xy(xv, as.numeric(y))",
      "  mode_str <- if (type %in% c('o', 'b')) 'lines+markers' else if (identical(type, 'p')) 'markers' else 'lines'",
      "  ccol <- .pb_norm_col1(col, '#DC2626')",
      "  tr <- list(type = .pb_scalar('scatter'), mode = .pb_scalar(mode_str), x = cp$x, y = cp$y, name = .pb_scalar(paste0('Series ', length(.pb_figs[[.pb_fig_active]]$data) + 1L)))",
      "  if (grepl('lines', mode_str)) tr$line <- list(color = .pb_scalar(ccol), width = .pb_scalar(max(1.8, as.numeric(lwd)[1L])), dash = .pb_scalar(.pb_lty_to_dash(lty)))",
      "  if (grepl('markers', mode_str)) tr$marker <- list(color = .pb_scalar(ccol), size = .pb_scalar(7))",
      "  .pb_add_trace(tr)",
      "  invisible(NULL)",
      "}",
      ".pb_dev_env$points <- function(x, y = NULL, col = '#0F172A', pch = 19, cex = 1, ...) {",
      "  if (!isTRUE(.pb_is_struct_active()) || .pb_fig_active < 1L) return(graphics::points(x, y = y, col = col, pch = pch, cex = cex, ...))",
      "  if (is.null(y) && is.list(x) && !is.null(x$x) && !is.null(x$y)) { y <- as.numeric(x$y); x <- x$x }",
      "  else if (is.null(y)) { y <- as.numeric(x); x <- seq_along(y) }",
      "  cp <- .pb_cap_xy(as.numeric(x), as.numeric(y))",
      "  cols <- .pb_norm_col(col, '#0F172A')",
      "  tr <- list(type = .pb_scalar('scatter'), mode = .pb_scalar('markers'), x = cp$x, y = cp$y, name = .pb_scalar('Points'), marker = list(color = if (length(cols) > 1L) rep(cols, length.out = length(cp$x)) else .pb_scalar(cols[1L]), size = .pb_scalar(max(6, min(14, round(as.numeric(cex)[1L] * 6))))))",
      "  .pb_add_trace(tr)",
      "  invisible(NULL)",
      "}",
      ".pb_dev_env$polygon <- function(x, y = NULL, col = NA, border = NULL, ...) {",
      "  if (!isTRUE(.pb_is_struct_active()) || .pb_fig_active < 1L) return(graphics::polygon(x, y = y, col = col, border = border, ...))",
      "  if (is.null(y) && is.list(x) && !is.null(x$x) && !is.null(x$y)) { y <- as.numeric(x$y); x <- as.numeric(x$x) }",
      "  if (is.null(y)) return(invisible(NULL))",
      "  cp <- .pb_cap_xy(as.numeric(x), as.numeric(y), 1200L)",
      "  fcol <- .pb_norm_col1(if (is.null(col) || is.na(col[1L])) 'rgba(37,99,235,0.22)' else col, 'rgba(37,99,235,0.22)')",
      "  bcol <- if (is.null(border) || is.na(border[1L])) 'rgba(0,0,0,0)' else .pb_norm_col1(border, fcol)",
      "  tr <- list(type = .pb_scalar('scatter'), mode = .pb_scalar('lines'), fill = .pb_scalar('toself'), fillcolor = .pb_scalar(fcol), line = list(color = .pb_scalar(bcol), width = .pb_scalar(if (is.null(border) || is.na(border[1L])) 0 else 1.5)), x = cp$x, y = cp$y, name = .pb_scalar('Shaded Area'), hoverinfo = .pb_scalar('skip'))",
      "  .pb_add_trace(tr)",
      "  invisible(NULL)",
      "}",
      ".pb_dev_env$abline <- function(a = NULL, b = NULL, h = NULL, v = NULL, reg = NULL, coef = NULL, col = '#DC2626', lty = 2, lwd = 2, ...) {",
      "  if (!isTRUE(.pb_is_struct_active()) || .pb_fig_active < 1L) return(graphics::abline(a = a, b = b, h = h, v = v, reg = reg, coef = coef, col = col, lty = lty, lwd = lwd, ...))",
      "  f <- .pb_figs[[.pb_fig_active]]",
      "  all_x <- unlist(lapply(f$data, function(tr) if (is.numeric(tr$x)) tr$x else NULL))",
      "  all_y <- unlist(lapply(f$data, function(tr) if (is.numeric(tr$y)) tr$y else NULL))",
      "  all_x <- all_x[is.finite(all_x)]; all_y <- all_y[is.finite(all_y)]",
      "  xr <- if (!is.null(f$layout$xaxis$range) && length(f$layout$xaxis$range) == 2L) as.numeric(f$layout$xaxis$range) else if (length(all_x) >= 2L) range(all_x) else c(0, 1)",
      "  yr <- if (!is.null(f$layout$yaxis$range) && length(f$layout$yaxis$range) == 2L) as.numeric(f$layout$yaxis$range) else if (length(all_y) >= 2L) range(all_y) else c(0, 1)",
      "  ccol <- .pb_norm_col1(col, '#DC2626')",
      "  dash <- .pb_lty_to_dash(lty)",
      "  if (!is.null(v)) {",
      "    for (vv in as.numeric(v)) {",
      "      if (!is.finite(vv)) next",
      "      .pb_add_trace(list(type = .pb_scalar('scatter'), mode = .pb_scalar('lines'), x = c(vv, vv), y = yr, name = .pb_scalar(paste0('x = ', round(vv, 2))), line = list(color = .pb_scalar(ccol), width = .pb_scalar(max(1.5, as.numeric(lwd)[1L])), dash = .pb_scalar(dash))))",
      "    }",
      "  }",
      "  if (!is.null(h)) {",
      "    for (hh in as.numeric(h)) {",
      "      if (!is.finite(hh)) next",
      "      .pb_add_trace(list(type = .pb_scalar('scatter'), mode = .pb_scalar('lines'), x = xr, y = c(hh, hh), name = .pb_scalar(paste0('y = ', round(hh, 2))), line = list(color = .pb_scalar(ccol), width = .pb_scalar(max(1.5, as.numeric(lwd)[1L])), dash = .pb_scalar(dash))))",
      "    }",
      "  }",
      "  fit_coef <- NULL",
      "  if (!is.null(a) && inherits(a, 'lm')) fit_coef <- stats::coef(a)",
      "  else if (!is.null(reg) && inherits(reg, 'lm')) fit_coef <- stats::coef(reg)",
      "  else if (!is.null(coef) && length(coef) >= 2L) fit_coef <- as.numeric(coef)",
      "  else if (!is.null(a) && !is.null(b) && is.numeric(a) && is.numeric(b)) fit_coef <- c(as.numeric(a)[1L], as.numeric(b)[1L])",
      "  if (!is.null(fit_coef) && length(fit_coef) >= 2L && all(is.finite(fit_coef[1:2]))) {",
      "    xseq <- seq(xr[1L], xr[2L], length.out = 30L)",
      "    .pb_add_trace(list(type = .pb_scalar('scatter'), mode = .pb_scalar('lines'), x = xseq, y = fit_coef[1L] + fit_coef[2L] * xseq, name = .pb_scalar('Trend'), line = list(color = .pb_scalar(ccol), width = .pb_scalar(max(2, as.numeric(lwd)[1L])), dash = .pb_scalar(dash))))",
      "  }",
      "  invisible(NULL)",
      "}",
      ".pb_dev_env$barplot <- function(height, names.arg = NULL, beside = FALSE, horiz = FALSE, col = NULL, border = NA, main = '', xlab = '', ylab = '', xlim = NULL, ylim = NULL, ...) {",
      "  if (!isTRUE(.pb_is_struct_active())) return(graphics::barplot(height, names.arg = names.arg, beside = beside, horiz = horiz, col = col, border = border, main = main, xlab = xlab, ylab = ylab, xlim = xlim, ylim = ylim, ...))",
      "  mids <- tryCatch(graphics::barplot(height, names.arg = names.arg, beside = beside, horiz = horiz, plot = FALSE), error = function(e) seq(0.7, by = 1.2, length.out = if (is.matrix(height)) ncol(height) else length(height)))",
      "  lay_ex <- list()",
      "  if (!is.null(xlim) && length(xlim) == 2L) lay_ex$xaxis <- list(range = as.numeric(xlim))",
      "  if (!is.null(ylim) && length(ylim) == 2L) lay_ex$yaxis <- list(range = as.numeric(ylim))",
      "  if (is.matrix(height)) {",
      "    cats <- if (!is.null(names.arg)) as.character(names.arg) else if (!is.null(colnames(height))) colnames(height) else as.character(seq_len(ncol(height)))",
      "    rnames <- if (!is.null(rownames(height))) rownames(height) else paste('Series', seq_len(nrow(height)))",
      "    pal <- if (!is.null(col)) rep(.pb_norm_col(col), length.out = nrow(height)) else rep(c('#2563EB','#10B981','#F59E0B','#EF4444','#8B5CF6','#06B6D4'), length.out = nrow(height))",
      "    lay_ex$barmode <- .pb_scalar(if (isTRUE(beside)) 'group' else 'stack')",
      "    lay_ex$showlegend <- .pb_scalar(TRUE)",
      "    traces <- lapply(seq_len(nrow(height)), function(ri) {",
      "      tr <- list(type = .pb_scalar('bar'), name = .pb_scalar(rnames[ri]), marker = list(color = .pb_scalar(pal[ri])))",
      "      if (isTRUE(horiz)) { tr$y <- cats; tr$x <- as.numeric(height[ri, ]); tr$orientation <- .pb_scalar('h') }",
      "      else { tr$x <- cats; tr$y <- as.numeric(height[ri, ]) }",
      "      tr",
      "    })",
      "    .pb_new_fig(main, xlab, ylab, traces, lay_ex)",
      "  } else {",
      "    vals <- as.numeric(height)",
      "    cats <- if (!is.null(names.arg)) as.character(names.arg) else if (!is.null(names(height))) names(height) else as.character(seq_along(vals))",
      "    cols <- if (!is.null(col)) rep(.pb_norm_col(col), length.out = length(vals)) else rep('#2563EB', length(vals))",
      "    tr <- list(type = .pb_scalar('bar'), name = .pb_scalar(if (nzchar(ylab)) ylab else 'Value'), marker = list(color = if (length(cols) > 1L) cols else .pb_scalar(cols[1L])))",
      "    if (isTRUE(horiz)) { tr$y <- cats; tr$x <- vals; tr$orientation <- .pb_scalar('h') }",
      "    else { tr$x <- cats; tr$y <- vals }",
      "    .pb_new_fig(main, xlab, ylab, list(tr), lay_ex)",
      "  }",
      "  invisible(mids)",
      "}",
      ".pb_dev_env$hist <- function(x, breaks = 'Sturges', freq = NULL, col = '#38BDF8', border = '#0284C7', main = NULL, xlab = NULL, ylab = NULL, xlim = NULL, ylim = NULL, ...) {",
      "  x_name <- tryCatch(deparse(substitute(x))[1L], error = function(e) 'x')",
      "  if (!isTRUE(.pb_is_struct_active())) return(graphics::hist(x, breaks = breaks, freq = freq, col = col, border = border, main = main, xlab = xlab, ylab = ylab, xlim = xlim, ylim = ylim, ...))",
      "  h <- graphics::hist(as.numeric(x), breaks = breaks, plot = FALSE)",
      "  use_freq <- if (!is.null(freq)) isTRUE(freq) else TRUE",
      "  yv <- if (use_freq) as.numeric(h$counts) else as.numeric(h$density)",
      "  bw <- diff(as.numeric(h$breaks))",
      "  ttl <- if (!is.null(main)) as.character(main)[1L] else paste('Histogram of', x_name)",
      "  xl <- if (!is.null(xlab)) as.character(xlab)[1L] else x_name",
      "  yl <- if (!is.null(ylab)) as.character(ylab)[1L] else if (use_freq) 'Frequency' else 'Density'",
      "  fcol <- .pb_norm_col1(col, '#38BDF8')",
      "  bcol <- if (is.null(border) || is.na(border[1L])) '#FFFFFF' else .pb_norm_col1(border, '#0284C7')",
      "  tr <- list(type = .pb_scalar('bar'), x = as.numeric(h$mids), y = yv, width = bw, name = .pb_scalar(yl), marker = list(color = .pb_scalar(fcol), line = list(color = .pb_scalar(bcol), width = .pb_scalar(1))))",
      "  lay_ex <- list(bargap = .pb_scalar(0))",
      "  if (!is.null(xlim) && length(xlim) == 2L) lay_ex$xaxis <- list(range = as.numeric(xlim))",
      "  if (!is.null(ylim) && length(ylim) == 2L) lay_ex$yaxis <- list(range = as.numeric(ylim))",
      "  .pb_new_fig(ttl, xl, yl, list(tr), lay_ex)",
      "  invisible(h)",
      "}",
      ".pb_dev_env$pie <- function(x, labels = names(x), col = NULL, main = '', ...) {",
      "  if (!isTRUE(.pb_is_struct_active())) return(graphics::pie(x, labels = labels, col = col, main = main, ...))",
      "  vals <- as.numeric(x)",
      "  lbls <- if (!is.null(labels)) as.character(labels) else as.character(seq_along(vals))",
      "  cols <- if (!is.null(col)) rep(.pb_norm_col(col), length.out = length(vals)) else rep(c('#2563EB','#10B981','#F59E0B','#8B5CF6','#EF4444','#06B6D4','#EC4899'), length.out = length(vals))",
      "  tr <- list(type = .pb_scalar('pie'), values = vals, labels = lbls, marker = list(colors = cols, line = list(color = .pb_scalar('#FFFFFF'), width = .pb_scalar(1.5))), textinfo = .pb_scalar('label+percent'))",
      "  .pb_new_fig(main, '', '', list(tr), list(showlegend = .pb_scalar(TRUE)))",
      "  invisible(NULL)",
      "}",
      ".pb_dev_env$boxplot <- function(x, ..., data = NULL, col = '#60A5FA', border = '#1D4ED8', horizontal = FALSE, main = '', xlab = '', ylab = '', ylim = NULL, xlim = NULL, names = NULL) {",
      "  if (!isTRUE(.pb_is_struct_active())) {",
      "    if (inherits(x, 'formula')) return(graphics::boxplot(x, data = data, ..., col = col, border = border, horizontal = horizontal, main = main, xlab = xlab, ylab = ylab, ylim = ylim, xlim = xlim, names = names))",
      "    return(graphics::boxplot(x, ..., col = col, border = border, horizontal = horizontal, main = main, xlab = xlab, ylab = ylab, ylim = ylim, xlim = xlim, names = names))",
      "  }",
      "  bp <- if (inherits(x, 'formula')) graphics::boxplot(x, data = data, plot = FALSE) else graphics::boxplot(x, ..., plot = FALSE)",
      "  st <- bp$stats",
      "  grp_names <- if (!is.null(names)) as.character(names) else if (!is.null(bp$names) && length(bp$names)) as.character(bp$names) else paste('Group', seq_len(ncol(st)))",
      "  fcols <- rep(.pb_norm_col(col, '#60A5FA'), length.out = ncol(st))",
      "  bcols <- rep(.pb_norm_col(border, '#1D4ED8'), length.out = ncol(st))",
      "  traces <- lapply(seq_len(ncol(st)), function(gi) {",
      "    tr <- list(type = .pb_scalar('box'), name = .pb_scalar(grp_names[gi]), lowerfence = c(as.numeric(st[1L, gi])), q1 = c(as.numeric(st[2L, gi])), median = c(as.numeric(st[3L, gi])), q3 = c(as.numeric(st[4L, gi])), upperfence = c(as.numeric(st[5L, gi])), fillcolor = .pb_scalar(fcols[gi]), line = list(color = .pb_scalar(bcols[gi])), marker = list(color = .pb_scalar(bcols[gi])))",
      "    if (isTRUE(horizontal)) { tr$y <- c(grp_names[gi]); tr$orientation <- .pb_scalar('h') } else { tr$x <- c(grp_names[gi]) }",
      "    tr",
      "  })",
      "  if (!is.null(bp$out) && length(bp$out) > 0L && !is.null(bp$group)) {",
      "    out_x <- grp_names[as.integer(bp$group)]; out_y <- as.numeric(bp$out)",
      "    otr <- list(type = .pb_scalar('scatter'), mode = .pb_scalar('markers'), name = .pb_scalar('Outliers'), marker = list(color = .pb_scalar('#EF4444'), size = .pb_scalar(6)))",
      "    if (isTRUE(horizontal)) { otr$y <- out_x; otr$x <- out_y } else { otr$x <- out_x; otr$y <- out_y }",
      "    traces[[length(traces) + 1L]] <- otr",
      "  }",
      "  lay_ex <- list(showlegend = .pb_scalar(length(grp_names) > 1L))",
      "  if (!is.null(xlim) && length(xlim) == 2L) lay_ex$xaxis <- list(range = as.numeric(xlim))",
      "  if (!is.null(ylim) && length(ylim) == 2L) lay_ex$yaxis <- list(range = as.numeric(ylim))",
      "  .pb_new_fig(main, xlab, ylab, traces, lay_ex)",
      "  invisible(bp)",
      "}",
      ".pb_dev_env$heatmap <- function(x, col = NULL, main = '', xlab = '', ylab = '', ...) {",
      "  if (!isTRUE(.pb_is_struct_active())) return(stats::heatmap(x, main = main, xlab = xlab, ylab = ylab, ...))",
      "  m <- as.matrix(x)",
      "  rn <- if (!is.null(rownames(m))) rownames(m) else paste0('R', seq_len(nrow(m)))",
      "  cn <- if (!is.null(colnames(m))) colnames(m) else paste0('C', seq_len(ncol(m)))",
      "  cs <- if (!is.null(col)) .pb_mk_colorscale(col) else .pb_mk_colorscale(c('#2563EB', '#F8FAFC', '#DC2626'))",
      "  tr <- list(type = .pb_scalar('heatmap'), z = m[seq(nrow(m), 1L, by = -1L), , drop = FALSE], x = cn, y = rev(rn), colorscale = cs, showscale = .pb_scalar(TRUE))",
      "  .pb_new_fig(main, xlab, ylab, list(tr), list())",
      "  invisible(list(rowInd = seq_len(nrow(m)), colInd = seq_len(ncol(m))))",
      "}",
      ".pb_dev_env$image <- function(x, y = NULL, z = NULL, zlim = NULL, col = NULL, main = '', xlab = '', ylab = '', ...) {",
      "  if (!isTRUE(.pb_is_struct_active())) return(graphics::image(x, y = y, z = z, zlim = zlim, col = col, main = main, xlab = xlab, ylab = ylab, ...))",
      "  if (is.null(z)) { zm <- as.matrix(x); xv <- seq_len(nrow(zm)); yv <- seq_len(ncol(zm)) }",
      "  else { zm <- as.matrix(z); xv <- as.numeric(x); yv <- as.numeric(y) }",
      "  cs <- .pb_mk_colorscale(col)",
      "  # R image() maps rows->x and cols->y; Plotly heatmap maps cols->x and rows->y",
      "  tr <- list(type = .pb_scalar('heatmap'), z = t(zm), x = xv, y = yv, colorscale = cs, showscale = .pb_scalar(TRUE))",
      "  if (!is.null(zlim) && length(zlim) == 2L) { tr$zmin <- .pb_scalar(as.numeric(zlim[1L])); tr$zmax <- .pb_scalar(as.numeric(zlim[2L])) }",
      "  .pb_new_fig(main, xlab, ylab, list(tr), list())",
      "  invisible(NULL)",
      "}",
      'if (!("pbrain:headless_devices" %in% search())) attach(.pb_dev_env, name = "pbrain:headless_devices", warn.conflicts = FALSE)',
      "options(device = function(width = 7, height = 5, ...) {",
      "  .pb_custom_dev_seq <<- .pb_custom_dev_seq + 1L",
      "  w_in <- suppressWarnings(as.numeric(width)); if (is.na(w_in) || w_in <= 0) w_in <- 7",
      "  h_in <- suppressWarnings(as.numeric(height)); if (is.na(h_in) || h_in <= 0) h_in <- 5",
      "  w_px <- max(360L, min(2000L, as.integer(round(w_in * 144))))",
      "  h_px <- max(280L, min(1600L, as.integer(round(h_in * 144))))",
      '  pat <- file.path(.pb_plot_dir, sprintf("pb_dev_%03d_%%03d.png", .pb_custom_dev_seq))',
      "  .pb_open_png_device(pat, w_px, h_px, dpi = 144)",
      "})"
    ];

    if (includeGgplotCompat) {
      lines.push(GGPLOT2_COMPAT_R_CODE);
    }

    lines.push(
      `.pb_user_b64 <- "${userCodeBase64}"`,
      ".pb_user_src <- rawToChar(.pb_b64_decode(.pb_user_b64))",
      'Encoding(.pb_user_src) <- "UTF-8"',
      ".pb_eval_err <- NULL",
      "tryCatch({",
      "  .pb_exprs <- parse(text = .pb_user_src, keep.source = TRUE)",
      "  for (.pb_i in seq_along(.pb_exprs)) {",
      "    .pb_res <- withVisible(eval(.pb_exprs[[.pb_i]], envir = .GlobalEnv))",
      "    if (isTRUE(.pb_res$visible)) {",
      "      .pb_val <- .pb_res$value",
      '      if (inherits(.pb_val, c("ggplot", "gg", "pb_gg", "trellis", "gtable", "grob"))) {',
      '        if (inherits(.pb_val, "trellis")) .pb_push_title(.pb_val$main)',
      '        if (inherits(.pb_val, c("ggplot", "gg")) && !inherits(.pb_val, "pb_gg") && !is.null(.pb_val$labels$title)) .pb_push_title(.pb_val$labels$title)',
      "        print(.pb_val)",
      "      } else {",
      "        print(.pb_val)",
      "      }",
      "    }",
      "  }",
      "}, error = function(e) {",
      "  .pb_eval_err <<- e",
      "})",
      "while (grDevices::dev.cur() > 1L) { try(grDevices::dev.off(), silent = TRUE) }",
      'if ("pbrain:headless_devices" %in% search()) try(detach("pbrain:headless_devices"), silent = TRUE)',
      '.pb_all_pat <- "\\\\.(png|jpe?g|svg|eps)$"',
      ".pb_internal_files <- list.files(.pb_plot_dir, pattern = .pb_all_pat, full.names = TRUE, ignore.case = TRUE)",
      ".pb_wd_imgs_after <- setdiff(list.files(getwd(), pattern = .pb_img_pat, full.names = TRUE, ignore.case = TRUE), .pb_wd_imgs_before)",
      ".pb_tmp_imgs_after <- setdiff(list.files(tempdir(), pattern = .pb_img_pat, full.names = TRUE, ignore.case = TRUE), .pb_tmp_imgs_before)",
      ".pb_all_files <- unique(c(.pb_internal_files, .pb_wd_imgs_after, .pb_tmp_imgs_after))",
      ".pb_all_files <- .pb_all_files[file.exists(.pb_all_files)]",
      "if (length(.pb_all_files) > 1L) {",
      "  .pb_info <- file.info(.pb_all_files)",
      "  .pb_mt <- suppressWarnings(as.numeric(.pb_info$mtime))",
      "  .pb_mt[is.na(.pb_mt)] <- 0",
      "  .pb_all_files <- .pb_all_files[order(.pb_mt, basename(.pb_all_files))]",
      "}",
      "if (length(.pb_all_files) > 0L || length(.pb_figs) > 0L) { flush(stdout()); cat(\"\\n\") }",
      ".pb_emitted <- 0L",
      ".pb_png_sig <- as.raw(c(0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a))",
      ".pb_jpg_sig <- as.raw(c(0xff, 0xd8, 0xff))",
      ".pb_read_uint32_be <- function(raw4) { vals <- as.numeric(raw4); as.integer(((vals[1] * 256 + vals[2]) * 256 + vals[3]) * 256 + vals[4]) }",
      "for (.pb_f in .pb_all_files) {",
      `  if (.pb_emitted >= ${MAX_CAPTURED_PLOTS}L) break`,
      '  .pb_ext <- tolower(tools::file_ext(.pb_f))',
      "  .pb_sz <- file.info(.pb_f)$size",
      '  if (.pb_ext == "png") {',
      "    if (is.na(.pb_sz) || .pb_sz < 64 || .pb_sz > 1400000) next",
      '    .pb_raw <- tryCatch(readBin(.pb_f, what = "raw", n = .pb_sz), error = function(e) raw(0))',
      "    if (length(.pb_raw) < 24L || !identical(.pb_raw[1:8], .pb_png_sig)) next",
      "    .pb_w <- .pb_read_uint32_be(.pb_raw[17:20])",
      "    .pb_h <- .pb_read_uint32_be(.pb_raw[21:24])",
      "    .pb_emitted <- .pb_emitted + 1L",
      '    .pb_title <- if (.pb_emitted <= length(.pb_plot_titles) && nzchar(.pb_plot_titles[.pb_emitted])) .pb_plot_titles[.pb_emitted] else paste("R Figure", .pb_emitted)',
      "    .pb_t_b64 <- .pb_b64_encode(charToRaw(enc2utf8(.pb_title)))",
      "    .pb_p_b64 <- .pb_b64_encode(.pb_raw)",
      "    flush(stdout())",
      `    cat(sprintf("${PLOT_MARKER_PREFIX}%d:%dx%d:%s:%s\\n", .pb_emitted, .pb_w, .pb_h, .pb_t_b64, .pb_p_b64))`,
      "    flush(stdout())",
      '  } else if (.pb_ext == "jpg" || .pb_ext == "jpeg") {',
      "    if (is.na(.pb_sz) || .pb_sz < 64 || .pb_sz > 1800000) next",
      '    .pb_raw <- tryCatch(readBin(.pb_f, what = "raw", n = .pb_sz), error = function(e) raw(0))',
      "    if (length(.pb_raw) < 16L || !identical(.pb_raw[1:3], .pb_jpg_sig)) next",
      "    .pb_emitted <- .pb_emitted + 1L",
      '    .pb_m <- regmatches(basename(.pb_f), regexec("([0-9]+)x([0-9]+)\\\\.jpe?g$", basename(.pb_f), ignore.case = TRUE))[[1L]]',
      "    .pb_w <- if (length(.pb_m) >= 3L) as.integer(.pb_m[2L]) else 1008L",
      "    .pb_h <- if (length(.pb_m) >= 3L) as.integer(.pb_m[3L]) else 720L",
      '    .pb_title <- if (.pb_emitted <= length(.pb_plot_titles) && nzchar(.pb_plot_titles[.pb_emitted])) .pb_plot_titles[.pb_emitted] else paste("R Figure", .pb_emitted)',
      "    .pb_t_b64 <- .pb_b64_encode(charToRaw(enc2utf8(.pb_title)))",
      "    .pb_p_b64 <- .pb_b64_encode(.pb_raw)",
      "    flush(stdout())",
      `    cat(sprintf("${PLOT_JPEG_MARKER_PREFIX}%d:%dx%d:%s:%s\\n", .pb_emitted, .pb_w, .pb_h, .pb_t_b64, .pb_p_b64))`,
      "    flush(stdout())",
      '  } else if (.pb_ext == "svg") {',
      "    if (is.na(.pb_sz) || .pb_sz < 32 || .pb_sz > 1800000) next",
      '    .pb_raw <- tryCatch(readBin(.pb_f, what = "raw", n = .pb_sz), error = function(e) raw(0))',
      "    if (length(.pb_raw) < 16L) next",
      "    .pb_emitted <- .pb_emitted + 1L",
      '    .pb_m <- regmatches(basename(.pb_f), regexec("([0-9]+)x([0-9]+)\\\\.svg$", basename(.pb_f), ignore.case = TRUE))[[1L]]',
      "    .pb_w <- if (length(.pb_m) >= 3L) as.integer(.pb_m[2L]) else 1008L",
      "    .pb_h <- if (length(.pb_m) >= 3L) as.integer(.pb_m[3L]) else 720L",
      '    .pb_title <- if (.pb_emitted <= length(.pb_plot_titles) && nzchar(.pb_plot_titles[.pb_emitted])) .pb_plot_titles[.pb_emitted] else paste("R Figure", .pb_emitted)',
      "    .pb_t_b64 <- .pb_b64_encode(charToRaw(enc2utf8(.pb_title)))",
      "    .pb_p_b64 <- .pb_b64_encode(.pb_raw)",
      "    flush(stdout())",
      `    cat(sprintf("${PLOT_SVG_MARKER_PREFIX}%d:%dx%d:%s:%s\\n", .pb_emitted, .pb_w, .pb_h, .pb_t_b64, .pb_p_b64))`,
      "    flush(stdout())",
      '  } else if (.pb_ext == "eps" && grepl("^pb_fallback_", basename(.pb_f))) {',
      "    if (is.na(.pb_sz) || .pb_sz < 64 || .pb_sz > 2000000) next",
      '    .pb_raw <- tryCatch(readBin(.pb_f, what = "raw", n = .pb_sz), error = function(e) raw(0))',
      "    if (length(.pb_raw) < 16L) next",
      "    .pb_emitted <- .pb_emitted + 1L",
      '    .pb_m <- regmatches(basename(.pb_f), regexec("([0-9]+)x([0-9]+)\\\\.eps$", basename(.pb_f), ignore.case = TRUE))[[1L]]',
      "    .pb_w <- if (length(.pb_m) >= 3L) as.integer(.pb_m[2L]) else 1008L",
      "    .pb_h <- if (length(.pb_m) >= 3L) as.integer(.pb_m[3L]) else 720L",
      '    .pb_title <- if (.pb_emitted <= length(.pb_plot_titles) && nzchar(.pb_plot_titles[.pb_emitted])) .pb_plot_titles[.pb_emitted] else paste("R Figure", .pb_emitted)',
      "    .pb_t_b64 <- .pb_b64_encode(charToRaw(enc2utf8(.pb_title)))",
      '    .pb_gz <- if (length(.pb_raw) > 1024L) tryCatch(memCompress(.pb_raw, type = "gzip"), error = function(e) NULL) else NULL',
      "    if (!is.null(.pb_gz) && length(.pb_gz) > 0L && length(.pb_gz) < length(.pb_raw)) {",
      "      .pb_p_b64 <- .pb_b64_encode(.pb_gz)",
      "      flush(stdout())",
      `      cat(sprintf("${PLOT_EPSZ_MARKER_PREFIX}%d:%dx%d:%s:%s\\n", .pb_emitted, .pb_w, .pb_h, .pb_t_b64, .pb_p_b64))`,
      "      flush(stdout())",
      "    } else {",
      "      .pb_p_b64 <- .pb_b64_encode(.pb_raw)",
      "      flush(stdout())",
      `      cat(sprintf("${PLOT_EPS_MARKER_PREFIX}%d:%dx%d:%s:%s\\n", .pb_emitted, .pb_w, .pb_h, .pb_t_b64, .pb_p_b64))`,
      "      flush(stdout())",
      "    }",
      "  }",
      "}",
      "unlink(.pb_plot_dir, recursive = TRUE, force = TRUE)",
      "if (length(.pb_figs) > 0L) {",
      "  .pb_pl_idx <- 0L",
      "  for (.pb_fg in .pb_figs) {",
      "    if (is.null(.pb_fg) || length(.pb_fg$data) == 0L) next",
      "    .pb_pl_idx <- .pb_pl_idx + 1L",
      `    if (.pb_pl_idx > ${MAX_CAPTURED_PLOTLY_CHARTS}L) break`,
      "    .pb_pl_json <- tryCatch(.pb_to_json(list(data = .pb_fg$data, layout = .pb_fg$layout)), error = function(e) '')",
      "    if (!nzchar(.pb_pl_json) || nchar(.pb_pl_json, type = 'bytes') > 250000L) next",
      "    .pb_pl_title <- if (!is.null(.pb_fg$title) && nzchar(trimws(.pb_fg$title))) trimws(.pb_fg$title) else paste('R Chart', .pb_pl_idx)",
      "    .pb_t_b64 <- .pb_b64_encode(charToRaw(enc2utf8(.pb_pl_title)))",
      "    .pb_j_b64 <- .pb_b64_encode(charToRaw(enc2utf8(.pb_pl_json)))",
      "    flush(stdout())",
      `    cat(sprintf("${PLOTLY_MARKER_PREFIX}%d:%s:%s\\n", .pb_pl_idx, .pb_t_b64, .pb_j_b64))`,
      "    flush(stdout())",
      "  }",
      "}",
      "if (.pb_emitted == 0L && length(.pb_figs) == 0L && isTRUE(.pb_ps_failed) && is.null(.pb_eval_err)) {",
      '  .pb_emit_err("Inline graph rendering is unavailable for this plot in this R runtime because PNG, SVG, JPEG, Cairo, and PostScript devices are not enabled. Use plot(), barplot(), hist(), pie(), boxplot(), density(), heatmap(), or ggplot2 for client-side chart rendering.")',
      "}",
      "if (!is.null(.pb_eval_err)) {",
      '  message("Error: ", conditionMessage(.pb_eval_err))',
      '  quit(save = "no", status = 1)',
      "}"
    );
    return lines.join("\n");
  }

  // ============================================================================
  // Error Formatting Diagnostics (Matching RGraphExecutionSupport & PythonMlExecutionSupport)
  // ============================================================================
  function formatRError(rawError, code, statusDescription = "") {
    const trimmed = String(rawError || "").trim();
    const hints = [];
    const missingPkgMatch = trimmed.match(/there is no package called ['"]([A-Za-z0-9_.]+)['"]/);
    if (missingPkgMatch) {
      const pkg = missingPkgMatch[1];
      const low = pkg.toLowerCase();
      if (low === "plotly") {
        hints.push("Package Unavailable: 'plotly' is not installed in the Judge0 CE R 4.0.0 sandbox. Use Base R persp(), filled.contour(), or lattice::wireframe() / lattice::cloud().");
      } else if (low === "corrplot") {
        hints.push("Package Unavailable: 'corrplot' is not installed in the Judge0 CE R 4.0.0 sandbox. Use Base R heatmap(cor(df)), image(), or lattice::levelplot(cor(df)).");
      } else if (low === "tidyverse" || low === "dplyr" || low === "tidyr") {
        hints.push(`Package Unavailable: '${pkg}' is not installed in Judge0 CE R 4.0.0. Use Base R helpers: subset(), aggregate(), merge(), tapply(), order().`);
      } else {
        hints.push(`Missing R Package: '${pkg}' is not installed in the Judge0 CE R 4.0.0 sandbox. Available packages include graphics, grDevices, lattice, MASS, KernSmooth, mgcv, stats, and PBrain's ggplot2 layer.`);
      }
    } else if (/unable to open connection to X11|unable to start device PNG/i.test(trimmed)) {
      hints.push('Graphics Device Hint: Headless Linux sandboxes have no X11 display. Pass type = "cairo" in png() or omit png() so PBrain captures figures automatically.');
    } else if (/figure margins too large/i.test(trimmed)) {
      hints.push("Layout Hint: Plot margins exceeded canvas size. Reduce par(mar = c(4, 4, 2, 1)) or use fewer panels in par(mfrow = ...).");
    } else if (/lengths differ/i.test(trimmed)) {
      hints.push("Data Dimension Hint: X and Y vectors must have identical lengths before calling plot(), lines(), or barplot().");
    } else if (/need finite 'xlim'|need finite 'ylim'/i.test(trimmed)) {
      hints.push("Data Range Hint: Input vector contains only NA/NaN/Inf or is empty. Filter NAs with na.omit(x) before plotting.");
    } else if (/time limit exceeded/i.test(statusDescription) || /time limit exceeded/i.test(trimmed)) {
      hints.push("Execution Timeout Hint: Reduce dataset size or grid resolution (e.g., length.out = 35 for contour/3D) to fit the sandbox CPU limit.");
    }
    if (!hints.length) return trimmed;
    return trimmed ? `${trimmed}\n\n${hints.join("\n")}` : hints.join("\n");
  }

  function formatMlPythonError(rawError, code, statusDescription = "") {
    const trimmed = String(rawError || "").trim();
    const analysis = analyzePythonCode(code);
    const hints = [];
    const missingMatch = trimmed.match(/(?:No module named|Missing optional dependency)\s+['"]([A-Za-z0-9_.-]+)['"]/);
    if (missingMatch) {
      const root = missingMatch[1].split(".")[0].trim();
      const map = { sklearn: "scikit-learn", cv2: "opencv-python", pil: "pillow", yaml: "pyyaml", bs4: "beautifulsoup4" };
      const pipPkg = map[root.toLowerCase()] || root;
      if (root.toLowerCase() === "statsmodels") {
        hints.push("Missing Library Note: 'statsmodels' is not pre-installed on Extra-CE. Use scipy.stats or sklearn.linear_model.");
      } else {
        hints.push(`Missing Library Hint: '${root}' is not installed in this cloud sandbox (pip install ${pipPkg}).`);
      }
      hints.push("Verified Cloud Stack: NumPy, Pandas, SciPy, Matplotlib, Seaborn, Plotly, Scikit-learn, OpenPyXL, CSV, JSON (plus PyTorch & TensorFlow).");
    } else if (/URLError|NameResolutionError|Temporary failure in name resolution|fetch_openml/i.test(trimmed)) {
      hints.push("Dataset Network Restriction: External internet downloads are disabled in the cloud sandbox. Embed CSV/JSON with io.StringIO or sklearn.datasets.");
    } else if (/FileNotFoundError/i.test(trimmed)) {
      hints.push("Dataset File Hint: Local files are not mounted in the sandbox. Use pd.read_csv(io.StringIO(...)) or write temp files to /tmp/.");
    } else if (/X11|no display name|cannot connect to X server|unable to open display|_tkinter|tkinter|\bDISPLAY\b/i.test(trimmed)) {
      hints.push("Headless Graphics Hint: Matplotlib runs with the non-interactive 'Agg' backend (no X11 GUI). Call plt.show() or fig.savefig('out.png').");
    } else if (analysis.requiresMlRuntime && (/status 137|MemoryError|Killed/i.test(trimmed) || /time limit exceeded/i.test(statusDescription))) {
      hints.push("ML Sandbox Resource Limit: Try smaller arrays or fewer epochs to stay within the 256 MB memory / CPU time limit.");
    }
    if (!hints.length) return trimmed;
    return trimmed ? `${trimmed}\n\n${hints.join("\n")}` : hints.join("\n");
  }

  // ============================================================================
  // Markdown Table & Universal Visual Output Extractor
  // ============================================================================
  function parseMarkdownTables(stdout) {
    const lines = String(stdout || "").split(/\r?\n/);
    const tables = [];
    let i = 0;
    while (i < lines.length - 1) {
      const h = lines[i].trim();
      const s = lines[i + 1].trim();
      if (h.startsWith("|") && h.endsWith("|") && s.startsWith("|") && /^[\s|:-]+$/.test(s)) {
        const headers = h.slice(1, -1).split("|").map(x => x.trim()).filter(Boolean);
        const rows = [];
        let j = i + 2;
        while (j < lines.length) {
          const r = lines[j].trim();
          if (!r.startsWith("|") || !r.endsWith("|")) break;
          rows.push(r.slice(1, -1).split("|").map(x => x.trim()));
          j++;
        }
        if (headers.length && rows.length) {
          const prevTitle = (i > 0 && lines[i - 1].trim() && !lines[i - 1].trim().startsWith("|"))
            ? lines[i - 1].trim().replace(/^[-*#:\s]+|:$/g, "").slice(0, 64)
            : "";
          tables.push({
            id: `md_tbl_${tables.length + 1}`,
            index: tables.length + 1,
            title: prevTitle || `Table ${tables.length + 1}`,
            columns: headers,
            headers,
            rows,
            totalRows: rows.length,
            totalCols: headers.length,
            truncated: false
          });
        }
        i = j;
        continue;
      }
      i++;
    }
    return tables;
  }

  function readPngDimsFromBase64(b64) {
    try {
      const prefixB64 = String(b64 || "").slice(0, 40);
      const bin = atob(prefixB64);
      if (bin.length < 24) return null;
      if (bin.charCodeAt(0) !== 0x89 || bin.charCodeAt(1) !== 0x50 || bin.charCodeAt(2) !== 0x4E || bin.charCodeAt(3) !== 0x47) return null;
      const w = ((bin.charCodeAt(16) & 0xff) << 24) | ((bin.charCodeAt(17) & 0xff) << 16) | ((bin.charCodeAt(18) & 0xff) << 8) | (bin.charCodeAt(19) & 0xff);
      const h = ((bin.charCodeAt(20) & 0xff) << 24) | ((bin.charCodeAt(21) & 0xff) << 16) | ((bin.charCodeAt(22) & 0xff) << 8) | (bin.charCodeAt(23) & 0xff);
      return (w > 0 && h > 0) ? { w, h } : null;
    } catch (_) {
      return null;
    }
  }

  function extractVisualOutput(langId, rawStdout) {
    const src = splitInlineInternalMarkers(String(rawStdout || "").replace(RAW_EPS_BLOCK_RE, ""));
    const plots = [];
    const plotlyCharts = [];
    const dataTables = [];
    const plotErrors = [];
    const cleanLines = [];
    const seenMarkers = new Set();
    let cleanLen = 0;
    let truncatedClean = false;

    const lines = src.split(/\r?\n/);
    for (let li = 0; li < lines.length; li++) {
      const origLine = lines[li];
      const line = startsWithInternalMarker(origLine) || isTruncatedInternalMarker(origLine)
        ? origLine.trimStart()
        : origLine;
      if (startsWithInternalMarker(line)) {
        if (seenMarkers.has(line)) continue;
        seenMarkers.add(line);
      }
      if (line.startsWith(PLOT_EPSZ_MARKER_PREFIX) || /^__PBRAIN_PLOT_EPSZ\b/.test(line)) {
        const msg = "Could not decode compressed R graph output (payload was not decompressed or was malformed).";
        if (!plotErrors.includes(msg)) plotErrors.push(msg);
        continue;
      }
      if (isTruncatedInternalMarker(line)) {
        continue;
      }
      if (line.startsWith(PLOT_MARKER_PREFIX)) {
        if (plots.length < MAX_CAPTURED_PLOTS) {
          const rest = line.slice(PLOT_MARKER_PREFIX.length);
          const p1 = rest.indexOf(":");
          const p2 = p1 >= 0 ? rest.indexOf(":", p1 + 1) : -1;
          const p3 = p2 >= 0 ? rest.indexOf(":", p2 + 1) : -1;
          if (p1 >= 0 && p2 > p1 && p3 > p2) {
            const idx = parseInt(rest.slice(0, p1), 10) || (plots.length + 1);
            const dims = rest.slice(p1 + 1, p2).toLowerCase().split("x");
            const title = base64ToUtf8(rest.slice(p2 + 1, p3)).trim() || `Figure ${idx}`;
            const pngB64 = rest.slice(p3 + 1).trim();
            const ihdr = readPngDimsFromBase64(pngB64);
            if (ihdr) {
              const byteLen = decodeBase64BytesLength(pngB64);
              plots.push({
                id: `plot_${idx}_${pngB64.length}`,
                index: idx,
                kind: "png",
                mimeType: "image/png",
                title,
                widthPx: ihdr.w || parseInt(dims[0], 10) || 720,
                heightPx: ihdr.h || parseInt(dims[1], 10) || 540,
                pngBase64: pngB64,
                dataUrl: `data:image/png;base64,${pngB64}`,
                sizeKb: Math.max(1, Math.round(byteLen / 1024))
              });
            } else {
              plotErrors.push(`Graph "${title}" could not be decoded as a valid PNG image.`);
            }
          }
        }
        continue;
      }

      if (line.startsWith(PLOT_JPEG_MARKER_PREFIX)) {
        if (plots.length < MAX_CAPTURED_PLOTS) {
          const rest = line.slice(PLOT_JPEG_MARKER_PREFIX.length);
          const p1 = rest.indexOf(":");
          const p2 = p1 >= 0 ? rest.indexOf(":", p1 + 1) : -1;
          const p3 = p2 >= 0 ? rest.indexOf(":", p2 + 1) : -1;
          if (p1 >= 0 && p2 > p1 && p3 > p2) {
            const idx = parseInt(rest.slice(0, p1), 10) || (plots.length + 1);
            const dims = rest.slice(p1 + 1, p2).toLowerCase().split("x");
            const title = base64ToUtf8(rest.slice(p2 + 1, p3)).trim().slice(0, 140) || `Figure ${idx}`;
            const jpgB64 = rest.slice(p3 + 1).replace(/[\r\n\s]/g, "");
            if (isCleanBase64(jpgB64, MAX_PLOT_BINARY_BYTES) && hasExpectedMagicBytes(jpgB64, "jpeg")) {
              plots.push({
                id: `plot_jpg_${idx}_${jpgB64.length}`,
                index: idx,
                kind: "jpeg",
                mimeType: "image/jpeg",
                title,
                widthPx: parseInt(dims[0], 10) || 1008,
                heightPx: parseInt(dims[1], 10) || 720,
                dataUrl: `data:image/jpeg;base64,${jpgB64}`,
                sizeKb: Math.max(1, Math.round(decodeBase64BytesLength(jpgB64) / 1024))
              });
            } else {
              plotErrors.push(`Graph "${title}" could not be decoded as a valid JPEG image.`);
            }
          }
        }
        continue;
      }

      if (line.startsWith(PLOT_SVG_MARKER_PREFIX)) {
        if (plots.length < MAX_CAPTURED_PLOTS) {
          const rest = line.slice(PLOT_SVG_MARKER_PREFIX.length);
          const p1 = rest.indexOf(":");
          const p2 = p1 >= 0 ? rest.indexOf(":", p1 + 1) : -1;
          const p3 = p2 >= 0 ? rest.indexOf(":", p2 + 1) : -1;
          if (p1 >= 0 && p2 > p1 && p3 > p2) {
            const idx = parseInt(rest.slice(0, p1), 10) || (plots.length + 1);
            const dims = rest.slice(p1 + 1, p2).toLowerCase().split("x");
            const title = base64ToUtf8(rest.slice(p2 + 1, p3)).trim().slice(0, 140) || `Figure ${idx}`;
            const rawSvgB64 = rest.slice(p3 + 1).trim();
            if (isCleanBase64(rawSvgB64, MAX_SVG_BYTES)) {
              const sanitizedSvg = sanitizeSvgText(base64ToUtf8(rawSvgB64));
              if (sanitizedSvg) {
                const safeSvgB64 = utf8ToBase64(sanitizedSvg);
                plots.push({
                  id: `plot_svg_${idx}_${safeSvgB64.length}`,
                  index: idx,
                  kind: "svg",
                  mimeType: "image/svg+xml",
                  title,
                  widthPx: parseInt(dims[0], 10) || 760,
                  heightPx: parseInt(dims[1], 10) || 460,
                  svgText: sanitizedSvg,
                  dataUrl: `data:image/svg+xml;base64,${safeSvgB64}`,
                  sizeKb: Math.max(1, Math.round(decodeBase64BytesLength(safeSvgB64) / 1024))
                });
              }
            }
          }
        }
        continue;
      }

      if (line.startsWith(PLOT_EPS_MARKER_PREFIX)) {
        if (plots.length < MAX_CAPTURED_PLOTS) {
          const rest = line.slice(PLOT_EPS_MARKER_PREFIX.length);
          const p1 = rest.indexOf(":");
          const p2 = p1 >= 0 ? rest.indexOf(":", p1 + 1) : -1;
          const p3 = p2 >= 0 ? rest.indexOf(":", p2 + 1) : -1;
          if (p1 >= 0 && p2 > p1 && p3 > p2) {
            const idx = parseInt(rest.slice(0, p1), 10) || (plots.length + 1);
            const dims = rest.slice(p1 + 1, p2).toLowerCase().split("x");
            let title = base64ToUtf8(rest.slice(p2 + 1, p3)).trim().slice(0, 140) || `R Figure ${idx}`;
            const rawEpsB64 = rest.slice(p3 + 1).trim();
            if (isCleanBase64(rawEpsB64, MAX_EPS_BYTES)) {
              const epsText = base64ToUtf8(rawEpsB64);
              const wPx = parseInt(dims[0], 10) || 1008;
              const hPx = parseInt(dims[1], 10) || 720;
              const conv = convertREpsToSvg(epsText, wPx, hPx);
              if (conv.warning && !plotErrors.includes(conv.warning)) plotErrors.push(conv.warning);
              if (conv.svg) {
                const sanitizedSvg = sanitizeSvgText(conv.svg);
                if (sanitizedSvg) {
                  if (/^R Figure \d+$/.test(title) && conv.detectedTitle) title = conv.detectedTitle;
                  const safeSvgB64 = utf8ToBase64(sanitizedSvg);
                  plots.push({
                    id: `plot_svg_eps_${idx}_${safeSvgB64.length}`,
                    index: idx,
                    kind: "svg",
                    mimeType: "image/svg+xml",
                    title,
                    widthPx: wPx,
                    heightPx: hPx,
                    svgText: sanitizedSvg,
                    dataUrl: `data:image/svg+xml;base64,${safeSvgB64}`,
                    sizeKb: Math.max(1, Math.round(decodeBase64BytesLength(safeSvgB64) / 1024))
                  });
                } else if (!plotErrors.includes("Converted R vector graph was blocked by SVG sanitization.")) {
                  plotErrors.push("Converted R vector graph was blocked by SVG sanitization.");
                }
              }
            }
          }
        }
        continue;
      }

      if (line.startsWith(PLOT_ERROR_MARKER_PREFIX)) {
        const msg = base64ToUtf8(line.slice(PLOT_ERROR_MARKER_PREFIX.length)).trim();
        if (msg && !plotErrors.includes(msg)) plotErrors.push(msg);
        continue;
      }

      if (line.startsWith(PLOTLY_MARKER_PREFIX)) {
        if (plotlyCharts.length < MAX_CAPTURED_PLOTLY_CHARTS) {
          const rest = line.slice(PLOTLY_MARKER_PREFIX.length);
          const p1 = rest.indexOf(":");
          const p2 = p1 >= 0 ? rest.indexOf(":", p1 + 1) : -1;
          if (p1 >= 0 && p2 > p1) {
            const idx = parseInt(rest.slice(0, p1), 10) || (plotlyCharts.length + 1);
            const title = base64ToUtf8(rest.slice(p1 + 1, p2)).trim() || `Interactive Chart ${idx}`;
            const figureJson = base64ToUtf8(rest.slice(p2 + 1).trim()).trim();
            if (figureJson.startsWith("{") && figureJson.length <= MAX_PLOTLY_JSON_CHARS) {
              plotlyCharts.push({
                id: `plotly_${idx}_${figureJson.length}`,
                index: idx,
                title,
                figureJson,
                sizeKb: Math.max(1, Math.round(figureJson.length / 1024))
              });
            }
          }
        }
        continue;
      }

      if (line.startsWith(TABLE_MARKER_PREFIX)) {
        if (dataTables.length < MAX_CAPTURED_TABLES) {
          const rest = line.slice(TABLE_MARKER_PREFIX.length);
          const p1 = rest.indexOf(":");
          if (p1 >= 0) {
            const idx = parseInt(rest.slice(0, p1), 10) || (dataTables.length + 1);
            const jsonStr = base64ToUtf8(rest.slice(p1 + 1).trim()).trim();
            if (jsonStr.startsWith("{")) {
              try {
                const parsed = JSON.parse(jsonStr);
                const cols = Array.isArray(parsed.columns) ? parsed.columns : [];
                const rows = Array.isArray(parsed.rows) ? parsed.rows : [];
                if (cols.length || rows.length) {
                  dataTables.push({
                    id: `table_${idx}_${jsonStr.length}`,
                    index: idx,
                    title: String(parsed.title || `Data Table ${idx}`).trim(),
                    columns: cols,
                    headers: cols,
                    rows,
                    totalRows: Number(parsed.totalRows ?? rows.length),
                    totalCols: Number(parsed.totalCols ?? cols.length),
                    truncated: !!parsed.truncated
                  });
                }
              } catch (_) {}
            }
          }
        }
        continue;
      }

      const inlineDataUriMatch = line.match(/^data:image\/(png|jpeg|svg\+xml);base64,([A-Za-z0-9+/=]+)$/);
      if (inlineDataUriMatch && plots.length < MAX_CAPTURED_PLOTS) {
        const sub = inlineDataUriMatch[1];
        const b64Part = inlineDataUriMatch[2];
        if (sub === "svg+xml") {
          if (isCleanBase64(b64Part, MAX_SVG_BYTES)) {
            const sanitizedSvg = sanitizeSvgText(base64ToUtf8(b64Part));
            if (sanitizedSvg) {
              const safeSvgB64 = utf8ToBase64(sanitizedSvg);
              plots.push({
                id: `inline_plot_${plots.length + 1}_${safeSvgB64.length}`,
                index: plots.length + 1,
                kind: "svg",
                mimeType: "image/svg+xml",
                title: `Generated Figure ${plots.length + 1}`,
                widthPx: 720,
                heightPx: 480,
                svgText: sanitizedSvg,
                dataUrl: `data:image/svg+xml;base64,${safeSvgB64}`,
                sizeKb: Math.max(1, Math.round(decodeBase64BytesLength(safeSvgB64) / 1024))
              });
            }
          }
        } else if (isCleanBase64(b64Part, MAX_PLOT_BINARY_BYTES) && hasExpectedMagicBytes(b64Part, sub)) {
          const mime = `image/${sub}`;
          plots.push({
            id: `inline_plot_${plots.length + 1}_${b64Part.length}`,
            index: plots.length + 1,
            kind: sub === "jpeg" ? "jpeg" : "png",
            mimeType: mime,
            title: `Generated Figure ${plots.length + 1}`,
            widthPx: 720,
            heightPx: 480,
            dataUrl: `data:${mime};base64,${b64Part}`,
            sizeKb: Math.max(1, Math.round(decodeBase64BytesLength(b64Part) / 1024))
          });
        }
        continue;
      }

      if (!truncatedClean) {
        if (cleanLen + line.length + 1 <= MAX_CLEAN_STDOUT_CHARS) {
          cleanLines.push(line);
          cleanLen += line.length + 1;
        } else {
          cleanLines.push("... (output truncated for responsiveness)");
          truncatedClean = true;
        }
      }
    }

    const cleanStdout = stripInternalPlotArtifacts(
      cleanLines.join("\n").replace(/^\n+|\n+$/g, (m, off) => (off === 0 ? "" : "\n"))
    );
    const markdownTables = parseMarkdownTables(cleanStdout);
    if (langId === "sql" && !markdownTables.length && !dataTables.length && cleanStdout) {
      const pipeRows = cleanStdout.split(/\r?\n/).map(l => l.trim()).filter(l => l.includes("|"));
      if (pipeRows.length) {
        const parsedRows = pipeRows.map(r => {
          const trimmed = r.replace(/^\|/, "").replace(/\|$/, "");
          return trimmed.split("|").map(c => c.trim());
        });
        const colCount = parsedRows[0].length;
        if (colCount >= 2 && parsedRows.every(r => r.length === colCount)) {
          const looksHeader = parsedRows.length >= 2 && parsedRows[0].every(c => /^[A-Za-z_][A-Za-z0-9_ ]*$/.test(c));
          const cols = looksHeader ? parsedRows[0] : Array.from({ length: colCount }, (_, i) => `Col ${i + 1}`);
          const rows = looksHeader ? parsedRows.slice(1) : parsedRows;
          if (rows.length) {
            dataTables.push({
              id: `sql_tbl_${rows.length}_${colCount}`,
              index: 1,
              title: "SQLite Query Result",
              columns: cols,
              headers: cols,
              rows,
              totalRows: rows.length,
              totalCols: colCount,
              truncated: false
            });
          }
        }
      }
    }

    return {
      cleanStdout,
      plots,
      plotlyCharts,
      dataTables,
      markdownTables,
      plotErrorMessage: plotErrors.join("\n")
    };
  }

  // ============================================================================
  // Browser Web Worker JavaScript Runner (with PBrainViz SVG/Table Engine)
  // ============================================================================
  async function executeJavaScriptWorker(code, stdin) {
    return new Promise((resolve) => {
      const workerBody = `
        self.onmessage = function(ev) {
          const logs = [];
          let figCount = 0;
          let tblCount = 0;
          const fmt = (a) => {
            if (typeof a === "string") return a;
            try { return JSON.stringify(a); } catch (_) { return String(a); }
          };
          const toB64 = (str) => {
            const bytes = new TextEncoder().encode(String(str ?? ""));
            const chunks = [];
            for (let i = 0; i < bytes.length; i += 0x8000) {
              chunks.push(String.fromCharCode.apply(null, bytes.subarray(i, i + 0x8000)));
            }
            return btoa(chunks.join(""));
          };
          const escXml = (v) => String(v ?? "").replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;").replace(/"/g, "&quot;");
          const PALETTE = ["#2563EB", "#7C3AED", "#059669", "#D97706", "#E11D48", "#0891B2", "#4F46E5", "#0F766E"];

          const PBrainViz = {
            svg: function(svgMarkup, title, width, height) {
              const s = String(svgMarkup || "").trim();
              if (!s.includes("<svg")) return;
              figCount += 1;
              const w = Math.max(240, Number(width) || 720);
              const h = Math.max(180, Number(height) || 420);
              logs.push("${PLOT_SVG_MARKER_PREFIX}" + figCount + ":" + w + "x" + h + ":" + toB64(title || ("JS Figure " + figCount)) + ":" + toB64(s));
            },
            table: function(title, columns, rows) {
              tblCount += 1;
              const cols = Array.isArray(columns) ? columns.map(String) : [];
              const rws = Array.isArray(rows) ? rows.slice(0, 60).map(r => Array.isArray(r) ? r.map(c => String(c ?? "")) : [String(r ?? "")]) : [];
              const payload = { title: String(title || ("JS Table " + tblCount)), columns: cols, rows: rws, totalRows: rws.length, totalCols: cols.length, truncated: Array.isArray(rows) && rows.length > 60 };
              logs.push("${TABLE_MARKER_PREFIX}" + tblCount + ":" + toB64(JSON.stringify(payload)));
            },
            barChart: function(labels, values, opts) {
              const o = opts || {};
              const W = Number(o.width) || 740, H = Number(o.height) || 420;
              const padL = 62, padR = 24, padT = 48, padB = 56;
              const pw = W - padL - padR, ph = H - padT - padB;
              const lbls = Array.isArray(labels) ? labels.map(String) : [];
              const vals = (Array.isArray(values) ? values : []).map(Number);
              if (!vals.length) return;
              const maxV = Math.max(0, ...vals.filter(Number.isFinite)) || 1;
              const minV = Math.min(0, ...vals.filter(Number.isFinite));
              const span = (maxV - minV) || 1;
              const step = pw / vals.length;
              const bw = Math.max(14, Math.min(64, step * 0.64));
              const title = o.title || "Bar Chart";
              let out = ['<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ' + W + ' ' + H + '" width="' + W + '" height="' + H + '" style="background:#ffffff;font-family:system-ui,sans-serif;">'];
              out.push('<rect width="' + W + '" height="' + H + '" fill="#ffffff" rx="12"/>');
              out.push('<text x="' + (W / 2) + '" y="28" text-anchor="middle" font-size="16" font-weight="700" fill="#0f172a">' + escXml(title) + '</text>');
              for (let g = 0; g <= 4; g++) {
                const v = minV + (g / 4) * span;
                const y = padT + ph - ((v - minV) / span) * ph;
                out.push('<line x1="' + padL + '" y1="' + y.toFixed(1) + '" x2="' + (W - padR) + '" y2="' + y.toFixed(1) + '" stroke="#e2e8f0" stroke-dasharray="3,3"/>');
                out.push('<text x="' + (padL - 8) + '" y="' + (y + 4).toFixed(1) + '" text-anchor="end" font-size="11" fill="#64748b">' + Number(v.toFixed(1)) + '</text>');
              }
              const zeroY = padT + ph - ((0 - minV) / span) * ph;
              out.push('<line x1="' + padL + '" y1="' + zeroY.toFixed(1) + '" x2="' + (W - padR) + '" y2="' + zeroY.toFixed(1) + '" stroke="#94a3b8" stroke-width="1.5"/>');
              vals.forEach((v, i) => {
                if (!Number.isFinite(v)) return;
                const bx = padL + i * step + (step - bw) / 2;
                const valY = padT + ph - ((v - minV) / span) * ph;
                const by = Math.min(valY, zeroY);
                const bh = Math.max(2, Math.abs(zeroY - valY));
                const col = Array.isArray(o.colors) ? (o.colors[i % o.colors.length]) : (o.color || PALETTE[i % PALETTE.length]);
                out.push('<rect x="' + bx.toFixed(1) + '" y="' + by.toFixed(1) + '" width="' + bw.toFixed(1) + '" height="' + bh.toFixed(1) + '" rx="5" fill="' + escXml(col) + '"/>');
                out.push('<text x="' + (bx + bw / 2).toFixed(1) + '" y="' + (by - 6).toFixed(1) + '" text-anchor="middle" font-size="11" font-weight="700" fill="#0f172a">' + Number(v.toFixed(2)) + '</text>');
                out.push('<text x="' + (bx + bw / 2).toFixed(1) + '" y="' + (H - 28) + '" text-anchor="middle" font-size="11" fill="#334155">' + escXml((lbls[i] || ("Item " + (i + 1))).slice(0, 14)) + '</text>');
              });
              if (o.xLabel) out.push('<text x="' + (padL + pw / 2) + '" y="' + (H - 8) + '" text-anchor="middle" font-size="12" font-weight="600" fill="#475569">' + escXml(o.xLabel) + '</text>');
              if (o.yLabel) out.push('<text x="16" y="' + (padT + ph / 2) + '" text-anchor="middle" font-size="12" font-weight="600" fill="#475569" transform="rotate(-90 16 ' + (padT + ph / 2) + ')">' + escXml(o.yLabel) + '</text>');
              out.push("</svg>");
              PBrainViz.svg(out.join(""), title, W, H);
            },
            lineChart: function(labels, seriesOrValues, opts) {
              const o = opts || {};
              const W = Number(o.width) || 740, H = Number(o.height) || 420;
              const padL = 62, padR = 24, padT = 54, padB = 56;
              const pw = W - padL - padR, ph = H - padT - padB;
              const lbls = Array.isArray(labels) ? labels.map(String) : [];
              const series = (Array.isArray(seriesOrValues) && seriesOrValues.length && typeof seriesOrValues[0] === "object" && seriesOrValues[0] !== null)
                ? seriesOrValues
                : [{ name: o.seriesName || "Series 1", values: Array.isArray(seriesOrValues) ? seriesOrValues : [], color: o.color || PALETTE[0] }];
              const allNums = [];
              series.forEach(s => (s.values || []).forEach(v => { const n = Number(v); if (Number.isFinite(n)) allNums.push(n); }));
              if (!allNums.length) return;
              let minV = Math.min(...allNums), maxV = Math.max(...allNums);
              if (maxV === minV) { maxV += 1; minV -= 1; }
              const span = maxV - minV;
              const title = o.title || "Line Chart";
              let out = ['<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ' + W + ' ' + H + '" width="' + W + '" height="' + H + '" style="background:#ffffff;font-family:system-ui,sans-serif;">'];
              out.push('<rect width="' + W + '" height="' + H + '" fill="#ffffff" rx="12"/>');
              out.push('<text x="' + (W / 2) + '" y="26" text-anchor="middle" font-size="16" font-weight="700" fill="#0f172a">' + escXml(title) + '</text>');
              for (let g = 0; g <= 4; g++) {
                const v = minV + (g / 4) * span;
                const y = padT + ph - (g / 4) * ph;
                out.push('<line x1="' + padL + '" y1="' + y.toFixed(1) + '" x2="' + (W - padR) + '" y2="' + y.toFixed(1) + '" stroke="#e2e8f0" stroke-dasharray="3,3"/>');
                out.push('<text x="' + (padL - 8) + '" y="' + (y + 4).toFixed(1) + '" text-anchor="end" font-size="11" fill="#64748b">' + Number(v.toFixed(1)) + '</text>');
              }
              const maxLen = Math.max(lbls.length, ...series.map(s => (s.values || []).length), 1);
              for (let i = 0; i < maxLen; i++) {
                if (maxLen > 10 && i % Math.ceil(maxLen / 8) !== 0 && i !== maxLen - 1) continue;
                const x = padL + (maxLen <= 1 ? pw / 2 : (i / (maxLen - 1)) * pw);
                out.push('<text x="' + x.toFixed(1) + '" y="' + (H - 28) + '" text-anchor="middle" font-size="11" fill="#475569">' + escXml(lbls[i] || String(i + 1)) + '</text>');
              }
              series.forEach((s, si) => {
                const vals = (s.values || []).map(Number);
                const col = s.color || PALETTE[si % PALETTE.length];
                const pts = [];
                vals.forEach((v, i) => {
                  if (!Number.isFinite(v)) return;
                  const x = padL + (vals.length <= 1 ? pw / 2 : (i / (vals.length - 1)) * pw);
                  const y = padT + ph - ((v - minV) / span) * ph;
                  pts.push(x.toFixed(1) + "," + y.toFixed(1));
                });
                if (pts.length > 1) out.push('<polyline points="' + pts.join(" ") + '" fill="none" stroke="' + escXml(col) + '" stroke-width="3" stroke-linejoin="round" stroke-linecap="round"/>');
                vals.forEach((v, i) => {
                  if (!Number.isFinite(v)) return;
                  const x = padL + (vals.length <= 1 ? pw / 2 : (i / (vals.length - 1)) * pw);
                  const y = padT + ph - ((v - minV) / span) * ph;
                  out.push('<circle cx="' + x.toFixed(1) + '" cy="' + y.toFixed(1) + '" r="4.5" fill="#ffffff" stroke="' + escXml(col) + '" stroke-width="2.5"/>');
                });
              });
              if (series.length > 1) {
                let lx = padL;
                series.forEach((s, si) => {
                  const col = s.color || PALETTE[si % PALETTE.length];
                  out.push('<rect x="' + lx + '" y="35" width="12" height="12" rx="3" fill="' + escXml(col) + '"/>');
                  out.push('<text x="' + (lx + 16) + '" y="45" font-size="11" font-weight="600" fill="#334155">' + escXml(s.name || ("Series " + (si + 1))) + '</text>');
                  lx += Math.max(85, String(s.name || "").length * 7 + 30);
                });
              }
              if (o.xLabel) out.push('<text x="' + (padL + pw / 2) + '" y="' + (H - 8) + '" text-anchor="middle" font-size="12" font-weight="600" fill="#475569">' + escXml(o.xLabel) + '</text>');
              if (o.yLabel) out.push('<text x="16" y="' + (padT + ph / 2) + '" text-anchor="middle" font-size="12" font-weight="600" fill="#475569" transform="rotate(-90 16 ' + (padT + ph / 2) + ')">' + escXml(o.yLabel) + '</text>');
              out.push("</svg>");
              PBrainViz.svg(out.join(""), title, W, H);
            },
            scatterPlot: function(points, opts) {
              const o = opts || {};
              const W = Number(o.width) || 740, H = Number(o.height) || 420;
              const padL = 62, padR = 24, padT = 48, padB = 56;
              const pw = W - padL - padR, ph = H - padT - padB;
              const pts = (Array.isArray(points) ? points : []).map(p => Array.isArray(p) ? { x: Number(p[0]), y: Number(p[1]), label: p[2] || "", group: p[3] || "" } : { x: Number(p.x), y: Number(p.y), label: p.label || "", group: p.group || "" }).filter(p => Number.isFinite(p.x) && Number.isFinite(p.y));
              if (!pts.length) return;
              let minX = Math.min(...pts.map(p => p.x)), maxX = Math.max(...pts.map(p => p.x));
              let minY = Math.min(...pts.map(p => p.y)), maxY = Math.max(...pts.map(p => p.y));
              if (maxX === minX) { maxX += 1; minX -= 1; }
              if (maxY === minY) { maxY += 1; minY -= 1; }
              const title = o.title || "Scatter Plot";
              const groups = Array.from(new Set(pts.map(p => p.group || "Data")));
              let out = ['<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ' + W + ' ' + H + '" width="' + W + '" height="' + H + '" style="background:#ffffff;font-family:system-ui,sans-serif;">'];
              out.push('<rect width="' + W + '" height="' + H + '" fill="#ffffff" rx="12"/>');
              out.push('<text x="' + (W / 2) + '" y="28" text-anchor="middle" font-size="16" font-weight="700" fill="#0f172a">' + escXml(title) + '</text>');
              for (let g = 0; g <= 4; g++) {
                const vy = minY + (g / 4) * (maxY - minY);
                const py = padT + ph - (g / 4) * ph;
                out.push('<line x1="' + padL + '" y1="' + py.toFixed(1) + '" x2="' + (W - padR) + '" y2="' + py.toFixed(1) + '" stroke="#e2e8f0" stroke-dasharray="3,3"/>');
                out.push('<text x="' + (padL - 8) + '" y="' + (py + 4).toFixed(1) + '" text-anchor="end" font-size="11" fill="#64748b">' + Number(vy.toFixed(1)) + '</text>');
                const vx = minX + (g / 4) * (maxX - minX);
                const px = padL + (g / 4) * pw;
                out.push('<text x="' + px.toFixed(1) + '" y="' + (H - 28) + '" text-anchor="middle" font-size="11" fill="#64748b">' + Number(vx.toFixed(1)) + '</text>');
              }
              pts.forEach(p => {
                const px = padL + ((p.x - minX) / (maxX - minX)) * pw;
                const py = padT + ph - ((p.y - minY) / (maxY - minY)) * ph;
                const gi = Math.max(0, groups.indexOf(p.group || "Data"));
                const col = o.color || PALETTE[gi % PALETTE.length];
                out.push('<circle cx="' + px.toFixed(1) + '" cy="' + py.toFixed(1) + '" r="6" fill="' + escXml(col) + '" fill-opacity="0.82" stroke="#ffffff" stroke-width="1.5"/>');
                if (p.label) out.push('<text x="' + (px + 8).toFixed(1) + '" y="' + (py + 4).toFixed(1) + '" font-size="10" fill="#334155">' + escXml(p.label) + '</text>');
              });
              if (o.xLabel) out.push('<text x="' + (padL + pw / 2) + '" y="' + (H - 8) + '" text-anchor="middle" font-size="12" font-weight="600" fill="#475569">' + escXml(o.xLabel) + '</text>');
              if (o.yLabel) out.push('<text x="16" y="' + (padT + ph / 2) + '" text-anchor="middle" font-size="12" font-weight="600" fill="#475569" transform="rotate(-90 16 ' + (padT + ph / 2) + ')">' + escXml(o.yLabel) + '</text>');
              out.push("</svg>");
              PBrainViz.svg(out.join(""), title, W, H);
            }
          };

          const fakeConsole = {
            log: (...args) => logs.push(args.map(fmt).join(" ")),
            info: (...args) => logs.push(args.map(fmt).join(" ")),
            warn: (...args) => logs.push("[WARN] " + args.map(fmt).join(" ")),
            error: (...args) => logs.push("[ERROR] " + args.map(fmt).join(" "))
          };
          const STDIN = ev.data.stdin || "";
          try {
            const fn = new Function("console", "STDIN", "PBrainViz", ev.data.code);
            const t0 = performance.now();
            fn(fakeConsole, STDIN, PBrainViz);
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
            compilerVersion: "Browser JS (ES2023 + PBrainViz)",
            stdout: d.stdout || "",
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

  // ============================================================================
  // Judge0 (Base64-Safe), Wandbox & Codapi Providers + Optimization Controls
  // ============================================================================
  const PROVIDER_INFO = {
    browser_js: { label: "Browser JS Worker", type: "local", requiresAuth: false },
    browser_html: { label: "Browser HTML5/CSS3 Renderer", type: "local", requiresAuth: false },
    pyodide: { label: "Pyodide (WebAssembly)", type: "local_wasm", requiresAuth: false },
    sql_js: { label: "sql.js (WebAssembly)", type: "local_wasm", requiresAuth: false },
    judge0_ce: { label: "Judge0 CE (Public)", type: "direct_public", requiresAuth: false, endpoint: DEFAULT_JUDGE0_URL },
    judge0_extra_ce: { label: "Judge0 Extra CE (Public)", type: "direct_public", requiresAuth: false, endpoint: EXTRA_JUDGE0_URL },
    judge0_proxy: { label: "Configured Compiler Proxy", type: "optional_proxy", requiresAuth: true },
    wandbox: { label: "Wandbox (Public Backup)", type: "direct_public", requiresAuth: false, endpoint: WANDBOX_BASE_URL },
    codapi: { label: "Codapi (Public Backup)", type: "direct_public", requiresAuth: false, endpoint: CODAPI_EXEC_URL }
  };

  const MIN_REMOTE_INTERVAL_MS = 1200;
  let lastRemoteRequestAt = 0;
  const providerCooldownUntil = new Map();
  const activeRemoteControllers = new Set();
  const inFlightSubmissions = new Map();

  function monitorCall(method, ...args) {
    try {
      if (typeof PBrainApiMonitor !== "undefined" && typeof PBrainApiMonitor[method] === "function") {
        PBrainApiMonitor[method](...args);
      }
    } catch (_) {}
  }

  function makeAbortError(message = "Execution cancelled by user.") {
    const err = new Error(message);
    err.name = "AbortError";
    err.isCancelled = true;
    return err;
  }

  function isAbortError(err) {
    return !!(err && (err.name === "AbortError" || err.isCancelled === true));
  }

  function getRemainingCooldownMs(serviceKey) {
    const until = providerCooldownUntil.get(serviceKey) || 0;
    return Math.max(0, until - Date.now());
  }

  function parseRetryAfterSec(resp) {
    try {
      const raw = resp && resp.headers && typeof resp.headers.get === "function"
        ? resp.headers.get("Retry-After")
        : null;
      if (raw != null && raw !== "") {
        const secs = Number(raw);
        if (Number.isFinite(secs) && secs > 0) {
          return Math.min(60, Math.max(2, Math.ceil(secs)));
        }
      }
    } catch (_) {}
    return 8;
  }

  function recordRateLimitCooldown(serviceKey, resp) {
    const retryAfterSec = parseRetryAfterSec(resp);
    providerCooldownUntil.set(serviceKey, Date.now() + retryAfterSec * 1000);
    return retryAfterSec;
  }

  function makeRateLimitError(providerName, serviceKey, retryAfterSec) {
    const err = new Error(`${providerName} is rate-limited (HTTP 429). Please wait about ${retryAfterSec}s before trying again.`);
    err.isRateLimited = true;
    err.retryAfterSec = retryAfterSec;
    err.serviceKey = serviceKey;
    return err;
  }

  function sleepWithSignal(ms, signal) {
    if (signal && signal.aborted) return Promise.reject(makeAbortError());
    return new Promise((resolve, reject) => {
      let onAbort = null;
      const timer = setTimeout(() => {
        if (signal && onAbort) {
          try { signal.removeEventListener("abort", onAbort); } catch (_) {}
        }
        resolve();
      }, ms);
      if (signal && typeof signal.addEventListener === "function") {
        onAbort = () => {
          clearTimeout(timer);
          reject(makeAbortError());
        };
        signal.addEventListener("abort", onAbort, { once: true });
      }
    });
  }

  async function waitThrottleSlot(serviceKey, signal) {
    if (signal && signal.aborted) throw makeAbortError();
    const elapsed = Date.now() - lastRemoteRequestAt;
    if (lastRemoteRequestAt > 0 && elapsed < MIN_REMOTE_INTERVAL_MS) {
      const waitMs = MIN_REMOTE_INTERVAL_MS - elapsed;
      monitorCall("recordCompilerThrottled", serviceKey, waitMs);
      await sleepWithSignal(waitMs, signal);
    }
    if (signal && signal.aborted) throw makeAbortError();
    lastRemoteRequestAt = Date.now();
  }

  function cancelActiveExecution() {
    let count = 0;
    const controllers = Array.from(activeRemoteControllers);
    activeRemoteControllers.clear();
    for (const ctrl of controllers) {
      count++;
      try { ctrl.abort(); } catch (_) {}
    }
    if (count > 0) {
      monitorCall("recordCompilerCancelled", "compiler");
    }
    return count;
  }

  async function fetchWithTimeout(url, options, timeoutMs = 28000, externalSignal = null) {
    if (externalSignal && externalSignal.aborted) {
      throw makeAbortError();
    }
    const ctrl = new AbortController();
    let timedOut = false;
    activeRemoteControllers.add(ctrl);
    const id = setTimeout(() => {
      timedOut = true;
      ctrl.abort();
    }, timeoutMs);
    const onExternalAbort = () => ctrl.abort();
    if (externalSignal && typeof externalSignal.addEventListener === "function") {
      externalSignal.addEventListener("abort", onExternalAbort, { once: true });
    }
    try {
      return await fetch(url, { ...options, signal: ctrl.signal });
    } catch (err) {
      if (externalSignal && externalSignal.aborted) {
        throw makeAbortError();
      }
      if (timedOut) {
        const timeoutErr = new Error(`Request timed out after ${Math.round(timeoutMs / 1000)}s`);
        timeoutErr.isTimeout = true;
        throw timeoutErr;
      }
      throw err;
    } finally {
      clearTimeout(id);
      activeRemoteControllers.delete(ctrl);
      if (externalSignal && typeof externalSignal.removeEventListener === "function") {
        try { externalSignal.removeEventListener("abort", onExternalAbort); } catch (_) {}
      }
    }
  }

  async function tryJudge0(baseUrl, languageId, code, stdin, cfg, providerName, externalSignal = null, serviceKey = "judge0_ce") {
    const checked = validateCompilerEndpoint(baseUrl);
    if (!checked.ok) {
      throw new Error(`${providerName} blocked: ${checked.error}`);
    }
    const remMs = getRemainingCooldownMs(serviceKey);
    if (remMs > 0) {
      const waitSec = Math.ceil(remMs / 1000);
      monitorCall("recordCompilerThrottled", serviceKey, remMs);
      throw makeRateLimitError(providerName, serviceKey, waitSec);
    }

    const cleanBase = checked.url;
    // Never attach private third-party API keys from browser code; authenticated keys stay server-side.
    const headers = { "Content-Type": "application/json" };

    await waitThrottleSlot(serviceKey, externalSignal);

    let resp;
    try {
      resp = await fetchWithTimeout(`${cleanBase}/submissions?base64_encoded=true&wait=true`, {
        method: "POST",
        headers,
        body: JSON.stringify({
          language_id: languageId,
          source_code: utf8ToBase64(code),
          stdin: utf8ToBase64(stdin || "")
        })
      }, 28000, externalSignal);
    } catch (err) {
      if (isAbortError(err)) throw err;
      monitorCall("recordCompilerSubmission", serviceKey, 0, true);
      throw err;
    }

    if (resp.status === 429) {
      const waitSec = recordRateLimitCooldown(serviceKey, resp);
      monitorCall("recordCompilerSubmission", serviceKey, 429, true);
      throw makeRateLimitError(providerName, serviceKey, waitSec);
    }

    if (!resp.ok) {
      monitorCall("recordCompilerSubmission", serviceKey, resp.status, true);
      throw new Error(`${providerName} HTTP ${resp.status}`);
    }
    monitorCall("recordCompilerSubmission", serviceKey, resp.status, false);

    let data = await resp.json();
    if (data && data.token && (!data.status || data.status.id <= 2)) {
      for (let i = 0; i < 25; i++) {
        await sleepWithSignal(900, externalSignal);
        const poll = await fetchWithTimeout(
          `${cleanBase}/submissions/${encodeURIComponent(data.token)}?base64_encoded=true`,
          { headers },
          12000,
          externalSignal
        );
        monitorCall("recordHttpRequest", serviceKey, {
          failed: !poll.ok,
          status: poll.status,
          label: "judge0_poll"
        });
        if (poll.status === 429) {
          recordRateLimitCooldown(serviceKey, poll);
          break;
        }
        if (!poll.ok) break;
        data = await poll.json();
        if (data.status && data.status.id > 2) break;
      }
    }

    const statusId = data?.status?.id || 0;
    const statusDesc = data?.status?.description || "Completed";
    const stdout = base64ToUtf8(data?.stdout || "");
    const compileError = base64ToUtf8(data?.compile_output || "");
    const stderrTxt = base64ToUtf8(data?.stderr || "");
    const msgTxt = base64ToUtf8(data?.message || "");
    const runtimeError = [stderrTxt, msgTxt].filter(Boolean).join("\n");
    const ok = statusId === 3 && !compileError;
    const exitCode = typeof data?.exit_code === "number" ? data.exit_code : (ok ? 0 : 1);

    return {
      success: ok,
      exitCode,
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

  async function tryWandbox(langId, code, stdin, externalSignal = null) {
    const serviceKey = "wandbox";
    const remMs = getRemainingCooldownMs(serviceKey);
    if (remMs > 0) {
      const waitSec = Math.ceil(remMs / 1000);
      monitorCall("recordCompilerThrottled", serviceKey, remMs);
      throw makeRateLimitError("Wandbox Backup", serviceKey, waitSec);
    }

    if (!wandboxCatalog || (Date.now() - wandboxFetchedAt) > 10 * 60 * 1000) {
      let catResp;
      try {
        catResp = await fetchWithTimeout(`${WANDBOX_BASE_URL}/api/list.json`, { method: "GET" }, 12000, externalSignal);
      } catch (err) {
        if (isAbortError(err)) throw err;
        monitorCall("recordHttpRequest", serviceKey, { failed: true, status: 0, label: "catalog" });
        throw err;
      }
      monitorCall("recordHttpRequest", serviceKey, { failed: !catResp.ok, status: catResp.status, label: "catalog" });
      if (catResp.status === 429) {
        const waitSec = recordRateLimitCooldown(serviceKey, catResp);
        throw makeRateLimitError("Wandbox Backup", serviceKey, waitSec);
      }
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

    await waitThrottleSlot(serviceKey, externalSignal);

    let resp;
    try {
      resp = await fetchWithTimeout(`${WANDBOX_BASE_URL}/api/compile.json`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ compiler: compiler.name, code: prepared, stdin: stdin || "" })
      }, 24000, externalSignal);
    } catch (err) {
      if (isAbortError(err)) throw err;
      monitorCall("recordCompilerSubmission", serviceKey, 0, true);
      throw err;
    }

    if (resp.status === 429) {
      const waitSec = recordRateLimitCooldown(serviceKey, resp);
      monitorCall("recordCompilerSubmission", serviceKey, 429, true);
      throw makeRateLimitError("Wandbox Backup", serviceKey, waitSec);
    }
    if (!resp.ok) {
      monitorCall("recordCompilerSubmission", serviceKey, resp.status, true);
      throw new Error(`Wandbox compile HTTP ${resp.status}`);
    }
    monitorCall("recordCompilerSubmission", serviceKey, resp.status, false);

    const body = await resp.json();
    const ok = (body.status === "0" || (!body.status && !body.signal && !body.compiler_error && !body.program_error));
    const parsedExit = body.status !== undefined && body.status !== null && body.status !== "" && !Number.isNaN(Number(body.status))
      ? Number(body.status)
      : (ok ? 0 : 1);
    const seenMarkerLines = new Set();
    const collectedMarkers = [];
    const collectUniqueMarkers = (list) => {
      for (let i = 0; i < list.length; i++) {
        const mk = list[i];
        if (mk && !seenMarkerLines.has(mk)) {
          seenMarkerLines.add(mk);
          collectedMarkers.push(mk);
        }
      }
    };
    const outSplit = extractAndStripInternalMarkers(body.program_output || "");
    const errSplit = extractAndStripInternalMarkers(body.program_error || "");
    const msgSplit = (!body.program_output && body.program_message)
      ? extractAndStripInternalMarkers(body.program_message)
      : { cleanText: "", markers: [] };
    collectUniqueMarkers(outSplit.markers);
    collectUniqueMarkers(errSplit.markers);
    collectUniqueMarkers(msgSplit.markers);

    const combinedStdoutParts = [];
    if (outSplit.cleanText) combinedStdoutParts.push(outSplit.cleanText);
    if (collectedMarkers.length) combinedStdoutParts.push(collectedMarkers.join("\n"));

    const rawErrParts = [errSplit.cleanText.trim(), body.signal ? `Signal: ${body.signal}` : ""].filter(Boolean);
    if (!rawErrParts.length && !outSplit.cleanText.trim() && msgSplit.cleanText.trim()) {
      rawErrParts.push(msgSplit.cleanText.trim());
    }
    return {
      success: ok,
      exitCode: parsedExit,
      provider: "Wandbox Backup",
      compilerVersion: compiler["display-name"] || compiler.name,
      stdout: combinedStdoutParts.join("\n"),
      compileError: stripInternalPlotArtifacts([body.compiler_error || "", body.compiler_message || ""].filter(Boolean).join("\n")),
      runtimeError: rawErrParts.join("\n"),
      time: null
    };
  }

  async function tryCodapi(langSpec, code, stdin, cfg, externalSignal = null) {
    const serviceKey = "codapi";
    if (!langSpec.codapi) throw new Error(`Codapi unsupported for ${langSpec.id}`);
    if (stdin && stdin.trim() && langSpec.id !== "python") {
      throw new Error("Codapi skipped: custom stdin stream not supported for non-Python sandboxes.");
    }
    const remMs = getRemainingCooldownMs(serviceKey);
    if (remMs > 0) {
      const waitSec = Math.ceil(remMs / 1000);
      monitorCall("recordCompilerThrottled", serviceKey, remMs);
      throw makeRateLimitError("Codapi Backup", serviceKey, waitSec);
    }

    let prepared = code;
    if (langSpec.id === "python" && stdin && stdin.trim()) {
      prepared = `import sys as _pb_sys, io as _pb_io\n_pb_sys.stdin = _pb_io.StringIO(${JSON.stringify(stdin)})\n` + code;
    }
    const fileKey = langSpec.id === "java" ? "Main.java" : langSpec.id === "kotlin" ? "Main.kt" : "";
    const checkedCodapi = validateCompilerEndpoint(CODAPI_EXEC_URL);
    if (!checkedCodapi.ok) throw new Error(checkedCodapi.error);
    const headers = { "Content-Type": "application/json" };

    await waitThrottleSlot(serviceKey, externalSignal);

    let resp;
    try {
      resp = await fetchWithTimeout(checkedCodapi.url, {
        method: "POST",
        headers,
        body: JSON.stringify({ sandbox: langSpec.codapi, command: "run", files: { [fileKey]: prepared } })
      }, 24000, externalSignal);
    } catch (err) {
      if (isAbortError(err)) throw err;
      monitorCall("recordCompilerSubmission", serviceKey, 0, true);
      throw err;
    }

    if (resp.status === 429) {
      const waitSec = recordRateLimitCooldown(serviceKey, resp);
      monitorCall("recordCompilerSubmission", serviceKey, 429, true);
      throw makeRateLimitError("Codapi Backup", serviceKey, waitSec);
    }
    if (!resp.ok) {
      monitorCall("recordCompilerSubmission", serviceKey, resp.status, true);
      throw new Error(`Codapi HTTP ${resp.status}`);
    }
    monitorCall("recordCompilerSubmission", serviceKey, resp.status, false);

    const body = await resp.json();
    const ok = !!body.ok;
    const exitCode = typeof body.exit_code === "number" ? body.exit_code : (ok ? 0 : 1);
    return {
      success: ok,
      exitCode,
      provider: "Codapi Backup",
      compilerVersion: `Codapi (${langSpec.codapi})`,
      stdout: body.stdout || "",
      compileError: !ok && /(error:|syntax error|cannot find symbol)/i.test(body.stderr || "") ? (body.stderr || "") : "",
      runtimeError: ok ? (body.stderr || "") : (!/(error:|syntax error|cannot find symbol)/i.test(body.stderr || "") ? (body.stderr || "") : ""),
      time: body.duration != null ? `${(body.duration / 1000).toFixed(3)}s` : null
    };
  }

  // ============================================================================
  // Lazy CDN WebAssembly Fallbacks (Pyodide for Python + sql.js for SQLite)
  // ============================================================================
  function loadExternalScriptOnce(src, globalCheck, integrityHash) {
    if (typeof globalCheck === "function" && globalCheck()) return Promise.resolve();
    if (typeof document === "undefined") {
      return Promise.reject(new Error("Browser DOM unavailable for WebAssembly CDN fallback."));
    }
    const existing = Array.from(document.querySelectorAll("script[src]")).find(s => s.src === src);
    if (existing) {
      if (typeof globalCheck === "function" && globalCheck()) return Promise.resolve();
      return new Promise((resolve, reject) => {
        existing.addEventListener("load", () => resolve(), { once: true });
        existing.addEventListener("error", () => reject(new Error(`Failed to load ${src}`)), { once: true });
      });
    }
    return new Promise((resolve, reject) => {
      const s = document.createElement("script");
      s.src = src;
      s.async = true;
      s.crossOrigin = "anonymous";
      if (integrityHash) s.integrity = integrityHash;
      s.onload = () => resolve();
      s.onerror = () => reject(new Error(`Failed to load ${src}`));
      document.head.appendChild(s);
    });
  }

  async function ensurePyodideLoaded() {
    if (pyodideInstancePromise) return pyodideInstancePromise;
    pyodideInstancePromise = (async () => {
      await loadExternalScriptOnce(PYODIDE_CDN_JS, () => typeof globalThis.loadPyodide === "function", PYODIDE_CDN_SRI);
      if (typeof globalThis.loadPyodide !== "function") {
        throw new Error("Pyodide bootstrap did not expose loadPyodide.");
      }
      return await globalThis.loadPyodide({ indexURL: PYODIDE_INDEX_URL });
    })().catch(err => {
      pyodideInstancePromise = null;
      throw err;
    });
    return pyodideInstancePromise;
  }

  async function tryPyodide(preparedCode, rawCode, stdin) {
    const pyodide = await ensurePyodideLoaded();
    const mods = extractImportedRootModules(rawCode);
    const builtinMap = {
      numpy: "numpy",
      pandas: "pandas",
      scipy: "scipy",
      matplotlib: "matplotlib",
      pylab: "matplotlib",
      mpl_toolkits: "matplotlib",
      sklearn: "scikit-learn",
      scikit_learn: "scikit-learn",
      sympy: "sympy",
      pil: "pillow",
      yaml: "pyyaml",
      bs4: "beautifulsoup4",
      cv2: "opencv-python"
    };
    const toLoad = new Set();
    mods.forEach(m => {
      if (builtinMap[m]) toLoad.add(builtinMap[m]);
      if (m === "seaborn") {
        toLoad.add("matplotlib");
        toLoad.add("pandas");
        toLoad.add("numpy");
      }
    });
    if (toLoad.size) {
      await pyodide.loadPackage(Array.from(toLoad));
    }
    if (mods.has("seaborn") || mods.has("plotly") || mods.has("statsmodels") || mods.has("openpyxl")) {
      const purePkgs = ["seaborn", "plotly", "statsmodels", "openpyxl"].filter(p => mods.has(p));
      try {
        await pyodide.loadPackage(["micropip"]);
        const micropip = pyodide.pyimport("micropip");
        await micropip.install(purePkgs);
      } catch (_) {
        // Ignore here so authentic Python ImportError is surfaced if unavailable
      }
    }

    const t0 = performance.now();
    const b64Source = utf8ToBase64(preparedCode);
    const b64Stdin = utf8ToBase64(stdin || "");
    const runner = `
import sys as _pbd_sys, io as _pbd_io, base64 as _pbd_b64, traceback as _pbd_tb
_pbd_out = _pbd_io.StringIO()
_pbd_err = _pbd_io.StringIO()
_pbd_old_out, _pbd_old_err, _pbd_old_in = _pbd_sys.stdout, _pbd_sys.stderr, _pbd_sys.stdin
_pbd_sys.stdout = _pbd_out
_pbd_sys.stderr = _pbd_err
_pbd_sys.stdin = _pbd_io.StringIO(_pbd_b64.b64decode("${b64Stdin}").decode("utf-8"))
_pbd_ok = True
try:
    _pbd_src = _pbd_b64.b64decode("${b64Source}").decode("utf-8")
    _pbd_ns = {"__name__": "__main__", "__file__": "main.py"}
    exec(compile(_pbd_src, "main.py", "exec"), _pbd_ns, _pbd_ns)
except BaseException:
    _pbd_ok = False
    _pbd_tb.print_exc(file=_pbd_err)
finally:
    _pbd_sys.stdout = _pbd_old_out
    _pbd_sys.stderr = _pbd_old_err
    _pbd_sys.stdin = _pbd_old_in
(_pbd_ok, _pbd_out.getvalue(), _pbd_err.getvalue())
`;
    const tuple = await pyodide.runPythonAsync(runner);
    const jsTuple = typeof tuple?.toJs === "function" ? tuple.toJs() : tuple;
    if (typeof tuple?.destroy === "function") try { tuple.destroy(); } catch (_) {}
    const ok = Boolean(jsTuple[0]);
    const stdout = String(jsTuple[1] || "");
    const stderr = String(jsTuple[2] || "");
    const dt = ((performance.now() - t0) / 1000).toFixed(3);
    return {
      success: ok,
      provider: "Pyodide WebAssembly (Browser Fallback)",
      compilerVersion: "Python 3.12 (In-Browser Pyodide)",
      stdout,
      compileError: "",
      runtimeError: stderr,
      time: `${dt}s`
    };
  }

  async function ensureSqlJsLoaded() {
    if (sqlJsPromise) return sqlJsPromise;
    sqlJsPromise = (async () => {
      await loadExternalScriptOnce(`${SQLJS_CDN_BASE}sql-wasm.js`, () => typeof globalThis.initSqlJs === "function", SQLJS_WASM_JS_SRI);
      if (typeof globalThis.initSqlJs !== "function") {
        throw new Error("sql.js CDN script did not expose initSqlJs.");
      }
      return await globalThis.initSqlJs({ locateFile: file => `${SQLJS_CDN_BASE}${file}` });
    })().catch(err => {
      sqlJsPromise = null;
      throw err;
    });
    return sqlJsPromise;
  }

  async function trySqlJs(rawCode) {
    const SQL = await ensureSqlJsLoaded();
    const t0 = performance.now();
    const db = new SQL.Database();
    try {
      const results = db.exec(String(rawCode || ""));
      const stdoutLines = [];
      let tblIdx = 0;
      if (results && results.length) {
        results.forEach((res) => {
          tblIdx += 1;
          const cols = Array.isArray(res.columns) ? res.columns : [];
          const rows = Array.isArray(res.values) ? res.values.map(r => r.map(v => v === null ? "NULL" : String(v))) : [];
          stdoutLines.push(cols.join(" | "));
          stdoutLines.push(cols.map(() => "---").join(" | "));
          rows.forEach(r => stdoutLines.push(r.join(" | ")));
          stdoutLines.push("");
          const payload = {
            title: `SQLite Result Set ${tblIdx}`,
            columns: cols,
            rows: rows.slice(0, 100),
            totalRows: rows.length,
            totalCols: cols.length,
            truncated: rows.length > 100
          };
          stdoutLines.push(`${TABLE_MARKER_PREFIX}${tblIdx}:${utf8ToBase64(JSON.stringify(payload))}`);
        });
      } else {
        stdoutLines.push("(SQL statements executed cleanly; 0 result rows returned)");
      }
      const dt = ((performance.now() - t0) / 1000).toFixed(3);
      return {
        success: true,
        provider: "sql.js SQLite WebAssembly (Browser Fallback)",
        compilerVersion: "SQLite 3 (In-Browser WASM)",
        stdout: stdoutLines.join("\n"),
        compileError: "",
        runtimeError: "",
        time: `${dt}s`
      };
    } catch (err) {
      return {
        success: false,
        provider: "sql.js SQLite WebAssembly (Browser Fallback)",
        compilerVersion: "SQLite 3 (In-Browser WASM)",
        stdout: "",
        compileError: "",
        runtimeError: err?.message || String(err),
        time: "0.001s"
      };
    } finally {
      try { db.close(); } catch (_) {}
    }
  }

  // ============================================================================
  // Main Execution Coordinator & Enrichment
  // ============================================================================
  function buildCancelledResult(langSpec) {
    return {
      success: false,
      cancelled: true,
      exitCode: -1,
      provider: "Cancelled",
      compilerVersion: langSpec.version,
      stdout: "",
      compileError: "",
      runtimeError: "Execution cancelled by user.",
      time: null
    };
  }

  async function executeRaw(langSpec, preparedCode, rawCode, stdin, options = {}) {
    const externalSignal = options && options.signal ? options.signal : null;
    if (externalSignal && externalSignal.aborted) {
      return buildCancelledResult(langSpec);
    }

    if (langSpec.id === "html") {
      return {
        success: true,
        exitCode: 0,
        isHtmlPreview: true,
        htmlContent: rawCode,
        provider: "Browser HTML5/CSS3 Renderer",
        compilerVersion: "Sandboxed Live Preview",
        stdout: "Live HTML & CSS rendered cleanly below.",
        compileError: "",
        runtimeError: "",
        time: "0.001s"
      };
    }

    const cfg = getConfig();
    if (langSpec.id === "javascript" && !needsRemoteNodeJs(rawCode, cfg)) {
      const jsRes = await executeJavaScriptWorker(rawCode, stdin);
      if (typeof jsRes.exitCode !== "number") jsRes.exitCode = jsRes.success ? 0 : 1;
      return jsRes;
    }

    const errors = [];
    const rateLimitErrors = [];
    let remoteAttemptCount = 0;
    const primaryUrl = (cfg.judge0Url && cfg.judge0Url.trim()) || DEFAULT_JUDGE0_URL;
    const pyMeta = langSpec.id === "python" ? analyzePythonCode(rawCode) : null;

    const recordErr = e => {
      if (e && e.isRateLimited) rateLimitErrors.push(e);
      errors.push(e && e.message ? e.message : String(e));
    };

    if (pyMeta && primaryUrl === DEFAULT_JUDGE0_URL && pyMeta.requiresMlRuntime && pyMeta.extraJudge0Id) {
      remoteAttemptCount++;
      try {
        const r = await tryJudge0(EXTRA_JUDGE0_URL, pyMeta.extraJudge0Id, preparedCode, stdin, cfg, "Judge0 Extra CE", externalSignal, "judge0_extra_ce");
        return { ...r, compilerVersion: `${pyMeta.runtimeLabel} • ${r.compilerVersion}` };
      } catch (e) {
        if (isAbortError(e)) return buildCancelledResult(langSpec);
        recordErr(e);
      }
    }

    if (pyMeta && pyMeta.requiresMlRuntime && !pyMeta.modules.some(m => PYTHON_DL_MODULES.has(m))) {
      try {
        return await tryPyodide(preparedCode, rawCode, stdin);
      } catch (e) {
        if (isAbortError(e)) return buildCancelledResult(langSpec);
        errors.push("Pyodide: " + (e.message || String(e)));
      }
    }

    if (langSpec.judge0Id) {
      remoteAttemptCount++;
      const isDefaultPrimary = primaryUrl === DEFAULT_JUDGE0_URL;
      const serviceKey = isDefaultPrimary ? "judge0_ce" : "judge0_proxy";
      try {
        return await tryJudge0(
          primaryUrl,
          langSpec.judge0Id,
          preparedCode,
          stdin,
          cfg,
          isDefaultPrimary ? "Judge0 CE" : "Custom Judge0",
          externalSignal,
          serviceKey
        );
      } catch (e) {
        if (isAbortError(e)) return buildCancelledResult(langSpec);
        recordErr(e);
      }
    }

    remoteAttemptCount++;
    try {
      return await tryWandbox(langSpec.id, preparedCode, stdin, externalSignal);
    } catch (e) {
      if (isAbortError(e)) return buildCancelledResult(langSpec);
      recordErr(e);
    }

    if (langSpec.codapi) {
      remoteAttemptCount++;
      try {
        return await tryCodapi(langSpec, preparedCode, stdin, cfg, externalSignal);
      } catch (e) {
        if (isAbortError(e)) return buildCancelledResult(langSpec);
        recordErr(e);
      }
    }

    if (langSpec.id === "python") {
      try {
        return await tryPyodide(preparedCode, rawCode, stdin);
      } catch (e) {
        if (isAbortError(e)) return buildCancelledResult(langSpec);
        errors.push("Pyodide: " + (e.message || String(e)));
      }
    }

    if (langSpec.id === "sql") {
      try {
        return await trySqlJs(rawCode);
      } catch (e) {
        if (isAbortError(e)) return buildCancelledResult(langSpec);
        errors.push("sql.js: " + (e.message || String(e)));
      }
    }

    const allRateLimited = remoteAttemptCount > 0 && rateLimitErrors.length >= remoteAttemptCount;
    if (allRateLimited) {
      const minWait = Math.min(...rateLimitErrors.map(e => e.retryAfterSec || 8));
      return {
        success: false,
        isRateLimited: true,
        isInfraError: true,
        retryAfterSec: minWait,
        exitCode: -1,
        provider: "Rate Limit Reached (HTTP 429)",
        compilerVersion: langSpec.version,
        stdout: "",
        compileError: "",
        runtimeError: `Public compiler services are temporarily rate-limited (HTTP 429). Please wait about ${minWait} seconds and try again.\n\nDetails: ${errors.join(" | ")}`,
        time: null
      };
    }

    return {
      success: false,
      isInfraError: true,
      isRateLimited: rateLimitErrors.length > 0,
      exitCode: -1,
      provider: "No Execution Backend Reachable",
      compilerVersion: langSpec.version,
      stdout: "",
      compileError: "",
      runtimeError: `Live execution could not reach external compiler APIs (${errors.join(" | ")}).\n\nPossible causes:\n• Browser offline or firewall blocking approved compiler APIs (ce.judge0.com, extra-ce.judge0.com, wandbox.org, api.codapi.org, cdn.jsdelivr.net)\n• Public API rate limit (429) or CORS restriction\n\nTip: Configure an authenticated server-side compiler proxy via window.PBRAIN_COMPILER_PROXY_URL in pbrain-config.js, or use Browser JS / HTML & CSS which run 100% locally.`,
      time: null
    };
  }

  function enrichExecutionResult(langSpec, rawCode, rawRes) {
    const rawStdout = String(rawRes.stdout || "");
    const extracted = extractVisualOutput(langSpec.id, rawStdout);

    let compileError = stripInternalPlotArtifacts(String(rawRes.compileError || "")).trim();
    let runtimeError = stripInternalPlotArtifacts(String(rawRes.runtimeError || "")).trim();
    if (!rawRes.success && runtimeError) {
      if (langSpec.id === "r") runtimeError = formatRError(runtimeError, rawCode, rawRes.compilerVersion);
      else if (langSpec.id === "python") runtimeError = formatMlPythonError(runtimeError, rawCode, rawRes.compilerVersion);
    }

    const cleanPlotError = stripInternalPlotArtifacts(extracted.plotErrorMessage || "").trim();
    if (cleanPlotError) {
      runtimeError = runtimeError
        ? `${runtimeError}\n\n${cleanPlotError}`
        : cleanPlotError;
    }

    const expectsGraph = expectingGraphOutput(langSpec.id, rawCode);
    const hasVisualPlots = extracted.plots.length > 0 || extracted.plotlyCharts.length > 0;
    let diagnosticHint = "";

    if (rawRes.success && expectsGraph && !hasVisualPlots) {
      if (langSpec.id === "r") {
        diagnosticHint = "R script completed, but no figure was captured. Call plot(), barplot(), hist(), boxplot(), pie(), or print(ggplot_obj) so a graphics page is rendered.";
      } else if (langSpec.id === "python") {
        diagnosticHint = "Python script completed, but no plot image or Plotly chart was captured. Call plt.show(), fig.savefig('out.png'), or fig.show().";
      } else if (langSpec.id === "javascript") {
        diagnosticHint = "JavaScript ran cleanly, but no PBrainViz figure was emitted. Call PBrainViz.barChart(...), lineChart(...), scatterPlot(...), or svg(...).";
      }
    }

    const exitCode = typeof rawRes.exitCode === "number"
      ? rawRes.exitCode
      : (rawRes.success ? 0 : (rawRes.cancelled || rawRes.isInfraError ? -1 : 1));

    return {
      ...rawRes,
      exitCode,
      rawStdout: stripInternalPlotArtifacts(rawStdout),
      stdout: extracted.cleanStdout,
      compileError,
      runtimeError,
      plots: extracted.plots,
      plotlyCharts: extracted.plotlyCharts,
      dataTables: extracted.dataTables,
      markdownTables: extracted.markdownTables,
      plotErrorMessage: cleanPlotError,
      expectingGraph: expectsGraph,
      diagnosticHint
    };
  }

  function normalizeStdinForExecution(langId, rawStdin) {
    const normalized = String(rawStdin || "").replace(/\r\n/g, "\n").replace(/\r/g, "\n");
    if (!normalized.length) return normalized;
    if (String(langId || "").toLowerCase() === "bash" && !normalized.endsWith("\n")) {
      return `${normalized}\n`;
    }
    return normalized;
  }

  async function execute(langId, code, stdin = "", options = {}) {
    const cleanId = String(langId || "java").toLowerCase();
    const langSpec = cleanId === "sql"
      ? SQL_SPEC
      : (LANGUAGES.find(l => l.id === cleanId) || LANGUAGES[0]);

    const rawCode = String(code || "");
    const normalizedStdin = normalizeStdinForExecution(langSpec.id, stdin);
    let preparedCode = rawCode;
    if (langSpec.id === "python") preparedCode = preparePythonSourceForExecution(rawCode);
    else if (langSpec.id === "r") preparedCode = prepareRSourceForExecution(rawCode);
    else if (langSpec.id === "java") preparedCode = prepareJavaSourceForJudge0(rawCode);

    const cfg = getConfig();
    const isLocalOnly = langSpec.id === "html" || (langSpec.id === "javascript" && !needsRemoteNodeJs(rawCode, cfg));
    const canDedupe = !isLocalOnly && !options.skipDedupe && !options.signal;
    const dedupeKey = `${langSpec.id}::${preparedCode}::${normalizedStdin}`;

    if (canDedupe && inFlightSubmissions.has(dedupeKey)) {
      monitorCall("recordCompilerDuplicateBlocked", langSpec.id);
      return await inFlightSubmissions.get(dedupeKey);
    }

    const runPromise = (async () => {
      const rawRes = await executeRaw(langSpec, preparedCode, rawCode, normalizedStdin, options);
      if (rawRes) {
        const seenExecMarkers = new Set();
        const rescuedMarkers = [];
        const takeMarkers = (fieldName) => {
          const val = rawRes[fieldName];
          if (typeof val !== "string" || (!val.includes("__PBRAIN_") && !val.includes("%!PS-Adobe-"))) return;
          const resSplit = extractAndStripInternalMarkers(val);
          rawRes[fieldName] = resSplit.cleanText;
          for (let i = 0; i < resSplit.markers.length; i++) {
            const mk = resSplit.markers[i];
            if (!seenExecMarkers.has(mk)) {
              seenExecMarkers.add(mk);
              rescuedMarkers.push(mk);
            }
          }
        };
        const stdoutVal = typeof rawRes.stdout === "string" ? rawRes.stdout : "";
        if (stdoutVal.includes("__PBRAIN_") || stdoutVal.includes("%!PS-Adobe-")) {
          const stdSplit = extractAndStripInternalMarkers(stdoutVal);
          rawRes.stdout = stdSplit.cleanText;
          for (let i = 0; i < stdSplit.markers.length; i++) {
            const mk = stdSplit.markers[i];
            if (!seenExecMarkers.has(mk)) {
              seenExecMarkers.add(mk);
              rescuedMarkers.push(mk);
            }
          }
        }
        takeMarkers("runtimeError");
        takeMarkers("compileError");
        if (rescuedMarkers.length) {
          rawRes.stdout = rawRes.stdout
            ? `${rawRes.stdout}\n${rescuedMarkers.join("\n")}`
            : rescuedMarkers.join("\n");
        }
        if (typeof rawRes.stdout === "string" && rawRes.stdout.includes("__PBRAIN_PLOT_EPSZ")) {
          rawRes.stdout = await inflateGzipEpsMarkers(rawRes.stdout);
        }
      }
      const enriched = enrichExecutionResult(langSpec, rawCode, rawRes);
      if (!enriched.cancelled) {
        notifyExecuted(langSpec.id, rawCode, enriched);
      }
      return enriched;
    })();

    if (canDedupe) {
      inFlightSubmissions.set(dedupeKey, runPromise);
    }
    try {
      return await runPromise;
    } finally {
      if (canDedupe && inFlightSubmissions.get(dedupeKey) === runPromise) {
        inFlightSubmissions.delete(dedupeKey);
      }
    }
  }

  function formatResult(res) {
    const parts = [];
    const statusLine = `[${res.provider}${res.compilerVersion ? " • " + res.compilerVersion : ""}${res.time ? " • " + res.time : ""}${res.memoryKb ? " • " + res.memoryKb + " KB" : ""}]`;
    parts.push(statusLine);
    const safeCompileErr = stripInternalPlotArtifacts(res.compileError || "").trim();
    const safeStdout = stripInternalPlotArtifacts(res.stdout || "");
    const safeRuntimeErr = stripInternalPlotArtifacts(res.runtimeError || "").trim();
    if (safeCompileErr) {
      parts.push("\n--- Compilation Error ---\n" + safeCompileErr);
    }
    const visCount = (res.plots ? res.plots.length : 0) + (res.plotlyCharts ? res.plotlyCharts.length : 0);
    const tblCount = (res.dataTables ? res.dataTables.length : 0) + (res.markdownTables ? res.markdownTables.length : 0);
    if (safeStdout && safeStdout.trim()) {
      parts.push("\n--- Output ---\n" + safeStdout.trimEnd());
    } else if (res.success && !res.isHtmlPreview) {
      if (visCount > 0 || tblCount > 0) {
        parts.push(`\n--- Visual Output ---\nGenerated ${visCount} figure(s) and ${tblCount} data table(s) rendered directly in the output area.`);
      } else {
        parts.push("\n--- Output ---\n(Program finished with exit code 0 and empty stdout)");
      }
    }
    if (res.diagnosticHint && res.diagnosticHint.trim()) {
      parts.push("\n--- Visual Hint ---\n" + stripInternalPlotArtifacts(res.diagnosticHint).trim());
    }
    if (safeRuntimeErr) {
      parts.push("\n--- Runtime / Diagnostics ---\n" + safeRuntimeErr);
    }
    return parts.join("\n");
  }

  return {
    LANGUAGES,
    PROVIDER_INFO,
    getLanguageSpec,
    getConfig,
    saveConfig,
    onAfterExecute,
    execute,
    cancelActiveExecution,
    formatResult,
    // Helpers exposed for unit testing & modular visual lab
    utf8ToBase64,
    base64ToUtf8,
    analyzePythonCode,
    usesMatplotlibPlotting,
    usesPlotlyPlotting,
    usesPandasDataFrames,
    preparePythonSourceForExecution,
    usesRPlotting,
    usesGgplot2,
    prepareRSourceForExecution,
    prepareJavaSourceForJudge0,
    extractVisualOutput,
    parseMarkdownTables,
    expectingGraphOutput,
    formatRError,
    formatMlPythonError,
    tryPyodide,
    trySqlJs,
    // Security helpers exposed for automated verification
    validateCompilerEndpoint,
    sanitizeSvgText,
    convertREpsToSvg,
    inflateGzipEpsMarkers,
    extractAndStripInternalMarkers,
    stripInternalPlotArtifacts
  };
})();
