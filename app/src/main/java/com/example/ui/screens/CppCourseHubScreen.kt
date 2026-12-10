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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.CppCourseTab
import com.example.model.CppLevel
import com.example.model.CppProgramCategory
import com.example.ui.viewmodel.CppCourseViewModel
import com.example.ui.viewmodel.CppLessonViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CppCourseHubScreen(
  initialTab: CppCourseTab = CppCourseTab.HOME,
  initialLessonId: String? = null,
  onNavigateBack: () -> Unit,
  cppCourseViewModel: CppCourseViewModel = viewModel(),
  cppLessonViewModel: CppLessonViewModel = viewModel(
    factory = CppLessonViewModel.factory(LocalContext.current)
  ),
  modifier: Modifier = Modifier
) {
  var requestedNavTier by remember { mutableStateOf<CppLevel?>(null) }
  var requestedNavLessonId by remember { mutableStateOf<String?>(initialLessonId) }

  var initialTabApplied by rememberSaveable(initialTab, initialLessonId) { mutableStateOf(false) }
  LaunchedEffect(initialTab, initialLessonId) {
    if (!initialTabApplied) {
      if (initialLessonId != null) {
        requestedNavTier = null
        requestedNavLessonId = initialLessonId
        cppCourseViewModel.selectTab(CppCourseTab.LESSONS)
        cppCourseViewModel.selectLesson(initialLessonId)
      } else {
        cppCourseViewModel.selectTab(initialTab)
      }
      initialTabApplied = true
    }
  }

  val uiState by cppCourseViewModel.uiState.collectAsStateWithLifecycle()
  val lessonUiState by cppLessonViewModel.uiState.collectAsStateWithLifecycle()

  val completedLessonsCount = if (lessonUiState.allLessons.isNotEmpty()) {
    lessonUiState.totalCompletedCount
  } else {
    uiState.progress.completedLessonIds.size
  }
  val totalLessonsCount = if (lessonUiState.allLessons.isNotEmpty()) {
    lessonUiState.totalLessonsCount
  } else {
    cppCourseViewModel.allLessons.size
  }

  val totalUnits = totalLessonsCount +
    cppCourseViewModel.allPrograms.size +
    cppCourseViewModel.practiceProblems.size +
    cppCourseViewModel.allQuizQuestions.size
  val completedUnits = completedLessonsCount +
    uiState.progress.completedProgramIds.size +
    uiState.progress.solvedPracticeIds.size +
    uiState.progress.correctQuizIds.size
  val completionPercent = if (totalUnits > 0) {
    ((completedUnits.toFloat() / totalUnits.toFloat()) * 100f).toInt().coerceIn(0, 100)
  } else {
    0
  }

  val roomCompletedByLevel = remember(lessonUiState.tiersWithLessons) {
    lessonUiState.tiersWithLessons.associate { it.tier.level to it.completedCount }
  }
  val roomLastLesson = lessonUiState.lastOpenedLesson?.let { it.id to it.topicName }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = Color(0xFFF6F8FC),
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Pbrain • Complete C++ Course",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = Color(0xFF0F172A)
            )
            Text(
              text = "$totalLessonsCount Lessons • ${cppCourseViewModel.allPrograms.size} Programs • ${cppCourseViewModel.allInterviewQuestions.size} Interview Q&As • GCC Compiler",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF64748B)
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = onNavigateBack,
            modifier = Modifier.testTag("cpp_course_back_button")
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
      CppProgressSummaryStrip(
        completionPercent = completionPercent,
        completedLessons = completedLessonsCount,
        totalLessons = totalLessonsCount,
        completedPrograms = uiState.progress.completedProgramIds.size,
        totalPrograms = cppCourseViewModel.allPrograms.size,
        solvedPractice = uiState.progress.solvedPracticeIds.size,
        totalPractice = cppCourseViewModel.practiceProblems.size,
        correctQuizzes = uiState.progress.correctQuizIds.size,
        totalQuizzes = cppCourseViewModel.allQuizQuestions.size
      )

      ScrollableTabRow(
        selectedTabIndex = CppCourseTab.entries.indexOf(uiState.activeTab),
        containerColor = Color.White,
        contentColor = Color(0xFF7C3AED),
        edgePadding = 12.dp,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("cpp_course_tabs")
      ) {
        CppCourseTab.entries.forEach { tab ->
          val selected = uiState.activeTab == tab
          Tab(
            selected = selected,
            onClick = { cppCourseViewModel.selectTab(tab) },
            text = {
              Text(
                text = tab.label,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 13.5.sp
              )
            },
            modifier = Modifier.testTag("cpp_tab_${tab.name.lowercase()}")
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
        CppCourseTab.HOME -> {
          CppHomeTab(
            viewModel = cppCourseViewModel,
            uiState = uiState,
            onOpenTab = { cppCourseViewModel.selectTab(it) },
            onOpenMiniProjects = {
              cppCourseViewModel.selectProgramCategory(CppProgramCategory.MINI_PROJECT)
              cppCourseViewModel.selectTab(CppCourseTab.PROGRAMS)
            },
            onOpenTierFromHome = { level ->
              requestedNavLessonId = null
              requestedNavTier = level
              cppCourseViewModel.openLevelFromHome(level)
            },
            onResumeLastLessonClick = { lessonId ->
              requestedNavTier = null
              requestedNavLessonId = lessonId
              cppCourseViewModel.selectTab(CppCourseTab.LESSONS)
            },
            roomCompletedByLevel = roomCompletedByLevel,
            roomLastLesson = roomLastLesson
          )
        }

        CppCourseTab.LESSONS -> {
          CppCurriculumNavHost(
            lessonViewModel = cppLessonViewModel,
            onTryInCompiler = { title, code, stdin ->
              cppCourseViewModel.openCodeInCompiler(title = title, code = code, stdin = stdin)
            },
            requestedTier = requestedNavTier,
            requestedLessonId = requestedNavLessonId,
            onConsumeExternalRequest = {
              requestedNavTier = null
              requestedNavLessonId = null
            }
          )
        }

        CppCourseTab.PROGRAMS -> {
          CppProgramsTab(
            viewModel = cppCourseViewModel,
            uiState = uiState
          )
        }

        CppCourseTab.PRACTICE -> {
          CppPracticeTab(
            viewModel = cppCourseViewModel,
            uiState = uiState
          )
        }

        CppCourseTab.QUIZ -> {
          CppQuizTab(
            viewModel = cppCourseViewModel,
            uiState = uiState
          )
        }

        CppCourseTab.INTERVIEW -> {
          CppInterviewTab(
            viewModel = cppCourseViewModel,
            uiState = uiState
          )
        }

        CppCourseTab.COMPILER -> {
          CppCompilerTab(
            viewModel = cppCourseViewModel,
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
private fun CppProgressSummaryStrip(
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
      .testTag("cpp_course_progress_strip")
  ) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "C++ Progress: $completionPercent% Complete",
          fontSize = 12.5.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF0F172A)
        )
        Text(
          text = "Lessons $completedLessons/$totalLessons • Programs $completedPrograms/$totalPrograms • Practice $solvedPractice/$totalPractice • Quiz $correctQuizzes/$totalQuizzes",
          fontSize = 10.5.sp,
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
