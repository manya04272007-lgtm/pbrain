package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.cppdb.CppLessonEntity
import com.example.data.cppdb.CppTierWithLessons
import com.example.model.CppLevel
import com.example.ui.components.CodeSnippetView
import com.example.ui.components.PbrainSearchBar
import com.example.ui.viewmodel.CppCurriculumUiState
import com.example.ui.viewmodel.CppLessonViewModel

object CppNavRoutes {
  const val TIER_OVERVIEW = "cpp_tier_overview"
  const val ARG_TIER_LEVEL = "tierLevel"
  const val ARG_LESSON_ID = "lessonId"
  const val TIER_LESSONS_PATTERN = "cpp_tier_lessons/{$ARG_TIER_LEVEL}"
  const val LESSON_DETAIL_PATTERN = "cpp_lesson_detail/{$ARG_LESSON_ID}"

  fun tierLessons(level: CppLevel): String = "cpp_tier_lessons/${level.name}"
  fun lessonDetail(lessonId: String): String = "cpp_lesson_detail/$lessonId"
}

@Composable
fun CppCurriculumNavHost(
  lessonViewModel: CppLessonViewModel,
  onTryInCompiler: (title: String, code: String, stdin: String) -> Unit,
  requestedTier: CppLevel? = null,
  requestedLessonId: String? = null,
  onConsumeExternalRequest: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  val navController = rememberNavController()
  val uiState by lessonViewModel.uiState.collectAsStateWithLifecycle()

  LaunchedEffect(requestedTier, requestedLessonId, uiState.isLoading) {
    if (uiState.isLoading) return@LaunchedEffect
    when {
      requestedLessonId != null -> {
        navController.navigate(CppNavRoutes.lessonDetail(requestedLessonId)) {
          popUpTo(CppNavRoutes.TIER_OVERVIEW) { inclusive = false }
          launchSingleTop = true
        }
        onConsumeExternalRequest()
      }

      requestedTier != null -> {
        navController.navigate(CppNavRoutes.tierLessons(requestedTier)) {
          popUpTo(CppNavRoutes.TIER_OVERVIEW) { inclusive = false }
          launchSingleTop = true
        }
        onConsumeExternalRequest()
      }
    }
  }

  NavHost(
    navController = navController,
    startDestination = CppNavRoutes.TIER_OVERVIEW,
    modifier = modifier
      .fillMaxSize()
      .testTag("cpp_curriculum_nav_host")
  ) {
    composable(route = CppNavRoutes.TIER_OVERVIEW) {
      CppTierOverviewScreen(
        uiState = uiState,
        onSearchQueryChange = lessonViewModel::onSearchQueryChanged,
        onToggleBookmarkedOnly = lessonViewModel::toggleBookmarkedOnly,
        onOpenTier = { level ->
          navController.navigate(CppNavRoutes.tierLessons(level))
        },
        onOpenLesson = { lessonId ->
          navController.navigate(CppNavRoutes.lessonDetail(lessonId))
        }
      )
    }

    composable(
      route = CppNavRoutes.TIER_LESSONS_PATTERN,
      arguments = listOf(navArgument(CppNavRoutes.ARG_TIER_LEVEL) { type = NavType.StringType })
    ) { backStackEntry ->
      val tierArg = backStackEntry.arguments?.getString(CppNavRoutes.ARG_TIER_LEVEL)
      val level = runCatching { CppLevel.valueOf(tierArg.orEmpty()) }.getOrDefault(CppLevel.BEGINNER)
      val tierLessons by lessonViewModel.observeLessonsForTier(level).collectAsStateWithLifecycle(initialValue = emptyList())
      val tierEntity = uiState.tiersWithLessons.find { it.tier.level == level }?.tier

      CppTierLessonsScreen(
        level = level,
        tierSubtitle = tierEntity?.subtitle.orEmpty(),
        accentColor = Color(tierEntity?.accentColorHex ?: 0xFF7C3AEDL),
        lessons = tierLessons,
        onNavigateBack = { navController.popBackStack() },
        onOpenLesson = { lessonId ->
          navController.navigate(CppNavRoutes.lessonDetail(lessonId))
        },
        onToggleCompleted = lessonViewModel::toggleLessonCompleted,
        onToggleBookmarked = lessonViewModel::toggleLessonBookmarked
      )
    }

    composable(
      route = CppNavRoutes.LESSON_DETAIL_PATTERN,
      arguments = listOf(navArgument(CppNavRoutes.ARG_LESSON_ID) { type = NavType.StringType })
    ) { backStackEntry ->
      val lessonId = backStackEntry.arguments?.getString(CppNavRoutes.ARG_LESSON_ID).orEmpty()
      LaunchedEffect(lessonId) {
        if (lessonId.isNotBlank()) {
          lessonViewModel.markLessonOpened(lessonId)
        }
      }
      val lessonEntity by lessonViewModel.observeLesson(lessonId).collectAsStateWithLifecycle(initialValue = null)
      val (prevId, nextId) = lessonViewModel.adjacentLessonIds(lessonId)

      CppRoomLessonDetailScreen(
        lesson = lessonEntity,
        selectedMcqOption = uiState.mcqSelections[lessonId],
        isMcqSubmitted = uiState.mcqSubmittedIds.contains(lessonId),
        hasPrevious = prevId != null,
        hasNext = nextId != null,
        onNavigateBack = { navController.popBackStack() },
        onToggleCompleted = { lessonViewModel.toggleLessonCompleted(lessonId) },
        onToggleBookmarked = { lessonViewModel.toggleLessonBookmarked(lessonId) },
        onSelectMcqOption = { idx -> lessonViewModel.selectMcqOption(lessonId, idx) },
        onSubmitMcq = { lessonViewModel.submitMcq(lessonId) },
        onTryInCompiler = { target ->
          onTryInCompiler(target.topicName, target.workingProgram, target.sampleStdin)
        },
        onOpenPrevious = {
          if (prevId != null) {
            navController.navigate(CppNavRoutes.lessonDetail(prevId)) {
              popUpTo(CppNavRoutes.lessonDetail(lessonId)) { inclusive = true }
            }
          }
        },
        onOpenNext = {
          if (nextId != null) {
            navController.navigate(CppNavRoutes.lessonDetail(nextId)) {
              popUpTo(CppNavRoutes.lessonDetail(lessonId)) { inclusive = true }
            }
          }
        }
      )
    }
  }
}

@Composable
private fun CppTierOverviewScreen(
  uiState: CppCurriculumUiState,
  onSearchQueryChange: (String) -> Unit,
  onToggleBookmarkedOnly: () -> Unit,
  onOpenTier: (CppLevel) -> Unit,
  onOpenLesson: (String) -> Unit
) {
  if (uiState.isLoading && uiState.tiersWithLessons.isEmpty()) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .testTag("cpp_nav_loading"),
      contentAlignment = Alignment.Center
    ) {
      CircularProgressIndicator(color = Color(0xFF7C3AED))
    }
    return
  }

  val isFiltering = uiState.searchQuery.isNotBlank() || uiState.showBookmarkedOnly

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .testTag("cpp_tier_overview_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      PbrainSearchBar(
        query = uiState.searchQuery,
        onQueryChange = onSearchQueryChange,
        placeholderText = "Search 82 C++ topics in Room DB..."
      )
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "C++ Content Tiers (${uiState.totalCompletedCount}/${uiState.totalLessonsCount} Completed)",
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
          color = Color(0xFF0F172A)
        )
        FilterChip(
          selected = uiState.showBookmarkedOnly,
          onClick = onToggleBookmarkedOnly,
          label = { Text("Bookmarked", fontSize = 12.sp) },
          leadingIcon = {
            Icon(
              imageVector = if (uiState.showBookmarkedOnly) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
              contentDescription = "Filter Bookmarked Lessons",
              modifier = Modifier.size(16.dp)
            )
          },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFFEDE9FE),
            selectedLabelColor = Color(0xFF5B21B6)
          ),
          modifier = Modifier.testTag("cpp_nav_bookmarks_filter")
        )
      }
    }

    val lastOpened = uiState.lastOpenedLesson
    if (!isFiltering && lastOpened != null) {
      item {
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = Color(0xFFEDE9FE)),
          border = BorderStroke(1.dp, Color(0xFFC4B5FD)),
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenLesson(lastOpened.id) }
            .testTag("cpp_nav_resume_card")
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "RESUME LAST LESSON • ${lastOpened.tierLevel.label.uppercase()}",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF5B21B6)
              )
              Spacer(modifier = Modifier.height(3.dp))
              Text(
                text = "${lastOpened.lessonNumber}. ${lastOpened.topicName}",
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E1B4B)
              )
            }
            Icon(
              imageVector = Icons.Default.PlayArrow,
              contentDescription = "Resume ${lastOpened.topicName}",
              tint = Color(0xFF5B21B6)
            )
          }
        }
      }
    }

    if (isFiltering) {
      val results = uiState.filteredSearchResults
      if (results.isEmpty()) {
        item {
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = if (uiState.showBookmarkedOnly && uiState.searchQuery.isBlank()) {
                "No bookmarked C++ lessons yet. Open any tier and tap the bookmark icon on a lesson."
              } else {
                "No C++ lessons match \"${uiState.searchQuery}\"."
              },
              fontSize = 13.5.sp,
              color = Color(0xFF64748B),
              modifier = Modifier.padding(16.dp)
            )
          }
        }
      } else {
        items(results, key = { it.id }) { lesson ->
          CompactLessonRowCard(
            lesson = lesson,
            onClick = { onOpenLesson(lesson.id) },
            modifier = Modifier.testTag("cpp_nav_search_result_${lesson.id}")
          )
        }
      }
    } else {
      items(uiState.tiersWithLessons, key = { it.tier.level.name }) { tierGroup ->
        CppTierCard(
          tierWithLessons = tierGroup,
          onClick = { onOpenTier(tierGroup.tier.level) }
        )
      }
    }

    item { Spacer(modifier = Modifier.height(16.dp)) }
  }
}

@Composable
private fun CppTierCard(
  tierWithLessons: CppTierWithLessons,
  onClick: () -> Unit
) {
  val tier = tierWithLessons.tier
  val accent = Color(tier.accentColorHex)
  val total = tierWithLessons.lessons.size
  val completed = tierWithLessons.completedCount
  val fraction = if (total > 0) (completed.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .testTag("cpp_nav_tier_${tier.level.name.lowercase()}")
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Surface(shape = RoundedCornerShape(8.dp), color = accent.copy(alpha = 0.12f)) {
          Text(
            text = "${tier.title.uppercase()} TIER",
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accent,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = "$completed / $total Lessons",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF334155)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = "Open ${tier.title} Tier",
            tint = Color(0xFF64748B)
          )
        }
      }
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = "${tier.title} C++ Curriculum",
        fontWeight = FontWeight.ExtraBold,
        fontSize = 16.sp,
        color = Color(0xFF0F172A)
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = tier.subtitle,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = Color(0xFF475569)
      )
      Spacer(modifier = Modifier.height(12.dp))
      LinearProgressIndicator(
        progress = { fraction },
        modifier = Modifier
          .fillMaxWidth()
          .height(7.dp)
          .clip(RoundedCornerShape(4.dp)),
        color = accent,
        trackColor = Color(0xFFE2E8F0)
      )
    }
  }
}

@Composable
private fun CompactLessonRowCard(
  lesson: CppLessonEntity,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
    modifier = modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFEDE9FE)) {
        Text(
          text = "#${lesson.lessonNumber}",
          fontWeight = FontWeight.Bold,
          fontSize = 12.sp,
          color = Color(0xFF5B21B6),
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = lesson.topicName,
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
          color = Color(0xFF0F172A)
        )
        Text(
          text = "${lesson.tierLevel.label} • ${lesson.introduction}",
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          fontSize = 12.sp,
          color = Color(0xFF64748B)
        )
      }
      if (lesson.isCompleted) {
        Icon(
          imageVector = Icons.Default.CheckCircle,
          contentDescription = "Completed",
          tint = Color(0xFF059669),
          modifier = Modifier.size(18.dp)
        )
      }
    }
  }
}

@Composable
private fun CppTierLessonsScreen(
  level: CppLevel,
  tierSubtitle: String,
  accentColor: Color,
  lessons: List<CppLessonEntity>,
  onNavigateBack: () -> Unit,
  onOpenLesson: (String) -> Unit,
  onToggleCompleted: (String) -> Unit,
  onToggleBookmarked: (String) -> Unit
) {
  val completed = lessons.count { it.isCompleted }
  val total = lessons.size
  val fraction = if (total > 0) (completed.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f

  Column(
    modifier = Modifier
      .fillMaxSize()
      .testTag("cpp_tier_lessons_screen")
  ) {
    Surface(color = Color.White, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
      Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(
            onClick = onNavigateBack,
            modifier = Modifier.testTag("cpp_nav_back_to_tiers")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back to C++ Tiers"
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "${level.label} C++ Lessons ($completed/$total)",
              fontWeight = FontWeight.ExtraBold,
              fontSize = 15.5.sp,
              color = Color(0xFF0F172A),
              modifier = Modifier.testTag("cpp_tier_lessons_header")
            )
            if (tierSubtitle.isNotBlank()) {
              Text(
                text = tierSubtitle,
                fontSize = 11.5.sp,
                color = Color(0xFF64748B),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
          progress = { fraction },
          modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(4.dp)),
          color = accentColor,
          trackColor = Color(0xFFE2E8F0)
        )
      }
    }

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .testTag("cpp_nav_tier_lesson_list"),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      items(lessons, key = { it.id }) { lesson ->
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = Color.White),
          border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenLesson(lesson.id) }
            .testTag("cpp_nav_lesson_card_${lesson.id}")
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Box(
              modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accentColor.copy(alpha = 0.12f)),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "${lesson.lessonNumber}",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = accentColor
              )
            }

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = lesson.topicName,
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp,
                color = Color(0xFF0F172A)
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = lesson.introduction,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = Color(0xFF64748B)
              )
            }

            IconButton(
              onClick = { onToggleBookmarked(lesson.id) },
              modifier = Modifier.testTag("cpp_nav_bookmark_${lesson.id}")
            ) {
              Icon(
                imageVector = if (lesson.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                contentDescription = if (lesson.isBookmarked) "Remove Bookmark" else "Bookmark Lesson",
                tint = if (lesson.isBookmarked) Color(0xFFD97706) else Color(0xFF94A3B8)
              )
            }

            IconButton(
              onClick = { onToggleCompleted(lesson.id) },
              modifier = Modifier.testTag("cpp_nav_complete_${lesson.id}")
            ) {
              Icon(
                imageVector = if (lesson.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = if (lesson.isCompleted) "Completed" else "Mark Lesson Completed",
                tint = if (lesson.isCompleted) Color(0xFF059669) else Color(0xFF94A3B8)
              )
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(16.dp)) }
    }
  }
}

@Composable
private fun CppRoomLessonDetailScreen(
  lesson: CppLessonEntity?,
  selectedMcqOption: Int?,
  isMcqSubmitted: Boolean,
  hasPrevious: Boolean,
  hasNext: Boolean,
  onNavigateBack: () -> Unit,
  onToggleCompleted: () -> Unit,
  onToggleBookmarked: () -> Unit,
  onSelectMcqOption: (Int) -> Unit,
  onSubmitMcq: () -> Unit,
  onTryInCompiler: (CppLessonEntity) -> Unit,
  onOpenPrevious: () -> Unit,
  onOpenNext: () -> Unit
) {
  if (lesson == null) {
    Box(
      modifier = Modifier.fillMaxSize(),
      contentAlignment = Alignment.Center
    ) {
      CircularProgressIndicator(color = Color(0xFF7C3AED))
    }
    return
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp)
      .testTag("cpp_lesson_detail_scroll"),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      OutlinedButton(
        onClick = onNavigateBack,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        modifier = Modifier.testTag("cpp_nav_back_from_detail")
      ) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("${lesson.tierLevel.label} Lessons", fontSize = 12.5.sp)
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = onToggleBookmarked,
          modifier = Modifier.testTag("cpp_nav_detail_bookmark_btn")
        ) {
          Icon(
            imageVector = if (lesson.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
            contentDescription = if (lesson.isBookmarked) "Remove Bookmark" else "Bookmark Lesson",
            tint = if (lesson.isBookmarked) Color(0xFFD97706) else Color(0xFF64748B)
          )
        }

        OutlinedButton(
          onClick = onToggleCompleted,
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
          modifier = Modifier.testTag("cpp_lesson_complete_btn")
        ) {
          Icon(
            imageVector = if (lesson.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
            contentDescription = "Mark Lesson Complete",
            tint = if (lesson.isCompleted) Color(0xFF059669) else Color(0xFF64748B),
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = if (lesson.isCompleted) "Done" else "Mark Done",
            fontSize = 11.5.sp,
            color = if (lesson.isCompleted) Color(0xFF059669) else Color(0xFF334155)
          )
        }
      }
    }

    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFEDE9FE)) {
          Text(
            text = "${lesson.tierLevel.label} • Lesson ${lesson.lessonNumber}",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF5B21B6),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
          )
        }

        Text(
          text = lesson.topicName,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.ExtraBold,
          color = Color(0xFF0F172A),
          modifier = Modifier.testTag("cpp_active_lesson_title")
        )

        HorizontalDivider(color = Color(0xFFF1F5F9))

        RoomLessonTextBlock(title = "1. Introduction", body = lesson.introduction)

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFF0F9FF),
          border = BorderStroke(1.dp, Color(0xFFBAE6FD)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Text(text = "2. Definition", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0369A1))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = lesson.definition, fontSize = 13.5.sp, lineHeight = 19.sp, color = Color(0xFF0F172A))
          }
        }

        RoomLessonTextBlock(title = "3. Detailed Explanation", body = lesson.detailedExplanation)

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(text = "4. Important Points", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
          lesson.importantPoints.forEach { pt ->
            Text(text = "• $pt", fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF334155))
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(text = "5. Syntax", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFF0F172A),
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = lesson.syntax,
              fontFamily = FontFamily.Monospace,
              fontSize = 12.sp,
              lineHeight = 17.sp,
              color = Color(0xFFE2E8F0),
              modifier = Modifier.padding(12.dp)
            )
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "6. Example & Complete Working C++ Program",
            fontWeight = FontWeight.Bold,
            fontSize = 13.5.sp,
            color = Color(0xFF0F172A)
          )
          Text(text = lesson.exampleSummary, fontSize = 13.sp, color = Color(0xFF475569))
          CodeSnippetView(code = lesson.workingProgram)
          Button(
            onClick = { onTryInCompiler(lesson) },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("cpp_lesson_try_compiler_btn")
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Try in C++ Compiler", fontWeight = FontWeight.Bold)
          }
        }

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFECFDF5),
          border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Text(text = "7. Expected Output", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF065F46))
            if (lesson.sampleStdin.isNotBlank()) {
              Text(
                text = "Sample Stdin: ${lesson.sampleStdin.replace("\n", " | ")}",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.5.sp,
                color = Color(0xFF047857)
              )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = lesson.expectedOutput,
              fontFamily = FontFamily.Monospace,
              fontSize = 12.5.sp,
              color = Color(0xFF064E3B)
            )
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(text = "8. Line-by-Line Code Explanation", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
          lesson.lineByLineExplanation.forEach { item ->
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = Color(0xFFF8FAFC),
              border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(10.dp)) {
                Text(
                  text = item.line,
                  fontFamily = FontFamily.Monospace,
                  fontSize = 11.5.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF1E40AF)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = item.explanation, fontSize = 12.5.sp, color = Color(0xFF334155))
              }
            }
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(text = "9. Real-World Applications", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
          lesson.realWorldApplications.forEach { app ->
            Text(text = "• $app", fontSize = 13.sp, color = Color(0xFF334155))
          }
        }

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFFEF2F2),
          border = BorderStroke(1.dp, Color(0xFFFECACA)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(text = "10. Common Errors to Avoid", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF991B1B))
            }
            lesson.commonErrors.forEach { err ->
              Text(text = "• $err", fontSize = 12.5.sp, color = Color(0xFF7F1D1D))
            }
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(text = "11. Practice Exercises", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
          lesson.practiceQuestions.forEachIndexed { idx, pq ->
            Text(text = "${idx + 1}. $pq", fontSize = 13.sp, color = Color(0xFF334155))
          }
        }

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color(0xFFF8FAFC),
          border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "12. Quick Lesson Check (MCQ)", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF5B21B6))
            Text(text = lesson.mcqQuestion, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0F172A))

            lesson.mcqOptions.forEachIndexed { idx, opt ->
              val picked = selectedMcqOption == idx
              val isCorrectOpt = idx == lesson.mcqCorrectIndex
              val bgColor = when {
                isMcqSubmitted && isCorrectOpt -> Color(0xFFECFDF5)
                isMcqSubmitted && picked && !isCorrectOpt -> Color(0xFFFEF2F2)
                picked -> Color(0xFFEDE9FE)
                else -> Color.White
              }
              val borderColor = when {
                isMcqSubmitted && isCorrectOpt -> Color(0xFF10B981)
                isMcqSubmitted && picked && !isCorrectOpt -> Color(0xFFEF4444)
                picked -> Color(0xFF7C3AED)
                else -> Color(0xFFE2E8F0)
              }

              Surface(
                shape = RoundedCornerShape(10.dp),
                color = bgColor,
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable(enabled = !isMcqSubmitted) { onSelectMcqOption(idx) }
                  .testTag("cpp_lesson_mcq_opt_$idx")
              ) {
                Text(
                  text = "${'A' + idx}. $opt",
                  fontSize = 13.sp,
                  color = Color(0xFF0F172A),
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
              }
            }

            if (!isMcqSubmitted) {
              Button(
                onClick = onSubmitMcq,
                enabled = selectedMcqOption != null,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                modifier = Modifier.testTag("cpp_lesson_mcq_submit")
              ) {
                Text("Check Answer", fontWeight = FontWeight.Bold)
              }
            } else {
              val correct = selectedMcqOption == lesson.mcqCorrectIndex
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (correct) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("cpp_lesson_mcq_feedback")
              ) {
                Text(
                  text = (if (correct) "Correct! " else "Incorrect. ") + lesson.mcqExplanation,
                  fontSize = 12.5.sp,
                  color = if (correct) Color(0xFF166534) else Color(0xFF991B1B),
                  modifier = Modifier.padding(10.dp)
                )
              }
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          OutlinedButton(
            onClick = onOpenPrevious,
            enabled = hasPrevious,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .weight(1f)
              .testTag("cpp_prev_lesson_button")
          ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Previous Lesson", fontSize = 12.5.sp)
          }
          Button(
            onClick = onOpenNext,
            enabled = hasNext,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .weight(1f)
              .testTag("cpp_next_lesson_button")
          ) {
            Text("Next Lesson", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(4.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
  }
}

@Composable
private fun RoomLessonTextBlock(title: String, body: String) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(text = title, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
    Text(text = body, fontSize = 13.5.sp, lineHeight = 20.sp, color = Color(0xFF334155))
  }
}
