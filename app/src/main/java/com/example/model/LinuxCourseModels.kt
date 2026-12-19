package com.example.model

import com.example.network.InteractiveSessionState

enum class LinuxCourseTab(val label: String) {
  HOME("Home"),
  LESSONS("376 Topics"),
  COMMANDS("Commands Ref"),
  PROGRAMS("35 Programs"),
  PROJECTS("15 Projects"),
  PRACTICE("Practice"),
  QUIZ("Quizzes"),
  INTERVIEW("Interview Q&A"),
  COMPILER("Linux Terminal")
}

enum class LinuxLevel(val label: String) {
  BEGINNER("Beginner"),
  INTERMEDIATE("Intermediate"),
  ADVANCED("Advanced"),
  EXPERT("Expert")
}

enum class LinuxModule(
  val number: Int,
  val title: String,
  val shortLabel: String,
  val levelRangeLabel: String,
  val topicRangeLabel: String,
  val description: String
) {
  MODULE_1(
    1,
    "Linux Fundamentals",
    "1. Fundamentals",
    "Beginner",
    "Topics 1-20",
    "Linux origins, kernel & shell roles, major distributions, open source philosophy, and OS architecture."
  ),
  MODULE_2(
    2,
    "Linux Architecture and File System",
    "2. Architecture & FS",
    "Beginner",
    "Topics 21-44",
    "User vs kernel space, FHS directories (/etc, /var, /proc, /sys, /dev), paths, inodes, permissions, and links."
  ),
  MODULE_3(
    3,
    "Complete Linux Commands",
    "3. Core Commands",
    "Beginner",
    "Topics 45-80",
    "Essential navigation, file inspection, system identification, manual pages, storage usage, and mounts."
  ),
  MODULE_4(
    4,
    "File and Directory Management",
    "4. File Management",
    "Beginner",
    "Topics 81-103",
    "CRUD operations, chmod/chown/chgrp/umask, symbolic & hard links, and tar/gzip/zip archive workflows."
  ),
  MODULE_5(
    5,
    "Linux Text Processing",
    "5. Text Processing",
    "Intermediate",
    "Topics 104-125",
    "Stream editing and Unix pipelines with grep, awk, sed, cut, sort, uniq, tr, wc, diff, comm, xargs, and regex."
  ),
  MODULE_6(
    6,
    "Shell Programming Fundamentals",
    "6. Shell Basics",
    "Intermediate",
    "Topics 126-144",
    "Shebangs, variables, quoting, read input, arithmetic, exit codes, test/[[ ]], if-else, case, and loops."
  ),
  MODULE_7(
    7,
    "Advanced Bash Programming",
    "7. Advanced Bash",
    "Intermediate",
    "Topics 145-175",
    "Functions, local scope, arrays, associative arrays, string/parameter expansion, traps, heredocs, getopts, and strict mode."
  ),
  MODULE_8(
    8,
    "Linux Process Management",
    "8. Processes",
    "Intermediate",
    "Topics 176-195",
    "Process lifecycle, PIDs/PPIDs, ps/top/htop, foreground/background jobs, signals, kill, nice, nohup, and systemd."
  ),
  MODULE_9(
    9,
    "User and Group Management",
    "9. Users & Groups",
    "Intermediate",
    "Topics 196-210",
    "passwd/shadow/group databases, useradd/usermod/userdel, sudoers least privilege, su/sudo, and password aging."
  ),
  MODULE_10(
    10,
    "Linux System Administration",
    "10. SysAdmin",
    "Intermediate",
    "Topics 211-233",
    "Package managers (apt/dnf), systemd units, journalctl logs, cron/timers, LVM, swap, boot sequence, and performance tuning."
  ),
  MODULE_11(
    11,
    "Linux Networking",
    "11. Networking",
    "Advanced",
    "Topics 234-252",
    "TCP/IP stack, ip/ss/ping/traceroute/dig/curl, DNS resolution, SSH keys, SCP/rsync, netplan, and packet diagnostics."
  ),
  MODULE_12(
    12,
    "Linux Security",
    "12. Security",
    "Advanced",
    "Topics 253-265",
    "Principle of least privilege, UFW/nftables firewalls, SSH hardening, fail2ban, SELinux/AppArmor, GPG, and auditing."
  ),
  MODULE_13(
    13,
    "Linux System Programming with C",
    "13. C Systems",
    "Advanced",
    "Topics 266-290",
    "POSIX syscalls in C: open/read/write, stat, fork/exec/wait, pipes, FIFOs, signals, POSIX threads, mutexes, and sockets."
  ),
  MODULE_14(
    14,
    "Advanced Linux Programming",
    "14. Adv. Programming",
    "Advanced",
    "Topics 291-308",
    "IPC mechanisms, shared memory, select/epoll multiplexing, Makefiles, GDB/Valgrind debugging, profiling, and CI shell tooling."
  ),
  MODULE_15(
    15,
    "Linux Practical Programs",
    "15. Practical Code",
    "Advanced",
    "Topics 309-343",
    "35 hands-on runnable Bash and C systems programs covering text analytics, backups, monitors, and POSIX utilities."
  ),
  MODULE_16(
    16,
    "Advanced Real-World Projects",
    "16. Real Projects",
    "Advanced",
    "Topics 344-358",
    "15 production-oriented Bash & C capstone tools with architecture, test inputs, and live Judge0 verification."
  ),
  MODULE_17(
    17,
    "Git & Linux Developer Workflow",
    "17. Git & Dev",
    "Beg. to Expert",
    "Topics 359-370",
    "Git setup & SSH keys, branching, rebasing, patch workflows, git bisect, internals, GNU Make, hooks, and worktrees."
  )
}

data class LinuxTermItem(
  val term: String,
  val meaning: String
)

data class LinuxClassificationItem(
  val name: String,
  val description: String
)

data class LinuxCommandOption(
  val flag: String,
  val description: String
)

data class LinuxLineExplanation(
  val line: String,
  val explanation: String
)

data class LinuxLessonInterviewQa(
  val question: String,
  val answer: String
)

data class LinuxLessonMcq(
  val question: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
)

data class LinuxLesson(
  val id: String,
  val number: Int,
  val module: LinuxModule,
  val level: LinuxLevel,
  val topicName: String,
  val introduction: String,
  val definition: String,
  val detailedExplanation: String,
  val completeConceptInfo: String,
  val importantTerminology: List<LinuxTermItem>,
  val typesAndClassifications: List<LinuxClassificationItem>,
  val workingPrinciples: String,
  val architectureSummary: String,
  val syntax: String,
  val commandDescription: String,
  val commandOptions: List<LinuxCommandOption>,
  val codeLanguage: CompilerLanguage = CompilerLanguage.BASH,
  val workingProgram: String,
  val sampleInput: String,
  val sampleStdin: String = "",
  val expectedOutput: String,
  val lineByLineExplanation: List<LinuxLineExplanation>,
  val realWorldApplications: List<String>,
  val advantages: List<String>,
  val disadvantages: List<String>,
  val commonErrors: List<String>,
  val troubleshooting: List<String>,
  val importantNotes: List<String>,
  val interviewQuestions: List<LinuxLessonInterviewQa>,
  val practiceQuestions: List<String>,
  val mcqs: List<LinuxLessonMcq>
)

data class LinuxOverviewSection(
  val title: String,
  val summary: String,
  val bullets: List<String>
)

data class LinuxComparisonRow(
  val aspect: String,
  val linuxValue: String,
  val comparisonValue: String
)

data class LinuxOverviewInfo(
  val courseSubtitle: String,
  val sections: List<LinuxOverviewSection>,
  val osComparisons: List<LinuxComparisonRow>,
  val terminalEnvironmentNote: String
)

data class LinuxCommandEntry(
  val id: String,
  val command: String,
  val category: String,
  val summary: String,
  val syntax: String,
  val options: List<LinuxCommandOption>,
  val runnableExample: String,
  val sampleStdin: String = "",
  val expectedOutput: String
)

enum class LinuxProgramCategory(val label: String) {
  BASH_AUTOMATION("Bash & Automation"),
  TEXT_DATA("Text & Logs"),
  SYSTEM_ADMIN("Admin & Diagnostics"),
  C_SYSTEMS("C System Calls")
}

data class LinuxPracticalProgram(
  val id: String,
  val number: Int,
  val title: String,
  val category: LinuxProgramCategory,
  val level: LinuxLevel,
  val language: CompilerLanguage,
  val problemDescription: String,
  val sourceCode: String,
  val sampleInput: String,
  val sampleStdin: String,
  val expectedOutput: String,
  val explanation: String
)

data class LinuxPracticalProject(
  val id: String,
  val number: Int,
  val title: String,
  val difficulty: String,
  val language: CompilerLanguage,
  val overview: String,
  val objective: String,
  val architecture: String,
  val requiredTools: List<String>,
  val sourceCode: String,
  val sampleStdin: String,
  val stepByStepExplanation: List<String>,
  val expectedResult: String,
  val realWorldApplications: List<String>
)

enum class LinuxPracticeDifficulty(val label: String) {
  EASY("Easy"),
  MEDIUM("Medium"),
  HARD("Hard")
}

data class LinuxTestCase(
  val label: String,
  val stdin: String,
  val expectedOutput: String
)

data class LinuxPracticeProblem(
  val id: String,
  val number: Int,
  val title: String,
  val topicTag: String,
  val difficulty: LinuxPracticeDifficulty,
  val language: CompilerLanguage,
  val problemStatement: String,
  val inputFormat: String,
  val outputFormat: String,
  val starterCode: String,
  val solutionCode: String,
  val testCases: List<LinuxTestCase>,
  val explanation: String
)

data class LinuxTestCaseResult(
  val label: String,
  val stdin: String,
  val expectedOutput: String,
  val actualOutput: String,
  val passed: Boolean,
  val errorMessage: String = "",
  val executionTimeSeconds: String? = null,
  val memoryKb: Int? = null
)

data class LinuxQuizQuestion(
  val id: String,
  val number: Int,
  val level: LinuxLevel,
  val moduleTag: String,
  val question: String,
  val codeSnippet: String? = null,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
)

data class LinuxInterviewQuestion(
  val id: String,
  val number: Int,
  val category: String,
  val difficulty: String,
  val question: String,
  val answer: String,
  val commandOrCodeExample: String? = null,
  val keyTakeaway: String
)

data class LinuxPracticeHistoryEntry(
  val problemId: String,
  val problemTitle: String,
  val passedCount: Int,
  val totalCount: Int,
  val timestampMillis: Long
)

data class LinuxBatchInputCase(
  val id: String,
  val label: String,
  val stdin: String
)

data class LinuxTerminalUiState(
  val selectedLanguage: CompilerLanguage = CompilerLanguage.BASH,
  val compilerVersion: String = CompilerLanguage.BASH.defaultCompilerVersion,
  val code: String = CompilerLanguage.BASH.starterCode,
  val stdin: String = "",
  val isBatchMode: Boolean = false,
  val batchCases: List<LinuxBatchInputCase> = listOf(
    LinuxBatchInputCase("tc_1", "Input 1", "Linux"),
    LinuxBatchInputCase("tc_2", "Input 2", "Ubuntu")
  ),
  val batchResults: List<LinuxTestCaseResult> = emptyList(),
  val isRunning: Boolean = false,
  val wasCancelledByUser: Boolean = false,
  val programOutput: String = "",
  val compilerError: String = "",
  val runtimeError: String = "",
  val statusDescription: String = "",
  val executionTimeSeconds: String? = null,
  val memoryKb: Int? = null,
  val exitStatus: String? = null,
  val selectedSampleTitle: String = "Starter",
  val statusMessage: String? = null,
  val interactiveSession: InteractiveSessionState = InteractiveSessionState()
)

data class LinuxCourseProgress(
  val completedLessonIds: Set<String> = emptySet(),
  val bookmarkedLessonIds: Set<String> = emptySet(),
  val completedProgramIds: Set<String> = emptySet(),
  val completedProjectIds: Set<String> = emptySet(),
  val solvedPracticeIds: Set<String> = emptySet(),
  val answeredQuizIds: Set<String> = emptySet(),
  val correctQuizIds: Set<String> = emptySet(),
  val beginnerQuizBest: Int = 0,
  val intermediateQuizBest: Int = 0,
  val advancedQuizBest: Int = 0,
  val expertQuizBest: Int = 0,
  val lastOpenedLessonId: String = "linux_t_001",
  val practiceHistory: List<LinuxPracticeHistoryEntry> = emptyList(),
  val savedScripts: List<CSavedProgram> = emptyList()
)
