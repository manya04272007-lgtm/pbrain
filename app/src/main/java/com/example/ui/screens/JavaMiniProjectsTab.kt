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
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CompilerLanguage
import com.example.model.JavaMiniProject
import com.example.ui.components.CodeSnippetView
import com.example.ui.components.PbrainSearchBar
import com.example.ui.viewmodel.JavaCourseUiState
import com.example.ui.viewmodel.JavaCourseViewModel

@Composable
fun JavaMiniProjectsTab(
  viewModel: JavaCourseViewModel,
  uiState: JavaCourseUiState,
  modifier: Modifier = Modifier
) {
  val query = uiState.projectSearchQuery.trim().lowercase()
  val filtered = remember(query, viewModel.miniProjects) {
    if (query.isEmpty()) viewModel.miniProjects
    else viewModel.miniProjects.filter { p ->
      p.title.lowercase().contains(query) ||
        p.projectDescription.lowercase().contains(query) ||
        p.difficulty.lowercase().contains(query)
    }
  }

  val activeProject: JavaMiniProject = filtered.find { it.id == uiState.selectedProjectId }
    ?: filtered.firstOrNull()
    ?: viewModel.miniProjects.first()

  val isCompleted = uiState.progress.completedProjectIds.contains(activeProject.id)

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp)
      .testTag("java_projects_scroll"),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    PbrainSearchBar(
      query = uiState.projectSearchQuery,
      onQueryChange = { viewModel.onProjectSearchChanged(it) },
      placeholderText = "Search 10 Java Mini Projects (e.g. Student, Bank, Library, Thread)...",
      modifier = Modifier.testTag("java_projects_search")
    )

    if (filtered.isEmpty()) {
      Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
        Text("No mini projects match \"${uiState.projectSearchQuery}\".", color = Color(0xFF64748B), modifier = Modifier.padding(16.dp))
      }
    } else {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .testTag("java_project_selector_row"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        filtered.forEach { proj ->
          val selected = proj.id == activeProject.id
          val done = uiState.progress.completedProjectIds.contains(proj.id)
          FilterChip(
            selected = selected,
            onClick = { viewModel.selectProject(proj.id) },
            leadingIcon = if (done) {
              { Icon(Icons.Default.CheckCircle, contentDescription = "Completed", tint = Color(0xFF059669), modifier = Modifier.size(16.dp)) }
            } else null,
            label = { Text("${proj.number}. ${proj.title}", fontSize = 12.sp) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = Color(0xFFFEF3C7),
              selectedLabelColor = Color(0xFF9A3412)
            ),
            modifier = Modifier.testTag("java_proj_chip_${proj.id}")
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
                    text = "Mini Project #${activeProject.number}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF9A3412),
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
                modifier = Modifier.testTag("java_active_project_title")
              )
            }
            OutlinedButton(
              onClick = { viewModel.toggleProjectCompleted(activeProject.id) },
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
              modifier = Modifier.testTag("java_project_complete_btn")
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

          Text(activeProject.projectDescription, fontSize = 13.5.sp, lineHeight = 20.sp, color = Color(0xFF334155))

          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Project Requirements", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
            activeProject.requirements.forEach { req ->
              Text("• $req", fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF334155))
            }
          }

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text("How to Run", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF0F172A))
              Text(activeProject.howToRun, fontSize = 12.5.sp, color = Color(0xFF475569))
              if (activeProject.sampleStdin.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("Sample Stdin:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF9A3412))
                Text(activeProject.sampleStdin, fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Color(0xFF78350F))
              }
            }
          }

          CodeSnippetView(code = activeProject.sourceCode, language = CompilerLanguage.JAVA)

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
            modifier = Modifier
              .fillMaxWidth()
              .testTag("java_project_run_button")
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Run Project in Java Compiler", fontWeight = FontWeight.Bold)
          }

          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Step-by-Step Explanation", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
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
            Column(modifier = Modifier.padding(12.dp)) {
              Text("Expected Output", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF065F46))
              Spacer(modifier = Modifier.height(4.dp))
              Text(activeProject.expectedOutput, fontFamily = FontFamily.Monospace, fontSize = 12.5.sp, color = Color(0xFF064E3B))
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
  }
}
