package com.example.ui.screens.cybersecurity

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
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
import com.example.model.CyberLevel
import com.example.model.CyberSecurityTab
import com.example.ui.components.PbrainLogoMark
import com.example.ui.viewmodel.CyberSecurityUiState
import com.example.ui.viewmodel.CyberSecurityViewModel

internal val CyberAccentPrimary = Color(0xFF0F766E)
internal val CyberAccentBlue = Color(0xFF2563EB)
internal val CyberAccentViolet = Color(0xFF6D28D9)
internal val CyberSuccessGreen = Color(0xFF059669)
internal val CyberWarnAmber = Color(0xFFD97706)
internal val CyberErrorRed = Color(0xFFDC2626)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CyberSecurityCourseHubScreen(
  onNavigateBack: () -> Unit,
  modifier: Modifier = Modifier,
  initialTab: CyberSecurityTab = CyberSecurityTab.INFO,
  viewModel: CyberSecurityViewModel = viewModel()
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  LaunchedEffect(initialTab) {
    viewModel.selectTab(initialTab)
  }

  val handleBack = {
    if (initialTab == CyberSecurityTab.INFO && uiState.activeTab != CyberSecurityTab.INFO) {
      viewModel.selectTab(CyberSecurityTab.INFO)
    } else {
      onNavigateBack()
    }
  }

  BackHandler {
    handleBack()
  }

  val overallPercent = viewModel.overallCompletionPercent(uiState.progress)

  Scaffold(
    modifier = modifier
      .fillMaxSize()
      .testTag("cyber_security_hub_screen"),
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
              modifier = Modifier.testTag("cyber_header_logo")
            )
            Column {
              Text(
                text = "Pbrain • Complete Cyber Security",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF0F172A),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = "${viewModel.informationZone.topics.size} Core Topics • ${viewModel.codeSamples.size} Programs • ${viewModel.pythonLabs.size} Python Labs",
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
              .testTag("cyber_back_button")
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
            color = Color(0xFFD1FAE5),
            border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
            modifier = Modifier.padding(end = 12.dp)
          ) {
            Text(
              text = "$overallPercent% Mastery",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF065F46),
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
        .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
      CyberProgressStrip(overallPercent = overallPercent, uiState = uiState)

      ScrollableTabRow(
        selectedTabIndex = CyberSecurityTab.entries.indexOf(uiState.activeTab).coerceAtLeast(0),
        edgePadding = 12.dp,
        containerColor = Color.White,
        contentColor = CyberAccentPrimary,
        divider = { HorizontalDivider(color = Color(0xFFE2E8F0)) },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("cyber_tab_row")
      ) {
        CyberSecurityTab.entries.forEach { tab ->
          val selected = uiState.activeTab == tab
          Tab(
            selected = selected,
            onClick = { viewModel.selectTab(tab) },
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("cyber_tab_${tab.name.lowercase()}"),
            text = {
              Text(
                text = tab.label,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) CyberAccentPrimary else Color(0xFF64748B),
                maxLines = 1
              )
            }
          )
        }
      }

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
        contentAlignment = Alignment.TopCenter
      ) {
        Box(
          modifier = Modifier
            .widthIn(max = 1280.dp)
            .fillMaxSize()
        ) {
          when (uiState.activeTab) {
          CyberSecurityTab.INFO -> CyberInfoZoneTab(
            info = viewModel.informationZone,
            uiState = uiState,
            codeSampleCount = viewModel.codeSamples.size,
            pythonLabCount = viewModel.pythonLabs.size,
            quizCount = viewModel.quizQuestions.size,
            qaCount = viewModel.vivaQuestions.size + viewModel.interviewQuestions.size,
            onSearchChange = viewModel::updateInfoSearch,
            onSelectTopic = viewModel::selectInfoTopic,
            onJumpToTab = viewModel::selectTab
          )
          CyberSecurityTab.DASHBOARD -> CyberSecurityDashboardTab(
            viewModel = viewModel,
            uiState = uiState
          )
          CyberSecurityTab.CONCEPTS -> CyberConceptsTab(
            viewModel = viewModel,
            uiState = uiState
          )
          CyberSecurityTab.TOOLS -> CyberToolsTab(
            viewModel = viewModel,
            uiState = uiState
          )
          CyberSecurityTab.LINUX_SEC -> CyberLinuxSecurityTab(
            viewModel = viewModel,
            uiState = uiState
          )
          CyberSecurityTab.NETWORKING -> CyberNetworkingTab(
            viewModel = viewModel,
            uiState = uiState
          )
          CyberSecurityTab.CRYPTOGRAPHY -> CyberCryptographyTab(
            viewModel = viewModel,
            uiState = uiState
          )
          CyberSecurityTab.PYTHON_LABS -> CyberPythonLabsTab(
            viewModel = viewModel,
            uiState = uiState
          )
          CyberSecurityTab.PRACTICE -> CyberPracticeTab(
            viewModel = viewModel,
            uiState = uiState
          )
          CyberSecurityTab.QUIZ -> CyberQuizTab(
            viewModel = viewModel,
            uiState = uiState
          )
          CyberSecurityTab.NOTES -> CyberNotesTab(
            viewModel = viewModel,
            uiState = uiState
          )
          CyberSecurityTab.VIVA -> CyberQaZoneTab(
            isViva = true,
            items = viewModel.vivaQuestions,
            reviewedIds = uiState.progress.reviewedVivaIds,
            expandedIds = uiState.expandedVivaIds,
            searchQuery = uiState.qaSearchQuery,
            selectedCategory = uiState.selectedQaCategory,
            onSelectCategory = viewModel::selectQaCategory,
            onSearchChange = viewModel::updateQaSearch,
            onToggleExpand = viewModel::toggleVivaExpanded,
            onToggleReviewed = viewModel::toggleVivaReviewed
          )
          CyberSecurityTab.INTERVIEW -> CyberQaZoneTab(
            isViva = false,
            items = viewModel.interviewQuestions,
            reviewedIds = uiState.progress.reviewedInterviewIds,
            expandedIds = uiState.expandedInterviewIds,
            searchQuery = uiState.qaSearchQuery,
            selectedCategory = uiState.selectedQaCategory,
            onSelectCategory = viewModel::selectQaCategory,
            onSearchChange = viewModel::updateQaSearch,
            onToggleExpand = viewModel::toggleInterviewExpanded,
            onToggleReviewed = viewModel::toggleInterviewReviewed
          )
          CyberSecurityTab.PROGRESS -> CyberProgressTrackerTab(
            viewModel = viewModel,
            uiState = uiState
          )
        }
        }
      }
    }
  }
}

@Composable
private fun CyberProgressStrip(
  overallPercent: Int,
  uiState: CyberSecurityUiState
) {
  Surface(
    color = Color.White,
    modifier = Modifier.fillMaxWidth()
  ) {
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
          text = "Cyber Security Progress: $overallPercent% Complete",
          fontSize = 12.5.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF0F172A)
        )
        Text(
          text = "Coded: ${uiState.completedCodeSampleIds.size}/23 • Notes: ${uiState.progress.notes.size} • Quiz: ${uiState.progress.bestQuizPercent}%",
          fontSize = 10.5.sp,
          color = Color(0xFF64748B),
          fontWeight = FontWeight.Medium
        )
      }
      LinearProgressIndicator(
        progress = { (overallPercent / 100f).coerceIn(0f, 1f) },
        modifier = Modifier
          .fillMaxWidth()
          .height(7.dp)
          .clip(RoundedCornerShape(4.dp)),
        color = CyberAccentPrimary,
        trackColor = Color(0xFFE2E8F0)
      )
    }
  }
}

@Composable
internal fun CyberLevelBadge(level: CyberLevel) {
  val (bg, fg) = when (level) {
    CyberLevel.BEGINNER -> Color(0xFFD1FAE5) to Color(0xFF065F46)
    CyberLevel.INTERMEDIATE -> Color(0xFFDBEAFE) to Color(0xFF1E40AF)
    CyberLevel.ADVANCED -> Color(0xFFEDE9FE) to Color(0xFF5B21B6)
  }
  Surface(
    shape = RoundedCornerShape(8.dp),
    color = bg
  ) {
    Text(
      text = level.label,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Bold,
      color = fg,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
    )
  }
}

@Composable
internal fun CyberCodeBox(
  code: String,
  label: String = "Defensive Snippet",
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    color = Color(0xFF0F172A),
    border = BorderStroke(1.dp, Color(0xFF1E293B))
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Icon(
            imageVector = Icons.Default.Code,
            contentDescription = null,
            tint = Color(0xFF38BDF8),
            modifier = Modifier.size(14.dp)
          )
          Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF94A3B8),
            fontWeight = FontWeight.SemiBold
          )
        }
        Icon(
          imageVector = Icons.Default.Security,
          contentDescription = null,
          tint = Color(0xFF34D399),
          modifier = Modifier.size(14.dp)
        )
      }
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = code.trim(),
        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        color = Color(0xFFE2E8F0)
      )
    }
  }
}

@Composable
internal fun CyberSectionCard(
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      content()
    }
  }
}
