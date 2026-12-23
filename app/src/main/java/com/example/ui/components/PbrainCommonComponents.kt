package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.Dataset
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CompilerLanguage
import com.example.model.HomeTopicItem
import com.example.model.Screen
import com.example.model.TopicCategory
import com.example.ui.theme.PbrainAmberAccent
import com.example.ui.theme.pbrainAdaptiveAccent
import com.example.ui.theme.pbrainSuccessAccent

@Composable
fun getCategoryIcon(category: TopicCategory): ImageVector {
  return when (category) {
    TopicCategory.PROGRAMMING_LANGUAGES -> Icons.Default.Code
    TopicCategory.LINUX -> Icons.Default.Terminal
    TopicCategory.R_PROGRAMMING -> Icons.Default.DataObject
    TopicCategory.DATA_SCIENCE -> Icons.Default.Dataset
    TopicCategory.MACHINE_LEARNING -> Icons.Default.TrendingUp
    TopicCategory.ARTIFICIAL_INTELLIGENCE -> Icons.Default.Psychology
    TopicCategory.DSA -> Icons.Default.AccountTree
    TopicCategory.CODING_PRACTICE -> Icons.Default.Code
    TopicCategory.QUIZ -> Icons.Default.Quiz
    TopicCategory.CAMPUS_INTERVIEW_PREP -> Icons.Default.Work
    TopicCategory.STUDENT_PROFILE -> Icons.Default.Person
  }
}

enum class PbrainBottomTab {
  HOME,
  LEARN,
  PRACTICE,
  PROGRESS,
  PROFILE
}

fun activeBottomTabFor(screen: Screen): PbrainBottomTab = when (screen) {
  is Screen.Home -> PbrainBottomTab.HOME
  is Screen.Learn,
  is Screen.TopicDetail,
  is Screen.CCourse,
  is Screen.CppCourse,
  is Screen.PythonCourse,
  is Screen.JavaCourse,
  is Screen.HtmlCssCourse,
  is Screen.RCourse,
  is Screen.DataScienceCourse,
  is Screen.MachineLearningCourse,
  is Screen.AiCourse,
  is Screen.LinuxCourse,
  is Screen.CyberSecurityCourse,
  is Screen.DsaCourse,
  is Screen.LearningRoadmap,
  is Screen.InterviewPrep -> PbrainBottomTab.LEARN
  is Screen.CodingPractice,
  is Screen.BugHunter,
  is Screen.OutputMaster,
  is Screen.Quiz,
  is Screen.QuizZone,
  is Screen.TechnicalMcqBank,
  is Screen.LinuxTerminal,
  is Screen.CodePlayground,
  is Screen.MindFresh,
  is Screen.AiStudio -> PbrainBottomTab.PRACTICE
  is Screen.Progress -> PbrainBottomTab.PROGRESS
  is Screen.Profile,
  is Screen.StorageBackup -> PbrainBottomTab.PROFILE
}

@Composable
fun PbrainBottomBar(
  currentScreen: Screen,
  onNavigate: (Screen) -> Unit,
  modifier: Modifier = Modifier
) {
  val activeBlue = MaterialTheme.colorScheme.primary
  val inactiveGray = MaterialTheme.colorScheme.onSurfaceVariant
  val activeTab = activeBottomTabFor(currentScreen)

  Surface(
    modifier = modifier.fillMaxWidth(),
    color = MaterialTheme.colorScheme.surface,
    shadowElevation = 6.dp
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .windowInsetsPadding(WindowInsets.navigationBars)
        .testTag("pbrain_bottom_navigation")
    ) {
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(60.dp)
          .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
      ) {
        val isHomeSelected = activeTab == PbrainBottomTab.HOME
        BottomNavTabItem(
          label = "Home",
          icon = if (isHomeSelected) Icons.Filled.Home else Icons.Outlined.Home,
          selected = isHomeSelected,
          activeColor = activeBlue,
          inactiveColor = inactiveGray,
          onClick = { onNavigate(Screen.Home) },
          modifier = Modifier.weight(1f).testTag("nav_home")
        )
        val isLearnSelected = activeTab == PbrainBottomTab.LEARN
        BottomNavTabItem(
          label = "Learn",
          icon = if (isLearnSelected) {
            Icons.AutoMirrored.Filled.MenuBook
          } else {
            Icons.AutoMirrored.Outlined.MenuBook
          },
          selected = isLearnSelected,
          activeColor = activeBlue,
          inactiveColor = inactiveGray,
          onClick = { onNavigate(Screen.Learn) },
          modifier = Modifier.weight(1f).testTag("nav_learn")
        )
        val isPracticeSelected = activeTab == PbrainBottomTab.PRACTICE
        BottomNavTabItem(
          label = "Practice",
          icon = if (isPracticeSelected) Icons.Filled.Code else Icons.Outlined.Code,
          selected = isPracticeSelected,
          activeColor = activeBlue,
          inactiveColor = inactiveGray,
          onClick = { onNavigate(Screen.CodingPractice()) },
          modifier = Modifier.weight(1f).testTag("nav_practice")
        )
        val isProgressSelected = activeTab == PbrainBottomTab.PROGRESS
        BottomNavTabItem(
          label = "Progress",
          icon = if (isProgressSelected) Icons.Filled.BarChart else Icons.Outlined.BarChart,
          selected = isProgressSelected,
          activeColor = activeBlue,
          inactiveColor = inactiveGray,
          onClick = { onNavigate(Screen.Progress) },
          modifier = Modifier.weight(1f).testTag("nav_progress")
        )
        val isProfileSelected = activeTab == PbrainBottomTab.PROFILE
        BottomNavTabItem(
          label = "Profile",
          icon = if (isProfileSelected) Icons.Filled.Person else Icons.Outlined.Person,
          selected = isProfileSelected,
          activeColor = activeBlue,
          inactiveColor = inactiveGray,
          onClick = { onNavigate(Screen.Profile) },
          modifier = Modifier.weight(1f).testTag("nav_profile")
        )
      }
    }
  }
}

@Composable
private fun BottomNavTabItem(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  activeColor: Color,
  inactiveColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val tint = if (selected) activeColor else inactiveColor
  Column(
    modifier = modifier
      .fillMaxHeight()
      .defaultMinSize(minHeight = 48.dp)
      .clip(RoundedCornerShape(10.dp))
      .semantics {
        role = Role.Tab
        this.selected = selected
      }
      .clickable(onClick = onClick)
      .padding(vertical = 6.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = tint,
      modifier = Modifier.size(22.dp)
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = label,
      fontSize = 11.sp,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      color = tint,
      maxLines = 1,
      softWrap = false,
      overflow = TextOverflow.Ellipsis
    )
    if (selected) {
      Spacer(modifier = Modifier.height(2.dp))
      Box(
        modifier = Modifier
          .width(24.dp)
          .height(2.5.dp)
          .clip(RoundedCornerShape(2.dp))
          .background(activeColor)
      )
    }
  }
}

@Composable
fun PbrainSearchBar(
  query: String,
  onQueryChange: (String) -> Unit,
  modifier: Modifier = Modifier,
  placeholderText: String = "Search languages, concepts & problems...",
  onMicClick: (() -> Unit)? = null,
  onFilterClick: (() -> Unit)? = null
) {
  Surface(
    modifier = modifier
      .fillMaxWidth()
      .height(48.dp),
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    shadowElevation = 2.dp
  ) {
    Row(
      modifier = Modifier
        .fillMaxSize()
        .padding(start = 14.dp, end = 6.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(
        imageVector = Icons.Default.Search,
        contentDescription = "Search Icon",
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp)
      )
      Spacer(modifier = Modifier.width(10.dp))
      Box(
        modifier = Modifier.weight(1f),
        contentAlignment = Alignment.CenterStart
      ) {
        if (query.isEmpty()) {
          Text(
            text = placeholderText,
            fontSize = 13.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
        BasicTextField(
          value = query,
          onValueChange = onQueryChange,
          singleLine = true,
          textStyle = TextStyle(
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface
          ),
          cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("pbrain_search_input")
        )
      }
      if (query.isNotEmpty()) {
        IconButton(
          onClick = { onQueryChange("") },
          modifier = Modifier
            .size(36.dp)
            .testTag("clear_search_button")
        ) {
          Icon(
            imageVector = Icons.Default.Clear,
            contentDescription = "Clear search",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
          )
        }
      } else {
        if (onMicClick != null) {
          IconButton(
            onClick = onMicClick,
            modifier = Modifier
              .size(38.dp)
              .testTag("pbrain_search_mic_button")
          ) {
            Icon(
              imageVector = Icons.Default.Mic,
              contentDescription = "Transcribe voice note with Gemini",
              tint = MaterialTheme.colorScheme.tertiary,
              modifier = Modifier.size(19.dp)
            )
          }
        }
        if (onFilterClick != null) {
          Box(
            modifier = Modifier
              .width(1.dp)
              .height(20.dp)
              .background(MaterialTheme.colorScheme.outlineVariant)
          )
          IconButton(
            onClick = onFilterClick,
            modifier = Modifier
              .size(38.dp)
              .testTag("home_search_filter_button")
          ) {
            Icon(
              imageVector = Icons.Default.Tune,
              contentDescription = "Browse Tracks",
              tint = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.size(19.dp)
            )
          }
        }
      }
    }
  }
}

@Composable
fun TopicCard(
  topic: HomeTopicItem,
  isCompleted: Boolean,
  isBookmarked: Boolean,
  onTopicClick: () -> Unit,
  onBookmarkClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val resolvedAccent = pbrainAdaptiveAccent(topic.accentColor)
  val completedColor = pbrainSuccessAccent()
  Card(
    modifier = modifier
      .fillMaxWidth()
      .clickable { onTopicClick() }
      .testTag("topic_card_${topic.id}"),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.Top
    ) {
      if (topic.id.startsWith("lang_") || topic.id == "cyber_security") {
        LanguageEmblem(topicId = topic.id)
      } else {
        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(resolvedAccent.copy(alpha = 0.16f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = getCategoryIcon(topic.category),
            contentDescription = topic.title,
            tint = resolvedAccent,
            modifier = Modifier.size(26.dp)
          )
        }
      }

      Spacer(modifier = Modifier.width(14.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = topic.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          IconButton(
            onClick = onBookmarkClick,
            modifier = Modifier
              .size(32.dp)
              .testTag("bookmark_${topic.id}")
          ) {
            Icon(
              imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
              contentDescription = if (isBookmarked) "Bookmarked" else "Bookmark",
              tint = if (isBookmarked) PbrainAmberAccent else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(20.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
          text = topic.subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = resolvedAccent.copy(alpha = 0.16f)
          ) {
            Text(
              text = topic.tag,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.SemiBold,
              color = resolvedAccent,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
          }

          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
          ) {
            Text(
              text = "${topic.totalLessons} Lessons",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
          }

          if (isCompleted) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(start = 4.dp)
            ) {
              Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Completed",
                tint = completedColor,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(3.dp))
              Text(
                text = "Completed",
                style = MaterialTheme.typography.labelSmall,
                color = completedColor,
                fontWeight = FontWeight.Bold
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun CodeSnippetView(
  code: String,
  modifier: Modifier = Modifier,
  language: CompilerLanguage? = null
) {
  val styledText = remember(code, language) {
    if (language != null) highlightSyntax(code, language) else null
  }
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    color = Color(0xFF1E1E2E)
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFFF5F56)))
          Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFFFBD2E)))
          Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFF27C93F)))
        }
        Text(
          text = if (language != null) "${language.name} Preview" else "Code Preview",
          style = MaterialTheme.typography.labelSmall,
          color = Color(0xFF8888AA)
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
      if (styledText != null) {
        Text(
          text = styledText,
          fontFamily = FontFamily.Monospace,
          fontSize = 12.5.sp,
          lineHeight = 18.sp
        )
      } else {
        Text(
          text = code,
          fontFamily = FontFamily.Monospace,
          fontSize = 12.5.sp,
          lineHeight = 18.sp,
          color = Color(0xFFE2E8F0)
        )
      }
    }
  }
}
