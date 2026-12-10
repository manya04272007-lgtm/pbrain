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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DsCodeLanguage
import com.example.model.DsProgramCategory
import com.example.ui.viewmodel.DataScienceCourseUiState
import com.example.ui.viewmodel.DataScienceCourseViewModel

@Composable
fun DataScienceProgramsTab(
  viewModel: DataScienceCourseViewModel,
  uiState: DataScienceCourseUiState,
  modifier: Modifier = Modifier
) {
  val filteredPrograms = remember(
    uiState.selectedProgramLangFilter,
    uiState.selectedProgramCategory,
    uiState.programSearchQuery,
    viewModel.allPrograms
  ) {
    viewModel.filteredPrograms()
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("ds_programs_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      OutlinedTextField(
        value = uiState.programSearchQuery,
        onValueChange = { viewModel.onProgramSearchChange(it) },
        placeholder = { Text("Search ${viewModel.allPrograms.size} Python, R & SQL programs...", fontSize = 13.sp, maxLines = 1) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search programs", tint = Color(0xFF64748B)) },
        trailingIcon = {
          if (uiState.programSearchQuery.isNotEmpty()) {
            IconButton(onClick = { viewModel.onProgramSearchChange("") }) {
              Icon(Icons.Default.Close, contentDescription = "Clear search", tint = Color(0xFF64748B))
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = Color.White,
          unfocusedContainerColor = Color.White,
          focusedBorderColor = Color(0xFF059669),
          unfocusedBorderColor = Color(0xFFE2E8F0)
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("ds_programs_search_input")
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
          selected = uiState.selectedProgramLangFilter == null,
          onClick = { viewModel.selectProgramLangFilter(null) },
          label = { Text("All (${viewModel.allPrograms.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFD1FAE5), selectedLabelColor = Color(0xFF065F46)),
          modifier = Modifier.testTag("ds_prog_lang_all")
        )
        DsCodeLanguage.entries.forEach { lang ->
          FilterChip(
            selected = uiState.selectedProgramLangFilter == lang,
            onClick = { viewModel.selectProgramLangFilter(lang) },
            label = { Text(lang.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFD1FAE5), selectedLabelColor = Color(0xFF065F46)),
            modifier = Modifier.testTag("ds_prog_lang_${lang.name.lowercase()}")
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
          selected = uiState.selectedProgramCategory == null,
          onClick = { viewModel.selectProgramCategory(null) },
          label = { Text("All Categories", fontSize = 11.5.sp) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFDBEAFE), selectedLabelColor = Color(0xFF1E40AF)),
          modifier = Modifier.testTag("ds_prog_cat_all")
        )
        DsProgramCategory.entries.forEach { cat ->
          FilterChip(
            selected = uiState.selectedProgramCategory == cat,
            onClick = { viewModel.selectProgramCategory(cat) },
            label = { Text(cat.label, fontSize = 11.5.sp) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFDBEAFE), selectedLabelColor = Color(0xFF1E40AF)),
            modifier = Modifier.testTag("ds_prog_cat_${cat.name.lowercase()}")
          )
        }
      }
    }

    item {
      Text(
        text = "Showing ${filteredPrograms.size} practical programs • Tap any card to inspect full code, I/O, step-by-step explanation & run live",
        fontSize = 12.sp,
        color = Color(0xFF475569)
      )
    }

    items(filteredPrograms, key = { it.id }) { program ->
      val expanded = uiState.selectedProgramId == program.id
      val isDone = uiState.progress.completedProgramIds.contains(program.id)
      val langColor = when (program.language) {
        DsCodeLanguage.PYTHON -> Color(0xFF059669)
        DsCodeLanguage.R -> Color(0xFF2563EB)
      }
      val langBg = when (program.language) {
        DsCodeLanguage.PYTHON -> Color(0xFFD1FAE5)
        DsCodeLanguage.R -> Color(0xFFDBEAFE)
      }

      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, if (expanded) langColor else Color(0xFFE2E8F0)),
        modifier = Modifier
          .fillMaxWidth()
          .clickable { viewModel.selectProgram(if (expanded) null else program.id) }
          .testTag("ds_prog_card_${program.number}")
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(6.dp), color = langBg) {
                  Text(
                    text = "${program.language.label} • #${program.number}",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = langColor,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                  )
                }
                Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFF1F5F9)) {
                  Text(
                    text = "${program.category.label} • ${program.level.label}",
                    fontSize = 10.5.sp,
                    color = Color(0xFF475569),
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                  )
                }
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(program.title, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = Color(0xFF0F172A))
              Text(program.aim, fontSize = 12.5.sp, color = Color(0xFF475569), lineHeight = 18.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
              if (isDone) {
                Icon(Icons.Default.CheckCircle, contentDescription = "Completed", tint = Color(0xFF059669), modifier = Modifier.size(18.dp))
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
            DsDarkCodeCard(label = program.language.fileName, code = program.code, language = program.language)

            Surface(
              shape = RoundedCornerShape(10.dp),
              color = Color(0xFFECFDF5),
              border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Expected Input & Output", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF065F46))
                Text("Input: ${program.sampleInput}", fontSize = 12.sp, color = Color(0xFF334155))
                Text(program.expectedOutput, fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Color(0xFF064E3B))
              }
            }

            if (program.stepByStepExplanation.isNotEmpty()) {
              Text("Step-by-Step Breakdown", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF0F172A))
              program.stepByStepExplanation.forEach { line ->
                Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFF8FAFC), modifier = Modifier.fillMaxWidth()) {
                  Column(modifier = Modifier.padding(8.dp)) {
                    Text(line.line, fontFamily = FontFamily.Monospace, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = langColor)
                    Text(line.explanation, fontSize = 12.sp, color = Color(0xFF334155))
                  }
                }
              }
            }

            Text("Real-World Use: ${program.realWorldUse}", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1E293B))

            if (program.commonMistakes.isNotEmpty()) {
              Text("Common Mistakes:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF991B1B))
              program.commonMistakes.forEach { m -> Text("• $m", fontSize = 12.sp, color = Color(0xFF7F1D1D)) }
            }

            Text("Practice Task: ${program.practiceTask}", fontSize = 12.5.sp, color = Color(0xFF475569))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              OutlinedButton(
                onClick = { viewModel.toggleProgramCompleted(program.id) },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).testTag("ds_prog_done_btn_${program.number}")
              ) {
                Icon(
                  imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                  contentDescription = null,
                  tint = if (isDone) Color(0xFF059669) else Color(0xFF64748B),
                  modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isDone) "Done" else "Mark Done", fontSize = 12.sp)
              }
              Button(
                onClick = {
                  viewModel.openInLiveRunner(
                    title = "${program.number}. ${program.title}",
                    language = program.language,
                    code = program.code
                  )
                },
                colors = ButtonDefaults.buttonColors(containerColor = langColor),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1.3f).testTag("ds_prog_run_${program.number}")
              ) {
                Icon(Icons.Default.Terminal, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Run in Live Runner", fontSize = 12.sp, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }
    }
  }
}
