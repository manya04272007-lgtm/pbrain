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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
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
    if (activeHomeTab != null) {
      mindFreshViewModel.applyHomeTabLink(activeHomeTab)
    }
  }

  val exitToHub = remember(viewModel, mindFreshViewModel) {
    {
      mindFreshViewModel.openHub()
      viewModel.clearMindFreshTab()
    }
  }

  val navigateBackAction = remember(viewModel, mindFreshViewModel, missingWordsViewModel, exitToHub) {
    {
      if (mindFreshViewModel.uiState.value.viewMode == MindFreshViewMode.FIND_MISSING_WORDS &&
        missingWordsViewModel.uiState.value.screenMode == MissingWordsScreenMode.PLAYING
      ) {
        missingWordsViewModel.openLevelMap()
      } else if (mindFreshViewModel.uiState.value.viewMode != MindFreshViewMode.CATEGORY_HUB) {
        exitToHub()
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
      exitToHub()
    }
  }

  val topBarTitle = when (mfState.viewMode) {
    MindFreshViewMode.CATEGORY_HUB -> "Mind Fresh Zone"
    MindFreshViewMode.CATEGORY_LOBBY -> mfState.selectedCategory.title
    MindFreshViewMode.ACTIVE_CHALLENGE -> mfState.selectedCategory.title
    MindFreshViewMode.SUMMARY -> "${mfState.selectedCategory.title} Results"
    MindFreshViewMode.MEMORY_GAME -> "Picture Memory Game"
    MindFreshViewMode.PROGRAMMING_MEMES -> "Dev Memes"
    MindFreshViewMode.FIND_MISSING_WORDS -> "Find the Missing Words"
  }

  val topBarSubtitle = when (mfState.viewMode) {
    MindFreshViewMode.CATEGORY_HUB -> if (mfState.cachedCategoryCounts.isNotEmpty()) {
      "Brain Training • ${mfState.cachedCategoryCounts.size}/15 Categories Cached Offline"
    } else {
      "Brain Training • 15 Categories • Daily Rewards"
    }
    MindFreshViewMode.CATEGORY_LOBBY -> mfState.selectedCategory.subtitle
    MindFreshViewMode.ACTIVE_CHALLENGE -> "Active Challenge • ${mfState.selectedDifficulty.label}"
    MindFreshViewMode.SUMMARY -> "Session Summary • ${mfState.selectedDifficulty.label}"
    MindFreshViewMode.MEMORY_GAME -> "76 Unique Picture Cards • 7 Categories • 4 Levels"
    MindFreshViewMode.PROGRAMMING_MEMES -> "Just for Fun • 32 Funny Programming Pictures"
    MindFreshViewMode.FIND_MISSING_WORDS -> "13 Languages • 52 Levels"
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
                text = topBarTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isMemesMode) MaterialTheme.colorScheme.onSurface else Color(0xFF0F172A),
                modifier = Modifier.testTag("mind_fresh_top_bar_title")
              )
              Text(
                text = topBarSubtitle,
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
                contentDescription = if (mfState.viewMode == MindFreshViewMode.CATEGORY_HUB) "Back" else "Back to Mind Fresh Hub",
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
        onExitToHub = exitToHub,
        modifier = Modifier
          .fillMaxSize()
          .padding(paddingValues)
      )
      return@Scaffold
    }

    if (mfState.viewMode == MindFreshViewMode.PROGRAMMING_MEMES) {
      DevMemesGalleryView(
        onBackToHub = exitToHub,
        modifier = Modifier
          .fillMaxSize()
          .padding(paddingValues)
      )
      return@Scaffold
    }

    // Key by viewMode + selectedCategory so every independent screen starts at scroll position 0
    val screenKey = when (mfState.viewMode) {
      MindFreshViewMode.CATEGORY_HUB -> "hub"
      MindFreshViewMode.MEMORY_GAME -> "memory_game"
      else -> "${mfState.viewMode.name}_${mfState.selectedCategory.name}"
    }

    key(screenKey) {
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
                },
                onOpenMemoryGame = remember(mindFreshViewModel) {
                  { mindFreshViewModel.openMemoryGame() }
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

          MindFreshViewMode.MEMORY_GAME -> {
            item(key = "standalone_memory_game", contentType = "memory_game") {
              MemoryMatchGameCard(modifier = Modifier.testTag("memory_match_game_card"))
            }

            item(key = "memory_game_footer_links", contentType = "footer_links") {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                OutlinedButton(
                  onClick = exitToHub,
                  modifier = Modifier
                    .weight(1f)
                    .testTag("memory_game_back_to_hub_btn")
                ) {
                  Text("Mind Fresh Hub")
                }
                Button(
                  onClick = { mindFreshViewModel.openCategory(MindFreshCategory.MEMORY_CHALLENGES) },
                  modifier = Modifier
                    .weight(1f)
                    .testTag("memory_game_open_quiz_btn")
                ) {
                  Text("Memory MCQs")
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
                onBackToHub = exitToHub
              )
            }
            if (mfState.selectedCategory == MindFreshCategory.MEMORY_CHALLENGES) {
              item(key = "memory_game_shortcut", contentType = "shortcut") {
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = Color(0xFFEEF2FF),
                  modifier = Modifier.fillMaxWidth()
                ) {
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = "Picture Memory Game",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF312E81)
                      )
                      Text(
                        text = "Play the 3D card-flip matching game",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF4338CA)
                      )
                    }
                    Button(
                      onClick = { mindFreshViewModel.openMemoryGame() },
                      modifier = Modifier.testTag("memory_lobby_open_game_btn")
                    ) {
                      Text("Play")
                    }
                  }
                }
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
                onBackToHub = exitToHub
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
}
