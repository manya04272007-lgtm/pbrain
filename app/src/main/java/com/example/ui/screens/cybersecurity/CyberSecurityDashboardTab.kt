package com.example.ui.screens.cybersecurity

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CyberDashboardCategory
import com.example.model.CyberDashboardStats
import com.example.model.CyberSimScenario
import com.example.model.CyberTimeRange
import com.example.ui.viewmodel.CyberSecurityUiState
import com.example.ui.viewmodel.CyberSecurityViewModel

@Composable
fun CyberSecurityDashboardTab(
  viewModel: CyberSecurityViewModel,
  uiState: CyberSecurityUiState
) {
  val snapshot = uiState.dashboardSnapshot
  val stats = uiState.dashboardStats
  val category = uiState.selectedDashboardCategory

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(PBrainPageBg),
    contentAlignment = Alignment.TopCenter
  ) {
    val useTwoColumnCharts = maxWidth >= 840.dp
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 1280.dp)
        .testTag("cyber_dashboard_list"),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
    item {
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PBrainCardBg),
        border = BorderStroke(1.dp, PBrainBorder),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("cyber_sim_disclaimer")
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.weight(1f)
            ) {
              Icon(
                imageVector = Icons.Default.Analytics,
                contentDescription = "Security Analytics Dashboard",
                tint = TealAccent,
                modifier = Modifier.size(20.dp)
              )
              Text(
                text = "Security Analytics Dashboard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = PBrainTextPrimary
              )
            }
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = Color(0xFFFEF3C7)
            ) {
              Text(
                text = "SIMULATED DATA",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF92400E),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
              )
            }
          }
          Text(
            text = "DEMO DATA: Educational SOC telemetry generated from local defensive simulation datasets for safe learning and practice.",
            style = MaterialTheme.typography.bodySmall,
            color = PBrainTextSecondary
          )
        }
      }
    }

    item {
      DashboardStatsCardsGrid(stats = stats)
    }

    item {
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PBrainCardBg),
        border = BorderStroke(1.dp, PBrainBorder),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Text(
            text = "Time Range & Telemetry Filter",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = PBrainTextPrimary
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            CyberTimeRange.entries.forEach { range ->
              val selected = uiState.selectedTimeRange == range
              FilterChip(
                selected = selected,
                onClick = { viewModel.selectDashboardTimeRange(range) },
                label = {
                  Text(
                    text = range.label,
                    fontWeight = FontWeight.SemiBold
                  )
                },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = Color(0xFFCCFBF1),
                  selectedLabelColor = TealAccent
                ),
                modifier = Modifier
                  .defaultMinSize(minHeight = 48.dp)
                  .testTag("cyber_dash_range_${range.name.lowercase()}")
              )
            }
          }
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            CyberDashboardCategory.entries.forEach { cat ->
              val selected = uiState.selectedDashboardCategory == cat
              FilterChip(
                selected = selected,
                onClick = { viewModel.selectDashboardCategoryFilter(cat) },
                label = {
                  Text(
                    text = cat.label,
                    fontWeight = FontWeight.Medium
                  )
                },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = Color(0xFFDBEAFE),
                  selectedLabelColor = BlueAccent
                ),
                modifier = Modifier
                  .defaultMinSize(minHeight = 48.dp)
                  .testTag("cyber_dash_cat_${cat.name.lowercase()}")
              )
            }
          }
        }
      }
    }

    item {
      InteractiveSimulationZoneCard(
        uiState = uiState,
        onSelectScenario = viewModel::selectSimulationScenario,
        onStart = viewModel::startSimulation,
        onStop = viewModel::stopSimulation,
        onStep = viewModel::stepSimulationOnce,
        onReset = viewModel::resetDashboardSimulation,
        onClear = viewModel::clearDashboardSimulation
      )
    }

    val chartRenderers = buildList<Pair<String, @Composable () -> Unit>> {
      if (category == CyberDashboardCategory.ALL ||
        category == CyberDashboardCategory.NETWORK ||
        category == CyberDashboardCategory.FIREWALL
      ) {
        add("network" to { NetworkTrafficAreaLineChart(points = snapshot.networkTraffic) })
      }
      if (category == CyberDashboardCategory.ALL ||
        category == CyberDashboardCategory.THREATS ||
        category == CyberDashboardCategory.MALWARE ||
        category == CyberDashboardCategory.AUTH
      ) {
        add("threat" to { ThreatDetectionBarChart(metrics = snapshot.threatDetection) })
      }
      if (category == CyberDashboardCategory.ALL ||
        category == CyberDashboardCategory.THREATS
      ) {
        add("attack" to { AttackStatsBarChart(stats = snapshot.attackStats) })
      }
      if (category == CyberDashboardCategory.ALL ||
        category == CyberDashboardCategory.FIREWALL ||
        category == CyberDashboardCategory.NETWORK
      ) {
        add("firewall" to { FirewallActivityStackedBarChart(points = snapshot.firewallActivity) })
      }
      if (category == CyberDashboardCategory.ALL ||
        category == CyberDashboardCategory.MALWARE
      ) {
        add("malware" to { MalwareDetectionPieChart(slices = snapshot.malwareDistribution) })
      }
      if (category == CyberDashboardCategory.ALL ||
        category == CyberDashboardCategory.AUTH
      ) {
        add("login" to { LoginActivityMultiLineChart(points = snapshot.loginActivity) })
      }
      add(
        "risk" to {
          SecurityRiskDoughnutChart(
            slices = snapshot.securityRisk,
            overallRiskLabel = stats.overallRiskLabel,
            overallRiskScore = stats.overallRiskScore
          )
        }
      )
    }

    if (useTwoColumnCharts) {
      val rows = chartRenderers.chunked(2)
      rows.forEach { pair ->
        item(key = "cyber_chart_pair_${pair.joinToString("_") { it.first }}") {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
          ) {
            pair.forEach { (_, chartComposable) ->
              Box(modifier = Modifier.weight(1f)) {
                chartComposable()
              }
            }
            if (pair.size == 1) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      }
    } else {
      chartRenderers.forEach { (key, chartComposable) ->
        item(key = "cyber_chart_single_$key") {
          chartComposable()
        }
      }
    }
  }
  }
}

@Composable
private fun DashboardStatsCardsGrid(stats: CyberDashboardStats) {
  val riskAccent = when (stats.overallRiskLabel) {
    "Critical" -> RedRiskAccent
    "High" -> Color(0xFFEA580C)
    "Medium" -> AmberAccent
    "Idle (Cleared)" -> PBrainTextMuted
    else -> EmeraldAccent
  }
  val cards = listOf(
    Triple("Total Network Events", "${stats.totalNetworkEvents} MB", "cyber_stat_network_events" to CyanAccent),
    Triple("Detected Threats", "${stats.detectedThreats}", "cyber_stat_detected_threats" to AmberAccent),
    Triple("Blocked Connections", "${stats.blockedConnections}", "cyber_stat_blocked_connections" to EmeraldAccent),
    Triple("Suspicious Login Events", "${stats.suspiciousLoginEvents}", "cyber_stat_suspicious_logins" to RedRiskAccent),
    Triple("Malware Samples Analyzed", "${stats.malwareSamplesAnalyzed}", "cyber_stat_malware_analyzed" to VioletAccent),
    Triple(
      "Overall Security Risk",
      "${stats.overallRiskLabel} (${stats.overallRiskScore}/100)",
      "cyber_stat_overall_risk" to riskAccent
    )
  )

  BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
    val cols = if (maxWidth >= 600.dp) 3 else 2
    val rows = cards.chunked(cols)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      rows.forEach { rowItems ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          rowItems.forEach { (label, value, tagAndColor) ->
            val (tag, accent) = tagAndColor
            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = PBrainCardBg),
              border = BorderStroke(1.dp, PBrainBorder),
              modifier = Modifier
                .weight(1f)
                .testTag(tag)
            ) {
              Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
              ) {
                Text(
                  text = label,
                  fontSize = 11.sp,
                  color = PBrainTextSecondary,
                  maxLines = 2
                )
                Text(
                  text = value,
                  fontSize = 17.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = accent,
                  fontFamily = FontFamily.Monospace
                )
              }
            }
          }
          if (rowItems.size < cols) {
            repeat(cols - rowItems.size) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun InteractiveSimulationZoneCard(
  uiState: CyberSecurityUiState,
  onSelectScenario: (CyberSimScenario) -> Unit,
  onStart: () -> Unit,
  onStop: () -> Unit,
  onStep: () -> Unit,
  onReset: () -> Unit,
  onClear: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = PBrainCardBg),
    border = BorderStroke(1.dp, PBrainBorder),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("cyber_simulation_zone_card")
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(Icons.Default.Security, contentDescription = null, tint = TealAccent, modifier = Modifier.size(18.dp))
          Text(
            text = "Interactive Simulation Zone",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = PBrainTextPrimary
          )
        }
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = if (uiState.isSimulationActive) Color(0xFFD1FAE5) else PBrainTooltipBg
        ) {
          Text(
            text = if (uiState.isSimulationActive) "LIVE SIM • TICK ${uiState.simulationTick}" else "TICK ${uiState.simulationTick}",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            color = if (uiState.isSimulationActive) EmeraldAccent else PBrainTextSecondary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        CyberSimScenario.entries.forEach { scenario ->
          val selected = uiState.selectedSimScenario == scenario
          FilterChip(
            selected = selected,
            onClick = { onSelectScenario(scenario) },
            label = {
              Text(
                text = scenario.label,
                fontSize = 12.sp
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = Color(0xFFCCFBF1),
              selectedLabelColor = TealAccent
            ),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("cyber_sim_scenario_${scenario.name.lowercase()}")
          )
        }
      }

      Text(
        text = uiState.selectedSimScenario.summary,
        style = MaterialTheme.typography.bodySmall,
        color = PBrainTextSecondary
      )

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        if (!uiState.isSimulationActive) {
          Button(
            onClick = onStart,
            colors = ButtonDefaults.buttonColors(containerColor = TealAccent),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("cyber_sim_start_btn")
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Start Simulation", fontSize = 12.sp)
          }
        } else {
          Button(
            onClick = onStop,
            colors = ButtonDefaults.buttonColors(containerColor = RedRiskAccent),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("cyber_sim_stop_btn")
          ) {
            Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Stop", fontSize = 12.sp)
          }
        }

        OutlinedButton(
          onClick = onStep,
          border = BorderStroke(1.dp, BlueAccent.copy(alpha = 0.5f)),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("cyber_sim_step_btn")
        ) {
          Icon(Icons.Default.SkipNext, contentDescription = null, tint = BlueAccent, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Step", color = BlueAccent, fontSize = 12.sp)
        }

        OutlinedButton(
          onClick = onReset,
          border = BorderStroke(1.dp, PBrainBorder),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("cyber_sim_reset_btn")
        ) {
          Icon(Icons.Default.Refresh, contentDescription = null, tint = PBrainTextPrimary, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Reset", color = PBrainTextPrimary, fontSize = 12.sp)
        }

        OutlinedButton(
          onClick = onClear,
          border = BorderStroke(1.dp, RedRiskAccent.copy(alpha = 0.55f)),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("cyber_sim_clear_btn")
        ) {
          Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = RedRiskAccent, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Clear", color = RedRiskAccent, fontSize = 12.sp)
        }
      }

      Surface(
        shape = RoundedCornerShape(10.dp),
        color = PBrainPlotBg,
        border = BorderStroke(1.dp, PBrainBorder),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(10.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Text(
            text = "Simulated Event Stream (DEMO DATA)",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TealAccent,
            fontFamily = FontFamily.Monospace
          )
          if (uiState.dashboardSnapshot.simulationEvents.isEmpty()) {
            Text(
              text = "Dashboard cleared. Tap 'Start Simulation', 'Step', or 'Reset' to inspect telemetry.",
              fontSize = 11.5.sp,
              color = PBrainTextMuted
            )
          } else {
            uiState.dashboardSnapshot.simulationEvents.take(5).forEach { ev ->
              val sevColor = when (ev.severity) {
                "HIGH" -> RedRiskAccent
                "MEDIUM" -> AmberAccent
                else -> EmeraldAccent
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.Warning,
                  contentDescription = null,
                  tint = sevColor,
                  modifier = Modifier
                    .padding(top = 2.dp)
                    .size(13.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "[${ev.timestamp}] ${ev.category} • ${ev.severity}",
                    fontSize = 10.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = sevColor
                  )
                  Text(
                    text = ev.summary,
                    fontSize = 11.5.sp,
                    color = PBrainTextPrimary
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
