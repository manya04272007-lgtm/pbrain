package com.example.ui.screens.dsa

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.LaptopMac
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.dsa.DsaGraphAlgorithmsLabRepository
import com.example.data.dsa.DsaRepository
import com.example.model.DsaCourseTab
import com.example.model.DsaTopicId
import com.example.ui.components.CourseDashboardHeroCard
import com.example.ui.components.CourseHeroMetric
import com.example.ui.components.CourseWorkspaceFeature
import com.example.ui.components.CourseWorkspaceGrid
import com.example.ui.components.CourseWorkspaceSectionHeader
import com.example.ui.components.PbrainLogoMark
import com.example.ui.viewmodel.DsaCourseViewModel
import com.example.ui.viewmodel.DsaUiState

internal val DsaAccentPrimary = Color(0xFF2563EB)
internal val DsaAccentIndigo = Color(0xFF4F46E5)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DsaCourseHubScreen(
  onNavigateBack: () -> Unit,
  modifier: Modifier = Modifier,
  initialTab: DsaCourseTab = DsaCourseTab.HOME,
  initialTopicId: String? = null,
  initialPracticeId: String? = null,
  viewModel: DsaCourseViewModel = viewModel()
) {
  var initialized by rememberSaveable(initialTab, initialTopicId, initialPracticeId) {
    mutableStateOf(false)
  }
  LaunchedEffect(initialTab, initialTopicId, initialPracticeId) {
    if (!initialized) {
      val resolvedTopic = DsaRepository.topicByStringId(initialTopicId)
      when {
        initialPracticeId != null -> {
          viewModel.selectTab(DsaCourseTab.PRACTICE)
          viewModel.selectPracticeProblem(initialPracticeId)
        }
        resolvedTopic != null -> viewModel.openTopic(resolvedTopic.id)
        else -> viewModel.selectTab(initialTab)
      }
      initialized = true
    }
  }

  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val masteryPercent = viewModel.overallMasteryPercent()

  val handleBack: () -> Unit = {
    when (uiState.activeTab) {
      DsaCourseTab.TOPIC_DETAIL -> viewModel.selectTab(DsaCourseTab.HOME)
      DsaCourseTab.NOTES -> {
        if (!viewModel.backWithinNotes()) {
          viewModel.selectTab(DsaCourseTab.HOME)
        }
      }
      DsaCourseTab.PRACTICE -> {
        if (initialTab == DsaCourseTab.HOME && initialPracticeId == null) {
          viewModel.selectTab(DsaCourseTab.HOME)
        } else {
          onNavigateBack()
        }
      }
      DsaCourseTab.HOME -> onNavigateBack()
    }
  }

  BackHandler(onBack = handleBack)

  Scaffold(
    modifier = modifier
      .fillMaxSize()
      .testTag("dsa_course_hub_screen"),
    containerColor = Color(0xFFF6F8FC),
    topBar = {
      TopAppBar(
        title = {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            PbrainLogoMark(
              size = 34.dp,
              modifier = Modifier.testTag("dsa_header_logo")
            )
            Column {
              Text(
                text = "Pbrain • Data Structures & Algorithms",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF0F172A),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = "${viewModel.allTopics.size} Visual Topics • ${viewModel.allNotesQuestions.size} Notes Qs • ${viewModel.allProblems.size} Practice",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF64748B),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
        },
        navigationIcon = {
          IconButton(
            onClick = handleBack,
            modifier = Modifier
              .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
              .testTag("dsa_back_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Navigate Back",
              tint = Color(0xFF0F172A)
            )
          }
        },
        actions = {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFEFF6FF),
            border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
            modifier = Modifier.padding(end = 12.dp)
          ) {
            Text(
              text = "$masteryPercent% Done",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF1D4ED8),
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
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
      DsaProgressSummaryStrip(masteryPercent = masteryPercent, uiState = uiState, totalTopics = viewModel.allTopics.size, totalProblems = viewModel.allProblems.size)

      ScrollableTabRow(
        selectedTabIndex = DsaCourseTab.entries.indexOf(uiState.activeTab).coerceAtLeast(0),
        edgePadding = 12.dp,
        containerColor = Color.White,
        contentColor = DsaAccentPrimary,
        divider = { HorizontalDivider(color = Color(0xFFE2E8F0)) },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("dsa_tab_row")
      ) {
        DsaCourseTab.entries.forEach { tab ->
          val selected = uiState.activeTab == tab
          Tab(
            selected = selected,
            onClick = { viewModel.selectTab(tab) },
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("dsa_tab_${tab.name.lowercase()}"),
            text = {
              Text(
                text = tab.label,
                fontSize = 13.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) DsaAccentPrimary else Color(0xFF64748B),
                maxLines = 1
              )
            }
          )
        }
      }

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f)
      ) {
        when (uiState.activeTab) {
          DsaCourseTab.HOME -> DsaVisualHomeTab(
            uiState = uiState,
            totalProblems = viewModel.allProblems.size,
            totalNotesTopics = viewModel.allNotesTopics.size,
            totalNotesQuestions = viewModel.allNotesQuestions.size,
            totalGraphLabs = DsaGraphAlgorithmsLabRepository.algorithms.size,
            onExploreTopic = { viewModel.openTopic(it) },
            onOpenNotes = { viewModel.openNotesCatalog() },
            onOpenPractice = { viewModel.selectTab(DsaCourseTab.PRACTICE) }
          )
          DsaCourseTab.TOPIC_DETAIL -> DsaTopicDetailPage(
            topic = DsaRepository.topicById(uiState.selectedTopicId),
            uiState = uiState,
            viewModel = viewModel,
            onBackToHome = { viewModel.selectTab(DsaCourseTab.HOME) }
          )
          DsaCourseTab.NOTES -> DsaNotesHubView(
            viewModel = viewModel,
            uiState = uiState
          )
          DsaCourseTab.PRACTICE -> DsaPracticeTab(
            viewModel = viewModel,
            uiState = uiState
          )
        }
      }
    }
  }
}

@Composable
private fun DsaProgressSummaryStrip(
  masteryPercent: Int,
  uiState: DsaUiState,
  totalTopics: Int,
  totalProblems: Int
) {
  Surface(color = Color.White, modifier = Modifier.fillMaxWidth()) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "DSA Mastery: $masteryPercent% Complete",
          fontSize = 12.5.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF0F172A)
        )
        Text(
          text = "Topics: ${uiState.completedTopicIds.size}/$totalTopics • Solved: ${uiState.solvedProblemIds.size}/$totalProblems",
          fontSize = 11.sp,
          fontWeight = FontWeight.Medium,
          color = Color(0xFF64748B)
        )
      }
      LinearProgressIndicator(
        progress = { (masteryPercent / 100f).coerceIn(0f, 1f) },
        modifier = Modifier
          .fillMaxWidth()
          .height(7.dp)
          .clip(RoundedCornerShape(4.dp)),
        color = DsaAccentPrimary,
        trackColor = Color(0xFFE2E8F0)
      )
    }
  }
}

@Composable
private fun DsaVisualHomeTab(
  uiState: DsaUiState,
  totalProblems: Int,
  totalNotesTopics: Int,
  totalNotesQuestions: Int,
  totalGraphLabs: Int,
  onExploreTopic: (DsaTopicId) -> Unit,
  onOpenNotes: () -> Unit,
  onOpenPractice: () -> Unit
) {
  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 1240.dp)
        .verticalScroll(rememberScrollState())
        .padding(16.dp)
        .testTag("dsa_visual_home_scroll"),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
    val nextTopic = DsaTopicId.entries.firstOrNull { !uiState.completedTopicIds.contains(it) } ?: DsaTopicId.ARRAYS

    // Course Dashboard Hero Card + Continue Learning CTA
    CourseDashboardHeroCard(
      kicker = "DSA INFORMATION & INTERACTIVE VISUAL ZONE",
      title = "Learn Every Data Structure & Algorithm Visually",
      description = "Step through ${DsaTopicId.entries.size} animated structures, inspect Big-O time & space complexity, run examples in C, C++, Java & Python, and practice $totalProblems graded problems.",
      badgeText = "DSA",
      metrics = listOf(
        CourseHeroMetric("${DsaTopicId.entries.size} Visual Topics"),
        CourseHeroMetric("$totalProblems Problems"),
        CourseHeroMetric("$totalNotesTopics Note Modules"),
        CourseHeroMetric("$totalNotesQuestions Blind-75 Qs")
      ),
      ctaLabel = "Continue: ${nextTopic.title}",
      ctaTestTag = "dsa_resume_topic_button",
      onCtaClick = { onExploreTopic(nextTopic) },
      secondaryCtaLabel = "Open DSA Practice ($totalProblems Problems & $totalGraphLabs Graph Labs)",
      secondaryCtaIcon = Icons.Default.Code,
      secondaryCtaTestTag = "dsa_home_open_practice_btn",
      onSecondaryCtaClick = onOpenPractice
    )

    // Structured DSA Learning Workspace
    CourseWorkspaceSectionHeader(
      title = "DSA Learning Workspace",
      subtitle = "Stay inside your DSA Course Hub — visual labs, practice & study notes"
    )

    CourseWorkspaceGrid(
      features = listOf(
        CourseWorkspaceFeature(
          title = "${DsaTopicId.entries.size} Visual Topics",
          subtitle = "${uiState.completedTopicIds.size}/${DsaTopicId.entries.size} Studied • Animations & Code",
          icon = Icons.Default.AccountTree,
          accent = DsaAccentPrimary,
          testTag = "dsa_workspace_tile_topics",
          onClick = { onExploreTopic(nextTopic) }
        ),
        CourseWorkspaceFeature(
          title = "DSA Practice Hub",
          subtitle = "${uiState.solvedProblemIds.size}/$totalProblems Solved • $totalGraphLabs Graph Labs",
          icon = Icons.Default.LaptopMac,
          accent = Color(0xFF059669),
          testTag = "dsa_workspace_tile_practice",
          onClick = onOpenPractice
        ),
        CourseWorkspaceFeature(
          title = "Notes & Blind-75",
          subtitle = "${uiState.completedNotesQuestionIds.size}/$totalNotesQuestions Qs • $totalNotesTopics Modules",
          icon = Icons.AutoMirrored.Filled.MenuBook,
          accent = DsaAccentIndigo,
          testTag = "dsa_workspace_tile_notes",
          onClick = onOpenNotes
        ),
        CourseWorkspaceFeature(
          title = "Interview Patterns",
          subtitle = "Complexity Cheatsheets & Dry Runs",
          icon = Icons.Default.Quiz,
          accent = Color(0xFFD97706),
          testTag = "dsa_workspace_tile_patterns",
          onClick = onOpenNotes
        )
      )
    )

    // Separate Section: DSA NOTES & INTERVIEW PREPARATION (13 Topics & 123 Questions)
    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("dsa_home_notes_card")
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFEFF6FF)) {
            Text(
              text = "DSA NOTES & INTERVIEW PREPARATION",
              fontSize = 11.sp,
              fontWeight = FontWeight.ExtraBold,
              color = DsaAccentPrimary,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
          }
          Text(
            text = "${uiState.completedNotesQuestionIds.size}/$totalNotesQuestions Solved",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF059669)
          )
        }
        Text(
          text = "DSA Learning Notes ($totalNotesTopics Topics • $totalNotesQuestions Interview Questions)",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.ExtraBold,
          color = Color(0xFF0F172A)
        )
        Text(
          text = "Structured study notes, visual diagrams, complexity cheat sheets, interview prep patterns, and live C/C++/Java/Python code execution separate from the DSA Practice Zone.",
          fontSize = 13.sp,
          lineHeight = 19.sp,
          color = Color(0xFF475569)
        )
        Button(
          onClick = onOpenNotes,
          colors = ButtonDefaults.buttonColors(containerColor = DsaAccentPrimary),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("dsa_home_open_notes_btn")
        ) {
          Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Open DSA Learning Notes ($totalNotesTopics Topics • $totalNotesQuestions Qs)", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
        }
      }
    }

    // 15 Interactive Topic Cards in Adaptive 1-, 2-, or 3-Column Grid
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
      val columns = when {
        maxWidth >= 1020.dp -> 3
        maxWidth >= 560.dp -> 2
        else -> 1
      }
      val topicRows = DsaTopicId.entries.chunked(columns)
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        topicRows.forEach { rowItems ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            rowItems.forEach { topicId ->
              DsaVisualTopicCard(
                topicId = topicId,
                isCompleted = uiState.completedTopicIds.contains(topicId),
                onExploreClick = { onExploreTopic(topicId) },
                modifier = Modifier.weight(1f)
              )
            }
            repeat(columns - rowItems.size) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
    }
  }
}
