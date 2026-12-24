package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class CourseHeroMetric(
  val label: String
)

data class CourseWorkspaceFeature(
  val title: String,
  val subtitle: String,
  val icon: ImageVector,
  val accent: Color,
  val testTag: String,
  val badge: String? = null,
  val onClick: () -> Unit
)

val UniversalCourseHeroPrimary = Color(0xFF1E3A8A)
val UniversalCourseHeroSecondary = Color(0xFF1D4ED8)
val UniversalCourseHeroAccent = Color(0xFF60A5FA)
val UniversalCourseCtaContainer = Color(0xFFF59E0B)
val UniversalCourseCtaContent = Color(0xFF0F172A)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CourseDashboardHeroCard(
  kicker: String,
  title: String,
  description: String,
  ctaLabel: String,
  ctaTestTag: String,
  onCtaClick: () -> Unit,
  modifier: Modifier = Modifier,
  primaryColor: Color = UniversalCourseHeroPrimary,
  secondaryColor: Color = UniversalCourseHeroSecondary,
  accentColor: Color = UniversalCourseHeroAccent,
  badgeText: String? = null,
  metrics: List<CourseHeroMetric> = emptyList(),
  ctaContainerColor: Color = UniversalCourseCtaContainer,
  ctaContentColor: Color = UniversalCourseCtaContent,
  secondaryCtaLabel: String? = null,
  secondaryCtaIcon: ImageVector? = null,
  secondaryCtaTestTag: String? = null,
  onSecondaryCtaClick: (() -> Unit)? = null,
  extraInfoContent: (@Composable () -> Unit)? = null
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    shadowElevation = 6.dp,
    modifier = modifier.fillMaxWidth()
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          Brush.linearGradient(
            colors = listOf(primaryColor, secondaryColor)
          )
        )
        .drawBehind {
          // Layered geometric depth rings + soft highlight glow
          drawCircle(
            color = accentColor.copy(alpha = 0.24f),
            radius = size.maxDimension * 0.42f,
            center = Offset(size.width * 0.92f, size.height * 0.14f)
          )
          drawCircle(
            color = Color.White.copy(alpha = 0.08f),
            radius = size.maxDimension * 0.28f,
            center = Offset(size.width * 0.96f, size.height * 0.88f),
            style = Stroke(width = 2.dp.toPx())
          )
          drawCircle(
            color = Color.White.copy(alpha = 0.06f),
            radius = size.maxDimension * 0.22f,
            center = Offset(size.width * 0.08f, size.height * 0.95f)
          )
        }
        .padding(20.dp)
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = Color.White.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
          ) {
            Text(
              text = kicker,
              fontSize = 10.sp,
              fontWeight = FontWeight.ExtraBold,
              letterSpacing = 0.6.sp,
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
          }
          if (!badgeText.isNullOrBlank()) {
            Box(
              modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.18f)),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = badgeText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
              )
            }
          }
        }

        Text(
          text = title,
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.ExtraBold,
          color = Color.White,
          lineHeight = 28.sp
        )

        Text(
          text = description,
          fontSize = 13.sp,
          lineHeight = 19.sp,
          color = Color.White.copy(alpha = 0.9f)
        )

        if (metrics.isNotEmpty()) {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            metrics.forEach { metric ->
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.Black.copy(alpha = 0.2f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
              ) {
                Text(
                  text = metric.label,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = Color.White.copy(alpha = 0.95f),
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
              }
            }
          }
        }

        extraInfoContent?.invoke()

        Spacer(modifier = Modifier.height(2.dp))

        Button(
          onClick = onCtaClick,
          colors = ButtonDefaults.buttonColors(
            containerColor = ctaContainerColor,
            contentColor = ctaContentColor
          ),
          shape = RoundedCornerShape(12.dp),
          elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
          modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .testTag(ctaTestTag)
        ) {
          Icon(
            imageVector = Icons.Default.PlayArrow,
            contentDescription = "Continue learning",
            tint = ctaContentColor,
            modifier = Modifier.size(19.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = ctaLabel,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            color = ctaContentColor
          )
        }

        if (!secondaryCtaLabel.isNullOrBlank() && onSecondaryCtaClick != null) {
          OutlinedButton(
            onClick = onSecondaryCtaClick,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.42f)),
            colors = ButtonDefaults.outlinedButtonColors(
              containerColor = Color.White.copy(alpha = 0.1f),
              contentColor = Color.White
            ),
            modifier = Modifier
              .fillMaxWidth()
              .defaultMinSize(minHeight = 48.dp)
              .let { base ->
                if (!secondaryCtaTestTag.isNullOrBlank()) base.testTag(secondaryCtaTestTag) else base
              }
          ) {
            if (secondaryCtaIcon != null) {
              Icon(
                imageVector = secondaryCtaIcon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
              text = secondaryCtaLabel,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              fontSize = 12.5.sp,
              fontWeight = FontWeight.Bold,
              color = Color.White
            )
          }
        }
      }
    }
  }
}

@Composable
fun CourseDashboardProgressCard(
  title: String,
  completionPercent: Int,
  summaryText: String,
  accentColor: Color,
  testTag: String,
  modifier: Modifier = Modifier
) {
  val clamped = completionPercent.coerceIn(0, 100)
  Surface(
    color = Color.White,
    shadowElevation = 1.dp,
    modifier = modifier
      .fillMaxWidth()
      .testTag(testTag)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "$title: $clamped% Complete",
          fontSize = 12.5.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF0F172A),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = accentColor.copy(alpha = 0.12f)
        ) {
          Text(
            text = "$clamped%",
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
          )
        }
      }
      LinearProgressIndicator(
        progress = { clamped / 100f },
        modifier = Modifier
          .fillMaxWidth()
          .height(7.dp)
          .clip(RoundedCornerShape(999.dp)),
        color = accentColor,
        trackColor = Color(0xFFE2E8F0)
      )
      Text(
        text = summaryText,
        fontSize = 11.sp,
        color = Color(0xFF64748B),
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
fun CourseWorkspaceSectionHeader(
  title: String,
  subtitle: String? = null,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.ExtraBold,
        color = Color(0xFF0F172A)
      )
      if (!subtitle.isNullOrBlank()) {
        Text(
          text = subtitle,
          fontSize = 12.sp,
          color = Color(0xFF64748B)
        )
      }
    }
  }
}

@Composable
fun CourseWorkspaceGrid(
  features: List<CourseWorkspaceFeature>,
  modifier: Modifier = Modifier,
  wideTrailingFeature: CourseWorkspaceFeature? = null
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
      val columns = if (maxWidth >= 720.dp) 3 else 2
      val rows = features.chunked(columns)
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { rowItems ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            rowItems.forEach { feature ->
              CourseWorkspaceFeatureCard(
                feature = feature,
                modifier = Modifier.weight(1f)
              )
            }
            repeat(columns - rowItems.size) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      }
    }
    if (wideTrailingFeature != null) {
      CourseWorkspaceFeatureCard(
        feature = wideTrailingFeature,
        modifier = Modifier.fillMaxWidth()
      )
    }
  }
}

@Composable
fun CourseWorkspaceFeatureCard(
  feature: CourseWorkspaceFeature,
  modifier: Modifier = Modifier
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = Color.White,
    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
    shadowElevation = 1.dp,
    modifier = modifier
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = feature.onClick)
      .defaultMinSize(minHeight = 76.dp)
      .testTag(feature.testTag)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(feature.accent.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = feature.icon,
          contentDescription = feature.title,
          tint = feature.accent,
          modifier = Modifier.size(20.dp)
        )
      }
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp)
      ) {
        Text(
          text = feature.title,
          fontSize = 12.8.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF0F172A),
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          lineHeight = 16.sp
        )
        Text(
          text = feature.subtitle,
          fontSize = 11.sp,
          color = Color(0xFF64748B),
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          lineHeight = 14.sp
        )
      }
      if (!feature.badge.isNullOrBlank()) {
        Surface(
          shape = CircleShape,
          color = feature.accent.copy(alpha = 0.1f)
        ) {
          Text(
            text = feature.badge,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = feature.accent,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
          )
        }
      } else {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
          contentDescription = null,
          tint = Color(0xFF94A3B8),
          modifier = Modifier.size(18.dp)
        )
      }
    }
  }
}
