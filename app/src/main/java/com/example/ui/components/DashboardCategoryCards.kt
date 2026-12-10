package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.HomeTopicItem
import com.example.model.TopicCategory
import com.example.ui.theme.isPbrainDarkTheme
import com.example.ui.theme.pbrainAdaptiveAccent

data class DashboardCategoryCardUiModel(
  val id: String,
  val title: String,
  val subtitle: String,
  val badge: String,
  val metaLabel: String,
  val progressFraction: Float,
  val icon: ImageVector,
  val accentColor: Color,
  val gradientStart: Color,
  val gradientEnd: Color,
  val badgeBackground: Color,
  val badgeTextColor: Color,
  val testTag: String,
  val onClick: () -> Unit
)

@Composable
fun LearningCategoriesSection(
  allTopics: List<HomeTopicItem>,
  completedTopicIds: Set<String>,
  interviewQuestionCount: Int,
  onLanguagesClick: () -> Unit,
  onAiClick: () -> Unit,
  onLinuxClick: () -> Unit,
  onInterviewPrepClick: () -> Unit,
  onSeeAllClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val languagesTitle = stringResource(R.string.category_languages_title)
  val languagesSubtitle = stringResource(R.string.category_languages_subtitle)
  val languagesBadge = stringResource(R.string.category_languages_badge)

  val aiTitle = stringResource(R.string.category_ai_title)
  val aiSubtitle = stringResource(R.string.category_ai_subtitle)
  val aiBadge = stringResource(R.string.category_ai_badge)

  val linuxTitle = stringResource(R.string.category_linux_title)
  val linuxSubtitle = stringResource(R.string.category_linux_subtitle)
  val linuxBadge = stringResource(R.string.category_linux_badge)

  val interviewTitle = stringResource(R.string.category_interview_prep_title)
  val interviewSubtitle = stringResource(R.string.category_interview_prep_subtitle)
  val interviewBadge = stringResource(R.string.category_interview_prep_badge)

  val categoryCards = remember(
    allTopics,
    completedTopicIds,
    interviewQuestionCount,
    languagesTitle,
    aiTitle,
    linuxTitle,
    interviewTitle
  ) {
    val languageTopics = allTopics.filter { it.category == TopicCategory.PROGRAMMING_LANGUAGES }
    val languageLessons = languageTopics.sumOf { it.totalLessons }
    val languageCompleted = languageTopics.count { completedTopicIds.contains(it.id) }
    val languageProgress = if (languageTopics.isNotEmpty()) {
      languageCompleted.toFloat() / languageTopics.size.toFloat()
    } else {
      0f
    }

    val aiTopics = allTopics.filter {
      it.category in listOf(
        TopicCategory.ARTIFICIAL_INTELLIGENCE,
        TopicCategory.MACHINE_LEARNING,
        TopicCategory.DATA_SCIENCE
      )
    }
    val aiLessons = aiTopics.sumOf { it.totalLessons }
    val aiCompleted = aiTopics.count { completedTopicIds.contains(it.id) }
    val aiProgress = if (aiTopics.isNotEmpty()) {
      aiCompleted.toFloat() / aiTopics.size.toFloat()
    } else {
      0f
    }

    val linuxTopics = allTopics.filter { it.category == TopicCategory.LINUX }
    val linuxLessons = linuxTopics.sumOf { it.totalLessons }
    val linuxCompleted = linuxTopics.count { completedTopicIds.contains(it.id) }
    val linuxProgress = if (linuxTopics.isNotEmpty()) {
      linuxCompleted.toFloat() / linuxTopics.size.toFloat()
    } else {
      0f
    }

    val prepTopics = allTopics.filter { it.category == TopicCategory.CAMPUS_INTERVIEW_PREP }
    val prepLessons = prepTopics.sumOf { it.totalLessons }
    val prepCompleted = prepTopics.count { completedTopicIds.contains(it.id) }
    val prepProgress = if (prepTopics.isNotEmpty()) {
      prepCompleted.toFloat() / prepTopics.size.toFloat()
    } else {
      0f
    }

    listOf(
      DashboardCategoryCardUiModel(
        id = "languages",
        title = languagesTitle,
        subtitle = languagesSubtitle,
        badge = languagesBadge,
        metaLabel = "${languageTopics.size} Tracks • $languageLessons Lessons",
        progressFraction = languageProgress,
        icon = Icons.Default.Code,
        accentColor = Color(0xFF2563EB),
        gradientStart = Color(0xFFFFFFFF),
        gradientEnd = Color(0xFFFFFFFF),
        badgeBackground = Color(0xFFEFF6FF),
        badgeTextColor = Color(0xFF1D4ED8),
        testTag = "category_card_languages",
        onClick = onLanguagesClick
      ),
      DashboardCategoryCardUiModel(
        id = "ai",
        title = aiTitle,
        subtitle = aiSubtitle,
        badge = aiBadge,
        metaLabel = "${aiTopics.size} Tracks • $aiLessons Lessons",
        progressFraction = aiProgress,
        icon = Icons.Default.Psychology,
        accentColor = Color(0xFF7C3AED),
        gradientStart = Color(0xFFFFFFFF),
        gradientEnd = Color(0xFFFFFFFF),
        badgeBackground = Color(0xFFF3E8FF),
        badgeTextColor = Color(0xFF6D28D9),
        testTag = "category_card_ai",
        onClick = onAiClick
      ),
      DashboardCategoryCardUiModel(
        id = "linux",
        title = linuxTitle,
        subtitle = linuxSubtitle,
        badge = linuxBadge,
        metaLabel = "System & OS • $linuxLessons Lessons",
        progressFraction = linuxProgress,
        icon = Icons.Default.Terminal,
        accentColor = Color(0xFF4F46E5),
        gradientStart = Color(0xFFFFFFFF),
        gradientEnd = Color(0xFFFFFFFF),
        badgeBackground = Color(0xFFEEF2FF),
        badgeTextColor = Color(0xFF4338CA),
        testTag = "category_card_linux",
        onClick = onLinuxClick
      ),
      DashboardCategoryCardUiModel(
        id = "interview_prep",
        title = interviewTitle,
        subtitle = interviewSubtitle,
        badge = interviewBadge,
        metaLabel = "$prepLessons Lessons • $interviewQuestionCount Q&As",
        progressFraction = prepProgress,
        icon = Icons.Default.Work,
        accentColor = Color(0xFF6D28D9),
        gradientStart = Color(0xFFFFFFFF),
        gradientEnd = Color(0xFFFFFFFF),
        badgeBackground = Color(0xFFF5F3FF),
        badgeTextColor = Color(0xFF5B21B6),
        testTag = "category_card_interview_prep",
        onClick = onInterviewPrepClick
      )
    )
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .testTag("learning_categories_section"),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.learning_categories_title),
          fontSize = 16.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = stringResource(R.string.learning_categories_subtitle),
          fontSize = 11.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
          .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
          .clip(RoundedCornerShape(8.dp))
          .clickable { onSeeAllClick() }
          .padding(horizontal = 6.dp, vertical = 4.dp)
          .testTag("categories_see_all_button")
      ) {
        Text(
          text = stringResource(R.string.section_view_all),
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.primary
        )
        Icon(
          imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(16.dp)
        )
      }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
      if (maxWidth >= 600.dp) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          categoryCards.forEach { card ->
            CategorizedLearningCard(
              data = card,
              modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
            )
          }
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            CategorizedLearningCard(
              data = categoryCards[0],
              modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
            )
            CategorizedLearningCard(
              data = categoryCards[1],
              modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
            )
          }
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            CategorizedLearningCard(
              data = categoryCards[2],
              modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
            )
            CategorizedLearningCard(
              data = categoryCards[3],
              modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CategorizedLearningCard(
  data: DashboardCategoryCardUiModel,
  modifier: Modifier = Modifier
) {
  val isDark = isPbrainDarkTheme()
  val resolvedAccent = pbrainAdaptiveAccent(data.accentColor)
  val gradientColors = if (isDark) {
    listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surfaceVariant)
  } else {
    listOf(data.gradientStart, data.gradientEnd)
  }
  val resolvedBadgeBg = if (isDark) resolvedAccent.copy(alpha = 0.22f) else data.badgeBackground
  val resolvedBadgeFg = if (isDark) MaterialTheme.colorScheme.onSurface else data.badgeTextColor
  val resolvedActionColor = if (isDark) MaterialTheme.colorScheme.primary else data.accentColor

  Card(
    modifier = modifier
      .defaultMinSize(minHeight = 48.dp)
      .clip(RoundedCornerShape(18.dp))
      .clickable { data.onClick() }
      .testTag(data.testTag),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (isDark) Color.Transparent else MaterialTheme.colorScheme.surface
    ),
    border = BorderStroke(
      1.dp,
      if (isDark) resolvedAccent.copy(alpha = 0.36f) else MaterialTheme.colorScheme.outlineVariant
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 1.dp else 2.dp)
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .fillMaxHeight()
        .background(Brush.linearGradient(colors = gradientColors))
        .drawBehind {
          drawCircle(
            color = data.accentColor.copy(alpha = if (isDark) 0.14f else 0.06f),
            radius = size.minDimension * 0.44f,
            center = Offset(x = size.width * 0.92f, y = size.height * 0.12f)
          )
        }
        .padding(12.dp)
    ) {
      Column(
        modifier = Modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.SpaceBetween
      ) {
        Column {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(data.accentColor),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = data.icon,
                contentDescription = data.title,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
              )
            }

            Surface(
              shape = RoundedCornerShape(20.dp),
              color = resolvedBadgeBg
            ) {
              Text(
                text = data.badge,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = resolvedBadgeFg,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Text(
            text = data.title,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )

          Spacer(modifier = Modifier.height(2.dp))

          Text(
            text = data.subtitle,
            fontSize = 11.sp,
            lineHeight = 14.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
          )
        }

        Column {
          Spacer(modifier = Modifier.height(10.dp))

          // Dynamic completion progress bar
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(4.dp)
              .clip(CircleShape)
              .background(data.accentColor.copy(alpha = 0.18f))
          ) {
            val fillWidth = data.progressFraction.coerceIn(0f, 1f)
            if (fillWidth > 0f) {
              Box(
                modifier = Modifier
                  .fillMaxWidth(fillWidth)
                  .height(4.dp)
                  .clip(CircleShape)
                  .background(data.accentColor)
              )
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = data.metaLabel,
              fontSize = 9.5.sp,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = stringResource(R.string.category_explore_action),
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = resolvedActionColor
              )
              Spacer(modifier = Modifier.width(2.dp))
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = resolvedActionColor,
                modifier = Modifier.size(12.dp)
              )
            }
          }
        }
      }
    }
  }
}
