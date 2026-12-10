package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CareerRoadmapPath
import com.example.data.CareerRoadmapRepository
import com.example.data.RoadmapMilestone
import com.example.data.RoadmapStage
import com.example.model.CompilerLanguage
import com.example.ui.components.PbrainLogoMark
import com.example.ui.viewmodel.LearningPathProgressSummary
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CareerRoadmapScreen(
  initialPathId: String? = null,
  completedMilestoneIds: Set<String> = emptySet(),
  pathProgressMap: Map<String, LearningPathProgressSummary> = emptyMap(),
  onToggleMilestoneCompleted: (String) -> Unit = {},
  onOpenCodeExecution: (CompilerLanguage) -> Unit,
  onOpenTopicCourse: (String) -> Unit = {},
  onSearchLatestDocs: (String) -> Unit = {},
  onNavigateBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  var selectedPathId by rememberSaveable {
    mutableStateOf(CareerRoadmapRepository.findById(initialPathId).id)
  }

  LaunchedEffect(initialPathId) {
    if (!initialPathId.isNullOrBlank()) {
      selectedPathId = CareerRoadmapRepository.findById(initialPathId).id
    }
  }

  val activePath = CareerRoadmapRepository.findById(selectedPathId)
  val activeSummary = pathProgressMap[activePath.id]
  val totalMilestones = activePath.totalMilestones.coerceAtLeast(1)
  val completedInPath = activeSummary?.completedMilestones ?: activePath.stages.sumOf { stage ->
    stage.milestones.count { completedMilestoneIds.contains(it.id) }
  }
  val progressFraction = (completedInPath.toFloat() / totalMilestones.toFloat()).coerceIn(0f, 1f)
  val progressPercent = activeSummary?.progressPercent ?: (progressFraction * 100f).roundToInt()

  Scaffold(
    modifier = modifier
      .fillMaxSize()
      .testTag("career_roadmap_screen"),
    containerColor = Color(0xFFF6F8FC),
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    topBar = {
      TopAppBar(
        title = {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            PbrainLogoMark(
              size = 34.dp,
              modifier = Modifier.testTag("roadmap_header_logo")
            )
            Column {
              Text(
                text = "Career Learning Roadmaps",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF0F172A),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = "${activePath.title} • $completedInPath/$totalMilestones Completed",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF64748B),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
        },
        navigationIcon = {
          IconButton(
            onClick = onNavigateBack,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("roadmap_back_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Navigate Back",
              tint = Color(0xFF0F172A)
            )
          }
        },
        actions = {
          TextButton(
            onClick = { onOpenCodeExecution(activePath.defaultLanguage) },
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("roadmap_open_runner_button")
          ) {
            Icon(
              imageVector = Icons.Default.Terminal,
              contentDescription = "Open Code Execution",
              tint = Color(0xFF059669),
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "Code Runner",
              fontWeight = FontWeight.Bold,
              color = Color(0xFF059669)
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
      )
    }
  ) { paddingValues ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .testTag("roadmap_list"),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      // Path selector strip
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Choose Your Career Track",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF334155)
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState())
              .testTag("roadmap_path_selector"),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            CareerRoadmapRepository.paths.forEach { path ->
              val selected = path.id == activePath.id
              val pathSummary = pathProgressMap[path.id]
              val pathCompleted = pathSummary?.completedMilestones ?: path.stages.sumOf { stage ->
                stage.milestones.count { completedMilestoneIds.contains(it.id) }
              }
              val pathPercent = pathSummary?.progressPercent ?: (
                (pathCompleted.toFloat() / path.totalMilestones.coerceAtLeast(1).toFloat()) * 100f
                ).roundToInt().coerceIn(0, 100)
              FilterChip(
                selected = selected,
                onClick = { selectedPathId = path.id },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Default.Route,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                  )
                },
                label = {
                  Text(
                    text = "${path.title} • $pathPercent%",
                    fontSize = 12.5.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                  )
                },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = path.accentColor.copy(alpha = 0.14f),
                  selectedLabelColor = path.accentColor,
                  selectedLeadingIconColor = path.accentColor
                ),
                modifier = Modifier
                  .defaultMinSize(minHeight = 48.dp)
                  .testTag("roadmap_path_chip_${path.id}")
              )
            }
          }
        }
      }

      // Path Summary & Progress Card
      item {
        RoadmapOverviewCard(
          path = activePath,
          completedCount = completedInPath,
          totalCount = totalMilestones,
          progressFraction = progressFraction,
          progressPercent = progressPercent,
          bestQuizPercent = activeSummary?.bestQuizScorePercent,
          onLaunchDefaultCompiler = { onOpenCodeExecution(activePath.defaultLanguage) }
        )
      }

      // Structured Stage Timeline
      items(activePath.stages, key = { it.id }) { stage ->
        RoadmapStageSection(
          stage = stage,
          accentColor = activePath.accentColor,
          completedMilestoneIds = completedMilestoneIds,
          onToggleMilestoneCompleted = onToggleMilestoneCompleted,
          onOpenCodeExecution = onOpenCodeExecution,
          onOpenTopicCourse = onOpenTopicCourse,
          onSearchLatestDocs = onSearchLatestDocs
        )
      }

      item {
        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }
}

@Composable
private fun RoadmapOverviewCard(
  path: CareerRoadmapPath,
  completedCount: Int,
  totalCount: Int,
  progressFraction: Float,
  progressPercent: Int,
  bestQuizPercent: Int? = null,
  onLaunchDefaultCompiler: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, path.accentColor.copy(alpha = 0.25f)),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("roadmap_overview_card")
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = path.title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF0F172A)
          )
          Text(
            text = path.summary,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF475569)
          )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = path.accentColor.copy(alpha = 0.12f)
        ) {
          Text(
            text = path.badge,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = path.accentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Icon(
            imageVector = Icons.Default.Schedule,
            contentDescription = null,
            tint = Color(0xFF64748B),
            modifier = Modifier.size(15.dp)
          )
          Text(
            text = buildString {
              append("Target: ${path.estimatedWeeks} • ${path.stages.size} Stages")
              if (bestQuizPercent != null) {
                append(" • Best Quiz: $bestQuizPercent%")
              }
            },
            fontSize = 11.5.sp,
            color = Color(0xFF64748B),
            fontWeight = FontWeight.Medium
          )
        }
        Text(
          text = "$progressPercent% ($completedCount/$totalCount)",
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = path.accentColor,
          modifier = Modifier.testTag("roadmap_progress_label")
        )
      }

      LinearProgressIndicator(
        progress = { progressFraction },
        color = path.accentColor,
        trackColor = path.accentColor.copy(alpha = 0.14f),
        modifier = Modifier
          .fillMaxWidth()
          .height(8.dp)
          .clip(RoundedCornerShape(4.dp))
      )

      Button(
        onClick = onLaunchDefaultCompiler,
        colors = ButtonDefaults.buttonColors(
          containerColor = Color(0xFF059669),
          contentColor = Color.White
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .defaultMinSize(minHeight = 48.dp)
          .testTag("roadmap_practice_track_button")
      ) {
        Icon(
          imageVector = Icons.Default.PlayArrow,
          contentDescription = null,
          modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "Practice ${path.defaultLanguage.displayName} in Code Runner",
          fontWeight = FontWeight.Bold
        )
      }
    }
  }
}

@Composable
private fun RoadmapStageSection(
  stage: RoadmapStage,
  accentColor: Color,
  completedMilestoneIds: Set<String>,
  onToggleMilestoneCompleted: (String) -> Unit,
  onOpenCodeExecution: (CompilerLanguage) -> Unit,
  onOpenTopicCourse: (String) -> Unit,
  onSearchLatestDocs: (String) -> Unit
) {
  Column(
    verticalArrangement = Arrangement.spacedBy(10.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("roadmap_stage_${stage.id}")
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Box(
        modifier = Modifier
          .size(30.dp)
          .clip(CircleShape)
          .background(accentColor),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = "${stage.stageNumber}",
          color = Color.White,
          fontSize = 13.sp,
          fontWeight = FontWeight.ExtraBold
        )
      }
      Column {
        Text(
          text = "Stage ${stage.stageNumber}: ${stage.title}",
          fontSize = 15.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF0F172A)
        )
        Text(
          text = stage.subtitle,
          fontSize = 11.5.sp,
          color = Color(0xFF64748B)
        )
      }
    }

    stage.milestones.forEach { milestone ->
      RoadmapMilestoneCard(
        milestone = milestone,
        accentColor = accentColor,
        isCompleted = completedMilestoneIds.contains(milestone.id),
        onToggleCompleted = { onToggleMilestoneCompleted(milestone.id) },
        onOpenCodeExecution = onOpenCodeExecution,
        onOpenTopicCourse = onOpenTopicCourse,
        onSearchLatestDocs = onSearchLatestDocs
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RoadmapMilestoneCard(
  milestone: RoadmapMilestone,
  accentColor: Color,
  isCompleted: Boolean,
  onToggleCompleted: () -> Unit,
  onOpenCodeExecution: (CompilerLanguage) -> Unit,
  onOpenTopicCourse: (String) -> Unit,
  onSearchLatestDocs: (String) -> Unit
) {
  val completedGreen = Color(0xFF059669)
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (isCompleted) Color(0xFFF0FDF4) else Color.White
    ),
    border = BorderStroke(
      width = 1.dp,
      color = if (isCompleted) completedGreen.copy(alpha = 0.35f) else Color(0xFFE2E8F0)
    ),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("roadmap_milestone_${milestone.id}")
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(
          modifier = Modifier
            .weight(1f)
            .clickable { onToggleCompleted() },
          verticalAlignment = Alignment.Top,
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          IconButton(
            onClick = onToggleCompleted,
            modifier = Modifier
              .size(48.dp)
              .testTag("roadmap_toggle_${milestone.id}")
          ) {
            Icon(
              imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
              contentDescription = if (isCompleted) "Mark Incomplete" else "Mark Complete",
              tint = if (isCompleted) completedGreen else Color(0xFF94A3B8),
              modifier = Modifier.size(24.dp)
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = milestone.title,
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF0F172A)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = milestone.summary,
              fontSize = 12.sp,
              lineHeight = 17.sp,
              color = Color(0xFF475569)
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = Color(0xFFF1F5F9)
        ) {
          Text(
            text = milestone.estimatedHours,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF475569),
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
          )
        }
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        milestone.skills.forEach { skill ->
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = accentColor.copy(alpha = 0.08f)
          ) {
            Text(
              text = skill,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = accentColor,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
          }
        }
      }

      // Action Bar (Code Execution, Open Course, Live Gemini Search)
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        milestone.compilerLanguage?.let { lang ->
          Button(
            onClick = { onOpenCodeExecution(lang) },
            colors = ButtonDefaults.buttonColors(
              containerColor = Color(0xFF059669),
              contentColor = Color.White
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("roadmap_run_code_${milestone.id}")
          ) {
            Icon(
              imageVector = Icons.Default.Terminal,
              contentDescription = null,
              modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text = "Run ${lang.displayName}",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }

        milestone.courseTopicId?.let { topicId ->
          OutlinedButton(
            onClick = { onOpenTopicCourse(topicId) },
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("roadmap_open_course_${milestone.id}")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.MenuBook,
              contentDescription = null,
              modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(text = "Study Module", fontSize = 12.sp)
          }
        }

        OutlinedButton(
          onClick = { onSearchLatestDocs(milestone.searchPrompt) },
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("roadmap_search_docs_${milestone.id}")
        ) {
          Icon(
            imageVector = Icons.Default.Language,
            contentDescription = "Search Latest Docs",
            tint = Color(0xFF047857),
            modifier = Modifier.size(15.dp)
          )
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = "Latest Docs",
            fontSize = 12.sp,
            color = Color(0xFF047857)
          )
        }
      }
    }
  }
}
