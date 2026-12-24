package com.example.ui.screens.quizzone

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.quizzone.QuizZoneBrowseCategory
import com.example.data.quizzone.QuizZoneResultRecord
import com.example.ui.components.PbrainLogoMark
import com.example.ui.viewmodel.QuizZoneHubTab
import com.example.ui.viewmodel.QuizZoneStage
import com.example.ui.viewmodel.QuizZoneViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizZoneScreen(
  initialCategoryId: String? = null,
  onNavigateBack: () -> Unit,
  onRecordResult: ((QuizZoneResultRecord) -> Unit)? = null,
  modifier: Modifier = Modifier,
  quizZoneViewModel: QuizZoneViewModel = viewModel(
    factory = QuizZoneViewModel.factory(LocalContext.current)
  )
) {
  val uiState by quizZoneViewModel.uiState.collectAsStateWithLifecycle()
  val lifecycleOwner = LocalLifecycleOwner.current

  DisposableEffect(lifecycleOwner, quizZoneViewModel) {
    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_PAUSE,
        Lifecycle.Event.ON_STOP -> quizZoneViewModel.pauseCountdownForLifecycle()
        Lifecycle.Event.ON_RESUME -> quizZoneViewModel.resumeCountdownForLifecycle()
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
      quizZoneViewModel.pauseCountdownForLifecycle()
    }
  }

  LaunchedEffect(onRecordResult) {
    quizZoneViewModel.setOnQuizCompletedListener(onRecordResult)
  }

  LaunchedEffect(initialCategoryId) {
    quizZoneViewModel.openInitialCategoryIfProvided(initialCategoryId)
  }

  BackHandler {
    if (!quizZoneViewModel.handleBackAction()) {
      onNavigateBack()
    }
  }

  val headerTitle = when (uiState.stage) {
    QuizZoneStage.HUB -> "PBrain Quiz Zone"
    QuizZoneStage.CONFIG -> uiState.activeCategoryDisplayName
    QuizZoneStage.ACTIVE -> uiState.activeCategoryDisplayName
    QuizZoneStage.RESULT -> "Quiz Results & Review"
  }
  val headerSubtitle = when (uiState.stage) {
    QuizZoneStage.HUB -> "${QuizZoneBrowseCategory.SUBJECT_CATEGORIES.size} Categories • ${uiState.totalBankQuestionsCount} MCQs"
    QuizZoneStage.CONFIG -> "Browse MCQs or start a timed quiz"
    QuizZoneStage.ACTIVE -> {
      val total = uiState.activeQuestions.size
      if (total > 0) "${uiState.selectedTopic} • ${uiState.currentIndex + 1}/$total" else uiState.selectedTopic
    }
    QuizZoneStage.RESULT -> "${uiState.latestResult?.categoryName ?: ""} Score Summary"
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = QuizZonePalette.Background,
    contentWindowInsets = WindowInsets.systemBars,
    topBar = {
      Column(modifier = Modifier.background(QuizZonePalette.CardSurface)) {
        TopAppBar(
          title = {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              PbrainLogoMark(
                size = 34.dp,
                modifier = Modifier.testTag("quiz_zone_header_logo")
              )
              Column {
                Text(
                  text = headerTitle,
                  fontSize = 17.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = QuizZonePalette.TextPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Text(
                  text = headerSubtitle,
                  fontSize = 11.5.sp,
                  color = QuizZonePalette.TextSecondary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
            }
          },
          navigationIcon = {
            IconButton(
              onClick = {
                if (!quizZoneViewModel.handleBackAction()) {
                  onNavigateBack()
                }
              },
              modifier = Modifier.testTag("quiz_zone_back_button")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = QuizZonePalette.TextPrimary
              )
            }
          },
          actions = {
            if (uiState.stage == QuizZoneStage.HUB) {
              IconButton(
                onClick = { quizZoneViewModel.selectHubTab(QuizZoneHubTab.HISTORY) },
                modifier = Modifier.testTag("quiz_zone_top_history_button")
              ) {
                Icon(
                  imageVector = Icons.Default.History,
                  contentDescription = "Score History",
                  tint = QuizZonePalette.Purple
                )
              }
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = QuizZonePalette.CardSurface,
            titleContentColor = QuizZonePalette.TextPrimary
          )
        )
        HorizontalDivider(color = QuizZonePalette.Border, thickness = 1.dp)
      }
    }
  ) { paddingValues ->
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .background(QuizZonePalette.Background)
        .padding(paddingValues),
      contentAlignment = Alignment.TopCenter
    ) {
      val contentMaxWidth = if (uiState.stage == QuizZoneStage.HUB) 1080.dp else 760.dp
      val contentModifier = Modifier
        .fillMaxSize()
        .widthIn(max = contentMaxWidth)

      Box(modifier = contentModifier) {
        when (uiState.stage) {
          QuizZoneStage.HUB -> {
            QuizZoneHubContent(
              uiState = uiState,
              onSelectTab = quizZoneViewModel::selectHubTab,
              onSearchQueryChanged = quizZoneViewModel::onSearchQueryChanged,
              onOpenBrowseCategory = { cat -> quizZoneViewModel.openBrowseCategory(cat) },
              onOpenAllQuestionsWithSearch = quizZoneViewModel::openAllQuestionsWithSearch,
              onResumeSavedQuiz = quizZoneViewModel::resumeSavedQuiz,
              onDiscardSavedQuiz = quizZoneViewModel::discardSavedQuiz,
              onOpenHistoryReview = quizZoneViewModel::openHistoryResultReview,
              onClearHistory = quizZoneViewModel::clearHistory
            )
          }

          QuizZoneStage.CONFIG -> {
            val configKey = if (uiState.isBrowseMode) "browse_${uiState.selectedBrowseCategory.id}" else "legacy_${uiState.selectedCategory.id}"
            androidx.compose.runtime.key(configKey) {
              QuizZoneConfigContent(
                uiState = uiState,
                onQuestionSearchChanged = quizZoneViewModel::onQuestionSearchChanged,
                onSelectTopic = quizZoneViewModel::selectTopicFilter,
                onSelectDifficulty = quizZoneViewModel::selectDifficultyFilter,
                onSelectCount = quizZoneViewModel::selectRequestedCount,
                onToggleRandomize = quizZoneViewModel::setRandomizeQuestions,
                onResetFilters = quizZoneViewModel::resetConfigFilters,
                onToggleRevealQuestion = quizZoneViewModel::toggleRevealQuestion,
                onToggleRevealAllAnswers = quizZoneViewModel::toggleRevealAllAnswers,
                onShowMoreQuestions = quizZoneViewModel::showMoreBrowseQuestions,
                onStartQuiz = quizZoneViewModel::startConfiguredQuiz
              )
            }
          }

          QuizZoneStage.ACTIVE -> {
            QuizZoneActiveContent(
              uiState = uiState,
              onSelectOption = quizZoneViewModel::selectOption,
              onPrevious = quizZoneViewModel::previousQuestion,
              onNext = quizZoneViewModel::nextQuestion,
              onJumpTo = quizZoneViewModel::jumpToQuestion,
              onRequestSubmit = quizZoneViewModel::requestSubmitConfirmation,
              onConfirmSubmit = { quizZoneViewModel.confirmSubmitQuiz(timedOut = false) },
              onDismissSubmit = quizZoneViewModel::dismissSubmitConfirmation
            )
          }

          QuizZoneStage.RESULT -> {
            val result = uiState.latestResult
            if (result != null) {
              QuizZoneResultContent(
                result = result,
                reviewFilter = uiState.reviewFilter,
                onSelectReviewFilter = quizZoneViewModel::setReviewFilter,
                onRetakeQuiz = quizZoneViewModel::retakeLastQuiz,
                onBackToCategories = { quizZoneViewModel.returnToHub(QuizZoneHubTab.CATEGORIES) }
              )
            } else {
              quizZoneViewModel.returnToHub(QuizZoneHubTab.CATEGORIES)
            }
          }
        }
      }
    }
  }
}
