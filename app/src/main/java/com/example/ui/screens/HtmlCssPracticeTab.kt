package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Web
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CompilerLanguage
import com.example.model.HtmlCssDiagnosticSeverity
import com.example.model.HtmlCssPracticeType
import com.example.model.HtmlCssTech
import com.example.ui.components.HtmlCssSyntaxVisualTransformation
import com.example.ui.components.PbrainCodeEditorCard
import com.example.ui.viewmodel.HtmlCssCourseUiState
import com.example.ui.viewmodel.HtmlCssCourseViewModel

@Composable
fun HtmlCssPracticeTab(
  viewModel: HtmlCssCourseViewModel,
  uiState: HtmlCssCourseUiState,
  modifier: Modifier = Modifier
) {
  val filtered = remember(uiState.selectedPracticeType, viewModel.practiceExercises) {
    if (uiState.selectedPracticeType == null) viewModel.practiceExercises
    else viewModel.practiceExercises.filter { it.type == uiState.selectedPracticeType }
  }

  val active = filtered.find { it.id == uiState.selectedPracticeId }
    ?: filtered.firstOrNull()
    ?: viewModel.practiceExercises.first()

  val isCompleted = uiState.progress.completedPracticeIds.contains(active.id)
  val htmlVisual = remember { HtmlCssSyntaxVisualTransformation(HtmlCssTech.HTML) }
  val cssVisual = remember { HtmlCssSyntaxVisualTransformation(HtmlCssTech.CSS) }

  var htmlField by remember(active.id) {
    mutableStateOf(TextFieldValue(uiState.practiceHtmlInput, TextRange(uiState.practiceHtmlInput.length)))
  }
  var cssField by remember(active.id) {
    mutableStateOf(TextFieldValue(uiState.practiceCssInput, TextRange(uiState.practiceCssInput.length)))
  }

  LaunchedEffect(uiState.practiceHtmlInput) {
    if (htmlField.text != uiState.practiceHtmlInput) {
      val clamped = htmlField.selection.start.coerceIn(0, uiState.practiceHtmlInput.length)
      htmlField = TextFieldValue(uiState.practiceHtmlInput, TextRange(clamped))
    }
  }
  LaunchedEffect(uiState.practiceCssInput) {
    if (cssField.text != uiState.practiceCssInput) {
      val clamped = cssField.selection.start.coerceIn(0, uiState.practiceCssInput.length)
      cssField = TextFieldValue(uiState.practiceCssInput, TextRange(clamped))
    }
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 1180.dp)
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(16.dp)
        .testTag("hc_practice_scroll"),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
    // Type Filter
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      FilterChip(
        selected = uiState.selectedPracticeType == null,
        onClick = { viewModel.selectPracticeType(null) },
        label = { Text("All (${viewModel.practiceExercises.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFFFE4E6), selectedLabelColor = Color(0xFF9F1239)),
        modifier = Modifier.testTag("hc_practice_type_all")
      )
      HtmlCssPracticeType.entries.forEach { t ->
        FilterChip(
          selected = uiState.selectedPracticeType == t,
          onClick = { viewModel.selectPracticeType(t) },
          label = { Text(t.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFFFE4E6), selectedLabelColor = Color(0xFF9F1239)),
          modifier = Modifier.testTag("hc_practice_type_${t.name.lowercase()}")
        )
      }
    }

    // Exercise Selector Chips
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      filtered.forEach { ex ->
        val selected = ex.id == active.id
        val done = uiState.progress.completedPracticeIds.contains(ex.id)
        FilterChip(
          selected = selected,
          onClick = { viewModel.selectPracticeExercise(ex.id) },
          leadingIcon = if (done) {
            { Icon(Icons.Default.CheckCircle, contentDescription = "Passed", tint = Color(0xFF059669), modifier = Modifier.size(16.dp)) }
          } else null,
          label = { Text("#${ex.number} ${ex.title}", fontSize = 12.sp) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFE11D48), selectedLabelColor = Color.White),
          modifier = Modifier.testTag("hc_practice_ex_${ex.id}")
        )
      }
    }

    // Challenge Prompt Card
    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "${active.type.label} • ${active.level.label} • ${active.topicTag}",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF9F1239)
            )
            Text(
              text = active.title,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = Color(0xFF0F172A)
            )
          }
          Surface(shape = RoundedCornerShape(8.dp), color = if (isCompleted) Color(0xFFDCFCE7) else Color(0xFFF1F5F9)) {
            Text(
              text = if (isCompleted) "Passed ✓" else active.tech.label,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = if (isCompleted) Color(0xFF166534) else Color(0xFF475569),
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
          }
        }
        Text(active.prompt, fontSize = 13.5.sp, lineHeight = 19.sp, color = Color(0xFF334155))
        Text("Instructions:", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF0F172A))
        active.instructions.forEachIndexed { idx, step ->
          Text("${idx + 1}. $step", fontSize = 12.5.sp, color = Color(0xFF475569))
        }
      }
    }

    // HTML Input Box
    PbrainCodeEditorCard(
      value = htmlField,
      onValueChange = { adjusted ->
        htmlField = adjusted
        viewModel.updatePracticeHtml(adjusted.text)
      },
      language = CompilerLanguage.JAVASCRIPT,
      headerTitle = "Your HTML (index.html)",
      editorTestTag = "hc_practice_html_editor",
      placeholderText = "Write HTML markup here...",
      minHeight = 140.dp,
      accentColor = Color(0xFFFB7185),
      headerColor = Color(0xFFFB7185),
      visualTransformation = htmlVisual,
      headerActions = {
        Text(
          text = "Reset Starter",
          fontSize = 11.5.sp,
          fontWeight = FontWeight.SemiBold,
          color = Color(0xFFFDE047),
          modifier = Modifier
            .clickable { viewModel.resetPracticeExercise() }
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .testTag("hc_practice_reset_button")
        )
      }
    )

    // CSS Input Box
    PbrainCodeEditorCard(
      value = cssField,
      onValueChange = { adjusted ->
        cssField = adjusted
        viewModel.updatePracticeCss(adjusted.text)
      },
      language = CompilerLanguage.JAVASCRIPT,
      headerTitle = "Your CSS (styles.css)",
      editorTestTag = "hc_practice_css_editor",
      placeholderText = "Write CSS styles here...",
      minHeight = 120.dp,
      accentColor = Color(0xFF60A5FA),
      headerColor = Color(0xFF60A5FA),
      visualTransformation = cssVisual
    )

    // Check & Preview Actions
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      Button(
        onClick = { viewModel.evaluateActivePractice() },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
          .weight(1f)
          .testTag("hc_practice_check_button")
      ) {
        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Check Solution", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
      }
      OutlinedButton(
        onClick = {
          viewModel.openInLiveEditor(
            title = "Practice: ${active.title}",
            html = uiState.practiceHtmlInput,
            css = uiState.practiceCssInput
          )
        },
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
          .weight(1f)
          .testTag("hc_practice_preview_button")
      ) {
        Icon(Icons.Default.Web, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Live Preview", fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
      }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      OutlinedButton(
        onClick = { viewModel.togglePracticeHint() },
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.weight(1f).testTag("hc_practice_hint_button")
      ) {
        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(if (uiState.practiceShowHint) "Hide Hint" else "Show Hint", fontSize = 12.sp)
      }
      OutlinedButton(
        onClick = { viewModel.togglePracticeSolution() },
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.weight(1f).testTag("hc_practice_solution_button")
      ) {
        Icon(Icons.Default.Visibility, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(if (uiState.practiceShowSolution) "Hide Solution" else "View Solution", fontSize = 12.sp)
      }
      OutlinedButton(
        onClick = { viewModel.resetPracticeExercise() },
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.testTag("hc_practice_reset_icon_btn")
      ) {
        Icon(Icons.Default.RestartAlt, contentDescription = "Reset code", modifier = Modifier.size(18.dp))
      }
    }

    if (uiState.practiceShowHint) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFFFFBEB),
        border = BorderStroke(1.dp, Color(0xFFFDE68A)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = "Hint: ${active.hint}",
          fontSize = 13.sp,
          color = Color(0xFF92400E),
          modifier = Modifier.padding(12.dp)
        )
      }
    }

    if (uiState.practiceShowSolution) {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFDBEAFE)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Reference Solution", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E3A8A))
          HtmlCssDarkCodeCard(label = "Solution HTML", code = active.solutionHtml, tech = HtmlCssTech.HTML)
          if (active.solutionCss.isNotBlank()) {
            HtmlCssDarkCodeCard(label = "Solution CSS", code = active.solutionCss, tech = HtmlCssTech.CSS)
          }
        }
      }
    }

    uiState.practiceEvaluation?.let { eval ->
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
          containerColor = if (eval.passed) Color(0xFFECFDF5) else Color(0xFFFEF2F2)
        ),
        border = BorderStroke(1.dp, if (eval.passed) Color(0xFF10B981) else Color(0xFFEF4444)),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("hc_practice_eval_card")
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = if (eval.passed) Icons.Default.CheckCircle else Icons.Default.Cancel,
              contentDescription = null,
              tint = if (eval.passed) Color(0xFF059669) else Color(0xFFDC2626),
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = eval.summary,
              fontWeight = FontWeight.Bold,
              fontSize = 13.5.sp,
              color = if (eval.passed) Color(0xFF065F46) else Color(0xFF991B1B)
            )
          }
          eval.passedChecks.forEach { check ->
            Text("✓ $check", fontSize = 12.sp, color = Color(0xFF047857))
          }
          eval.missingChecks.forEach { missing ->
            Text("✗ $missing", fontSize = 12.sp, color = Color(0xFFB91C1C))
          }
          eval.diagnostics.forEach { diag ->
            val color = if (diag.severity == HtmlCssDiagnosticSeverity.ERROR) Color(0xFF991B1B) else Color(0xFF92400E)
            Text(
              text = "[${diag.language}${diag.line?.let { " Line $it" } ?: ""}] ${diag.message}",
              fontSize = 12.sp,
              color = color
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
    }
  }
}
