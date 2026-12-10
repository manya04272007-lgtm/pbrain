package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GlobalCourseSearchRepository
import com.example.model.GlobalSearchCourseFilter
import com.example.model.GlobalSearchResponse
import com.example.model.GlobalSearchResult
import com.example.model.HomeTopicItem
import com.example.ui.theme.pbrainAdaptiveAccent

@Composable
fun GlobalSearchResultsSection(
  searchResponse: GlobalSearchResponse,
  matchingTopLevelTopics: List<HomeTopicItem>,
  completedTopicIds: Set<String>,
  bookmarkedTopicIds: Set<String>,
  onFilterSelected: (GlobalSearchCourseFilter) -> Unit,
  onClearSearch: () -> Unit,
  onSelectSuggestion: (String) -> Unit,
  onTopicClick: (HomeTopicItem) -> Unit,
  onBookmarkTopicClick: (String) -> Unit,
  onResultClick: (GlobalSearchResult) -> Unit,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .testTag("global_search_results_section"),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    // Summary Header
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Search Results (${searchResponse.totalMatchesInFilter})",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.testTag("global_search_count_text")
        )
        Text(
          text = if (searchResponse.activeFilter == GlobalSearchCourseFilter.ALL) {
            "Matched across all programming & Data Science courses"
          } else {
            "Filtered to ${searchResponse.activeFilter.label} • ${searchResponse.totalMatchesAcrossAllCourses} total across courses"
          },
          fontSize = 11.5.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
      Box(
        modifier = Modifier
          .defaultMinSize(minHeight = 48.dp)
          .clip(RoundedCornerShape(10.dp))
          .clickable { onClearSearch() }
          .padding(horizontal = 12.dp, vertical = 8.dp)
          .testTag("global_search_clear_text_button"),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = "Clear",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.SemiBold
        )
      }
    }

    // Course Filter Chips (only show All + courses with matches or active filter)
    val visibleFilters = GlobalSearchCourseFilter.entries.filter { filter ->
      filter == GlobalSearchCourseFilter.ALL ||
        filter == searchResponse.activeFilter ||
        (searchResponse.countsByFilter[filter] ?: 0) > 0
    }
    if (visibleFilters.size > 1) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = 16.dp)
          .testTag("global_search_filter_row"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        visibleFilters.forEach { filter ->
          val count = if (filter == GlobalSearchCourseFilter.ALL) {
            searchResponse.totalMatchesAcrossAllCourses
          } else {
            searchResponse.countsByFilter[filter] ?: 0
          }
          val isSelected = searchResponse.activeFilter == filter
          FilterChip(
            selected = isSelected,
            onClick = { onFilterSelected(filter) },
            label = {
              Text(
                text = "${filter.label} ($count)",
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
            ),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("global_search_filter_${filter.name.lowercase()}")
          )
        }
      }
    }

    val hasAnyContent =
      (searchResponse.activeFilter == GlobalSearchCourseFilter.ALL && matchingTopLevelTopics.isNotEmpty()) ||
        searchResponse.results.isNotEmpty()

    if (!hasAnyContent) {
      GlobalEmptySearchCard(
        query = searchResponse.query,
        activeFilter = searchResponse.activeFilter,
        hasMatchesInOtherCourses = searchResponse.totalMatchesAcrossAllCourses > 0,
        onResetFilter = { onFilterSelected(GlobalSearchCourseFilter.ALL) },
        onSelectSuggestion = onSelectSuggestion,
        modifier = Modifier.padding(horizontal = 16.dp)
      )
    } else {
      // Top-level matching Course Overview cards when viewing ALL
      if (searchResponse.activeFilter == GlobalSearchCourseFilter.ALL && matchingTopLevelTopics.isNotEmpty()) {
        Text(
          text = "Matching Courses (${matchingTopLevelTopics.size})",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(horizontal = 16.dp)
        )
        matchingTopLevelTopics.forEach { topic ->
          TopicCard(
            topic = topic,
            isCompleted = completedTopicIds.contains(topic.id),
            isBookmarked = bookmarkedTopicIds.contains(topic.id),
            onTopicClick = { onTopicClick(topic) },
            onBookmarkClick = { onBookmarkTopicClick(topic.id) },
            modifier = Modifier.padding(horizontal = 16.dp)
          )
        }
      }

      if (searchResponse.results.isNotEmpty()) {
        Text(
          text = "Matching Lessons & Topics (${searchResponse.totalMatchesInFilter})",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(horizontal = 16.dp)
        )
        searchResponse.results.forEach { result ->
          GlobalSearchResultCard(
            result = result,
            onClick = { onResultClick(result) },
            modifier = Modifier.padding(horizontal = 16.dp)
          )
        }
        if (searchResponse.totalMatchesInFilter > searchResponse.results.size) {
          Text(
            text = "Showing top ${searchResponse.results.size} of ${searchResponse.totalMatchesInFilter} matches. Add more keywords or select a course filter to narrow results.",
            fontSize = 11.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 24.dp, vertical = 4.dp)
          )
        }
      }
    }
  }
}

@Composable
fun GlobalSearchResultCard(
  result: GlobalSearchResult,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val accentColor = pbrainAdaptiveAccent(Color(result.accentColorHex))
  Card(
    modifier = modifier
      .fillMaxWidth()
      .defaultMinSize(minHeight = 48.dp)
      .clip(RoundedCornerShape(16.dp))
      .clickable { onClick() }
      .testTag("global_search_result_${result.id}"),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(42.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(accentColor.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.MenuBook,
          contentDescription = result.courseName,
          tint = accentColor,
          modifier = Modifier.size(22.dp)
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = accentColor.copy(alpha = 0.14f)
          ) {
            Text(
              text = result.badgeLabel,
              fontSize = 10.5.sp,
              fontWeight = FontWeight.Bold,
              color = accentColor,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
            )
          }
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
          ) {
            Text(
              text = result.matchedHint,
              fontSize = 10.sp,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(5.dp))

        Text(
          text = result.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )

        if (result.snippet.isNotBlank()) {
          Spacer(modifier = Modifier.height(3.dp))
          Text(
            text = result.snippet,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
          )
        }
      }

      Spacer(modifier = Modifier.width(6.dp))

      Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = "Open ${result.title}",
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp)
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GlobalEmptySearchCard(
  query: String,
  activeFilter: GlobalSearchCourseFilter,
  hasMatchesInOtherCourses: Boolean,
  onResetFilter: () -> Unit,
  onSelectSuggestion: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    modifier = modifier
      .fillMaxWidth()
      .padding(vertical = 8.dp)
      .testTag("empty_search_card"),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Icon(
        imageVector = Icons.Default.SearchOff,
        contentDescription = "No results",
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(42.dp)
      )
      Text(
        text = if (hasMatchesInOtherCourses && activeFilter != GlobalSearchCourseFilter.ALL) {
          "No results for \"$query\" in ${activeFilter.label}"
        } else {
          "No topics or keywords found for \"$query\""
        },
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center
      )
      Text(
        text = if (hasMatchesInOtherCourses && activeFilter != GlobalSearchCourseFilter.ALL) {
          "Switch back to All courses to view matching lessons from other tracks."
        } else {
          "Try searching a keyword or tap one of the popular topics below:"
        },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
      )
      if (hasMatchesInOtherCourses && activeFilter != GlobalSearchCourseFilter.ALL) {
        OutlinedButton(
          onClick = onResetFilter,
          colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("global_search_reset_filter_button")
        ) {
          Text("Show Results in All Courses")
        }
      } else {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
          verticalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          GlobalCourseSearchRepository.popularKeywordSuggestions.take(6).forEach { keyword ->
            AssistChip(
              onClick = { onSelectSuggestion(keyword) },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Default.Search,
                  contentDescription = null,
                  modifier = Modifier.size(14.dp)
                )
              },
              label = { Text(keyword, fontSize = 12.sp) },
              colors = AssistChipDefaults.assistChipColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                labelColor = MaterialTheme.colorScheme.onSurface
              ),
              modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("search_suggestion_${keyword.lowercase().replace(" ", "_")}")
            )
          }
        }
      }
    }
  }
}
