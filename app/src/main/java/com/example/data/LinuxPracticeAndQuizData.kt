package com.example.data

import com.example.model.CompilerLanguage
import com.example.model.LinuxLevel
import com.example.model.LinuxPracticeDifficulty
import com.example.model.LinuxPracticeProblem
import com.example.model.LinuxQuizQuestion
import com.example.model.LinuxTestCase

object LinuxPracticeAndQuizData {
  val practiceProblems: List<LinuxPracticeProblem> = listOf(
    LinuxPracticeProblem(
      id = "linux_prac_01",
      number = 1,
      title = "Case-Insensitive Log Error Counter",
      topicTag = "grep / Text Processing",
      difficulty = LinuxPracticeDifficulty.EASY,
      language = CompilerLanguage.BASH,
      problemStatement = "Read log lines from stdin and output ONLY the integer count of lines containing the word 'error' (case-insensitive).",
      inputFormat = "Multiple log lines on stdin",
      outputFormat = "Single integer line count",
      starterCode = "#!/usr/bin/env bash\n# Output count of lines containing error (case-insensitive)\ngrep -ic \"error\" || true\n",
      solutionCode = "#!/usr/bin/env bash\nset -euo pipefail\ncnt=\$(grep -ic 'error' || true)\necho \"\$cnt\"\n",
      testCases = listOf(
        LinuxTestCase("Mixed Logs", "INFO ready\nERROR db timeout\nerror retry\nWARN slow\n", "2"),
        LinuxTestCase("No Errors", "INFO boot\nINFO ok\n", "0")
      ),
      explanation = "`grep -ic` counts case-insensitive matches across stdin; `|| true` prevents `set -e` failure when count is 0 (exit code 1)."
    ),
    LinuxPracticeProblem(
      id = "linux_prac_02",
      number = 2,
      title = "CSV Column Sum Calculator",
      topicTag = "awk / Pipelines",
      difficulty = LinuxPracticeDifficulty.EASY,
      language = CompilerLanguage.BASH,
      problemStatement = "Given CSV rows `item,qty` with a header row on stdin, compute and print the integer sum of column 2 (`qty`).",
      inputFormat = "CSV with header row `item,qty`",
      outputFormat = "Integer sum of column 2",
      starterCode = "#!/usr/bin/env bash\nawk -F',' 'NR>1 {s+=\$2} END {print s+0}'\n",
      solutionCode = "#!/usr/bin/env bash\nset -euo pipefail\nawk -F',' 'NR>1 && NF>=2 {sum += \$2} END {printf \"%d\\n\", sum+0}'\n",
      testCases = listOf(
        LinuxTestCase("3 Items", "item,qty\npen,5\nbook,12\nbag,3\n", "20"),
        LinuxTestCase("Single Item", "item,qty\ncable,7\n", "7")
      ),
      explanation = "`NR>1` skips the CSV header and `sum+0` guarantees `0` is printed cleanly even for empty data."
    ),
    LinuxPracticeProblem(
      id = "linux_prac_03",
      number = 3,
      title = "Unique Sorted Usernames",
      topicTag = "sort & uniq",
      difficulty = LinuxPracticeDifficulty.EASY,
      language = CompilerLanguage.BASH,
      problemStatement = "Read newline-separated usernames from stdin, remove duplicates, and print them sorted alphabetically one per line.",
      inputFormat = "Lines of usernames",
      outputFormat = "Sorted unique usernames",
      starterCode = "#!/usr/bin/env bash\n# Deduplicate and sort lines\nsort -u\n",
      solutionCode = "#!/usr/bin/env bash\nset -euo pipefail\ngrep -v '^[[:space:]]*\$' | sort -u\n",
      testCases = listOf(
        LinuxTestCase("Duplicate List", "zoe\nalice\nbob\nalice\nzoe\n", "alice\nbob\nzoe"),
        LinuxTestCase("Already Unique", "dev\nadmin\n", "admin\ndev")
      ),
      explanation = "`sort -u` sorts lexicographically and collapses adjacent duplicates in one step."
    ),
    LinuxPracticeProblem(
      id = "linux_prac_04",
      number = 4,
      title = "Octal Permission Symbolic Decoder",
      topicTag = "Permissions & Bash",
      difficulty = LinuxPracticeDifficulty.MEDIUM,
      language = CompilerLanguage.BASH,
      problemStatement = "Read a 3-digit octal permission string like `755` or `640` from stdin and print its 9-char `rwxr-xr-x` string.",
      inputFormat = "Single 3-digit octal string (e.g. 755)",
      outputFormat = "9-character symbolic string",
      starterCode = "#!/usr/bin/env bash\nread -r oct\n# Decode 3 octal digits into rwx triplets\n",
      solutionCode = "#!/usr/bin/env bash\nset -euo pipefail\nread -r oct\nmap=(\"---\" \"--x\" \"-w-\" \"-wx\" \"r--\" \"r-x\" \"rw-\" \"rwx\")\nout=\"\"\nfor ((i=0; i<3; i++)); do\n  d=\"\${oct:\$i:1}\"\n  out+=\"\${map[\$d]}\"\ndone\necho \"\$out\"\n",
      testCases = listOf(
        LinuxTestCase("755 Mode", "755\n", "rwxr-xr-x"),
        LinuxTestCase("640 Mode", "640\n", "rw-r-----")
      ),
      explanation = "Indexing a lookup table `map[0..7]` per octal digit translates 3-digit modes into `rwx` triplets in O(1)."
    ),
    LinuxPracticeProblem(
      id = "linux_prac_05",
      number = 5,
      title = "Path Normalizer (Collapse Double Slashes)",
      topicTag = "sed / Regex",
      difficulty = LinuxPracticeDifficulty.MEDIUM,
      language = CompilerLanguage.BASH,
      problemStatement = "Read a Unix path from stdin, collapse repeated slashes `//` into `/`, and strip any trailing `/` (unless the path is `/`).",
      inputFormat = "Single file path string",
      outputFormat = "Normalized path string",
      starterCode = "#!/usr/bin/env bash\nsed -E 's#/+#/#g'\n",
      solutionCode = "#!/usr/bin/env bash\nset -euo pipefail\nread -r p\nclean=\$(printf '%s' \"\$p\" | sed -E 's#/+#/#g; s#(.+)/\$#\\1#')\necho \"\$clean\"\n",
      testCases = listOf(
        LinuxTestCase("Messy Path", "//var///log//nginx/\n", "/var/log/nginx"),
        LinuxTestCase("Root Path", "///\n", "/")
      ),
      explanation = "`s#/+#/#g` collapses consecutive slashes; `s#(.+)/\$#\\1#` removes trailing slashes while preserving single root `/`."
    ),
    LinuxPracticeProblem(
      id = "linux_prac_06",
      number = 6,
      title = "Log Timestamp Filter by Threshold",
      topicTag = "awk Filtering",
      difficulty = LinuxPracticeDifficulty.MEDIUM,
      language = CompilerLanguage.BASH,
      problemStatement = "Read lines `service latency_ms` from stdin and print only services whose `latency_ms >= 200`, formatted as `SLOW: <service>`.",
      inputFormat = "Lines `<service> <ms>`",
      outputFormat = "`SLOW: <service>` for matches",
      starterCode = "#!/usr/bin/env bash\nawk '\$2 >= 200 {printf \"SLOW: %s\\n\", \$1}'\n",
      solutionCode = "#!/usr/bin/env bash\nset -euo pipefail\nawk '\$2+0 >= 200 { printf \"SLOW: %s\\n\", \$1 }'\n",
      testCases = listOf(
        LinuxTestCase("Mixed Latencies", "auth 45\npayments 320\nsearch 200\ncache 12\n", "SLOW: payments\nSLOW: search"),
        LinuxTestCase("Exact Boundary", "worker 199\n", "")
      ),
      explanation = "Numeric comparison `\$2+0 >= 200` filters threshold violations cleanly in one pass."
    ),
    LinuxPracticeProblem(
      id = "linux_prac_07",
      number = 7,
      title = "Environment Key=Value Masker",
      topicTag = "sed / Security",
      difficulty = LinuxPracticeDifficulty.MEDIUM,
      language = CompilerLanguage.BASH,
      problemStatement = "Read `KEY=VALUE` lines from stdin. For keys containing `SECRET`, `TOKEN`, or `PASS`, mask the value as `***`.",
      inputFormat = "Env config lines",
      outputFormat = "Redacted env lines",
      starterCode = "#!/usr/bin/env bash\nsed -E '/(SECRET|TOKEN|PASS)/s/=.*\$/=***/'\n",
      solutionCode = "#!/usr/bin/env bash\nset -euo pipefail\nsed -E '/^[^=]*(SECRET|TOKEN|PASS)[^=]*=/s/=.*\$/=***/'\n",
      testCases = listOf(
        LinuxTestCase("Secrets Masked", "PORT=8080\nAPI_TOKEN=abc123\nDB_PASS=s3cr3t\n", "PORT=8080\nAPI_TOKEN=***\nDB_PASS=***"),
        LinuxTestCase("Non-Secrets Intact", "HOST=localhost\nENV=prod\n", "HOST=localhost\nENV=prod")
      ),
      explanation = "Targeting key names before `=` prevents false-positive masking when values themselves mention keywords."
    ),
    LinuxPracticeProblem(
      id = "linux_prac_08",
      number = 8,
      title = "Frequency Histogram Top Word",
      topicTag = "Unix Pipeline",
      difficulty = LinuxPracticeDifficulty.HARD,
      language = CompilerLanguage.BASH,
      problemStatement = "Read space-separated lowercase words from stdin and print the single most frequent word followed by its count (`word count`).",
      inputFormat = "Space-separated words",
      outputFormat = "`word count`",
      starterCode = "#!/usr/bin/env bash\ntr -s ' \\t\\n' '\\n' | sort | uniq -c | sort -nr\n",
      solutionCode = "#!/usr/bin/env bash\nset -euo pipefail\ntr -s '[:space:]' '\\n' | grep -v '^\$' | sort | uniq -c | sort -nr | awk 'NR==1 {print \$2, \$1}'\n",
      testCases = listOf(
        LinuxTestCase("Log Tokens", "ok fail ok ok warn fail\n", "ok 3"),
        LinuxTestCase("Single Winner", "linux bash linux gcc linux\n", "linux 3")
      ),
      explanation = "Normalizing whitespace to one word per line turns word-frequency ranking into the classic `sort | uniq -c | sort -nr` pipeline."
    ),
    LinuxPracticeProblem(
      id = "linux_prac_09",
      number = 9,
      title = "Strict Bash Factorial via Recursion",
      topicTag = "Bash Functions",
      difficulty = LinuxPracticeDifficulty.EASY,
      language = CompilerLanguage.BASH,
      problemStatement = "Read non-negative integer `n` (`0 <= n <= 12`) from stdin and output `n!`.",
      inputFormat = "Single integer n",
      outputFormat = "Integer n!",
      starterCode = "#!/usr/bin/env bash\nread -r n\n# Compute n!\n",
      solutionCode = "#!/usr/bin/env bash\nset -euo pipefail\nread -r n\nfact() {\n  local x=\$1\n  if (( x <= 1 )); then echo 1; return; fi\n  local sub=\$(fact \$((x - 1)))\n  echo \$((x * sub))\n}\nfact \"\$n\"\n",
      testCases = listOf(
        LinuxTestCase("n = 5", "5\n", "120"),
        LinuxTestCase("n = 0", "0\n", "1")
      ),
      explanation = "Using `local` inside Bash recursive functions prevents inner calls from overwriting outer `x`."
    ),
    LinuxPracticeProblem(
      id = "linux_prac_10",
      number = 10,
      title = "POSIX read/write Line Uppercaser (C)",
      topicTag = "C POSIX I/O",
      difficulty = LinuxPracticeDifficulty.MEDIUM,
      language = CompilerLanguage.C,
      problemStatement = "Write a C program reading bytes directly from `STDIN_FILENO` with `read()`, converting lowercase `a-z` to `A-Z`, and writing to `STDOUT_FILENO`.",
      inputFormat = "Text on stdin",
      outputFormat = "Uppercase text on stdout",
      starterCode = "#include <ctype.h>\n#include <unistd.h>\nint main(void) {\n  char buf[256]; ssize_t n;\n  while ((n = read(STDIN_FILENO, buf, sizeof(buf))) > 0) {\n    // uppercase and write\n  }\n  return 0;\n}\n",
      solutionCode = "#include <ctype.h>\n#include <unistd.h>\nint main(void) {\n  char buf[256]; ssize_t n;\n  while ((n = read(STDIN_FILENO, buf, sizeof(buf))) > 0) {\n    for (ssize_t i = 0; i < n; i++) buf[i] = (char)toupper((unsigned char)buf[i]);\n    ssize_t off = 0;\n    while (off < n) {\n      ssize_t w = write(STDOUT_FILENO, buf + off, (size_t)(n - off));\n      if (w <= 0) return 1;\n      off += w;\n    }\n  }\n  return 0;\n}\n",
      testCases = listOf(
        LinuxTestCase("Basic Text", "linux c syscall\n", "LINUX C SYSCALL"),
        LinuxTestCase("Mixed Case", "Posix42!\n", "POSIX42!")
      ),
      explanation = "Always cast characters to `(unsigned char)` before passing to `<ctype.h>` helpers like `toupper()`."
    ),
    LinuxPracticeProblem(
      id = "linux_prac_11",
      number = 11,
      title = "Process Pipe Sum Relay (C fork + pipe)",
      topicTag = "C fork() & pipe()",
      difficulty = LinuxPracticeDifficulty.HARD,
      language = CompilerLanguage.C,
      problemStatement = "Read two integers `a` and `b` from stdin in parent, send them to child over a `pipe()`, let child compute `a + b` and print `SUM=<val>`.",
      inputFormat = "Two integers separated by space",
      outputFormat = "`SUM=<val>`",
      starterCode = "#include <stdio.h>\n#include <sys/wait.h>\n#include <unistd.h>\nint main(void) {\n  int a, b; if (scanf(\"%d %d\", &a, &b) != 2) return 1;\n  // Create pipe and fork child\n  return 0;\n}\n",
      solutionCode = "#include <stdio.h>\n#include <sys/wait.h>\n#include <unistd.h>\nint main(void) {\n  int a, b; if (scanf(\"%d %d\", &a, &b) != 2) return 1;\n  int p[2]; pipe(p); fflush(NULL);\n  if (fork() == 0) {\n    close(p[1]); int v[2]; read(p[0], v, sizeof(v)); close(p[0]);\n    printf(\"SUM=%d\\n\", v[0] + v[1]);\n    _exit(0);\n  }\n  close(p[0]); int v[2] = {a, b}; write(p[1], v, sizeof(v)); close(p[1]);\n  wait(NULL);\n  return 0;\n}\n",
      testCases = listOf(
        LinuxTestCase("Positive Pair", "14 28\n", "SUM=42"),
        LinuxTestCase("Negative Offset", "100 -35\n", "SUM=65")
      ),
      explanation = "Parent closes `p[0]` and writes binary `int[2]`; child closes `p[1]`, reads, prints, and exits with `_exit(0)`."
    ),
    LinuxPracticeProblem(
      id = "linux_prac_12",
      number = 12,
      title = "Multi-Threaded Array Dot Product (C pthreads)",
      topicTag = "C pthreads + mutex",
      difficulty = LinuxPracticeDifficulty.HARD,
      language = CompilerLanguage.C,
      problemStatement = "Read `N` pairs `(x, y)` after count `N` from stdin, split across 2 POSIX threads safely with `pthread_mutex_t`, and print `DOT=<total>`.",
      inputFormat = "First line N, followed by N pairs `x y`",
      outputFormat = "`DOT=<total>`",
      starterCode = "#include <pthread.h>\n#include <stdio.h>\nint main(void) {\n  // Read N and split pairs across 2 pthreads\n  return 0;\n}\n",
      solutionCode = "#include <pthread.h>\n#include <stdio.h>\n#include <stdlib.h>\ntypedef struct { int *a, *b, s, e; long *sum; pthread_mutex_t *m; } Task;\nstatic void *run(void *arg) {\n  Task *t = (Task *)arg; long loc = 0;\n  for (int i = t->s; i < t->e; i++) loc += (long)t->a[i] * t->b[i];\n  pthread_mutex_lock(t->m); *t->sum += loc; pthread_mutex_unlock(t->m);\n  return NULL;\n}\nint main(void) {\n  int n; if (scanf(\"%d\", &n) != 1 || n <= 0) return 1;\n  int *a = malloc(sizeof(int)*n), *b = malloc(sizeof(int)*n);\n  for (int i = 0; i < n; i++) scanf(\"%d %d\", &a[i], &b[i]);\n  long sum = 0; pthread_mutex_t m = PTHREAD_MUTEX_INITIALIZER;\n  Task t1 = {a, b, 0, n/2, &sum, &m}, t2 = {a, b, n/2, n, &sum, &m};\n  pthread_t p1, p2;\n  pthread_create(&p1, NULL, run, &t1); pthread_create(&p2, NULL, run, &t2);\n  pthread_join(p1, NULL); pthread_join(p2, NULL);\n  printf(\"DOT=%ld\\n\", sum);\n  free(a); free(b);\n  return 0;\n}\n",
      testCases = listOf(
        LinuxTestCase("4 Pairs", "4\n2 3\n4 5\n1 10\n3 2\n", "DOT=42"),
        LinuxTestCase("2 Pairs", "2\n5 5\n3 4\n", "DOT=37")
      ),
      explanation = "Each thread computes a thread-local sum first so mutex contention occurs only once per thread."
    )
  )

  val quizQuestions: List<LinuxQuizQuestion> = listOf(
    // BEGINNER (1..10)
    LinuxQuizQuestion("lq_b_01", 1, LinuxLevel.BEGINNER, "M1: Fundamentals", "Who created the Linux kernel in 1991?", null, listOf("Linus Torvalds", "Ken Thompson", "Dennis Ritchie", "Richard Stallman"), 0, "Linus Torvalds released Linux 0.01 in 1991 to work alongside GNU userland tools."),
    LinuxQuizQuestion("lq_b_02", 2, LinuxLevel.BEGINNER, "M2: FHS", "Which Linux directory holds system-wide host configuration files such as `passwd` and `fstab`?", null, listOf("/etc", "/var", "/bin", "/proc"), 0, "`/etc` stores host-specific static configuration files."),
    LinuxQuizQuestion("lq_b_03", 3, LinuxLevel.BEGINNER, "M2: Virtual FS", "Which virtual filesystem exposes live kernel and per-PID process telemetry in memory?", null, listOf("/proc", "/tmp", "/boot", "/opt"), 0, "`procfs` mounted at `/proc` exposes kernel runtime and process directories dynamically without touching disk."),
    LinuxQuizQuestion("lq_b_04", 4, LinuxLevel.BEGINNER, "M3: Navigation", "Which command prints the absolute path of your current working directory?", null, listOf("pwd", "cd", "ls -a", "whoami"), 0, "`pwd` (Print Working Directory) prints your current directory path."),
    LinuxQuizQuestion("lq_b_05", 5, LinuxLevel.BEGINNER, "M3: Inspection", "Which `ls` flag shows hidden dotfiles starting with `.`?", null, listOf("-a", "-l", "-h", "-R"), 0, "`ls -a` displays all entries including hidden `.` dotfiles."),
    LinuxQuizQuestion("lq_b_06", 6, LinuxLevel.BEGINNER, "M4: Permissions", "What numeric octal mode corresponds to `-rwxr-xr--`?", null, listOf("754", "755", "644", "744"), 0, "Owner `rwx`=7, Group `r-x`=5, Others `r--`=4 -> `754`."),
    LinuxQuizQuestion("lq_b_07", 7, LinuxLevel.BEGINNER, "M4: Links", "What happens when you delete the original target file of a **hard link**?", null, listOf("The data stays intact via the hard link because both share the same inode", "The hard link becomes dangling and unreadable", "Both files delete simultaneously", "Inode number changes to zero"), 0, "File data is freed only when the inode link count reaches 0 and all open file descriptors close."),
    LinuxQuizQuestion("lq_b_08", 8, LinuxLevel.BEGINNER, "M4: Archives", "Which `tar` flags create a gzip-compressed `.tar.gz` archive?", null, listOf("-czf", "-xzf", "-tzf", "-rvf"), 0, "`-c` create, `-z` gzip filter, `-f` archive filename."),
    LinuxQuizQuestion("lq_b_09", 9, LinuxLevel.BEGINNER, "M2: Paths", "What does `~` expand to in a Linux shell?", null, listOf("Current user's `\$HOME` directory", "Root `/` directory", "Previous working directory", "Temporary `/tmp` folder"), 0, "Tilde `~` expands to the current user's home directory (`\$HOME`)."),
    LinuxQuizQuestion("lq_b_10", 10, LinuxLevel.BEGINNER, "M3: Disk", "Which command reports mounted filesystem free space rather than directory tree usage?", null, listOf("df -h", "du -sh", "free -m", "stat"), 0, "`df` reports filesystem block capacity/free space; `du` summarizes directory usage."),

    // INTERMEDIATE (11..20)
    LinuxQuizQuestion("lq_i_01", 11, LinuxLevel.INTERMEDIATE, "M5: Pipelines", "What does `grep -v '^#' config.conf` print?", null, listOf("All lines NOT starting with `#`", "Only comment lines starting with `#`", "Line count of `#` comments", "Verbose binary matches"), 0, "`-v` inverts matches, filtering out comment lines."),
    LinuxQuizQuestion("lq_i_02", 12, LinuxLevel.INTERMEDIATE, "M5: awk", "In `awk -F':' '{print \$1}' /etc/passwd`, what does `-F':'` configure?", null, listOf("Input field separator character `:`", "Output file path", "Floating-point format", "Follow symlinks"), 0, "`-F` sets `FS` (Field Separator) before reading input records."),
    LinuxQuizQuestion("lq_i_03", 13, LinuxLevel.INTERMEDIATE, "M6: Shell Basics", "What happens inside single quotes `'Hello \$USER'` in Bash?", null, listOf("Literal text is preserved; `\$USER` is NOT expanded", "`\$USER` expands to your username", "Word splitting still occurs", "Subshell runs automatically"), 0, "Single quotes disable all parameter, command, and backslash expansions."),
    LinuxQuizQuestion("lq_i_04", 14, LinuxLevel.INTERMEDIATE, "M6: Exit Codes", "Which Bash special variable holds the exit status of the most recently executed foreground command?", null, listOf("\$?", "\$\$", "\$#", "\$!"), 0, "`\$?` stores the exit code (0–255) of the last command."),
    LinuxQuizQuestion("lq_i_05", 15, LinuxLevel.INTERMEDIATE, "M7: Advanced Bash", "In `set -euo pipefail`, what does `pipefail` enforce?", null, listOf("A pipeline fails if ANY command inside the pipe fails, not just the rightmost one", "Pipes run sequentially on one CPU", "Empty pipes exit 0", "Stdout is buffered forever"), 0, "Without `pipefail`, `false | true` exits `0`; `pipefail` returns the rightmost non-zero status."),
    LinuxQuizQuestion("lq_i_06", 16, LinuxLevel.INTERMEDIATE, "M7: Traps", "Why is `trap 'rm -rf \"\$tmp\"' EXIT` preferred in Bash scripts?", null, listOf("Cleanup runs reliably on normal finish, `set -e` errors, and interrupts", "It accelerates `rm -rf` tenfold", "It runs cleanup in a background daemon", "It skips filesystem permissions"), 0, "`EXIT` pseudo-signal executes regardless of how the script terminates."),
    LinuxQuizQuestion("lq_i_07", 17, LinuxLevel.INTERMEDIATE, "M8: Processes", "Which signal CANNOT be caught, blocked, or ignored by a user process?", null, listOf("SIGKILL (9)", "SIGTERM (15)", "SIGHUP (1)", "SIGINT (2)"), 0, "`SIGKILL` (9) and `SIGSTOP` (19) are handled directly by the kernel and cannot be trapped."),
    LinuxQuizQuestion("lq_i_08", 18, LinuxLevel.INTERMEDIATE, "M8: Processes", "What causes a Linux **zombie (`Z`)** process?", null, listOf("A child process exited, but its parent has not yet called `wait()`/`waitpid()` to reap its status", "A process leaked all heap RAM", "A stopped background job", "An uninterruptible NFS disk read"), 0, "The kernel keeps the exited child's minimal process table entry until the parent collects its exit status."),
    LinuxQuizQuestion("lq_i_09", 19, LinuxLevel.INTERMEDIATE, "M9: Users", "Which safe editor checks syntax locks before saving `/etc/sudoers`?", null, listOf("visudo", "usermod", "vipw", "passwd"), 0, "`visudo` acquires a lock and validates grammar before replacing `/etc/sudoers`."),
    LinuxQuizQuestion("lq_i_10", 20, LinuxLevel.INTERMEDIATE, "M10: Systemd", "Which command displays logs specifically for `nginx.service` from the last boot?", null, listOf("journalctl -u nginx.service -b", "systemctl status --logs", "dmesg -u nginx", "tail /etc/nginx"), 0, "`-u` filters by systemd unit and `-b` limits output to the current boot."),

    // ADVANCED (21..30)
    LinuxQuizQuestion("lq_a_01", 21, LinuxLevel.ADVANCED, "M11: Networking", "Which modern iproute2 command shows listening TCP/UDP sockets faster than legacy `netstat`?", null, listOf("ss -tulnp", "ip route show", "dig +short", "arp -a"), 0, "`ss` reads netlink kernel socket tables directly without slow `/proc` parsing."),
    LinuxQuizQuestion("lq_a_02", 22, LinuxLevel.ADVANCED, "M12: Security", "Which `sshd_config` change mitigates password brute-force attacks best?", null, listOf("PasswordAuthentication no + PubkeyAuthentication yes", "Set LoginGraceTime 600", "Enable PermitRootLogin yes", "Use SSH protocol 1"), 0, "Disabling password logins and requiring asymmetric SSH keys defeats credential stuffing."),
    LinuxQuizQuestion("lq_a_03", 23, LinuxLevel.ADVANCED, "M13: C POSIX I/O", "Why must robust C `write(fd, buf, len)` wrappers run inside a `while (off < len)` loop?", null, listOf("`write()` may perform short writes or be interrupted by `EINTR` before writing all requested bytes", "`write()` splits buffers at 64 bytes", "`write()` only writes ASCII characters", "GCC disables large stack arrays"), 0, "Signals, pipe capacities, and sockets can cause partial writes (`0 < w < len`)."),
    LinuxQuizQuestion("lq_a_04", 24, LinuxLevel.ADVANCED, "M13: fork()", "After `pid_t p = fork()`, what value does `fork()` return inside the **child** process?", null, listOf("0", "Child's PID (> 0)", "-1", "Parent's PID"), 0, "Parent receives child's PID; child receives `0`; errors return `-1`."),
    LinuxQuizQuestion("lq_a_05", 25, LinuxLevel.ADVANCED, "M13: Memory Flushing", "Why should you call `fflush(NULL)` right before `fork()` in C programs using `printf`?", null, listOf("To prevent buffered `stdio` lines in parent and child from being flushed and printed twice", "`fork()` returns `EPIPE` otherwise", "`fflush` closes standard input", "To clear kernel pipe buffers"), 0, "Unflushed `stdio` user-space buffers duplicate across `fork()`, printing parent lines a second time in the child."),
    LinuxQuizQuestion("lq_a_06", 26, LinuxLevel.ADVANCED, "M13: Pipes", "If a parent reads from `pipefd[0]` after spawning a writer child, what happens if the parent forgets `close(pipefd[1])`?", null, listOf("Parent blocks forever waiting for EOF because it still holds a write reference", "Child exits with `SIGSEGV`", "Kernel closes `pipefd[1]` automatically", "Data corrupts in reverse order"), 0, "EOF occurs on a pipe only when ALL open write FDs (`pipefd[1]`) across all processes close."),
    LinuxQuizQuestion("lq_a_07", 27, LinuxLevel.ADVANCED, "M13: Threads", "Why do C condition variables always check their predicate inside a `while` loop (`while (!ready) pthread_cond_wait(...)`)?", null, listOf("To guard against spurious wakeups and stolen state changes between signal and mutex reacquire", "POSIX `if` statements cannot wrap function calls", "`pthread_cond_wait` never acquires the mutex", "`while` locks both threads"), 0, "Spurious wakeups or another woken thread consuming the item require re-verifying the predicate."),
    LinuxQuizQuestion("lq_a_08", 28, LinuxLevel.ADVANCED, "M14: epoll", "What complexity advantage makes `epoll_wait()` scale far better than `select()`/`poll()` for 50,000 mostly-idle FDs?", null, listOf("O(ready FDs) instead of scanning all 50,000 FDs per syscall (`O(N)`)", "`epoll` skips kernel transitions completely", "`select()` supports zero pipes", "`epoll` runs in user space only"), 0, "Kernel maintains an event ready list inside the `epoll` instance, returning only active descriptors."),
    LinuxQuizQuestion("lq_a_09", 29, LinuxLevel.ADVANCED, "M14: Debugging", "Which Valgrind tool detects heap buffer overflows, use-after-free, and unfreed `malloc` leaks?", null, listOf("Memcheck (default)", "perf top", "strace -c", "readelf -h"), 0, "`valgrind --leak-check=full ./app` runs Memcheck over every memory read/write and allocation."),
    LinuxQuizQuestion("lq_a_10", 30, LinuxLevel.ADVANCED, "M14: IPC", "Which Linux namespaces isolate PID numbering, mount tables, and network interfaces for containers?", null, listOf("`pid`, `mnt`, and `net` kernel namespaces", "SELinux booleans only", "`chroot` + `nice`", "Systemd cgroup slices only"), 0, "Linux containers combine **namespaces** (visibility isolation) with **cgroups** (CPU/RAM resource limits).")
  )
}
