package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Terminal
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.LinuxCourseTab
import com.example.ui.viewmodel.LinuxCourseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LinuxCourseHubScreen(
  initialTab: LinuxCourseTab = LinuxCourseTab.HOME,
  initialLessonId: String? = null,
  initialProjectId: String? = null,
  onNavigateBack: () -> Unit,
  onOpenCliSimulator: () -> Unit = {},
  linuxCourseViewModel: LinuxCourseViewModel = viewModel(),
  modifier: Modifier = Modifier
) {
  var initialApplied by rememberSaveable(initialTab, initialLessonId, initialProjectId) { mutableStateOf(false) }
  LaunchedEffect(initialTab, initialLessonId, initialProjectId) {
    if (!initialApplied) {
      when {
        initialLessonId != null -> linuxCourseViewModel.openLesson(initialLessonId)
        initialProjectId != null -> linuxCourseViewModel.openProject(initialProjectId)
        else -> linuxCourseViewModel.selectTab(initialTab)
      }
      initialApplied = true
    }
  }

  val uiState by linuxCourseViewModel.uiState.collectAsStateWithLifecycle()
  val completionPercent = linuxCourseViewModel.overallCompletionPercent()

  BackHandler {
    if (uiState.activeTab != LinuxCourseTab.HOME) {
      linuxCourseViewModel.selectTab(LinuxCourseTab.HOME)
    } else {
      onNavigateBack()
    }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Pbrain • Linux Course",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "${linuxCourseViewModel.allLessons.size} Topics • ${linuxCourseViewModel.allPrograms.size} Programs • ${linuxCourseViewModel.allProjects.size} Projects",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = onNavigateBack,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("linux_course_back_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back to Home"
            )
          }
        },
        actions = {
          IconButton(
            onClick = onOpenCliSimulator,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("linux_hub_cli_sim_action")
          ) {
            Icon(
              imageVector = Icons.Default.Terminal,
              contentDescription = "Open CLI Practice Simulator",
              tint = MaterialTheme.colorScheme.secondary
            )
          }
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.padding(end = 10.dp)
          ) {
            Text(
              text = "Bash & GCC",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
      )
    }
  ) { paddingValues ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
    ) {
      LinuxCourseProgressStrip(
        completionPercent = completionPercent,
        completedLessons = uiState.progress.completedLessonIds.size,
        totalLessons = linuxCourseViewModel.allLessons.size,
        completedPrograms = uiState.progress.completedProgramIds.size,
        totalPrograms = linuxCourseViewModel.allPrograms.size,
        completedProjects = uiState.progress.completedProjectIds.size,
        totalProjects = linuxCourseViewModel.allProjects.size,
        correctQuizzes = uiState.progress.correctQuizIds.size,
        totalQuizzes = linuxCourseViewModel.allQuizQuestions.size
      )

      ScrollableTabRow(
        selectedTabIndex = LinuxCourseTab.entries.indexOf(uiState.activeTab),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.secondary,
        edgePadding = 12.dp,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("linux_course_tabs")
      ) {
        LinuxCourseTab.entries.forEach { tab ->
          val selected = uiState.activeTab == tab
          Tab(
            selected = selected,
            onClick = { linuxCourseViewModel.selectTab(tab) },
            text = {
              Text(
                text = tab.label,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 13.sp
              )
            },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("linux_tab_${tab.name.lowercase()}")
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
            LinuxCourseTab.HOME -> LinuxHomeTab(
              viewModel = linuxCourseViewModel,
              uiState = uiState,
              onOpenTab = { linuxCourseViewModel.selectTab(it) },
              onOpenCliSimulator = onOpenCliSimulator
            )
            LinuxCourseTab.LESSONS -> LinuxLessonsTab(linuxCourseViewModel, uiState)
            LinuxCourseTab.COMMANDS -> LinuxCommandsTab(linuxCourseViewModel, uiState)
            LinuxCourseTab.PROGRAMS -> LinuxProgramsTab(linuxCourseViewModel, uiState)
            LinuxCourseTab.PROJECTS -> LinuxProjectsTab(linuxCourseViewModel, uiState)
            LinuxCourseTab.PRACTICE -> LinuxPracticeTab(linuxCourseViewModel, uiState)
            LinuxCourseTab.QUIZ -> LinuxQuizTab(linuxCourseViewModel, uiState)
            LinuxCourseTab.INTERVIEW -> LinuxInterviewTab(linuxCourseViewModel, uiState)
            LinuxCourseTab.COMPILER -> LinuxTerminalTab(
              viewModel = linuxCourseViewModel,
              uiState = uiState,
              onOpenCliSimulator = onOpenCliSimulator
            )
          }
        }
      }
    }
  }
}

@Composable
private fun LinuxCourseProgressStrip(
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
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("linux_course_progress_strip")
  ) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Linux Progress: $completionPercent%",
          fontSize = 12.5.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = "$completedLessons/$totalLessons Topics • $completedPrograms/$totalPrograms Prog • $completedProjects/$totalProjects Proj • $correctQuizzes/$totalQuizzes Quiz",
          fontSize = 10.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
      Spacer(modifier = Modifier.height(6.dp))
      LinearProgressIndicator(
        progress = { (completionPercent / 100f).coerceIn(0f, 1f) },
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(RoundedCornerShape(3.dp)),
        color = MaterialTheme.colorScheme.secondary,
        trackColor = MaterialTheme.colorScheme.surfaceVariant
      )
    }
  }
}
