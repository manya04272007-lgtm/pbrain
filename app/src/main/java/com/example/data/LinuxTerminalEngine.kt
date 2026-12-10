package com.example.data

import com.example.model.LinuxCommandDoc
import com.example.model.LinuxExecutionResult
import com.example.model.LinuxFsNode
import com.example.model.LinuxPracticeMission
import com.example.model.MockTerminalState
import com.example.model.TerminalLine

object LinuxTerminalEngine {

  private const val HOME_USER = "student"

  val missions: List<LinuxPracticeMission> = listOf(
    LinuxPracticeMission(
      id = "mission_pwd",
      number = 1,
      title = "Check Location",
      category = "Navigation",
      difficulty = "Beginner",
      instruction = "Print your current working directory path using the pwd command.",
      exampleHint = "Type pwd and press Run to view your absolute directory path.",
      commandTemplate = "pwd"
    ),
    LinuxPracticeMission(
      id = "mission_ls_hidden",
      number = 2,
      title = "Reveal Hidden Files",
      category = "Navigation",
      difficulty = "Beginner",
      instruction = "List all files including hidden dotfiles (like .bashrc) in long format.",
      exampleHint = "Use ls -la or ls -a to reveal hidden entries starting with a dot.",
      commandTemplate = "ls -la"
    ),
    LinuxPracticeMission(
      id = "mission_cd_logs",
      number = 3,
      title = "Enter logs Directory",
      category = "Navigation",
      difficulty = "Beginner",
      instruction = "Change your current working directory into ~/logs.",
      exampleHint = "Run cd logs (from ~) or cd ~/logs from anywhere.",
      commandTemplate = "cd ~/logs"
    ),
    LinuxPracticeMission(
      id = "mission_grep_error",
      number = 4,
      title = "Filter Log Errors",
      category = "Text & Pipes",
      difficulty = "Intermediate",
      instruction = "Search server.log for lines containing ERROR (case-insensitive works too).",
      exampleHint = "Run grep -i error ~/logs/server.log or grep ERROR server.log.",
      commandTemplate = "grep -i error ~/logs/server.log"
    ),
    LinuxPracticeMission(
      id = "mission_mkdir",
      number = 5,
      title = "Create Workspace",
      category = "Files & Dirs",
      difficulty = "Beginner",
      instruction = "Create a new directory named workspace inside your home directory (~).",
      exampleHint = "Run mkdir ~/workspace (or cd ~ followed by mkdir workspace).",
      commandTemplate = "mkdir ~/workspace"
    ),
    LinuxPracticeMission(
      id = "mission_touch",
      number = 6,
      title = "Create Empty File",
      category = "Files & Dirs",
      difficulty = "Beginner",
      instruction = "Create an empty file named hello.txt inside ~/workspace.",
      exampleHint = "Run touch ~/workspace/hello.txt.",
      commandTemplate = "touch ~/workspace/hello.txt"
    ),
    LinuxPracticeMission(
      id = "mission_echo_redirect",
      number = 7,
      title = "Redirect Output",
      category = "Text & Pipes",
      difficulty = "Intermediate",
      instruction = "Write a line of text into ~/workspace/hello.txt using echo and > (or >>).",
      exampleHint = "Run echo \"Hello Linux\" > ~/workspace/hello.txt.",
      commandTemplate = "echo \"Hello Linux\" > ~/workspace/hello.txt"
    ),
    LinuxPracticeMission(
      id = "mission_cp",
      number = 8,
      title = "Copy Notes Backup",
      category = "Files & Dirs",
      difficulty = "Beginner",
      instruction = "Copy ~/notes.txt into ~/workspace/ so you have a backup copy.",
      exampleHint = "Run cp ~/notes.txt ~/workspace/notes.txt (or cp ~/notes.txt ~/workspace).",
      commandTemplate = "cp ~/notes.txt ~/workspace/"
    ),
    LinuxPracticeMission(
      id = "mission_chmod",
      number = 9,
      title = "Make Script Executable",
      category = "Permissions",
      difficulty = "Intermediate",
      instruction = "Grant execute permission to ~/projects/deploy.sh using chmod.",
      exampleHint = "Run chmod +x ~/projects/deploy.sh or chmod 755 ~/projects/deploy.sh.",
      commandTemplate = "chmod 755 ~/projects/deploy.sh"
    ),
    LinuxPracticeMission(
      id = "mission_rm",
      number = 10,
      title = "Clean Up File",
      category = "Files & Dirs",
      difficulty = "Beginner",
      instruction = "Remove ~/workspace/hello.txt cleanly using the rm command.",
      exampleHint = "Run rm ~/workspace/hello.txt.",
      commandTemplate = "rm ~/workspace/hello.txt"
    )
  )

  val commandDocs: List<LinuxCommandDoc> = listOf(
    LinuxCommandDoc("pwd", "Navigation", "Print full path of current working directory", "pwd"),
    LinuxCommandDoc("ls [-la]", "Navigation", "List directory entries (-l details, -a hidden)", "ls -la"),
    LinuxCommandDoc("cd [dir]", "Navigation", "Change directory (~, .., /, relative or absolute)", "cd ~/projects"),
    LinuxCommandDoc("tree [dir]", "Navigation", "Display visual hierarchy of files and folders", "tree ~"),
    LinuxCommandDoc("mkdir [-p] dir", "Files & Dirs", "Create directories (-p creates parent folders)", "mkdir -p ~/workspace/src"),
    LinuxCommandDoc("touch file", "Files & Dirs", "Create an empty file or update timestamp", "touch ~/notes_v2.txt"),
    LinuxCommandDoc("cp [-r] src dst", "Files & Dirs", "Copy files or directories (-r recursive)", "cp ~/notes.txt ~/workspace/"),
    LinuxCommandDoc("mv src dst", "Files & Dirs", "Move or rename a file or directory", "mv ~/notes.txt ~/notes_old.txt"),
    LinuxCommandDoc("rm [-r] target", "Files & Dirs", "Delete files or directories (-r recursive)", "rm ~/workspace/hello.txt"),
    LinuxCommandDoc("cat [-n] file", "Inspection", "Display file contents (-n adds line numbers)", "cat -n ~/projects/app.py"),
    LinuxCommandDoc("head / tail [-n N]", "Inspection", "Show first or last N lines of a file", "tail -n 4 ~/logs/server.log"),
    LinuxCommandDoc("wc [-l|-w|-c] file", "Inspection", "Count lines, words, and bytes", "wc -l ~/logs/server.log"),
    LinuxCommandDoc("echo text > file", "Text & Pipes", "Print text or redirect stdout (> overwrite, >> append)", "echo \"Ready\" > ~/status.txt"),
    LinuxCommandDoc("grep [-inv] pat file", "Text & Pipes", "Search matching lines (-i ignore case, -n lines)", "grep -i error ~/logs/server.log"),
    LinuxCommandDoc("find [dir] -name pat", "Text & Pipes", "Find files matching a wildcard pattern", "find ~ -name \"*.log\""),
    LinuxCommandDoc("sort / uniq", "Text & Pipes", "Sort lines or collapse adjacent duplicates (works with |)", "cat ~/logs/server.log | grep ERROR | wc -l"),
    LinuxCommandDoc("chmod mode file", "Permissions", "Change permissions via octal (755) or symbolic (+x)", "chmod +x ~/projects/deploy.sh"),
    LinuxCommandDoc("chown user file", "Permissions", "Change simulated file owner (student learning mode)", "chown student ~/notes.txt"),
    LinuxCommandDoc("locate pattern", "Navigation", "Search indexed paths across the sandbox filesystem", "locate .log"),
    LinuxCommandDoc("df -h / du -sh", "System", "Inspect filesystem disk free space and directory sizes", "df -h && du -sh ~/logs"),
    LinuxCommandDoc("free -h / uptime / cal", "System", "View RAM usage, system load uptime, or calendar", "free -h && uptime"),
    LinuxCommandDoc("ps / top / jobs / kill", "Processes", "Inspect processes, background jobs, and practice signals", "ps aux && jobs -l"),
    LinuxCommandDoc("whoami / uname -a / date", "System", "Inspect user identity, kernel info, or date", "uname -a"),
    LinuxCommandDoc("history / clear / help", "Shell", "View command history, clear screen, or get help", "help")
  )

  fun createInitialTerminalState(): MockTerminalState {
    val root = buildInitialFilesystem()
    val welcomeLine = TerminalLine(
      id = 1L,
      outputText = "Pbrain Mock Linux Sandbox v2.4 (Ubuntu-style shell)\n" +
        "Home directory: /home/student  •  Type 'help' for supported commands or tap a Practice Mission above.",
      isSystemBanner = true
    )
    return MockTerminalState(
      root = root,
      currentPath = listOf("home", HOME_USER),
      previousPath = listOf("home", HOME_USER),
      user = HOME_USER,
      host = "pbrain",
      commandHistory = emptyList(),
      outputLines = listOf(welcomeLine),
      lastExitCode = 0,
      completedMissionIds = emptySet(),
      nextLineId = 2L
    )
  }

  private fun buildInitialFilesystem(): LinuxFsNode.Directory {
    val bashrc = LinuxFsNode.File(
      name = ".bashrc",
      content = "# ~/.bashrc: interactive shell setup\nexport PATH=\"/usr/local/bin:/usr/bin:/bin\"\nalias ll='ls -la'\n"
    )
    val readme = LinuxFsNode.File(
      name = "README.md",
      content = "# Pbrain Linux Lab\nPractice navigation, file operations, piping, grep, and chmod safely.\nRun 'tree' or 'ls -la' to explore your sandbox.\n"
    )
    val notes = LinuxFsNode.File(
      name = "notes.txt",
      content = "Linux Study Notes:\n1. pwd prints the current directory.\n2. ls -la reveals hidden dotfiles and permission bits.\n3. grep filters matching lines from logs or piped streams.\n4. chmod 755 makes a script executable.\n"
    )
    val appPy = LinuxFsNode.File(
      name = "app.py",
      content = "def greet(name: str) -> str:\n    return f\"Hello, {name}!\"\n\nif __name__ == \"__main__\":\n    print(greet(\"Pbrain\"))\n"
    )
    val deploySh = LinuxFsNode.File(
      name = "deploy.sh",
      permissions = "rw-r--r--",
      content = "#!/bin/bash\necho \"Building release artifact...\"\necho \"Deploy complete!\"\n"
    )
    val configJson = LinuxFsNode.File(
      name = "config.json",
      content = "{\n  \"service\": \"pbrain-api\",\n  \"port\": 8080,\n  \"env\": \"staging\"\n}\n"
    )
    val projectsDir = LinuxFsNode.Directory(
      name = "projects",
      children = mapOf(
        "app.py" to appPy,
        "deploy.sh" to deploySh,
        "config.json" to configJson
      )
    )

    val serverLog = LinuxFsNode.File(
      name = "server.log",
      content = "2025-05-12 09:00:01 INFO  Server started on port 8080\n" +
        "2025-05-12 09:01:14 INFO  Connected to cache cluster\n" +
        "2025-05-12 09:03:22 WARN  High memory usage detected (82%)\n" +
        "2025-05-12 09:04:05 ERROR Failed to reach auth-service timeout=3000ms\n" +
        "2025-05-12 09:04:19 INFO  Retrying connection attempt 1\n" +
        "2025-05-12 09:05:44 ERROR Database pool exhausted on node-2\n" +
        "2025-05-12 09:06:10 INFO  Health check passed\n"
    )
    val accessLog = LinuxFsNode.File(
      name = "access.log",
      content = "GET /api/health 200 4ms\nGET /api/courses 200 18ms\nPOST /api/login 401 9ms\nGET /api/roadmap 200 12ms\n"
    )
    val logsDir = LinuxFsNode.Directory(
      name = "logs",
      children = mapOf(
        "server.log" to serverLog,
        "access.log" to accessLog
      )
    )

    val studentDir = LinuxFsNode.Directory(
      name = HOME_USER,
      children = mapOf(
        ".bashrc" to bashrc,
        "README.md" to readme,
        "notes.txt" to notes,
        "projects" to projectsDir,
        "logs" to logsDir
      )
    )
    val homeDir = LinuxFsNode.Directory(
      name = "home",
      children = mapOf(HOME_USER to studentDir)
    )
    val etcDir = LinuxFsNode.Directory(
      name = "etc",
      owner = "root",
      children = mapOf(
        "hostname" to LinuxFsNode.File(name = "hostname", owner = "root", content = "pbrain\n"),
        "os-release" to LinuxFsNode.File(
          name = "os-release",
          owner = "root",
          content = "NAME=\"Pbrain Linux Sandbox\"\nVERSION=\"2.4 LTS\"\nID=pbrain\n"
        )
      )
    )
    val tmpDir = LinuxFsNode.Directory(
      name = "tmp",
      permissions = "rwxrwxrwx"
    )
    val varLogDir = LinuxFsNode.Directory(
      name = "log",
      owner = "root",
      children = mapOf(
        "syslog" to LinuxFsNode.File(
          name = "syslog",
          owner = "root",
          content = "May 12 09:00:00 pbrain systemd[1]: Started Pbrain Sandbox Shell.\n"
        )
      )
    )
    val varDir = LinuxFsNode.Directory(
      name = "var",
      owner = "root",
      children = mapOf("log" to varLogDir)
    )

    return LinuxFsNode.Directory(
      name = "",
      owner = "root",
      children = mapOf(
        "home" to homeDir,
        "etc" to etcDir,
        "tmp" to tmpDir,
        "var" to varDir
      )
    )
  }

  fun validateCommandSafety(rawInput: String): String? {
    val normalized = rawInput.trim().lowercase().replace(Regex("\\s+"), " ")
    if (normalized.contains(":(){") || normalized.contains(":|:&")) {
      return "Security guard: fork bomb pattern blocked to keep the terminal responsive."
    }
    val dangerousPatterns = listOf(
      Regex("""\b(mkfs|fdisk|parted|wipefs)\b"""),
      Regex("""\bdd\b.*\bof=/dev/"""),
      Regex("""\b(shutdown|reboot|poweroff|halt)\b"""),
      Regex("""\bchmod\b.*\s-r\s.*(\s+/|\s+/\*)$"""),
      Regex("""\bsudo\s+(su|bash|sh|-i|-s)\b""")
    )
    if (dangerousPatterns.any { it.containsMatchIn(normalized) }) {
      return "Security guard: unrestricted administrative or destructive host operation blocked in student sandbox."
    }
    return null
  }

  fun executeCommand(state: MockTerminalState, rawInput: String): LinuxExecutionResult {
    val trimmed = rawInput.trim()
    val promptBefore = state.promptString()
    if (trimmed.isEmpty()) {
      return LinuxExecutionResult(
        nextState = state,
        exitCode = 0,
        outputText = "",
        isError = false,
        validationSummary = "Enter a Linux command (try 'help' or 'ls -la').",
        newlyCompletedMissionIds = emptyList()
      )
    }

    val updatedHistory = state.commandHistory + trimmed

    val safetyViolation = validateCommandSafety(trimmed)
    if (safetyViolation != null) {
      val line = TerminalLine(
        id = state.nextLineId,
        prompt = promptBefore,
        commandText = trimmed,
        outputText = safetyViolation,
        isError = true,
        exitCode = 126
      )
      val nextState = state.copy(
        commandHistory = updatedHistory,
        outputLines = state.outputLines + line,
        lastExitCode = 126,
        nextLineId = state.nextLineId + 1L
      )
      return LinuxExecutionResult(
        nextState = nextState,
        exitCode = 126,
        outputText = safetyViolation,
        isError = true,
        validationSummary = "Blocked restricted command (Exit 126)",
        newlyCompletedMissionIds = emptyList()
      )
    }

    // Handle quick clear before anything else if it's a single clear command
    if (trimmed == "clear") {
      val clearedLine = TerminalLine(
        id = state.nextLineId,
        outputText = "Terminal cleared • Working directory: ${state.displayWorkingDir()}",
        isSystemBanner = true
      )
      val nextState = state.copy(
        commandHistory = updatedHistory,
        outputLines = listOf(clearedLine),
        lastExitCode = 0,
        nextLineId = state.nextLineId + 1L
      )
      return LinuxExecutionResult(
        nextState = nextState,
        exitCode = 0,
        outputText = "",
        isError = false,
        validationSummary = "Valid syntax • Screen cleared (Exit 0)",
        newlyCompletedMissionIds = emptyList()
      )
    }

    val statements = splitChainedStatements(trimmed)
    if (statements.errorMessage != null) {
      val line = TerminalLine(
        id = state.nextLineId,
        prompt = promptBefore,
        commandText = trimmed,
        outputText = statements.errorMessage,
        isError = true,
        exitCode = 2
      )
      val nextState = state.copy(
        commandHistory = updatedHistory,
        outputLines = state.outputLines + line,
        lastExitCode = 2,
        nextLineId = state.nextLineId + 1L
      )
      return LinuxExecutionResult(
        nextState = nextState,
        exitCode = 2,
        outputText = statements.errorMessage,
        isError = true,
        validationSummary = "Syntax error (Exit 2): ${statements.errorMessage}",
        newlyCompletedMissionIds = emptyList()
      )
    }

    var workingState = state.copy(commandHistory = updatedHistory)
    val stdoutSegments = mutableListOf<String>()
    val errorSegments = mutableListOf<String>()
    var lastExit = 0
    var anyError = false
    var clearedDuringChain = false

    for ((idx, stmt) in statements.segments.withIndex()) {
      if (idx > 0) {
        val op = statements.operators[idx - 1]
        if (op == "&&" && lastExit != 0) continue
        if (op == "||" && lastExit == 0) continue
      }

      val cmdChunk = stmt.trim()
      if (cmdChunk.isEmpty()) continue
      if (cmdChunk == "clear") {
        stdoutSegments.clear()
        errorSegments.clear()
        clearedDuringChain = true
        lastExit = 0
        continue
      }

      val pipeline = parsePipeline(cmdChunk)
      if (pipeline.errorMessage != null) {
        lastExit = 2
        anyError = true
        errorSegments += pipeline.errorMessage
        continue
      }

      var pipeStdin: String? = null
      var stageExit = 0
      var stageError = false
      val stageErrs = mutableListOf<String>()

      for (stage in pipeline.stages) {
        val outcome = executeSingleStage(
          state = workingState,
          tokens = stage.tokens,
          stdin = pipeStdin
        )
        workingState = outcome.state.copy(lastExitCode = outcome.exitCode)
        stageExit = outcome.exitCode
        if (outcome.isError) {
          stageError = true
          if (outcome.stdoutOrError.isNotBlank()) {
            stageErrs += outcome.stdoutOrError
          }
          pipeStdin = ""
          break
        } else {
          pipeStdin = outcome.stdoutOrError
        }
      }

      var stageOutput = if (stageError) stageErrs.joinToString("\n") else pipeStdin.orEmpty()
      val redirect = pipeline.redirect
      if (!stageError && redirect != null) {
        val targetPath = resolvePath(workingState.currentPath, redirect.targetPath, workingState.user)
        val writeResult = writeRedirection(
          root = workingState.root,
          targetPath = targetPath,
          content = if (stageOutput.isEmpty() || stageOutput.endsWith("\n")) stageOutput else "$stageOutput\n",
          append = redirect.append,
          rawTarget = redirect.targetPath
        )
        if (writeResult.error != null) {
          stageError = true
          stageExit = 1
          stageOutput = writeResult.error
        } else {
          workingState = workingState.copy(root = writeResult.newRoot)
          stageOutput = ""
        }
      }

      lastExit = stageExit
      if (stageError) {
        anyError = true
        if (stageOutput.isNotBlank()) errorSegments += stageOutput
      } else {
        if (stageOutput.isNotBlank()) stdoutSegments += stageOutput.trimEnd('\n')
      }
    }

    val combinedStdout = stdoutSegments.joinToString("\n").trimEnd('\n')
    val combinedErr = errorSegments.joinToString("\n").trimEnd('\n')
    val primaryOutput = if (anyError && combinedStdout.isEmpty()) combinedErr else combinedStdout
    val cmdLine = TerminalLine(
      id = workingState.nextLineId,
      prompt = promptBefore,
      commandText = trimmed,
      outputText = if (anyError && combinedStdout.isEmpty()) combinedErr else combinedStdout,
      errorText = if (anyError && combinedStdout.isNotEmpty()) combinedErr else "",
      isError = anyError,
      exitCode = lastExit
    )

    var nextNextLineId = workingState.nextLineId + 1L
    val newlyCompleted = evaluateNewMissions(
      prevState = state,
      nextState = workingState,
      rawCommand = trimmed,
      exitCode = lastExit,
      outputText = primaryOutput
    )

    val extraLines = mutableListOf<TerminalLine>()
    newlyCompleted.forEach { mission ->
      extraLines += TerminalLine(
        id = nextNextLineId++,
        outputText = "✓ Mission #${mission.number} Completed: ${mission.title}",
        isSystemBanner = true
      )
    }

    val updatedCompleted = workingState.completedMissionIds + newlyCompleted.map { it.id }
    val baseOutputLines = if (clearedDuringChain) {
      listOf(
        TerminalLine(
          id = nextNextLineId++,
          outputText = "Terminal cleared • Working directory: ${workingState.displayWorkingDir()}",
          isSystemBanner = true
        )
      )
    } else {
      workingState.outputLines
    }
    val finalState = workingState.copy(
      outputLines = baseOutputLines + cmdLine + extraLines,
      lastExitCode = lastExit,
      completedMissionIds = updatedCompleted,
      nextLineId = nextNextLineId
    )

    val validationSummary = when {
      newlyCompleted.isNotEmpty() ->
        "Mission completed: ${newlyCompleted.joinToString(", ") { it.title }} (Exit $lastExit)"
      lastExit == 0 -> "Valid command executed • Exit 0"
      lastExit == 127 -> "Unknown command (Exit 127) • Type 'help' for supported commands"
      else -> "Command failed (Exit $lastExit) • Check syntax or path"
    }

    return LinuxExecutionResult(
      nextState = finalState,
      exitCode = lastExit,
      outputText = if (combinedErr.isNotBlank() && combinedStdout.isBlank()) combinedErr else primaryOutput,
      isError = anyError,
      validationSummary = validationSummary,
      newlyCompletedMissionIds = newlyCompleted.map { it.id }
    )
  }

  private data class ChainedStatements(
    val segments: List<String> = emptyList(),
    val operators: List<String> = emptyList(),
    val errorMessage: String? = null
  )

  private fun splitChainedStatements(input: String): ChainedStatements {
    val segments = mutableListOf<String>()
    val operators = mutableListOf<String>()
    val buf = StringBuilder()
    var inSingle = false
    var inDouble = false
    var i = 0
    while (i < input.length) {
      val ch = input[i]
      when {
        ch == '\'' && !inDouble -> {
          inSingle = !inSingle
          buf.append(ch)
        }
        ch == '"' && !inSingle -> {
          inDouble = !inDouble
          buf.append(ch)
        }
        ch == '\\' && !inSingle && i + 1 < input.length -> {
          buf.append(ch).append(input[i + 1])
          i++
        }
        !inSingle && !inDouble && ch == ';' -> {
          segments += buf.toString()
          operators += ";"
          buf.setLength(0)
        }
        !inSingle && !inDouble && ch == '&' && i + 1 < input.length && input[i + 1] == '&' -> {
          if (buf.isBlank()) {
            return ChainedStatements(errorMessage = "bash: syntax error near unexpected token `&&'")
          }
          segments += buf.toString()
          operators += "&&"
          buf.setLength(0)
          i++
        }
        !inSingle && !inDouble && ch == '|' && i + 1 < input.length && input[i + 1] == '|' -> {
          if (buf.isBlank()) {
            return ChainedStatements(errorMessage = "bash: syntax error near unexpected token `||'")
          }
          segments += buf.toString()
          operators += "||"
          buf.setLength(0)
          i++
        }
        else -> buf.append(ch)
      }
      i++
    }
    if (inSingle || inDouble) {
      return ChainedStatements(errorMessage = "bash: unexpected EOF while looking for matching quote")
    }
    val tail = buf.toString()
    if (tail.isNotBlank() || segments.isEmpty()) {
      segments += tail
    }
    return ChainedStatements(segments = segments, operators = operators)
  }

  private data class StageOutcome(
    val state: MockTerminalState,
    val stdoutOrError: String,
    val exitCode: Int,
    val isError: Boolean
  )

  private data class ParsedStage(val tokens: List<String>)
  private data class ParsedRedirect(val targetPath: String, val append: Boolean)
  private data class ParsedPipeline(
    val stages: List<ParsedStage> = emptyList(),
    val redirect: ParsedRedirect? = null,
    val errorMessage: String? = null
  )

  private fun parsePipeline(input: String): ParsedPipeline {
    val rawTokens = mutableListOf<String>()
    val quotedFlags = mutableListOf<Boolean>()
    val current = StringBuilder()
    var inSingleQuote = false
    var inDoubleQuote = false
    var tokenHadQuotes = false
    var i = 0

    fun flushToken() {
      if (current.isNotEmpty() || tokenHadQuotes) {
        rawTokens += current.toString()
        quotedFlags += tokenHadQuotes
        current.setLength(0)
        tokenHadQuotes = false
      }
    }

    while (i < input.length) {
      val ch = input[i]
      when {
        ch == '\'' && !inDoubleQuote -> {
          inSingleQuote = !inSingleQuote
          tokenHadQuotes = true
        }
        ch == '"' && !inSingleQuote -> {
          inDoubleQuote = !inDoubleQuote
          tokenHadQuotes = true
        }
        ch == '\\' && !inSingleQuote && i + 1 < input.length -> {
          i++
          current.append(input[i])
        }
        !inSingleQuote && !inDoubleQuote && ch.isWhitespace() -> {
          flushToken()
        }
        !inSingleQuote && !inDoubleQuote && ch == '|' -> {
          flushToken()
          rawTokens += "|"
          quotedFlags += false
        }
        !inSingleQuote && !inDoubleQuote && ch == '>' -> {
          flushToken()
          if (i + 1 < input.length && input[i + 1] == '>') {
            rawTokens += ">>"
            quotedFlags += false
            i++
          } else {
            rawTokens += ">"
            quotedFlags += false
          }
        }
        else -> current.append(ch)
      }
      i++
    }
    flushToken()

    if (inSingleQuote || inDoubleQuote) {
      return ParsedPipeline(errorMessage = "bash: unexpected EOF while looking for matching quote")
    }

    val stages = mutableListOf<ParsedStage>()
    var currentStageTokens = mutableListOf<String>()
    var redirect: ParsedRedirect? = null

    var idx = 0
    while (idx < rawTokens.size) {
      val tok = rawTokens[idx]
      val wasQuoted = quotedFlags[idx]
      if (!wasQuoted && tok == "|") {
        if (currentStageTokens.isEmpty()) {
          return ParsedPipeline(errorMessage = "bash: syntax error near unexpected token `|'")
        }
        stages += ParsedStage(currentStageTokens.toList())
        currentStageTokens = mutableListOf()
      } else if (!wasQuoted && (tok == ">" || tok == ">>")) {
        if (idx + 1 >= rawTokens.size || (!quotedFlags[idx + 1] && rawTokens[idx + 1] in listOf("|", ">", ">>"))) {
          return ParsedPipeline(errorMessage = "bash: syntax error near unexpected token `newline'")
        }
        val target = rawTokens[idx + 1]
        redirect = ParsedRedirect(targetPath = target, append = (tok == ">>"))
        idx++
      } else {
        currentStageTokens += tok
      }
      idx++
    }

    if (currentStageTokens.isEmpty()) {
      return ParsedPipeline(errorMessage = "bash: syntax error near unexpected token `|'")
    }
    stages += ParsedStage(currentStageTokens.toList())
    return ParsedPipeline(stages = stages, redirect = redirect)
  }

  private fun executeSingleStage(
    state: MockTerminalState,
    tokens: List<String>,
    stdin: String?
  ): StageOutcome {
    if (tokens.isEmpty()) {
      return StageOutcome(state, "", 0, false)
    }

    // Handle background simulation `cmd ... &`
    if (tokens.last() == "&" && tokens.size > 1) {
      val bgCommand = tokens.dropLast(1).joinToString(" ")
      val nextJobId = (state.simulatedJobs.maxOfOrNull { it.jobId } ?: 0) + 1
      val nextPid = ((state.simulatedJobs.maxOfOrNull { it.pid } ?: 220) + 17)
      val job = com.example.model.SimulatedBgJob(nextJobId, nextPid, "Running", bgCommand)
      val nextState = state.copy(simulatedJobs = state.simulatedJobs + job)
      return StageOutcome(nextState, "[$nextJobId] $nextPid", 0, false)
    }

    val first = tokens.first()

    // Support variable assignment: VAR=value or export VAR=value
    if (first.matches(Regex("^[A-Za-z_][A-Za-z0-9_]*=.*$"))) {
      val eq = first.indexOf('=')
      val key = first.substring(0, eq)
      val value = expandEnvVars(first.substring(eq + 1), state)
      return StageOutcome(state.copy(envVars = state.envVars + (key to value)), "", 0, false)
    }
    if (first == "export") {
      var nextEnv = state.envVars
      tokens.drop(1).forEach { tok ->
        val eq = tok.indexOf('=')
        if (eq > 0) {
          nextEnv = nextEnv + (tok.substring(0, eq) to expandEnvVars(tok.substring(eq + 1), state))
        }
      }
      return StageOutcome(state.copy(envVars = nextEnv), "", 0, false)
    }

    val cmd = first
    val rawArgs = tokens.drop(1).map { expandEnvVars(it, state) }

    return when (cmd) {
      "pwd" -> StageOutcome(state, state.absoluteWorkingDir(), 0, false)
      "whoami" -> StageOutcome(state, state.user, 0, false)
      "hostname" -> StageOutcome(state, state.host, 0, false)
      "id" -> StageOutcome(state, "uid=1000(${state.user}) gid=1000(${state.user}) groups=1000(${state.user}),27(sudo)", 0, false)
      "date" -> StageOutcome(state, java.time.ZonedDateTime.now(java.time.ZoneOffset.UTC).format(java.time.format.DateTimeFormatter.ofPattern("EEE MMM dd HH:mm:ss 'UTC' yyyy")), 0, false)
      "cal" -> handleCal(state, rawArgs)
      "uptime" -> StageOutcome(state, " 09:30:00 up 4 days,  2:15,  1 user,  load average: 0.14, 0.09, 0.05", 0, false)
      "df" -> handleDf(state, rawArgs)
      "du" -> handleDu(state, rawArgs)
      "free" -> handleFree(state, rawArgs)
      "ps" -> handlePs(state, rawArgs)
      "top" -> handleTop(state)
      "jobs" -> handleJobs(state, rawArgs)
      "kill" -> handleKill(state, rawArgs)
      "env" -> {
        val base = linkedMapOf(
          "USER" to state.user,
          "HOME" to "/home/${state.user}",
          "PWD" to state.absoluteWorkingDir()
        )
        base.putAll(state.envVars)
        StageOutcome(state, base.entries.joinToString("\n") { "${it.key}=${it.value}" }, 0, false)
      }
      "uname" -> handleUname(state, rawArgs)
      "history" -> handleHistory(state)
      "help" -> StageOutcome(state, buildHelpText(), 0, false)
      "man" -> handleMan(state, rawArgs)
      "echo" -> handleEcho(state, rawArgs)
      "ls" -> handleLs(state, rawArgs)
      "cd" -> handleCd(state, rawArgs)
      "mkdir" -> handleMkdir(state, rawArgs)
      "rmdir" -> handleRmdir(state, rawArgs)
      "touch" -> handleTouch(state, rawArgs)
      "cat" -> handleCat(state, rawArgs, stdin)
      "head" -> handleHeadTail(state, rawArgs, stdin, isHead = true)
      "tail" -> handleHeadTail(state, rawArgs, stdin, isHead = false)
      "wc" -> handleWc(state, rawArgs, stdin)
      "grep" -> handleGrep(state, rawArgs, stdin)
      "sort" -> handleSort(state, rawArgs, stdin)
      "uniq" -> handleUniq(state, rawArgs, stdin)
      "find" -> handleFind(state, rawArgs)
      "locate" -> handleLocate(state, rawArgs)
      "tree" -> handleTree(state, rawArgs)
      "cp" -> handleCp(state, rawArgs)
      "mv" -> handleMv(state, rawArgs)
      "rm" -> handleRm(state, rawArgs)
      "chmod" -> handleChmod(state, rawArgs)
      "chown" -> handleChown(state, rawArgs)
      else -> StageOutcome(state, "$cmd: command not found", 127, true)
    }
  }

  private fun expandEnvVars(token: String, state: MockTerminalState): String {
    var result = token
      .replace("\${HOME}", "/home/${state.user}")
      .replace("\$HOME", "/home/${state.user}")
      .replace("\${USER}", state.user)
      .replace("\$USER", state.user)
      .replace("\${PWD}", state.absoluteWorkingDir())
      .replace("\$PWD", state.absoluteWorkingDir())
      .replace("\$?", state.lastExitCode.toString())
    state.envVars.forEach { (k, v) ->
      result = result.replace("\${$k}", v).replace("\$$k", v)
    }
    return result
  }

  private fun handleUname(state: MockTerminalState, args: List<String>): StageOutcome {
    for (arg in args) {
      if (arg.startsWith("-") && arg != "-a" && arg != "-s" && arg != "-r") {
        return StageOutcome(state, "uname: invalid option -- '${arg.removePrefix("-")}'", 2, true)
      }
    }
    val text = if ("-a" in args) {
      "Linux ${state.host} 6.8.0-pbrain #1 SMP PREEMPT_DYNAMIC x86_64 GNU/Linux"
    } else if ("-r" in args) {
      "6.8.0-pbrain"
    } else {
      "Linux"
    }
    return StageOutcome(state, text, 0, false)
  }

  private fun handleHistory(state: MockTerminalState): StageOutcome {
    val text = state.commandHistory.mapIndexed { idx, cmd ->
      "${(idx + 1).toString().padStart(4)}  $cmd"
    }.joinToString("\n")
    return StageOutcome(state, text, 0, false)
  }

  private fun handleMan(state: MockTerminalState, args: List<String>): StageOutcome {
    val target = args.firstOrNull()
      ?: return StageOutcome(state, "What manual page do you want?\nFor example, try 'man ls'.", 1, true)
    val doc = commandDocs.firstOrNull {
      it.command.substringBefore(" ").equals(target, ignoreCase = true)
    }
    return if (doc != null) {
      StageOutcome(
        state,
        "NAME\n    $target - ${doc.summary}\nCATEGORY\n    ${doc.category}\nEXAMPLE\n    ${doc.example}",
        0,
        false
      )
    } else {
      StageOutcome(state, "No manual entry for $target", 16, true)
    }
  }

  private fun handleEcho(state: MockTerminalState, args: List<String>): StageOutcome {
    val output = if (args.firstOrNull() == "-n") {
      args.drop(1).joinToString(" ")
    } else {
      args.joinToString(" ")
    }
    return StageOutcome(state, output, 0, false)
  }

  private fun handleLs(state: MockTerminalState, args: List<String>): StageOutcome {
    var showAll = false
    var longFormat = false
    val paths = mutableListOf<String>()

    for (arg in args) {
      if (arg.startsWith("-") && arg.length > 1) {
        for (ch in arg.drop(1)) {
          when (ch) {
            'a' -> showAll = true
            'l' -> longFormat = true
            '1', 'h' -> Unit
            else -> return StageOutcome(state, "ls: invalid option -- '$ch'", 2, true)
          }
        }
      } else {
        paths += arg
      }
    }

    val targets = if (paths.isEmpty()) listOf(".") else paths
    val blocks = mutableListOf<String>()
    for (rawTarget in targets) {
      val resolved = resolvePath(state.currentPath, rawTarget, state.user)
      val node = getNodeAt(state.root, resolved)
        ?: return StageOutcome(state, "ls: cannot access '$rawTarget': No such file or directory", 2, true)

      when (node) {
        is LinuxFsNode.File -> {
          blocks += if (longFormat) formatLongLine(node.name, node) else node.name
        }
        is LinuxFsNode.Directory -> {
          val entries = node.children.values
            .filter { showAll || !it.name.startsWith(".") }
            .sortedBy { it.name.lowercase() }

          val header = if (targets.size > 1) "$rawTarget:\n" else ""
          val body = if (longFormat) {
            val dotLines = if (showAll) {
              listOf(
                "drwxr-xr-x  ${state.user}  4096  May 12 09:30  .",
                "drwxr-xr-x  ${state.user}  4096  May 12 09:30  .."
              )
            } else emptyList()
            val entryLines = entries.map { formatLongLine(it.name, it) }
            val allLines = dotLines + entryLines
            if (allLines.isEmpty()) "total 0" else "total ${entries.size * 4}\n" + allLines.joinToString("\n")
          } else {
            entries.joinToString("  ") {
              if (it is LinuxFsNode.Directory) "${it.name}/" else it.name
            }
          }
          blocks += "$header$body"
        }
      }
    }
    return StageOutcome(state, blocks.joinToString("\n\n"), 0, false)
  }

  private fun formatLongLine(displayName: String, node: LinuxFsNode): String {
    val typeChar = if (node is LinuxFsNode.Directory) 'd' else '-'
    val size = if (node is LinuxFsNode.File) node.sizeBytes else 4096
    val suffix = if (node is LinuxFsNode.Directory) "/" else ""
    return "$typeChar${node.permissions}  ${node.owner.padEnd(7)} ${size.toString().padStart(5)}  ${node.modifiedLabel}  $displayName$suffix"
  }

  private fun handleCd(state: MockTerminalState, args: List<String>): StageOutcome {
    if (args.size > 1) {
      return StageOutcome(state, "bash: cd: too many arguments", 1, true)
    }
    val rawTarget = args.firstOrNull()
    val targetPath = when (rawTarget) {
      null, "" -> listOf("home", state.user)
      "-" -> state.previousPath
      else -> resolvePath(state.currentPath, rawTarget, state.user)
    }

    val node = getNodeAt(state.root, targetPath)
      ?: return StageOutcome(state, "bash: cd: $rawTarget: No such file or directory", 1, true)
    if (node !is LinuxFsNode.Directory) {
      return StageOutcome(state, "bash: cd: $rawTarget: Not a directory", 1, true)
    }

    val nextState = state.copy(
      previousPath = state.currentPath,
      currentPath = targetPath
    )
    val output = if (rawTarget == "-") nextState.absoluteWorkingDir() else ""
    return StageOutcome(nextState, output, 0, false)
  }

  private fun handleMkdir(state: MockTerminalState, args: List<String>): StageOutcome {
    var createParents = false
    val dirs = mutableListOf<String>()
    for (arg in args) {
      if (arg.startsWith("-") && arg.length > 1) {
        for (ch in arg.drop(1)) {
          when (ch) {
            'p' -> createParents = true
            else -> return StageOutcome(state, "mkdir: invalid option -- '$ch'", 1, true)
          }
        }
      } else {
        dirs += arg
      }
    }
    if (dirs.isEmpty()) {
      return StageOutcome(state, "mkdir: missing operand\nTry 'man mkdir' for more information.", 1, true)
    }

    var currentRoot = state.root
    for (rawDir in dirs) {
      val path = resolvePath(state.currentPath, rawDir, state.user)
      if (path.isEmpty()) {
        if (!createParents) {
          return StageOutcome(state, "mkdir: cannot create directory '/': File exists", 1, true)
        }
        continue
      }
      if (createParents) {
        var walk = emptyList<String>()
        for (seg in path) {
          val candidate = walk + seg
          val existing = getNodeAt(currentRoot, candidate)
          if (existing == null) {
            currentRoot = putNodeAt(
              currentRoot,
              walk,
              LinuxFsNode.Directory(name = seg, owner = state.user)
            )
          } else if (existing !is LinuxFsNode.Directory) {
            return StageOutcome(state, "mkdir: cannot create directory '$rawDir': Not a directory", 1, true)
          }
          walk = candidate
        }
      } else {
        val parentPath = path.dropLast(1)
        val dirName = path.last()
        val parentNode = getNodeAt(currentRoot, parentPath)
        if (parentNode !is LinuxFsNode.Directory) {
          return StageOutcome(state, "mkdir: cannot create directory '$rawDir': No such file or directory", 1, true)
        }
        if (parentNode.children.containsKey(dirName)) {
          return StageOutcome(state, "mkdir: cannot create directory '$rawDir': File exists", 1, true)
        }
        currentRoot = putNodeAt(currentRoot, parentPath, LinuxFsNode.Directory(name = dirName, owner = state.user))
      }
    }
    return StageOutcome(state.copy(root = currentRoot), "", 0, false)
  }

  private fun handleRmdir(state: MockTerminalState, args: List<String>): StageOutcome {
    if (args.isEmpty()) {
      return StageOutcome(state, "rmdir: missing operand", 1, true)
    }
    var currentRoot = state.root
    for (rawDir in args) {
      val path = resolvePath(state.currentPath, rawDir, state.user)
      if (path.isEmpty()) {
        return StageOutcome(state, "rmdir: failed to remove '/': Device or resource busy", 1, true)
      }
      val node = getNodeAt(currentRoot, path)
        ?: return StageOutcome(state, "rmdir: failed to remove '$rawDir': No such file or directory", 1, true)
      if (node !is LinuxFsNode.Directory) {
        return StageOutcome(state, "rmdir: failed to remove '$rawDir': Not a directory", 1, true)
      }
      if (node.children.isNotEmpty()) {
        return StageOutcome(state, "rmdir: failed to remove '$rawDir': Directory not empty", 1, true)
      }
      currentRoot = removeNodeAt(currentRoot, path)
    }
    return StageOutcome(state.copy(root = currentRoot), "", 0, false)
  }

  private fun handleTouch(state: MockTerminalState, args: List<String>): StageOutcome {
    val files = args.filterNot { it.startsWith("-") }
    if (files.isEmpty()) {
      return StageOutcome(state, "touch: missing file operand", 1, true)
    }
    var currentRoot = state.root
    for (rawFile in files) {
      val path = resolvePath(state.currentPath, rawFile, state.user)
      if (path.isEmpty()) {
        return StageOutcome(state, "touch: cannot touch '/': Is a directory", 1, true)
      }
      val parentPath = path.dropLast(1)
      val fileName = path.last()
      val parentNode = getNodeAt(currentRoot, parentPath)
      if (parentNode !is LinuxFsNode.Directory) {
        return StageOutcome(state, "touch: cannot touch '$rawFile': No such file or directory", 1, true)
      }
      val existing = parentNode.children[fileName]
      val updatedNode = when (existing) {
        null -> LinuxFsNode.File(name = fileName, owner = state.user, content = "")
        is LinuxFsNode.File -> existing.copy(modifiedLabel = "May 12 09:35")
        is LinuxFsNode.Directory -> existing.copy(modifiedLabel = "May 12 09:35")
      }
      currentRoot = putNodeAt(currentRoot, parentPath, updatedNode)
    }
    return StageOutcome(state.copy(root = currentRoot), "", 0, false)
  }

  private fun handleCat(state: MockTerminalState, args: List<String>, stdin: String?): StageOutcome {
    var numberLines = false
    val files = mutableListOf<String>()
    for (arg in args) {
      if (arg.startsWith("-") && arg.length > 1) {
        for (ch in arg.drop(1)) {
          when (ch) {
            'n' -> numberLines = true
            else -> return StageOutcome(state, "cat: invalid option -- '$ch'", 1, true)
          }
        }
      } else {
        files += arg
      }
    }

    val rawContent = if (files.isEmpty()) {
      stdin ?: return StageOutcome(state, "cat: missing file operand (or pipe stdin)", 1, true)
    } else {
      val chunks = mutableListOf<String>()
      for (rawFile in files) {
        val path = resolvePath(state.currentPath, rawFile, state.user)
        val node = getNodeAt(state.root, path)
          ?: return StageOutcome(state, "cat: $rawFile: No such file or directory", 1, true)
        if (node is LinuxFsNode.Directory) {
          return StageOutcome(state, "cat: $rawFile: Is a directory", 1, true)
        }
        chunks += (node as LinuxFsNode.File).content
      }
      chunks.joinToString("")
    }

    val formatted = if (numberLines && rawContent.isNotEmpty()) {
      rawContent.trimEnd('\n').lines().mapIndexed { i, line ->
        "${(i + 1).toString().padStart(4)}  $line"
      }.joinToString("\n")
    } else {
      rawContent.trimEnd('\n')
    }
    return StageOutcome(state, formatted, 0, false)
  }

  private fun handleHeadTail(
    state: MockTerminalState,
    args: List<String>,
    stdin: String?,
    isHead: Boolean
  ): StageOutcome {
    val cmdName = if (isHead) "head" else "tail"
    var lineCount = 10
    val files = mutableListOf<String>()
    var i = 0
    while (i < args.size) {
      val arg = args[i]
      when {
        arg == "-n" -> {
          val n = args.getOrNull(i + 1)?.toIntOrNull()
            ?: return StageOutcome(state, "$cmdName: invalid number of lines", 1, true)
          lineCount = n.coerceAtLeast(0)
          i += 2
        }
        arg.startsWith("-n") && arg.length > 2 -> {
          val n = arg.drop(2).toIntOrNull()
            ?: return StageOutcome(state, "$cmdName: invalid number of lines", 1, true)
          lineCount = n.coerceAtLeast(0)
          i++
        }
        arg.startsWith("-") && arg.drop(1).all { it.isDigit() } -> {
          lineCount = arg.drop(1).toInt().coerceAtLeast(0)
          i++
        }
        arg.startsWith("-") -> {
          return StageOutcome(state, "$cmdName: invalid option -- '${arg.drop(1)}'", 1, true)
        }
        else -> {
          files += arg
          i++
        }
      }
    }

    val text = resolveTextInput(state, files, stdin, cmdName)
      ?: return StageOutcome(state, "$cmdName: missing file operand", 1, true)
    if (text.error != null) {
      return StageOutcome(state, text.error, 1, true)
    }

    val lines = if (text.content.isEmpty()) emptyList() else text.content.trimEnd('\n').lines()
    val sliced = if (isHead) lines.take(lineCount) else lines.takeLast(lineCount)
    return StageOutcome(state, sliced.joinToString("\n"), 0, false)
  }

  private fun handleWc(state: MockTerminalState, args: List<String>, stdin: String?): StageOutcome {
    var linesOnly = false
    var wordsOnly = false
    var bytesOnly = false
    val files = mutableListOf<String>()

    for (arg in args) {
      if (arg.startsWith("-") && arg.length > 1) {
        for (ch in arg.drop(1)) {
          when (ch) {
            'l' -> linesOnly = true
            'w' -> wordsOnly = true
            'c' -> bytesOnly = true
            else -> return StageOutcome(state, "wc: invalid option -- '$ch'", 1, true)
          }
        }
      } else {
        files += arg
      }
    }

    val resolved = resolveTextInput(state, files, stdin, "wc")
      ?: return StageOutcome(state, "wc: missing file operand", 1, true)
    if (resolved.error != null) {
      return StageOutcome(state, resolved.error, 1, true)
    }

    val content = resolved.content
    val lineCount = if (content.isEmpty()) 0 else content.trimEnd('\n').lines().size
    val wordCount = content.trim().split(Regex("\\s+")).count { it.isNotEmpty() }
    val byteCount = content.toByteArray().size
    val label = files.firstOrNull()?.let { " $it" }.orEmpty()

    val out = when {
      linesOnly && !wordsOnly && !bytesOnly -> "$lineCount$label"
      wordsOnly && !linesOnly && !bytesOnly -> "$wordCount$label"
      bytesOnly && !linesOnly && !wordsOnly -> "$byteCount$label"
      else -> "${lineCount.toString().padStart(4)} ${wordCount.toString().padStart(4)} ${byteCount.toString().padStart(5)}$label"
    }
    return StageOutcome(state, out.trim(), 0, false)
  }

  private fun handleGrep(state: MockTerminalState, args: List<String>, stdin: String?): StageOutcome {
    var ignoreCase = false
    var showLineNumbers = false
    var countOnly = false
    var invertMatch = false
    val positional = mutableListOf<String>()

    for (arg in args) {
      if (arg.startsWith("-") && arg.length > 1) {
        for (ch in arg.drop(1)) {
          when (ch) {
            'i' -> ignoreCase = true
            'n' -> showLineNumbers = true
            'c' -> countOnly = true
            'v' -> invertMatch = true
            else -> return StageOutcome(state, "grep: invalid option -- '$ch'", 2, true)
          }
        }
      } else {
        positional += arg
      }
    }

    if (positional.isEmpty()) {
      return StageOutcome(state, "Usage: grep [OPTION]... PATTERN [FILE]...", 2, true)
    }

    val pattern = positional.first()
    val files = positional.drop(1)
    val regex = runCatching {
      val opts = if (ignoreCase) setOf(RegexOption.IGNORE_CASE) else emptySet()
      Regex(pattern, opts)
    }.getOrElse {
      return StageOutcome(state, "grep: invalid regular expression '$pattern'", 2, true)
    }

    val resolved = resolveTextInput(state, files, stdin, "grep")
      ?: return StageOutcome(state, "grep: missing file operand (or pipe input)", 2, true)
    if (resolved.error != null) {
      return StageOutcome(state, resolved.error, 2, true)
    }

    val lines = if (resolved.content.isEmpty()) emptyList() else resolved.content.trimEnd('\n').lines()
    val matched = mutableListOf<String>()
    lines.forEachIndexed { idx, line ->
      val isHit = regex.containsMatchIn(line)
      val keep = if (invertMatch) !isHit else isHit
      if (keep) {
        matched += if (showLineNumbers) "${idx + 1}:$line" else line
      }
    }

    return if (countOnly) {
      StageOutcome(state, matched.size.toString(), if (matched.isEmpty()) 1 else 0, false)
    } else if (matched.isEmpty()) {
      StageOutcome(state, "", 1, false)
    } else {
      StageOutcome(state, matched.joinToString("\n"), 0, false)
    }
  }

  private fun handleSort(state: MockTerminalState, args: List<String>, stdin: String?): StageOutcome {
    var reverse = false
    val files = mutableListOf<String>()
    for (arg in args) {
      when {
        arg == "-r" -> reverse = true
        arg.startsWith("-") -> return StageOutcome(state, "sort: invalid option -- '${arg.drop(1)}'", 2, true)
        else -> files += arg
      }
    }
    val resolved = resolveTextInput(state, files, stdin, "sort")
      ?: return StageOutcome(state, "sort: missing file operand", 2, true)
    if (resolved.error != null) return StageOutcome(state, resolved.error, 2, true)

    val lines = if (resolved.content.isEmpty()) emptyList() else resolved.content.trimEnd('\n').lines()
    val sorted = if (reverse) lines.sortedDescending() else lines.sorted()
    return StageOutcome(state, sorted.joinToString("\n"), 0, false)
  }

  private fun handleUniq(state: MockTerminalState, args: List<String>, stdin: String?): StageOutcome {
    val files = args.filterNot { it.startsWith("-") }
    val resolved = resolveTextInput(state, files, stdin, "uniq")
      ?: return StageOutcome(state, "uniq: missing file operand", 1, true)
    if (resolved.error != null) return StageOutcome(state, resolved.error, 1, true)

    val lines = if (resolved.content.isEmpty()) emptyList() else resolved.content.trimEnd('\n').lines()
    val deduped = mutableListOf<String>()
    for (line in lines) {
      if (deduped.lastOrNull() != line) deduped += line
    }
    return StageOutcome(state, deduped.joinToString("\n"), 0, false)
  }

  private fun handleFind(state: MockTerminalState, args: List<String>): StageOutcome {
    var startRaw = "."
    var namePattern: String? = null
    var i = 0
    while (i < args.size) {
      val arg = args[i]
      when (arg) {
        "-name" -> {
          namePattern = args.getOrNull(i + 1)
            ?: return StageOutcome(state, "find: missing argument to `-name'", 1, true)
          i += 2
        }
        else -> {
          if (arg.startsWith("-")) {
            return StageOutcome(state, "find: unknown predicate `$arg'", 1, true)
          }
          startRaw = arg
          i++
        }
      }
    }

    val startPath = resolvePath(state.currentPath, startRaw, state.user)
    val startNode = getNodeAt(state.root, startPath)
      ?: return StageOutcome(state, "find: '$startRaw': No such file or directory", 1, true)

    val matcher = namePattern?.let { globToRegex(it) }
    val results = mutableListOf<String>()
    fun walk(node: LinuxFsNode, displayPath: String) {
      val nameMatches = matcher == null || matcher.matches(node.name)
      if (nameMatches && displayPath.isNotEmpty()) {
        results += displayPath
      }
      if (node is LinuxFsNode.Directory) {
        node.children.values.sortedBy { it.name.lowercase() }.forEach { child ->
          val childDisplay = when {
            displayPath == "/" -> "/${child.name}"
            displayPath.endsWith("/") -> "$displayPath${child.name}"
            else -> "$displayPath/${child.name}"
          }
          walk(child, childDisplay)
        }
      }
    }

    val rootDisplay = if (startRaw == ".") "." else startRaw.trimEnd('/').ifEmpty { "/" }
    walk(startNode, rootDisplay)
    return StageOutcome(state, results.joinToString("\n"), 0, false)
  }

  private fun handleTree(state: MockTerminalState, args: List<String>): StageOutcome {
    val rawTarget = args.firstOrNull() ?: "."
    val path = resolvePath(state.currentPath, rawTarget, state.user)
    val node = getNodeAt(state.root, path)
      ?: return StageOutcome(state, "$rawTarget [error opening dir]", 1, true)
    if (node !is LinuxFsNode.Directory) {
      return StageOutcome(state, rawTarget, 0, false)
    }

    val sb = StringBuilder()
    sb.append(if (rawTarget == ".") state.displayWorkingDir() else rawTarget).append("\n")
    var dirs = 0
    var files = 0

    fun render(dir: LinuxFsNode.Directory, prefix: String) {
      val children = dir.children.values
        .filter { !it.name.startsWith(".") }
        .sortedBy { it.name.lowercase() }
      children.forEachIndexed { index, child ->
        val isLast = index == children.lastIndex
        val branch = if (isLast) "└── " else "├── "
        val label = if (child is LinuxFsNode.Directory) "${child.name}/" else child.name
        sb.append(prefix).append(branch).append(label).append("\n")
        if (child is LinuxFsNode.Directory) {
          dirs++
          render(child, prefix + if (isLast) "    " else "│   ")
        } else {
          files++
        }
      }
    }

    render(node, "")
    sb.append("\n$dirs directories, $files files")
    return StageOutcome(state, sb.toString(), 0, false)
  }

  private fun handleCp(state: MockTerminalState, args: List<String>): StageOutcome {
    var recursive = false
    val paths = mutableListOf<String>()
    for (arg in args) {
      if (arg.startsWith("-") && arg.length > 1) {
        for (ch in arg.drop(1)) {
          when (ch) {
            'r', 'R' -> recursive = true
            else -> return StageOutcome(state, "cp: invalid option -- '$ch'", 1, true)
          }
        }
      } else {
        paths += arg
      }
    }
    if (paths.isEmpty()) return StageOutcome(state, "cp: missing file operand", 1, true)
    if (paths.size < 2) return StageOutcome(state, "cp: missing destination file operand after '${paths[0]}'", 1, true)

    val srcRaw = paths[0]
    val dstRaw = paths[1]
    val srcPath = resolvePath(state.currentPath, srcRaw, state.user)
    val srcNode = getNodeAt(state.root, srcPath)
      ?: return StageOutcome(state, "cp: cannot stat '$srcRaw': No such file or directory", 1, true)

    if (srcNode is LinuxFsNode.Directory && !recursive) {
      return StageOutcome(state, "cp: -r not specified; omitting directory '$srcRaw'", 1, true)
    }

    val dstPath = resolvePath(state.currentPath, dstRaw, state.user)
    val existingDst = getNodeAt(state.root, dstPath)

    val newRoot = if (existingDst is LinuxFsNode.Directory) {
      val cloned = cloneNodeWithName(srcNode, srcNode.name)
      putNodeAt(state.root, dstPath, cloned)
    } else {
      if (dstPath.isEmpty()) {
        return StageOutcome(state, "cp: cannot overwrite directory '/'", 1, true)
      }
      val parentPath = dstPath.dropLast(1)
      val newName = dstPath.last()
      val parentNode = getNodeAt(state.root, parentPath)
      if (parentNode !is LinuxFsNode.Directory) {
        return StageOutcome(state, "cp: cannot create regular file '$dstRaw': No such file or directory", 1, true)
      }
      putNodeAt(state.root, parentPath, cloneNodeWithName(srcNode, newName))
    }

    return StageOutcome(state.copy(root = newRoot), "", 0, false)
  }

  private fun handleMv(state: MockTerminalState, args: List<String>): StageOutcome {
    val paths = args.filterNot { it.startsWith("-") }
    if (paths.isEmpty()) return StageOutcome(state, "mv: missing file operand", 1, true)
    if (paths.size < 2) return StageOutcome(state, "mv: missing destination file operand after '${paths[0]}'", 1, true)

    val srcRaw = paths[0]
    val dstRaw = paths[1]
    val srcPath = resolvePath(state.currentPath, srcRaw, state.user)
    if (srcPath.isEmpty()) {
      return StageOutcome(state, "mv: cannot move '/'", 1, true)
    }
    val srcNode = getNodeAt(state.root, srcPath)
      ?: return StageOutcome(state, "mv: cannot stat '$srcRaw': No such file or directory", 1, true)

    val dstPath = resolvePath(state.currentPath, dstRaw, state.user)
    val existingDst = getNodeAt(state.root, dstPath)

    var nextRoot = removeNodeAt(state.root, srcPath)
    nextRoot = if (existingDst is LinuxFsNode.Directory) {
      putNodeAt(nextRoot, dstPath, srcNode)
    } else {
      if (dstPath.isEmpty()) {
        return StageOutcome(state, "mv: cannot overwrite '/'", 1, true)
      }
      val parentPath = dstPath.dropLast(1)
      val newName = dstPath.last()
      val parentNode = getNodeAt(nextRoot, parentPath)
      if (parentNode !is LinuxFsNode.Directory) {
        return StageOutcome(state, "mv: cannot move '$srcRaw' to '$dstRaw': No such file or directory", 1, true)
      }
      putNodeAt(nextRoot, parentPath, cloneNodeWithName(srcNode, newName))
    }

    return StageOutcome(state.copy(root = nextRoot), "", 0, false)
  }

  private fun handleRm(state: MockTerminalState, args: List<String>): StageOutcome {
    var recursive = false
    var force = false
    val targets = mutableListOf<String>()

    for (arg in args) {
      if (arg.startsWith("-") && arg.length > 1) {
        for (ch in arg.drop(1)) {
          when (ch) {
            'r', 'R' -> recursive = true
            'f' -> force = true
            else -> return StageOutcome(state, "rm: invalid option -- '$ch'", 1, true)
          }
        }
      } else {
        targets += arg
      }
    }

    if (targets.isEmpty()) {
      return StageOutcome(state, "rm: missing operand", 1, true)
    }

    var currentRoot = state.root
    for (rawTarget in targets) {
      val path = resolvePath(state.currentPath, rawTarget, state.user)
      if (path.isEmpty() || path == listOf("home") || path == listOf("home", state.user)) {
        return StageOutcome(state, "rm: refusing to remove protected system/home directory '$rawTarget'", 1, true)
      }
      val node = getNodeAt(currentRoot, path)
      if (node == null) {
        if (!force) {
          return StageOutcome(state, "rm: cannot remove '$rawTarget': No such file or directory", 1, true)
        }
        continue
      }
      if (node is LinuxFsNode.Directory && !recursive) {
        return StageOutcome(state, "rm: cannot remove '$rawTarget': Is a directory (use -r)", 1, true)
      }
      currentRoot = removeNodeAt(currentRoot, path)
    }
    return StageOutcome(state.copy(root = currentRoot), "", 0, false)
  }

  private fun handleChmod(state: MockTerminalState, args: List<String>): StageOutcome {
    val cleanArgs = args.filterNot { it == "-R" }
    if (cleanArgs.size < 2) {
      return StageOutcome(state, "chmod: missing operand\nUsage: chmod MODE FILE", 1, true)
    }
    val modeSpec = cleanArgs[0]
    val targetRaw = cleanArgs[1]
    val path = resolvePath(state.currentPath, targetRaw, state.user)
    if (path.isEmpty()) {
      return StageOutcome(state, "chmod: cannot modify root '/'", 1, true)
    }
    val node = getNodeAt(state.root, path)
      ?: return StageOutcome(state, "chmod: cannot access '$targetRaw': No such file or directory", 1, true)

    val updatedPerms = applyPermissionMode(modeSpec, node.permissions)
      ?: return StageOutcome(state, "chmod: invalid mode: '$modeSpec'", 1, true)

    val updatedNode = when (node) {
      is LinuxFsNode.File -> node.copy(permissions = updatedPerms)
      is LinuxFsNode.Directory -> node.copy(permissions = updatedPerms)
    }
    val newRoot = putNodeAt(state.root, path.dropLast(1), updatedNode)
    return StageOutcome(state.copy(root = newRoot), "", 0, false)
  }

  private fun applyPermissionMode(modeSpec: String, current: String): String? {
    // Octal mode like 755, 644, 700, 777
    if (modeSpec.length == 3 && modeSpec.all { it in '0'..'7' }) {
      return modeSpec.map { digit ->
        val num = digit.digitToInt()
        buildString {
          append(if ((num and 4) != 0) 'r' else '-')
          append(if ((num and 2) != 0) 'w' else '-')
          append(if ((num and 1) != 0) 'x' else '-')
        }
      }.joinToString("")
    }

    // Symbolic mode like +x, u+x, a+rw, go-w
    val match = Regex("^([ugoa]*)([+-=])([rwx]+)$").matchEntire(modeSpec) ?: return null
    val who = match.groupValues[1].ifEmpty { "a" }
    val op = match.groupValues[2]
    val perms = match.groupValues[3]
    val chars = current.toCharArray()

    val indices = buildList {
      if ('u' in who || 'a' in who) add(0)
      if ('g' in who || 'a' in who) add(3)
      if ('o' in who || 'a' in who) add(6)
    }

    for (base in indices) {
      if (op == "=") {
        chars[base] = if ('r' in perms) 'r' else '-'
        chars[base + 1] = if ('w' in perms) 'w' else '-'
        chars[base + 2] = if ('x' in perms) 'x' else '-'
      } else {
        if ('r' in perms) chars[base] = if (op == "+") 'r' else '-'
        if ('w' in perms) chars[base + 1] = if (op == "+") 'w' else '-'
        if ('x' in perms) chars[base + 2] = if (op == "+") 'x' else '-'
      }
    }
    return String(chars)
  }

  private data class TextInputResult(val content: String = "", val error: String? = null)

  private fun resolveTextInput(
    state: MockTerminalState,
    files: List<String>,
    stdin: String?,
    cmdName: String
  ): TextInputResult? {
    if (files.isEmpty()) {
      return if (stdin != null) TextInputResult(content = stdin) else null
    }
    val sb = StringBuilder()
    for (rawFile in files) {
      val path = resolvePath(state.currentPath, rawFile, state.user)
      val node = getNodeAt(state.root, path)
        ?: return TextInputResult(error = "$cmdName: $rawFile: No such file or directory")
      if (node is LinuxFsNode.Directory) {
        return TextInputResult(error = "$cmdName: $rawFile: Is a directory")
      }
      sb.append((node as LinuxFsNode.File).content)
    }
    return TextInputResult(content = sb.toString())
  }

  private fun writeRedirection(
    root: LinuxFsNode.Directory,
    targetPath: List<String>,
    content: String,
    append: Boolean,
    rawTarget: String
  ): RedirectionWriteResult {
    if (targetPath.isEmpty()) {
      return RedirectionWriteResult(root, "bash: /: Is a directory")
    }
    val parentPath = targetPath.dropLast(1)
    val fileName = targetPath.last()
    val parentNode = getNodeAt(root, parentPath)
    if (parentNode !is LinuxFsNode.Directory) {
      return RedirectionWriteResult(root, "bash: $rawTarget: No such file or directory")
    }
    val existing = parentNode.children[fileName]
    if (existing is LinuxFsNode.Directory) {
      return RedirectionWriteResult(root, "bash: $rawTarget: Is a directory")
    }
    val previousContent = (existing as? LinuxFsNode.File)?.content.orEmpty()
    val newContent = if (append) previousContent + content else content
    val newFile = (existing as? LinuxFsNode.File)?.copy(content = newContent)
      ?: LinuxFsNode.File(name = fileName, content = newContent)
    return RedirectionWriteResult(putNodeAt(root, parentPath, newFile), null)
  }

  private data class RedirectionWriteResult(val newRoot: LinuxFsNode.Directory, val error: String?)

  private fun evaluateNewMissions(
    prevState: MockTerminalState,
    nextState: MockTerminalState,
    rawCommand: String,
    exitCode: Int,
    outputText: String
  ): List<LinuxPracticeMission> {
    if (exitCode != 0) return emptyList()

    val lowerCmd = rawCommand.trim().lowercase()
    return missions.filter { mission ->
      if (mission.id in prevState.completedMissionIds) return@filter false
      when (mission.id) {
        "mission_pwd" -> lowerCmd.startsWith("pwd") && outputText.trim() == nextState.absoluteWorkingDir()
        "mission_ls_hidden" -> {
          val isLs = lowerCmd == "ls" || lowerCmd.startsWith("ls ")
          isLs && lowerCmd.contains("a") && outputText.contains(".bashrc")
        }
        "mission_cd_logs" -> nextState.currentPath == listOf("home", nextState.user, "logs")
        "mission_grep_error" -> {
          lowerCmd.contains("grep") &&
            outputText.contains("ERROR", ignoreCase = true) &&
            outputText.contains("auth-service", ignoreCase = true)
        }
        "mission_mkdir" -> {
          getNodeAt(nextState.root, listOf("home", nextState.user, "workspace")) is LinuxFsNode.Directory
        }
        "mission_touch" -> {
          lowerCmd.contains("touch") &&
            getNodeAt(nextState.root, listOf("home", nextState.user, "workspace", "hello.txt")) is LinuxFsNode.File
        }
        "mission_echo_redirect" -> {
          val file = getNodeAt(nextState.root, listOf("home", nextState.user, "workspace", "hello.txt")) as? LinuxFsNode.File
          lowerCmd.contains("echo") && lowerCmd.contains(">") && file != null && file.content.isNotBlank()
        }
        "mission_cp" -> {
          val workspace = getNodeAt(nextState.root, listOf("home", nextState.user, "workspace")) as? LinuxFsNode.Directory
          lowerCmd.contains("cp") &&
            workspace != null &&
            workspace.children.values.any { it is LinuxFsNode.File && it.content.contains("Linux Study Notes") }
        }
        "mission_chmod" -> {
          val deploy = getNodeAt(nextState.root, listOf("home", nextState.user, "projects", "deploy.sh")) as? LinuxFsNode.File
          deploy != null && deploy.permissions.contains("x")
        }
        "mission_rm" -> {
          val hadFileBefore = getNodeAt(prevState.root, listOf("home", prevState.user, "workspace", "hello.txt")) != null
          val goneNow = getNodeAt(nextState.root, listOf("home", nextState.user, "workspace", "hello.txt")) == null
          lowerCmd.contains("rm") && hadFileBefore && goneNow
        }
        else -> false
      }
    }
  }

  fun resolvePath(currentPath: List<String>, rawPath: String, user: String = HOME_USER): List<String> {
    val expanded = when {
      rawPath == "~" -> "/home/$user"
      rawPath.startsWith("~/") -> "/home/$user/${rawPath.removePrefix("~/")}"
      else -> rawPath
    }
    val segments = if (expanded.startsWith("/")) {
      mutableListOf()
    } else {
      currentPath.toMutableList()
    }
    for (part in expanded.split('/')) {
      when (part) {
        "", "." -> Unit
        ".." -> if (segments.isNotEmpty()) segments.removeAt(segments.lastIndex)
        else -> segments.add(part)
      }
    }
    return segments
  }

  fun getNodeAt(root: LinuxFsNode.Directory, path: List<String>): LinuxFsNode? {
    var cursor: LinuxFsNode = root
    for (segment in path) {
      val dir = cursor as? LinuxFsNode.Directory ?: return null
      cursor = dir.children[segment] ?: return null
    }
    return cursor
  }

  private fun putNodeAt(
    dir: LinuxFsNode.Directory,
    parentPath: List<String>,
    node: LinuxFsNode
  ): LinuxFsNode.Directory {
    if (parentPath.isEmpty()) {
      return dir.copy(children = dir.children + (node.name to node))
    }
    val head = parentPath.first()
    val childDir = dir.children[head] as? LinuxFsNode.Directory ?: return dir
    val updatedChild = putNodeAt(childDir, parentPath.drop(1), node)
    return dir.copy(children = dir.children + (head to updatedChild))
  }

  private fun removeNodeAt(
    dir: LinuxFsNode.Directory,
    targetPath: List<String>
  ): LinuxFsNode.Directory {
    if (targetPath.isEmpty()) return dir
    if (targetPath.size == 1) {
      return dir.copy(children = dir.children - targetPath.first())
    }
    val head = targetPath.first()
    val childDir = dir.children[head] as? LinuxFsNode.Directory ?: return dir
    val updatedChild = removeNodeAt(childDir, targetPath.drop(1))
    return dir.copy(children = dir.children + (head to updatedChild))
  }

  private fun cloneNodeWithName(node: LinuxFsNode, newName: String): LinuxFsNode {
    return when (node) {
      is LinuxFsNode.File -> node.copy(name = newName)
      is LinuxFsNode.Directory -> node.copy(name = newName)
    }
  }

  private fun globToRegex(glob: String): Regex {
    val sb = StringBuilder("^")
    for (ch in glob) {
      when (ch) {
        '*' -> sb.append(".*")
        '?' -> sb.append(".")
        '.', '(', ')', '+', '|', '^', '$', '@', '%', '\\', '[', ']', '{', '}' -> sb.append("\\").append(ch)
        else -> sb.append(ch)
      }
    }
    sb.append("$")
    return Regex(sb.toString())
  }

  private fun handleLocate(state: MockTerminalState, args: List<String>): StageOutcome {
    var ignoreCase = false
    val patterns = mutableListOf<String>()
    args.forEach { arg ->
      when {
        arg == "-i" -> ignoreCase = true
        arg.startsWith("-") -> return StageOutcome(state, "locate: invalid option '$arg'", 1, true)
        else -> patterns += arg
      }
    }
    val pattern = patterns.firstOrNull()
      ?: return StageOutcome(state, "locate: no pattern to search for specified", 1, true)

    val allPaths = mutableListOf<String>()
    fun collect(dir: LinuxFsNode.Directory, prefix: String) {
      dir.children.values.sortedBy { it.name.lowercase() }.forEach { child ->
        val full = if (prefix == "/") "/${child.name}" else "$prefix/${child.name}"
        allPaths += full
        if (child is LinuxFsNode.Directory) collect(child, full)
      }
    }
    collect(state.root, "/")
    val hits = allPaths.filter { it.contains(pattern, ignoreCase = ignoreCase) }
    return StageOutcome(state, hits.joinToString("\n"), if (hits.isEmpty()) 1 else 0, false)
  }

  private fun handleCal(state: MockTerminalState, args: List<String>): StageOutcome {
    val clean = args.filterNot { it.startsWith("-") }
    val today = java.time.LocalDate.now()
    val month = clean.getOrNull(0)?.toIntOrNull()?.takeIf { it in 1..12 } ?: today.monthValue
    val year = clean.getOrNull(1)?.toIntOrNull()?.takeIf { it in 1900..2100 } ?: today.year
    val ym = java.time.YearMonth.of(year, month)
    val title = "${ym.month.name.lowercase().replaceFirstChar { it.uppercase() }} $year"
    val headerPad = ((20 - title.length).coerceAtLeast(0)) / 2
    val sb = StringBuilder()
    sb.append(" ".repeat(headerPad)).append(title).append("\n")
    sb.append("Su Mo Tu We Th Fr Sa\n")
    val firstDayCol = ym.atDay(1).dayOfWeek.value % 7 // Sunday = 0
    sb.append("   ".repeat(firstDayCol))
    var col = firstDayCol
    for (day in 1..ym.lengthOfMonth()) {
      sb.append(day.toString().padStart(2))
      col++
      if (col == 7 && day < ym.lengthOfMonth()) {
        sb.append("\n")
        col = 0
      } else if (day < ym.lengthOfMonth()) {
        sb.append(" ")
      }
    }
    return StageOutcome(state, sb.toString(), 0, false)
  }

  private fun handleDf(state: MockTerminalState, args: List<String>): StageOutcome {
    val human = "-h" in args || args.isEmpty()
    val out = if (human) {
      """
      Filesystem      Size  Used Avail Use% Mounted on
      /dev/sda1        40G  8.4G   30G  22% /
      tmpfs           1.9G   12M  1.9G   1% /tmp
      /dev/sda2       100G   18G   77G  19% /home
      """.trimIndent()
    } else {
      """
      Filesystem     1K-blocks     Used Available Use% Mounted on
      /dev/sda1       41943040  8808038  31457280  22% /
      tmpfs            1992294    12288   1980006   1% /tmp
      /dev/sda2      104857600 18874368  80740352  19% /home
      """.trimIndent()
    }
    return StageOutcome(state, out, 0, false)
  }

  private fun handleDu(state: MockTerminalState, args: List<String>): StageOutcome {
    var summaryOnly = false
    var human = false
    val targets = mutableListOf<String>()
    args.forEach { arg ->
      if (arg.startsWith("-") && arg.length > 1) {
        arg.drop(1).forEach { ch ->
          when (ch) {
            's' -> summaryOnly = true
            'h' -> human = true
            else -> return StageOutcome(state, "du: invalid option -- '$ch'", 1, true)
          }
        }
      } else {
        targets += arg
      }
    }
    val rawTargets = if (targets.isEmpty()) listOf(".") else targets
    val lines = mutableListOf<String>()

    fun nodeBytes(node: LinuxFsNode): Int = when (node) {
      is LinuxFsNode.File -> node.sizeBytes.coerceAtLeast(1024)
      is LinuxFsNode.Directory -> 4096 + node.children.values.sumOf { nodeBytes(it) }
    }

    fun formatSize(bytes: Int): String {
      val kb = (bytes + 1023) / 1024
      return if (human) {
        if (kb >= 1024) "${kb / 1024}M" else "${kb}K"
      } else {
        kb.toString()
      }
    }

    for (raw in rawTargets) {
      val path = resolvePath(state.currentPath, raw, state.user)
      val node = getNodeAt(state.root, path)
        ?: return StageOutcome(state, "du: cannot access '$raw': No such file or directory", 1, true)
      if (summaryOnly || node is LinuxFsNode.File) {
        lines += "${formatSize(nodeBytes(node)).padEnd(8)}$raw"
      } else if (node is LinuxFsNode.Directory) {
        node.children.values.filterIsInstance<LinuxFsNode.Directory>().sortedBy { it.name }.forEach { child ->
          val childLabel = if (raw == ".") "./${child.name}" else "${raw.trimEnd('/')}/${child.name}"
          lines += "${formatSize(nodeBytes(child)).padEnd(8)}$childLabel"
        }
        lines += "${formatSize(nodeBytes(node)).padEnd(8)}$raw"
      }
    }
    return StageOutcome(state, lines.joinToString("\n"), 0, false)
  }

  private fun handleFree(state: MockTerminalState, args: List<String>): StageOutcome {
    val human = "-h" in args
    val out = if (human) {
      """
                     total        used        free      shared  buff/cache   available
      Mem:           3.8Gi       1.1Gi       1.4Gi        48Mi       1.3Gi       2.5Gi
      Swap:          2.0Gi          0B       2.0Gi
      """.trimIndent()
    } else {
      """
                     total        used        free      shared  buff/cache   available
      Mem:            3891        1126        1433          49        1331        2560
      Swap:           2048           0        2048
      """.trimIndent()
    }
    return StageOutcome(state, out, 0, false)
  }

  private fun handlePs(state: MockTerminalState, args: List<String>): StageOutcome {
    val lines = mutableListOf("  PID TTY          TIME CMD")
    if ("aux" in args || "-ef" in args) {
      lines.clear()
      lines += "USER       PID %CPU %MEM    VSZ   RSS TTY      STAT START   TIME COMMAND"
      lines += "root         1  0.0  0.2 169320 11200 ?        Ss   09:00   0:01 /sbin/init"
      lines += "${state.user.padEnd(10)} 142  0.1  0.1  14200  5120 pts/0    Ss   09:05   0:00 -bash"
      state.simulatedJobs.forEach { job ->
        lines += "${state.user.padEnd(10)} ${job.pid.toString().padStart(3)}  0.2  0.3  28400  9600 pts/0    S    09:12   0:00 ${job.command}"
      }
      lines += "${state.user.padEnd(10)} 301  0.0  0.1  11800  3400 pts/0    R+   09:30   0:00 ps ${args.joinToString(" ")}"
    } else {
      lines += "  142 pts/0    00:00:00 bash"
      state.simulatedJobs.forEach { job ->
        lines += "${job.pid.toString().padStart(5)} pts/0    00:00:01 ${job.command.substringBefore(" ")}"
      }
      lines += "  301 pts/0    00:00:00 ps"
    }
    return StageOutcome(state, lines.joinToString("\n"), 0, false)
  }

  private fun handleTop(state: MockTerminalState): StageOutcome {
    val taskCount = 2 + state.simulatedJobs.size
    val out = buildString {
      appendLine("top - 09:30:00 up 4 days,  2:15,  1 user,  load average: 0.14, 0.09, 0.05")
      appendLine("Tasks: $taskCount total,   1 running, ${taskCount - 1} sleeping,   0 stopped,   0 zombie")
      appendLine("%Cpu(s):  3.2 us,  1.1 sy,  0.0 ni, 95.5 id,  0.2 wa,  0.0 hi,  0.0 si")
      appendLine("MiB Mem :   3891.0 total,   1433.0 free,   1126.0 used,   1332.0 buff/cache")
      appendLine()
      appendLine("  PID USER      PR  NI    VIRT    RES  S  %CPU  %MEM COMMAND")
      appendLine("    1 root      20   0  169320  11200  S   0.0   0.3 systemd")
      appendLine("  142 ${state.user.padEnd(9)} 20   0   14200   5120  S   0.3   0.1 bash")
      state.simulatedJobs.forEach { job ->
        appendLine("${job.pid.toString().padStart(5)} ${state.user.padEnd(9)} 20   0   28400   9600  S   0.7   0.2 ${job.command.substringBefore(" ")}")
      }
      append("(Snapshot view in simulated mobile terminal — try 'ps aux', 'jobs', or 'kill <pid>')")
    }
    return StageOutcome(state, out, 0, false)
  }

  private fun handleJobs(state: MockTerminalState, args: List<String>): StageOutcome {
    val withPid = "-l" in args
    if (state.simulatedJobs.isEmpty()) {
      return StageOutcome(state, "", 0, false)
    }
    val text = state.simulatedJobs.mapIndexed { idx, job ->
      val marker = if (idx == state.simulatedJobs.lastIndex) "+" else " "
      if (withPid) "[${job.jobId}]$marker ${job.pid} ${job.status.padEnd(10)} ${job.command} &"
      else "[${job.jobId}]$marker  ${job.status.padEnd(10)} ${job.command} &"
    }.joinToString("\n")
    return StageOutcome(state, text, 0, false)
  }

  private fun handleKill(state: MockTerminalState, args: List<String>): StageOutcome {
    if (args.isEmpty()) {
      return StageOutcome(state, "kill: usage: kill [-s sigspec | -signum] pid ...", 2, true)
    }
    if ("-l" in args) {
      return StageOutcome(state, " 1) SIGHUP   2) SIGINT   9) SIGKILL  15) SIGTERM", 0, false)
    }
    var signalLabel = "SIGTERM"
    val pidArgs = mutableListOf<String>()
    args.forEach { arg ->
      if (arg.startsWith("-")) {
        signalLabel = when (arg.uppercase()) {
          "-9", "-KILL", "-SIGKILL" -> "SIGKILL"
          "-15", "-TERM", "-SIGTERM" -> "SIGTERM"
          "-1", "-HUP", "-SIGHUP" -> "SIGHUP"
          else -> arg.removePrefix("-")
        }
      } else {
        pidArgs += arg
      }
    }
    if (pidArgs.isEmpty()) {
      return StageOutcome(state, "kill: missing PID operand", 2, true)
    }
    var nextJobs = state.simulatedJobs
    val notes = mutableListOf<String>()
    for (rawPid in pidArgs) {
      val pid = rawPid.toIntOrNull()
        ?: return StageOutcome(state, "bash: kill: $rawPid: arguments must be process or job IDs", 1, true)
      if (pid == 1 || pid == 142) {
        return StageOutcome(state, "bash: kill: ($pid) - Operation not permitted on protected session process", 1, true)
      }
      val target = nextJobs.firstOrNull { it.pid == pid }
        ?: return StageOutcome(state, "bash: kill: ($pid) - No such process", 1, true)
      nextJobs = nextJobs.filterNot { it.pid == pid }
      notes += "[$signalLabel] Simulated termination of PID $pid (${target.command})"
    }
    return StageOutcome(state.copy(simulatedJobs = nextJobs), notes.joinToString("\n"), 0, false)
  }

  private fun handleChown(state: MockTerminalState, args: List<String>): StageOutcome {
    val cleanArgs = args.filterNot { it == "-R" }
    if (cleanArgs.size < 2) {
      return StageOutcome(state, "chown: missing operand\nUsage: chown OWNER[:GROUP] FILE", 1, true)
    }
    val ownerSpec = cleanArgs[0].substringBefore(":").ifBlank { return StageOutcome(state, "chown: invalid owner '${cleanArgs[0]}'", 1, true) }
    val targetRaw = cleanArgs[1]
    val path = resolvePath(state.currentPath, targetRaw, state.user)
    if (path.isEmpty() || path.first() in listOf("etc", "var")) {
      return StageOutcome(
        state,
        "chown: changing ownership of '$targetRaw': Operation not permitted (simulated non-root user '${state.user}')",
        1,
        true
      )
    }
    val node = getNodeAt(state.root, path)
      ?: return StageOutcome(state, "chown: cannot access '$targetRaw': No such file or directory", 1, true)
    val updatedNode = when (node) {
      is LinuxFsNode.File -> node.copy(owner = ownerSpec)
      is LinuxFsNode.Directory -> node.copy(owner = ownerSpec)
    }
    val newRoot = putNodeAt(state.root, path.dropLast(1), updatedNode)
    return StageOutcome(
      state.copy(root = newRoot),
      "(Simulated learning environment) Updated owner of '$targetRaw' to '$ownerSpec'",
      0,
      false
    )
  }

  private fun buildHelpText(): String = buildString {
    appendLine("Supported Linux Commands (Simulation Sandbox):")
    appendLine("  Navigation : pwd, ls [-la], cd [dir], tree [dir], find [dir] -name PAT, locate PAT")
    appendLine("  Files/Dirs : mkdir [-p], rmdir, touch, cp [-r], mv, rm [-r], chmod, chown")
    appendLine("  Inspection : cat [-n], head [-n N], tail [-n N], wc [-l|-w|-c]")
    appendLine("  Text/Pipes : echo TEXT [>|>> FILE], grep [-inv] PAT FILE, sort [-r], uniq")
    appendLine("  System     : uname -a, whoami, date, cal, uptime, df -h, du -sh, free -h")
    appendLine("  Processes  : ps [aux], top, jobs [-l], kill [-9|-15] PID, cmd &")
    append("  Shell      : VAR=val, export, ;, &&, |, >, >>, clear, history, man <cmd>")
  }
}
