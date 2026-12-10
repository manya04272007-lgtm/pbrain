package com.example.data

import com.example.model.LinuxCommandEntry
import com.example.model.LinuxCommandOption

object LinuxCommandsData {
  private fun cmd(
    id: String,
    command: String,
    category: String,
    summary: String,
    syntax: String,
    options: List<Pair<String, String>>,
    example: String,
    expectedOutput: String,
    stdin: String = ""
  ) = LinuxCommandEntry(
    id = id,
    command = command,
    category = category,
    summary = summary,
    syntax = syntax,
    options = options.map { LinuxCommandOption(it.first, it.second) },
    runnableExample = example,
    sampleStdin = stdin,
    expectedOutput = expectedOutput
  )

  val categories: List<String> = listOf(
    "All",
    "Navigation & Files",
    "Permissions & Archives",
    "Text Processing",
    "Processes & Users",
    "System & Storage",
    "Networking & Security",
    "Shell Programming"
  )

  val commands: List<LinuxCommandEntry> = listOf(
    cmd(
      "cmd_pwd", "pwd", "Navigation & Files",
      "Prints the full absolute path of the current working directory (`-P` resolves symlinks).",
      "pwd [-L | -P]",
      listOf("-L" to "Print logical path including symlink names", "-P" to "Print physical resolved directory path"),
      "#!/usr/bin/env bash\necho \"Logical : \$(pwd -L)\"\necho \"Physical: \$(pwd -P)\"",
      "Logical : /...\nPhysical: /..."
    ),
    cmd(
      "cmd_ls", "ls", "Navigation & Files",
      "Lists directory contents, permissions, inode numbers, human sizes, and modification timestamps.",
      "ls [OPTIONS] [PATH]",
      listOf("-la" to "Long listing including hidden `.` dotfiles", "-lh" to "Human-readable sizes (`K`, `M`, `G`)", "-ltr" to "Sort newest modified files at bottom"),
      "#!/usr/bin/env bash\nls -la /etc/hosts /etc/passwd",
      "-rw-r--r-- ... /etc/hosts\n-rw-r--r-- ... /etc/passwd"
    ),
    cmd(
      "cmd_cd", "cd", "Navigation & Files",
      "Shell builtin changing the current working directory (`cd -` jumps back to prior directory).",
      "cd [DIR | - | ~]",
      listOf("-" to "Toggle back to `\$OLDPWD` previous directory", "~" to "Return to user `\$HOME` directory"),
      "#!/usr/bin/env bash\ncd /tmp && pwd\ncd - >/dev/null && pwd",
      "/tmp\n/..."
    ),
    cmd(
      "cmd_mkdir", "mkdir", "Navigation & Files",
      "Creates directories safely, including missing parent directories with `-p`.",
      "mkdir [-p] [-m MODE] DIR...",
      listOf("-p" to "Create parent directories recursively and succeed if already exists", "-m 750" to "Set octal mode on created directory"),
      "#!/usr/bin/env bash\ntmp=\"\$(mktemp -d)\"; trap 'rm -rf \"\$tmp\"' EXIT\nmkdir -p \"\$tmp/app/config/prod\"\nls -ld \"\$tmp/app/config/prod\"",
      "drwxr-xr-x ... /tmp/.../app/config/prod"
    ),
    cmd(
      "cmd_touch", "touch", "Navigation & Files",
      "Creates empty files or updates access/modification timestamps without altering content.",
      "touch [-c] [-t STAMP] FILE...",
      listOf("-c" to "Do not create file if it does not exist", "-d STR" to "Set timestamp to human-readable date string"),
      "#!/usr/bin/env bash\ntmp=\"\$(mktemp -d)\"; trap 'rm -rf \"\$tmp\"' EXIT\ntouch \"\$tmp/marker.ok\" && ls -l \"\$tmp/marker.ok\"",
      "-rw-r--r-- ... 0 ... marker.ok"
    ),
    cmd(
      "cmd_cp", "cp", "Navigation & Files",
      "Copies files and directories (`-a` preserves symlinks, timestamps, and permissions recursively).",
      "cp [-a | -r | -i | -n] SRC... DST",
      listOf("-a" to "Archive mode preserving permissions, links, timestamps", "-n" to "Do not overwrite existing files"),
      "#!/usr/bin/env bash\ntmp=\"\$(mktemp -d)\"; trap 'rm -rf \"\$tmp\"' EXIT\necho \"v1\" > \"\$tmp/a.txt\"\ncp -a \"\$tmp/a.txt\" \"\$tmp/b.txt\"\ncat \"\$tmp/b.txt\"",
      "v1"
    ),
    cmd(
      "cmd_mv", "mv", "Navigation & Files",
      "Moves or renames files and directories atomically within the same filesystem.",
      "mv [-n | -i | -v] SRC DST",
      listOf("-n" to "Never overwrite an existing target", "-v" to "Explain each move action"),
      "#!/usr/bin/env bash\ntmp=\"\$(mktemp -d)\"; trap 'rm -rf \"\$tmp\"' EXIT\necho \"draft\" > \"\$tmp/old.txt\"\nmv -n \"\$tmp/old.txt\" \"\$tmp/final.txt\"\nls -1 \"\$tmp\"",
      "final.txt"
    ),
    cmd(
      "cmd_rm", "rm", "Navigation & Files",
      "Unlinks files and recursively deletes directory trees (`-r`) permanently.",
      "rm [-f | -i | -r] FILE...",
      listOf("-r" to "Remove directories and contents recursively", "-f" to "Ignore nonexistent files and skip prompts"),
      "#!/usr/bin/env bash\ntmp=\"\$(mktemp -d)\"\ntouch \"\$tmp/junk.log\"\nrm -rf \"\$tmp\"\necho \"Cleaned cleanly: exit=\$?\"",
      "Cleaned cleanly: exit=0"
    ),
    cmd(
      "cmd_cat", "cat / tac", "Navigation & Files",
      "Concatenates and prints files (`-n` adds line numbers; `tac` prints lines in reverse).",
      "cat [-n | -A] FILE...",
      listOf("-n" to "Number all output lines", "-A" to "Reveal hidden tabs (`^I`) and line endings (`\$`)"),
      "#!/usr/bin/env bash\nprintf 'alpha\\nbeta\\ngamma\\n' | cat -n",
      "     1\talpha\n     2\tbeta\n     3\tgamma"
    ),
    cmd(
      "cmd_find", "find", "Navigation & Files",
      "Searches directory hierarchies recursively by filename, size, type, permissions, or mtime.",
      "find PATH [PREDICATES] [ACTIONS]",
      listOf("-name '*.log'" to "Match filename glob", "-type f / d / l" to "Filter regular files / dirs / symlinks", "-mtime -7" to "Modified within last 7 days"),
      "#!/usr/bin/env bash\ntmp=\"\$(mktemp -d)\"; trap 'rm -rf \"\$tmp\"' EXIT\ntouch \"\$tmp/a.log\" \"\$tmp/b.txt\"\nfind \"\$tmp\" -type f -name '*.log'",
      "/tmp/.../a.log"
    ),
    cmd(
      "cmd_stat", "stat", "Navigation & Files",
      "Displays complete inode metadata: exact byte size, octal mode, UID/GID, inode, and timestamps.",
      "stat [-c FORMAT | -L] FILE",
      listOf("-c '%a %s %i %n'" to "Custom format: octal mode, size, inode, name", "-L" to "Dereference symlinks"),
      "#!/usr/bin/env bash\nstat -c 'mode=%a size=%s inode=%i file=%n' /etc/hosts",
      "mode=644 size=... inode=... file=/etc/hosts"
    ),
    cmd(
      "cmd_ln", "ln", "Permissions & Archives",
      "Creates hard links (same inode) or symbolic links (`-s`, pointer to path).",
      "ln [-s] TARGET LINK_NAME",
      listOf("-s" to "Create symbolic (soft) link instead of hard link", "-f" to "Replace existing destination link atomically"),
      "#!/usr/bin/env bash\ntmp=\"\$(mktemp -d)\"; trap 'rm -rf \"\$tmp\"' EXIT\necho \"data\" > \"\$tmp/real.txt\"\nln -s \"\$tmp/real.txt\" \"\$tmp/sym.txt\"\nls -l \"\$tmp/sym.txt\"",
      "lrwxrwxrwx ... sym.txt -> /tmp/.../real.txt"
    ),
    cmd(
      "cmd_chmod", "chmod", "Permissions & Archives",
      "Modifies file/directory read, write, execute, SUID (`4`), SGID (`2`), and sticky (`1`) bits.",
      "chmod [-R] MODE FILE...",
      listOf("755 / 644 / 600" to "Standard exec / readable file / private key modes", "+x / u+s" to "Symbolic add execute / SUID bit"),
      "#!/usr/bin/env bash\ntmp=\"\$(mktemp)\"; trap 'rm -f \"\$tmp\"' EXIT\nchmod 0640 \"\$tmp\" && stat -c '%A (%a)' \"\$tmp\"",
      "-rw-r----- (640)"
    ),
    cmd(
      "cmd_chown", "chown / chgrp", "Permissions & Archives",
      "Changes file user owner and/or group ownership cleanly (`user:group`).",
      "chown [-R] USER[:GROUP] FILE...",
      listOf("-R" to "Apply ownership recursively across trees", "-h" to "Change ownership of symlink itself"),
      "#!/usr/bin/env bash\nstat -c 'Owner=%U Group=%G' /etc/passwd",
      "Owner=root Group=root"
    ),
    cmd(
      "cmd_umask", "umask", "Permissions & Archives",
      "Sets the default permission mask subtracted from `666` (files) and `777` (dirs) on creation.",
      "umask [-S | OCTAL]",
      listOf("022" to "Default: files `644`, dirs `755`", "027" to "Restrictive: files `640`, dirs `750`", "-S" to "Display symbolic `u=rwx,g=rx,o=rx`"),
      "#!/usr/bin/env bash\necho \"Default umask: \$(umask) (\$(umask -S))\"\numask 027\ntmp=\"\$(mktemp)\"; trap 'rm -f \"\$tmp\"' EXIT\ntouch \"\$tmp.new\" && stat -c 'New touch file mode=%a' \"\$tmp.new\" && rm -f \"\$tmp.new\"",
      "Default umask: 0022 (u=rwx,g=rx,o=rx)..."
    ),
    cmd(
      "cmd_tar", "tar", "Permissions & Archives",
      "Bundles and extracts `.tar`, `.tar.gz` (`-z`), `.tar.xz` (`-J`), and `.tar.zst` archives preserving modes.",
      "tar [-czf | -xzf | -tzf] ARCHIVE [PATHS]",
      listOf("-c / -x / -t" to "Create / Extract / List archive contents", "-z / -j / -J" to "gzip / bzip2 / xz compression", "-C DIR" to "Change directory cleanly before archiving or extracting"),
      "#!/usr/bin/env bash\ntmp=\"\$(mktemp -d)\"; trap 'rm -rf \"\$tmp\"' EXIT\necho \"hi\" > \"\$tmp/hello.txt\"\ntar -czf \"\$tmp/out.tgz\" -C \"\$tmp\" hello.txt\ntar -tzf \"\$tmp/out.tgz\"",
      "hello.txt"
    ),
    cmd(
      "cmd_gzip", "gzip / gunzip", "Permissions & Archives",
      "Compresses single files using DEFLATE (`-k` keeps original; `zcat` reads `.gz` without unpacking).",
      "gzip [-d | -k | -c] FILE...",
      listOf("-k" to "Keep original uncompressed file", "-d" to "Decompress `.gz` file", "-c" to "Write compressed/decompressed stream to stdout"),
      "#!/usr/bin/env bash\ntmp=\"\$(mktemp -d)\"; trap 'rm -rf \"\$tmp\"' EXIT\nprintf 'hello gzip\\n' > \"\$tmp/data.txt\"\ngzip -k \"\$tmp/data.txt\"\nzcat \"\$tmp/data.txt.gz\"",
      "hello gzip"
    ),
    cmd(
      "cmd_grep", "grep", "Text Processing",
      "Searches text or files using Basic, Extended (`-E`), or Perl (`-P`) regular expressions.",
      "grep [-E | -i | -v | -n | -c | -r] PATTERN [FILE...]",
      listOf("-E" to "Extended regex (`|`, `+`, `?`, `{n,m}`)", "-i / -v" to "Case-insensitive / invert match", "-rn" to "Recursive directory search with line numbers"),
      "#!/usr/bin/env bash\ngrep -En 'ERROR|WARN' | nl -w1 -s': '",
      "1: 1:ERROR db timeout\n2: 3:WARN low disk",
      "ERROR db timeout\nINFO ok\nWARN low disk\n"
    ),
    cmd(
      "cmd_awk", "awk", "Text Processing",
      "Columnar text processing language ideal for field extraction, filtering, math, and log aggregation.",
      "awk [-F SEP] 'pattern { action }' [FILE...]",
      listOf("-F," to "Set comma (or regex) field separator", "-v k=val" to "Pass external Bash variable safely into `awk`", "NR / NF" to "Current row number / column count in row"),
      "#!/usr/bin/env bash\nawk -F, 'NR>1 {sum+=\$2} END {printf \"Sum=%d Avg=%.1f\\n\", sum, sum/(NR-1)}'",
      "Sum=90 Avg=30.0",
      "name,val\na,10\nb,30\nc,50\n"
    ),
    cmd(
      "cmd_sed", "sed", "Text Processing",
      "Non-interactive stream editor performing regex substitutions (`s///g`), line deletes (`d`), and `-i` edits.",
      "sed [-E | -n | -i] 'SCRIPT' [FILE...]",
      listOf("-E" to "Extended regex syntax cleanly", "-n '1,5p'" to "Suppress default print and print explicit range", "-i.bak" to "Edit file in-place creating `.bak` backup"),
      "#!/usr/bin/env bash\nsed -E 's/[0-9]+/NUM/g'",
      "port=NUM timeout=NUMs",
      "port=8080 timeout=30s\n"
    ),
    cmd(
      "cmd_cut", "cut", "Text Processing",
      "Extracts byte ranges or delimited single-character columns from structured lines.",
      "cut -d DELIM -f FIELDS [FILE...]",
      listOf("-d ':'" to "Single-character field delimiter", "-f 1,3" to "Select fields 1 and 3", "-c 1-8" to "Extract character positions 1..8"),
      "#!/usr/bin/env bash\ncut -d: -f1,7 /etc/passwd | head -n 4",
      "root:/bin/bash\n..."
    ),
    cmd(
      "cmd_sort_uniq", "sort / uniq", "Text Processing",
      "Orders text numerically (`-n`) or by column (`-k`), and deduplicates/counts adjacent lines (`uniq -c`).",
      "sort [-n | -r | -u | -k N] | uniq [-c | -d]",
      listOf("-n / -r" to "Numeric sort / reverse descending", "-k2,2 -t," to "Sort strictly by column 2 on `,` delimiter", "uniq -c" to "Prefix each unique group with occurrence count"),
      "#!/usr/bin/env bash\nsort | uniq -c | sort -nr",
      "      3 err\n      2 warn\n      1 ok",
      "err\nok\nwarn\nerr\nwarn\nerr\n"
    ),
    cmd(
      "cmd_tr", "tr", "Text Processing",
      "Translates, squeezes (`-s`), or deletes (`-d`) characters from standard input (`stdin` only).",
      "tr [-d | -s] SET1 [SET2]",
      listOf("-d" to "Delete matching characters (e.g. `tr -d '\\r'`)", "-s" to "Squeeze repeated characters into one", "'a-z' 'A-Z'" to "Lowercase to uppercase"),
      "#!/usr/bin/env bash\ntr -s ' ' | tr 'a-z' 'A-Z'",
      "HELLO LINUX CLI",
      "hello    linux   cli\n"
    ),
    cmd(
      "cmd_wc", "wc", "Text Processing",
      "Counts lines (`-l`), words (`-w`), bytes (`-c`), or UTF-8 characters (`-m`).",
      "wc [-l | -w | -c | -m] [FILE...]",
      listOf("-l" to "Count newline-terminated lines only", "-w" to "Count whitespace-separated words", "-c" to "Count exact bytes"),
      "#!/usr/bin/env bash\nprintf 'one two\\nthree four five\\n' | wc -l -w -c",
      "      2       5      24"
    ),
    cmd(
      "cmd_xargs", "xargs", "Text Processing",
      "Converts stdin tokens into chunked command arguments (`-0` handles spaces safely; `-P` runs parallel).",
      "xargs [-0 | -n N | -P PROCS | -I {}] CMD",
      listOf("-0" to "Read NUL-delimited input matching `find -print0`", "-P 4" to "Run up to 4 worker commands in parallel", "-r" to "Do not invoke CMD if stdin is empty"),
      "#!/usr/bin/env bash\nprintf 'alpha\\nbeta\\ngamma\\n' | xargs -I {} echo \"Item -> [{}]\"",
      "Item -> [alpha]\nItem -> [beta]\nItem -> [gamma]"
    ),
    cmd(
      "cmd_head_tail", "head / tail", "Text Processing",
      "Inspects the leading or trailing lines (`-n`) of files, or follows growing logs live with `tail -F`.",
      "head -n N FILE | tail [-n N | -F] FILE",
      listOf("-n 5" to "Show first/last 5 lines", "tail -n +2" to "Skip header line 1 and print from line 2 onward", "tail -F" to "Follow log stream across log rotation"),
      "#!/usr/bin/env bash\nseq 1 10 | tail -n +8",
      "8\n9\n10"
    ),
    cmd(
      "cmd_ps", "ps", "Processes & Users",
      "Captures a point-in-time snapshot of active processes, CPU/RAM usage, PIDs, and states.",
      "ps [aux | -ef | -eo COLS --sort=-rss]",
      listOf("aux" to "BSD-style full user/CPU/RSS process list", "-eo pid,ppid,comm" to "Custom machine-parseable columns", "--sort=-%cpu" to "Rank highest CPU consumers first"),
      "#!/usr/bin/env bash\nps -eo pid,ppid,comm | head -n 5",
      "    PID    PPID COMMAND..."
    ),
    cmd(
      "cmd_kill", "kill / pkill", "Processes & Users",
      "Sends POSIX signals (`SIGTERM` 15, `SIGHUP` 1, `SIGKILL` 9) by PID (`kill`) or pattern (`pkill`).",
      "kill [-SIGNAL] PID... | pkill [-f] PATTERN",
      listOf("-TERM (-15)" to "Graceful termination request (default)", "-HUP (-1)" to "Reload config without stopping daemon", "-KILL (-9)" to "Immediate uncatchable kernel kill (last resort)"),
      "#!/usr/bin/env bash\nkill -l | head -n 4",
      " 1) SIGHUP ... 15) SIGTERM ..."
    ),
    cmd(
      "cmd_nice", "nice / renice", "Processes & Users",
      "Controls CFS scheduling niceness (`-20` highest priority to `+19` lowest background priority).",
      "nice -n LEVEL CMD | renice -n LEVEL -p PID",
      listOf("-n 15" to "Run heavy batch compression kindly in background", "-n -5" to "Higher priority (requires `root` / `CAP_SYS_NICE`)"),
      "#!/usr/bin/env bash\necho \"Default niceness: \$(nice)\"\nnice -n 10 sh -c 'echo \"Child niceness: \$(nice)\"'",
      "Default niceness: 0\nChild niceness: 10"
    ),
    cmd(
      "cmd_id", "id / whoami / groups", "Processes & Users",
      "Displays current real/effective UID, GID, and supplementary group memberships.",
      "id [-un | -u | -G] [USER]",
      listOf("-u" to "Print numeric UID only", "-un" to "Print username cleanly (replaces `whoami`)", "-G" to "Print all numeric GIDs"),
      "#!/usr/bin/env bash\nid",
      "uid=... gid=... groups=..."
    ),
    cmd(
      "cmd_sudo", "sudo", "Processes & Users",
      "Runs permitted commands as root or another user cleanly per `/etc/sudoers` with full audit logging.",
      "sudo [-u USER | -i | -l | -k] CMD",
      listOf("-l" to "List exact commands current user is allowed to run", "-i" to "Open clean target login shell (`su -` equivalent)", "-u USER" to "Run command as specific service user (`www-data`)"),
      "#!/usr/bin/env bash\necho \"Check allowed sudo rules safely with: sudo -l\"",
      "Check allowed sudo rules safely with: sudo -l"
    ),
    cmd(
      "cmd_df_du", "df / du", "System & Storage",
      "`df` reports mounted filesystem capacity and inodes (`-i`), while `du` sums directory tree usage.",
      "df [-hT | -i | -P] | du [-sh | -h --max-depth=1] PATH",
      listOf("df -hT" to "Human disk space + filesystem type (`ext4`, `xfs`)", "df -i" to "Check free vs exhausted inodes", "du -sh *" to "Summarize top-level sizes cleanly"),
      "#!/usr/bin/env bash\ndf -h /",
      "Filesystem      Size  Used Avail Use% Mounted on..."
    ),
    cmd(
      "cmd_free", "free / uptime", "System & Storage",
      "Reports RAM, swap, cache reclaimability (`available`), and 1/5/15-minute system load averages.",
      "free [-h | -m] && uptime",
      listOf("-h" to "Human-scaled units (`Gi`, `Mi`)", "-s 2" to "Refresh memory readout every 2 seconds"),
      "#!/usr/bin/env bash\nfree -h\nuptime",
      "               total        used        free      shared  buff/cache   available..."
    ),
    cmd(
      "cmd_systemctl", "systemctl", "System & Storage",
      "Controls systemd service units, boot targets, and reload/enable states on modern Linux.",
      "systemctl [status | start | reload | enable --now | --failed] UNIT",
      listOf("enable --now" to "Enable at boot AND start immediately", "reload" to "Hot-reload daemon configs without dropping active connections", "--failed" to "List all crashed systemd units"),
      "#!/usr/bin/env bash\necho \"Common: sudo systemctl reload nginx && systemctl status nginx --no-pager\"",
      "Common: sudo systemctl reload nginx && systemctl status nginx --no-pager"
    ),
    cmd(
      "cmd_journalctl", "journalctl", "System & Storage",
      "Queries structured binary logs from `systemd-journald` by unit, time window, priority, and boot.",
      "journalctl [-u UNIT] [-p err] [-b] [-f] [--since '...']",
      listOf("-u ssh -f" to "Tail SSH logs live", "-p err..emerg" to "Filter errors and critical alerts only", "-b -1" to "Inspect logs from previous crash/reboot!"),
      "#!/usr/bin/env bash\necho \"Debug previous crash: sudo journalctl -b -1 -p err --no-pager\"",
      "Debug previous crash: sudo journalctl -b -1 -p err --no-pager"
    ),
    cmd(
      "cmd_rsync", "rsync", "System & Storage",
      "Fast delta-transfer directory synchronization locally or over SSH with dry-run preview.",
      "rsync [-avhnP] [--delete] SRC/ DST/",
      listOf("-a" to "Archive mode preserving symlinks, perms, timestamps", "-n (--dry-run)" to "Preview every copy/delete without modifying target", "-P" to "Partial resume + progress indicator"),
      "#!/usr/bin/env bash\ntmp=\"\$(mktemp -d)\"; trap 'rm -rf \"\$tmp\"' EXIT\nmkdir -p \"\$tmp/s\" \"\$tmp/d\" && echo \"sync\" > \"\$tmp/s/f.txt\"\nif command -v rsync >/dev/null; then rsync -av \"\$tmp/s/\" \"\$tmp/d/\"; else cp -a \"\$tmp/s/.\" \"\$tmp/d/\"; fi\nls \"\$tmp/d\"",
      "f.txt"
    ),
    cmd(
      "cmd_sysctl", "sysctl", "System & Storage",
      "Reads and tunes live kernel runtime parameters under `/proc/sys/` (`vm.*`, `net.*`, `fs.*`).",
      "sysctl [-a | -w KEY=VAL | --system]",
      listOf("-w KEY=VAL" to "Apply runtime kernel setting until reboot", "--system" to "Load persistent configs from `/etc/sysctl.d/*.conf`"),
      "#!/usr/bin/env bash\ncat /proc/sys/kernel/pid_max /proc/sys/vm/swappiness 2>/dev/null || true",
      "4194304\n60"
    ),
    cmd(
      "cmd_ip", "ip", "Networking & Security",
      "Modern `iproute2` Swiss-army CLI managing interfaces (`link`), IPs (`addr`), ARP (`neigh`), and routes.",
      "ip [-br] [addr | link | route | neigh]",
      listOf("-br addr" to "Concise table of interfaces and IP CIDRs", "route get IP" to "Ask kernel exact outgoing interface & gateway for IP", "-s link" to "Include RX/TX packet error & drop counters"),
      "#!/usr/bin/env bash\nif command -v ip >/dev/null; then ip -br addr 2>/dev/null; else cat /etc/hosts; fi",
      "lo               UNKNOWN        127.0.0.1/8 ::1/128..."
    ),
    cmd(
      "cmd_ss", "ss", "Networking & Security",
      "Instant netlink socket statistics showing listening ports (`-tulnp`), TCP states, and queue depth.",
      "ss [-tulnp | -tan | -s]",
      listOf("-tulnp" to "TCP + UDP Listening Numeric ports + owning PIDs", "-s" to "Summary socket count totals", "-tan" to "All TCP connections including `ESTABLISHED` & `TIME-WAIT`"),
      "#!/usr/bin/env bash\nif command -v ss >/dev/null; then ss -s 2>/dev/null; else head -n 3 /proc/net/tcp; fi",
      "Total: ... TCP: ..."
    ),
    cmd(
      "cmd_curl", "curl", "Networking & Security",
      "Transfers HTTP/HTTPS/API payloads cleanly with header inspection (`-I`), trace (`-v`), and fail-fast (`-fsSL`).",
      "curl [-fsSL | -I | -v | -X POST] URL",
      listOf("-fsSL" to "Fail on >=400 HTTP, quiet meter, show errors, follow redirects", "-v" to "Dump full TLS handshake and HTTP headers", "-w '%{http_code}'" to "Emit custom status/latency telemetry"),
      "#!/usr/bin/env bash\ncommand -v curl >/dev/null && curl --version | head -n 1 || echo \"curl unavailable\"",
      "curl ..."
    ),
    cmd(
      "cmd_dig", "dig / getent", "Networking & Security",
      "`dig` interrogates DNS record types directly (`A`, `MX`, `TXT`); `getent hosts` tests full OS `/etc/hosts` + DNS resolution.",
      "dig [@SERVER] DOMAIN [TYPE] [+short | +trace] | getent hosts NAME",
      listOf("+short" to "Clean script-friendly raw answer lines", "+trace" to "Walk delegation chain from root `.` servers", "getent hosts" to "Honor `/etc/nsswitch.conf` and `/etc/hosts`"),
      "#!/usr/bin/env bash\ngetent hosts localhost",
      "127.0.0.1       localhost"
    ),
    cmd(
      "cmd_ssh", "ssh / scp", "Networking & Security",
      "Encrypted remote shell, Ed25519 key login, `-J` bastion jump, `-L` port forward, and `scp` transfers.",
      "ssh [-i KEY] [-J JUMP] [-L LOCAL:HOST:RPORT] USER@HOST",
      listOf("-J bastion" to "ProxyJump cleanly without placing private keys on bastions", "-L 5432:127.0.0.1:5432" to "Forward remote database port locally", "sshd -t" to "Validate SSH server config before reload"),
      "#!/usr/bin/env bash\ncommand -v ssh >/dev/null && ssh -V 2>&1 || echo \"ssh-keygen -t ed25519\"",
      "OpenSSH_..."
    ),
    cmd(
      "cmd_ufw", "ufw / nft", "Networking & Security",
      "Configures host packet filtering policies (`default deny incoming`, `limit ssh`, `nft list ruleset`).",
      "sudo ufw [allow | limit | deny | status numbered] | sudo nft list ruleset",
      listOf("ufw limit 22/tcp" to "Allow SSH while throttling rapid brute-force bursts", "ufw status numbered" to "Inspect indexed rules for safe deletion"),
      "#!/usr/bin/env bash\necho \"Safe order: sudo ufw default deny incoming && sudo ufw limit 22/tcp && sudo ufw enable\"",
      "Safe order: sudo ufw default deny incoming && sudo ufw limit 22/tcp && sudo ufw enable"
    ),
    cmd(
      "cmd_sha256", "sha256sum / gpg", "Networking & Security",
      "Verifies cryptographic artifact integrity (`sha256sum -c`) and signs/encrypts backups (`gpg`).",
      "sha256sum [-c MANIFEST] FILE... | gpg [-c | -e -r RECIPIENT | --verify]",
      listOf("-c FILE" to "Check files automatically against saved SHA-256 checksums", "gpg -e -r USER" to "Asymmetric public-key encryption (no decryption key on server)"),
      "#!/usr/bin/env bash\nprintf 'linux-security' | sha256sum",
      "..."
    ),
    cmd(
      "cmd_strace", "strace", "Networking & Security",
      "Traces live Linux kernel system calls (`openat`, `read`, `connect`) and syscall latency (`-c`).",
      "strace [-f] [-e trace=file|network] [-c] [-p PID | CMD]",
      listOf("-e trace=file" to "Filter file opens/stats to spot missing configs", "-f" to "Follow child processes/threads", "-c" to "Print aggregate syscall time summary"),
      "#!/usr/bin/env bash\ncommand -v strace >/dev/null && strace -V | head -n 1 || echo \"Tip: strace -e trace=openat ./app 2>&1 | grep ENOENT\"",
      "Tip: strace -e trace=openat ./app 2>&1 | grep ENOENT"
    ),
    cmd(
      "cmd_rmdir", "rmdir", "Navigation & Files",
      "Removes empty directories safely without risking accidental deletion of non-empty trees.",
      "rmdir [-p] DIR...",
      listOf("-p" to "Remove directory and empty ancestor directories together", "--ignore-fail-on-non-empty" to "Skip directories that still contain files"),
      "#!/usr/bin/env bash\ntmp=\"\$(mktemp -d)\"; trap 'rm -rf \"\$tmp\"' EXIT\nmkdir -p \"\$tmp/a/b\" && rmdir \"\$tmp/a/b\" && ls -1 \"\$tmp/a\" | wc -l",
      "0"
    ),
    cmd(
      "cmd_clear", "clear", "Navigation & Files",
      "Clears the terminal viewport and scrolls prior command history out of view cleanly.",
      "clear [-x]",
      listOf("-x" to "Clear visible screen without wiping scrollback buffer", "Ctrl+L" to "Interactive readline shortcut equivalent to clear"),
      "#!/usr/bin/env bash\necho \"Run 'clear' in the Interactive CLI Simulator to reset the screen cleanly.\"",
      "Run 'clear' in the Interactive CLI Simulator to reset the screen cleanly."
    ),
    cmd(
      "cmd_locate", "locate", "Navigation & Files",
      "Instantly queries a pre-indexed filename database (`mlocate`/`plocate`) across the filesystem.",
      "locate [-i] [-c] [-n LIMIT] PATTERN",
      listOf("-i" to "Case-insensitive path substring search", "-c" to "Print matching path count only", "updatedb" to "Refresh the system path index (admin)"),
      "#!/usr/bin/env bash\nif command -v locate >/dev/null; then locate -n 5 bash; else find /etc -maxdepth 1 -name '*host*'; fi",
      "/etc/hosts..."
    ),
    cmd(
      "cmd_uname", "uname", "System & Storage",
      "Prints kernel name, network hostname, kernel release version, architecture, and OS platform.",
      "uname [-a | -s | -r | -m]",
      listOf("-a" to "Print all system & kernel details", "-r" to "Print kernel release string only", "-m" to "Print CPU machine architecture (x86_64, aarch64)"),
      "#!/usr/bin/env bash\nuname -a",
      "Linux ... x86_64 GNU/Linux"
    ),
    cmd(
      "cmd_date", "date", "System & Storage",
      "Displays or formats system date and UTC/local timestamps for logging and ISO-8601 scripts.",
      "date [-u] [+'FORMAT']",
      listOf("-u" to "Display UTC (Coordinated Universal Time)", "+%Y-%m-%dT%H:%M:%SZ" to "ISO-8601 timestamp format for logs & filenames", "-d 'yesterday'" to "Parse and format relative human dates"),
      "#!/usr/bin/env bash\ndate -u '+UTC Date: %Y-%m-%d'",
      "UTC Date: ..."
    ),
    cmd(
      "cmd_cal", "cal", "System & Storage",
      "Displays a clean text calendar for the current month, specific month/year, or full year.",
      "cal [-3 | -y] [MONTH YEAR]",
      listOf("-3" to "Show previous, current, and next month side by side", "-y" to "Display full 12-month calendar for the year"),
      "#!/usr/bin/env bash\nif command -v cal >/dev/null; then cal 5 2025; else printf '     May 2025\\nSu Mo Tu We Th Fr Sa\\n             1  2  3\\n'; fi",
      "     May 2025..."
    ),
    cmd(
      "cmd_top", "top", "Processes & Users",
      "Monitors live CPU, memory, swap, load averages, and top resource-consuming processes.",
      "top [-b -n 1 | -u USER | -o %MEM]",
      listOf("-b -n 1" to "Batch non-interactive single snapshot (script-safe)", "-u USER" to "Filter processes owned by a specific user", "P / M keys" to "Sort interactively by CPU (%) or Memory (%)"),
      "#!/usr/bin/env bash\nps -eo pid,ppid,%cpu,%mem,comm --sort=-%cpu | head -n 6",
      "    PID    PPID %CPU %MEM COMMAND..."
    ),
    cmd(
      "cmd_jobs", "jobs / fg / bg", "Processes & Users",
      "Lists backgrounded shell jobs (`&` or `Ctrl+Z`) and resumes or inspects them safely.",
      "jobs [-l] | fg [%JOB] | bg [%JOB]",
      listOf("-l" to "Include underlying process PIDs alongside job IDs", "cmd &" to "Start command asynchronously in background", "Ctrl+Z -> bg" to "Suspend foreground job and resume in background"),
      "#!/usr/bin/env bash\nsleep 0.1 &\njobs -l\nwait\necho \"All background jobs finished\"",
      "[1]+ ... Running sleep 0.1 &\nAll background jobs finished"
    ),
    cmd(
      "cmd_shell_vars", "Variables (VAR=val)", "Shell Programming",
      "Stores strings, paths, and command results in shell variables; quote `\"\$VAR\"` to avoid word splitting.",
      "NAME=\"value\" ; export ENV_VAR=\"prod\" ; echo \"\$NAME\"",
      listOf("export VAR" to "Expose variable to child processes", "readonly CONST" to "Prevent variable from being modified", "\${VAR:-default}" to "Fallback to default when VAR is unset or empty"),
      "#!/usr/bin/env bash\ncourse=\"PBrain Linux\"\nversion=5\necho \"Course: \${course} (Bash v\${version})\"",
      "Course: PBrain Linux (Bash v5)"
    ),
    cmd(
      "cmd_shell_echo", "echo / printf", "Shell Programming",
      "Prints formatted text, variables, and escape sequences (`-e`) or exact POSIX formats (`printf`).",
      "echo [-n | -e] TEXT... | printf FORMAT ARGS...",
      listOf("-n" to "Omit trailing newline", "-e" to "Interpret escapes like `\\n` and `\\t`", "printf '%-10s %d\\n'" to "Predictable column alignment across all shells"),
      "#!/usr/bin/env bash\necho \"Welcome to PBrain Linux\"\nprintf \"Status: %s | Code: %02d\\n\" \"READY\" 0",
      "Welcome to PBrain Linux\nStatus: READY | Code: 00"
    ),
    cmd(
      "cmd_shell_read", "read", "Shell Programming",
      "Reads user input lines cleanly from `stdin` into one or more variables (`-r` prevents backslash mangling).",
      "read [-r] [-p PROMPT] VAR...",
      listOf("-r" to "Raw mode: preserve backslashes literally (always recommended)", "-p 'Prompt: '" to "Display prompt on interactive terminals", "-t 5" to "Timeout after 5 seconds"),
      "#!/usr/bin/env bash\nread -r learner\necho \"Hello, \${learner:-Student}! Welcome to Bash.\"",
      "Hello, Tux! Welcome to Bash.",
      "Tux\n"
    ),
    cmd(
      "cmd_shell_ifelse", "if-else / [[ ]]", "Shell Programming",
      "Evaluates exit codes, numeric tests (`-eq`, `-gt`), string matches, and file checks (`-f`, `-d`).",
      "if [[ CONDITION ]]; then ... elif ... else ... fi",
      listOf("-f FILE / -d DIR" to "Check if regular file / directory exists", "-eq / -gt / -lt" to "Integer comparisons inside `[ ]` or `(( ))`", "== / != / =~" to "String and regex matching inside `[[ ]]`"),
      "#!/usr/bin/env bash\nread -r score\nif (( score >= 80 )); then\n  echo \"Grade: Distinction\"\nelif (( score >= 50 )); then\n  echo \"Grade: Pass\"\nelse\n  echo \"Grade: Practice More\"\nfi",
      "Grade: Distinction",
      "92\n"
    ),
    cmd(
      "cmd_shell_loops", "Loops (for / while)", "Shell Programming",
      "Automates repetitive tasks over ranges (`{1..5}`), arrays, files, or `while read -r` line streams.",
      "for x in LIST; do ... done | while COND; do ... done",
      listOf("for i in {1..5}" to "Brace expansion range loop", "while IFS= read -r line" to "Safe line-by-line file/stdin reader", "break / continue" to "Exit loop early or skip to next iteration"),
      "#!/usr/bin/env bash\nfor step in 1 2 3; do\n  echo \"Task #\$step complete\"\ndone",
      "Task #1 complete\nTask #2 complete\nTask #3 complete"
    ),
    cmd(
      "cmd_shell_functions", "Functions", "Shell Programming",
      "Encapsulates modular shell logic with `local` variables, positional parameters (`\$1`, `\$@`), and exit codes.",
      "fn_name() { local arg=\"\$1\"; ...; return 0; }",
      listOf("local var" to "Restrict variable scope strictly inside the function", "\"\$@\"" to "Forward all arguments safely with spaces preserved", "return N" to "Set exit status (0–255); use `echo` to return strings"),
      "#!/usr/bin/env bash\nsquare() {\n  local n=\"\$1\"\n  echo \$((n * n))\n}\necho \"5^2 = \$(square 5)\"",
      "5^2 = 25"
    ),
    cmd(
      "cmd_shell_scripts", "Shell Scripts", "Shell Programming",
      "Combines a `#!/bin/bash` shebang, strict error flags (`set -euo pipefail`), and commands into an executable `.sh` tool.",
      "#!/usr/bin/env bash  ->  chmod +x script.sh  ->  ./script.sh",
      listOf("#!/usr/bin/env bash" to "Portable shebang resolving Bash from PATH", "set -euo pipefail" to "Fail fast on errors, unset vars, and broken pipes", "\$0 / \$# / \$?" to "Script name, arg count, and last command exit status"),
      "#!/usr/bin/env bash\nset -euo pipefail\necho \"Welcome to PBrain Linux\"\necho \"Learning Linux Commands\"\necho \"Shell: \$BASH_VERSION\"",
      "Welcome to PBrain Linux\nLearning Linux Commands\nShell: 5.0..."
    )
  )
}
