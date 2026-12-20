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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Timer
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.quizzone.QuizZoneCategory
import com.example.data.quizzone.QuizZoneCategoryGroup
import com.example.data.quizzone.QuizZoneDifficulty
import com.example.data.quizzone.QuizZoneResultRecord
import com.example.ui.viewmodel.QuizZoneHubTab
import com.example.ui.viewmodel.QuizZoneUiState
import com.example.ui.theme.isPbrainDarkTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal object QuizZonePalette {
  val Background: Color
    @Composable get() = if (isPbrainDarkTheme()) Color(0xFF0B0F19) else Color(0xFFFFFFFF)
  val CardSurface: Color
    @Composable get() = if (isPbrainDarkTheme()) Color(0xFF111827) else Color(0xFFFFFFFF)
  val SoftSurface: Color
    @Composable get() = if (isPbrainDarkTheme()) Color(0xFF1F2937) else Color(0xFFF8FAFC)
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

@Composable
internal fun QuizZoneHubContent(
  uiState: QuizZoneUiState,
  onSelectTab: (QuizZoneHubTab) -> Unit,
  onSearchQueryChanged: (String) -> Unit,
  onSelectGroup: (QuizZoneCategoryGroup) -> Unit,
  onOpenCategory: (QuizZoneCategory) -> Unit,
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
    // Hub Tab Strip
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      QuizZoneHubTab.entries.forEach { tab ->
        val selected = uiState.hubTab == tab
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (selected) QuizZonePalette.Blue else QuizZonePalette.SoftSurface,
          border = BorderStroke(
            1.dp,
            if (selected) QuizZonePalette.Blue else QuizZonePalette.Border
          ),
          modifier = Modifier
            .weight(1f)
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onSelectTab(tab) }
            .testTag("quiz_zone_tab_${tab.name.lowercase()}")
        ) {
          Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)) {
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
        onSelectGroup = onSelectGroup,
        onOpenCategory = onOpenCategory,
        onResumeSavedQuiz = onResumeSavedQuiz,
        onDiscardSavedQuiz = onDiscardSavedQuiz
      )
      QuizZoneHubTab.PROGRESS -> ProgressHubList(
        uiState = uiState,
        onOpenCategory = onOpenCategory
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
  onSelectGroup: (QuizZoneCategoryGroup) -> Unit,
  onOpenCategory: (QuizZoneCategory) -> Unit,
  onResumeSavedQuiz: () -> Unit,
  onDiscardSavedQuiz: () -> Unit
) {
  val filteredCategories = remember(uiState.categorySearchQuery, uiState.selectedGroup) {
    val q = uiState.categorySearchQuery.trim().lowercase()
    QuizZoneCategory.entries.filter { cat ->
      val groupOk = uiState.selectedGroup == QuizZoneCategoryGroup.ALL || cat.group == uiState.selectedGroup
      val searchOk = q.isEmpty() ||
        cat.displayName.lowercase().contains(q) ||
        cat.subtitle.lowercase().contains(q) ||
        cat.topics.any { it.lowercase().contains(q) }
      groupOk && searchOk
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val columns = if (maxWidth >= 760.dp) 2 else 1
    val categoryRows = filteredCategories.chunked(columns)

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .testTag("quiz_zone_categories_list"),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
    if (uiState.savedInProgressSession != null) {
      item(key = "resume_banner") {
        val saved = uiState.savedInProgressSession
        val catName = QuizZoneCategory.fromId(saved.categoryId)?.displayName ?: "Quiz"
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
    }

    item(key = "progress_overview") {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("quiz_zone_summary_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = QuizZonePalette.CardSurface),
        border = BorderStroke(1.dp, QuizZonePalette.Border),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(QuizZonePalette.Blue, QuizZonePalette.Purple))),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Default.Psychology, contentDescription = null, tint = Color.White)
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "${QuizZoneCategory.entries.size} Core CS & Programming Tracks",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = QuizZonePalette.TextPrimary
              )
              Text(
                text = "${uiState.totalBankQuestionsCount} curated Easy, Medium & Advanced MCQs",
                fontSize = 12.sp,
                color = QuizZonePalette.TextSecondary
              )
            }
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniStatPill("Completed", "${uiState.totalQuizzesCompleted}", QuizZonePalette.BlueSoft, QuizZonePalette.Blue, Modifier.weight(1f))
            MiniStatPill("Tracks", "${uiState.categoriesPracticedCount}/${QuizZoneCategory.entries.size}", QuizZonePalette.PurpleSoft, QuizZonePalette.Purple, Modifier.weight(1f))
            MiniStatPill("Avg Score", "${uiState.overallAveragePercentage}%", QuizZonePalette.EmeraldSoft, QuizZonePalette.Emerald, Modifier.weight(1f))
          }
        }
      }
    }

    item(key = "search_and_filters") {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = uiState.categorySearchQuery,
          onValueChange = onSearchQueryChanged,
          singleLine = true,
          placeholder = { Text("Search C, Python, SQL, AI, DBMS...", fontSize = 13.sp) },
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

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          QuizZoneCategoryGroup.entries.forEach { group ->
            val selected = uiState.selectedGroup == group
            FilterChip(
              selected = selected,
              onClick = { onSelectGroup(group) },
              label = { Text(group.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = QuizZonePalette.BlueSoft,
                selectedLabelColor = QuizZonePalette.Blue
              ),
              modifier = Modifier.testTag("quiz_zone_group_${group.name.lowercase()}")
            )
          }
        }
      }
    }

    if (filteredCategories.isEmpty()) {
      item(key = "empty_categories") {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("quiz_zone_categories_empty"),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = QuizZonePalette.SoftSurface),
          border = BorderStroke(1.dp, QuizZonePalette.Border)
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Text("No matching subjects", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = QuizZonePalette.TextPrimary)
            Text(
              "Try a different search keyword or switch the category group back to All.",
              fontSize = 12.5.sp,
              color = QuizZonePalette.TextSecondary
            )
            OutlinedButton(
              onClick = {
                onSearchQueryChanged("")
                onSelectGroup(QuizZoneCategoryGroup.ALL)
              },
              modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
              Text("Show All ${QuizZoneCategory.entries.size} Subjects", color = QuizZonePalette.Blue, fontWeight = FontWeight.Bold)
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
          val progress = uiState.categoryProgress[category]
          val bankCount = progress?.totalBankQuestions ?: 30
          val attempts = progress?.attemptsCount ?: 0
          val best = progress?.bestPercentage ?: 0
          val accent = if (category.ordinal % 2 == 0) QuizZonePalette.Blue else QuizZonePalette.Purple

          Card(
            modifier = Modifier
              .weight(1f)
              .clickable { onOpenCategory(category) }
              .testTag("quiz_zone_category_card_${category.id}"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = QuizZonePalette.CardSurface),
            border = BorderStroke(1.dp, QuizZonePalette.Border),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                  modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.12f)),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = category.shortTag,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent
                  )
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = category.displayName,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = QuizZonePalette.TextPrimary
                  )
                  Text(
                    text = category.subtitle,
                    fontSize = 12.sp,
                    color = QuizZonePalette.TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                  )
                }
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                  contentDescription = "Configure ${category.displayName} quiz",
                  tint = accent
                )
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "$bankCount Questions • ${category.topics.size} Topics",
                  fontSize = 11.5.sp,
                  fontWeight = FontWeight.Medium,
                  color = QuizZonePalette.TextSecondary,
                  modifier = Modifier.weight(1f),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(8.dp))
                Surface(
                  shape = RoundedCornerShape(20.dp),
                  color = if (attempts > 0) QuizZonePalette.EmeraldSoft else QuizZonePalette.SoftSurface
                ) {
                  Text(
                    text = if (attempts > 0) "Best $best% • $attempts run${if (attempts > 1) "s" else ""}" else "Not attempted",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (attempts > 0) QuizZonePalette.Emerald else QuizZonePalette.TextSecondary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                  )
                }
              }
            }
          }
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
private fun ProgressHubList(
  uiState: QuizZoneUiState,
  onOpenCategory: (QuizZoneCategory) -> Unit
) {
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
            Text("Overall Learning Progress", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = QuizZonePalette.TextPrimary)
          }
          val fraction = uiState.categoriesPracticedCount / QuizZoneCategory.entries.size.toFloat()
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
            text = "${uiState.categoriesPracticedCount} of ${QuizZoneCategory.entries.size} subjects practiced • ${uiState.totalQuizzesCompleted} quizzes completed • Best score ${uiState.overallBestPercentage}%",
            fontSize = 12.sp,
            color = QuizZonePalette.TextSecondary
          )
        }
      }
    }

    items(QuizZoneCategory.entries, key = { it.id }) { cat ->
      val p = uiState.categoryProgress[cat]
      val answered = p?.uniqueQuestionsAnsweredCount ?: 0
      val total = p?.totalBankQuestions ?: 30
      val best = p?.bestPercentage ?: 0
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { onOpenCategory(cat) },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = QuizZonePalette.CardSurface),
        border = BorderStroke(1.dp, QuizZonePalette.Border)
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(cat.displayName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = QuizZonePalette.TextPrimary)
            Text(
              text = if ((p?.attemptsCount ?: 0) > 0) "Best: $best%" else "0%",
              fontWeight = FontWeight.Bold,
              fontSize = 12.5.sp,
              color = if ((p?.attemptsCount ?: 0) > 0) QuizZonePalette.Blue else QuizZonePalette.TextSecondary
            )
          }
          LinearProgressIndicator(
            progress = { (answered.toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f) },
            color = QuizZonePalette.Blue,
            trackColor = QuizZonePalette.SoftSurface,
            modifier = Modifier
              .fillMaxWidth()
              .height(6.dp)
              .clip(RoundedCornerShape(3.dp))
          )
          Text(
            text = "$answered / $total unique questions practiced • ${p?.attemptsCount ?: 0} attempts",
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
          text = "Complete any category or topic-wise quiz to view scores and review solutions here.",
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
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("${history.size} Saved Attempt${if (history.size > 1) "s" else ""}", fontWeight = FontWeight.Bold, color = QuizZonePalette.TextPrimary)
        TextButton(onClick = onClearHistory, modifier = Modifier.testTag("quiz_zone_clear_history_button")) {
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
  onSelectTopic: (String) -> Unit,
  onSelectDifficulty: (QuizZoneDifficulty?) -> Unit,
  onSelectCount: (Int) -> Unit,
  onToggleRandomize: (Boolean) -> Unit,
  onResetFilters: () -> Unit,
  onStartQuiz: () -> Unit,
  modifier: Modifier = Modifier
) {
  val cat = uiState.selectedCategory
  val hasMatches = uiState.availableMatchingCount > 0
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

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(QuizZonePalette.Background)
      .verticalScroll(rememberScrollState())
      .padding(16.dp)
      .testTag("quiz_zone_config_screen"),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = QuizZonePalette.BlueSoft),
      border = BorderStroke(1.dp, QuizZonePalette.Blue.copy(alpha = 0.25f))
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(cat.displayName, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = QuizZonePalette.TextPrimary)
        Text(cat.subtitle, fontSize = 13.sp, color = QuizZonePalette.TextSecondary)
        Text(
          text = if (hasMatches) {
            "${uiState.availableMatchingCount} matching question${if (uiState.availableMatchingCount == 1) "" else "s"} ready"
          } else {
            "0 matching questions for this filter"
          },
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = if (hasMatches) QuizZonePalette.Blue else QuizZonePalette.Rose,
          modifier = Modifier.testTag("quiz_zone_matching_count")
        )
      }
    }

    // Difficulty Level Selector
    Text("Difficulty Level", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = QuizZonePalette.TextPrimary)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      DifficultyOptionChip(
        label = "All Levels",
        selected = uiState.selectedDifficulty == null,
        accent = QuizZonePalette.Indigo,
        onClick = { onSelectDifficulty(null) },
        testTag = "quiz_zone_diff_all",
        modifier = Modifier.weight(1f)
      )
      QuizZoneDifficulty.entries.forEach { diff ->
        val accent = when (diff) {
          QuizZoneDifficulty.EASY -> QuizZonePalette.Emerald
          QuizZoneDifficulty.MEDIUM -> QuizZonePalette.Blue
          QuizZoneDifficulty.HARD -> QuizZonePalette.Purple
        }
        DifficultyOptionChip(
          label = diff.label,
          selected = uiState.selectedDifficulty == diff,
          accent = accent,
          onClick = { onSelectDifficulty(diff) },
          testTag = "quiz_zone_diff_${diff.name.lowercase()}",
          modifier = Modifier.weight(1f)
        )
      }
    }

    // Topic-Wise Selector
    Text("Topic Focus (Topic-wise Quiz)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = QuizZonePalette.TextPrimary)
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      uiState.availableTopics.forEachIndexed { idx, topic ->
        val selected = uiState.selectedTopic == topic
        FilterChip(
          selected = selected,
          onClick = { onSelectTopic(topic) },
          label = { Text(topic, fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = QuizZonePalette.PurpleSoft,
            selectedLabelColor = QuizZonePalette.Purple
          ),
          modifier = Modifier.testTag("quiz_zone_topic_$idx")
        )
      }
    }

    // Question Count
    Text("Number of Questions", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = QuizZonePalette.TextPrimary)
    if (!hasMatches) {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = QuizZonePalette.RoseSoft),
        border = BorderStroke(1.dp, QuizZonePalette.Rose.copy(alpha = 0.35f)),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("quiz_zone_empty_filter_card")
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "No matching questions found",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = QuizZonePalette.Rose
          )
          Text(
            text = "There are no ${uiState.selectedDifficulty?.label ?: "matching"} questions under \"${uiState.selectedTopic}\". Please choose a different difficulty or topic.",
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
            Text("Reset to All Topics & Levels", fontWeight = FontWeight.Bold, color = QuizZonePalette.Rose)
          }
        }
      }
    } else {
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
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else QuizZonePalette.TextPrimary,
                maxLines = 1
              )
            }
          }
        }
      }
    }

    // Random Selection & Countdown Timer Preview
    Card(
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = QuizZonePalette.SoftSurface),
      border = BorderStroke(1.dp, QuizZonePalette.Border)
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
            Icon(Icons.Default.Shuffle, contentDescription = null, tint = QuizZonePalette.Purple)
            Column(modifier = Modifier.weight(1f)) {
              Text("Random Question Selection", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = QuizZonePalette.TextPrimary)
              Text("Shuffles questions from the category pool", fontSize = 11.5.sp, color = QuizZonePalette.TextSecondary)
            }
          }
          Switch(
            checked = uiState.randomizeQuestions,
            onCheckedChange = onToggleRandomize,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = QuizZonePalette.Purple),
            modifier = Modifier.testTag("quiz_zone_randomize_switch")
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Default.Timer, contentDescription = null, tint = QuizZonePalette.Blue)
          Text(
            text = if (hasMatches) {
              val prefix = if (uiState.selectedDifficulty == null) "Estimated Timer" else "Countdown Timer"
              "$prefix: ${formatSeconds(estimatedSeconds)} for ${uiState.requestedCount} question${if (uiState.requestedCount == 1) "" else "s"}"
            } else {
              "Countdown Timer: Select a filter with available questions"
            },
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = QuizZonePalette.TextPrimary
          )
        }
      }
    }

    if (uiState.statusMessage != null && hasMatches) {
      Text(uiState.statusMessage, color = QuizZonePalette.Rose, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
    }

    Spacer(Modifier.height(4.dp))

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
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold
      )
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
    color = if (selected) accent else QuizZonePalette.SoftSurface,
    border = BorderStroke(1.dp, if (selected) accent else QuizZonePalette.Border),
    modifier = modifier
      .defaultMinSize(minHeight = 48.dp)
      .clip(RoundedCornerShape(12.dp))
      .clickable(onClick = onClick)
      .testTag(testTag)
  ) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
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
