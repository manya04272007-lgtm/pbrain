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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
    quizZoneViewModel.startInitialCategoryDirectlyIfProvided(initialCategoryId)
  }

  BackHandler {
    if (!quizZoneViewModel.handleBackAction()) {
      onNavigateBack()
    }
  }

  val headerTitle = when (uiState.stage) {
    QuizZoneStage.HUB -> "PBrain Quiz Zone"
    QuizZoneStage.CONFIG,
    QuizZoneStage.ACTIVE -> uiState.activeCategoryDisplayName
    QuizZoneStage.RESULT -> uiState.latestResult?.categoryName ?: "Quiz Complete"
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
                size = 32.dp,
                modifier = Modifier.testTag("quiz_zone_header_logo")
              )
              Text(
                text = headerTitle,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = QuizZonePalette.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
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
      val contentMaxWidth = if (uiState.stage == QuizZoneStage.HUB) 960.dp else 700.dp

      Box(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = contentMaxWidth)
      ) {
        when (uiState.stage) {
          QuizZoneStage.HUB -> {
            QuizZoneCategorySelectionContent(
              uiState = uiState,
              onSelectCategory = quizZoneViewModel::startCategoryQuiz
            )
          }

          QuizZoneStage.CONFIG -> {
            // Skip intermediate topic/config screen and go directly to the selected category's questions.
            LaunchedEffect(uiState.isBrowseMode, uiState.selectedBrowseCategory, uiState.selectedCategory) {
              if (uiState.isBrowseMode) {
                quizZoneViewModel.startCategoryQuiz(uiState.selectedBrowseCategory)
              } else {
                quizZoneViewModel.startLegacyCategoryQuiz(uiState.selectedCategory)
              }
            }
          }

          QuizZoneStage.ACTIVE -> {
            QuizZoneSimpleQuestionContent(
              uiState = uiState,
              onSelectOption = quizZoneViewModel::selectOption,
              onNextQuestion = quizZoneViewModel::nextOrFinishSimpleQuiz
            )
          }

          QuizZoneStage.RESULT -> {
            val result = uiState.latestResult
            if (result != null) {
              QuizZoneSimpleResultContent(
                result = result,
                onRestart = quizZoneViewModel::restartSimpleQuiz,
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
