package com.example.data

import com.example.model.HtmlCssDiagnostic
import com.example.model.HtmlCssDiagnosticSeverity
import com.example.model.HtmlCssPracticeEvaluation
import com.example.model.HtmlCssPracticeExercise
import com.example.model.HtmlCssPreviewViewport

object HtmlCssCodeEngine {

  private val voidTags = setOf(
    "area", "base", "br", "col", "embed", "hr", "img", "input",
    "link", "meta", "param", "source", "track", "wbr"
  )

  private val deprecatedTags = setOf("center", "font", "marquee", "blink", "big")

  /**
   * Combines HTML & CSS into an isolated, JavaScript-disabled, safe HTML5 document for WebView rendering.
   */
  fun buildCombinedDocument(
    html: String,
    css: String,
    viewportMode: HtmlCssPreviewViewport = HtmlCssPreviewViewport.MOBILE
  ): String {
    val sanitizedHtml = stripScriptTags(html.trim())
    val viewportMeta = when (viewportMode) {
      HtmlCssPreviewViewport.MOBILE -> "<meta name=\"viewport\" content=\"width=360, initial-scale=1.0\">"
      HtmlCssPreviewViewport.TABLET -> "<meta name=\"viewport\" content=\"width=640, initial-scale=1.0\">"
      HtmlCssPreviewViewport.DESKTOP -> "<meta name=\"viewport\" content=\"width=1024, initial-scale=1.0\">"
    }
    val sandboxCsp = "<meta http-equiv=\"Content-Security-Policy\" content=\"default-src 'none'; style-src 'unsafe-inline'; img-src data:; font-src data:;\">"
    val styleBlock = if (css.isNotBlank()) "<style>\n$css\n</style>" else ""

    if (sanitizedHtml.isBlank()) {
      return """<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
$viewportMeta
$sandboxCsp
$styleBlock
</head>
<body style="font-family:sans-serif;padding:20px;color:#475569;">
<p>Write HTML markup and tap <strong>Run</strong> to inspect your live preview.</p>
</body>
</html>"""
    }

    val hasHtmlRoot = sanitizedHtml.contains("<html", ignoreCase = true)
    if (!hasHtmlRoot) {
      return """<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
$viewportMeta
$sandboxCsp
$styleBlock
</head>
<body>
$sanitizedHtml
</body>
</html>"""
    }

    val headCloseIdx = sanitizedHtml.indexOf("</head>", ignoreCase = true)
    return if (headCloseIdx >= 0) {
      buildString {
        append(sanitizedHtml.substring(0, headCloseIdx))
        append("\n")
        append(viewportMeta)
        append("\n")
        append(sandboxCsp)
        if (styleBlock.isNotEmpty()) {
          append("\n")
          append(styleBlock)
        }
        append("\n")
        append(sanitizedHtml.substring(headCloseIdx))
      }
    } else {
      val bodyOpenIdx = sanitizedHtml.indexOf("<body", ignoreCase = true)
      if (bodyOpenIdx >= 0) {
        buildString {
          append(sanitizedHtml.substring(0, bodyOpenIdx))
          append("\n<head>\n")
          append(viewportMeta)
          append("\n")
          append(sandboxCsp)
          if (styleBlock.isNotEmpty()) {
            append("\n")
            append(styleBlock)
          }
          append("\n</head>\n")
          append(sanitizedHtml.substring(bodyOpenIdx))
        }
      } else {
        """$sanitizedHtml
$styleBlock"""
      }
    }
  }

  private fun stripScriptTags(input: String): String {
    return input
      .replace(Regex("(?is)<script\\b[^>]*>.*?</script>"), "<!-- script execution disabled in isolated sandbox -->")
      .replace(Regex("(?i)\\son[a-z]+\\s*=\\s*(\"[^\"]*\"|'[^']*'|[^\\s>]+)"), "")
  }

  /**
   * Lightweight real static validator reporting unclosed/mismatched HTML tags and CSS syntax mistakes.
   */
  fun validateHtmlAndCss(html: String, css: String): List<HtmlCssDiagnostic> {
    val diagnostics = mutableListOf<HtmlCssDiagnostic>()
    diagnostics += validateHtml(html)
    diagnostics += validateCss(css)
    return diagnostics
  }

  private fun validateHtml(html: String): List<HtmlCssDiagnostic> {
    if (html.isBlank()) {
      return listOf(
        HtmlCssDiagnostic(
          line = 1,
          language = "HTML",
          severity = HtmlCssDiagnosticSeverity.ERROR,
          message = "HTML editor is empty. Add at least one element such as <h1>Hello</h1>."
        )
      )
    }

    val diagnostics = mutableListOf<HtmlCssDiagnostic>()
    val cleanComments = maskHtmlComments(html)
    val tagStack = ArrayDeque<Pair<String, Int>>()

    val tagRegex = Regex("<(/?)([a-zA-Z][a-zA-Z0-9-]*)([^>]*)>")
    for (match in tagRegex.findAll(cleanComments)) {
      val isClosing = match.groupValues[1] == "/"
      val tagName = match.groupValues[2].lowercase()
      val attrs = match.groupValues[3]
      val lineNumber = lineNumberAt(html, match.range.first)

      if (tagName == "script") {
        diagnostics += HtmlCssDiagnostic(
          line = lineNumber,
          language = "HTML",
          severity = HtmlCssDiagnosticSeverity.WARNING,
          message = "<script> is blocked in the HTML & CSS isolated sandbox preview."
        )
        continue
      }

      if (!isClosing && deprecatedTags.contains(tagName)) {
        diagnostics += HtmlCssDiagnostic(
          line = lineNumber,
          language = "HTML",
          severity = HtmlCssDiagnosticSeverity.WARNING,
          message = "<$tagName> is obsolete in HTML5; use semantic HTML and CSS instead."
        )
      }

      if (!isClosing && tagName == "img" && !attrs.contains("alt=", ignoreCase = true)) {
        diagnostics += HtmlCssDiagnostic(
          line = lineNumber,
          language = "HTML",
          severity = HtmlCssDiagnosticSeverity.WARNING,
          message = "<img> should include an alt attribute for accessibility."
        )
      }

      val isSelfClosing = attrs.trimEnd().endsWith("/") || voidTags.contains(tagName)
      if (!isClosing && !isSelfClosing) {
        tagStack.addLast(tagName to lineNumber)
      } else if (isClosing) {
        if (voidTags.contains(tagName)) {
          diagnostics += HtmlCssDiagnostic(
            line = lineNumber,
            language = "HTML",
            severity = HtmlCssDiagnosticSeverity.WARNING,
            message = "</$tagName> is unnecessary because <$tagName> is an HTML void element."
          )
        } else if (tagStack.isEmpty()) {
          diagnostics += HtmlCssDiagnostic(
            line = lineNumber,
            language = "HTML",
            severity = HtmlCssDiagnosticSeverity.ERROR,
            message = "Unexpected closing tag </$tagName> with no matching opening <$tagName>."
          )
        } else {
          val (expectedTag, openLine) = tagStack.last()
          if (expectedTag == tagName) {
            tagStack.removeLast()
          } else {
            val idxInStack = tagStack.indexOfLast { it.first == tagName }
            if (idxInStack >= 0) {
              while (tagStack.size - 1 > idxInStack) {
                val (unclosed, uLine) = tagStack.removeLast()
                diagnostics += HtmlCssDiagnostic(
                  line = uLine,
                  language = "HTML",
                  severity = HtmlCssDiagnosticSeverity.ERROR,
                  message = "Unclosed <$unclosed> tag opened on line $uLine before </$tagName>."
                )
              }
              tagStack.removeLast()
            } else {
              diagnostics += HtmlCssDiagnostic(
                line = lineNumber,
                language = "HTML",
                severity = HtmlCssDiagnosticSeverity.ERROR,
                message = "Mismatched closing tag </$tagName>; expected </$expectedTag> (opened line $openLine)."
              )
            }
          }
        }
      }
    }

    while (tagStack.isNotEmpty()) {
      val (unclosed, openLine) = tagStack.removeLast()
      diagnostics += HtmlCssDiagnostic(
        line = openLine,
        language = "HTML",
        severity = HtmlCssDiagnosticSeverity.ERROR,
        message = "Missing closing tag </$unclosed> (opened on line $openLine)."
      )
    }

    // Check unclosed angle brackets outside comments
    val openCount = cleanComments.count { it == '<' }
    val closeCount = cleanComments.count { it == '>' }
    if (openCount != closeCount) {
      diagnostics += HtmlCssDiagnostic(
        line = null,
        language = "HTML",
        severity = HtmlCssDiagnosticSeverity.ERROR,
        message = "Unbalanced '<' and '>' brackets detected in HTML markup."
      )
    }

    return diagnostics
  }

  private fun validateCss(css: String): List<HtmlCssDiagnostic> {
    if (css.isBlank()) return emptyList()

    val diagnostics = mutableListOf<HtmlCssDiagnostic>()
    val masked = maskCssComments(css)
    val braceLines = ArrayDeque<Int>()
    var inStringQuote: Char? = null

    var i = 0
    while (i < masked.length) {
      val ch = masked[i]
      if (inStringQuote != null) {
        if (ch == '\\' && i + 1 < masked.length) {
          i += 2
          continue
        }
        if (ch == inStringQuote) {
          inStringQuote = null
        }
      } else {
        when (ch) {
          '"', '\'' -> inStringQuote = ch
          '{' -> braceLines.addLast(lineNumberAt(css, i))
          '}' -> {
            if (braceLines.isEmpty()) {
              diagnostics += HtmlCssDiagnostic(
                line = lineNumberAt(css, i),
                language = "CSS",
                severity = HtmlCssDiagnosticSeverity.ERROR,
                message = "Unexpected closing '}' brace with no matching '{'."
              )
            } else {
              braceLines.removeLast()
            }
          }
        }
      }
      i++
    }

    while (braceLines.isNotEmpty()) {
      val openLine = braceLines.removeFirst()
      diagnostics += HtmlCssDiagnostic(
        line = openLine,
        language = "CSS",
        severity = HtmlCssDiagnosticSeverity.ERROR,
        message = "Unclosed CSS rule block '{' opened on line $openLine."
      )
    }

    // Validate declaration lines inside standard CSS rules
    var depth = 0
    masked.lines().forEachIndexed { idx, rawLine ->
      val lineNum = idx + 1
      val trimmed = rawLine.trim()
      val opens = trimmed.count { it == '{' }
      val closes = trimmed.count { it == '}' }
      val startsAtDepth = depth
      if (startsAtDepth >= 1 && !trimmed.startsWith("@") && trimmed.isNotEmpty() && !trimmed.contains("{") && !trimmed.contains("}")) {
        if (!trimmed.contains(":") && !trimmed.endsWith(",")) {
          diagnostics += HtmlCssDiagnostic(
            line = lineNum,
            language = "CSS",
            severity = HtmlCssDiagnosticSeverity.ERROR,
            message = "Invalid CSS declaration '$trimmed' — missing ':' separator (property: value;)."
          )
        } else if (trimmed.contains(":") && !trimmed.endsWith(";")) {
          diagnostics += HtmlCssDiagnostic(
            line = lineNum,
            language = "CSS",
            severity = HtmlCssDiagnosticSeverity.WARNING,
            message = "Missing trailing ';' after CSS declaration on line $lineNum."
          )
        }
      }
      depth = (depth + opens - closes).coerceAtLeast(0)
    }

    return diagnostics
  }

  fun evaluatePracticeAttempt(
    exercise: HtmlCssPracticeExercise,
    html: String,
    css: String
  ): HtmlCssPracticeEvaluation {
    val diagnostics = validateHtmlAndCss(html, css)
    val hasFatalError = diagnostics.any { it.severity == HtmlCssDiagnosticSeverity.ERROR }

    val lowerHtml = html.lowercase()
    val lowerCss = css.lowercase()
    val passedChecks = mutableListOf<String>()
    val missingChecks = mutableListOf<String>()

    exercise.requiredHtmlTokens.forEach { token ->
      if (lowerHtml.contains(token.lowercase())) {
        passedChecks += "HTML contains '$token'"
      } else {
        missingChecks += "HTML missing '$token'"
      }
    }

    exercise.requiredCssTokens.forEach { token ->
      if (lowerCss.contains(token.lowercase())) {
        passedChecks += "CSS uses '$token'"
      } else {
        missingChecks += "CSS missing '$token'"
      }
    }

    val passed = !hasFatalError && missingChecks.isEmpty()
    val summary = when {
      hasFatalError -> "Fix syntax errors in HTML/CSS before completing this challenge."
      passed -> "Great work! All ${passedChecks.size} structural & styling checks passed."
      else -> "${passedChecks.size} of ${passedChecks.size + missingChecks.size} checks passed. Check missing items below."
    }

    return HtmlCssPracticeEvaluation(
      exerciseId = exercise.id,
      passed = passed,
      summary = summary,
      passedChecks = passedChecks,
      missingChecks = missingChecks,
      diagnostics = diagnostics
    )
  }

  private fun maskHtmlComments(input: String): String {
    return input.replace(Regex("(?s)<!--.*?-->")) { match ->
      match.value.map { if (it == '\n') '\n' else ' ' }.joinToString("")
    }
  }

  private fun maskCssComments(input: String): String {
    return input.replace(Regex("(?s)/\\*.*?\\*/")) { match ->
      match.value.map { if (it == '\n') '\n' else ' ' }.joinToString("")
    }
  }

  private fun lineNumberAt(text: String, index: Int): Int {
    var line = 1
    val end = index.coerceAtMost(text.length)
    for (i in 0 until end) {
      if (text[i] == '\n') line++
    }
    return line
  }
}
