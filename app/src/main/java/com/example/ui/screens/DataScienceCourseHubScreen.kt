package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.CompilerLanguage
import com.example.model.DataScienceCourseTab
import com.example.model.DsCodeLanguage
import com.example.ui.components.highlightSyntax
import com.example.ui.viewmodel.DataScienceCourseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataScienceCourseHubScreen(
  initialTab: DataScienceCourseTab = DataScienceCourseTab.HOME,
  initialLessonId: String? = null,
  onNavigateBack: () -> Unit,
  dsViewModel: DataScienceCourseViewModel = viewModel(),
  modifier: Modifier = Modifier
) {
  var initialTabApplied by rememberSaveable(initialTab, initialLessonId) { mutableStateOf(false) }
  LaunchedEffect(initialTab, initialLessonId) {
    if (!initialTabApplied) {
      if (initialLessonId != null) {
        dsViewModel.openLesson(initialLessonId)
      } else {
        dsViewModel.selectTab(initialTab)
      }
      initialTabApplied = true
    }
  }

  val uiState by dsViewModel.uiState.collectAsStateWithLifecycle()
  val completionPercent = dsViewModel.overallCompletionPercent()

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = Color(0xFFF6F8FC),
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Pbrain • Data Science",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = Color(0xFF0F172A)
            )
            Text(
              text = "${dsViewModel.allLessons.size} Topics • Python, R & SQL • ${dsViewModel.allQuizQuestions.size} Quizzes",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF64748B)
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = onNavigateBack,
            modifier = Modifier.testTag("ds_back_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back to Home"
            )
          }
        },
        actions = {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFD1FAE5),
            modifier = Modifier.padding(end = 12.dp)
          ) {
            Text(
              text = "Python • R • SQL",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF065F46),
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
      )
    }
  ) { paddingValues ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
    ) {
      DsProgressSummaryStrip(
        completionPercent = completionPercent,
        completedLessons = uiState.progress.completedLessonIds.size,
        totalLessons = dsViewModel.allLessons.size,
        completedPrograms = uiState.progress.completedProgramIds.size,
        totalPrograms = dsViewModel.allPrograms.size,
        completedProjects = uiState.progress.completedProjectIds.size,
        totalProjects = dsViewModel.miniProjects.size,
        solvedQuiz = uiState.progress.correctQuizIds.size,
        totalQuiz = dsViewModel.allQuizQuestions.size
      )

      ScrollableTabRow(
        selectedTabIndex = DataScienceCourseTab.entries.indexOf(uiState.activeTab),
        containerColor = Color.White,
        contentColor = Color(0xFF059669),
        edgePadding = 12.dp,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("ds_course_tabs")
      ) {
        DataScienceCourseTab.entries.forEach { tab ->
          val selected = uiState.activeTab == tab
          Tab(
            selected = selected,
            onClick = { dsViewModel.selectTab(tab) },
            text = {
              Text(
                text = tab.label,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 13.5.sp
              )
            },
            modifier = Modifier.testTag("ds_tab_${tab.name.lowercase()}")
          )
        }
      }

      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
      ) {
        Box(
          modifier = Modifier
            .widthIn(max = 1280.dp)
            .fillMaxSize()
        ) {
          when (uiState.activeTab) {
            DataScienceCourseTab.HOME -> DataScienceHomeTab(
              viewModel = dsViewModel,
              uiState = uiState,
              onOpenTab = { dsViewModel.selectTab(it) }
            )
            DataScienceCourseTab.LESSONS -> DataScienceLessonsTab(
              viewModel = dsViewModel,
              uiState = uiState
            )
            DataScienceCourseTab.PROGRAMS -> DataScienceProgramsTab(
              viewModel = dsViewModel,
              uiState = uiState
            )
            DataScienceCourseTab.PROJECTS -> DataScienceProjectsTab(
              viewModel = dsViewModel,
              uiState = uiState
            )
            DataScienceCourseTab.PRACTICE -> DataSciencePracticeTab(
              viewModel = dsViewModel,
              uiState = uiState
            )
            DataScienceCourseTab.QUIZ -> DataScienceQuizTab(
              viewModel = dsViewModel,
              uiState = uiState
            )
            DataScienceCourseTab.INTERVIEW -> DataScienceInterviewTab(
              viewModel = dsViewModel,
              uiState = uiState
            )
            DataScienceCourseTab.SANDBOX -> DataScienceSandboxTab(
              viewModel = dsViewModel,
              uiState = uiState
            )
          }
        }
      }
    }
  }
}

@Composable
private fun DsProgressSummaryStrip(
  completionPercent: Int,
  completedLessons: Int,
  totalLessons: Int,
  completedPrograms: Int,
  totalPrograms: Int,
  completedProjects: Int,
  totalProjects: Int,
  solvedQuiz: Int,
  totalQuiz: Int
) {
  Card(
    shape = RoundedCornerShape(0.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    modifier = Modifier
      .fillMaxWidth()
      .background(Color.White)
      .testTag("ds_progress_strip")
  ) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Course Progress: $completionPercent% Complete",
          fontSize = 12.5.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF0F172A)
        )
        Text(
          text = "Topics $completedLessons/$totalLessons • Code $completedPrograms/$totalPrograms • Proj $completedProjects/$totalProjects • Quiz $solvedQuiz/$totalQuiz",
          fontSize = 11.sp,
          color = Color(0xFF64748B)
        )
      }
      Spacer(modifier = Modifier.height(6.dp))
      LinearProgressIndicator(
        progress = { (completionPercent / 100f).coerceIn(0f, 1f) },
        modifier = Modifier
          .fillMaxWidth()
          .height(7.dp)
          .clip(RoundedCornerShape(4.dp)),
        color = Color(0xFF059669),
        trackColor = Color(0xFFE2E8F0)
      )
    }
  }
}

@Composable
fun DsDarkCodeCard(
  label: String,
  code: String,
  language: DsCodeLanguage,
  modifier: Modifier = Modifier
) {
  val labelColor = when (language) {
    DsCodeLanguage.PYTHON -> Color(0xFF34D399)
    DsCodeLanguage.R -> Color(0xFF60A5FA)
  }
  val syntaxLang = when (language) {
    DsCodeLanguage.PYTHON -> CompilerLanguage.PYTHON
    DsCodeLanguage.R -> CompilerLanguage.R
  }

  Surface(
    shape = RoundedCornerShape(10.dp),
    color = Color(0xFF0F172A),
    border = BorderStroke(1.dp, Color(0xFF1E293B)),
    modifier = modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Text(
        text = label,
        fontSize = 10.5.sp,
        fontWeight = FontWeight.Bold,
        color = labelColor
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = highlightSyntax(code, syntaxLang),
        fontFamily = FontFamily.Monospace,
        fontSize = 12.sp,
        lineHeight = 18.sp
      )
    }
  }
}
