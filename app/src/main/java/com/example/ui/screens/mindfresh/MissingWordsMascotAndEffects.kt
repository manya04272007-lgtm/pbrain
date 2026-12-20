package com.example.ui.screens.mindfresh

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val StarGoldTop = Color(0xFFFFE57F)
private val StarGoldMid = Color(0xFFFFC13B)
private val StarGoldBorder = Color(0xFFD98200)
private val StarEmptyFill = Color(0xFFD7E8F3)
private val StarEmptyBorder = Color(0xFFAEC8DA)

/**
 * Glossy 5-star display matching the pastel word-puzzle game aesthetic.
 */
@Composable
fun GoldenStarsRow(
  filledStars: Int,
  modifier: Modifier = Modifier,
  maxStars: Int = 5,
  starSize: Dp = 28.dp,
  spacing: Dp = 4.dp
) {
  Row(
    modifier = modifier.semantics {
      contentDescription = "$filledStars out of $maxStars stars"
    },
    horizontalArrangement = Arrangement.spacedBy(spacing),
    verticalAlignment = Alignment.CenterVertically
  ) {
    repeat(maxStars) { idx ->
      val filled = idx < filledStars
      Canvas(modifier = Modifier.size(starSize)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val outerR = w * 0.46f
        val innerR = w * 0.21f
        val path = Path().apply {
          for (i in 0 until 10) {
            val angle = -PI / 2.0 + i * PI / 5.0
            val r = if (i % 2 == 0) outerR else innerR
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
          }
          close()
        }
        drawPath(
          path = path,
          brush = if (filled) {
            Brush.verticalGradient(listOf(StarGoldTop, StarGoldMid))
          } else {
            Brush.verticalGradient(listOf(StarEmptyFill, Color(0xFFCAE0EE)))
          }
        )
        drawPath(
          path = path,
          color = if (filled) StarGoldBorder else StarEmptyBorder,
          style = Stroke(width = w * 0.065f)
        )
        if (filled) {
          drawCircle(
            color = Color.White.copy(alpha = 0.65f),
            radius = w * 0.09f,
            center = Offset(cx - w * 0.12f, cy - h * 0.14f)
          )
        }
      }
    }
  }
}

/**
 * Purely visual magnifying glass overlay positioned over the currently active letter tile.
 */
@Composable
fun MagnifyingGlassOverlay(
  letter: Char,
  lensDiameter: Dp,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .size(width = lensDiameter * 1.48f, height = lensDiameter * 1.48f)
      .semantics { contentDescription = "Magnifying glass highlighting letter $letter" }
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val radius = (lensDiameter.toPx() / 2f) * 0.92f
      val center = Offset(radius * 1.15f, radius * 1.08f)

      // Handle shadow & glossy handle extending down-right
      val handleAngle = 42f
      rotate(degrees = handleAngle, pivot = center) {
        val startX = center.x + radius - 4f
        val startY = center.y
        drawLine(
          color = Color(0xFF0F172A).copy(alpha = 0.18f),
          start = Offset(startX + 4f, startY + 6f),
          end = Offset(startX + radius * 0.95f + 4f, startY + 6f),
          strokeWidth = radius * 0.34f,
          cap = StrokeCap.Round
        )
        // Metallic collar
        drawLine(
          color = Color(0xFF7B9AB2),
          start = Offset(startX - 2f, startY),
          end = Offset(startX + radius * 0.25f, startY),
          strokeWidth = radius * 0.32f,
          cap = StrokeCap.Butt
        )
        // Glossy blue-teal handle
        drawLine(
          brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF56B4E9), Color(0xFF287DB3)),
            startY = startY - radius * 0.2f,
            endY = startY + radius * 0.2f
          ),
          start = Offset(startX + radius * 0.18f, startY),
          end = Offset(startX + radius * 0.96f, startY),
          strokeWidth = radius * 0.30f,
          cap = StrokeCap.Round
        )
        // Handle shine stripe
        drawLine(
          color = Color.White.copy(alpha = 0.48f),
          start = Offset(startX + radius * 0.24f, startY - radius * 0.06f),
          end = Offset(startX + radius * 0.88f, startY - radius * 0.06f),
          strokeWidth = radius * 0.06f,
          cap = StrokeCap.Round
        )
      }

      // Soft lens drop shadow
      drawCircle(
        color = Color(0xFF0F3D5E).copy(alpha = 0.20f),
        radius = radius + 4f,
        center = center + Offset(2f, 6f)
      )

      // Translucent glass fill
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            Color.White.copy(alpha = 0.38f),
            Color(0xFFB3E5FC).copy(alpha = 0.26f),
            Color(0xFF7AD7F0).copy(alpha = 0.18f)
          ),
          center = center - Offset(radius * 0.25f, radius * 0.25f),
          radius = radius * 1.25f
        ),
        radius = radius,
        center = center
      )

      // Outer brushed blue-steel rim
      drawCircle(
        brush = Brush.linearGradient(
          colors = listOf(Color(0xFF9AC0D8), Color(0xFF527D9E), Color(0xFFB8D4E6))
        ),
        radius = radius,
        center = center,
        style = Stroke(width = radius * 0.14f)
      )
      // Inner subtle highlight rim
      drawCircle(
        color = Color.White.copy(alpha = 0.72f),
        radius = radius * 0.88f,
        center = center,
        style = Stroke(width = 2.5f)
      )

      // Diagonal glass glare arcs
      drawArc(
        color = Color.White.copy(alpha = 0.70f),
        startAngle = 205f,
        sweepAngle = 55f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.72f, center.y - radius * 0.72f),
        size = Size(radius * 1.44f, radius * 1.44f),
        style = Stroke(width = radius * 0.10f, cap = StrokeCap.Round)
      )
      drawCircle(
        color = Color.White.copy(alpha = 0.60f),
        radius = radius * 0.08f,
        center = Offset(center.x + radius * 0.44f, center.y - radius * 0.38f)
      )
    }

    // Magnified letter positioned right in the center of the lens
    Box(
      modifier = Modifier
        .size(lensDiameter * 0.92f)
        .align(Alignment.TopStart)
        .padding(top = lensDiameter * 0.06f, start = lensDiameter * 0.10f),
      contentAlignment = Alignment.Center
    ) {
      Text(
        text = letter.toString(),
        fontSize = (lensDiameter.value * 0.44f).sp,
        fontWeight = FontWeight.ExtraBold,
        color = Color(0xFF0F2942).copy(alpha = 0.92f)
      )
    }
  }
}

/**
 * Cute animated PBrain programmer mascot drawn on Canvas with bounce, waving hand, and blinking eyes.
 */
@Composable
fun CuteProgrammerMascot(
  modifier: Modifier = Modifier
) {
  val transition = rememberInfiniteTransition(label = "mascot_anim")
  val bounce by transition.animateFloat(
    initialValue = 0f,
    targetValue = -10f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "mascot_bounce"
  )
  val waveAngle by transition.animateFloat(
    initialValue = -18f,
    targetValue = 22f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 480, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "mascot_wave"
  )
  val blinkPhase by transition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 3200, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "mascot_blink"
  )
  val isBlinking = blinkPhase > 0.92f

  Canvas(
    modifier = modifier
      .size(136.dp)
      .semantics { contentDescription = "Cute PBrain mascot celebrating" }
  ) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val by = bounce.dp.toPx()

    // Soft ground shadow
    drawOval(
      color = Color(0xFF0F4C5C).copy(alpha = 0.14f),
      topLeft = Offset(cx - w * 0.28f, h * 0.85f),
      size = Size(w * 0.56f, h * 0.10f)
    )

    // Left resting arm
    drawLine(
      color = Color(0xFF2FA4D7),
      start = Offset(cx - w * 0.25f, h * 0.62f + by),
      end = Offset(cx - w * 0.37f, h * 0.72f + by),
      strokeWidth = w * 0.085f,
      cap = StrokeCap.Round
    )

    // Right waving arm
    rotate(degrees = waveAngle, pivot = Offset(cx + w * 0.25f, h * 0.58f + by)) {
      drawLine(
        color = Color(0xFF2FA4D7),
        start = Offset(cx + w * 0.25f, h * 0.58f + by),
        end = Offset(cx + w * 0.41f, h * 0.39f + by),
        strokeWidth = w * 0.085f,
        cap = StrokeCap.Round
      )
      drawCircle(
        color = Color(0xFFFFD166),
        radius = w * 0.055f,
        center = Offset(cx + w * 0.42f, h * 0.38f + by)
      )
    }

    // Little feet
    drawRoundRect(
      color = Color(0xFF1F7EA8),
      topLeft = Offset(cx - w * 0.19f, h * 0.76f + by),
      size = Size(w * 0.13f, h * 0.09f),
      cornerRadius = CornerRadius(14f, 14f)
    )
    drawRoundRect(
      color = Color(0xFF1F7EA8),
      topLeft = Offset(cx + w * 0.06f, h * 0.76f + by),
      size = Size(w * 0.13f, h * 0.09f),
      cornerRadius = CornerRadius(14f, 14f)
    )

    // Glowing antenna star on top
    drawLine(
      color = Color(0xFF2B8FC2),
      start = Offset(cx, h * 0.22f + by),
      end = Offset(cx, h * 0.12f + by),
      strokeWidth = w * 0.032f,
      cap = StrokeCap.Round
    )
    drawCircle(
      color = Color(0xFFFFCA3A),
      radius = w * 0.055f,
      center = Offset(cx, h * 0.10f + by)
    )
    drawCircle(
      color = Color.White.copy(alpha = 0.7f),
      radius = w * 0.022f,
      center = Offset(cx - w * 0.015f, h * 0.085f + by)
    )

    // Rounded sky-to-mint mascot body
    drawRoundRect(
      brush = Brush.verticalGradient(
        colors = listOf(Color(0xFF4FC3F7), Color(0xFF34C3A8))
      ),
      topLeft = Offset(cx - w * 0.29f, h * 0.23f + by),
      size = Size(w * 0.58f, h * 0.56f),
      cornerRadius = CornerRadius(w * 0.20f, w * 0.20f)
    )
    drawRoundRect(
      color = Color.White.copy(alpha = 0.35f),
      topLeft = Offset(cx - w * 0.29f, h * 0.23f + by),
      size = Size(w * 0.58f, h * 0.56f),
      cornerRadius = CornerRadius(w * 0.20f, w * 0.20f),
      style = Stroke(width = 3.5f)
    )

    // Cute headphone ear cups
    drawRoundRect(
      color = Color(0xFFFF9F43),
      topLeft = Offset(cx - w * 0.34f, h * 0.36f + by),
      size = Size(w * 0.09f, h * 0.18f),
      cornerRadius = CornerRadius(12f, 12f)
    )
    drawRoundRect(
      color = Color(0xFFFF9F43),
      topLeft = Offset(cx + w * 0.25f, h * 0.36f + by),
      size = Size(w * 0.09f, h * 0.18f),
      cornerRadius = CornerRadius(12f, 12f)
    )

    // Inner bright visor/face
    drawRoundRect(
      color = Color(0xFFF4FBFF),
      topLeft = Offset(cx - w * 0.22f, h * 0.33f + by),
      size = Size(w * 0.44f, h * 0.27f),
      cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
    )

    // Eyes
    val eyeY = h * 0.44f + by
    if (isBlinking) {
      drawLine(
        color = Color(0xFF1E3A5F),
        start = Offset(cx - w * 0.13f, eyeY),
        end = Offset(cx - w * 0.05f, eyeY),
        strokeWidth = w * 0.032f,
        cap = StrokeCap.Round
      )
      drawLine(
        color = Color(0xFF1E3A5F),
        start = Offset(cx + w * 0.05f, eyeY),
        end = Offset(cx + w * 0.13f, eyeY),
        strokeWidth = w * 0.032f,
        cap = StrokeCap.Round
      )
    } else {
      drawCircle(color = Color(0xFF1E3A5F), radius = w * 0.042f, center = Offset(cx - w * 0.09f, eyeY))
      drawCircle(color = Color(0xFF1E3A5F), radius = w * 0.042f, center = Offset(cx + w * 0.09f, eyeY))
      drawCircle(color = Color.White, radius = w * 0.016f, center = Offset(cx - w * 0.104f, eyeY - h * 0.014f))
      drawCircle(color = Color.White, radius = w * 0.016f, center = Offset(cx + w * 0.076f, eyeY - h * 0.014f))
    }

    // Rosy cheeks
    drawOval(
      color = Color(0xFFFF7B93).copy(alpha = 0.55f),
      topLeft = Offset(cx - w * 0.185f, h * 0.485f + by),
      size = Size(w * 0.08f, h * 0.042f)
    )
    drawOval(
      color = Color(0xFFFF7B93).copy(alpha = 0.55f),
      topLeft = Offset(cx + w * 0.105f, h * 0.485f + by),
      size = Size(w * 0.08f, h * 0.042f)
    )

    // Happy smile arc
    drawArc(
      color = Color(0xFF1E3A5F),
      startAngle = 15f,
      sweepAngle = 150f,
      useCenter = false,
      topLeft = Offset(cx - w * 0.08f, h * 0.46f + by),
      size = Size(w * 0.16f, h * 0.095f),
      style = Stroke(width = w * 0.028f, cap = StrokeCap.Round)
    )

    // Belly mini star badge
    drawCircle(
      color = Color.White.copy(alpha = 0.85f),
      radius = w * 0.075f,
      center = Offset(cx, h * 0.68f + by)
    )
    drawCircle(
      color = Color(0xFFFFC13B),
      radius = w * 0.042f,
      center = Offset(cx, h * 0.68f + by)
    )
  }
}

private data class ConfettiBit(
  val xFraction: Float,
  val speed: Float,
  val sizeDp: Float,
  val color: Color,
  val phase: Float
)

/**
 * Celebratory modal shown when all words in a level are discovered.
 */
@Composable
fun LevelCompleteCelebrationDialog(
  levelNumber: Int,
  starsEarned: Int,
  scoreEarned: Int,
  hasNextLevel: Boolean,
  onNextLevel: () -> Unit,
  onAllLevels: () -> Unit
) {
  val confetti = remember {
    listOf(
      ConfettiBit(0.08f, 1.0f, 8f, Color(0xFFFF5F7E), 0.1f),
      ConfettiBit(0.20f, 1.25f, 7f, Color(0xFFFFC13B), 0.5f),
      ConfettiBit(0.32f, 0.9f, 9f, Color(0xFF38BDF8), 0.25f),
      ConfettiBit(0.46f, 1.15f, 7f, Color(0xFF34D399), 0.7f),
      ConfettiBit(0.60f, 1.3f, 8f, Color(0xFFA78BFA), 0.35f),
      ConfettiBit(0.74f, 1.0f, 9f, Color(0xFFFF9F43), 0.85f),
      ConfettiBit(0.86f, 1.2f, 7f, Color(0xFFFF5F7E), 0.15f),
      ConfettiBit(0.93f, 0.95f, 8f, Color(0xFF38BDF8), 0.55f),
      ConfettiBit(0.14f, 1.1f, 6f, Color(0xFF34D399), 0.80f),
      ConfettiBit(0.68f, 0.85f, 6f, Color(0xFFFFC13B), 0.05f)
    )
  }
  val transition = rememberInfiniteTransition(label = "confetti_fall")
  val tick by transition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 2600, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "confetti_tick"
  )

  Dialog(
    onDismissRequest = onAllLevels,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp)
        .testTag("mw_celebration_dialog"),
      contentAlignment = Alignment.Center
    ) {
      Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color.White,
        border = BorderStroke(2.dp, Color(0xFF93D5EE)),
        modifier = Modifier
          .fillMaxWidth()
          .shadow(16.dp, RoundedCornerShape(28.dp))
      ) {
        Box(modifier = Modifier.fillMaxWidth()) {
          // Animated confetti burst behind mascot
          Canvas(
            modifier = Modifier
              .matchParentSize()
              .clip(RoundedCornerShape(28.dp))
          ) {
            confetti.forEach { bit ->
              val yProgress = (tick * bit.speed + bit.phase) % 1f
              val y = yProgress * size.height * 0.92f
              val sway = sin((tick * 2 * PI + bit.phase * 6.0)).toFloat() * 14f
              val x = bit.xFraction * size.width + sway
              rotate(degrees = (tick * 360f + bit.phase * 180f), pivot = Offset(x, y)) {
                drawRoundRect(
                  color = bit.color.copy(alpha = 0.80f),
                  topLeft = Offset(x - bit.sizeDp, y - bit.sizeDp * 0.6f),
                  size = Size(bit.sizeDp * 2f, bit.sizeDp * 1.1f),
                  cornerRadius = CornerRadius(4f, 4f)
                )
              }
            }
          }

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 22.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = Color(0xFFE0F7FA)
            ) {
              Text(
                text = "LEVEL $levelNumber COMPLETE!",
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp,
                color = Color(0xFF0E7490),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
              )
            }

            Spacer(modifier = Modifier.height(10.dp))

            CuteProgrammerMascot()

            Spacer(modifier = Modifier.height(6.dp))

            Text(
              text = "Well done, Programmer!",
              fontSize = 23.sp,
              fontWeight = FontWeight.ExtraBold,
              color = Color(0xFF0F2942),
              textAlign = TextAlign.Center,
              modifier = Modifier.testTag("mw_celebration_title")
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
              text = if (hasNextLevel) {
                "All words found! Level ${levelNumber + 1} is now unlocked."
              } else {
                "Incredible! You mastered every word in this level!"
              },
              fontSize = 13.5.sp,
              color = Color(0xFF475569),
              textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            GoldenStarsRow(filledStars = starsEarned, starSize = 36.dp, spacing = 6.dp)

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
              shape = RoundedCornerShape(16.dp),
              color = Color(0xFFF0FDF4),
              border = BorderStroke(1.dp, Color(0xFF86EFAC))
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Text(
                  text = "Score Earned:",
                  fontSize = 13.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = Color(0xFF166534)
                )
                Text(
                  text = "+$scoreEarned pts",
                  fontSize = 16.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = Color(0xFF15803D)
                )
              }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              OutlinedButton(
                onClick = onAllLevels,
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.5.dp, Color(0xFF4FA3E3)),
                modifier = Modifier
                  .weight(1f)
                  .height(50.dp)
                  .testTag("mw_all_levels_button")
              ) {
                Text(
                  text = "ALL LEVELS",
                  fontWeight = FontWeight.Bold,
                  fontSize = 12.5.sp,
                  color = Color(0xFF1E6FA8)
                )
              }

              if (hasNextLevel) {
                Button(
                  onClick = onNextLevel,
                  colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                  shape = RoundedCornerShape(999.dp),
                  modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                      Brush.horizontalGradient(listOf(Color(0xFF3E9EE2), Color(0xFF4CC6A8)))
                    )
                    .testTag("mw_next_level_button")
                ) {
                  Text(
                    text = "NEXT LEVEL",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp,
                    color = Color.White
                  )
                }
              } else {
                Spacer(modifier = Modifier.width(0.dp))
              }
            }
          }
        }
      }
    }
  }
}
