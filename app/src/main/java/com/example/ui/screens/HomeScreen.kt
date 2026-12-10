package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.SentimentSatisfiedAlt
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ai.AiStudioTab
import com.example.data.GlobalCourseSearchRepository
import com.example.data.MasteryTier
import com.example.data.OverallMasterySummary
import com.example.model.DsaCourseTab
import com.example.model.HomeTopicItem
import com.example.model.InterviewPrepTab
import com.example.model.MindFreshTab
import com.example.model.PbrainThemeMode
import com.example.model.PracticeMode
import com.example.model.QuizMode
import com.example.model.Screen
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Path
import com.example.ui.components.GlobalSearchResultsSection
import com.example.ui.components.HomeFeatureHighlightsStrip
import com.example.ui.components.HomeQuickAccessSection
import com.example.ui.components.LearningCategoriesSection
import com.example.ui.components.PbrainAdaptiveWorkspace
import com.example.ui.components.PbrainCenteredContainer
import com.example.ui.components.PbrainLogoMark
import com.example.ui.components.PbrainSearchBar
import com.example.ui.components.PbrainWindowWidthClass
import com.example.ui.components.PopularLanguageChipSpec
import com.example.ui.components.PopularLanguagesShowcaseSection
import com.example.ui.components.StartLearningAndQuizRow
import com.example.ui.components.TopicCard
import com.example.ui.components.WelcomeToPBrainHeroCard
import com.example.ui.components.pbrainHomeLogoSize
import com.example.ui.theme.isPbrainDarkTheme
import com.example.ui.theme.pbrainAdaptiveAccent
import com.example.ui.theme.pbrainWarningAccent
import com.example.ui.viewmodel.PbrainUiState
import com.example.ui.viewmodel.PbrainViewModel

private val HomeWhiteLightColorScheme = lightColorScheme(
  primary = Color(0xFF2563EB),
  onPrimary = Color.White,
  primaryContainer = Color(0xFFEFF6FF),
  onPrimaryContainer = Color(0xFF1E3A8A),
  secondary = Color(0xFF7C3AED),
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFF3E8FF),
  onSecondaryContainer = Color(0xFF5B21B6),
  tertiary = Color(0xFF7C3AED),
  onTertiary = Color.White,
  tertiaryContainer = Color(0xFFF3E8FF),
  onTertiaryContainer = Color(0xFF5B21B6),
  error = Color(0xFFDC2626),
  onError = Color.White,
  errorContainer = Color(0xFFFEE2E2),
  onErrorContainer = Color(0xFF991B1B),
  background = Color(0xFFFFFFFF),
  onBackground = Color(0xFF0F172A),
  surface = Color(0xFFFFFFFF),
  onSurface = Color(0xFF0F172A),
  surfaceVariant = Color(0xFFF1F5F9),
  onSurfaceVariant = Color(0xFF475569),
  surfaceContainerLowest = Color(0xFFFFFFFF),
  surfaceContainerLow = Color(0xFFFFFFFF),
  surfaceContainer = Color(0xFFF8FAFC),
  surfaceContainerHigh = Color(0xFFF1F5F9),
  surfaceContainerHighest = Color(0xFFE2E8F0),
  outline = Color(0xFFCBD5E1),
  outlineVariant = Color(0xFFE2E8F0)
)

@Composable
fun HomeScreen(
  viewModel: PbrainViewModel,
  uiState: PbrainUiState,
  modifier: Modifier = Modifier
) {
  val isDarkHome = isPbrainDarkTheme()

  if (isDarkHome) {
    HomeScreenContent(
      viewModel = viewModel,
      uiState = uiState,
      isDarkHome = true,
      modifier = modifier
    )
  } else {
    MaterialTheme(
      colorScheme = HomeWhiteLightColorScheme,
      typography = MaterialTheme.typography,
      shapes = MaterialTheme.shapes
    ) {
      HomeScreenContent(
        viewModel = viewModel,
        uiState = uiState,
        isDarkHome = false,
        modifier = modifier
      )
    }
  }
}

@Composable
private fun HomeScreenContent(
  viewModel: PbrainViewModel,
  uiState: PbrainUiState,
  isDarkHome: Boolean,
  modifier: Modifier = Modifier
) {
  val filteredTopics = remember(uiState.searchQuery) {
    viewModel.getFilteredTopics()
  }
  val globalSearchResponse = remember(uiState.searchQuery, uiState.globalSearchCourseFilter) {
    GlobalCourseSearchRepository.search(
      rawQuery = uiState.searchQuery,
      activeFilter = uiState.globalSearchCourseFilter
    )
  }

  val homeScrollState = rememberScrollState()
  val homeBgColor = if (isDarkHome) MaterialTheme.colorScheme.background else Color(0xFFF6F9FF)

  PbrainAdaptiveWorkspace(
    currentScreen = uiState.currentScreen,
    onNavigate = { viewModel.navigateFromBottomBar(it) },
    railContainerColor = MaterialTheme.colorScheme.surface,
    railContentColor = MaterialTheme.colorScheme.onSurface,
    railDividerColor = MaterialTheme.colorScheme.outlineVariant,
    modifier = modifier.fillMaxSize()
  ) { widthClass, _, bottomBar ->
    val isExpanded = widthClass == PbrainWindowWidthClass.EXPANDED
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = homeBgColor,
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
      bottomBar = bottomBar
    ) { paddingValues ->
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(homeBgColor)
          .drawBehind {
            val w = size.width
            val waveHeight = 220.dp.toPx()
            val wavePath = Path().apply {
              moveTo(0f, 0f)
              lineTo(w, 0f)
              lineTo(w, waveHeight * 0.78f)
              quadraticTo(w * 0.65f, waveHeight * 1.15f, w * 0.35f, waveHeight * 0.85f)
              quadraticTo(w * 0.14f, waveHeight * 0.64f, 0f, waveHeight * 0.92f)
              close()
            }
            drawPath(
              path = wavePath,
              brush = Brush.verticalGradient(
                colors = if (isDarkHome) {
                  listOf(Color(0xFF172554).copy(alpha = 0.55f), Color.Transparent)
                } else {
                  listOf(Color(0xFFDBEAFE).copy(alpha = 0.72f), Color(0xFFEFF6FF).copy(alpha = 0.30f))
                },
                startY = 0f,
                endY = waveHeight
              )
            )
          }
          .padding(paddingValues)
          .verticalScroll(homeScrollState)
          .testTag("home_content_list"),
        contentAlignment = Alignment.TopCenter
      ) {
        PbrainCenteredContainer(maxWidth = 1180.dp) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
          ) {
      // 1. Header Bar (Exact PBrain Logo + Title + Notifications + Theme Toggle)
      PbrainHomeHeader(
        widthClass = widthClass,
        themeMode = uiState.themeMode,
        onCycleThemeClick = { viewModel.cycleThemeMode() },
        onNotificationClick = { viewModel.toggleNotificationsDialog(true) }
      )

      // 2. Pill Global Search Bar (Search + Mic + Filter)
      PbrainSearchBar(
        query = uiState.searchQuery,
        onQueryChange = { viewModel.onSearchQueryChanged(it) },
        placeholderText = "Search languages, topics...",
        onMicClick = { viewModel.navigateTo(Screen.AiStudio(AiStudioTab.TRANSCRIBE)) },
        onFilterClick = {
          viewModel.onLearnFilterSelected("All")
          viewModel.navigateTo(Screen.Learn)
        },
        modifier = Modifier.padding(horizontal = 16.dp)
      )

      if (uiState.searchQuery.isNotBlank()) {
        GlobalSearchResultsSection(
          searchResponse = globalSearchResponse,
          matchingTopLevelTopics = filteredTopics,
          completedTopicIds = uiState.completedTopicIds,
          bookmarkedTopicIds = uiState.bookmarkedTopicIds,
          onFilterSelected = { viewModel.onGlobalSearchCourseFilterSelected(it) },
          onClearSearch = { viewModel.onSearchQueryChanged("") },
          onSelectSuggestion = { keyword -> viewModel.onSearchQueryChanged(keyword) },
          onTopicClick = { viewModel.openTopic(it) },
          onBookmarkTopicClick = { viewModel.toggleTopicBookmarked(it) },
          onResultClick = { result -> viewModel.openGlobalSearchResult(result) }
        )
      } else {
        // 3. Welcome Hero Banner (side-by-side with Mastery on Full HD/Expanded)
        if (isExpanded) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top
          ) {
            WelcomeToPBrainHeroCard(
              onStartCodingClick = { viewModel.navigateTo(Screen.CodingPractice()) },
              modifier = Modifier.weight(1f)
            )
            OverallMasteryBannerCard(
              mastery = uiState.masterySummary,
              fallbackQuizPercent = uiState.profile.quizAverageScore,
              fallbackCompletedCount = uiState.completedTopicIds.size,
              onClick = { viewModel.navigateTo(Screen.Progress) },
              modifier = Modifier.weight(1f)
            )
          }
        } else {
          WelcomeToPBrainHeroCard(
            onStartCodingClick = { viewModel.navigateTo(Screen.CodingPractice()) },
            modifier = Modifier.padding(horizontal = 16.dp)
          )
        }

        // 4. Quick Access Row (Learn, Practice, Progress, DSA, Compiler)
        HomeQuickAccessSection(
          onLearnClick = {
            viewModel.onLearnFilterSelected("All")
            viewModel.navigateTo(Screen.Learn)
          },
          onPracticeClick = { viewModel.navigateTo(Screen.CodingPractice()) },
          onProgressClick = { viewModel.navigateTo(Screen.Progress) },
          onDsaClick = { viewModel.navigateTo(Screen.DsaCourse()) },
          onCompilerClick = { viewModel.navigateTo(Screen.CodePlayground()) },
          onSeeAllClick = {
            viewModel.onLearnFilterSelected("All")
            viewModel.navigateTo(Screen.Learn)
          },
          modifier = Modifier.padding(horizontal = 16.dp)
        )

        // 5. Popular Languages Showcase (C, C++, Java, Python, HTML, CSS, plus R & Cyber Security)
        val langMap = remember(viewModel.allTopics) {
          viewModel.allTopics.associateBy { it.id }
        }
        val popularShortcuts = remember(langMap) {
          buildList {
            langMap["lang_c"]?.let { topic ->
              add(PopularLanguageChipSpec("lang_c", "C", "lang_c") { viewModel.openTopic(topic) })
            }
            langMap["lang_cpp"]?.let { topic ->
              add(PopularLanguageChipSpec("lang_cpp", "C++", "lang_cpp") { viewModel.openTopic(topic) })
            }
            langMap["lang_java"]?.let { topic ->
              add(PopularLanguageChipSpec("lang_java", "Java", "lang_java") { viewModel.openTopic(topic) })
            }
            langMap["lang_python"]?.let { topic ->
              add(PopularLanguageChipSpec("lang_python", "Python", "lang_python") { viewModel.openTopic(topic) })
            }
            langMap["lang_html_css"]?.let { topic ->
              add(PopularLanguageChipSpec("lang_html_css", "HTML", "lang_html_only") { viewModel.openTopic(topic) })
              add(PopularLanguageChipSpec("css", "CSS", "lang_css_only") { viewModel.openTopic(topic) })
            }
            langMap["r_programming"]?.let { topic ->
              add(PopularLanguageChipSpec("r_programming", "R", "r_programming") { viewModel.openTopic(topic) })
            }
            langMap["cyber_security"]?.let { topic ->
              add(PopularLanguageChipSpec("cyber_security", "Cyber", "cyber_security") { viewModel.openTopic(topic) })
            }
          }
        }
        PopularLanguagesShowcaseSection(
          items = popularShortcuts,
          onSeeAllClick = {
            viewModel.onLearnFilterSelected("Languages")
            viewModel.navigateTo(Screen.Learn)
          },
          modifier = Modifier.padding(horizontal = 16.dp)
        )

        // 6. Start Learning & Take a Quiz Side-by-Side Cards
        StartLearningAndQuizRow(
          onStartLearningClick = {
            viewModel.onLearnFilterSelected("All")
            viewModel.navigateTo(Screen.Learn)
          },
          onTakeQuizClick = { viewModel.navigateTo(Screen.QuizZone()) },
          modifier = Modifier.padding(horizontal = 16.dp)
        )

        // 7. Highlights Strip (Fast Execution, Reliable Compiler, Track Progress, Get Certificates)
        HomeFeatureHighlightsStrip(
          onFastExecutionClick = { viewModel.navigateTo(Screen.CodePlayground()) },
          onReliableCompilerClick = { viewModel.navigateTo(Screen.CodingPractice()) },
          onTrackProgressClick = { viewModel.navigateTo(Screen.Progress) },
          onGetCertificatesClick = { viewModel.navigateTo(Screen.Progress) },
          modifier = Modifier.padding(horizontal = 16.dp)
        )

        // 8. Overall Mastery Level Card (on Compact/Medium portrait below primary showcase)
        if (!isExpanded) {
          OverallMasteryBannerCard(
            mastery = uiState.masterySummary,
            fallbackQuizPercent = uiState.profile.quizAverageScore,
            fallbackCompletedCount = uiState.completedTopicIds.size,
            onClick = { viewModel.navigateTo(Screen.Progress) },
            modifier = Modifier.padding(horizontal = 16.dp)
          )
        }

        // 3a. Categorized Learning Cards (Languages, AI, Linux, Interview Prep)
        LearningCategoriesSection(
          allTopics = viewModel.allTopics,
          completedTopicIds = uiState.completedTopicIds,
          interviewQuestionCount = viewModel.interviewCards.size,
          onLanguagesClick = {
            viewModel.onLearnFilterSelected("Languages")
            viewModel.navigateTo(Screen.Learn)
          },
          onAiClick = {
            val aiTopic = viewModel.allTopics.firstOrNull { it.id == "ai" }
            if (aiTopic != null) {
              viewModel.openTopic(aiTopic)
            } else {
              viewModel.onLearnFilterSelected("Data & AI")
              viewModel.navigateTo(Screen.Learn)
            }
          },
          onLinuxClick = {
            val linuxTopic = viewModel.allTopics.firstOrNull { it.id == "linux" }
            if (linuxTopic != null) {
              viewModel.openTopic(linuxTopic)
            } else {
              viewModel.onLearnFilterSelected("Systems & Career")
              viewModel.navigateTo(Screen.Learn)
            }
          },
          onInterviewPrepClick = {
            viewModel.navigateTo(Screen.InterviewPrep)
          },
          onSeeAllClick = {
            viewModel.onLearnFilterSelected("All")
            viewModel.navigateTo(Screen.Learn)
          },
          modifier = Modifier.padding(horizontal = 16.dp)
        )

        // 3b & 3c. DSA Visual Studio + AI Studio Launchers
        if (isExpanded) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top
          ) {
            DsaVisualLauncherCard(
              onOpenDsa = { viewModel.navigateTo(Screen.DsaCourse()) },
              onOpenDsaTopic = { topicId ->
                viewModel.navigateTo(
                  Screen.DsaCourse(
                    initialTab = DsaCourseTab.TOPIC_DETAIL,
                    initialTopicId = topicId
                  )
                )
              },
              onOpenDsaPractice = {
                viewModel.navigateTo(Screen.DsaCourse(initialTab = DsaCourseTab.PRACTICE))
              },
              modifier = Modifier.weight(1f)
            )
            AiStudioLauncherCard(
              onOpenTab = { tab, grounding ->
                viewModel.navigateTo(Screen.AiStudio(tab, initialSearchGrounding = grounding))
              },
              modifier = Modifier.weight(1f)
            )
          }
        } else {
          DsaVisualLauncherCard(
            onOpenDsa = {
              viewModel.navigateTo(Screen.DsaCourse())
            },
            onOpenDsaTopic = { topicId ->
              viewModel.navigateTo(
                Screen.DsaCourse(
                  initialTab = DsaCourseTab.TOPIC_DETAIL,
                  initialTopicId = topicId
                )
              )
            },
            onOpenDsaPractice = {
              viewModel.navigateTo(Screen.DsaCourse(initialTab = DsaCourseTab.PRACTICE))
            },
            modifier = Modifier.padding(horizontal = 16.dp)
          )

          AiStudioLauncherCard(
            onOpenTab = { tab, grounding ->
              viewModel.navigateTo(Screen.AiStudio(tab, initialSearchGrounding = grounding))
            },
            modifier = Modifier.padding(horizontal = 16.dp)
          )
        }

        // 3d & 3e. Live Judge0 Code Runner + Career Roadmaps
        if (isExpanded) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top
          ) {
            Judge0RunnerLauncherCard(
              onOpenRunner = { viewModel.navigateTo(Screen.CodePlayground()) },
              modifier = Modifier.weight(1f)
            )
            CareerRoadmapLauncherCard(
              onOpenRoadmap = { pathId ->
                viewModel.navigateTo(Screen.LearningRoadmap(initialPathId = pathId))
              },
              modifier = Modifier.weight(1f)
            )
          }
        } else {
          Judge0RunnerLauncherCard(
            onOpenRunner = {
              viewModel.navigateTo(Screen.CodePlayground())
            },
            modifier = Modifier.padding(horizontal = 16.dp)
          )

          CareerRoadmapLauncherCard(
            onOpenRoadmap = { pathId ->
              viewModel.navigateTo(Screen.LearningRoadmap(initialPathId = pathId))
            },
            modifier = Modifier.padding(horizontal = 16.dp)
          )
        }

        // 3f & 3g. Linux CLI Simulator + Campus Interview Preparation
        if (isExpanded) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top
          ) {
            LinuxTerminalLauncherCard(
              onOpenSimulator = { viewModel.navigateTo(Screen.LinuxTerminal) },
              modifier = Modifier.weight(1f)
            )
            CampusInterviewHomeSection(
              onOpenTab = { tab -> viewModel.openInterviewPrep(tab) },
              modifier = Modifier.weight(1f)
            )
          }
        } else {
          LinuxTerminalLauncherCard(
            onOpenSimulator = {
              viewModel.navigateTo(Screen.LinuxTerminal)
            },
            modifier = Modifier.padding(horizontal = 16.dp)
          )

          CampusInterviewHomeSection(
            onOpenTab = { tab -> viewModel.openInterviewPrep(tab) },
            modifier = Modifier.padding(horizontal = 16.dp)
          )
        }


        // 5. Practice Zone Section (3 cards across)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          IconSectionHeader(
            icon = Icons.Default.Code,
            iconBgColor = if (isDarkHome) Color(0xFF4F6CF7) else Color(0xFF2563EB),
            title = "Practice Zone",
            subtitle = "Sharpen your coding skills",
            onSeeAllClick = { viewModel.navigateTo(Screen.CodingPractice()) },
            modifier = Modifier.padding(horizontal = 16.dp)
          )

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(IntrinsicSize.Max)
              .padding(horizontal = 16.dp)
              .testTag("practice_zone_row"),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            ZoneActionCard(
              title = "Coding Problems",
              subtitle = "Solve & improve",
              icon = Icons.Default.Extension,
              iconTint = Color(0xFF2563EB),
              cardBackground = MaterialTheme.colorScheme.surface,
              arrowTint = Color(0xFF2563EB),
              onClick = { viewModel.navigateTo(Screen.CodingPractice(PracticeMode.CODING_PROBLEMS)) },
              testTag = "card_coding_problems",
              modifier = Modifier.weight(1f).fillMaxHeight()
            )
            ZoneActionCard(
              title = "Find the Bug",
              subtitle = "Spot the error",
              icon = Icons.Default.BugReport,
              iconTint = Color(0xFF7C3AED),
              cardBackground = MaterialTheme.colorScheme.surface,
              arrowTint = Color(0xFF7C3AED),
              onClick = { viewModel.navigateTo(Screen.CodingPractice(PracticeMode.FIND_THE_BUG)) },
              testTag = "card_find_bug",
              modifier = Modifier.weight(1f).fillMaxHeight()
            )
            ZoneActionCard(
              title = "Guess the Output",
              subtitle = "Predict the result",
              icon = Icons.Default.Terminal,
              iconTint = Color(0xFF4F46E5),
              cardBackground = MaterialTheme.colorScheme.surface,
              arrowTint = Color(0xFF4F46E5),
              onClick = { viewModel.navigateTo(Screen.CodingPractice(PracticeMode.GUESS_THE_OUTPUT)) },
              testTag = "card_guess_output",
              modifier = Modifier.weight(1f).fillMaxHeight()
            )
          }

          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 1.dp,
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp)
              .defaultMinSize(minHeight = 48.dp)
              .clip(RoundedCornerShape(14.dp))
              .clickable {
                viewModel.navigateTo(Screen.DsaCourse(initialTab = DsaCourseTab.PRACTICE))
              }
              .testTag("home_dsa_practice_card")
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Icon(
                imageVector = Icons.Default.AccountTree,
                contentDescription = "DSA Practice Labs",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "DSA Coding Practice Labs (29 Exercises)",
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = "Arrays, Strings, Lists, Stacks, Queues, Trees & Sorting in C/C++/Java/Python",
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open DSA Practice Zone",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
              )
            }
          }
        }

        // 6. Quiz Zone Section (PBrain Quiz Zone + 3 quick quiz cards)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          IconSectionHeader(
            icon = Icons.Default.Psychology,
            iconBgColor = if (isDarkHome) Color(0xFFEC407A) else Color(0xFF7C3AED),
            title = "Quiz Zone",
            subtitle = "Test your knowledge",
            onSeeAllClick = { viewModel.navigateTo(Screen.QuizZone()) },
            modifier = Modifier.padding(horizontal = 16.dp)
          )

          PBrainQuizZoneLauncherCard(
            onOpenQuizZone = { categoryId ->
              viewModel.navigateTo(Screen.QuizZone(initialCategoryId = categoryId))
            },
            modifier = Modifier.padding(horizontal = 16.dp)
          )

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(IntrinsicSize.Max)
              .padding(horizontal = 16.dp)
              .testTag("quiz_zone_row"),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            ZoneActionCard(
              title = "Programming MCQs",
              subtitle = "Multiple choice questions",
              icon = Icons.Default.Description,
              iconTint = Color(0xFF6D28D9),
              cardBackground = MaterialTheme.colorScheme.surface,
              arrowTint = Color(0xFF6D28D9),
              onClick = { viewModel.navigateTo(Screen.Quiz(QuizMode.PROGRAMMING_MCQS)) },
              testTag = "card_programming_mcqs",
              modifier = Modifier.weight(1f).fillMaxHeight()
            )
            ZoneActionCard(
              title = "Quick Quiz",
              subtitle = "Short & fun",
              icon = Icons.Default.Bolt,
              iconTint = Color(0xFF2563EB),
              cardBackground = MaterialTheme.colorScheme.surface,
              arrowTint = Color(0xFF2563EB),
              onClick = { viewModel.navigateTo(Screen.Quiz(QuizMode.QUICK_QUIZ)) },
              testTag = "card_quick_quiz",
              modifier = Modifier.weight(1f).fillMaxHeight()
            )
            ZoneActionCard(
              title = "Daily Challenge",
              subtitle = "Earn points",
              icon = Icons.Default.EmojiEvents,
              iconTint = Color(0xFF4F46E5),
              cardBackground = MaterialTheme.colorScheme.surface,
              arrowTint = Color(0xFF4F46E5),
              onClick = { viewModel.navigateTo(Screen.Quiz(QuizMode.DAILY_CHALLENGE)) },
              testTag = "card_daily_challenge",
              modifier = Modifier.weight(1f).fillMaxHeight()
            )
          }
        }

        // 7. Mind Fresh Section (card with subtle shadow, adaptive border, and 4 mini cards)
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("mind_fresh_card"),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
          ),
          border = BorderStroke(
            1.dp,
            if (isDarkHome) Color(0xFF1F4E3B) else MaterialTheme.colorScheme.outlineVariant
          ),
          elevation = CardDefaults.cardElevation(defaultElevation = if (isDarkHome) 1.dp else 2.dp)
        ) {
          Column(
            modifier = Modifier.padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            IconSectionHeader(
              icon = Icons.Default.Eco,
              iconBgColor = if (isDarkHome) Color(0xFF34A853) else Color(0xFF7C3AED),
              title = "Mind Fresh",
              subtitle = "Take a break, keep your brain active!",
              onSeeAllClick = { viewModel.navigateTo(Screen.MindFresh()) },
              modifier = Modifier.padding(horizontal = 12.dp)
            )

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp)
                .testTag("mind_fresh_row"),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              MindFreshMiniCard(
                title = "Logic Puzzles",
                subtitle = "Think & solve",
                icon = Icons.Default.Psychology,
                iconTint = Color(0xFF2563EB),
                bgColor = MaterialTheme.colorScheme.surface,
                onClick = { viewModel.navigateTo(Screen.MindFresh(MindFreshTab.LOGIC_PUZZLES)) },
                testTag = "card_logic_puzzles"
              )
              MindFreshMiniCard(
                title = "Memory Game",
                subtitle = "Test your memory",
                icon = Icons.Default.SportsEsports,
                iconTint = Color(0xFF7C3AED),
                bgColor = MaterialTheme.colorScheme.surface,
                onClick = { viewModel.navigateTo(Screen.MindFresh(MindFreshTab.MEMORY_GAME)) },
                testTag = "card_memory_game"
              )
              MindFreshMiniCard(
                title = "Coding Riddles",
                subtitle = "Fun with logic",
                icon = Icons.Default.SentimentSatisfiedAlt,
                iconTint = Color(0xFF4F46E5),
                bgColor = MaterialTheme.colorScheme.surface,
                onClick = { viewModel.navigateTo(Screen.MindFresh(MindFreshTab.CODING_RIDDLES)) },
                testTag = "card_coding_riddles"
              )
              MindFreshMiniCard(
                title = "Programming Memes",
                subtitle = "Just for fun",
                icon = Icons.Default.Mood,
                iconTint = Color(0xFF6D28D9),
                bgColor = MaterialTheme.colorScheme.surface,
                onClick = { viewModel.navigateTo(Screen.MindFresh(MindFreshTab.PROGRAMMING_MEMES)) },
                testTag = "card_programming_memes"
              )
            }
          }
        }

        // 8. Your Progress Section
        val effectiveCompletedLessons = maxOf(
          uiState.completedTopicIds.size,
          uiState.masterySummary.completedLessonsCount
        )
        val effectiveQuizScore = if (uiState.masterySummary.quizzesCompletedCount > 0) {
          uiState.masterySummary.averageQuizScorePercent
        } else {
          uiState.profile.quizAverageScore
        }
        YourProgressCard(
          topicsCompleted = effectiveCompletedLessons,
          quizScorePercent = effectiveQuizScore,
          practiceSolved = uiState.profile.solvedProblemsCount,
          masterySummary = uiState.masterySummary,
          onClick = { viewModel.navigateTo(Screen.Progress) },
          modifier = Modifier.padding(horizontal = 16.dp)
        )
      }
          }
        }
      }
    }
  }

  if (uiState.showNotificationsDialog) {
    AlertDialog(
      onDismissRequest = { viewModel.toggleNotificationsDialog(false) },
      containerColor = MaterialTheme.colorScheme.surface,
      titleContentColor = MaterialTheme.colorScheme.onSurface,
      textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
      title = {
        Text(
          text = "PBrain Updates",
          fontWeight = FontWeight.Bold
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "• Daily Challenge Ready: Earn +25 XP on Today's Algorithms Quiz.",
            style = MaterialTheme.typography.bodyMedium
          )
          Text(
            text = "• Keep your ${uiState.profile.streakDays}-day streak going! Try 1 Coding Problem today.",
            style = MaterialTheme.typography.bodyMedium
          )
        }
      },
      confirmButton = {
        TextButton(onClick = {
          viewModel.toggleNotificationsDialog(false)
          viewModel.navigateTo(Screen.Quiz(QuizMode.DAILY_CHALLENGE))
        }) {
          Text("Try Daily Challenge")
        }
      },
      dismissButton = {
        TextButton(onClick = { viewModel.toggleNotificationsDialog(false) }) {
          Text("Close")
        }
      }
    )
  }
}

@Composable
private fun PbrainHomeHeader(
  widthClass: PbrainWindowWidthClass,
  themeMode: PbrainThemeMode,
  onCycleThemeClick: () -> Unit,
  onNotificationClick: () -> Unit
) {
  val isDark = isPbrainDarkTheme()
  val nextMode = when (themeMode) {
    PbrainThemeMode.SYSTEM -> PbrainThemeMode.LIGHT
    PbrainThemeMode.LIGHT -> PbrainThemeMode.DARK
    PbrainThemeMode.DARK -> PbrainThemeMode.SYSTEM
  }
  val themeContentDesc = stringResource(R.string.home_theme_toggle_cd, themeMode.label, nextMode.label)

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .statusBarsPadding()
      .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 2.dp)
      .testTag("pbrain_title_header"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.weight(1f)
    ) {
      Surface(
        shape = RoundedCornerShape(13.dp),
        color = if (isDark) Color(0xFF1E293B) else Color.White,
        border = BorderStroke(1.dp, if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0)),
        shadowElevation = 2.dp
      ) {
        Box(
          modifier = Modifier.padding(3.dp),
          contentAlignment = Alignment.Center
        ) {
          PbrainLogoMark(
            size = pbrainHomeLogoSize(widthClass),
            cornerRadius = 10.dp,
            modifier = Modifier.testTag("home_header_logo")
          )
        }
      }
      Spacer(modifier = Modifier.width(10.dp))
      Column {
        Text(
          text = "PBrain",
          fontSize = 23.sp,
          fontWeight = FontWeight.ExtraBold,
          color = if (isDark) Color.White else Color(0xFF0B1B54),
          letterSpacing = (-0.4).sp
        )
        Text(
          text = "Learn • Code • Practice • Grow",
          fontSize = 11.sp,
          color = if (isDark) Color(0xFF93C5FD) else Color(0xFF1E3A8A),
          fontWeight = FontWeight.SemiBold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }

    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp
      ) {
        IconButton(
          onClick = onNotificationClick,
          modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .testTag("notifications_button")
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Outlined.Notifications,
              contentDescription = "Notifications",
              tint = if (isDark) Color.White else Color(0xFF0B1B54),
              modifier = Modifier.size(22.dp)
            )
            Box(
              modifier = Modifier
                .size(16.dp)
                .align(Alignment.TopEnd)
                .offset(x = 4.dp, y = (-4).dp)
                .clip(CircleShape)
                .background(Color(0xFFEF4444)),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "2",
                color = Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold
              )
            }
          }
        }
      }

      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp
      ) {
        IconButton(
          onClick = onCycleThemeClick,
          modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .testTag("home_theme_toggle_button")
        ) {
          AnimatedContent(
            targetState = themeMode,
            transitionSpec = {
              (fadeIn(tween(180)) + scaleIn(
                initialScale = 0.85f,
                animationSpec = spring(stiffness = Spring.StiffnessMedium)
              )).togetherWith(fadeOut(tween(140)))
            },
            label = "home_theme_icon_transition"
          ) { mode ->
            val (icon, tint) = when (mode) {
              PbrainThemeMode.SYSTEM -> Icons.Default.BrightnessAuto to MaterialTheme.colorScheme.primary
              PbrainThemeMode.LIGHT -> Icons.Default.LightMode to pbrainWarningAccent()
              PbrainThemeMode.DARK -> Icons.Default.DarkMode to (if (isDark) Color(0xFF93C5FD) else Color(0xFF0B1B54))
            }
            Icon(
              imageVector = icon,
              contentDescription = themeContentDesc,
              tint = tint,
              modifier = Modifier.size(22.dp)
            )
          }
        }
      }
    }
  }
}

@Composable
private fun AiStudioLauncherCard(
  onOpenTab: (AiStudioTab, Boolean) -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    modifier = modifier
      .fillMaxWidth()
      .testTag("home_ai_studio_card"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      IconSectionHeader(
        icon = Icons.Default.AutoAwesome,
        iconBgColor = Color(0xFF7C3AED),
        title = "Pbrain AI Studio",
        subtitle = "Gemini Tutor • Google Search • Live Voice • Transcribe",
        onSeeAllClick = { onOpenTab(AiStudioTab.CHAT_AND_SEARCH, false) }
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        AiQuickChip(
          label = "AI Chat",
          icon = Icons.Default.ChatBubbleOutline,
          bg = Color(0xFFF3E8FF),
          fg = Color(0xFF6D28D9),
          onClick = { onOpenTab(AiStudioTab.CHAT_AND_SEARCH, false) },
          modifier = Modifier.weight(1f).testTag("home_ai_chat_button")
        )
        AiQuickChip(
          label = "Search",
          icon = Icons.Default.Language,
          bg = Color(0xFFECFDF5),
          fg = Color(0xFF047857),
          onClick = { onOpenTab(AiStudioTab.CHAT_AND_SEARCH, true) },
          modifier = Modifier.weight(1f).testTag("home_ai_search_button")
        )
        AiQuickChip(
          label = "Voice",
          icon = Icons.Default.RecordVoiceOver,
          bg = Color(0xFFEFF6FF),
          fg = Color(0xFF1D4ED8),
          onClick = { onOpenTab(AiStudioTab.VOICE_LIVE, false) },
          modifier = Modifier.weight(1f).testTag("home_ai_voice_button")
        )
        AiQuickChip(
          label = "Transcribe",
          icon = Icons.Default.GraphicEq,
          bg = Color(0xFFFEF3C7),
          fg = Color(0xFFB45309),
          onClick = { onOpenTab(AiStudioTab.TRANSCRIBE, false) },
          modifier = Modifier.weight(1f).testTag("home_ai_transcribe_button")
        )
      }

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFEEF2FF),
        border = BorderStroke(1.dp, Color(0xFFC7D2FE)),
        modifier = Modifier
          .fillMaxWidth()
          .defaultMinSize(minHeight = 44.dp)
          .clip(RoundedCornerShape(12.dp))
          .clickable { onOpenTab(AiStudioTab.LEARNING_3D, false) }
          .testTag("home_ai_3d_labs_button")
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 9.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Icon(
              imageVector = Icons.Default.ViewInAr,
              contentDescription = "Three.js 3D Interactive Labs",
              tint = Color(0xFF4338CA),
              modifier = Modifier.size(18.dp)
            )
            Text(
              text = "3D Interactive Labs • 6 Scenes (EN / ಕನ್ನಡ)",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF312E81),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
          Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = Color(0xFF4338CA),
            modifier = Modifier.size(18.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun Judge0RunnerLauncherCard(
  onOpenRunner: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isDark = isPbrainDarkTheme()
  Card(
    modifier = modifier
      .fillMaxWidth()
      .clickable { onOpenRunner() }
      .testTag("home_judge0_runner_card"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Box(
        modifier = Modifier
          .size(42.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(if (isDark) Color(0xFF064E3B) else MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.Terminal,
          contentDescription = "Judge0 Code Runner",
          tint = if (isDark) Color(0xFF10B981) else MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(22.dp)
        )
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Judge0 Code Runner",
          fontSize = 15.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = "Write & run live snippets in 11 languages",
          fontSize = 11.5.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isDark) Color(0xFF059669) else MaterialTheme.colorScheme.primary,
        modifier = Modifier
          .defaultMinSize(minHeight = 48.dp)
          .clip(RoundedCornerShape(12.dp))
          .clickable { onOpenRunner() }
          .testTag("home_judge0_run_button")
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Icon(
            imageVector = Icons.Default.PlayArrow,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(16.dp)
          )
          Text(
            text = "Open",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
          )
        }
      }
    }
  }
}

@Composable
private fun CareerRoadmapLauncherCard(
  onOpenRoadmap: (String?) -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    modifier = modifier
      .fillMaxWidth()
      .clickable { onOpenRoadmap(null) }
      .testTag("home_roadmap_card"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Box(
          modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Route,
            contentDescription = "Career Learning Roadmaps",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
          )
        }

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Career Learning Roadmaps",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "Step-by-step tracks for Full Stack, AI & Systems",
            fontSize = 11.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onOpenRoadmap(null) }
            .testTag("home_roadmap_open_button")
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            Text(
              text = "Explore",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimary
            )
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.size(15.dp)
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        RoadmapTrackPill(
          label = "Full Stack",
          bg = Color(0xFFEFF6FF),
          fg = Color(0xFF1D4ED8),
          onClick = { onOpenRoadmap("full_stack") },
          modifier = Modifier.weight(1f).testTag("home_roadmap_full_stack_chip")
        )
        RoadmapTrackPill(
          label = "AI Engineer",
          bg = Color(0xFFF3E8FF),
          fg = Color(0xFF6D28D9),
          onClick = { onOpenRoadmap("ai_engineer") },
          modifier = Modifier.weight(1f).testTag("home_roadmap_ai_chip")
        )
        RoadmapTrackPill(
          label = "Data Science",
          bg = Color(0xFFECFEFF),
          fg = Color(0xFF0E7490),
          onClick = { onOpenRoadmap("data_scientist") },
          modifier = Modifier.weight(1f).testTag("home_roadmap_data_chip")
        )
      }
    }
  }
}

@Composable
private fun LinuxTerminalLauncherCard(
  onOpenSimulator: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isDark = isPbrainDarkTheme()
  Card(
    modifier = modifier
      .fillMaxWidth()
      .clickable { onOpenSimulator() }
      .testTag("home_linux_simulator_card"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Box(
        modifier = Modifier
          .size(42.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(if (isDark) Color(0xFF0F172A) else Color(0xFFF3E8FF)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.Terminal,
          contentDescription = "Linux CLI Simulator",
          tint = if (isDark) Color(0xFF34D399) else Color(0xFF7C3AED),
          modifier = Modifier.size(22.dp)
        )
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Linux CLI Practice Simulator",
          fontSize = 15.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = "Interactive bash terminal with 10 guided labs",
          fontSize = 11.5.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isDark) Color(0xFF0F172A) else Color(0xFF7C3AED),
        modifier = Modifier
          .defaultMinSize(minHeight = 48.dp)
          .clip(RoundedCornerShape(12.dp))
          .clickable { onOpenSimulator() }
          .testTag("home_linux_simulator_open_button")
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Text(
            text = "Practice",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (isDark) Color(0xFF34D399) else Color.White
          )
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = if (isDark) Color(0xFF34D399) else Color.White,
            modifier = Modifier.size(15.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun DsaVisualLauncherCard(
  onOpenDsa: () -> Unit,
  onOpenDsaTopic: (String) -> Unit,
  onOpenDsaPractice: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isDark = isPbrainDarkTheme()
  Card(
    modifier = modifier
      .fillMaxWidth()
      .clickable { onOpenDsa() }
      .testTag("home_dsa_visual_card"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Box(
          modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isDark) Color(0xFF1E293B) else Color(0xFFEFF6FF)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.AccountTree,
            contentDescription = "DSA Visual Learning",
            tint = if (isDark) Color(0xFF60A5FA) else Color(0xFF2563EB),
            modifier = Modifier.size(22.dp)
          )
        }

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "DSA Visual Learning Studio",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "15 animated data structures & 29 coding labs",
            fontSize = 11.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (isDark) Color(0xFF1E293B) else Color(0xFF2563EB),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onOpenDsa() }
            .testTag("home_dsa_open_button")
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            Text(
              text = "Explore",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = if (isDark) Color(0xFF60A5FA) else Color.White
            )
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = null,
              tint = if (isDark) Color(0xFF60A5FA) else Color.White,
              modifier = Modifier.size(15.dp)
            )
          }
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        val topicShortcuts = listOf(
          "arrays" to "Arrays",
          "trees" to "Trees",
          "graphs" to "Graphs",
          "sorting_algorithms" to "Sorting",
          "dynamic_programming" to "DP"
        )
        topicShortcuts.forEach { (topicId, label) ->
          val accent = Color(0xFF2563EB)
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = accent.copy(alpha = 0.09f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .clip(RoundedCornerShape(10.dp))
              .clickable { onOpenDsaTopic(topicId) }
              .testTag("home_dsa_chip_$topicId")
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
              Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDark) Color(0xFF93C5FD) else accent
              )
            }
          }
        }
        val practiceAccent = Color(0xFF4F46E5)
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = practiceAccent.copy(alpha = 0.1f),
          border = BorderStroke(1.dp, practiceAccent.copy(alpha = 0.26f)),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable { onOpenDsaPractice() }
            .testTag("home_dsa_chip_practice")
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
          ) {
            Text(
              text = "Practice (29)",
              fontSize = 11.5.sp,
              fontWeight = FontWeight.Bold,
              color = if (isDark) Color(0xFFA5B4FC) else practiceAccent
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CampusInterviewHomeSection(
  onOpenTab: (InterviewPrepTab) -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    modifier = modifier
      .fillMaxWidth()
      .testTag("home_campus_interview_section"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      IconSectionHeader(
        icon = Icons.Default.Work,
        iconBgColor = Color(0xFF6D28D9),
        title = "Campus Interview Prep",
        subtitle = "Technical • HR • Aptitude • Coding • AI & Voice Mock",
        onSeeAllClick = { onOpenTab(InterviewPrepTab.TECHNICAL) }
      )

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        listOf(
          InterviewPrepTab.TECHNICAL to Color(0xFF2563EB),
          InterviewPrepTab.HR to Color(0xFFE11D48),
          InterviewPrepTab.APTITUDE to Color(0xFF059669),
          InterviewPrepTab.CODING to Color(0xFF4F46E5),
          InterviewPrepTab.AI_MOCK to Color(0xFF7C3AED),
          InterviewPrepTab.PROGRESS to Color(0xFFD97706)
        ).forEach { (tab, baseAccent) ->
          val resolvedAccent = pbrainAdaptiveAccent(baseAccent)
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = resolvedAccent.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, resolvedAccent.copy(alpha = 0.28f)),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .clip(RoundedCornerShape(12.dp))
              .clickable { onOpenTab(tab) }
              .testTag("home_interview_pill_${tab.name.lowercase()}")
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
              Text(
                text = tab.label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = resolvedAccent,
                maxLines = 1
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PBrainQuizZoneLauncherCard(
  onOpenQuizZone: (String?) -> Unit,
  modifier: Modifier = Modifier
) {
  val isDark = isPbrainDarkTheme()
  Card(
    modifier = modifier
      .fillMaxWidth()
      .clickable { onOpenQuizZone(null) }
      .testTag("home_quiz_zone_card"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 1.dp else 2.dp)
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Box(
          modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
              Brush.linearGradient(listOf(Color(0xFF2563EB), Color(0xFF7C3AED)))
            ),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.EmojiEvents,
            contentDescription = "PBrain Quiz Zone",
            tint = Color.White,
            modifier = Modifier.size(22.dp)
          )
        }

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "PBrain Quiz Zone",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "16 Subjects • 480+ Timed Qs • Easy/Medium/Hard & Solutions",
            fontSize = 11.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onOpenQuizZone(null) }
            .testTag("home_quiz_zone_open_button")
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            Text(
              text = "Start",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimary
            )
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.size(15.dp)
            )
          }
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        listOf(
          "c_programming" to "C",
          "python" to "Python",
          "java" to "Java",
          "javascript" to "JavaScript",
          "sql" to "SQL",
          "data_structures" to "DSA",
          "machine_learning" to "ML",
          "artificial_intelligence" to "AI"
        ).forEachIndexed { idx, (catId, label) ->
          val accent = pbrainAdaptiveAccent(if (idx % 2 == 0) Color(0xFF2563EB) else Color(0xFF7C3AED))
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = accent.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .clip(RoundedCornerShape(10.dp))
              .clickable { onOpenQuizZone(catId) }
              .testTag("home_quiz_zone_chip_$catId")
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
              Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = accent
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun RoadmapTrackPill(
  label: String,
  bg: Color,
  fg: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isDark = isPbrainDarkTheme()
  val resolvedFg = pbrainAdaptiveAccent(fg)
  Surface(
    modifier = modifier
      .defaultMinSize(minHeight = 48.dp)
      .clip(RoundedCornerShape(10.dp))
      .clickable { onClick() },
    shape = RoundedCornerShape(10.dp),
    color = if (isDark) resolvedFg.copy(alpha = 0.16f) else bg,
    border = BorderStroke(1.dp, resolvedFg.copy(alpha = if (isDark) 0.34f else 0.18f))
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
    ) {
      Text(
        text = label,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = resolvedFg,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
private fun AiQuickChip(
  label: String,
  icon: ImageVector,
  bg: Color,
  fg: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isDark = isPbrainDarkTheme()
  val resolvedFg = pbrainAdaptiveAccent(fg)
  Surface(
    modifier = modifier
      .defaultMinSize(minHeight = 48.dp)
      .clip(RoundedCornerShape(12.dp))
      .clickable { onClick() },
    shape = RoundedCornerShape(12.dp),
    color = if (isDark) resolvedFg.copy(alpha = 0.16f) else bg,
    border = BorderStroke(1.dp, resolvedFg.copy(alpha = if (isDark) 0.34f else 0.18f))
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = resolvedFg,
        modifier = Modifier.size(18.dp)
      )
      Spacer(modifier = Modifier.height(3.dp))
      Text(
        text = label,
        fontSize = 10.5.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
private fun IconSectionHeader(
  icon: ImageVector,
  iconBgColor: Color,
  title: String,
  subtitle: String,
  onSeeAllClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier = Modifier
          .size(32.dp)
          .clip(CircleShape)
          .background(iconBgColor),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(18.dp)
        )
      }
      Spacer(modifier = Modifier.width(10.dp))
      Column {
        Text(
          text = title,
          fontSize = 15.5.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = subtitle,
          fontSize = 11.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier
        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        .clip(RoundedCornerShape(8.dp))
        .clickable { onSeeAllClick() }
        .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
      Text(
        text = "See All",
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary
      )
      Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(16.dp)
      )
    }
  }
}

@Composable
private fun ZoneActionCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  iconTint: Color,
  cardBackground: Color,
  arrowTint: Color,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier
) {
  val isDark = isPbrainDarkTheme()
  val resolvedIconTint = pbrainAdaptiveAccent(iconTint)
  val resolvedArrowTint = pbrainAdaptiveAccent(arrowTint)
  Card(
    modifier = modifier
      .clickable { onClick() }
      .testTag(testTag),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (isDark) resolvedIconTint.copy(alpha = 0.14f) else cardBackground
    ),
    border = BorderStroke(
      1.dp,
      if (isDark) resolvedIconTint.copy(alpha = 0.34f) else MaterialTheme.colorScheme.outlineVariant
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 2.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 10.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.SpaceBetween
    ) {
      Box(
        modifier = Modifier
          .size(34.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(resolvedIconTint.copy(alpha = if (isDark) 0.24f else 0.12f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = resolvedIconTint,
          modifier = Modifier.size(19.dp)
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = title,
            fontSize = 11.5.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = subtitle,
            fontSize = 9.5.sp,
            lineHeight = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
          )
        }
        Spacer(modifier = Modifier.width(2.dp))
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowForward,
          contentDescription = null,
          tint = resolvedArrowTint,
          modifier = Modifier.size(13.dp)
        )
      }
    }
  }
}

@Composable
private fun MindFreshMiniCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  iconTint: Color,
  bgColor: Color,
  onClick: () -> Unit,
  testTag: String
) {
  val isDark = isPbrainDarkTheme()
  val resolvedIconTint = pbrainAdaptiveAccent(iconTint)
  Card(
    modifier = Modifier
      .width(142.dp)
      .clickable { onClick() }
      .testTag(testTag),
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (isDark) resolvedIconTint.copy(alpha = 0.14f) else bgColor
    ),
    border = BorderStroke(
      1.dp,
      if (isDark) resolvedIconTint.copy(alpha = 0.34f) else MaterialTheme.colorScheme.outlineVariant
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 1.5.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 10.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(30.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(resolvedIconTint.copy(alpha = if (isDark) 0.24f else 0.12f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = resolvedIconTint,
          modifier = Modifier.size(17.dp)
        )
      }
      Spacer(modifier = Modifier.width(8.dp))
      Column {
        Text(
          text = title,
          fontSize = 11.5.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = subtitle,
          fontSize = 9.5.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
  }
}

@Composable
private fun OverallMasteryBannerCard(
  mastery: OverallMasterySummary,
  fallbackQuizPercent: Int,
  fallbackCompletedCount: Int,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isDark = isPbrainDarkTheme()
  val lessonsCount = maxOf(mastery.completedLessonsCount, fallbackCompletedCount)
  val quizAvg = if (mastery.quizzesCompletedCount > 0) {
    mastery.averageQuizScorePercent
  } else {
    fallbackQuizPercent
  }
  val baseTierAccent = when (mastery.masteryTier) {
    MasteryTier.EXPLORER -> Color(0xFF2563EB)
    MasteryTier.APPRENTICE -> Color(0xFF4F46E5)
    MasteryTier.BUILDER -> Color(0xFF7C3AED)
    MasteryTier.PROFICIENT -> Color(0xFF6D28D9)
    MasteryTier.MASTER -> Color(0xFF2563EB)
  }
  val tierAccent = pbrainAdaptiveAccent(baseTierAccent)
  val cardBg = MaterialTheme.colorScheme.surface
  val badgeBg = if (isDark) tierAccent.copy(alpha = 0.2f) else tierAccent.copy(alpha = 0.12f)

  Card(
    modifier = modifier
      .fillMaxWidth()
      .clickable { onClick() }
      .testTag("home_mastery_card"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = cardBg),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 1.dp else 2.dp)
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(badgeBg),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.WorkspacePremium,
              contentDescription = "Overall Mastery",
              tint = tierAccent,
              modifier = Modifier.size(20.dp)
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = "Overall Mastery Level",
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "Tracked across lessons & quizzes",
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = badgeBg
          ) {
            Text(
              text = mastery.masteryTier.label,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = tierAccent,
              modifier = Modifier
                .padding(horizontal = 10.dp, vertical = 4.dp)
                .testTag("home_mastery_level_badge")
            )
          }
          Text(
            text = "${mastery.overallMasteryPercent}%",
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            color = tierAccent,
            modifier = Modifier.testTag("home_mastery_percent_text")
          )
        }
      }

      LinearProgressIndicator(
        progress = { (mastery.overallMasteryPercent / 100f).coerceIn(0f, 1f) },
        modifier = Modifier
          .fillMaxWidth()
          .height(8.dp)
          .clip(RoundedCornerShape(6.dp))
          .testTag("home_mastery_progress_bar"),
        color = tierAccent,
        trackColor = if (isDark) MaterialTheme.colorScheme.surfaceContainerHighest else Color(0xFFE2E8F0)
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.School,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(14.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "$lessonsCount Lessons Completed",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.testTag("home_mastery_lessons_text")
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = Color(0xFFF59E0B),
            modifier = Modifier.size(14.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "$quizAvg% Quiz Avg",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.testTag("home_mastery_quiz_text")
          )
        }
      }
    }
  }
}

@Composable
private fun YourProgressCard(
  topicsCompleted: Int,
  quizScorePercent: Int,
  practiceSolved: Int,
  masterySummary: OverallMasterySummary,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    modifier = modifier
      .fillMaxWidth()
      .clickable { onClick() }
      .testTag("your_progress_card"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.BarChart,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Column {
            Text(
              text = "Your Progress",
              fontSize = 15.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "Mastery: ${masterySummary.overallMasteryPercent}% (${masterySummary.masteryTier.label})",
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
        Icon(
          imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
          contentDescription = "Open Progress",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(20.dp)
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically
      ) {
        ProgressStatItem(
          icon = Icons.Default.CheckBox,
          iconTint = MaterialTheme.colorScheme.primary,
          value = "$topicsCompleted",
          label = "Lessons Completed",
          modifier = Modifier.weight(1f)
        )
        VerticalDivider(
          color = MaterialTheme.colorScheme.outlineVariant,
          modifier = Modifier.fillMaxHeight().padding(vertical = 4.dp)
        )
        ProgressStatItem(
          icon = Icons.Default.Star,
          iconTint = Color(0xFFF59E0B),
          value = "$quizScorePercent%",
          label = "Quiz Score",
          modifier = Modifier.weight(1f).padding(start = 8.dp)
        )
        VerticalDivider(
          color = MaterialTheme.colorScheme.outlineVariant,
          modifier = Modifier.fillMaxHeight().padding(vertical = 4.dp)
        )
        ProgressStatItem(
          icon = Icons.Default.Code,
          iconTint = MaterialTheme.colorScheme.primary,
          value = "$practiceSolved",
          label = "Practice Problems",
          modifier = Modifier.weight(1f).padding(start = 8.dp)
        )
      }
    }
  }
}

@Composable
private fun ProgressStatItem(
  icon: ImageVector,
  iconTint: Color,
  value: String,
  label: String,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier.padding(end = 2.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = iconTint,
      modifier = Modifier.size(18.dp)
    )
    Spacer(modifier = Modifier.width(6.dp))
    Column {
      Text(
        text = value,
        fontSize = 14.sp,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.onSurface
      )
      Text(
        text = label,
        fontSize = 9.5.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
fun EmptySearchState(
  query: String,
  modifier: Modifier = Modifier
) {
  Card(
    modifier = modifier
      .fillMaxWidth()
      .padding(vertical = 16.dp)
      .testTag("empty_search_card"),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(32.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      Icon(
        imageVector = Icons.Default.SearchOff,
        contentDescription = "No results",
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(44.dp)
      )
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = "No topics found for \"$query\"",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "Try searching for C, C++, Python, Java, Linux, ML, or R",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
      )
    }
  }
}
