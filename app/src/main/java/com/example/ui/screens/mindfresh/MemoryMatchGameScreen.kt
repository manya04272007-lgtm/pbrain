package com.example.ui.screens.mindfresh

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.mindfresh.MemoryBoardCard
import com.example.data.mindfresh.MemoryCategory
import com.example.data.mindfresh.MemoryDifficulty
import com.example.data.mindfresh.MemoryGameRepository
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

private const val MEMORY_PREFS = "pbrain_memory_game_prefs"

private fun bestScoreKey(category: MemoryCategory, difficulty: MemoryDifficulty): String =
  "best_moves_${category.id}_${difficulty.id}"

private fun loadBestMoves(context: Context, category: MemoryCategory, difficulty: MemoryDifficulty): Int? {
  val prefs = context.getSharedPreferences(MEMORY_PREFS, Context.MODE_PRIVATE)
  val value = prefs.getInt(bestScoreKey(category, difficulty), -1)
  return if (value > 0) value else null
}

private fun saveBestMovesIfBetter(
  context: Context,
  category: MemoryCategory,
  difficulty: MemoryDifficulty,
  moves: Int
): Boolean {
  val currentBest = loadBestMoves(context, category, difficulty)
  if (currentBest == null || moves < currentBest) {
    context.getSharedPreferences(MEMORY_PREFS, Context.MODE_PRIVATE)
      .edit()
      .putInt(bestScoreKey(category, difficulty), moves)
      .apply()
    return true
  }
  return false
}

private fun formatElapsed(seconds: Int): String {
  val mins = seconds / 60
  val secs = seconds % 60
  return "%d:%02d".format(mins, secs)
}

@Composable
fun MemoryMatchGameCard(modifier: Modifier = Modifier) {
  val context = LocalContext.current
  var selectedCategory by remember { mutableStateOf(MemoryCategory.ALL) }
  var selectedDifficulty by remember { mutableStateOf(MemoryDifficulty.EASY) }
  var deckResult by remember {
    mutableStateOf(MemoryGameRepository.buildShuffledDeck(selectedCategory, selectedDifficulty))
  }
  var tiles by remember { mutableStateOf(deckResult.cards) }
  var firstSelectedIdx by remember { mutableStateOf<Int?>(null) }
  var secondSelectedIdx by remember { mutableStateOf<Int?>(null) }
  var isCheckingMismatch by remember { mutableStateOf(false) }
  var moves by remember { mutableIntStateOf(0) }
  var elapsedSeconds by remember { mutableIntStateOf(0) }
  var hasStarted by remember { mutableStateOf(false) }
  var isNewBest by remember { mutableStateOf(false) }
  var bestMoves by remember {
    mutableStateOf(loadBestMoves(context, selectedCategory, selectedDifficulty))
  }

  val totalPairs = selectedDifficulty.pairs
  val matchedPairs = remember(tiles) { tiles.count { it.isMatched } / 2 }
  val allMatched = matchedPairs == totalPairs && totalPairs > 0
  val stars = remember(selectedDifficulty, moves) {
    MemoryGameRepository.computeStars(selectedDifficulty, moves)
  }

  fun startNewGame(
    category: MemoryCategory = selectedCategory,
    difficulty: MemoryDifficulty = selectedDifficulty
  ) {
    selectedCategory = category
    selectedDifficulty = difficulty
    val nextDeck = MemoryGameRepository.buildShuffledDeck(category, difficulty)
    deckResult = nextDeck
    tiles = nextDeck.cards
    firstSelectedIdx = null
    secondSelectedIdx = null
    isCheckingMismatch = false
    moves = 0
    elapsedSeconds = 0
    hasStarted = false
    isNewBest = false
    bestMoves = loadBestMoves(context, category, difficulty)
  }

  // Flip mismatched pair back cleanly after a short reveal delay
  LaunchedEffect(isCheckingMismatch, firstSelectedIdx, secondSelectedIdx) {
    if (isCheckingMismatch && firstSelectedIdx != null && secondSelectedIdx != null) {
      delay(780)
      val f = firstSelectedIdx
      val s = secondSelectedIdx
      tiles = tiles.mapIndexed { idx, tile ->
        if (idx == f || idx == s) tile.copy(isRevealed = false) else tile
      }
      firstSelectedIdx = null
      secondSelectedIdx = null
      isCheckingMismatch = false
    }
  }

  // Live session timer running only while game is active
  LaunchedEffect(hasStarted, allMatched, deckResult) {
    if (hasStarted && !allMatched) {
      while (true) {
        delay(1000)
        elapsedSeconds += 1
      }
    }
  }

  // Record best score once all pairs are matched
  LaunchedEffect(allMatched) {
    if (allMatched && moves > 0) {
      val updated = saveBestMovesIfBetter(context, selectedCategory, selectedDifficulty, moves)
      isNewBest = updated
      if (updated) {
        bestMoves = moves
      }
    }
  }

  fun onCardTap(index: Int) {
    if (isCheckingMismatch || allMatched) return
    val tile = tiles.getOrNull(index) ?: return
    if (tile.isMatched || tile.isRevealed) return

    if (!hasStarted) hasStarted = true

    val updated = tiles.mapIndexed { idx, t ->
      if (idx == index) t.copy(isRevealed = true) else t
    }
    tiles = updated

    val first = firstSelectedIdx
    if (first == null) {
      firstSelectedIdx = index
    } else {
      moves += 1
      if (updated[first].asset.id == updated[index].asset.id) {
        tiles = updated.mapIndexed { idx, t ->
          if (idx == first || idx == index) t.copy(isMatched = true, isRevealed = true) else t
        }
        firstSelectedIdx = null
        secondSelectedIdx = null
      } else {
        secondSelectedIdx = index
        isCheckingMismatch = true
      }
    }
  }

  Card(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier
      .fillMaxWidth()
      .testTag("memory_match_game_card")
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      // Cosmic PBrain Header Banner
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(18.dp))
          .background(
            Brush.linearGradient(
              colors = listOf(Color(0xFF1E1B4B), Color(0xFF4338CA), Color(0xFF7C3AED))
            )
          )
          .padding(horizontal = 14.dp, vertical = 12.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFFBBF24).copy(alpha = 0.2f),
                border = BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.65f))
              ) {
                Text(
                  text = "PBRAIN MATCH",
                  color = Color(0xFFFDE68A),
                  fontSize = 10.sp,
                  fontWeight = FontWeight.ExtraBold,
                  letterSpacing = 0.8.sp,
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "${MemoryGameRepository.allAssets.size} Cards",
                color = Color.White.copy(alpha = 0.82f),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
              )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Picture Memory Game",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = Color.White
            )
            Text(
              text = "Flip & match identical picture pairs",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White.copy(alpha = 0.82f)
            )
          }

          IconButton(
            onClick = { startNewGame() },
            modifier = Modifier
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.16f))
              .testTag("memory_restart_btn")
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = "Shuffle New Game",
              tint = Color.White,
              modifier = Modifier.size(22.dp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Live Stats Bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        MemoryStatPill(
          label = "PAIRS",
          value = "$matchedPairs/$totalPairs",
          accent = Color(0xFF059669),
          modifier = Modifier.weight(1f)
        )
        MemoryStatPill(
          label = "MOVES",
          value = "$moves",
          accent = Color(0xFF4F46E5),
          modifier = Modifier.weight(1f)
        )
        MemoryStatPill(
          label = "TIME",
          value = formatElapsed(elapsedSeconds),
          accent = Color(0xFFD97706),
          modifier = Modifier.weight(1f)
        )
        MemoryStatPill(
          label = "BEST",
          value = bestMoves?.toString() ?: "—",
          accent = Color(0xFF7C3AED),
          modifier = Modifier.weight(1f)
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      // 7 Categories + All Mix Chip Strip
      Text(
        text = "CATEGORY",
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.6.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        MemoryCategory.entries.forEach { category ->
          val isSelected = selectedCategory == category
          val count = MemoryGameRepository.countFor(category)
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isSelected) Color(0xFF4338CA) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            border = BorderStroke(
              1.dp,
              if (isSelected) Color(0xFF3730A3) else MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clickable {
                if (!isSelected) startNewGame(category = category)
              }
              .testTag("memory_cat_${category.id}")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Text(
                text = category.badgeText,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isSelected) Color(0xFFFDE68A) else Color(0xFF4338CA),
                modifier = Modifier
                  .background(
                    if (isSelected) Color.White.copy(alpha = 0.18f) else Color(0xFFE0E7FF),
                    RoundedCornerShape(6.dp)
                  )
                  .padding(horizontal = 5.dp, vertical = 2.dp)
              )
              Text(
                text = "${category.label} ($count)",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // 4 Difficulty Levels
      Text(
        text = "DIFFICULTY",
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.6.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        MemoryDifficulty.entries.forEach { diff ->
          val isSelected = selectedDifficulty == diff
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (isSelected) Color(0xFF0F172A) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            border = BorderStroke(
              1.dp,
              if (isSelected) Color(0xFFFBBF24) else MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .clickable {
                if (!isSelected) startNewGame(difficulty = diff)
              }
              .testTag("memory_diff_${diff.id}")
          ) {
            Column(
              modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Text(
                text = diff.label,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isSelected) Color(0xFFFDE68A) else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = "${diff.gridLabel} · ${diff.pairs}p",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isSelected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
              )
            }
          }
        }
      }

      if (deckResult.bonusPairs > 0) {
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFFEF3C7),
          border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.5f)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = "${deckResult.pureCategoryPairs} ${selectedCategory.label} + ${deckResult.bonusPairs} Bonus picture pairs to fill ${selectedDifficulty.gridLabel}!",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF92400E),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Victory Celebration Banner
      AnimatedVisibility(
        visible = allMatched,
        enter = fadeIn() + scaleIn(initialScale = 0.9f)
      ) {
        val nextDifficulty = selectedDifficulty.nextOrNull()
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = Color(0xFF1E1B4B),
          border = BorderStroke(2.dp, Color(0xFFFBBF24)),
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .testTag("memory_victory_banner")
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = "Trophy",
                tint = Color(0xFFFBBF24),
                modifier = Modifier.size(26.dp)
              )
              repeat(3) { idx ->
                val filled = idx < stars
                Icon(
                  imageVector = Icons.Rounded.Star,
                  contentDescription = if (filled) "Earned star" else "Empty star",
                  tint = if (filled) Color(0xFFFBBF24) else Color.White.copy(alpha = 0.25f),
                  modifier = Modifier.size(28.dp)
                )
              }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = if (isNewBest) "New Best Score!" else "Board Cleared!",
              fontWeight = FontWeight.ExtraBold,
              fontSize = 18.sp,
              color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "All $totalPairs pairs matched in $moves moves (${formatElapsed(elapsedSeconds)})",
              fontSize = 12.sp,
              color = Color.White.copy(alpha = 0.85f),
              textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              OutlinedButton(
                onClick = { startNewGame() },
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                modifier = Modifier
                  .weight(1f)
                  .testTag("memory_play_again_btn")
              ) {
                Text("Play Again", fontWeight = FontWeight.Bold)
              }
              if (nextDifficulty != null) {
                Button(
                  onClick = { startNewGame(difficulty = nextDifficulty) },
                  colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFBBF24),
                    contentColor = Color(0xFF0F172A)
                  ),
                  modifier = Modifier
                    .weight(1f)
                    .testTag("memory_next_level_btn")
                ) {
                  Text("Next: ${nextDifficulty.label}", fontWeight = FontWeight.ExtraBold)
                }
              }
            }
          }
        }
      }

      // Cosmic Felt Game Board hosting the 3D Flipping Cards
      BoxWithConstraints(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(18.dp))
          .background(
            Brush.radialGradient(
              colors = listOf(Color(0xFF312E81), Color(0xFF1E1B4B), Color(0xFF0F172A))
            )
          )
          .border(1.5.dp, Color(0xFF6366F1).copy(alpha = 0.55f), RoundedCornerShape(18.dp))
          .padding(if (selectedDifficulty == MemoryDifficulty.EXPERT) 7.dp else 10.dp)
      ) {
        val cols = if (maxWidth >= 520.dp) selectedDifficulty.wideCols else selectedDifficulty.portraitCols
        val gap = if (cols >= 6) 5.dp else 8.dp
        val rows = (tiles.size + cols - 1) / cols

        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
          for (row in 0 until rows) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
              for (col in 0 until cols) {
                val index = row * cols + col
                if (index < tiles.size) {
                  val tile = tiles[index]
                  MemoryFlipCard(
                    card = tile,
                    compact = cols >= 6,
                    onClick = { onCardTap(index) },
                    modifier = Modifier
                      .weight(1f)
                      .aspectRatio(1f)
                      .testTag("memory_card_$index")
                  )
                } else {
                  Spacer(modifier = Modifier.weight(1f))
                }
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Quick helper footer
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Icon(
            imageVector = if (hasStarted) Icons.Rounded.Timer else Icons.Rounded.TouchApp,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(15.dp)
          )
          Text(
            text = if (allMatched) "Tap shuffle to play a fresh deck" else "Tap any two cards to find a match",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFF4338CA).copy(alpha = 0.1f),
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable { startNewGame() }
        ) {
          Text(
            text = "↻ New Deal",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF4338CA),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun MemoryStatPill(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = accent.copy(alpha = 0.08f),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
    modifier = modifier
  ) {
    Column(
      modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
        text = label,
        fontSize = 9.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 0.6.sp,
        color = accent
      )
      Text(
        text = value,
        fontSize = 15.sp,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1
      )
    }
  }
}

@Composable
private fun MemoryFlipCard(
  card: MemoryBoardCard,
  compact: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isFaceUp = card.isRevealed || card.isMatched
  val density = LocalDensity.current.density

  val rotation by animateFloatAsState(
    targetValue = if (isFaceUp) 180f else 0f,
    animationSpec = spring(
      dampingRatio = 0.78f,
      stiffness = Spring.StiffnessMediumLow
    ),
    label = "memory_card_flip_${card.uid}"
  )

  val matchScale by animateFloatAsState(
    targetValue = if (card.isMatched) 0.96f else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMedium
    ),
    label = "memory_card_scale_${card.uid}"
  )

  val cornerRadius = if (compact) 10.dp else 14.dp

  Box(
    modifier = modifier
      .minimumInteractiveComponentSize()
      .graphicsLayer {
        scaleX = matchScale
        scaleY = matchScale
        rotationY = rotation
        cameraDistance = 12f * density
      }
      .clip(RoundedCornerShape(cornerRadius))
      .clickable(enabled = !card.isMatched && !card.isRevealed, onClick = onClick)
  ) {
    if (rotation <= 90f) {
      OrnatePBrainCardBack(compact = compact, cornerRadius = cornerRadius)
    } else {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .graphicsLayer { rotationY = 180f }
          .shadow(if (card.isMatched) 0.dp else 3.dp, RoundedCornerShape(cornerRadius))
          .clip(RoundedCornerShape(cornerRadius))
          .background(Color.White)
          .border(
            width = if (card.isMatched) 2.5.dp else 2.dp,
            color = if (card.isMatched) Color(0xFF10B981) else Color(0xFFFBBF24),
            shape = RoundedCornerShape(cornerRadius)
          )
      ) {
        Image(
          painter = painterResource(id = card.asset.drawableRes),
          contentDescription = card.asset.label,
          contentScale = ContentScale.Fit,
          modifier = Modifier
            .fillMaxSize()
            .padding(if (compact) 1.dp else 2.dp)
            .clip(RoundedCornerShape(if (compact) 8.dp else 11.dp))
        )

        if (card.isMatched) {
          Box(
            modifier = Modifier
              .align(Alignment.TopEnd)
              .padding(if (compact) 2.dp else 4.dp)
              .size(if (compact) 14.dp else 18.dp)
              .clip(CircleShape)
              .background(Color(0xFF10B981))
              .border(1.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Rounded.Check,
              contentDescription = "Matched ${card.asset.label}",
              tint = Color.White,
              modifier = Modifier.size(if (compact) 9.dp else 12.dp)
            )
          }
        }
      }
    }
  }
}

@Composable
private fun OrnatePBrainCardBack(
  compact: Boolean,
  cornerRadius: androidx.compose.ui.unit.Dp
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .clip(RoundedCornerShape(cornerRadius))
      .background(
        Brush.linearGradient(
          colors = listOf(Color(0xFF311B69), Color(0xFF4C1D95), Color(0xFF2E1065))
        )
      )
      .border(
        width = if (compact) 1.2.dp else 1.8.dp,
        brush = Brush.linearGradient(
          colors = listOf(Color(0xFFFDE68A), Color(0xFFA78BFA), Color(0xFFF59E0B))
        ),
        shape = RoundedCornerShape(cornerRadius)
      ),
    contentAlignment = Alignment.Center
  ) {
    // Cosmic geometric compass-ring pattern inspired by ornate card-backs
    Canvas(modifier = Modifier.fillMaxSize()) {
      val cx = size.width / 2f
      val cy = size.height / 2f
      val outerR = size.minDimension * 0.36f
      val innerR = size.minDimension * 0.24f
      val gold = Color(0xFFFDE68A).copy(alpha = 0.28f)
      val lilac = Color(0xFFC4B5FD).copy(alpha = 0.22f)

      drawCircle(color = gold, radius = outerR, center = Offset(cx, cy), style = Stroke(width = if (compact) 1f else 1.8f))
      drawCircle(color = lilac, radius = innerR, center = Offset(cx, cy), style = Stroke(width = if (compact) 0.8f else 1.3f))

      for (i in 0 until 8) {
        val angle = (i * PI / 4.0)
        val x1 = cx + (innerR * 0.9f * cos(angle)).toFloat()
        val y1 = cy + (innerR * 0.9f * sin(angle)).toFloat()
        val x2 = cx + (outerR * 1.15f * cos(angle)).toFloat()
        val y2 = cy + (outerR * 1.15f * sin(angle)).toFloat()
        drawLine(color = gold, start = Offset(x1, y1), end = Offset(x2, y2), strokeWidth = if (compact) 0.8f else 1.2f)
      }

      // Corner sparkle dots
      val inset = size.minDimension * 0.14f
      listOf(
        Offset(inset, inset),
        Offset(size.width - inset, inset),
        Offset(inset, size.height - inset),
        Offset(size.width - inset, size.height - inset)
      ).forEach { pt ->
        drawCircle(color = Color(0xFFFDE68A).copy(alpha = 0.55f), radius = if (compact) 1.6f else 2.6f, center = pt)
      }
    }

    // Center PBrain Emblem Crest
    Box(
      modifier = Modifier
        .size(if (compact) 22.dp else 32.dp)
        .clip(CircleShape)
        .background(Color(0xFF1E1B4B).copy(alpha = 0.85f))
        .border(1.dp, Color(0xFFFDE68A).copy(alpha = 0.65f), CircleShape),
      contentAlignment = Alignment.Center
    ) {
      Text(
        text = "PB",
        color = Color(0xFFFDE68A),
        fontSize = if (compact) 8.sp else 11.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 0.4.sp
      )
    }
  }
}
