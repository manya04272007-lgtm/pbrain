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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.MLCourseTab
import com.example.ui.viewmodel.MLCourseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MLCourseHubScreen(
  initialTab: MLCourseTab = MLCourseTab.HOME,
  initialLessonId: String? = null,
  initialProjectId: String? = null,
  onNavigateBack: () -> Unit,
  mlCourseViewModel: MLCourseViewModel = viewModel(),
  modifier: Modifier = Modifier
) {
  var initialApplied by rememberSaveable(initialTab, initialLessonId, initialProjectId) { mutableStateOf(false) }
  LaunchedEffect(initialTab, initialLessonId, initialProjectId) {
    if (!initialApplied) {
      when {
        initialLessonId != null -> mlCourseViewModel.openLesson(initialLessonId)
        initialProjectId != null -> mlCourseViewModel.openProject(initialProjectId)
        else -> mlCourseViewModel.selectTab(initialTab)
      }
      initialApplied = true
    }
  }

  val uiState by mlCourseViewModel.uiState.collectAsStateWithLifecycle()
  val completionPercent = mlCourseViewModel.overallCompletionPercent()

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = Color(0xFFF6F8FC),
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Pbrain • Complete ML Course",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = Color(0xFF0F172A)
            )
            Text(
              text = "${mlCourseViewModel.allLessons.size} Lessons • ${mlCourseViewModel.allPrograms.size} Programs • ${mlCourseViewModel.practicalProjects.size} Projects • ${mlCourseViewModel.allInterviewQuestions.size} Q&As",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF64748B)
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = onNavigateBack,
            modifier = Modifier.testTag("ml_course_back_button")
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
            color = Color(0xFFFFE4E6),
            modifier = Modifier.padding(end = 12.dp)
          ) {
            Text(
              text = "Python ML",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF9F1239),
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
      MLCourseProgressSummaryStrip(
        completionPercent = completionPercent,
        completedLessons = uiState.progress.completedLessonIds.size,
        totalLessons = mlCourseViewModel.allLessons.size,
        completedPrograms = uiState.progress.completedProgramIds.size,
        totalPrograms = mlCourseViewModel.allPrograms.size,
        completedProjects = uiState.progress.completedProjectIds.size,
        totalProjects = mlCourseViewModel.practicalProjects.size,
        correctQuizzes = uiState.progress.correctQuizIds.size,
        totalQuizzes = mlCourseViewModel.allQuizQuestions.size
      )

      ScrollableTabRow(
        selectedTabIndex = MLCourseTab.entries.indexOf(uiState.activeTab),
        containerColor = Color.White,
        contentColor = Color(0xFFE11D48),
        edgePadding = 12.dp,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("ml_course_tabs")
      ) {
        MLCourseTab.entries.forEach { tab ->
          val selected = uiState.activeTab == tab
          Tab(
            selected = selected,
            onClick = { mlCourseViewModel.selectTab(tab) },
            text = {
              Text(
                text = tab.label,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 13.5.sp
              )
            },
            modifier = Modifier.testTag("ml_tab_${tab.name.lowercase()}")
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
            MLCourseTab.HOME -> {
              MLHomeTab(
                viewModel = mlCourseViewModel,
                uiState = uiState,
                onOpenTab = { mlCourseViewModel.selectTab(it) }
              )
            }
            MLCourseTab.LESSONS -> {
              MLLessonsTab(
                viewModel = mlCourseViewModel,
                uiState = uiState
              )
            }
            MLCourseTab.PROGRAMS -> {
              MLProgramsTab(
                viewModel = mlCourseViewModel,
                uiState = uiState
              )
            }
            MLCourseTab.PROJECTS -> {
              MLProjectsTab(
                viewModel = mlCourseViewModel,
                uiState = uiState
              )
            }
            MLCourseTab.PRACTICE -> {
              MLPracticeTab(
                viewModel = mlCourseViewModel,
                uiState = uiState
              )
            }
            MLCourseTab.QUIZ -> {
              MLQuizTab(
                viewModel = mlCourseViewModel,
                uiState = uiState
              )
            }
            MLCourseTab.INTERVIEW -> {
              MLInterviewTab(
                viewModel = mlCourseViewModel,
                uiState = uiState
              )
            }
            MLCourseTab.COMPILER -> {
              MLCompilerTab(
                viewModel = mlCourseViewModel,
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
private fun MLCourseProgressSummaryStrip(
  completionPercent: Int,
  completedLessons: Int,
  totalLessons: Int,
  completedPrograms: Int,
  totalPrograms: Int,
  completedProjects: Int,
  totalProjects: Int,
  correctQuizzes: Int,
  totalQuizzes: Int
) {
  Card(
    shape = RoundedCornerShape(0.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    modifier = Modifier
      .fillMaxWidth()
      .background(Color.White)
      .testTag("ml_course_progress_strip")
  ) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "ML Progress: $completionPercent% Complete",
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
        color = Color(0xFFE11D48),
        trackColor = Color(0xFFE2E8F0)
      )
    }
  }
}
