package com.example.network

import com.example.model.CompilerLanguage

enum class InteractiveExecutionPhase(val label: String) {
  IDLE("Ready"),
  RUNNING("Running"),
  WAITING_FOR_INPUT("Waiting for Input"),
  COMPLETED("Completed"),
  ERROR("Error")
}

enum class ConsoleEntryType {
  OUTPUT,
  PROMPT,
  USER_INPUT,
  ERROR,
  SYSTEM
}

data class InteractiveConsoleEntry(
  val id: Long,
  val type: ConsoleEntryType,
  val text: String
)

data class InteractiveSessionState(
  val phase: InteractiveExecutionPhase = InteractiveExecutionPhase.IDLE,
  val isRunning: Boolean = false,
  val activePromptText: String = "",
  val pendingInputIndex: Int = 1,
  val enteredInputs: List<String> = emptyList(),
  val entries: List<InteractiveConsoleEntry> = emptyList(),
  val committedStdoutLength: Int = 0,
  val statusSummary: String = "",
  val errorDetail: String = "",
  val executionTimeSeconds: String? = null,
  val memoryKb: Int? = null,
  val providerName: String? = null,
  val lastResult: CodeExecutionResult? = null
) {
  val isWaitingForInput: Boolean
    get() = phase == InteractiveExecutionPhase.WAITING_FOR_INPUT

  val combinedStdin: String
    get() = if (enteredInputs.isEmpty()) "" else enteredInputs.joinToString("\n") + "\n"
}

data class InteractiveProbeOutcome(
  val isWaitingForInput: Boolean,
  val cleanStdout: String,
  val cleanRuntimeError: String
)

object InteractiveStdinProbe {
  const val WAIT_MARKER = "__PBRAIN_WAIT_INPUT__"

  private val cInputRegex = Regex("""\b(scanf|vscanf|sscanf|fscanf|fgets|getchar|gets)\s*\(""")
  private val cppInputRegex = Regex("""(\bcin\b\s*>>|\bstd::cin\b|\bgetline\s*\(|\bscanf\s*\(|\bfgets\s*\(|\bgetchar\s*\()""")
  private val javaInputRegex = Regex("""(\bScanner\b|\bBufferedReader\b|\bSystem\.in\b|\bConsole\b\.read)""")
  private val pythonInputRegex = Regex("""(\binput\s*\(|\bsys\.stdin\b|\bfileinput\b)""")
  private val rInputRegex = Regex("""(\breadline\s*\(|\breadLines\s*\(|\bscan\s*\(|\bstdin\s*\()""")
  private val bashInputRegex = Regex("""(?m)^\s*read(\s+|$)|;\s*read(\s+|$)|\|\|\s*read(\s+|$)|&&\s*read(\s+|$)""")
  private val kotlinInputRegex = Regex("""(\breadln\s*\(|\breadlnOrNull\s*\(|\breadLine\s*\(|\bScanner\b|\bBufferedReader\b|\bSystem\.`in`\b)""")
  private val jsInputRegex = Regex("""(readFileSync\s*\(\s*0\b|\bprocess\.stdin\b|\breadline\b)""")
  private val goInputRegex = Regex("""(\bfmt\.Scan|\bbufio\.NewScanner\b|\bbufio\.NewReader\b|\bos\.Stdin\b)""")
  private val rubyInputRegex = Regex("""(\bgets\b|\bSTDIN\.|\b${'$'}stdin\b)""")
  private val phpInputRegex = Regex("""(\breadline\s*\(|\bfgets\s*\(\s*STDIN\b|\bfscanf\s*\(\s*STDIN\b|\bSTDIN\b)""")
  private val csharpInputRegex = Regex("""(\bConsole\.ReadLine\s*\(|\bConsole\.Read\s*\(|\bConsole\.In\b)""")

  private val rawEofErrorMarkers = listOf(
    "EOFError: EOF when reading a line",
    "EOFError",
    "java.util.NoSuchElementException",
    "No line found",
    "ReadAfterEOFException",
    "EOF has already been reached",
    "unexpected end of file",
    "unexpected EOF"
  )

  fun inspectNeedsInput(language: CompilerLanguage, code: String): Boolean {
    if (code.isBlank()) return false
    return when (language) {
      CompilerLanguage.C -> cInputRegex.containsMatchIn(code)
      CompilerLanguage.CPP -> cppInputRegex.containsMatchIn(code) || cInputRegex.containsMatchIn(code)
      CompilerLanguage.JAVA -> javaInputRegex.containsMatchIn(code)
      CompilerLanguage.PYTHON -> pythonInputRegex.containsMatchIn(code)
      CompilerLanguage.R -> rInputRegex.containsMatchIn(code)
      CompilerLanguage.BASH -> bashInputRegex.containsMatchIn(code) && !isPureHeredocRead(code)
      CompilerLanguage.KOTLIN -> kotlinInputRegex.containsMatchIn(code)
      CompilerLanguage.JAVASCRIPT -> jsInputRegex.containsMatchIn(code)
      CompilerLanguage.GO -> goInputRegex.containsMatchIn(code)
      CompilerLanguage.RUBY -> rubyInputRegex.containsMatchIn(code)
      CompilerLanguage.PHP -> phpInputRegex.containsMatchIn(code)
      CompilerLanguage.CSHARP -> csharpInputRegex.containsMatchIn(code)
    }
  }

  private fun isPureHeredocRead(code: String): Boolean {
    val hasHeredoc = code.contains("<<") || code.contains("<<<")
    if (!hasHeredoc) return false
    return !code.contains("read -p") && !Regex("""(?m)^[ \t]*read[ \t]+[A-Za-z_]""").containsMatchIn(code)
  }

  fun prepareInteractiveSource(language: CompilerLanguage, code: String): String {
    return when (language) {
      CompilerLanguage.PYTHON -> preparePythonSource(code)
      CompilerLanguage.C -> prepareCSource(code)
      CompilerLanguage.CPP -> prepareCppSource(code)
      CompilerLanguage.JAVA -> prepareJavaSource(code)
      CompilerLanguage.R -> prepareRSource(code)
      CompilerLanguage.BASH -> prepareBashSource(code)
      CompilerLanguage.KOTLIN -> prepareKotlinSource(code)
      CompilerLanguage.JAVASCRIPT -> prepareJsSource(code)
      CompilerLanguage.RUBY -> prepareRubySource(code)
      CompilerLanguage.PHP -> preparePhpSource(code)
      CompilerLanguage.GO, CompilerLanguage.CSHARP -> code
    }
  }

  private fun preparePythonSource(code: String): String {
    val lines = code.lines()
    var insertIdx = 0
    while (insertIdx < lines.size) {
      val trimmed = lines[insertIdx].trim()
      if (trimmed.isEmpty() ||
        trimmed.startsWith("#") ||
        trimmed.startsWith("from __future__ import")
      ) {
        insertIdx++
      } else {
        break
      }
    }
    val prelude = """
      |import sys as _pb_sys, builtins as _pb_bi
      |try:
      |    _pb_sys.stdout.reconfigure(write_through=True)
      |except Exception:
      |    pass
      |_pb_orig_input = _pb_bi.input
      |def _pb_input(prompt=""):
      |    if prompt:
      |        try:
      |            _pb_sys.stdout.write(str(prompt))
      |            _pb_sys.stdout.flush()
      |        except Exception:
      |            pass
      |    try:
      |        return _pb_orig_input("")
      |    except EOFError:
      |        _pb_sys.stdout.write("\n$WAIT_MARKER\n")
      |        _pb_sys.stdout.flush()
      |        _pb_sys.exit(0)
      |_pb_bi.input = _pb_input
      |if hasattr(_pb_sys.stdin, "readline"):
      |    _pb_orig_stdin_readline = _pb_sys.stdin.readline
    """.trimMargin()

    val prefix = if (insertIdx > 0) lines.take(insertIdx).joinToString("\n") + "\n" else ""
    val body = lines.drop(insertIdx).joinToString("\n")
    return "$prefix$prelude\n$body"
  }

  private fun prepareCSource(code: String): String {
    val header = """
      |#include <stdio.h>
      |#include <stdlib.h>
      |#include <stdarg.h>
      |__attribute__((constructor)) static void _pb_init_io(void) {
      |    setvbuf(stdout, NULL, _IONBF, 0);
      |}
      |static int _pb_count_specs(const char *fmt) {
      |    int count = 0;
      |    for (const char *p = fmt; p && *p; ++p) {
      |        if (*p == '%') {
      |            if (*(p + 1) == '%') { ++p; continue; }
      |            if (*(p + 1) == '*') { continue; }
      |            count++;
      |        }
      |    }
      |    return count;
      |}
      |static int _pb_scanf(const char *fmt, ...) {
      |    va_list ap;
      |    va_start(ap, fmt);
      |    int r = vscanf(fmt, ap);
      |    va_end(ap);
      |    int need = _pb_count_specs(fmt);
      |    if (r == EOF || (feof(stdin) && r < need)) {
      |        printf("\n$WAIT_MARKER\n");
      |        fflush(stdout);
      |        exit(0);
      |    }
      |    return r;
      |}
      |static char* _pb_fgets(char *s, int size, FILE *stream) {
      |    char *r = fgets(s, size, stream);
      |    if (!r && stream == stdin) {
      |        printf("\n$WAIT_MARKER\n");
      |        fflush(stdout);
      |        exit(0);
      |    }
      |    return r;
      |}
      |static int _pb_getchar(void) {
      |    int c = getchar();
      |    if (c == EOF) {
      |        printf("\n$WAIT_MARKER\n");
      |        fflush(stdout);
      |        exit(0);
      |    }
      |    return c;
      |}
      |#define scanf(...) _pb_scanf(__VA_ARGS__)
      |#define fgets(s, sz, st) _pb_fgets(s, sz, st)
      |#define getchar() _pb_getchar()
    """.trimMargin()
    return "$header\n$code"
  }

  private fun prepareCppSource(code: String): String {
    val usesCScanf = cInputRegex.containsMatchIn(code)
    val cScanfBridge = if (usesCScanf) {
      """
      |static int _pb_count_specs(const char *fmt) {
      |    int count = 0;
      |    for (const char *p = fmt; p && *p; ++p) {
      |        if (*p == '%') {
      |            if (*(p + 1) == '%') { ++p; continue; }
      |            if (*(p + 1) == '*') { continue; }
      |            count++;
      |        }
      |    }
      |    return count;
      |}
      |static int _pb_scanf(const char *fmt, ...) {
      |    va_list ap;
      |    va_start(ap, fmt);
      |    int r = std::vscanf(fmt, ap);
      |    va_end(ap);
      |    int need = _pb_count_specs(fmt);
      |    if (r == EOF || (std::feof(stdin) && r < need)) {
      |        std::cout << "\n$WAIT_MARKER\n" << std::flush;
      |        std::exit(0);
      |    }
      |    return r;
      |}
      |#define scanf(...) _pb_scanf(__VA_ARGS__)
      """.trimMargin()
    } else ""

    val cppHeader = """
      |#include <iostream>
      |#include <cstdio>
      |#include <cstdlib>
      |#include <cstdarg>
      |namespace {
      |class _PbEofStreamBuf : public std::streambuf {
      |    std::streambuf* _orig;
      |public:
      |    explicit _PbEofStreamBuf(std::streambuf* orig) : _orig(orig) {}
      |protected:
      |    int_type underflow() override {
      |        int_type ch = _orig->sgetc();
      |        if (ch == traits_type::eof()) {
      |            std::cout << "\n$WAIT_MARKER\n" << std::flush;
      |            std::exit(0);
      |        }
      |        return ch;
      |    }
      |    int_type uflow() override {
      |        int_type ch = _orig->sbumpc();
      |        if (ch == traits_type::eof()) {
      |            std::cout << "\n$WAIT_MARKER\n" << std::flush;
      |            std::exit(0);
      |        }
      |        return ch;
      |    }
      |};
      |struct _PbIoInit {
      |    _PbEofStreamBuf* buf;
      |    _PbIoInit() {
      |        std::setvbuf(stdout, nullptr, _IONBF, 0);
      |        buf = new _PbEofStreamBuf(std::cin.rdbuf());
      |        std::cin.rdbuf(buf);
      |    }
      |};
      |static _PbIoInit _pb_io_init;
      |}
      |$cScanfBridge
    """.trimMargin()
    return "$cppHeader\n$code"
  }

  private fun prepareJavaSource(code: String): String {
    val mainClassRegex = Regex("""\b(public\s+)?class\s+Main\b([^{]*)\{""")
    val match = mainClassRegex.find(code) ?: return code
    val hookBlock = """
      |
      |    static {
      |        final java.io.InputStream _pbOrigIn = System.in;
      |        System.setOut(new java.io.PrintStream(new java.io.FileOutputStream(java.io.FileDescriptor.out), true));
      |        System.setIn(new java.io.InputStream() {
      |            @Override public int read() throws java.io.IOException {
      |                int b = _pbOrigIn.read();
      |                if (b == -1) {
      |                    System.out.print("\n$WAIT_MARKER\n");
      |                    System.out.flush();
      |                    System.exit(0);
      |                }
      |                return b;
      |            }
      |            @Override public int read(byte[] b, int off, int len) throws java.io.IOException {
      |                int n = _pbOrigIn.read(b, off, len);
      |                if (n == -1) {
      |                    System.out.print("\n$WAIT_MARKER\n");
      |                    System.out.flush();
      |                    System.exit(0);
      |                }
      |                return n;
      |            }
      |        });
      |    }
    """.trimMargin()
    val insertPos = match.range.last + 1
    return code.substring(0, insertPos) + hookBlock + code.substring(insertPos)
  }

  private fun prepareKotlinSource(code: String): String {
    val mainRegex = Regex("""\bfun\s+main\s*\([^)]*\)\s*\{""")
    val match = mainRegex.find(code) ?: return code
    val hookBlock = """
      |
      |    val _pbOrigIn = System.`in`
      |    System.setOut(java.io.PrintStream(java.io.FileOutputStream(java.io.FileDescriptor.out), true))
      |    System.setIn(object : java.io.InputStream() {
      |        override fun read(): Int {
      |            val b = _pbOrigIn.read()
      |            if (b == -1) {
      |                print("\n$WAIT_MARKER\n")
      |                System.out.flush()
      |                kotlin.system.exitProcess(0)
      |            }
      |            return b
      |        }
      |        override fun read(b: ByteArray, off: Int, len: Int): Int {
      |            val n = _pbOrigIn.read(b, off, len)
      |            if (n == -1) {
      |                print("\n$WAIT_MARKER\n")
      |                System.out.flush()
      |                kotlin.system.exitProcess(0)
      |            }
      |            return n
      |        }
      |    })
    """.trimMargin()
    val insertPos = match.range.last + 1
    return code.substring(0, insertPos) + hookBlock + code.substring(insertPos)
  }

  private fun prepareRSource(code: String): String {
    val prelude = """
      |.pb_stdin_con <- file("stdin", open = "r")
      |.pb_orig_readline <- base::readline
      |readline <- function(prompt = "") {
      |  if (nzchar(prompt)) { cat(prompt); flush.console() }
      |  ln <- base::readLines(.pb_stdin_con, n = 1L, warn = FALSE)
      |  if (length(ln) == 0L) {
      |    cat("\n$WAIT_MARKER\n")
      |    flush.console()
      |    quit(save = "no", status = 0L)
      |  }
      |  ln[1L]
      |}
      |.pb_orig_readLines <- base::readLines
      |readLines <- function(con = stdin(), n = -1L, ok = TRUE, warn = TRUE, encoding = "unknown", skipNul = FALSE) {
      |  is_stdin <- identical(con, "stdin") || isTRUE(tryCatch(summary(con)${'$'}description == "stdin", error = function(e) FALSE))
      |  target <- if (is_stdin && !inherits(con, "connection")) .pb_stdin_con else con
      |  res <- .pb_orig_readLines(target, n = n, ok = ok, warn = warn, encoding = encoding, skipNul = skipNul)
      |  if (is_stdin && length(res) == 0L) {
      |    cat("\n$WAIT_MARKER\n")
      |    flush.console()
      |    quit(save = "no", status = 0L)
      |  }
      |  res
      |}
      |.pb_orig_scan <- base::scan
      |scan <- function(file = "", what = double(), nmax = -1L, n = -1L, sep = "", quote = if (identical(sep, "\n")) "" else "'\"", dec = ".", skip = 0L, nlines = 0L, na.strings = "NA", flush = FALSE, fill = FALSE, strip.white = FALSE, quiet = FALSE, blank.lines.skip = TRUE, multi.line = TRUE, comment.char = "", allowEscapes = FALSE, fileEncoding = "", encoding = "unknown", text, skipNul = FALSE) {
      |  is_stdin <- missing(file) || identical(file, "") || identical(file, "stdin") || isTRUE(tryCatch(summary(file)${'$'}description == "stdin", error = function(e) FALSE))
      |  if (!missing(text)) return(.pb_orig_scan(what = what, nmax = nmax, n = n, sep = sep, quote = quote, dec = dec, skip = skip, nlines = nlines, na.strings = na.strings, flush = flush, fill = fill, strip.white = strip.white, quiet = quiet, blank.lines.skip = blank.lines.skip, multi.line = multi.line, comment.char = comment.char, allowEscapes = allowEscapes, fileEncoding = fileEncoding, encoding = encoding, text = text, skipNul = skipNul))
      |  target <- if (is_stdin && !inherits(file, "connection")) .pb_stdin_con else file
      |  res <- .pb_orig_scan(file = target, what = what, nmax = nmax, n = n, sep = sep, quote = quote, dec = dec, skip = skip, nlines = nlines, na.strings = na.strings, flush = flush, fill = fill, strip.white = strip.white, quiet = quiet, blank.lines.skip = blank.lines.skip, multi.line = multi.line, comment.char = comment.char, allowEscapes = allowEscapes, fileEncoding = fileEncoding, encoding = encoding, skipNul = skipNul)
      |  if (is_stdin && length(res) == 0L) {
      |    cat("\n$WAIT_MARKER\n")
      |    flush.console()
      |    quit(save = "no", status = 0L)
      |  }
      |  res
      |}
    """.trimMargin()
    return "$prelude\n$code"
  }

  private fun prepareBashSource(code: String): String {
    val lines = code.lines()
    val shebang = lines.firstOrNull()?.takeIf { it.startsWith("#!") }
    val body = if (shebang != null) lines.drop(1).joinToString("\n") else code
    val prelude = """
      |read() {
      |  local _pb_args=()
      |  local _pb_prompt=""
      |  while [ "${'$'}#" -gt 0 ]; do
      |    case "${'$'}1" in
      |      -p)
      |        _pb_prompt="${'$'}2"
      |        shift 2
      |        ;;
      |      -*)
      |        _pb_args+=("${'$'}1")
      |        if [[ "${'$'}1" == "-n" || "${'$'}1" == "-N" || "${'$'}1" == "-t" || "${'$'}1" == "-u" || "${'$'}1" == "-d" || "${'$'}1" == "-a" ]]; then
      |          _pb_args+=("${'$'}2")
      |          shift 2
      |        else
      |          shift 1
      |        fi
      |        ;;
      |      *)
      |        break
      |        ;;
      |    esac
      |  done
      |  if [ -n "${'$'}_pb_prompt" ]; then
      |    printf '%s' "${'$'}_pb_prompt"
      |  fi
      |  local _pb_rc=0
      |  builtin read ${'$'}{_pb_args[@]+"${'$'}{_pb_args[@]}"} "${'$'}@" || _pb_rc=${'$'}?
      |  if [ "${'$'}_pb_rc" -ne 0 ]; then
      |    local _pb_got_data=0
      |    local _pb_var=""
      |    for _pb_var in "${'$'}@"; do
      |      if [ -n "${'$'}{!_pb_var-}" ]; then
      |        _pb_got_data=1
      |        break
      |      fi
      |    done
      |    if [ "${'$'}_pb_got_data" -eq 1 ]; then
      |      return 0
      |    fi
      |    printf '\n$WAIT_MARKER\n'
      |    exit 0
      |  fi
      |}
    """.trimMargin()
    return if (shebang != null) "$shebang\n$prelude\n$body" else "$prelude\n$body"
  }

  private fun prepareJsSource(code: String): String {
    // Support synchronous fs.readFileSync(0, 'utf8') when empty: detect empty EOF cleanly if needed
    return code
  }

  private fun prepareRubySource(code: String): String {
    val prelude = """
      |STDOUT.sync = true
      |alias _pb_orig_gets gets
      |def gets(*args)
      |  res = _pb_orig_gets(*args)
      |  if res.nil?
      |    puts "\n$WAIT_MARKER"
      |    exit 0
      |  end
      |  res
      |end
    """.trimMargin()
    return "$prelude\n$code"
  }

  private fun preparePhpSource(code: String): String {
    val openTagIdx = code.indexOf("<?php")
    if (openTagIdx < 0) return code
    val insertPos = openTagIdx + "<?php".length
    val helper = """
      |
      |function _pb_readline(${'$'}prompt = "") {
      |    if (${'$'}prompt !== "") { echo ${'$'}prompt; }
      |    ${'$'}line = fgets(STDIN);
      |    if (${'$'}line === false) { echo "\n$WAIT_MARKER\n"; exit(0); }
      |    return rtrim(${'$'}line, "\r\n");
      |}
    """.trimMargin()
    val replaced = code.substring(0, insertPos) + helper + code.substring(insertPos)
    return replaced.replace(Regex("""\breadline\s*\("""), "_pb_readline(")
  }

  fun evaluateOutcome(
    language: CompilerLanguage,
    result: CodeExecutionResult,
    allowEofWait: Boolean
  ): InteractiveProbeOutcome {
    val rawOut = result.output
    val hasWaitMarker = rawOut.contains(WAIT_MARKER)
    val cleanOut = rawOut
      .replace("\r\n$WAIT_MARKER\r\n", "")
      .replace("\n$WAIT_MARKER\n", "")
      .replace("$WAIT_MARKER\n", "")
      .replace("\n$WAIT_MARKER", "")
      .replace(WAIT_MARKER, "")

    if (!allowEofWait || result.compilerError.isNotBlank()) {
      return InteractiveProbeOutcome(
        isWaitingForInput = false,
        cleanStdout = cleanOut,
        cleanRuntimeError = result.runtimeError
      )
    }

    if (hasWaitMarker) {
      return InteractiveProbeOutcome(
        isWaitingForInput = true,
        cleanStdout = cleanOut,
        cleanRuntimeError = ""
      )
    }

    val runtimeErr = result.runtimeError
    val hasRawEofError = runtimeErr.isNotBlank() &&
      rawEofErrorMarkers.any { marker -> runtimeErr.contains(marker, ignoreCase = true) }

    if (hasRawEofError) {
      return InteractiveProbeOutcome(
        isWaitingForInput = true,
        cleanStdout = cleanOut,
        cleanRuntimeError = ""
      )
    }

    // For Bash raw execution where exit != 0 on `read` without wrapper
    if (language == CompilerLanguage.BASH && !result.success && result.exitStatus == "1" && runtimeErr.isBlank()) {
      return InteractiveProbeOutcome(
        isWaitingForInput = true,
        cleanStdout = cleanOut,
        cleanRuntimeError = ""
      )
    }

    return InteractiveProbeOutcome(
      isWaitingForInput = false,
      cleanStdout = cleanOut,
      cleanRuntimeError = runtimeErr
    )
  }
}

object InteractiveStdinSessionRunner {

  suspend fun startSession(
    language: CompilerLanguage,
    rawCode: String,
    preFilledBatchStdin: String,
    executor: suspend (CompilerLanguage, String, String) -> CodeExecutionResult
  ): InteractiveSessionState {
    val initialInputs = if (preFilledBatchStdin.isNotEmpty()) {
      preFilledBatchStdin.replace("\r\n", "\n").trimEnd('\n').split("\n")
    } else {
      emptyList()
    }

    val mightNeedInteractiveStdin = InteractiveStdinProbe.inspectNeedsInput(language, rawCode)
    val initialEntries = mutableListOf<InteractiveConsoleEntry>()
    var nextId = 1L

    if (initialInputs.isNotEmpty()) {
      initialEntries += InteractiveConsoleEntry(
        id = nextId++,
        type = ConsoleEntryType.SYSTEM,
        text = "Started with ${initialInputs.size} pre-filled stdin line(s)"
      )
    }

    return executeStep(
      language = language,
      rawCode = rawCode,
      enteredInputs = initialInputs,
      stdinOverride = if (preFilledBatchStdin.isNotEmpty()) {
        Judge0CompilerClient.normalizeStdinForExecution(language, preFilledBatchStdin)
      } else {
        null
      },
      existingEntries = initialEntries,
      previousCommittedStdoutLength = 0,
      allowEofWait = mightNeedInteractiveStdin,
      executor = executor
    )
  }

  suspend fun submitInput(
    language: CompilerLanguage,
    rawCode: String,
    currentSession: InteractiveSessionState,
    userInput: String,
    executor: suspend (CompilerLanguage, String, String) -> CodeExecutionResult
  ): InteractiveSessionState {
    val updatedInputs = currentSession.enteredInputs + userInput
    val nextEntries = currentSession.entries.toMutableList()
    val nextId = (nextEntries.maxOfOrNull { it.id } ?: 0L) + 1L
    nextEntries += InteractiveConsoleEntry(
      id = nextId,
      type = ConsoleEntryType.USER_INPUT,
      text = userInput
    )

    return executeStep(
      language = language,
      rawCode = rawCode,
      enteredInputs = updatedInputs,
      stdinOverride = null,
      existingEntries = nextEntries,
      previousCommittedStdoutLength = currentSession.committedStdoutLength,
      allowEofWait = true,
      executor = executor
    )
  }

  suspend fun finishWithEof(
    language: CompilerLanguage,
    rawCode: String,
    currentSession: InteractiveSessionState,
    executor: suspend (CompilerLanguage, String, String) -> CodeExecutionResult
  ): InteractiveSessionState {
    val nextEntries = currentSession.entries.toMutableList()
    val nextId = (nextEntries.maxOfOrNull { it.id } ?: 0L) + 1L
    nextEntries += InteractiveConsoleEntry(
      id = nextId,
      type = ConsoleEntryType.SYSTEM,
      text = "Sent EOF to stdin"
    )
    return executeStep(
      language = language,
      rawCode = rawCode,
      enteredInputs = currentSession.enteredInputs,
      stdinOverride = currentSession.combinedStdin,
      existingEntries = nextEntries,
      previousCommittedStdoutLength = currentSession.committedStdoutLength,
      allowEofWait = false,
      executor = executor
    )
  }

  private suspend fun executeStep(
    language: CompilerLanguage,
    rawCode: String,
    enteredInputs: List<String>,
    stdinOverride: String?,
    existingEntries: List<InteractiveConsoleEntry>,
    previousCommittedStdoutLength: Int,
    allowEofWait: Boolean,
    executor: suspend (CompilerLanguage, String, String) -> CodeExecutionResult
  ): InteractiveSessionState {
    val stdinToSend = stdinOverride ?: if (enteredInputs.isEmpty()) "" else enteredInputs.joinToString("\n") + "\n"
    val preparedSource = if (allowEofWait) {
      InteractiveStdinProbe.prepareInteractiveSource(language, rawCode)
    } else {
      rawCode
    }

    var rawResult = executor(language, preparedSource, stdinToSend)
    if (preparedSource != rawCode && rawResult.compilerError.isNotBlank()) {
      // Never show synthetic instrumentation compile issues: fall back to raw user code
      rawResult = executor(language, rawCode, stdinToSend)
    }

    val outcome = InteractiveStdinProbe.evaluateOutcome(
      language = language,
      result = rawResult,
      allowEofWait = allowEofWait
    )

    val safeOutput = Judge0CompilerClient.capConsoleText(outcome.cleanStdout)
    val safeCompilerError = Judge0CompilerClient.capConsoleText(
      rawResult.compilerError,
      maxChars = Judge0CompilerClient.MAX_DISPLAY_ERROR_CHARS,
      maxLines = Judge0CompilerClient.MAX_DISPLAY_ERROR_LINES
    )
    val safeRuntimeError = Judge0CompilerClient.capConsoleText(
      outcome.cleanRuntimeError,
      maxChars = Judge0CompilerClient.MAX_DISPLAY_ERROR_CHARS,
      maxLines = Judge0CompilerClient.MAX_DISPLAY_ERROR_LINES
    )

    val safeDelta = if (safeOutput.length >= previousCommittedStdoutLength) {
      safeOutput.substring(previousCommittedStdoutLength)
    } else {
      safeOutput
    }

    val entries = existingEntries.toMutableList()
    var nextId = (entries.maxOfOrNull { it.id } ?: 0L) + 1L

    if (outcome.isWaitingForInput) {
      val (completedPart, activePrompt) = splitDeltaIntoCompletedAndPrompt(safeDelta)
      if (completedPart.isNotEmpty()) {
        entries += InteractiveConsoleEntry(
          id = nextId++,
          type = ConsoleEntryType.OUTPUT,
          text = completedPart
        )
      }
      val promptLabel = activePrompt.ifBlank { "Waiting for input #${enteredInputs.size + 1}..." }
      entries += InteractiveConsoleEntry(
        id = nextId++,
        type = ConsoleEntryType.PROMPT,
        text = promptLabel
      )

      val cleanResult = rawResult.copy(
        success = true,
        output = safeOutput,
        compilerError = "",
        runtimeError = "",
        statusDescription = "Waiting for Input #${enteredInputs.size + 1}"
      )

      return InteractiveSessionState(
        phase = InteractiveExecutionPhase.WAITING_FOR_INPUT,
        isRunning = false,
        activePromptText = activePrompt,
        pendingInputIndex = enteredInputs.size + 1,
        enteredInputs = enteredInputs,
        entries = entries,
        committedStdoutLength = safeOutput.length,
        statusSummary = "Program paused at input #${enteredInputs.size + 1} — enter value below",
        errorDetail = "",
        executionTimeSeconds = rawResult.executionTimeSeconds,
        memoryKb = rawResult.memoryKb,
        providerName = rawResult.executedProvider.takeIf { it.isNotBlank() },
        lastResult = cleanResult
      )
    }

    // Completed or errored
    if (safeDelta.isNotEmpty()) {
      entries += InteractiveConsoleEntry(
        id = nextId++,
        type = ConsoleEntryType.OUTPUT,
        text = safeDelta
      )
    }

    val combinedError = listOfNotNull(
      safeCompilerError.takeIf { it.isNotBlank() }?.let { "Compilation Error:\n$it" },
      safeRuntimeError.takeIf { it.isNotBlank() }?.let { "Runtime Error:\n$it" }
    ).joinToString("\n\n")

    val isFailure = !rawResult.success || combinedError.isNotBlank()
    if (combinedError.isNotBlank()) {
      entries += InteractiveConsoleEntry(
        id = nextId++,
        type = ConsoleEntryType.ERROR,
        text = combinedError
      )
    } else if (isFailure) {
      val fallbackMsg = rawResult.friendlyErrorHeadline?.takeIf { it.isNotBlank() }
        ?: rawResult.statusDescription.ifBlank { "Execution failed (Exit ${rawResult.exitStatus ?: "1"})" }
      entries += InteractiveConsoleEntry(
        id = nextId++,
        type = ConsoleEntryType.ERROR,
        text = fallbackMsg
      )
    }

    val phase = if (isFailure) InteractiveExecutionPhase.ERROR else InteractiveExecutionPhase.COMPLETED
    val statusText = rawResult.statusDescription.ifBlank {
      if (isFailure) "Error" else "Accepted"
    }
    val telemetry = buildList {
      add(statusText)
      rawResult.executionTimeSeconds?.takeIf { it.isNotBlank() }?.let { add("${it}s") }
      rawResult.memoryKb?.let { add("${it} KB") }
      rawResult.executedProvider.takeIf { it.isNotBlank() }?.let { add(it) }
    }.joinToString(" • ")

    if (!isFailure) {
      if (safeOutput.isBlank() &&
        rawResult.generatedPlots.isEmpty() &&
        rawResult.plotlyCharts.isEmpty() &&
        rawResult.dataTables.isEmpty()
      ) {
        entries += InteractiveConsoleEntry(
          id = nextId++,
          type = ConsoleEntryType.SYSTEM,
          text = "Program exited cleanly with no stdout output."
        )
      } else {
        entries += InteractiveConsoleEntry(
          id = nextId++,
          type = ConsoleEntryType.SYSTEM,
          text = "Completed ($telemetry)"
        )
      }
    }

    val finalResult = rawResult.copy(
      output = safeOutput,
      compilerError = safeCompilerError,
      runtimeError = safeRuntimeError
    )

    return InteractiveSessionState(
      phase = phase,
      isRunning = false,
      activePromptText = "",
      pendingInputIndex = enteredInputs.size + 1,
      enteredInputs = enteredInputs,
      entries = entries,
      committedStdoutLength = safeOutput.length,
      statusSummary = telemetry,
      errorDetail = combinedError,
      executionTimeSeconds = rawResult.executionTimeSeconds,
      memoryKb = rawResult.memoryKb,
      providerName = rawResult.executedProvider.takeIf { it.isNotBlank() },
      lastResult = finalResult
    )
  }

  private fun splitDeltaIntoCompletedAndPrompt(delta: String): Pair<String, String> {
    if (delta.isEmpty()) return "" to ""
    val normalized = delta.replace("\r\n", "\n")
    val lastNewline = normalized.lastIndexOf('\n')
    return if (lastNewline < 0) {
      "" to normalized
    } else {
      val trailing = normalized.substring(lastNewline + 1)
      if (trailing.isNotBlank()) {
        val prefix = normalized.substring(0, lastNewline).trimEnd('\n')
        prefix to trailing
      } else {
        val lines = normalized.trimEnd('\n').split('\n')
        if (lines.size <= 1) {
          "" to lines.firstOrNull().orEmpty()
        } else {
          lines.dropLast(1).joinToString("\n") to lines.last()
        }
      }
    }
  }
}
