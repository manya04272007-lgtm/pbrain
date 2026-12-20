package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.mindfresh.MindFreshRepository
import com.example.model.MindFreshCategory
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

private data class MemoryTile(
  val uid: Int,
  val symbol: String,
  val isRevealed: Boolean = false,
  val isMatched: Boolean = false
)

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
    containerColor = if (mfState.viewMode == MindFreshViewMode.FIND_MISSING_WORDS) Color(0xFFE7F4FD) else Color.White,
    topBar = {
      if (mfState.viewMode != MindFreshViewMode.FIND_MISSING_WORDS) {
        TopAppBar(
          title = {
            Column {
              Text(
                text = "Mind Fresh Zone",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
              )
              Text(
                text = if (mfState.cachedCategoryCounts.isNotEmpty()) {
                  "Brain Training • ${mfState.cachedCategoryCounts.size}/15 Categories Cached Offline"
                } else {
                  "Brain Training • 15 Categories • Daily Rewards"
                },
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF64748B)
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
                tint = Color(0xFF0F172A)
              )
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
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

    val listState = rememberLazyListState()
    val categoryPairs = remember { MindFreshCategory.entries.chunked(2) }
    val memes = remember(viewModel) { viewModel.programmingMemes }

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

        MindFreshViewMode.PROGRAMMING_MEMES -> {
          item(key = "memes_header", contentType = "header") {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Developer Humor Break",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
              )
              OutlinedButton(onClick = { mindFreshViewModel.openHub() }) {
                Text("15 Brain Categories")
              }
            }
          }
          items(items = memes, key = { it.id }, contentType = { "meme" }) { meme ->
            Card(
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = Color.White),
              border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = meme.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                  )
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFE5F2FE)
                  ) {
                    Text(
                      text = meme.tag,
                      fontSize = 11.sp,
                      fontWeight = FontWeight.SemiBold,
                      color = Color(0xFF0369A1),
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                  }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(meme.setup, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF475569))
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = Color(0xFFF8FAFC),
                  modifier = Modifier.fillMaxWidth()
                ) {
                  Text(
                    text = meme.punchline,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0F172A)
                  )
                }
              }
            }
          }
        }

        MindFreshViewMode.FIND_MISSING_WORDS -> Unit
      }

      item(key = "bottom_spacer", contentType = "spacer") {
        Spacer(modifier = Modifier.height(20.dp))
      }
    }
  }
}

@Composable
private fun MemoryMatchGameCard() {
  val symbols = remember { listOf("{ }", "</>", "0/1", "R()", "AI", "C++") }
  fun createShuffledDeck(): List<MemoryTile> {
    return (symbols + symbols).shuffled().mapIndexed { idx, sym ->
      MemoryTile(uid = idx, symbol = sym)
    }
  }

  var tiles by remember { mutableStateOf(createShuffledDeck()) }
  var firstSelectedIndex by remember { mutableStateOf<Int?>(null) }
  var secondSelectedIndex by remember { mutableStateOf<Int?>(null) }
  var moves by remember { mutableIntStateOf(0) }

  val matchedPairs = tiles.count { it.isMatched } / 2
  val allMatched = matchedPairs == symbols.size

  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
    modifier = Modifier.fillMaxWidth().testTag("memory_match_game_card")
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "Interactive Symbol Memory Grid",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
          )
          Text(
            text = "Pairs: $matchedPairs / ${symbols.size} • Moves: $moves",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF64748B)
          )
        }
        IconButton(onClick = {
          tiles = createShuffledDeck()
          firstSelectedIndex = null
          secondSelectedIndex = null
          moves = 0
        }) {
          Icon(Icons.Default.Refresh, contentDescription = "Restart Game")
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      if (allMatched) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color(0xFFD9F7E8),
          modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
        ) {
          Text(
            text = "Awesome! You matched all pairs in $moves moves!",
            modifier = Modifier.padding(12.dp),
            fontWeight = FontWeight.Bold,
            color = Color(0xFF065F46),
            textAlign = TextAlign.Center
          )
        }
      }

      for (row in 0 until 3) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          for (col in 0 until 4) {
            val index = row * 4 + col
            val tile = tiles[index]
            val isVisible = tile.isRevealed || tile.isMatched

            Surface(
              shape = RoundedCornerShape(12.dp),
              color = when {
                tile.isMatched -> Color(0xFFD9F7E8)
                tile.isRevealed -> Color(0xFFEEE9FE)
                else -> Color(0xFF4F6CF7)
              },
              modifier = Modifier
                .weight(1f)
                .aspectRatio(1.1f)
                .clickable(enabled = !tile.isMatched && !tile.isRevealed) {
                  if (firstSelectedIndex != null && secondSelectedIndex != null) {
                    val f = firstSelectedIndex!!
                    val s = secondSelectedIndex!!
                    tiles = tiles.mapIndexed { idx, t ->
                      if (idx == f || idx == s) t.copy(isRevealed = false) else t
                    }
                    firstSelectedIndex = null
                    secondSelectedIndex = null
                  }

                  val updated = tiles.mapIndexed { idx, t ->
                    if (idx == index) t.copy(isRevealed = true) else t
                  }
                  tiles = updated

                  if (firstSelectedIndex == null) {
                    firstSelectedIndex = index
                  } else {
                    val firstIdx = firstSelectedIndex!!
                    moves++
                    if (updated[firstIdx].symbol == updated[index].symbol) {
                      tiles = updated.mapIndexed { idx, t ->
                        if (idx == firstIdx || idx == index) t.copy(isMatched = true) else t
                      }
                      firstSelectedIndex = null
                      secondSelectedIndex = null
                    } else {
                      secondSelectedIndex = index
                    }
                  }
                }
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = if (isVisible) tile.symbol else "?",
                  fontFamily = FontFamily.Monospace,
                  fontWeight = FontWeight.ExtraBold,
                  fontSize = 15.sp,
                  color = when {
                    tile.isMatched -> Color(0xFF065F46)
                    tile.isRevealed -> Color(0xFF5B21B6)
                    else -> Color.White
                  }
                )
              }
            }
          }
        }
      }
    }
  }
}
