// PBrain Full Linux Terminal Engine — Authentic JS Port of LinuxTerminalEngine.kt
// Supports sandbox FS, pipes (|), redirects (> / >>), chaining (; && ||), env vars, background jobs, 10 missions & 60 command docs
const PBrainLinux = (() => {
  const MISSIONS = [
    { id: "mission_pwd", number: 1, title: "Check Location", category: "Navigation", cmd: "pwd", desc: "Print your current working directory path using pwd." },
    { id: "mission_ls_hidden", number: 2, title: "Reveal Hidden Files", category: "Navigation", cmd: "ls -la", desc: "List all files including dotfiles (.bashrc) in long format." },
    { id: "mission_cd_logs", number: 3, title: "Enter logs Directory", category: "Navigation", cmd: "cd ~/logs", desc: "Change working directory into ~/logs." },
    { id: "mission_grep_error", number: 4, title: "Filter Log Errors", category: "Text & Pipes", cmd: "grep -i error ~/logs/server.log", desc: "Search server.log for ERROR lines." },
    { id: "mission_mkdir", number: 5, title: "Create Workspace", category: "Files & Dirs", cmd: "mkdir ~/workspace", desc: "Create a new directory named workspace inside ~." },
    { id: "mission_touch", number: 6, title: "Create Empty File", category: "Files & Dirs", cmd: "touch ~/workspace/hello.txt", desc: "Create an empty file hello.txt inside ~/workspace." },
    { id: "mission_echo_redirect", number: 7, title: "Redirect Output", category: "Text & Pipes", cmd: "echo \"Hello Linux\" > ~/workspace/hello.txt", desc: "Write text into ~/workspace/hello.txt via >." },
    { id: "mission_cp", number: 8, title: "Copy Notes Backup", category: "Files & Dirs", cmd: "cp ~/notes.txt ~/workspace/", desc: "Copy ~/notes.txt into ~/workspace/." },
    { id: "mission_chmod", number: 9, title: "Make Script Executable", category: "Permissions", cmd: "chmod 755 ~/projects/deploy.sh", desc: "Grant execute permission on ~/projects/deploy.sh." },
    { id: "mission_rm", number: 10, title: "Clean Up File", category: "Files & Dirs", cmd: "rm ~/workspace/hello.txt", desc: "Remove ~/workspace/hello.txt cleanly." }
  ];

  const MAN_PAGES = {
    pwd: "pwd — print name of current/working directory",
    ls: "ls [-l] [-a] [-1] [-h] [dir] — list directory contents",
    cd: "cd [dir|-|~|..] — change the shell working directory",
    mkdir: "mkdir [-p] dir... — make directories",
    touch: "touch file... — change file timestamps or create empty files",
    cp: "cp [-r] src dst — copy files and directories",
    mv: "mv src dst — move (rename) files or directories",
    rm: "rm [-r|-f|-rf] target... — remove files or directories",
    rmdir: "rmdir dir — remove empty directories",
    cat: "cat [-n] file... — concatenate files and print on stdout",
    head: "head [-n N] file — output the first N lines of files",
    tail: "tail [-n N] file — output the last N lines of files",
    wc: "wc [-l|-w|-c] file — print newline, word, and byte counts",
    echo: "echo [-n] string... — display a line of text",
    grep: "grep [-i|-n|-v|-c] pattern [file] — print lines matching a pattern",
    sort: "sort [-r] [file] — sort lines of text files or stdin",
    uniq: "uniq [file] — report or omit repeated adjacent lines",
    find: "find [dir] [-name pat] — search for files in a directory hierarchy",
    locate: "locate [-i] pattern — find files by name across sandbox",
    tree: "tree [dir] — list contents of directories in a tree-like format",
    chmod: "chmod <mode> file — change file mode bits (e.g. 755, +x)",
    chown: "chown <owner> file — change file owner",
    ps: "ps [aux|-ef] — report a snapshot of current processes",
    top: "top — display Linux processes snapshot",
    jobs: "jobs [-l] — display status of jobs in current session",
    kill: "kill [-9] pid — send a signal to a process",
    df: "df [-h] — report file system space usage",
    du: "du [-sh] [path] — estimate file space usage",
    free: "free [-h] — display amount of free and used memory",
    uname: "uname [-a|-s|-r|-m] — print system information",
    date: "date — print system date and time",
    cal: "cal — display a calendar",
    uptime: "uptime — tell how long the system has been running",
    whoami: "whoami — print effective user name",
    hostname: "hostname — show system's host name",
    id: "id — print real and effective user and group IDs",
    env: "env — display environment variables",
    export: "export VAR=VAL — set shell environment variable",
    man: "man <cmd> — display concise manual summary",
    history: "history — display shell command history"
  };

  function createSession() {
    const dir = (name, children = {}, permissions = "rwxr-xr-x") => ({ type: "dir", name, permissions, owner: "student", children });
    const file = (name, content = "", permissions = "rw-r--r--") => ({ type: "file", name, permissions, owner: "student", content });
    const root = dir("/", {
      home: dir("home", {
        student: dir("student", {
          ".bashrc": file(".bashrc", "# ~/.bashrc: interactive shell setup\nexport PATH=\"/usr/local/bin:/usr/bin:/bin\"\nalias ll='ls -la'\n"),
          "README.md": file("README.md", "# PBrain Linux Lab\nPractice navigation, file operations, piping, grep, and chmod safely.\nRun 'tree' or 'ls -la' to explore your sandbox.\n"),
          "notes.txt": file("notes.txt", "Linux Study Notes:\n1. pwd prints the current directory.\n2. ls -la reveals hidden dotfiles and permission bits.\n3. grep filters matching lines from logs or piped streams.\n4. chmod 755 makes a script executable.\n"),
          projects: dir("projects", {
            "app.py": file("app.py", "def greet(name: str) -> str:\n    return f\"Hello, {name}!\"\n\nif __name__ == \"__main__\":\n    print(greet(\"PBrain\"))\n"),
            "deploy.sh": file("deploy.sh", "#!/bin/bash\necho \"Building release artifact...\"\necho \"Deploy complete!\"\n", "rw-r--r--"),
            "config.json": file("config.json", "{\n  \"service\": \"pbrain-api\",\n  \"port\": 8080,\n  \"env\": \"staging\"\n}\n")
          }),
          logs: dir("logs", {
            "server.log": file("server.log", "2025-05-12 09:00:01 INFO  Server started on port 8080\n2025-05-12 09:01:14 INFO  Connected to cache cluster\n2025-05-12 09:03:22 WARN  High memory usage detected (82%)\n2025-05-12 09:04:05 ERROR Failed to reach auth-service timeout=3000ms\n2025-05-12 09:04:19 INFO  Retrying connection attempt 1\n2025-05-12 09:05:44 ERROR Database pool exhausted on node-2\n2025-05-12 09:06:10 INFO  Health check passed\n"),
            "access.log": file("access.log", "GET /api/health 200 4ms\nGET /api/courses 200 18ms\nPOST /api/login 401 9ms\nGET /api/roadmap 200 12ms\n")
          })
        })
      }),
      etc: dir("etc", { "os-release": file("os-release", "PRETTY_NAME=\"Ubuntu 24.04 LTS (PBrain Sandbox)\"\nNAME=\"Ubuntu\"\n") }),
      var: dir("var", { log: dir("log", { "syslog": file("syslog", "systemd[1]: Started PBrain Sandbox Runtime.\n") }) }),
      tmp: dir("tmp", {})
    });
    return {
      root,
      cwd: ["home", "student"],
      prevCwd: ["home", "student"],
      user: "student",
      host: "pbrain",
      env: { HOME: "/home/student", USER: "student", SHELL: "/bin/bash", PATH: "/usr/local/bin:/usr/bin:/bin", TERM: "xterm-256color" },
      history: [],
      jobs: [],
      nextPid: 1042,
      lastExit: 0,
      completedMissions: [],
      log: [
        "PBrain Linux Sandbox v2.4 (Ubuntu-style bash)",
        "Home directory: /home/student  •  Type 'help' or tap a Practice Mission below."
      ]
    };
  }

  function cwdString(s) { return "/" + s.cwd.join("/"); }
  function shortCwd(s) { const p = cwdString(s); return p === "/home/student" ? "~" : p.startsWith("/home/student/") ? "~/" + p.slice(14) : (p || "/"); }

  function resolveParts(s, raw) {
    if (!raw || raw === "~") return ["home", "student"];
    let base = raw.startsWith("/") ? [] : raw.startsWith("~/") ? ["home", "student"] : [...s.cwd];
    const rest = raw.startsWith("~/") ? raw.slice(2) : raw.startsWith("/") ? raw.slice(1) : raw;
    for (const seg of rest.split("/")) {
      if (!seg || seg === ".") continue;
      if (seg === "..") base.pop();
      else base.push(seg);
    }
    return base;
  }

  function getNode(s, parts) {
    let cur = s.root;
    for (const p of parts) {
      if (!cur || cur.type !== "dir") return null;
      cur = cur.children[p];
    }
    return cur || null;
  }

  function cloneNode(n) { return JSON.parse(JSON.stringify(n)); }

  function tokenize(str) {
    const tokens = []; let cur = "", q = null;
    for (let i = 0; i < str.length; i++) {
      const ch = str[i];
      if (q) { if (ch === q) q = null; else cur += ch; }
      else if (ch === "'" || ch === '"') q = ch;
      else if (/\s/.test(ch)) { if (cur) { tokens.push(cur); cur = ""; } }
      else cur += ch;
    }
    if (cur) tokens.push(cur);
    return tokens;
  }

  function expandEnv(tok, env) {
    return tok.replace(/\$([A-Za-z_][A-Za-z0-9_]*)|\$\{([A-Za-z_][A-Za-z0-9_]*)\}/g, (_, a, b) => env[a || b] ?? "");
  }

  function splitConnectors(line) {
    const segs = []; let cur = "", q = null;
    for (let i = 0; i < line.length; i++) {
      const ch = line[i];
      if (q) { if (ch === q) q = null; cur += ch; }
      else if (ch === "'" || ch === '"') { q = ch; cur += ch; }
      else if (ch === ";") { segs.push({ cmd: cur.trim(), op: ";" }); cur = ""; }
      else if (ch === "&" && line[i + 1] === "&") { segs.push({ cmd: cur.trim(), op: "&&" }); cur = ""; i++; }
      else if (ch === "|" && line[i + 1] === "|") { segs.push({ cmd: cur.trim(), op: "||" }); cur = ""; i++; }
      else cur += ch;
    }
    if (cur.trim()) segs.push({ cmd: cur.trim(), op: "end" });
    return segs;
  }

  function splitPipes(stmt) {
    const stages = []; let cur = "", q = null;
    for (let i = 0; i < stmt.length; i++) {
      const ch = stmt[i];
      if (q) { if (ch === q) q = null; cur += ch; }
      else if (ch === "'" || ch === '"') { q = ch; cur += ch; }
      else if (ch === "|") { stages.push(cur.trim()); cur = ""; }
      else cur += ch;
    }
    if (cur.trim()) stages.push(cur.trim());
    return stages;
  }

  function collectPaths(node, prefix, out) {
    out.push({ path: prefix || "/", node });
    if (node.type === "dir") Object.keys(node.children).sort().forEach(k => collectPaths(node.children[k], (prefix === "/" ? "" : prefix) + "/" + k, out));
  }

  function runSingleStage(s, rawStage, stdinText) {
    // Redirect parsing (> / >>)
    let redirect = null, cmdPart = rawStage;
    const redirM = rawStage.match(/^(.*?)\s*(>>|>)\s*(\S+)\s*$/);
    if (redirM && !/^['"]/.test(redirM[3])) {
      cmdPart = redirM[1].trim();
      redirect = { append: redirM[2] === ">>", target: redirM[3] };
    }

    const rawTokens = tokenize(cmdPart).map(t => expandEnv(t, s.env));
    if (!rawTokens.length) return { out: "", err: "", code: 0 };

    if (/^[A-Za-z_][A-Za-z0-9_]*=/.test(rawTokens[0])) {
      const [k, ...rest] = rawTokens[0].split("=");
      s.env[k] = rest.join("=");
      return { out: "", err: "", code: 0 };
    }

    const cmd = rawTokens[0];
    const args = rawTokens.slice(1);
    let out = "", err = "", code = 0;

    const finalize = () => {
      if (redirect && code === 0) {
        const tp = resolveParts(s, redirect.target), name = tp[tp.length - 1], parent = getNode(s, tp.slice(0, -1));
        if (!parent || parent.type !== "dir") return { out: "", err: `bash: ${redirect.target}: No such directory`, code: 1 };
        const existing = parent.children[name];
        if (existing && existing.type === "dir") return { out: "", err: `bash: ${redirect.target}: Is a directory`, code: 1 };
        const prev = redirect.append && existing ? existing.content : "";
        const text = prev + (prev && !prev.endsWith("\n") && out ? "\n" : "") + out + (out.endsWith("\n") || !out ? "" : "\n");
        parent.children[name] = { type: "file", name, permissions: existing?.permissions || "rw-r--r--", owner: s.user, content: text };
        return { out: "", err, code: 0 };
      }
      return { out, err, code };
    };

    if (cmd === "pwd") { out = cwdString(s); }
    else if (cmd === "whoami") { out = s.user; }
    else if (cmd === "hostname") { out = s.host; }
    else if (cmd === "id") { out = `uid=1000(${s.user}) gid=1000(${s.user}) groups=1000(${s.user}),27(sudo)`; }
    else if (cmd === "env") { out = Object.entries(s.env).map(([k, v]) => `${k}=${v}`).join("\n"); }
    else if (cmd === "export") { args.forEach(a => { const [k, ...r] = a.split("="); if (k && r.length) s.env[k] = r.join("="); }); }
    else if (cmd === "date") { out = new Date().toUTCString(); }
    else if (cmd === "cal") { out = "     December 2026\nSu Mo Tu We Th Fr Sa\n       1  2  3  4  5\n 6  7  8  9 10 11 12\n13 14 15 16 17 18 19"; }
    else if (cmd === "uptime") { out = " 05:10:00 up 2:14,  1 user,  load average: 0.12, 0.08, 0.05"; }
    else if (cmd === "uname") { out = args.includes("-a") ? "Linux pbrain 6.8.0-pbrain #1 SMP x86_64 GNU/Linux" : args.includes("-r") ? "6.8.0-pbrain" : "Linux"; }
    else if (cmd === "df") { out = "Filesystem      Size  Used Avail Use% Mounted on\n/dev/pbrain0     64G   12G   52G  19% /"; }
    else if (cmd === "free") { out = "               total        used        free\nMem:           7.8Gi       2.1Gi       5.7Gi"; }
    else if (cmd === "ps") { out = "  PID TTY          TIME CMD\n 1001 pts/0    00:00:00 bash\n" + s.jobs.map(j => `${String(j.pid).padStart(5)} pts/0    00:00:00 ${j.cmd}`).join("\n"); }
    else if (cmd === "top") { out = "Tasks: 2 total, 1 running\n%Cpu(s): 4.2 us, 1.1 sy\n  PID USER      PR  NI    VIRT  COMMAND\n 1001 student   20   0   18200  bash"; }
    else if (cmd === "jobs") { out = s.jobs.length ? s.jobs.map((j, i) => `[${i + 1}]+  Running   ${j.pid}   ${j.cmd} &`).join("\n") : "(no background jobs)"; }
    else if (cmd === "kill") { const pid = parseInt(args.find(a => /^\d+$/.test(a)) || "0", 10); s.jobs = s.jobs.filter(j => j.pid !== pid); out = pid ? `Sent SIGTERM to ${pid}` : "Usage: kill [-9] <pid>"; }
    else if (cmd === "history") { out = s.history.map((c, i) => `  ${i + 1}  ${c}`).join("\n"); }
    else if (cmd === "clear") { s.log = []; return { out: "", err: "", code: 0, cleared: true }; }
    else if (cmd === "help") { out = "Commands: pwd, ls [-la], cd, tree, mkdir [-p], touch, cp [-r], mv, rm [-rf], rmdir, cat [-n], head, tail, wc [-lwc], echo, grep [-inv], sort [-r], uniq, find [-name], locate, chmod, chown, ps, jobs, kill, df, free, du, uname, date, cal, uptime, whoami, env, man, history, clear. Supports |, >, >>, &&, ;."; }
    else if (cmd === "man") { out = MAN_PAGES[args[0]] || `No manual entry for ${args[0] || "(none)"}`; }
    else if (cmd === "echo") { out = args.filter(a => a !== "-n").join(" "); }
    else if (cmd === "cd") {
      const tgt = args[0] || "~";
      const np = tgt === "-" ? [...s.prevCwd] : resolveParts(s, tgt);
      const node = getNode(s, np);
      if (!node || node.type !== "dir") { err = `bash: cd: ${tgt}: No such directory`; code = 1; }
      else { s.prevCwd = [...s.cwd]; s.cwd = np; s.env.PWD = cwdString(s); }
    } else if (cmd === "ls") {
      const flags = args.filter(a => a.startsWith("-")).join("");
      const showAll = flags.includes("a"), longFmt = flags.includes("l"), onePer = flags.includes("1");
      const tgt = args.find(a => !a.startsWith("-"));
      const dp = tgt ? resolveParts(s, tgt) : s.cwd, node = getNode(s, dp);
      if (!node) { err = `ls: cannot access '${tgt}': No such file or directory`; code = 2; }
      else if (node.type === "file") out = node.name;
      else {
        const names = Object.keys(node.children).filter(k => showAll || !k.startsWith(".")).sort();
        out = longFmt
          ? names.map(k => { const c = node.children[k]; const sz = c.type === "dir" ? 4096 : (c.content || "").length; return `${c.type === "dir" ? "d" : "-"}${c.permissions} 1 ${c.owner} ${c.owner} ${String(sz).padStart(5)} ${c.name}${c.type === "dir" ? "/" : ""}`; }).join("\n")
          : names.map(k => node.children[k].type === "dir" ? `${k}/` : k).join(onePer ? "\n" : "   ") || "(empty)";
      }
    } else if (cmd === "mkdir") {
      const rec = args.includes("-p"), targets = args.filter(a => !a.startsWith("-"));
      if (!targets.length) { err = "mkdir: missing operand"; code = 1; }
      targets.forEach(t => {
        const tp = resolveParts(s, t);
        if (rec) {
          let cur = s.root;
          for (const p of tp) { if (!cur.children[p]) cur.children[p] = { type: "dir", name: p, permissions: "rwxr-xr-x", owner: s.user, children: {} }; cur = cur.children[p]; }
        } else {
          const par = getNode(s, tp.slice(0, -1)), nm = tp[tp.length - 1];
          if (!par || par.type !== "dir") { err = `mkdir: cannot create '${t}': No such directory`; code = 1; }
          else if (!par.children[nm]) par.children[nm] = { type: "dir", name: nm, permissions: "rwxr-xr-x", owner: s.user, children: {} };
        }
      });
    } else if (cmd === "touch") {
      const targets = args.filter(a => !a.startsWith("-"));
      if (!targets.length) { err = "touch: missing file operand"; code = 1; }
      targets.forEach(t => {
        const tp = resolveParts(s, t), par = getNode(s, tp.slice(0, -1)), nm = tp[tp.length - 1];
        if (!par || par.type !== "dir") { err = `touch: cannot touch '${t}'`; code = 1; }
        else if (!par.children[nm]) par.children[nm] = { type: "file", name: nm, permissions: "rw-r--r--", owner: s.user, content: "" };
      });
    } else if (cmd === "cp" || cmd === "mv") {
      const rec = args.includes("-r") || args.includes("-rf");
      const pos = args.filter(a => !a.startsWith("-"));
      if (pos.length < 2) { err = `${cmd}: missing file operand`; code = 1; }
      else {
        const sp = resolveParts(s, pos[0]), dp0 = resolveParts(s, pos[1]);
        const sn = getNode(s, sp), dn = getNode(s, dp0);
        if (!sn) { err = `${cmd}: cannot stat '${pos[0]}': No such file`; code = 1; }
        else if (cmd === "cp" && sn.type === "dir" && !rec) { err = `cp: -r not specified; omitting directory '${pos[0]}'`; code = 1; }
        else {
          const finalDp = dn && dn.type === "dir" ? [...dp0, sn.name] : dp0;
          const par = getNode(s, finalDp.slice(0, -1)), nm = finalDp[finalDp.length - 1];
          if (!par || par.type !== "dir") { err = `${cmd}: target parent not found`; code = 1; }
          else {
            const copy = cloneNode(sn); copy.name = nm; par.children[nm] = copy;
            if (cmd === "mv") { const spar = getNode(s, sp.slice(0, -1)); if (spar) delete spar.children[sp[sp.length - 1]]; }
          }
        }
      }
    } else if (cmd === "rm" || cmd === "rmdir") {
      const flags = args.filter(a => a.startsWith("-")).join(""), rec = flags.includes("r"), force = flags.includes("f");
      const targets = args.filter(a => !a.startsWith("-"));
      targets.forEach(t => {
        const tp = resolveParts(s, t);
        if (!tp.length || (tp.length === 2 && tp[0] === "home" && tp[1] === "student")) { err = "Safety Guard: cannot remove / or home directory."; code = 1; return; }
        const par = getNode(s, tp.slice(0, -1)), nm = tp[tp.length - 1], node = par?.children?.[nm];
        if (!node) { if (!force) { err = `${cmd}: cannot remove '${t}': No such file or directory`; code = 1; } }
        else if (cmd === "rmdir" && (node.type !== "dir" || Object.keys(node.children).length)) { err = `rmdir: failed to remove '${t}': Directory not empty`; code = 1; }
        else if (node.type === "dir" && !rec && cmd === "rm") { err = `rm: cannot remove '${t}': Is a directory`; code = 1; }
        else delete par.children[nm];
      });
    } else if (cmd === "cat" || cmd === "head" || cmd === "tail" || cmd === "wc") {
      const flags = args.filter(a => a.startsWith("-")).join("");
      const nIdx = args.indexOf("-n"), nCount = nIdx >= 0 ? parseInt(args[nIdx + 1] || "10", 10) : 10;
      const fileArgs = args.filter((a, i) => !a.startsWith("-") && (nIdx < 0 || i !== nIdx + 1));
      let text = stdinText;
      if (fileArgs.length) {
        const node = getNode(s, resolveParts(s, fileArgs[0]));
        if (!node || node.type === "dir") { err = `${cmd}: ${fileArgs[0]}: No such file or is directory`; code = 1; return finalize(); }
        text = node.content || "";
      } else if (text === null) { err = `${cmd}: missing file operand or pipe input`; code = 1; return finalize(); }
      const lines = text.replace(/\n$/, "").split("\n");
      if (cmd === "cat") out = flags.includes("n") ? lines.map((l, i) => `   ${i + 1}  ${l}`).join("\n") : text.trimEnd();
      else if (cmd === "head") out = lines.slice(0, nCount).join("\n");
      else if (cmd === "tail") out = lines.slice(-nCount).join("\n");
      else {
        const lc = text ? lines.length : 0, wc = text.trim() ? text.trim().split(/\s+/).length : 0, bc = text.length;
        if (flags.includes("l") && !flags.includes("w") && !flags.includes("c")) out = String(lc);
        else out = `${lc} ${wc} ${bc}`;
      }
    } else if (cmd === "grep") {
      const flags = args.filter(a => a.startsWith("-")).join("");
      const pos = args.filter(a => !a.startsWith("-"));
      if (!pos.length) { err = "Usage: grep [-inv] <pattern> [file]"; code = 1; }
      else {
        const pat = pos[0], ci = flags.includes("i"), inv = flags.includes("v"), ln = flags.includes("n"), cnt = flags.includes("c");
        let text = stdinText;
        if (pos[1]) {
          const n = getNode(s, resolveParts(s, pos[1]));
          if (!n || n.type !== "file") { err = `grep: ${pos[1]}: No such file`; code = 2; return finalize(); }
          text = n.content;
        } else if (text === null) { err = "grep: provide file or pipe input"; code = 1; return finalize(); }
        const rx = new RegExp(pat.replace(/[.*+?^${}()|[\]\\]/g, "\\$&"), ci ? "i" : "");
        const matched = [];
        text.split("\n").forEach((l, i) => {
          if (!l) return;
          const m = rx.test(l);
          if (inv ? !m : m) matched.push(ln ? `${i + 1}:${l}` : l);
        });
        out = cnt ? String(matched.length) : (matched.join("\n") || "");
      }
    } else if (cmd === "sort" || cmd === "uniq") {
      const rev = args.includes("-r"), fa = args.find(a => !a.startsWith("-"));
      let text = stdinText;
      if (fa) { const n = getNode(s, resolveParts(s, fa)); if (!n || n.type !== "file") { err = `${cmd}: ${fa}: No such file`; code = 1; return finalize(); } text = n.content; }
      const lines = (text || "").split("\n").filter(Boolean);
      if (cmd === "sort") out = (rev ? lines.sort().reverse() : lines.sort()).join("\n");
      else out = lines.filter((l, i) => i === 0 || l !== lines[i - 1]).join("\n");
    } else if (cmd === "find" || cmd === "locate") {
      const all = []; collectPaths(s.root, "/", all);
      if (cmd === "locate") {
        const q = (args.find(a => !a.startsWith("-")) || "").toLowerCase();
        out = all.filter(x => x.path.toLowerCase().includes(q)).map(x => x.path).join("\n");
      } else {
        const ni = args.indexOf("-name"), pat = ni >= 0 ? (args[ni + 1] || "*") : "*";
        const rootDir = args[0] && !args[0].startsWith("-") ? "/" + resolveParts(s, args[0]).join("/") : cwdString(s);
        const rx = new RegExp("^" + pat.replace(/\./g, "\\.").replace(/\*/g, ".*") + "$");
        out = all.filter(x => x.path.startsWith(rootDir) && rx.test(x.node.name)).map(x => x.path).join("\n");
      }
    } else if (cmd === "tree") {
      const tp = args[0] ? resolveParts(s, args[0]) : s.cwd, n = getNode(s, tp);
      if (!n) { err = `tree: ${args[0]}: Not found`; code = 1; }
      else {
        const lines = [shortCwd(s)];
        const walk = (node, pfx) => {
          if (node.type !== "dir") return;
          const ks = Object.keys(node.children).filter(k => !k.startsWith(".")).sort();
          ks.forEach((k, idx) => {
            const last = idx === ks.length - 1, c = node.children[k];
            lines.push(`${pfx}${last ? "└── " : "├── "}${k}${c.type === "dir" ? "/" : ""}`);
            if (c.type === "dir") walk(c, pfx + (last ? "    " : "│   "));
          });
        };
        walk(n, "");
        out = lines.join("\n");
      }
    } else if (cmd === "chmod" || cmd === "chown") {
      if (args.length < 2) { err = `Usage: ${cmd} <val> <file>`; code = 1; }
      else {
        const n = getNode(s, resolveParts(s, args[1]));
        if (!n) { err = `${cmd}: ${args[1]}: No such file`; code = 1; }
        else if (cmd === "chmod") {
          n.permissions = args[0] === "755" || args[0] === "+x" ? "rwxr-xr-x" : args[0] === "644" ? "rw-r--r--" : n.permissions;
          out = `mode of '${args[1]}' changed (${n.permissions})`;
        } else { n.owner = args[0]; out = `owner of '${args[1]}' set to ${args[0]}`; }
      }
    } else if (cmd === "du") {
      const p = args.find(a => !a.startsWith("-"));
      const n = getNode(s, p ? resolveParts(s, p) : s.cwd);
      out = n ? `4.0K\t${p || "."}` : "du: path not found";
    } else {
      err = `${cmd}: command not found (type 'help')`; code = 127;
    }

    return finalize();
  }

  function evaluateMissions(s, rawLine) {
    const check = (id, pred) => {
      if (!s.completedMissions.includes(id) && pred) {
        s.completedMissions.push(id);
        return id;
      }
      return null;
    };
    const newly = [];
    if (s.lastExit === 0) {
      if (/\bpwd\b/.test(rawLine)) newly.push(check("mission_pwd", true));
      if (/\bls\b.*-.*a/.test(rawLine)) newly.push(check("mission_ls_hidden", true));
      if (cwdString(s).endsWith("/logs") && /\bcd\b/.test(rawLine)) newly.push(check("mission_cd_logs", true));
      if (/\bgrep\b/.test(rawLine)) newly.push(check("mission_grep_error", true));
      if (getNode(s, ["home", "student", "workspace"])) newly.push(check("mission_mkdir", true));
      if (getNode(s, ["home", "student", "workspace", "hello.txt"])) newly.push(check("mission_touch", true));
      const ht = getNode(s, ["home", "student", "workspace", "hello.txt"]);
      if (ht && ht.content.trim().length > 0 && />/.test(rawLine)) newly.push(check("mission_echo_redirect", true));
      if (getNode(s, ["home", "student", "workspace", "notes.txt"])) newly.push(check("mission_cp", true));
      const dep = getNode(s, ["home", "student", "projects", "deploy.sh"]);
      if (dep && dep.permissions.includes("x")) newly.push(check("mission_chmod", true));
      if (/\brm\b/.test(rawLine) && !getNode(s, ["home", "student", "workspace", "hello.txt"])) newly.push(check("mission_rm", true));
    }
    return newly.filter(Boolean);
  }

  function executeCommand(s, rawInput) {
    let line = String(rawInput || "").trim();
    if (!line) return { outputs: [], newlyCompleted: [] };
    s.history.push(line);
    s.log.push(`${s.user}@${s.host}:${shortCwd(s)}$ ${line}`);

    const outputs = [];
    let bg = false;
    if (line.endsWith("&") && !line.endsWith("&&")) { bg = true; line = line.slice(0, -1).trim(); }
    if (bg) {
      const pid = s.nextPid++;
      s.jobs.push({ pid, cmd: line });
      const msg = `[${s.jobs.length}] ${pid}  (running in background: ${line})`;
      s.log.push(msg); outputs.push(msg);
      return { outputs, newlyCompleted: [] };
    }

    const connectors = splitConnectors(line);
    for (let idx = 0; idx < connectors.length; idx++) {
      const { cmd, op } = connectors[idx];
      if (!cmd) continue;
      const stages = splitPipes(cmd);
      let pipeData = null; let stageRes = { out: "", err: "", code: 0 };
      for (const st of stages) {
        stageRes = runSingleStage(s, st, pipeData);
        pipeData = stageRes.out;
        if (stageRes.err) s.log.push(stageRes.err);
      }
      if (!stageRes.cleared && stageRes.out) { s.log.push(stageRes.out); outputs.push(stageRes.out); }
      if (stageRes.err) outputs.push(stageRes.err);
      s.lastExit = stageRes.code;

      if (op === "&&" && s.lastExit !== 0) break;
      if (op === "||" && s.lastExit === 0) break;
    }

    const newly = evaluateMissions(s, line);
    if (s.completedMissions.length && typeof appState !== "undefined") {
      appState.completedMissions = [...s.completedMissions];
      newly.forEach(id => {
        const m = MISSIONS.find(x => x.id === id);
        if (m) {
          if (typeof recordActivity === "function") recordActivity(`Completed Linux Mission: ${m.title}`);
          if (typeof PBrainProfile !== "undefined" && PBrainProfile.recordPracticeSolved) {
            PBrainProfile.recordPracticeSolved(`linux_${m.id}`, m.title, "bash");
          }
        }
      });
    }
    return { outputs, newlyCompleted: newly };
  }

  let session = createSession();
  let linuxDocsCache = null;
  let activeSubTab = "terminal"; // terminal | docs
  let docFilter = "";

  async function ensureDocs() {
    if (!linuxDocsCache && typeof PBrainDataLoader !== "undefined") {
      try { const d = await PBrainDataLoader.loadLinux(); linuxDocsCache = d.commands || []; } catch (_) {}
    }
  }

  function render() {
    const subEl = document.getElementById("linuxSubTabs");
    if (subEl) {
      subEl.innerHTML = [
        { id: "terminal", label: "Interactive Bash & 10 Missions" },
        { id: "docs", label: "60 Linux Command Reference" }
      ].map(t => `<button class="chip ${activeSubTab === t.id ? "active" : ""}" onclick="PBrainLinux.setSubTab('${t.id}')" type="button">${t.label}</button>`).join("");
    }
    const termPanel = document.getElementById("linuxTermPanel");
    const docsPanel = document.getElementById("linuxDocsPanel");
    if (termPanel) termPanel.style.display = activeSubTab === "terminal" ? "block" : "none";
    if (docsPanel) docsPanel.style.display = activeSubTab === "docs" ? "block" : "none";

    const logEl = document.getElementById("linuxTermLog");
    if (logEl) {
      logEl.textContent = session.log.join("\n");
      logEl.scrollTop = logEl.scrollHeight;
    }
    const pr = document.getElementById("linuxPromptPath");
    if (pr) pr.textContent = `${session.user}@${session.host}:${shortCwd(session)}$`;

    const ml = document.getElementById("linuxMissionsList");
    if (ml) {
      ml.innerHTML = MISSIONS.map((m, idx) => {
        const done = session.completedMissions.includes(m.id);
        return `<div class="dsa-list-item" onclick="PBrainLinux.runMission(${idx})">
          <div><div style="font-weight:700;font-size:0.82rem;">#${m.number} ${escapeHtml(m.title)}</div><div class="section-sub">${escapeHtml(m.desc)}</div></div>
          <span class="diff-badge ${done ? "done" : ""}">${done ? "✓ Done" : escapeHtml(m.cmd)}</span>
        </div>`;
      }).join("");
    }

    if (activeSubTab === "docs" && docsPanel) {
      if (!linuxDocsCache) {
        docsPanel.innerHTML = `<div class="card">Loading 60 Linux command docs...</div>`;
        ensureDocs().then(render);
      } else {
        const list = linuxDocsCache.filter(c => !docFilter || (c.command + " " + c.summary + " " + (c.category || "")).toLowerCase().includes(docFilter.toLowerCase()));
        window._pbrainLinuxFilteredDocs = list;
        docsPanel.innerHTML = `
          <div class="card">
            <input class="search-input" value="${escapeHtml(docFilter)}" oninput="PBrainLinux.filterDocs(this.value)" placeholder="Filter 60 Linux commands..." />
            <div class="grid-2">${list.map((c, idx) => `<div class="sample-box" style="display:flex;flex-direction:column;gap:6px;">
              <div class="section-head"><strong style="color:var(--blue);font-family:monospace;">${escapeHtml(c.command)}</strong><span class="diff-badge">${escapeHtml(c.category)}</span></div>
              <p class="section-sub" style="margin:2px 0;">${escapeHtml(c.summary)}</p>
              ${c.syntax ? `<pre class="code-pre" style="margin:0;">${escapeHtml(c.syntax)}</pre>` : ""}
              ${Array.isArray(c.options) && c.options.length ? `<div style="font-size:0.74rem;color:var(--text-secondary);"><strong>Flags:</strong> ${c.options.map(o => escapeHtml(typeof o === "string" ? o : (o.flag ? o.flag + ": " + o.meaning : JSON.stringify(o)))).join(" • ")}</div>` : ""}
              ${c.runnableExample ? `<pre class="code-pre" style="margin:0;">${escapeHtml(c.runnableExample)}</pre>` : ""}
              ${c.expectedOutput ? `<div class="result-box" style="padding:8px;font-size:0.74rem;"><strong>Expected:</strong><pre style="white-space:pre-wrap;margin-top:2px;">${escapeHtml(c.expectedOutput)}</pre></div>` : ""}
              ${c.runnableExample ? `<div style="display:flex;gap:6px;flex-wrap:wrap;"><button class="btn btn-primary" style="min-height:34px;" onclick="PBrainLinux.openDocCompiler(${idx})" type="button">▶ Run in Bash Compiler →</button></div>` : ""}
            </div>`).join("")}</div>
          </div>`;
      }
    }
  }

  return {
    MISSIONS,
    createSession,
    executeCommand,
    render,
    setSubTab(t) { activeSubTab = t; if (t === "docs") ensureDocs().then(render); else render(); },
    filterDocs(v) { docFilter = v; render(); },
    tryDocCommand(cmd) { activeSubTab = "terminal"; executeCommand(session, cmd); render(); },
    openDocCompiler(idx) {
      const list = window._pbrainLinuxFilteredDocs || linuxDocsCache || [];
      const c = list[idx];
      if (c && c.runnableExample && typeof openCompilerWithCode === "function") {
        openCompilerWithCode("bash", c.runnableExample, c.sampleStdin || "");
      }
    },
    runMission(idx) {
      const m = MISSIONS[idx];
      if (m) { executeCommand(session, m.cmd); render(); }
    },
    runInput() {
      const el = document.getElementById("linuxTermInput");
      const val = el.value; el.value = "";
      executeCommand(session, val);
      render();
    },
    runQuick(cmd) { executeCommand(session, cmd); render(); },
    reset() { session = createSession(); render(); }
  };
})();

if (typeof module !== "undefined" && module.exports) {
  module.exports = PBrainLinux;
}
