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
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.LaptopMac
import androidx.compose.material.icons.filled.Layers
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
import com.example.model.JavaCourseTab
import com.example.model.JavaLevel
import com.example.ui.viewmodel.JavaCourseUiState
import com.example.ui.viewmodel.JavaCourseViewModel

@Composable
fun JavaHomeTab(
  viewModel: JavaCourseViewModel,
  uiState: JavaCourseUiState,
  onOpenTab: (JavaCourseTab) -> Unit,
  modifier: Modifier = Modifier
) {
  val info = viewModel.historyInfo
  val resumeLesson = viewModel.allLessons.find { it.id == uiState.progress.lastOpenedLessonId }
    ?: viewModel.allLessons.first()

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("java_home_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Hero Card
    item {
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF78350F)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFD97706)) {
            Text(
              text = "COMPLETE JAVA MASTERY • ${info.defaultTargetVersion.uppercase()}",
              fontSize = 10.5.sp,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
          }
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "Master Modern Java Programming",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "${viewModel.allLessons.size} structured lessons (Java 25 LTS default & Java 27 updates), 100 practical programs, 10 mini projects, 12 frameworks, live Java compiler, graded practice, 45 quizzes & ${viewModel.allInterviewQuestions.size} interview Q&As.",
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = Color(0xFFFEF3C7)
          )
          Spacer(modifier = Modifier.height(14.dp))
          Button(
            onClick = { viewModel.resumeLastLesson() },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("java_resume_lesson_button")
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = "Continue lesson", tint = Color(0xFF0F172A), modifier = Modifier.size(18.dp))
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

    // Workspace Tiles
    item {
      Text(
        text = "Java Learning Workspace",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF0F172A)
      )
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          JavaHomeTile(
            title = "Complete Java Tutorial",
            subtitle = "${viewModel.allLessons.size} Structured Lessons",
            icon = Icons.AutoMirrored.Filled.MenuBook,
            accent = Color(0xFFD97706),
            onClick = { onOpenTab(JavaCourseTab.LESSONS) },
            modifier = Modifier.weight(1f).testTag("java_home_tile_lessons")
          )
          JavaHomeTile(
            title = "100 Practical Programs",
            subtitle = "Basic to Collections & NIO",
            icon = Icons.Default.Code,
            accent = Color(0xFFEA580C),
            onClick = { onOpenTab(JavaCourseTab.PROGRAMS) },
            modifier = Modifier.weight(1f).testTag("java_home_tile_programs")
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          JavaHomeTile(
            title = "10 Mini Projects",
            subtitle = "Banking, Chat, Library Apps",
            icon = Icons.Default.RocketLaunch,
            accent = Color(0xFF059669),
            onClick = { onOpenTab(JavaCourseTab.PROJECTS) },
            modifier = Modifier.weight(1f).testTag("java_home_tile_projects")
          )
          JavaHomeTile(
            title = "12 Java Frameworks",
            subtitle = "Spring Boot, Hibernate, JUnit",
            icon = Icons.Default.Hub,
            accent = Color(0xFF2563EB),
            onClick = { onOpenTab(JavaCourseTab.FRAMEWORKS) },
            modifier = Modifier.weight(1f).testTag("java_home_tile_frameworks")
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          JavaHomeTile(
            title = "Coding Practice",
            subtitle = "12 Graded Challenges",
            icon = Icons.Default.LaptopMac,
            accent = Color(0xFF7C3AED),
            onClick = { onOpenTab(JavaCourseTab.PRACTICE) },
            modifier = Modifier.weight(1f).testTag("java_home_tile_practice")
          )
          JavaHomeTile(
            title = "45 Java Quizzes",
            subtitle = "Beginner to Advanced MCQs",
            icon = Icons.Default.Quiz,
            accent = Color(0xFFB45309),
            onClick = { onOpenTab(JavaCourseTab.QUIZ) },
            modifier = Modifier.weight(1f).testTag("java_home_tile_quiz")
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          JavaHomeTile(
            title = "${viewModel.allInterviewQuestions.size} Interview Q&A",
            subtitle = "${viewModel.interviewCategories.size - 1} Core & JVM Topics",
            icon = Icons.Default.QuestionAnswer,
            accent = Color(0xFFE11D48),
            onClick = { onOpenTab(JavaCourseTab.INTERVIEW) },
            modifier = Modifier.weight(1f).testTag("java_home_tile_interview")
          )
          JavaHomeTile(
            title = "Real Java Compiler",
            subtitle = "Syntax Highlight + Batch Stdin",
            icon = Icons.Default.Terminal,
            accent = Color(0xFF0F172A),
            onClick = { onOpenTab(JavaCourseTab.COMPILER) },
            modifier = Modifier.weight(1f).testTag("java_home_tile_compiler")
          )
        }
      }
    }

    // Syllabus Roadmap
    item {
      Text(
        text = "Java Syllabus Roadmap (${viewModel.allLessons.size} Lessons)",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF0F172A)
      )
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        JavaLevelCard(
          level = JavaLevel.BEGINNER,
          description = "Java History, JVM/JDK, Syntax, Data Types, Operators, Scanner & Control Flow (48 Lessons)",
          completed = viewModel.completedLessonsCountForLevel(JavaLevel.BEGINNER),
          total = viewModel.totalLessonsForLevel(JavaLevel.BEGINNER),
          accent = Color(0xFFD97706),
          onClick = { viewModel.openLevelFromHome(JavaLevel.BEGINNER) }
        )
        JavaLevelCard(
          level = JavaLevel.INTERMEDIATE,
          description = "Arrays, Strings, Methods, Recursion, OOP Pillars, Inheritance, Polymorphism & Interfaces (40 Lessons)",
          completed = viewModel.completedLessonsCountForLevel(JavaLevel.INTERMEDIATE),
          total = viewModel.totalLessonsForLevel(JavaLevel.INTERMEDIATE),
          accent = Color(0xFF059669),
          onClick = { viewModel.openLevelFromHome(JavaLevel.INTERMEDIATE) }
        )
        JavaLevelCard(
          level = JavaLevel.ADVANCED,
          description = "Exceptions, Collections, Generics, Streams, Virtual Threads, NIO, JDBC, Security & Java 25/27 (100 Lessons)",
          completed = viewModel.completedLessonsCountForLevel(JavaLevel.ADVANCED),
          total = viewModel.totalLessonsForLevel(JavaLevel.ADVANCED),
          accent = Color(0xFF7C3AED),
          onClick = { viewModel.openLevelFromHome(JavaLevel.ADVANCED) }
        )
      }
    }

    // Complete 25-Topic Introduction
    item {
      Text(
        text = "Complete Introduction to Java (${info.introTopics.size} Topics)",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF0F172A),
        modifier = Modifier.testTag("java_intro_section_header")
      )
    }

    items(info.introTopics, key = { it.id }) { topic ->
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("java_intro_card_${topic.number}")
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFFEF3C7)) {
              Text(
                text = "#${topic.number}",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF9A3412),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = topic.title, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = Color(0xFF0F172A))
          }
          Text(text = topic.summary, fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF334155))
          topic.keyPoints.forEach { pt -> JavaBulletPoint(text = pt) }
        }
      }
    }

    // Java Versions Timeline + LTS vs Non-LTS
    item {
      JavaSectionCard(
        title = "Java Releases (Java 8, 11, 17, 21, 25 LTS & Java 27)",
        icon = Icons.Default.History,
        accent = Color(0xFFD97706)
      ) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFFFFBEB),
          border = BorderStroke(1.dp, Color(0xFFFDE68A)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Text("LTS vs Non-LTS Feature Releases", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF9A3412))
            Spacer(modifier = Modifier.height(4.dp))
            Text(info.ltsExplanation, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF78350F))
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
        info.versionsTimeline.forEach { ver ->
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (ver.isLts) Color(0xFFFEF3C7) else Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, if (ver.isLts) Color(0xFFF59E0B) else Color(0xFFE2E8F0)),
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 4.dp)
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(ver.version, fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
                Text("${ver.statusLabel} • ${ver.releaseDate}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (ver.isLts) Color(0xFF9A3412) else Color(0xFF475569))
              }
              Spacer(modifier = Modifier.height(4.dp))
              ver.highlights.forEach { JavaBulletPoint(text = it) }
            }
          }
        }
      }
    }

    // Java SE, Jakarta EE, Java ME
    item {
      JavaSectionCard(
        title = "Java Editions (SE, Jakarta EE & ME)",
        icon = Icons.Default.Layers,
        accent = Color(0xFF2563EB)
      ) {
        info.editions.forEachIndexed { idx, row ->
          if (idx > 0) HorizontalDivider(color = Color(0xFFF1F5F9), modifier = Modifier.padding(vertical = 6.dp))
          Text("${row.edition} — ${row.fullName}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
          Text("Use: ${row.primaryUse}", fontSize = 12.5.sp, color = Color(0xFF334155))
          Text("APIs: ${row.keyTechnologies}", fontSize = 12.sp, color = Color(0xFF1E40AF))
        }
      }
    }

    // JDK / JRE / JVM & Architecture
    item {
      JavaSectionCard(
        title = "JDK, JRE, JVM & Execution Pipeline",
        icon = Icons.Default.Build,
        accent = Color(0xFF059669)
      ) {
        info.jdkJreJvmBreakdown.forEach { (title, desc) ->
          Column(modifier = Modifier.padding(vertical = 3.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF065F46))
            Text(desc, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF334155))
          }
        }
        HorizontalDivider(color = Color(0xFFF1F5F9), modifier = Modifier.padding(vertical = 8.dp))
        Text("JVM Architecture Subsystems", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
        info.jvmArchitectureSteps.forEach { (title, desc) ->
          JavaBulletPoint(text = "$title: $desc")
        }
      }
    }

    // Java vs JavaScript
    item {
      JavaSectionCard(
        title = "Java vs JavaScript",
        icon = Icons.AutoMirrored.Filled.CompareArrows,
        accent = Color(0xFF7C3AED)
      ) {
        info.javaVsJavascript.forEachIndexed { idx, row ->
          if (idx > 0) HorizontalDivider(color = Color(0xFFF1F5F9), modifier = Modifier.padding(vertical = 6.dp))
          Text(row.aspect, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
          Text("Java: ${row.javaDetail}", fontSize = 12.sp, color = Color(0xFF9A3412), fontWeight = FontWeight.SemiBold)
          Text("JavaScript: ${row.javascriptDetail}", fontSize = 12.sp, color = Color(0xFF475569))
        }
      }
    }

    // Features, Pros/Cons, Apps, Careers, Why Students Learn, JDK Setup
    item {
      JavaSectionCard(
        title = "Features, Pros & Cons, Careers & Setup",
        icon = Icons.AutoMirrored.Filled.TrendingUp,
        accent = Color(0xFFE11D48)
      ) {
        Text("Key Features", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
        info.features.forEach { (t, d) -> JavaBulletPoint(text = "$t: $d") }
        Spacer(modifier = Modifier.height(8.dp))
        Text("Advantages", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF065F46))
        info.advantages.forEach { JavaBulletPoint(text = it) }
        Spacer(modifier = Modifier.height(6.dp))
        Text("Trade-offs / Disadvantages", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF991B1B))
        info.disadvantages.forEach { JavaBulletPoint(text = it) }
        Spacer(modifier = Modifier.height(8.dp))
        Text("Applications", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
        info.applications.forEach { (d, ex) -> JavaBulletPoint(text = "$d: $ex") }
        Spacer(modifier = Modifier.height(8.dp))
        Text("Career Opportunities", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF1E40AF))
        info.careerOpportunities.forEach { (r, desc) -> JavaBulletPoint(text = "$r: $desc") }
        Spacer(modifier = Modifier.height(8.dp))
        Text("Why Students Should Learn Java", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
        info.whyStudentsLearn.forEach { JavaBulletPoint(text = it) }
        Spacer(modifier = Modifier.height(8.dp))
        Text("JDK 25 LTS & IDE Setup", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF9A3412))
        info.jdkAndIdeSetup.forEach { (h, d) -> JavaBulletPoint(text = "$h: $d") }
      }
    }

    item { Spacer(modifier = Modifier.height(18.dp)) }
  }
}

@Composable
private fun JavaHomeTile(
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
private fun JavaLevelCard(
  level: JavaLevel,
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
      .testTag("java_home_level_${level.name.lowercase()}")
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
private fun JavaSectionCard(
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
private fun JavaBulletPoint(text: String) {
  Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.Top) {
    Text(text = "• ", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF475569))
    Text(text = text, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF475569))
  }
}
