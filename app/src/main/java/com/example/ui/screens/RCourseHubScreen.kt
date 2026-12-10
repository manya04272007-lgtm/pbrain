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
import com.example.model.RCourseTab
import com.example.ui.viewmodel.RCourseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RCourseHubScreen(
  initialTab: RCourseTab = RCourseTab.HOME,
  initialLessonId: String? = null,
  onNavigateBack: () -> Unit,
  rCourseViewModel: RCourseViewModel = viewModel(),
  modifier: Modifier = Modifier
) {
  var initialTabApplied by rememberSaveable(initialTab, initialLessonId) { mutableStateOf(false) }
  LaunchedEffect(initialTab, initialLessonId) {
    if (!initialTabApplied) {
      if (initialLessonId != null) {
        rCourseViewModel.openLesson(initialLessonId)
      } else {
        rCourseViewModel.selectTab(initialTab)
      }
      initialTabApplied = true
    }
  }

  val uiState by rCourseViewModel.uiState.collectAsStateWithLifecycle()
  val completionPercent = rCourseViewModel.overallCompletionPercent()
  val rAccent = Color(0xFF7C3AED)

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = Color(0xFFF6F8FC),
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Pbrain • Complete R Course",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = Color(0xFF0F172A)
            )
            Text(
              text = "${rCourseViewModel.allLessons.size} Lessons • ${rCourseViewModel.allPrograms.size} Programs • ${rCourseViewModel.allQuizQuestions.size} MCQs • ${rCourseViewModel.allInterviewQuestions.size} Q&As",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF64748B)
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = onNavigateBack,
            modifier = Modifier.testTag("r_course_back_button")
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
      RProgressSummaryStrip(
        completionPercent = completionPercent,
        completedLessons = uiState.progress.completedLessonIds.size,
        totalLessons = rCourseViewModel.allLessons.size,
        completedPrograms = uiState.progress.completedProgramIds.size,
        totalPrograms = rCourseViewModel.allPrograms.size,
        solvedPractice = uiState.progress.solvedPracticeIds.size,
        totalPractice = rCourseViewModel.practiceProblems.size,
        correctQuizzes = uiState.progress.correctQuizIds.size,
        totalQuizzes = rCourseViewModel.allQuizQuestions.size
      )

      ScrollableTabRow(
        selectedTabIndex = RCourseTab.entries.indexOf(uiState.activeTab),
        containerColor = Color.White,
        contentColor = rAccent,
        edgePadding = 12.dp,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("r_course_tabs")
      ) {
        RCourseTab.entries.forEach { tab ->
          val selected = uiState.activeTab == tab
          Tab(
            selected = selected,
            onClick = { rCourseViewModel.selectTab(tab) },
            text = {
              Text(
                text = tab.label,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 13.5.sp
              )
            },
            modifier = Modifier.testTag("r_tab_${tab.name.lowercase()}")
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
            RCourseTab.HOME -> {
              RHomeTab(
                viewModel = rCourseViewModel,
                uiState = uiState,
                onOpenTab = { rCourseViewModel.selectTab(it) }
              )
            }
            RCourseTab.LESSONS -> {
              RLessonsTab(
                viewModel = rCourseViewModel,
                uiState = uiState
              )
            }
            RCourseTab.PROGRAMS -> {
              RProgramsTab(
                viewModel = rCourseViewModel,
                uiState = uiState
              )
            }
            RCourseTab.PRACTICE -> {
              RPracticeTab(
                viewModel = rCourseViewModel,
                uiState = uiState
              )
            }
            RCourseTab.QUIZ -> {
              RQuizTab(
                viewModel = rCourseViewModel,
                uiState = uiState
              )
            }
            RCourseTab.INTERVIEW -> {
              RInterviewTab(
                viewModel = rCourseViewModel,
                uiState = uiState
              )
            }
            RCourseTab.COMPILER -> {
              RCompilerTab(
                viewModel = rCourseViewModel,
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
private fun RProgressSummaryStrip(
  completionPercent: Int,
  completedLessons: Int,
  totalLessons: Int,
  completedPrograms: Int,
  totalPrograms: Int,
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
      .testTag("r_course_progress_strip")
  ) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "R Progress: $completionPercent% Complete",
          fontSize = 12.5.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF0F172A)
        )
        Text(
          text = "Lessons $completedLessons/$totalLessons • Progs $completedPrograms/$totalPrograms • Prac $solvedPractice/$totalPractice • Quiz $correctQuizzes/$totalQuizzes",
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
        color = Color(0xFF7C3AED),
        trackColor = Color(0xFFE2E8F0)
      )
    }
  }
}
