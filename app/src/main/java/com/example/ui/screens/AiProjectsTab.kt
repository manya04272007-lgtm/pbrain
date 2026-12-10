package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AiPracticalProject
import com.example.ui.components.CodeSnippetView
import com.example.ui.components.PbrainSearchBar
import com.example.ui.viewmodel.AiCourseUiState
import com.example.ui.viewmodel.AiCourseViewModel

@Composable
fun AiProjectsTab(
  viewModel: AiCourseViewModel,
  uiState: AiCourseUiState,
  modifier: Modifier = Modifier
) {
  val query = uiState.projectSearchQuery.trim().lowercase()
  val filtered = remember(query, viewModel.practicalProjects) {
    if (query.isEmpty()) viewModel.practicalProjects
    else viewModel.practicalProjects.filter { p ->
      p.title.lowercase().contains(query) ||
        p.overview.lowercase().contains(query) ||
        p.objective.lowercase().contains(query) ||
        p.difficulty.lowercase().contains(query) ||
        p.requiredTechnologies.any { it.lowercase().contains(query) }
    }
  }

  val activeProject: AiPracticalProject = filtered.find { it.id == uiState.selectedProjectId }
    ?: filtered.firstOrNull()
    ?: viewModel.practicalProjects.first()

  val isCompleted = uiState.progress.completedProjectIds.contains(activeProject.id)
  val clipboardManager = LocalClipboardManager.current
  var copied by remember(activeProject.id) { mutableStateOf(false) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp)
      .testTag("ai_projects_scroll"),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    PbrainSearchBar(
      query = uiState.projectSearchQuery,
      onQueryChange = { viewModel.onProjectSearchChanged(it) },
      placeholderText = "Search ${viewModel.practicalProjects.size} AI Projects (e.g. Chatbot, RAG, Emotion, Fraud)...",
      modifier = Modifier.testTag("ai_projects_search")
    )

    if (filtered.isEmpty()) {
      Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
        Text("No AI projects match \"${uiState.projectSearchQuery}\".", color = Color(0xFF64748B), modifier = Modifier.padding(16.dp))
      }
    } else {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .testTag("ai_project_selector_row"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        filtered.forEach { proj ->
          val selected = proj.id == activeProject.id
          val done = uiState.progress.completedProjectIds.contains(proj.id)
          FilterChip(
            selected = selected,
            onClick = { viewModel.selectProject(proj.id) },
            leadingIcon = if (done) {
              { Icon(Icons.Default.CheckCircle, contentDescription = "Completed", tint = if (selected) Color.White else Color(0xFF059669), modifier = Modifier.size(16.dp)) }
            } else null,
            label = { Text("${proj.number}. ${proj.title}", fontSize = 12.sp) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = Color(0xFFD97706),
              selectedLabelColor = Color.White
            ),
            modifier = Modifier.testTag("ai_proj_chip_${proj.id}")
          )
        }
      }

      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFFEF3C7)) {
                  Text(
                    text = "AI Project #${activeProject.number}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFB45309),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                  )
                }
                Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFF1F5F9)) {
                  Text(
                    text = activeProject.difficulty,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF334155),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                  )
                }
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = activeProject.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF0F172A),
                modifier = Modifier.testTag("ai_active_project_title")
              )
            }
            OutlinedButton(
              onClick = { viewModel.toggleProjectCompleted(activeProject.id) },
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("ai_project_complete_btn")
            ) {
              Icon(
                imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = "Mark Project Done",
                tint = if (isCompleted) Color(0xFF059669) else Color(0xFF64748B),
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(if (isCompleted) "Done" else "Mark Done", fontSize = 11.5.sp)
            }
          }

          HorizontalDivider(color = Color(0xFFF1F5F9))

          AiProjectSection(title = "1. Project Overview", body = activeProject.overview)

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFFFFBEB),
            border = BorderStroke(1.dp, Color(0xFFFDE68A)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text("2. Project Objective", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFB45309))
              Text(activeProject.objective, fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF0F172A))
            }
          }

          AiProjectBulletList(title = "3. Required Technologies", items = activeProject.requiredTechnologies)
          AiProjectBulletList(title = "4. Required Libraries", items = activeProject.requiredLibraries)

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text("5. Dataset & Feature Schema", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF0F172A))
              Text(activeProject.datasetInfo, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF475569))
              Spacer(modifier = Modifier.height(4.dp))
              Text("6. System Architecture", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF4F46E5))
              Text(activeProject.architecture, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF334155))
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("7. Complete Python Implementation", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
            CodeSnippetView(code = activeProject.sourceCode)
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
              onClick = {
                clipboardManager.setText(AnnotatedString(activeProject.sourceCode))
                copied = true
              },
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.testTag("ai_project_copy_button")
            ) {
              Icon(Icons.Default.ContentCopy, contentDescription = "Copy project code", modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(if (copied) "Copied" else "Copy", fontWeight = FontWeight.SemiBold)
            }
            Button(
              onClick = {
                viewModel.openCodeInCompiler(
                  title = "Project #${activeProject.number}: ${activeProject.title}",
                  code = activeProject.sourceCode,
                  stdin = activeProject.sampleStdin
                )
              },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.weight(1f).testTag("ai_project_run_button")
            ) {
              Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Run Project in Python Compiler", fontWeight = FontWeight.Bold)
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("8. Step-by-Step Pipeline Explanation", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
            activeProject.stepByStepExplanation.forEachIndexed { idx, step ->
              Text("${idx + 1}. $step", fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF334155))
            }
          }

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFECFDF5),
            border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text("9. Sample Input", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF065F46))
              Text(activeProject.sampleInput, fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Color(0xFF047857))
              if (activeProject.sampleStdin.isNotBlank()) {
                Text(
                  text = "Sample Stdin: ${activeProject.sampleStdin.replace("\n", " | ")}",
                  fontFamily = FontFamily.Monospace,
                  fontSize = 11.5.sp,
                  color = Color(0xFF047857)
                )
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text("10. Expected Output", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF065F46))
              Text(activeProject.expectedOutput, fontFamily = FontFamily.Monospace, fontSize = 12.5.sp, color = Color(0xFF064E3B))
              Spacer(modifier = Modifier.height(4.dp))
              Text("11. Expected Result: ${activeProject.expectedResult}", fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, color = Color(0xFF065F46))
            }
          }

          AiProjectBulletList(title = "12. Testing & Validation Guide", items = activeProject.testingInstructions)
          AiProjectBulletList(title = "13. Real-World Applications", items = activeProject.realWorldApplications)
          AiProjectBulletList(title = "14. Production Improvements", items = activeProject.possibleImprovements)
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
  }
}

@Composable
private fun AiProjectSection(title: String, body: String) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(title, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
    Text(body, fontSize = 13.5.sp, lineHeight = 20.sp, color = Color(0xFF334155))
  }
}

@Composable
private fun AiProjectBulletList(title: String, items: List<String>) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(title, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
    items.forEach { item ->
      Text("• $item", fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF334155))
    }
  }
}
