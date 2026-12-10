package com.example.ui.screens.dsa

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DsaTopicId

@Composable
fun DsaVisualTopicCard(
  topicId: DsaTopicId,
  isCompleted: Boolean,
  onExploreClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  var isHovered by remember { mutableStateOf(false) }
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val targetScale = when {
    isPressed -> 0.97f
    isHovered -> 1.02f
    else -> 1f
  }
  val scale by animateFloatAsState(
    targetValue = targetScale,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "dsa_card_scale"
  )

  Card(
    modifier = modifier
      .fillMaxWidth()
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .pointerInput(Unit) {
        awaitPointerEventScope {
          while (true) {
            val event = awaitPointerEvent()
            when (event.type) {
              PointerEventType.Enter -> isHovered = true
              PointerEventType.Exit -> isHovered = false
              else -> Unit
            }
          }
        }
      }
      .clip(RoundedCornerShape(18.dp))
      .clickable(
        interactionSource = interactionSource,
        indication = androidx.compose.material3.ripple(),
        onClick = onExploreClick
      )
      .testTag("dsa_topic_card_${topicId.id}"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(
      width = if (isHovered) 1.5.dp else 1.dp,
      color = if (isHovered) topicId.accentColor else Color(0xFFE2E8F0)
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = if (isHovered) 4.dp else 1.5.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        DsaTopicIllustration(
          topicId = topicId,
          modifier = Modifier.size(64.dp)
        )
        Column(
          horizontalAlignment = Alignment.End,
          verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = topicId.accentColor.copy(alpha = 0.12f)
          ) {
            Text(
              text = topicId.categoryHint,
              fontSize = 10.5.sp,
              fontWeight = FontWeight.Bold,
              color = topicId.accentColor,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
          }
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFFF1F5F9)
          ) {
            Text(
              text = topicId.difficulty,
              fontSize = 10.5.sp,
              fontWeight = FontWeight.SemiBold,
              color = Color(0xFF475569),
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
          }
          if (isCompleted) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
              Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Explored",
                tint = Color(0xFF059669),
                modifier = Modifier.size(14.dp)
              )
              Text(
                text = "Explored",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF059669)
              )
            }
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = topicId.title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.ExtraBold,
          color = Color(0xFF0F172A),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = topicId.shortDescription,
          fontSize = 12.5.sp,
          lineHeight = 17.sp,
          color = Color(0xFF475569),
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )
      }

      Button(
        onClick = onExploreClick,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(containerColor = topicId.accentColor),
        modifier = Modifier
          .fillMaxWidth()
          .defaultMinSize(minHeight = 48.dp)
          .testTag("dsa_explore_btn_${topicId.id}")
      ) {
        Text(
          text = "Explore Topic",
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.width(6.dp))
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowForward,
          contentDescription = null,
          modifier = Modifier.size(16.dp)
        )
      }
    }
  }
}

@Composable
fun DsaTopicIllustration(
  topicId: DsaTopicId,
  modifier: Modifier = Modifier
) {
  val accent = topicId.accentColor
  val softBg = accent.copy(alpha = 0.11f)

  Box(
    modifier = modifier
      .clip(RoundedCornerShape(14.dp))
      .background(softBg),
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
      val w = size.width
      val h = size.height
      val stroke = Stroke(width = 3f, cap = StrokeCap.Round)

      when (topicId) {
        DsaTopicId.ARRAYS -> {
          val boxW = w / 4.5f
          repeat(4) { i ->
            val x = i * (boxW + 2.5f)
            val fill = if (i == 2) accent else accent.copy(alpha = 0.25f)
            drawRoundRect(
              color = fill,
              topLeft = Offset(x, h * 0.30f),
              size = Size(boxW, h * 0.42f),
              cornerRadius = CornerRadius(4f, 4f)
            )
          }
        }
        DsaTopicId.STRINGS -> {
          val boxW = w / 3.6f
          repeat(3) { i ->
            drawRoundRect(
              color = accent.copy(alpha = 0.25f),
              topLeft = Offset(i * (boxW + 3f), h * 0.34f),
              size = Size(boxW, h * 0.34f),
              cornerRadius = CornerRadius(4f, 4f)
            )
          }
          drawLine(accent, Offset(w * 0.18f, h * 0.20f), Offset(w * 0.82f, h * 0.20f), strokeWidth = 3f)
          drawLine(accent, Offset(w * 0.72f, h * 0.12f), Offset(w * 0.82f, h * 0.20f), strokeWidth = 3f)
        }
        DsaTopicId.LINKED_LISTS -> {
          val centers = listOf(0.18f, 0.50f, 0.82f)
          centers.forEachIndexed { idx, cx ->
            drawRoundRect(
              color = if (idx == 1) accent else accent.copy(alpha = 0.35f),
              topLeft = Offset(w * cx - 8f, h * 0.36f),
              size = Size(16f, h * 0.28f),
              cornerRadius = CornerRadius(4f, 4f)
            )
            if (idx < centers.lastIndex) {
              drawLine(accent, Offset(w * cx + 8f, h * 0.50f), Offset(w * centers[idx + 1] - 8f, h * 0.50f), strokeWidth = 3f)
            }
          }
        }
        DsaTopicId.STACK -> {
          drawLine(accent, Offset(w * 0.22f, h * 0.15f), Offset(w * 0.22f, h * 0.85f), strokeWidth = 3.5f)
          drawLine(accent, Offset(w * 0.78f, h * 0.15f), Offset(w * 0.78f, h * 0.85f), strokeWidth = 3.5f)
          drawLine(accent, Offset(w * 0.22f, h * 0.85f), Offset(w * 0.78f, h * 0.85f), strokeWidth = 3.5f)
          repeat(3) { i ->
            drawRoundRect(
              color = if (i == 0) accent else accent.copy(alpha = 0.35f),
              topLeft = Offset(w * 0.28f, h * (0.24f + i * 0.20f)),
              size = Size(w * 0.44f, h * 0.14f),
              cornerRadius = CornerRadius(4f, 4f)
            )
          }
        }
        DsaTopicId.QUEUE -> {
          drawLine(accent, Offset(w * 0.12f, h * 0.28f), Offset(w * 0.88f, h * 0.28f), strokeWidth = 3f)
          drawLine(accent, Offset(w * 0.12f, h * 0.72f), Offset(w * 0.88f, h * 0.72f), strokeWidth = 3f)
          repeat(3) { i ->
            drawRoundRect(
              color = if (i == 0) accent else accent.copy(alpha = 0.35f),
              topLeft = Offset(w * (0.18f + i * 0.24f), h * 0.36f),
              size = Size(w * 0.18f, h * 0.28f),
              cornerRadius = CornerRadius(4f, 4f)
            )
          }
        }
        DsaTopicId.TREES, DsaTopicId.BINARY_SEARCH_TREES -> {
          val r = Offset(w * 0.50f, h * 0.22f)
          val l = Offset(w * 0.24f, h * 0.74f)
          val rt = Offset(w * 0.76f, h * 0.74f)
          drawLine(accent, r, l, strokeWidth = 3f)
          drawLine(accent, r, rt, strokeWidth = 3f)
          drawCircle(accent, radius = 8f, center = r)
          drawCircle(if (topicId == DsaTopicId.BINARY_SEARCH_TREES) accent else accent.copy(alpha = 0.45f), radius = 7f, center = l)
          drawCircle(accent.copy(alpha = 0.45f), radius = 7f, center = rt)
        }
        DsaTopicId.GRAPHS -> {
          val a = Offset(w * 0.22f, h * 0.28f)
          val b = Offset(w * 0.78f, h * 0.25f)
          val c = Offset(w * 0.30f, h * 0.78f)
          val d = Offset(w * 0.75f, h * 0.75f)
          drawLine(accent, a, b, 2.5f)
          drawLine(accent, a, c, 2.5f)
          drawLine(accent, b, d, 2.5f)
          drawLine(accent, c, d, 2.5f)
          drawLine(accent, a, d, 2.5f)
          listOf(a, b, c, d).forEach { drawCircle(accent, 6.5f, it) }
        }
        DsaTopicId.HASH_TABLES -> {
          repeat(3) { row ->
            val y = h * (0.16f + row * 0.28f)
            drawRoundRect(accent, Offset(w * 0.12f, y), Size(w * 0.26f, h * 0.18f), CornerRadius(3f, 3f))
            drawLine(accent, Offset(w * 0.38f, y + h * 0.09f), Offset(w * 0.58f, y + h * 0.09f), 2.5f)
            drawRoundRect(accent.copy(alpha = 0.38f), Offset(w * 0.58f, y), Size(w * 0.30f, h * 0.18f), CornerRadius(3f, 3f))
          }
        }
        DsaTopicId.SEARCHING_ALGORITHMS -> {
          drawCircle(accent, radius = w * 0.24f, center = Offset(w * 0.44f, h * 0.44f), style = stroke)
          drawLine(accent, Offset(w * 0.60f, h * 0.60f), Offset(w * 0.84f, h * 0.84f), strokeWidth = 5f, cap = StrokeCap.Round)
        }
        DsaTopicId.SORTING_ALGORITHMS -> {
          val heights = listOf(0.28f, 0.52f, 0.72f, 0.90f)
          val barW = w / 5.2f
          heights.forEachIndexed { idx, hf ->
            val barH = h * hf
            drawRoundRect(
              color = if (idx == 3) accent else accent.copy(alpha = 0.40f + idx * 0.15f),
              topLeft = Offset(w * 0.08f + idx * (barW + 3f), h * 0.92f - barH),
              size = Size(barW, barH),
              cornerRadius = CornerRadius(3f, 3f)
            )
          }
        }
        DsaTopicId.RECURSION -> {
          drawArc(accent, startAngle = 30f, sweepAngle = 290f, useCenter = false, topLeft = Offset(w * 0.16f, h * 0.16f), size = Size(w * 0.68f, h * 0.68f), style = stroke)
          drawArc(accent.copy(alpha = 0.55f), startAngle = 60f, sweepAngle = 250f, useCenter = false, topLeft = Offset(w * 0.32f, h * 0.32f), size = Size(w * 0.36f, h * 0.36f), style = stroke)
        }
        DsaTopicId.DYNAMIC_PROGRAMMING -> {
          val cell = w * 0.26f
          for (r in 0..2) {
            for (c in 0..2) {
              drawRoundRect(
                color = if (r == 2 && c == 2) accent else accent.copy(alpha = 0.22f + (r + c) * 0.10f),
                topLeft = Offset(w * 0.10f + c * (cell + 2f), h * 0.10f + r * (cell + 2f)),
                size = Size(cell, cell),
                cornerRadius = CornerRadius(3f, 3f)
              )
            }
          }
        }
        DsaTopicId.TIME_COMPLEXITY -> {
          val path = Path().apply {
            moveTo(w * 0.12f, h * 0.85f)
            quadraticTo(w * 0.58f, h * 0.78f, w * 0.88f, h * 0.14f)
          }
          drawLine(accent.copy(alpha = 0.4f), Offset(w * 0.12f, h * 0.85f), Offset(w * 0.88f, h * 0.85f), 2.5f)
          drawLine(accent.copy(alpha = 0.4f), Offset(w * 0.12f, h * 0.85f), Offset(w * 0.12f, h * 0.14f), 2.5f)
          drawPath(path, color = accent, style = stroke)
        }
        DsaTopicId.SPACE_COMPLEXITY -> {
          repeat(3) { i ->
            drawRoundRect(
              color = if (i == 0) accent else accent.copy(alpha = 0.35f),
              topLeft = Offset(w * 0.14f, h * (0.18f + i * 0.24f)),
              size = Size(w * 0.72f, h * 0.18f),
              cornerRadius = CornerRadius(5f, 5f)
            )
          }
        }
      }
    }
  }
}
