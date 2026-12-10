package com.example.data

import com.example.model.CompilerLanguage
import com.example.model.LinuxPracticalProject

object LinuxProjectsData {
  private val extraApplications = mapOf(
    1 to listOf("Prometheus Node Exporter custom textfile collectors", "Production VM & Kubernetes node health cron probes"),
    2 to listOf("Automated PostgreSQL/etc snapshot rotation", "Immutable artifact sealing pipelines"),
    3 to listOf("Custom SOC fail2ban log ingestion filters", "SSH intrusion audit pipelines"),
    4 to listOf("Lightweight host File Integrity Monitoring (FIM)", "Compliance config-drift detection on Linux servers"),
    5 to listOf("API gateway latency & 5xx alerting analyzers", "Edge proxy log post-mortems"),
    6 to listOf("Automated C library regression CI runners", "Sanitizer + strict `-Werror` verification gates"),
    7 to listOf("ETL log-to-JSON stream converters in minimal containers", "CI metric payload builders without Python/Node"),
    8 to listOf("Custom Unix shell job pipelines", "Daemon command runner wrappers in C"),
    9 to listOf("High-throughput backup copy engines", "Permission-preserving container layer copiers"),
    10 to listOf("Filesystem quota & disk tree auditors", "Cycle-safe deployment artifact scanners"),
    11 to listOf("Multi-threaded C microservice task workers", "High-concurrency batch image/log processors"),
    12 to listOf("High-scale reverse proxies & async C event loops", "Telemetry socket multiplexers"),
    13 to listOf("Zero-copy shared-memory IPC ring buffers", "Low-latency multi-process sensor/financial feeds"),
    14 to listOf("12-factor production Linux CLI tools in C", "Systemd service wrapper binaries"),
    15 to listOf("Full release artifact verification gates", "Self-testing embedded Linux deployment scripts")
  )

  val projects: List<LinuxPracticalProject> by lazy {
    LinuxLessonsM16Data.lessons
      .sortedBy { it.number }
      .mapIndexed { idx, lesson ->
        val projNum = idx + 1
        val difficulty = when {
          projNum <= 4 -> "Intermediate"
          projNum <= 10 -> "Advanced"
          else -> "Systems Architect"
        }
        val tools = lesson.syntax
          .split(",")
          .map { it.trim() }
          .filter { it.isNotEmpty() }
        val steps = buildList {
          add("Architecture: ${lesson.architectureSummary}")
          add(lesson.detailedExplanation)
          lesson.lineByLineExplanation.forEach { (line, desc) ->
            add("Key Code ($line): $desc")
          }
          add("Hardening Tip: ${lesson.interviewQuestions.firstOrNull()?.answer ?: "Add explicit error checks and clean resource teardown."}")
        }
        LinuxPracticalProject(
          id = "linux_proj_${projNum.toString().padStart(2, '0')}",
          number = projNum,
          title = lesson.topicName.removePrefix("Project $projNum: "),
          difficulty = difficulty,
          language = lesson.codeLanguage,
          overview = lesson.introduction,
          objective = lesson.definition,
          architecture = lesson.architectureSummary,
          requiredTools = tools,
          sourceCode = lesson.workingProgram,
          sampleStdin = lesson.sampleStdin,
          stepByStepExplanation = steps,
          expectedResult = lesson.expectedOutput,
          realWorldApplications = extraApplications[projNum] ?: lesson.realWorldApplications
        )
      }
  }
}
