package com.example.data.cyber

import com.example.model.CyberAttackStat
import com.example.model.CyberDashboardCategory
import com.example.model.CyberDashboardSnapshot
import com.example.model.CyberFirewallPoint
import com.example.model.CyberLoginPoint
import com.example.model.CyberMalwareSlice
import com.example.model.CyberNetworkPoint
import com.example.model.CyberRiskSlice
import com.example.model.CyberSimScenario
import com.example.model.CyberSimulationLogItem
import com.example.model.CyberThreatMetric
import com.example.model.CyberTimeRange

object CyberSecurityDashboardData {

  fun buildBaselineSnapshot(
    timeRange: CyberTimeRange = CyberTimeRange.H24,
    categoryFilter: CyberDashboardCategory = CyberDashboardCategory.ALL
  ): CyberDashboardSnapshot {
    val scale = when (timeRange) {
      CyberTimeRange.H24 -> 1
      CyberTimeRange.D7 -> 5
      CyberTimeRange.D30 -> 18
    }

    val labels = when (timeRange) {
      CyberTimeRange.H24 -> listOf("00h", "04h", "08h", "12h", "16h", "20h")
      CyberTimeRange.D7 -> listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
      CyberTimeRange.D30 -> listOf("W1", "W2", "W3", "W4", "W5", "W6")
    }

    val incomingBase = listOf(140f, 115f, 230f, 320f, 290f, 210f)
    val outgoingBase = listOf(95f, 80f, 170f, 240f, 205f, 160f)
    val networkTraffic = labels.mapIndexed { i, lbl ->
      CyberNetworkPoint(lbl, incomingBase[i] * scale, outgoingBase[i] * scale)
    }

    val threatDetection = listOf(
      CyberThreatMetric("Phishing", 14 * scale, 3.2f, 5 * scale),
      CyberThreatMetric("Brute Force", 22 * scale, 3.8f, 9 * scale),
      CyberThreatMetric("Port Scan", 31 * scale, 2.4f, 6 * scale),
      CyberThreatMetric("SQLi Probe", 9 * scale, 4.1f, 6 * scale),
      CyberThreatMetric("Malware Hash", 12 * scale, 4.5f, 8 * scale)
    )

    val attackStats = listOf(
      CyberAttackStat("Credential Stuffing", 28 * scale, +12),
      CyberAttackStat("XSS Payload Probe", 17 * scale, -4),
      CyberAttackStat("SQLi Pattern", 11 * scale, +6),
      CyberAttackStat("Recon / Port Sweep", 35 * scale, +9),
      CyberAttackStat("Phishing Link", 19 * scale, -3)
    )

    val allowedBase = listOf(420, 390, 680, 910, 840, 610)
    val blockedBase = listOf(28, 19, 54, 72, 61, 39)
    val firewallActivity = labels.mapIndexed { i, lbl ->
      CyberFirewallPoint(lbl, allowedBase[i] * scale, blockedBase[i] * scale)
    }

    val malwareDistribution = listOf(
      CyberMalwareSlice("Safe Samples", 160 * scale, isSuspiciousOrThreat = false),
      CyberMalwareSlice("Suspicious Heuristic", 26 * scale, isSuspiciousOrThreat = true),
      CyberMalwareSlice("Quarantined Dropper", 14 * scale, isSuspiciousOrThreat = true),
      CyberMalwareSlice("Adware / PUA", 18 * scale, isSuspiciousOrThreat = true)
    )

    val malwareCategoryStats = listOf(
      CyberThreatMetric("Benign", 160 * scale, 1.0f, 0),
      CyberThreatMetric("Trojan Sim", 12 * scale, 4.3f, 9 * scale),
      CyberThreatMetric("Ransomware Sim", 6 * scale, 4.9f, 6 * scale),
      CyberThreatMetric("Spyware Sim", 14 * scale, 3.5f, 7 * scale),
      CyberThreatMetric("Adware Sim", 18 * scale, 2.1f, 3 * scale)
    )

    val successLoginBase = listOf(120, 95, 340, 480, 410, 260)
    val failedLoginBase = listOf(18, 14, 42, 65, 51, 29)
    val suspiciousLoginBase = listOf(4, 3, 14, 24, 17, 9)
    val loginActivity = labels.mapIndexed { i, lbl ->
      CyberLoginPoint(
        label = lbl,
        successCount = successLoginBase[i] * scale,
        failedCount = failedLoginBase[i] * scale,
        suspiciousCount = suspiciousLoginBase[i] * scale
      )
    }

    val securityRisk = listOf(
      CyberRiskSlice("Low", 48 * scale, 1),
      CyberRiskSlice("Medium", 29 * scale, 2),
      CyberRiskSlice("High", 16 * scale, 3),
      CyberRiskSlice("Critical", 7 * scale, 4)
    )

    val initialEvents = listOf(
      CyberSimulationLogItem(
        id = "sim_init_1",
        timestamp = "T-05m",
        category = "SIMULATED DATA",
        summary = "Loaded baseline educational dataset (${timeRange.label}) — firewall blocked ${blockedBase.last() * scale} simulated probes.",
        severity = "INFO"
      ),
      CyberSimulationLogItem(
        id = "sim_init_2",
        timestamp = "T-02m",
        category = "DEMO LOG",
        summary = "Sample auth log audit: ${suspiciousLoginBase.sum() * scale} suspicious login attempts isolated by MFA rate limiter.",
        severity = "MEDIUM"
      )
    )

    return CyberDashboardSnapshot(
      timeRange = timeRange,
      categoryFilter = categoryFilter,
      networkTraffic = networkTraffic,
      threatDetection = threatDetection,
      attackStats = attackStats,
      firewallActivity = firewallActivity,
      malwareDistribution = malwareDistribution,
      malwareCategoryStats = malwareCategoryStats,
      loginActivity = loginActivity,
      securityRisk = securityRisk,
      simulationEvents = initialEvents
    )
  }

  fun clearSnapshot(
    timeRange: CyberTimeRange,
    categoryFilter: CyberDashboardCategory
  ): CyberDashboardSnapshot {
    val zeroLabels = when (timeRange) {
      CyberTimeRange.H24 -> listOf("00h", "04h", "08h", "12h", "16h", "20h")
      CyberTimeRange.D7 -> listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
      CyberTimeRange.D30 -> listOf("W1", "W2", "W3", "W4", "W5", "W6")
    }
    return CyberDashboardSnapshot(
      timeRange = timeRange,
      categoryFilter = categoryFilter,
      networkTraffic = zeroLabels.map { CyberNetworkPoint(it, 0f, 0f) },
      threatDetection = listOf(
        CyberThreatMetric("Phishing", 0, 1f, 0),
        CyberThreatMetric("Brute Force", 0, 1f, 0),
        CyberThreatMetric("Port Scan", 0, 1f, 0),
        CyberThreatMetric("SQLi Probe", 0, 1f, 0),
        CyberThreatMetric("Malware Hash", 0, 1f, 0)
      ),
      attackStats = listOf(
        CyberAttackStat("Credential Stuffing", 0, 0),
        CyberAttackStat("XSS Payload Probe", 0, 0),
        CyberAttackStat("SQLi Pattern", 0, 0),
        CyberAttackStat("Recon / Port Sweep", 0, 0),
        CyberAttackStat("Phishing Link", 0, 0)
      ),
      firewallActivity = zeroLabels.map { CyberFirewallPoint(it, 0, 0) },
      malwareDistribution = listOf(
        CyberMalwareSlice("Safe Samples", 0, false),
        CyberMalwareSlice("Suspicious Heuristic", 0, true),
        CyberMalwareSlice("Quarantined Dropper", 0, true),
        CyberMalwareSlice("Adware / PUA", 0, true)
      ),
      malwareCategoryStats = listOf(
        CyberThreatMetric("Benign", 0, 1f, 0),
        CyberThreatMetric("Trojan Sim", 0, 1f, 0),
        CyberThreatMetric("Ransomware Sim", 0, 1f, 0)
      ),
      loginActivity = zeroLabels.map { CyberLoginPoint(it, 0, 0, 0) },
      securityRisk = listOf(
        CyberRiskSlice("Low", 0, 1),
        CyberRiskSlice("Medium", 0, 2),
        CyberRiskSlice("High", 0, 3),
        CyberRiskSlice("Critical", 0, 4)
      ),
      simulationEvents = listOf(
        CyberSimulationLogItem(
          id = "sim_cleared",
          timestamp = "NOW",
          category = "CLEARED",
          summary = "SIMULATED DATA cleared. Tap Start Simulation or Reset to reload telemetry.",
          severity = "INFO"
        )
      )
    )
  }

  fun applySimulationStep(
    current: CyberDashboardSnapshot,
    scenario: CyberSimScenario,
    tickNumber: Int
  ): CyberDashboardSnapshot {
    val slot = tickNumber % current.networkTraffic.size.coerceAtLeast(1)
    val net = current.networkTraffic.mapIndexed { idx, p ->
      if (idx == slot) {
        val incDelta = if (scenario == CyberSimScenario.TRAFFIC_SPIKE) 115f else 42f
        val outDelta = if (scenario == CyberSimScenario.TRAFFIC_SPIKE) 74f else 24f
        p.copy(incomingMb = p.incomingMb + incDelta, outgoingMb = p.outgoingMb + outDelta)
      } else p
    }

    val threats = current.threatDetection.mapIndexed { idx, m ->
      val boost = when {
        scenario == CyberSimScenario.THREAT_TRIAGE && idx == (tickNumber % current.threatDetection.size) -> 7
        scenario == CyberSimScenario.SUSPICIOUS_LOGIN && m.category == "Brute Force" -> 6
        scenario == CyberSimScenario.MALWARE_SCAN && m.category == "Malware Hash" -> 5
        idx == 0 -> 2
        else -> 1
      }
      m.copy(
        detectedCount = m.detectedCount + boost,
        highSeverityCount = m.highSeverityCount + (boost / 2)
      )
    }

    val attacks = current.attackStats.mapIndexed { idx, a ->
      if (idx == (tickNumber % current.attackStats.size)) {
        a.copy(frequency = a.frequency + 5, trendDeltaPercent = a.trendDeltaPercent + 3)
      } else a
    }

    val fw = current.firewallActivity.mapIndexed { idx, f ->
      if (idx == slot) {
        val blockedAdd = if (scenario == CyberSimScenario.FIREWALL_SURGE) 28 else 9
        f.copy(allowedCount = f.allowedCount + 40, blockedCount = f.blockedCount + blockedAdd)
      } else f
    }

    val malwareDist = current.malwareDistribution.mapIndexed { idx, s ->
      when {
        scenario == CyberSimScenario.MALWARE_SCAN && idx == 1 -> s.copy(count = s.count + 6)
        scenario == CyberSimScenario.MALWARE_SCAN && idx == 2 -> s.copy(count = s.count + 3)
        idx == 0 -> s.copy(count = s.count + 8)
        else -> s
      }
    }

    val logins = current.loginActivity.mapIndexed { idx, l ->
      if (idx == slot) {
        val suspAdd = if (scenario == CyberSimScenario.SUSPICIOUS_LOGIN || scenario == CyberSimScenario.LOG_ANOMALY) 11 else 3
        val failAdd = if (scenario == CyberSimScenario.SUSPICIOUS_LOGIN) 22 else 6
        l.copy(
          successCount = l.successCount + 25,
          failedCount = l.failedCount + failAdd,
          suspiciousCount = l.suspiciousCount + suspAdd
        )
      } else l
    }

    val risk = current.securityRisk.map { r ->
      when (r.level) {
        "High" -> r.copy(count = r.count + if (scenario == CyberSimScenario.THREAT_TRIAGE) 4 else 2)
        "Critical" -> r.copy(count = r.count + if (scenario == CyberSimScenario.MALWARE_SCAN || scenario == CyberSimScenario.FIREWALL_SURGE) 3 else 1)
        "Medium" -> r.copy(count = r.count + 3)
        else -> r.copy(count = r.count + 4)
      }
    }

    val eventSummary = when (scenario) {
      CyberSimScenario.TRAFFIC_SPIKE -> "[SIMULATED DATA #$tickNumber] Burst on ingress gateway: +115 MB HTTP/TLS sample frames inspected."
      CyberSimScenario.LOG_ANOMALY -> "[DEMO DATA #$tickNumber] Syslog parser flagged repeated 401/sshd auth retries from 198.51.100.x lab range."
      CyberSimScenario.SUSPICIOUS_LOGIN -> "[SIMULATED DATA #$tickNumber] Credential stuffing pattern: 11 suspicious login attempts blocked by MFA challenge."
      CyberSimScenario.THREAT_TRIAGE -> "[DEMO DATA #$tickNumber] Classified 7 simulated threat probes across Phishing & SQLi test vectors."
      CyberSimScenario.FIREWALL_SURGE -> "[SIMULATED DATA #$tickNumber] Host UFW/nftables simulator dropped 28 unauthorized outbound port 4444 packets."
      CyberSimScenario.MALWARE_SCAN -> "[DEMO DATA #$tickNumber] SHA-256 signature + entropy scan flagged 9 suspicious sample artifacts safely."
    }

    val newLog = CyberSimulationLogItem(
      id = "sim_tick_${tickNumber}_${System.nanoTime()}",
      timestamp = "Step #$tickNumber",
      category = "SIMULATED DATA",
      summary = eventSummary,
      severity = if (scenario == CyberSimScenario.THREAT_TRIAGE || scenario == CyberSimScenario.MALWARE_SCAN) "HIGH" else "MEDIUM"
    )

    return current.copy(
      networkTraffic = net,
      threatDetection = threats,
      attackStats = attacks,
      firewallActivity = fw,
      malwareDistribution = malwareDist,
      loginActivity = logins,
      securityRisk = risk,
      simulationEvents = (listOf(newLog) + current.simulationEvents).take(12)
    )
  }
}
