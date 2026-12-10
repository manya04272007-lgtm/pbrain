package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.example.model.HtmlCssTech

class HtmlCssSyntaxVisualTransformation(
  private val tech: HtmlCssTech
) : VisualTransformation {
  override fun filter(text: AnnotatedString): TransformedText {
    return TransformedText(
      text = highlightHtmlCssSyntax(text.text, tech),
      offsetMapping = OffsetMapping.Identity
    )
  }
}

fun highlightHtmlCssSyntax(code: String, tech: HtmlCssTech): AnnotatedString {
  if (code.isEmpty()) return AnnotatedString("")
  return if (tech == HtmlCssTech.HTML) highlightHtml(code) else highlightCss(code)
}

private fun highlightHtml(code: String): AnnotatedString {
  val baseColor = Color(0xFFF8FAFC)
  val tagColor = Color(0xFFFB7185)       // Rose pink for <tag>
  val attrNameColor = Color(0xFFFDE047)  // Amber yellow for attributes
  val stringColor = Color(0xFF86EFAC)    // Mint green for "..." values
  val commentColor = Color(0xFF64748B)   // Muted slate for <!-- ... -->
  val entityColor = Color(0xFF60A5FA)    // Sky blue for &amp; / &lt;

  return buildAnnotatedString {
    append(code)
    addStyle(SpanStyle(color = baseColor), 0, code.length)

    var i = 0
    val n = code.length
    while (i < n) {
      if (code.startsWith("<!--", i)) {
        val end = code.indexOf("-->", i + 4).let { if (it == -1) n else it + 3 }
        addStyle(SpanStyle(color = commentColor), i, end)
        i = end
        continue
      }
      if (code[i] == '<') {
        val tagEnd = code.indexOf('>', i + 1).let { if (it == -1) n else it + 1 }
        // Highlight tag name
        var cursor = i + 1
        if (cursor < n && (code[cursor] == '/' || code[cursor] == '!')) cursor++
        var nameEnd = cursor
        while (nameEnd < tagEnd && (code[nameEnd].isLetterOrDigit() || code[nameEnd] == '-' || code[nameEnd] == '_')) {
          nameEnd++
        }
        addStyle(SpanStyle(color = tagColor, fontWeight = FontWeight.Bold), i, nameEnd.coerceAtMost(n))
        if (tagEnd > i && code[tagEnd - 1] == '>') {
          addStyle(SpanStyle(color = tagColor, fontWeight = FontWeight.Bold), tagEnd - 1, tagEnd)
        }

        // Highlight attributes & quoted values inside <...>
        var k = nameEnd
        while (k < tagEnd) {
          val ch = code[k]
          if (ch == '"' || ch == '\'') {
            var qEnd = k + 1
            while (qEnd < tagEnd && code[qEnd] != ch) qEnd++
            if (qEnd < tagEnd) qEnd++
            addStyle(SpanStyle(color = stringColor), k, qEnd.coerceAtMost(n))
            k = qEnd
            continue
          }
          if (ch.isLetter() || ch == '-') {
            var aEnd = k + 1
            while (aEnd < tagEnd && (code[aEnd].isLetterOrDigit() || code[aEnd] == '-')) aEnd++
            addStyle(SpanStyle(color = attrNameColor), k, aEnd.coerceAtMost(n))
            k = aEnd
            continue
          }
          k++
        }
        i = tagEnd
        continue
      }
      if (code[i] == '&') {
        val semi = code.indexOf(';', i + 1)
        if (semi != -1 && semi - i <= 10) {
          addStyle(SpanStyle(color = entityColor, fontWeight = FontWeight.SemiBold), i, semi + 1)
          i = semi + 1
          continue
        }
      }
      i++
    }
  }
}

private fun highlightCss(code: String): AnnotatedString {
  val baseColor = Color(0xFFF8FAFC)
  val selectorColor = Color(0xFFFB7185)  // Rose for selectors / @rules
  val propColor = Color(0xFF60A5FA)      // Sky blue for properties
  val valueColor = Color(0xFFFDE047)     // Warm yellow for values & numbers
  val stringColor = Color(0xFF86EFAC)    // Mint green for strings
  val commentColor = Color(0xFF64748B)   // Slate for /* ... */

  return buildAnnotatedString {
    append(code)
    addStyle(SpanStyle(color = baseColor), 0, code.length)

    var i = 0
    val n = code.length
    var braceDepth = 0

    while (i < n) {
      val ch = code[i]
      if (ch == '/' && i + 1 < n && code[i + 1] == '*') {
        val end = code.indexOf("*/", i + 2).let { if (it == -1) n else it + 2 }
        addStyle(SpanStyle(color = commentColor), i, end)
        i = end
        continue
      }
      if (ch == '"' || ch == '\'') {
        var qEnd = i + 1
        while (qEnd < n) {
          if (code[qEnd] == '\\' && qEnd + 1 < n) {
            qEnd += 2
            continue
          }
          if (code[qEnd] == ch) {
            qEnd++
            break
          }
          qEnd++
        }
        addStyle(SpanStyle(color = stringColor), i, qEnd.coerceAtMost(n))
        i = qEnd
        continue
      }
      if (ch == '{') {
        braceDepth++
        i++
        continue
      }
      if (ch == '}') {
        braceDepth = (braceDepth - 1).coerceAtLeast(0)
        i++
        continue
      }

      if (braceDepth == 0 || ch == '@') {
        // Highlight selector or at-rule up to { or newline
        var end = i + 1
        while (end < n && code[end] != '{' && code[end] != '\n' && !(code[end] == '/' && end + 1 < n && code[end + 1] == '*')) {
          end++
        }
        addStyle(SpanStyle(color = selectorColor, fontWeight = FontWeight.Bold), i, end)
        i = end
        continue
      } else {
        // Inside rule: check property: value;
        val colon = code.indexOf(':', i)
        val lineEnd = code.indexOf('\n', i).let { if (it == -1) n else it }
        val braceOpen = code.indexOf('{', i).let { if (it == -1) n else it }
        if (colon in i until minOf(lineEnd, braceOpen)) {
          addStyle(SpanStyle(color = propColor), i, colon)
          val semi = code.indexOf(';', colon + 1).let { if (it == -1) lineEnd else minOf(it, lineEnd) }
          addStyle(SpanStyle(color = valueColor), colon + 1, semi)
          i = semi
          continue
        }
      }
      i++
    }
  }
}
