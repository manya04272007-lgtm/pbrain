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
import androidx.compose.material.icons.filled.Dataset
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
import com.example.model.DataScienceCourseTab
import com.example.model.DsCodeLanguage
import com.example.model.DsInfoTopic
import com.example.model.DsLevel
import com.example.model.DsModule
import com.example.ui.viewmodel.DataScienceCourseUiState
import com.example.ui.viewmodel.DataScienceCourseViewModel

@Composable
fun DataScienceHomeTab(
  viewModel: DataScienceCourseViewModel,
  uiState: DataScienceCourseUiState,
  onOpenTab: (DataScienceCourseTab) -> Unit,
  modifier: Modifier = Modifier
) {
  val info = viewModel.overviewInfo
  val resumeLesson = viewModel.allLessons.find { it.id == uiState.progress.lastOpenedLessonId }
    ?: viewModel.allLessons.first()
  val remainingLessons = viewModel.remainingLessonsCount()

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("ds_home_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Hero Banner
    item {
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF064E3B)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFF059669)) {
            Text(
              text = "COMPLETE 50-TOPIC DATA SCIENCE & ML TRACK",
              fontSize = 10.5.sp,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
          }
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "Master Complete Data Science",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "${viewModel.allLessons.size} structured lessons from Statistics & Cleaning to Python, R, SQL, Deep Learning & NLP, ${viewModel.allPrograms.size} code programs, ${viewModel.miniProjects.size} portfolio projects, ${viewModel.allQuizQuestions.size} MCQs, interview prep & live Python/R/SQL execution.",
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = Color(0xFFD1FAE5)
          )
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "Completed: ${uiState.progress.completedLessonIds.size} • Remaining: $remainingLessons • Bookmarked: ${uiState.progress.bookmarkedLessonIds.size}",
            fontSize = 11.5.sp,
            color = Color(0xFFA7F3D0),
            fontWeight = FontWeight.SemiBold
          )
          Spacer(modifier = Modifier.height(12.dp))
          Button(
            onClick = { viewModel.resumeLastLesson() },
            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("ds_resume_button")
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = "Resume lesson", tint = Color(0xFF065F46), modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Continue #${resumeLesson.number}: ${resumeLesson.topicName}",
              maxLines = 1,
              fontSize = 12.5.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF065F46)
            )
          }
        }
      }
    }

    // Workspace Tiles
    item {
      Text(
        text = "Data Science Learning Workspace",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF0F172A)
      )
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          DsHomeTile(
            title = "${viewModel.allLessons.size} Full Lessons",
            subtitle = "All 4 Modules Step-by-Step",
            icon = Icons.AutoMirrored.Filled.MenuBook,
            accent = Color(0xFF059669),
            onClick = { onOpenTab(DataScienceCourseTab.LESSONS) },
            modifier = Modifier.weight(1f).testTag("ds_tile_lessons")
          )
          DsHomeTile(
            title = "${viewModel.allPrograms.size} Code Labs",
            subtitle = "Python, R & SQL Programs",
            icon = Icons.Default.Code,
            accent = Color(0xFF0284C7),
            onClick = { onOpenTab(DataScienceCourseTab.PROGRAMS) },
            modifier = Modifier.weight(1f).testTag("ds_tile_programs")
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          DsHomeTile(
            title = "${viewModel.miniProjects.size} End-to-End Projects",
            subtitle = "Churn, Fraud, EDA & NLP",
            icon = Icons.Default.RocketLaunch,
            accent = Color(0xFF7C3AED),
            onClick = { onOpenTab(DataScienceCourseTab.PROJECTS) },
            modifier = Modifier.weight(1f).testTag("ds_tile_projects")
          )
          DsHomeTile(
            title = "Live Code Runner",
            subtitle = "Run Python, R & SQL Queries",
            icon = Icons.Default.Terminal,
            accent = Color(0xFF0F172A),
            onClick = { onOpenTab(DataScienceCourseTab.SANDBOX) },
            modifier = Modifier.weight(1f).testTag("ds_tile_sandbox")
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          DsHomeTile(
            title = "Practice Drills",
            subtitle = "Hands-on Cleaning & ML",
            icon = Icons.Default.LaptopMac,
            accent = Color(0xFF0D9488),
            onClick = { onOpenTab(DataScienceCourseTab.PRACTICE) },
            modifier = Modifier.weight(1f).testTag("ds_tile_practice")
          )
          DsHomeTile(
            title = "${viewModel.allQuizQuestions.size} Quizzes",
            subtitle = "50 Beg • 50 Int • 50 Adv",
            icon = Icons.Default.Quiz,
            accent = Color(0xFFD97706),
            onClick = { onOpenTab(DataScienceCourseTab.QUIZ) },
            modifier = Modifier.weight(1f).testTag("ds_tile_quiz")
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          DsHomeTile(
            title = "${viewModel.allInterviewQuestions.size} Interview Q&A",
            subtitle = "Stats, SQL, ML & Cases",
            icon = Icons.Default.QuestionAnswer,
            accent = Color(0xFF1D4ED8),
            onClick = { onOpenTab(DataScienceCourseTab.INTERVIEW) },
            modifier = Modifier.weight(1f).testTag("ds_tile_interview")
          )
          DsHomeTile(
            title = "Saved Bookmarks",
            subtitle = "${uiState.progress.bookmarkedLessonIds.size} Bookmarked Topics",
            icon = Icons.Default.Bookmark,
            accent = Color(0xFFBE123C),
            onClick = {
              if (!uiState.bookmarkedOnly) viewModel.toggleBookmarkedFilter()
              onOpenTab(DataScienceCourseTab.LESSONS)
            },
            modifier = Modifier.weight(1f).testTag("ds_tile_bookmarks")
          )
        }
      }
    }

    // Structured Syllabus Modules
    item {
      Text(
        text = "4 Structured Syllabus Modules (Topics 1 -> 50)",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF0F172A)
      )
    }

    items(DsModule.entries) { module ->
      val done = viewModel.completedLessonsCountForModule(module)
      val total = viewModel.totalLessonsForModule(module)
      val accent = when (module) {
        DsModule.FOUNDATIONS -> Color(0xFF059669)
        DsModule.MATH_STATS -> Color(0xFF2563EB)
        DsModule.PROGRAMMING_VIZ -> Color(0xFF7C3AED)
        DsModule.ML_AI_PROJECTS -> Color(0xFFD97706)
      }
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
        modifier = Modifier
          .fillMaxWidth()
          .clickable { viewModel.openModuleFromHome(module) }
          .testTag("ds_home_module_${module.name.lowercase()}")
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(module.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF0F172A), modifier = Modifier.weight(1f))
            Text("$done / $total Done", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = accent)
          }
          LinearProgressIndicator(
            progress = { if (total == 0) 0f else (done.toFloat() / total).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
            color = accent,
            trackColor = Color(0xFFE2E8F0)
          )
        }
      }
    }

    // Difficulty Level Jump Card
    item {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Filter Course by Experience Level", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF0F172A))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DsLevel.entries.forEach { lvl ->
              OutlinedButton(
                onClick = { viewModel.openLevelFromHome(lvl) },
                contentPadding = PaddingValues(6.dp),
                modifier = Modifier.weight(1f).testTag("ds_home_level_${lvl.name.lowercase()}")
              ) {
                Text(
                  text = "${lvl.label} (${viewModel.totalLessonsForLevel(lvl)})",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.SemiBold
                )
              }
            }
          }
        }
      }
    }

    // Overview Topics
    item {
      DsSectionTitleRow(
        icon = Icons.Default.Dataset,
        title = "Data Science Introduction & Scope",
        color = Color(0xFF065F46)
      )
    }
    items(info.introHighlights, key = { it.id }) { topic ->
      DsInfoTopicCard(topic = topic, badgeText = "FOUNDATIONS", accent = Color(0xFF059669))
    }

    item {
      DsSectionTitleRow(
        icon = Icons.Default.History,
        title = "History & Evolution of Data Science",
        color = Color(0xFF1D4ED8)
      )
    }
    item {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFDBEAFE)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          info.historyTimeline.forEachIndexed { idx, entry ->
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text("${entry.era} • ${entry.milestone}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1D4ED8))
              Text(entry.details, fontSize = 12.5.sp, color = Color(0xFF334155))
            }
            if (idx < info.historyTimeline.lastIndex) HorizontalDivider(color = Color(0xFFF1F5F9))
          }
        }
      }
    }

    item {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("CRISP-DM 6-Stage Data Science Life Cycle", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF065F46))
          info.lifecycleStages.forEach { (stage, desc) ->
            Column {
              Text(stage, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF059669))
              Text(desc, fontSize = 12.5.sp, color = Color(0xFF334155))
            }
          }
        }
      }
    }

    items(info.roleResponsibilities, key = { it.id }) { topic ->
      DsInfoTopicCard(topic = topic, badgeText = "CAREER ROLES", accent = Color(0xFF7C3AED))
    }

    item {
      DsSectionTitleRow(
        icon = Icons.AutoMirrored.Filled.CompareArrows,
        title = "Python vs R vs SQL in Data Science",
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
          info.stackComparison.forEachIndexed { idx, row ->
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Text(row.tool, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF065F46))
              Text("Primary Role: ${row.primaryRole}", fontSize = 12.sp, color = Color(0xFF334155))
              Text("Strength: ${row.strength}", fontSize = 12.sp, color = Color(0xFF475569))
              Text("Ideal For: ${row.idealUseCase}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1D4ED8))
            }
            if (idx < info.stackComparison.lastIndex) HorizontalDivider(color = Color(0xFFF1F5F9))
          }
          HorizontalDivider(color = Color(0xFFE2E8F0))
          Text("Quick End-to-End Analytics Pipeline", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
          DsDarkCodeCard(label = "pipeline.py", code = info.samplePipelinePython, language = DsCodeLanguage.PYTHON)
          Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFECFDF5), modifier = Modifier.fillMaxWidth()) {
            Text(
              text = "Output: ${info.samplePipelineOutput}",
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              color = Color(0xFF065F46),
              modifier = Modifier.padding(10.dp)
            )
          }
          Button(
            onClick = { viewModel.openInLiveRunner("Quick Data Pipeline", DsCodeLanguage.PYTHON, info.samplePipelinePython) },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().testTag("ds_home_run_pipeline_btn")
          ) {
            Text("Run Pipeline in Live Code Runner", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

@Composable
private fun DsHomeTile(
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
private fun DsSectionTitleRow(icon: ImageVector, title: String, color: Color) {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
  }
}

@Composable
private fun DsInfoTopicCard(topic: DsInfoTopic, badgeText: String, accent: Color) {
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
