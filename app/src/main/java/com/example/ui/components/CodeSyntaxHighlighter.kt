package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.example.model.CompilerLanguage

/**
 * Prism.js-inspired color themes for lightweight, zero-WebView Jetpack Compose code editors.
 */
enum class PrismHighlightTheme {
  /** Prism Tomorrow Night palette — crisp high contrast on #0F172A / #1E1E2E editors */
  TOMORROW_NIGHT,
  /** Prism Default Light palette — crisp readability on #FFFFFF / #F8FAFC editors */
  PRISM_LIGHT
}

private data class PrismTokenPalette(
  val base: Color,
  val comment: Color,
  val keyword: Color,
  val string: Color,
  val number: Color,
  val constant: Color,
  val function: Color,
  val className: Color,
  val builtin: Color,
  val decorator: Color,
  val operator: Color,
  val punctuation: Color,
  val variable: Color
)

private val PrismTomorrowNightPalette = PrismTokenPalette(
  base = Color(0xFFCCCED6),
  comment = Color(0xFF7D8590),
  keyword = Color(0xFFCC99CD),
  string = Color(0xFF7EC699),
  number = Color(0xFFF08D49),
  constant = Color(0xFFF8C555),
  function = Color(0xFF67CDCC),
  className = Color(0xFFF8C555),
  builtin = Color(0xFF60A5FA),
  decorator = Color(0xFFE2777A),
  operator = Color(0xFF67CDCC),
  punctuation = Color(0xFF94A3B8),
  variable = Color(0xFFE2777A)
)

private val PrismLightPalette = PrismTokenPalette(
  base = Color(0xFF1E293B),
  comment = Color(0xFF64748B),
  keyword = Color(0xFF7C3AED),
  string = Color(0xFF15803D),
  number = Color(0xFFC2410C),
  constant = Color(0xFFB45309),
  function = Color(0xFF2563EB),
  className = Color(0xFF0369A1),
  builtin = Color(0xFF1D4ED8),
  decorator = Color(0xFFBE123C),
  operator = Color(0xFF0E7490),
  punctuation = Color(0xFF64748B),
  variable = Color(0xFFBE123C)
)

private const val MAX_HIGHLIGHT_CHARS = 28_000

class CodeSyntaxVisualTransformation(
  private val language: CompilerLanguage,
  private val theme: PrismHighlightTheme = PrismHighlightTheme.TOMORROW_NIGHT
) : VisualTransformation {
  override fun filter(text: AnnotatedString): TransformedText {
    return TransformedText(
      text = highlightSyntax(text.text, language, theme),
      offsetMapping = OffsetMapping.Identity
    )
  }
}

object CodeEditorHelpers {

  fun applyAutoIndentation(
    previous: TextFieldValue,
    incoming: TextFieldValue
  ): TextFieldValue {
    val oldText = previous.text
    val newText = incoming.text
    if (newText.length != oldText.length + 1) return incoming

    val cursor = incoming.selection.start
    if (cursor <= 0 || cursor > newText.length) return incoming
    if (newText[cursor - 1] != '\n') return incoming

    val prevLineStart = newText.lastIndexOf('\n', cursor - 2).let { if (it == -1) 0 else it + 1 }
    val prevLine = newText.substring(prevLineStart, cursor - 1)
    val baseIndent = prevLine.takeWhile { it == ' ' || it == '\t' }
    val trimmed = prevLine.trimEnd()
    val extraIndent = if (trimmed.endsWith("{") || trimmed.endsWith(":")) "    " else ""
    val fullIndent = baseIndent + extraIndent
    if (fullIndent.isEmpty()) return incoming

    val updatedText = buildString(newText.length + fullIndent.length) {
      append(newText, 0, cursor)
      append(fullIndent)
      append(newText, cursor, newText.length)
    }
    val newCursor = cursor + fullIndent.length
    return incoming.copy(
      text = updatedText,
      selection = TextRange(newCursor)
    )
  }
}

/**
 * Lightweight Prism-style tokenizer and syntax highlighter supporting:
 * - Single-line (`//`, `#`) and multi-line (`/* ... */`) italicized comments
 * - Triple-quoted multi-line strings (`"""`, `'''`), template backticks (`` ` ``), single/double strings
 * - Preprocessor directives (`#include`, `<?php`), annotations/decorators (`@Composable`, `@Override`)
 * - Language keywords, booleans/constants, `PascalCase` types/classes, `func(...)` calls, builtins
 * - Decimal, hex (`0x...`), binary (`0b...`), scientific (`1e-5`), R/pipeline/comparison operators, punctuation
 */
fun highlightSyntax(
  code: String,
  language: CompilerLanguage,
  theme: PrismHighlightTheme = PrismHighlightTheme.TOMORROW_NIGHT
): AnnotatedString {
  if (code.isEmpty()) return AnnotatedString("")

  val palette = when (theme) {
    PrismHighlightTheme.TOMORROW_NIGHT -> PrismTomorrowNightPalette
    PrismHighlightTheme.PRISM_LIGHT -> PrismLightPalette
  }

  if (code.length > MAX_HIGHLIGHT_CHARS) {
    return buildAnnotatedString {
      append(code)
      addStyle(SpanStyle(color = palette.base), 0, code.length)
    }
  }

  val keywords = keywordsFor(language)
  val stdSymbols = stdSymbolsFor(language)
  val constants = constantsFor(language)
  val hashComments = language == CompilerLanguage.PYTHON ||
    language == CompilerLanguage.RUBY ||
    language == CompilerLanguage.R ||
    language == CompilerLanguage.PHP ||
    language == CompilerLanguage.BASH
  val supportsTripleStrings = language == CompilerLanguage.PYTHON || language == CompilerLanguage.KOTLIN
  val supportsBacktickTemplate = language == CompilerLanguage.JAVASCRIPT ||
    language == CompilerLanguage.BASH ||
    language == CompilerLanguage.GO

  return buildAnnotatedString {
    append(code)
    addStyle(SpanStyle(color = palette.base), 0, code.length)

    var i = 0
    val n = code.length
    while (i < n) {
      val ch = code[i]

      // 1. Preprocessor directives in C / C++ or PHP open/close tags
      if ((language == CompilerLanguage.C || language == CompilerLanguage.CPP) && ch == '#') {
        val lineEnd = code.indexOf('\n', i).let { if (it == -1) n else it }
        addStyle(
          SpanStyle(color = palette.decorator, fontWeight = FontWeight.SemiBold),
          i,
          lineEnd
        )
        i = lineEnd
        continue
      }
      if (language == CompilerLanguage.PHP && (code.startsWith("<?php", i) || code.startsWith("?>", i))) {
        val len = if (code.startsWith("<?php", i)) 5 else 2
        addStyle(SpanStyle(color = palette.decorator, fontWeight = FontWeight.Bold), i, i + len)
        i += len
        continue
      }

      // 2. Annotations / Decorators (@Override, @Composable, @property)
      if (ch == '@' && i + 1 < n && (code[i + 1].isLetter() || code[i + 1] == '_')) {
        var j = i + 2
        while (j < n && (code[j].isLetterOrDigit() || code[j] == '_' || code[j] == '.')) j++
        addStyle(
          SpanStyle(color = palette.decorator, fontWeight = FontWeight.SemiBold),
          i,
          j
        )
        i = j
        continue
      }

      // 3. Comments (//, /* ... */, #)
      if (ch == '/' && i + 1 < n && code[i + 1] == '/') {
        val lineEnd = code.indexOf('\n', i).let { if (it == -1) n else it }
        addStyle(SpanStyle(color = palette.comment, fontStyle = FontStyle.Italic), i, lineEnd)
        i = lineEnd
        continue
      }
      if (ch == '/' && i + 1 < n && code[i + 1] == '*') {
        val blockEnd = code.indexOf("*/", i + 2).let { if (it == -1) n else it + 2 }
        addStyle(SpanStyle(color = palette.comment, fontStyle = FontStyle.Italic), i, blockEnd)
        i = blockEnd
        continue
      }
      if (hashComments && ch == '#') {
        val lineEnd = code.indexOf('\n', i).let { if (it == -1) n else it }
        addStyle(SpanStyle(color = palette.comment, fontStyle = FontStyle.Italic), i, lineEnd)
        i = lineEnd
        continue
      }

      // 4. Triple-quoted multi-line strings (Python / Kotlin)
      if (supportsTripleStrings && (code.startsWith("\"\"\"", i) || code.startsWith("'''", i))) {
        val delim = code.substring(i, i + 3)
        val closeIdx = code.indexOf(delim, i + 3)
        val end = if (closeIdx == -1) n else (closeIdx + 3).coerceAtMost(n)
        addStyle(SpanStyle(color = palette.string), i, end)
        i = end
        continue
      }

      // 5. Backtick template strings (JS / Go / Bash)
      if (supportsBacktickTemplate && ch == '`') {
        var j = i + 1
        while (j < n) {
          if (code[j] == '\\' && j + 1 < n) {
            j += 2
            continue
          }
          if (code[j] == '`') {
            j++
            break
          }
          j++
        }
        addStyle(SpanStyle(color = palette.string), i, j.coerceAtMost(n))
        i = j
        continue
      }

      // 6. Standard String & Char literals
      if (ch == '"' || ch == '\'') {
        val quote = ch
        var j = i + 1
        while (j < n) {
          if (code[j] == '\\' && j + 1 < n) {
            j += 2
            continue
          }
          if (code[j] == quote || (code[j] == '\n' && quote == '\'' && language != CompilerLanguage.PYTHON)) {
            if (code[j] == quote) j++
            break
          }
          j++
        }
        addStyle(SpanStyle(color = palette.string), i, j.coerceAtMost(n))
        i = j
        continue
      }

      // 7. Numbers (hex, binary, floats, scientific notation)
      if (ch.isDigit() || (ch == '.' && i + 1 < n && code[i + 1].isDigit())) {
        var j = i + 1
        while (j < n) {
          val c = code[j]
          if (c.isLetterOrDigit() || c == '.' || c == '_') {
            j++
          } else if ((c == '+' || c == '-') && j > i && (code[j - 1] == 'e' || code[j - 1] == 'E')) {
            j++
          } else {
            break
          }
        }
        addStyle(SpanStyle(color = palette.number), i, j)
        i = j
        continue
      }

      // 8. Identifiers, Keywords, Constants, Classes, Function Calls & Std Builtins
      if (ch.isLetter() || ch == '_' || ch == '$') {
        var j = i + 1
        while (j < n && (code[j].isLetterOrDigit() || code[j] == '_')) {
          j++
        }
        val token = code.substring(i, j)
        val lookahead = skipHorizontalSpaces(code, j)
        val isFunctionCall = lookahead < n && code[lookahead] == '('
        val isAllCapsConstant = token.length >= 2 &&
          token.any { it.isLetter() } &&
          token.all { it.isUpperCase() || it.isDigit() || it == '_' }
        val isPascalType = token.first().isUpperCase() &&
          token.any { it.isLowerCase() }

        when {
          keywords.contains(token) -> {
            addStyle(SpanStyle(color = palette.keyword, fontWeight = FontWeight.Bold), i, j)
          }
          constants.contains(token) || isAllCapsConstant -> {
            addStyle(SpanStyle(color = palette.constant, fontWeight = FontWeight.SemiBold), i, j)
          }
          stdSymbols.contains(token) -> {
            addStyle(SpanStyle(color = palette.builtin), i, j)
          }
          ch == '$' && (language == CompilerLanguage.PHP || language == CompilerLanguage.BASH) -> {
            addStyle(SpanStyle(color = palette.variable), i, j)
          }
          isPascalType -> {
            addStyle(SpanStyle(color = palette.className, fontWeight = FontWeight.Medium), i, j)
          }
          isFunctionCall -> {
            addStyle(SpanStyle(color = palette.function), i, j)
          }
        }
        i = j
        continue
      }

      // 9. Multi-char & single-char Operators
      val twoOrThreeOpLen = matchMultiCharOperator(code, i)
      if (twoOrThreeOpLen > 0) {
        addStyle(SpanStyle(color = palette.operator, fontWeight = FontWeight.SemiBold), i, i + twoOrThreeOpLen)
        i += twoOrThreeOpLen
        continue
      }
      if (ch in SINGLE_OPERATORS) {
        addStyle(SpanStyle(color = palette.operator), i, i + 1)
        i++
        continue
      }

      // 10. Structural Punctuation ({ } ( ) [ ] , ; :)
      if (ch in PUNCTUATION_CHARS) {
        addStyle(SpanStyle(color = palette.punctuation), i, i + 1)
        i++
        continue
      }

      i++
    }
  }
}

private val SINGLE_OPERATORS = setOf('=', '+', '-', '*', '/', '%', '<', '>', '!', '&', '|', '^', '~', '?')
private val PUNCTUATION_CHARS = setOf('{', '}', '(', ')', '[', ']', ',', ';', ':')

private fun skipHorizontalSpaces(code: String, start: Int): Int {
  var k = start
  while (k < code.length && (code[k] == ' ' || code[k] == '\t')) k++
  return k
}

private fun matchMultiCharOperator(code: String, index: Int): Int {
  if (index + 3 <= code.length) {
    val three = code.substring(index, index + 3)
    if (three == "<<-" || three == "->>" || three == "===" || three == "!==" || three == "%>%" || three == ":::") {
      return 3
    }
  }
  if (index + 2 <= code.length) {
    val two = code.substring(index, index + 2)
    if (two in TWO_CHAR_OPERATORS) {
      return 2
    }
  }
  return 0
}

private val TWO_CHAR_OPERATORS = setOf(
  "<-", "->", "=>", "|>", "::", "==", "!=", "<=", ">=", "&&", "||",
  "++", "--", "+=", "-=", "*=", "/=", "%=", "**", "//", "<<", ">>", "?.", "?:"
)

private fun constantsFor(language: CompilerLanguage): Set<String> = when (language) {
  CompilerLanguage.C -> setOf("NULL", "EOF", "true", "false", "INT_MAX", "INT_MIN")
  CompilerLanguage.CPP -> setOf("nullptr", "true", "false", "NULL", "std")
  CompilerLanguage.JAVA -> setOf("true", "false", "null")
  CompilerLanguage.PYTHON -> setOf("True", "False", "None", "NotImplemented", "Ellipsis")
  CompilerLanguage.KOTLIN -> setOf("true", "false", "null", "Unit")
  CompilerLanguage.JAVASCRIPT -> setOf("true", "false", "null", "undefined", "NaN", "Infinity")
  CompilerLanguage.CSHARP -> setOf("true", "false", "null")
  CompilerLanguage.GO -> setOf("true", "false", "nil", "iota")
  CompilerLanguage.RUBY -> setOf("true", "false", "nil", "self")
  CompilerLanguage.PHP -> setOf("true", "false", "null", "TRUE", "FALSE", "NULL")
  CompilerLanguage.R -> setOf("TRUE", "FALSE", "T", "F", "NA", "NaN", "Inf", "NULL")
  CompilerLanguage.BASH -> setOf("true", "false")
}

private fun keywordsFor(language: CompilerLanguage): Set<String> = when (language) {
  CompilerLanguage.C -> setOf(
    "auto", "break", "case", "char", "const", "continue", "default", "do", "double",
    "else", "enum", "extern", "float", "for", "goto", "if", "inline", "int", "long",
    "register", "restrict", "return", "short", "signed", "sizeof", "static", "struct",
    "switch", "typedef", "union", "unsigned", "void", "volatile", "while"
  )
  CompilerLanguage.CPP -> setOf(
    "auto", "bool", "break", "case", "catch", "char", "class", "const", "constexpr",
    "continue", "default", "delete", "do", "double", "else", "enum", "explicit",
    "float", "for", "friend", "if", "inline", "int", "long", "namespace", "new",
    "operator", "private", "protected", "public", "return", "short", "sizeof", "static",
    "struct", "switch", "template", "this", "throw", "try", "typedef", "typename",
    "using", "virtual", "void", "while", "override", "final"
  )
  CompilerLanguage.JAVA -> setOf(
    "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char", "class",
    "continue", "default", "do", "double", "else", "enum", "extends", "final",
    "finally", "float", "for", "if", "implements", "import", "instanceof", "int",
    "interface", "long", "new", "non-sealed", "package", "permits", "private",
    "protected", "public", "record", "return", "sealed", "short", "static", "super",
    "switch", "synchronized", "this", "throw", "throws", "transient", "try",
    "var", "void", "volatile", "while", "yield"
  )
  CompilerLanguage.PYTHON -> setOf(
    "and", "as", "assert", "async", "await", "break", "class", "continue", "def",
    "del", "elif", "else", "except", "finally", "for", "from", "global", "if",
    "import", "in", "is", "lambda", "nonlocal", "not", "or", "pass", "raise",
    "return", "try", "while", "with", "yield", "match", "case"
  )
  CompilerLanguage.KOTLIN -> setOf(
    "abstract", "as", "break", "by", "catch", "class", "companion", "const", "constructor",
    "continue", "data", "do", "else", "enum", "final", "finally", "for", "fun",
    "if", "import", "in", "init", "inner", "interface", "internal", "is", "lateinit",
    "object", "open", "operator", "out", "override", "package", "private", "protected",
    "public", "return", "sealed", "super", "suspend", "this", "throw", "try",
    "typealias", "val", "var", "vararg", "when", "while"
  )
  CompilerLanguage.JAVASCRIPT -> setOf(
    "async", "await", "break", "case", "catch", "class", "const", "continue", "default",
    "delete", "do", "else", "export", "extends", "finally", "for", "function",
    "if", "import", "in", "instanceof", "let", "new", "of", "return", "static",
    "super", "switch", "this", "throw", "try", "typeof", "var", "while", "yield"
  )
  CompilerLanguage.CSHARP -> setOf(
    "abstract", "as", "base", "bool", "break", "byte", "case", "catch", "char", "class",
    "const", "continue", "decimal", "default", "do", "double", "else", "enum",
    "finally", "float", "for", "foreach", "if", "in", "int", "interface", "internal", "is",
    "long", "namespace", "new", "object", "override", "private", "protected",
    "public", "readonly", "return", "short", "static", "string", "struct", "switch", "this",
    "throw", "try", "typeof", "using", "var", "virtual", "void", "while", "async", "await"
  )
  CompilerLanguage.GO -> setOf(
    "break", "case", "chan", "const", "continue", "default", "defer", "else", "fallthrough",
    "for", "func", "go", "goto", "if", "import", "interface", "map",
    "package", "range", "return", "select", "struct", "switch", "type", "var",
    "int", "int64", "float64", "string", "bool", "byte"
  )
  CompilerLanguage.RUBY -> setOf(
    "BEGIN", "END", "alias", "and", "begin", "break", "case", "class", "def", "defined",
    "do", "else", "elsif", "end", "ensure", "for", "if", "in", "module", "next",
    "not", "or", "redo", "rescue", "retry", "return", "super", "then",
    "undef", "unless", "until", "when", "while", "yield"
  )
  CompilerLanguage.PHP -> setOf(
    "abstract", "and", "array", "as", "break", "case", "catch", "class", "const",
    "continue", "default", "do", "echo", "else", "elseif", "empty", "final",
    "finally", "fn", "for", "foreach", "function", "global", "if", "implements", "include",
    "interface", "isset", "match", "namespace", "new", "or", "private", "protected",
    "public", "require", "return", "static", "switch", "throw", "try", "use", "while"
  )
  CompilerLanguage.R -> setOf(
    "break", "else", "for", "function", "if", "in", "next", "repeat", "return",
    "while", "library", "require"
  )
  CompilerLanguage.BASH -> setOf(
    "if", "then", "elif", "else", "fi", "case", "esac", "for", "while", "until",
    "do", "done", "in", "function", "local", "export", "readonly", "declare",
    "return", "exit", "break", "continue", "trap", "set", "shift", "source", "select", "time"
  )
}

private fun stdSymbolsFor(language: CompilerLanguage): Set<String> = when (language) {
  CompilerLanguage.C -> setOf("main", "printf", "scanf", "fgets", "malloc", "calloc", "realloc", "free", "strlen", "strcpy", "strcat", "strcmp", "fopen", "fclose", "fprintf", "fscanf", "size_t")
  CompilerLanguage.CPP -> setOf("main", "std", "cout", "cin", "endl", "string", "vector", "map", "set", "unordered_map", "sort", "printf", "scanf", "unique_ptr", "shared_ptr")
  CompilerLanguage.JAVA -> setOf("Main", "String", "StringBuilder", "System", "out", "in", "println", "printf", "print", "Scanner", "Math", "Arrays", "Collections", "List", "ArrayList", "HashMap", "HashSet", "TreeMap", "Queue", "Optional", "Stream", "Collectors", "Exception", "RuntimeException", "Integer", "Double")
  CompilerLanguage.PYTHON -> setOf("print", "input", "len", "range", "int", "float", "str", "list", "dict", "set", "tuple", "sum", "max", "min", "sorted", "enumerate", "zip", "map", "filter", "abs", "round", "isinstance")
  CompilerLanguage.KOTLIN -> setOf("main", "println", "print", "readln", "readlnOrNull", "listOf", "mutableListOf", "mapOf", "setOf", "Int", "Double", "String", "Boolean", "Array", "IntArray", "HashMap", "ArrayDeque")
  CompilerLanguage.JAVASCRIPT -> setOf("console", "log", "Math", "Array", "Object", "JSON", "parseInt", "parseFloat", "Number", "String", "Promise", "fetch", "map", "filter", "reduce")
  CompilerLanguage.CSHARP -> setOf("Program", "Main", "Console", "WriteLine", "Write", "ReadLine", "Int32", "Math", "Convert", "String", "List", "Dictionary")
  CompilerLanguage.GO -> setOf("main", "fmt", "Println", "Printf", "Scan", "Scanf", "Scanln", "len", "append", "make", "error")
  CompilerLanguage.RUBY -> setOf("puts", "print", "p", "gets", "chomp", "to_i", "to_f", "to_s", "each", "map", "sum", "length")
  CompilerLanguage.PHP -> setOf("print", "var_dump", "strlen", "explode", "implode", "count", "array_sum", "fgets", "STDIN")
  CompilerLanguage.R -> setOf(
    "c", "cat", "print", "mean", "median", "sd", "var", "sum", "min", "max",
    "length", "seq", "rep", "list", "matrix", "array", "factor", "data.frame", "nrow", "ncol",
    "dim", "names", "str", "summary", "head", "tail", "subset", "merge", "order",
    "sort", "sapply", "lapply", "apply", "vapply", "tapply", "mapply", "ifelse",
    "switch", "paste", "paste0", "sprintf", "readline", "readLines", "strsplit",
    "grep", "grepl", "gsub", "sub", "tryCatch", "stop", "warning", "message",
    "lm", "glm", "cor", "cov", "aov", "rnorm", "dnorm", "pnorm", "qnorm",
    "hist", "barplot", "boxplot", "plot", "pie", "dotchart", "stripchart",
    "density", "lines", "polygon", "legend", "grid", "par", "persp", "contour",
    "filled.contour", "heatmap", "ggplot", "aes", "geom_bar", "geom_col", "geom_point",
    "geom_line", "geom_histogram", "geom_boxplot", "geom_density", "facet_wrap",
    "theme_minimal", "labs", "png", "dev.off"
  )
  CompilerLanguage.BASH -> setOf(
    "echo", "printf", "read", "pwd", "cd", "ls", "mkdir", "rmdir", "touch", "cat",
    "cp", "mv", "rm", "grep", "egrep", "fgrep", "awk", "sed", "cut", "sort",
    "uniq", "tr", "wc", "head", "tail", "diff", "comm", "paste", "join", "tee",
    "xargs", "find", "stat", "file", "chmod", "chown", "chgrp", "umask", "ln",
    "tar", "gzip", "gunzip", "zip", "unzip", "ps", "top", "kill", "killall",
    "df", "du", "uname", "whoami", "id", "hostname", "date", "cal", "test",
    "mktemp", "basename", "dirname", "realpath", "seq", "expr", "bc", "sleep"
  )
}
