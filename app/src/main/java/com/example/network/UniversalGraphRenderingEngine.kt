package com.example.network

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import com.example.model.CompilerLanguage
import java.io.ByteArrayOutputStream
import java.io.File
import okio.ByteString.Companion.decodeBase64
import okio.ByteString.Companion.toByteString

/**
 * Centralized headless graph rendering, extraction, PNG validation, PDF-to-PNG fallback,
 * and error diagnostics engine shared across Python, R, and Cybersecurity practice runners.
 */
object UniversalGraphRenderingEngine {

  const val MIME_TYPE_PNG = "image/png"
  const val PLOT_MARKER_PREFIX = "__PBRAIN_PLOT_PNG__:"
  const val PLOT_PDF_MARKER_PREFIX = "__PBRAIN_PLOT_PDF__:"
  const val PLOT_ERROR_MARKER_PREFIX = "__PBRAIN_PLOT_ERR__:"
  const val PLOTLY_MARKER_PREFIX = "__PBRAIN_PLOTLY_JSON__:"
  const val TABLE_MARKER_PREFIX = "__PBRAIN_TABLE_JSON__:"

  const val MAX_CAPTURED_PLOTS = 8
  const val MAX_CAPTURED_PLOTLY_CHARTS = 8
  const val MAX_CAPTURED_TABLES = 8

  private const val MAX_CLEAN_STDOUT_CHARS = 32_000
  private const val MAX_DECODED_PLOT_BYTES = 2_000_000

  fun prepareSourceForExecution(language: CompilerLanguage?, rawCode: String): String {
    return when (language) {
      CompilerLanguage.PYTHON -> PythonMlExecutionSupport.preparePythonSourceForExecution(rawCode)
      CompilerLanguage.R -> RGraphExecutionSupport.prepareRSourceForExecution(rawCode)
      else -> rawCode
    }
  }

  fun expectingGraphOutput(language: CompilerLanguage?, code: String): Boolean {
    return when (language) {
      CompilerLanguage.PYTHON ->
        PythonMlExecutionSupport.usesMatplotlibPlotting(code) ||
          PythonMlExecutionSupport.usesPlotlyPlotting(code)
      CompilerLanguage.R -> RGraphExecutionSupport.usesRPlotting(code)
      else -> false
    }
  }

  fun extractVisualOutput(language: CompilerLanguage?, rawStdout: String): ExtractedPlotOutput {
    if (language != CompilerLanguage.PYTHON && language != CompilerLanguage.R) {
      return ExtractedPlotOutput(cleanStdout = rawStdout, plots = emptyList())
    }
    return extractPlotsAndArtifacts(rawStdout)
  }

  fun formatGraphOrRuntimeError(
    language: CompilerLanguage?,
    rawError: String,
    sourceCode: String,
    statusDescription: String = ""
  ): String {
    return when (language) {
      CompilerLanguage.PYTHON ->
        PythonMlExecutionSupport.formatMlPythonError(rawError, sourceCode, statusDescription)
      CompilerLanguage.R ->
        RGraphExecutionSupport.formatRError(rawError, sourceCode, statusDescription)
      else -> rawError
    }
  }

  internal fun extractPlotsAndArtifacts(rawStdout: String): ExtractedPlotOutput {
    val hasAnyMarker = rawStdout.contains(PLOT_MARKER_PREFIX) ||
      rawStdout.contains(PLOT_PDF_MARKER_PREFIX) ||
      rawStdout.contains(PLOT_ERROR_MARKER_PREFIX) ||
      rawStdout.contains(PLOTLY_MARKER_PREFIX) ||
      rawStdout.contains(TABLE_MARKER_PREFIX)

    if (rawStdout.isEmpty() || !hasAnyMarker) {
      return ExtractedPlotOutput(cleanStdout = rawStdout, plots = emptyList())
    }

    val cleanBuilder = StringBuilder(minOf(rawStdout.length, MAX_CLEAN_STDOUT_CHARS + 256))
    val plots = mutableListOf<GeneratedPlotImage>()
    val plotErrors = mutableListOf<String>()
    val plotlyCharts = mutableListOf<GeneratedPlotlyChart>()
    val dataTables = mutableListOf<GeneratedDataTable>()

    val len = rawStdout.length
    var start = 0
    var truncatedCleanText = false

    while (start < len) {
      val nlIdx = rawStdout.indexOf('\n', start)
      val hasNewline = nlIdx >= 0
      val lineEnd = if (hasNewline) nlIdx else len
      val trimmedEnd = if (lineEnd > start && rawStdout[lineEnd - 1] == '\r') lineEnd - 1 else lineEnd

      when {
        rawStdout.startsWith(PLOT_MARKER_PREFIX, startIndex = start) -> {
          if (plots.size < MAX_CAPTURED_PLOTS) {
            val markerLine = rawStdout.substring(start, trimmedEnd)
            parsePngMarkerLine(markerLine, plots.size + 1)?.let { plots += it }
          }
        }
        rawStdout.startsWith(PLOT_PDF_MARKER_PREFIX, startIndex = start) -> {
          val markerLine = rawStdout.substring(start, trimmedEnd)
          parsePdfFallbackMarkerLine(
            line = markerLine,
            nextIndex = plots.size + 1,
            maxRemaining = (MAX_CAPTURED_PLOTS - plots.size).coerceAtLeast(0),
            onError = { err -> if (err.isNotBlank()) plotErrors += err }
          ).forEach { plot ->
            if (plots.size < MAX_CAPTURED_PLOTS) {
              plots += plot
            }
          }
        }
        rawStdout.startsWith(PLOT_ERROR_MARKER_PREFIX, startIndex = start) -> {
          val encoded = rawStdout.substring(start + PLOT_ERROR_MARKER_PREFIX.length, trimmedEnd).trim()
          val decodedErr = encoded.decodeBase64()?.utf8()?.trim().orEmpty()
          if (decodedErr.isNotBlank()) plotErrors += decodedErr
        }
        rawStdout.startsWith(PLOTLY_MARKER_PREFIX, startIndex = start) -> {
          if (plotlyCharts.size < MAX_CAPTURED_PLOTLY_CHARTS) {
            val markerLine = rawStdout.substring(start, trimmedEnd)
            PythonMlExecutionSupport.parsePlotlyMarkerLineInternal(markerLine, plotlyCharts.size + 1)
              ?.let { plotlyCharts += it }
          }
        }
        rawStdout.startsWith(TABLE_MARKER_PREFIX, startIndex = start) -> {
          if (dataTables.size < MAX_CAPTURED_TABLES) {
            val markerLine = rawStdout.substring(start, trimmedEnd)
            PythonMlExecutionSupport.parseTableMarkerLineInternal(markerLine, dataTables.size + 1)
              ?.let { dataTables += it }
          }
        }
        !truncatedCleanText -> {
          val lineLen = trimmedEnd - start
          if (cleanBuilder.length + lineLen + 1 <= MAX_CLEAN_STDOUT_CHARS) {
            cleanBuilder.append(rawStdout, start, trimmedEnd)
            if (hasNewline) cleanBuilder.append('\n')
          } else {
            val remaining = (MAX_CLEAN_STDOUT_CHARS - cleanBuilder.length).coerceAtLeast(0)
            if (remaining > 0 && lineLen > 0) {
              cleanBuilder.append(rawStdout, start, start + minOf(remaining, lineLen))
            }
            cleanBuilder.append("\n... (output truncated for responsiveness)")
            truncatedCleanText = true
          }
        }
      }

      if (!hasNewline) break
      start = nlIdx + 1
    }

    return ExtractedPlotOutput(
      cleanStdout = cleanBuilder.toString(),
      plots = plots,
      plotlyCharts = plotlyCharts,
      dataTables = dataTables,
      plotErrorMessage = plotErrors.distinct().joinToString("\n")
    )
  }

  internal fun isValidPngBytes(bytes: ByteArray): Boolean {
    if (bytes.size < 24) return false
    return bytes[0] == 0x89.toByte() &&
      bytes[1] == 0x50.toByte() &&
      bytes[2] == 0x4E.toByte() &&
      bytes[3] == 0x47.toByte() &&
      bytes[4] == 0x0D.toByte() &&
      bytes[5] == 0x0A.toByte() &&
      bytes[6] == 0x1A.toByte() &&
      bytes[7] == 0x0A.toByte()
  }

  private fun readPngIhdrDimensions(bytes: ByteArray): Pair<Int, Int>? {
    if (!isValidPngBytes(bytes) || bytes.size < 24) return null
    val isIhdr = bytes[12] == 'I'.code.toByte() &&
      bytes[13] == 'H'.code.toByte() &&
      bytes[14] == 'D'.code.toByte() &&
      bytes[15] == 'R'.code.toByte()
    if (!isIhdr) return null
    val w = ((bytes[16].toInt() and 0xFF) shl 24) or
      ((bytes[17].toInt() and 0xFF) shl 16) or
      ((bytes[18].toInt() and 0xFF) shl 8) or
      (bytes[19].toInt() and 0xFF)
    val h = ((bytes[20].toInt() and 0xFF) shl 24) or
      ((bytes[21].toInt() and 0xFF) shl 16) or
      ((bytes[22].toInt() and 0xFF) shl 8) or
      (bytes[23].toInt() and 0xFF)
    return if (w > 0 && h > 0) (w to h) else null
  }

  private fun parsePngMarkerLine(line: String, fallbackIndex: Int): GeneratedPlotImage? {
    val payload = line.removePrefix(PLOT_MARKER_PREFIX)
    val parts = payload.split(':', limit = 4)
    if (parts.size < 4) return null

    val index = parts[0].toIntOrNull() ?: fallbackIndex
    val dimParts = parts[1].lowercase().split('x')
    val markerW = dimParts.getOrNull(0)?.toIntOrNull()?.coerceAtLeast(1) ?: 640
    val markerH = dimParts.getOrNull(1)?.toIntOrNull()?.coerceAtLeast(1) ?: 480
    val decodedTitle = parts[2].decodeBase64()?.utf8()?.trim().orEmpty().ifBlank { "Figure $index" }
    val pngBase64 = parts[3].trim()
    val decodedBytes = pngBase64.decodeBase64()?.toByteArray() ?: return null
    if (decodedBytes.size > MAX_DECODED_PLOT_BYTES || !isValidPngBytes(decodedBytes)) return null

    val ihdrDims = readPngIhdrDimensions(decodedBytes)
    val widthPx = ihdrDims?.first ?: markerW
    val heightPx = ihdrDims?.second ?: markerH

    return GeneratedPlotImage(
      id = "plot_${index}_${pngBase64.length}_${pngBase64.hashCode()}",
      index = index,
      title = decodedTitle,
      widthPx = widthPx,
      heightPx = heightPx,
      pngBase64 = pngBase64,
      mimeType = MIME_TYPE_PNG
    )
  }

  private fun parsePdfFallbackMarkerLine(
    line: String,
    nextIndex: Int,
    maxRemaining: Int,
    onError: (String) -> Unit
  ): List<GeneratedPlotImage> {
    if (maxRemaining <= 0) return emptyList()
    val payload = line.removePrefix(PLOT_PDF_MARKER_PREFIX)
    val parts = payload.split(':', limit = 4)
    if (parts.size < 4) return emptyList()

    val dimParts = parts[1].lowercase().split('x')
    val targetW = (dimParts.getOrNull(0)?.toIntOrNull() ?: 960).coerceIn(360, 1800)
    val targetH = (dimParts.getOrNull(1)?.toIntOrNull() ?: 720).coerceIn(280, 1400)
    val baseTitle = parts[2].decodeBase64()?.utf8()?.trim().orEmpty().ifBlank { "R Figure $nextIndex" }
    val pdfBytes = parts[3].trim().decodeBase64()?.toByteArray() ?: return emptyList()
    if (pdfBytes.size < 32 || pdfBytes.size > MAX_DECODED_PLOT_BYTES) return emptyList()
    val pdfHeader = runCatching { String(pdfBytes, 0, minOf(5, pdfBytes.size), Charsets.US_ASCII) }.getOrDefault("")
    if (!pdfHeader.startsWith("%PDF-")) return emptyList()

    var tempPdf: File? = null
    var pfd: ParcelFileDescriptor? = null
    var renderer: PdfRenderer? = null
    val results = mutableListOf<GeneratedPlotImage>()

    try {
      tempPdf = File.createTempFile("pbrain_plot_fallback_", ".pdf")
      tempPdf.writeBytes(pdfBytes)
      pfd = ParcelFileDescriptor.open(tempPdf, ParcelFileDescriptor.MODE_READ_ONLY)
      renderer = PdfRenderer(pfd)
      val pageCount = minOf(renderer.pageCount, maxRemaining)
      for (pageIdx in 0 until pageCount) {
        var page: PdfRenderer.Page? = null
        var bitmap: Bitmap? = null
        try {
          page = renderer.openPage(pageIdx)
          val pageAspect = if (page.height > 0) page.width.toFloat() / page.height.toFloat() else (4f / 3f)
          val outW = targetW
          val outH = (outW / pageAspect).toInt().coerceIn(280, maxOf(targetH, 1400))
          bitmap = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
          Canvas(bitmap).drawColor(Color.WHITE)
          page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

          val pngStream = ByteArrayOutputStream()
          if (bitmap.compress(Bitmap.CompressFormat.PNG, 100, pngStream)) {
            val pngBytes = pngStream.toByteArray()
            if (isValidPngBytes(pngBytes)) {
              val pngB64 = pngBytes.toByteString().base64()
              val figureIndex = nextIndex + results.size
              val pageTitle = if (pageCount > 1) "$baseTitle (${pageIdx + 1})" else baseTitle
              results += GeneratedPlotImage(
                id = "plot_pdf_${figureIndex}_${pngB64.length}_${pngB64.hashCode()}",
                index = figureIndex,
                title = pageTitle,
                widthPx = outW,
                heightPx = outH,
                pngBase64 = pngB64,
                mimeType = MIME_TYPE_PNG
              )
            }
          }
        } finally {
          runCatching { page?.close() }
          runCatching { bitmap?.recycle() }
        }
      }
    } catch (t: Throwable) {
      onError("R PDF-to-PNG headless fallback failed: ${t.localizedMessage ?: t.javaClass.simpleName}")
    } finally {
      runCatching { renderer?.close() }
      runCatching { pfd?.close() }
      runCatching { tempPdf?.delete() }
    }

    return results
  }
}
