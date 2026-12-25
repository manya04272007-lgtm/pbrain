package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LinuxCourseTab
import com.example.model.LinuxLevel
import com.example.model.LinuxModule
import com.example.ui.components.CourseDashboardHeroCard
import com.example.ui.components.CourseHeroMetric
import com.example.ui.components.CourseWorkspaceFeature
import com.example.ui.components.CourseWorkspaceGrid
import com.example.ui.components.CourseWorkspaceSectionHeader
import com.example.ui.viewmodel.LinuxCourseUiState
import com.example.ui.viewmodel.LinuxCourseViewModel

@Composable
fun LinuxHomeTab(
  viewModel: LinuxCourseViewModel,
  uiState: LinuxCourseUiState,
  onOpenTab: (LinuxCourseTab) -> Unit,
  onOpenCliSimulator: () -> Unit,
  modifier: Modifier = Modifier
) {
  val info = viewModel.overviewInfo
  val resumeLesson = viewModel.allLessons.find { it.id == uiState.progress.lastOpenedLessonId }
    ?: viewModel.allLessons.first()
  var expandedInfoIndices by rememberSaveable { mutableStateOf(setOf(0, 1)) }
  val completedIds = uiState.progress.completedLessonIds
  val coreModuleProgress = remember(viewModel.allLessons, completedIds) {
    LinuxModule.entries.filter { it.number <= 16 }.map { mod ->
      val modLessons = viewModel.allLessons.filter { it.module == mod }
      val done = modLessons.count { completedIds.contains(it.id) }
      LinuxModuleProgressEntry(module = mod, completed = done, total = modLessons.size)
    }
  }
  val gitModuleProgress = remember(viewModel.allLessons, completedIds) {
    val gitMod = LinuxModule.entries.firstOrNull { it == LinuxModule.MODULE_17 } ?: return@remember null
    val modLessons = viewModel.allLessons.filter { it.module == gitMod }
    val done = modLessons.count { completedIds.contains(it.id) }
    LinuxModuleProgressEntry(module = gitMod, completed = done, total = modLessons.size)
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("linux_home_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    item {
      CourseDashboardHeroCard(
        kicker = "COMPLETE LINUX PROGRAMMING • 16 MODULES + GIT",
        title = "Master Linux, Bash & POSIX C",
        description = info.courseSubtitle,
        badgeText = "CLI",
        metrics = listOf(
          CourseHeroMetric("${viewModel.allLessons.size} Topics"),
          CourseHeroMetric("${viewModel.allCommands.size} Commands"),
          CourseHeroMetric("${viewModel.allPrograms.size} Programs"),
          CourseHeroMetric("${viewModel.allProjects.size} Projects")
        ),
        ctaLabel = "Continue #${resumeLesson.number}: ${resumeLesson.topicName}",
        ctaTestTag = "linux_resume_lesson_button",
        onCtaClick = { viewModel.resumeLastLesson() },
        secondaryCtaLabel = "Launch Interactive CLI Practice Simulator",
        secondaryCtaIcon = Icons.Default.Terminal,
        secondaryCtaTestTag = "open_cli_simulator_from_hub_button",
        onSecondaryCtaClick = onOpenCliSimulator
      )
    }

    item {
      CourseWorkspaceSectionHeader(
        title = "Linux Learning Workspace",
        subtitle = "Open topics, command reference, Bash/C programs, projects & quizzes"
      )
    }

    item {
      CourseWorkspaceGrid(
        features = listOf(
          CourseWorkspaceFeature(
            title = "${viewModel.allLessons.size} Topics",
            subtitle = "${coreModuleProgress.size} Core Modules + Git • Beg–Exp",
            icon = Icons.AutoMirrored.Filled.MenuBook,
            accent = Color(0xFF0284C7),
            testTag = "linux_home_tile_lessons",
            onClick = { onOpenTab(LinuxCourseTab.LESSONS) }
          ),
          CourseWorkspaceFeature(
            title = "${viewModel.allCommands.size} Commands",
            subtitle = "Searchable CLI & Bash",
            icon = Icons.Default.Terminal,
            accent = Color(0xFF0F766E),
            testTag = "linux_home_tile_commands",
            onClick = { onOpenTab(LinuxCourseTab.COMMANDS) }
          ),
          CourseWorkspaceFeature(
            title = "${viewModel.allPrograms.size} Programs",
            subtitle = "Bash & C POSIX Code",
            icon = Icons.Default.Code,
            accent = Color(0xFF4F46E5),
            testTag = "linux_home_tile_programs",
            onClick = { onOpenTab(LinuxCourseTab.PROGRAMS) }
          ),
          CourseWorkspaceFeature(
            title = "${viewModel.allProjects.size} Projects",
            subtitle = "SRE, Security & IPC",
            icon = Icons.Default.RocketLaunch,
            accent = Color(0xFF059669),
            testTag = "linux_home_tile_projects",
            onClick = { onOpenTab(LinuxCourseTab.PROJECTS) }
          ),
          CourseWorkspaceFeature(
            title = "Practice & Quizzes",
            subtitle = "${viewModel.practiceProblems.size} Graded • ${viewModel.allQuizQuestions.size} MCQs",
            icon = Icons.Default.Quiz,
            accent = Color(0xFFD97706),
            testTag = "linux_home_tile_practice",
            onClick = { onOpenTab(LinuxCourseTab.PRACTICE) }
          ),
          CourseWorkspaceFeature(
            title = "Interview & Terminal",
            subtitle = "${viewModel.allInterviewQuestions.size} Q&As • Bash + GCC",
            icon = Icons.Default.QuestionAnswer,
            accent = Color(0xFFE11D48),
            testTag = "linux_home_tile_interview",
            onClick = { onOpenTab(LinuxCourseTab.INTERVIEW) }
          )
        )
      )
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        LinuxLevel.entries.chunked(2).forEach { pair ->
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            pair.forEach { lvl ->
              val (bg, fg) = linuxLevelColors(lvl)
              Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = bg),
                modifier = Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .clickable { viewModel.openLevelFromHome(lvl) }
                  .testTag("linux_level_jump_${lvl.name.lowercase()}")
              ) {
                Column(modifier = Modifier.padding(10.dp)) {
                  Text(lvl.label, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = fg)
                  Text(
                    text = "${viewModel.allLessons.count { it.level == lvl }} topics",
                    fontSize = 11.sp,
                    color = fg
                  )
                }
              }
            }
          }
        }
      }
    }

    item {
      LinuxModuleProgressChartCard(
        moduleProgress = coreModuleProgress,
        gitModuleProgress = gitModuleProgress,
        onOpenModule = { viewModel.openModuleFromHome(it) }
      )
    }

    item {
      Text(
        text = "16 Core Modules + Git Workflow",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground
      )
    }

    items(LinuxModule.entries, key = { it.name }) { mod ->
      val done = viewModel.completedCountForModule(mod)
      val total = viewModel.totalCountForModule(mod).coerceAtLeast(1)
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .clickable { viewModel.openModuleFromHome(mod) }
          .testTag("linux_home_module_${mod.number}")
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Module ${mod.number}: ${mod.title}",
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f)
            )
            LinuxPillBadge(
              text = "$done/$total",
              containerColor = MaterialTheme.colorScheme.primaryContainer,
              contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "${mod.levelRangeLabel} • ${mod.topicRangeLabel} — ${mod.description}",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(modifier = Modifier.height(8.dp))
          LinearProgressIndicator(
            progress = { (done.toFloat() / total.toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
            color = MaterialTheme.colorScheme.secondary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
          )
        }
      }
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = "Linux Information Zone",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.testTag("linux_information_zone_header")
        )
        Text(
          text = "Tap any topic to expand concepts, architecture, kernel internals & comparisons.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    items(info.sections.indices.toList(), key = { idx -> info.sections[idx].title }) { idx ->
      val sec = info.sections[idx]
      val expanded = idx in expandedInfoIndices
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .clickable {
            expandedInfoIndices = if (expanded) expandedInfoIndices - idx else expandedInfoIndices + idx
          }
          .testTag("linux_info_topic_$idx")
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = sec.title,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.weight(1f)
            )
            Icon(
              imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
              contentDescription = if (expanded) "Collapse ${sec.title}" else "Expand ${sec.title}",
              tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
          Text(sec.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
          AnimatedVisibility(visible = expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Spacer(modifier = Modifier.height(2.dp))
              sec.bullets.forEach { bullet ->
                Text("• $bullet", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
          }
        }
      }
    }

    item {
      LinuxSectionCard(title = "Linux vs Windows / macOS") {
        info.osComparisons.forEachIndexed { idx, row ->
          if (idx > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
          Text(row.aspect, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.primary)
          Text("Linux: ${row.linuxValue}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
          Text("Other: ${row.comparisonValue}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
    }

    item {
      LinuxSectionCard(title = "Execution Environment Note", accentColor = MaterialTheme.colorScheme.tertiary) {
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Default.Build, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
          Text(info.terminalEnvironmentNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
    }
  }
}

@Composable
private fun LinuxHomeTile(
  title: String,
  subtitle: String,
  icon: ImageVector,
  accent: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier
      .minimumInteractiveComponentSize()
      .clickable(onClick = onClick)
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
      Text(title, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = MaterialTheme.colorScheme.onSurface)
      Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}
