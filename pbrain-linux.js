// PBrain Advanced Linux Programming & System Administration Platform
// Full Sandbox Virtual Shell (History, Tab Autocomplete, Stdin Prompt, Step-by-Step Explainer),
// 15 Modules Dashboard, 24 Tiered Missions & 70 Command Guides
const PBrainLinux = (() => {
  const LINUX_MODULES = [
    { id: "cmd_lab", number: 1, title: "Advanced Linux Command Lab", level: "Beginner", modules: ["MODULE_3", "MODULE_5"], icon: "⌨️", color: "#0284C7", sampleCmd: "grep -i error ~/logs/server.log | awk '{print $1, $2, $4}'", desc: "Navigation, pipes (|), redirects, find, grep, awk, sed, sort, uniq & text pipelines." },
    { id: "bash_scripting", number: 2, title: "Bash Shell Scripting", level: "Intermediate", modules: ["MODULE_6", "MODULE_7"], icon: "📜", color: "#2563EB", sampleCmd: "bash ~/projects/backup.sh", desc: "Shebang, variables, conditionals, loops, arrays, functions, strict mode & arguments." },
    { id: "fs_perms", number: 3, title: "Linux File System and Permissions", level: "Beginner", modules: ["MODULE_4", "MODULE_12"], icon: "🔐", color: "#059669", sampleCmd: "stat ~/projects/deploy.sh && chmod 755 ~/projects/deploy.sh", desc: "Inodes, links, ext4/XFS/Btrfs, chmod, chown, umask, SUID/SGID, Sticky Bit & capabilities." },
    { id: "proc_mem", number: 4, title: "Process and Memory Management", level: "Intermediate", modules: ["MODULE_8"], icon: "⚙️", color: "#7C3AED", sampleCmd: "ps aux && free -h && uptime", desc: "fork/exec lifecycle, process states, ps/top/htop, nice, /proc, OOM killer, cgroups v2 & namespaces." },
    { id: "users_groups", number: 5, title: "Users and Groups Management", level: "Intermediate", modules: ["MODULE_9"], icon: "👥", color: "#D97706", sampleCmd: "id && groups && cat /etc/passwd", desc: "/etc/passwd, /etc/shadow, /etc/group, useradd, usermod, sudoers & least-privilege RBAC." },
    { id: "networking", number: 6, title: "Linux Networking", level: "Advanced", modules: ["MODULE_11"], icon: "🌐", color: "#0891B2", sampleCmd: "ip a && ss -tulnp && ping -c 2 localhost", desc: "iproute2 routing, ss sockets, DNS/dig, tcpdump packet forensics, bridges & ufw/nftables." },
    { id: "pkg_services", number: 7, title: "Package Management and Services", level: "Intermediate", modules: ["MODULE_10"], filterKeywords: ["package", "apt", "dnf", "snap", "systemd", "systemctl", "boot", "grub"], icon: "📦", color: "#4F46E5", sampleCmd: "systemctl status nginx && apt list --installed", desc: "apt/dpkg, dnf/rpm, systemd units, systemctl targets, boot process & rescue workflows." },
    { id: "logs_monitoring", number: 8, title: "System Logs and Monitoring", level: "Intermediate", modules: ["MODULE_10"], filterKeywords: ["log", "journalctl", "rsyslog", "strace", "ebpf", "iostat", "sar"], icon: "📊", color: "#DC2626", sampleCmd: "journalctl -u nginx -n 5 && tail -n 5 ~/logs/server.log", desc: "/var/log, rsyslog, journalctl, logrotate, iostat, vmstat, strace & eBPF bottleneck tracing." },
    { id: "c_sysprog", number: 9, title: "Linux System Programming with C", level: "Advanced", modules: ["MODULE_13"], icon: "🛠️", color: "#0F766E", sampleCmd: "cat ~/projects/hello.c", desc: "POSIX syscalls vs glibc, errno/perror, open/read/write, lstat, brk/mmap & directory traversal." },
    { id: "ipc_signals", number: 10, title: "Pipes, Signals and IPC", level: "Expert", modules: ["MODULE_14"], icon: "📡", color: "#9333EA", sampleCmd: "kill -15 1042 || ps aux", desc: "Pipes, FIFOs, sigaction() async safety, POSIX shm_open/mmap, message queues, semaphores & epoll." },
    { id: "cron_auto", number: 11, title: "Cron Jobs and Automation", level: "Intermediate", modules: ["MODULE_10"], filterKeywords: ["cron", "crontab", "timer", "flock", "rsync", "backup"], icon: "⏱️", color: "#EA580C", sampleCmd: "crontab -l && cat /etc/crontab", desc: "crontab expressions, anacron, systemd OnCalendar timers, flock() lockfiles & rsync sync." },
    { id: "git_workflow", number: 12, title: "Git and Linux Developer Workflow", level: "Intermediate", modules: ["MODULE_17"], icon: "🌿", color: "#16A34A", sampleCmd: "cd ~/projects && git status && git log --oneline", desc: "Git commits/branches, rebase, diff/patch, git bisect, reflog internals, Make, SSH keys & hooks." },
    { id: "practical_projects", number: 13, title: "Practical Linux Projects", level: "Advanced", action: "projects", modules: ["MODULE_16"], icon: "🚀", color: "#2563EB", sampleCmd: "bash ~/projects/backup.sh", desc: "6 Guided Tools (File Organizer, Backup, SysInfo, Log Analyzer, ProcMon, NetDiag) + 15 capstones." },
    { id: "interview_prep", number: 14, title: "Linux Interview Preparation", level: "Advanced", action: "interviews", modules: [], icon: "🎯", color: "#E11D48", sampleCmd: "uname -a && id", desc: "40 curated Linux Q&As + 50 verified Campus Interview MCQs across OS, shell, C & networking." },
    { id: "practice_missions", number: 15, title: "Advanced Linux Practice Missions", level: "Expert", action: "missions", modules: [], icon: "🏆", color: "#B45309", sampleCmd: "ls -la && pwd", desc: "24 hands-on sandbox missions from Beginner navigation to Expert pipelines, logs, systemd & Git." }
  ];

  const MISSIONS = [
    // Original 10 Missions (IDs strictly preserved for backward progress compatibility)
    { id: "mission_pwd", number: 1, level: "BEGINNER", category: "Navigation", title: "Check Location", cmd: "pwd", desc: "Print your current working directory path using pwd." },
    { id: "mission_ls_hidden", number: 2, level: "BEGINNER", category: "Navigation", title: "Reveal Hidden Files", cmd: "ls -la", desc: "List all files including dotfiles (.bashrc) in long format." },
    { id: "mission_cd_logs", number: 3, level: "BEGINNER", category: "Navigation", title: "Enter logs Directory", cmd: "cd ~/logs", desc: "Change working directory into ~/logs." },
    { id: "mission_grep_error", number: 4, level: "BEGINNER", category: "Text & Pipes", title: "Filter Log Errors", cmd: "grep -i error ~/logs/server.log", desc: "Search server.log for ERROR lines." },
    { id: "mission_mkdir", number: 5, level: "BEGINNER", category: "Files & Dirs", title: "Create Workspace", cmd: "mkdir ~/workspace", desc: "Create a new directory named workspace inside ~." },
    { id: "mission_touch", number: 6, level: "BEGINNER", category: "Files & Dirs", title: "Create Empty File", cmd: "touch ~/workspace/hello.txt", desc: "Create an empty file hello.txt inside ~/workspace." },
    { id: "mission_echo_redirect", number: 7, level: "BEGINNER", category: "Text & Pipes", title: "Redirect Output", cmd: "echo \"Hello Linux\" > ~/workspace/hello.txt", desc: "Write text into ~/workspace/hello.txt via >." },
    { id: "mission_cp", number: 8, level: "BEGINNER", category: "Files & Dirs", title: "Copy Notes Backup", cmd: "cp ~/notes.txt ~/workspace/", desc: "Copy ~/notes.txt into ~/workspace/." },
    { id: "mission_chmod", number: 9, level: "BEGINNER", category: "Permissions", title: "Make Script Executable", cmd: "chmod 755 ~/projects/deploy.sh", desc: "Grant execute permission on ~/projects/deploy.sh." },
    { id: "mission_rm", number: 10, level: "BEGINNER", category: "Files & Dirs", title: "Clean Up File", cmd: "rm ~/workspace/hello.txt", desc: "Remove ~/workspace/hello.txt cleanly." },
    // 14 Advanced & Expert Practice Missions (#11 - #24)
    { id: "mission_awk_errors", number: 11, level: "INTERMEDIATE", category: "Text & Pipes", title: "AWK Log Field Extraction", cmd: "grep ERROR ~/logs/server.log | awk '{print $2, $4}'", desc: "Extract timestamps and service words from ERROR lines via grep + awk pipe." },
    { id: "mission_sed_replace", number: 12, level: "INTERMEDIATE", category: "Text & Pipes", title: "Stream Edit with sed", cmd: "sed 's/staging/production/g' ~/projects/config.json", desc: "Transform staging environment values to production in memory with sed." },
    { id: "mission_pipeline_count", number: 13, level: "INTERMEDIATE", category: "Text & Pipes", title: "Top Status Pipeline", cmd: "cat ~/logs/access.log | sort | uniq -c | wc -l", desc: "Chain cat -> sort -> uniq -c -> wc -l across access logs." },
    { id: "mission_stat_inode", number: 14, level: "INTERMEDIATE", category: "Permissions", title: "Inspect Inode & Mode", cmd: "stat ~/projects/deploy.sh", desc: "Inspect file inode number, octal/symbolic permissions, owner UID, and size." },
    { id: "mission_bash_script", number: 15, level: "INTERMEDIATE", category: "Text & Pipes", title: "Execute Shell Script", cmd: "bash ~/projects/deploy.sh", desc: "Run a Bash deployment script directly inside the sandbox shell." },
    { id: "mission_ps_aux", number: 16, level: "INTERMEDIATE", category: "Processes & Logs", title: "Inspect Running Processes", cmd: "ps aux", desc: "Display full process table snapshot (PID, user, CPU/MEM%, command)." },
    { id: "mission_free_df", number: 17, level: "INTERMEDIATE", category: "Processes & Logs", title: "Memory & Disk Audit", cmd: "free -h && df -h", desc: "Combine free memory and mounted filesystem disk usage checks with &&." },
    { id: "mission_user_groups", number: 18, level: "ADVANCED", category: "Permissions", title: "Audit Users & Groups", cmd: "id && cat /etc/passwd", desc: "Verify effective UID/GID/sudo group and inspect /etc/passwd records." },
    { id: "mission_systemctl_status", number: 19, level: "ADVANCED", category: "Networking & Services", title: "Inspect systemd Service", cmd: "systemctl status nginx", desc: "Query unit status, active state, PID, and memory usage of nginx service." },
    { id: "mission_journalctl_err", number: 20, level: "ADVANCED", category: "Processes & Logs", title: "Filter Journal Errors", cmd: "journalctl -u nginx -p err", desc: "Inspect systemd journal error-level entries for nginx." },
    { id: "mission_ip_ss", number: 21, level: "ADVANCED", category: "Networking & Services", title: "Network & Listening Ports", cmd: "ip a && ss -tulnp", desc: "Audit interface addresses and open TCP/UDP sockets with owning PIDs." },
    { id: "mission_crontab_list", number: 22, level: "ADVANCED", category: "Automation & Git", title: "Audit Scheduled Cron Jobs", cmd: "crontab -l", desc: "Inspect scheduled periodic cron expressions and lockfile wrappers." },
    { id: "mission_tar_backup", number: 23, level: "EXPERT", category: "Automation & Git", title: "Create Backup Archive", cmd: "tar -czf ~/projects_backup.tar.gz ~/projects", desc: "Bundle ~/projects into a compressed tar.gz archive inside the sandbox FS." },
    { id: "mission_git_workflow", number: 24, level: "EXPERT", category: "Automation & Git", title: "Git Status & Commit Check", cmd: "cd ~/projects && git status && git log --oneline", desc: "Check simulated Git repository state and inspect commit history." }
  ];

  const MAN_PAGES = {
    pwd: "pwd — print name of current/working directory",
    ls: "ls [-l] [-a] [-1] [-h] [dir] — list directory contents",
    cd: "cd [dir|-|~|..] — change the shell working directory",
    mkdir: "mkdir [-p] dir... — make directories",
    touch: "touch file... — create empty files or update timestamps",
    cp: "cp [-r] src dst — copy files and directories",
    mv: "mv src dst — move or rename files and directories",
    rm: "rm [-r|-f|-rf] target... — remove files or directories safely",
    rmdir: "rmdir dir — remove empty directories",
    cat: "cat [-n] file... — concatenate files and print to stdout",
    head: "head [-n N] file — output first N lines",
    tail: "tail [-n N] file — output last N lines",
    wc: "wc [-l|-w|-c] file — count lines, words, and bytes",
    echo: "echo [-n] string... — print text line",
    printf: "printf FORMAT [ARGS] — formatted text output",
    grep: "grep [-i|-n|-v|-c] pattern [file] — filter lines matching a pattern",
    awk: "awk [-F delim] '{print $1...}' [file] — field-oriented text processing",
    sed: "sed 's/pat/rep/[g]' [file] — stream editor text transformations",
    cut: "cut -d DELIM -f FIELDS [file] — extract delimited columns",
    sort: "sort [-r|-n] [file] — sort lines alphabetically or numerically",
    uniq: "uniq [-c] [file] — collapse or count adjacent duplicate lines",
    tr: "tr SET1 SET2 — translate or delete characters from stdin",
    diff: "diff [-u] file1 file2 — compare files line by line",
    tee: "tee [-a] file — write stdin to both stdout and file",
    xargs: "xargs cmd — build and run command lines from stdin tokens",
    find: "find [dir] [-name pat] — search files recursively",
    locate: "locate [-i] pattern — find matching paths across sandbox",
    tree: "tree [dir] — display directory hierarchy",
    stat: "stat file — inspect inode, octal/symbolic mode, owner & byte size",
    file: "file path — determine file type (script, C source, JSON, directory)",
    ln: "ln [-s] target link — create hard or symbolic link",
    chmod: "chmod <755|644|700|+x|-x> file — modify permission bits",
    chown: "chown owner file — modify file owner",
    tar: "tar [-czf|-xzf|-tf] archive [path] — create, list, or extract tar archives",
    ps: "ps [aux|-ef] — snapshot running sandbox processes",
    top: "top — inspect CPU/memory usage and active tasks",
    jobs: "jobs — list background session jobs",
    kill: "kill [-9|-15] pid — send POSIX signal to process",
    df: "df [-h|-i] — report filesystem disk space or inode usage",
    du: "du [-sh] [path] — estimate directory/file size",
    free: "free [-h] — inspect RAM, buffers/cache & swap usage",
    uname: "uname [-a|-s|-r|-m] — print kernel & architecture info",
    date: "date — print current UTC date and time",
    cal: "cal — print calendar",
    uptime: "uptime — show system uptime and CPU load averages",
    whoami: "whoami — print effective username",
    hostname: "hostname — print system hostname",
    id: "id — print UID, GID, and supplementary groups",
    groups: "groups — list group memberships",
    who: "who — show logged-in user sessions",
    useradd: "useradd <username> — simulate adding a Linux user to /etc/passwd",
    systemctl: "systemctl <status|start|stop|restart|list-units> [svc] — manage sandbox systemd services",
    journalctl: "journalctl [-u unit] [-p err] [-n N] — query structured systemd logs",
    crontab: "crontab [-l] — view simulated periodic cron jobs",
    apt: "apt <list|search|show> [pkg] — inspect simulated Debian/Ubuntu packages",
    dmesg: "dmesg — display simulated kernel ring buffer log",
    ip: "ip <a|addr|r|route> — inspect network interfaces and routing table",
    ss: "ss [-tulnp] — inspect listening TCP/UDP sockets and owning processes",
    ping: "ping [-c N] host — test simulated loopback/LAN reachability",
    dig: "dig host — inspect simulated DNS A/AAAA resolution record",
    curl: "curl [-I] url — test simulated localhost API endpoints safely",
    ufw: "ufw status — display host firewall rule table",
    git: "git <status|log|branch|switch|add|commit|diff> — simulate Linux Git workflow in sandbox",
    bash: "bash <script.sh> [args] — execute sandbox shell script",
    sh: "sh <script.sh> [args] — run script inside POSIX sandbox",
    env: "env — display environment variables",
    export: "export VAR=VAL — set shell environment variable",
    which: "which cmd — show simulated executable path",
    read: "read VAR — capture interactive stdin line into shell variable",
    man: "man <cmd> — display manual summary",
    history: "history — list executed session commands",
    clear: "clear — clear terminal screen",
    help: "help — summarize available sandbox shell commands"
  };

  const ALL_COMMANDS = Object.keys(MAN_PAGES).sort();

  function createSession() {
    const dir = (name, children = {}, permissions = "rwxr-xr-x", owner = "student") => ({ type: "dir", name, permissions, owner, children });
    const file = (name, content = "", permissions = "rw-r--r--", owner = "student") => ({ type: "file", name, permissions, owner, content });
    const root = dir("/", {
      home: dir("home", {
        student: dir("student", {
          ".bashrc": file(".bashrc", "# ~/.bashrc: interactive shell setup\nexport PATH=\"/usr/local/bin:/usr/bin:/bin\"\nalias ll='ls -la'\n"),
          ".ssh": dir(".ssh", {
            "id_ed25519.pub": file("id_ed25519.pub", "ssh-ed25519 AAAAC3NzaC1lZDI1NTE5AAAAIPBrainLinuxLab2026 student@pbrain\n", "rw-r--r--")
          }, "rwx------"),
          "README.md": file("README.md", "# PBrain Linux Lab\nPractice navigation, file operations, piping, grep, awk, sed, chmod, systemd, Git & Bash safely.\nRun 'tree' or 'ls -la' to explore your sandbox.\n"),
          "notes.txt": file("notes.txt", "Linux Study Notes:\n1. pwd prints the current directory.\n2. ls -la reveals hidden dotfiles and permission bits.\n3. grep/awk/sed transform streams cleanly.\n4. chmod 755 makes a script executable.\n"),
          projects: dir("projects", {
            "app.py": file("app.py", "def greet(name: str) -> str:\n    return f\"Hello, {name}!\"\n\nif __name__ == \"__main__\":\n    print(greet(\"PBrain\"))\n"),
            "hello.c": file("hello.c", "#include <stdio.h>\n#include <unistd.h>\nint main(void) {\n    printf(\"POSIX PID=%d\\n\", (int)getpid());\n    return 0;\n}\n"),
            "Makefile": file("Makefile", "CC := gcc\nCFLAGS := -Wall -Wextra -O2\nhello: hello.c\n\t$(CC) $(CFLAGS) -o hello hello.c\n.PHONY: clean\nclean:\n\trm -f hello\n"),
            "deploy.sh": file("deploy.sh", "#!/bin/bash\necho \"Building release artifact...\"\necho \"Deploying pbrain-api to staging...\"\necho \"Deploy complete!\"\n", "rw-r--r--"),
            "backup.sh": file("backup.sh", "#!/bin/bash\necho \"=== PBrain Sandbox Backup ===\"\necho \"User: $USER | CWD: $PWD\"\nls -1 ~/projects\necho \"Checksum OK\"\n", "rwxr-xr-x"),
            "config.json": file("config.json", "{\n  \"service\": \"pbrain-api\",\n  \"port\": 8080,\n  \"env\": \"staging\"\n}\n")
          }),
          logs: dir("logs", {
            "server.log": file("server.log", "2026-12-16 09:00:01 INFO  Server started on port 8080\n2026-12-16 09:01:14 INFO  Connected to cache cluster\n2026-12-16 09:03:22 WARN  High memory usage detected (82%)\n2026-12-16 09:04:05 ERROR Failed to reach auth-service timeout=3000ms\n2026-12-16 09:04:19 INFO  Retrying connection attempt 1\n2026-12-16 09:05:44 ERROR Database pool exhausted on node-2\n2026-12-16 09:06:10 INFO  Health check passed\n"),
            "access.log": file("access.log", "GET /api/health 200 4ms\nGET /api/courses 200 18ms\nPOST /api/login 401 9ms\nPOST /api/login 401 11ms\nGET /api/roadmap 200 12ms\n")
          })
        })
      }),
      etc: dir("etc", {
        "os-release": file("os-release", "PRETTY_NAME=\"Ubuntu 24.04 LTS (PBrain Sandbox)\"\nNAME=\"Ubuntu\"\nVERSION_ID=\"24.04\"\n", "rw-r--r--", "root"),
        "passwd": file("passwd", "root:x:0:0:root:/root:/bin/bash\nwww-data:x:33:33:www-data:/var/www:/usr/sbin/nologin\nstudent:x:1000:1000:PBrain Learner:/home/student:/bin/bash\n", "rw-r--r--", "root"),
        "group": file("group", "root:x:0:\nsudo:x:27:student\nwww-data:x:33:\nstudent:x:1000:\n", "rw-r--r--", "root"),
        "crontab": file("crontab", "SHELL=/bin/bash\nPATH=/usr/local/sbin:/usr/local/bin:/sbin:/bin:/usr/sbin:/usr/bin\n0 2 * * * student /usr/bin/flock -n /tmp/bak.lock ~/projects/backup.sh\n*/5 * * * * student echo healthcheck >> ~/logs/cron.log\n", "rw-r--r--", "root")
      }, "rwxr-xr-x", "root"),
      var: dir("var", {
        log: dir("log", {
          "syslog": file("syslog", "systemd[1]: Started PBrain Sandbox Runtime.\nsystemd[1]: Started nginx.service - High performance web server.\n", "rw-r--r--", "root"),
          "auth.log": file("auth.log", "Dec 16 09:01:02 pbrain sshd[812]: Accepted publickey for student from 10.0.0.4\nDec 16 09:04:11 pbrain sshd[844]: Failed password for invalid user admin from 192.168.1.44\n", "rw-r-----", "root")
        }, "rwxr-xr-x", "root")
      }, "rwxr-xr-x", "root"),
      tmp: dir("tmp", {})
    }, "rwxr-xr-x", "root");

    return {
      root,
      cwd: ["home", "student"],
      prevCwd: ["home", "student"],
      user: "student",
      host: "pbrain",
      env: { HOME: "/home/student", USER: "student", SHELL: "/bin/bash", PWD: "/home/student", PATH: "/usr/local/bin:/usr/bin:/bin", TERM: "xterm-256color" },
      history: [],
      historyCursor: -1,
      jobs: [{ pid: 1008, cmd: "nginx -g 'daemon off;'", user: "www-data", cpu: "0.4", mem: "1.2" }],
      services: {
        nginx: { active: "active (running)", enabled: "enabled", pid: 1008, mem: "18.4M", desc: "A high performance web server" },
        postgresql: { active: "active (running)", enabled: "enabled", pid: 1015, mem: "42.1M", desc: "PostgreSQL RDBMS cluster 16" },
        ssh: { active: "active (running)", enabled: "enabled", pid: 812, mem: "6.8M", desc: "OpenBSD Secure Shell server" },
        cron: { active: "active (running)", enabled: "enabled", pid: 642, mem: "2.1M", desc: "Regular background program processing daemon" }
      },
      packages: {
        bash: "5.2.21-2ubuntu4", gcc: "14.1.0-1ubuntu1", git: "2.43.0-1ubuntu7",
        nginx: "1.24.0-2ubuntu7", curl: "8.5.0-2ubuntu10", rsync: "3.2.7-1ubuntu1", cron: "3.0pl1-184"
      },
      gitRepo: {
        branch: "main",
        branches: ["main", "feat/linux-lab"],
        staged: [],
        commits: [
          { sha: "c91a4f2", msg: "feat: add backup automation & health check" },
          { sha: "7b4e10d", msg: "docs: update deploy.sh release notes" },
          { sha: "3d8c21a", msg: "init: bootstrap pbrain linux project workspace" }
        ]
      },
      pendingPrompt: null,
      lastExplain: null,
      nextPid: 1042,
      lastExit: 0,
      completedMissions: [],
      log: [
        "PBrain Linux Sandbox v3.0 (Simulated Ubuntu-style Bash — Browser Memory Only, Host OS Protected)",
        "Home directory: /home/student  •  Type 'help', press Tab for autocomplete, ↑/↓ for history, or pick a Mission."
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
    return tok.replace(/\$([A-Za-z_][A-Za-z0-9_?]*)|\$\{([A-Za-z_][A-Za-z0-9_?]*)\}/g, (_, a, b) => env[a || b] ?? "");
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

  function permToOctal(p) {
    const seg = s => (s[0] === "r" ? 4 : 0) + (s[1] === "w" ? 2 : 0) + (s[2] === "x" || s[2] === "s" ? 1 : 0);
    return `0${seg(p.slice(0, 3))}${seg(p.slice(3, 6))}${seg(p.slice(6, 9))}`;
  }

  function explainCommand(rawLine) {
    const line = String(rawLine || "").trim();
    if (!line) return null;
    const stages = splitPipes(line.replace(/&&|\|\||;/g, "|"));
    const steps = [];
    stages.forEach((st, idx) => {
      const toks = tokenize(st);
      if (!toks.length) return;
      const c = toks[0].replace(/^\.\//, "");
      const doc = MAN_PAGES[c] || (toks[0].startsWith("./") ? `${toks[0]} — execute local script (requires +x permission)` : null);
      const flags = toks.slice(1).filter(t => t.startsWith("-"));
      const targets = toks.slice(1).filter(t => !t.startsWith("-") && t !== ">" && t !== ">>");
      steps.push({
        stage: idx + 1,
        raw: st,
        summary: doc || `Invoke '${toks[0]}' inside simulated shell`,
        flags,
        targets
      });
    });
    const hasPipe = /\|/.test(line.replace(/\|\|/g, ""));
    const hasRedir = /(>>|>)/.test(line);
    const hasChain = /(&&|\|\||;)/.test(line);
    const tips = [];
    if (hasPipe) tips.push("Pipes (|) stream stdout from left command directly into stdin of right command.");
    if (hasRedir) tips.push("Redirection (> overwrites, >> appends) writes command stdout into a sandbox file.");
    if (hasChain) tips.push("Command chaining (&& runs next only on exit 0; || runs on error; ; runs always).");
    return { line, steps, tips };
  }

  function runSingleStage(s, rawStage, stdinText) {
    let redirect = null, cmdPart = rawStage;
    const redirM = rawStage.match(/^(.*?)\s*(>>|>)\s*(\S+)\s*$/);
    if (redirM && !/^['"]/.test(redirM[3])) {
      cmdPart = redirM[1].trim();
      redirect = { append: redirM[2] === ">>", target: redirM[3] };
    }

    const rawTokens = tokenize(cmdPart).map(t => expandEnv(t, { ...s.env, "?": String(s.lastExit) }));
    if (!rawTokens.length) return { out: "", err: "", code: 0 };

    if (/^[A-Za-z_][A-Za-z0-9_]*=/.test(rawTokens[0])) {
      const [k, ...rest] = rawTokens[0].split("=");
      s.env[k] = rest.join("=");
      return { out: "", err: "", code: 0 };
    }

    const rawCmd = rawTokens[0];
    const cmd = rawCmd.startsWith("sudo") && rawTokens.length > 1 ? rawTokens[1] : rawCmd;
    const args = rawCmd === "sudo" && rawTokens.length > 1 ? rawTokens.slice(2) : rawTokens.slice(1);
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
    else if (cmd === "whoami") { out = rawCmd === "sudo" ? "root" : s.user; }
    else if (cmd === "hostname") { out = s.host; }
    else if (cmd === "id") { out = `uid=1000(${s.user}) gid=1000(${s.user}) groups=1000(${s.user}),27(sudo)`; }
    else if (cmd === "groups") { out = `${s.user} sudo`; }
    else if (cmd === "who") { out = `${s.user}   pts/0        2026-12-16 09:00 (sandbox-tty)`; }
    else if (cmd === "which") { out = args[0] ? (MAN_PAGES[args[0]] ? `/usr/bin/${args[0]}` : `${args[0]} not found`) : "Usage: which <cmd>"; }
    else if (cmd === "env") { out = Object.entries(s.env).map(([k, v]) => `${k}=${v}`).join("\n"); }
    else if (cmd === "export") { args.forEach(a => { const [k, ...r] = a.split("="); if (k && r.length) s.env[k] = r.join("="); }); }
    else if (cmd === "date") { out = new Date().toUTCString(); }
    else if (cmd === "cal") { out = "     December 2026\nSu Mo Tu We Th Fr Sa\n       1  2  3  4  5\n 6  7  8  9 10 11 12\n13 14 15 16 17 18 19"; }
    else if (cmd === "uptime") { out = " 09:14:00 up 2:14,  1 user,  load average: 0.14, 0.09, 0.06"; }
    else if (cmd === "uname") { out = args.includes("-a") ? "Linux pbrain 6.8.0-pbrain #1 SMP x86_64 GNU/Linux" : args.includes("-r") ? "6.8.0-pbrain" : args.includes("-m") ? "x86_64" : "Linux"; }
    else if (cmd === "df") {
      out = args.includes("-i")
        ? "Filesystem     Inodes IUsed IFree IUse% Mounted on\n/dev/pbrain0   4194304 48120 4146184   2% /"
        : "Filesystem      Size  Used Avail Use% Mounted on\n/dev/pbrain0     64G   12G   52G  19% /";
    }
    else if (cmd === "free") { out = "               total        used        free      shared  buff/cache   available\nMem:           7.8Gi       2.1Gi       3.4Gi       128Mi       2.3Gi       5.4Gi\nSwap:          2.0Gi          0B       2.0Gi"; }
    else if (cmd === "ps") {
      const long = args.some(a => a.includes("aux") || a.includes("-ef"));
      if (long) {
        out = "USER       PID %CPU %MEM    VSZ   RSS TTY      STAT START   TIME COMMAND\nroot         1  0.0  0.2 168920 11240 ?        Ss   07:00   0:02 /sbin/init\nstudent   1001  0.1  0.1  18200  5420 pts/0    Ss   09:00   0:00 /bin/bash\n"
          + s.jobs.map(j => `${(j.user || s.user).padEnd(8)} ${String(j.pid).padStart(5)}  ${j.cpu || "0.2"}  ${j.mem || "0.4"}  42180  9840 ?        S    09:01   0:00 ${j.cmd}`).join("\n");
      } else {
        out = "  PID TTY          TIME CMD\n 1001 pts/0    00:00:00 bash\n" + s.jobs.map(j => `${String(j.pid).padStart(5)} pts/0    00:00:00 ${j.cmd}`).join("\n");
      }
    }
    else if (cmd === "top") { out = "Tasks: " + (2 + s.jobs.length) + " total, 1 running, " + (1 + s.jobs.length) + " sleeping\n%Cpu(s): 4.2 us, 1.1 sy, 94.7 id\nMiB Mem : 7987.2 total, 3481.6 free, 2150.4 used, 2355.2 buff/cache\n  PID USER      PR  NI    VIRT   RES S  COMMAND\n 1001 student   20   0   18200  5420 S  bash\n" + s.jobs.map(j => `${String(j.pid).padStart(5)} ${(j.user || s.user).padEnd(8)}  20   0   42180  9840 S  ${j.cmd}`).join("\n"); }
    else if (cmd === "jobs") { out = s.jobs.length ? s.jobs.map((j, i) => `[${i + 1}]+  Running   ${j.pid}   ${j.cmd} &`).join("\n") : "(no background jobs)"; }
    else if (cmd === "kill") {
      const pid = parseInt(args.find(a => /^\d+$/.test(a)) || "0", 10);
      const sig = args.find(a => a.startsWith("-")) || "-15";
      if (!pid) { err = "Usage: kill [-9|-15] <pid>"; code = 1; }
      else {
        const before = s.jobs.length;
        s.jobs = s.jobs.filter(j => j.pid !== pid);
        out = before !== s.jobs.length ? `Sent signal ${sig} to PID ${pid} (stopped)` : `Sent signal ${sig} to PID ${pid} (simulated)`;
      }
    }
    else if (cmd === "history") { out = s.history.map((c, i) => `  ${String(i + 1).padStart(3)}  ${c}`).join("\n"); }
    else if (cmd === "clear") { s.log = []; return { out: "", err: "", code: 0, cleared: true }; }
    else if (cmd === "help") { out = "Commands (" + ALL_COMMANDS.length + " available): pwd, ls [-la], cd, tree, mkdir [-p], touch, cp [-r], mv, rm [-rf], rmdir, cat [-n], head, tail, wc [-lwc], echo, printf, grep [-invc], awk, sed, cut, sort [-rn], uniq [-c], tr, diff [-u], tee [-a], find [-name], locate, stat, file, ln, chmod, chown, tar, ps [aux], top, jobs, kill, df [-hi], free [-h], du, uname, uptime, id, groups, useradd, systemctl, journalctl, crontab, apt, dmesg, ip, ss, ping, dig, curl, ufw, git, bash, read, env, export, which, man, history, clear. Supports |, >, >>, &&, ||, ;."; }
    else if (cmd === "man") { out = MAN_PAGES[args[0]] || `No manual entry for ${args[0] || "(none)"}`; }
    else if (cmd === "echo" || cmd === "printf") { out = args.filter(a => a !== "-n").join(" ").replace(/\\n/g, "\n"); }
    else if (cmd === "read") {
      const varName = args[0] || "REPLY";
      if (stdinText !== null) {
        s.env[varName] = String(stdinText).split("\n")[0];
      } else {
        return { out: "", err: "", code: 0, promptVar: varName };
      }
    }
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
      else if (node.type === "file") out = longFmt ? `-${node.permissions} 1 ${node.owner} ${node.owner} ${String((node.content || "").length).padStart(5)} ${node.name}` : node.name;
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
        if (!par || par.type !== "dir") { err = `touch: cannot touch '${t}': No such directory`; code = 1; }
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
        if (!tp.length || (tp.length === 2 && tp[0] === "home" && tp[1] === "student")) { err = "Safety Guard: blocked destructive removal of / or home directory."; code = 1; return; }
        const par = getNode(s, tp.slice(0, -1)), nm = tp[tp.length - 1], node = par?.children?.[nm];
        if (!node) { if (!force) { err = `${cmd}: cannot remove '${t}': No such file or directory`; code = 1; } }
        else if (cmd === "rmdir" && (node.type !== "dir" || Object.keys(node.children).length)) { err = `rmdir: failed to remove '${t}': Directory not empty`; code = 1; }
        else if (node.type === "dir" && !rec && cmd === "rm") { err = `rm: cannot remove '${t}': Is a directory (use -r)`; code = 1; }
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
      if (!pos.length) { err = "Usage: grep [-invc] <pattern> [file]"; code = 1; }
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
    } else if (cmd === "awk") {
      let delim = null;
      const fIdx = args.indexOf("-F");
      if (fIdx >= 0 && args[fIdx + 1]) delim = args[fIdx + 1];
      const pos = args.filter((a, i) => a !== "-F" && (fIdx < 0 || i !== fIdx + 1));
      const prog = pos[0] || "{print $0}";
      let text = stdinText;
      if (pos[1]) {
        const n = getNode(s, resolveParts(s, pos[1]));
        if (!n || n.type !== "file") { err = `awk: ${pos[1]}: No such file`; code = 1; return finalize(); }
        text = n.content;
      } else if (text === null) { err = "awk: provide file or pipe input"; code = 1; return finalize(); }
      const printM = prog.match(/\{?\s*print\s+([^}]+)\}?/);
      const fields = printM ? printM[1].split(",").map(x => x.trim()) : ["$0"];
      const lines = (text || "").split("\n").filter(Boolean);
      out = lines.map(line => {
        const cols = delim ? line.split(delim) : line.trim().split(/\s+/);
        return fields.map(f => {
          if (f === "$0") return line;
          if (f === "$NF") return cols[cols.length - 1] || "";
          const m = f.match(/^\$(\d+)$/);
          return m ? (cols[Number(m[1]) - 1] || "") : f.replace(/^["']|["']$/g, "");
        }).join(" ");
      }).join("\n");
    } else if (cmd === "sed") {
      const expr = args.find(a => !a.startsWith("-")) || "";
      const fileArg = args.filter(a => !a.startsWith("-"))[1];
      let text = stdinText;
      if (fileArg) {
        const n = getNode(s, resolveParts(s, fileArg));
        if (!n || n.type !== "file") { err = `sed: ${fileArg}: No such file`; code = 1; return finalize(); }
        text = n.content;
      } else if (text === null) { err = "sed: provide file or pipe input"; code = 1; return finalize(); }
      const subM = expr.match(/^s(.)(.*?)\1(.*?)\1([gi]*)$/);
      if (subM) {
        const rx = new RegExp(subM[2], subM[4].includes("i") ? "gi" : subM[4].includes("g") ? "g" : "");
        out = (text || "").split("\n").map(l => l.replace(rx, subM[3])).join("\n").trimEnd();
      } else {
        out = (text || "").trimEnd();
      }
    } else if (cmd === "cut") {
      const dIdx = args.indexOf("-d"), fIdx = args.indexOf("-f");
      const delim = dIdx >= 0 ? (args[dIdx + 1] || " ") : "\t";
      const fld = parseInt(fIdx >= 0 ? (args[fIdx + 1] || "1") : "1", 10);
      const fa = args.find((a, i) => !a.startsWith("-") && (dIdx < 0 || i !== dIdx + 1) && (fIdx < 0 || i !== fIdx + 1));
      let text = stdinText;
      if (fa) { const n = getNode(s, resolveParts(s, fa)); if (!n || n.type !== "file") { err = `cut: ${fa}: No such file`; code = 1; return finalize(); } text = n.content; }
      out = (text || "").split("\n").filter(Boolean).map(l => l.split(delim)[fld - 1] || "").join("\n");
    } else if (cmd === "sort" || cmd === "uniq" || cmd === "tr" || cmd === "tee") {
      if (cmd === "tee") {
        const append = args.includes("-a"), tgt = args.find(a => !a.startsWith("-"));
        const text = stdinText || "";
        if (tgt) {
          const tp = resolveParts(s, tgt), nm = tp[tp.length - 1], par = getNode(s, tp.slice(0, -1));
          if (par && par.type === "dir") {
            const ex = par.children[nm];
            par.children[nm] = { type: "file", name: nm, permissions: ex?.permissions || "rw-r--r--", owner: s.user, content: (append && ex ? ex.content : "") + text };
          }
        }
        out = text.trimEnd();
      } else if (cmd === "tr") {
        const s1 = args[0] || "", s2 = args[1] || "";
        out = (stdinText || "").split("").map(ch => { const idx = s1.indexOf(ch); return idx >= 0 ? (s2[idx] ?? s2[s2.length - 1] ?? "") : ch; }).join("").trimEnd();
      } else {
        const rev = args.includes("-r"), num = args.includes("-n"), cnt = args.includes("-c");
        const fa = args.find(a => !a.startsWith("-"));
        let text = stdinText;
        if (fa) { const n = getNode(s, resolveParts(s, fa)); if (!n || n.type !== "file") { err = `${cmd}: ${fa}: No such file`; code = 1; return finalize(); } text = n.content; }
        const lines = (text || "").split("\n").filter(Boolean);
        if (cmd === "sort") {
          const sorted = [...lines].sort((a, b) => num ? (parseFloat(a) - parseFloat(b)) : a.localeCompare(b));
          out = (rev ? sorted.reverse() : sorted).join("\n");
        } else if (cnt) {
          const grouped = [];
          lines.forEach(l => {
            if (grouped.length && grouped[grouped.length - 1].l === l) grouped[grouped.length - 1].c++;
            else grouped.push({ l, c: 1 });
          });
          out = grouped.map(g => `${String(g.c).padStart(7)} ${g.l}`).join("\n");
        } else {
          out = lines.filter((l, i) => i === 0 || l !== lines[i - 1]).join("\n");
        }
      }
    } else if (cmd === "diff") {
      const pos = args.filter(a => !a.startsWith("-"));
      if (pos.length < 2) { err = "Usage: diff [-u] <file1> <file2>"; code = 2; }
      else {
        const n1 = getNode(s, resolveParts(s, pos[0])), n2 = getNode(s, resolveParts(s, pos[1]));
        if (!n1 || !n2 || n1.type !== "file" || n2.type !== "file") { err = "diff: file not found"; code = 2; }
        else if (n1.content === n2.content) { out = "(files are identical)"; }
        else {
          const a = n1.content.split("\n"), b = n2.content.split("\n"), max = Math.max(a.length, b.length);
          const diffs = [`--- ${pos[0]}`, `+++ ${pos[1]}`];
          for (let i = 0; i < max; i++) {
            if (a[i] !== b[i]) {
              if (a[i] !== undefined) diffs.push(`-${a[i]}`);
              if (b[i] !== undefined) diffs.push(`+${b[i]}`);
            }
          }
          out = diffs.join("\n");
        }
      }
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
    } else if (cmd === "stat" || cmd === "file") {
      const tgt = args.find(a => !a.startsWith("-"));
      const n = tgt ? getNode(s, resolveParts(s, tgt)) : null;
      if (!n) { err = `${cmd}: cannot stat '${tgt || ""}': No such file`; code = 1; }
      else if (cmd === "file") {
        out = n.type === "dir" ? `${tgt}: directory`
          : tgt.endsWith(".sh") ? `${tgt}: Bourne-Again shell script, ASCII text`
          : tgt.endsWith(".c") ? `${tgt}: C source, ASCII text`
          : tgt.endsWith(".json") ? `${tgt}: JSON text data`
          : `${tgt}: ASCII text`;
      } else {
        const sz = n.type === "dir" ? 4096 : (n.content || "").length;
        const inode = 102400 + Math.abs(tgt.split("").reduce((a, c) => a + c.charCodeAt(0), 0));
        out = `  File: ${tgt}\n  Size: ${sz}\t\tBlocks: 8          IO Block: 4096   ${n.type === "dir" ? "directory" : "regular file"}\nInode: ${inode}\tLinks: 1\nAccess: (${permToOctal(n.permissions)}/${n.type === "dir" ? "d" : "-"}${n.permissions})  Uid: ( 1000/${n.owner})   Gid: ( 1000/${n.owner})`;
      }
    } else if (cmd === "ln") {
      const pos = args.filter(a => !a.startsWith("-"));
      if (pos.length < 2) { err = "Usage: ln [-s] <target> <link>"; code = 1; }
      else {
        const sn = getNode(s, resolveParts(s, pos[0]));
        const lp = resolveParts(s, pos[1]), par = getNode(s, lp.slice(0, -1)), nm = lp[lp.length - 1];
        if (!sn || !par || par.type !== "dir") { err = "ln: target or directory not found"; code = 1; }
        else { par.children[nm] = cloneNode(sn); par.children[nm].name = nm; out = `Created link '${pos[1]}' -> '${pos[0]}'`; }
      }
    } else if (cmd === "chmod" || cmd === "chown") {
      if (args.length < 2) { err = `Usage: ${cmd} <val> <file>`; code = 1; }
      else {
        const n = getNode(s, resolveParts(s, args[1]));
        if (!n) { err = `${cmd}: ${args[1]}: No such file`; code = 1; }
        else if (cmd === "chmod") {
          const modeMap = { "755": "rwxr-xr-x", "+x": "rwxr-xr-x", "u+x": "rwxr-xr-x", "644": "rw-r--r--", "700": "rwx------", "600": "rw-------", "-x": "rw-r--r--", "4755": "rwsr-xr-x" };
          n.permissions = modeMap[args[0]] || n.permissions;
          out = `mode of '${args[1]}' changed to ${args[0]} (${n.permissions})`;
        } else { n.owner = args[0]; out = `owner of '${args[1]}' set to ${args[0]}`; }
      }
    } else if (cmd === "tar") {
      const f = args[0] || "";
      if (f.includes("c") && args.length >= 3) {
        const archPath = resolveParts(s, args[1]), srcPath = resolveParts(s, args[2]);
        const par = getNode(s, archPath.slice(0, -1)), nm = archPath[archPath.length - 1], src = getNode(s, srcPath);
        if (!par || par.type !== "dir" || !src) { err = "tar: invalid source or destination path"; code = 2; }
        else {
          const all = []; collectPaths(src, args[2], all);
          par.children[nm] = { type: "file", name: nm, permissions: "rw-r--r--", owner: s.user, content: `# Simulated tar.gz manifest (${all.length} entries)\n` + all.map(x => x.path).join("\n") };
          out = `Archived ${all.length} entries into ${args[1]} (simulated .tar.gz)`;
        }
      } else if (f.includes("t") && args[1]) {
        const an = getNode(s, resolveParts(s, args[1]));
        if (!an || an.type !== "file") { err = `tar: ${args[1]}: Archive not found`; code = 2; }
        else out = an.content;
      } else {
        out = "Usage: tar -czf <archive.tar.gz> <source_dir> | tar -tf <archive.tar.gz>";
      }
    } else if (cmd === "du") {
      const p = args.find(a => !a.startsWith("-"));
      const n = getNode(s, p ? resolveParts(s, p) : s.cwd);
      out = n ? `16K\t${p || "."}` : "du: path not found";
    } else if (cmd === "useradd") {
      const u = args.find(a => !a.startsWith("-"));
      if (!u) { err = "Usage: useradd <username>"; code = 1; }
      else {
        const pw = getNode(s, ["etc", "passwd"]);
        if (pw && !pw.content.includes(`${u}:`)) {
          pw.content += `${u}:x:${1001 + pw.content.split("\n").length}:${1001}::/home/${u}:/bin/bash\n`;
        }
        out = `Simulated user '${u}' added to /etc/passwd`;
      }
    } else if (cmd === "systemctl") {
      const sub = args[0] || "list-units", svcName = (args[1] || "").replace(/\.service$/, "");
      if (sub === "list-units") {
        out = Object.entries(s.services).map(([k, v]) => `${(k + ".service").padEnd(20)} loaded ${v.active.padEnd(18)} ${v.desc}`).join("\n");
      } else if (!svcName || !s.services[svcName]) {
        err = `Unit ${svcName || "(missing)"}.service could not be found. Available: ${Object.keys(s.services).join(", ")}`; code = 4;
      } else {
        const svc = s.services[svcName];
        if (sub === "stop") { svc.active = "inactive (dead)"; out = `Stopped ${svcName}.service`; }
        else if (sub === "start" || sub === "restart") { svc.active = "active (running)"; out = `Started ${svcName}.service (PID ${svc.pid})`; }
        else {
          out = `● ${svcName}.service - ${svc.desc}\n     Loaded: loaded (/lib/systemd/system/${svcName}.service; ${svc.enabled})\n     Active: ${svc.active}\n   Main PID: ${svc.pid} (${svcName})\n     Memory: ${svc.mem}\n     CGroup: /system.slice/${svcName}.service`;
        }
      }
    } else if (cmd === "journalctl") {
      const uIdx = args.indexOf("-u"), unit = uIdx >= 0 ? args[uIdx + 1] : "";
      const errOnly = args.includes("-p") && args[args.indexOf("-p") + 1] === "err";
      const logs = [
        { u: "nginx", lvl: "INFO", msg: "Dec 16 09:00:02 pbrain nginx[1008]: Server ready on :80 and :443" },
        { u: "nginx", lvl: "ERR", msg: "Dec 16 09:04:05 pbrain nginx[1008]: [error] upstream auth-service timed out (110)" },
        { u: "postgresql", lvl: "INFO", msg: "Dec 16 09:00:05 pbrain postgres[1015]: database system is ready to accept connections" },
        { u: "ssh", lvl: "ERR", msg: "Dec 16 09:04:11 pbrain sshd[844]: Failed password for invalid user admin from 192.168.1.44" },
        { u: "cron", lvl: "INFO", msg: "Dec 16 09:05:00 pbrain cron[642]: (student) CMD (backup.sh)" }
      ];
      out = logs.filter(x => (!unit || x.u === unit) && (!errOnly || x.lvl === "ERR")).map(x => x.msg).join("\n") || "-- No entries --";
    } else if (cmd === "crontab") {
      const cnode = getNode(s, ["etc", "crontab"]);
      if (args.includes("-l")) out = cnode ? cnode.content.trim() : "(no crontab)";
      else out = "Usage: crontab -l (view simulated scheduled tasks)";
    } else if (cmd === "apt" || cmd === "dpkg") {
      const sub = args[0] || "list";
      if (sub === "list") out = Object.entries(s.packages).map(([k, v]) => `${k}/noble,now ${v} amd64 [installed]`).join("\n");
      else if (sub === "search" || sub === "show") {
        const q = (args[1] || "").toLowerCase();
        const found = Object.entries(s.packages).filter(([k]) => !q || k.includes(q));
        out = found.length ? found.map(([k, v]) => `Package: ${k}\nVersion: ${v}\nStatus: installed (sandbox)`).join("\n---\n") : `No package matching '${q}'`;
      } else out = `Simulated apt ${sub}: all sandbox packages up to date.`;
    } else if (cmd === "dmesg") {
      out = "[    0.000000] Linux version 6.8.0-pbrain (gcc 14.1.0)\n[    0.412190] ext4: mounted root filesystem cleanly\n[    1.084220] systemd[1]: Reached target Multi-User System";
    } else if (cmd === "ip") {
      const sub = args[0] || "a";
      if (sub.startsWith("r")) out = "default via 10.0.2.1 dev eth0 proto static\n10.0.2.0/24 dev eth0 proto kernel scope link src 10.0.2.15";
      else out = "1: lo: <LOOPBACK,UP,LOWER_UP> mtu 65536 state UNKNOWN\n    inet 127.0.0.1/8 scope host lo\n2: eth0: <BROADCAST,MULTICAST,UP,LOWER_UP> mtu 1500 state UP\n    inet 10.0.2.15/24 brd 10.0.2.255 scope global eth0";
    } else if (cmd === "ss") {
      out = "Netid  State   Recv-Q  Send-Q  Local Address:Port   Peer Address:Port  Process\ntcp    LISTEN  0       128     0.0.0.0:22           0.0.0.0:*          users:((\"sshd\",pid=812,fd=3))\ntcp    LISTEN  0       511     0.0.0.0:80           0.0.0.0:*          users:((\"nginx\",pid=1008,fd=6))\ntcp    LISTEN  0       244     127.0.0.1:5432       0.0.0.0:*          users:((\"postgres\",pid=1015,fd=5))";
    } else if (cmd === "ping") {
      const tgt = args.find(a => !a.startsWith("-") && !/^\d+$/.test(a)) || "localhost";
      out = `PING ${tgt} (127.0.0.1) 56(84) bytes of data. (Simulated)\n64 bytes from ${tgt} (127.0.0.1): icmp_seq=1 ttl=64 time=0.042 ms\n64 bytes from ${tgt} (127.0.0.1): icmp_seq=2 ttl=64 time=0.039 ms\n--- ${tgt} ping statistics ---\n2 packets transmitted, 2 received, 0% packet loss`;
    } else if (cmd === "dig") {
      const tgt = args.find(a => !a.startsWith("-")) || "localhost";
      out = `;; ANSWER SECTION (Simulated):\n${tgt}.\t\t60\tIN\tA\t127.0.0.1`;
    } else if (cmd === "curl") {
      const url = args.find(a => !a.startsWith("-")) || "http://localhost:8080/health";
      out = args.includes("-I")
        ? `HTTP/1.1 200 OK\nServer: nginx/1.24.0 (PBrain Sandbox)\nContent-Type: application/json\nX-Target: ${url}`
        : `{"status":"healthy","service":"pbrain-api","sandbox":true}`;
    } else if (cmd === "ufw") {
      out = "Status: active (Simulated)\n\n     To                         Action      From\n     --                         ------      ----\n[ 1] 22/tcp                     ALLOW IN    Anywhere\n[ 2] 80,443/tcp                 ALLOW IN    Anywhere";
    } else if (cmd === "git") {
      const sub = args[0] || "status", g = s.gitRepo;
      if (sub === "status") {
        out = `On branch ${g.branch}\n${g.staged.length ? `Changes to be committed:\n  modified: ${g.staged.join(", ")}\n` : "nothing to commit, working tree clean (simulated ~/projects repo)"}`;
      } else if (sub === "log") {
        out = g.commits.map(c => `${c.sha} ${c.msg}`).join("\n");
      } else if (sub === "branch") {
        out = g.branches.map(b => `${b === g.branch ? "* " : "  "}${b}`).join("\n");
      } else if (sub === "switch" || sub === "checkout") {
        const create = args.includes("-c") || args.includes("-b");
        const br = args.filter(a => !a.startsWith("-"))[1];
        if (!br) { err = "Usage: git switch [-c] <branch>"; code = 1; }
        else if (create) { if (!g.branches.includes(br)) g.branches.push(br); g.branch = br; out = `Switched to a new branch '${br}'`; }
        else if (g.branches.includes(br)) { g.branch = br; out = `Switched to branch '${br}'`; }
        else { err = `error: pathspec '${br}' did not match any branch`; code = 1; }
      } else if (sub === "add") {
        const tgt = args[1] || ".";
        if (!g.staged.includes(tgt)) g.staged.push(tgt);
        out = `Staged '${tgt}' into index`;
      } else if (sub === "commit") {
        const mIdx = args.indexOf("-m");
        const msg = mIdx >= 0 ? (args[mIdx + 1] || "update") : "commit update";
        const sha = Math.random().toString(16).slice(2, 9);
        g.commits.unshift({ sha, msg });
        g.staged = [];
        out = `[${g.branch} ${sha}] ${msg}`;
      } else if (sub === "diff") {
        out = "diff --git a/deploy.sh b/deploy.sh\n--- a/deploy.sh\n+++ b/deploy.sh\n@@ -1,2 +1,3 @@\n #!/bin/bash\n+echo \"Deploying pbrain-api to staging...\"";
      } else {
        out = `Simulated git ${sub}: working cleanly on branch '${g.branch}'.`;
      }
    } else if (cmd === "bash" || cmd === "sh" || rawCmd.startsWith("./") || rawCmd.startsWith("~/") || rawCmd.startsWith("/")) {
      const targetScript = (cmd === "bash" || cmd === "sh") ? args[0] : rawCmd;
      const scriptArgs = (cmd === "bash" || cmd === "sh") ? args.slice(1) : args;
      if (!targetScript) { out = "PBrain Simulated Bash 5.2 (pass a script e.g. bash ~/projects/backup.sh)"; }
      else {
        const sn = getNode(s, resolveParts(s, targetScript));
        if (!sn || sn.type !== "file") { err = `bash: ${targetScript}: No such file or directory`; code = 127; }
        else if (cmd !== "bash" && cmd !== "sh" && !sn.permissions.includes("x")) {
          err = `bash: ${targetScript}: Permission denied (hint: run 'chmod +x ${targetScript}' or 'bash ${targetScript}')`; code = 126;
        } else {
          const prevArgs = { "1": s.env["1"], "2": s.env["2"], "#": s.env["#"] };
          s.env["1"] = scriptArgs[0] || ""; s.env["2"] = scriptArgs[1] || ""; s.env["#"] = String(scriptArgs.length);
          const lines = sn.content.split("\n").map(l => l.trim()).filter(l => l && !l.startsWith("#"));
          const scriptOut = [];
          for (const sl of lines) {
            const r = runSingleStage(s, sl, stdinText);
            if (r.promptVar) { s.env[r.promptVar] = s.env[r.promptVar] || "PBrainLearner"; }
            if (r.out) scriptOut.push(r.out);
            if (r.err) { err = r.err; code = r.code; break; }
          }
          s.env["1"] = prevArgs["1"] || ""; s.env["2"] = prevArgs["2"] || ""; s.env["#"] = prevArgs["#"] || "0";
          out = scriptOut.join("\n");
        }
      }
    } else if (cmd === "true") { code = 0; }
    else if (cmd === "false") { code = 1; }
    else {
      err = `${cmd}: command not found (type 'help' or press Tab to autocomplete)`; code = 127;
    }

    return finalize();
  }

  function evaluateMissions(s, rawLine) {
    const check = (id, pred) => {
      if (!s.completedMissions.includes(id) && pred) { s.completedMissions.push(id); return id; }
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
      if (/\bawk\b/.test(rawLine) && /\|/.test(rawLine)) newly.push(check("mission_awk_errors", true));
      if (/\bsed\b/.test(rawLine)) newly.push(check("mission_sed_replace", true));
      if (/\bsort\b/.test(rawLine) && /\buniq\b/.test(rawLine)) newly.push(check("mission_pipeline_count", true));
      if (/\bstat\b/.test(rawLine)) newly.push(check("mission_stat_inode", true));
      if (/\b(bash|sh)\b/.test(rawLine) || /\.\//.test(rawLine)) newly.push(check("mission_bash_script", true));
      if (/\bps\b/.test(rawLine)) newly.push(check("mission_ps_aux", true));
      if (/\bfree\b/.test(rawLine) && /\bdf\b/.test(rawLine)) newly.push(check("mission_free_df", true));
      if (/\b(id|groups|useradd)\b/.test(rawLine) || /\/etc\/passwd/.test(rawLine)) newly.push(check("mission_user_groups", true));
      if (/\bsystemctl\b/.test(rawLine)) newly.push(check("mission_systemctl_status", true));
      if (/\bjournalctl\b/.test(rawLine)) newly.push(check("mission_journalctl_err", true));
      if (/\b(ip|ss|ping|dig)\b/.test(rawLine)) newly.push(check("mission_ip_ss", true));
      if (/\bcrontab\b/.test(rawLine)) newly.push(check("mission_crontab_list", true));
      if (/\btar\b/.test(rawLine) && /-.*c/.test(rawLine)) newly.push(check("mission_tar_backup", true));
      if (/\bgit\b/.test(rawLine)) newly.push(check("mission_git_workflow", true));
    }
    return newly.filter(Boolean);
  }

  function executeCommand(s, rawInput) {
    let line = String(rawInput || "").trim();
    if (!line) return { outputs: [], newlyCompleted: [] };

    if (s.pendingPrompt) {
      const varName = s.pendingPrompt.varName;
      s.env[varName] = line;
      s.log.push(`> ${line}`);
      s.log.push(`[read] Assigned ${varName}="${line}"`);
      s.pendingPrompt = null;
      return { outputs: [`Assigned ${varName}="${line}"`], newlyCompleted: [] };
    }

    const histM = line.match(/^!(\d+)$/);
    if (histM) {
      const idx = parseInt(histM[1], 10) - 1;
      if (s.history[idx]) line = s.history[idx];
    }

    if (s.history[s.history.length - 1] !== line) s.history.push(line);
    s.historyCursor = s.history.length;
    s.log.push(`${s.user}@${s.host}:${shortCwd(s)}$ ${line}`);
    s.lastExplain = explainCommand(line);

    const outputs = [];
    let bg = false;
    if (line.endsWith("&") && !line.endsWith("&&")) { bg = true; line = line.slice(0, -1).trim(); }
    if (bg) {
      const pid = s.nextPid++;
      s.jobs.push({ pid, cmd: line, user: s.user, cpu: "0.2", mem: "0.3" });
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
        if (stageRes.promptVar) {
          s.pendingPrompt = { varName: stageRes.promptVar };
          const msg = `Interactive input requested for $${stageRes.promptVar} — type value below and press Enter:`;
          s.log.push(msg); outputs.push(msg);
          return { outputs, newlyCompleted: [] };
        }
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
      appState.completedMissions = [...new Set([...(appState.completedMissions || []), ...s.completedMissions])];
      if (typeof saveAppState === "function") saveAppState();
      newly.forEach(id => {
        const m = MISSIONS.find(x => x.id === id);
        if (m) {
          if (typeof recordActivity === "function") recordActivity(`Completed Linux Mission #${m.number}: ${m.title}`);
          if (typeof PBrainProfile !== "undefined" && PBrainProfile.recordPracticeSolved) {
            PBrainProfile.recordPracticeSolved(`linux_${m.id}`, m.title, "bash");
          }
        }
      });
    }
    return { outputs, newlyCompleted: newly };
  }

  function getCompletions(s, currentInput) {
    const raw = String(currentInput || "");
    const parts = raw.split(/\s+/);
    const endsSpace = /\s$/.test(raw);
    const token = endsSpace ? "" : (parts[parts.length - 1] || "");
    if (parts.length <= 1 && !endsSpace) {
      return ALL_COMMANDS.filter(c => c.startsWith(token.toLowerCase())).slice(0, 8);
    }
    // Path completions from virtual FS
    const all = []; collectPaths(s.root, "/", all);
    const cwdPrefix = cwdString(s);
    const candidates = all.map(x => x.path.startsWith("/home/student") ? x.path.replace("/home/student", "~") : x.path);
    const curNode = getNode(s, s.cwd);
    const localNames = curNode && curNode.type === "dir" ? Object.keys(curNode.children) : [];
    const pool = [...new Set([...localNames, ...candidates])];
    return pool.filter(p => !token || p.toLowerCase().includes(token.toLowerCase())).slice(0, 8);
  }

  let session = createSession();
  let linuxDocsCache = null;
  let activeSubTab = "terminal"; // terminal | modules | docs
  let docFilter = "";
  let docCatFilter = "ALL";
  let missionCatFilter = "ALL";
  let missionLevelFilter = "ALL";
  let moduleSearch = "";
  let moduleLevelFilter = "ALL";
  let showExplain = true;
  let showScratchpad = false;
  let scratchpadCode = "#!/bin/bash\n# Practice multi-line Bash inside the safe sandbox or Judge0\necho \"Listing workspace files:\"\nls -1 ~/projects\n";
  let autocompleteHint = [];

  if (typeof appState !== "undefined" && Array.isArray(appState.completedMissions) && appState.completedMissions.length) {
    session.completedMissions = [...appState.completedMissions];
  }

  async function ensureDocs() {
    if (!linuxDocsCache && typeof PBrainDataLoader !== "undefined") {
      try { const d = await PBrainDataLoader.loadLinux(); linuxDocsCache = d.commands || []; } catch (_) {}
    }
  }

  function render() {
    const activeEl = typeof document !== "undefined" ? document.activeElement : null;
    const focusId = activeEl && activeEl.id ? activeEl.id : null;
    const focusSel = focusId && typeof activeEl.selectionStart === "number" ? activeEl.selectionStart : null;

    if (typeof appState !== "undefined" && Array.isArray(appState.completedMissions)) {
      session.completedMissions = [...new Set([...session.completedMissions, ...appState.completedMissions])];
    }

    const subEl = document.getElementById("linuxSubTabs");
    if (subEl) {
      subEl.innerHTML = [
        { id: "terminal", label: `Interactive Shell & ${MISSIONS.length} Missions` },
        { id: "modules", label: `15 Linux Modules Hub` },
        { id: "docs", label: `${linuxDocsCache ? linuxDocsCache.length : 70} Command Guides` }
      ].map(t => `<button class="chip ${activeSubTab === t.id ? "active" : ""}" data-testid="linux_tab_${t.id}" onclick="PBrainLinux.setSubTab('${t.id}')" type="button">${escapeHtml(t.label)}</button>`).join("");
    }

    const termPanel = document.getElementById("linuxTermPanel");
    const modsPanel = document.getElementById("linuxModulesPanel");
    const docsPanel = document.getElementById("linuxDocsPanel");
    if (termPanel) termPanel.style.display = activeSubTab === "terminal" ? "flex" : "none";
    if (modsPanel) modsPanel.style.display = activeSubTab === "modules" ? "flex" : "none";
    if (docsPanel) docsPanel.style.display = activeSubTab === "docs" ? "flex" : "none";

    if (activeSubTab === "terminal") {
      const logEl = document.getElementById("linuxTermLog");
      if (logEl) {
        logEl.textContent = session.log.join("\n");
        logEl.scrollTop = logEl.scrollHeight;
      }
      const pr = document.getElementById("linuxPromptPath");
      if (pr) {
        pr.textContent = session.pendingPrompt
          ? `stdin (${session.pendingPrompt.varName})>`
          : `${session.user}@${session.host}:${shortCwd(session)}$`;
      }
      const acHost = document.getElementById("linuxAutocompleteHost");
      if (acHost) {
        const histChips = session.history.slice(-4).reverse().map(h =>
          `<button class="chip" onclick="PBrainLinux.fillCommand('${escapeHtml(h.replace(/'/g, "\\'"))}')" type="button">↺ ${escapeHtml(h.slice(0, 32))}</button>`
        ).join("");
        const acChips = autocompleteHint.map(c =>
          `<button class="chip active" onclick="PBrainLinux.applyAutocomplete('${escapeHtml(c.replace(/'/g, "\\'"))}')" type="button">Tab: ${escapeHtml(c)}</button>`
        ).join("");
        acHost.innerHTML = (acChips || histChips)
          ? `<div class="linux-autocomplete-bar">${acChips}${histChips}</div>` : "";
      }

      const expHost = document.getElementById("linuxExplainHost");
      if (expHost) {
        const exp = session.lastExplain;
        if (exp && showExplain) {
          expHost.innerHTML = `
            <div class="linux-cmd-explain-box" data-testid="linux_cmd_explain">
              <div class="section-head">
                <strong>Step-by-Step Command Explanation</strong>
                <button class="chip" onclick="PBrainLinux.toggleExplain()" type="button">Hide Explanation</button>
              </div>
              <div class="linux-explain-steps">
                ${exp.steps.map(st => `<div class="linux-explain-step">
                  <span class="diff-badge">Stage ${st.stage}</span>
                  <code>${escapeHtml(st.raw)}</code>
                  <span>${escapeHtml(st.summary)}</span>
                </div>`).join("")}
              </div>
              ${exp.tips.length ? `<div class="section-sub" style="margin-top:4px;">${exp.tips.map(t => escapeHtml(t)).join(" ")}</div>` : ""}
            </div>`;
        } else if (exp) {
          expHost.innerHTML = `<div><button class="chip" onclick="PBrainLinux.toggleExplain()" type="button">Show Step-by-Step Explanation</button></div>`;
        } else {
          expHost.innerHTML = "";
        }
      }

      const spHost = document.getElementById("linuxScratchpadHost");
      if (spHost) {
        spHost.innerHTML = showScratchpad ? `
          <div class="linux-scratchpad-card">
            <div class="section-head">
              <div><strong>Bash Script Practice Scratchpad</strong><div class="section-sub">Save script into <code>~/projects/custom.sh</code> or execute via remote Bash 5.0 compiler</div></div>
              <button class="chip" onclick="PBrainLinux.toggleScratchpad()" type="button">Close</button>
            </div>
            <textarea id="linuxScratchTextarea" class="code-editor" style="min-height:140px;" spellcheck="false" oninput="PBrainLinux.onScratchInput(this.value)">${escapeHtml(scratchpadCode)}</textarea>
            <div style="display:flex;gap:8px;flex-wrap:wrap;">
              <button class="btn btn-primary" style="min-height:42px;" onclick="PBrainLinux.runScratchInSandbox()" type="button">▶ Save &amp; Run in Sandbox Shell</button>
              <button class="btn btn-outline" style="min-height:42px;" onclick="PBrainLinux.runScratchInCompiler()" type="button">☁ Execute in Remote Bash Compiler →</button>
            </div>
          </div>` : "";
      }

      const ml = document.getElementById("linuxMissionsList");
      if (ml) {
        const doneCnt = session.completedMissions.length;
        const pct = Math.round((doneCnt / MISSIONS.length) * 100);
        const cats = ["ALL", ...new Set(MISSIONS.map(m => m.category))];
        const lvls = ["ALL", "BEGINNER", "INTERMEDIATE", "ADVANCED", "EXPERT"];
        const filteredMissions = MISSIONS.filter(m =>
          (missionCatFilter === "ALL" || m.category === missionCatFilter) &&
          (missionLevelFilter === "ALL" || m.level === missionLevelFilter)
        );
        ml.innerHTML = `
          <div class="sample-box" style="display:flex;flex-direction:column;gap:8px;">
            <div class="section-head">
              <strong>Linux Missions Progress (${doneCnt} / ${MISSIONS.length} Completed)</strong>
              <span class="diff-badge done">${pct}%</span>
            </div>
            <div class="progress-track"><div class="progress-fill" style="width:${pct}%;background:#0284c7;"></div></div>
            <div class="chip-row">
              ${lvls.map(lv => `<button class="chip ${missionLevelFilter === lv ? "active" : ""}" onclick="PBrainLinux.setMissionLevel('${lv}')" type="button">${lv}</button>`).join("")}
            </div>
            <div class="h-scroll-chips">
              ${cats.map(c => `<button class="chip ${missionCatFilter === c ? "active" : ""}" onclick="PBrainLinux.setMissionCat('${escapeHtml(c)}')" type="button">${escapeHtml(c)}</button>`).join("")}
            </div>
          </div>
          ${filteredMissions.map(m => {
            const origIdx = MISSIONS.indexOf(m);
            const done = session.completedMissions.includes(m.id);
            return `<div class="dsa-list-item ${done ? "is-done" : ""}" data-testid="linux_mission_${escapeHtml(m.id)}" onclick="PBrainLinux.runMission(${origIdx})">
              <div>
                <div style="display:flex;gap:6px;align-items:center;flex-wrap:wrap;">
                  <strong style="font-size:0.84rem;">#${m.number} ${escapeHtml(m.title)}</strong>
                  <span class="diff-badge">${escapeHtml(m.level)}</span>
                  <span class="section-sub">${escapeHtml(m.category)}</span>
                </div>
                <div class="section-sub">${escapeHtml(m.desc)}</div>
              </div>
              <span class="diff-badge ${done ? "done" : ""}">${done ? "✓ Done" : escapeHtml(m.cmd)}</span>
            </div>`;
          }).join("")}`;
      }
    }

    if (activeSubTab === "modules" && modsPanel) {
      const q = moduleSearch.trim().toLowerCase();
      const filteredMods = LINUX_MODULES.filter(m => {
        const lvOk = moduleLevelFilter === "ALL" || m.level.toUpperCase() === moduleLevelFilter;
        const txt = `${m.title} ${m.desc} ${m.level}`.toLowerCase();
        return lvOk && (!q || txt.includes(q));
      });
      modsPanel.innerHTML = `
        <div class="linux-dash-hero">
          <div>
            <div class="section-title" style="color:#fff;">PBrain Linux Programming &amp; SysAdmin Dashboard</div>
            <div style="font-size:0.82rem;color:rgba(255,255,255,0.9);">15 Structured Modules • Beginner to Expert • Simulated CLI Sandbox + Remote POSIX C / Bash Compiler</div>
          </div>
          <div style="display:flex;gap:8px;flex-wrap:wrap;">
            <button class="btn btn-outline" style="background:rgba(255,255,255,0.16);color:#fff;border-color:rgba(255,255,255,0.35);" onclick="openTrackInLearn('linux', null, null, 'projects')" type="button">🚀 6 Practical Projects</button>
            <button class="btn btn-outline" style="background:rgba(255,255,255,0.16);color:#fff;border-color:rgba(255,255,255,0.35);" onclick="openCampusInterviewCategory('linux', 'all')" type="button">🎯 50 Interview MCQs</button>
          </div>
        </div>
        <div style="display:flex;gap:8px;flex-wrap:wrap;align-items:center;">
          <input id="linuxModuleSearchInput" class="search-input" style="flex:1;min-width:200px;" value="${escapeHtml(moduleSearch)}" oninput="PBrainLinux.filterModules(this.value)" placeholder="Search all 15 Linux modules (Bash, IPC, Git, Cron, Docker/cgroups...)" />
          <div class="chip-row">
            ${["ALL", "BEGINNER", "INTERMEDIATE", "ADVANCED", "EXPERT"].map(lv =>
              `<button class="chip ${moduleLevelFilter === lv ? "active" : ""}" onclick="PBrainLinux.setModuleLevel('${lv}')" type="button">${lv}</button>`
            ).join("")}
          </div>
        </div>
        <div class="linux-module-grid" data-testid="linux_15_modules_grid">
          ${filteredMods.map(m => `
            <article class="linux-module-card" data-testid="linux_mod_${escapeHtml(m.id)}">
              <div class="section-head">
                <div class="icon-header-left">
                  <div class="sq-icon-badge" style="background:${escapeHtml(m.color)}1f;color:${escapeHtml(m.color)};">${m.icon}</div>
                  <div>
                    <div style="font-weight:800;font-size:0.9rem;">${m.number}. ${escapeHtml(m.title)}</div>
                    <span class="diff-badge">${escapeHtml(m.level)}</span>
                  </div>
                </div>
              </div>
              <p class="section-sub" style="margin:0;line-height:1.45;">${escapeHtml(m.desc)}</p>
              <div style="display:flex;gap:6px;flex-wrap:wrap;margin-top:auto;padding-top:4px;">
                <button class="btn btn-primary" style="min-height:40px;" onclick="PBrainLinux.openModule('${escapeHtml(m.id)}')" type="button">Open Module →</button>
                <button class="btn btn-outline" style="min-height:40px;" onclick="PBrainLinux.tryDocCommand('${escapeHtml(m.sampleCmd.replace(/'/g, "\\'"))}')" type="button">▶ Try in Shell</button>
              </div>
            </article>`).join("")}
        </div>`;
    }

    if (activeSubTab === "docs" && docsPanel) {
      if (!linuxDocsCache) {
        docsPanel.innerHTML = `<div class="card">Loading Linux command guides...</div>`;
        ensureDocs().then(render);
      } else {
        const cats = ["ALL", ...new Set(linuxDocsCache.map(c => c.category).filter(Boolean))];
        const list = linuxDocsCache.filter(c =>
          (docCatFilter === "ALL" || c.category === docCatFilter) &&
          (!docFilter || (c.command + " " + c.summary + " " + (c.category || "")).toLowerCase().includes(docFilter.toLowerCase()))
        );
        window._pbrainLinuxFilteredDocs = list;
        docsPanel.innerHTML = `
          <div style="display:flex;flex-direction:column;gap:10px;">
            <input id="linuxDocSearchInput" class="search-input" value="${escapeHtml(docFilter)}" oninput="PBrainLinux.filterDocs(this.value)" placeholder="Filter ${linuxDocsCache.length} Linux commands (git, awk, ss, crontab, chmod...)" />
            <div class="h-scroll-chips">${cats.map(c => `<button class="chip ${docCatFilter === c ? "active" : ""}" onclick="PBrainLinux.setDocCat('${escapeHtml(c)}')" type="button">${escapeHtml(c)}</button>`).join("")}</div>
            <div class="grid-2">${list.map((c, idx) => `<div class="sample-box" style="display:flex;flex-direction:column;gap:6px;">
              <div class="section-head"><strong style="color:var(--blue);font-family:monospace;">${escapeHtml(c.command)}</strong><span class="diff-badge">${escapeHtml(c.category)}</span></div>
              <p class="section-sub" style="margin:2px 0;">${escapeHtml(c.summary)}</p>
              ${c.syntax ? `<pre class="code-pre" style="margin:0;">${escapeHtml(c.syntax)}</pre>` : ""}
              ${Array.isArray(c.options) && c.options.length ? `<div style="font-size:0.74rem;color:var(--text-secondary);"><strong>Flags:</strong> ${c.options.map(o => escapeHtml(typeof o === "string" ? o : (o.flag ? o.flag + ": " + o.meaning : JSON.stringify(o)))).join(" • ")}</div>` : ""}
              ${c.runnableExample ? `<pre class="code-pre" style="margin:0;">${escapeHtml(c.runnableExample)}</pre>` : ""}
              ${c.expectedOutput ? `<div class="result-box" style="padding:8px;font-size:0.74rem;"><strong>Expected:</strong><pre style="white-space:pre-wrap;margin-top:2px;">${escapeHtml(c.expectedOutput)}</pre></div>` : ""}
              <div style="display:flex;gap:6px;flex-wrap:wrap;">
                <button class="btn btn-outline" style="min-height:40px;" onclick="PBrainLinux.tryDocCommand('${escapeHtml((c.command || "").split(/[ /]/)[0].replace(/'/g, "\\'"))}')" type="button">🐚 Try in Sandbox</button>
                ${c.runnableExample ? `<button class="btn btn-primary" style="min-height:40px;" onclick="PBrainLinux.openDocCompiler(${idx})" type="button">☁ Run in Bash Compiler →</button>` : ""}
              </div>
            </div>`).join("")}</div>
          </div>`;
      }
    }

    if (focusId && typeof document !== "undefined") {
      const nextEl = document.getElementById(focusId);
      if (nextEl && typeof nextEl.focus === "function") {
        nextEl.focus();
        if (focusSel !== null && typeof nextEl.setSelectionRange === "function") {
          try { nextEl.setSelectionRange(focusSel, focusSel); } catch (_) {}
        }
      }
    }
  }

  return {
    LINUX_MODULES,
    MISSIONS,
    ALL_COMMANDS,
    createSession,
    executeCommand,
    explainCommand,
    getCompletions,
    execLine(cmd) {
      const res = executeCommand(session, cmd);
      return res.outputs.length ? res.outputs.join("\n") : (session.lastExit === 0 ? "(done)" : `Exit ${session.lastExit}`);
    },
    render,
    setSubTab(t) { activeSubTab = t; if (t === "docs") ensureDocs().then(render); else render(); },
    filterDocs(v) { docFilter = v; render(); },
    setDocCat(c) { docCatFilter = c || "ALL"; render(); },
    filterModules(v) { moduleSearch = v; render(); },
    setModuleLevel(lv) { moduleLevelFilter = lv || "ALL"; render(); },
    setMissionCat(c) { missionCatFilter = c || "ALL"; render(); },
    setMissionLevel(lv) { missionLevelFilter = lv || "ALL"; render(); },
    toggleExplain() { showExplain = !showExplain; render(); },
    toggleScratchpad() { showScratchpad = !showScratchpad; render(); },
    onScratchInput(v) { scratchpadCode = v; },
    runScratchInSandbox() {
      const pNode = getNode(session, ["home", "student", "projects"]);
      if (pNode && pNode.type === "dir") {
        pNode.children["custom.sh"] = { type: "file", name: "custom.sh", permissions: "rwxr-xr-x", owner: session.user, content: scratchpadCode };
      }
      executeCommand(session, "bash ~/projects/custom.sh");
      render();
    },
    runScratchInCompiler() {
      if (typeof openCompilerWithCode === "function") {
        openCompilerWithCode("bash", scratchpadCode, "");
      }
    },
    openModule(modId) {
      if (typeof openLinuxModule === "function") {
        openLinuxModule(modId);
        return;
      }
      const mod = LINUX_MODULES.find(m => m.id === modId);
      if (!mod) return;
      if (mod.action === "projects") { if (typeof openTrackInLearn === "function") openTrackInLearn("linux", null, null, "projects"); }
      else if (mod.action === "interviews") { if (typeof openCampusInterviewCategory === "function") openCampusInterviewCategory("linux", "all"); }
      else if (mod.action === "missions") { activeSubTab = "terminal"; render(); }
      else if (typeof openTrackInLearn === "function") { openTrackInLearn("linux", null, null, "lessons"); }
    },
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
      if (m) { activeSubTab = "terminal"; executeCommand(session, m.cmd); render(); }
    },
    handleKeyDown(ev) {
      const el = document.getElementById("linuxTermInput");
      if (!el || !ev) return;
      if (ev.key === "Enter") {
        ev.preventDefault();
        this.runInput();
      } else if (ev.key === "ArrowUp") {
        if (!session.history.length) return;
        ev.preventDefault();
        session.historyCursor = Math.max(0, session.historyCursor - 1);
        el.value = session.history[session.historyCursor] || "";
      } else if (ev.key === "ArrowDown") {
        if (!session.history.length) return;
        ev.preventDefault();
        session.historyCursor = Math.min(session.history.length, session.historyCursor + 1);
        el.value = session.history[session.historyCursor] || "";
      } else if (ev.key === "Tab") {
        ev.preventDefault();
        const matches = getCompletions(session, el.value);
        autocompleteHint = matches;
        if (matches.length === 1) {
          this.applyAutocomplete(matches[0], false);
        } else {
          render();
        }
      }
    },
    onTermInput(val) {
      autocompleteHint = val ? getCompletions(session, val).slice(0, 5) : [];
      const acHost = document.getElementById("linuxAutocompleteHost");
      if (acHost && autocompleteHint.length) {
        acHost.innerHTML = `<div class="linux-autocomplete-bar">${autocompleteHint.map(c =>
          `<button class="chip" onclick="PBrainLinux.applyAutocomplete('${escapeHtml(c.replace(/'/g, "\\'"))}')" type="button">Tab: ${escapeHtml(c)}</button>`
        ).join("")}</div>`;
      }
    },
    applyAutocomplete(val, reRender = true) {
      const el = document.getElementById("linuxTermInput");
      if (!el) return;
      const parts = el.value.split(/\s+/);
      if (/\s$/.test(el.value)) el.value = el.value + val;
      else { parts[parts.length - 1] = val; el.value = parts.join(" ") + (ALL_COMMANDS.includes(val) ? " " : ""); }
      autocompleteHint = [];
      el.focus();
      if (reRender) render();
    },
    fillCommand(cmd) {
      const el = document.getElementById("linuxTermInput");
      if (el) { el.value = cmd; el.focus(); }
    },
    runInput() {
      const el = document.getElementById("linuxTermInput");
      if (!el) return;
      const val = el.value; el.value = "";
      autocompleteHint = [];
      executeCommand(session, val);
      render();
    },
    runQuick(cmd) { executeCommand(session, cmd); render(); },
    reset() { session = createSession(); autocompleteHint = []; render(); }
  };
})();

if (typeof module !== "undefined" && module.exports) {
  module.exports = PBrainLinux;
}
