package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlin.math.cos
import kotlin.math.sin

fun pbrainHeaderLogoSize(widthClass: PbrainWindowWidthClass): Dp = when (widthClass) {
  PbrainWindowWidthClass.COMPACT -> 34.dp
  PbrainWindowWidthClass.MEDIUM -> 38.dp
  PbrainWindowWidthClass.EXPANDED -> 42.dp
}

fun pbrainHomeLogoSize(widthClass: PbrainWindowWidthClass): Dp = when (widthClass) {
  PbrainWindowWidthClass.COMPACT -> 44.dp
  PbrainWindowWidthClass.MEDIUM -> 48.dp
  PbrainWindowWidthClass.EXPANDED -> 52.dp
}

fun pbrainSplashLogoSize(widthClass: PbrainWindowWidthClass): Dp = when (widthClass) {
  PbrainWindowWidthClass.COMPACT -> 116.dp
  PbrainWindowWidthClass.MEDIUM -> 128.dp
  PbrainWindowWidthClass.EXPANDED -> 140.dp
}

@Composable
fun PbrainLogoMark(
  modifier: Modifier = Modifier,
  size: Dp = 44.dp,
  cornerRadius: Dp = (size * 0.25f).coerceAtLeast(6.dp),
  contentDescription: String = "PBrain App Logo"
) {
  Image(
    painter = painterResource(id = R.drawable.pbrain_app_logo),
    contentDescription = contentDescription,
    contentScale = ContentScale.Fit,
    modifier = modifier
      .size(size)
      .aspectRatio(1f)
      .clip(RoundedCornerShape(cornerRadius))
  )
}

@Composable
fun WelcomeBrainIllustration(modifier: Modifier = Modifier) {
  Box(
    modifier = modifier.size(width = 136.dp, height = 104.dp),
    contentAlignment = Alignment.BottomEnd
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      // Glowing yellow lightbulb (top-right)
      val bulbCenter = Offset(w * 0.84f, h * 0.21f)
      drawCircle(
        color = Color(0xFFFDE047).copy(alpha = 0.35f),
        radius = w * 0.13f,
        center = bulbCenter
      )
      drawCircle(
        color = Color(0xFFFACC15),
        radius = w * 0.07f,
        center = bulbCenter
      )
      drawCircle(
        color = Color(0xFF422006),
        radius = w * 0.07f,
        center = bulbCenter,
        style = Stroke(width = 1.2.dp.toPx())
      )
      // Bulb base
      drawRoundRect(
        color = Color(0xFF94A3B8),
        topLeft = Offset(bulbCenter.x - w * 0.03f, bulbCenter.y + w * 0.06f),
        size = Size(w * 0.06f, w * 0.04f),
        cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
      )
      // Light rays
      val rayAngles = listOf(-150.0, -110.0, -70.0, -30.0, 10.0)
      for (deg in rayAngles) {
        val rad = Math.toRadians(deg)
        val rStart = w * 0.095f
        val rEnd = w * 0.135f
        drawLine(
          color = Color(0xFFEAB308),
          start = Offset(
            bulbCenter.x + (cos(rad) * rStart).toFloat(),
            bulbCenter.y + (sin(rad) * rStart).toFloat()
          ),
          end = Offset(
            bulbCenter.x + (cos(rad) * rEnd).toFloat(),
            bulbCenter.y + (sin(rad) * rEnd).toFloat()
          ),
          strokeWidth = 1.4.dp.toPx(),
          cap = StrokeCap.Round
        )
      }

      // Cute pink brain body
      val brainCenterX = w * 0.58f
      val brainCenterY = h * 0.50f
      val brainPink = Color(0xFFFCA5B7)
      val brainShade = Color(0xFFF472B6)
      val outline = Color(0xFF312E4F)

      // Outer bumpy brain puffs
      val puffs = listOf(
        Offset(brainCenterX - w * 0.17f, brainCenterY - h * 0.08f) to w * 0.14f,
        Offset(brainCenterX - w * 0.09f, brainCenterY - h * 0.22f) to w * 0.15f,
        Offset(brainCenterX + w * 0.07f, brainCenterY - h * 0.23f) to w * 0.15f,
        Offset(brainCenterX + w * 0.17f, brainCenterY - h * 0.08f) to w * 0.14f,
        Offset(brainCenterX + w * 0.14f, brainCenterY + h * 0.11f) to w * 0.14f,
        Offset(brainCenterX - w * 0.13f, brainCenterY + h * 0.11f) to w * 0.14f
      )
      puffs.forEach { (center, r) ->
        drawCircle(color = outline, radius = r + 1.4.dp.toPx(), center = center)
      }
      puffs.forEach { (center, r) ->
        drawCircle(color = brainPink, radius = r, center = center)
      }
      // Inner brain fill
      drawOval(
        color = brainPink,
        topLeft = Offset(brainCenterX - w * 0.22f, brainCenterY - h * 0.26f),
        size = Size(w * 0.44f, h * 0.54f)
      )
      // Subtle brain squiggles
      drawArc(
        color = brainShade,
        startAngle = 200f,
        sweepAngle = 110f,
        useCenter = false,
        topLeft = Offset(brainCenterX - w * 0.12f, brainCenterY - h * 0.22f),
        size = Size(w * 0.14f, h * 0.12f),
        style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
      )
      drawArc(
        color = brainShade,
        startAngle = 230f,
        sweepAngle = 110f,
        useCenter = false,
        topLeft = Offset(brainCenterX + w * 0.02f, brainCenterY - h * 0.20f),
        size = Size(w * 0.12f, h * 0.12f),
        style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
      )

      // Glasses
      val eyeY = brainCenterY - h * 0.02f
      val leftEyeX = brainCenterX - w * 0.09f
      val rightEyeX = brainCenterX + w * 0.06f
      val glassRadius = w * 0.068f

      // Lenses white tint
      drawCircle(color = Color.White.copy(alpha = 0.85f), radius = glassRadius, center = Offset(leftEyeX, eyeY))
      drawCircle(color = Color.White.copy(alpha = 0.85f), radius = glassRadius, center = Offset(rightEyeX, eyeY))
      // Thick dark frames
      drawCircle(color = outline, radius = glassRadius, center = Offset(leftEyeX, eyeY), style = Stroke(width = 2.dp.toPx()))
      drawCircle(color = outline, radius = glassRadius, center = Offset(rightEyeX, eyeY), style = Stroke(width = 2.dp.toPx()))
      // Bridge
      drawLine(
        color = outline,
        start = Offset(leftEyeX + glassRadius - 1.dp.toPx(), eyeY),
        end = Offset(rightEyeX - glassRadius + 1.dp.toPx(), eyeY),
        strokeWidth = 2.dp.toPx()
      )
      // Cute eyes
      drawCircle(color = outline, radius = w * 0.020f, center = Offset(leftEyeX, eyeY))
      drawCircle(color = outline, radius = w * 0.020f, center = Offset(rightEyeX, eyeY))
      // Smile
      drawArc(
        color = outline,
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(brainCenterX - w * 0.055f, eyeY + h * 0.05f),
        size = Size(w * 0.09f, h * 0.09f),
        style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
      )

      // Little arm resting on laptop
      drawLine(
        color = brainPink,
        start = Offset(brainCenterX + w * 0.16f, brainCenterY + h * 0.18f),
        end = Offset(w * 0.45f, h * 0.84f),
        strokeWidth = 5.dp.toPx(),
        cap = StrokeCap.Round
      )
      drawLine(
        color = outline,
        start = Offset(brainCenterX + w * 0.16f, brainCenterY + h * 0.18f),
        end = Offset(w * 0.45f, h * 0.84f),
        strokeWidth = 1.4.dp.toPx(),
        cap = StrokeCap.Round
      )

      // Laptop lid (dark navy-indigo, tilted slightly)
      val laptopPath = Path().apply {
        moveTo(w * 0.08f, h * 0.56f)
        lineTo(w * 0.46f, h * 0.56f)
        lineTo(w * 0.52f, h * 0.94f)
        lineTo(w * 0.14f, h * 0.94f)
        close()
      }
      drawPath(path = laptopPath, color = Color(0xFF3B4D80))
      drawPath(path = laptopPath, color = Color(0xFF1E293B), style = Stroke(width = 1.6.dp.toPx(), join = StrokeJoin.Round))

      // Laptop base keyboard edge
      drawRoundRect(
        color = Color(0xFF64748B),
        topLeft = Offset(w * 0.13f, h * 0.92f),
        size = Size(w * 0.54f, h * 0.06f),
        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
      )
    }

    // </> label on laptop lid
    Text(
      text = "</>",
      color = Color.White,
      fontSize = 11.sp,
      fontWeight = FontWeight.Bold,
      modifier = Modifier
        .align(Alignment.BottomStart)
        .padding(start = 26.dp, bottom = 20.dp)
    )
  }
}

@Composable
fun LanguageEmblem(
  topicId: String,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier.size(48.dp),
    contentAlignment = Alignment.Center
  ) {
    when (topicId) {
      "lang_c" -> {
        Canvas(modifier = Modifier.size(42.dp)) {
          val path = hexagonPath(size.width, size.height)
          drawPath(
            path = path,
            brush = Brush.linearGradient(listOf(Color(0xFF4F8EF7), Color(0xFF1D4ED8)))
          )
        }
        Text(
          text = "C",
          color = Color.White,
          fontSize = 20.sp,
          fontWeight = FontWeight.ExtraBold
        )
      }
      "lang_cpp" -> {
        Canvas(modifier = Modifier.size(42.dp)) {
          val path = hexagonPath(size.width, size.height)
          drawPath(
            path = path,
            brush = Brush.linearGradient(listOf(Color(0xFF3B82F6), Color(0xFF1E40AF)))
          )
        }
        Text(
          text = "C++",
          color = Color.White,
          fontSize = 13.sp,
          fontWeight = FontWeight.ExtraBold
        )
      }
      "lang_python" -> {
        Canvas(modifier = Modifier.size(42.dp)) {
          val w = size.width
          val h = size.height
          // Blue top snake
          drawRoundRect(
            color = Color(0xFF3776AB),
            topLeft = Offset(w * 0.18f, h * 0.12f),
            size = Size(w * 0.48f, h * 0.36f),
            cornerRadius = CornerRadius(14f, 14f)
          )
          drawRoundRect(
            color = Color(0xFF3776AB),
            topLeft = Offset(w * 0.12f, h * 0.32f),
            size = Size(w * 0.34f, h * 0.30f),
            cornerRadius = CornerRadius(12f, 12f)
          )
          // Yellow bottom snake
          drawRoundRect(
            color = Color(0xFFFFD43B),
            topLeft = Offset(w * 0.34f, h * 0.52f),
            size = Size(w * 0.48f, h * 0.36f),
            cornerRadius = CornerRadius(14f, 14f)
          )
          drawRoundRect(
            color = Color(0xFFFFD43B),
            topLeft = Offset(w * 0.54f, h * 0.36f),
            size = Size(w * 0.34f, h * 0.30f),
            cornerRadius = CornerRadius(12f, 12f)
          )
          // Eyes
          drawCircle(color = Color.White, radius = w * 0.045f, center = Offset(w * 0.32f, h * 0.24f))
          drawCircle(color = Color.White, radius = w * 0.045f, center = Offset(w * 0.68f, h * 0.76f))
        }
      }
      "lang_java" -> {
        Canvas(modifier = Modifier.size(42.dp)) {
          val w = size.width
          val h = size.height
          // Orange steam wisps
          drawArc(
            color = Color(0xFFEA580C),
            startAngle = 140f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(w * 0.36f, h * 0.08f),
            size = Size(w * 0.22f, h * 0.24f),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
          )
          drawArc(
            color = Color(0xFFEA580C),
            startAngle = 310f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(w * 0.46f, h * 0.14f),
            size = Size(w * 0.20f, h * 0.24f),
            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
          )
          // Blue coffee cup body
          drawRoundRect(
            color = Color(0xFF2563EB),
            topLeft = Offset(w * 0.24f, h * 0.42f),
            size = Size(w * 0.46f, h * 0.34f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
          )
          // Cup handle
          drawArc(
            color = Color(0xFF2563EB),
            startAngle = -90f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.64f, h * 0.47f),
            size = Size(w * 0.18f, h * 0.20f),
            style = Stroke(width = 1.8.dp.toPx())
          )
          // Saucer
          drawOval(
            color = Color(0xFF1D4ED8),
            topLeft = Offset(w * 0.16f, h * 0.78f),
            size = Size(w * 0.66f, h * 0.12f)
          )
        }
      }
      "lang_html_css" -> {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "HTML",
            fontSize = 7.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF334155)
          )
          Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Box(
              modifier = Modifier
                .size(width = 18.dp, height = 22.dp)
                .clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp, bottomStart = 6.dp, bottomEnd = 6.dp))
                .background(Color(0xFFE34F26)),
              contentAlignment = Alignment.Center
            ) {
              Text("5", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            }
            Box(
              modifier = Modifier
                .size(width = 18.dp, height = 22.dp)
                .clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp, bottomStart = 6.dp, bottomEnd = 6.dp))
                .background(Color(0xFF1572B6)),
              contentAlignment = Alignment.Center
            ) {
              Text("3", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            }
          }
        }
      }
      "cyber_security" -> {
        Canvas(modifier = Modifier.size(42.dp)) {
          val w = size.width
          val h = size.height
          val shieldPath = Path().apply {
            moveTo(w * 0.5f, h * 0.08f)
            lineTo(w * 0.86f, h * 0.22f)
            lineTo(w * 0.82f, h * 0.58f)
            lineTo(w * 0.5f, h * 0.92f)
            lineTo(w * 0.18f, h * 0.58f)
            lineTo(w * 0.14f, h * 0.22f)
            close()
          }
          drawPath(
            path = shieldPath,
            brush = Brush.linearGradient(listOf(Color(0xFF0F766E), Color(0xFF2563EB)))
          )
          // Inner lock keyhole mark
          drawCircle(
            color = Color.White,
            radius = w * 0.10f,
            center = Offset(w * 0.5f, h * 0.44f)
          )
          drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.44f, h * 0.48f),
            size = Size(w * 0.12f, h * 0.20f),
            cornerRadius = CornerRadius(4f, 4f)
          )
        }
      }
      "lang_html_only" -> {
        Box(
          modifier = Modifier
            .size(width = 30.dp, height = 34.dp)
            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 11.dp, bottomEnd = 11.dp))
            .background(Color(0xFFE34F26)),
          contentAlignment = Alignment.Center
        ) {
          Text("5", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        }
      }
      "lang_css_only" -> {
        Box(
          modifier = Modifier
            .size(width = 30.dp, height = 34.dp)
            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 11.dp, bottomEnd = 11.dp))
            .background(Color(0xFF1572B6)),
          contentAlignment = Alignment.Center
        ) {
          Text("3", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        }
      }
      "r_programming" -> {
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF1D4ED8)))),
          contentAlignment = Alignment.Center
        ) {
          Text("R", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        }
      }
      else -> {
        Box(
          modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color(0xFFE0E7FF)),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = "</>",
            color = Color(0xFF4338CA),
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
          )
        }
      }
    }
  }
}

private fun hexagonPath(w: Float, h: Float): Path {
  val cx = w / 2f
  val cy = h / 2f
  val r = minOf(w, h) * 0.46f
  return Path().apply {
    for (i in 0 until 6) {
      val angle = Math.toRadians((60 * i - 30).toDouble())
      val x = cx + (r * cos(angle)).toFloat()
      val y = cy + (r * sin(angle)).toFloat()
      if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
  }
}
