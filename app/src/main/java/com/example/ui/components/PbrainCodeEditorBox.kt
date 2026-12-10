package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CompilerLanguage

/**
 * Shared dark-IDE monospace code editor with line numbers, Prism-inspired syntax highlighting,
 * automatic indentation on newline, horizontal & vertical scrollbars, and quick Indent/Copy tools.
 */
@Composable
fun PbrainCodeEditorCard(
  value: TextFieldValue,
  onValueChange: (TextFieldValue) -> Unit,
  language: CompilerLanguage,
  headerTitle: String,
  editorTestTag: String,
  modifier: Modifier = Modifier,
  lineNumbersTestTag: String? = null,
  placeholderText: String = "Write ${language.displayName} code here...",
  minHeight: Dp = 180.dp,
  maxHeight: Dp = 360.dp,
  accentColor: Color = Color(0xFF38BDF8),
  headerColor: Color = Color(0xFF94A3B8),
  visualTransformation: VisualTransformation? = null,
  headerActions: @Composable RowScope.() -> Unit = {}
) {
  val clipboard = LocalClipboardManager.current
  val syntaxVisual = remember(language, visualTransformation) {
    visualTransformation ?: CodeSyntaxVisualTransformation(language)
  }
  val lineCount = remember(value.text) {
    value.text.count { it == '\n' } + 1
  }
  val lineNumbersText = remember(lineCount) {
    (1..lineCount).joinToString("\n")
  }
  var copiedFlash by remember { mutableStateOf(false) }

  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2E)),
    border = BorderStroke(1.dp, Color(0xFF2D3548)),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.weight(1f)
        ) {
          Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFFF5F56)))
          Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFFFBD2E)))
          Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF27C93F)))
          Text(
            text = headerTitle,
            fontSize = 11.5.sp,
            color = headerColor,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 4.dp)
          )
        }

        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = Color(0xFF283247),
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .clickable {
                val sel = value.selection
                val start = minOf(sel.start, sel.end).coerceIn(0, value.text.length)
                val end = maxOf(sel.start, sel.end).coerceIn(0, value.text.length)
                val updated = buildString {
                  append(value.text, 0, start)
                  append("  ")
                  append(value.text, end, value.text.length)
                }
                onValueChange(TextFieldValue(updated, TextRange(start + 2)))
              }
          ) {
            Text(
              text = "Tab",
              fontSize = 10.5.sp,
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.SemiBold,
              color = Color(0xFFCBD5E1),
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
            )
          }

          Surface(
            shape = RoundedCornerShape(6.dp),
            color = Color(0xFF283247),
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .clickable {
                clipboard.setText(AnnotatedString(value.text))
                copiedFlash = true
              }
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp),
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
              Icon(
                imageVector = Icons.Default.ContentCopy,
                contentDescription = "Copy code",
                tint = Color(0xFFCBD5E1),
                modifier = Modifier.size(11.dp)
              )
              Text(
                text = if (copiedFlash) "Copied" else "Copy",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (copiedFlash) Color(0xFF34D399) else Color(0xFFCBD5E1)
              )
            }
          }

          headerActions()
        }
      }

      val vertScroll = rememberScrollState()
      val horizScroll = rememberScrollState()
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = minHeight, max = maxHeight)
          .background(Color(0xFF141622), RoundedCornerShape(10.dp))
          .border(1.dp, Color(0xFF334155), RoundedCornerShape(10.dp))
          .verticalScroll(vertScroll)
          .padding(horizontal = 10.dp, vertical = 10.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.Top
        ) {
          Text(
            text = lineNumbersText,
            style = TextStyle(
              fontFamily = FontFamily.Monospace,
              fontSize = 12.5.sp,
              lineHeight = 19.sp,
              color = Color(0xFF64748B),
              textAlign = TextAlign.End
            ),
            modifier = Modifier
              .widthIn(min = 26.dp)
              .padding(end = 10.dp)
              .let { base ->
                if (lineNumbersTestTag != null) base.testTag(lineNumbersTestTag) else base
              }
          )

          Box(
            modifier = Modifier
              .weight(1f)
              .horizontalScroll(horizScroll)
          ) {
            if (value.text.isEmpty()) {
              Text(
                text = placeholderText,
                style = TextStyle(
                  fontFamily = FontFamily.Monospace,
                  fontSize = 12.5.sp,
                  lineHeight = 19.sp,
                  color = Color(0xFF475569)
                )
              )
            }
            BasicTextField(
              value = value,
              onValueChange = { incoming ->
                copiedFlash = false
                val adjusted = CodeEditorHelpers.applyAutoIndentation(value, incoming)
                onValueChange(adjusted)
              },
              textStyle = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = 12.5.sp,
                lineHeight = 19.sp,
                color = Color(0xFFF8FAFC)
              ),
              cursorBrush = SolidColor(accentColor),
              visualTransformation = syntaxVisual,
              modifier = Modifier
                .fillMaxWidth()
                .widthIn(min = 240.dp)
                .defaultMinSize(minHeight = (minHeight - 20.dp).coerceAtLeast(80.dp))
                .testTag(editorTestTag)
            )
          }
        }
      }
    }
  }
}

/**
 * Convenience overload for ViewModel states backed by a plain [String].
 */
@Composable
fun PbrainCodeEditorCard(
  code: String,
  onCodeChange: (String) -> Unit,
  language: CompilerLanguage,
  headerTitle: String,
  editorTestTag: String,
  modifier: Modifier = Modifier,
  lineNumbersTestTag: String? = null,
  placeholderText: String = "Write ${language.displayName} code here...",
  minHeight: Dp = 180.dp,
  maxHeight: Dp = 360.dp,
  accentColor: Color = Color(0xFF38BDF8),
  headerColor: Color = Color(0xFF94A3B8),
  visualTransformation: VisualTransformation? = null,
  headerActions: @Composable RowScope.() -> Unit = {}
) {
  var fieldState by remember {
    mutableStateOf(TextFieldValue(code, TextRange(code.length)))
  }
  if (fieldState.text != code) {
    val clamped = fieldState.selection.start.coerceIn(0, code.length)
    fieldState = TextFieldValue(code, TextRange(clamped))
  }

  PbrainCodeEditorCard(
    value = fieldState,
    onValueChange = { adjusted ->
      fieldState = adjusted
      if (adjusted.text != code) {
        onCodeChange(adjusted.text)
      }
    },
    language = language,
    headerTitle = headerTitle,
    editorTestTag = editorTestTag,
    modifier = modifier,
    lineNumbersTestTag = lineNumbersTestTag,
    placeholderText = placeholderText,
    minHeight = minHeight,
    maxHeight = maxHeight,
    accentColor = accentColor,
    headerColor = headerColor,
    visualTransformation = visualTransformation,
    headerActions = headerActions
  )
}
