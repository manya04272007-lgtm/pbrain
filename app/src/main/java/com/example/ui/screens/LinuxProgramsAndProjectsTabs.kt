package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LinuxProgramCategory
import com.example.ui.viewmodel.LinuxCourseUiState
import com.example.ui.viewmodel.LinuxCourseViewModel

@Composable
fun LinuxProgramsTab(
  viewModel: LinuxCourseViewModel,
  uiState: LinuxCourseUiState,
  modifier: Modifier = Modifier
) {
  val filtered = remember(viewModel.allPrograms, uiState.selectedProgramCategory, uiState.programSearchQuery) {
    val q = uiState.programSearchQuery.trim().lowercase()
    viewModel.allPrograms.filter { prog ->
      val catOk = uiState.selectedProgramCategory == null || prog.category == uiState.selectedProgramCategory
      val qOk = q.isEmpty() || prog.title.lowercase().contains(q) || prog.problemDescription.lowercase().contains(q)
      catOk && qOk
    }
  }
  val active = remember(filtered, uiState.selectedProgramId) {
    filtered.find { it.id == uiState.selectedProgramId } ?: filtered.firstOrNull()
  }

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("linux_programs_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      OutlinedTextField(
        value = uiState.programSearchQuery,
        onValueChange = { viewModel.onProgramSearchChanged(it) },
        placeholder = { Text("Search 35 practical Bash & C programs...") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search programs") },
        trailingIcon = {
          if (uiState.programSearchQuery.isNotEmpty()) {
            IconButton(onClick = { viewModel.onProgramSearchChanged("") }, modifier = Modifier.minimumInteractiveComponentSize()) {
              Icon(Icons.Default.Clear, contentDescription = "Clear search")
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().testTag("linux_program_search")
      )
    }

    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
          FilterChip(
            selected = uiState.selectedProgramCategory == null,
            onClick = { viewModel.selectProgramCategory(null) },
            label = { Text("All (${viewModel.allPrograms.size})") },
            modifier = Modifier.minimumInteractiveComponentSize()
          )
        }
        items(LinuxProgramCategory.entries) { cat ->
          FilterChip(
            selected = uiState.selectedProgramCategory == cat,
            onClick = { viewModel.selectProgramCategory(cat) },
            label = { Text(cat.label) },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("linux_prog_cat_${cat.name.lowercase()}")
          )
        }
      }
    }

    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(filtered, key = { it.id }) { prog ->
          val done = uiState.progress.completedProgramIds.contains(prog.id)
          FilterChip(
            selected = active?.id == prog.id,
            onClick = { viewModel.selectProgram(prog.id) },
            label = { Text("${if (done) "✓ " else ""}#${prog.number} ${prog.title}", maxLines = 1, fontSize = 12.sp) },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("linux_prog_chip_${prog.number}")
          )
        }
      }
    }

    if (active != null) {
      item(key = active.id) {
        val completed = uiState.progress.completedProgramIds.contains(active.id)
        val (lvlBg, lvlFg) = linuxLevelColors(active.level)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  LinuxPillBadge("Program #${active.number}/35", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                  LinuxPillBadge(active.level.label, lvlBg, lvlFg)
                }
                IconButton(
                  onClick = { viewModel.toggleProgramCompleted(active.id) },
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("linux_prog_complete_btn")
                ) {
                  Icon(
                    imageVector = if (completed) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                    contentDescription = if (completed) "Mark incomplete" else "Mark completed",
                    tint = if (completed) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(active.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
              Spacer(modifier = Modifier.height(4.dp))
              Text(active.problemDescription, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }

          LinuxCodeBlockCard(
            code = active.sourceCode,
            language = active.language,
            headerLabel = "${active.category.label} • ${active.language.defaultCompilerVersion}",
            onRunInTerminal = {
              viewModel.openCodeInCompiler("Program #${active.number}: ${active.title}", active.sourceCode, active.sampleStdin, active.language)
            },
            runButtonTag = "linux_prog_run_btn"
          )

          LinuxSectionCard(title = "Output & Explanation") {
            if (active.sampleStdin.isNotBlank()) {
              Text("Sample Stdin:\n${active.sampleStdin.trimEnd()}", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
            }
            Text("Expected Output:\n${active.expectedOutput}", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(4.dp))
            Text(active.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LinuxProjectsTab(
  viewModel: LinuxCourseViewModel,
  uiState: LinuxCourseUiState,
  modifier: Modifier = Modifier
) {
  val filtered = remember(viewModel.allProjects, uiState.projectSearchQuery) {
    val q = uiState.projectSearchQuery.trim().lowercase()
    if (q.isEmpty()) viewModel.allProjects
    else viewModel.allProjects.filter { it.title.lowercase().contains(q) || it.overview.lowercase().contains(q) }
  }
  val active = remember(filtered, uiState.selectedProjectId) {
    filtered.find { it.id == uiState.selectedProjectId } ?: filtered.firstOrNull()
  }

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("linux_projects_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      OutlinedTextField(
        value = uiState.projectSearchQuery,
        onValueChange = { viewModel.onProjectSearchChanged(it) },
        placeholder = { Text("Search 15 real-world Linux projects...") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search projects") },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().testTag("linux_project_search")
      )
    }

    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(filtered, key = { it.id }) { proj ->
          val done = uiState.progress.completedProjectIds.contains(proj.id)
          FilterChip(
            selected = active?.id == proj.id,
            onClick = { viewModel.selectProject(proj.id) },
            label = { Text("${if (done) "✓ " else ""}#${proj.number} ${proj.title}", maxLines = 1, fontSize = 12.sp) },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("linux_proj_chip_${proj.number}")
          )
        }
      }
    }

    if (active != null) {
      item(key = active.id) {
        val completed = uiState.progress.completedProjectIds.contains(active.id)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  LinuxPillBadge("Project #${active.number}/15", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                  LinuxPillBadge(active.difficulty, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                }
                IconButton(
                  onClick = { viewModel.toggleProjectCompleted(active.id) },
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("linux_proj_complete_btn")
                ) {
                  Icon(
                    imageVector = if (completed) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                    contentDescription = if (completed) "Mark incomplete" else "Mark project completed",
                    tint = if (completed) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(active.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
              Spacer(modifier = Modifier.height(4.dp))
              Text(active.overview, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Spacer(modifier = Modifier.height(8.dp))
              FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                active.requiredTools.forEach { tool ->
                  LinuxPillBadge(tool, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
                }
              }
            }
          }

          LinuxCodeBlockCard(
            code = active.sourceCode,
            language = active.language,
            headerLabel = "Capstone ${active.language.defaultCompilerVersion}",
            onRunInTerminal = {
              viewModel.openCodeInCompiler("Project #${active.number}: ${active.title}", active.sourceCode, active.sampleStdin, active.language)
            },
            runButtonTag = "linux_proj_run_btn"
          )

          LinuxSectionCard(title = "Architecture & Step-by-Step Walkthrough") {
            Text("Pipeline: ${active.architecture}", fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.primary)
            active.stepByStepExplanation.forEachIndexed { i, step ->
              Text("${i + 1}. $step", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
            }
            Text("Expected Result:\n${active.expectedResult}", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
            active.realWorldApplications.forEach { app ->
              Text("• Production Use: $app", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
        }
      }
    }
  }
}
