package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.rememberLazyListState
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
import com.example.model.CLevel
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
  var isLessonDetailOpen by rememberSaveable { mutableStateOf(initialLessonId != null) }
  var activeLessonDetailId by rememberSaveable { mutableStateOf(initialLessonId) }
  var selectedTopicLevelName by rememberSaveable { mutableStateOf<String?>(null) }
  val selectedTopicLevelFilter = selectedTopicLevelName?.let { name ->
    CLevel.entries.find { it.name == name }
  }
  val topicListState = rememberLazyListState()

  LaunchedEffect(initialTab, initialLessonId) {
    if (!initialTabApplied) {
      if (initialLessonId != null) {
        cCourseViewModel.openLesson(initialLessonId)
        activeLessonDetailId = initialLessonId
        isLessonDetailOpen = true
      } else {
        cCourseViewModel.selectTab(initialTab.toPrimaryNavigationTab())
        isLessonDetailOpen = false
      }
      initialTabApplied = true
    }
  }

  val uiState by cCourseViewModel.uiState.collectAsStateWithLifecycle()
  val navTabs = CCourseTab.navigationTabs
  val visibleTab = uiState.activeTab.toPrimaryNavigationTab()
  val showingLessonDetail = visibleTab == CCourseTab.LESSONS && isLessonDetailOpen
  val totalLessonsCount = cCourseViewModel.allLessons.size
  val completedLessonsCount = uiState.extendedProgress.completedLessonIds.size
  val totalProgramsCount = cCourseViewModel.allStructuredPrograms.size + cCourseViewModel.programs.size
  val completedProgramsCount = (uiState.extendedProgress.completedProgramIds + uiState.progress.completedProgramIds).size
  val totalProgressItems = totalLessonsCount + totalProgramsCount
  val completedProgressItems = completedLessonsCount + completedProgramsCount
  val completionPercent = if (totalProgressItems > 0) {
    ((completedProgressItems * 100) / totalProgressItems).coerceIn(0, 100)
  } else {
    0
  }

  val activeDetailIndex = if (showingLessonDetail && activeLessonDetailId != null) {
    cCourseViewModel.allLessons.indexOfFirst { it.id == activeLessonDetailId }
  } else {
    -1
  }
  val activeDetailLesson = if (activeDetailIndex >= 0) cCourseViewModel.allLessons[activeDetailIndex] else null

  BackHandler(enabled = showingLessonDetail) {
    isLessonDetailOpen = false
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = Color(0xFFF6F8FC),
    topBar = {
      TopAppBar(
        title = {
          Column {
            if (showingLessonDetail && activeDetailLesson != null) {
              Text(
                text = activeDetailLesson.topicName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF0F172A),
                maxLines = 1
              )
              Text(
                text = "Lesson ${activeDetailIndex + 1} of $totalLessonsCount • ${activeDetailLesson.level.label}",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF64748B)
              )
            } else {
              Text(
                text = "Pbrain • Complete C Course",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF0F172A)
              )
              Text(
                text = "$totalLessonsCount Lessons • $totalProgramsCount Programs • GCC",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF64748B)
              )
            }
          }
        },
        navigationIcon = {
          IconButton(
            onClick = {
              if (showingLessonDetail) {
                isLessonDetailOpen = false
              } else {
                onNavigateBack()
              }
            },
            modifier = Modifier.testTag(if (showingLessonDetail) "c_lesson_top_back_button" else "c_course_back_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = if (showingLessonDetail) "Back to Lesson Topics" else "Back to Home"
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
      if (!showingLessonDetail) {
        CourseProgressSummaryStrip(
          completionPercent = completionPercent,
          completedLessons = completedLessonsCount,
          totalLessons = totalLessonsCount,
          completedPrograms = completedProgramsCount,
          totalPrograms = totalProgramsCount
        )

        ScrollableTabRow(
          selectedTabIndex = navTabs.indexOf(visibleTab).coerceAtLeast(0),
          containerColor = Color.White,
          contentColor = Color(0xFF2563EB),
          edgePadding = 12.dp,
          modifier = Modifier.fillMaxWidth().testTag("c_course_tabs")
        ) {
          navTabs.forEach { tab ->
            val selected = visibleTab == tab
            val tabLabel = when (tab) {
              CCourseTab.HOME -> "Home"
              CCourseTab.LESSONS -> "Lessons ($totalLessonsCount)"
              CCourseTab.PROGRAMS -> "Programs ($totalProgramsCount)"
              else -> tab.label
            }
            Tab(
              selected = selected,
              onClick = {
                if (tab == CCourseTab.LESSONS) {
                  isLessonDetailOpen = false
                  selectedTopicLevelName = null
                }
                cCourseViewModel.selectTab(tab)
              },
              text = {
                Text(
                  text = tabLabel,
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  fontSize = 13.5.sp
                )
              },
              modifier = Modifier.testTag("c_tab_${tab.name.lowercase()}")
            )
          }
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
          when (visibleTab) {
            CCourseTab.HOME -> {
              CHomeTab(
                viewModel = cCourseViewModel,
                uiState = uiState,
                onOpenTab = { target ->
                  val primary = target.toPrimaryNavigationTab()
                  if (primary == CCourseTab.LESSONS) {
                    isLessonDetailOpen = false
                    selectedTopicLevelName = null
                  }
                  cCourseViewModel.selectTab(primary)
                }
              )
            }

            CCourseTab.LESSONS -> {
              CLessonsTab(
                viewModel = cCourseViewModel,
                uiState = uiState,
                isDetailOpen = isLessonDetailOpen,
                activeDetailLessonId = activeLessonDetailId,
                selectedLevelFilter = selectedTopicLevelFilter,
                topicListState = topicListState,
                onLevelFilterChange = { level ->
                  selectedTopicLevelName = level?.name
                },
                onOpenLessonDetail = { lessonId ->
                  activeLessonDetailId = lessonId
                  isLessonDetailOpen = true
                  cCourseViewModel.openLesson(lessonId)
                },
                onBackToTopicList = {
                  isLessonDetailOpen = false
                }
              )
            }

            CCourseTab.PROGRAMS -> {
              CProgramsTab(
                viewModel = cCourseViewModel,
                uiState = uiState
              )
            }

            else -> {
              CHomeTab(
                viewModel = cCourseViewModel,
                uiState = uiState,
                onOpenTab = { target ->
                  val primary = target.toPrimaryNavigationTab()
                  if (primary == CCourseTab.LESSONS) {
                    isLessonDetailOpen = false
                    selectedTopicLevelName = null
                  }
                  cCourseViewModel.selectTab(primary)
                }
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
  totalPrograms: Int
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
          text = "Lessons $completedLessons/$totalLessons • Programs $completedPrograms/$totalPrograms",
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
