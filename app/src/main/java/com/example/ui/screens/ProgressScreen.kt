package com.example.ui.screens

import android.text.format.DateUtils
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CareerRoadmapRepository
import com.example.data.PbrainActivityTracker
import com.example.data.progressdb.QuizScoreEntity
import com.example.model.LanguageSkillStat
import com.example.model.ProfileActivityStatus
import com.example.model.ProfileBadgeMilestone
import com.example.model.RecentCodingActivityItem
import com.example.model.Screen
import com.example.ui.components.PbrainAdaptiveWorkspace
import com.example.ui.components.PbrainLogoMark
import com.example.ui.components.pbrainHeaderLogoSize
import com.example.ui.theme.isPbrainDarkTheme
import com.example.ui.theme.pbrainAdaptiveAccent
import com.example.ui.theme.pbrainSuccessAccent
import com.example.ui.theme.pbrainWarningAccent
import com.example.ui.viewmodel.LearningPathProgressSummary
import com.example.ui.viewmodel.LearningProgressUiState
import com.example.ui.viewmodel.PbrainUiState
import com.example.ui.viewmodel.PbrainViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProgressScreen(
  viewModel: PbrainViewModel,
  uiState: PbrainUiState,
  progressUiState: LearningProgressUiState? = null,
  modifier: Modifier = Modifier
) {
  val useRoomState = progressUiState != null && !progressUiState.isLoading
  val effectiveCompletedTopicIds = if (useRoomState) {
    progressUiState!!.completedCourseIds
  } else {
    uiState.completedTopicIds
  }
  val effectiveMilestoneIds = if (useRoomState) {
    progressUiState!!.completedRoadmapMilestoneIds
  } else {
    uiState.completedRoadmapMilestoneIds
  }

  val pathProgressList = remember(progressUiState, effectiveMilestoneIds) {
    if (useRoomState && progressUiState!!.pathProgressList.isNotEmpty()) {
      progressUiState.pathProgressList
    } else {
      CareerRoadmapRepository.paths.map { path ->
        val milestoneIds = path.stages.flatMap { it.milestones.map { m -> m.id } }
        val completedForPath = milestoneIds.filter { effectiveMilestoneIds.contains(it) }.toSet()
        val total = milestoneIds.size.coerceAtLeast(1)
        val fraction = (completedForPath.size.toFloat() / total.toFloat()).coerceIn(0f, 1f)
        LearningPathProgressSummary(
          pathId = path.id,
          title = path.title,
          badge = path.badge,
          estimatedWeeks = path.estimatedWeeks,
          accentColor = path.accentColor,
          completedMilestones = completedForPath.size,
          totalMilestones = milestoneIds.size,
          progressPercent = (fraction * 100f).roundToInt().coerceIn(0, 100),
          progressFraction = fraction,
          completedMilestoneIds = completedForPath,
          bestQuizScorePercent = null,
          latestQuizScorePercent = null,
          quizAttemptsCount = 0
        )
      }
    }
  }

  val quizScores: List<QuizScoreEntity> = if (useRoomState) {
    progressUiState!!.quizScores
  } else {
    emptyList()
  }
  val quizScoresByCourseId = remember(quizScores) {
    quizScores.associateBy { it.targetId }
  }

  val totalTopics = maxOf(viewModel.allTopics.size, uiState.masterySummary.totalCurriculumLessons, 1)
  val completedCount = maxOf(effectiveCompletedTopicIds.size, uiState.masterySummary.completedLessonsCount)
  val overallProgress = (completedCount.toFloat() / totalTopics.toFloat()).coerceIn(0f, 1f)
  val displayedQuizAverage = if (uiState.masterySummary.quizzesCompletedCount > 0) {
    uiState.masterySummary.averageQuizScorePercent
  } else {
    progressUiState?.averageQuizScorePercent ?: uiState.profile.quizAverageScore
  }
  val totalMilestonesAllPaths = pathProgressList.sumOf { it.totalMilestones }.coerceAtLeast(1)
  val completedMilestonesAllPaths = pathProgressList.sumOf { it.completedMilestones }
  val overallRoadmapPercent = ((completedMilestonesAllPaths.toFloat() / totalMilestonesAllPaths.toFloat()) * 100f)
    .roundToInt()
    .coerceIn(0, 100)

  val languageSkills = remember(uiState.telemetry, effectiveCompletedTopicIds) {
    PbrainActivityTracker.computeLanguageSkills(uiState.telemetry, effectiveCompletedTopicIds)
  }
  val badges = remember(uiState.telemetry, effectiveCompletedTopicIds, languageSkills) {
    PbrainActivityTracker.computeBadges(
      telemetry = uiState.telemetry,
      completedCoursesCount = effectiveCompletedTopicIds.size,
      skills = languageSkills
    )
  }
  val passRateFraction = remember(uiState.telemetry) {
    if (uiState.telemetry.totalProgramsExecuted > 0) {
      (uiState.telemetry.successfulPrograms.toFloat() / uiState.telemetry.totalProgramsExecuted.toFloat())
        .coerceIn(0f, 1f)
    } else {
      0f
    }
  }

  PbrainAdaptiveWorkspace(
    currentScreen = uiState.currentScreen,
    onNavigate = { viewModel.navigateFromBottomBar(it) },
    modifier = modifier
      .fillMaxSize()
      .testTag("progress_screen")
  ) { widthClass, _, bottomBar ->
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      topBar = {
        TopAppBar(
          title = {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              PbrainLogoMark(
                size = pbrainHeaderLogoSize(widthClass),
                modifier = Modifier.testTag("progress_header_logo")
              )
              Column {
                Text(
                  text = "Your Progress",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Text(
                  text = "Mastery, Analytics, Badges & Coding History",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
            }
          },
          navigationIcon = {
            IconButton(
              onClick = { viewModel.navigateBack() },
              modifier = Modifier.testTag("progress_back_button")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back"
              )
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            navigationIconContentColor = MaterialTheme.colorScheme.onSurface
          )
        )
      },
      bottomBar = bottomBar
    ) { paddingValues ->
      val listState = rememberLazyListState()
      val isDark = isPbrainDarkTheme()
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(paddingValues),
        contentAlignment = Alignment.TopCenter
      ) {
        LazyColumn(
          state = listState,
          modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 1100.dp)
            .testTag("progress_lazy_list"),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          item {
            Card(
              shape = RoundedCornerShape(18.dp),
              colors = CardDefaults.cardColors(
                containerColor = if (isDark) Color(0xFF172554) else Color(0xFF1E3A8A)
              ),
              border = if (isDark) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("progress_mastery_card")
            ) {
              Column(modifier = Modifier.padding(18.dp)) {
                Text(
                  text = "Overall Curriculum Mastery • ${uiState.masterySummary.masteryTier.label} (${uiState.masterySummary.overallMasteryPercent}%)",
                  color = Color.White.copy(alpha = 0.9f),
                  fontSize = 13.sp,
                  fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = "$completedCount of $totalTopics Topics Completed",
                  color = Color.White,
                  fontSize = 20.sp,
                  fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "Learning Roadmaps: $overallRoadmapPercent% ($completedMilestonesAllPaths/$totalMilestonesAllPaths milestones)",
                  color = Color(0xFFBAE6FD),
                  fontSize = 12.5.sp,
                  fontWeight = FontWeight.SemiBold,
                  modifier = Modifier.testTag("progress_overall_roadmap_text")
                )
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                  progress = { overallProgress },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(6.dp)),
                  color = Color(0xFF38BDF8),
                  trackColor = Color.White.copy(alpha = 0.25f)
                )
              }
            }
          }

          item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
              if (maxWidth >= 600.dp) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                  StatCard(
                    title = "Programs Passed",
                    value = "${uiState.telemetry.successfulPrograms}",
                    icon = Icons.Default.Code,
                    accentColor = pbrainSuccessAccent(),
                    modifier = Modifier.weight(1f).testTag("progress_stat_programs")
                  )
                  StatCard(
                    title = "Topics Done",
                    value = "$completedCount",
                    icon = Icons.Default.School,
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f).testTag("progress_stat_topics")
                  )
                  StatCard(
                    title = "Quiz Score",
                    value = "$displayedQuizAverage%",
                    icon = Icons.Default.Star,
                    accentColor = pbrainWarningAccent(),
                    modifier = Modifier.weight(1f).testTag("progress_stat_quiz")
                  )
                  StatCard(
                    title = "Day Streak",
                    value = "${uiState.profile.streakDays}d",
                    icon = Icons.Default.LocalFireDepartment,
                    accentColor = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f).testTag("progress_stat_streak")
                  )
                }
              } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                  ) {
                    StatCard(
                      title = "Programs Passed",
                      value = "${uiState.telemetry.successfulPrograms}",
                      icon = Icons.Default.Code,
                      accentColor = pbrainSuccessAccent(),
                      modifier = Modifier.weight(1f).testTag("progress_stat_programs")
                    )
                    StatCard(
                      title = "Topics Done",
                      value = "$completedCount",
                      icon = Icons.Default.School,
                      accentColor = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.weight(1f).testTag("progress_stat_topics")
                    )
                  }
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                  ) {
                    StatCard(
                      title = "Quiz Score",
                      value = "$displayedQuizAverage%",
                      icon = Icons.Default.Star,
                      accentColor = pbrainWarningAccent(),
                      modifier = Modifier.weight(1f).testTag("progress_stat_quiz")
                    )
                    StatCard(
                      title = "Day Streak",
                      value = "${uiState.profile.streakDays}d",
                      icon = Icons.Default.LocalFireDepartment,
                      accentColor = MaterialTheme.colorScheme.error,
                      modifier = Modifier.weight(1f).testTag("progress_stat_streak")
                    )
                  }
                }
              }
            }
          }

          // Progress Analytics Charts Card (Donut Mastery + Language Execution Bar Chart)
          item {
            ProgressAnalyticsChartCard(
              topicsFraction = overallProgress,
              roadmapFraction = (overallRoadmapPercent / 100f).coerceIn(0f, 1f),
              passRateFraction = passRateFraction,
              totalRuns = uiState.telemetry.totalProgramsExecuted,
              languageSkills = languageSkills
            )
          }

          // Achievements & Milestones Card
          item {
            ProgressAchievementsCard(badges = badges)
          }

          item {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .testTag("progress_learning_paths_section"),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Learning Paths Progress",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "${pathProgressList.size} Tracks",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          items(pathProgressList, key = { "path_${it.pathId}" }) { pathSummary ->
            LearningPathProgressCard(
              summary = pathSummary,
              onClick = {
                viewModel.navigateTo(Screen.LearningRoadmap(initialPathId = pathSummary.pathId))
              }
            )
          }

          if (quizScores.isNotEmpty()) {
            item {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("progress_quiz_scores_section"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "Saved Quiz Scores",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = "${quizScores.size} Recorded",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }

            items(quizScores, key = { "quiz_${it.quizKey}" }) { score ->
              QuizScoreSummaryCard(score = score)
            }
          }

          // Recent Activity History Card
          item {
            ProgressActivityHistoryCard(
              activities = uiState.telemetry.recentActivity,
              onOpenPractice = { viewModel.navigateTo(Screen.CodingPractice()) }
            )
          }

          item {
            Text(
              text = "Course Track Breakdown",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
          }

          items(viewModel.allTopics, key = { it.id }) { topic ->
            val done = effectiveCompletedTopicIds.contains(topic.id)
            val courseQuiz = quizScoresByCourseId[topic.id]
            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("progress_course_card_${topic.id}")
                .clickable { viewModel.openTopic(topic) }
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.weight(1f)
                ) {
                  Box(
                    modifier = Modifier
                      .size(12.dp)
                      .clip(CircleShape)
                      .background(topic.accentColor)
                  )
                  Spacer(modifier = Modifier.width(12.dp))
                  Column {
                    Text(
                      text = topic.title,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                      text = buildString {
                        append("${topic.totalLessons} lessons • ${topic.difficulty}")
                        if (courseQuiz != null) {
                          append(" • Best Quiz: ${courseQuiz.bestScorePercent}%")
                        }
                      },
                      fontSize = 12.sp,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }
                }

                val completedColor = pbrainSuccessAccent()
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = if (done) completedColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    if (done) {
                      Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = completedColor,
                        modifier = Modifier.size(14.dp)
                      )
                      Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(
                      text = if (done) "Completed" else "In Progress",
                      fontSize = 11.sp,
                      fontWeight = FontWeight.SemiBold,
                      color = if (done) completedColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }
                }
              }
            }
          }

          item { Spacer(modifier = Modifier.height(12.dp)) }
        }
      }
    }
  }
}

@Composable
private fun ProgressAnalyticsChartCard(
  topicsFraction: Float,
  roadmapFraction: Float,
  passRateFraction: Float,
  totalRuns: Int,
  languageSkills: List<LanguageSkillStat>
) {
  val primaryColor = MaterialTheme.colorScheme.primary
  val secondaryColor = MaterialTheme.colorScheme.secondary
  val successColor = pbrainSuccessAccent()
  val trackColor = MaterialTheme.colorScheme.surfaceVariant

  val animTopics by animateFloatAsState(
    targetValue = topicsFraction,
    animationSpec = tween(durationMillis = 550),
    label = "chart_topics"
  )
  val animRoadmap by animateFloatAsState(
    targetValue = roadmapFraction,
    animationSpec = tween(durationMillis = 550),
    label = "chart_roadmap"
  )
  val animPass by animateFloatAsState(
    targetValue = passRateFraction,
    animationSpec = tween(durationMillis = 550),
    label = "chart_pass"
  )

  val topLanguages = remember(languageSkills) {
    languageSkills.sortedByDescending { it.runsCount }.take(5)
  }
  val maxRuns = remember(topLanguages) {
    (topLanguages.maxOfOrNull { it.runsCount } ?: 1).coerceAtLeast(1)
  }

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("progress_charts_card")
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Icon(
          imageVector = Icons.Default.BarChart,
          contentDescription = null,
          tint = primaryColor,
          modifier = Modifier.size(20.dp)
        )
        Column {
          Text(
            text = "Performance & Execution Charts",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "Live completion rings and per-language compiler activity",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        Box(
          modifier = Modifier.size(104.dp),
          contentAlignment = Alignment.Center
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke1 = 10.dp.toPx()
            val stroke2 = 8.dp.toPx()
            val stroke3 = 7.dp.toPx()
            drawArc(
              color = trackColor,
              startAngle = -90f,
              sweepAngle = 360f,
              useCenter = false,
              style = Stroke(width = stroke1, cap = StrokeCap.Round)
            )
            drawArc(
              color = primaryColor,
              startAngle = -90f,
              sweepAngle = (animTopics * 360f).coerceIn(0f, 360f),
              useCenter = false,
              style = Stroke(width = stroke1, cap = StrokeCap.Round)
            )

            val inset2 = stroke1 + 6.dp.toPx()
            drawArc(
              color = trackColor,
              startAngle = -90f,
              sweepAngle = 360f,
              useCenter = false,
              topLeft = Offset(inset2, inset2),
              size = Size(size.width - inset2 * 2, size.height - inset2 * 2),
              style = Stroke(width = stroke2, cap = StrokeCap.Round)
            )
            drawArc(
              color = secondaryColor,
              startAngle = -90f,
              sweepAngle = (animRoadmap * 360f).coerceIn(0f, 360f),
              useCenter = false,
              topLeft = Offset(inset2, inset2),
              size = Size(size.width - inset2 * 2, size.height - inset2 * 2),
              style = Stroke(width = stroke2, cap = StrokeCap.Round)
            )

            val inset3 = inset2 + stroke2 + 5.dp.toPx()
            if (size.width > inset3 * 2 + 4.dp.toPx()) {
              drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset3, inset3),
                size = Size(size.width - inset3 * 2, size.height - inset3 * 2),
                style = Stroke(width = stroke3, cap = StrokeCap.Round)
              )
              drawArc(
                color = successColor,
                startAngle = -90f,
                sweepAngle = (animPass * 360f).coerceIn(0f, 360f),
                useCenter = false,
                topLeft = Offset(inset3, inset3),
                size = Size(size.width - inset3 * 2, size.height - inset3 * 2),
                style = Stroke(width = stroke3, cap = StrokeCap.Round)
              )
            }
          }
          Text(
            text = "${(topicsFraction * 100).roundToInt()}%",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
          )
        }

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          ChartLegendRow(
            label = "Curriculum Topics",
            value = "${(topicsFraction * 100).roundToInt()}%",
            color = primaryColor
          )
          ChartLegendRow(
            label = "Career Roadmaps",
            value = "${(roadmapFraction * 100).roundToInt()}%",
            color = secondaryColor
          )
          ChartLegendRow(
            label = "Compiler Pass Rate",
            value = if (totalRuns > 0) "${(passRateFraction * 100).roundToInt()}%" else "0%",
            color = successColor
          )
        }
      }

      if (totalRuns == 0) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = "Run programs in Practice or Playground to plot your per-language execution bar chart.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(12.dp)
          )
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Runs by Language ($totalRuns total)",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          topLanguages.forEach { stat ->
            val ratio = (stat.runsCount.toFloat() / maxRuns.toFloat()).coerceIn(0f, 1f)
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Text(
                text = stat.displayName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.width(68.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Canvas(
                modifier = Modifier
                  .weight(1f)
                  .height(10.dp)
              ) {
                drawRoundRect(
                  color = trackColor,
                  cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                  size = size
                )
                if (ratio > 0f) {
                  drawRoundRect(
                    color = primaryColor,
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    size = Size(width = size.width * ratio, height = size.height)
                  )
                }
              }
              Text(
                text = "${stat.runsCount}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ChartLegendRow(
  label: String,
  value: String,
  color: Color
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Box(
        modifier = Modifier
          .size(10.dp)
          .clip(CircleShape)
          .background(color)
      )
      Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
    Text(
      text = value,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurface
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProgressAchievementsCard(
  badges: List<ProfileBadgeMilestone>
) {
  val unlockedCount = badges.count { it.unlocked }
  val accentColor = pbrainAdaptiveAccent(Color(0xFF7C3AED))
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("progress_achievements_card")
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Icon(
          imageVector = Icons.Default.EmojiEvents,
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.size(20.dp)
        )
        Column {
          Text(
            text = "Achievements & Badges ($unlockedCount/${badges.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "Unlock milestones as you complete lessons and runs",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        badges.forEach { badge ->
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (badge.unlocked) {
              MaterialTheme.colorScheme.primaryContainer
            } else {
              MaterialTheme.colorScheme.surfaceVariant
            },
            border = BorderStroke(
              width = 1.dp,
              color = if (badge.unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
            )
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Icon(
                imageVector = if (badge.unlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                contentDescription = null,
                tint = if (badge.unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(15.dp)
              )
              Text(
                text = "${badge.title} (${badge.progressLabel})",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (badge.unlocked) FontWeight.Bold else FontWeight.Medium,
                color = if (badge.unlocked) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ProgressActivityHistoryCard(
  activities: List<RecentCodingActivityItem>,
  onOpenPractice: () -> Unit
) {
  val successColor = pbrainSuccessAccent()
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("progress_activity_history_card")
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
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Icon(
            imageVector = Icons.Default.History,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
          )
          Text(
            text = "Recent Activity History",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
        }
        Text(
          text = "${activities.size} events",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }

      if (activities.isEmpty()) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "No coding or quiz history yet.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.weight(1f)
            )
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier
                .defaultMinSize(minHeight = 40.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable { onOpenPractice() }
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.PlayArrow,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimary,
                  modifier = Modifier.size(14.dp)
                )
                Text(
                  text = "Practice",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onPrimary
                )
              }
            }
          }
        }
      } else {
        activities.take(6).forEach { item ->
          val statusColor = when (item.status) {
            ProfileActivityStatus.SUCCESS -> successColor
            ProfileActivityStatus.FAILED -> MaterialTheme.colorScheme.error
            ProfileActivityStatus.PRACTICED -> MaterialTheme.colorScheme.primary
            ProfileActivityStatus.COMPLETED -> MaterialTheme.colorScheme.secondary
          }
          val relTime = remember(item.timestampMillis) {
            runCatching {
              DateUtils.getRelativeTimeSpanString(
                item.timestampMillis,
                System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS
              ).toString()
            }.getOrDefault("Just now")
          }
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(10.dp)
                  .clip(CircleShape)
                  .background(statusColor)
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = item.title,
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Text(
                  text = "${item.languageLabel} • $relTime",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = statusColor.copy(alpha = 0.16f)
              ) {
                Text(
                  text = item.status.label,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = statusColor,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun LearningPathProgressCard(
  summary: LearningPathProgressSummary,
  onClick: () -> Unit
) {
  val accentColor = pbrainAdaptiveAccent(summary.accentColor)
  val successColor = pbrainSuccessAccent()
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f)),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("progress_path_card_${summary.pathId}")
      .clickable(onClick = onClick)
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f)
        ) {
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(accentColor.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Route,
              contentDescription = null,
              tint = accentColor,
              modifier = Modifier.size(18.dp)
            )
          }
          Column {
            Text(
              text = summary.title,
              fontWeight = FontWeight.Bold,
              fontSize = 14.5.sp,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "${summary.badge} • ${summary.estimatedWeeks}",
              fontSize = 11.5.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = accentColor.copy(alpha = 0.16f)
          ) {
            Text(
              text = "${summary.progressPercent}%",
              fontSize = 12.5.sp,
              fontWeight = FontWeight.ExtraBold,
              color = accentColor,
              modifier = Modifier
                .padding(horizontal = 9.dp, vertical = 4.dp)
                .testTag("progress_path_percent_${summary.pathId}")
            )
          }
          Spacer(modifier = Modifier.width(4.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = "Open ${summary.title}",
            tint = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      LinearProgressIndicator(
        progress = { summary.progressFraction },
        color = accentColor,
        trackColor = accentColor.copy(alpha = 0.16f),
        modifier = Modifier
          .fillMaxWidth()
          .height(8.dp)
          .clip(RoundedCornerShape(4.dp))
          .testTag("progress_path_bar_${summary.pathId}")
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "${summary.completedMilestones}/${summary.totalMilestones} Milestones Completed",
          fontSize = 11.5.sp,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (summary.bestQuizScorePercent != null) {
          Text(
            text = "Best Quiz: ${summary.bestQuizScorePercent}% (${summary.quizAttemptsCount}x)",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = successColor
          )
        }
      }
    }
  }
}

@Composable
private fun QuizScoreSummaryCard(
  score: QuizScoreEntity
) {
  val warningColor = pbrainWarningAccent()
  val successColor = pbrainSuccessAccent()
  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("progress_quiz_card_${score.targetId}")
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.weight(1f)
      ) {
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(warningColor.copy(alpha = 0.16f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Quiz,
            contentDescription = null,
            tint = warningColor,
            modifier = Modifier.size(18.dp)
          )
        }
        Column {
          Text(
            text = score.title,
            fontWeight = FontWeight.Bold,
            fontSize = 13.5.sp,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "Latest: ${score.latestScorePercent}% (${score.correctAnswers}/${score.totalQuestions}) • ${score.attemptsCount} attempt(s)",
            fontSize = 11.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(10.dp),
        color = successColor.copy(alpha = 0.16f)
      ) {
        Text(
          text = "Best ${score.bestScorePercent}%",
          fontSize = 11.5.sp,
          fontWeight = FontWeight.Bold,
          color = successColor,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
      }
    }
  }
}
