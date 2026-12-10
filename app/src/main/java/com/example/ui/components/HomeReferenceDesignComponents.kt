package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.isPbrainDarkTheme
import com.example.ui.theme.pbrainAdaptiveAccent

@Composable
fun WelcomeToPBrainHeroCard(
  onStartCodingClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val heroBrush = Brush.linearGradient(
    colors = listOf(
      Color(0xFF0A1446),
      Color(0xFF1D4ED8),
      Color(0xFF6D28D9)
    )
  )

  Card(
    modifier = modifier
      .fillMaxWidth()
      .testTag("hero_banner_card"),
    shape = RoundedCornerShape(22.dp),
    border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.28f)),
    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(heroBrush)
    ) {
      // Ambient cyan radial glow & twinkling sparkles on right half
      Canvas(modifier = Modifier.matchParentSize()) {
        val w = size.width
        val h = size.height
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              Color(0xFF22D3EE).copy(alpha = 0.32f),
              Color(0xFF3B82F6).copy(alpha = 0.14f),
              Color.Transparent
            ),
            center = Offset(w * 0.72f, h * 0.56f),
            radius = w * 0.44f
          ),
          center = Offset(w * 0.72f, h * 0.56f),
          radius = w * 0.44f
        )

        // Glowing orbital arc under laptop
        drawArc(
          color = Color(0xFF22D3EE).copy(alpha = 0.55f),
          startAngle = 15f,
          sweepAngle = 155f,
          useCenter = false,
          topLeft = Offset(w * 0.48f, h * 0.64f),
          size = Size(w * 0.42f, h * 0.28f),
          style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )

        val sparkles = listOf(
          Offset(w * 0.49f, h * 0.22f) to 3.dp.toPx(),
          Offset(w * 0.60f, h * 0.14f) to 2.2.dp.toPx(),
          Offset(w * 0.89f, h * 0.20f) to 2.8.dp.toPx(),
          Offset(w * 0.94f, h * 0.78f) to 2.6.dp.toPx(),
          Offset(w * 0.44f, h * 0.74f) to 2.2.dp.toPx(),
          Offset(w * 0.78f, h * 0.12f) to 1.8.dp.toPx()
        )
        sparkles.forEach { (pt, r) ->
          drawCircle(color = Color.White.copy(alpha = 0.75f), radius = r * 0.48f, center = pt)
          drawLine(
            color = Color(0xFF67E8F9).copy(alpha = 0.75f),
            start = Offset(pt.x - r, pt.y),
            end = Offset(pt.x + r, pt.y),
            strokeWidth = 1.dp.toPx(),
            cap = StrokeCap.Round
          )
          drawLine(
            color = Color(0xFF67E8F9).copy(alpha = 0.75f),
            start = Offset(pt.x, pt.y - r),
            end = Offset(pt.x, pt.y + r),
            strokeWidth = 1.dp.toPx(),
            cap = StrokeCap.Round
          )
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 16.dp, top = 16.dp, bottom = 14.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Column(
          modifier = Modifier.weight(1.05f),
          verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
          Text(
            text = "Welcome to",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            lineHeight = 19.sp
          )
          Text(
            text = "PBrain!",
            fontSize = 27.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF22D3EE),
            lineHeight = 30.sp,
            letterSpacing = (-0.5).sp
          )
          Text(
            text = "Learn. Practice. Excel.",
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.94f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Spacer(modifier = Modifier.height(8.dp))

          Surface(
            shape = RoundedCornerShape(50),
            color = Color.White,
            shadowElevation = 4.dp,
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .clip(RoundedCornerShape(50))
              .clickable(onClick = onStartCodingClick)
              .testTag("hero_start_coding_button")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Text(
                text = "Start Coding",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF1E3A8A),
                maxLines = 1
              )
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = Color(0xFF2563EB),
                modifier = Modifier.size(15.dp)
              )
            }
          }
        }

        // Right-side glowing laptop featuring the exact PBrain logo + floating badges
        HeroLaptopClusterArtwork(
          modifier = Modifier
            .weight(0.95f)
            .height(142.dp)
        )
      }
    }
  }
}

@Composable
private fun HeroLaptopClusterArtwork(modifier: Modifier = Modifier) {
  Box(
    modifier = modifier,
    contentAlignment = Alignment.Center
  ) {
    // Floating Python pill (top center-left)
    Surface(
      shape = RoundedCornerShape(9.dp),
      color = Color(0xFF1E3A8A),
      border = BorderStroke(1.dp, Color(0xFF60A5FA).copy(alpha = 0.55f)),
      shadowElevation = 4.dp,
      modifier = Modifier
        .align(Alignment.TopCenter)
        .offset(x = (-10).dp, y = 2.dp)
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        Canvas(modifier = Modifier.size(11.dp)) {
          drawCircle(color = Color(0xFF38BDF8), radius = size.minDimension * 0.34f, center = Offset(size.width * 0.38f, size.height * 0.36f))
          drawCircle(color = Color(0xFFFACC15), radius = size.minDimension * 0.34f, center = Offset(size.width * 0.64f, size.height * 0.66f))
        }
        Text(
          text = "Python",
          fontSize = 9.5.sp,
          fontWeight = FontWeight.Bold,
          color = Color.White
        )
      }
    }

    // Floating C C++ pill (top right)
    Surface(
      shape = RoundedCornerShape(9.dp),
      color = Color(0xFF5B21B6),
      border = BorderStroke(1.dp, Color(0xFFA78BFA).copy(alpha = 0.6f)),
      shadowElevation = 4.dp,
      modifier = Modifier
        .align(Alignment.TopEnd)
        .offset(x = (-2).dp, y = 10.dp)
    ) {
      Text(
        text = "C  C++",
        fontSize = 9.sp,
        fontWeight = FontWeight.ExtraBold,
        color = Color.White,
        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
      )
    }

    // Floating </> pill (middle left)
    Surface(
      shape = RoundedCornerShape(8.dp),
      color = Color(0xFF0E7490),
      border = BorderStroke(1.dp, Color(0xFF67E8F9).copy(alpha = 0.55f)),
      shadowElevation = 4.dp,
      modifier = Modifier
        .align(Alignment.CenterStart)
        .offset(x = (-2).dp, y = (-6).dp)
    ) {
      Text(
        text = "</>",
        fontSize = 10.sp,
        fontWeight = FontWeight.ExtraBold,
        color = Color(0xFFECFEFF),
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
      )
    }

    // Laptop screen & base with the official PBrain logo mark
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(bottom = 10.dp)
    ) {
      Box(
        modifier = Modifier
          .size(width = 86.dp, height = 58.dp)
          .clip(RoundedCornerShape(topStart = 9.dp, topEnd = 9.dp, bottomStart = 3.dp, bottomEnd = 3.dp))
          .background(Color(0xFF071333))
          .border(
            width = 2.dp,
            brush = Brush.linearGradient(listOf(Color(0xFF93C5FD), Color(0xFF22D3EE))),
            shape = RoundedCornerShape(topStart = 9.dp, topEnd = 9.dp, bottomStart = 3.dp, bottomEnd = 3.dp)
          ),
        contentAlignment = Alignment.Center
      ) {
        PbrainLogoMark(
          size = 36.dp,
          cornerRadius = 9.dp,
          contentDescription = "PBrain Logo on Laptop"
        )
      }
      // Laptop keyboard base
      Box(
        modifier = Modifier
          .width(106.dp)
          .height(9.dp)
          .clip(RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp, topStart = 2.dp, topEnd = 2.dp))
          .background(
            Brush.horizontalGradient(
              listOf(Color(0xFF93C5FD), Color(0xFFE0F2FE), Color(0xFF60A5FA))
            )
          )
      )
    }

    // Floating Java pill (middle right)
    Surface(
      shape = RoundedCornerShape(9.dp),
      color = Color(0xFFEA580C),
      border = BorderStroke(1.dp, Color(0xFFFED7AA).copy(alpha = 0.65f)),
      shadowElevation = 4.dp,
      modifier = Modifier
        .align(Alignment.CenterEnd)
        .offset(x = 0.dp, y = (-2).dp)
    ) {
      Text(
        text = "Java",
        fontSize = 9.5.sp,
        fontWeight = FontWeight.ExtraBold,
        color = Color.White,
        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
      )
    }

    // Floating R badge (bottom right)
    Surface(
      shape = RoundedCornerShape(8.dp),
      color = Color(0xFF2563EB),
      border = BorderStroke(1.dp, Color(0xFF93C5FD).copy(alpha = 0.7f)),
      shadowElevation = 4.dp,
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .offset(x = (-6).dp, y = (-12).dp)
    ) {
      Text(
        text = "R",
        fontSize = 11.sp,
        fontWeight = FontWeight.ExtraBold,
        color = Color.White,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
      )
    }
  }
}

data class QuickAccessTileSpec(
  val title: String,
  val icon: ImageVector,
  val accentColor: Color,
  val lightStart: Color,
  val lightEnd: Color,
  val testTag: String,
  val onClick: () -> Unit
)

@Composable
fun HomeQuickAccessSection(
  onLearnClick: () -> Unit,
  onPracticeClick: () -> Unit,
  onProgressClick: () -> Unit,
  onDsaClick: () -> Unit,
  onCompilerClick: () -> Unit,
  onSeeAllClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isDark = isPbrainDarkTheme()
  val items = listOf(
    QuickAccessTileSpec(
      title = "Learn",
      icon = Icons.AutoMirrored.Filled.MenuBook,
      accentColor = Color(0xFF2563EB),
      lightStart = Color(0xFFDCEEFF),
      lightEnd = Color(0xFFEFF6FF),
      testTag = "home_shortcut_learn",
      onClick = onLearnClick
    ),
    QuickAccessTileSpec(
      title = "Practice",
      icon = Icons.Default.Code,
      accentColor = Color(0xFF7C3AED),
      lightStart = Color(0xFFEDE4FF),
      lightEnd = Color(0xFFF6F0FF),
      testTag = "home_shortcut_practice",
      onClick = onPracticeClick
    ),
    QuickAccessTileSpec(
      title = "Progress",
      icon = Icons.Default.BarChart,
      accentColor = Color(0xFF16A34A),
      lightStart = Color(0xFFD7FBE4),
      lightEnd = Color(0xFFECFDF5),
      testTag = "home_shortcut_progress",
      onClick = onProgressClick
    ),
    QuickAccessTileSpec(
      title = "DSA",
      icon = Icons.Default.AccountTree,
      accentColor = Color(0xFFEA580C),
      lightStart = Color(0xFFFFEAD5),
      lightEnd = Color(0xFFFFF7ED),
      testTag = "home_shortcut_dsa",
      onClick = onDsaClick
    ),
    QuickAccessTileSpec(
      title = "Compiler",
      icon = Icons.Default.Terminal,
      accentColor = Color(0xFF6D28D9),
      lightStart = Color(0xFFE9E4FF),
      lightEnd = Color(0xFFF5F3FF),
      testTag = "home_shortcut_compiler",
      onClick = onCompilerClick
    )
  )

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    ReferenceSectionHeader(
      title = "Quick Access",
      icon = Icons.Default.Star,
      iconTint = Color(0xFFF59E0B),
      onSeeAllClick = onSeeAllClick
    )

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("home_quick_shortcuts_row"),
      horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
      items.forEach { spec ->
        val resolvedAccent = pbrainAdaptiveAccent(spec.accentColor)
        val tileBrush = if (isDark) {
          Brush.verticalGradient(
            listOf(resolvedAccent.copy(alpha = 0.24f), resolvedAccent.copy(alpha = 0.14f))
          )
        } else {
          Brush.verticalGradient(listOf(spec.lightStart, spec.lightEnd))
        }
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = Color.Transparent,
          border = BorderStroke(
            1.dp,
            if (isDark) resolvedAccent.copy(alpha = 0.34f) else spec.accentColor.copy(alpha = 0.14f)
          ),
          shadowElevation = if (isDark) 0.dp else 1.5.dp,
          modifier = Modifier
            .weight(1f)
            .defaultMinSize(minHeight = 76.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = spec.onClick)
            .testTag(spec.testTag)
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(tileBrush)
              .padding(horizontal = 4.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
          ) {
            if (spec.title == "Compiler") {
              Box(
                modifier = Modifier
                  .size(30.dp)
                  .clip(RoundedCornerShape(9.dp))
                  .background(spec.accentColor),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = spec.icon,
                  contentDescription = spec.title,
                  tint = Color.White,
                  modifier = Modifier.size(18.dp)
                )
              }
            } else {
              Box(
                modifier = Modifier.size(30.dp),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = spec.icon,
                  contentDescription = spec.title,
                  tint = resolvedAccent,
                  modifier = Modifier.size(25.dp)
                )
              }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = spec.title,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }
    }
  }
}

data class PopularLanguageChipSpec(
  val id: String,
  val label: String,
  val emblemId: String,
  val onClick: () -> Unit
)

@Composable
fun PopularLanguagesShowcaseSection(
  items: List<PopularLanguageChipSpec>,
  onSeeAllClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isDark = isPbrainDarkTheme()
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    ReferenceSectionHeader(
      title = "Popular Languages",
      icon = Icons.Default.LocalFireDepartment,
      iconTint = Color(0xFFF97316),
      onSeeAllClick = onSeeAllClick
    )

    BoxWithConstraints(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("programming_languages_row")
    ) {
      val useExpandedFill = maxWidth >= 760.dp
      val compactCardWidth = ((maxWidth - 30.dp) / 6f).coerceIn(54.dp, 68.dp)

      if (useExpandedFill) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          items.forEach { item ->
            PopularLanguageTileCard(
              item = item,
              isDark = isDark,
              modifier = Modifier.weight(1f)
            )
          }
        }
      } else {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          items.forEach { item ->
            PopularLanguageTileCard(
              item = item,
              isDark = isDark,
              modifier = Modifier.width(compactCardWidth)
            )
          }
        }
      }
    }
  }
}

@Composable
private fun PopularLanguageTileCard(
  item: PopularLanguageChipSpec,
  isDark: Boolean,
  modifier: Modifier = Modifier
) {
  Card(
    modifier = modifier
      .defaultMinSize(minHeight = 76.dp)
      .clip(RoundedCornerShape(15.dp))
      .clickable(onClick = item.onClick)
      .testTag("lang_card_${item.id}"),
    shape = RoundedCornerShape(15.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (isDark) MaterialTheme.colorScheme.surfaceContainer else Color.White
    ),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 1.5.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 4.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      LanguageEmblem(
        topicId = item.emblemId,
        modifier = Modifier.size(38.dp)
      )
      Spacer(modifier = Modifier.height(5.dp))
      Text(
        text = item.label,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center
      )
    }
  }
}

@Composable
fun StartLearningAndQuizRow(
  onStartLearningClick: () -> Unit,
  onTakeQuizClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isDark = isPbrainDarkTheme()
  val learnBrush = if (isDark) {
    Brush.linearGradient(listOf(Color(0xFF172554), Color(0xFF1E3A8A)))
  } else {
    Brush.linearGradient(listOf(Color(0xFFE0F2FE), Color(0xFFC7DFFE)))
  }
  val quizBrush = if (isDark) {
    Brush.linearGradient(listOf(Color(0xFF3B175E), Color(0xFF4C1D95)))
  } else {
    Brush.linearGradient(listOf(Color(0xFFF6DDFE), Color(0xFFDDD6FE)))
  }

  Row(
    modifier = modifier
      .fillMaxWidth()
      .height(IntrinsicSize.Max)
      .testTag("home_start_and_quiz_row"),
    horizontalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    Card(
      modifier = Modifier
        .weight(1f)
        .fillMaxHeight()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onStartLearningClick)
        .testTag("home_start_learning_card"),
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = Color.Transparent),
      border = BorderStroke(
        1.dp,
        if (isDark) Color(0xFF3B82F6).copy(alpha = 0.38f) else Color(0xFFBFDBFE)
      ),
      elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 2.dp)
    ) {
      Row(
        modifier = Modifier
          .fillMaxSize()
          .background(learnBrush)
          .padding(horizontal = 9.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        GraduationBooksArtwork(
          modifier = Modifier.size(width = 42.dp, height = 62.dp)
        )
        Column(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
          verticalArrangement = Arrangement.SpaceBetween
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
              text = "Start Learning",
              fontSize = 13.5.sp,
              fontWeight = FontWeight.ExtraBold,
              color = if (isDark) Color(0xFFE0F2FE) else Color(0xFF1E3A8A),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = "Explore topics and build concepts!",
              fontSize = 10.sp,
              lineHeight = 12.5.sp,
              color = if (isDark) Color(0xFFBAE6FD) else Color(0xFF1E40AF),
              maxLines = 3,
              overflow = TextOverflow.Ellipsis
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Box(
            modifier = Modifier
              .size(24.dp)
              .align(Alignment.End)
              .clip(CircleShape)
              .background(if (isDark) Color(0xFF3B82F6) else Color(0xFF1E3A8A)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = "Start Learning",
              tint = Color.White,
              modifier = Modifier.size(13.dp)
            )
          }
        }
      }
    }

    Card(
      modifier = Modifier
        .weight(1f)
        .fillMaxHeight()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onTakeQuizClick)
        .testTag("home_take_quiz_card"),
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = Color.Transparent),
      border = BorderStroke(
        1.dp,
        if (isDark) Color(0xFFA78BFA).copy(alpha = 0.38f) else Color(0xFFE9D5FF)
      ),
      elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 2.dp)
    ) {
      Row(
        modifier = Modifier
          .fillMaxSize()
          .background(quizBrush)
          .padding(horizontal = 9.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        RocketLaunchArtwork(
          modifier = Modifier.size(width = 42.dp, height = 62.dp)
        )
        Column(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
          verticalArrangement = Arrangement.SpaceBetween
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
              text = "Take a Quiz",
              fontSize = 13.5.sp,
              fontWeight = FontWeight.ExtraBold,
              color = if (isDark) Color(0xFFF3E8FF) else Color(0xFF312E81),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = "Test your knowledge and boost your skills!",
              fontSize = 10.sp,
              lineHeight = 12.5.sp,
              color = if (isDark) Color(0xFFE9D5FF) else Color(0xFF4338CA),
              maxLines = 3,
              overflow = TextOverflow.Ellipsis
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Box(
            modifier = Modifier
              .size(24.dp)
              .align(Alignment.End)
              .clip(CircleShape)
              .background(if (isDark) Color(0xFF8B5CF6) else Color(0xFF312E81)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = "Take a Quiz",
              tint = Color.White,
              modifier = Modifier.size(13.dp)
            )
          }
        }
      }
    }
  }
}

@Composable
private fun GraduationBooksArtwork(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height

    // Blue bottom book
    drawRoundRect(
      color = Color(0xFF2563EB),
      topLeft = Offset(w * 0.08f, h * 0.72f),
      size = Size(w * 0.84f, h * 0.22f),
      cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
    )
    drawRoundRect(
      color = Color(0xFFE0F2FE),
      topLeft = Offset(w * 0.16f, h * 0.76f),
      size = Size(w * 0.66f, h * 0.10f),
      cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
    )

    // Amber top book
    drawRoundRect(
      color = Color(0xFFF59E0B),
      topLeft = Offset(w * 0.12f, h * 0.50f),
      size = Size(w * 0.78f, h * 0.20f),
      cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
    )
    drawRoundRect(
      color = Color(0xFFFEF3C7),
      topLeft = Offset(w * 0.20f, h * 0.54f),
      size = Size(w * 0.60f, h * 0.09f),
      cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
    )

    // Graduation cap crown
    val capPath = Path().apply {
      moveTo(w * 0.50f, h * 0.06f)
      lineTo(w * 0.96f, h * 0.22f)
      lineTo(w * 0.50f, h * 0.38f)
      lineTo(w * 0.04f, h * 0.22f)
      close()
    }
    drawPath(path = capPath, color = Color(0xFF1E3A8A))
    drawRoundRect(
      color = Color(0xFF172554),
      topLeft = Offset(w * 0.26f, h * 0.30f),
      size = Size(w * 0.48f, h * 0.16f),
      cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
    )
    // Gold tassel
    drawLine(
      color = Color(0xFFFACC15),
      start = Offset(w * 0.86f, h * 0.24f),
      end = Offset(w * 0.86f, h * 0.45f),
      strokeWidth = 2.dp.toPx(),
      cap = StrokeCap.Round
    )
    drawCircle(
      color = Color(0xFFFACC15),
      radius = 2.5.dp.toPx(),
      center = Offset(w * 0.86f, h * 0.46f)
    )
  }
}

@Composable
private fun RocketLaunchArtwork(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height

    // Soft exhaust cloud
    drawCircle(color = Color.White.copy(alpha = 0.85f), radius = w * 0.16f, center = Offset(w * 0.28f, h * 0.82f))
    drawCircle(color = Color.White.copy(alpha = 0.90f), radius = w * 0.19f, center = Offset(w * 0.48f, h * 0.84f))
    drawCircle(color = Color.White.copy(alpha = 0.80f), radius = w * 0.15f, center = Offset(w * 0.68f, h * 0.82f))

    // Rocket flame
    val flamePath = Path().apply {
      moveTo(w * 0.34f, h * 0.64f)
      lineTo(w * 0.18f, h * 0.82f)
      lineTo(w * 0.44f, h * 0.72f)
      close()
    }
    drawPath(path = flamePath, color = Color(0xFFF97316))

    // Rocket body (tilted diagonal)
    val bodyPath = Path().apply {
      moveTo(w * 0.82f, h * 0.12f)
      lineTo(w * 0.64f, h * 0.56f)
      lineTo(w * 0.34f, h * 0.66f)
      lineTo(w * 0.38f, h * 0.36f)
      close()
    }
    drawPath(path = bodyPath, color = Color(0xFFF8FAFC))

    // Red nose cone
    val nosePath = Path().apply {
      moveTo(w * 0.82f, h * 0.12f)
      lineTo(w * 0.76f, h * 0.32f)
      lineTo(w * 0.58f, h * 0.22f)
      close()
    }
    drawPath(path = nosePath, color = Color(0xFFEF4444))

    // Blue fins
    val leftFin = Path().apply {
      moveTo(w * 0.38f, h * 0.42f)
      lineTo(w * 0.20f, h * 0.56f)
      lineTo(w * 0.34f, h * 0.58f)
      close()
    }
    val rightFin = Path().apply {
      moveTo(w * 0.60f, h * 0.54f)
      lineTo(w * 0.58f, h * 0.72f)
      lineTo(w * 0.44f, h * 0.64f)
      close()
    }
    drawPath(path = leftFin, color = Color(0xFF2563EB))
    drawPath(path = rightFin, color = Color(0xFF2563EB))

    // Window porthole
    drawCircle(
      color = Color(0xFF1D4ED8),
      radius = w * 0.12f,
      center = Offset(w * 0.56f, h * 0.40f)
    )
    drawCircle(
      color = Color(0xFF7DD3FC),
      radius = w * 0.08f,
      center = Offset(w * 0.56f, h * 0.40f)
    )
  }
}

@Composable
fun HomeFeatureHighlightsStrip(
  onFastExecutionClick: () -> Unit,
  onReliableCompilerClick: () -> Unit,
  onTrackProgressClick: () -> Unit,
  onGetCertificatesClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isDark = isPbrainDarkTheme()
  Card(
    modifier = modifier
      .fillMaxWidth()
      .testTag("home_feature_highlights_strip"),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (isDark) MaterialTheme.colorScheme.surfaceContainer else Color.White
    ),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 1.5.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(IntrinsicSize.Min)
        .padding(vertical = 8.dp, horizontal = 4.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      FeatureStripItem(
        line1 = "Fast",
        line2 = "Execution",
        icon = Icons.Default.Bolt,
        iconTint = Color(0xFFF59E0B),
        onClick = onFastExecutionClick,
        testTag = "highlight_fast_execution",
        modifier = Modifier.weight(1f)
      )
      VerticalDivider(
        color = MaterialTheme.colorScheme.outlineVariant,
        modifier = Modifier
          .fillMaxHeight()
          .padding(vertical = 6.dp)
      )
      FeatureStripItem(
        line1 = "Reliable",
        line2 = "Compiler",
        icon = Icons.Default.VerifiedUser,
        iconTint = Color(0xFF10B981),
        onClick = onReliableCompilerClick,
        testTag = "highlight_reliable_compiler",
        modifier = Modifier.weight(1f)
      )
      VerticalDivider(
        color = MaterialTheme.colorScheme.outlineVariant,
        modifier = Modifier
          .fillMaxHeight()
          .padding(vertical = 6.dp)
      )
      FeatureStripItem(
        line1 = "Track",
        line2 = "Progress",
        icon = Icons.Default.BarChart,
        iconTint = Color(0xFF2563EB),
        onClick = onTrackProgressClick,
        testTag = "highlight_track_progress",
        modifier = Modifier.weight(1f)
      )
      VerticalDivider(
        color = MaterialTheme.colorScheme.outlineVariant,
        modifier = Modifier
          .fillMaxHeight()
          .padding(vertical = 6.dp)
      )
      FeatureStripItem(
        line1 = "Get",
        line2 = "Certificates",
        icon = Icons.Default.EmojiEvents,
        iconTint = Color(0xFFF59E0B),
        onClick = onGetCertificatesClick,
        testTag = "highlight_get_certificates",
        modifier = Modifier.weight(1f)
      )
    }
  }
}

@Composable
private fun FeatureStripItem(
  line1: String,
  line2: String,
  icon: ImageVector,
  iconTint: Color,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier
      .defaultMinSize(minHeight = 48.dp)
      .clip(RoundedCornerShape(10.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = 4.dp, vertical = 4.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center
  ) {
    Icon(
      imageVector = icon,
      contentDescription = "$line1 $line2",
      tint = pbrainAdaptiveAccent(iconTint),
      modifier = Modifier.size(18.dp)
    )
    Spacer(modifier = Modifier.width(4.dp))
    Column {
      Text(
        text = line1,
        fontSize = 10.sp,
        lineHeight = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Text(
        text = line2,
        fontSize = 10.sp,
        lineHeight = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
private fun ReferenceSectionHeader(
  title: String,
  icon: ImageVector,
  iconTint: Color,
  onSeeAllClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(20.dp)
      )
      Text(
        text = title,
        fontSize = 16.sp,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.onBackground
      )
    }
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(3.dp),
      modifier = Modifier
        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        .clip(RoundedCornerShape(8.dp))
        .clickable(onClick = onSeeAllClick)
        .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
      Text(
        text = "See All",
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
      )
      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(14.dp)
      )
    }
  }
}
