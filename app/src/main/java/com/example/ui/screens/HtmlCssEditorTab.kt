package com.example.ui.screens

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.TabletAndroid
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.HtmlCssDiagnosticSeverity
import com.example.model.HtmlCssEditorUiState
import com.example.model.HtmlCssPreviewViewport
import com.example.model.HtmlCssTech
import com.example.ui.components.CodeEditorHelpers
import com.example.ui.components.HtmlCssSyntaxVisualTransformation
import com.example.ui.viewmodel.HtmlCssCourseUiState
import com.example.ui.viewmodel.HtmlCssCourseViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HtmlCssEditorTab(
  viewModel: HtmlCssCourseViewModel,
  uiState: HtmlCssCourseUiState,
  modifier: Modifier = Modifier
) {
  val ed = uiState.editorState
  val savedPages = uiState.progress.savedPages
  var showSaveDialog by remember { mutableStateOf(false) }
  var saveTitleInput by remember(ed.selectedTitle) { mutableStateOf(ed.selectedTitle) }
  @Suppress("DEPRECATION")
  val clipboardManager = LocalClipboardManager.current
  var copiedFeedback by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(copiedFeedback) {
    if (copiedFeedback != null) {
      kotlinx.coroutines.delay(1600)
      copiedFeedback = null
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 10.dp)
      .testTag("hc_editor_scroll"),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    // Info Header Strip
    Surface(
      shape = RoundedCornerShape(10.dp),
      color = Color(0xFFFFF1F2),
      border = BorderStroke(1.dp, Color(0xFFFECDD3)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Isolated HTML5 + CSS3 Sandbox",
          fontSize = 11.5.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF9F1239)
        )
        Text(
          text = ed.selectedTitle,
          fontSize = 11.sp,
          fontWeight = FontWeight.SemiBold,
          color = Color(0xFF475569),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }

    // Preset Samples Row
    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .testTag("hc_editor_samples_row")
    ) {
      FilterChip(
        selected = ed.selectedTitle == "Personal Hero Card",
        onClick = {
          viewModel.openInLiveEditor(
            title = "Personal Hero Card",
            html = HtmlCssEditorUiState.DEFAULT_HTML,
            css = HtmlCssEditorUiState.DEFAULT_CSS
          )
        },
        label = { Text("Hero Studio Starter", fontSize = 12.sp) },
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFFFE4E6), selectedLabelColor = Color(0xFF9F1239)),
        modifier = Modifier.testTag("hc_editor_preset_hero")
      )
      viewModel.allPrograms.take(5).forEach { prog ->
        val label = "${prog.number}. ${prog.title}"
        FilterChip(
          selected = ed.selectedTitle == label,
          onClick = { viewModel.openInLiveEditor(label, prog.htmlCode, prog.cssCode) },
          label = { Text(prog.title, fontSize = 12.sp) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFFFE4E6), selectedLabelColor = Color(0xFF9F1239))
        )
      }
    }

    // Saved User Webpages Row
    if (savedPages.isNotEmpty()) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .testTag("hc_saved_pages_row")
      ) {
        savedPages.forEach { saved ->
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFFECFDF5),
            border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
            modifier = Modifier
              .clickable { viewModel.loadSavedPage(saved) }
              .testTag("hc_saved_page_${saved.id}")
          ) {
            Row(
              modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(saved.title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF065F46))
              Spacer(modifier = Modifier.width(6.dp))
              Icon(
                Icons.Default.Close,
                contentDescription = "Delete saved page",
                tint = Color(0xFF047857),
                modifier = Modifier
                  .size(16.dp)
                  .clickable { viewModel.deleteSavedPage(saved.id) }
              )
            }
          }
        }
      }
    }

    // Primary Action Toolbar
    FlowRow(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Button(
        onClick = { viewModel.runLivePreview() },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        modifier = Modifier.testTag("hc_editor_run_button")
      ) {
        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Run Preview", fontWeight = FontWeight.Bold)
      }

      OutlinedButton(
        onClick = { showSaveDialog = true },
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        modifier = Modifier.testTag("hc_editor_save_button")
      ) {
        Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(17.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Save")
      }

      OutlinedButton(
        onClick = { viewModel.resetEditorCode() },
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        modifier = Modifier.testTag("hc_editor_reset_button")
      ) {
        Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(17.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Reset")
      }

      OutlinedButton(
        onClick = { viewModel.clearEditorCode() },
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        modifier = Modifier.testTag("hc_editor_clear_button")
      ) {
        Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(17.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Clear")
      }
    }

    val displayedStatus = copiedFeedback ?: ed.statusMessage
    if (!displayedStatus.isNullOrBlank()) {
      Text(
        text = displayedStatus,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        color = if (ed.diagnostics.any { it.severity == HtmlCssDiagnosticSeverity.ERROR }) Color(0xFFDC2626) else Color(0xFF059669),
        modifier = Modifier.testTag("hc_editor_status_text")
      )
    }

    // Separate HTML & CSS Code Editor Tabs
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      FilterChip(
        selected = ed.activeCodeTab == HtmlCssTech.HTML,
        onClick = { viewModel.selectEditorCodeTab(HtmlCssTech.HTML) },
        label = { Text("index.html", fontSize = 12.5.sp, fontWeight = FontWeight.Bold) },
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = Color(0xFFE11D48),
          selectedLabelColor = Color.White
        ),
        modifier = Modifier.testTag("hc_editor_tab_html")
      )
      FilterChip(
        selected = ed.activeCodeTab == HtmlCssTech.CSS,
        onClick = { viewModel.selectEditorCodeTab(HtmlCssTech.CSS) },
        label = { Text("styles.css", fontSize = 12.5.sp, fontWeight = FontWeight.Bold) },
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = Color(0xFF2563EB),
          selectedLabelColor = Color.White
        ),
        modifier = Modifier.testTag("hc_editor_tab_css")
      )
    }

    val activeCode = if (ed.activeCodeTab == HtmlCssTech.HTML) ed.htmlCode else ed.cssCode
    val currentTech = ed.activeCodeTab
    androidx.compose.runtime.key(currentTech) {
      HtmlCssCodeInputCard(
        tech = currentTech,
        code = activeCode,
        onCodeChange = { updated ->
          if (currentTech == HtmlCssTech.HTML) viewModel.updateEditorHtml(updated)
          else viewModel.updateEditorCss(updated)
        },
        onCopyCode = {
          clipboardManager.setText(AnnotatedString(activeCode))
          copiedFeedback = "${currentTech.label} code copied to clipboard."
        }
      )
    }

    // Real HTML/CSS Diagnostics Panel
    if (ed.diagnostics.isNotEmpty()) {
      val hasErrors = ed.diagnostics.any { it.severity == HtmlCssDiagnosticSeverity.ERROR }
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
          containerColor = if (hasErrors) Color(0xFFFEF2F2) else Color(0xFFFFFBEB)
        ),
        border = BorderStroke(1.dp, if (hasErrors) Color(0xFFFCA5A5) else Color(0xFFFDE68A)),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("hc_editor_diagnostics_card")
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = if (hasErrors) Icons.Default.ErrorOutline else Icons.Default.WarningAmber,
              contentDescription = "Diagnostics",
              tint = if (hasErrors) Color(0xFFDC2626) else Color(0xFFD97706),
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "HTML & CSS Validator (${ed.diagnostics.size} note${if (ed.diagnostics.size == 1) "" else "s"})",
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp,
              color = if (hasErrors) Color(0xFF991B1B) else Color(0xFF92400E)
            )
          }
          ed.diagnostics.forEach { d ->
            val tagColor = if (d.severity == HtmlCssDiagnosticSeverity.ERROR) Color(0xFFB91C1C) else Color(0xFF92400E)
            Text(
              text = "[${d.language}${d.line?.let { " Line $it" } ?: ""}] ${d.message}",
              fontSize = 12.sp,
              color = tagColor
            )
          }
        }
      }
    }

    // Responsive Preview Controls (Mobile / Tablet / Desktop + Fullscreen)
    Card(
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Live Browser Preview",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp,
            color = Color(0xFF0F172A)
          )
          IconButton(
            onClick = { viewModel.toggleFullScreenPreview(true) },
            modifier = Modifier
              .size(48.dp)
              .testTag("hc_editor_fullscreen_button")
          ) {
            Icon(
              imageVector = Icons.Default.Fullscreen,
              contentDescription = "Open full-screen preview",
              tint = Color(0xFFE11D48)
            )
          }
        }

        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          HtmlCssPreviewViewport.entries.forEach { vp ->
            val selected = ed.viewportMode == vp
            val icon = when (vp) {
              HtmlCssPreviewViewport.MOBILE -> Icons.Default.PhoneAndroid
              HtmlCssPreviewViewport.TABLET -> Icons.Default.TabletAndroid
              HtmlCssPreviewViewport.DESKTOP -> Icons.Default.DesktopWindows
            }
            FilterChip(
              selected = selected,
              onClick = { viewModel.setPreviewViewport(vp) },
              leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
              label = { Text(vp.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = Color(0xFFFFE4E6),
                selectedLabelColor = Color(0xFF9F1239)
              ),
              modifier = Modifier.testTag("hc_viewport_${vp.name.lowercase()}")
            )
          }
        }

        // Responsive Framed WebView Container
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF1F5F9), RoundedCornerShape(12.dp))
            .padding(8.dp),
          contentAlignment = Alignment.TopCenter
        ) {
          val widthModifier = when (val maxDp = ed.viewportMode.maxWidthDp) {
            null -> Modifier.fillMaxWidth()
            else -> Modifier.fillMaxWidth().widthIn(max = maxDp.dp)
          }
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
            modifier = widthModifier
              .height(300.dp)
              .testTag("hc_live_webview_container")
          ) {
            IsolatedHtmlCssWebView(
              renderedDocument = ed.renderedDocument,
              runVersion = ed.runVersion,
              modifier = Modifier.fillMaxSize()
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
  }

  // Save Webpage Dialog
  if (showSaveDialog) {
    AlertDialog(
      onDismissRequest = { showSaveDialog = false },
      title = { Text("Save Webpage", fontWeight = FontWeight.Bold) },
      text = {
        OutlinedTextField(
          value = saveTitleInput,
          onValueChange = { saveTitleInput = it },
          label = { Text("Page Title") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("hc_editor_save_title_input")
        )
      },
      confirmButton = {
        Button(
          onClick = {
            viewModel.saveCurrentPage(saveTitleInput)
            showSaveDialog = false
          },
          modifier = Modifier.testTag("hc_editor_save_confirm_btn")
        ) {
          Text("Save")
        }
      },
      dismissButton = {
        TextButton(onClick = { showSaveDialog = false }) {
          Text("Cancel")
        }
      }
    )
  }

  // Full-Screen Preview Modal Dialog
  if (ed.isFullScreenPreview) {
    Dialog(
      onDismissRequest = { viewModel.toggleFullScreenPreview(false) },
      properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
      Surface(
        modifier = Modifier
          .fillMaxSize()
          .testTag("hc_fullscreen_preview_dialog"),
        color = Color.White
      ) {
        Column(modifier = Modifier.fillMaxSize()) {
          Surface(
            color = Color(0xFF881337),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Laptop, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Full-Screen Preview (${ed.viewportMode.label})",
                  fontWeight = FontWeight.Bold,
                  fontSize = 14.sp,
                  color = Color.White
                )
              }
              IconButton(
                onClick = { viewModel.toggleFullScreenPreview(false) },
                modifier = Modifier
                  .size(48.dp)
                  .testTag("hc_editor_close_fullscreen_btn")
              ) {
                Icon(
                  imageVector = Icons.Default.FullscreenExit,
                  contentDescription = "Exit full-screen preview",
                  tint = Color.White
                )
              }
            }
          }
          IsolatedHtmlCssWebView(
            renderedDocument = ed.renderedDocument,
            runVersion = ed.runVersion,
            modifier = Modifier.weight(1f).fillMaxWidth()
          )
        }
      }
    }
  }
}

@Composable
private fun HtmlCssCodeInputCard(
  tech: HtmlCssTech,
  code: String,
  onCodeChange: (String) -> Unit,
  onCopyCode: () -> Unit
) {
  var textFieldValue by remember(tech) {
    mutableStateOf(TextFieldValue(text = code, selection = TextRange(code.length)))
  }
  LaunchedEffect(code, tech) {
    if (textFieldValue.text != code) {
      val clamped = textFieldValue.selection.start.coerceIn(0, code.length)
      textFieldValue = TextFieldValue(text = code, selection = TextRange(clamped))
    }
  }
  val syntaxVisual = remember(tech) { HtmlCssSyntaxVisualTransformation(tech) }
  val lines = remember(code) { code.ifEmpty { "" }.split('\n') }
  val lineNumbersText = remember(lines.size) { (1..lines.size.coerceAtLeast(1)).joinToString("\n") }

  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2E)),
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 210.dp, max = 300.dp)
  ) {
    Column(modifier = Modifier.fillMaxSize().padding(10.dp)) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = if (tech == HtmlCssTech.HTML) "index.html (HTML5)" else "styles.css (CSS3)",
          fontSize = 11.5.sp,
          fontWeight = FontWeight.Bold,
          color = if (tech == HtmlCssTech.HTML) Color(0xFFFB7185) else Color(0xFF60A5FA)
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("${lines.size} lines", fontSize = 11.sp, color = Color(0xFF94A3B8))
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .clickable { onCopyCode() }
              .padding(4.dp)
              .testTag("hc_editor_copy_button")
          ) {
            Icon(Icons.Default.ContentCopy, contentDescription = "Copy code", tint = Color(0xFF38BDF8), modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Copy", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF38BDF8))
          }
        }
      }

      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color(0xFF0F172A), RoundedCornerShape(10.dp))
          .border(1.dp, Color(0xFF334155), RoundedCornerShape(10.dp))
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 8.dp, vertical = 10.dp)
      ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
          Text(
            text = lineNumbersText,
            style = TextStyle(
              fontFamily = FontFamily.Monospace,
              fontSize = 12.5.sp,
              lineHeight = 18.sp,
              color = Color(0xFF64748B),
              textAlign = TextAlign.End
            ),
            modifier = Modifier
              .widthIn(min = 26.dp)
              .padding(end = 10.dp)
          )
          Box(
            modifier = Modifier
              .weight(1f)
              .horizontalScroll(rememberScrollState())
          ) {
            BasicTextField(
              value = textFieldValue,
              onValueChange = { incoming ->
                val adjusted = CodeEditorHelpers.applyAutoIndentation(textFieldValue, incoming)
                textFieldValue = adjusted
                if (adjusted.text != code) onCodeChange(adjusted.text)
              },
              textStyle = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = Color(0xFFF8FAFC)
              ),
              cursorBrush = SolidColor(if (tech == HtmlCssTech.HTML) Color(0xFFFB7185) else Color(0xFF60A5FA)),
              visualTransformation = syntaxVisual,
              modifier = Modifier
                .fillMaxWidth()
                .widthIn(min = 240.dp)
                .heightIn(min = 140.dp)
                .testTag("hc_editor_code_input")
            )
          }
        }
      }
    }
  }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun IsolatedHtmlCssWebView(
  renderedDocument: String,
  runVersion: Int,
  modifier: Modifier = Modifier
) {
  AndroidView(
    factory = { context ->
      WebView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
          ViewGroup.LayoutParams.MATCH_PARENT,
          ViewGroup.LayoutParams.MATCH_PARENT
        )
        try {
          settings.javaScriptEnabled = false
          settings.allowFileAccess = false
          settings.allowContentAccess = false
          settings.domStorageEnabled = false
          settings.setSupportMultipleWindows(false)
        } catch (_: Throwable) {
        }
        webViewClient = object : WebViewClient() {
          override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
            return true
          }

          override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
            val scheme = request?.url?.scheme?.lowercase()
            return if (scheme == "http" || scheme == "https" || scheme == "file" || scheme == "content") {
              WebResourceResponse("text/plain", "utf-8", 403, "Blocked", emptyMap(), null)
            } else {
              null
            }
          }
        }
      }
    },
    update = { webView ->
      val desiredKey = Pair(runVersion, renderedDocument)
      if (webView.tag != desiredKey) {
        webView.tag = desiredKey
        try {
          webView.loadDataWithBaseURL(null, renderedDocument, "text/html", "UTF-8", null)
        } catch (_: Throwable) {
        }
      }
    },
    onRelease = { webView ->
      runCatching {
        webView.stopLoading()
        webView.clearHistory()
        webView.removeAllViews()
        webView.destroy()
      }
    },
    modifier = modifier
  )
}
