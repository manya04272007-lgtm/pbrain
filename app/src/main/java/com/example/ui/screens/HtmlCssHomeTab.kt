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
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LaptopMac
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Web
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HtmlCssCourseTab
import com.example.model.HtmlCssInfoTopic
import com.example.model.HtmlCssLevel
import com.example.model.HtmlCssTech
import com.example.ui.viewmodel.HtmlCssCourseUiState
import com.example.ui.viewmodel.HtmlCssCourseViewModel

@Composable
fun HtmlCssHomeTab(
  viewModel: HtmlCssCourseViewModel,
  uiState: HtmlCssCourseUiState,
  onOpenTab: (HtmlCssCourseTab) -> Unit,
  modifier: Modifier = Modifier
) {
  val info = viewModel.overviewInfo
  val resumeLesson = viewModel.allLessons.find { it.id == uiState.progress.lastOpenedLessonId }
    ?: viewModel.allLessons.first()
  val remainingLessons = viewModel.remainingLessonsCount()

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("html_css_home_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Hero Banner
    item {
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF881337)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFE11D48)) {
            Text(
              text = "WHATWG HTML5 & MODERN CSS3 STUDIO",
              fontSize = 10.5.sp,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
          }
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "Master Complete Web Design",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "${viewModel.htmlLessons.size} HTML lessons + ${viewModel.cssLessons.size} CSS lessons (${viewModel.allLessons.size} total), ${viewModel.allPrograms.size} practical programs, ${viewModel.miniProjects.size} full website projects, ${viewModel.allQuizQuestions.size} quizzes, ${viewModel.allInterviewQuestions.size} interview Q&As & real isolated Live Preview Editor.",
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = Color(0xFFFFE4E6)
          )
          Spacer(modifier = Modifier.height(10.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
              text = "Completed: ${uiState.progress.completedLessonIds.size} • Remaining: $remainingLessons • Bookmarked: ${uiState.progress.bookmarkedLessonIds.size}",
              fontSize = 11.5.sp,
              color = Color(0xFFFECDD3),
              fontWeight = FontWeight.SemiBold
            )
          }
          Spacer(modifier = Modifier.height(12.dp))
          Button(
            onClick = { viewModel.resumeLastLesson() },
            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("html_css_resume_button")
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = "Resume lesson", tint = Color(0xFF9F1239), modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Continue: ${resumeLesson.topicName}",
              maxLines = 1,
              fontSize = 12.5.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF9F1239)
            )
          }
        }
      }
    }

    // Workspace Tiles
    item {
      Text(
        text = "HTML & CSS Learning Workspace",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF0F172A)
      )
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          HtmlCssHomeTile(
            title = "106 Full Lessons",
            subtitle = "47 HTML5 + 59 CSS3 Topics",
            icon = Icons.AutoMirrored.Filled.MenuBook,
            accent = Color(0xFFE11D48),
            onClick = { onOpenTab(HtmlCssCourseTab.LESSONS) },
            modifier = Modifier.weight(1f).testTag("hc_tile_lessons")
          )
          HtmlCssHomeTile(
            title = "${viewModel.allPrograms.size} Programs",
            subtitle = "Real HTML + CSS Examples",
            icon = Icons.Default.Code,
            accent = Color(0xFF9F1239),
            onClick = { onOpenTab(HtmlCssCourseTab.PROGRAMS) },
            modifier = Modifier.weight(1f).testTag("hc_tile_programs")
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          HtmlCssHomeTile(
            title = "10 Full Projects",
            subtitle = "Portfolio, College, Gallery...",
            icon = Icons.Default.RocketLaunch,
            accent = Color(0xFF059669),
            onClick = { onOpenTab(HtmlCssCourseTab.PROJECTS) },
            modifier = Modifier.weight(1f).testTag("hc_tile_projects")
          )
          HtmlCssHomeTile(
            title = "Live Browser Editor",
            subtitle = "HTML + CSS Tabs & Mobile/Tab",
            icon = Icons.Default.Web,
            accent = Color(0xFF2563EB),
            onClick = { onOpenTab(HtmlCssCourseTab.EDITOR) },
            modifier = Modifier.weight(1f).testTag("hc_tile_editor")
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          HtmlCssHomeTile(
            title = "Practice & Daily",
            subtitle = "Topic Tasks + Assignments",
            icon = Icons.Default.LaptopMac,
            accent = Color(0xFF7C3AED),
            onClick = { onOpenTab(HtmlCssCourseTab.PRACTICE) },
            modifier = Modifier.weight(1f).testTag("hc_tile_practice")
          )
          HtmlCssHomeTile(
            title = "${viewModel.allQuizQuestions.size} Quizzes",
            subtitle = "105 HTML + 105 CSS MCQs",
            icon = Icons.Default.Quiz,
            accent = Color(0xFFD97706),
            onClick = { onOpenTab(HtmlCssCourseTab.QUIZ) },
            modifier = Modifier.weight(1f).testTag("hc_tile_quiz")
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          HtmlCssHomeTile(
            title = "${viewModel.allInterviewQuestions.size} Interview Q&A",
            subtitle = "100 HTML + 100 CSS Answers",
            icon = Icons.Default.QuestionAnswer,
            accent = Color(0xFF0F172A),
            onClick = { onOpenTab(HtmlCssCourseTab.INTERVIEW) },
            modifier = Modifier.weight(1f).testTag("hc_tile_interview")
          )
          HtmlCssHomeTile(
            title = "Bookmarked Lessons",
            subtitle = "${uiState.progress.bookmarkedLessonIds.size} Saved for Quick Review",
            icon = Icons.Default.Bookmark,
            accent = Color(0xFFBE123C),
            onClick = {
              if (!uiState.bookmarkedOnly) viewModel.toggleBookmarkedFilter()
              onOpenTab(HtmlCssCourseTab.LESSONS)
            },
            modifier = Modifier.weight(1f).testTag("hc_tile_bookmarks")
          )
        }
      }
    }

    // Syllabus Roadmaps
    item {
      Text(
        text = "Structured Learning Path (Beginner -> Advanced)",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF0F172A)
      )
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        RoadmapLevelCard(
          title = "HTML5 Track (${viewModel.htmlLessons.size} Lessons)",
          subtitle = "14 Beginner • 19 Intermediate (Forms/Media/Semantic) • 14 Advanced (APIs/SVG/A11y/SEO)",
          completed = viewModel.completedLessonsCount(HtmlCssTech.HTML),
          total = viewModel.htmlLessons.size,
          accent = Color(0xFFE11D48),
          onOpenBeginner = { viewModel.openLevelFromHome(HtmlCssTech.HTML, HtmlCssLevel.BEGINNER) },
          onOpenIntermediate = { viewModel.openLevelFromHome(HtmlCssTech.HTML, HtmlCssLevel.INTERMEDIATE) },
          onOpenAdvanced = { viewModel.openLevelFromHome(HtmlCssTech.HTML, HtmlCssLevel.ADVANCED) }
        )
        RoadmapLevelCard(
          title = "CSS3 Track (${viewModel.cssLessons.size} Lessons)",
          subtitle = "19 Beginner (Selectors/Box/Units) • 22 Intermediate (Flex/Grid/Media) • 18 Advanced (Variables/Clamp/Container)",
          completed = viewModel.completedLessonsCount(HtmlCssTech.CSS),
          total = viewModel.cssLessons.size,
          accent = Color(0xFF2563EB),
          onOpenBeginner = { viewModel.openLevelFromHome(HtmlCssTech.CSS, HtmlCssLevel.BEGINNER) },
          onOpenIntermediate = { viewModel.openLevelFromHome(HtmlCssTech.CSS, HtmlCssLevel.INTERMEDIATE) },
          onOpenAdvanced = { viewModel.openLevelFromHome(HtmlCssTech.CSS, HtmlCssLevel.ADVANCED) }
        )
      }
    }

    // Section 1: Complete HTML History & Intro
    item {
      SectionTitleRow(
        icon = Icons.Default.History,
        title = "Complete HTML History & WHATWG Standard",
        color = Color(0xFF9F1239)
      )
    }
    items(info.htmlHistoryTopics, key = { it.id }) { topic ->
      InfoTopicCard(topic = topic, badgeText = "HTML HISTORY", accent = Color(0xFFE11D48))
    }
    item {
      TimelineCard(title = "HTML Evolution Timeline (HTML 1.0 to Living Standard)", entries = info.htmlVersionsTimeline, accent = Color(0xFFE11D48))
    }

    item {
      SectionTitleRow(
        icon = Icons.AutoMirrored.Filled.MenuBook,
        title = "HTML Introduction (Core Concepts)",
        color = Color(0xFF9F1239)
      )
    }
    items(info.htmlIntroTopics, key = { it.id }) { topic ->
      InfoTopicCard(topic = topic, badgeText = "HTML BASICS", accent = Color(0xFFBE123C))
    }

    // Section 2: Complete CSS History, Intro & 3 Types
    item {
      SectionTitleRow(
        icon = Icons.Default.Palette,
        title = "Complete CSS History & Håkon Wium Lie (1994)",
        color = Color(0xFF1D4ED8)
      )
    }
    items(info.cssHistoryTopics, key = { it.id }) { topic ->
      InfoTopicCard(topic = topic, badgeText = "CSS HISTORY", accent = Color(0xFF2563EB))
    }
    item {
      TimelineCard(title = "CSS Evolution Timeline (CSS1 to Modern Modules)", entries = info.cssVersionsTimeline, accent = Color(0xFF2563EB))
    }
    items(info.cssIntroTopics, key = { it.id }) { topic ->
      InfoTopicCard(topic = topic, badgeText = "CSS INTRO", accent = Color(0xFF2563EB))
    }

    item {
      SectionTitleRow(
        icon = Icons.Default.Layers,
        title = "3 Types of CSS (Inline, Internal & External)",
        color = Color(0xFF1D4ED8)
      )
    }
    items(info.cssTypes, key = { it.id }) { cssType ->
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFDBEAFE)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(cssType.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1E3A8A))
          Text(cssType.summary, fontSize = 13.sp, color = Color(0xFF334155))
          HtmlCssDarkCodeCard(label = "Example", code = cssType.codeExample, tech = HtmlCssTech.HTML)
          Text("Pros:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF059669))
          cssType.pros.forEach { Text("✓ $it", fontSize = 12.sp, color = Color(0xFF065F46)) }
          Text("Cons:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFFDC2626))
          cssType.cons.forEach { Text("• $it", fontSize = 12.sp, color = Color(0xFF991B1B)) }
          Text("When to use: ${cssType.whenToUse}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1D4ED8))
        }
      }
    }

    // Section 3: HTML vs CSS vs JavaScript
    item {
      SectionTitleRow(
        icon = Icons.AutoMirrored.Filled.CompareArrows,
        title = "HTML vs CSS vs JavaScript (How Websites Work Together)",
        color = Color(0xFF0F172A)
      )
    }
    item {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          info.webTrioComparison.forEachIndexed { idx, row ->
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Text(row.aspect, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
              Text("HTML: ${row.htmlRole}", fontSize = 12.sp, color = Color(0xFF9F1239))
              Text("CSS: ${row.cssRole}", fontSize = 12.sp, color = Color(0xFF1D4ED8))
              Text("JavaScript: ${row.jsRole}", fontSize = 12.sp, color = Color(0xFF047857))
            }
            if (idx < info.webTrioComparison.lastIndex) HorizontalDivider(color = Color(0xFFF1F5F9))
          }
        }
      }
    }
    item {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFFECDD3)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Browser Workflow: Building a Complete Website", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF881337))
          info.browserWorkflowSteps.forEach { (step, desc) ->
            Column {
              Text(step, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFFE11D48))
              Text(desc, fontSize = 12.5.sp, color = Color(0xFF334155))
            }
          }
          HorizontalDivider(color = Color(0xFFFEE2E2))
          Text("Combined Real Example", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
          HtmlCssDarkCodeCard(label = "HTML Structure", code = info.combinedTrioHtml, tech = HtmlCssTech.HTML)
          HtmlCssDarkCodeCard(label = "CSS Presentation", code = info.combinedTrioCss, tech = HtmlCssTech.CSS)
          Text(info.combinedTrioExplanation, fontSize = 12.5.sp, color = Color(0xFF475569))
          Button(
            onClick = { viewModel.openInLiveEditor("Web Trio Profile Card", info.combinedTrioHtml, info.combinedTrioCss) },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().testTag("hc_try_trio_button")
          ) {
            Text("Run Combined Example in Live Preview", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

@Composable
private fun HtmlCssHomeTile(
  title: String,
  subtitle: String,
  icon: ImageVector,
  accent: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
    modifier = modifier.clickable(onClick = onClick)
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Surface(shape = RoundedCornerShape(10.dp), color = accent.copy(alpha = 0.12f)) {
        Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.padding(8.dp).size(20.dp))
      }
      Spacer(modifier = Modifier.height(8.dp))
      Text(title, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
      Text(subtitle, fontSize = 11.5.sp, color = Color(0xFF64748B))
    }
  }
}

@Composable
private fun RoadmapLevelCard(
  title: String,
  subtitle: String,
  completed: Int,
  total: Int,
  accent: Color,
  onOpenBeginner: () -> Unit,
  onOpenIntermediate: () -> Unit,
  onOpenAdvanced: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = Color(0xFF0F172A))
        Text("$completed / $total Done", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = accent)
      }
      Text(subtitle, fontSize = 12.sp, color = Color(0xFF475569))
      LinearProgressIndicator(
        progress = { if (total == 0) 0f else (completed.toFloat() / total).coerceIn(0f, 1f) },
        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
        color = accent,
        trackColor = Color(0xFFE2E8F0)
      )
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onOpenBeginner, modifier = Modifier.weight(1f), contentPadding = PaddingValues(6.dp)) {
          Text("Beginner", fontSize = 11.5.sp)
        }
        OutlinedButton(onClick = onOpenIntermediate, modifier = Modifier.weight(1f), contentPadding = PaddingValues(6.dp)) {
          Text("Intermediate", fontSize = 11.5.sp)
        }
        OutlinedButton(onClick = onOpenAdvanced, modifier = Modifier.weight(1f), contentPadding = PaddingValues(6.dp)) {
          Text("Advanced", fontSize = 11.5.sp)
        }
      }
    }
  }
}

@Composable
private fun SectionTitleRow(icon: ImageVector, title: String, color: Color) {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
  }
}

@Composable
private fun InfoTopicCard(topic: HtmlCssInfoTopic, badgeText: String, accent: Color) {
  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Surface(shape = RoundedCornerShape(6.dp), color = accent.copy(alpha = 0.12f)) {
        Text(badgeText, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = accent, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
      }
      Text(topic.title, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = Color(0xFF0F172A))
      Text(topic.summary, fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF334155))
      topic.bulletPoints.forEach { bullet ->
        Text("• $bullet", fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF475569))
      }
    }
  }
}

@Composable
private fun TimelineCard(
  title: String,
  entries: List<com.example.model.HtmlCssVersionEntry>,
  accent: Color
) {
  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Text(title, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = Color(0xFF0F172A))
      entries.forEachIndexed { idx, v ->
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text("${v.version} (${v.year})", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = accent)
            Text(v.steward, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF64748B))
          }
          Text(v.summary, fontSize = 12.5.sp, color = Color(0xFF334155))
        }
        if (idx < entries.lastIndex) HorizontalDivider(color = Color(0xFFF1F5F9))
      }
    }
  }
}
