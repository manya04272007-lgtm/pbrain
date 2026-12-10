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
import androidx.compose.material.icons.filled.History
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CppCourseTab
import com.example.model.CppLevel
import com.example.ui.viewmodel.CppCourseUiState
import com.example.ui.viewmodel.CppCourseViewModel

@Composable
fun CppHomeTab(
  viewModel: CppCourseViewModel,
  uiState: CppCourseUiState,
  onOpenTab: (CppCourseTab) -> Unit,
  onOpenMiniProjects: () -> Unit,
  onOpenTierFromHome: ((CppLevel) -> Unit)? = null,
  onResumeLastLessonClick: ((String) -> Unit)? = null,
  roomCompletedByLevel: Map<CppLevel, Int> = emptyMap(),
  roomLastLesson: Pair<String, String>? = null,
  modifier: Modifier = Modifier
) {
  val info = viewModel.historyInfo
  val fallbackLesson = viewModel.allLessons.find { it.id == uiState.progress.lastOpenedLessonId }
    ?: viewModel.allLessons.first()
  val resumeLessonId = roomLastLesson?.first ?: fallbackLesson.id
  val resumeLessonTitle = roomLastLesson?.second ?: fallbackLesson.topicName

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("cpp_home_list"),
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
              text = "COMPLETE C++ MASTERY • ZERO TO ADVANCED",
              fontSize = 10.5.sp,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
          }
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "Master C++ Programming",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "82 step-by-step lessons, 100 practical programs & mini projects, live GCC 14.1.0 compiler, coding practice grader, quizzes, and 100 interview Q&As.",
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = Color(0xFFEDE9FE)
          )
          Spacer(modifier = Modifier.height(14.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
              onClick = {
                if (onResumeLastLessonClick != null) {
                  onResumeLastLessonClick(resumeLessonId)
                } else {
                  viewModel.resumeLastLesson()
                }
              },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .weight(1f)
                .testTag("cpp_resume_lesson_button")
            ) {
              Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Continue: $resumeLessonTitle",
                maxLines = 1,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold
              )
            }
          }
        }
      }
    }

    // Quick Hub Navigation Cards
    item {
      Text(
        text = "C++ Learning Workspace",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF0F172A)
      )
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          HomeActionTile(
            title = "Complete C++ Tutorial",
            subtitle = "82 Structured Lessons",
            icon = Icons.AutoMirrored.Filled.MenuBook,
            accent = Color(0xFF2563EB),
            onClick = { onOpenTab(CppCourseTab.LESSONS) },
            modifier = Modifier.weight(1f).testTag("cpp_home_tile_lessons")
          )
          HomeActionTile(
            title = "100 Practical Programs",
            subtitle = "Basic to OOP & STL",
            icon = Icons.Default.Code,
            accent = Color(0xFF7C3AED),
            onClick = { onOpenTab(CppCourseTab.PROGRAMS) },
            modifier = Modifier.weight(1f).testTag("cpp_home_tile_programs")
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          HomeActionTile(
            title = "C++ Coding Practice",
            subtitle = "12 Problems + Judge0",
            icon = Icons.Default.LaptopMac,
            accent = Color(0xFF059669),
            onClick = { onOpenTab(CppCourseTab.PRACTICE) },
            modifier = Modifier.weight(1f).testTag("cpp_home_tile_practice")
          )
          HomeActionTile(
            title = "C++ Quiz Section",
            subtitle = "45 Level-wise MCQs",
            icon = Icons.Default.Quiz,
            accent = Color(0xFFD97706),
            onClick = { onOpenTab(CppCourseTab.QUIZ) },
            modifier = Modifier.weight(1f).testTag("cpp_home_tile_quiz")
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          HomeActionTile(
            title = "100+ Interview Q&A",
            subtitle = "15 Core Categories",
            icon = Icons.Default.QuestionAnswer,
            accent = Color(0xFFE11D48),
            onClick = { onOpenTab(CppCourseTab.INTERVIEW) },
            modifier = Modifier.weight(1f).testTag("cpp_home_tile_interview")
          )
          HomeActionTile(
            title = "C++ Mini Projects",
            subtitle = "5 Real Systems (#96-100)",
            icon = Icons.Default.RocketLaunch,
            accent = Color(0xFF0284C7),
            onClick = onOpenMiniProjects,
            modifier = Modifier.weight(1f).testTag("cpp_home_tile_projects")
          )
        }
        HomeActionTile(
          title = "C++ Online Compiler & Editor",
          subtitle = "Run real C++ with custom cin input, execution metrics & save programs",
          icon = Icons.Default.Terminal,
          accent = Color(0xFF0F172A),
          onClick = { onOpenTab(CppCourseTab.COMPILER) },
          modifier = Modifier.fillMaxWidth().testTag("cpp_home_tile_compiler")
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
        CppLevelProgressCard(
          level = CppLevel.BEGINNER,
          description = "Syntax, I/O, Variables, Operators, Conditionals & Loops",
          completed = roomCompletedByLevel[CppLevel.BEGINNER] ?: viewModel.completedLessonsCountForLevel(CppLevel.BEGINNER),
          total = viewModel.totalLessonsForLevel(CppLevel.BEGINNER),
          accent = Color(0xFF059669),
          onClick = {
            if (onOpenTierFromHome != null) {
              onOpenTierFromHome(CppLevel.BEGINNER)
            } else {
              viewModel.openLevelFromHome(CppLevel.BEGINNER)
            }
          }
        )
        CppLevelProgressCard(
          level = CppLevel.INTERMEDIATE,
          description = "Arrays, Strings, Functions, Recursion, Pointers, Structs & Classes",
          completed = roomCompletedByLevel[CppLevel.INTERMEDIATE] ?: viewModel.completedLessonsCountForLevel(CppLevel.INTERMEDIATE),
          total = viewModel.totalLessonsForLevel(CppLevel.INTERMEDIATE),
          accent = Color(0xFF2563EB),
          onClick = {
            if (onOpenTierFromHome != null) {
              onOpenTierFromHome(CppLevel.INTERMEDIATE)
            } else {
              viewModel.openLevelFromHome(CppLevel.INTERMEDIATE)
            }
          }
        )
        CppLevelProgressCard(
          level = CppLevel.ADVANCED,
          description = "OOP Pillars, Inheritance, Polymorphism, Templates, STL, Smart Pointers & Concurrency",
          completed = roomCompletedByLevel[CppLevel.ADVANCED] ?: viewModel.completedLessonsCountForLevel(CppLevel.ADVANCED),
          total = viewModel.totalLessonsForLevel(CppLevel.ADVANCED),
          accent = Color(0xFF7C3AED),
          onClick = {
            if (onOpenTierFromHome != null) {
              onOpenTierFromHome(CppLevel.ADVANCED)
            } else {
              viewModel.openLevelFromHome(CppLevel.ADVANCED)
            }
          }
        )
      }
    }

    // C++ Introduction & Relationship with C
    item {
      SectionCard(
        title = "C++ Introduction & C Relationship",
        icon = Icons.Default.Code,
        accent = Color(0xFF2563EB)
      ) {
        Text(text = info.whatIsCpp, fontSize = 13.5.sp, lineHeight = 20.sp, color = Color(0xFF334155))
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = "Relationship Between C and C++",
          fontWeight = FontWeight.Bold,
          fontSize = 13.5.sp,
          color = Color(0xFF0F172A)
        )
        Spacer(modifier = Modifier.height(4.dp))
        info.cVsCppRelationship.forEach { bullet ->
          BulletPoint(text = bullet)
        }
      }
    }

    // Complete History of C++
    item {
      SectionCard(
        title = "Complete History of C++ (1979 – 2026)",
        icon = Icons.Default.History,
        accent = Color(0xFF7C3AED)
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
              Text(text = heading, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF5B21B6))
              Spacer(modifier = Modifier.height(2.dp))
              Text(text = detail, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF475569))
            }
          }
        }
      }
    }

    // C++ Standards & Versions (C++98 .. C++26)
    item {
      SectionCard(
        title = "C++ Standards & Versions",
        icon = Icons.Default.CheckCircle,
        accent = Color(0xFF059669)
      ) {
        info.standards.forEach { std ->
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFF0FDF4),
            border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(text = std.standardName, fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = Color(0xFF065F46))
                Text(text = "Year ${std.year}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF047857))
              }
              Spacer(modifier = Modifier.height(3.dp))
              Text(text = std.summary, fontSize = 12.5.sp, color = Color(0xFF334155))
              Spacer(modifier = Modifier.height(4.dp))
              std.keyAdditions.forEach { add ->
                BulletPoint(text = add)
              }
            }
          }
        }
      }
    }

    // Features of C++
    item {
      SectionCard(
        title = "Key Features of C++",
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

    // Advantages & Disadvantages
    item {
      SectionCard(
        title = "Advantages & Disadvantages of C++",
        icon = Icons.Default.Quiz,
        accent = Color(0xFFD97706)
      ) {
        Text(text = "Advantages", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF065F46))
        Spacer(modifier = Modifier.height(4.dp))
        info.advantages.forEach { BulletPoint(text = it) }
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "Disadvantages", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF991B1B))
        Spacer(modifier = Modifier.height(4.dp))
        info.disadvantages.forEach { BulletPoint(text = it) }
      }
    }

    // Applications of C++
    item {
      SectionCard(
        title = "Real-World Applications of C++",
        icon = Icons.Default.LaptopMac,
        accent = Color(0xFFE11D48)
      ) {
        info.applications.forEach { (domain, examples) ->
          Column(modifier = Modifier.padding(vertical = 4.dp)) {
            Text(text = domain, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
            Text(text = examples, fontSize = 12.5.sp, color = Color(0xFF475569))
          }
        }
      }
    }

    // Installation & Compiler Setup
    item {
      SectionCard(
        title = "C++ Installation & Compiler Setup",
        icon = Icons.Default.Build,
        accent = Color(0xFF0F172A)
      ) {
        info.installationSteps.forEach { (stepTitle, detail) ->
          Column(modifier = Modifier.padding(vertical = 4.dp)) {
            Text(text = stepTitle, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E40AF))
            Text(text = detail, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF334155))
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(18.dp)) }
  }
}

@Composable
private fun HomeActionTile(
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
private fun CppLevelProgressCard(
  level: CppLevel,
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
      .testTag("cpp_home_level_${level.name.lowercase()}")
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
private fun SectionCard(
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
private fun BulletPoint(text: String) {
  Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.Top) {
    Text(text = "• ", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF475569))
    Text(text = text, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF475569))
  }
}
