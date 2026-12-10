package com.example.ui.screens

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.PythonCourseTab
import com.example.ui.viewmodel.PythonCourseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PythonCourseHubScreen(
  initialTab: PythonCourseTab = PythonCourseTab.HOME,
  initialLessonId: String? = null,
  onNavigateBack: () -> Unit,
  pythonCourseViewModel: PythonCourseViewModel = viewModel(),
  modifier: Modifier = Modifier
) {
  var initialTabApplied by rememberSaveable(initialTab, initialLessonId) { mutableStateOf(false) }
  LaunchedEffect(initialTab, initialLessonId) {
    if (!initialTabApplied) {
      if (initialLessonId != null) {
        pythonCourseViewModel.openLesson(initialLessonId)
      } else {
        pythonCourseViewModel.selectTab(initialTab)
      }
      initialTabApplied = true
    }
  }

  val uiState by pythonCourseViewModel.uiState.collectAsStateWithLifecycle()
  val completionPercent = pythonCourseViewModel.overallCompletionPercent()

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = Color(0xFFF6F8FC),
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Pbrain • Complete Python Course",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = Color(0xFF0F172A)
            )
            Text(
              text = "${pythonCourseViewModel.allLessons.size} Lessons • ${pythonCourseViewModel.allPrograms.size} Programs • ${pythonCourseViewModel.miniProjects.size} Projects • ${pythonCourseViewModel.allInterviewQuestions.size} Q&As",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF64748B)
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = onNavigateBack,
            modifier = Modifier.testTag("py_course_back_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back to Home"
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
      PythonProgressSummaryStrip(
        completionPercent = completionPercent,
        completedLessons = uiState.progress.completedLessonIds.size,
        totalLessons = pythonCourseViewModel.allLessons.size,
        completedPrograms = uiState.progress.completedProgramIds.size,
        totalPrograms = pythonCourseViewModel.allPrograms.size,
        completedProjects = uiState.progress.completedProjectIds.size,
        totalProjects = pythonCourseViewModel.miniProjects.size,
        solvedPractice = uiState.progress.solvedPracticeIds.size,
        totalPractice = pythonCourseViewModel.practiceProblems.size,
        correctQuizzes = uiState.progress.correctQuizIds.size,
        totalQuizzes = pythonCourseViewModel.allQuizQuestions.size
      )

      ScrollableTabRow(
        selectedTabIndex = PythonCourseTab.entries.indexOf(uiState.activeTab),
        containerColor = Color.White,
        contentColor = Color(0xFF059669),
        edgePadding = 12.dp,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("py_course_tabs")
      ) {
        PythonCourseTab.entries.forEach { tab ->
          val selected = uiState.activeTab == tab
          Tab(
            selected = selected,
            onClick = { pythonCourseViewModel.selectTab(tab) },
            text = {
              Text(
                text = tab.label,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 13.5.sp
              )
            },
            modifier = Modifier.testTag("py_tab_${tab.name.lowercase()}")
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
            PythonCourseTab.HOME -> {
              PythonHomeTab(
                viewModel = pythonCourseViewModel,
                uiState = uiState,
                onOpenTab = { pythonCourseViewModel.selectTab(it) }
              )
            }
            PythonCourseTab.LESSONS -> {
              PythonLessonsTab(
                viewModel = pythonCourseViewModel,
                uiState = uiState
              )
            }
            PythonCourseTab.PROGRAMS -> {
              PythonProgramsTab(
                viewModel = pythonCourseViewModel,
                uiState = uiState
              )
            }
            PythonCourseTab.PROJECTS -> {
              PythonMiniProjectsTab(
                viewModel = pythonCourseViewModel,
                uiState = uiState
              )
            }
            PythonCourseTab.PRACTICE -> {
              PythonPracticeTab(
                viewModel = pythonCourseViewModel,
                uiState = uiState
              )
            }
            PythonCourseTab.QUIZ -> {
              PythonQuizTab(
                viewModel = pythonCourseViewModel,
                uiState = uiState
              )
            }
            PythonCourseTab.INTERVIEW -> {
              PythonInterviewTab(
                viewModel = pythonCourseViewModel,
                uiState = uiState
              )
            }
            PythonCourseTab.COMPILER -> {
              PythonCompilerTab(
                viewModel = pythonCourseViewModel,
                uiState = uiState
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PythonProgressSummaryStrip(
  completionPercent: Int,
  completedLessons: Int,
  totalLessons: Int,
  completedPrograms: Int,
  totalPrograms: Int,
  completedProjects: Int,
  totalProjects: Int,
  solvedPractice: Int,
  totalPractice: Int,
  correctQuizzes: Int,
  totalQuizzes: Int
) {
  Card(
    shape = RoundedCornerShape(0.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    modifier = Modifier
      .fillMaxWidth()
      .background(Color.White)
      .testTag("py_course_progress_strip")
  ) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Python Progress: $completionPercent% Complete",
          fontSize = 12.5.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF0F172A)
        )
        Text(
          text = "Lessons $completedLessons/$totalLessons • Progs $completedPrograms/$totalPrograms • Proj $completedProjects/$totalProjects • Quiz $correctQuizzes/$totalQuizzes",
          fontSize = 10.sp,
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
