package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Translate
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
import com.example.model.CCourseTab
import com.example.ui.viewmodel.CCourseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CCourseHubScreen(
  initialTab: CCourseTab = CCourseTab.HOME,
  initialLessonId: String? = null,
  onNavigateBack: () -> Unit,
  cCourseViewModel: CCourseViewModel = viewModel(),
  modifier: Modifier = Modifier
) {
  var initialTabApplied by rememberSaveable(initialTab, initialLessonId) { mutableStateOf(false) }
  LaunchedEffect(initialTab, initialLessonId) {
    if (!initialTabApplied) {
      if (initialLessonId != null) {
        cCourseViewModel.openLesson(initialLessonId)
      } else {
        cCourseViewModel.selectTab(initialTab)
      }
      initialTabApplied = true
    }
  }

  val uiState by cCourseViewModel.uiState.collectAsStateWithLifecycle()
  val completionPercent = cCourseViewModel.overallCompletionPercent()

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = Color(0xFFF6F8FC),
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Pbrain • Complete C Course",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = Color(0xFF0F172A)
            )
            Text(
              text = "${cCourseViewModel.allLessons.size} Lessons • ${cCourseViewModel.allStructuredPrograms.size} Programs • ${cCourseViewModel.miniProjects.size} Projects • GCC",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF64748B)
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = onNavigateBack,
            modifier = Modifier.testTag("c_course_back_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back to Home"
            )
          }
        },
        actions = {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (uiState.showKannadaMeanings) Color(0xFFFEF3C7) else Color(0xFFF1F5F9),
            border = BorderStroke(
              1.dp,
              if (uiState.showKannadaMeanings) Color(0xFFF59E0B) else Color(0xFFE2E8F0)
            ),
            modifier = Modifier
              .padding(end = 12.dp)
              .clip(RoundedCornerShape(18.dp))
              .clickable { cCourseViewModel.toggleKannadaMeanings() }
              .testTag("toggle_kannada_button")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.Translate,
                contentDescription = "Toggle Kannada explanations",
                tint = if (uiState.showKannadaMeanings) Color(0xFFB45309) else Color(0xFF64748B),
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = if (uiState.showKannadaMeanings) "ಕನ್ನಡ ON" else "ಕನ್ನಡ OFF",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (uiState.showKannadaMeanings) Color(0xFF92400E) else Color(0xFF475569)
              )
            }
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
      CourseProgressSummaryStrip(
        completionPercent = completionPercent,
        completedLessons = uiState.extendedProgress.completedLessonIds.size,
        totalLessons = cCourseViewModel.allLessons.size,
        completedPrograms = uiState.extendedProgress.completedProgramIds.size,
        totalPrograms = cCourseViewModel.allStructuredPrograms.size,
        completedProjects = uiState.extendedProgress.completedProjectIds.size,
        totalProjects = cCourseViewModel.miniProjects.size,
        solvedQuiz = uiState.extendedProgress.correctQuizIds.size,
        totalQuiz = cCourseViewModel.allQuizQuestions.size
      )

      ScrollableTabRow(
        selectedTabIndex = CCourseTab.entries.indexOf(uiState.activeTab),
        containerColor = Color.White,
        contentColor = Color(0xFF2563EB),
        edgePadding = 12.dp,
        modifier = Modifier.fillMaxWidth().testTag("c_course_tabs")
      ) {
        CCourseTab.entries.forEach { tab ->
          val selected = uiState.activeTab == tab
          Tab(
            selected = selected,
            onClick = { cCourseViewModel.selectTab(tab) },
            text = {
              Text(
                text = tab.label,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 13.5.sp
              )
            },
            modifier = Modifier.testTag("c_tab_${tab.name.lowercase()}")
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
        CCourseTab.HOME -> {
          CHomeTab(
            viewModel = cCourseViewModel,
            uiState = uiState,
            onOpenTab = { cCourseViewModel.selectTab(it) }
          )
        }

        CCourseTab.LESSONS -> {
          CLessonsTab(
            viewModel = cCourseViewModel,
            uiState = uiState
          )
        }

        CCourseTab.PROGRAMS -> {
          CProgramsTab(
            viewModel = cCourseViewModel,
            uiState = uiState
          )
        }

        CCourseTab.PROJECTS -> {
          CMiniProjectsTab(
            viewModel = cCourseViewModel,
            uiState = uiState
          )
        }

        CCourseTab.PRACTICE -> {
          CCodingPracticeTab(
            viewModel = cCourseViewModel,
            uiState = uiState
          )
        }

        CCourseTab.QUIZ -> {
          CQuizTab(
            viewModel = cCourseViewModel,
            uiState = uiState
          )
        }

        CCourseTab.INTERVIEW -> {
          CInterviewTab(
            viewModel = cCourseViewModel,
            uiState = uiState
          )
        }

        CCourseTab.COMPILER -> {
          CCompilerTab(
            compilerState = uiState.compilerState,
            samplePrograms = cCourseViewModel.programs,
            savedPrograms = uiState.progress.savedPrograms,
            onSelectLanguage = { cCourseViewModel.selectCompilerLanguage(it) },
            onCodeChange = { cCourseViewModel.updateCompilerCode(it) },
            onClearCodeClick = { cCourseViewModel.clearCompilerCode() },
            onStdinChange = { cCourseViewModel.updateCompilerStdin(it) },
            onRunClick = { cCourseViewModel.runCompilerCode() },
            onResetClick = { cCourseViewModel.resetCompilerCode() },
            onClearOutputClick = { cCourseViewModel.clearCompilerOutput() },
            onSelectSample = { title, code, stdin ->
              cCourseViewModel.openCodeInCompiler(
                title = title,
                code = code,
                stdin = stdin,
                language = uiState.compilerState.selectedLanguage
              )
            },
            onSaveProgram = { title -> cCourseViewModel.saveCurrentProgram(title) },
            onLoadSavedProgram = { saved -> cCourseViewModel.loadSavedProgram(saved) },
            onDeleteSavedProgram = { id -> cCourseViewModel.deleteSavedProgram(id) },
            onSubmitInteractiveInput = { value -> cCourseViewModel.submitInteractiveInput(value) },
            onSendEof = { cCourseViewModel.sendInteractiveEof() }
          )
        }
          }
        }
      }
    }
  }
}

@Composable
private fun CourseProgressSummaryStrip(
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
      .testTag("c_course_progress_strip")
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
          text = "Lessons $completedLessons/$totalLessons • Progs $completedPrograms/$totalPrograms • Proj $completedProjects/$totalProjects • Quiz $solvedQuiz/$totalQuiz",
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
        color = Color(0xFF2563EB),
        trackColor = Color(0xFFE2E8F0)
      )
    }
  }
}
