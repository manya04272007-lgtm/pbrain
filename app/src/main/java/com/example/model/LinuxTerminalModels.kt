package com.example.model

sealed interface LinuxFsNode {
  val name: String
  val permissions: String
  val owner: String
  val modifiedLabel: String

  data class Directory(
    override val name: String,
    override val permissions: String = "rwxr-xr-x",
    override val owner: String = "student",
    override val modifiedLabel: String = "May 12 09:30",
    val children: Map<String, LinuxFsNode> = emptyMap()
  ) : LinuxFsNode

  data class File(
    override val name: String,
    override val permissions: String = "rw-r--r--",
    override val owner: String = "student",
    override val modifiedLabel: String = "May 12 09:30",
    val content: String = ""
  ) : LinuxFsNode {
    val sizeBytes: Int
      get() = content.toByteArray().size
  }
}

enum class LinuxTerminalExecutionMode(val label: String, val badgeText: String) {
  SIMULATED_SANDBOX(
    label = "Simulation Sandbox",
    badgeText = "Simulated Linux VFS • Stateful local sandbox"
  ),
  REAL_BASH_CONTAINER(
    label = "Real Bash Shell",
    badgeText = "Real GNU Bash 5.0 • Isolated Non-Root Container"
  )
}

data class SimulatedBgJob(
  val jobId: Int,
  val pid: Int,
  val status: String,
  val command: String
)

data class TerminalLine(
  val id: Long,
  val prompt: String? = null,
  val commandText: String? = null,
  val outputText: String = "",
  val errorText: String = "",
  val isError: Boolean = false,
  val exitCode: Int = 0,
  val isSystemBanner: Boolean = false,
  val modeBadge: String? = null
)

data class LinuxPracticeMission(
  val id: String,
  val number: Int,
  val title: String,
  val category: String,
  val difficulty: String,
  val instruction: String,
  val exampleHint: String,
  val commandTemplate: String
)

data class LinuxCommandDoc(
  val command: String,
  val category: String,
  val summary: String,
  val example: String
)

data class MockTerminalState(
  val root: LinuxFsNode.Directory,
  val currentPath: List<String> = listOf("home", "student"),
  val previousPath: List<String> = listOf("home", "student"),
  val user: String = "student",
  val host: String = "pbrain",
  val commandHistory: List<String> = emptyList(),
  val outputLines: List<TerminalLine> = emptyList(),
  val lastExitCode: Int = 0,
  val completedMissionIds: Set<String> = emptySet(),
  val nextLineId: Long = 1L,
  val envVars: Map<String, String> = mapOf(
    "SHELL" to "/bin/bash",
    "TERM" to "xterm-256color",
    "LANG" to "C.UTF-8"
  ),
  val simulatedJobs: List<SimulatedBgJob> = listOf(
    SimulatedBgJob(1, 204, "Running", "pbrain-worker --watch"),
    SimulatedBgJob(2, 219, "Running", "log-tailer ~/logs/server.log")
  )
) {
  fun absoluteWorkingDir(): String {
    return if (currentPath.isEmpty()) "/" else "/" + currentPath.joinToString("/")
  }

  fun displayWorkingDir(): String {
    val abs = absoluteWorkingDir()
    val home = "/home/$user"
    return when {
      abs == home -> "~"
      abs.startsWith("$home/") -> "~" + abs.removePrefix(home)
      else -> abs
    }
  }

  fun promptString(): String = "$user@$host:${displayWorkingDir()}$ "
}

data class LinuxExecutionResult(
  val nextState: MockTerminalState,
  val exitCode: Int,
  val outputText: String,
  val isError: Boolean,
  val validationSummary: String,
  val newlyCompletedMissionIds: List<String>
)
