package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.PbrainLogoMark
import com.example.ui.components.classifyWindowWidth
import com.example.ui.components.pbrainSplashLogoSize
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun StartingScreen(
  onFinished: () -> Unit,
  modifier: Modifier = Modifier
) {
  val logoScale = remember { Animatable(0.75f) }
  val contentAlpha = remember { Animatable(0f) }

  LaunchedEffect(Unit) {
    launch {
      logoScale.animateTo(
        targetValue = 1f,
        animationSpec = spring(
          dampingRatio = Spring.DampingRatioMediumBouncy,
          stiffness = Spring.StiffnessLow
        )
      )
    }
    launch {
      contentAlpha.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing)
      )
    }
    delay(1500)
    onFinished()
  }

  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val bgColors = if (isDark) {
    listOf(Color(0xFF0B0F19), Color(0xFF111827), Color(0xFF1E293B))
  } else {
    listOf(Color(0xFFFFFBF7), Color(0xFFF6F8FC), Color(0xFFEAF2FE))
  }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(colors = bgColors))
      .statusBarsPadding()
      .navigationBarsPadding()
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null
      ) { onFinished() }
      .testTag("starting_screen")
  ) {
    val widthClass = classifyWindowWidth(maxWidth)
    val splashLogoSize = pbrainSplashLogoSize(widthClass)
    val splashRadius = splashLogoSize * 0.24f

    Box(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .heightIn(min = maxHeight),
      contentAlignment = Alignment.Center
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
          .widthIn(max = 520.dp)
          .padding(horizontal = 32.dp, vertical = 72.dp)
          .alpha(contentAlpha.value)
      ) {
        Surface(
          modifier = Modifier
            .size(splashLogoSize)
            .scale(logoScale.value),
          shape = RoundedCornerShape(splashRadius),
          shadowElevation = 8.dp,
          color = Color.Transparent
        ) {
          PbrainLogoMark(
            size = splashLogoSize,
            cornerRadius = splashRadius,
            contentDescription = "PBrain Logo",
            modifier = Modifier.testTag("starting_screen_logo")
          )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
          text = "Pbrain",
          fontSize = 34.sp,
          fontWeight = FontWeight.ExtraBold,
          color = MaterialTheme.colorScheme.onBackground,
          letterSpacing = (-0.5).sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text = "Learn • Practice • Build Your Logic",
          fontSize = 13.5.sp,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }

      Column(
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .padding(bottom = 36.dp)
          .alpha(contentAlpha.value),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        LinearProgressIndicator(
          modifier = Modifier
            .width(120.dp)
            .height(4.dp)
            .clip(RoundedCornerShape(2.dp)),
          color = MaterialTheme.colorScheme.primary,
          trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = "Starting your workspace...",
          fontSize = 11.5.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}
