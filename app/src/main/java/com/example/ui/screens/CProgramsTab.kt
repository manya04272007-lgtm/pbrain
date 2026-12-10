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
import androidx.compose.material.icons.filled.Translate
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
import com.example.model.CProgramCategory
import com.example.model.CStructuredProgram
import com.example.ui.components.CodeSnippetView
import com.example.ui.components.PbrainSearchBar
import com.example.ui.viewmodel.CCourseUiState
import com.example.ui.viewmodel.CCourseViewModel

@Composable
fun CProgramsTab(
  viewModel: CCourseViewModel,
  uiState: CCourseUiState,
  modifier: Modifier = Modifier
) {
  Column(modifier = modifier.fillMaxSize()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      FilterChip(
        selected = !uiState.useClassicProgramsMode,
        onClick = { viewModel.setClassicProgramsMode(false) },
        label = { Text("100 C Programs", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = Color(0xFFDBEAFE),
          selectedLabelColor = Color(0xFF1E40AF)
        ),
        modifier = Modifier.testTag("c_progs_mode_100")
      )
      FilterChip(
        selected = uiState.useClassicProgramsMode,
        onClick = { viewModel.setClassicProgramsMode(true) },
        leadingIcon = {
          Icon(Icons.Default.Translate, contentDescription = null, modifier = Modifier.size(15.dp))
        },
        label = { Text("20 Kannada Programs", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = Color(0xFFFEF3C7),
          selectedLabelColor = Color(0xFF92400E)
        ),
        modifier = Modifier.testTag("c_progs_mode_kannada")
      )
    }

    if (uiState.useClassicProgramsMode) {
      ClassicKannadaProgramsContent(
        programs = viewModel.programs,
        uiState = uiState,
        onSearchQueryChanged = { viewModel.onProgramSearchChanged(it) },
        onSelectProgram = { viewModel.selectProgram(it) },
        onToggleProgramCompleted = { viewModel.toggleProgramCompleted(it) },
        onRunInCompiler = { title, code, stdin -> viewModel.openCodeInCompiler(title, code, stdin) }
      )
    } else {
      StructuredCProgramsView(viewModel = viewModel, uiState = uiState)
    }
  }
}

@Composable
private fun StructuredCProgramsView(
  viewModel: CCourseViewModel,
  uiState: CCourseUiState
) {
  val query = uiState.programSearchQuery.trim().lowercase()
  val filteredPrograms = remember(query, uiState.selectedProgramCategory, viewModel.allStructuredPrograms) {
    viewModel.allStructuredPrograms.filter { prog ->
      val catMatch = uiState.selectedProgramCategory == null || prog.category == uiState.selectedProgramCategory
      val qMatch = query.isEmpty() ||
        prog.title.lowercase().contains(query) ||
        prog.problemDescription.lowercase().contains(query) ||
        prog.category.label.lowercase().contains(query) ||
        prog.number.toString() == query
      catMatch && qMatch
    }
  }

  val activeProgram: CStructuredProgram = filteredPrograms.find { it.id == uiState.selectedStructuredProgramId }
    ?: filteredPrograms.firstOrNull()
    ?: viewModel.allStructuredPrograms.first()

  val isCompleted = uiState.extendedProgress.completedProgramIds.contains(activeProgram.id)

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 4.dp)
      .testTag("c_programs_scroll"),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    PbrainSearchBar(
      query = uiState.programSearchQuery,
      onQueryChange = { viewModel.onProgramSearchChanged(it) },
      placeholderText = "Search ${viewModel.allStructuredPrograms.size} C programs (e.g. Prime, Linked List, malloc)...",
      modifier = Modifier.testTag("c_programs_search")
    )

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .testTag("c_program_categories_row"),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      FilterChip(
        selected = uiState.selectedProgramCategory == null,
        onClick = { viewModel.selectProgramCategory(null) },
        label = { Text("All (${viewModel.allStructuredPrograms.size})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = Color(0xFFDBEAFE),
          selectedLabelColor = Color(0xFF1E40AF)
        ),
        modifier = Modifier.testTag("c_prog_cat_all")
      )
      CProgramCategory.entries.forEach { cat ->
        val count = viewModel.allStructuredPrograms.count { it.category == cat }
        FilterChip(
          selected = uiState.selectedProgramCategory == cat,
          onClick = { viewModel.selectProgramCategory(cat) },
          label = { Text("${cat.label} ($count)", fontSize = 12.sp) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFFDBEAFE),
            selectedLabelColor = Color(0xFF1E40AF)
          ),
          modifier = Modifier.testTag("c_prog_cat_${cat.name.lowercase()}")
        )
      }
    }

    if (filteredPrograms.isEmpty()) {
      Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
        Text("No programs matched \"${uiState.programSearchQuery}\".", color = Color(0xFF64748B), modifier = Modifier.padding(16.dp))
      }
    } else {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .testTag("c_program_selector_row"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        filteredPrograms.forEach { prog ->
          val selected = prog.id == activeProgram.id
          val done = uiState.extendedProgress.completedProgramIds.contains(prog.id)
          FilterChip(
            selected = selected,
            onClick = { viewModel.selectStructuredProgram(prog.id) },
            leadingIcon = if (done) {
              { Icon(Icons.Default.CheckCircle, contentDescription = "Completed", tint = Color(0xFF059669), modifier = Modifier.size(16.dp)) }
            } else null,
            label = { Text("#${prog.number} ${prog.title}", fontSize = 12.sp) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = Color(0xFF2563EB),
              selectedLabelColor = Color.White
            ),
            modifier = Modifier.testTag("c_prog_chip_${prog.id}")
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
                Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFDBEAFE)) {
                  Text(
                    text = "${activeProgram.category.label} • #${activeProgram.number}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E40AF),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                  )
                }
                Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFF1F5F9)) {
                  Text(
                    text = activeProgram.difficulty,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF334155),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                  )
                }
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = activeProgram.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF0F172A),
                modifier = Modifier.testTag("c_active_program_title")
              )
            }
            OutlinedButton(
              onClick = { viewModel.toggleStructuredProgramCompleted(activeProgram.id) },
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
              modifier = Modifier.testTag("c_program_complete_btn")
            ) {
              Icon(
                imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = "Mark Program Complete",
                tint = if (isCompleted) Color(0xFF059669) else Color(0xFF64748B),
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(if (isCompleted) "Done" else "Mark Done", fontSize = 11.5.sp)
            }
          }

          Text(activeProgram.problemDescription, fontSize = 13.5.sp, lineHeight = 20.sp, color = Color(0xFF334155))

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text("Required Input: ${activeProgram.requiredInput}", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF0F172A))
              if (activeProgram.sampleStdin.isNotBlank()) {
                Text(activeProgram.sampleStdin, fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Color(0xFF1E40AF))
              }
            }
          }

          CodeSnippetView(code = activeProgram.sourceCode)

          Button(
            onClick = {
              viewModel.openCodeInCompiler(
                title = "#${activeProgram.number} ${activeProgram.title}",
                code = activeProgram.sourceCode,
                stdin = activeProgram.sampleStdin
              )
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().testTag("c_program_run_button")
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Run Program in C Compiler", fontWeight = FontWeight.Bold)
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
              Text(activeProgram.expectedOutput, fontFamily = FontFamily.Monospace, fontSize = 12.5.sp, color = Color(0xFF064E3B))
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Explanation", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
            Text(activeProgram.explanation, fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF475569))
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
  }
}
