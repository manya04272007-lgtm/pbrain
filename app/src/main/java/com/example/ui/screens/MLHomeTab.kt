package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LaptopMac
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MLCourseTab
import com.example.model.MLLevel
import com.example.model.MLModule
import com.example.ui.components.CourseDashboardHeroCard
import com.example.ui.components.CourseHeroMetric
import com.example.ui.components.CourseWorkspaceFeature
import com.example.ui.components.CourseWorkspaceGrid
import com.example.ui.components.CourseWorkspaceSectionHeader
import com.example.ui.viewmodel.MLCourseUiState
import com.example.ui.viewmodel.MLCourseViewModel

@Composable
fun MLHomeTab(
  viewModel: MLCourseViewModel,
  uiState: MLCourseUiState,
  onOpenTab: (MLCourseTab) -> Unit,
  modifier: Modifier = Modifier
) {
  val info = viewModel.historyInfo
  val resumeLesson = viewModel.allLessons.find { it.id == uiState.progress.lastOpenedLessonId }
    ?: viewModel.allLessons.first()

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("ml_home_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Hero Banner + Continue Last Lesson CTA
    item {
      CourseDashboardHeroCard(
        kicker = "COMPLETE MACHINE LEARNING • ${MLModule.entries.size} MODULES",
        title = "Master Machine Learning",
        description = "${viewModel.allLessons.size} comprehensive lessons across ${MLModule.entries.size} modules, ${viewModel.allPrograms.size} Python ML programs, ${viewModel.practicalProjects.size} end-to-end projects, live-graded practice problems, ${viewModel.allQuizQuestions.size} quizzes & ${viewModel.allInterviewQuestions.size} interview Q&As.",
        badgeText = "ML",
        metrics = listOf(
          CourseHeroMetric("${viewModel.allLessons.size} Lessons"),
          CourseHeroMetric("${viewModel.allPrograms.size} Programs"),
          CourseHeroMetric("${viewModel.practicalProjects.size} Projects"),
          CourseHeroMetric("${viewModel.allQuizQuestions.size} Quizzes")
        ),
        ctaLabel = "Continue #${resumeLesson.number}: ${resumeLesson.topicName}",
        ctaTestTag = "ml_resume_lesson_button",
        onCtaClick = { viewModel.resumeLastLesson() }
      )
    }

    // Quick Hub Navigation Tiles
    item {
      CourseWorkspaceSectionHeader(
        title = "ML Learning Workspace",
        subtitle = "Open lessons, Python ML programs, projects, grader, quizzes & compiler"
      )
    }

    item {
      CourseWorkspaceGrid(
        features = listOf(
          CourseWorkspaceFeature(
            title = "${viewModel.allLessons.size} ML Lessons",
            subtitle = "${MLModule.entries.size} Modules • Beginner to Adv.",
            icon = Icons.AutoMirrored.Filled.MenuBook,
            accent = Color(0xFFE11D48),
            testTag = "ml_home_tile_lessons",
            onClick = { onOpenTab(MLCourseTab.LESSONS) }
          ),
          CourseWorkspaceFeature(
            title = "${viewModel.allPrograms.size} Python Programs",
            subtitle = "Math, Scaling, ML Algorithms",
            icon = Icons.Default.Code,
            accent = Color(0xFF2563EB),
            testTag = "ml_home_tile_programs",
            onClick = { onOpenTab(MLCourseTab.PROGRAMS) }
          ),
          CourseWorkspaceFeature(
            title = "${viewModel.practicalProjects.size} Practical Projects",
            subtitle = "House Price, Spam, Churn...",
            icon = Icons.Default.RocketLaunch,
            accent = Color(0xFF059669),
            testTag = "ml_home_tile_projects",
            onClick = { onOpenTab(MLCourseTab.PROJECTS) }
          ),
          CourseWorkspaceFeature(
            title = "ML Coding Practice",
            subtitle = "${viewModel.practiceProblems.size} Problems + Python Grader",
            icon = Icons.Default.LaptopMac,
            accent = Color(0xFF7C3AED),
            testTag = "ml_home_tile_practice",
            onClick = { onOpenTab(MLCourseTab.PRACTICE) }
          ),
          CourseWorkspaceFeature(
            title = "ML Quizzes (${viewModel.allQuizQuestions.size} Qs)",
            subtitle = "Beginner, Int. & Advanced",
            icon = Icons.Default.Quiz,
            accent = Color(0xFFD97706),
            testTag = "ml_home_tile_quiz",
            onClick = { onOpenTab(MLCourseTab.QUIZ) }
          ),
          CourseWorkspaceFeature(
            title = "${viewModel.allInterviewQuestions.size} Interview Q&A",
            subtitle = "${(viewModel.interviewCategories.size - 1).coerceAtLeast(0)} Key ML Interview Areas",
            icon = Icons.Default.QuestionAnswer,
            accent = Color(0xFF0284C7),
            testTag = "ml_home_tile_interview",
            onClick = { onOpenTab(MLCourseTab.INTERVIEW) }
          )
        ),
        wideTrailingFeature = CourseWorkspaceFeature(
          title = "Python ML Compiler Studio",
          subtitle = "Syntax highlighting, line numbers, custom stdin & Judge0 Python execution",
          icon = Icons.Default.Terminal,
          accent = Color(0xFF0F172A),
          testTag = "ml_home_tile_compiler",
          onClick = { onOpenTab(MLCourseTab.COMPILER) }
        )
      )
    }

    // Difficulty Level Roadmap
    item {
      Text(
        text = "ML Syllabus by Level",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF0F172A)
      )
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MLLevelProgressCard(
          level = MLLevel.BEGINNER,
          description = "Modules 1–4: ML Fundamentals, Learning Types, Math & Stats, and Python Essentials",
          completed = viewModel.completedLessonsCountForLevel(MLLevel.BEGINNER),
          total = viewModel.totalLessonsForLevel(MLLevel.BEGINNER),
          accent = Color(0xFF2563EB),
          onClick = { viewModel.openLevelFromHome(MLLevel.BEGINNER) }
        )
        MLLevelProgressCard(
          level = MLLevel.INTERMEDIATE,
          description = "Modules 5–8: ML Libraries, Preprocessing, Supervised & Unsupervised Algorithms",
          completed = viewModel.completedLessonsCountForLevel(MLLevel.INTERMEDIATE),
          total = viewModel.totalLessonsForLevel(MLLevel.INTERMEDIATE),
          accent = Color(0xFF059669),
          onClick = { viewModel.openLevelFromHome(MLLevel.INTERMEDIATE) }
        )
        MLLevelProgressCard(
          level = MLLevel.ADVANCED,
          description = "Modules 9–11: Evaluation Metrics, Cross-Validation, Ensembles, Deep Learning & 10 Projects",
          completed = viewModel.completedLessonsCountForLevel(MLLevel.ADVANCED),
          total = viewModel.totalLessonsForLevel(MLLevel.ADVANCED),
          accent = Color(0xFFE11D48),
          onClick = { viewModel.openLevelFromHome(MLLevel.ADVANCED) }
        )
      }
    }

    // 11-Module Complete Curriculum Index
    item {
      Text(
        text = "All ${MLModule.entries.size} Course Modules (Topics 1–${viewModel.allLessons.size})",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF0F172A),
        modifier = Modifier.testTag("ml_modules_section_header")
      )
    }

    items(MLModule.entries, key = { it.name }) { mod ->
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
          .testTag("ml_home_module_${mod.number}")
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
            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFFFE4E6)) {
              Text(
                text = "$done / $total Topics",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF9F1239),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
              )
            }
          }
          LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(4.dp)),
            color = Color(0xFFE11D48),
            trackColor = Color(0xFFE2E8F0)
          )
        }
      }
    }

    // Complete Introduction to Machine Learning
    item {
      Text(
        text = "Complete Overview of Machine Learning",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF0F172A),
        modifier = Modifier.testTag("ml_intro_section_header")
      )
    }

    items(info.introTopics, key = { it.id }) { topic ->
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth().testTag("ml_intro_card_${topic.number}")
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFFFE4E6)) {
              Text(
                text = "#${topic.number}",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF9F1239),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = topic.title,
              fontWeight = FontWeight.Bold,
              fontSize = 14.5.sp,
              color = Color(0xFF0F172A)
            )
          }
          Text(text = topic.summary, fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF334155))
          topic.keyPoints.forEach { MLBulletPoint(text = it) }
        }
      }
    }

    // AI vs ML vs Deep Learning Comparison
    item {
      MLSectionCard(
        title = "Relationship: AI vs Machine Learning vs Deep Learning",
        icon = Icons.Default.CompareArrows,
        accent = Color(0xFF7C3AED)
      ) {
        info.aiMlDlComparison.forEachIndexed { idx, row ->
          if (idx > 0) HorizontalDivider(color = Color(0xFFF1F5F9), modifier = Modifier.padding(vertical = 6.dp))
          Text(text = row.aspect, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
          Spacer(modifier = Modifier.height(2.dp))
          Text(text = "AI: ${row.artificialIntelligence}", fontSize = 12.sp, color = Color(0xFF475569))
          Text(text = "ML: ${row.machineLearning}", fontSize = 12.sp, color = Color(0xFF9F1239), fontWeight = FontWeight.SemiBold)
          Text(text = "DL: ${row.deepLearning}", fontSize = 12.sp, color = Color(0xFF1E40AF))
        }
      }
    }

    // Evolution Timeline
    item {
      MLSectionCard(
        title = "Machine Learning History & Milestones",
        icon = Icons.Default.History,
        accent = Color(0xFF2563EB)
      ) {
        info.evolutionTimeline.forEach { ver ->
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFFFF1F2),
            border = BorderStroke(1.dp, Color(0xFFFECDD3)),
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(text = ver.milestoneName, fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = Color(0xFF9F1239))
                Text(text = ver.year, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFE11D48))
              }
              Text(text = ver.pioneers, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color(0xFF475569))
              Spacer(modifier = Modifier.height(3.dp))
              Text(text = ver.summary, fontSize = 12.5.sp, color = Color(0xFF334155))
              Spacer(modifier = Modifier.height(4.dp))
              ver.highlights.forEach { MLBulletPoint(text = it) }
            }
          }
        }
      }
    }

    // Key Features
    item {
      MLSectionCard(
        title = "Key Characteristics of Machine Learning",
        icon = Icons.Default.CheckCircle,
        accent = Color(0xFF059669)
      ) {
        info.features.forEach { (title, desc) ->
          Column(modifier = Modifier.padding(vertical = 4.dp)) {
            Text(text = "• $title", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
            Text(text = desc, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF475569), modifier = Modifier.padding(start = 10.dp))
          }
        }
      }
    }

    // Advantages & Disadvantages
    item {
      MLSectionCard(
        title = "Advantages & Disadvantages of ML",
        icon = Icons.Default.Quiz,
        accent = Color(0xFFD97706)
      ) {
        Text(text = "Advantages", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF065F46))
        Spacer(modifier = Modifier.height(4.dp))
        info.advantages.forEach { MLBulletPoint(text = it) }
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "Disadvantages", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF991B1B))
        Spacer(modifier = Modifier.height(4.dp))
        info.disadvantages.forEach { MLBulletPoint(text = it) }
      }
    }

    // Applications & Why Learn ML
    item {
      MLSectionCard(
        title = "Real-World Applications & Why Learn ML",
        icon = Icons.Default.School,
        accent = Color(0xFFE11D48)
      ) {
        info.applications.forEach { (domain, examples) ->
          Column(modifier = Modifier.padding(vertical = 3.dp)) {
            Text(text = domain, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
            Text(text = examples, fontSize = 12.5.sp, color = Color(0xFF475569))
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Why Learn Machine Learning?", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
        info.whyLearnMl.forEach { MLBulletPoint(text = it) }
      }
    }

    // Python & Environment Setup
    item {
      MLSectionCard(
        title = "Python & ML Environment Setup",
        icon = Icons.Default.Build,
        accent = Color(0xFF0F172A)
      ) {
        info.pythonAndEnvSetup.forEach { (heading, detail) ->
          Column(modifier = Modifier.padding(vertical = 4.dp)) {
            Text(text = heading, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF9F1239))
            Text(text = detail, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF334155))
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(18.dp)) }
  }
}

@Composable
private fun MLHomeActionTile(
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
private fun MLLevelProgressCard(
  level: MLLevel,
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
      .testTag("ml_home_level_${level.name.lowercase()}")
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
            text = "$completed / $total Lessons",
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

@Composable
private fun MLSectionCard(
  title: String,
  icon: ImageVector,
  accent: Color,
  content: @Composable () -> Unit
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = title, fontWeight = FontWeight.Bold, fontSize = 15.5.sp, color = Color(0xFF0F172A))
      }
      Spacer(modifier = Modifier.height(10.dp))
      content()
    }
  }
}

@Composable
private fun MLBulletPoint(text: String) {
  Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.Top) {
    Text(text = "• ", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF475569))
    Text(text = text, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF475569))
  }
}
