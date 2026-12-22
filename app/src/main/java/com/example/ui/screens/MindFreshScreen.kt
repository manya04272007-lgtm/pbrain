package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.mindfresh.MindFreshRepository
import com.example.model.MindFreshCategory
import com.example.ui.screens.mindfresh.DevMemesGalleryView
import com.example.ui.screens.mindfresh.MemoryMatchGameCard
import com.example.ui.screens.mindfresh.MindFreshCategoryLobbyView
import com.example.ui.screens.mindfresh.MindFreshChallengeArenaView
import com.example.ui.screens.mindfresh.MindFreshColorfulCategoryCard
import com.example.ui.screens.mindfresh.MindFreshOverviewDashboard
import com.example.ui.screens.mindfresh.MindFreshSummaryCard
import com.example.ui.screens.mindfresh.MissingWordsGameScreen
import com.example.ui.viewmodel.MindFreshViewMode
import com.example.ui.viewmodel.MindFreshViewModel
import com.example.ui.viewmodel.MissingWordsScreenMode
import com.example.ui.viewmodel.MissingWordsViewModel
import com.example.ui.viewmodel.PbrainUiState
import com.example.ui.viewmodel.PbrainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MindFreshScreen(
  viewModel: PbrainViewModel,
  uiState: PbrainUiState,
  modifier: Modifier = Modifier,
  mindFreshViewModel: MindFreshViewModel = viewModel(
    factory = MindFreshViewModel.provideFactory(LocalContext.current)
  )
) {
  val context = LocalContext.current
  val missingWordsViewModel: MissingWordsViewModel = viewModel(
    factory = MissingWordsViewModel.factory(context)
  )
  val mfState by mindFreshViewModel.uiState.collectAsStateWithLifecycle()
  val mwState by missingWordsViewModel.uiState.collectAsStateWithLifecycle()
  val activeHomeTab = uiState.activeMindFreshTab

  LaunchedEffect(activeHomeTab) {
    mindFreshViewModel.applyHomeTabLink(activeHomeTab)
  }

  val navigateBackAction = remember(viewModel, mindFreshViewModel, missingWordsViewModel) {
    {
      if (mindFreshViewModel.uiState.value.viewMode == MindFreshViewMode.FIND_MISSING_WORDS &&
        missingWordsViewModel.uiState.value.screenMode == MissingWordsScreenMode.PLAYING
      ) {
        missingWordsViewModel.openLevelMap()
      } else if (mindFreshViewModel.uiState.value.viewMode != MindFreshViewMode.CATEGORY_HUB) {
        mindFreshViewModel.openHub()
      } else {
        viewModel.navigateBack()
      }
      Unit
    }
  }

  BackHandler(enabled = mfState.viewMode != MindFreshViewMode.CATEGORY_HUB) {
    if (mfState.viewMode == MindFreshViewMode.FIND_MISSING_WORDS &&
      mwState.screenMode == MissingWordsScreenMode.PLAYING
    ) {
      missingWordsViewModel.openLevelMap()
    } else {
      mindFreshViewModel.openHub()
    }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = when (mfState.viewMode) {
      MindFreshViewMode.FIND_MISSING_WORDS -> Color(0xFFE7F4FD)
      MindFreshViewMode.PROGRAMMING_MEMES -> MaterialTheme.colorScheme.background
      else -> Color.White
    },
    topBar = {
      if (mfState.viewMode != MindFreshViewMode.FIND_MISSING_WORDS) {
        val isMemesMode = mfState.viewMode == MindFreshViewMode.PROGRAMMING_MEMES
        TopAppBar(
          title = {
            Column {
              Text(
                text = if (isMemesMode) "Dev Memes" else "Mind Fresh Zone",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isMemesMode) MaterialTheme.colorScheme.onSurface else Color(0xFF0F172A)
              )
              Text(
                text = when {
                  isMemesMode -> "Just for Fun • 32 Funny Programming Pictures"
                  mfState.cachedCategoryCounts.isNotEmpty() ->
                    "Brain Training • ${mfState.cachedCategoryCounts.size}/15 Categories Cached Offline"
                  else -> "Brain Training • 15 Categories • Daily Rewards"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (isMemesMode) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFF64748B)
              )
            }
          },
          navigationIcon = {
            IconButton(
              onClick = navigateBackAction,
              modifier = Modifier.testTag("mind_fresh_back_button")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = if (isMemesMode) MaterialTheme.colorScheme.onSurface else Color(0xFF0F172A)
              )
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = if (isMemesMode) MaterialTheme.colorScheme.surface else Color.White
          )
        )
      }
    }
  ) { paddingValues ->
    if (mfState.viewMode == MindFreshViewMode.FIND_MISSING_WORDS) {
      MissingWordsGameScreen(
        viewModel = missingWordsViewModel,
        onExitToHub = { mindFreshViewModel.openHub() },
        modifier = Modifier
          .fillMaxSize()
          .padding(paddingValues)
      )
      return@Scaffold
    }

    if (mfState.viewMode == MindFreshViewMode.PROGRAMMING_MEMES) {
      DevMemesGalleryView(
        onBackToHub = { mindFreshViewModel.openHub() },
        modifier = Modifier
          .fillMaxSize()
          .padding(paddingValues)
      )
      return@Scaffold
    }

    val listState = rememberLazyListState()
    val categoryPairs = remember { MindFreshCategory.entries.chunked(2) }

    LazyColumn(
      state = listState,
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .testTag("mind_fresh_screen_list"),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      when (mfState.viewMode) {
        MindFreshViewMode.CATEGORY_HUB -> {
          item(key = "hub_dashboard", contentType = "dashboard") {
            MindFreshOverviewDashboard(
              progress = mfState.progress,
              onStartDailyChallenge = remember(mindFreshViewModel) {
                { mindFreshViewModel.openCategory(MindFreshCategory.DAILY_BRAIN_CHALLENGE) }
              },
              onOpenMemes = remember(mindFreshViewModel) {
                { mindFreshViewModel.openProgrammingMemes() }
              },
              onOpenMissingWords = remember(mindFreshViewModel) {
                { mindFreshViewModel.openMissingWordsGame() }
              }
            )
          }

          item(key = "hub_section_header", contentType = "header") {
            Text(
              text = "All 15 Mind Fresh Categories",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF0F172A),
              modifier = Modifier.padding(top = 4.dp)
            )
          }

          items(
            items = categoryPairs,
            key = { rowCats -> rowCats.joinToString("_") { it.name } },
            contentType = { "category_row" }
          ) { rowCats ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              rowCats.forEach { cat ->
                MindFreshColorfulCategoryCard(
                  category = cat,
                  questionCount = MindFreshRepository.questionCountEstimate(cat),
                  stat = mfState.progress.categoryStats[cat.name],
                  onClick = remember(cat, mindFreshViewModel) {
                    { mindFreshViewModel.openCategory(cat) }
                  },
                  modifier = Modifier.weight(1f)
                )
              }
              if (rowCats.size == 1) {
                Spacer(modifier = Modifier.weight(1f))
              }
            }
          }
        }

        MindFreshViewMode.CATEGORY_LOBBY -> {
          item(key = "lobby_${mfState.selectedCategory.name}", contentType = "lobby") {
            MindFreshCategoryLobbyView(
              uiState = mfState,
              onSelectDifficulty = remember(mindFreshViewModel) {
                { mindFreshViewModel.selectDifficulty(it) }
              },
              onStartChallenge = remember(mindFreshViewModel) {
                { mindFreshViewModel.startChallenge() }
              },
              onLoadPreviewPage = remember(mindFreshViewModel) {
                { mindFreshViewModel.loadPreviewPage(it) }
              },
              onRetryLoad = remember(mindFreshViewModel) {
                { mindFreshViewModel.retryCategoryLoad() }
              },
              onBackToHub = remember(mindFreshViewModel) {
                { mindFreshViewModel.openHub() }
              }
            )
          }
          if (mfState.selectedCategory == MindFreshCategory.MEMORY_CHALLENGES) {
            item(key = "memory_grid", contentType = "memory_grid") {
              MemoryMatchGameCard()
            }
          }
        }

        MindFreshViewMode.ACTIVE_CHALLENGE -> {
          item(key = "active_arena_${mfState.selectedCategory.name}", contentType = "arena") {
            MindFreshChallengeArenaView(
              uiState = mfState,
              remainingSecondsFlow = mindFreshViewModel.remainingSecondsFlow,
              onSelectOption = remember(mindFreshViewModel) {
                { mindFreshViewModel.selectOption(it) }
              },
              onSubmitAnswer = remember(mindFreshViewModel) {
                { mindFreshViewModel.submitAnswer() }
              },
              onNextQuestion = remember(mindFreshViewModel) {
                { mindFreshViewModel.nextQuestionOrFinish() }
              },
              onFinishEarly = remember(mindFreshViewModel) {
                { mindFreshViewModel.finishChallenge() }
              }
            )
          }
        }

        MindFreshViewMode.SUMMARY -> {
          item(key = "summary_card", contentType = "summary") {
            MindFreshSummaryCard(
              uiState = mfState,
              onPlayAgain = remember(mindFreshViewModel) {
                { mindFreshViewModel.startNextChallengeBatch() }
              },
              onBackToHub = remember(mindFreshViewModel) {
                { mindFreshViewModel.openHub() }
              }
            )
          }
        }

        MindFreshViewMode.PROGRAMMING_MEMES -> Unit

        MindFreshViewMode.FIND_MISSING_WORDS -> Unit
      }

      item(key = "bottom_spacer", contentType = "spacer") {
        Spacer(modifier = Modifier.height(20.dp))
      }
    }
  }
}
