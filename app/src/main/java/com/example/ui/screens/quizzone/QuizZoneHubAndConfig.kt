package com.example.ui.screens.quizzone

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.quizzone.QuizZoneBrowseCategory
import com.example.ui.theme.isPbrainDarkTheme
import com.example.ui.viewmodel.QuizZoneUiState

internal object QuizZonePalette {
  val Background: Color
    @Composable get() = if (isPbrainDarkTheme()) Color(0xFF0B0F19) else Color(0xFFF4F7FB)
  val CardSurface: Color
    @Composable get() = if (isPbrainDarkTheme()) Color(0xFF111827) else Color(0xFFFFFFFF)
  val SoftSurface: Color
    @Composable get() = if (isPbrainDarkTheme()) Color(0xFF1E293B) else Color(0xFFF1F5F9)
  val Border: Color
    @Composable get() = if (isPbrainDarkTheme()) Color(0xFF334155) else Color(0xFFE2E8F0)
  val Blue: Color
    @Composable get() = if (isPbrainDarkTheme()) Color(0xFF60A5FA) else Color(0xFF2563EB)
  val BlueSoft: Color
    @Composable get() = if (isPbrainDarkTheme()) Color(0x332563EB) else Color(0xFFEFF6FF)
  val Purple: Color
    @Composable get() = if (isPbrainDarkTheme()) Color(0xFFA78BFA) else Color(0xFF7C3AED)
  val PurpleSoft: Color
    @Composable get() = if (isPbrainDarkTheme()) Color(0x387C3AED) else Color(0xFFF3E8FF)
  val Indigo: Color
    @Composable get() = if (isPbrainDarkTheme()) Color(0xFF818CF8) else Color(0xFF4F46E5)
  val TextPrimary: Color
    @Composable get() = if (isPbrainDarkTheme()) Color(0xFFF8FAFC) else Color(0xFF0F172A)
  val TextSecondary: Color
    @Composable get() = if (isPbrainDarkTheme()) Color(0xFFCBD5E1) else Color(0xFF475569)
  val Emerald: Color
    @Composable get() = if (isPbrainDarkTheme()) Color(0xFF34D399) else Color(0xFF059669)
  val EmeraldSoft: Color
    @Composable get() = if (isPbrainDarkTheme()) Color(0x33059669) else Color(0xFFECFDF5)
  val Amber: Color
    @Composable get() = if (isPbrainDarkTheme()) Color(0xFFFBBF24) else Color(0xFFD97706)
  val AmberSoft: Color
    @Composable get() = if (isPbrainDarkTheme()) Color(0x38D97706) else Color(0xFFFFFBEB)
  val Rose: Color
    @Composable get() = if (isPbrainDarkTheme()) Color(0xFFFB7185) else Color(0xFFE11D48)
  val RoseSoft: Color
    @Composable get() = if (isPbrainDarkTheme()) Color(0x33E11D48) else Color(0xFFFFF1F2)
}

private fun categoryIcon(category: QuizZoneBrowseCategory): ImageVector = when (category) {
  QuizZoneBrowseCategory.ALL_QUESTIONS -> Icons.Default.Layers
  QuizZoneBrowseCategory.PROGRAMMING_BASICS -> Icons.Default.Code
  QuizZoneBrowseCategory.OOP_CONCEPTS -> Icons.Default.AccountTree
  QuizZoneBrowseCategory.DATA_STRUCTURES -> Icons.Default.Hub
  QuizZoneBrowseCategory.ALGORITHMS -> Icons.Default.Functions
  QuizZoneBrowseCategory.DBMS -> Icons.Default.Storage
  QuizZoneBrowseCategory.OPERATING_SYSTEMS -> Icons.Default.Memory
  QuizZoneBrowseCategory.COMPUTER_NETWORKS -> Icons.Default.Lan
  QuizZoneBrowseCategory.CYBER_SECURITY -> Icons.Default.Security
  QuizZoneBrowseCategory.R_PROGRAMMING -> Icons.Default.Analytics
  QuizZoneBrowseCategory.WEB_DEVELOPMENT -> Icons.Default.Language
  QuizZoneBrowseCategory.DATA_SCIENCE -> Icons.Default.Insights
  QuizZoneBrowseCategory.MACHINE_LEARNING -> Icons.Default.AutoAwesome
}

@Composable
private fun categoryAccent(category: QuizZoneBrowseCategory): Color = when (category) {
  QuizZoneBrowseCategory.ALL_QUESTIONS -> QuizZonePalette.Blue
  QuizZoneBrowseCategory.PROGRAMMING_BASICS -> QuizZonePalette.Blue
  QuizZoneBrowseCategory.OOP_CONCEPTS -> QuizZonePalette.Purple
  QuizZoneBrowseCategory.DATA_STRUCTURES -> QuizZonePalette.Indigo
  QuizZoneBrowseCategory.ALGORITHMS -> QuizZonePalette.Emerald
  QuizZoneBrowseCategory.DBMS -> QuizZonePalette.Amber
  QuizZoneBrowseCategory.OPERATING_SYSTEMS -> QuizZonePalette.Blue
  QuizZoneBrowseCategory.COMPUTER_NETWORKS -> QuizZonePalette.Indigo
  QuizZoneBrowseCategory.CYBER_SECURITY -> QuizZonePalette.Rose
  QuizZoneBrowseCategory.R_PROGRAMMING -> QuizZonePalette.Purple
  QuizZoneBrowseCategory.WEB_DEVELOPMENT -> QuizZonePalette.Emerald
  QuizZoneBrowseCategory.DATA_SCIENCE -> QuizZonePalette.Amber
  QuizZoneBrowseCategory.MACHINE_LEARNING -> QuizZonePalette.Purple
}

@Composable
internal fun QuizZoneCategorySelectionContent(
  uiState: QuizZoneUiState,
  onSelectCategory: (QuizZoneBrowseCategory) -> Unit,
  modifier: Modifier = Modifier
) {
  val totalQuestions = uiState.browseCategoryStats[QuizZoneBrowseCategory.ALL_QUESTIONS]?.totalQuestions
    ?: uiState.totalBankQuestionsCount
  val categories = QuizZoneBrowseCategory.SUBJECT_CATEGORIES

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(QuizZonePalette.Background)
  ) {
    val columns = if (maxWidth >= 520.dp) 2 else 1
    val rows = categories.chunked(columns)

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .testTag("quiz_zone_categories_list"),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      item(key = "header_text") {
        Text(
          text = "Select a Category",
          fontSize = 20.sp,
          fontWeight = FontWeight.ExtraBold,
          color = QuizZonePalette.TextPrimary,
          modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
        )
      }

      item(key = "all_questions_card") {
        val allAccent = categoryAccent(QuizZoneBrowseCategory.ALL_QUESTIONS)
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 68.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onSelectCategory(QuizZoneBrowseCategory.ALL_QUESTIONS) }
            .testTag("quiz_zone_category_card_all"),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = QuizZonePalette.CardSurface),
          border = BorderStroke(1.5.dp, allAccent.copy(alpha = 0.45f)),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
          ) {
            Box(
              modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(allAccent.copy(alpha = 0.14f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.Layers,
                contentDescription = null,
                tint = allAccent,
                modifier = Modifier.size(22.dp)
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = QuizZoneBrowseCategory.ALL_QUESTIONS.displayName,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = QuizZonePalette.TextPrimary
              )
              Text(
                text = "$totalQuestions Questions",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = allAccent
              )
            }
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = "Start All Questions",
              tint = allAccent
            )
          }
        }
      }

      items(
        items = rows,
        key = { row -> row.joinToString("_") { it.id } }
      ) { rowCategories ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          rowCategories.forEach { category ->
            val count = uiState.browseCategoryStats[category]?.totalQuestions ?: 0
            SimpleCategoryCard(
              category = category,
              questionCount = count,
              onClick = { onSelectCategory(category) },
              modifier = Modifier.weight(1f)
            )
          }
          repeat(columns - rowCategories.size) {
            Spacer(modifier = Modifier.weight(1f))
          }
        }
      }
    }
  }
}

@Composable
private fun SimpleCategoryCard(
  category: QuizZoneBrowseCategory,
  questionCount: Int,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val accent = categoryAccent(category)
  Card(
    modifier = modifier
      .defaultMinSize(minHeight = 76.dp)
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .testTag("quiz_zone_category_card_${category.id}"),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = QuizZonePalette.CardSurface),
    border = BorderStroke(1.dp, QuizZonePalette.Border),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Box(
        modifier = Modifier
          .size(42.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(accent.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = categoryIcon(category),
          contentDescription = null,
          tint = accent,
          modifier = Modifier.size(21.dp)
        )
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = category.displayName,
          fontSize = 14.5.sp,
          fontWeight = FontWeight.Bold,
          color = QuizZonePalette.TextPrimary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = "$questionCount Questions",
          fontSize = 12.sp,
          fontWeight = FontWeight.Medium,
          color = QuizZonePalette.TextSecondary
        )
      }
      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = "Start ${category.displayName}",
        tint = accent,
        modifier = Modifier.size(18.dp)
      )
    }
  }
}

@Composable
internal fun MiniStatPill(
  label: String,
  value: String,
  bg: Color,
  fg: Color,
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(12.dp),
    color = bg
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(value, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = fg)
      Text(label, fontSize = 10.5.sp, fontWeight = FontWeight.Medium, color = QuizZonePalette.TextSecondary, maxLines = 1)
    }
  }
}

internal fun formatSeconds(totalSeconds: Int): String {
  val safe = totalSeconds.coerceAtLeast(0)
  val mins = safe / 60
  val secs = safe % 60
  return "%02d:%02d".format(mins, secs)
}
