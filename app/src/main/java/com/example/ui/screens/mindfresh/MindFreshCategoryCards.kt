package com.example.ui.screens.mindfresh

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.FilterNone
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LooksOne
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.mindfresh.MindFreshRepository
import com.example.model.MindFreshCategory
import com.example.model.MindFreshCategoryStat
import com.example.model.MindFreshProgressData

fun iconForCategory(category: MindFreshCategory): ImageVector {
  return when (category) {
    MindFreshCategory.LOGIC_PUZZLES -> Icons.Default.Psychology
    MindFreshCategory.NUMBER_PUZZLES -> Icons.Default.LooksOne
    MindFreshCategory.MATH_BRAIN_TEASERS -> Icons.Default.Calculate
    MindFreshCategory.PATTERN_RECOGNITION -> Icons.Default.GridOn
    MindFreshCategory.RIDDLES -> Icons.Default.HelpOutline
    MindFreshCategory.MEMORY_CHALLENGES -> Icons.Default.Memory
    MindFreshCategory.MISSING_NUMBER_PUZZLES -> Icons.Default.Extension
    MindFreshCategory.CODING_LOGIC_PUZZLES -> Icons.Default.Code
    MindFreshCategory.IQ_CHALLENGES -> Icons.Default.Bolt
    MindFreshCategory.DAILY_BRAIN_CHALLENGE -> Icons.Default.EmojiEvents
    MindFreshCategory.SEQUENCE_PUZZLES -> Icons.Default.Insights
    MindFreshCategory.ODD_ONE_OUT -> Icons.Default.FilterNone
    MindFreshCategory.CRITICAL_THINKING -> Icons.Default.Lightbulb
    MindFreshCategory.MATHEMATICAL_REASONING -> Icons.Default.Functions
    MindFreshCategory.VISUAL_PUZZLES -> Icons.Default.Visibility
  }
}

@Composable
fun MindFreshOverviewDashboard(
  progress: MindFreshProgressData,
  onStartDailyChallenge: () -> Unit,
  onOpenMemes: () -> Unit,
  modifier: Modifier = Modifier,
  onOpenMissingWords: () -> Unit = {},
  onOpenMemoryGame: () -> Unit = {}
) {
  val todayCompleted = progress.completedDailyDates.contains(MindFreshRepository.currentDateKey())

  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
      elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
      modifier = Modifier.fillMaxWidth().testTag("mindfresh_stats_overview_card")
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(
              text = "Brain Training Dashboard",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF0F172A)
            )
            Text(
              text = "15 Categories • 1,500+ Unique Challenges",
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFF64748B)
            )
          }
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFF3E8FF),
            modifier = Modifier
              .clickable { onOpenMemes() }
              .testTag("mindfresh_memes_shortcut")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(Icons.Default.Mood, contentDescription = null, tint = Color(0xFF7C3AED), modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Dev Fun", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7C3AED))
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          DashboardStatPill("Points", "${progress.totalPoints}", Color(0xFF2563EB), Modifier.weight(1f))
          DashboardStatPill("Best", "${progress.overallBestScorePercent}%", Color(0xFF059669), Modifier.weight(1f))
          DashboardStatPill("Completed", "${progress.completedChallenges}", Color(0xFF7C3AED), Modifier.weight(1f))
          DashboardStatPill("Streak", "${progress.dailyStreak}d", Color(0xFFEA580C), Modifier.weight(1f))
        }
      }
    }

    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = Color.Transparent),
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .clickable { onStartDailyChallenge() }
        .testTag("mindfresh_daily_banner")
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(Brush.linearGradient(listOf(Color(0xFFEA580C), Color(0xFFF59E0B))))
          .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(Color.White.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = "Daily Brain Challenge",
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp,
              color = Color.White
            )
            Text(
              text = if (todayCompleted) "Completed today! Play again for practice" else "Fresh daily timed puzzle set • +25 Bonus Points",
              fontSize = 11.5.sp,
              color = Color.White.copy(alpha = 0.92f)
            )
          }
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Open Daily Challenge", tint = Color.White)
      }
    }

    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = Color.Transparent),
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .clickable { onOpenMissingWords() }
        .testTag("mw_launcher_card")
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(Brush.linearGradient(listOf(Color(0xFF3E9EE2), Color(0xFF43C4AA))))
          .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(Color.White.copy(alpha = 0.24f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Default.Search, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = "Find the Missing Words",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                color = Color.White
              )
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xFFFFCA3A)
              ) {
                Text(
                  text = "NEW",
                  fontSize = 9.5.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = Color(0xFF451A03),
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                )
              }
            }
            Text(
              text = "13 Languages • 52 Levels • Tap or Drag Letters",
              fontSize = 11.5.sp,
              color = Color.White.copy(alpha = 0.94f)
            )
          }
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Open Find the Missing Words", tint = Color.White)
      }
    }

    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = Color.Transparent),
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .clickable { onOpenMemoryGame() }
        .testTag("memory_game_launcher_card")
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(Brush.linearGradient(listOf(Color(0xFF4338CA), Color(0xFF7C3AED))))
          .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(Color.White.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Default.Memory, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = "Picture Memory Game",
              fontWeight = FontWeight.ExtraBold,
              fontSize = 15.sp,
              color = Color.White
            )
            Text(
              text = "76 Unique Picture Cards • 7 Categories • 4 Levels",
              fontSize = 11.5.sp,
              color = Color.White.copy(alpha = 0.94f)
            )
          }
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Open Picture Memory Game", tint = Color.White)
      }
    }
  }
}

@Composable
fun MindFreshColorfulCategoryCard(
  category: MindFreshCategory,
  questionCount: Int,
  stat: MindFreshCategoryStat?,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val accent = Color(category.accentHex)
  val tintBg = Color(category.surfaceHex)
  val completed = stat?.challengesCompleted ?: 0
  val bestScore = stat?.bestScorePercent ?: 0
  val progressFrac = (bestScore / 100f).coerceIn(0f, 1f)

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable { onClick() }
      .testTag("mindfresh_cat_${category.name.lowercase()}")
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
          modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(tintBg),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = iconForCategory(category),
            contentDescription = category.title,
            tint = accent,
            modifier = Modifier.size(22.dp)
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = category.title,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = Color(0xFF0F172A),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = category.subtitle,
            fontSize = 11.sp,
            color = Color(0xFF64748B),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }

      LinearProgressIndicator(
        progress = { progressFrac },
        modifier = Modifier
          .fillMaxWidth()
          .height(5.dp)
          .clip(RoundedCornerShape(3.dp)),
        color = accent,
        trackColor = tintBg
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "$questionCount Qs",
          fontSize = 11.sp,
          fontWeight = FontWeight.SemiBold,
          color = accent
        )
        Text(
          text = if (completed > 0) "Best $bestScore% • $completed runs" else "Ready to play",
          fontSize = 10.5.sp,
          color = Color(0xFF475569)
        )
      }
    }
  }
}

@Composable
private fun DashboardStatPill(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(12.dp),
    color = accent.copy(alpha = 0.08f)
  ) {
    Column(
      modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(text = value, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = accent)
      Text(text = label, fontSize = 10.5.sp, color = Color(0xFF475569), fontWeight = FontWeight.Medium)
    }
  }
}
