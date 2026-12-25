package com.example.data

import com.example.model.LinuxComparisonRow
import com.example.model.LinuxOverviewInfo
import com.example.model.LinuxOverviewSection

object LinuxOverviewData {
  val overviewInfo = LinuxOverviewInfo(
    courseSubtitle = "A complete 17-module, 376-topic mastery track (16 core Linux modules + Git workflow) from Linux foundations and command pipelines to Bash automation, system administration, networking, security, and POSIX C systems programming.",
    sections = listOf(
      LinuxOverviewSection(
        title = "1. Introduction to Linux",
        summary = "Linux is a free, open-source, Unix-like operating system kernel and ecosystem that powers modern cloud servers, supercomputers, embedded hardware, and Android devices.",
        bullets = listOf(
          "Built around a multi-user, multitasking architecture designed for stability, security, and high throughput.",
          "Runs over 96% of top production web servers, 100% of TOP500 supercomputers, and nearly all cloud container platforms (Docker/Kubernetes).",
          "Combines the Linux kernel with GNU userland tools (bash, coreutils, gcc), package managers, and optional desktop environments."
        )
      ),
      LinuxOverviewSection(
        title = "2. History of Linux",
        summary = "Linux emerged in 1991 from the convergence of the GNU free software movement and Linus Torvalds' hobby kernel project at the University of Helsinki.",
        bullets = listOf(
          "1983: Richard Stallman launched the GNU Project to create a free Unix-compatible OS (GCC, Bash, glibc, coreutils).",
          "1991: Linus Torvalds announced Linux 0.01 on comp.os.minix, combining his kernel with GNU utilities under GPLv2.",
          "1993–2000s: Early distributions (Slackware, Debian, Red Hat) standardized packaging; enterprise adoption exploded across data centers.",
          "2008–Present: Android, AWS/cloud virtualization, containers, and Git transformed Linux into the foundation of global computing."
        )
      ),
      LinuxOverviewSection(
        title = "3. Features of Linux",
        summary = "Linux stands out for portability, strict permission isolation, modular automation, and rock-solid uptime without forced reboots.",
        bullets = listOf(
          "Open Source (GPLv2): Anyone can inspect, audit, patch, and compile kernel and userland source code.",
          "Multi-User & Multitasking: True per-UID/GID memory protection and preemptive CFS/EEVDF CPU scheduling.",
          "Everything Is a File: Disks, pipes, sockets, terminals, and kernel metrics (/proc) share uniform open/read/write semantics.",
          "Portable & Lightweight: Scales smoothly from 16 MB IoT boards and Raspberry Pis to 1,000-core enterprise servers.",
          "Composable CLI Tools: Small single-purpose commands chain effortlessly via pipes (|) and text streams."
        )
      ),
      LinuxOverviewSection(
        title = "4. Linux Architecture",
        summary = "Linux cleanly separates hardware, kernel privilege, system libraries, shells, and user applications into layered rings.",
        bullets = listOf(
          "Hardware Layer: CPU, RAM, NVMe disks, NICs, GPUs, and peripherals.",
          "Kernel Space (Ring 0): Manages process scheduling, virtual memory, VFS filesystems, device drivers, and network stacks.",
          "System Call Interface & glibc: Controlled trap boundary (open, read, fork, execve, socket) bridging user code to kernel services.",
          "User Space (Ring 3): Shells (bash/zsh), daemons (systemd, sshd), compilers (gcc), and applications running safely without raw hardware access."
        )
      ),
      LinuxOverviewSection(
        title = "5. Linux Distributions",
        summary = "A Linux distribution (distro) bundles the Linux kernel with curated userland packages, init systems, installers, and security updates.",
        bullets = listOf(
          "Debian Family (Ubuntu, Debian, Linux Mint, Kali): Uses .deb packages and apt; renowned for stability, cloud images, and massive docs.",
          "Red Hat / RPM Family (RHEL, Fedora, Rocky Linux, AlmaLinux): Uses .rpm packages and dnf; standard in enterprise & DevOps.",
          "Arch Family (Arch Linux, Manjaro): Rolling release with pacman and the Arch Wiki for cutting-edge customization.",
          "Container & Lightweight (Alpine Linux): Tiny ~5 MB musl + BusyBox images widely used in Docker microservices."
        )
      ),
      LinuxOverviewSection(
        title = "6. Advantages and Disadvantages",
        summary = "Understanding both strengths and operational trade-offs prepares you to choose Linux effectively for servers, workstations, or embedded targets.",
        bullets = listOf(
          "Advantages: Zero licensing fees, unmatched security & uptime, scriptable automation, low hardware overhead, and transparent open source.",
          "Advantages: Native toolchain support for Docker, Kubernetes, C/C++, Python, Go, Rust, and AI/ML GPU clusters.",
          "Disadvantages: Steeper CLI learning curve for beginners used strictly to graphical wizards.",
          "Disadvantages: Some proprietary desktop creative suites and commercial PC games lack native Linux binaries."
        )
      ),
      LinuxOverviewSection(
        title = "7. Linux File System",
        summary = "Unlike drive letters (C:\\, D:\\), Linux mounts all storage under a single unified root hierarchy `/` governed by the Filesystem Hierarchy Standard (FHS).",
        bullets = listOf(
          "/bin & /usr/bin: Essential user binaries (ls, cat, bash, grep); /sbin holds admin tools.",
          "/etc: Host-wide plain-text configuration files (passwd, fstab, ssh/sshd_config).",
          "/home & /root: Personal user directories (/home/student) vs privileged superuser home.",
          "/var & /tmp: Variable logs/caches (/var/log) and world-writable temporary scratch space (/tmp with sticky bit).",
          "/proc, /sys & /dev: Virtual/device filesystems exposing live processes, hardware trees, and block/tty nodes."
        )
      ),
      LinuxOverviewSection(
        title = "8. Linux Kernel",
        summary = "The Linux kernel is the monolithic, modular core loaded at boot that arbitrates every CPU cycle, memory page, file access, and network packet.",
        bullets = listOf(
          "Process Scheduler: Time-slices CPU cores fairly across thousands of runnable threads and processes.",
          "Memory Manager: Implements virtual memory, paging, Copy-on-Write fork(), and page cache acceleration.",
          "Virtual File System (VFS): Abstracts ext4, XFS, Btrfs, NFS, and procfs behind uniform POSIX calls.",
          "Loadable Kernel Modules (.ko): Dynamically insert/remove hardware drivers and filesystems via modprobe without rebooting."
        )
      ),
      LinuxOverviewSection(
        title = "9. Shell and Terminal",
        summary = "The terminal emulator provides the text window/TTY interface, while the shell (such as Bash) parses commands, expands variables, and spawns processes.",
        bullets = listOf(
          "Terminal (TTY / PTY): Captures keyboard input and renders stdout/stderr text streams with colors and prompts.",
          "Shell (Bash, sh, zsh): Command interpreter supporting pipelines (|), redirection (>, >>, 2>&1), variables, loops, and functions.",
          "Exit Codes ($?): Every Linux command returns 0 on success or 1–255 on error so scripts can branch reliably.",
          "Pbrain Dual Environment: Practice interactive VFS commands in the Simulator AND run real Bash 5.0 scripts in isolated containers."
        )
      ),
      LinuxOverviewSection(
        title = "10. Linux Applications",
        summary = "Linux underpins nearly every modern engineering domain from cloud microservices and cybersecurity labs to AI training and mobile OSes.",
        bullets = listOf(
          "Cloud & DevOps: Docker containers, Kubernetes nodes, Terraform/Ansible runners, and CI/CD pipelines.",
          "Web & Databases: Nginx, Apache, PostgreSQL, Redis, and Kafka run primarily on Linux hosts.",
          "Cybersecurity & Forensics: Packet capture, firewalling (nftables/ufw), log auditing, and penetration testing (Kali).",
          "Embedded, Edge & Supercomputing: Android smartphones, routers, automotive infotainment, robotics, and GPU clusters."
        )
      ),
      LinuxOverviewSection(
        title = "11. Linux vs Windows",
        summary = "Linux and Windows follow fundamentally different philosophies in licensing, filesystem organization, permissions, and automation workflows.",
        bullets = listOf(
          "Interface & Automation: Linux treats CLI/SSH and composable text pipes as first-class; Windows emphasizes GUI settings and object-based PowerShell.",
          "Security Model: Linux enforces strict UID/GID + rwx DAC and MAC (SELinux/AppArmor) with minimal default attack surface.",
          "Updates & Control: Linux updates packages centrally (apt/dnf) almost always without disrupting running workloads."
        )
      )
    ),
    osComparisons = listOf(
      LinuxComparisonRow("Kernel & Licensing", "Open-source GPLv2 Linux kernel", "Proprietary Windows NT / macOS hybrid XNU"),
      LinuxComparisonRow("Filesystem Layout", "Unified `/` tree (FHS: /etc, /var, /proc)", "Drive letters C:\\, D:\\ on Windows"),
      LinuxComparisonRow("Automation Shell", "Bash/sh pipelines & POSIX utilities", "PowerShell / CMD on Windows"),
      LinuxComparisonRow("Access Model", "UID/GID, rwx bits, sudo least privilege", "ACLs / UAC elevation prompts"),
      LinuxComparisonRow("Package Ecosystem", "apt, dnf, pacman, flatpak repositories", "WinGet / Store / Homebrew"),
      LinuxComparisonRow("Case Sensitivity", "Case-sensitive (`File.txt` != `file.txt`)", "Case-insensitive by default on Windows NTFS"),
      LinuxComparisonRow("Primary Workload", "Cloud servers, containers, DevOps, embedded", "Enterprise desktop productivity & gaming")
    ),
    terminalEnvironmentNote = "Execution Honesty Notice: Pbrain provides TWO clearly labeled environments: (1) The Interactive CLI Practice Simulator runs a safe in-memory Linux virtual filesystem (Simulation Mode) for instant navigation, file CRUD, chmod/chown, ps/jobs/kill, and guided missions; (2) Real Bash 5.0 & GCC 14.1.0 execution runs inside isolated non-root Judge0 Linux containers with dangerous host operations blocked."
  )
}
