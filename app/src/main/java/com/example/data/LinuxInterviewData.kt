package com.example.data

import com.example.model.LinuxInterviewQuestion

object LinuxInterviewData {
  val interviewQuestions: List<LinuxInterviewQuestion> = listOf(
    LinuxInterviewQuestion(
      "liq_01", 1, "Fundamentals", "Beginner",
      "What is the difference between the Linux kernel and a Linux distribution?",
      "The kernel manages CPU scheduling, memory, device drivers, and syscalls. A distribution packages the Linux kernel with GNU userland utilities, systemd/init, a package manager (`apt`/`dnf`), desktop/server tools, and curated defaults.",
      "uname -r && cat /etc/os-release",
      "Kernel = hardware resource manager; Distribution = complete installable OS around the kernel."
    ),
    LinuxInterviewQuestion(
      "liq_02", 2, "Fundamentals", "Beginner",
      "Explain User Space vs Kernel Space and how system calls bridge them.",
      "Applications execute in unprivileged CPU ring 3 (User Space) with isolated virtual address spaces. To perform disk I/O, spawn processes, or open sockets, libraries trigger a controlled software trap (`syscall`) transitioning into Kernel Space (ring 0) for validated execution.",
      "strace -c ls",
      "User space never accesses hardware directly; glibc wraps `syscall` traps safely."
    ),
    LinuxInterviewQuestion(
      "liq_03", 3, "Filesystem & Permissions", "Beginner",
      "What is stored inside a Linux inode versus a directory entry?",
      "A directory maps filename strings to inode numbers. The inode itself stores metadata (UID, GID, mode bits, timestamps, link count, size, and data block pointers)—never the filename.",
      "stat /etc/hosts && ls -i /etc/hosts",
      "Filenames live in directories; metadata and block pointers live in the inode."
    ),
    LinuxInterviewQuestion(
      "liq_04", 4, "Filesystem & Permissions", "Beginner",
      "Compare Hard Links and Symbolic (Soft) Links.",
      "A hard link adds another directory entry pointing to the exact same inode (`st_nlink++`) on the same filesystem. A symbolic link is a separate small inode storing a path string that can cross filesystems and target directories, but dangles if the target moves.",
      "ln src.txt hard.txt && ln -s src.txt sym.txt",
      "Hard links share one inode on the same FS; symlinks point by path string."
    ),
    LinuxInterviewQuestion(
      "liq_05", 5, "Filesystem & Permissions", "Intermediate",
      "How do SUID, SGID, and Sticky Bit (`+t`) special permissions work?",
      "SUID (`4xxx`) runs an executable with the file owner's EUID (e.g., `passwd`). SGID (`2xxx`) on directories enforces newly created files inherit the directory's group. Sticky Bit (`1xxx`) on `/tmp` lets only file owners or root delete/rename entries inside shared directories.",
      "chmod 1777 /tmp/shared && ls -ld /tmp",
      "4=SUID (run as owner), 2=SGID (group inherit), 1=Sticky (owner-only delete in /tmp)."
    ),
    LinuxInterviewQuestion(
      "liq_06", 6, "Filesystem & Permissions", "Intermediate",
      "Why can `df -h` report disk full even when `df` shows 40% space available? Or vice versa (`rm` didn't free space)?",
      "Two classic root causes: (1) Inode exhaustion (`df -i` at 100%) from millions of tiny files prevents creating new files despite free MiB; (2) Deleting a large open log file removes its directory link, yet the running daemon still holds the FD open so kernel keeps blocks allocated until restart or truncation (`: > app.log`).",
      "df -i && lsof +L1",
      "Check both inode exhaustion (`df -i`) and unlinked open files (`lsof +L1`)."
    ),
    LinuxInterviewQuestion(
      "liq_07", 7, "Filesystem & Permissions", "Intermediate",
      "What does `umask 0027` do when creating new files and directories?",
      "Kernel creates files with base `0666` (no execute) and directories with `0777`, then bitwise-masks out (`& ~umask`) permissions. With `0027`, new files get `0640` (`rw-r-----`) and directories get `0750` (`rwxr-x---`).",
      "umask 027 && touch demo.txt && ls -l demo.txt",
      "`umask` subtracts permission bits at creation (`base & ~umask`)."
    ),
    LinuxInterviewQuestion(
      "liq_08", 8, "Text & Shell", "Beginner",
      "What is the difference between `>` and `>>`, and how do `2>&1` redirections order?",
      "`>` truncates and overwrites target files; `>>` appends safely to EOF. Redirections evaluate left-to-right: `cmd > out.log 2>&1` points FD 1 to `out.log`, then aliases FD 2 (`stderr`) to that same FD 1 target.",
      "cmd > combined.log 2>&1",
      "Always place `> file` BEFORE `2>&1` so `stderr` copies the redirected file FD."
    ),
    LinuxInterviewQuestion(
      "liq_09", 9, "Text & Shell", "Intermediate",
      "Compare `grep`, `sed`, and `awk` in Linux text pipelines.",
      "`grep` filters matching lines rapidly using regex. `sed` performs stream edits (line-oriented substitutions `s///g` and deletions). `awk` splits each record into positional fields (`\$1`, `\$2`) with variables, math, associative arrays, and `BEGIN`/`END` aggregations.",
      "grep ERROR app.log | awk '{sum+=\$3} END {print sum}'",
      "`grep` filters, `sed` edits streams, `awk` computes columnar fields & aggregates."
    ),
    LinuxInterviewQuestion(
      "liq_10", 10, "Text & Shell", "Intermediate",
      "Why must Bash variable expansions like `\"\$file\"` almost always be double-quoted?",
      "Unquoted expansions undergo Word Splitting (splitting on `\$IFS` spaces/tabs) and Pathname Globbing (`*`, `?`, `[...]`). Double-quoting preserves exact single-argument strings even with spaces or special characters.",
      "for f in *.txt; do mv -n \"\$f\" \"backup_\$f\"; done",
      "Double quotes prevent word splitting and accidental wildcard expansion."
    ),
    LinuxInterviewQuestion(
      "liq_11", 11, "Text & Shell", "Intermediate",
      "Explain every flag in `set -euo pipefail`.",
      "`-e` exits immediately when an unchecked command fails; `-u` treats unset variable reads as errors instead of empty strings; `-o pipefail` returns the rightmost non-zero exit code across pipelines instead of masking upstream crashes behind a succeeding tail command.",
      "set -euo pipefail",
      "Essential strict safety header for production Bash automation."
    ),
    LinuxInterviewQuestion(
      "liq_12", 12, "Text & Shell", "Intermediate",
      "When should you prefer `[[ ... ]]` over POSIX `[ ... ]` in Bash scripts?",
      "In Bash scripts (`#!/usr/bin/env bash`), `[[ ... ]]` prevents word splitting on unquoted operands, supports `&&`/`||` inside the brackets, regex `=~`, and glob pattern matching. Use `[ ... ]` only when targeting strict `/bin/sh` POSIX portability.",
      "[[ \"\$env\" == prod* && -n \"\$token\" ]]",
      "`[[ ]]` eliminates common quoting traps inside Bash conditionals."
    ),
    LinuxInterviewQuestion(
      "liq_13", 13, "Text & Shell", "Advanced",
      "Why is `find ... -print0 | xargs -0` critical when automating file operations?",
      "Valid Unix filenames can contain spaces, quotes, and even newlines. Null-delimited output (`\\0` is the only byte forbidden in Linux paths) paired with `xargs -0` parses every path losslessly.",
      "find /data -type f -name '*.log' -print0 | xargs -0 gzip",
      "`\\0` delimiter handles spaces and newlines in filenames cleanly."
    ),
    LinuxInterviewQuestion(
      "liq_14", 14, "Text & Shell", "Intermediate",
      "How do you pass multiple arguments safely in Bash using `\"\$@\"` vs `\"\$*\"`?",
      "`\"\$@\"` expands each positional parameter as an independent quoted word (`\"\$1\" \"\$2\"`), preserving embedded spaces. `\"\$*\"` joins all arguments into a single word separated by the first character of `IFS`.",
      "run_wrapper() { exec \"\$@\"; }",
      "Use `\"\$@\"` almost everywhere when forwarding CLI arguments."
    ),
    LinuxInterviewQuestion(
      "liq_15", 15, "Processes & Admin", "Beginner",
      "Contrast `SIGTERM (15)` vs `SIGKILL (9)` during service shutdown.",
      "`SIGTERM` politely requests termination so the process can flush buffers, close DB connections, and remove locks via a signal handler. `SIGKILL` is intercepted directly by the kernel, destroying the process instantly with no cleanup hook.",
      "kill -TERM <pid> && sleep 3 && kill -KILL <pid>",
      "Always try `SIGTERM` before escalating to non-catchable `SIGKILL`."
    ),
    LinuxInterviewQuestion(
      "liq_16", 16, "Processes & Admin", "Intermediate",
      "Distinguish Zombie (`Z`) processes from Orphan processes.",
      "An orphan's parent exited first, so PID 1 (`systemd`) adopts and reaps it normally. A zombie (`Z`) has already terminated, freeing RAM/FDs, yet retains a PID table slot waiting for its still-running parent to call `wait()`/`waitpid()`.",
      "ps -eo pid,ppid,stat,comm | awk '\$3 ~ /Z/'",
      "Orphans get adopted by PID 1; zombies wait for an un-reaped parent."
    ),
    LinuxInterviewQuestion(
      "liq_17", 17, "Processes & Admin", "Intermediate",
      "What are the 3 numbers shown in `uptime` Load Average (`0.85, 1.40, 2.10`)?",
      "Exponentially damped averages over 1, 5, and 15 minutes representing runnable (`R`) PLUS uninterruptible disk/I/O-waiting (`D`) tasks. Divide by core count (`nproc`) to judge saturation: `4.0` on a 4-core host ~ 100% capacity.",
      "uptime && nproc",
      "Interpret load average relative to `nproc` and check `D` I/O wait if high."
    ),
    LinuxInterviewQuestion(
      "liq_18", 18, "Processes & Admin", "Intermediate",
      "How do you debug a failing systemd service cleanly?",
      "Inspect `systemctl status <unit>` for exit code/MainPID, query structured journal logs via `journalctl -u <unit> -e -n 50`, verify unit syntax with `systemd-analyze verify`, and reload edits via `systemctl daemon-reload`.",
      "journalctl -u api.service -b --no-pager",
      "`systemctl status` + `journalctl -u` isolate root causes quickly."
    ),
    LinuxInterviewQuestion(
      "liq_19", 19, "Processes & Admin", "Advanced",
      "How does Linux Copy-on-Write (`CoW`) make `fork()` fast?",
      "`fork()` initially shares the parent's physical memory pages between parent and child marked read-only. Only when either process writes to a page does the kernel allocate and copy that single 4 KiB page.",
      "cat /proc/self/smaps | head -n 15",
      "`fork()` avoids cloning gigabytes upfront via page-fault Copy-on-Write."
    ),
    LinuxInterviewQuestion(
      "liq_20", 20, "Processes & Admin", "Intermediate",
      "Why does Linux often show tiny `free` RAM in `free -h` while running smoothly?",
      "Unused RAM is wasted RAM—Linux transparently uses idle memory as disk **page cache** (`buff/cache`) to speed reads and immediately reclaims it when applications allocate memory. Always monitor `available`, not `free`.",
      "free -h && awk '/MemAvailable/' /proc/meminfo",
      "Monitor `available` memory (`MemAvailable`), not `free`."
    ),
    LinuxInterviewQuestion(
      "liq_21", 21, "Networking & Security", "Intermediate",
      "What diagnostic workflow do you follow when a Linux server cannot reach an external HTTPS endpoint?",
      "Layer by layer: (1) local interface/IP (`ip addr`, `ip route`), (2) gateway reachability (`ping`), (3) DNS resolution (`dig`/`resolvectl`), (4) TCP port/firewall (`ss -tuln`, `nc -zv`, `nft list ruleset`), and (5) TLS/HTTP response (`curl -Iv`).",
      "ip route && dig +short example.com && curl -Iv https://example.com",
      "Walk up OSI layers: Interface/Route -> DNS -> TCP -> TLS/HTTP."
    ),
    LinuxInterviewQuestion(
      "liq_22", 22, "Networking & Security", "Intermediate",
      "Explain SSH local port forwarding (`-L`) vs remote forwarding (`-R`).",
      "`ssh -L 8080:127.0.0.1:5432 host` listens locally on `8080` and tunnels securely to remote DB `5432`. `ssh -R 9000:127.0.0.1:3000 host` exposes your local port `3000` on the remote jump host's port `9000`.",
      "ssh -N -L 5433:127.0.0.1:5432 bastion",
      "`-L` brings a remote service to localhost; `-R` exposes localhost remotely."
    ),
    LinuxInterviewQuestion(
      "liq_23", 23, "Networking & Security", "Advanced",
      "How do SELinux / AppArmor differ from standard `rwx` DAC permissions?",
      "Standard Unix `rwx` is Discretionary Access Control (DAC)—if root or a compromised daemon owns a file, DAC allows access. SELinux/AppArmor add Mandatory Access Control (MAC), confining processes by security context/profile so even an exploited root web worker cannot read `/etc/shadow`.",
      "sestatus || aa-status",
      "MAC enforces process-level confinement independently of Unix user IDs."
    ),
    LinuxInterviewQuestion(
      "liq_24", 24, "Networking & Security", "Intermediate",
      "What are essential steps to harden OpenSSH on a public Linux server?",
      "Disable password authentication (`PasswordAuthentication no`), forbid direct root login (`PermitRootLogin no`), enforce Ed25519 keys, constrain `AllowUsers`, apply `fail2ban` + UFW/nftables rate limits, and keep `openssh-server` patched.",
      "sshd -T | grep -E 'passwordauthentication|permitrootlogin'",
      "`sshd -T` validates effective runtime SSH settings cleanly."
    ),
    LinuxInterviewQuestion(
      "liq_25", 25, "C System Programming", "Advanced",
      "Compare POSIX `open()`/`read()`/`write()` vs C stdio `fopen()`/`fread()`/`fwrite()`.",
      "`open()`/`read()`/`write()` are unbuffered OS syscalls returning file descriptors (`int`), required for non-blocking I/O, `poll`/`epoll`, `flock`, and `pipe()`/`socket()`. `fopen()` wraps an FD inside `FILE*` with user-space buffering to slash syscall frequency on sequential text/binary streams.",
      "int fd = open(path, O_RDONLY | O_CLOEXEC);",
      "Use syscalls for FDs/sockets/multiplexing; use `FILE*` for buffered stream I/O."
    ),
    LinuxInterviewQuestion(
      "liq_26", 26, "C System Programming", "Advanced",
      "What is `O_CLOEXEC` and why does every multi-threaded C server open descriptors with it?",
      "`O_CLOEXEC` atomically marks an FD `FD_CLOEXEC` at creation time so any concurrent thread calling `fork() + execve()` automatically closes that FD in the new program, preventing sensitive descriptor/socket leaks.",
      "open(\"/etc/secret\", O_RDONLY | O_CLOEXEC);",
      "Always attach `O_CLOEXEC`/`SOCK_CLOEXEC`/`epoll_create1(EPOLL_CLOEXEC)`."
    ),
    LinuxInterviewQuestion(
      "liq_27", 27, "C System Programming", "Advanced",
      "Explain why `sigaction()` is preferred over legacy `signal()` in Linux C programs.",
      "`signal()` semantics vary across Unix implementations (some reset the handler to `SIG_DFL` after one delivery, creating race windows). `sigaction()` reliably keeps the handler installed, masks chosen signals during execution, and supports `SA_RESTART` / `SA_SIGINFO`.",
      "sigaction(SIGTERM, &sa, NULL);",
      "`sigaction()` provides portable, race-free POSIX signal semantics."
    ),
    LinuxInterviewQuestion(
      "liq_28", 28, "C System Programming", "Advanced",
      "How can you avoid deadlocks when locking two mutexes (`mtxA` and `mtxB`) across multiple threads?",
      "Enforce a strict global lock ordering rule across all code paths (always lock lowest address or canonical ID first, `A` then `B`) or use `pthread_mutex_trylock` with backoff. Never mix `lock(A)->lock(B)` in Thread 1 with `lock(B)->lock(A)` in Thread 2.",
      "pthread_mutex_lock(&a); pthread_mutex_lock(&b);",
      "Consistent global lock hierarchy eliminates circular wait deadlocks."
    ),
    LinuxInterviewQuestion(
      "liq_29", 29, "C System Programming", "Advanced",
      "Compare `mmap(MAP_SHARED)` vs Unix `pipe()` for inter-process communication.",
      "`pipe()` copies bytes through a kernel ring buffer cleanly with built-in stream framing/EOF semantics. `mmap(MAP_SHARED)` maps identical physical RAM frames into both address spaces for zero-copy high-bandwidth sharing, though processes must supply explicit synchronization (e.g., `sem_t`).",
      "mmap(NULL, sz, PROT_READ | PROT_WRITE, MAP_SHARED | MAP_ANONYMOUS, -1, 0);",
      "`pipe()` simplifies byte streams; `mmap` delivers zero-copy shared memory."
    ),
    LinuxInterviewQuestion(
      "liq_30", 30, "C System Programming", "Advanced",
      "How do `namespaces` and `cgroups v2` work together inside Linux containers?",
      "Kernel **namespaces** (`pid`, `net`, `mnt`, `ipc`, `uts`, `user`) isolate *what a process can see*, giving each container its own PID 1 and network interface. **cgroups v2** enforce *how much hardware a group may consume* (CPU quotas, `memory.max`, I/O weight).",
      "ls -la /proc/self/ns/ && cat /proc/self/cgroup",
      "Containers = Linux kernel Namespaces (isolation) + Cgroups (resource limits)."
    )
  )
}
