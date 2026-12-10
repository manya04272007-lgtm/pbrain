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
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LaptopMac
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.WorkOutline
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
import com.example.model.PythonCourseTab
import com.example.model.PythonLevel
import com.example.ui.viewmodel.PythonCourseUiState
import com.example.ui.viewmodel.PythonCourseViewModel

@Composable
fun PythonHomeTab(
  viewModel: PythonCourseViewModel,
  uiState: PythonCourseUiState,
  onOpenTab: (PythonCourseTab) -> Unit,
  modifier: Modifier = Modifier
) {
  val info = viewModel.historyInfo
  val resumeLesson = viewModel.allLessons.find { it.id == uiState.progress.lastOpenedLessonId }
    ?: viewModel.allLessons.first()

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("py_home_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Hero Banner + Continue Last Lesson CTA
    item {
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF065F46)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFF059669)
          ) {
            Text(
              text = "COMPLETE PYTHON MASTERY • BEGINNER TO ADVANCED",
              fontSize = 10.5.sp,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
          }
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "Master Python Programming",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "${viewModel.allLessons.size} structured lessons, 100 practical programs, 10 complete mini projects, live Python 3 compiler, test-case practice grader, quizzes, and 100 interview Q&As.",
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = Color(0xFFD1FAE5)
          )
          Spacer(modifier = Modifier.height(14.dp))
          Button(
            onClick = { viewModel.resumeLastLesson() },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("py_resume_lesson_button")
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
        text = "Python Learning Workspace",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF0F172A)
      )
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          PyHomeActionTile(
            title = "Complete Python Tutorial",
            subtitle = "${viewModel.allLessons.size} Structured Lessons",
            icon = Icons.AutoMirrored.Filled.MenuBook,
            accent = Color(0xFF059669),
            onClick = { onOpenTab(PythonCourseTab.LESSONS) },
            modifier = Modifier.weight(1f).testTag("py_home_tile_lessons")
          )
          PyHomeActionTile(
            title = "100 Practical Programs",
            subtitle = "Basic to OOP & Async",
            icon = Icons.Default.Code,
            accent = Color(0xFF2563EB),
            onClick = { onOpenTab(PythonCourseTab.PROGRAMS) },
            modifier = Modifier.weight(1f).testTag("py_home_tile_programs")
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          PyHomeActionTile(
            title = "10 Mini Projects",
            subtitle = "Step-by-Step + Full Code",
            icon = Icons.Default.RocketLaunch,
            accent = Color(0xFF0284C7),
            onClick = { onOpenTab(PythonCourseTab.PROJECTS) },
            modifier = Modifier.weight(1f).testTag("py_home_tile_projects")
          )
          PyHomeActionTile(
            title = "Python Coding Practice",
            subtitle = "12 Challenges + Grader",
            icon = Icons.Default.LaptopMac,
            accent = Color(0xFF7C3AED),
            onClick = { onOpenTab(PythonCourseTab.PRACTICE) },
            modifier = Modifier.weight(1f).testTag("py_home_tile_practice")
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          PyHomeActionTile(
            title = "Python Quizzes",
            subtitle = "45 Level-wise MCQs",
            icon = Icons.Default.Quiz,
            accent = Color(0xFFD97706),
            onClick = { onOpenTab(PythonCourseTab.QUIZ) },
            modifier = Modifier.weight(1f).testTag("py_home_tile_quiz")
          )
          PyHomeActionTile(
            title = "100+ Interview Q&A",
            subtitle = "23 Core Categories",
            icon = Icons.Default.QuestionAnswer,
            accent = Color(0xFFE11D48),
            onClick = { onOpenTab(PythonCourseTab.INTERVIEW) },
            modifier = Modifier.weight(1f).testTag("py_home_tile_interview")
          )
        }
        PyHomeActionTile(
          title = "Python Code Editor & Live Compiler",
          subtitle = "Syntax highlighting, line numbers, auto-indent, custom stdin & Judge0 Python 3",
          icon = Icons.Default.Terminal,
          accent = Color(0xFF0F172A),
          onClick = { onOpenTab(PythonCourseTab.COMPILER) },
          modifier = Modifier.fillMaxWidth().testTag("py_home_tile_compiler")
        )
      }
    }

    // Learning Levels: Beginner, Intermediate, Advanced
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
        PythonLevelProgressCard(
          level = PythonLevel.BEGINNER,
          description = "Intro, Setup, Variables, Data Types, Operators, Match-Case & Loops (36 Lessons)",
          completed = viewModel.completedLessonsCountForLevel(PythonLevel.BEGINNER),
          total = viewModel.totalLessonsForLevel(PythonLevel.BEGINNER),
          accent = Color(0xFF059669),
          onClick = { viewModel.openLevelFromHome(PythonLevel.BEGINNER) }
        )
        PythonLevelProgressCard(
          level = PythonLevel.INTERMEDIATE,
          description = "Strings, Collections, Functions, Lambda, Files, Exceptions, Comprehensions & Decorators (31 Lessons)",
          completed = viewModel.completedLessonsCountForLevel(PythonLevel.INTERMEDIATE),
          total = viewModel.totalLessonsForLevel(PythonLevel.INTERMEDIATE),
          accent = Color(0xFF2563EB),
          onClick = { viewModel.openLevelFromHome(PythonLevel.INTERMEDIATE) }
        )
        PythonLevelProgressCard(
          level = PythonLevel.ADVANCED,
          description = "OOP Pillars, Polymorphism, Regex, SQLite, NumPy/Pandas Concepts, Threading, Asyncio & Testing (39 Lessons)",
          completed = viewModel.completedLessonsCountForLevel(PythonLevel.ADVANCED),
          total = viewModel.totalLessonsForLevel(PythonLevel.ADVANCED),
          accent = Color(0xFF7C3AED),
          onClick = { viewModel.openLevelFromHome(PythonLevel.ADVANCED) }
        )
      }
    }

    // 1. What is Python & Why Created
    item {
      PySectionCard(
        title = "What is Python & Why It Was Created",
        icon = Icons.Default.Code,
        accent = Color(0xFF059669)
      ) {
        Text(text = info.whatIsPython, fontSize = 13.5.sp, lineHeight = 20.sp, color = Color(0xFF334155))
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "Why Python Was Created", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = info.whyCreated, fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF475569))
      }
    }

    // 2. Creator & History (1989 -> 1991 -> Evolution)
    item {
      PySectionCard(
        title = "History of Python (Guido van Rossum • 1989 – Today)",
        icon = Icons.Default.History,
        accent = Color(0xFF2563EB)
      ) {
        Text(text = info.creatorOverview, fontSize = 13.5.sp, lineHeight = 20.sp, color = Color(0xFF334155))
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

    // 3. Python 2 vs Python 3
    item {
      PySectionCard(
        title = "Python 2 vs Python 3 Comparison",
        icon = Icons.Default.CompareArrows,
        accent = Color(0xFF7C3AED)
      ) {
        info.python2VsPython3.forEachIndexed { idx, row ->
          if (idx > 0) HorizontalDivider(color = Color(0xFFF1F5F9), modifier = Modifier.padding(vertical = 6.dp))
          Text(text = row.aspect, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
          Spacer(modifier = Modifier.height(2.dp))
          Text(text = "Python 2: ${row.python2}", fontSize = 12.sp, color = Color(0xFF991B1B))
          Text(text = "Python 3: ${row.python3}", fontSize = 12.sp, color = Color(0xFF065F46), fontWeight = FontWeight.Medium)
        }
      }
    }

    // 4. Latest Python Versions
    item {
      PySectionCard(
        title = "Latest Python Releases & Evolution",
        icon = Icons.Default.CheckCircle,
        accent = Color(0xFF059669)
      ) {
        info.latestVersions.forEach { ver ->
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFECFDF5),
            border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(text = ver.versionName, fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = Color(0xFF065F46))
                Text(text = ver.year, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF047857))
              }
              Spacer(modifier = Modifier.height(3.dp))
              Text(text = ver.summary, fontSize = 12.5.sp, color = Color(0xFF334155))
              Spacer(modifier = Modifier.height(4.dp))
              ver.highlights.forEach { hl ->
                PyBulletPoint(text = hl)
              }
            }
          }
        }
      }
    }

    // 5. Features of Python
    item {
      PySectionCard(
        title = "Key Features of Python",
        icon = Icons.Default.RocketLaunch,
        accent = Color(0xFF0284C7)
      ) {
        info.features.forEach { (title, desc) ->
          Column(modifier = Modifier.padding(vertical = 4.dp)) {
            Text(text = "• $title", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
            Text(text = desc, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF475569), modifier = Modifier.padding(start = 10.dp))
          }
        }
      }
    }

    // 6. Advantages & Disadvantages
    item {
      PySectionCard(
        title = "Advantages & Disadvantages of Python",
        icon = Icons.Default.Quiz,
        accent = Color(0xFFD97706)
      ) {
        Text(text = "Advantages", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF065F46))
        Spacer(modifier = Modifier.height(4.dp))
        info.advantages.forEach { PyBulletPoint(text = it) }
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "Disadvantages", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF991B1B))
        Spacer(modifier = Modifier.height(4.dp))
        info.disadvantages.forEach { PyBulletPoint(text = it) }
      }
    }

    // 7. Applications & Why Students Should Learn
    item {
      PySectionCard(
        title = "Real-World Applications & Student Benefits",
        icon = Icons.Default.School,
        accent = Color(0xFFE11D48)
      ) {
        info.applications.forEach { (domain, examples) ->
          Column(modifier = Modifier.padding(vertical = 4.dp)) {
            Text(text = domain, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
            Text(text = examples, fontSize = 12.5.sp, color = Color(0xFF475569))
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Why Students Should Learn Python", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
        Spacer(modifier = Modifier.height(4.dp))
        info.whyStudentsLearn.forEach { PyBulletPoint(text = it) }
      }
    }

    // 8. Career Opportunities
    item {
      PySectionCard(
        title = "Python Career Opportunities",
        icon = Icons.Default.WorkOutline,
        accent = Color(0xFF7C3AED)
      ) {
        info.careerOpportunities.forEach { (role, detail) ->
          Column(modifier = Modifier.padding(vertical = 4.dp)) {
            Text(text = role, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF5B21B6))
            Text(text = detail, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF475569))
          }
        }
      }
    }

    // 9. Installation & Interpreter Setup
    item {
      PySectionCard(
        title = "Python Installation, IDEs & Interpreter Setup",
        icon = Icons.Default.Build,
        accent = Color(0xFF0F172A)
      ) {
        info.installationSteps.forEach { (stepTitle, detail) ->
          Column(modifier = Modifier.padding(vertical = 4.dp)) {
            Text(text = stepTitle, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF065F46))
            Text(text = detail, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF334155))
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(18.dp)) }
  }
}

@Composable
private fun PyHomeActionTile(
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
private fun PythonLevelProgressCard(
  level: PythonLevel,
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
      .testTag("py_home_level_${level.name.lowercase()}")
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
private fun PySectionCard(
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
private fun PyBulletPoint(text: String) {
  Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.Top) {
    Text(text = "• ", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF475569))
    Text(text = text, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF475569))
  }
}
