package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HomeTopicItem
import com.example.model.Screen
import com.example.model.TopicCategory
import com.example.ui.components.PbrainAdaptiveWorkspace
import com.example.ui.components.PbrainLogoMark
import com.example.ui.components.TopicCard
import com.example.ui.components.pbrainHeaderLogoSize
import com.example.ui.theme.isPbrainDarkTheme
import com.example.ui.theme.pbrainAdaptiveAccent
import com.example.ui.theme.pbrainSuccessAccent
import com.example.ui.viewmodel.PbrainUiState
import com.example.ui.viewmodel.PbrainViewModel

private enum class LearnSkillTier(
  val id: String,
  val label: String,
  val subtitle: String,
  val accent: Color,
  val icon: ImageVector
) {
  ALL(
    id = "all",
    label = "All Levels",
    subtitle = "Complete structured roadmap across all tracks",
    accent = Color(0xFF2563EB),
    icon = Icons.AutoMirrored.Filled.MenuBook
  ),
  BASIC(
    id = "basic",
    label = "Basic",
    subtitle = "Syntax, variables, loops, arrays & CLI essentials",
    accent = Color(0xFF2563EB),
    icon = Icons.Default.School
  ),
  INTERMEDIATE(
    id = "intermediate",
    label = "Intermediate",
    subtitle = "OOP, STL, Collections, DSA trees, statistics & interviews",
    accent = Color(0xFF4F46E5),
    icon = Icons.Default.Code
  ),
  ADVANCED(
    id = "advanced",
    label = "Advanced",
    subtitle = "Machine Learning, GenAI transformers, system security & DP",
    accent = Color(0xFF7C3AED),
    icon = Icons.Default.RocketLaunch
  )
}

private fun classifyTopicTier(topic: HomeTopicItem): LearnSkillTier {
  return when (topic.id) {
    "lang_c", "lang_python", "lang_html_css", "linux" -> LearnSkillTier.BASIC
    "lang_cpp", "lang_java", "r_programming", "data_science", "dsa", "campus_prep" -> LearnSkillTier.INTERMEDIATE
    "machine_learning", "ai", "cyber_security" -> LearnSkillTier.ADVANCED
    else -> LearnSkillTier.INTERMEDIATE
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnScreen(
  viewModel: PbrainViewModel,
  uiState: PbrainUiState,
  modifier: Modifier = Modifier
) {
  val filters = listOf("All", "Languages", "DSA", "Data & AI", "Systems & Career")
  var selectedTier by rememberSaveable { mutableStateOf(LearnSkillTier.ALL) }

  val categoryFilteredTopics = remember(viewModel.allTopics, uiState.activeLearnFilter) {
    viewModel.allTopics.filter { topic ->
      when (uiState.activeLearnFilter) {
        "Languages" -> topic.category == TopicCategory.PROGRAMMING_LANGUAGES
        "DSA" -> topic.category == TopicCategory.DSA
        "Data & AI" -> topic.category in listOf(
          TopicCategory.R_PROGRAMMING,
          TopicCategory.DATA_SCIENCE,
          TopicCategory.MACHINE_LEARNING,
          TopicCategory.ARTIFICIAL_INTELLIGENCE
        )
        "Systems & Career" -> topic.category in listOf(
          TopicCategory.LINUX,
          TopicCategory.CAMPUS_INTERVIEW_PREP,
          TopicCategory.DSA
        )
        else -> true
      }
    }
  }

  val filteredTopics = remember(categoryFilteredTopics, selectedTier) {
    if (selectedTier == LearnSkillTier.ALL) {
      categoryFilteredTopics
    } else {
      categoryFilteredTopics.filter { classifyTopicTier(it) == selectedTier }
    }
  }

  val totalTopicsCount = viewModel.allTopics.size.coerceAtLeast(1)
  val completedCount = uiState.completedTopicIds.size
  val totalLessons = remember(viewModel.allTopics) {
    viewModel.allTopics.sumOf { it.totalLessons }
  }
  val animatedCompletion by animateFloatAsState(
    targetValue = (completedCount.toFloat() / totalTopicsCount.toFloat()).coerceIn(0f, 1f),
    animationSpec = tween(durationMillis = 450),
    label = "learn_completion_progress"
  )

  PbrainAdaptiveWorkspace(
    currentScreen = uiState.currentScreen,
    onNavigate = { viewModel.navigateFromBottomBar(it) },
    modifier = modifier.fillMaxSize()
  ) { widthClass, _, bottomBar ->
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      topBar = {
        TopAppBar(
          title = {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              PbrainLogoMark(
                size = pbrainHeaderLogoSize(widthClass),
                modifier = Modifier.testTag("learn_header_logo")
              )
              Column {
                Text(
                  text = "Learn & Curriculum",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Text(
                  text = "Basic • Intermediate • Advanced",
                  style = MaterialTheme.typography.labelSmall,
                  fontSize = 10.5.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
            }
          },
          navigationIcon = {
            IconButton(
              onClick = { viewModel.navigateBack() },
              modifier = Modifier.testTag("learn_back_button")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back"
              )
            }
          },
          actions = {
            TextButton(
              onClick = { viewModel.navigateTo(Screen.CodePlayground()) },
              modifier = Modifier.testTag("learn_open_compiler_button")
            ) {
              Icon(
                imageVector = Icons.Default.Terminal,
                contentDescription = "Open Code Compiler",
                tint = MaterialTheme.colorScheme.primary
              )
              Text(
                text = " Compiler",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
              )
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
            actionIconContentColor = MaterialTheme.colorScheme.primary
          )
        )
      },
      bottomBar = bottomBar
    ) { paddingValues ->
      val listState = rememberLazyListState()
      BoxWithConstraints(
        modifier = Modifier
          .fillMaxSize()
          .padding(paddingValues),
        contentAlignment = Alignment.TopCenter
      ) {
        val columns = when {
          maxWidth >= 1060.dp -> 3
          maxWidth >= 660.dp -> 2
          else -> 1
        }
        val topicRows = filteredTopics.chunked(columns)

        LazyColumn(
          state = listState,
          modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 1200.dp)
            .testTag("learn_topics_list"),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          // 1. Compact Overview + Skill Tier Switcher Banner
          item {
            LearnCurriculumHeroCard(
              completedCount = completedCount,
              totalCount = viewModel.allTopics.size,
              totalLessons = totalLessons,
              progressFraction = animatedCompletion,
              selectedTier = selectedTier,
              onSelectTier = { selectedTier = it }
            )
          }

          // 2. Category Filter Chips
          item {
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
            ) {
              filters.forEach { filter ->
                val selected = uiState.activeLearnFilter == filter
                FilterChip(
                  selected = selected,
                  onClick = { viewModel.onLearnFilterSelected(filter) },
                  label = {
                    Text(
                      text = filter,
                      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                  },
                  shape = RoundedCornerShape(20.dp),
                  colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                  )
                )
              }
            }
          }

          // 3. Responsive Multi-Column Topic Grid
          if (topicRows.isEmpty()) {
            item {
              Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
              ) {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  Text(
                    text = "No courses match both '${uiState.activeLearnFilter}' and '${selectedTier.label}'",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                  TextButton(onClick = {
                    selectedTier = LearnSkillTier.ALL
                    viewModel.onLearnFilterSelected("All")
                  }) {
                    Text("Show All Courses")
                  }
                }
              }
            }
          } else {
            items(
              items = topicRows,
              key = { row -> row.joinToString("_") { it.id } }
            ) { rowTopics ->
              if (columns == 1) {
                val topic = rowTopics.first()
                TopicCard(
                  topic = topic,
                  isCompleted = uiState.completedTopicIds.contains(topic.id),
                  isBookmarked = uiState.bookmarkedTopicIds.contains(topic.id),
                  onTopicClick = { viewModel.openTopic(topic) },
                  onBookmarkClick = { viewModel.toggleTopicBookmarked(topic.id) }
                )
              } else {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                  rowTopics.forEach { topic ->
                    Box(modifier = Modifier.weight(1f)) {
                      TopicCard(
                        topic = topic,
                        isCompleted = uiState.completedTopicIds.contains(topic.id),
                        isBookmarked = uiState.bookmarkedTopicIds.contains(topic.id),
                        onTopicClick = { viewModel.openTopic(topic) },
                        onBookmarkClick = { viewModel.toggleTopicBookmarked(topic.id) }
                      )
                    }
                  }
                  repeat(columns - rowTopics.size) {
                    Spacer(modifier = Modifier.weight(1f))
                  }
                }
              }
            }
          }

          // 4. Organized Basic, Intermediate & Advanced Learning Zones + Study Guide
          item {
            OrganizedSkillTiersSection(
              allTopics = viewModel.allTopics,
              completedTopicIds = uiState.completedTopicIds,
              selectedTier = selectedTier,
              onSelectTier = { selectedTier = it },
              onOpenTopic = { viewModel.openTopic(it) }
            )
          }

          item {
            LearnInformationZoneCard(
              onOpenDsa = { viewModel.navigateTo(Screen.DsaCourse()) },
              onOpenPractice = { viewModel.navigateTo(Screen.CodingPractice()) }
            )
          }
        }
      }
    }
  }
}

@Composable
private fun LearnCurriculumHeroCard(
  completedCount: Int,
  totalCount: Int,
  totalLessons: Int,
  progressFraction: Float,
  selectedTier: LearnSkillTier,
  onSelectTier: (LearnSkillTier) -> Unit
) {
  val isDark = isPbrainDarkTheme()
  val headerGradient = if (isDark) {
    listOf(Color(0xFF1E293B), Color(0xFF172554))
  } else {
    listOf(Color(0xFFEFF6FF), Color(0xFFF5F3FF))
  }

  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 2.dp),
    modifier = Modifier
      .fillMaxWidth()
      .animateContentSize()
      .testTag("learn_overview_card")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(Brush.linearGradient(headerGradient))
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Structured Learning Tracks",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "$totalCount Courses • $totalLessons Lessons • $completedCount Completed",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.primaryContainer
        ) {
          Text(
            text = "${(progressFraction * 100).toInt()}%",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
          )
        }
      }

      LinearProgressIndicator(
        progress = { progressFraction },
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        strokeCap = StrokeCap.Round,
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(RoundedCornerShape(4.dp))
      )

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        LearnSkillTier.entries.forEach { tier ->
          val active = selectedTier == tier
          val resolvedAccent = pbrainAdaptiveAccent(tier.accent)
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (active) resolvedAccent else MaterialTheme.colorScheme.surface,
            border = BorderStroke(
              1.dp,
              if (active) resolvedAccent else MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier
              .defaultMinSize(minHeight = 40.dp)
              .clip(RoundedCornerShape(12.dp))
              .clickable { onSelectTier(tier) }
              .testTag("learn_tier_${tier.id}")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Icon(
                imageVector = tier.icon,
                contentDescription = null,
                tint = if (active) Color.White else resolvedAccent,
                modifier = Modifier.size(15.dp)
              )
              Text(
                text = tier.label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
              )
            }
          }
        }
      }

      AnimatedVisibility(visible = selectedTier != LearnSkillTier.ALL) {
        Text(
          text = selectedTier.subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}

@Composable
private fun OrganizedSkillTiersSection(
  allTopics: List<HomeTopicItem>,
  completedTopicIds: Set<String>,
  selectedTier: LearnSkillTier,
  onSelectTier: (LearnSkillTier) -> Unit,
  onOpenTopic: (HomeTopicItem) -> Unit
) {
  val tiers = remember {
    listOf(LearnSkillTier.BASIC, LearnSkillTier.INTERMEDIATE, LearnSkillTier.ADVANCED)
  }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 4.dp)
      .testTag("learn_skill_tiers_section"),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    Text(
      text = "Learning Progression: Basic -> Intermediate -> Advanced",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurface
    )

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
      if (maxWidth >= 760.dp) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          tiers.forEach { tier ->
            SkillTierBreakdownCard(
              tier = tier,
              topics = allTopics.filter { classifyTopicTier(it) == tier },
              completedTopicIds = completedTopicIds,
              isHighlighted = selectedTier == tier,
              onTierClick = { onSelectTier(if (selectedTier == tier) LearnSkillTier.ALL else tier) },
              onOpenTopic = onOpenTopic,
              modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
            )
          }
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          tiers.forEach { tier ->
            SkillTierBreakdownCard(
              tier = tier,
              topics = allTopics.filter { classifyTopicTier(it) == tier },
              completedTopicIds = completedTopicIds,
              isHighlighted = selectedTier == tier,
              onTierClick = { onSelectTier(if (selectedTier == tier) LearnSkillTier.ALL else tier) },
              onOpenTopic = onOpenTopic
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SkillTierBreakdownCard(
  tier: LearnSkillTier,
  topics: List<HomeTopicItem>,
  completedTopicIds: Set<String>,
  isHighlighted: Boolean,
  onTierClick: () -> Unit,
  onOpenTopic: (HomeTopicItem) -> Unit,
  modifier: Modifier = Modifier
) {
  val accent = pbrainAdaptiveAccent(tier.accent)
  val success = pbrainSuccessAccent()
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(
      width = if (isHighlighted) 1.5.dp else 1.dp,
      color = if (isHighlighted) accent else MaterialTheme.colorScheme.outlineVariant
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
    modifier = modifier
      .fillMaxWidth()
      .clickable { onTierClick() }
      .testTag("learn_tier_card_${tier.id}")
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Box(
            modifier = Modifier
              .size(34.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = tier.icon,
              contentDescription = null,
              tint = accent,
              modifier = Modifier.size(18.dp)
            )
          }
          Column {
            Text(
              text = "${tier.label} Topics",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "${topics.size} Modules",
              style = MaterialTheme.typography.labelSmall,
              color = accent,
              fontWeight = FontWeight.SemiBold
            )
          }
        }
      }

      Text(
        text = tier.subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
      )

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        topics.forEach { topic ->
          val done = completedTopicIds.contains(topic.id)
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .clickable { onOpenTopic(topic) }
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = topic.title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              if (done) {
                Icon(
                  imageVector = Icons.Default.CheckCircle,
                  contentDescription = "Completed",
                  tint = success,
                  modifier = Modifier.size(15.dp)
                )
              } else {
                Text(
                  text = "${topic.totalLessons}L",
                  style = MaterialTheme.typography.labelSmall,
                  color = accent,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun LearnInformationZoneCard(
  onOpenDsa: () -> Unit,
  onOpenPractice: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("learn_study_guide_card")
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Icon(
          imageVector = Icons.Default.Lightbulb,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary
        )
        Text(
          text = "PBrain Information & Learning Workflow",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
      }
      Text(
        text = "1. Learn core theory inside the Information Zone -> 2. Trace algorithms visually in DSA Studio -> 3. Validate solutions in the live Compiler & Practice Zone.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier
            .weight(1f)
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable { onOpenDsa() }
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
          ) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "DSA Course Hub",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimaryContainer
            )
          }
        }
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.secondaryContainer,
          modifier = Modifier
            .weight(1f)
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable { onOpenPractice() }
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
          ) {
            Icon(
              imageVector = Icons.Default.Code,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Practice Zone",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSecondaryContainer
            )
          }
        }
      }
    }
  }
}
