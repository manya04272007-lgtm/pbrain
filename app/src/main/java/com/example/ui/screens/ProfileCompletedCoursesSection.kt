package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.PbrainActivityTracker
import com.example.model.HomeTopicItem
import com.example.model.PbrainActivityTelemetry

internal data class ProfileDisplayStats(
  val isSamplePreview: Boolean,
  val programsExecuted: Int,
  val successfulPrograms: Int,
  val failedPrograms: Int,
  val practiceTimeLabel: String,
  val passRateFraction: Float,
  val passRateLabel: String,
  val activeDays: Int,
  val solvedCount: Int,
  val quizAveragePercent: Int,
  val completedCoursesBadgeCount: Int
)

private val SampleCompletedCourseIds = listOf(
  "lang_python",
  "dsa",
  "lang_c",
  "cyber_security"
)

internal fun resolveProfileDisplayStats(
  telemetry: PbrainActivityTelemetry,
  quizAverageScore: Int,
  completedCoursesCount: Int
): ProfileDisplayStats {
  val hasLiveActivity = telemetry.totalProgramsExecuted > 0 ||
    telemetry.totalPracticeSeconds > 0L ||
    telemetry.solvedPracticeIds.isNotEmpty() ||
    telemetry.quizAttemptsCount > 0

  if (!hasLiveActivity) {
    return ProfileDisplayStats(
      isSamplePreview = true,
      programsExecuted = 18,
      successfulPrograms = 16,
      failedPrograms = 2,
      practiceTimeLabel = "4h 20m",
      passRateFraction = 16f / 18f,
      passRateLabel = "88% (16/18 Sample)",
      activeDays = 7,
      solvedCount = 14,
      quizAveragePercent = 88,
      completedCoursesBadgeCount = maxOf(completedCoursesCount, SampleCompletedCourseIds.size)
    )
  }

  val passRate = if (telemetry.totalProgramsExecuted > 0) {
    (telemetry.successfulPrograms.toFloat() / telemetry.totalProgramsExecuted.toFloat()).coerceIn(0f, 1f)
  } else {
    0f
  }
  val passLabel = if (telemetry.totalProgramsExecuted > 0) {
    "${(passRate * 100).toInt()}% (${telemetry.successfulPrograms}/${telemetry.totalProgramsExecuted})"
  } else {
    "0% (No runs yet)"
  }

  return ProfileDisplayStats(
    isSamplePreview = false,
    programsExecuted = telemetry.totalProgramsExecuted,
    successfulPrograms = telemetry.successfulPrograms,
    failedPrograms = telemetry.failedPrograms,
    practiceTimeLabel = PbrainActivityTracker.formatPracticeDuration(telemetry.totalPracticeSeconds),
    passRateFraction = passRate,
    passRateLabel = passLabel,
    activeDays = telemetry.activeDatesIso.size,
    solvedCount = telemetry.solvedPracticeIds.size,
    quizAveragePercent = quizAverageScore,
    completedCoursesBadgeCount = completedCoursesCount
  )
}

@Composable
internal fun ProfileStatsModeBadge(
  isSamplePreview: Boolean,
  modifier: Modifier = Modifier
) {
  val bg = if (isSamplePreview) ProfileWhitePalette.TintAmberBg else ProfileWhitePalette.TintGreenBg
  val border = if (isSamplePreview) Color(0xFFFDE68A) else Color(0xFFA7F3D0)
  val textColor = if (isSamplePreview) Color(0xFF92400E) else Color(0xFF065F46)

  Surface(
    shape = RoundedCornerShape(8.dp),
    color = bg,
    border = BorderStroke(1.dp, border),
    modifier = modifier.semantics(mergeDescendants = true) {}
  ) {
    Text(
      text = if (isSamplePreview) "Sample Preview" else "Live Synced",
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Bold,
      color = textColor,
      maxLines = 1,
      softWrap = false,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CompletedCoursesCard(
  allTopics: List<HomeTopicItem>,
  completedCourseIds: Set<String>,
  onOpenTopic: (HomeTopicItem) -> Unit,
  modifier: Modifier = Modifier
) {
  val liveCompletedTopics = allTopics.filter { it.id in completedCourseIds }
  val isSamplePreview = liveCompletedTopics.isEmpty()
  val displayedTopics = if (isSamplePreview) {
    SampleCompletedCourseIds.mapNotNull { sampleId -> allTopics.firstOrNull { it.id == sampleId } }
      .ifEmpty { allTopics.take(4) }
  } else {
    liveCompletedTopics
  }

  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = ProfileWhitePalette.CardWhite),
    border = BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = modifier
      .fillMaxWidth()
      .testTag("profile_completed_courses_card")
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f)
        ) {
          ProfileSectionIconBadge(
            icon = Icons.Default.School,
            tint = ProfileWhitePalette.Emerald
          )
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = "Completed Courses (${displayedTopics.size})",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = ProfileWhitePalette.TextDark
            )
            Text(
              text = if (isSamplePreview) {
                "Sample showcase — complete any PBrain course to replace with real progress"
              } else {
                "${liveCompletedTopics.size} of ${allTopics.size} PBrain tracks mastered"
              },
              style = MaterialTheme.typography.bodySmall,
              color = ProfileWhitePalette.TextSecondary
            )
          }
        }
        Spacer(modifier = Modifier.width(8.dp))
        ProfileStatsModeBadge(
          isSamplePreview = isSamplePreview,
          modifier = Modifier.testTag(
            if (isSamplePreview) "completed_courses_sample_badge" else "completed_courses_live_badge"
          )
        )
      }

      displayedTopics.forEach { topic ->
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = ProfileWhitePalette.SoftSurface,
          border = BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey),
          modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { onOpenTopic(topic) }
            .testTag("completed_course_item_${topic.id}")
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(34.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .background(ProfileWhitePalette.TintGreenBg),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.CheckCircle,
                  contentDescription = "Completed ${topic.title}",
                  tint = ProfileWhitePalette.Emerald,
                  modifier = Modifier.size(18.dp)
                )
              }
              Spacer(modifier = Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = topic.title,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = ProfileWhitePalette.TextDark,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                  Text(
                    text = topic.tag,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = ProfileWhitePalette.IndigoAccent
                  )
                  Text(
                    text = "• ${topic.totalLessons} lessons",
                    style = MaterialTheme.typography.labelSmall,
                    color = ProfileWhitePalette.TextSecondary
                  )
                }
              }
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = ProfileWhitePalette.TintGreenBg
              ) {
                Text(
                  text = "100%",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = ProfileWhitePalette.Emerald,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
              }
              Spacer(modifier = Modifier.width(6.dp))
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open ${topic.title}",
                tint = ProfileWhitePalette.BlueAccent,
                modifier = Modifier.size(17.dp)
              )
            }

            LinearProgressIndicator(
              progress = { 1f },
              color = ProfileWhitePalette.Emerald,
              trackColor = ProfileWhitePalette.DividerLightGrey,
              strokeCap = StrokeCap.Round,
              modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp))
            )
          }
        }
      }
    }
  }
}
