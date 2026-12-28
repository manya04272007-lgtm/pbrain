// PBrain C Programming Lessons — 3D-Style Isometric Illustrations & Unique Gradients
// Pure SVG artwork generator keyed by lesson ID/title/module; zero lesson data modification.
const PBrainCLessonArt = (() => {
  // Base vibrant pastel-left -> saturated-right palettes matching the PBrain demo cards.
  // Left side stays airy & bright so dark navy (#0F172A) titles always remain crisp & readable.
  const PALETTES = [
    { start: [224, 244, 255], mid: [173, 224, 255], end: [56, 152, 255], badge: ["#2563EB", "#1D4ED8"], accent: "#2563EB" },
    { start: [228, 252, 240], mid: [204, 228, 255], end: [148, 92, 245], badge: ["#0F766E", "#0369A1"], accent: "#7C3AED" },
    { start: [255, 248, 220], mid: [255, 214, 158], end: [232, 92, 168], badge: ["#2563EB", "#1D4ED8"], accent: "#DB2777" },
    { start: [240, 253, 228], mid: [176, 238, 210], end: [24, 178, 198], badge: ["#047857", "#0E7490"], accent: "#0F766E" },
    { start: [238, 242, 255], mid: [199, 210, 254], end: [56, 189, 248], badge: ["#4F46E5", "#1D4ED8"], accent: "#4F46E5" },
    { start: [230, 250, 246], mid: [174, 232, 235], end: [40, 160, 220], badge: ["#0369A1", "#0E7490"], accent: "#0369A1" },
    { start: [255, 244, 214], mid: [255, 196, 150], end: [244, 92, 128], badge: ["#C2410C", "#BE123C"], accent: "#BE123C" },
    { start: [228, 244, 255], mid: [190, 220, 255], end: [66, 133, 244], badge: ["#2563EB", "#4338CA"], accent: "#1D4ED8" },
    { start: [255, 249, 224], mid: [255, 226, 168], end: [96, 165, 250], badge: ["#B45309", "#1D4ED8"], accent: "#B45309" },
    { start: [232, 248, 255], mid: [186, 230, 253], end: [34, 197, 220], badge: ["#0369A1", "#0E7490"], accent: "#0E7490" },
    { start: [234, 252, 238], mid: [196, 236, 250], end: [16, 168, 226], badge: ["#047857", "#0369A1"], accent: "#0369A1" },
    { start: [242, 238, 255], mid: [212, 200, 255], end: [99, 102, 241], badge: ["#6D28D9", "#4338CA"], accent: "#6D28D9" },
    { start: [255, 240, 245], mid: [248, 204, 232], end: [139, 92, 246], badge: ["#BE185D", "#6D28D9"], accent: "#A21CAF" },
    { start: [224, 252, 244], mid: [167, 243, 208], end: [59, 130, 246], badge: ["#047857", "#1D4ED8"], accent: "#047857" },
    { start: [255, 246, 230], mid: [254, 215, 170], end: [249, 115, 22], badge: ["#C2410C", "#B45309"], accent: "#C2410C" },
    { start: [232, 244, 255], mid: [204, 216, 255], end: [79, 70, 229], badge: ["#1D4ED8", "#4338CA"], accent: "#4338CA" },
    { start: [228, 252, 255], mid: [176, 236, 255], end: [14, 165, 233], badge: ["#0E7490", "#0369A1"], accent: "#0369A1" },
    { start: [245, 240, 255], mid: [220, 208, 255], end: [236, 72, 153], badge: ["#6D28D9", "#BE185D"], accent: "#6D28D9" }
  ];

  function clamp(v, lo, hi) {
    return Math.max(lo, Math.min(hi, Math.round(v)));
  }

  function shiftRgb(rgb, dR, dG, dB) {
    return `rgb(${clamp(rgb[0] + dR, 0, 255)}, ${clamp(rgb[1] + dG, 0, 255)}, ${clamp(rgb[2] + dB, 0, 255)})`;
  }

  function esc(s) {
    return String(s ?? "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  // Deterministic unique gradient for every single lesson index (0..137).
  function getTheme(lesson, idx) {
    const n = Math.max(0, Number(idx) || 0);
    const p = PALETTES[n % PALETTES.length];
    const band = Math.floor(n / PALETTES.length);
    const angle = 112 + ((n * 7) % 34); // 112deg..145deg
    const midStop = 42 + ((n * 5) % 14); // 42%..55%
    const dR = ((band * 9 + n * 3) % 18) - 8;
    const dG = ((band * 7 + n * 5) % 16) - 7;
    const dB = ((band * 11 + n * 2) % 18) - 8;
    const c0 = shiftRgb(p.start, Math.round(dR * 0.4), Math.round(dG * 0.4), Math.round(dB * 0.4));
    const c1 = shiftRgb(p.mid, Math.round(dR * 0.7), Math.round(dG * 0.7), Math.round(dB * 0.7));
    const c2 = shiftRgb(p.end, dR, dG, dB);
    return {
      gradient: `linear-gradient(${angle}deg, ${c0} 0%, ${c1} ${midStop}%, ${c2} 100%)`,
      badgeBg: `linear-gradient(90deg, ${p.badge[0]}, ${p.badge[1]})`,
      accent: p.accent
    };
  }

  // Determine the exact 3D illustration archetype + crisp micro-label for each lesson.
  function resolveSpec(lesson, idx) {
    const id = String((lesson && lesson.id) || "");
    const title = String((lesson && (lesson.topicName || lesson.title)) || "").toLowerCase();
    const mod = String((lesson && (lesson.sectionTag || lesson.module)) || "").toLowerCase();

    // Direct exact lesson-level matches first for maximum relevance
    if (title.includes("introduction") || title.includes("first c program") || title.includes("c ide")) {
      return { kind: "laptop", label: "C" };
    }
    if (title.includes("history")) return { kind: "history", label: "1972" };
    if (title.includes("features")) return { kind: "features", label: "FAST" };
    if (title.includes("applications")) return { kind: "laptop", label: "APP" };
    if (title.includes("gcc") || title.includes("installing") || title.includes("environment")) {
      return { kind: "compiler", label: "gcc" };
    }
    if (title.includes("structure of c") || title.includes("c syntax")) return { kind: "structure", label: "{ }" };
    if (title.includes("header files")) return { kind: "preprocessor", label: ".h" };
    if (title.includes("main()")) return { kind: "structure", label: "main()" };
    if (title.includes("printf")) return { kind: "io", label: "printf()" };
    if (title.includes("scanf")) return { kind: "io", label: "scanf()" };
    if (title.includes("format specifiers")) return { kind: "io", label: "%d %f" };
    if (title.includes("escape sequences")) return { kind: "io", label: "\\n \\t" };
    if (title.includes("input and output") && !mod.includes("string")) return { kind: "io", label: "I/O" };
    if (title.includes("comments")) return { kind: "cubes", label: "// /*" };
    if (title.includes("keywords")) return { kind: "cubes", label: "if for" };
    if (title.includes("identifiers")) return { kind: "cubes", label: "name" };
    if (title.includes("variables")) return { kind: "cubes", label: "var" };
    if (title.includes("constants")) return { kind: "cubes", label: "const" };
    if (title.includes("integer data")) return { kind: "datatypes", label: "int" };
    if (title.includes("float data")) return { kind: "datatypes", label: "float" };
    if (title.includes("character data")) return { kind: "datatypes", label: "char" };
    if (title.includes("double data")) return { kind: "datatypes", label: "double" };
    if (title.includes("type conversion") || title.includes("type casting")) return { kind: "datatypes", label: "(int)" };
    if (title.includes("data type")) return { kind: "datatypes", label: "types" };

    // Operators
    if (title.includes("arithmetic")) return { kind: "operators", label: "+ - *" };
    if (title.includes("relational")) return { kind: "operators", label: "== < >" };
    if (title.includes("logical")) return { kind: "operators", label: "&& ||" };
    if (title.includes("assignment")) return { kind: "operators", label: "= +=" };
    if (title.includes("increment") || title.includes("decrement")) return { kind: "operators", label: "++ --" };
    if (title.includes("conditional operator")) return { kind: "operators", label: "? :" };
    if (title.includes("bitwise")) return { kind: "operators", label: "& | ^" };
    if (title.includes("precedence")) return { kind: "operators", label: "( ) *" };
    if (mod.includes("operator")) return { kind: "operators", label: "+ - ×" };

    // Control Statements & Loops
    if (title.includes("nested loops")) return { kind: "loop", label: "for×2" };
    if (title.includes("for loop")) return { kind: "loop", label: "for" };
    if (title.includes("do-while")) return { kind: "loop", label: "do{}" };
    if (title.includes("while loop")) return { kind: "loop", label: "while" };
    if (title.includes("break")) return { kind: "loop", label: "break" };
    if (title.includes("continue")) return { kind: "loop", label: "next" };
    if (title.includes("goto")) return { kind: "flowchart", label: "goto" };
    if (title.includes("switch")) return { kind: "flowchart", label: "switch" };
    if (title.includes("else-if")) return { kind: "flowchart", label: "else if" };
    if (title.includes("nested if")) return { kind: "flowchart", label: "if(if)" };
    if (title.includes("if-else")) return { kind: "flowchart", label: "if/else" };
    if (title.includes("if statement") || mod.includes("control")) return { kind: "flowchart", label: "if()" };

    // Arrays
    if (title.includes("two-dimensional") || title.includes("2d")) return { kind: "array", label: "[r][c]" };
    if (title.includes("multidimensional")) return { kind: "array", label: "[][][]" };
    if (title.includes("sorting array")) return { kind: "algo", label: "sort" };
    if (title.includes("searching in array")) return { kind: "algo", label: "find" };
    if (mod.includes("array")) return { kind: "array", label: "arr[i]" };

    // Strings
    if (title.includes("strlen")) return { kind: "string", label: "strlen" };
    if (title.includes("strcpy")) return { kind: "string", label: "strcpy" };
    if (title.includes("strcat")) return { kind: "string", label: "strcat" };
    if (title.includes("strcmp")) return { kind: "string", label: "strcmp" };
    if (mod.includes("string")) return { kind: "string", label: "\"Hello\"" };

    // Functions & Recursion
    if (title.includes("recursion")) return { kind: "recursion", label: "f(f(n))" };
    if (title.includes("call by value")) return { kind: "function", label: "val" };
    if (title.includes("return")) return { kind: "function", label: "return" };
    if (title.includes("argument")) return { kind: "function", label: "(a,b)" };
    if (mod.includes("function")) return { kind: "function", label: "f(x)" };

    // Storage Classes & Scope
    if (title.includes("automatic")) return { kind: "storage", label: "auto" };
    if (title.includes("static")) return { kind: "storage", label: "static" };
    if (title.includes("external")) return { kind: "storage", label: "extern" };
    if (title.includes("register")) return { kind: "storage", label: "reg" };
    if (title.includes("scope")) return { kind: "storage", label: "{ }" };
    if (title.includes("lifetime")) return { kind: "storage", label: "life" };
    if (mod.includes("storage") || mod.includes("scope")) return { kind: "storage", label: "class" };

    // Pointers
    if (title.includes("pointer to pointer")) return { kind: "pointer", label: "**ptr" };
    if (title.includes("null pointer")) return { kind: "pointer", label: "NULL" };
    if (title.includes("void pointer")) return { kind: "pointer", label: "void*" };
    if (title.includes("function pointer")) return { kind: "pointer", label: "(*fp)" };
    if (title.includes("arithmetic")) return { kind: "pointer", label: "p++" };
    if (mod.includes("pointer")) return { kind: "pointer", label: "*ptr" };

    // Dynamic Memory
    if (title.includes("malloc")) return { kind: "memory", label: "malloc" };
    if (title.includes("calloc")) return { kind: "memory", label: "calloc" };
    if (title.includes("realloc")) return { kind: "memory", label: "realloc" };
    if (title.includes("free")) return { kind: "memory", label: "free()" };
    if (mod.includes("memory")) return { kind: "memory", label: "HEAP" };

    // Structures & User Types
    if (title.includes("union")) return { kind: "usertypes", label: "union" };
    if (title.includes("enum")) return { kind: "usertypes", label: "enum" };
    if (title.includes("typedef")) return { kind: "usertypes", label: "typedef" };
    if (title.includes("bit field")) return { kind: "usertypes", label: "bits" };
    if (mod.includes("struct")) return { kind: "struct", label: "struct" };
    if (mod.includes("user")) return { kind: "usertypes", label: "type" };

    // Preprocessor
    if (title.includes("#include")) return { kind: "preprocessor", label: "#incl" };
    if (title.includes("#define")) return { kind: "preprocessor", label: "#def" };
    if (title.includes("conditional")) return { kind: "preprocessor", label: "#ifdef" };
    if (mod.includes("preprocessor")) return { kind: "preprocessor", label: "#MAC" };

    // File Handling
    if (title.includes("fprintf")) return { kind: "file", label: "fprintf" };
    if (title.includes("fscanf")) return { kind: "file", label: "fscanf" };
    if (title.includes("fgetc")) return { kind: "file", label: "fgetc" };
    if (title.includes("fputc")) return { kind: "file", label: "fputc" };
    if (title.includes("fgets")) return { kind: "file", label: "fgets" };
    if (title.includes("fputs")) return { kind: "file", label: "fputs" };
    if (title.includes("binary")) return { kind: "file", label: ".bin" };
    if (title.includes("opening")) return { kind: "file", label: "fopen" };
    if (title.includes("closing")) return { kind: "file", label: "fclose" };
    if (title.includes("reading")) return { kind: "file", label: "READ" };
    if (title.includes("writing")) return { kind: "file", label: "WRITE" };
    if (title.includes("appending")) return { kind: "file", label: "APPEND" };
    if (mod.includes("file")) return { kind: "file", label: "FILE*" };

    // System & Stdlib
    if (title.includes("command line")) return { kind: "stdlib", label: "argv[]" };
    if (title.includes("error")) return { kind: "stdlib", label: "errno" };
    if (mod.includes("system") || mod.includes("stdlib")) return { kind: "stdlib", label: "stdlib" };

    // Data Structures & Algorithms
    if (title.includes("linked list")) return { kind: "ds_linked", label: "node→" };
    if (title.includes("stack")) return { kind: "ds_stack", label: "LIFO" };
    if (title.includes("queue")) return { kind: "ds_queue", label: "FIFO" };
    if (mod.includes("data structure")) return { kind: "ds_linked", label: "DS" };
    if (title.includes("complexity")) return { kind: "algo", label: "O(n)" };
    if (title.includes("sorting")) return { kind: "algo", label: "SORT" };
    if (title.includes("searching")) return { kind: "algo", label: "FIND" };
    if (mod.includes("algo")) return { kind: "algo", label: "ALGO" };

    const fallbacks = ["laptop", "cubes", "datatypes", "operators", "flowchart", "loop", "function", "array", "string", "pointer", "struct"];
    return { kind: fallbacks[idx % fallbacks.length], label: id ? id.toUpperCase() : "C" };
  }

  // Reusable isometric 3D cube helper
  function isoCube(cx, cy, w, h, d, topCol, leftCol, rightCol, label, fontSize) {
    const hw = w / 2;
    const hh = h / 2;
    const txt = label
      ? `<text x="${cx}" y="${cy + d * 0.56}" text-anchor="middle" font-family="system-ui,sans-serif" font-weight="800" font-size="${fontSize || 10}" fill="#ffffff" style="text-shadow:0 1px 2px rgba(15,23,42,.35)">${esc(label)}</text>`
      : "";
    return `
      <g>
        <polygon points="${cx},${cy - hh} ${cx + hw},${cy} ${cx},${cy + hh} ${cx - hw},${cy}" fill="${topCol}"/>
        <polygon points="${cx - hw},${cy} ${cx},${cy + hh} ${cx},${cy + hh + d} ${cx - hw},${cy + d}" fill="${leftCol}"/>
        <polygon points="${cx + hw},${cy} ${cx},${cy + hh} ${cx},${cy + hh + d} ${cx + hw},${cy + d}" fill="${rightCol}"/>
        <polygon points="${cx},${cy - hh + 2} ${cx + hw - 3},${cy} ${cx},${cy + hh - 2} ${cx - hw + 3},${cy}" fill="rgba(255,255,255,0.22)"/>
        ${txt}
      </g>`;
  }

  function renderIllustration(kind, label, uid) {
    const p = `cl_art_${uid}_`;
    const shadow = `<ellipse cx="82" cy="112" rx="52" ry="9" fill="rgba(15,23,42,0.16)"/>`;
    switch (kind) {
      case "laptop":
        return `<svg viewBox="0 0 156 128" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
          <defs>
            <linearGradient id="${p}scr" x1="0" y1="0" x2="1" y2="1"><stop offset="0%" stop-color="#3B82F6"/><stop offset="100%" stop-color="#1E3A8A"/></linearGradient>
            <linearGradient id="${p}body" x1="0" y1="0" x2="1" y2="1"><stop offset="0%" stop-color="#F1F5F9"/><stop offset="100%" stop-color="#94A3B8"/></linearGradient>
            <linearGradient id="${p}gold" x1="0" y1="0" x2="1" y2="1"><stop offset="0%" stop-color="#FDE047"/><stop offset="100%" stop-color="#F59E0B"/></linearGradient>
          </defs>
          ${shadow}
          <g transform="translate(8,-2)">
            <rect x="34" y="16" width="84" height="58" rx="9" fill="#0F172A" transform="skewY(-6) translate(0,12)"/>
            <rect x="39" y="21" width="74" height="48" rx="6" fill="url(#${p}scr)" transform="skewY(-6) translate(0,12)"/>
            <circle cx="76" cy="40" r="17" fill="rgba(255,255,255,0.2)"/>
            <text x="76" y="47" text-anchor="middle" font-family="system-ui,sans-serif" font-weight="900" font-size="${label.length > 1 ? 14 : 24}" fill="#ffffff">${esc(label)}</text>
            <polygon points="18,86 106,77 132,96 42,108" fill="url(#${p}body)"/>
            <polygon points="18,86 42,108 42,113 18,91" fill="#64748B"/>
            <polygon points="42,108 132,96 132,101 42,113" fill="#475569"/>
            <polygon points="34,88 99,81 112,92 47,100" fill="rgba(15,23,42,0.18)"/>
            <polygon points="10,96 34,93 48,105 24,108" fill="url(#${p}gold)"/>
            ${isoCube(120, 42, 22, 12, 16, "#93C5FD", "#3B82F6", "#1D4ED8")}
            ${isoCube(22, 48, 16, 9, 12, "#BAE6FD", "#38BDF8", "#0284C7")}
          </g>
        </svg>`;

      case "history":
        return `<svg viewBox="0 0 156 128" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
          <defs>
            <linearGradient id="${p}cal" x1="0" y1="0" x2="1" y2="1"><stop offset="0%" stop-color="#FFFFFF"/><stop offset="100%" stop-color="#DBEAFE"/></linearGradient>
            <linearGradient id="${p}top" x1="0" y1="0" x2="1" y2="0"><stop offset="0%" stop-color="#2563EB"/><stop offset="100%" stop-color="#7C3AED"/></linearGradient>
          </defs>
          ${shadow}
          <rect x="36" y="24" width="84" height="72" rx="14" fill="#1E3A8A" transform="translate(5,5)"/>
          <rect x="36" y="24" width="84" height="72" rx="14" fill="url(#${p}cal)"/>
          <path d="M36 38C36 30.268 42.268 24 50 24H106C113.732 24 120 30.268 120 38V44H36V38Z" fill="url(#${p}top)"/>
          <circle cx="56" cy="24" r="5" fill="#FDE047"/>
          <circle cx="100" cy="24" r="5" fill="#FDE047"/>
          <text x="78" y="74" text-anchor="middle" font-family="system-ui,sans-serif" font-weight="900" font-size="22" fill="#1E3A8A">${esc(label)}</text>
          <rect x="52" y="81" width="52" height="5" rx="2.5" fill="#93C5FD"/>
          ${isoCube(26, 78, 22, 12, 14, "#FDE68A", "#F59E0B", "#D97706")}
        </svg>`;

      case "features":
        return `<svg viewBox="0 0 156 128" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
          <defs>
            <linearGradient id="${p}sh" x1="0" y1="0" x2="1" y2="1"><stop offset="0%" stop-color="#60A5FA"/><stop offset="100%" stop-color="#4F46E5"/></linearGradient>
            <linearGradient id="${p}st" x1="0" y1="0" x2="1" y2="1"><stop offset="0%" stop-color="#FDE047"/><stop offset="100%" stop-color="#F97316"/></linearGradient>
          </defs>
          ${shadow}
          <path d="M82 16L122 32V62C122 86 104 102 82 110C60 102 42 86 42 62V32L82 16Z" fill="#1E3A8A" transform="translate(5,5)"/>
          <path d="M82 16L122 32V62C122 86 104 102 82 110C60 102 42 86 42 62V32L82 16Z" fill="url(#${p}sh)"/>
          <polygon points="86,32 66,64 81,64 76,88 99,56 84,56" fill="url(#${p}st)"/>
          ${isoCube(32, 46, 20, 11, 14, "#6EE7B7", "#10B981", "#047857")}
          ${isoCube(130, 82, 20, 11, 14, "#FBCFE8", "#EC4899", "#BE185D")}
        </svg>`;

      case "compiler":
        return `<svg viewBox="0 0 156 128" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
          <defs>
            <linearGradient id="${p}g" x1="0" y1="0" x2="1" y2="1"><stop offset="0%" stop-color="#1E293B"/><stop offset="100%" stop-color="#0F172A"/></linearGradient>
            <linearGradient id="${p}b" x1="0" y1="0" x2="1" y2="1"><stop offset="0%" stop-color="#38BDF8"/><stop offset="100%" stop-color="#2563EB"/></linearGradient>
          </defs>
          ${shadow}
          <rect x="26" y="24" width="96" height="66" rx="12" fill="url(#${p}g)" transform="translate(0,4)"/>
          <circle cx="42" cy="39" r="3.5" fill="#F87171"/>
          <circle cx="53" cy="39" r="3.5" fill="#FBBF24"/>
          <circle cx="64" cy="39" r="3.5" fill="#4ADE80"/>
          <text x="38" y="69" font-family="ui-monospace,monospace" font-weight="800" font-size="16" fill="#6EE7B7">&gt; ${esc(label)}</text>
          <rect x="38" y="76" width="52" height="5" rx="2.5" fill="rgba(148,163,184,0.45)"/>
          <circle cx="118" cy="78" r="21" fill="#1D4ED8" transform="translate(3,3)"/>
          <circle cx="118" cy="78" r="21" fill="url(#${p}b)"/>
          <circle cx="118" cy="78" r="8" fill="#E0F2FE"/>
          <circle cx="118" cy="57" r="4" fill="#38BDF8"/>
          <circle cx="118" cy="99" r="4" fill="#2563EB"/>
          <circle cx="97" cy="78" r="4" fill="#38BDF8"/>
          <circle cx="139" cy="78" r="4" fill="#2563EB"/>
        </svg>`;

      case "structure":
        return `<svg viewBox="0 0 156 128" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
          <defs>
            <linearGradient id="${p}w" x1="0" y1="0" x2="1" y2="1"><stop offset="0%" stop-color="#3B82F6"/><stop offset="100%" stop-color="#4338CA"/></linearGradient>
          </defs>
          ${shadow}
          <rect x="26" y="20" width="94" height="74" rx="14" fill="#1E3A8A" transform="translate(6,6)"/>
          <rect x="26" y="20" width="94" height="74" rx="14" fill="url(#${p}w)"/>
          <rect x="38" y="34" width="44" height="7" rx="3.5" fill="#93C5FD"/>
          <rect x="46" y="47" width="54" height="7" rx="3.5" fill="#86EFAC"/>
          <rect x="46" y="60" width="38" height="7" rx="3.5" fill="#FDE68A"/>
          <rect x="38" y="73" width="30" height="7" rx="3.5" fill="#C4B5FD"/>
          <rect x="86" y="66" width="48" height="28" rx="9" fill="#0F172A"/>
          <text x="110" y="85" text-anchor="middle" font-family="ui-monospace,monospace" font-weight="800" font-size="11" fill="#FDE68A">${esc(label)}</text>
        </svg>`;

      case "io":
        return `<svg viewBox="0 0 156 128" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
          <defs>
            <linearGradient id="${p}m" x1="0" y1="0" x2="1" y2="1"><stop offset="0%" stop-color="#1E3A8A"/><stop offset="100%" stop-color="#0F172A"/></linearGradient>
          </defs>
          ${shadow}
          <rect x="46" y="14" width="84" height="62" rx="10" fill="#0B1120" transform="skewY(-5) translate(4,10)"/>
          <rect x="46" y="14" width="84" height="62" rx="10" fill="url(#${p}m)" transform="skewY(-5) translate(0,7)"/>
          <rect x="52" y="20" width="72" height="48" rx="6" fill="#0F766E" transform="skewY(-5) translate(0,7)"/>
          <text x="88" y="40" text-anchor="middle" font-family="ui-monospace,monospace" font-weight="800" font-size="12" fill="#A7F3D0">scanf()</text>
          <text x="88" y="57" text-anchor="middle" font-family="ui-monospace,monospace" font-weight="800" font-size="12" fill="#FFFFFF">${esc(label === "scanf()" ? "printf()" : label)}</text>
          <rect x="82" y="76" width="12" height="14" rx="2" fill="#64748B"/>
          <polygon points="34,92 104,84 128,99 58,109" fill="#F8FAFC"/>
          <polygon points="34,92 58,109 58,113 34,96" fill="#94A3B8"/>
          <polygon points="58,109 128,99 128,103 58,113" fill="#64748B"/>
          ${isoCube(26, 74, 22, 12, 16, "#86EFAC", "#22C55E", "#15803D")}
        </svg>`;

      case "cubes":
        return `<svg viewBox="0 0 156 128" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
          ${shadow}
          ${isoCube(108, 28, 42, 22, 28, "#C4B5FD", "#9333EA", "#6D28D9", "float", 10)}
          ${isoCube(56, 48, 42, 22, 28, "#86EFAC", "#22C55E", "#15803D", "int", 12)}
          ${isoCube(104, 68, 42, 22, 28, "#FDE68A", "#F97316", "#C2410C", label.length <= 5 ? label : "char", 10)}
        </svg>`;

      case "datatypes":
        return `<svg viewBox="0 0 156 128" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
          ${shadow}
          ${isoCube(86, 22, 34, 18, 22, "#93C5FD", "#3B82F6", "#1D4ED8", "float", 9)}
          ${isoCube(118, 42, 34, 18, 22, "#F9A8D4", "#EC4899", "#BE185D", "char", 9)}
          ${isoCube(56, 48, 38, 20, 26, "#FDE047", "#F59E0B", "#B45309", "int", 11)}
          ${isoCube(96, 68, 42, 22, 24, "#A5B4FC", "#4F46E5", "#312E81", label.length <= 6 ? label : "double", 9)}
        </svg>`;

      case "operators":
        return `<svg viewBox="0 0 156 128" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
          <defs>
            <linearGradient id="${p}pl" x1="0" y1="0" x2="1" y2="1"><stop offset="0%" stop-color="#F0ABFC"/><stop offset="100%" stop-color="#A855F7"/></linearGradient>
            <linearGradient id="${p}mn" x1="0" y1="0" x2="1" y2="1"><stop offset="0%" stop-color="#60A5FA"/><stop offset="100%" stop-color="#2563EB"/></linearGradient>
            <linearGradient id="${p}mu" x1="0" y1="0" x2="1" y2="1"><stop offset="0%" stop-color="#FDE047"/><stop offset="100%" stop-color="#F97316"/></linearGradient>
            <linearGradient id="${p}dv" x1="0" y1="0" x2="1" y2="1"><stop offset="0%" stop-color="#67E8F9"/><stop offset="100%" stop-color="#0284C7"/></linearGradient>
          </defs>
          ${shadow}
          <g transform="rotate(-14 48 48)">
            <rect x="42" y="28" width="12" height="40" rx="5" fill="#7E22CE" transform="translate(3,3)"/>
            <rect x="28" y="42" width="40" height="12" rx="5" fill="#7E22CE" transform="translate(3,3)"/>
            <rect x="42" y="28" width="12" height="40" rx="5" fill="url(#${p}pl)"/>
            <rect x="28" y="42" width="40" height="12" rx="5" fill="url(#${p}pl)"/>
          </g>
          <g transform="rotate(14 108 38)">
            <rect x="103" y="20" width="10" height="32" rx="4" fill="#1D4ED8" transform="translate(3,3)"/>
            <rect x="92" y="31" width="32" height="10" rx="4" fill="#1D4ED8" transform="translate(3,3)"/>
            <rect x="103" y="20" width="10" height="32" rx="4" fill="url(#${p}mn)"/>
            <rect x="92" y="31" width="32" height="10" rx="4" fill="url(#${p}mn)"/>
          </g>
          <g transform="rotate(34 62 84)">
            <rect x="56" y="66" width="12" height="36" rx="5" fill="#C2410C" transform="translate(3,3)"/>
            <rect x="44" y="78" width="36" height="12" rx="5" fill="#C2410C" transform="translate(3,3)"/>
            <rect x="56" y="66" width="12" height="36" rx="5" fill="url(#${p}mu)"/>
            <rect x="44" y="78" width="36" height="12" rx="5" fill="url(#${p}mu)"/>
          </g>
          <g>
            <rect x="96" y="74" width="38" height="11" rx="5" fill="#0369A1" transform="translate(2,3)"/>
            <rect x="96" y="74" width="38" height="11" rx="5" fill="url(#${p}dv)"/>
            <circle cx="115" cy="64" r="6" fill="url(#${p}dv)"/>
            <circle cx="115" cy="94" r="6" fill="url(#${p}dv)"/>
          </g>
        </svg>`;

      case "flowchart":
        return `<svg viewBox="0 0 156 128" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
          ${shadow}
          <path d="M84 44V58M62 66H40V84H56M106 66H122V88H100" stroke="#0E7490" stroke-width="5" stroke-linecap="round" stroke-linejoin="round"/>
          <polygon points="84,12 108,28 84,44 60,28" fill="#D97706" transform="translate(0,4)"/>
          <polygon points="84,12 108,28 84,44 60,28" fill="#FACC15"/>
          <polygon points="84,50 112,64 84,78 56,64" fill="#0284C7" transform="translate(0,4)"/>
          <polygon points="84,50 112,64 84,78 56,64" fill="#38BDF8"/>
          <text x="84" y="68" text-anchor="middle" font-family="ui-monospace,monospace" font-weight="800" font-size="9" fill="#0F172A">${esc(label.slice(0, 6))}</text>
          ${isoCube(58, 92, 34, 14, 10, "#FEF08A", "#EAB308", "#CA8A04")}
          ${isoCube(106, 92, 34, 14, 10, "#A7F3D0", "#10B981", "#047857")}
        </svg>`;

      case "loop":
        return `<svg viewBox="0 0 156 128" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
          <defs>
            <linearGradient id="${p}a" x1="0" y1="0" x2="1" y2="1"><stop offset="0%" stop-color="#FDE047"/><stop offset="100%" stop-color="#F97316"/></linearGradient>
            <linearGradient id="${p}b" x1="0" y1="0" x2="1" y2="1"><stop offset="0%" stop-color="#60A5FA"/><stop offset="100%" stop-color="#2563EB"/></linearGradient>
            <linearGradient id="${p}c" x1="0" y1="0" x2="1" y2="1"><stop offset="0%" stop-color="#FB7185"/><stop offset="100%" stop-color="#E11D48"/></linearGradient>
          </defs>
          ${shadow}
          <g transform="translate(82,60)">
            <circle r="39" stroke="rgba(15,23,42,0.12)" stroke-width="14" transform="translate(3,4)"/>
            <path d="M-26 -28 A38 38 0 0 1 32 -20" stroke="url(#${p}a)" stroke-width="13" stroke-linecap="round" fill="none"/>
            <polygon points="39,-16 20,-18 32,-34" fill="#F97316"/>
            <path d="M32 18 A38 38 0 0 1 -20 32" stroke="url(#${p}b)" stroke-width="13" stroke-linecap="round" fill="none"/>
            <polygon points="-28,28 -10,20 -16,40" fill="#2563EB"/>
            <path d="M-34 10 A38 38 0 0 1 -28 -26" stroke="url(#${p}c)" stroke-width="13" stroke-linecap="round" fill="none"/>
            <text y="6" text-anchor="middle" font-family="ui-monospace,monospace" font-weight="900" font-size="13" fill="#0F172A">${esc(label)}</text>
          </g>
        </svg>`;

      case "array":
        return `<svg viewBox="0 0 156 128" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
          ${shadow}
          <path d="M126 52C126 24 94 18 76 34" stroke="#EA580C" stroke-width="7" stroke-linecap="round" fill="none"/>
          <path d="M126 52C126 24 94 18 76 34" stroke="#FDE047" stroke-width="3.5" stroke-linecap="round" fill="none"/>
          <polygon points="71,40 72,22 86,34" fill="#F59E0B"/>
          ${isoCube(28, 70, 26, 15, 22, "#93C5FD", "#3B82F6", "#1D4ED8", "1", 11)}
          ${isoCube(52, 66, 26, 15, 22, "#93C5FD", "#2563EB", "#1E40AF", "2", 11)}
          ${isoCube(76, 62, 26, 15, 22, "#93C5FD", "#3B82F6", "#1D4ED8", "3", 11)}
          ${isoCube(100, 58, 26, 15, 22, "#93C5FD", "#2563EB", "#1E40AF", "4", 11)}
          ${isoCube(124, 54, 26, 15, 22, "#FDE68A", "#F59E0B", "#B45309", "5", 11)}
        </svg>`;

      case "string":
        return `<svg viewBox="0 0 156 128" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
          <defs>
            <linearGradient id="${p}sb" x1="0" y1="0" x2="1" y2="1"><stop offset="0%" stop-color="#3B82F6"/><stop offset="100%" stop-color="#1D4ED8"/></linearGradient>
          </defs>
          ${shadow}
          <path d="M28 32C28 24 34 18 42 18H126C134 18 140 24 140 32V74C140 82 134 88 126 88H68L42 104V88H42C34 88 28 82 28 74V32Z" fill="#1E3A8A" transform="translate(5,5)"/>
          <path d="M28 32C28 24 34 18 42 18H126C134 18 140 24 140 32V74C140 82 134 88 126 88H68L42 104V88H42C34 88 28 82 28 74V32Z" fill="url(#${p}sb)"/>
          <text x="84" y="61" text-anchor="middle" font-family="system-ui,sans-serif" font-weight="900" font-size="${label.length > 6 ? 19 : 22}" fill="#FFFFFF">${esc(label)}</text>
          <text x="24" y="42" font-family="Georgia,serif" font-weight="900" font-size="34" fill="#93C5FD">“</text>
          <text x="128" y="34" font-family="Georgia,serif" font-weight="900" font-size="28" fill="#BAE6FD">”</text>
        </svg>`;

      case "function":
        return `<svg viewBox="0 0 156 128" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
          <defs>
            <linearGradient id="${p}fx" x1="0" y1="0" x2="1" y2="1"><stop offset="0%" stop-color="#3B82F6"/><stop offset="100%" stop-color="#1E40AF"/></linearGradient>
          </defs>
          ${shadow}
          <rect x="44" y="20" width="84" height="72" rx="16" fill="#1E3A8A" transform="skewY(-5) translate(6,10)"/>
          <rect x="44" y="20" width="84" height="72" rx="16" fill="url(#${p}fx)" transform="skewY(-5) translate(0,6)"/>
          <text x="86" y="62" text-anchor="middle" font-family="Georgia,serif" font-style="italic" font-weight="800" font-size="${label.length > 4 ? 21 : 30}" fill="#FFFFFF">${esc(label)}</text>
          <circle cx="38" cy="72" r="20" fill="#0284C7" transform="translate(2,3)"/>
          <circle cx="38" cy="72" r="20" fill="#38BDF8"/>
          <circle cx="38" cy="72" r="8" fill="#E0F2FE"/>
          <circle cx="38" cy="52" r="3.5" fill="#7DD3FC"/><circle cx="38" cy="92" r="3.5" fill="#0284C7"/>
          <circle cx="18" cy="72" r="3.5" fill="#7DD3FC"/><circle cx="58" cy="72" r="3.5" fill="#0284C7"/>
        </svg>`;

      case "recursion":
        return `<svg viewBox="0 0 156 128" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
          ${shadow}
          <rect x="26" y="16" width="96" height="80" rx="14" fill="#6366F1" fill-opacity="0.28" stroke="#4F46E5" stroke-width="3"/>
          <rect x="40" y="28" width="76" height="62" rx="12" fill="#3B82F6" fill-opacity="0.42" stroke="#2563EB" stroke-width="3"/>
          <rect x="54" y="40" width="56" height="44" rx="10" fill="#1D4ED8"/>
          <text x="82" y="67" text-anchor="middle" font-family="ui-monospace,monospace" font-weight="800" font-size="11" fill="#FDE047">${esc(label)}</text>
        </svg>`;

      case "storage":
        return `<svg viewBox="0 0 156 128" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
          ${shadow}
          ${isoCube(78, 30, 84, 24, 18, "#C4B5FD", "#7C3AED", "#5B21B6", label.toUpperCase(), 10)}
          ${isoCube(78, 56, 84, 24, 18, "#93C5FD", "#2563EB", "#1E40AF", "RAM", 9)}
          ${isoCube(78, 82, 84, 24, 16, "#86EFAC", "#10B981", "#047857")}
        </svg>`;

      case "pointer":
        return `<svg viewBox="0 0 156 128" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
          <defs>
            <linearGradient id="${p}pt" x1="0" y1="0" x2="1" y2="1"><stop offset="0%" stop-color="#38BDF8"/><stop offset="100%" stop-color="#2563EB"/></linearGradient>
          </defs>
          ${shadow}
          <rect x="50" y="18" width="84" height="72" rx="16" fill="#1D4ED8" transform="skewY(-5) translate(5,9)"/>
          <rect x="50" y="18" width="84" height="72" rx="16" fill="url(#${p}pt)" transform="skewY(-5) translate(0,6)"/>
          <polygon points="74,30 116,52 96,60 88,80" fill="#FFFFFF" stroke="#0F172A" stroke-width="2" stroke-linejoin="round"/>
          ${isoCube(34, 68, 30, 16, 18, "#A7F3D0", "#14B8A6", "#0F766E", label, 8)}
        </svg>`;

      case "memory":
        return `<svg viewBox="0 0 156 128" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
          ${shadow}
          <rect x="24" y="34" width="112" height="54" rx="12" fill="#065F46" transform="skewY(-6) translate(4,10)"/>
          <rect x="24" y="34" width="112" height="54" rx="12" fill="#10B981" transform="skewY(-6) translate(0,6)"/>
          <rect x="34" y="46" width="20" height="28" rx="4" fill="#0F172A" transform="skewY(-6) translate(0,6)"/>
          <rect x="60" y="46" width="20" height="28" rx="4" fill="#0F172A" transform="skewY(-6) translate(0,6)"/>
          <rect x="86" y="46" width="20" height="28" rx="4" fill="#0F172A" transform="skewY(-6) translate(0,6)"/>
          <rect x="112" y="46" width="16" height="28" rx="4" fill="#FDE047" transform="skewY(-6) translate(0,6)"/>
          <text x="80" y="96" text-anchor="middle" font-family="ui-monospace,monospace" font-weight="900" font-size="12" fill="#0F172A">${esc(label)}</text>
        </svg>`;

      case "struct":
        return `<svg viewBox="0 0 156 128" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
          ${shadow}
          ${isoCube(82, 24, 34, 18, 22, "#93C5FD", "#3B82F6", "#1D4ED8")}
          ${isoCube(58, 44, 32, 17, 22, "#60A5FA", "#2563EB", "#1E40AF")}
          ${isoCube(106, 44, 32, 17, 22, "#60A5FA", "#2563EB", "#1E40AF")}
          ${isoCube(40, 68, 28, 15, 18, "#FDE68A", "#F59E0B", "#B45309")}
          ${isoCube(82, 66, 36, 19, 24, "#93C5FD", "#1D4ED8", "#1E3A8A", "struct", 8)}
          ${isoCube(120, 68, 28, 15, 18, "#BAE6FD", "#0EA5E9", "#0369A1")}
        </svg>`;

      case "usertypes":
        return `<svg viewBox="0 0 156 128" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
          ${shadow}
          ${isoCube(62, 40, 44, 24, 24, "#FBCFE8", "#EC4899", "#BE185D")}
          ${isoCube(102, 50, 44, 24, 24, "#C4B5FD", "#7C3AED", "#5B21B6", label, 10)}
          ${isoCube(78, 72, 46, 22, 18, "#93C5FD", "#2563EB", "#1D4ED8")}
        </svg>`;

      case "preprocessor":
        return `<svg viewBox="0 0 156 128" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
          <defs>
            <linearGradient id="${p}pr" x1="0" y1="0" x2="1" y2="1"><stop offset="0%" stop-color="#A78BFA"/><stop offset="100%" stop-color="#6D28D9"/></linearGradient>
          </defs>
          ${shadow}
          <rect x="34" y="18" width="90" height="78" rx="20" fill="#4C1D95" transform="translate(5,5)"/>
          <rect x="34" y="18" width="90" height="78" rx="20" fill="url(#${p}pr)"/>
          <text x="79" y="64" text-anchor="middle" font-family="ui-monospace,monospace" font-weight="900" font-size="34" fill="#FFFFFF">#</text>
          <rect x="46" y="72" width="66" height="18" rx="9" fill="#0F172A"/>
          <text x="79" y="85" text-anchor="middle" font-family="ui-monospace,monospace" font-weight="800" font-size="10" fill="#FDE68A">${esc(label)}</text>
        </svg>`;

      case "file":
        return `<svg viewBox="0 0 156 128" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
          <defs>
            <linearGradient id="${p}fl" x1="0" y1="0" x2="1" y2="1"><stop offset="0%" stop-color="#FDE047"/><stop offset="100%" stop-color="#F59E0B"/></linearGradient>
          </defs>
          ${shadow}
          <path d="M26 30C26 24 31 19 37 19H62L72 30H122C128 30 133 35 133 41V88C133 94 128 99 122 99H37C31 99 26 94 26 88V30Z" fill="#B45309" transform="translate(5,5)"/>
          <path d="M26 30C26 24 31 19 37 19H62L72 30H122C128 30 133 35 133 41V88C133 94 128 99 122 99H37C31 99 26 94 26 88V30Z" fill="url(#${p}fl)"/>
          <rect x="44" y="14" width="62" height="54" rx="8" fill="#FFFFFF" stroke="#E2E8F0" stroke-width="2"/>
          <rect x="54" y="25" width="40" height="5" rx="2.5" fill="#93C5FD"/>
          <rect x="54" y="35" width="32" height="5" rx="2.5" fill="#CBD5E1"/>
          <rect x="42" y="56" width="76" height="30" rx="8" fill="#1E3A8A"/>
          <text x="80" y="76" text-anchor="middle" font-family="ui-monospace,monospace" font-weight="800" font-size="12" fill="#FFFFFF">${esc(label)}</text>
        </svg>`;

      case "stdlib":
        return `<svg viewBox="0 0 156 128" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
          ${shadow}
          <rect x="28" y="24" width="98" height="70" rx="16" fill="#0F172A" transform="translate(4,5)"/>
          <rect x="28" y="24" width="98" height="70" rx="16" fill="#1E293B" stroke="#38BDF8" stroke-width="2.5"/>
          <circle cx="46" cy="40" r="4" fill="#F87171"/><circle cx="59" cy="40" r="4" fill="#FBBF24"/><circle cx="72" cy="40" r="4" fill="#4ADE80"/>
          <text x="77" y="72" text-anchor="middle" font-family="ui-monospace,monospace" font-weight="900" font-size="16" fill="#38BDF8">${esc(label)}</text>
        </svg>`;

      case "ds_linked":
        return `<svg viewBox="0 0 156 128" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
          ${shadow}
          <path d="M52 60H74M104 60H124" stroke="#1D4ED8" stroke-width="6" stroke-linecap="round"/>
          <polygon points="62,53 72,60 62,67" fill="#FDE047"/>
          <polygon points="114,53 124,60 114,67" fill="#FDE047"/>
          ${isoCube(32, 52, 34, 20, 26, "#93C5FD", "#3B82F6", "#1D4ED8", "N1", 10)}
          ${isoCube(84, 52, 34, 20, 26, "#A7F3D0", "#10B981", "#047857", "N2", 10)}
          ${isoCube(132, 52, 30, 20, 26, "#FBCFE8", "#EC4899", "#BE185D", "ø", 12)}
        </svg>`;

      case "ds_stack":
        return `<svg viewBox="0 0 156 128" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
          ${shadow}
          <path d="M126 24V58" stroke="#EA580C" stroke-width="5" stroke-linecap="round"/>
          <polygon points="118,50 134,50 126,64" fill="#F97316"/>
          ${isoCube(74, 28, 66, 20, 14, "#FDE68A", "#F59E0B", "#B45309", "TOP", 9)}
          ${isoCube(74, 54, 66, 20, 14, "#93C5FD", "#3B82F6", "#1D4ED8", "ITEM", 9)}
          ${isoCube(74, 80, 66, 20, 14, "#C4B5FD", "#7C3AED", "#5B21B6", label, 9)}
        </svg>`;

      case "ds_queue":
        return `<svg viewBox="0 0 156 128" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
          ${shadow}
          <path d="M22 34H132" stroke="#0284C7" stroke-width="5" stroke-linecap="round"/>
          <polygon points="124,26 140,34 124,42" fill="#0EA5E9"/>
          ${isoCube(38, 60, 32, 18, 22, "#FBCFE8", "#EC4899", "#BE185D", "1", 10)}
          ${isoCube(78, 60, 32, 18, 22, "#93C5FD", "#3B82F6", "#1D4ED8", "2", 10)}
          ${isoCube(118, 60, 32, 18, 22, "#86EFAC", "#22C55E", "#15803D", "3", 10)}
        </svg>`;

      case "algo":
      default:
        return `<svg viewBox="0 0 156 128" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
          ${shadow}
          <path d="M28 84C54 78 86 58 122 22" stroke="#F97316" stroke-width="5" stroke-linecap="round" fill="none"/>
          <polygon points="114,20 128,16 126,32" fill="#EA580C"/>
          ${isoCube(36, 76, 26, 12, 22, "#93C5FD", "#3B82F6", "#1D4ED8")}
          ${isoCube(66, 62, 26, 12, 36, "#A7F3D0", "#10B981", "#047857")}
          ${isoCube(96, 48, 26, 12, 50, "#FDE68A", "#F59E0B", "#B45309")}
          ${isoCube(126, 36, 26, 12, 62, "#C4B5FD", "#7C3AED", "#5B21B6", label.slice(0, 4), 8)}
        </svg>`;
    }
  }

  function getCardAssets(lesson, idx) {
    const theme = getTheme(lesson, idx);
    const spec = resolveSpec(lesson, idx);
    return {
      gradient: theme.gradient,
      badgeBg: theme.badgeBg,
      accent: theme.accent,
      kind: spec.kind,
      svg: renderIllustration(spec.kind, spec.label, idx)
    };
  }

  // Program-specific 3D illustration archetype + crisp micro-label for all 120 C programs.
  // Reuses the exact same 24 isometric SVG illustration renderers and unique gradient generator.
  function resolveProgramSpec(program, idx) {
    const title = String((program && (program.title || program.name)) || "").toLowerCase();
    const cat = String((program && program.category) || "").toLowerCase();

    // Advanced Data Structures & Algorithms
    if (title.includes("linked list")) return { kind: "ds_linked", label: "node→" };
    if (title.includes("stack")) return { kind: "ds_stack", label: "LIFO" };
    if (title.includes("queue") || title.includes("circular buffer")) return { kind: "ds_queue", label: "FIFO" };
    if (title.includes("binary search")) return { kind: "algo", label: "O(log)" };
    if (title.includes("hanoi")) return { kind: "ds_stack", label: "3-DISK" };

    // Files & Preprocessor
    if (title.includes("file") || title.includes("fopen") || title.includes("fprintf") || title.includes("fgets")) {
      return { kind: "file", label: "FILE*" };
    }
    if (title.includes("macro") || title.includes("preprocessor")) {
      return { kind: "preprocessor", label: "#def" };
    }

    // Dynamic Memory & Pointers
    if (title.includes("malloc")) return { kind: "memory", label: "malloc" };
    if (title.includes("calloc")) return { kind: "memory", label: "calloc" };
    if (title.includes("realloc")) return { kind: "memory", label: "realloc" };
    if (title.includes("double pointer") || title.includes("pointer to pointer")) return { kind: "pointer", label: "**ptr" };
    if (title.includes("void pointer")) return { kind: "pointer", label: "void*" };
    if (title.includes("function pointer") && !title.includes("typedef")) return { kind: "pointer", label: "(*fp)" };
    if (title.includes("pointer") || cat === "pointer") return { kind: "pointer", label: "*ptr" };

    // Structs, Unions, Enums, Bit Fields, Typedef
    if (title.includes("union")) return { kind: "usertypes", label: "union" };
    if (title.includes("enum")) return { kind: "usertypes", label: "enum" };
    if (title.includes("bit field")) return { kind: "usertypes", label: "bits" };
    if (title.includes("typedef")) return { kind: "usertypes", label: "typedef" };
    if (title.includes("struct") || cat === "struct_union") return { kind: "struct", label: "struct" };

    // Strings
    if (title.includes("strlen") || title.includes("string length")) return { kind: "string", label: "strlen" };
    if (title.includes("strcmp") || title.includes("compare")) return { kind: "string", label: "strcmp" };
    if (title.includes("concatenate") || title.includes("strcat")) return { kind: "string", label: "strcat" };
    if (title.includes("palindrome string")) return { kind: "string", label: "\"aba\"" };
    if (title.includes("anagram")) return { kind: "string", label: "\"abc\"" };
    if (title.includes("uppercase")) return { kind: "string", label: "\"ABC\"" };
    if (title.includes("string") || title.includes("vowel") || title.includes("word & line") || cat === "string") {
      return { kind: "string", label: "\"Hello\"" };
    }

    // Matrices & Arrays
    if (title.includes("matrix")) return { kind: "array", label: "[r][c]" };
    if (title.includes("bubble sort") || title.includes("sort")) return { kind: "algo", label: "SORT" };
    if (title.includes("linear search") || title.includes("search")) return { kind: "algo", label: "FIND" };
    if (title.includes("array") || cat === "array") return { kind: "array", label: "arr[i]" };

    // Recursion & Functions
    if (title.includes("recursive") || title.includes("recursion")) return { kind: "recursion", label: "f(f(n))" };
    if (title.includes("static variable")) return { kind: "storage", label: "static" };
    if (title.includes("call by value")) return { kind: "function", label: "val" };
    if (title.includes("prototype")) return { kind: "function", label: "fn()" };
    if (title.includes("function") || cat === "function") return { kind: "function", label: "f(x)" };

    // Mini Projects
    if (title.includes("atm")) return { kind: "features", label: "PIN" };
    if (title.includes("grade sheet")) return { kind: "history", label: "A+" };
    if (title.includes("electricity")) return { kind: "operators", label: "kWh" };
    if (cat === "mini_project") return { kind: "laptop", label: "APP" };

    // Number Theory & Conversions
    if (title.includes("binary") || title.includes("decimal")) return { kind: "datatypes", label: "0101" };
    if (title.includes("prime") || title.includes("sieve")) return { kind: "algo", label: "PRIME" };
    if (title.includes("gcd") || title.includes("lcm")) return { kind: "operators", label: "GCD" };
    if (title.includes("armstrong") || title.includes("strong number") || title.includes("perfect number")) {
      return { kind: "cubes", label: "153" };
    }
    if (title.includes("palindrome")) return { kind: "cubes", label: "121" };
    if (title.includes("fibonacci")) return { kind: "algo", label: "FIB" };
    if (title.includes("factorial")) return { kind: "operators", label: "n!" };
    if (title.includes("reverse")) return { kind: "loop", label: "rev" };

    // Loops & Patterns
    if (title.includes("pattern") || title.includes("pyramid") || title.includes("triangle star")) {
      return { kind: "structure", label: "* * *" };
    }
    if (title.includes("multiplication table")) return { kind: "loop", label: "n×i" };
    if (title.includes("continue")) return { kind: "loop", label: "next" };
    if (title.includes("power")) return { kind: "operators", label: "a^b" };
    if (title.includes("loop") || cat === "loop") return { kind: "loop", label: "for" };

    // Conditionals & Switch
    if (title.includes("calculator")) return { kind: "operators", label: "+ - ×" };
    if (title.includes("switch")) return { kind: "flowchart", label: "switch" };
    if (title.includes("leap year")) return { kind: "history", label: "366" };
    if (title.includes("quadratic")) return { kind: "function", label: "x²" };
    if (title.includes("triangle")) return { kind: "flowchart", label: "Δ" };
    if (title.includes("grade")) return { kind: "flowchart", label: "if/el" };
    if (title.includes("even") || title.includes("odd")) return { kind: "flowchart", label: "% 2" };
    if (title.includes("positive") || title.includes("negative")) return { kind: "flowchart", label: "> 0" };
    if (title.includes("largest")) return { kind: "algo", label: "MAX" };
    if (cat === "conditional") return { kind: "flowchart", label: "if()" };

    // Basic I/O, Types, Math
    if (title.includes("hello world")) return { kind: "laptop", label: "C" };
    if (title.includes("ascii")) return { kind: "datatypes", label: "char" };
    if (title.includes("size of")) return { kind: "datatypes", label: "sizeof" };
    if (title.includes("swap")) return { kind: "cubes", label: "a⇄b" };
    if (title.includes("circle") || title.includes("area")) return { kind: "operators", label: "πr²" };
    if (title.includes("celsius") || title.includes("fahrenheit")) return { kind: "operators", label: "°C→°F" };
    if (title.includes("interest")) return { kind: "operators", label: "SI" };
    if (title.includes("quotient") || title.includes("remainder")) return { kind: "operators", label: "/ %" };
    if (title.includes("add two") || title.includes("sum")) return { kind: "operators", label: "a+b" };
    if (cat === "basic") return { kind: "io", label: "printf()" };
    if (cat === "number") return { kind: "datatypes", label: "int" };

    const fallbacks = ["laptop", "io", "cubes", "datatypes", "operators", "flowchart", "loop", "function", "array", "string", "pointer", "struct"];
    return { kind: fallbacks[idx % fallbacks.length], label: `P${idx + 1}` };
  }

  function getProgramCardAssets(program, idx) {
    const theme = getTheme(program, idx);
    const spec = resolveProgramSpec(program, idx);
    return {
      gradient: theme.gradient,
      badgeBg: theme.badgeBg,
      accent: theme.accent,
      kind: spec.kind,
      svg: renderIllustration(spec.kind, spec.label, `p_${idx}`)
    };
  }

  // C++ Purple-Anchored Pastel-Left -> Vibrant-Right Palettes (#7C3AED theme).
  // Left stays bright & airy so dark navy (#0F172A) titles remain crisp & readable.
  const CPP_PALETTES = [
    { start: [244, 240, 255], mid: [218, 206, 255], end: [124, 58, 237], badge: ["#7C3AED", "#6D28D9"], accent: "#7C3AED" },
    { start: [240, 242, 255], mid: [212, 210, 254], end: [109, 40, 217], badge: ["#6D28D9", "#5B21B6"], accent: "#7C3AED" },
    { start: [250, 242, 255], mid: [232, 208, 255], end: [147, 51, 234], badge: ["#7C3AED", "#6D28D9"], accent: "#7C3AED" },
    { start: [238, 242, 255], mid: [206, 212, 254], end: [99, 102, 241], badge: ["#6D28D9", "#4F46E5"], accent: "#7C3AED" },
    { start: [248, 240, 255], mid: [228, 204, 252], end: [168, 85, 247], badge: ["#7C3AED", "#6D28D9"], accent: "#7C3AED" },
    { start: [242, 238, 255], mid: [214, 198, 255], end: [139, 92, 246], badge: ["#7C3AED", "#5B21B6"], accent: "#7C3AED" },
    { start: [252, 240, 252], mid: [238, 204, 248], end: [162, 62, 224], badge: ["#7C3AED", "#6D28D9"], accent: "#7C3AED" },
    { start: [236, 242, 255], mid: [202, 208, 255], end: [112, 72, 232], badge: ["#6D28D9", "#5B21B6"], accent: "#7C3AED" },
    { start: [245, 242, 255], mid: [220, 212, 254], end: [130, 68, 240], badge: ["#7C3AED", "#6D28D9"], accent: "#7C3AED" },
    { start: [248, 244, 255], mid: [224, 210, 255], end: [152, 78, 238], badge: ["#7C3AED", "#5B21B6"], accent: "#7C3AED" }
  ];

  function getCppTheme(item, idx) {
    const n = Math.max(0, Number(idx) || 0);
    const p = CPP_PALETTES[n % CPP_PALETTES.length];
    const band = Math.floor(n / CPP_PALETTES.length);
    const angle = 112 + ((n * 7) % 34);
    const midStop = 42 + ((n * 5) % 14);
    const dR = ((band * 9 + n * 3) % 18) - 8;
    const dG = ((band * 7 + n * 5) % 16) - 7;
    const dB = ((band * 11 + n * 2) % 18) - 8;
    const c0 = shiftRgb(p.start, Math.round(dR * 0.35), Math.round(dG * 0.35), Math.round(dB * 0.35));
    const c1 = shiftRgb(p.mid, Math.round(dR * 0.65), Math.round(dG * 0.65), Math.round(dB * 0.65));
    const c2 = shiftRgb(p.end, dR, dG, dB);
    return {
      gradient: `linear-gradient(${angle}deg, ${c0} 0%, ${c1} ${midStop}%, ${c2} 100%)`,
      badgeBg: "linear-gradient(90deg, #7C3AED, #6D28D9)",
      accent: "#7C3AED"
    };
  }

  function resolveCppSpec(item, idx) {
    const title = String((item && (item.topicName || item.title || item.name)) || "").toLowerCase();
    const cat = String((item && item.category) || "").toLowerCase();

    // C++ OOP & Modern Features
    if (title.includes("smart pointer") || title.includes("unique_ptr") || title.includes("shared_ptr") || title.includes("weak_ptr")) {
      return { kind: "memory", label: "uniq*" };
    }
    if (title.includes("move semantics") || title.includes("rvalue")) return { kind: "pointer", label: "&&" };
    if (title.includes("lambda")) return { kind: "function", label: "[]()" };
    if (title.includes("exception") || title.includes("try") || title.includes("catch")) return { kind: "stdlib", label: "catch" };
    if (title.includes("template") || title.includes("generic")) return { kind: "cubes", label: "<T>" };
    if (title.includes("namespace")) return { kind: "structure", label: "std::" };
    if (title.includes("stl") || title.includes("vector")) return { kind: "array", label: "vec<T>" };
    if (title.includes("map") || title.includes("set") || title.includes("pair")) return { kind: "struct", label: "map<>" };
    if (title.includes("linked list")) return { kind: "ds_linked", label: "node→" };
    if (title.includes("stack")) return { kind: "ds_stack", label: "LIFO" };
    if (title.includes("queue")) return { kind: "ds_queue", label: "FIFO" };
    if (title.includes("polymorphism") || title.includes("virtual")) return { kind: "features", label: "virt" };
    if (title.includes("inheritance")) return { kind: "struct", label: "A → B" };
    if (title.includes("encapsulation") || title.includes("abstraction") || title.includes("abstract")) return { kind: "storage", label: "OOP" };
    if (title.includes("constructor") || title.includes("destructor")) return { kind: "compiler", label: "ctor()" };
    if (title.includes("operator overload")) return { kind: "operators", label: "op+" };
    if (title.includes("friend")) return { kind: "struct", label: "friend" };
    if (title.includes("class") || title.includes("object") || cat === "oop") return { kind: "struct", label: "class" };

    // Files & Preprocessor
    if (title.includes("file") || title.includes("fstream") || title.includes("ifstream") || title.includes("ofstream")) {
      return { kind: "file", label: "fstream" };
    }
    if (title.includes("preprocessor") || title.includes("macro") || title.includes("header")) {
      return { kind: "preprocessor", label: "#incl" };
    }

    // Memory, Pointers & References
    if (title.includes("dynamic") || title.includes("new") || title.includes("delete") || title.includes("heap")) {
      return { kind: "memory", label: "new[]" };
    }
    if (title.includes("reference")) return { kind: "pointer", label: "&ref" };
    if (title.includes("pointer") || title.includes("this")) return { kind: "pointer", label: "*ptr" };

    // Struct, Union, Enum
    if (title.includes("enum")) return { kind: "usertypes", label: "enum" };
    if (title.includes("union")) return { kind: "usertypes", label: "union" };
    if (title.includes("struct")) return { kind: "struct", label: "struct" };

    // Strings
    if (title.includes("string") || title.includes("palindrome") && title.includes("str") || title.includes("vowel") || title.includes("anagram") || cat === "string") {
      return { kind: "string", label: "std::str" };
    }

    // Arrays, Matrices & Algorithms
    if (title.includes("matrix")) return { kind: "array", label: "[r][c]" };
    if (title.includes("sort")) return { kind: "algo", label: "SORT" };
    if (title.includes("search")) return { kind: "algo", label: "FIND" };
    if (title.includes("array") || cat === "array") return { kind: "array", label: "arr[i]" };

    // Recursion & Functions
    if (title.includes("recursion") || title.includes("recursive") || title.includes("hanoi")) return { kind: "recursion", label: "f(f(n))" };
    if (title.includes("inline")) return { kind: "function", label: "inline" };
    if (title.includes("overload")) return { kind: "function", label: "fn(T)" };
    if (title.includes("function") || cat === "function") return { kind: "function", label: "f(x)" };

    // Intro, History, Features, I/O
    if (title.includes("introduction") || title.includes("hello world") || title.includes("first")) return { kind: "laptop", label: "C++" };
    if (title.includes("history")) return { kind: "history", label: "1985" };
    if (title.includes("feature")) return { kind: "features", label: "OOP" };
    if (title.includes("cin") || title.includes("cout") || title.includes("iostream") || title.includes("input") || title.includes("output") || title.includes("manipulator")) {
      return { kind: "io", label: "cout<<" };
    }
    if (title.includes("comment") || title.includes("keyword") || title.includes("identifier") || title.includes("token")) {
      return { kind: "cubes", label: "auto" };
    }
    if (title.includes("variable") || title.includes("constant") || title.includes("swap")) return { kind: "cubes", label: "const" };
    if (title.includes("data type") || title.includes("type cast") || title.includes("ascii") || title.includes("sizeof") || title.includes("binary") || title.includes("decimal")) {
      return { kind: "datatypes", label: "types" };
    }

    // Operators, Loops, Conditionals, Numbers
    if (title.includes("pattern") || title.includes("pyramid")) return { kind: "structure", label: "* * *" };
    if (title.includes("switch")) return { kind: "flowchart", label: "switch" };
    if (title.includes("loop") || title.includes("for") || title.includes("while") || title.includes("break") || title.includes("continue") || cat === "loop") {
      return { kind: "loop", label: "for" };
    }
    if (title.includes("if") || title.includes("else") || title.includes("even") || title.includes("odd") || title.includes("leap") || title.includes("grade") || title.includes("conditional") || cat === "conditional") {
      return { kind: "flowchart", label: "if/el" };
    }
    if (title.includes("prime") || title.includes("fibonacci") || title.includes("armstrong") || title.includes("palindrome") || title.includes("largest")) {
      return { kind: "algo", label: "ALGO" };
    }
    if (title.includes("operator") || title.includes("calculator") || title.includes("factorial") || title.includes("sum") || title.includes("add") || title.includes("area") || title.includes("gcd") || title.includes("power")) {
      return { kind: "operators", label: "+ - *" };
    }
    if (cat === "mini_project") return { kind: "laptop", label: "APP" };
    if (cat === "basic") return { kind: "io", label: "cout<<" };
    if (cat === "number") return { kind: "datatypes", label: "int" };

    const fallbacks = ["laptop", "struct", "cubes", "datatypes", "operators", "flowchart", "loop", "function", "array", "string", "pointer", "memory"];
    return { kind: fallbacks[idx % fallbacks.length], label: "C++" };
  }

  function getCppLessonCardAssets(lesson, idx) {
    const theme = getCppTheme(lesson, idx);
    const spec = resolveCppSpec(lesson, idx);
    return {
      gradient: theme.gradient,
      badgeBg: theme.badgeBg,
      accent: theme.accent,
      kind: spec.kind,
      svg: renderIllustration(spec.kind, spec.label, `cpp_l_${idx}`)
    };
  }

  function getCppProgramCardAssets(program, idx) {
    const theme = getCppTheme(program, idx + 3);
    const spec = resolveCppSpec(program, idx);
    return {
      gradient: theme.gradient,
      badgeBg: theme.badgeBg,
      accent: theme.accent,
      kind: spec.kind,
      svg: renderIllustration(spec.kind, spec.label, `cpp_p_${idx}`)
    };
  }

  // Java Orange-Anchored Pastel-Left -> Vibrant-Right Palettes (#D97706 theme).
  // Left stays warm, bright & airy so dark navy (#0F172A) titles remain crisp & readable.
  const JAVA_PALETTES = [
    { start: [255, 248, 236], mid: [254, 224, 174], end: [217, 119, 6], badge: ["#B45309", "#92400E"], accent: "#B45309" },
    { start: [255, 245, 232], mid: [253, 214, 162], end: [234, 88, 12], badge: ["#B45309", "#92400E"], accent: "#B45309" },
    { start: [255, 250, 235], mid: [254, 232, 168], end: [245, 158, 11], badge: ["#B45309", "#92400E"], accent: "#B45309" },
    { start: [254, 246, 232], mid: [252, 218, 166], end: [180, 83, 9], badge: ["#B45309", "#78350F"], accent: "#B45309" },
    { start: [255, 244, 235], mid: [254, 212, 172], end: [224, 108, 24], badge: ["#B45309", "#92400E"], accent: "#B45309" },
    { start: [255, 249, 230], mid: [253, 228, 160], end: [202, 138, 4], badge: ["#B45309", "#92400E"], accent: "#B45309" },
    { start: [255, 243, 234], mid: [252, 206, 168], end: [230, 102, 18], badge: ["#B45309", "#92400E"], accent: "#B45309" },
    { start: [254, 247, 236], mid: [251, 222, 176], end: [194, 96, 10], badge: ["#B45309", "#78350F"], accent: "#B45309" },
    { start: [255, 246, 228], mid: [254, 220, 156], end: [232, 134, 8], badge: ["#B45309", "#92400E"], accent: "#B45309" },
    { start: [255, 248, 238], mid: [253, 218, 174], end: [210, 114, 14], badge: ["#B45309", "#78350F"], accent: "#B45309" }
  ];

  function getJavaTheme(item, idx) {
    const n = Math.max(0, Number(idx) || 0);
    const p = JAVA_PALETTES[n % JAVA_PALETTES.length];
    const band = Math.floor(n / JAVA_PALETTES.length);
    const angle = 112 + ((n * 7) % 34);
    const midStop = 42 + ((n * 5) % 14);
    const dR = ((band * 9 + n * 3) % 18) - 8;
    const dG = ((band * 7 + n * 5) % 16) - 7;
    const dB = ((band * 11 + n * 2) % 18) - 8;
    const c0 = shiftRgb(p.start, Math.round(dR * 0.35), Math.round(dG * 0.35), Math.round(dB * 0.35));
    const c1 = shiftRgb(p.mid, Math.round(dR * 0.65), Math.round(dG * 0.65), Math.round(dB * 0.65));
    const c2 = shiftRgb(p.end, dR, dG, dB);
    return {
      gradient: `linear-gradient(${angle}deg, ${c0} 0%, ${c1} ${midStop}%, ${c2} 100%)`,
      badgeBg: "linear-gradient(90deg, #D97706, #B45309)",
      accent: "#D97706"
    };
  }

  function resolveJavaSpec(item, idx) {
    const title = String((item && (item.topicName || item.title || item.name)) || "").toLowerCase();
    const cat = String((item && (item.category || item.sectionTag)) || "").toLowerCase();

    // JVM, Memory, Performance & Security
    if (title.includes("garbage") || title.includes("gc ") || title.includes("jvm memory") || title.includes("heap") || title.includes("stack vs") || cat.includes("jvm memory")) {
      return { kind: "memory", label: "JVM" };
    }
    if (title.includes("class load") || title.includes("bytecode") || title.includes("jdk") || title.includes("jre") || title.includes("jvm") || cat.includes("jvm internals") || cat.includes("environment")) {
      return { kind: "compiler", label: "javac" };
    }
    if (title.includes("security") || title.includes("crypto") || title.includes("auth") || cat.includes("security")) {
      return { kind: "storage", label: "SEC" };
    }
    if (title.includes("performance") || title.includes("tuning") || title.includes("profil") || title.includes("observ") || cat.includes("performance") || cat.includes("observability")) {
      return { kind: "features", label: "PERF" };
    }

    // Modern Java, Build Tools, Testing, DB & Networking
    if (title.includes("lambda") || title.includes("functional interface") || title.includes("method reference")) {
      return { kind: "function", label: "-> {}" };
    }
    if (title.includes("stream") || title.includes("collector") || title.includes("optional")) {
      return { kind: "ds_queue", label: "Stream" };
    }
    if (title.includes("record") || title.includes("sealed") || title.includes("pattern match")) {
      return { kind: "struct", label: "record" };
    }
    if (title.includes("thread") || title.includes("concurren") || title.includes("executor") || title.includes("synchron") || title.includes("lock") || title.includes("atomic") || title.includes("virtual") || cat.includes("concurrency")) {
      return { kind: "loop", label: "Thread" };
    }
    if (title.includes("jdbc") || title.includes("database") || title.includes("sql") || cat.includes("database")) {
      return { kind: "storage", label: "JDBC" };
    }
    if (title.includes("socket") || title.includes("http") || title.includes("network") || title.includes("url") || cat.includes("networking")) {
      return { kind: "io", label: "HTTP" };
    }
    if (title.includes("junit") || title.includes("mock") || title.includes("test") || cat.includes("testing")) {
      return { kind: "features", label: "JUnit" };
    }
    if (title.includes("maven") || title.includes("gradle") || title.includes("build") || title.includes("jar") || cat.includes("build tools")) {
      return { kind: "compiler", label: "build" };
    }

    // Exceptions, Generics, Collections & Data Structures
    if (title.includes("exception") || title.includes("try") || title.includes("catch") || title.includes("throw") || title.includes("finally") || cat.includes("exception")) {
      return { kind: "stdlib", label: "catch" };
    }
    if (title.includes("generic") || title.includes("wildcard") || cat.includes("generic")) {
      return { kind: "cubes", label: "<T>" };
    }
    if (title.includes("linkedlist") || title.includes("linked list")) return { kind: "ds_linked", label: "List→" };
    if (title.includes("stack")) return { kind: "ds_stack", label: "LIFO" };
    if (title.includes("queue") || title.includes("deque")) return { kind: "ds_queue", label: "FIFO" };
    if (title.includes("hashmap") || title.includes("hashset") || title.includes("treemap") || title.includes("map") || title.includes("set")) {
      return { kind: "struct", label: "Map<>" };
    }
    if (title.includes("arraylist") || title.includes("collection") || title.includes("iterator") || title.includes("comparator") || cat === "collection" || cat.includes("collections")) {
      return { kind: "array", label: "List<T>" };
    }

    // File I/O, NIO, Serialization & Config
    if (title.includes("file") || title.includes("nio") || title.includes("path") || title.includes("serializ") || title.includes("config") || title.includes("properties") || cat.includes("file") || cat.includes("nio") || cat.includes("serialization")) {
      return { kind: "file", label: "NIO.2" };
    }

    // OOP Core
    if (title.includes("polymorphism") || title.includes("override") || title.includes("dynamic dispatch")) return { kind: "features", label: "@Ovr" };
    if (title.includes("inheritance") || title.includes("extends") || title.includes("super")) return { kind: "struct", label: "extends" };
    if (title.includes("interface") || title.includes("implements") || title.includes("abstract") || title.includes("encapsulation")) {
      return { kind: "storage", label: "OOP" };
    }
    if (title.includes("constructor") || title.includes("this keyword") || title.includes("this()")) return { kind: "compiler", label: "new()" };
    if (title.includes("enum")) return { kind: "usertypes", label: "enum" };
    if (title.includes("annotation") || title.includes("reflection") || title.includes("package") || title.includes("module") || title.includes("modifier") || title.includes("access")) {
      return { kind: "preprocessor", label: "@Meta" };
    }
    if (title.includes("class") || title.includes("object") || cat === "oop" || cat.includes("oop")) return { kind: "struct", label: "class" };

    // Strings & Text
    if (title.includes("string") || title.includes("regex") || title.includes("char") || title.includes("vowel") || title.includes("anagram") || cat === "string" || cat.includes("text")) {
      return { kind: "string", label: "String" };
    }

    // Arrays, Matrices & Algorithms
    if (title.includes("matrix")) return { kind: "array", label: "[r][c]" };
    if (title.includes("sort")) return { kind: "algo", label: "SORT" };
    if (title.includes("search")) return { kind: "algo", label: "FIND" };
    if (title.includes("array") || cat === "array" || cat.includes("arrays")) return { kind: "array", label: "arr[]" };

    // Methods & Recursion
    if (title.includes("recursion") || title.includes("recursive") || title.includes("hanoi")) return { kind: "recursion", label: "f(f(n))" };
    if (title.includes("method") || title.includes("overload") || title.includes("varargs") || cat === "method" || cat.includes("methods")) {
      return { kind: "function", label: "void()" };
    }

    // Fundamentals, I/O, Types, Operators, Control Flow & Loops
    if (title.includes("introduction") || title.includes("hello world") || title.includes("first")) return { kind: "laptop", label: "Java" };
    if (title.includes("history")) return { kind: "history", label: "1995" };
    if (title.includes("feature") || title.includes("application")) return { kind: "features", label: "JVM" };
    if (title.includes("scanner") || title.includes("println") || title.includes("print") || title.includes("input") || title.includes("output") || cat.includes("i/o")) {
      return { kind: "io", label: "out.p" };
    }
    if (title.includes("variable") || title.includes("constant") || title.includes("final") || title.includes("static") || title.includes("keyword") || title.includes("comment") || title.includes("swap")) {
      return { kind: "cubes", label: "final" };
    }
    if (title.includes("data type") || title.includes("primitive") || title.includes("wrapper") || title.includes("autobox") || title.includes("cast") || title.includes("ascii") || title.includes("unicode")) {
      return { kind: "datatypes", label: "types" };
    }
    if (title.includes("pattern") || title.includes("pyramid")) return { kind: "structure", label: "* * *" };
    if (title.includes("switch")) return { kind: "flowchart", label: "switch" };
    if (title.includes("loop") || title.includes("for") || title.includes("while") || title.includes("break") || title.includes("continue") || cat === "loop" || cat.includes("loops")) {
      return { kind: "loop", label: "for" };
    }
    if (title.includes("if") || title.includes("else") || title.includes("even") || title.includes("odd") || title.includes("leap") || title.includes("grade") || title.includes("conditional") || cat === "conditional" || cat.includes("control")) {
      return { kind: "flowchart", label: "if/el" };
    }
    if (title.includes("prime") || title.includes("fibonacci") || title.includes("armstrong") || title.includes("palindrome") || title.includes("largest")) {
      return { kind: "algo", label: "ALGO" };
    }
    if (title.includes("operator") || title.includes("calculator") || title.includes("factorial") || title.includes("sum") || title.includes("add") || title.includes("area") || title.includes("celsius") || title.includes("gcd") || title.includes("power")) {
      return { kind: "operators", label: "+ - *" };
    }
    if (cat === "basic") return { kind: "io", label: "Java" };
    if (cat === "number") return { kind: "datatypes", label: "int" };

    const fallbacks = ["laptop", "struct", "cubes", "datatypes", "operators", "flowchart", "loop", "function", "array", "string", "compiler", "memory"];
    return { kind: fallbacks[idx % fallbacks.length], label: "Java" };
  }

  function getJavaLessonCardAssets(lesson, idx) {
    const theme = getJavaTheme(lesson, idx);
    const spec = resolveJavaSpec(lesson, idx);
    return {
      gradient: theme.gradient,
      badgeBg: theme.badgeBg,
      accent: theme.accent,
      kind: spec.kind,
      svg: renderIllustration(spec.kind, spec.label, `java_l_${idx}`)
    };
  }

  function getJavaProgramCardAssets(program, idx) {
    const theme = getJavaTheme(program, idx + 3);
    const spec = resolveJavaSpec(program, idx);
    return {
      gradient: theme.gradient,
      badgeBg: theme.badgeBg,
      accent: theme.accent,
      kind: spec.kind,
      svg: renderIllustration(spec.kind, spec.label, `java_p_${idx}`)
    };
  }

  // =========================================================================
  // GLOBAL REUSABLE CARD DESIGN SYSTEM (ALL PBRAIN COURSES & LANGUAGES)
  // Master visual reference: C Programming Lessons & Programs (.c-lesson-art-card)
  // =========================================================================
  const COURSE_ACCENTS = {
    lang_c: "#2563EB",
    lang_cpp: "#7C3AED",
    lang_java: "#D97706",
    lang_python: "#059669",
    lang_html: "#E11D48",
    lang_css: "#0284C7",
    lang_html_css: "#E11D48",
    r_programming: "#0369A1",
    cyber_security: "#0F766E",
    linux: "#0284C7",
    data_science: "#059669",
    machine_learning: "#E11D48",
    ai: "#D97706",
    dsa: "#4F46E5",
    campus_prep: "#EA580C"
  };

  function artEsc(s) {
    return String(s == null ? "" : s)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function hexToRgbArr(hex) {
    const clean = String(hex || "#2563EB").replace("#", "").trim();
    const full = clean.length === 3 ? clean.split("").map(c => c + c).join("") : clean;
    const n = parseInt(full, 16);
    if (!Number.isFinite(n)) return [37, 99, 235];
    return [(n >> 16) & 255, (n >> 8) & 255, n & 255];
  }

  function rgbArrToHex(arr) {
    return "#" + arr.map(v => Math.max(0, Math.min(255, Math.round(v))).toString(16).padStart(2, "0")).join("").toUpperCase();
  }

  function mixRgb(a, b, t) {
    return [
      Math.round(a[0] + (b[0] - a[0]) * t),
      Math.round(a[1] + (b[1] - a[1]) * t),
      Math.round(a[2] + (b[2] - a[2]) * t)
    ];
  }

  function buildCoursePalettes(accentHex) {
    const base = hexToRgbArr(accentHex);
    const white = [255, 255, 255];
    const dark = [15, 23, 42];
    const warmTint = mixRgb(base, [255, 245, 225], 0.16);
    const coolTint = mixRgb(base, [220, 236, 255], 0.14);
    const deepTint = mixRgb(base, dark, 0.14);
    const brightTint = mixRgb(base, white, 0.12);
    const anchors = [base, coolTint, warmTint, deepTint, brightTint];
    const palettes = [];
    for (let i = 0; i < 10; i++) {
      const a = anchors[i % anchors.length];
      const start = mixRgb(white, a, 0.05 + (i % 3) * 0.015);
      const mid = mixRgb(white, a, 0.22 + (i % 4) * 0.03);
      const endShift = (i % 2 === 0) ? 1 : -1;
      const end = [
        Math.max(0, Math.min(255, a[0] + endShift * ((i * 5) % 18))),
        Math.max(0, Math.min(255, a[1] - endShift * ((i * 3) % 14))),
        Math.max(0, Math.min(255, a[2] + endShift * ((i * 7) % 16)))
      ];
      palettes.push({ start, mid, end });
    }
    return palettes;
  }

  const _paletteCache = new Map();

  function getCourseTheme(courseKey, idx, accentOverride) {
    const accent = String(accentOverride || COURSE_ACCENTS[courseKey] || "#2563EB").toUpperCase();
    if (!_paletteCache.has(accent)) {
      _paletteCache.set(accent, buildCoursePalettes(accent));
    }
    const palettes = _paletteCache.get(accent);
    const n = Math.max(0, Number(idx) || 0);
    const p = palettes[n % palettes.length];
    const band = Math.floor(n / palettes.length);
    const angle = 112 + ((n * 7) % 34);
    const midStop = 42 + ((n * 5) % 14);
    const dR = ((band * 9 + n * 3) % 18) - 8;
    const dG = ((band * 7 + n * 5) % 16) - 7;
    const dB = ((band * 11 + n * 2) % 18) - 8;
    const c0 = shiftRgb(p.start, Math.round(dR * 0.3), Math.round(dG * 0.3), Math.round(dB * 0.3));
    const c1 = shiftRgb(p.mid, Math.round(dR * 0.6), Math.round(dG * 0.6), Math.round(dB * 0.6));
    const c2 = shiftRgb(p.end, dR, dG, dB);
    const baseRgb = hexToRgbArr(accent);
    const badgeDark = rgbArrToHex(mixRgb(baseRgb, [15, 23, 42], 0.22));
    return {
      gradient: `linear-gradient(${angle}deg, ${c0} 0%, ${c1} ${midStop}%, ${c2} 100%)`,
      badgeBg: `linear-gradient(90deg, ${accent}, ${badgeDark})`,
      accent
    };
  }

  function resolveUniversalSpec(courseKey, item, idx) {
    const title = String((item && (item.topicName || item.title || item.name)) || "").toLowerCase();
    const cat = String((item && (item.category || item.sectionTag || item.module || item.domainCategory || item.techFocus || item.tech)) || "").toLowerCase();
    const shortLabels = {
      lang_python: "Py",
      lang_html: "HTML",
      lang_css: "CSS",
      lang_html_css: "Web",
      r_programming: "R",
      linux: "$ sh",
      data_science: "DS",
      machine_learning: "ML",
      ai: "AI",
      cyber_security: "Sec",
      dsa: "DSA",
      campus_prep: "Job"
    };
    const fallbackLabel = shortLabels[courseKey] || "Code";

    // Web: HTML & CSS
    if (courseKey === "lang_html" || courseKey === "lang_css" || courseKey === "lang_html_css") {
      if (title.includes("grid")) return { kind: "array", label: "grid" };
      if (title.includes("flex")) return { kind: "structure", label: "flex" };
      if (title.includes("animation") || title.includes("keyframe") || title.includes("transition")) return { kind: "loop", label: "@kf" };
      if (title.includes("form") || title.includes("input") || title.includes("button")) return { kind: "io", label: "<form>" };
      if (title.includes("table")) return { kind: "array", label: "<table>" };
      if (title.includes("image") || title.includes("video") || title.includes("audio") || title.includes("svg") || title.includes("canvas")) return { kind: "features", label: "<svg>" };
      if (title.includes("nav") || title.includes("header") || title.includes("footer") || title.includes("semantic") || title.includes("layout")) return { kind: "structure", label: "<main>" };
      if (title.includes("color") || title.includes("gradient") || title.includes("font") || title.includes("text") || title.includes("typography")) return { kind: "string", label: "CSS" };
      if (title.includes("media") || title.includes("responsive") || title.includes("viewport")) return { kind: "laptop", label: "@med" };
      if (title.includes("selector") || title.includes("box model") || title.includes("margin") || title.includes("padding") || title.includes("border") || cat.includes("css")) return { kind: "cubes", label: ".css" };
      return { kind: (idx % 2 === 0 ? "laptop" : "structure"), label: cat.includes("css") ? "CSS" : "HTML" };
    }

    // Cyber Security
    if (courseKey === "cyber_security") {
      if (title.includes("crypto") || title.includes("encrypt") || title.includes("hash") || title.includes("aes") || title.includes("rsa") || title.includes("cipher")) return { kind: "storage", label: "SHA" };
      if (title.includes("network") || title.includes("firewall") || title.includes("packet") || title.includes("tcp") || title.includes("dns") || title.includes("port")) return { kind: "io", label: "TCP" };
      if (title.includes("malware") || title.includes("phish") || title.includes("inject") || title.includes("xss") || title.includes("sql")) return { kind: "stdlib", label: "ALERT" };
      if (title.includes("linux") || title.includes("shell") || title.includes("log") || title.includes("audit") || title.includes("permission")) return { kind: "compiler", label: "sudo" };
      if (title.includes("password") || title.includes("auth") || title.includes("access") || title.includes("rbac") || title.includes("zero trust")) return { kind: "struct", label: "AUTH" };
      if (title.includes("incident") || title.includes("forensic") || title.includes("threat") || title.includes("vuln")) return { kind: "flowchart", label: "SOC" };
      return { kind: (["storage", "io", "compiler", "features", "memory", "struct"][idx % 6]), label: "Sec" };
    }

    // Linux & Shell
    if (courseKey === "linux") {
      if (title.includes("git") || title.includes("branch") || title.includes("commit") || title.includes("merge")) return { kind: "struct", label: "git" };
      if (title.includes("pipe") || title.includes("grep") || title.includes("awk") || title.includes("sed") || title.includes("regex")) return { kind: "io", label: "grep" };
      if (title.includes("process") || title.includes("systemd") || title.includes("cron") || title.includes("daemon") || title.includes("signal")) return { kind: "loop", label: "ps" };
      if (title.includes("permission") || title.includes("chmod") || title.includes("chown") || title.includes("user") || title.includes("sudo") || title.includes("ssh")) return { kind: "storage", label: "chmod" };
      if (title.includes("network") || title.includes("curl") || title.includes("socket") || title.includes("ip ") || title.includes("dns")) return { kind: "io", label: "curl" };
      if (title.includes("file") || title.includes("dir") || title.includes("mount") || title.includes("disk") || title.includes("tar")) return { kind: "file", label: "/etc" };
      if (title.includes("script") || title.includes("bash") || title.includes("shell") || title.includes("variable") || title.includes("function")) return { kind: "compiler", label: "#!/sh" };
      if (title.includes("docker") || title.includes("container") || title.includes("kernel") || title.includes("memory")) return { kind: "memory", label: "kern" };
    }

    // Data Science, ML, AI & R
    if (["data_science", "machine_learning", "ai", "r_programming"].includes(courseKey)) {
      if (title.includes("neural") || title.includes("deep") || title.includes("mlp") || title.includes("cnn") || title.includes("rnn") || title.includes("transformer") || title.includes("attention") || title.includes("llm") || title.includes("gpt")) return { kind: "features", label: "NN" };
      if (title.includes("tree") || title.includes("forest") || title.includes("boost") || title.includes("decision")) return { kind: "flowchart", label: "Tree" };
      if (title.includes("cluster") || title.includes("kmeans") || title.includes("pca") || title.includes("unsupervised")) return { kind: "cubes", label: "PCA" };
      if (title.includes("regress") || title.includes("linear") || title.includes("logistic") || title.includes("gradient") || title.includes("loss")) return { kind: "operators", label: "y=mx" };
      if (title.includes("plot") || title.includes("chart") || title.includes("visual") || title.includes("ggplot") || title.includes("matplotlib") || title.includes("graph") || title.includes("hist")) return { kind: "array", label: "plot" };
      if (title.includes("pandas") || title.includes("data frame") || title.includes("dataframe") || title.includes("tibble") || title.includes("table") || title.includes("sql")) return { kind: "storage", label: "df[]" };
      if (title.includes("matrix") || title.includes("numpy") || title.includes("tensor") || title.includes("vector") || title.includes("array")) return { kind: "array", label: "vec[]" };
      if (title.includes("nlp") || title.includes("text") || title.includes("token") || title.includes("sentiment") || title.includes("string")) return { kind: "string", label: "NLP" };
      if (title.includes("search") || title.includes("a*") || title.includes("bfs") || title.includes("dfs") || title.includes("heuristic")) return { kind: "algo", label: "A*" };
      if (title.includes("probab") || title.includes("bayes") || title.includes("stat") || title.includes("mean") || title.includes("median") || title.includes("dist")) return { kind: "datatypes", label: "stat" };
      if (title.includes("prompt") || title.includes("agent") || title.includes("rag") || title.includes("genai")) return { kind: "laptop", label: "GenAI" };
    }

    // DSA
    if (courseKey === "dsa") {
      if (title.includes("linked")) return { kind: "ds_linked", label: "node→" };
      if (title.includes("stack")) return { kind: "ds_stack", label: "LIFO" };
      if (title.includes("queue") || title.includes("heap")) return { kind: "ds_queue", label: "FIFO" };
      if (title.includes("tree") || title.includes("bst") || title.includes("avl") || title.includes("trie")) return { kind: "flowchart", label: "BST" };
      if (title.includes("graph") || title.includes("dijkstra") || title.includes("bfs") || title.includes("dfs")) return { kind: "structure", label: "G(V,E)" };
      if (title.includes("sort") || title.includes("search")) return { kind: "algo", label: "SORT" };
      if (title.includes("hash")) return { kind: "struct", label: "Hash" };
      if (title.includes("dynamic") || title.includes("dp") || title.includes("recursion") || title.includes("backtrack")) return { kind: "recursion", label: "DP[]" };
      if (title.includes("array") || title.includes("matrix")) return { kind: "array", label: "arr[]" };
      if (title.includes("string")) return { kind: "string", label: "str" };
    }

    // Universal Programming Topics (Python + cross-course fallback)
    if (title.includes("linked list")) return { kind: "ds_linked", label: "node→" };
    if (title.includes("stack")) return { kind: "ds_stack", label: "LIFO" };
    if (title.includes("queue")) return { kind: "ds_queue", label: "FIFO" };
    if (title.includes("exception") || title.includes("try") || title.includes("catch") || title.includes("error")) return { kind: "stdlib", label: "try" };
    if (title.includes("file") || title.includes("csv") || title.includes("json") || title.includes("io")) return { kind: "file", label: "I/O" };
    if (title.includes("async") || title.includes("await") || title.includes("thread") || title.includes("concurren")) return { kind: "loop", label: "async" };
    if (title.includes("decorator") || title.includes("lambda") || title.includes("generator") || title.includes("closure")) return { kind: "function", label: "def()" };
    if (title.includes("class") || title.includes("object") || title.includes("inherit") || title.includes("oop") || title.includes("polymorph") || cat === "oop") return { kind: "struct", label: "class" };
    if (title.includes("dict") || title.includes("map") || title.includes("set") || title.includes("tuple")) return { kind: "struct", label: "{k:v}" };
    if (title.includes("list") || title.includes("array") || title.includes("matrix") || cat === "array") return { kind: "array", label: "list[]" };
    if (title.includes("sort") || title.includes("search") || title.includes("prime") || title.includes("fibonacci") || title.includes("armstrong") || title.includes("palindrome")) return { kind: "algo", label: "ALGO" };
    if (title.includes("string") || title.includes("regex") || title.includes("vowel") || title.includes("anagram") || cat === "string") return { kind: "string", label: "str" };
    if (title.includes("recursion") || title.includes("recursive") || title.includes("hanoi")) return { kind: "recursion", label: "f(f(n))" };
    if (title.includes("function") || title.includes("method") || title.includes("module") || cat === "function") return { kind: "function", label: "f(x)" };
    if (title.includes("loop") || title.includes("for ") || title.includes("while") || title.includes("comprehension") || cat === "loop") return { kind: "loop", label: "for" };
    if (title.includes("if") || title.includes("else") || title.includes("switch") || title.includes("match") || title.includes("condition") || cat === "conditional") return { kind: "flowchart", label: "if/el" };
    if (title.includes("pattern") || title.includes("pyramid")) return { kind: "structure", label: "* * *" };
    if (title.includes("variable") || title.includes("constant") || title.includes("swap") || title.includes("keyword")) return { kind: "cubes", label: "var" };
    if (title.includes("data type") || title.includes("type") || title.includes("cast") || title.includes("number") || cat === "number") return { kind: "datatypes", label: "types" };
    if (title.includes("operator") || title.includes("calculator") || title.includes("factorial") || title.includes("sum") || title.includes("add") || title.includes("area")) return { kind: "operators", label: "+ - *" };
    if (title.includes("input") || title.includes("output") || title.includes("print") || cat === "basic") return { kind: "io", label: "print" };
    if (title.includes("intro") || title.includes("hello") || title.includes("install") || title.includes("setup")) return { kind: "laptop", label: fallbackLabel };
    if (title.includes("history")) return { kind: "history", label: fallbackLabel };
    if (title.includes("feature")) return { kind: "features", label: fallbackLabel };

    const fallbacks = ["laptop", "struct", "cubes", "datatypes", "operators", "flowchart", "loop", "function", "array", "string", "compiler", "memory"];
    return { kind: fallbacks[idx % fallbacks.length], label: fallbackLabel };
  }

  function getCourseCardAssets(courseKey, item, idx, kindTag, accentOverride) {
    const safeTag = String(kindTag || "l").replace(/[^a-z0-9]/gi, "");
    const isProg = safeTag === "p" || safeTag === "prog";
    if (courseKey === "lang_c") return isProg ? getProgramCardAssets(item, idx) : getCardAssets(item, idx);
    if (courseKey === "lang_cpp") return isProg ? getCppProgramCardAssets(item, idx) : getCppLessonCardAssets(item, idx);
    if (courseKey === "lang_java") return isProg ? getJavaProgramCardAssets(item, idx) : getJavaLessonCardAssets(item, idx);

    const safeCourse = String(courseKey || "course").replace(/[^a-z0-9]/gi, "_");
    const theme = getCourseTheme(courseKey, isProg ? idx + 3 : idx, accentOverride);
    const spec = resolveUniversalSpec(courseKey, item, idx);
    return {
      gradient: theme.gradient,
      badgeBg: theme.badgeBg,
      accent: theme.accent,
      kind: spec.kind,
      svg: renderIllustration(spec.kind, spec.label, `${safeCourse}_${safeTag}_${idx}`)
    };
  }

  function renderLessonCardHtml(opts) {
    const o = opts || {};
    const art = o.art || getCourseCardAssets(o.courseKey, o.item, o.idx || 0, "l", o.accent);
    const doneCls = o.isDone ? " is-done" : "";
    const testIdAttr = o.dataTestId ? ` data-testid="${artEsc(o.dataTestId)}"` : "";
    const idAttr = o.dataId !== undefined && o.dataId !== null ? ` data-lesson-id="${artEsc(String(o.dataId))}"` : "";
    const onClickAttr = o.onClick ? ` onclick="${o.onClick}"` : "";
    return `
      <button class="c-lesson-art-card${doneCls}" style="background:${art.gradient};"${testIdAttr}${idAttr}${onClickAttr} type="button">
        <span class="c-lesson-art-content">
          <span class="c-lesson-art-badges">
            <span class="c-lesson-pill" style="background:${art.badgeBg};">${artEsc(o.badgeText || `LESSON #${(o.idx || 0) + 1}`)}</span>
            ${o.isDone ? `<span class="c-lesson-done-pill">✓ DONE</span>` : ""}
          </span>
          <span class="c-lesson-art-title">${artEsc(o.title || "")}</span>
          <span class="c-lesson-art-arrow${doneCls}" aria-hidden="true">${o.isDone ? "✓" : "→"}</span>
        </span>
        <span class="c-lesson-art-visual" aria-hidden="true">${art.svg}</span>
      </button>`;
  }

  // Dedicated 3D illustration archetype + crisp micro-label for all 37 DSA Practice Problems.
  // Reuses the exact same isometric SVG renderers and DSA #4F46E5 palette without altering DSA lessons or other courses.
  function resolveDsaPracticeSpec(problem, idx) {
    const title = String((problem && (problem.title || problem.name)) || "").toLowerCase();
    const cat = String((problem && problem.category) || "").toUpperCase();
    const num = Number((problem && problem.number) || (idx + 1));

    // Graphs (#30 - #37)
    if (title.includes("dijkstra")) return { kind: "structure", label: "SP-D" };
    if (title.includes("bellman")) return { kind: "structure", label: "B-F" };
    if (title.includes("kruskal")) return { kind: "flowchart", label: "MST" };
    if (title.includes("prim")) return { kind: "flowchart", label: "PRIM" };
    if (title.includes("topological") || title.includes("kahn") || title.includes("dag")) return { kind: "algo", label: "DAG" };
    if (title.includes("weighted")) return { kind: "structure", label: "w(u,v)" };
    if (title.includes("directed")) return { kind: "ds_linked", label: "u → v" };
    if (title.includes("adjacency") || cat === "GRAPHS") return { kind: "structure", label: "G(V,E)" };

    // Searching & Sorting (#23 - #29)
    if (title.includes("linear search")) return { kind: "algo", label: "O(n)" };
    if (title.includes("binary search")) return { kind: "algo", label: "log n" };
    if (title.includes("bubble sort")) return { kind: "algo", label: "BUB" };
    if (title.includes("selection sort")) return { kind: "algo", label: "SEL" };
    if (title.includes("insertion sort")) return { kind: "algo", label: "INS" };
    if (title.includes("merge sort")) return { kind: "recursion", label: "MRG" };
    if (title.includes("quick sort")) return { kind: "recursion", label: "QCK" };
    if (cat === "SEARCHING_SORTING") return { kind: "algo", label: "SORT" };

    // Trees (#20 - #22)
    if (title.includes("traversal")) return { kind: "flowchart", label: "DFS" };
    if (title.includes("height")) return { kind: "flowchart", label: "h(T)" };
    if (title.includes("count nodes") || cat === "TREES") return { kind: "struct", label: "NODE" };

    // Queues (#17 - #19)
    if (title.includes("circular queue")) return { kind: "loop", label: "RING" };
    if (title.includes("enqueue") || title.includes("dequeue")) return { kind: "ds_queue", label: "ENQ→" };
    if (cat === "QUEUE") return { kind: "ds_queue", label: "FIFO" };

    // Stacks (#14 - #16)
    if (title.includes("parentheses") || title.includes("balanced")) return { kind: "structure", label: "({ })" };
    if (title.includes("push") || title.includes("pop")) return { kind: "ds_stack", label: "PUSH" };
    if (cat === "STACK") return { kind: "ds_stack", label: "LIFO" };

    // Linked Lists (#10 - #13)
    if (title.includes("insert a node")) return { kind: "ds_linked", label: "+node" };
    if (title.includes("delete a node")) return { kind: "ds_linked", label: "-node" };
    if (title.includes("reverse a linked")) return { kind: "ds_linked", label: "←rev" };
    if (title.includes("search an element") && cat === "LINKED_LISTS") return { kind: "ds_linked", label: "find→" };
    if (cat === "LINKED_LISTS") return { kind: "ds_linked", label: "node→" };

    // Strings (#6 - #9)
    if (title.includes("reverse a string")) return { kind: "string", label: "\"cba\"" };
    if (title.includes("palindrome")) return { kind: "string", label: "\"aba\"" };
    if (title.includes("vowel")) return { kind: "string", label: "aeiou" };
    if (title.includes("duplicate char")) return { kind: "string", label: "freq[]" };
    if (cat === "STRINGS") return { kind: "string", label: "str[]" };

    // Arrays (#1 - #5)
    if (title.includes("second largest")) return { kind: "algo", label: "MAX2" };
    if (title.includes("largest")) return { kind: "algo", label: "MAX" };
    if (title.includes("reverse an array")) return { kind: "array", label: "rev[]" };
    if (title.includes("remove duplicates")) return { kind: "array", label: "uniq[]" };
    if (title.includes("missing number")) return { kind: "array", label: "1..N" };
    if (cat === "ARRAYS") return { kind: "array", label: "arr[]" };

    const fallbacks = ["array", "string", "ds_linked", "ds_stack", "ds_queue", "flowchart", "algo", "structure"];
    return { kind: fallbacks[idx % fallbacks.length], label: `P${num}` };
  }

  function getDsaPracticeCardAssets(problem, idx) {
    const safeIdx = Math.max(0, Number(idx) || 0);
    const theme = getCourseTheme("dsa", safeIdx + 3, "#4F46E5");
    const spec = resolveDsaPracticeSpec(problem, safeIdx);
    return {
      gradient: theme.gradient,
      badgeBg: theme.badgeBg,
      accent: theme.accent,
      kind: spec.kind,
      svg: renderIllustration(spec.kind, spec.label, `dsa_p_${safeIdx}`)
    };
  }

  function resolveRPracticeSpec(problem, idx) {
    const p = problem || {};
    const id = String(p.id || "").toLowerCase();
    const title = String(p.title || "").toLowerCase();
    const tag = String(p.topicTag || "").toLowerCase();
    const num = Number(p.number) || (idx + 1);

    if (id === "r_prac_01" || title.includes("vector sum")) return { kind: "array", label: "c(x)" };
    if (id === "r_prac_02" || title.includes("celsius") || title.includes("fahrenheit")) return { kind: "operators", label: "°F" };
    if (id === "r_prac_03" || title.includes("even or odd")) return { kind: "flowchart", label: "x%%2" };
    if (id === "r_prac_04" || title.includes("factorial")) return { kind: "loop", label: "n!" };
    if (id === "r_prac_05" || title.includes("above average") || tag.includes("logical")) return { kind: "datatypes", label: "x>μ" };
    if (id === "r_prac_06" || title.includes("matrix")) return { kind: "array", label: "mat[]" };
    if (id === "r_prac_07" || title.includes("vowel") || tag.includes("regex")) return { kind: "string", label: "aeiou" };
    if (id === "r_prac_08" || title.includes("ignoring na") || tag.includes("missing")) return { kind: "stdlib", label: "na.rm" };
    if (id === "r_prac_09" || title.includes("regression")) return { kind: "operators", label: "lm()" };
    if (id === "r_prac_10" || title.includes("euclidean")) return { kind: "function", label: "d(x,y)" };

    const fallbacks = ["array", "operators", "flowchart", "loop", "datatypes", "string", "function", "storage"];
    return { kind: fallbacks[idx % fallbacks.length], label: `R${num}` };
  }

  function getRPracticeCardAssets(problem, idx) {
    const safeIdx = Math.max(0, Number(idx) || 0);
    const theme = getCourseTheme("r_programming", safeIdx + 3, "#0369A1");
    const spec = resolveRPracticeSpec(problem, safeIdx);
    return {
      gradient: theme.gradient,
      badgeBg: theme.badgeBg,
      accent: theme.accent,
      kind: spec.kind,
      svg: renderIllustration(spec.kind, spec.label, `r_p_${safeIdx}`)
    };
  }

  function renderProgramCardHtml(opts) {
    const o = opts || {};
    const art = o.art || getCourseCardAssets(o.courseKey, o.item, o.idx || 0, "p", o.accent);
    const doneCls = o.isDone ? " is-done" : "";
    const testIdAttr = o.dataTestId ? ` data-testid="${artEsc(o.dataTestId)}"` : "";
    const idAttr = o.dataId !== undefined && o.dataId !== null ? ` data-program-id="${artEsc(String(o.dataId))}"` : "";
    const onClickAttr = o.onClick ? ` onclick="${o.onClick}"` : "";
    return `
      <button class="c-lesson-art-card c-prog-art-card${doneCls}" style="background:${art.gradient};"${testIdAttr}${idAttr}${onClickAttr} type="button">
        <span class="c-lesson-art-content c-prog-art-content">
          <span class="c-lesson-art-badges">
            <span class="c-lesson-pill" style="background:${art.badgeBg};">${artEsc(o.badgeText || `PROGRAM • #${(o.idx || 0) + 1}`)}</span>
            ${o.diffLabel ? `<span class="c-prog-art-diff ${artEsc(o.diffClass || "is-core")}">${artEsc(o.diffLabel)}</span>` : ""}
            ${o.isDone ? `<span class="c-lesson-done-pill">✓ SOLVED</span>` : ""}
          </span>
          <span class="c-lesson-art-title">${artEsc(o.title || "")}</span>
          ${o.shortDesc ? `<span class="c-prog-art-desc">${artEsc(o.shortDesc)}</span>` : ""}
          <span class="c-prog-art-action">
            <span class="c-prog-art-action-label">${artEsc(o.actionLabel || "View Program")}</span>
            <span class="c-lesson-art-arrow${doneCls}" aria-hidden="true">${o.isDone ? "✓" : "→"}</span>
          </span>
        </span>
        <span class="c-lesson-art-visual" aria-hidden="true">${art.svg}</span>
      </button>`;
  }

  function renderSectionHeroHtml(opts) {
    const o = opts || {};
    const badgeLabel = String(o.badgeText || "C");
    const sizeCls = o.badgeClass || (badgeLabel.length >= 4 ? "is-java" : (badgeLabel.length >= 3 ? "is-cpp" : ""));
    const levelChips = Array.isArray(o.levelChips) ? o.levelChips : [];
    const hasMeta = !!(o.moduleChipsHtml || o.hasFilter || o.resumeHtml);
    return `
      <section class="c-lessons-hero-bar${o.isPrograms ? " c-prog-hero-bar" : ""}" data-testid="${artEsc(o.testId || "course_lessons_header")}">
        <div class="c-lessons-brand${o.isPrograms ? " c-prog-hero-brand" : ""}">
          <div class="c-lessons-hex-badge${sizeCls ? " " + artEsc(sizeCls) : ""}" aria-hidden="true"><span>${artEsc(badgeLabel)}</span></div>
          <div class="c-lessons-brand-copy">
            <h2 class="c-lessons-heading">${artEsc(o.heading || "")}</h2>
            <div class="c-lessons-sub">${artEsc(o.subtitle || "")}</div>
          </div>
        </div>

        <div class="c-lessons-controls">
          <div class="c-lessons-search-wrap">
            <svg class="c-lessons-search-ico" viewBox="0 0 20 20" fill="none" aria-hidden="true">
              <circle cx="9" cy="9" r="6" stroke="currentColor" stroke-width="2"/>
              <path d="M13.5 13.5L17 17" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
            </svg>
            <input class="c-lessons-search-input" id="${artEsc(o.searchId || "chLessonSearchInput")}" name="${artEsc(o.searchName || "pbrain_search")}" type="search" autocomplete="off" autocorrect="off" autocapitalize="none" spellcheck="false" data-lpignore="true" data-1p-ignore="true" data-bwignore="true" data-form-type="other" aria-autocomplete="none" enterkeyhint="search" value="${artEsc(o.searchValue || "")}" placeholder="${artEsc(o.searchPlaceholder || "Search...")}" oninput="${o.onSearch || ""}" />
          </div>
          ${levelChips.length ? `
            <div class="c-lessons-level-pills" role="group" aria-label="${artEsc(o.levelAriaLabel || "Filter by difficulty")}">
              ${levelChips.map(ch =>
                `<button class="c-lvl-pill ${ch.active ? "active" : ""}" onclick="${ch.onClick}" type="button">${artEsc(ch.label)}</button>`
              ).join("")}
            </div>` : ""}
        </div>

        ${hasMeta ? `
          <div class="c-lessons-meta-row">
            ${o.moduleChipsHtml || ""}
            ${(o.hasFilter || o.resumeHtml) ? `
              <div class="c-lessons-meta-actions">
                ${o.hasFilter && o.onReset ? `<button class="btn btn-outline c-lessons-reset-btn" onclick="${o.onReset}" type="button">Reset Filters</button>` : ""}
                ${o.resumeHtml || ""}
              </div>` : ""}
          </div>` : ""}
      </section>`;
  }

  return {
    COURSE_ACCENTS,
    getCardAssets,
    getTheme,
    resolveSpec,
    getProgramCardAssets,
    resolveProgramSpec,
    getCppLessonCardAssets,
    getCppProgramCardAssets,
    resolveCppSpec,
    getJavaLessonCardAssets,
    getJavaProgramCardAssets,
    resolveJavaSpec,
    getCourseTheme,
    resolveUniversalSpec,
    resolveDsaPracticeSpec,
    getDsaPracticeCardAssets,
    resolveRPracticeSpec,
    getRPracticeCardAssets,
    getCourseCardAssets,
    renderLessonCardHtml,
    renderProgramCardHtml,
    renderSectionHeroHtml
  };
})();

if (typeof module !== "undefined" && module.exports) {
  module.exports = { PBrainCLessonArt };
}
