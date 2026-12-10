package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Web
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HtmlCssTech
import com.example.ui.viewmodel.HtmlCssCourseUiState
import com.example.ui.viewmodel.HtmlCssCourseViewModel

@Composable
fun HtmlCssProjectsTab(
  viewModel: HtmlCssCourseViewModel,
  uiState: HtmlCssCourseUiState,
  modifier: Modifier = Modifier
) {
  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("hc_projects_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF881337)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.RocketLaunch, contentDescription = null, tint = Color(0xFFFDE047), modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "10 Combined HTML5 + CSS3 Mini Projects",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = Color.White
            )
          }
          Text(
            text = "Build complete webpages combining semantic HTML and modern CSS Grid/Flexbox. Open any project directly inside the Live Browser Preview.",
            fontSize = 13.sp,
            color = Color(0xFFFFE4E6)
          )
          Text(
            text = "Completed: ${uiState.progress.completedProjectIds.size} / ${viewModel.miniProjects.size} Projects",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFDE047)
          )
        }
      }
    }

    items(viewModel.miniProjects, key = { it.id }) { project ->
      val expanded = uiState.selectedProjectId == project.id || (uiState.selectedProjectId == null && project.number == 1)
      val isDone = uiState.progress.completedProjectIds.contains(project.id)

      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, if (expanded) Color(0xFFE11D48) else Color(0xFFE2E8F0)),
        modifier = Modifier
          .fillMaxWidth()
          .clickable { viewModel.selectProject(if (expanded) "__none__" else project.id) }
          .testTag("hc_proj_card_${project.number}")
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
              Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFFFE4E6)) {
                Text(
                  text = "Project #${project.number} • ${project.difficulty}",
                  fontSize = 10.5.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF9F1239),
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(project.title, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Color(0xFF0F172A))
              Text(project.description, fontSize = 13.sp, color = Color(0xFF475569), lineHeight = 18.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
              if (isDone) {
                Icon(Icons.Default.CheckCircle, contentDescription = "Project completed", tint = Color(0xFF059669), modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
              }
              Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = Color(0xFF64748B)
              )
            }
          }

          if (expanded) {
            HorizontalDivider(color = Color(0xFFF1F5F9))

            Text("Requirements Checklist", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
            project.requirements.forEach { req ->
              Text("✓ $req", fontSize = 12.5.sp, color = Color(0xFF334155))
            }

            HtmlCssDarkCodeCard(label = "Complete HTML (index.html)", code = project.htmlCode, tech = HtmlCssTech.HTML)
            HtmlCssDarkCodeCard(label = "Complete CSS (styles.css)", code = project.cssCode, tech = HtmlCssTech.CSS)

            Surface(
              shape = RoundedCornerShape(10.dp),
              color = Color(0xFFECFDF5),
              border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(10.dp)) {
                Text("Expected Browser Preview", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF065F46))
                Text(project.expectedPreview, fontSize = 12.5.sp, color = Color(0xFF064E3B))
              }
            }

            Text("Step-by-Step Build Explanation", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
            project.stepByStepExplanation.forEachIndexed { idx, step ->
              Text("${idx + 1}. $step", fontSize = 12.5.sp, color = Color(0xFF334155))
            }

            Text("How to Customize", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF9F1239))
            project.howToCustomize.forEach { tip ->
              Text("• $tip", fontSize = 12.5.sp, color = Color(0xFF475569))
            }

            Text("Real-World Usage: ${project.realWorldUsage}", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1E293B))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              OutlinedButton(
                onClick = { viewModel.toggleProjectCompleted(project.id) },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .weight(1f)
                  .testTag("hc_proj_done_btn_${project.number}")
              ) {
                Icon(
                  imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                  contentDescription = null,
                  tint = if (isDone) Color(0xFF059669) else Color(0xFF64748B),
                  modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isDone) "Completed" else "Mark Complete", fontSize = 12.sp)
              }
              Button(
                onClick = {
                  viewModel.openInLiveEditor(
                    title = project.title,
                    html = project.htmlCode,
                    css = project.cssCode
                  )
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .weight(1.3f)
                  .testTag("hc_proj_open_editor_${project.number}")
              ) {
                Icon(Icons.Default.Web, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Open in Live Preview", fontSize = 12.sp, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }
    }
  }
}
