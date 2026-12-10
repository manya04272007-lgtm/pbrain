package com.example.model

enum class CyberTimeRange(val label: String) {
  H24("24H"),
  D7("7D"),
  D30("30D")
}

enum class CyberDashboardCategory(val label: String) {
  ALL("All"),
  NETWORK("Network"),
  THREATS("Threats"),
  FIREWALL("Firewall"),
  MALWARE("Malware"),
  AUTH("Auth & Login")
}

enum class CyberPracticeDifficulty(val label: String) {
  EASY("Easy"),
  MEDIUM("Medium"),
  HARD("Hard")
}

enum class CyberPracticeSubMode(val label: String) {
  DOMAINS("15 Security Domains"),
  CODE_LABS("Code Samples (Py/C/Java/Bash)"),
  DRILLS("Defense Drills")
}

enum class CyberSimScenario(val label: String, val summary: String) {
  TRAFFIC_SPIKE("Load Network Traffic", "Simulates inbound/outbound bandwidth bursts across web & API gateways."),
  LOG_ANOMALY("Analyze Security Logs", "Injects simulated syslog auth failures and elevated HTTP 403/500 events."),
  SUSPICIOUS_LOGIN("Suspicious Login Patterns", "Simulates credential stuffing bursts from unknown subnets with MFA blocks."),
  THREAT_TRIAGE("Classify Threat Events", "Generates categorized simulated Phishing, Port Scan, and SQLi probes."),
  FIREWALL_SURGE("Examine Firewall Events", "Simulates blocked outbound C2 port probes vs allowed TLS 443 flows."),
  MALWARE_SCAN("Malware Classification", "Classifies safe vs suspicious educational sample hashes & risk levels.")
}

data class CyberNetworkPoint(
  val label: String,
  val incomingMb: Float,
  val outgoingMb: Float
)

data class CyberThreatMetric(
  val category: String,
  val detectedCount: Int,
  val severityWeight: Float,
  val highSeverityCount: Int
)

data class CyberAttackStat(
  val eventType: String,
  val frequency: Int,
  val trendDeltaPercent: Int
)

data class CyberFirewallPoint(
  val label: String,
  val allowedCount: Int,
  val blockedCount: Int
)

data class CyberMalwareSlice(
  val label: String,
  val count: Int,
  val isSuspiciousOrThreat: Boolean
)

data class CyberLoginPoint(
  val label: String,
  val successCount: Int,
  val failedCount: Int,
  val suspiciousCount: Int
)

data class CyberRiskSlice(
  val level: String,
  val count: Int,
  val weightMultiplier: Int
)

data class CyberSimulationLogItem(
  val id: String,
  val timestamp: String,
  val category: String,
  val summary: String,
  val severity: String
)

data class CyberDashboardStats(
  val totalNetworkEvents: Int,
  val detectedThreats: Int,
  val blockedConnections: Int,
  val suspiciousLoginEvents: Int,
  val malwareSamplesAnalyzed: Int,
  val overallRiskLabel: String,
  val overallRiskScore: Int
)

data class CyberDashboardSnapshot(
  val timeRange: CyberTimeRange,
  val categoryFilter: CyberDashboardCategory,
  val networkTraffic: List<CyberNetworkPoint>,
  val threatDetection: List<CyberThreatMetric>,
  val attackStats: List<CyberAttackStat>,
  val firewallActivity: List<CyberFirewallPoint>,
  val malwareDistribution: List<CyberMalwareSlice>,
  val malwareCategoryStats: List<CyberThreatMetric>,
  val loginActivity: List<CyberLoginPoint>,
  val securityRisk: List<CyberRiskSlice>,
  val simulationEvents: List<CyberSimulationLogItem>
) {
  fun computeStats(): CyberDashboardStats {
    val netTotal = networkTraffic.sumOf { (it.incomingMb + it.outgoingMb).toInt() }
    val threatTotal = threatDetection.sumOf { it.detectedCount }
    val blockedTotal = firewallActivity.sumOf { it.blockedCount }
    val suspiciousLogins = loginActivity.sumOf { it.suspiciousCount }
    val malwareTotal = malwareDistribution.sumOf { it.count }
    val totalRiskItems = securityRisk.sumOf { it.count }.coerceAtLeast(1)
    val weighted = securityRisk.sumOf { it.count * it.weightMultiplier }
    val normalizedScore = if (securityRisk.sumOf { it.count } == 0) {
      0
    } else {
      ((weighted.toFloat() / (totalRiskItems * 4f)) * 100f).toInt().coerceIn(0, 100)
    }
    val riskLabel = when {
      normalizedScore == 0 -> "Idle (Cleared)"
      normalizedScore >= 70 -> "Critical"
      normalizedScore >= 50 -> "High"
      normalizedScore >= 28 -> "Medium"
      else -> "Low"
    }
    return CyberDashboardStats(
      totalNetworkEvents = netTotal,
      detectedThreats = threatTotal,
      blockedConnections = blockedTotal,
      suspiciousLoginEvents = suspiciousLogins,
      malwareSamplesAnalyzed = malwareTotal,
      overallRiskLabel = riskLabel,
      overallRiskScore = normalizedScore
    )
  }
}

data class CyberPracticeDomain(
  val id: String,
  val number: Int,
  val title: String,
  val difficulty: CyberPracticeDifficulty,
  val introduction: String,
  val concepts: List<String>,
  val practicalExample: String,
  val sampleCodeId: String,
  val exerciseQuestion: String,
  val exerciseOptions: List<String>,
  val correctOptionIndex: Int,
  val expectedResult: String,
  val detailedExplanation: String
)

data class CyberCodeSample(
  val id: String,
  val title: String,
  val domainCategory: String,
  val language: CompilerLanguage,
  val difficulty: CyberPracticeDifficulty,
  val learningObjective: String = "",
  val problemDescription: String,
  val starterSkeleton: String = "",
  val sourceCode: String,
  val sampleInput: String,
  val expectedOutput: String,
  val explanation: String
)
