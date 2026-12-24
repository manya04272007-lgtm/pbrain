package com.example.ui.screens.quizzone

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.quizzone.QuizZoneBrowseCategory
import com.example.data.quizzone.QuizZoneDifficulty
import com.example.data.quizzone.QuizZoneQuestion
import com.example.data.quizzone.QuizZoneResultRecord
import com.example.data.quizzone.normalizeTopicKey
import com.example.ui.theme.isPbrainDarkTheme
import com.example.ui.viewmodel.QuizZoneHubTab
import com.example.ui.viewmodel.QuizZoneUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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

private fun browseCategoryIcon(category: QuizZoneBrowseCategory): ImageVector = when (category) {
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
private fun browseCategoryAccent(category: QuizZoneBrowseCategory): Color = when (category) {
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
internal fun QuizZoneHubContent(
  uiState: QuizZoneUiState,
  onSelectTab: (QuizZoneHubTab) -> Unit,
  onSearchQueryChanged: (String) -> Unit,
  onOpenBrowseCategory: (QuizZoneBrowseCategory) -> Unit,
  onOpenAllQuestionsWithSearch: () -> Unit,
  onResumeSavedQuiz: () -> Unit,
  onDiscardSavedQuiz: () -> Unit,
  onOpenHistoryReview: (QuizZoneResultRecord) -> Unit,
  onClearHistory: () -> Unit,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
      .fillMaxSize()
      .background(QuizZonePalette.Background)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      QuizZoneHubTab.entries.forEach { tab ->
        val selected = uiState.hubTab == tab
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (selected) QuizZonePalette.Blue else QuizZonePalette.CardSurface,
          border = BorderStroke(1.dp, if (selected) QuizZonePalette.Blue else QuizZonePalette.Border),
          modifier = Modifier
            .weight(1f)
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onSelectTab(tab) }
            .testTag("quiz_zone_tab_${tab.name.lowercase()}")
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
          ) {
            Text(
              text = tab.label,
              fontSize = 12.5.sp,
              fontWeight = FontWeight.Bold,
              color = if (selected) Color.White else QuizZonePalette.TextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }
    }

    when (uiState.hubTab) {
      QuizZoneHubTab.CATEGORIES -> CategoriesHubList(
        uiState = uiState,
        onSearchQueryChanged = onSearchQueryChanged,
        onOpenBrowseCategory = onOpenBrowseCategory,
        onOpenAllQuestionsWithSearch = onOpenAllQuestionsWithSearch,
        onResumeSavedQuiz = onResumeSavedQuiz,
        onDiscardSavedQuiz = onDiscardSavedQuiz
      )
      QuizZoneHubTab.PROGRESS -> ProgressHubList(
        uiState = uiState,
        onOpenBrowseCategory = onOpenBrowseCategory
      )
      QuizZoneHubTab.HISTORY -> ScoreHistoryHubList(
        history = uiState.history,
        onOpenHistoryReview = onOpenHistoryReview,
        onClearHistory = onClearHistory
      )
    }
  }
}

@Composable
private fun CategoriesHubList(
  uiState: QuizZoneUiState,
  onSearchQueryChanged: (String) -> Unit,
  onOpenBrowseCategory: (QuizZoneBrowseCategory) -> Unit,
  onOpenAllQuestionsWithSearch: () -> Unit,
  onResumeSavedQuiz: () -> Unit,
  onDiscardSavedQuiz: () -> Unit
) {
  val subjectCategories = remember(uiState.categorySearchQuery) {
    val q = uiState.categorySearchQuery.trim().lowercase()
    QuizZoneBrowseCategory.SUBJECT_CATEGORIES.filter { cat ->
      q.isEmpty() ||
        cat.displayName.lowercase().contains(q) ||
        cat.subtitle.lowercase().contains(q) ||
        cat.id.lowercase().contains(q)
    }
  }
  val allStats = uiState.browseCategoryStats[QuizZoneBrowseCategory.ALL_QUESTIONS]
  val totalQuestions = allStats?.totalQuestions ?: uiState.totalBankQuestionsCount
  val allAttempts = allStats?.attemptsCount ?: 0
  val allBest = allStats?.bestPercentage ?: 0

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val columns = if (maxWidth >= 520.dp) 2 else 1
    val categoryRows = subjectCategories.chunked(columns)

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .testTag("quiz_zone_categories_list"),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      if (uiState.savedInProgressSession != null) {
        item(key = "resume_banner") {
          ResumeSavedQuizBanner(
            uiState = uiState,
            onResumeSavedQuiz = onResumeSavedQuiz,
            onDiscardSavedQuiz = onDiscardSavedQuiz
          )
        }
      }

      item(key = "hero_summary") {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
              Brush.linearGradient(
                colors = listOf(Color(0xFF0B1F44), Color(0xFF173B7A), Color(0xFF2563EB))
              )
            )
            .padding(18.dp)
            .testTag("quiz_zone_summary_card")
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              Box(
                modifier = Modifier
                  .size(44.dp)
                  .clip(RoundedCornerShape(13.dp))
                  .background(Color.White.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
              ) {
                Icon(Icons.Default.Quiz, contentDescription = null, tint = Color.White)
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Choose a Quiz Category",
                  fontSize = 18.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = Color.White
                )
                Text(
                  text = "$totalQuestions MCQs across ${QuizZoneBrowseCategory.SUBJECT_CATEGORIES.size} focused categories",
                  fontSize = 12.5.sp,
                  color = Color(0xFFDBEAFE)
                )
              }
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              HeroStatPill("MCQs", "$totalQuestions", Modifier.weight(1f))
              HeroStatPill("Completed", "${uiState.totalQuizzesCompleted}", Modifier.weight(1f))
              HeroStatPill(
                "Categories",
                "${uiState.browseCategoriesPracticedCount}/${QuizZoneBrowseCategory.SUBJECT_CATEGORIES.size}",
                Modifier.weight(1f)
              )
              HeroStatPill("Avg Score", "${uiState.overallAveragePercentage}%", Modifier.weight(1f))
            }
          }
        }
      }

      item(key = "category_search") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = uiState.categorySearchQuery,
            onValueChange = onSearchQueryChanged,
            singleLine = true,
            placeholder = { Text("Search categories or jump to all MCQs...", fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search categories") },
            trailingIcon = {
              if (uiState.categorySearchQuery.isNotEmpty()) {
                IconButton(onClick = { onSearchQueryChanged("") }) {
                  Icon(Icons.Default.Close, contentDescription = "Clear search")
                }
              }
            },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = QuizZonePalette.Blue,
              unfocusedBorderColor = QuizZonePalette.Border,
              focusedContainerColor = QuizZonePalette.CardSurface,
              unfocusedContainerColor = QuizZonePalette.CardSurface,
              focusedTextColor = QuizZonePalette.TextPrimary,
              unfocusedTextColor = QuizZonePalette.TextPrimary
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("quiz_zone_search_input")
          )

          if (uiState.categorySearchQuery.isNotBlank()) {
            OutlinedButton(
              onClick = onOpenAllQuestionsWithSearch,
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, QuizZonePalette.Blue.copy(alpha = 0.45f)),
              modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("quiz_zone_search_all_mcqs_button")
            ) {
              Icon(Icons.Default.Search, contentDescription = null, tint = QuizZonePalette.Blue, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(8.dp))
              Text(
                text = "Search \"${uiState.categorySearchQuery.trim()}\" in All Questions",
                color = QuizZonePalette.Blue,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
        }
      }

      item(key = "all_questions_card") {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenBrowseCategory(QuizZoneBrowseCategory.ALL_QUESTIONS) }
            .testTag("quiz_zone_category_card_all"),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = QuizZonePalette.CardSurface),
          border = BorderStroke(1.5.dp, QuizZonePalette.Blue.copy(alpha = 0.45f)),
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
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(QuizZonePalette.Blue, QuizZonePalette.Purple))),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Default.Layers, contentDescription = null, tint = Color.White)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Text(
                text = QuizZoneBrowseCategory.ALL_QUESTIONS.displayName,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = QuizZonePalette.TextPrimary
              )
              Text(
                text = QuizZoneBrowseCategory.ALL_QUESTIONS.subtitle,
                fontSize = 12.sp,
                color = QuizZonePalette.TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
              )
              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "$totalQuestions Questions",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  color = QuizZonePalette.Blue
                )
                if (allAttempts > 0) {
                  Surface(shape = RoundedCornerShape(20.dp), color = QuizZonePalette.EmeraldSoft) {
                    Text(
                      text = "Best $allBest%",
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Bold,
                      color = QuizZonePalette.Emerald,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                  }
                }
              }
            }
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = "Open All Questions",
              tint = QuizZonePalette.Blue
            )
          }
        }
      }

      if (subjectCategories.isEmpty()) {
        item(key = "empty_categories") {
          Card(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("quiz_zone_categories_empty"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = QuizZonePalette.CardSurface),
            border = BorderStroke(1.dp, QuizZonePalette.Border)
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Text("No matching categories", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = QuizZonePalette.TextPrimary)
              Text(
                text = "Tap below to search every MCQ in the question bank or reset your filter.",
                fontSize = 12.5.sp,
                color = QuizZonePalette.TextSecondary
              )
              OutlinedButton(
                onClick = { onSearchQueryChanged("") },
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
              ) {
                Text("Show All ${QuizZoneBrowseCategory.SUBJECT_CATEGORIES.size} Categories", color = QuizZonePalette.Blue, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }

      items(
        items = categoryRows,
        key = { row -> row.joinToString("_") { it.id } }
      ) { rowCategories ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          rowCategories.forEach { category ->
            BrowseCategoryCard(
              category = category,
              questionCount = uiState.browseCategoryStats[category]?.totalQuestions ?: 0,
              attempts = uiState.browseCategoryStats[category]?.attemptsCount ?: 0,
              bestPercentage = uiState.browseCategoryStats[category]?.bestPercentage ?: 0,
              onClick = { onOpenBrowseCategory(category) },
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
private fun HeroStatPill(label: String, value: String, modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(12.dp),
    color = Color.White.copy(alpha = 0.14f)
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(value, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 1)
      Text(label, fontSize = 10.sp, fontWeight = FontWeight.Medium, color = Color(0xFFDBEAFE), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
  }
}

@Composable
private fun ResumeSavedQuizBanner(
  uiState: QuizZoneUiState,
  onResumeSavedQuiz: () -> Unit,
  onDiscardSavedQuiz: () -> Unit
) {
  val saved = uiState.savedInProgressSession ?: return
  val catName = QuizZoneBrowseCategory.entries.firstOrNull { it.id == saved.categoryId }?.displayName
    ?: com.example.data.quizzone.QuizZoneCategory.fromId(saved.categoryId)?.displayName
    ?: "Quiz"
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("quiz_zone_resume_banner"),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = QuizZonePalette.PurpleSoft),
    border = BorderStroke(1.dp, QuizZonePalette.Purple.copy(alpha = 0.35f))
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = QuizZonePalette.Purple)
        Text(
          text = "Resume Saved Quiz: $catName",
          fontWeight = FontWeight.Bold,
          fontSize = 14.5.sp,
          color = QuizZonePalette.TextPrimary,
          modifier = Modifier.weight(1f)
        )
      }
      Text(
        text = "Question ${saved.currentIndex + 1} of ${saved.questionIds.size} • ${saved.selectedAnswers.size} answered • ${formatSeconds(saved.remainingSeconds)} left",
        fontSize = 12.sp,
        color = QuizZonePalette.TextSecondary
      )
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
          onClick = onResumeSavedQuiz,
          colors = ButtonDefaults.buttonColors(containerColor = QuizZonePalette.Purple),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("quiz_zone_resume_button")
        ) {
          Text("Resume Quiz", fontWeight = FontWeight.Bold)
        }
        OutlinedButton(
          onClick = onDiscardSavedQuiz,
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("quiz_zone_discard_saved_button")
        ) {
          Text("Discard", color = QuizZonePalette.TextPrimary)
        }
      }
    }
  }
}

@Composable
private fun BrowseCategoryCard(
  category: QuizZoneBrowseCategory,
  questionCount: Int,
  attempts: Int,
  bestPercentage: Int,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val accent = browseCategoryAccent(category)
  val icon = browseCategoryIcon(category)
  Card(
    modifier = modifier
      .defaultMinSize(minHeight = 112.dp)
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .testTag("quiz_zone_category_card_${category.id}"),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = QuizZonePalette.CardSurface),
    border = BorderStroke(1.dp, QuizZonePalette.Border),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Box(
          modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(accent.copy(alpha = 0.14f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = category.displayName,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Bold,
            color = QuizZonePalette.TextPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = category.subtitle,
            fontSize = 11.5.sp,
            color = QuizZonePalette.TextSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "$questionCount MCQs",
          fontSize = 11.5.sp,
          fontWeight = FontWeight.Bold,
          color = accent
        )
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = if (attempts > 0) QuizZonePalette.EmeraldSoft else QuizZonePalette.SoftSurface
        ) {
          Text(
            text = if (attempts > 0) "Best $bestPercentage%" else "Explore",
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (attempts > 0) QuizZonePalette.Emerald else QuizZonePalette.TextSecondary,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun ProgressHubList(
  uiState: QuizZoneUiState,
  onOpenBrowseCategory: (QuizZoneBrowseCategory) -> Unit
) {
  val totalCategories = QuizZoneBrowseCategory.SUBJECT_CATEGORIES.size
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .testTag("quiz_zone_progress_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = QuizZonePalette.BlueSoft),
        border = BorderStroke(1.dp, QuizZonePalette.Blue.copy(alpha = 0.25f))
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Default.BarChart, contentDescription = null, tint = QuizZonePalette.Blue)
            Text("Overall Category Progress", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = QuizZonePalette.TextPrimary)
          }
          val fraction = uiState.browseCategoriesPracticedCount / totalCategories.coerceAtLeast(1).toFloat()
          LinearProgressIndicator(
            progress = { fraction.coerceIn(0f, 1f) },
            color = QuizZonePalette.Purple,
            trackColor = QuizZonePalette.CardSurface,
            modifier = Modifier
              .fillMaxWidth()
              .height(8.dp)
              .clip(RoundedCornerShape(4.dp))
          )
          Text(
            text = "${uiState.browseCategoriesPracticedCount} of $totalCategories categories practiced • ${uiState.totalQuizzesCompleted} quizzes completed • Best score ${uiState.overallBestPercentage}%",
            fontSize = 12.sp,
            color = QuizZonePalette.TextSecondary
          )
        }
      }
    }

    items(QuizZoneBrowseCategory.SUBJECT_CATEGORIES, key = { it.id }) { cat ->
      val p = uiState.browseCategoryStats[cat]
      val answered = p?.uniqueQuestionsAnsweredCount ?: 0
      val total = p?.totalQuestions ?: 0
      val best = p?.bestPercentage ?: 0
      val attempts = p?.attemptsCount ?: 0
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { onOpenBrowseCategory(cat) },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = QuizZonePalette.CardSurface),
        border = BorderStroke(1.dp, QuizZonePalette.Border)
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(cat.displayName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = QuizZonePalette.TextPrimary)
            Text(
              text = if (attempts > 0) "Best: $best%" else "0%",
              fontWeight = FontWeight.Bold,
              fontSize = 12.5.sp,
              color = if (attempts > 0) QuizZonePalette.Blue else QuizZonePalette.TextSecondary
            )
          }
          LinearProgressIndicator(
            progress = { (answered.toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f) },
            color = browseCategoryAccent(cat),
            trackColor = QuizZonePalette.SoftSurface,
            modifier = Modifier
              .fillMaxWidth()
              .height(6.dp)
              .clip(RoundedCornerShape(3.dp))
          )
          Text(
            text = "$answered / $total unique questions practiced • $attempts attempt${if (attempts == 1) "" else "s"}",
            fontSize = 11.5.sp,
            color = QuizZonePalette.TextSecondary
          )
        }
      }
    }
  }
}

@Composable
private fun ScoreHistoryHubList(
  history: List<QuizZoneResultRecord>,
  onOpenHistoryReview: (QuizZoneResultRecord) -> Unit,
  onClearHistory: () -> Unit
) {
  if (history.isEmpty()) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(24.dp)
        .testTag("quiz_zone_history_empty"),
      contentAlignment = Alignment.Center
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Default.History, contentDescription = null, tint = QuizZonePalette.Purple, modifier = Modifier.size(44.dp))
        Text("No Completed Quizzes Yet", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = QuizZonePalette.TextPrimary)
        Text(
          text = "Complete any category quiz to view scores and review solutions here.",
          fontSize = 13.sp,
          color = QuizZonePalette.TextSecondary
        )
      }
    }
    return
  }

  val formatter = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .testTag("quiz_zone_history_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          "${history.size} Saved Attempt${if (history.size > 1) "s" else ""}",
          fontWeight = FontWeight.Bold,
          color = QuizZonePalette.TextPrimary
        )
        TextButton(
          onClick = onClearHistory,
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("quiz_zone_clear_history_button")
        ) {
          Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp), tint = QuizZonePalette.Rose)
          Spacer(Modifier.width(4.dp))
          Text("Clear", color = QuizZonePalette.Rose, fontWeight = FontWeight.Bold)
        }
      }
    }

    items(history, key = { it.sessionId + "_" + it.completedAtMillis }) { record ->
      val passColor = when {
        record.percentage >= 75 -> QuizZonePalette.Emerald
        record.percentage >= 50 -> QuizZonePalette.Blue
        else -> QuizZonePalette.Rose
      }
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { onOpenHistoryReview(record) }
          .testTag("quiz_zone_history_item_${record.sessionId}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = QuizZonePalette.CardSurface),
        border = BorderStroke(1.dp, QuizZonePalette.Border)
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
              .size(48.dp)
              .clip(CircleShape)
              .background(passColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
          ) {
            Text("${record.percentage}%", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = passColor)
          }
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(record.categoryName, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = QuizZonePalette.TextPrimary)
            Text(
              text = "${record.topicFilter} • ${record.difficultyFilterLabel} • ${record.correctAnswers}/${record.totalQuestions}",
              fontSize = 12.sp,
              color = QuizZonePalette.TextSecondary
            )
            Text(
              text = "${formatter.format(Date(record.completedAtMillis))} • Time ${formatSeconds(record.timeTakenSeconds)}",
              fontSize = 11.sp,
              color = QuizZonePalette.TextSecondary
            )
          }
          Text("Review", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = QuizZonePalette.Blue)
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun QuizZoneConfigContent(
  uiState: QuizZoneUiState,
  onQuestionSearchChanged: (String) -> Unit,
  onSelectTopic: (String) -> Unit,
  onSelectDifficulty: (QuizZoneDifficulty?) -> Unit,
  onSelectCount: (Int) -> Unit,
  onToggleRandomize: (Boolean) -> Unit,
  onResetFilters: () -> Unit,
  onToggleRevealQuestion: (String) -> Unit,
  onToggleRevealAllAnswers: () -> Unit,
  onShowMoreQuestions: () -> Unit,
  onStartQuiz: () -> Unit,
  modifier: Modifier = Modifier
) {
  val hasMatches = uiState.availableMatchingCount > 0
  val isAllBrowse = uiState.isBrowseMode && uiState.selectedBrowseCategory.isAll
  val accent = if (uiState.isBrowseMode) browseCategoryAccent(uiState.selectedBrowseCategory) else QuizZonePalette.Blue
  val icon = if (uiState.isBrowseMode) browseCategoryIcon(uiState.selectedBrowseCategory) else Icons.Default.Quiz
  var showAllTopics by remember(uiState.selectedBrowseCategory, uiState.selectedCategory, uiState.isBrowseMode) {
    mutableStateOf(false)
  }

  val countChoices = remember(uiState.availableMatchingCount) {
    if (uiState.availableMatchingCount <= 0) {
      emptyList()
    } else {
      val base = listOf(5, 10, 15, 20, 30).filter { it <= uiState.availableMatchingCount }
      (base + uiState.availableMatchingCount).distinct().sorted()
        .let { if (it.size > 5) it.take(4) + uiState.availableMatchingCount else it }
    }
  }
  val estimatedSeconds = remember(uiState.selectedDifficulty, uiState.requestedCount) {
    val secPerQ = uiState.selectedDifficulty?.secondsPerQuestion ?: 60
    (secPerQ * uiState.requestedCount).coerceAtLeast(if (uiState.requestedCount > 0) 60 else 0)
  }
  val allDiffCount = remember(uiState.difficultyCounts) {
    uiState.difficultyCounts.values.sum()
  }
  val displayedQuestions = remember(uiState.matchingQuestions, uiState.visibleBrowseCount) {
    uiState.matchingQuestions.take(uiState.visibleBrowseCount)
  }
  val remainingCount = (uiState.matchingQuestions.size - displayedQuestions.size).coerceAtLeast(0)

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(QuizZonePalette.Background)
      .testTag("quiz_zone_config_screen"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item(key = "category_banner") {
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = QuizZonePalette.CardSurface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f))
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Box(
            modifier = Modifier
              .size(48.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
          }
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = uiState.activeCategoryDisplayName,
              fontSize = 18.sp,
              fontWeight = FontWeight.ExtraBold,
              color = QuizZonePalette.TextPrimary
            )
            Text(
              text = uiState.activeCategorySubtitle,
              fontSize = 12.sp,
              color = QuizZonePalette.TextSecondary
            )
            Text(
              text = if (hasMatches) {
                "${uiState.availableMatchingCount} of ${uiState.totalInSelectedCategory} MCQs ready"
              } else {
                "0 matching questions for this filter"
              },
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = if (hasMatches) accent else QuizZonePalette.Rose,
              modifier = Modifier.testTag("quiz_zone_matching_count")
            )
          }
        }
      }
    }

    item(key = "question_search") {
      OutlinedTextField(
        value = uiState.questionSearchQuery,
        onValueChange = onQuestionSearchChanged,
        singleLine = true,
        placeholder = { Text("Search questions, topics, code, or options...", fontSize = 13.sp) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search questions") },
        trailingIcon = {
          if (uiState.questionSearchQuery.isNotEmpty()) {
            IconButton(onClick = { onQuestionSearchChanged("") }) {
              Icon(Icons.Default.Close, contentDescription = "Clear search")
            }
          }
        },
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = QuizZonePalette.Blue,
          unfocusedBorderColor = QuizZonePalette.Border,
          focusedContainerColor = QuizZonePalette.CardSurface,
          unfocusedContainerColor = QuizZonePalette.CardSurface,
          focusedTextColor = QuizZonePalette.TextPrimary,
          unfocusedTextColor = QuizZonePalette.TextPrimary
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("quiz_zone_question_search_input")
      )
    }

    item(key = "difficulty_filters") {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Difficulty", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = QuizZonePalette.TextPrimary)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          DifficultyOptionChip(
            label = "All ($allDiffCount)",
            selected = uiState.selectedDifficulty == null,
            accent = QuizZonePalette.Indigo,
            onClick = { onSelectDifficulty(null) },
            testTag = "quiz_zone_diff_all"
          )
          QuizZoneDifficulty.entries.forEach { diff ->
            val diffAccent = when (diff) {
              QuizZoneDifficulty.EASY -> QuizZonePalette.Emerald
              QuizZoneDifficulty.MEDIUM -> QuizZonePalette.Blue
              QuizZoneDifficulty.HARD -> QuizZonePalette.Purple
            }
            val count = uiState.difficultyCounts[diff] ?: 0
            DifficultyOptionChip(
              label = "${diff.label} ($count)",
              selected = uiState.selectedDifficulty == diff,
              accent = diffAccent,
              onClick = { onSelectDifficulty(diff) },
              testTag = "quiz_zone_diff_${diff.name.lowercase()}"
            )
          }
        }
      }
    }

    if (uiState.availableTopics.size > 1) {
      item(key = "topic_filters") {
        val topics = uiState.availableTopics
        val collapsible = topics.size > 14
        val shownTopics = if (collapsible && !showAllTopics) {
          val head = topics.take(14)
          val selectedKey = normalizeTopicKey(uiState.selectedTopic)
          if (head.any { normalizeTopicKey(it) == selectedKey }) head else head + uiState.selectedTopic
        } else {
          topics
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              "Topics (${topics.size - 1})",
              fontSize = 13.5.sp,
              fontWeight = FontWeight.Bold,
              color = QuizZonePalette.TextPrimary
            )
            if (collapsible) {
              TextButton(
                onClick = { showAllTopics = !showAllTopics },
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
              ) {
                Text(
                  text = if (showAllTopics) "Show less" else "Show all ${topics.size - 1}",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  color = QuizZonePalette.Blue
                )
                Icon(
                  imageVector = if (showAllTopics) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                  contentDescription = null,
                  tint = QuizZonePalette.Blue,
                  modifier = Modifier.size(16.dp)
                )
              }
            }
          }
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            shownTopics.forEach { topic ->
              val idx = topics.indexOf(topic).coerceAtLeast(0)
              val selected = normalizeTopicKey(uiState.selectedTopic) == normalizeTopicKey(topic)
              FilterChip(
                selected = selected,
                onClick = { onSelectTopic(topic) },
                label = { Text(topic, fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = QuizZonePalette.PurpleSoft,
                  selectedLabelColor = QuizZonePalette.Purple
                ),
                modifier = Modifier
                  .defaultMinSize(minHeight = 48.dp)
                  .testTag("quiz_zone_topic_$idx")
              )
            }
          }
        }
      }
    }

    if (uiState.filterHintMessage != null) {
      item(key = "filter_hint") {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = QuizZonePalette.AmberSoft,
          border = BorderStroke(1.dp, QuizZonePalette.Amber.copy(alpha = 0.4f)),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("quiz_zone_filter_hint")
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Icon(Icons.Default.Info, contentDescription = null, tint = QuizZonePalette.Amber, modifier = Modifier.size(18.dp))
            Text(
              text = uiState.filterHintMessage,
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium,
              color = QuizZonePalette.TextPrimary,
              modifier = Modifier.weight(1f)
            )
          }
        }
      }
    }

    item(key = "start_quiz_card") {
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = QuizZonePalette.CardSurface),
        border = BorderStroke(1.dp, QuizZonePalette.Border)
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("Start a Timed Quiz", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = QuizZonePalette.TextPrimary)
          if (hasMatches) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
              countChoices.forEach { count ->
                val selected = uiState.requestedCount == count
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = if (selected) QuizZonePalette.Blue else QuizZonePalette.SoftSurface,
                  border = BorderStroke(1.dp, if (selected) QuizZonePalette.Blue else QuizZonePalette.Border),
                  modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectCount(count) }
                    .testTag("quiz_zone_count_$count")
                ) {
                  Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                    Text(
                      text = if (count == 1) "1 Q" else "$count Qs",
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (selected) Color.White else QuizZonePalette.TextPrimary,
                      maxLines = 1
                    )
                  }
                }
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(
              modifier = Modifier.weight(1f).padding(end = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Icon(Icons.Default.Shuffle, contentDescription = null, tint = QuizZonePalette.Purple, modifier = Modifier.size(18.dp))
              Text("Randomize questions", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = QuizZonePalette.TextPrimary)
            }
            Switch(
              checked = uiState.randomizeQuestions,
              onCheckedChange = onToggleRandomize,
              colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = QuizZonePalette.Purple),
              modifier = Modifier.testTag("quiz_zone_randomize_switch")
            )
          }

          if (hasMatches) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Icon(Icons.Default.Timer, contentDescription = null, tint = QuizZonePalette.Blue, modifier = Modifier.size(16.dp))
              Text(
                text = "Est. timer: ${formatSeconds(estimatedSeconds)} for ${uiState.requestedCount} question${if (uiState.requestedCount == 1) "" else "s"}",
                fontSize = 12.sp,
                color = QuizZonePalette.TextSecondary
              )
            }
          }

          Button(
            onClick = onStartQuiz,
            enabled = hasMatches && uiState.requestedCount > 0,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = QuizZonePalette.Blue),
            modifier = Modifier
              .fillMaxWidth()
              .defaultMinSize(minHeight = 52.dp)
              .testTag("quiz_zone_start_button")
          ) {
            Icon(Icons.Default.Quiz, contentDescription = null, tint = Color.White)
            Spacer(Modifier.width(8.dp))
            Text(
              text = if (hasMatches && uiState.requestedCount > 0) {
                "Start Quiz (${uiState.requestedCount} Question${if (uiState.requestedCount == 1) "" else "s"})"
              } else {
                "No Matching Questions"
              },
              fontSize = 14.5.sp,
              fontWeight = FontWeight.Bold
            )
          }
        }
      }
    }

    if (!hasMatches) {
      item(key = "empty_filter") {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = QuizZonePalette.RoseSoft),
          border = BorderStroke(1.dp, QuizZonePalette.Rose.copy(alpha = 0.35f)),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("quiz_zone_empty_filter_card")
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "No matching questions found",
              fontSize = 14.5.sp,
              fontWeight = FontWeight.Bold,
              color = QuizZonePalette.Rose
            )
            Text(
              text = "No questions match your current search and filter settings. Reset filters to view all questions in this category.",
              fontSize = 12.5.sp,
              color = QuizZonePalette.TextPrimary
            )
            OutlinedButton(
              onClick = onResetFilters,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("quiz_zone_reset_filters_button")
            ) {
              Text("Reset Filters", fontWeight = FontWeight.Bold, color = QuizZonePalette.Rose)
            }
          }
        }
      }
    } else {
      item(key = "questions_header") {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Questions (${displayedQuestions.size} of ${uiState.matchingQuestions.size})",
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = QuizZonePalette.TextPrimary
          )
          TextButton(
            onClick = onToggleRevealAllAnswers,
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("quiz_zone_toggle_all_answers")
          ) {
            Icon(
              imageVector = if (uiState.revealAllAnswers) Icons.Default.VisibilityOff else Icons.Default.Visibility,
              contentDescription = null,
              tint = QuizZonePalette.Blue,
              modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
              text = if (uiState.revealAllAnswers) "Hide Answers" else "Show Answers",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = QuizZonePalette.Blue
            )
          }
        }
      }

      itemsIndexed(
        items = displayedQuestions,
        key = { _, q -> q.id }
      ) { idx, question ->
        val isRevealed = uiState.revealAllAnswers || question.id in uiState.revealedQuestionIds
        BrowseQuestionCard(
          index = idx + 1,
          question = question,
          showCategoryTag = isAllBrowse,
          isRevealed = isRevealed,
          onToggleReveal = { onToggleRevealQuestion(question.id) }
        )
      }

      if (remainingCount > 0) {
        item(key = "load_more") {
          OutlinedButton(
            onClick = onShowMoreQuestions,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, QuizZonePalette.Blue.copy(alpha = 0.45f)),
            modifier = Modifier
              .fillMaxWidth()
              .defaultMinSize(minHeight = 50.dp)
              .testTag("quiz_zone_load_more_button")
          ) {
            Text(
              text = "Load More Questions ($remainingCount remaining)",
              fontWeight = FontWeight.Bold,
              color = QuizZonePalette.Blue
            )
          }
        }
      }
    }
  }
}

@Composable
private fun BrowseQuestionCard(
  index: Int,
  question: QuizZoneQuestion,
  showCategoryTag: Boolean,
  isRevealed: Boolean,
  onToggleReveal: () -> Unit
) {
  val diffColor = when (question.difficulty) {
    QuizZoneDifficulty.EASY -> QuizZonePalette.Emerald
    QuizZoneDifficulty.MEDIUM -> QuizZonePalette.Blue
    QuizZoneDifficulty.HARD -> QuizZonePalette.Purple
  }
  val diffBg = when (question.difficulty) {
    QuizZoneDifficulty.EASY -> QuizZonePalette.EmeraldSoft
    QuizZoneDifficulty.MEDIUM -> QuizZonePalette.BlueSoft
    QuizZoneDifficulty.HARD -> QuizZonePalette.PurpleSoft
  }
  val letters = listOf("A", "B", "C", "D")

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = QuizZonePalette.CardSurface),
    border = BorderStroke(1.dp, QuizZonePalette.Border),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("quiz_zone_browse_q_${question.id}")
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        Surface(shape = RoundedCornerShape(8.dp), color = QuizZonePalette.BlueSoft) {
          Text(
            text = "Q$index",
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = QuizZonePalette.Blue,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
          )
        }
        Surface(shape = RoundedCornerShape(8.dp), color = diffBg) {
          Text(
            text = question.difficulty.label,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = diffColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
          )
        }
        if (showCategoryTag) {
          Surface(shape = RoundedCornerShape(8.dp), color = QuizZonePalette.SoftSurface) {
            Text(
              text = question.category.shortTag,
              fontSize = 10.5.sp,
              fontWeight = FontWeight.Bold,
              color = QuizZonePalette.TextSecondary,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
          }
        }
        Text(
          text = question.topic,
          fontSize = 11.sp,
          color = QuizZonePalette.TextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )
      }

      Text(
        text = question.questionText,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = QuizZonePalette.TextPrimary,
        lineHeight = 20.sp
      )

      if (!question.codeSnippet.isNullOrBlank()) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (isPbrainDarkTheme()) Color(0xFF090D16) else Color(0xFF0F172A),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = question.codeSnippet,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            color = Color(0xFFE2E8F0),
            lineHeight = 18.sp,
            modifier = Modifier
              .horizontalScroll(rememberScrollState())
              .padding(12.dp)
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        question.options.forEachIndexed { optIdx, optionText ->
          val isCorrect = optIdx == question.correctIndex
          val highlight = isRevealed && isCorrect
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (highlight) QuizZonePalette.EmeraldSoft else QuizZonePalette.SoftSurface,
            border = BorderStroke(
              1.dp,
              if (highlight) QuizZonePalette.Emerald.copy(alpha = 0.6f) else QuizZonePalette.Border
            ),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Text(
                text = letters.getOrElse(optIdx) { "${optIdx + 1}" },
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (highlight) QuizZonePalette.Emerald else QuizZonePalette.TextSecondary
              )
              Text(
                text = optionText,
                fontSize = 12.5.sp,
                fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal,
                color = QuizZonePalette.TextPrimary,
                modifier = Modifier.weight(1f)
              )
              if (highlight) {
                Icon(
                  imageVector = Icons.Default.CheckCircle,
                  contentDescription = "Correct answer",
                  tint = QuizZonePalette.Emerald,
                  modifier = Modifier.size(16.dp)
                )
              }
            }
          }
        }
      }

      if (isRevealed && question.explanation.isNotBlank()) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = QuizZonePalette.BlueSoft,
          border = BorderStroke(1.dp, QuizZonePalette.Blue.copy(alpha = 0.25f)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Icon(Icons.Default.Info, contentDescription = null, tint = QuizZonePalette.Blue, modifier = Modifier.size(16.dp))
            Text(
              text = question.explanation,
              fontSize = 12.sp,
              color = QuizZonePalette.TextPrimary,
              lineHeight = 17.sp,
              modifier = Modifier.weight(1f)
            )
          }
        }
      }

      OutlinedButton(
        onClick = onToggleReveal,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, QuizZonePalette.Border),
        modifier = Modifier
          .fillMaxWidth()
          .defaultMinSize(minHeight = 48.dp)
      ) {
        Icon(
          imageVector = if (isRevealed) Icons.Default.VisibilityOff else Icons.Default.Visibility,
          contentDescription = null,
          tint = QuizZonePalette.Blue,
          modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
          text = if (isRevealed) "Hide Answer" else "Show Answer",
          fontSize = 12.5.sp,
          fontWeight = FontWeight.Bold,
          color = QuizZonePalette.Blue
        )
      }
    }
  }
}

@Composable
private fun DifficultyOptionChip(
  label: String,
  selected: Boolean,
  accent: Color,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = if (selected) accent else QuizZonePalette.CardSurface,
    border = BorderStroke(1.dp, if (selected) accent else QuizZonePalette.Border),
    modifier = modifier
      .defaultMinSize(minHeight = 48.dp)
      .clip(RoundedCornerShape(12.dp))
      .clickable(onClick = onClick)
      .testTag(testTag)
  ) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
      Text(
        text = label,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = if (selected) Color.White else QuizZonePalette.TextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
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
