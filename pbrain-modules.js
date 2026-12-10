// PBrain Specialized Modules: AI Studio, 16-Subject Quiz Zone, Cyber Security Lab,
// Linux CLI Simulator, Campus Interview Prep & Mind Fresh Zone

// --- 1. AI STUDIO ---
const AiStudioModule = (() => {
  let model = "Gemini Study Flash";
  let role = "DSA Mentor";
  let grounding = false;

  function generateSmartReply(promptText) {
    const p = promptText.toLowerCase();
    const prefix = grounding ? "[Grounded CS Reference] " : "";
    if (p.includes("bellman") || p.includes("dijkstra") || p.includes("shortest path")) {
      return `${prefix}Bellman-Ford vs Dijkstra (${role}):\n• Dijkstra uses a min-heap in O((V+E) log V) and requires non-negative edge weights.\n• Bellman-Ford relaxes all edges V-1 times in O(V * E), handles negative weights (like B -> C = -3), and detects negative cycles.\n• Tip: Open the Java Graph Visual Lab tab to watch both run step-by-step!`;
    }
    if (p.includes("kruskal") || p.includes("prim") || p.includes("mst") || p.includes("spanning")) {
      return `${prefix}Minimum Spanning Trees:\n• Kruskal sorts all edges globally and uses Union-Find (DSU) to skip cycles.\n• Prim starts at root A and expands using the lightest edge across the visited cut.\nBoth produce minimum total weight across connected undirected graphs.`;
    }
    if (p.includes("topological") || p.includes("dag")) {
      return `${prefix}Topological Sort (Kahn's BFS):\nCount each node's incoming arrows (in-degree), push 0-in-degree vertices to a Queue, and repeatedly pop -> decrement neighbor in-degrees. Works strictly on Directed Acyclic Graphs (DAGs).`;
    }
    if (p.includes("cyber") || p.includes("aes") || p.includes("sha") || p.includes("security")) {
      return `${prefix}Cyber Security Quick Brief:\n• Confidentiality -> AES-256-GCM / TLS 1.3.\n• Integrity -> SHA-256 digests & HMAC.\n• Availability -> Rate limits, backups & Zero Trust segmentation.\nTry generating live SHA-256 hashes inside the Cyber Security Lab tab!`;
    }
    if (p.includes("3d") || p.includes("computer lab") || p.includes("neural")) {
      return `${prefix}3D Interactive Learning:\nYou can orbit, zoom, and inspect CPU/RAM buses, Neural Network Backpropagation, Firewall Deflection, or BST Traversal live in the 3D Learning Lab!`;
    }
    if (p.includes("debug") || p.includes("error") || p.includes("code") || p.includes("java") || p.includes("python")) {
      return `${prefix}${role} Code Checklist:\n1. Check loop bounds (0..n-1) to avoid IndexOutOfBounds.\n2. Guard base cases in recursion & null references.\n3. Verify integer overflow with mid = low + (high - low) / 2.\nPaste your code into PBrain Compiler or DSA Zone to run & verify immediately.`;
    }
    return `${prefix}[${model} • ${role}]\nHere is a structured breakdown for "${promptText.trim()}":\n1. Core Concept: Break the problem into inputs, invariants, and edge cases.\n2. Recommended Path: Review the matching track in Learn Courses, solve related DSA problems, or test snippets live in the PBrain Compiler.`;
  }

  function render() {
    const models = ["Gemini Study Flash", "Algorithm Tutor", "Code Debugger"];
    const roles = ["DSA Mentor", "Code Reviewer", "Interview Coach"];
    document.getElementById("aiModelChips").innerHTML = models.map(m =>
      `<button class="chip ${model === m ? "active" : ""}" onclick="AiStudioModule.setModel('${m}')" type="button">${m}</button>`
    ).join("");
    document.getElementById("aiRoleChips").innerHTML = roles.map(r =>
      `<button class="chip ${role === r ? "active" : ""}" onclick="AiStudioModule.setRole('${r}')" type="button">${r}</button>`
    ).join("");
    document.getElementById("aiGroundBtn").className = grounding ? "chip active" : "chip";
    document.getElementById("aiGroundBtn").textContent = grounding ? "Web Grounding: ON" : "Web Grounding: OFF";

    const msgs = appState.aiChats.length ? appState.aiChats : [
      { who: "bot", text: "Welcome to PBrain AI Studio! Ask me about Bellman-Ford, Dijkstra, Python/Java code, Cyber Security, Linux commands, or 3D Lab scenes." }
    ];
    const stream = document.getElementById("aiChatStream");
    stream.innerHTML = msgs.map(m => `<div class="ai-msg ${m.who === "user" ? "user" : "bot"}">${escapeHtml(m.text)}</div>`).join("");
    stream.scrollTop = stream.scrollHeight;
  }

  return {
    render,
    setModel(m) { model = m; render(); },
    setRole(r) { role = r; render(); },
    toggleGrounding() { grounding = !grounding; render(); },
    send(overrideText) {
      const input = document.getElementById("aiPromptInput");
      const text = (overrideText !== undefined ? overrideText : input.value).trim();
      if (!text) return;
      if (overrideText === undefined) input.value = "";
      appState.aiChats.push({ who: "user", text });
      appState.aiChats.push({ who: "bot", text: generateSmartReply(text) });
      if (appState.aiChats.length > 30) appState.aiChats = appState.aiChats.slice(-30);
      recordActivity(`AI Studio prompt: ${text.slice(0, 32)}`);
      render();
    },
    clear() { appState.aiChats = []; saveAppState(); render(); }
  };
})();

window.openAiWithPrompt = (prompt) => {
  navigateTo("ai-studio");
  AiStudioModule.send(prompt);
};

// --- 2. 16-SUBJECT QUIZ ZONE ---
const QuizZoneModule = (() => {
  let stage = "hub"; // hub | active | result
  let selectedSubject = "all";
  let selectedDiff = "All";
  let questions = [];
  let qIndex = 0;
  let answers = {};
  let timerSec = 0;
  let timerHandle = null;

  function stopTimer() { if (timerHandle) { clearInterval(timerHandle); timerHandle = null; } }

  function render() {
    document.getElementById("qzSubjectGrid").innerHTML = QUIZ_ZONE_SUBJECTS.map(s => {
      const count = QUIZ_ZONE_BANK.filter(q => q.subject === s.id).length;
      const active = selectedSubject === s.id;
      return `<button class="quick-tile" style="${active ? `border-color:${s.color};background:rgba(37,99,235,0.06);` : ""}" onclick="QuizZoneModule.pickSubject('${s.id}')" type="button">
        <span class="tile-badge" style="background:${s.color}20;color:${s.color};">${escapeHtml(s.name.slice(0,2).toUpperCase())}</span>
        <span class="tile-title">${escapeHtml(s.name)}</span>
        <span class="tile-sub">${count} questions</span>
      </button>`;
    }).join("");

    document.getElementById("qzHubView").style.display = stage === "hub" ? "flex" : "none";
    document.getElementById("qzActiveView").style.display = stage === "active" ? "flex" : "none";
    document.getElementById("qzResultView").style.display = stage === "result" ? "flex" : "none";

    document.getElementById("qzDiffChips").innerHTML = ["All", "Easy", "Medium", "Hard"].map(d =>
      `<button class="chip ${selectedDiff === d ? "active" : ""}" onclick="QuizZoneModule.setDiff('${d}')" type="button">${d}</button>`
    ).join("");

    const subjName = selectedSubject === "all" ? "All 16 Subjects" : (QUIZ_ZONE_SUBJECTS.find(s => s.id === selectedSubject)?.name || "Subject");
    document.getElementById("qzSelectedLabel").textContent = `${subjName} • Difficulty: ${selectedDiff}`;

    document.getElementById("qzHistoryList").innerHTML = appState.quizHistory.length
      ? appState.quizHistory.slice(0, 6).map(h => `<div class="dsa-list-item"><span><strong>${escapeHtml(h.subject)}</strong> (${h.score}/${h.total})</span><span class="diff-badge done">${h.pct}%</span></div>`).join("")
      : `<div class="section-sub">No completed quizzes yet. Pick a subject or start Mixed Challenge!</div>`;

    if (stage === "active" && questions[qIndex]) {
      const q = questions[qIndex];
      document.getElementById("qzCounter").textContent = `Question ${qIndex + 1} / ${questions.length} • ${q.diff}`;
      document.getElementById("qzTimerBadge").textContent = `⏱ ${timerSec}s`;
      document.getElementById("qzProgress").style.width = `${((qIndex + 1) / questions.length) * 100}%`;
      document.getElementById("qzQuestionText").textContent = q.q;
      const codeEl = document.getElementById("qzCodeSnippet");
      codeEl.style.display = q.code ? "block" : "none";
      codeEl.textContent = q.code || "";
      document.getElementById("qzOptionsBox").innerHTML = q.opts.map((o, idx) =>
        `<button class="btn ${answers[q.id] === idx ? "btn-indigo" : "btn-outline"}" style="justify-content:flex-start;text-align:left;" onclick="QuizZoneModule.choose(${idx})" type="button">${String.fromCharCode(65 + idx)}. ${escapeHtml(o)}</button>`
      ).join("");
      document.getElementById("qzNextBtn").textContent = qIndex === questions.length - 1 ? "Submit Quiz" : "Next →";
    }

    if (stage === "result") {
      let score = 0;
      questions.forEach(q => { if (answers[q.id] === q.ans) score++; });
      const pct = Math.round((score / Math.max(1, questions.length)) * 100);
      document.getElementById("qzResultScore").textContent = `${score} / ${questions.length} (${pct}%)`;
      document.getElementById("qzReviewList").innerHTML = questions.map((q, idx) => {
        const picked = answers[q.id];
        const ok = picked === q.ans;
        return `<div class="sample-box" style="border-left:4px solid ${ok ? "#059669" : "#e11d48"};">
          <div style="font-weight:700;font-size:0.84rem;">${idx + 1}. ${escapeHtml(q.q)}</div>
          <div class="section-sub" style="margin:4px 0;">Your answer: <strong>${picked !== undefined ? escapeHtml(q.opts[picked]) : "Skipped"}</strong> | Correct: <strong>${escapeHtml(q.opts[q.ans])}</strong></div>
          <div style="font-size:0.76rem;color:var(--text-secondary);">${escapeHtml(q.exp)}</div>
        </div>`;
      }).join("");
    }
  }

  return {
    render,
    pickSubject(id) { selectedSubject = selectedSubject === id ? "all" : id; render(); },
    setDiff(d) { selectedDiff = d; render(); },
    start() {
      let pool = QUIZ_ZONE_BANK.filter(q =>
        (selectedSubject === "all" || q.subject === selectedSubject) &&
        (selectedDiff === "All" || q.diff === selectedDiff)
      );
      if (!pool.length) pool = QUIZ_ZONE_BANK.slice(0, 6);
      questions = pool.slice(0, 8);
      qIndex = 0; answers = {}; stage = "active";
      timerSec = questions.length * 30;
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
      questions.forEach(q => { if (answers[q.id] === q.ans) score++; });
      const pct = Math.round((score / Math.max(1, questions.length)) * 100);
      const subjName = selectedSubject === "all" ? "Mixed 16 Subjects" : (QUIZ_ZONE_SUBJECTS.find(s => s.id === selectedSubject)?.name || "Quiz");
      appState.quizScore += score * 10;
      appState.quizHistory = [{ subject: subjName, score, total: questions.length, pct }, ...appState.quizHistory].slice(0, 20);
      recordActivity(`Quiz Zone (${subjName}): ${score}/${questions.length} (${pct}%)`);
      render();
    },
    backToHub() { stopTimer(); stage = "hub"; render(); }
  };
})();

// --- 3. CYBER SECURITY LAB ---
const CyberModule = (() => {
  async function computeSha256() {
    const text = document.getElementById("cyberHashInput").value;
    const out = document.getElementById("cyberHashOut");
    try {
      if (window.crypto && crypto.subtle) {
        const buf = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(text));
        const hex = Array.from(new Uint8Array(buf)).map(b => b.toString(16).padStart(2, "0")).join("");
        out.textContent = `SHA-256 Digest:\n${hex}`;
      } else {
        let h = 2166136261;
        for (let i = 0; i < text.length; i++) { h ^= text.charCodeAt(i); h = Math.imul(h, 16777619); }
        out.textContent = `Fallback Integrity Hash: 0x${(h >>> 0).toString(16).padStart(8, "0")}`;
      }
      recordActivity("Computed SHA-256 digest in Cyber Security Lab");
    } catch (e) { out.textContent = "Hash error: " + e.message; }
  }

  function checkPasswordEntropy() {
    const pw = document.getElementById("cyberPwInput").value;
    let pool = 0;
    if (/[a-z]/.test(pw)) pool += 26;
    if (/[A-Z]/.test(pw)) pool += 26;
    if (/[0-9]/.test(pw)) pool += 10;
    if (/[^a-zA-Z0-9]/.test(pw)) pool += 32;
    const bits = pw.length && pool ? Math.round(pw.length * Math.log2(pool)) : 0;
    const rating = bits >= 80 ? "Strong (Zero-Trust Grade)" : bits >= 50 ? "Moderate (Add length/symbols)" : "Weak (Vulnerable)";
    document.getElementById("cyberPwResult").textContent = `Entropy: ${bits} bits • ${rating}`;
  }

  function render() {
    document.getElementById("cyberPillarsGrid").innerHTML = CYBER_DATA.pillars.map(p =>
      `<div class="sample-box"><div style="font-weight:800;font-size:0.86rem;color:#0f766e;">${escapeHtml(p.title)}</div><div class="section-sub" style="margin-bottom:4px;">${escapeHtml(p.sub)}</div><div style="font-size:0.78rem;color:var(--text-secondary);">${escapeHtml(p.desc)}</div></div>`
    ).join("");
    document.getElementById("cyberStagesList").innerHTML = CYBER_DATA.stages.map(s =>
      `<div class="dsa-list-item"><div><div style="font-weight:700;font-size:0.84rem;">${escapeHtml(s.stage)}</div><div class="section-sub">${escapeHtml(s.items)}</div></div><span class="diff-badge done">Defensive</span></div>`
    ).join("");
    document.getElementById("cyberConceptsList").innerHTML = CYBER_DATA.concepts.map(c =>
      `<div class="card"><div style="font-weight:800;font-size:0.86rem;">${escapeHtml(c.title)}</div><div style="font-size:0.8rem;color:var(--text-secondary);">${escapeHtml(c.detail)}</div></div>`
    ).join("");
  }

  return { render, computeSha256, checkPasswordEntropy };
})();

// --- 4. LINUX CLI SIMULATOR ---
const LinuxSimModule = (() => {
  let cwd = "/home/student";
  const fsDirs = new Set(["/home/student", "/home/student/logs", "/home/student/projects"]);
  const fsFiles = {
    "/home/student/notes.txt": "PBrain Study Checklist:\n- Bellman-Ford negative cycles\n- Kruskal Union-Find\n- Linux grep & chmod",
    "/home/student/.bashrc": "export PBRAIN_ENV=production\nalias ll='ls -la'",
    "/home/student/deploy.sh": "#!/bin/bash\necho 'Deploying PBrain Web Bundle...'",
    "/home/student/logs/server.log": "[INFO] Server listening on :443\n[ERROR] Auth token expired for session #14\n[INFO] Firewall rule UFW ALLOW 443\n[ERROR] Timeout retrying replica-2"
  };
  let cmdHistory = [];
  let termLog = ["PBrain Linux CLI Simulator Ready. Type 'help' or click a mission below."];

  function resolvePath(arg) {
    if (!arg || arg === "~") return "/home/student";
    if (arg.startsWith("~/")) return "/home/student/" + arg.slice(2).replace(/\/+$/, "");
    if (arg === "..") return cwd === "/home/student" ? "/home/student" : cwd.split("/").slice(0, -1).join("/") || "/";
    if (arg.startsWith("/")) return arg.replace(/\/+$/, "") || "/";
    return (cwd === "/" ? "" : cwd) + "/" + arg.replace(/\/+$/, "");
  }

  function runCommand(rawInput) {
    const input = rawInput.trim();
    if (!input) return;
    cmdHistory.push(input);
    const shortCwd = cwd.replace("/home/student", "~") || "/";
    termLog.push(`student@pbrain:${shortCwd}$ ${input}`);

    const parts = input.split(/\s+/);
    const cmd = parts[0];
    let out = "";

    if (cmd === "help") {
      out = "Supported commands: pwd, ls, ls -la, cd <dir>, cat <file>, grep [-i] <pat> <file>, mkdir <dir>, touch <file>, echo \"text\" > file, chmod +x <file>, whoami, uname -a, history, clear";
    } else if (cmd === "clear") {
      termLog = []; render(); return;
    } else if (cmd === "pwd") {
      out = cwd;
    } else if (cmd === "whoami") {
      out = "student";
    } else if (cmd === "uname") {
      out = "Linux pbrain-sandbox 6.8.0-pbrain #1 SMP x86_64 GNU/Linux";
    } else if (cmd === "history") {
      out = cmdHistory.map((c, i) => `  ${i + 1}  ${c}`).join("\n");
    } else if (cmd === "ls") {
      const showAll = parts.some(p => p.includes("a"));
      const target = parts.find(p => !p.startsWith("-") && p !== "ls");
      const dir = target ? resolvePath(target) : cwd;
      const entries = [];
      fsDirs.forEach(d => {
        if (d !== dir && d.startsWith(dir + "/") && !d.slice(dir.length + 1).includes("/")) {
          entries.push(d.slice(dir.length + 1) + "/");
        }
      });
      Object.keys(fsFiles).forEach(f => {
        if (f.startsWith(dir + "/") && !f.slice(dir.length + 1).includes("/")) {
          const name = f.slice(dir.length + 1);
          if (showAll || !name.startsWith(".")) entries.push(name);
        }
      });
      out = entries.sort().join("   ") || "(empty)";
    } else if (cmd === "cd") {
      const dest = resolvePath(parts[1] || "~");
      if (fsDirs.has(dest)) cwd = dest;
      else out = `bash: cd: ${parts[1]}: No such directory`;
    } else if (cmd === "cat") {
      const f = resolvePath(parts[1]);
      out = fsFiles[f] !== undefined ? fsFiles[f] : `cat: ${parts[1] || ""}: No such file`;
    } else if (cmd === "mkdir") {
      if (!parts[1]) out = "mkdir: missing operand";
      else { fsDirs.add(resolvePath(parts[1])); out = `Created directory ${parts[1]}`; }
    } else if (cmd === "touch") {
      if (!parts[1]) out = "touch: missing file operand";
      else { const fp = resolvePath(parts[1]); if (!(fp in fsFiles)) fsFiles[fp] = ""; out = `Touched ${parts[1]}`; }
    } else if (cmd === "chmod") {
      out = parts[2] ? `Updated permissions (${parts[1]}) on ${parts[2]}` : "Usage: chmod +x <file>";
    } else if (cmd === "grep") {
      const ci = parts.includes("-i");
      const args = parts.slice(1).filter(x => x !== "-i");
      if (args.length < 2) out = "Usage: grep [-i] <pattern> <file>";
      else {
        const pat = ci ? args[0].toLowerCase() : args[0];
        const content = fsFiles[resolvePath(args[1])];
        if (content === undefined) out = `grep: ${args[1]}: No such file`;
        else {
          const hits = content.split("\n").filter(l => (ci ? l.toLowerCase() : l).includes(pat));
          out = hits.join("\n") || "(no matches)";
        }
      }
    } else if (cmd === "echo") {
      const m = input.match(/^echo\s+["']?(.+?)["']?\s*>\s*(\S+)$/);
      if (m) { fsFiles[resolvePath(m[2])] = m[1]; out = `Wrote to ${m[2]}`; }
      else out = parts.slice(1).join(" ").replace(/^["']|["']$/g, "");
    } else {
      out = `${cmd}: command not found (type 'help')`;
    }

    if (out) termLog.push(out);

    // Check mission completion
    LINUX_MISSIONS.forEach(m => {
      if (input.toLowerCase().includes(m.cmd.split(" ")[0]) && !appState.completedMissions.includes(m.id)) {
        if ((m.id === "m1" && cmd === "pwd") || (m.id === "m2" && cmd === "ls" && input.includes("-")) ||
            (m.id === "m3" && cmd === "grep") || (m.id === "m4" && cmd === "mkdir") ||
            (m.id === "m5" && cmd === "touch") || (m.id === "m6" && cmd === "chmod")) {
          appState.completedMissions.push(m.id);
          recordActivity(`Completed Linux Mission: ${m.title}`);
        }
      }
    });
    render();
  }

  function render() {
    const logEl = document.getElementById("linuxTermLog");
    logEl.textContent = termLog.join("\n");
    logEl.scrollTop = logEl.scrollHeight;
    document.getElementById("linuxPromptPath").textContent = `student@pbrain:${cwd.replace("/home/student", "~")}$`;
    document.getElementById("linuxMissionsList").innerHTML = LINUX_MISSIONS.map(m => {
      const done = appState.completedMissions.includes(m.id);
      return `<div class="dsa-list-item" onclick="LinuxSimModule.runQuick('${m.cmd.replace(/'/g, "\\'")}')">
        <div><div style="font-weight:700;font-size:0.82rem;">${escapeHtml(m.title)}</div><div class="section-sub">${escapeHtml(m.desc)}</div></div>
        <span class="diff-badge ${done ? "done" : ""}">${done ? "✓ Done" : escapeHtml(m.cmd)}</span>
      </div>`;
    }).join("");
  }

  return {
    render,
    runInput() {
      const el = document.getElementById("linuxTermInput");
      const val = el.value; el.value = "";
      runCommand(val);
    },
    runQuick(cmd) { runCommand(cmd); }
  };
})();

// --- 5. CAMPUS INTERVIEW PREP & MIND FRESH ---
const InterviewModule = (() => {
  let tab = "technical";
  function render() {
    document.getElementById("interviewTabs").innerHTML = [
      { id: "technical", label: "Technical FAQs" },
      { id: "hr", label: "HR Behavioral" },
      { id: "aptitude", label: "Aptitude Drill" }
    ].map(t => `<button class="chip ${tab === t.id ? "active" : ""}" onclick="InterviewModule.setTab('${t.id}')" type="button">${t.label}</button>`).join("");

    const body = document.getElementById("interviewBody");
    if (tab === "aptitude") {
      body.innerHTML = INTERVIEW_DATA.aptitude.map((q, qi) =>
        `<div class="card"><div style="font-weight:700;font-size:0.86rem;">Q${qi+1}. ${escapeHtml(q.q)}</div>
        <div class="chip-row">${q.opts.map((o, oi) => `<button class="btn btn-outline" onclick="InterviewModule.checkApt(${qi},${oi})" type="button">${escapeHtml(o)}</button>`).join("")}</div>
        <div id="apt-msg-${qi}" class="section-sub"></div></div>`
      ).join("");
    } else {
      body.innerHTML = INTERVIEW_DATA[tab].map((item, idx) =>
        `<div class="card"><div style="font-weight:800;font-size:0.88rem;">${idx+1}. ${escapeHtml(item.q)}</div>
        <div class="sample-box" style="font-size:0.8rem;color:var(--text-secondary);">${escapeHtml(item.a)}</div></div>`
      ).join("");
    }
  }
  return {
    render,
    setTab(t) { tab = t; render(); },
    checkApt(qi, oi) {
      const q = INTERVIEW_DATA.aptitude[qi];
      const msg = document.getElementById(`apt-msg-${qi}`);
      if (oi === q.ans) { msg.style.color = "#059669"; msg.textContent = "✓ Correct!"; recordActivity("Solved Campus Aptitude drill"); }
      else { msg.style.color = "#e11d48"; msg.textContent = `Try again! Answer: ${q.opts[q.ans]}`; }
    }
  };
})();

const MindFreshModule = (() => {
  const icons = ["{ }","</>","0/1","R()","AI","C++","DSA","⚡"];
  let cards = [], openIdx = [], moves = 0, binaryTarget = 13, focusLeft = 60, focusTimer = null;
  let activeTab = "memory"; // puzzles | memory | riddles | memes
  let revealedRiddles = {};

  function resetMemory() {
    cards = [...icons, ...icons].sort(() => Math.random() - 0.5).map((sym, i) => ({ id: i, sym, open: false, matched: false }));
    openIdx = []; moves = 0; render();
  }

  function nextBinary() { binaryTarget = Math.floor(Math.random() * 31) + 1; render(); }

  function render() {
    if (!cards.length) resetMemory();
    const tabsEl = document.getElementById("mfTabChips");
    if (tabsEl) {
      tabsEl.innerHTML = [
        { id: "puzzles", label: "Logic Puzzles" },
        { id: "memory", label: "Memory Game" },
        { id: "riddles", label: "Coding Riddles" },
        { id: "memes", label: "Programming Memes" }
      ].map(t => `<button class="chip ${activeTab === t.id ? "active" : ""}" onclick="MindFreshModule.setTab('${t.id}')" type="button">${t.label}</button>`).join("");
    }
    ["puzzles", "memory", "riddles", "memes"].forEach(id => {
      const el = document.getElementById(`mf-panel-${id}`);
      if (el) el.style.display = activeTab === id ? "block" : "none";
    });

    const puzEl = document.getElementById("mfPuzzlesList");
    if (puzEl) {
      puzEl.innerHTML = MIND_FRESH_DATA.puzzles.map(p =>
        `<div class="card" style="margin-bottom:10px;"><div style="font-weight:800;font-size:0.9rem;">${escapeHtml(p.title)}</div>
        <p style="font-size:0.8rem;color:var(--text-secondary);">${escapeHtml(p.prompt)}</p>
        <div class="chip-row">${p.opts.map((o, idx) => `<button class="btn btn-outline" style="justify-content:flex-start;text-align:left;" onclick="MindFreshModule.checkPuzzle('${p.id}',${idx})" type="button">${escapeHtml(o)}</button>`).join("")}</div>
        <div id="mf-puz-msg-${p.id}" class="section-sub" style="font-weight:700;"></div></div>`
      ).join("");
    }

    const ridEl = document.getElementById("mfRiddlesList");
    if (ridEl) {
      ridEl.innerHTML = MIND_FRESH_DATA.riddles.map(r => {
        const shown = !!revealedRiddles[r.id];
        return `<div class="card" style="margin-bottom:10px;"><div style="font-weight:700;font-size:0.88rem;">${escapeHtml(r.q)}</div>
        ${shown ? `<div class="result-box"><strong>Answer:</strong> ${escapeHtml(r.ans)}</div>` : `<button class="btn btn-indigo" onclick="MindFreshModule.revealRiddle('${r.id}')" type="button">Reveal Answer</button>`}</div>`;
      }).join("");
    }

    const memeEl = document.getElementById("mfMemesList");
    if (memeEl) {
      memeEl.innerHTML = MIND_FRESH_DATA.memes.map(m =>
        `<div class="card"><div class="section-head"><div style="font-weight:800;font-size:0.9rem;">${escapeHtml(m.title)}</div><span class="diff-badge">${escapeHtml(m.tag)}</span></div>
        <p style="font-size:0.8rem;color:var(--text-secondary);">${escapeHtml(m.setup)}</p>
        <div class="sample-box" style="font-weight:700;font-size:0.82rem;">${escapeHtml(m.punchline)}</div></div>`
      ).join("");
    }

    document.getElementById("mfMovesBadge").textContent = `Moves: ${moves}`;
    document.getElementById("mfMemoryGrid").innerHTML = cards.map((c, idx) =>
      `<button class="memory-tile ${c.matched ? "matched" : c.open ? "open" : ""}" onclick="MindFreshModule.flip(${idx})" type="button">${(c.open || c.matched) ? escapeHtml(c.sym) : "?"}</button>`
    ).join("");
    document.getElementById("mfBinaryPrompt").textContent = `Convert Decimal ${binaryTarget} to Binary:`;
    document.getElementById("mfFocusBadge").textContent = `${focusLeft}s`;
  }

  return {
    render, resetMemory, nextBinary,
    setTab(t) { activeTab = t; render(); },
    checkPuzzle(id, idx) {
      const p = MIND_FRESH_DATA.puzzles.find(x => x.id === id);
      const msg = document.getElementById(`mf-puz-msg-${id}`);
      if (!p || !msg) return;
      if (idx === p.ans) { msg.style.color = "#059669"; msg.textContent = `✓ Correct! ${p.exp}`; recordActivity(`Solved Mind Fresh puzzle: ${p.title}`); }
      else { msg.style.color = "#d97706"; msg.textContent = `Try again! Hint: ${p.exp}`; }
    },
    revealRiddle(id) { revealedRiddles[id] = true; recordActivity("Solved a Coding Riddle"); render(); },
    flip(idx) {
      if (openIdx.length >= 2 || cards[idx].open || cards[idx].matched) return;
      cards[idx].open = true; openIdx.push(idx); render();
      if (openIdx.length === 2) {
        moves++;
        const [a, b] = openIdx;
        if (cards[a].sym === cards[b].sym) {
          cards[a].matched = cards[b].matched = true; openIdx = [];
          if (cards.every(c => c.matched)) recordActivity(`Cleared Mind Fresh Memory Grid in ${moves} moves`);
          render();
        } else {
          setTimeout(() => { cards[a].open = cards[b].open = false; openIdx = []; render(); }, 550);
        }
      }
    },
    checkBinary() {
      const val = document.getElementById("mfBinaryInput").value.trim();
      const msg = document.getElementById("mfBinaryMsg");
      if (val === binaryTarget.toString(2)) {
        msg.style.color = "#059669"; msg.textContent = `✓ Exact match! ${binaryTarget} = ${val}₂`;
        recordActivity(`Mind Fresh Binary Blitz: ${binaryTarget} = ${val}`);
        setTimeout(nextBinary, 700);
      } else {
        msg.style.color = "#d97706"; msg.textContent = `Hint: ${binaryTarget} in binary has ${binaryTarget.toString(2).length} bits.`;
      }
    },
    toggleFocusTimer() {
      if (focusTimer) { clearInterval(focusTimer); focusTimer = null; document.getElementById("mfFocusBtn").textContent = "Resume 60s Reset"; return; }
      document.getElementById("mfFocusBtn").textContent = "Pause Timer";
      focusTimer = setInterval(() => {
        focusLeft--;
        if (focusLeft <= 0) { clearInterval(focusTimer); focusTimer = null; focusLeft = 60; document.getElementById("mfFocusBtn").textContent = "Start 60s Reset"; recordActivity("Completed Mind Fresh focus reset"); }
        render();
      }, 1000);
    }
  };
})();

// --- 6. CAREER LEARNING ROADMAPS ---
const CareerRoadmapModule = (() => {
  let activePathId = "full_stack";

  function render() {
    const path = CAREER_ROADMAPS.find(p => p.id === activePathId) || CAREER_ROADMAPS[0];
    document.getElementById("roadmapPathChips").innerHTML = CAREER_ROADMAPS.map(p =>
      `<button class="chip ${p.id === path.id ? "active" : ""}" onclick="CareerRoadmapModule.selectPath('${p.id}')" type="button">${escapeHtml(p.title)}</button>`
    ).join("");

    const allMilestones = path.stages.flatMap(s => s.milestones);
    const doneCount = allMilestones.filter(m => (appState.completedMilestones || []).includes(m.id)).length;
    const pct = Math.round((doneCount / Math.max(1, allMilestones.length)) * 100);

    document.getElementById("roadmapSummaryCard").innerHTML = `
      <div class="section-head">
        <div><div class="section-title" style="color:${path.accent};">${escapeHtml(path.title)}</div>
        <div class="section-sub">${escapeHtml(path.badge)} • ${escapeHtml(path.estimatedWeeks)} • ${doneCount}/${allMilestones.length} milestones completed</div></div>
        <span class="diff-badge done">${pct}%</span>
      </div>
      <p style="font-size:0.82rem;color:var(--text-secondary);">${escapeHtml(path.summary)}</p>
      <div class="progress-track"><div class="progress-fill" style="width:${pct}%;background:${path.accent};"></div></div>
    `;

    document.getElementById("roadmapStagesList").innerHTML = path.stages.map(st => `
      <div class="card">
        <div class="section-head">
          <div><div class="section-title">Stage ${st.stageNumber}: ${escapeHtml(st.title)}</div><div class="section-sub">${escapeHtml(st.subtitle)}</div></div>
        </div>
        ${st.milestones.map(m => {
          const done = (appState.completedMilestones || []).includes(m.id);
          return `<div class="sample-box" style="display:flex;flex-direction:column;gap:8px;border-left:4px solid ${done ? "#059669" : path.accent};">
            <div class="section-head">
              <div style="font-weight:800;font-size:0.86rem;">${escapeHtml(m.title)}</div>
              <span class="diff-badge ${done ? "done" : ""}">${done ? "✓ Completed" : m.hours}</span>
            </div>
            <p style="font-size:0.78rem;color:var(--text-secondary);">${escapeHtml(m.summary)}</p>
            <div class="chip-row">${m.skills.map(sk => `<span class="diff-badge">${escapeHtml(sk)}</span>`).join("")}</div>
            <div style="display:flex;gap:8px;flex-wrap:wrap;">
              <button class="btn ${done ? "btn-outline" : "btn-emerald"}" onclick="CareerRoadmapModule.toggleMilestone('${m.id}')" type="button">${done ? "Completed ✓" : "Mark Milestone Done"}</button>
              ${m.trackId ? `<button class="btn btn-outline" onclick="openTrackInLearn('${m.trackId}')" type="button">Open Course →</button>` : ""}
              ${m.lang ? `<button class="btn btn-primary" onclick="openCompilerWithCode('${m.lang}', COMPILER_TEMPLATES['${m.lang}'].presets[0].code)" type="button">Practice Code →</button>` : ""}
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
        recordActivity(`Completed roadmap milestone (${id})`);
      }
      render();
      renderProgressAndProfile();
    }
  };
})();

