package com.example.ui.screens.mindfresh

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.mindfresh.GridCoord
import com.example.data.mindfresh.MissingWordLevel
import com.example.data.mindfresh.MissingWordsDifficulty
import com.example.data.mindfresh.MissingWordsGameEngine
import com.example.data.mindfresh.MissingWordsSubject
import com.example.data.mindfresh.MissingWordsWordBank
import com.example.ui.viewmodel.FeedbackTone
import com.example.ui.viewmodel.MissingWordsScreenMode
import com.example.ui.viewmodel.MissingWordsUiState
import com.example.ui.viewmodel.MissingWordsViewModel
import kotlin.math.roundToInt

// Pastel-vibrant playful tile palette matched to the reference design
private data class TilePalette(val top: Color, val bottom: Color, val lip: Color)

private val TileColors = listOf(
  TilePalette(Color(0xFF63B3ED), Color(0xFF3E94D8), Color(0xFF2872AC)), // Sky Blue
  TilePalette(Color(0xFFFBC15E), Color(0xFFF39C38), Color(0xFFC9781A)), // Warm Amber
  TilePalette(Color(0xFF6EE0A8), Color(0xFF3EC183), Color(0xFF259360)), // Mint Emerald
  TilePalette(Color(0xFFFF7A8F), Color(0xFFEB4E68), Color(0xFFBE3048))  // Coral Rose
)

private val ScreenBgGradient = Brush.verticalGradient(
  colors = listOf(
    Color(0xFFE7F4FD),
    Color(0xFFEBF9F7),
    Color(0xFFDDF3EC)
  )
)

@Composable
fun MissingWordsGameScreen(
  viewModel: MissingWordsViewModel,
  onExitToHub: () -> Unit,
  modifier: Modifier = Modifier
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(ScreenBgGradient)
      .testTag("mw_game_root")
  ) {
    AnimatedContent(
      targetState = uiState.screenMode,
      transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
      label = "mw_screen_mode"
    ) { mode ->
      when (mode) {
        MissingWordsScreenMode.LEVELS -> MissingWordsLevelsView(
          uiState = uiState,
          onBack = onExitToHub,
          onSelectDifficulty = { viewModel.setDifficultyFilter(it) },
          onSelectSubject = { viewModel.setSubjectFilter(it) },
          onStartLevel = { viewModel.startLevel(it) }
        )

        MissingWordsScreenMode.PLAYING -> MissingWordsPlayBoardView(
          uiState = uiState,
          onBackToLevels = { viewModel.openLevelMap() },
          onTapTile = { viewModel.toggleOrSelectTile(it) },
          onBeginDrag = { viewModel.beginDragAt(it) },
          onExtendDrag = { viewModel.extendDragTo(it) },
          onClearSelection = { viewModel.clearSelection() },
          onHint = { viewModel.requestHint() },
          onCheck = { viewModel.checkAnswer() }
        )
      }
    }

    if (uiState.celebrationVisible && uiState.currentBoard != null) {
      LevelCompleteCelebrationDialog(
        levelNumber = uiState.currentBoard!!.level.levelNumber,
        starsEarned = uiState.lastEarnedStars,
        scoreEarned = uiState.lastEarnedScore,
        hasNextLevel = uiState.nextLevelNumber != null,
        onNextLevel = { viewModel.goToNextLevel() },
        onAllLevels = { viewModel.openLevelMap() }
      )
    }
  }
}

@Composable
private fun MissingWordsLevelsView(
  uiState: MissingWordsUiState,
  onBack: () -> Unit,
  onSelectDifficulty: (MissingWordsDifficulty?) -> Unit,
  onSelectSubject: (MissingWordsSubject?) -> Unit,
  onStartLevel: (Int) -> Unit
) {
  val filtered = uiState.filteredLevels
  val levelRows = remember(filtered) { filtered.chunked(2) }
  val progress = uiState.progress

  Column(modifier = Modifier.fillMaxSize()) {
    // Header bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 8.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      IconButton(
        onClick = onBack,
        modifier = Modifier.testTag("mw_levels_back_button")
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = "Back to Mind Fresh Hub",
          tint = Color(0xFF0F2942)
        )
      }
      GoldenStarsRow(
        filledStars = if (progress.completedLevels.isEmpty()) 0 else (progress.totalStars.coerceAtMost(5)),
        starSize = 22.dp
      )
      Spacer(modifier = Modifier.width(48.dp))
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      item(key = "mw_title_banner") {
        GameTitleBanner(
          subtitle = "13 Languages • 52 Levels • 208 Unique Words"
        )
      }

      item(key = "mw_progress_summary") {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = Color.White,
          border = BorderStroke(1.5.dp, Color(0xFFCFE8F5)),
          modifier = Modifier.fillMaxWidth().shadow(3.dp, RoundedCornerShape(20.dp))
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 14.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
          ) {
            ProgressMetric("Completed", "${progress.completedLevels.size}/${MissingWordsWordBank.levels.size}", Color(0xFF0284C7))
            ProgressMetric("Stars", "${progress.totalStars}", Color(0xFFD97706))
            ProgressMetric("Score", "${progress.totalScore}", Color(0xFF059669))
            ProgressMetric("Words", "${progress.totalWordsFound}", Color(0xFF7C3AED))
          }
        }
      }

      item(key = "mw_diff_filters") {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "Difficulty Level",
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E3A5F)
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            FilterChip(
              selected = uiState.selectedDifficultyFilter == null,
              onClick = { onSelectDifficulty(null) },
              label = { Text("All", fontWeight = FontWeight.SemiBold) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = Color(0xFF3E9EE2),
                selectedLabelColor = Color.White
              ),
              modifier = Modifier.testTag("mw_diff_all")
            )
            MissingWordsDifficulty.entries.forEach { diff ->
              FilterChip(
                selected = uiState.selectedDifficultyFilter == diff,
                onClick = { onSelectDifficulty(diff) },
                label = { Text(diff.label, fontWeight = FontWeight.SemiBold) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = Color(0xFF3E9EE2),
                  selectedLabelColor = Color.White
                ),
                modifier = Modifier.testTag("mw_diff_${diff.name.lowercase()}")
              )
            }
          }
        }
      }

      item(key = "mw_subject_filters") {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "Programming Subject",
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E3A5F)
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            FilterChip(
              selected = uiState.selectedSubjectFilter == null,
              onClick = { onSelectSubject(null) },
              label = { Text("All 13", fontWeight = FontWeight.SemiBold) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = Color(0xFF34C3A8),
                selectedLabelColor = Color.White
              ),
              modifier = Modifier.testTag("mw_subj_all")
            )
            MissingWordsSubject.entries.forEach { subj ->
              FilterChip(
                selected = uiState.selectedSubjectFilter == subj,
                onClick = { onSelectSubject(subj) },
                label = { Text(subj.displayName, fontWeight = FontWeight.SemiBold) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = Color(subj.accentHex),
                  selectedLabelColor = Color.White
                ),
                modifier = Modifier.testTag("mw_subj_${subj.id}")
              )
            }
          }
        }
      }

      items(
        items = levelRows,
        key = { row -> row.joinToString("_") { it.levelNumber.toString() } }
      ) { row ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          row.forEach { level ->
            val unlocked = level.levelNumber in progress.unlockedLevels || level.levelNumber in progress.completedLevels
            val completed = level.levelNumber in progress.completedLevels
            val stars = progress.bestStarsByLevel[level.levelNumber] ?: 0
            val bestScore = progress.bestScoreByLevel[level.levelNumber] ?: 0
            MissingWordLevelCard(
              level = level,
              unlocked = unlocked,
              completed = completed,
              stars = stars,
              bestScore = bestScore,
              onClick = { if (unlocked) onStartLevel(level.levelNumber) },
              modifier = Modifier.weight(1f)
            )
          }
          if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
        }
      }

      item(key = "mw_levels_spacer") {
        Spacer(modifier = Modifier.height(24.dp))
      }
    }
  }
}

@Composable
private fun MissingWordLevelCard(
  level: MissingWordLevel,
  unlocked: Boolean,
  completed: Boolean,
  stars: Int,
  bestScore: Int,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val accent = Color(level.subject.accentHex)
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = if (unlocked) Color.White else Color(0xFFF1F5F9),
    border = BorderStroke(
      width = if (completed) 2.dp else 1.2.dp,
      color = when {
        completed -> Color(0xFF34D399)
        unlocked -> accent.copy(alpha = 0.32f)
        else -> Color(0xFFCBD5E1)
      }
    ),
    modifier = modifier
      .clip(RoundedCornerShape(18.dp))
      .clickable(enabled = unlocked, role = Role.Button, onClick = onClick)
      .testTag("mw_level_card_${level.levelNumber}")
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = if (unlocked) accent else Color(0xFF94A3B8)
        ) {
          Text(
            text = "LVL ${level.levelNumber}",
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
          )
        }
        when {
          completed -> Icon(Icons.Default.CheckCircle, contentDescription = "Completed", tint = Color(0xFF10B981), modifier = Modifier.size(20.dp))
          unlocked -> Icon(Icons.Default.PlayArrow, contentDescription = "Unlocked", tint = accent, modifier = Modifier.size(20.dp))
          else -> Icon(Icons.Default.Lock, contentDescription = "Locked", tint = Color(0xFF94A3B8), modifier = Modifier.size(18.dp))
        }
      }

      Text(
        text = level.subject.displayName,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 14.5.sp,
        color = if (unlocked) Color(0xFF0F2942) else Color(0xFF64748B),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = level.difficulty.label,
          fontSize = 11.sp,
          fontWeight = FontWeight.SemiBold,
          color = Color(0xFF475569)
        )
        Text(
          text = "${level.displayGridSize}×${level.displayGridSize}",
          fontSize = 10.5.sp,
          fontWeight = FontWeight.Bold,
          color = accent.copy(alpha = if (unlocked) 0.9f else 0.5f)
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
          repeat(5) { i ->
            Icon(
              imageVector = Icons.Default.Star,
              contentDescription = null,
              tint = if (i < stars) Color(0xFFF59E0B) else Color(0xFFCBD5E1),
              modifier = Modifier.size(13.dp)
            )
          }
        }
        Text(
          text = if (bestScore > 0) "$bestScore pts" else if (unlocked) "Play" else "Locked",
          fontSize = 10.5.sp,
          fontWeight = FontWeight.Bold,
          color = if (completed) Color(0xFF059669) else Color(0xFF64748B)
        )
      }
    }
  }
}

@Composable
private fun ProgressMetric(label: String, value: String, color: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(text = value, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = color)
    Text(text = label, fontSize = 10.5.sp, color = Color(0xFF475569), fontWeight = FontWeight.Medium)
  }
}

@Composable
private fun GameTitleBanner(
  subtitle: String? = null,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .shadow(elevation = 6.dp, shape = RoundedCornerShape(22.dp))
      .clip(RoundedCornerShape(22.dp))
      .background(
        Brush.horizontalGradient(
          colors = listOf(Color(0xFF4CA5E4), Color(0xFF4DC6AF))
        )
      )
      .border(2.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
      .padding(vertical = 12.dp, horizontal = 16.dp),
    contentAlignment = Alignment.Center
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = "FIND THE\nMISSING WORDS",
        fontSize = 20.sp,
        lineHeight = 23.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 0.8.sp,
        color = Color.White,
        textAlign = TextAlign.Center
      )
      if (!subtitle.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(3.dp))
        Text(
          text = subtitle,
          fontSize = 11.5.sp,
          fontWeight = FontWeight.SemiBold,
          color = Color.White.copy(alpha = 0.92f)
        )
      }
    }
  }
}

@Composable
private fun MissingWordsPlayBoardView(
  uiState: MissingWordsUiState,
  onBackToLevels: () -> Unit,
  onTapTile: (GridCoord) -> Unit,
  onBeginDrag: (GridCoord) -> Unit,
  onExtendDrag: (GridCoord) -> Unit,
  onClearSelection: () -> Unit,
  onHint: () -> Unit,
  onCheck: () -> Unit
) {
  val board = uiState.currentBoard ?: return
  val currentPlaced = uiState.currentPlacedWord ?: return
  val currentEntry = currentPlaced.entry
  val projectedStars = remember(uiState.totalHintsUsedInLevel, uiState.wrongAttemptsInLevel) {
    MissingWordsGameEngine.computeStars(uiState.totalHintsUsedInLevel, uiState.wrongAttemptsInLevel)
  }

  val shakeOffset = remember { Animatable(0f) }
  LaunchedEffect(uiState.errorShakeToken) {
    if (uiState.errorShakeToken > 0) {
      for (x in listOf(-12f, 12f, -8f, 8f, -4f, 0f)) {
        shakeOffset.animateTo(x, tween(45))
      }
    }
  }

  val popScale = remember { Animatable(1f) }
  LaunchedEffect(uiState.successPopToken) {
    if (uiState.successPopToken > 0) {
      popScale.animateTo(1.06f, tween(110))
      popScale.animateTo(1f, tween(150))
    }
  }

  val pulseTransition = rememberInfiniteTransition(label = "hint_pulse")
  val hintPulse by pulseTransition.animateFloat(
    initialValue = 1f,
    targetValue = 1.07f,
    animationSpec = infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse),
    label = "hint_scale"
  )

  val wordsFound = uiState.foundWordIds.size
  val totalWords = uiState.totalWordsInLevel.coerceAtLeast(1)
  val progressFrac = (wordsFound.toFloat() / totalWords.toFloat()).coerceIn(0f, 1f)

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 6.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    // Top bar: Back + 5 glossy golden stars + compact subject chip
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      IconButton(
        onClick = onBackToLevels,
        modifier = Modifier.testTag("mw_play_back_button")
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = "Back to Levels",
          tint = Color(0xFF1E3A5F)
        )
      }

      GoldenStarsRow(filledStars = projectedStars, starSize = 26.dp, spacing = 4.dp)

      Surface(
        shape = RoundedCornerShape(999.dp),
        color = Color(board.level.subject.accentHex).copy(alpha = 0.14f),
        border = BorderStroke(1.dp, Color(board.level.subject.accentHex).copy(alpha = 0.35f))
      ) {
        Text(
          text = board.level.subject.shortLabel,
          fontSize = 11.sp,
          fontWeight = FontWeight.ExtraBold,
          color = Color(board.level.subject.accentHex),
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    // Glossy banner
    GameTitleBanner(
      subtitle = "${board.level.subject.displayName} • ${board.level.difficulty.label} • Word ${wordsFound.coerceAtMost(totalWords - 1) + 1} of $totalWords"
    )

    Spacer(modifier = Modifier.height(12.dp))

    // White rounded sentence & live blank slot card
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = Color.White,
      border = BorderStroke(1.5.dp, Color(0xFFD5EBF7)),
      modifier = Modifier
        .fillMaxWidth()
        .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
        .scale(popScale.value)
        .shadow(6.dp, RoundedCornerShape(22.dp))
        .testTag("mw_sentence_card")
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Text(
          text = currentEntry.sentenceWithBlank,
          fontSize = 15.5.sp,
          lineHeight = 21.sp,
          fontWeight = FontWeight.ExtraBold,
          color = Color(0xFF14314B),
          textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Individual rounded letter slot boxes matching reference image
        val wordLen = currentEntry.missingWord.length
        val selectedText = uiState.selectedText
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          repeat(wordLen) { idx ->
            val ch = selectedText.getOrNull(idx)
            val isNextActive = idx == selectedText.length
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (ch != null) Color(0xFFEFF9FE) else Color.White,
              border = BorderStroke(
                width = if (isNextActive) 2.2.dp else 1.5.dp,
                color = when {
                  isNextActive -> Color(0xFF47B8C4)
                  ch != null -> Color(0xFF3E9EE2)
                  else -> Color(0xFFCBD5E1)
                }
              ),
              modifier = Modifier
                .size(width = if (wordLen >= 7) 34.dp else 40.dp, height = 42.dp)
                .shadow(if (isNextActive) 4.dp else 1.dp, RoundedCornerShape(10.dp))
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = ch?.toString().orEmpty(),
                  fontSize = 18.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = Color(0xFF14314B)
                )
              }
            }
          }
        }
      }
    }

    // Feedback message banner (Word Found / Wrong Attempt Hint / Clue)
    if (!uiState.feedbackMessage.isNullOrBlank()) {
      Spacer(modifier = Modifier.height(8.dp))
      val (bg, borderCol, textCol) = when (uiState.feedbackTone) {
        FeedbackTone.SUCCESS -> Triple(Color(0xFFDCFCE7), Color(0xFF4ADE80), Color(0xFF166534))
        FeedbackTone.ERROR -> Triple(Color(0xFFFFE4E6), Color(0xFFFB7185), Color(0xFF9F1239))
        FeedbackTone.HINT -> Triple(Color(0xFFFEF3C7), Color(0xFFFBBF24), Color(0xFF92400E))
        FeedbackTone.NONE -> Triple(Color.White, Color(0xFFE2E8F0), Color(0xFF334155))
      }
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.2.dp, borderCol),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("mw_feedback_banner")
      ) {
        Text(
          text = uiState.feedbackMessage,
          fontSize = 12.5.sp,
          fontWeight = FontWeight.SemiBold,
          color = textCol,
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Colorful glossy letter grid with tap + drag gesture & smooth magnifying glass overlay
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 2.dp),
      contentAlignment = Alignment.Center
    ) {
      val gridSize = board.gridSize
      val gap = if (gridSize >= 7) 5.dp else 7.dp
      val maxGridWidth = maxWidth.coerceAtMost(380.dp)
      val tileSize = ((maxGridWidth - gap * (gridSize - 1)) / gridSize).coerceIn(38.dp, 62.dp)
      val totalGridPx = tileSize * gridSize + gap * (gridSize - 1)
      val density = LocalDensity.current
      val stepPx = with(density) { (tileSize + gap).toPx() }
      val gridSidePx = with(density) { totalGridPx.toPx() }

      val magnifierCoord = uiState.magnifierCoord ?: currentPlaced.coords.firstOrNull()
      val magTargetX: Dp = if (magnifierCoord != null) {
        (tileSize + gap) * magnifierCoord.col - tileSize * 0.14f
      } else 0.dp
      val magTargetY: Dp = if (magnifierCoord != null) {
        (tileSize + gap) * magnifierCoord.row - tileSize * 0.10f
      } else 0.dp
      val animMagX by animateDpAsState(targetValue = magTargetX, animationSpec = tween(210), label = "mag_x")
      val animMagY by animateDpAsState(targetValue = magTargetY, animationSpec = tween(210), label = "mag_y")

      Box(
        modifier = Modifier
          .size(totalGridPx)
          .pointerInput(board.level.levelNumber, gridSize, stepPx) {
            awaitEachGesture {
              val down = awaitFirstDown(requireUnconsumed = false)
              val tilePx = with(density) { tileSize.toPx() }
              val dragHitRadiusSq = (tilePx * 0.42f) * (tilePx * 0.42f)

              fun posToCoord(x: Float, y: Float, strictCenter: Boolean): GridCoord? {
                if (x < 0f || y < 0f || x > gridSidePx || y > gridSidePx) return null
                val c = (x / stepPx).toInt().coerceIn(0, gridSize - 1)
                val r = (y / stepPx).toInt().coerceIn(0, gridSize - 1)
                if (strictCenter) {
                  // Require pointer near the tile center while dragging so diagonal sweeps
                  // glide past orthogonal corners without grabbing decoy letters.
                  val cx = c * stepPx + tilePx / 2f
                  val cy = r * stepPx + tilePx / 2f
                  val dx = x - cx
                  val dy = y - cy
                  if (dx * dx + dy * dy > dragHitRadiusSq) return null
                }
                return GridCoord(r, c)
              }

              val startCoord = posToCoord(down.position.x, down.position.y, strictCenter = false)
                ?: return@awaitEachGesture
              var draggingAcross = false
              var lastCoord = startCoord

              while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                if (!change.pressed) {
                  if (!draggingAcross) {
                    onTapTile(startCoord)
                  }
                  break
                }
                val curCoord = posToCoord(
                  change.position.x,
                  change.position.y,
                  strictCenter = true
                )
                if (curCoord != null && curCoord != lastCoord) {
                  if (!draggingAcross) {
                    draggingAcross = true
                    onBeginDrag(startCoord)
                  }
                  onExtendDrag(curCoord)
                  lastCoord = curCoord
                  change.consume()
                }
              }
            }
          }
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
          for (r in 0 until gridSize) {
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
              for (c in 0 until gridSize) {
                val coord = GridCoord(r, c)
                val ch = board.letters[r][c]
                val selIdx = uiState.selectedCoords.indexOf(coord)
                val isSelected = selIdx >= 0
                val isSolved = coord in uiState.solvedCoords
                val isHinted = coord in uiState.hintHighlightCoords
                val palette = TileColors[(r * 3 + c * 5 + board.level.levelNumber) % TileColors.size]

                GlossyLetterTile(
                  letter = ch,
                  palette = palette,
                  tileSize = tileSize,
                  isSelected = isSelected,
                  selectionOrder = if (isSelected) selIdx + 1 else null,
                  isSolved = isSolved,
                  isHinted = isHinted,
                  hintScale = if (isHinted) hintPulse else 1f,
                  modifier = Modifier.testTag("mw_tile_${r}_${c}")
                )
              }
            }
          }
        }

        if (magnifierCoord != null) {
          val magChar = board.letters.getOrNull(magnifierCoord.row)?.getOrNull(magnifierCoord.col) ?: 'A'
          MagnifyingGlassOverlay(
            letter = magChar,
            lensDiameter = tileSize * 1.18f,
            modifier = Modifier.offset(x = animMagX, y = animMagY)
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(18.dp))

    // Bottom Action Buttons: white pill HINT + optional clear + glossy blue-teal CHECK
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Surface(
        shape = RoundedCornerShape(999.dp),
        color = Color.White,
        border = BorderStroke(1.5.dp, Color(0xFFD1E8F5)),
        modifier = Modifier
          .weight(1f)
          .height(50.dp)
          .shadow(4.dp, RoundedCornerShape(999.dp))
          .clip(RoundedCornerShape(999.dp))
          .clickable(role = Role.Button, onClick = onHint)
          .testTag("mw_hint_button")
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center
        ) {
          Icon(
            imageVector = Icons.Default.Lightbulb,
            contentDescription = "Get Hint",
            tint = Color(0xFFF59E0B),
            modifier = Modifier.size(20.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "HINT",
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF14314B)
          )
        }
      }

      if (uiState.selectedCoords.isNotEmpty()) {
        Surface(
          shape = CircleShape,
          color = Color.White,
          border = BorderStroke(1.5.dp, Color(0xFFE2E8F0)),
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClearSelection)
            .testTag("mw_clear_button")
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Clear selected letters",
              tint = Color(0xFF64748B),
              modifier = Modifier.size(20.dp)
            )
          }
        }
      }

      Surface(
        shape = RoundedCornerShape(999.dp),
        color = Color.Transparent,
        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.7f)),
        modifier = Modifier
          .weight(1.2f)
          .height(50.dp)
          .shadow(5.dp, RoundedCornerShape(999.dp))
          .clip(RoundedCornerShape(999.dp))
          .background(
            Brush.horizontalGradient(
              colors = listOf(Color(0xFF4CA5E4), Color(0xFF48C4AE))
            )
          )
          .clickable(role = Role.Button, onClick = onCheck)
          .testTag("mw_check_button")
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text(
            text = "CHECK",
            fontSize = 15.5.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.7.sp,
            color = Color.White
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Level Progress Text + Rounded Mint-Teal Bar
    Text(
      text = "LEVEL ${board.level.levelNumber} • $wordsFound / $totalWords WORDS FOUND",
      fontSize = 12.sp,
      fontWeight = FontWeight.ExtraBold,
      letterSpacing = 0.6.sp,
      color = Color(0xFF14314B),
      modifier = Modifier.testTag("mw_progress_text")
    )

    Spacer(modifier = Modifier.height(6.dp))

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(12.dp)
        .clip(RoundedCornerShape(999.dp))
        .background(Color.White.copy(alpha = 0.85f))
        .border(1.dp, Color(0xFFBBDDF0), RoundedCornerShape(999.dp))
    ) {
      if (progressFrac > 0f) {
        Box(
          modifier = Modifier
            .fillMaxWidth(progressFrac)
            .height(12.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(
              Brush.horizontalGradient(
                colors = listOf(Color(0xFF4CA5E4), Color(0xFF4FD1A5))
              )
            )
        )
      }
    }

    Spacer(modifier = Modifier.height(20.dp))
  }
}

@Composable
private fun GlossyLetterTile(
  letter: Char,
  palette: TilePalette,
  tileSize: Dp,
  isSelected: Boolean,
  selectionOrder: Int?,
  isSolved: Boolean,
  isHinted: Boolean,
  hintScale: Float,
  modifier: Modifier = Modifier
) {
  val topColor = when {
    isSolved -> Color(0xFF6EE7B7)
    isSelected -> palette.top.copy(alpha = 1f)
    else -> palette.top
  }
  val bottomColor = when {
    isSolved -> Color(0xFF10B981)
    isSelected -> palette.bottom
    else -> palette.bottom
  }
  val lipColor = when {
    isSolved -> Color(0xFF047857)
    else -> palette.lip
  }
  val corner = (tileSize.value * 0.24f).dp

  Box(
    modifier = modifier
      .size(tileSize)
      .scale(if (isSelected) 0.94f else hintScale)
      .semantics {
        contentDescription = "Letter $letter${if (isSelected) ", selected" else ""}${if (isHinted) ", hinted" else ""}"
      }
  ) {
    // 3D bottom lip shadow
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(top = 3.dp)
        .clip(RoundedCornerShape(corner))
        .background(lipColor)
    )
    // Glossy tile face
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(bottom = 3.dp)
        .clip(RoundedCornerShape(corner))
        .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
        .border(
          width = when {
            isSelected -> 2.8.dp
            isHinted -> 2.6.dp
            else -> 1.dp
          },
          color = when {
            isSelected -> Color.White
            isHinted -> Color(0xFFFFF066)
            else -> Color.White.copy(alpha = 0.45f)
          },
          shape = RoundedCornerShape(corner)
        ),
      contentAlignment = Alignment.Center
    ) {
      // Subtle upper gloss reflection
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(tileSize * 0.36f)
          .align(Alignment.TopCenter)
          .padding(horizontal = 4.dp, vertical = 2.dp)
          .clip(RoundedCornerShape(corner * 0.6f))
          .background(Color.White.copy(alpha = 0.22f))
      )
      Text(
        text = letter.toString(),
        fontSize = (tileSize.value * 0.44f).sp,
        fontWeight = FontWeight.ExtraBold,
        color = Color.White
      )
      if (selectionOrder != null) {
        Surface(
          shape = CircleShape,
          color = Color.White,
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(2.dp)
            .size(14.dp)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = selectionOrder.toString(),
              fontSize = 8.5.sp,
              fontWeight = FontWeight.ExtraBold,
              color = palette.lip
            )
          }
        }
      }
    }
  }
}
