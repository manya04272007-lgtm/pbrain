package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CompilerLanguage
import com.example.model.DsCodeLanguage
import com.example.model.DsInterviewCategory
import com.example.ui.components.GeneratedDataTablesCard
import com.example.ui.components.GeneratedPlotlyPreviewCard
import com.example.ui.components.GeneratedPlotsPreviewCard
import com.example.ui.components.InteractiveTerminalPanel
import com.example.ui.components.PbrainCodeEditorCard
import com.example.ui.components.PythonMlRuntimeStrip
import com.example.ui.viewmodel.DataScienceCourseUiState
import com.example.ui.viewmodel.DataScienceCourseViewModel

@Composable
fun DataScienceInterviewTab(
  viewModel: DataScienceCourseViewModel,
  uiState: DataScienceCourseUiState,
  modifier: Modifier = Modifier
) {
  val filtered = remember(
    uiState.selectedInterviewCategory,
    uiState.interviewSearchQuery,
    viewModel.allInterviewQuestions
  ) {
    viewModel.filteredInterviewQuestions()
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter
  ) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 1140.dp)
        .fillMaxWidth()
        .fillMaxHeight()
        .testTag("ds_interview_list"),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
    item {
      OutlinedTextField(
        value = uiState.interviewSearchQuery,
        onValueChange = { viewModel.onInterviewSearchChange(it) },
        placeholder = { Text("Search Data Science & ML interview Q&As...", fontSize = 13.sp, maxLines = 1) },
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
          focusedBorderColor = Color(0xFF059669),
          unfocusedBorderColor = Color(0xFFE2E8F0)
        ),
        modifier = Modifier.fillMaxWidth().testTag("ds_interview_search_input")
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
          selected = uiState.selectedInterviewCategory == null,
          onClick = { viewModel.selectInterviewCategory(null) },
          label = { Text("All (${viewModel.allInterviewQuestions.size})", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFD1FAE5), selectedLabelColor = Color(0xFF065F46)),
          modifier = Modifier.testTag("ds_int_cat_all")
        )
        DsInterviewCategory.entries.forEach { cat ->
          FilterChip(
            selected = uiState.selectedInterviewCategory == cat,
            onClick = { viewModel.selectInterviewCategory(cat) },
            label = { Text(cat.label, fontSize = 11.5.sp) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFD1FAE5), selectedLabelColor = Color(0xFF065F46)),
            modifier = Modifier.testTag("ds_int_cat_${cat.name.lowercase()}")
          )
        }
      }
    }

    items(filtered, key = { it.id }) { item ->
      val expanded = uiState.expandedInterviewIds.contains(item.id)
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, if (expanded) Color(0xFF059669) else Color(0xFFE2E8F0)),
        modifier = Modifier
          .fillMaxWidth()
          .clickable { viewModel.toggleInterviewExpanded(item.id) }
          .testTag("ds_interview_card_${item.id}")
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFD1FAE5)) {
                  Text(
                    text = "Q#${item.number} • ${item.level.label}",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF065F46),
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
            item.codeSnippet?.let { snippet ->
              val lang = DsCodeLanguage.PYTHON
              DsDarkCodeCard(label = "${lang.label} Example", code = snippet, language = lang)
            }
          }
        }
      }
    }
    }
  }
}

@Composable
fun DataScienceSandboxTab(
  viewModel: DataScienceCourseViewModel,
  uiState: DataScienceCourseUiState,
  modifier: Modifier = Modifier
) {
  val sb = uiState.sandboxState
  var saveTitle by rememberSaveable(sb.selectedTitle) { mutableStateOf(sb.selectedTitle) }

  val syntaxLang = when (sb.language) {
    DsCodeLanguage.R -> CompilerLanguage.R
    else -> CompilerLanguage.PYTHON
  }

  var codeField by remember(sb.language, sb.selectedTitle) {
    mutableStateOf(TextFieldValue(sb.code, TextRange(sb.code.length)))
  }
  LaunchedEffect(sb.code) {
    if (codeField.text != sb.code) {
      val clamped = codeField.selection.start.coerceIn(0, sb.code.length)
      codeField = TextFieldValue(sb.code, TextRange(clamped))
    }
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 1220.dp)
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(16.dp)
        .testTag("ds_sandbox_scroll"),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      DsCodeLanguage.entries.forEach { lang ->
        val selected = sb.language == lang
        FilterChip(
          selected = selected,
          onClick = { viewModel.selectSandboxLanguage(lang) },
          label = { Text("${lang.label} Runner", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFF059669),
            selectedLabelColor = Color.White
          ),
          modifier = Modifier.testTag("ds_sandbox_lang_${lang.name.lowercase()}")
        )
      }
    }

    if (sb.language == DsCodeLanguage.PYTHON) {
      PythonMlRuntimeStrip(
        code = sb.code,
        onLoadDatasetSample = { title, code, stdin ->
          viewModel.openInLiveRunner(title, DsCodeLanguage.PYTHON, code, stdin)
        }
      )
    }

    PbrainCodeEditorCard(
      value = codeField,
      onValueChange = { adjusted ->
        codeField = adjusted
        viewModel.updateSandboxCode(adjusted.text)
      },
      language = syntaxLang,
      headerTitle = "${sb.selectedTitle} (${sb.language.fileName})",
      editorTestTag = "ds_sandbox_editor",
      minHeight = 180.dp,
      accentColor = Color(0xFF34D399),
      headerColor = Color(0xFF34D399),
      headerActions = {
        Text(
          text = "Reset",
          fontSize = 11.5.sp,
          fontWeight = FontWeight.SemiBold,
          color = Color(0xFFFDE047),
          modifier = Modifier
            .clickable { viewModel.resetSandboxCode() }
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .testTag("ds_sandbox_reset_button")
        )
      }
    )

    OutlinedTextField(
      value = sb.stdin,
      onValueChange = { viewModel.updateSandboxStdin(it) },
      label = { Text("Standard Input (optional stdin)", fontSize = 12.sp) },
      singleLine = false,
      maxLines = 3,
      shape = RoundedCornerShape(12.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White
      ),
      modifier = Modifier.fillMaxWidth().testTag("ds_sandbox_stdin")
    )

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      Button(
        onClick = { viewModel.runSandboxCode() },
        enabled = !sb.isRunning,
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.weight(1.4f).testTag("ds_sandbox_run_button")
      ) {
        if (sb.isRunning) {
          CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
        } else {
          Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = if (sb.isRunning) "Executing..." else "Run ${sb.language.label} Code",
          fontWeight = FontWeight.Bold
        )
      }
      OutlinedButton(
        onClick = { viewModel.clearSandboxOutput() },
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.weight(0.8f).testTag("ds_sandbox_clear_button")
      ) {
        Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Clear", fontSize = 12.sp)
      }
    }

    sb.statusMessage?.let { status ->
      Text(status, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF475569))
    }

    InteractiveTerminalPanel(
      session = sb.interactiveSession,
      languageName = sb.language.label,
      isRunning = sb.isRunning,
      batchStdin = sb.stdin,
      onBatchStdinChange = { viewModel.updateSandboxStdin(it) },
      onSubmitInteractiveInput = { viewModel.submitSandboxInteractiveInput(it) },
      onSendEof = { viewModel.sendSandboxInteractiveEof() },
      onClearConsole = { viewModel.clearSandboxOutput() },
      batchStdinTestTag = "ds_sandbox_stdin",
      showBatchStdinEditor = false
    )

    val hasRichVisuals = sb.generatedPlots.isNotEmpty() || sb.plotlyCharts.isNotEmpty() || sb.dataTables.isNotEmpty()
    if (sb.output.isNotBlank() || sb.errorMessage.isNotBlank() || hasRichVisuals) {
      Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        border = BorderStroke(1.dp, if (sb.errorMessage.isNotBlank()) Color(0xFFEF4444) else Color(0xFF10B981)),
        modifier = Modifier.fillMaxWidth().testTag("ds_sandbox_output_card")
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Execution Output", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF34D399))
          if (sb.output.isNotBlank()) {
            Text(sb.output, fontFamily = FontFamily.Monospace, fontSize = 12.sp, lineHeight = 18.sp, color = Color(0xFFF8FAFC))
          } else if (hasRichVisuals && sb.errorMessage.isBlank()) {
            Text(
              text = "Generated ${sb.generatedPlots.size} plot(s), ${sb.plotlyCharts.size} Plotly chart(s), ${sb.dataTables.size} table(s):",
              fontFamily = FontFamily.Monospace,
              fontSize = 12.sp,
              color = Color(0xFF34D399)
            )
          }
          if (sb.errorMessage.isNotBlank()) {
            Text(sb.errorMessage, fontFamily = FontFamily.Monospace, fontSize = 12.sp, lineHeight = 18.sp, color = Color(0xFFFCA5A5))
          }
          if (sb.generatedPlots.isNotEmpty()) {
            GeneratedPlotsPreviewCard(
              plots = sb.generatedPlots,
              engineLabel = if (sb.language == DsCodeLanguage.R) "R" else "Matplotlib"
            )
          }
          if (sb.plotlyCharts.isNotEmpty()) {
            GeneratedPlotlyPreviewCard(charts = sb.plotlyCharts)
          }
          if (sb.dataTables.isNotEmpty()) {
            GeneratedDataTablesCard(tables = sb.dataTables)
          }
        }
      }
    }

    // Local Saved Snippets
    Card(
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Save Script Locally", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
          OutlinedTextField(
            value = saveTitle,
            onValueChange = { saveTitle = it },
            placeholder = { Text("Script title", fontSize = 12.sp) },
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("ds_sandbox_save_title")
          )
          Button(
            onClick = { viewModel.saveCurrentScript(saveTitle) },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
            modifier = Modifier.testTag("ds_sandbox_save_button")
          ) {
            Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Save", fontSize = 12.sp)
          }
        }

        if (uiState.progress.savedScripts.isNotEmpty()) {
          HorizontalDivider(color = Color(0xFFF1F5F9))
          Text("Saved Scripts (${uiState.progress.savedScripts.size})", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = Color(0xFF475569))
          uiState.progress.savedScripts.forEach { script ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable { viewModel.loadSavedScript(script) }
                .padding(vertical = 4.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(script.title, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF0F172A))
                Text("${script.language.label} • Tap to load", fontSize = 11.sp, color = Color(0xFF64748B))
              }
              IconButton(onClick = { viewModel.deleteSavedScript(script.id) }) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete script", tint = Color(0xFFDC2626))
              }
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
    }
  }
}
