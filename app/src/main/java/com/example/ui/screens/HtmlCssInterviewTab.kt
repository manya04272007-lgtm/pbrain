package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Web
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HtmlCssInterviewCategory
import com.example.model.HtmlCssTech
import com.example.ui.viewmodel.HtmlCssCourseUiState
import com.example.ui.viewmodel.HtmlCssCourseViewModel

@Composable
fun HtmlCssInterviewTab(
  viewModel: HtmlCssCourseViewModel,
  uiState: HtmlCssCourseUiState,
  modifier: Modifier = Modifier
) {
  val filtered = remember(
    uiState.selectedInterviewTech,
    uiState.selectedInterviewCategory,
    uiState.interviewSearchQuery,
    viewModel.allInterviewQuestions
  ) {
    viewModel.filteredInterviewQuestions()
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("hc_interview_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    item {
      OutlinedTextField(
        value = uiState.interviewSearchQuery,
        onValueChange = { viewModel.onInterviewSearchChange(it) },
        placeholder = { Text("Search ${viewModel.allInterviewQuestions.size} HTML & CSS interview Q&As...", fontSize = 13.sp, maxLines = 1) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search interview questions", tint = Color(0xFF64748B)) },
        trailingIcon = {
          if (uiState.interviewSearchQuery.isNotEmpty()) {
            IconButton(onClick = { viewModel.onInterviewSearchChange("") }) {
              Icon(Icons.Default.Close, contentDescription = "Clear search", tint = Color(0xFF64748B))
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = Color.White,
          unfocusedContainerColor = Color.White,
          focusedBorderColor = Color(0xFFE11D48),
          unfocusedBorderColor = Color(0xFFE2E8F0)
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("hc_interview_search_input")
      )
    }

    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        FilterChip(
          selected = uiState.selectedInterviewTech == null,
          onClick = { viewModel.selectInterviewTech(null) },
          label = { Text("All (${viewModel.allInterviewQuestions.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFFFE4E6), selectedLabelColor = Color(0xFF9F1239)),
          modifier = Modifier.testTag("hc_int_tech_all")
        )
        HtmlCssTech.entries.forEach { tech ->
          FilterChip(
            selected = uiState.selectedInterviewTech == tech,
            onClick = { viewModel.selectInterviewTech(tech) },
            label = { Text("${tech.label} (100)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFFFE4E6), selectedLabelColor = Color(0xFF9F1239)),
            modifier = Modifier.testTag("hc_int_tech_${tech.name.lowercase()}")
          )
        }
      }
    }

    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        FilterChip(
          selected = uiState.selectedInterviewCategory == null,
          onClick = { viewModel.selectInterviewCategory(null) },
          label = { Text("All Topics", fontSize = 11.5.sp) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFDBEAFE), selectedLabelColor = Color(0xFF1E40AF)),
          modifier = Modifier.testTag("hc_int_cat_all")
        )
        HtmlCssInterviewCategory.entries.forEach { cat ->
          FilterChip(
            selected = uiState.selectedInterviewCategory == cat,
            onClick = { viewModel.selectInterviewCategory(cat) },
            label = { Text(cat.label, fontSize = 11.5.sp) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFDBEAFE), selectedLabelColor = Color(0xFF1E40AF)),
            modifier = Modifier.testTag("hc_int_cat_${cat.name.lowercase()}")
          )
        }
      }
    }

    item {
      Text(
        text = "Showing ${filtered.size} questions • Tap any card to reveal full answer",
        fontSize = 12.sp,
        color = Color(0xFF475569)
      )
    }

    items(filtered, key = { it.id }) { item ->
      val expanded = uiState.expandedInterviewIds.contains(item.id)
      val techAccent = if (item.tech == HtmlCssTech.HTML) Color(0xFFE11D48) else Color(0xFF2563EB)
      val techBg = if (item.tech == HtmlCssTech.HTML) Color(0xFFFFE4E6) else Color(0xFFDBEAFE)

      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, if (expanded) techAccent else Color(0xFFE2E8F0)),
        modifier = Modifier
          .fillMaxWidth()
          .clickable { viewModel.toggleInterviewExpanded(item.id) }
          .testTag("hc_interview_card_${item.id}")
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(shape = RoundedCornerShape(6.dp), color = techBg) {
                  Text(
                    text = "${item.tech.label} #${item.number}",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = techAccent,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                  )
                }
                Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFF1F5F9)) {
                  Text(
                    text = item.category.label,
                    fontSize = 10.5.sp,
                    color = Color(0xFF475569),
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                  )
                }
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(item.question, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = Color(0xFF0F172A))
            }
            Icon(
              imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
              contentDescription = if (expanded) "Collapse answer" else "Expand answer",
              tint = Color(0xFF64748B)
            )
          }

          if (expanded) {
            HorizontalDivider(color = Color(0xFFF1F5F9))
            Text(item.answer, fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF334155))
            item.htmlSnippet?.let { html ->
              HtmlCssDarkCodeCard(label = "HTML Snippet", code = html, tech = HtmlCssTech.HTML)
            }
            item.cssSnippet?.let { css ->
              HtmlCssDarkCodeCard(label = "CSS Snippet", code = css, tech = HtmlCssTech.CSS)
            }
            if (!item.htmlSnippet.isNullOrBlank() || !item.cssSnippet.isNullOrBlank()) {
              OutlinedButton(
                onClick = {
                  viewModel.openInLiveEditor(
                    title = "Interview #${item.number}",
                    html = item.htmlSnippet ?: "<div class=\"box\">Demo Preview</div>",
                    css = item.cssSnippet ?: "body { font-family: sans-serif; padding: 16px; }"
                  )
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("hc_int_try_editor_${item.id}")
              ) {
                Icon(Icons.Default.Web, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Test Snippet in Live Preview", fontSize = 12.sp)
              }
            }
          }
        }
      }
    }
  }
}
