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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Dataset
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
import com.example.model.RCourseTab
import com.example.model.RLevel
import com.example.ui.viewmodel.RCourseUiState
import com.example.ui.viewmodel.RCourseViewModel

@Composable
fun RHomeTab(
  viewModel: RCourseViewModel,
  uiState: RCourseUiState,
  onOpenTab: (RCourseTab) -> Unit,
  modifier: Modifier = Modifier
) {
  val info = viewModel.historyInfo
  val resumeLesson = viewModel.allLessons.find { it.id == uiState.progress.lastOpenedLessonId }
    ?: viewModel.allLessons.first()

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("r_home_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Hero Banner + Continue Last Lesson CTA
    item {
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF4C1D95)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFF7C3AED)
          ) {
            Text(
              text = "COMPLETE R PROGRAMMING • BEGINNER TO ADVANCED",
              fontSize = 10.5.sp,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
          }
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "Master R Programming & Data Science",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "${viewModel.allLessons.size} structured lessons, ${viewModel.allPrograms.size} practical programs, graded R coding practice, ${viewModel.allQuizQuestions.size} MCQs, ${viewModel.allInterviewQuestions.size} interview Q&As, and a live R compiler.",
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = Color(0xFFEDE9FE)
          )
          Spacer(modifier = Modifier.height(10.dp))
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFF5B21B6),
            border = BorderStroke(1.dp, Color(0xFFA78BFA))
          ) {
            Text(
              text = "Current Stable Release: ${info.currentStableVersion} (\"${info.currentCodename}\" • ${info.currentReleaseDate})",
              fontSize = 11.5.sp,
              fontWeight = FontWeight.SemiBold,
              color = Color(0xFFF5F3FF),
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
          }
          Spacer(modifier = Modifier.height(14.dp))
          Button(
            onClick = { viewModel.resumeLastLesson() },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("r_resume_lesson_button")
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color(0xFF0F172A), modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Continue: ${resumeLesson.topicName}",
              maxLines = 1,
              fontSize = 12.5.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF0F172A)
            )
          }
        }
      }
    }

    // Quick Hub Navigation Cards
    item {
      Text(
        text = "R Programming Workspace",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF0F172A)
      )
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          RHomeActionTile(
            title = "Complete R Syllabus",
            subtitle = "${viewModel.allLessons.size} Structured Lessons",
            icon = Icons.AutoMirrored.Filled.MenuBook,
            accent = Color(0xFF7C3AED),
            onClick = { onOpenTab(RCourseTab.LESSONS) },
            modifier = Modifier.weight(1f).testTag("r_home_tile_lessons")
          )
          RHomeActionTile(
            title = "${viewModel.allPrograms.size} Practical Programs",
            subtitle = "Vectors, Stats & Plots",
            icon = Icons.Default.Code,
            accent = Color(0xFF2563EB),
            onClick = { onOpenTab(RCourseTab.PROGRAMS) },
            modifier = Modifier.weight(1f).testTag("r_home_tile_programs")
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          RHomeActionTile(
            title = "R Coding Practice",
            subtitle = "${viewModel.practiceProblems.size} Problems + Grader",
            icon = Icons.Default.LaptopMac,
            accent = Color(0xFF059669),
            onClick = { onOpenTab(RCourseTab.PRACTICE) },
            modifier = Modifier.weight(1f).testTag("r_home_tile_practice")
          )
          RHomeActionTile(
            title = "R Quizzes & Retry",
            subtitle = "${viewModel.allQuizQuestions.size} Level-Wise MCQs",
            icon = Icons.Default.Quiz,
            accent = Color(0xFFD97706),
            onClick = { onOpenTab(RCourseTab.QUIZ) },
            modifier = Modifier.weight(1f).testTag("r_home_tile_quiz")
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          RHomeActionTile(
            title = "${viewModel.allInterviewQuestions.size} Interview Q&As",
            subtitle = "Core R, Stats & Tidyverse",
            icon = Icons.Default.QuestionAnswer,
            accent = Color(0xFFE11D48),
            onClick = { onOpenTab(RCourseTab.INTERVIEW) },
            modifier = Modifier.weight(1f).testTag("r_home_tile_interview")
          )
          RHomeActionTile(
            title = "Live R Compiler",
            subtitle = "Syntax Highlight + Stdin",
            icon = Icons.Default.Terminal,
            accent = Color(0xFF0F172A),
            onClick = { onOpenTab(RCourseTab.COMPILER) },
            modifier = Modifier.weight(1f).testTag("r_home_tile_compiler")
          )
        }
      }
    }

    // Learning Levels
    item {
      Text(
        text = "Learning Levels",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF0F172A)
      )
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        RLevelProgressCard(
          level = RLevel.BEGINNER,
          description = "Intro, Setup, Variables, Data Types, Operators, Input/Output & Built-in Math (25 Lessons)",
          completed = viewModel.completedLessonsCountForLevel(RLevel.BEGINNER),
          total = viewModel.totalLessonsForLevel(RLevel.BEGINNER),
          accent = Color(0xFF059669),
          onClick = { viewModel.openLevelFromHome(RLevel.BEGINNER) }
        )
        RLevelProgressCard(
          level = RLevel.INTERMEDIATE,
          description = "Conditionals, Loops, Functions, Recursion, Vectors, Matrices, Lists, Factors & Data Frames (35 Lessons)",
          completed = viewModel.completedLessonsCountForLevel(RLevel.INTERMEDIATE),
          total = viewModel.totalLessonsForLevel(RLevel.INTERMEDIATE),
          accent = Color(0xFF2563EB),
          onClick = { viewModel.openLevelFromHome(RLevel.INTERMEDIATE) }
        )
        RLevelProgressCard(
          level = RLevel.ADVANCED,
          description = "Apply Family, Lexical Scoping, tryCatch, Regex, File/CSV/Excel I/O, OOP, ggplot2 & Statistical Modeling (34 Lessons)",
          completed = viewModel.completedLessonsCountForLevel(RLevel.ADVANCED),
          total = viewModel.totalLessonsForLevel(RLevel.ADVANCED),
          accent = Color(0xFF7C3AED),
          onClick = { viewModel.openLevelFromHome(RLevel.ADVANCED) }
        )
      }
    }

    // 1. What is R, Meaning, Why Developed & Relationship with S
    item {
      RSectionCard(
        title = "What is R Programming? Name Meaning & Origin",
        icon = Icons.Default.Code,
        accent = Color(0xFF7C3AED)
      ) {
        Text(text = info.whatIsR, fontSize = 13.5.sp, lineHeight = 20.sp, color = Color(0xFF334155))
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "Full Form & Meaning of 'R'", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = info.fullFormAndMeaning, fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF475569))
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "Relationship Between R and the S Language", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = info.relationshipWithS, fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF475569))
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "Why R Was Developed", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = info.whyDeveloped, fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF475569))
      }
    }

    // 2. Creators, Auckland & History Milestones
    item {
      RSectionCard(
        title = "History of R (Ross Ihaka & Robert Gentleman)",
        icon = Icons.Default.History,
        accent = Color(0xFF2563EB)
      ) {
        Text(text = info.creatorsOverview, fontSize = 13.5.sp, lineHeight = 20.sp, color = Color(0xFF334155))
        Spacer(modifier = Modifier.height(10.dp))
        info.milestones.forEach { (heading, detail) ->
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Text(text = heading, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E40AF))
              Spacer(modifier = Modifier.height(2.dp))
              Text(text = detail, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF475569))
            }
          }
        }
      }
    }

    // 3. R Version History & Verified Current Release (4.6.2)
    item {
      RSectionCard(
        title = "R Versions & Verified Stable Release (${info.currentStableVersion})",
        icon = Icons.Default.CheckCircle,
        accent = Color(0xFF059669)
      ) {
        info.versionHistory.forEach { ver ->
          val isLatest = ver.versionName.contains(info.currentStableVersion)
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (isLatest) Color(0xFFECFDF5) else Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, if (isLatest) Color(0xFF6EE7B7) else Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = ver.versionName,
                  fontWeight = FontWeight.ExtraBold,
                  fontSize = 13.5.sp,
                  color = if (isLatest) Color(0xFF065F46) else Color(0xFF0F172A)
                )
                Text(
                  text = ver.year,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = if (isLatest) Color(0xFF047857) else Color(0xFF64748B)
                )
              }
              Spacer(modifier = Modifier.height(3.dp))
              Text(text = ver.summary, fontSize = 12.5.sp, color = Color(0xFF334155))
              Spacer(modifier = Modifier.height(4.dp))
              ver.highlights.forEach { hl -> RBulletPoint(text = hl) }
            }
          }
        }
      }
    }

    // 4. CRAN, RStudio, Posit & Comparisons
    item {
      RSectionCard(
        title = "CRAN, RStudio, Posit & Language Comparisons",
        icon = Icons.Default.CompareArrows,
        accent = Color(0xFF7C3AED)
      ) {
        Text(text = "What is CRAN?", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF5B21B6))
        Text(text = info.whatIsCran, fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF334155))
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "What is RStudio?", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF5B21B6))
        Text(text = info.whatIsRStudio, fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF334155))
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "What is Posit?", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF5B21B6))
        Text(text = info.whatIsPosit, fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF334155))

        Spacer(modifier = Modifier.height(12.dp))
        Text(text = "R vs RStudio", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Color(0xFF0F172A))
        Spacer(modifier = Modifier.height(4.dp))
        info.rVsRStudio.forEachIndexed { idx, row ->
          if (idx > 0) HorizontalDivider(color = Color(0xFFF1F5F9), modifier = Modifier.padding(vertical = 6.dp))
          Text(text = row.aspect, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
          Text(text = "R: ${row.leftCol}", fontSize = 12.sp, color = Color(0xFF1E40AF))
          Text(text = "RStudio: ${row.rightCol}", fontSize = 12.sp, color = Color(0xFF065F46))
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(text = "R vs Python", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Color(0xFF0F172A))
        Spacer(modifier = Modifier.height(4.dp))
        info.rVsPython.forEachIndexed { idx, row ->
          if (idx > 0) HorizontalDivider(color = Color(0xFFF1F5F9), modifier = Modifier.padding(vertical = 6.dp))
          Text(text = row.aspect, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
          Text(text = "R: ${row.leftCol}", fontSize = 12.sp, color = Color(0xFF5B21B6))
          Text(text = "Python: ${row.rightCol}", fontSize = 12.sp, color = Color(0xFF047857))
        }
      }
    }

    // 5. Features, Advantages & Disadvantages
    item {
      RSectionCard(
        title = "Features, Advantages & Disadvantages of R",
        icon = Icons.Default.RocketLaunch,
        accent = Color(0xFF0284C7)
      ) {
        info.features.forEach { (title, desc) ->
          Column(modifier = Modifier.padding(vertical = 4.dp)) {
            Text(text = "• $title", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
            Text(text = desc, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF475569), modifier = Modifier.padding(start = 10.dp))
          }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "Advantages", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF065F46))
        Spacer(modifier = Modifier.height(4.dp))
        info.advantages.forEach { RBulletPoint(text = it) }
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "Disadvantages", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF991B1B))
        Spacer(modifier = Modifier.height(4.dp))
        info.disadvantages.forEach { RBulletPoint(text = it) }
      }
    }

    // 6. Applications & Role in Data Science, Statistics, ML, Analytics
    item {
      RSectionCard(
        title = "Applications & Role in Data Science, Statistics & ML",
        icon = Icons.Default.Dataset,
        accent = Color(0xFFE11D48)
      ) {
        Text(text = "Real-World Applications", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
        info.applications.forEach { (domain, examples) ->
          Column(modifier = Modifier.padding(vertical = 4.dp)) {
            Text(text = domain, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF9F1239))
            Text(text = examples, fontSize = 12.5.sp, color = Color(0xFF475569))
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Role in Data Science, Statistics, ML & Analytics", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
        info.roleInDataAndAi.forEach { (field, detail) ->
          Column(modifier = Modifier.padding(vertical = 4.dp)) {
            Text(text = field, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E40AF))
            Text(text = detail, fontSize = 12.5.sp, color = Color(0xFF475569))
          }
        }
      }
    }

    // 7. Installation, RStudio Panels & Workflow Guide
    item {
      RSectionCard(
        title = "Installation, RStudio Panels & Running R Scripts",
        icon = Icons.Default.Build,
        accent = Color(0xFF0F172A)
      ) {
        Text(text = "Installing R & RStudio (Windows, macOS, Linux)", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
        Spacer(modifier = Modifier.height(4.dp))
        info.osInstallSteps.forEach { (stepTitle, detail) ->
          Column(modifier = Modifier.padding(vertical = 4.dp)) {
            Text(text = stepTitle, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF5B21B6))
            Text(text = detail, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF334155))
          }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "Understanding RStudio Panels", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
        Spacer(modifier = Modifier.height(4.dp))
        info.rstudioPanels.forEach { pane ->
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(text = pane.paneName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                Text(text = pane.position, fontSize = 11.sp, color = Color(0xFF7C3AED), fontWeight = FontWeight.SemiBold)
              }
              Spacer(modifier = Modifier.height(2.dp))
              Text(text = pane.role, fontSize = 12.5.sp, color = Color(0xFF334155))
              Spacer(modifier = Modifier.height(4.dp))
              pane.commonActions.forEach { act -> RBulletPoint(text = act) }
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "Script & Package Workflow", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
        info.workflowSteps.forEach { (stepName, detail) ->
          Column(modifier = Modifier.padding(vertical = 4.dp)) {
            Text(text = "• $stepName", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF065F46))
            Text(text = detail, fontSize = 12.5.sp, color = Color(0xFF334155), modifier = Modifier.padding(start = 10.dp))
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(18.dp)) }
  }
}

@Composable
private fun RHomeActionTile(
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
private fun RLevelProgressCard(
  level: RLevel,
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
      .testTag("r_home_level_${level.name.lowercase()}")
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
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(RoundedCornerShape(4.dp)),
        color = accent,
        trackColor = Color(0xFFE2E8F0)
      )
    }
  }
}

@Composable
private fun RSectionCard(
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
private fun RBulletPoint(text: String) {
  Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.Top) {
    Text(text = "• ", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF475569))
    Text(text = text, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF475569))
  }
}
