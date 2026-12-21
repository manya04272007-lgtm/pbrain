package com.example.ui.screens.mindfresh

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.mindfresh.DevMemeCategory
import com.example.data.mindfresh.DevMemeItem
import com.example.data.mindfresh.DevMemesRepository

@Composable
fun DevMemesGalleryView(
  onBackToHub: () -> Unit,
  modifier: Modifier = Modifier
) {
  var selectedCategory by remember { mutableStateOf(DevMemeCategory.ALL) }
  var shuffleSeed by remember { mutableIntStateOf(0) }
  var likedIds by remember { mutableStateOf(setOf<String>()) }
  var viewerIndex by remember { mutableStateOf<Int?>(null) }

  val orderedMemes = remember(selectedCategory, shuffleSeed) {
    val base = DevMemesRepository.forCategory(selectedCategory)
    if (shuffleSeed == 0) {
      // Interleave categories so the initial feed feels lively like a social gallery
      if (selectedCategory == DevMemeCategory.ALL) interleaveMemes(base) else base
    } else {
      base.shuffled(kotlin.random.Random(shuffleSeed * 97 + selectedCategory.ordinal))
    }
  }

  val gridState = rememberLazyStaggeredGridState()

  val toggleLike: (String) -> Unit = { id ->
    likedIds = if (id in likedIds) likedIds - id else likedIds + id
  }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .testTag("dev_memes_gallery_root")
  ) {
    val columnCount = when {
      maxWidth >= 920.dp -> 4
      maxWidth >= 600.dp -> 3
      else -> 2
    }

    LazyVerticalStaggeredGrid(
      columns = StaggeredGridCells.Fixed(columnCount),
      state = gridState,
      contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 28.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalItemSpacing = 10.dp,
      modifier = Modifier
        .fillMaxSize()
        .testTag("dev_memes_staggered_grid")
    ) {
      // Compact vibrant header banner + Shuffle
      item(key = "memes_gallery_header", span = StaggeredGridItemSpan.FullLine) {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = Color.Transparent,
          modifier = Modifier
            .fillMaxWidth()
            .background(
              brush = Brush.linearGradient(
                colors = listOf(Color(0xFF4F46E5), Color(0xFF7C3AED), Color(0xFFEC4899))
              ),
              shape = RoundedCornerShape(18.dp)
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Dev Memes — Just for Fun",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = "${orderedMemes.size} funny pictures • Tap any meme to zoom",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.90f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = Color.White.copy(alpha = 0.22f),
              border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
              modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { shuffleSeed += 1 }
                .testTag("dev_memes_shuffle_button")
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.Shuffle,
                  contentDescription = "Shuffle memes",
                  tint = Color.White,
                  modifier = Modifier.size(18.dp)
                )
                Text(
                  text = "Shuffle",
                  color = Color.White,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }
        }
      }

      // Horizontal scrollable category filter chips (9 categories + All)
      item(key = "memes_category_chips", span = StaggeredGridItemSpan.FullLine) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .testTag("dev_memes_category_row"),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          DevMemeCategory.entries.forEach { cat ->
            val selected = cat == selectedCategory
            val chipCount = if (cat == DevMemeCategory.ALL) {
              DevMemesRepository.items.size
            } else {
              DevMemesRepository.forCategory(cat).size
            }
            val accent = Color(cat.accentHex)
            Surface(
              shape = RoundedCornerShape(24.dp),
              color = if (selected) accent else MaterialTheme.colorScheme.surface,
              border = BorderStroke(
                1.dp,
                if (selected) accent else MaterialTheme.colorScheme.outlineVariant
              ),
              modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .clip(RoundedCornerShape(24.dp))
                .clickable {
                  selectedCategory = cat
                  viewerIndex = null
                }
                .testTag("dev_meme_cat_${cat.id}")
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                Text(
                  text = cat.label,
                  fontSize = 12.5.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                  maxLines = 1
                )
                Surface(
                  shape = CircleShape,
                  color = if (selected) Color.White.copy(alpha = 0.25f) else accent.copy(alpha = 0.12f)
                ) {
                  Text(
                    text = chipCount.toString(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (selected) Color.White else accent,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                  )
                }
              }
            }
          }
        }
      }

      // Staggered Masonry Meme Cards — picture-first social gallery feel
      itemsIndexed(
        items = orderedMemes,
        key = { _, item -> item.id },
        contentType = { _, _ -> "meme_card" }
      ) { index, meme ->
        val isLiked = meme.id in likedIds
        DevMemeGalleryCard(
          meme = meme,
          isLiked = isLiked,
          likeCount = meme.initialLikes + if (isLiked) 1 else 0,
          onCardClick = { viewerIndex = index },
          onLikeClick = { toggleLike(meme.id) }
        )
      }
    }
  }

  // Full-screen Lightbox Viewer
  val activeIdx = viewerIndex
  if (activeIdx != null && activeIdx in orderedMemes.indices) {
    val activeMeme = orderedMemes[activeIdx]
    val isLiked = activeMeme.id in likedIds
    DevMemeLightboxDialog(
      meme = activeMeme,
      positionLabel = "${activeIdx + 1} / ${orderedMemes.size}",
      isLiked = isLiked,
      likeCount = activeMeme.initialLikes + if (isLiked) 1 else 0,
      hasPrev = activeIdx > 0,
      hasNext = activeIdx < orderedMemes.lastIndex,
      onPrev = { if (activeIdx > 0) viewerIndex = activeIdx - 1 },
      onNext = { if (activeIdx < orderedMemes.lastIndex) viewerIndex = activeIdx + 1 },
      onLikeClick = { toggleLike(activeMeme.id) },
      onDismiss = { viewerIndex = null }
    )
  }
}

@Composable
private fun DevMemeGalleryCard(
  meme: DevMemeItem,
  isLiked: Boolean,
  likeCount: Int,
  onCardClick: () -> Unit,
  onLikeClick: () -> Unit
) {
  val accent = Color(meme.category.accentHex)
  val heartScale by animateFloatAsState(
    targetValue = if (isLiked) 1.18f else 1f,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
    label = "like_scale"
  )
  val heartTint by animateColorAsState(
    targetValue = if (isLiked) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurfaceVariant,
    label = "like_tint"
  )

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable { onCardClick() }
      .testTag("dev_meme_card_${meme.id}")
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.surfaceVariant)
      ) {
        Image(
          painter = painterResource(id = meme.imageRes),
          contentDescription = "${meme.category.label}: ${meme.caption}",
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(meme.aspectRatio.coerceIn(0.68f, 1.95f))
        )
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = accent.copy(alpha = 0.90f),
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(8.dp)
        ) {
          Text(
            text = meme.category.label,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            maxLines = 1
          )
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 10.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = meme.caption,
          fontSize = 11.5.sp,
          lineHeight = 14.5.sp,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(CircleShape)
            .clickable { onLikeClick() }
            .padding(horizontal = 6.dp)
            .testTag("dev_meme_like_${meme.id}")
        ) {
          Icon(
            imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            contentDescription = if (isLiked) "Unlike meme" else "Like meme",
            tint = heartTint,
            modifier = Modifier
              .size(18.dp)
              .scale(heartScale)
          )
          Spacer(modifier = Modifier.width(3.dp))
          Text(
            text = likeCount.toString(),
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = heartTint
          )
        }
      }
    }
  }
}

@Composable
private fun DevMemeLightboxDialog(
  meme: DevMemeItem,
  positionLabel: String,
  isLiked: Boolean,
  likeCount: Int,
  hasPrev: Boolean,
  hasNext: Boolean,
  onPrev: () -> Unit,
  onNext: () -> Unit,
  onLikeClick: () -> Unit,
  onDismiss: () -> Unit
) {
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(Color(0xF00B1120))
        .clickable(onClick = onDismiss)
        .padding(14.dp)
        .testTag("dev_meme_lightbox")
    ) {
      // Top controls
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .align(Alignment.TopCenter),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color(meme.category.accentHex)
        ) {
          Text(
            text = "${meme.category.label} • $positionLabel",
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
          )
        }
        IconButton(
          onClick = onDismiss,
          modifier = Modifier
            .background(Color.White.copy(alpha = 0.16f), CircleShape)
            .testTag("dev_meme_lightbox_close")
        ) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Close viewer",
            tint = Color.White
          )
        }
      }

      // Main crisp full image
      Image(
        painter = painterResource(id = meme.imageRes),
        contentDescription = meme.caption,
        contentScale = ContentScale.Fit,
        modifier = Modifier
          .fillMaxWidth()
          .align(Alignment.Center)
          .padding(vertical = 64.dp)
          .clip(RoundedCornerShape(16.dp))
          .clickable(onClick = {})
      )

      // Bottom caption + navigation + like
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF1E293B),
        modifier = Modifier
          .fillMaxWidth()
          .align(Alignment.BottomCenter)
          .clickable(onClick = {})
      ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
          Text(
            text = meme.caption,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
          )
          Spacer(modifier = Modifier.height(6.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Surface(
                shape = CircleShape,
                color = if (hasPrev) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.05f),
                modifier = Modifier
                  .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                  .clip(CircleShape)
                  .clickable(enabled = hasPrev, onClick = onPrev)
                  .testTag("dev_meme_lightbox_prev")
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Previous meme",
                    tint = if (hasPrev) Color.White else Color.White.copy(alpha = 0.35f)
                  )
                }
              }
              Surface(
                shape = CircleShape,
                color = if (hasNext) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.05f),
                modifier = Modifier
                  .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                  .clip(CircleShape)
                  .clickable(enabled = hasNext, onClick = onNext)
                  .testTag("dev_meme_lightbox_next")
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Next meme",
                    tint = if (hasNext) Color.White else Color.White.copy(alpha = 0.35f)
                  )
                }
              }
            }

            Surface(
              shape = RoundedCornerShape(24.dp),
              color = if (isLiked) Color(0xFFE11D48) else Color.White.copy(alpha = 0.14f),
              modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .clip(RoundedCornerShape(24.dp))
                .clickable(onClick = onLikeClick)
                .testTag("dev_meme_lightbox_like")
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                Icon(
                  imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                  contentDescription = if (isLiked) "Unlike meme" else "Like meme",
                  tint = Color.White,
                  modifier = Modifier.size(18.dp)
                )
                Text(
                  text = likeCount.toString(),
                  color = Color.White,
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp
                )
              }
            }
          }
        }
      }
    }
  }
}

private fun interleaveMemes(items: List<DevMemeItem>): List<DevMemeItem> {
  val buckets = items.groupBy { it.category }.values.map { it.toMutableList() }.toMutableList()
  val result = ArrayList<DevMemeItem>(items.size)
  var added = true
  while (added) {
    added = false
    for (bucket in buckets) {
      if (bucket.isNotEmpty()) {
        result.add(bucket.removeAt(0))
        added = true
      }
    }
  }
  return result
}
