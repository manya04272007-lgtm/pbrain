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
import com.example.model.RPracticalProgram
import com.example.model.RProgramCategory
import com.example.ui.components.CodeSnippetView
import com.example.ui.components.PbrainSearchBar
import com.example.ui.viewmodel.RCourseUiState
import com.example.ui.viewmodel.RCourseViewModel

@Composable
fun RProgramsTab(
  viewModel: RCourseViewModel,
  uiState: RCourseUiState,
  modifier: Modifier = Modifier
) {
  val query = uiState.programSearchQuery.trim().lowercase()
  val filteredPrograms = remember(query, uiState.selectedProgramCategory, viewModel.allPrograms) {
    viewModel.allPrograms.filter { prog ->
      val catMatch = uiState.selectedProgramCategory == null || prog.category == uiState.selectedProgramCategory
      val qMatch = query.isEmpty() ||
        prog.title.lowercase().contains(query) ||
        prog.problemDescription.lowercase().contains(query) ||
        prog.category.label.lowercase().contains(query)
      catMatch && qMatch
    }
  }

  val activeProgram: RPracticalProgram = filteredPrograms.find { it.id == uiState.selectedProgramId }
    ?: filteredPrograms.firstOrNull()
    ?: viewModel.allPrograms.first()

  val isCompleted = uiState.progress.completedProgramIds.contains(activeProgram.id)

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp)
      .testTag("r_programs_scroll"),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    PbrainSearchBar(
      query = uiState.programSearchQuery,
      onQueryChange = { viewModel.onProgramSearchChanged(it) },
      placeholderText = "Search ${viewModel.allPrograms.size} R programs (e.g. Fibonacci, Matrix, Regression)..."
    )

    // Category Filter Chips
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .testTag("r_program_categories_row"),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      FilterChip(
        selected = uiState.selectedProgramCategory == null,
        onClick = { viewModel.selectProgramCategory(null) },
        label = { Text("All (${viewModel.allPrograms.size})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = Color(0xFFEDE9FE),
          selectedLabelColor = Color(0xFF5B21B6)
        ),
        modifier = Modifier.testTag("r_prog_cat_all")
      )
      RProgramCategory.entries.forEach { cat ->
        val count = viewModel.allPrograms.count { it.category == cat }
        val selected = uiState.selectedProgramCategory == cat
        FilterChip(
          selected = selected,
          onClick = { viewModel.selectProgramCategory(cat) },
          label = { Text("${cat.label} ($count)", fontSize = 12.sp) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFFEDE9FE),
            selectedLabelColor = Color(0xFF5B21B6)
          ),
          modifier = Modifier.testTag("r_prog_cat_${cat.name.lowercase()}")
        )
      }
    }

    if (filteredPrograms.isEmpty()) {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = "No programs matched \"${uiState.programSearchQuery}\".",
          color = Color(0xFF64748B),
          modifier = Modifier.padding(16.dp)
        )
      }
    } else {
      // Program Selector Chips
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .testTag("r_program_selector_row"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        filteredPrograms.forEach { prog ->
          val selected = prog.id == activeProgram.id
          val done = uiState.progress.completedProgramIds.contains(prog.id)
          FilterChip(
            selected = selected,
            onClick = { viewModel.selectProgram(prog.id) },
            leadingIcon = if (done) {
              {
                Icon(
                  imageVector = Icons.Default.CheckCircle,
                  contentDescription = "Completed",
                  tint = Color(0xFF059669),
                  modifier = Modifier.size(16.dp)
                )
              }
            } else null,
            label = { Text("#${prog.number} ${prog.title}", fontSize = 12.sp) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = Color(0xFFDBEAFE),
              selectedLabelColor = Color(0xFF1E40AF)
            ),
            modifier = Modifier.testTag("r_prog_chip_${prog.id}")
          )
        }
      }

      // Active Program Detail Card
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
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFEDE9FE)) {
                  Text(
                    text = "${activeProgram.category.label} • #${activeProgram.number}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5B21B6),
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
                modifier = Modifier.testTag("r_active_program_title")
              )
            }
            OutlinedButton(
              onClick = { viewModel.toggleProgramCompleted(activeProgram.id) },
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
              modifier = Modifier.testTag("r_program_complete_btn")
            ) {
              Icon(
                imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = "Mark Program Complete",
                tint = if (isCompleted) Color(0xFF059669) else Color(0xFF64748B),
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = if (isCompleted) "Done" else "Mark Done",
                fontSize = 11.5.sp
              )
            }
          }

          Text(
            text = activeProgram.problemDescription,
            fontSize = 13.5.sp,
            lineHeight = 20.sp,
            color = Color(0xFF334155)
          )

          if (activeProgram.sampleStdin.isNotBlank()) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = Color(0xFFF8FAFC),
              border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = "Sample Standard Input (stdin)", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF0F172A))
                Text(
                  text = activeProgram.sampleStdin,
                  fontFamily = FontFamily.Monospace,
                  fontSize = 12.sp,
                  color = Color(0xFF1E40AF)
                )
              }
            }
          }

          CodeSnippetView(code = activeProgram.sourceCode, language = CompilerLanguage.R)

          Button(
            onClick = {
              viewModel.openCodeInCompiler(
                title = "#${activeProgram.number} ${activeProgram.title}",
                code = activeProgram.sourceCode,
                stdin = activeProgram.sampleStdin
              )
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("r_program_run_button")
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Run Program in R Compiler", fontWeight = FontWeight.Bold)
          }

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFECFDF5),
            border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text(text = "Expected Output", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF065F46))
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = activeProgram.expectedOutput,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.5.sp,
                color = Color(0xFF064E3B)
              )
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = "Explanation", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
            Text(text = activeProgram.explanation, fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF475569))
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
  }
}
