package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.LaptopMac
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AiCourseTab
import com.example.model.AiLevel
import com.example.model.AiModule
import com.example.ui.components.CourseDashboardHeroCard
import com.example.ui.components.CourseHeroMetric
import com.example.ui.components.CourseWorkspaceFeature
import com.example.ui.components.CourseWorkspaceGrid
import com.example.ui.components.CourseWorkspaceSectionHeader
import com.example.ui.components.PbrainSearchBar
import com.example.ui.viewmodel.AiCourseUiState
import com.example.ui.viewmodel.AiCourseViewModel

@Composable
fun AiHomeTab(
  viewModel: AiCourseViewModel,
  uiState: AiCourseUiState,
  onOpenTab: (AiCourseTab) -> Unit,
  modifier: Modifier = Modifier
) {
  val info = viewModel.overviewInfo
  val resumeLesson = viewModel.allLessons.find { it.id == uiState.progress.lastOpenedLessonId }
    ?: viewModel.allLessons.first()
  val moduleQuery = uiState.homeModuleSearchQuery.trim().lowercase()
  val filteredModules = remember(moduleQuery) {
    if (moduleQuery.isEmpty()) AiModule.entries
    else AiModule.entries.filter { mod ->
      mod.title.lowercase().contains(moduleQuery) ||
        mod.description.lowercase().contains(moduleQuery) ||
        mod.number.toString() == moduleQuery
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp)
      .testTag("ai_home_list"),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Hero Banner + Continue Last Lesson CTA
    CourseDashboardHeroCard(
      kicker = "COMPLETE ARTIFICIAL INTELLIGENCE • ${AiModule.entries.size} MODULES",
      title = "Master Artificial Intelligence",
      description = "${viewModel.allLessons.size} comprehensive lessons across ${AiModule.entries.size} modules, ${viewModel.allPrograms.size} Python AI programs, ${viewModel.practicalProjects.size} college-level projects, live-graded coding practice, ${viewModel.allQuizQuestions.size} quizzes & ${viewModel.allInterviewQuestions.size} interview Q&As.",
      badgeText = "AI",
      metrics = listOf(
        CourseHeroMetric("${viewModel.allLessons.size} Topics"),
        CourseHeroMetric("${viewModel.allPrograms.size} Programs"),
        CourseHeroMetric("${viewModel.practicalProjects.size} Projects"),
        CourseHeroMetric("${viewModel.allQuizQuestions.size} Quizzes")
      ),
      ctaLabel = "Continue #${resumeLesson.number}: ${resumeLesson.topicName}",
      ctaTestTag = "ai_resume_lesson_button",
      onCtaClick = { viewModel.resumeLastLesson() }
    )

    // Bookmarked Topics Shortcut
    Card(
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
      border = BorderStroke(1.dp, Color(0xFFFDE68A)),
      modifier = Modifier
        .fillMaxWidth()
        .clickable { viewModel.openBookmarkedLessons() }
        .testTag("ai_home_bookmarks_shortcut")
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          Icon(
            imageVector = Icons.Default.Bookmark,
            contentDescription = "Bookmarked topics",
            tint = Color(0xFFD97706),
            modifier = Modifier.size(20.dp)
          )
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = "Saved & Bookmarked AI Topics",
              fontWeight = FontWeight.Bold,
              fontSize = 13.5.sp,
              color = Color(0xFF78350F)
            )
            Text(
              text = "${uiState.progress.bookmarkedLessonIds.size} saved topics ready for quick revision",
              fontSize = 12.sp,
              color = Color(0xFF92400E)
            )
          }
        }
        Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFD97706)) {
          Text(
            text = "Open",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
          )
        }
      }
    }

    // Workspace Quick Tiles
    CourseWorkspaceSectionHeader(
      title = "AI Learning Workspace",
      subtitle = "Explore topics, Python programs, AI projects, grader, quizzes & career prep"
    )

    CourseWorkspaceGrid(
      features = listOf(
        CourseWorkspaceFeature(
          title = "${viewModel.allLessons.size} AI Topics",
          subtitle = "${AiModule.entries.size} Modules • Zero to Advanced",
          icon = Icons.AutoMirrored.Filled.MenuBook,
          accent = Color(0xFFD97706),
          testTag = "ai_home_tile_lessons",
          onClick = { onOpenTab(AiCourseTab.LESSONS) }
        ),
        CourseWorkspaceFeature(
          title = "${viewModel.allPrograms.size} Python Programs",
          subtitle = "Search, ML, DL, RAG & Vision",
          icon = Icons.Default.Code,
          accent = Color(0xFF4F46E5),
          testTag = "ai_home_tile_programs",
          onClick = { onOpenTab(AiCourseTab.PROGRAMS) }
        ),
        CourseWorkspaceFeature(
          title = "${viewModel.practicalProjects.size} AI Projects",
          subtitle = "Chatbot, RAG, Vision & Agents",
          icon = Icons.Default.RocketLaunch,
          accent = Color(0xFF059669),
          testTag = "ai_home_tile_projects",
          onClick = { onOpenTab(AiCourseTab.PROJECTS) }
        ),
        CourseWorkspaceFeature(
          title = "AI Coding Practice",
          subtitle = "${viewModel.practiceProblems.size} Problems + Live Grader",
          icon = Icons.Default.LaptopMac,
          accent = Color(0xFF7C3AED),
          testTag = "ai_home_tile_practice",
          onClick = { onOpenTab(AiCourseTab.PRACTICE) }
        ),
        CourseWorkspaceFeature(
          title = "AI Quizzes (${viewModel.allQuizQuestions.size} Qs)",
          subtitle = "Beginner, Int. & Advanced",
          icon = Icons.Default.Quiz,
          accent = Color(0xFFE11D48),
          testTag = "ai_home_tile_quiz",
          onClick = { onOpenTab(AiCourseTab.QUIZ) }
        ),
        CourseWorkspaceFeature(
          title = "${viewModel.allInterviewQuestions.size} Interview & Career",
          subtitle = "Q&As, Roles, Skills & Roadmap",
          icon = Icons.Default.QuestionAnswer,
          accent = Color(0xFF0284C7),
          testTag = "ai_home_tile_interview",
          onClick = { onOpenTab(AiCourseTab.INTERVIEW) }
        )
      ),
      wideTrailingFeature = CourseWorkspaceFeature(
        title = "Python AI Compiler Studio",
        subtitle = "Syntax highlighting, line numbers, custom stdin & Judge0 Python execution",
        icon = Icons.Default.Terminal,
        accent = Color(0xFF0F172A),
        testTag = "ai_home_tile_compiler",
        onClick = { onOpenTab(AiCourseTab.COMPILER) }
      )
    )

    // Difficulty Level Cards
    Text(
      text = "AI Syllabus by Level",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = Color(0xFF0F172A)
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      AiLevelProgressCard(
        level = AiLevel.BEGINNER,
        description = "Modules 1–4: AI Fundamentals, Types & Agents, Math for AI, and Python Foundations",
        completed = viewModel.completedLessonsCountForLevel(AiLevel.BEGINNER),
        total = viewModel.totalLessonsForLevel(AiLevel.BEGINNER),
        accent = Color(0xFF2563EB),
        onClick = { viewModel.openLevelFromHome(AiLevel.BEGINNER) }
      )
      AiLevelProgressCard(
        level = AiLevel.INTERMEDIATE,
        description = "Modules 5–8: AI Libraries & Tools, ML Core, Deep Learning, and NLP Pipelines",
        completed = viewModel.completedLessonsCountForLevel(AiLevel.INTERMEDIATE),
        total = viewModel.totalLessonsForLevel(AiLevel.INTERMEDIATE),
        accent = Color(0xFF059669),
        onClick = { viewModel.openLevelFromHome(AiLevel.INTERMEDIATE) }
      )
      AiLevelProgressCard(
        level = AiLevel.ADVANCED,
        description = "Modules 9–15: Generative AI, Vision, Robotics, AI Ethics, Advanced AI, Projects & Career",
        completed = viewModel.completedLessonsCountForLevel(AiLevel.ADVANCED),
        total = viewModel.totalLessonsForLevel(AiLevel.ADVANCED),
        accent = Color(0xFFD97706),
        onClick = { viewModel.openLevelFromHome(AiLevel.ADVANCED) }
      )
    }

    // Searchable 15-Module Curriculum Index
    Text(
      text = "All 15 Course Modules (Topics 1–222)",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = Color(0xFF0F172A),
      modifier = Modifier.testTag("ai_modules_section_header")
    )

    PbrainSearchBar(
      query = uiState.homeModuleSearchQuery,
      onQueryChange = { viewModel.onHomeModuleSearchChanged(it) },
      placeholderText = "Filter 15 AI modules (e.g. Generative AI, Robotics, NLP)...",
      modifier = Modifier.testTag("ai_home_module_search")
    )

    filteredModules.forEach { mod ->
      val done = viewModel.completedLessonsCountForModule(mod)
      val total = viewModel.totalLessonsForModule(mod)
      val fraction = if (total > 0) (done.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier
          .fillMaxWidth()
          .clickable { viewModel.openModuleFromHome(mod) }
          .testTag("ai_home_module_${mod.number}")
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Module ${mod.number}: ${mod.title}",
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp,
              color = Color(0xFF0F172A),
              modifier = Modifier.weight(1f)
            )
            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFFEF3C7)) {
              Text(
                text = "$done / $total Topics",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFB45309),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
              )
            }
          }
          Text(text = mod.description, fontSize = 12.sp, color = Color(0xFF64748B), lineHeight = 16.sp)
          LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(4.dp)),
            color = Color(0xFFD97706),
            trackColor = Color(0xFFE2E8F0)
          )
        }
      }
    }

    // Complete AI Overview
    AiHomeOverviewSections(info = info)

    Spacer(modifier = Modifier.height(18.dp))
  }
}

@Composable
private fun AiHomeActionTile(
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
      Box(
        modifier = Modifier
          .size(34.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(accent.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(19.dp))
      }
      Spacer(modifier = Modifier.height(8.dp))
      Text(text = title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A), maxLines = 1)
      Text(text = subtitle, fontSize = 11.5.sp, color = Color(0xFF64748B), lineHeight = 15.sp)
    }
  }
}

@Composable
private fun AiLevelProgressCard(
  level: AiLevel,
  description: String,
  completed: Int,
  total: Int,
  accent: Color,
  onClick: () -> Unit
) {
  val fraction = if (total > 0) (completed.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .testTag("ai_home_level_${level.name.lowercase()}")
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(text = "${level.label} Level", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF0F172A))
        Surface(shape = RoundedCornerShape(8.dp), color = accent.copy(alpha = 0.12f)) {
          Text(
            text = "$completed / $total Topics",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = accent,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
          )
        }
      }
      Spacer(modifier = Modifier.height(4.dp))
      Text(text = description, fontSize = 12.5.sp, color = Color(0xFF64748B))
      Spacer(modifier = Modifier.height(8.dp))
      LinearProgressIndicator(
        progress = { fraction },
        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
        color = accent,
        trackColor = Color(0xFFE2E8F0)
      )
    }
  }
}
