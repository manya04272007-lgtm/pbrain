package com.example.ui.screens.cybersecurity

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CyberInformationZone
import com.example.model.CyberLevel
import com.example.model.CyberSecurityTab
import com.example.ui.components.CourseDashboardHeroCard
import com.example.ui.components.CourseHeroMetric
import com.example.ui.components.CourseWorkspaceFeature
import com.example.ui.components.CourseWorkspaceGrid
import com.example.ui.components.CourseWorkspaceSectionHeader
import com.example.ui.viewmodel.CyberSecurityUiState
import com.example.ui.viewmodel.CyberSecurityViewModel
import kotlin.math.pow
import kotlin.math.roundToInt

@Composable
fun CyberInfoZoneTab(
  info: CyberInformationZone,
  uiState: CyberSecurityUiState,
  codeSampleCount: Int,
  pythonLabCount: Int,
  quizCount: Int,
  qaCount: Int,
  onSearchChange: (String) -> Unit,
  onSelectTopic: (String) -> Unit,
  onJumpToTab: (CyberSecurityTab) -> Unit
) {
  val filteredTopics = remember(info.topics, uiState.infoSearchQuery) {
    val q = uiState.infoSearchQuery.trim().lowercase()
    if (q.isEmpty()) info.topics
    else info.topics.filter { t ->
      t.title.lowercase().contains(q) ||
        t.definition.lowercase().contains(q) ||
        t.explanation.lowercase().contains(q) ||
        t.importantConcepts.any { it.lowercase().contains(q) }
    }
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .testTag("cyber_info_zone_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Hero Banner matching all other PBrain Course Dashboards
    item {
      CourseDashboardHeroCard(
        kicker = "CYBER SECURITY MASTERY • BEGINNER TO ADVANCED",
        title = info.headline,
        description = info.introduction,
        badgeText = "Sec",
        metrics = listOf(
          CourseHeroMetric("${info.topics.size} Core Topics"),
          CourseHeroMetric("$codeSampleCount Programs"),
          CourseHeroMetric("$pythonLabCount Python Labs"),
          CourseHeroMetric("7 SOC Graphs")
        ),
        ctaLabel = "Start Coding Practice ($codeSampleCount Security Programs)",
        ctaTestTag = "cyber_info_open_practice_btn",
        onCtaClick = { onJumpToTab(CyberSecurityTab.PRACTICE) }
      )
    }

    // Quick Workspace Action Tiles matching all other PBrain Course Dashboards
    item {
      CourseWorkspaceSectionHeader(
        title = "Cyber Security Learning Workspace",
        subtitle = "Open practice labs, SOC dashboard, defensive concepts, quizzes & Q&As"
      )
    }

    item {
      CourseWorkspaceGrid(
        features = listOf(
          CourseWorkspaceFeature(
            title = "Practice Zone",
            subtitle = "$codeSampleCount Programs (Py, C, Java, Bash)",
            icon = Icons.Default.Code,
            accent = CyberAccentBlue,
            testTag = "cyber_info_tile_practice",
            onClick = { onJumpToTab(CyberSecurityTab.PRACTICE) }
          ),
          CourseWorkspaceFeature(
            title = "Analytics Dashboard",
            subtitle = "7 Interactive SOC Graphs",
            icon = Icons.Default.Analytics,
            accent = CyberAccentPrimary,
            testTag = "cyber_info_open_dashboard_btn",
            onClick = { onJumpToTab(CyberSecurityTab.DASHBOARD) }
          ),
          CourseWorkspaceFeature(
            title = "Concepts & Pillars",
            subtitle = "Defensive Security Core",
            icon = Icons.Default.Security,
            accent = CyberAccentViolet,
            testTag = "cyber_info_start_concepts_btn",
            onClick = { onJumpToTab(CyberSecurityTab.CONCEPTS) }
          ),
          CourseWorkspaceFeature(
            title = "Python Visual Labs",
            subtitle = "$pythonLabCount Matplotlib Security Labs",
            icon = Icons.Default.Terminal,
            accent = Color(0xFF0284C7),
            testTag = "cyber_info_open_python_labs_btn",
            onClick = { onJumpToTab(CyberSecurityTab.PYTHON_LABS) }
          ),
          CourseWorkspaceFeature(
            title = "Quiz Zone",
            subtitle = "$quizCount Topic-Wise MCQs",
            icon = Icons.Default.Quiz,
            accent = CyberWarnAmber,
            testTag = "cyber_info_open_quiz_btn",
            onClick = { onJumpToTab(CyberSecurityTab.QUIZ) }
          ),
          CourseWorkspaceFeature(
            title = "Interview Q&A",
            subtitle = "$qaCount Viva & Interview Q&As",
            icon = Icons.Default.QuestionAnswer,
            accent = Color(0xFFE11D48),
            testTag = "cyber_info_open_interview_btn",
            onClick = { onJumpToTab(CyberSecurityTab.INTERVIEW) }
          )
        )
      )
    }

    // Safety Charter & Foundations
    item {
      CyberSectionCard {
        Text(
          text = "Security Foundations (CIA & AAA)",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF0F172A)
        )
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFECFDF5),
          border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = info.safetyCharter,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF065F46),
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(10.dp)
          )
        }
        info.pillars.forEach { pillar ->
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Text(
                text = "${pillar.title} — ${pillar.subtitle}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = CyberAccentBlue
              )
              Text(
                text = pillar.description,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF475569)
              )
            }
          }
        }
      }
    }

    // 16 Core Cyber Security Topics Section Header + Search
    item {
      CyberSectionCard {
        Text(
          text = "Complete Cyber Security Information Topics (${info.topics.size})",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF0F172A)
        )
        OutlinedTextField(
          value = uiState.infoSearchQuery,
          onValueChange = onSearchChange,
          label = { Text("Search any of the ${info.topics.size} Cyber Security topics") },
          leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("cyber_info_search_input")
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          filteredTopics.forEach { topic ->
            val selected = uiState.selectedInfoTopicId == topic.id
            FilterChip(
              selected = selected,
              onClick = { onSelectTopic(topic.id) },
              label = { Text("${topic.number}. ${topic.title}", fontSize = 12.sp) },
              modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("cyber_info_topic_chip_${topic.id}")
            )
          }
        }
      }
    }

    // Structured Topic Cards for all 16 topics
    items(filteredTopics, key = { it.id }) { topic ->
      val expanded = uiState.selectedInfoTopicId == topic.id || uiState.infoSearchQuery.isNotBlank()
      CyberSectionCard(modifier = Modifier.testTag("cyber_info_topic_card_${topic.id}")) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Topic ${topic.number} of ${info.topics.size}",
              style = MaterialTheme.typography.labelSmall,
              color = CyberAccentPrimary,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = topic.title,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.ExtraBold,
              color = Color(0xFF0F172A)
            )
          }
          OutlinedButton(
            onClick = { onSelectTopic(topic.id) },
            modifier = Modifier.defaultMinSize(minHeight = 40.dp)
          ) {
            Text(if (expanded) "Selected" else "Read Details", fontSize = 11.5.sp)
          }
        }

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFF8FAFC),
          border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Definition", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = CyberAccentBlue)
            Text(topic.definition, style = MaterialTheme.typography.bodySmall, color = Color(0xFF334155))
          }
        }

        if (expanded) {
          Text("Clear Explanation", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
          Text(topic.explanation, style = MaterialTheme.typography.bodySmall, color = Color(0xFF475569))

          Text("Features", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = CyberAccentPrimary)
          topic.features.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall, color = Color(0xFF334155)) }

          Text("Advantages", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = CyberSuccessGreen)
          topic.advantages.forEach { Text("✓ $it", style = MaterialTheme.typography.bodySmall, color = Color(0xFF065F46)) }

          Text("Applications", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = CyberAccentBlue)
          topic.applications.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall, color = Color(0xFF334155)) }

          Text("Real-World Educational Examples", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = CyberAccentViolet)
          topic.realWorldExamples.forEach { Text("Example: $it", style = MaterialTheme.typography.bodySmall, color = Color(0xFF475569)) }

          Text("Important Concepts", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            topic.importantConcepts.forEach { concept ->
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFE0F2FE),
                border = BorderStroke(1.dp, Color(0xFFBAE6FD))
              ) {
                Text(
                  text = concept,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = Color(0xFF0369A1),
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
              }
            }
          }
        }
      }
    }

    // 3-Stage Roadmap & Careers
    item {
      CyberSectionCard {
        Text(
          text = "3-Stage Learning Roadmap (Beginner → Advanced)",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF0F172A)
        )
        info.roadmapStages.forEach { stage ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(text = stage.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            CyberLevelBadge(stage.level)
          }
          Text(
            text = "Focus: ${stage.focusTopics.joinToString(" • ")}",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF475569)
          )
          Text(text = "Outcome: ${stage.outcome}", style = MaterialTheme.typography.labelSmall, color = CyberAccentPrimary)
        }
      }
    }
  }
}

@Composable
private fun CyberWorkspaceTile(
  title: String,
  subtitle: String,
  accent: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = Color.White,
    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
    onClick = onClick,
    modifier = modifier
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = accent.copy(alpha = 0.12f)
      ) {
        Icon(
          imageVector = Icons.Default.Security,
          contentDescription = title,
          tint = accent,
          modifier = Modifier
            .padding(6.dp)
            .size(18.dp)
        )
      }
      Spacer(modifier = Modifier.size(2.dp))
      Text(text = title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A), maxLines = 1)
      Text(text = subtitle, fontSize = 11.5.sp, color = Color(0xFF64748B), lineHeight = 15.sp)
    }
  }
}

@Composable
fun CyberConceptsTab(
  viewModel: CyberSecurityViewModel,
  uiState: CyberSecurityUiState
) {
  val filtered = remember(uiState.selectedLevelFilter, uiState.conceptSearchQuery) {
    val q = uiState.conceptSearchQuery.trim().lowercase()
    viewModel.concepts.filter { c ->
      val levelOk = uiState.selectedLevelFilter == null || c.level == uiState.selectedLevelFilter
      val queryOk = q.isEmpty() ||
        c.title.lowercase().contains(q) ||
        c.domainTag.lowercase().contains(q) ||
        c.definition.lowercase().contains(q)
      levelOk && queryOk
    }
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .testTag("cyber_concepts_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      OutlinedTextField(
        value = uiState.conceptSearchQuery,
        onValueChange = viewModel::updateConceptSearch,
        label = { Text("Filter security concepts") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search concepts") },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("cyber_concepts_search_input")
      )
      CyberLevelFilterRow(
        selected = uiState.selectedLevelFilter,
        onSelect = viewModel::selectLevelFilter
      )
    }

    items(filtered, key = { it.id }) { item ->
      val isDone = uiState.progress.completedConceptIds.contains(item.id)
      val isBookmarked = uiState.progress.bookmarkedIds.contains(item.id)
      CyberSectionCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            CyberLevelBadge(item.level)
            Text(
              text = item.domainTag,
              style = MaterialTheme.typography.labelSmall,
              color = CyberAccentBlue,
              fontWeight = FontWeight.SemiBold
            )
          }
          Row {
            IconButton(
              onClick = { viewModel.toggleBookmark(item.id) },
              modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .testTag("cyber_bookmark_${item.id}")
            ) {
              Icon(
                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                contentDescription = if (isBookmarked) "Bookmarked" else "Bookmark concept",
                tint = if (isBookmarked) CyberWarnAmber else MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
            IconButton(
              onClick = { viewModel.toggleConceptCompleted(item.id) },
              modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .testTag("cyber_complete_${item.id}")
            ) {
              Icon(
                imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = if (isDone) "Completed concept" else "Mark concept complete",
                tint = if (isDone) CyberSuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
        Text(
          text = "${item.number}. ${item.title}",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold
        )
        Text(text = item.definition, style = MaterialTheme.typography.bodyMedium)
        Text(
          text = item.explanation,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        item.keyPrinciples.forEach { principle ->
          Text(text = "• $principle", style = MaterialTheme.typography.bodySmall)
        }
        CyberCodeBox(code = item.defensiveExample, label = "Defensive Pattern")
        Text(
          text = "Avoid: ${item.commonMistakes.joinToString(" | ")}",
          style = MaterialTheme.typography.labelSmall,
          color = CyberWarnAmber
        )
      }
    }
  }
}

@Composable
fun CyberToolsTab(
  viewModel: CyberSecurityViewModel,
  uiState: CyberSecurityUiState
) {
  val context = LocalContext.current
  var copiedToolId by remember { mutableStateOf<String?>(null) }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .testTag("cyber_tools_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    items(viewModel.tools, key = { it.id }) { tool ->
      val isRevealed = uiState.revealedToolSimIds.contains(tool.id)
      val isDone = uiState.progress.completedToolIds.contains(tool.id)
      CyberSectionCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = tool.name,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = tool.category,
              style = MaterialTheme.typography.labelSmall,
              color = CyberAccentBlue
            )
          }
          CyberLevelBadge(tool.level)
        }
        Text(text = tool.purpose, style = MaterialTheme.typography.bodySmall)
        CyberCodeBox(code = tool.safeCommand, label = "Authorized Local Command")

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Button(
            onClick = { viewModel.toggleToolSimulation(tool.id) },
            colors = ButtonDefaults.buttonColors(containerColor = CyberAccentPrimary),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("cyber_tool_sim_${tool.id}")
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(if (isRevealed) "Hide Output" else "Simulate Output", fontSize = 12.sp)
          }
          OutlinedButton(
            onClick = {
              val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
              cm?.setPrimaryClip(ClipData.newPlainText("CyberTool", tool.safeCommand))
              copiedToolId = tool.id
            },
            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
          ) {
            Icon(Icons.Default.ContentCopy, contentDescription = "Copy command", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(if (copiedToolId == tool.id) "Copied" else "Copy", fontSize = 12.sp)
          }
          TextButton(
            onClick = { viewModel.toggleToolCompleted(tool.id) },
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("cyber_tool_done_${tool.id}")
          ) {
            Text(if (isDone) "✓ Reviewed" else "Mark Done", fontSize = 12.sp)
          }
        }

        if (isRevealed) {
          CyberCodeBox(code = tool.simulatedOutput, label = "Simulated Output")
        }
        tool.defensiveUseCases.forEach { uc ->
          Text(text = "• $uc", style = MaterialTheme.typography.bodySmall)
        }
        Text(
          text = "Guardrail: ${tool.safetyGuardrail}",
          style = MaterialTheme.typography.labelSmall,
          color = CyberSuccessGreen,
          fontWeight = FontWeight.Medium
        )
      }
    }
  }
}

@Composable
fun CyberLinuxSecurityTab(
  viewModel: CyberSecurityViewModel,
  uiState: CyberSecurityUiState
) {
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .testTag("cyber_linux_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    items(viewModel.linuxGuides, key = { it.id }) { guide ->
      val isDone = uiState.progress.completedLinuxIds.contains(guide.id)
      CyberSectionCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Default.Terminal, contentDescription = null, tint = CyberAccentPrimary, modifier = Modifier.size(18.dp))
            Text(text = guide.area, style = MaterialTheme.typography.labelSmall, color = CyberAccentBlue, fontWeight = FontWeight.Bold)
          }
          CyberLevelBadge(guide.level)
        }
        Text(text = guide.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Text(text = guide.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        CyberCodeBox(code = guide.safeCommands.joinToString("\n"), label = "Hardening Commands")
        CyberCodeBox(code = guide.sampleOutput, label = "Expected Verification Output")
        guide.hardeningChecklist.forEach { check ->
          Text(text = "✓ $check", style = MaterialTheme.typography.bodySmall, color = CyberSuccessGreen)
        }
        OutlinedButton(
          onClick = { viewModel.toggleLinuxCompleted(guide.id) },
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("cyber_linux_done_${guide.id}")
        ) {
          Text(if (isDone) "Completed ✓ (Tap to Undo)" else "Mark Linux Guide Complete")
        }
      }
    }
  }
}

@Composable
fun CyberNetworkingTab(
  viewModel: CyberSecurityViewModel,
  uiState: CyberSecurityUiState
) {
  val prefix = uiState.cidrPrefix
  val maskBits = if (prefix == 0) 0L else (-1L shl (32 - prefix)) and 0xFFFFFFFFL
  val maskStr = listOf(24, 16, 8, 0).joinToString(".") { ((maskBits ushr it) and 0xFFL).toString() }
  val usableHosts = when (prefix) {
    32 -> 1L
    31 -> 2L
    else -> (2.0.pow((32 - prefix).toDouble()).toLong() - 2L).coerceAtLeast(0L)
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .testTag("cyber_networking_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      CyberSectionCard {
        Text(
          text = "Interactive CIDR & Subnet Inspector",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold
        )
        Text(
          text = "Prefix: /$prefix  •  Subnet Mask: $maskStr  •  Usable Hosts: $usableHosts",
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.SemiBold,
          color = CyberAccentBlue
        )
        Slider(
          value = prefix.toFloat(),
          onValueChange = { viewModel.updateCidrPrefix(it.roundToInt()) },
          valueRange = 8f..32f,
          steps = 23,
          modifier = Modifier.testTag("cyber_cidr_slider")
        )
        Text(
          text = "Tip: Private RFC1918 networks use 10.0.0.0/8, 172.16.0.0/12, and 192.168.0.0/16.",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    items(viewModel.networkTopics, key = { it.id }) { topic ->
      val isDone = uiState.progress.completedNetworkIds.contains(topic.id)
      CyberSectionCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "${topic.protocolOrLayer} • ${topic.keyPorts}",
            style = MaterialTheme.typography.labelSmall,
            color = CyberAccentViolet,
            fontWeight = FontWeight.SemiBold
          )
          CyberLevelBadge(topic.level)
        }
        Text(text = topic.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Text(text = topic.explanation, style = MaterialTheme.typography.bodySmall)
        CyberCodeBox(code = topic.inspectionExample, label = "Traffic & Inspection Example")
        topic.defensiveControls.forEach { ctrl ->
          Text(text = "• $ctrl", style = MaterialTheme.typography.bodySmall)
        }
        OutlinedButton(
          onClick = { viewModel.toggleNetworkCompleted(topic.id) },
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("cyber_net_done_${topic.id}")
        ) {
          Text(if (isDone) "Completed ✓" else "Mark Networking Topic Complete")
        }
      }
    }
  }
}

@Composable
internal fun CyberLevelFilterRow(
  selected: CyberLevel?,
  onSelect: (CyberLevel?) -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    FilterChip(
      selected = selected == null,
      onClick = { onSelect(null) },
      label = { Text("All Levels") }
    )
    CyberLevel.entries.forEach { level ->
      FilterChip(
        selected = selected == level,
        onClick = { onSelect(level) },
        label = { Text(level.label) }
      )
    }
  }
}
