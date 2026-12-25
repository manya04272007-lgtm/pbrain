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
import com.example.model.CCourseTab
import com.example.model.CLevel
import com.example.ui.components.CourseDashboardHeroCard
import com.example.ui.components.CourseHeroMetric
import com.example.ui.components.CourseWorkspaceFeature
import com.example.ui.components.CourseWorkspaceGrid
import com.example.ui.components.CourseWorkspaceSectionHeader
import com.example.ui.viewmodel.CCourseUiState
import com.example.ui.viewmodel.CCourseViewModel

@Composable
fun CHomeTab(
  viewModel: CCourseViewModel,
  uiState: CCourseUiState,
  onOpenTab: (CCourseTab) -> Unit,
  modifier: Modifier = Modifier
) {
  val info = viewModel.historyInfo
  val resumeLesson = viewModel.allLessons.find { it.id == uiState.extendedProgress.lastOpenedLessonId }
    ?: viewModel.allLessons.first()

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("c_home_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Hero Banner + Continue Last Lesson CTA
    item {
      CourseDashboardHeroCard(
        kicker = "COMPLETE C MASTERY • BEGINNER TO ADVANCED",
        title = "Master C Programming",
        description = "${viewModel.allLessons.size} structured lessons, ${viewModel.allStructuredPrograms.size} practical programs, ${viewModel.miniProjects.size} C mini projects, live GCC compiler, graded practice, quizzes, Kannada explanations & ${viewModel.allInterviewQuestions.size} interview Q&As.",
        badgeText = "C",
        metrics = listOf(
          CourseHeroMetric("${viewModel.allLessons.size} Lessons"),
          CourseHeroMetric("${viewModel.allStructuredPrograms.size} Programs"),
          CourseHeroMetric("${viewModel.miniProjects.size} Projects"),
          CourseHeroMetric("${viewModel.allQuizQuestions.size} Quizzes")
        ),
        ctaLabel = "Continue: ${resumeLesson.topicName}",
        ctaTestTag = "c_resume_lesson_button",
        onCtaClick = { viewModel.resumeLastLesson() }
      )
    }

    // Quick Hub Navigation Tiles
    item {
      CourseWorkspaceSectionHeader(
        title = "C Learning Workspace",
        subtitle = "Jump directly into lessons, programs, projects, quizzes & compiler"
      )
    }

    item {
      CourseWorkspaceGrid(
        features = listOf(
          CourseWorkspaceFeature(
            title = "Complete C Tutorial",
            subtitle = "${viewModel.allLessons.size} Lessons + Kannada",
            icon = Icons.AutoMirrored.Filled.MenuBook,
            accent = Color(0xFF2563EB),
            testTag = "c_home_tile_lessons",
            onClick = { onOpenTab(CCourseTab.LESSONS) }
          ),
          CourseWorkspaceFeature(
            title = "${viewModel.allStructuredPrograms.size} Practical Programs",
            subtitle = "Basic to Pointers & DS",
            icon = Icons.Default.Code,
            accent = Color(0xFF0284C7),
            testTag = "c_home_tile_programs",
            onClick = { onOpenTab(CCourseTab.PROGRAMS) }
          ),
          CourseWorkspaceFeature(
            title = "${viewModel.miniProjects.size} C Mini Projects",
            subtitle = "Management & Utility Apps",
            icon = Icons.Default.RocketLaunch,
            accent = Color(0xFF059669),
            testTag = "c_home_tile_projects",
            onClick = { onOpenTab(CCourseTab.PROJECTS) }
          ),
          CourseWorkspaceFeature(
            title = "C Coding Practice",
            subtitle = "${viewModel.practiceProblems.size} Problems + Live GCC",
            icon = Icons.Default.LaptopMac,
            accent = Color(0xFF7C3AED),
            testTag = "c_home_tile_practice",
            onClick = { onOpenTab(CCourseTab.PRACTICE) }
          ),
          CourseWorkspaceFeature(
            title = "C Quizzes & Final Test",
            subtitle = "${viewModel.allQuizQuestions.size} Topic MCQs + Test",
            icon = Icons.Default.Quiz,
            accent = Color(0xFFD97706),
            testTag = "c_home_tile_quiz",
            onClick = { onOpenTab(CCourseTab.QUIZ) }
          ),
          CourseWorkspaceFeature(
            title = "${viewModel.allInterviewQuestions.size} Interview Q&A",
            subtitle = "${(viewModel.interviewCategories.size - 1).coerceAtLeast(0)} Core C Categories",
            icon = Icons.Default.QuestionAnswer,
            accent = Color(0xFFE11D48),
            testTag = "c_home_tile_interview",
            onClick = { onOpenTab(CCourseTab.INTERVIEW) }
          )
        ),
        wideTrailingFeature = CourseWorkspaceFeature(
          title = "Real C Compiler & Multi-Language Studio",
          subtitle = "Syntax highlighting, line numbers, auto-indent, custom stdin & GCC C execution",
          icon = Icons.Default.Terminal,
          accent = Color(0xFF0F172A),
          testTag = "c_home_tile_compiler",
          onClick = { onOpenTab(CCourseTab.COMPILER) }
        )
      )
    }

    // Learning Levels Progress Cards
    item {
      Text(
        text = "C Syllabus Roadmap",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF0F172A)
      )
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        CLevelProgressCard(
          level = CLevel.BEGINNER,
          description = "Foundations, GCC, Syntax, Data Types, Operators, Input/Output & Control Flow (${viewModel.totalLessonsForLevel(CLevel.BEGINNER)} Lessons)",
          completed = viewModel.completedLessonsCountForLevel(CLevel.BEGINNER),
          total = viewModel.totalLessonsForLevel(CLevel.BEGINNER),
          accent = Color(0xFF2563EB),
          onClick = { viewModel.openLevelFromHome(CLevel.BEGINNER) }
        )
        CLevelProgressCard(
          level = CLevel.INTERMEDIATE,
          description = "1D/2D Arrays, Searching & Sorting, Strings, Functions, Recursion, Storage Classes & Scope (${viewModel.totalLessonsForLevel(CLevel.INTERMEDIATE)} Lessons)",
          completed = viewModel.completedLessonsCountForLevel(CLevel.INTERMEDIATE),
          total = viewModel.totalLessonsForLevel(CLevel.INTERMEDIATE),
          accent = Color(0xFF059669),
          onClick = { viewModel.openLevelFromHome(CLevel.INTERMEDIATE) }
        )
        CLevelProgressCard(
          level = CLevel.ADVANCED,
          description = "Pointers, Dynamic Memory, Structs, Unions, Enums, Preprocessor, File I/O, DS & Big-O (${viewModel.totalLessonsForLevel(CLevel.ADVANCED)} Lessons)",
          completed = viewModel.completedLessonsCountForLevel(CLevel.ADVANCED),
          total = viewModel.totalLessonsForLevel(CLevel.ADVANCED),
          accent = Color(0xFF7C3AED),
          onClick = { viewModel.openLevelFromHome(CLevel.ADVANCED) }
        )
      }
    }

    // Complete Introduction to C
    item {
      Text(
        text = "Complete Introduction to C (${info.introTopics.size} Topics)",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF0F172A),
        modifier = Modifier.testTag("c_intro_section_header")
      )
    }

    items(info.introTopics, key = { it.id }) { topic ->
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth().testTag("c_intro_card_${topic.number}")
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFDBEAFE)) {
              Text(
                text = "#${topic.number}",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF1E40AF),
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
          topic.keyPoints.forEach { pt -> CBulletPoint(text = pt) }
        }
      }
    }

    // BCPL vs B vs C Comparison
    item {
      CSectionCard(
        title = "Relationship Between BCPL, B & C",
        icon = Icons.Default.CompareArrows,
        accent = Color(0xFF7C3AED)
      ) {
        info.languageLineage.forEachIndexed { idx, row ->
          if (idx > 0) HorizontalDivider(color = Color(0xFFF1F5F9), modifier = Modifier.padding(vertical = 6.dp))
          Text(text = row.aspect, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
          Spacer(modifier = Modifier.height(2.dp))
          Text(text = "BCPL: ${row.bcpl}", fontSize = 12.sp, color = Color(0xFF475569))
          Text(text = "B: ${row.bLang}", fontSize = 12.sp, color = Color(0xFF475569))
          Text(text = "C: ${row.cLang}", fontSize = 12.sp, color = Color(0xFF1E40AF), fontWeight = FontWeight.SemiBold)
        }
      }
    }

    // Evolution & C Standards Timeline
    item {
      CSectionCard(
        title = "C Standards Evolution (K&R, ANSI C, C89/C90 to C23)",
        icon = Icons.Default.History,
        accent = Color(0xFF2563EB)
      ) {
        info.standardsTimeline.forEach { ver ->
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFEFF6FF),
            border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(text = ver.standardName, fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = Color(0xFF1E40AF))
                Text(text = ver.year, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF2563EB))
              }
              Text(text = ver.officialName, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color(0xFF475569))
              Spacer(modifier = Modifier.height(3.dp))
              Text(text = ver.summary, fontSize = 12.5.sp, color = Color(0xFF334155))
              Spacer(modifier = Modifier.height(4.dp))
              ver.highlights.forEach { CBulletPoint(text = it) }
            }
          }
        }
      }
    }

    // Key Features
    item {
      CSectionCard(
        title = "Features of C Programming",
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
      CSectionCard(
        title = "Advantages & Disadvantages of C",
        icon = Icons.Default.Quiz,
        accent = Color(0xFFD97706)
      ) {
        Text(text = "Advantages", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF065F46))
        Spacer(modifier = Modifier.height(4.dp))
        info.advantages.forEach { CBulletPoint(text = it) }
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "Disadvantages", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF991B1B))
        Spacer(modifier = Modifier.height(4.dp))
        info.disadvantages.forEach { CBulletPoint(text = it) }
      }
    }

    // Applications, Student Importance & Why Learn C
    item {
      CSectionCard(
        title = "Applications, Student Importance & Why Learn C",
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
        Text(text = "Importance of C for Students", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
        info.studentImportance.forEach { CBulletPoint(text = it) }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Why Learn C Programming?", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
        info.whyLearnC.forEach { CBulletPoint(text = it) }
      }
    }

    // GCC & IDE Setup
    item {
      CSectionCard(
        title = "GCC Compiler & C IDE Setup",
        icon = Icons.Default.Build,
        accent = Color(0xFF0F172A)
      ) {
        info.gccAndIdeSetup.forEach { (heading, detail) ->
          Column(modifier = Modifier.padding(vertical = 4.dp)) {
            Text(text = heading, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E40AF))
            Text(text = detail, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF334155))
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(18.dp)) }
  }
}

@Composable
private fun CHomeActionTile(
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
private fun CLevelProgressCard(
  level: CLevel,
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
      .testTag("c_home_level_${level.name.lowercase()}")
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
private fun CSectionCard(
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
private fun CBulletPoint(text: String) {
  Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.Top) {
    Text(text = "• ", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF475569))
    Text(text = text, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF475569))
  }
}
