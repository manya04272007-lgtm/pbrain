package com.example

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.example.data.RLessonsAdvancedPart2Data
import com.example.model.CompilerLanguage
import com.example.model.RCompilerUiState
import com.example.network.CodeExecutionResult
import com.example.network.GeneratedPlotImage
import com.example.network.Judge0CompilerService
import com.example.network.RGraphExecutionSupport
import com.example.ui.components.GeneratedPlotsPreviewCard
import com.example.ui.screens.RCompilerTab
import com.example.ui.viewmodel.RCourseUiState
import com.example.ui.viewmodel.RCourseViewModel
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okio.ByteString.Companion.decodeBase64
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RGraphExecutionTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private val testDispatcher = UnconfinedTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  private fun createSamplePngBase64(fillColor: Int, width: Int = 320, height: Int = 220): String {
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    canvas.drawColor(AndroidColor.WHITE)
    val paint = Paint().apply { color = fillColor; strokeWidth = 6f }
    canvas.drawRect(36f, 40f, width - 36f, height - 40f, paint)
    val baos = ByteArrayOutputStream()
    bmp.compress(Bitmap.CompressFormat.PNG, 100, baos)
    return android.util.Base64.encodeToString(baos.toByteArray(), android.util.Base64.NO_WRAP)
  }

  private fun assertValidRenderedPng(plot: GeneratedPlotImage, minWidth: Int = 300, minHeight: Int = 200) {
    val bytes = plot.pngBase64.decodeBase64()?.toByteArray()
    assertNotNull("Expected valid base64 PNG for ${plot.title}", bytes)
    requireNotNull(bytes)
    assertTrue("PNG byte size too small (${bytes.size}) for ${plot.title}", bytes.size > 1500)
    assertEquals(0x89.toByte(), bytes[0])
    assertEquals(0x50.toByte(), bytes[1])
    assertEquals(0x4E.toByte(), bytes[2])
    assertEquals(0x47.toByte(), bytes[3])

    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    assertNotNull("BitmapFactory failed to decode PNG for ${plot.title}", bitmap)
    requireNotNull(bitmap)
    assertTrue("Width ${bitmap.width} < $minWidth for ${plot.title}", bitmap.width >= minWidth)
    assertTrue("Height ${bitmap.height} < $minHeight for ${plot.title}", bitmap.height >= minHeight)

    // Verify rendered PNG actually contains visual content (multiple distinct colors, not a blank frame)
    val sampledColors = hashSetOf<Int>()
    val stepX = (bitmap.width / 24).coerceAtLeast(1)
    val stepY = (bitmap.height / 24).coerceAtLeast(1)
    var y = 0
    while (y < bitmap.height) {
      var x = 0
      while (x < bitmap.width) {
        sampledColors += bitmap.getPixel(x, y)
        if (sampledColors.size >= 4) break
        x += stepX
      }
      if (sampledColors.size >= 4) break
      y += stepY
    }
    assertTrue(
      "Rendered graph '${plot.title}' appears blank or single-color (${sampledColors.size} colors)",
      sampledColors.size >= 3
    )
  }

  @Test
  fun `unit test R plotting detection, source wrapping, and diagnostic error formatter`() {
    assertFalse(RGraphExecutionSupport.usesRPlotting("x <- 1:5\nprint(mean(x))"))
    assertFalse(RGraphExecutionSupport.usesRPlotting("# plot(1:5)\ncat(\"barplot(x)\\n\")"))

    assertTrue(RGraphExecutionSupport.usesRPlotting("barplot(c(10, 20, 30))"))
    assertTrue(RGraphExecutionSupport.usesRPlotting("library(ggplot2)\nggplot(mtcars, aes(wt, mpg)) + geom_point()"))
    assertTrue(RGraphExecutionSupport.usesRPlotting("lattice::wireframe(volcano)"))
    assertTrue(RGraphExecutionSupport.usesRPlotting("dotchart(1:5); stripchart(1:5)"))

    val nonPlotCode = "cat('hello R\\n')"
    assertEquals(nonPlotCode, RGraphExecutionSupport.prepareRSourceForExecution(nonPlotCode))

    val basePlotWrapped = RGraphExecutionSupport.prepareRSourceForExecution("pie(c(40, 60))")
    assertFalse("Wrapper must NOT reference external package base64enc", basePlotWrapped.contains("base64enc"))
    assertTrue(basePlotWrapped.contains(".pb_b64_decode"))
    assertTrue(basePlotWrapped.contains(".pb_b64_encode"))
    assertTrue(basePlotWrapped.contains("options(bitmapType = \"cairo\")"))
    assertTrue(basePlotWrapped.contains("type = \"cairo\""))
    assertTrue(basePlotWrapped.contains(RGraphExecutionSupport.PLOT_MARKER_PREFIX))
    assertFalse("Base R script should not inject ggplot compat layer", basePlotWrapped.contains(".pb_gg_env"))

    val ggplotWrapped = RGraphExecutionSupport.prepareRSourceForExecution(
      "library(ggplot2)\nggplot(mtcars, aes(wt, mpg)) + geom_point()"
    )
    assertFalse("ggplot wrapper must NOT reference external package base64enc", ggplotWrapped.contains("base64enc"))
    assertTrue(ggplotWrapped.contains(".pb_gg_env"))

    val plotlyErr = RGraphExecutionSupport.formatRError(
      rawError = "Error in library(plotly) : there is no package called 'plotly'",
      code = "library(plotly)"
    )
    assertTrue(plotlyErr.contains("Package Unavailable"))
    assertTrue(plotlyErr.contains("persp()"))

    val corrplotErr = RGraphExecutionSupport.formatRError(
      rawError = "Error in library(corrplot) : there is no package called 'corrplot'",
      code = "library(corrplot)"
    )
    assertTrue(corrplotErr.contains("heatmap"))

    val lenErr = RGraphExecutionSupport.formatRError(
      rawError = "Error in xy.coords(x, y) : 'x' and 'y' lengths differ",
      code = "plot(1:3, 1:5)"
    )
    assertTrue(lenErr.contains("Data Dimension Hint"))

    val tleErr = RGraphExecutionSupport.formatRError(
      rawError = "Execution exceeded time limit (TLE).",
      code = "plot(1:10)",
      statusDescription = "Time Limit Exceeded"
    )
    assertTrue(tleErr.contains("Execution Timeout Hint"))

    // Verify marker stripping handles malformed markers safely without leaking raw marker prefixes
    val malformedExtract = RGraphExecutionSupport.extractPlotsFromStdout(
      "Before\n__PBRAIN_PLOT_PNG__:1:100x100:VGVzdA==:NOT_VALID_PNG\nAfter\n"
    )
    assertEquals("Before\nAfter\n", malformedExtract.cleanStdout)
    assertTrue(malformedExtract.plots.isEmpty())
  }

  @Test
  fun `live R executes non-graphical script and plotting wrapper roundtrips pure Base-R base64 without base64enc`() =
    runBlocking(Dispatchers.IO) {
      val nonGraphicalCode = """
        nums <- c(10, 20, 30, 40)
        cat("SUM=", sum(nums), " MEAN=", mean(nums), "\n", sep = "")
      """.trimIndent()
      val textRes = Judge0CompilerService.executeProgram(CompilerLanguage.R, nonGraphicalCode)
      assertTrue(
        "Non-graphical R failed: err=[${textRes.compilerError} ${textRes.runtimeError}] out=[${textRes.output}]",
        textRes.success && textRes.runtimeError.isBlank()
      )
      assertTrue("Expected SUM=100 MEAN=25 in stdout, got: ${textRes.output}", textRes.output.contains("SUM=100 MEAN=25"))
      assertTrue(textRes.generatedPlots.isEmpty())

      delay(450L)
      val roundtripPlotCode = """
        # Test lengths 1, 2, 3, and non-ASCII UTF-8 comment preservation + simple plot
        cat("B64_LEN1=", .pb_b64_encode(charToRaw("A")), "\n", sep = "")
        cat("B64_LEN2=", .pb_b64_encode(charToRaw("AB")), "\n", sep = "")
        cat("B64_LEN3=", .pb_b64_encode(charToRaw("ABC")), "\n", sep = "")
        cat("DEC_ABC=", rawToChar(.pb_b64_decode("QUJD")), "\n", sep = "")
        barplot(c(5, 10, 15), names.arg = c("X", "Y", "Z"), main = "UTF8 Title • R")
      """.trimIndent()
      val plotRes = Judge0CompilerService.executeProgram(CompilerLanguage.R, roundtripPlotCode)
      assertFalse("Must never fail with missing base64enc", plotRes.runtimeError.contains("base64enc"))
      assertTrue(
        "Roundtrip plot failed: err=[${plotRes.compilerError} ${plotRes.runtimeError}] out=[${plotRes.output}]",
        plotRes.success && plotRes.runtimeError.isBlank()
      )
      assertTrue(plotRes.output.contains("B64_LEN1=QQ=="))
      assertTrue(plotRes.output.contains("B64_LEN2=QUI="))
      assertTrue(plotRes.output.contains("B64_LEN3=QUJD"))
      assertTrue(plotRes.output.contains("DEC_ABC=ABC"))
      assertEquals(1, plotRes.generatedPlots.size)
      assertValidRenderedPng(plotRes.generatedPlots.first())
    }

  @Test
  fun `live Judge0 R executes all basic, customized, multi-figure, and advanced graph types to real PNGs`() =
    runBlocking(Dispatchers.IO) {
      val testCases = listOf(
        "Basic Barplot" to """
          counts <- c(25, 42, 31, 58)
          barplot(counts, names.arg = c("Q1", "Q2", "Q3", "Q4"), col = c("#2563EB", "#10B981", "#F59E0B", "#7C3AED"),
                  main = "Quarterly Sales", xlab = "Quarter", ylab = "Revenue")
          cat("BARPLOT_OK\n")
        """.trimIndent(),
        "Pie Chart" to """
          pie(c(45, 30, 25), labels = c("A 45%", "B 30%", "C 25%"), col = c("#3B82F6", "#10B981", "#F59E0B"), main = "Market Share")
          cat("PIE_OK\n")
        """.trimIndent(),
        "Histogram" to """
          set.seed(11)
          hist(rnorm(120, mean = 50, sd = 10), breaks = 12, col = "#60A5FA", border = "white",
               main = "Normal Histogram", xlab = "Value")
          cat("HIST_OK\n")
        """.trimIndent(),
        "Scatter Plot" to """
          plot(mtcars${'$'}wt, mtcars${'$'}mpg, pch = 19, col = "#DC2626", cex = 1.3,
               main = "Weight vs MPG Scatter", xlab = "Weight", ylab = "MPG")
          cat("SCATTER_OK\n")
        """.trimIndent(),
        "Line Graph" to """
          x <- 1:10; y <- c(2, 5, 4, 8, 9, 13, 12, 16, 18, 22)
          plot(x, y, type = "o", col = "#059669", lty = 2, lwd = 3, pch = 17,
               main = "Growth Line Graph", xlab = "Day", ylab = "Users")
          cat("LINE_OK\n")
        """.trimIndent(),
        "Box Plot" to """
          boxplot(mpg ~ cyl, data = mtcars, col = c("#93C5FD", "#6EE7B7", "#FCA5A5"),
                  main = "MPG Boxplot", xlab = "Cylinders", ylab = "MPG")
          cat("BOXPLOT_OK\n")
        """.trimIndent(),
        "Density Plot" to """
          set.seed(7)
          d <- density(rnorm(200))
          plot(d, col = "#7C3AED", lwd = 2.5, main = "Kernel Density Plot", xlab = "X", ylab = "Density")
          polygon(c(d${'$'}x, rev(d${'$'}x)), c(d${'$'}y, rep(0, length(d${'$'}y))), col = adjustcolor("#8B5CF6", 0.35), border = NA)
          cat("DENSITY_OK\n")
        """.trimIndent(),
        "Dotchart & Stripchart" to """
          par(mfrow = c(1, 2))
          dotchart(1:5, labels = LETTERS[1:5], pch = 19, col = "#2563EB", main = "Dotchart")
          stripchart(Sepal.Length ~ Species, data = iris, vertical = TRUE, method = "jitter",
                     pch = 16, col = c("#2563EB", "#10B981", "#F59E0B"), main = "Stripchart")
          cat("DOT_STRIP_OK\n")
        """.trimIndent(),
        "Customized Dimensions, Legend, Grid & BG" to """
          dev.new(width = 8, height = 4)
          par(bg = "#F1F5F9")
          x <- 1:8
          plot(x, x^1.5, type = "b", pch = 15, lty = 1, lwd = 3, col = "#0284C7",
               xaxt = "n", main = "Custom Background & Axes", xlab = "Step", ylab = "Output")
          axis(1, at = x, labels = paste0("S", x))
          grid(col = "#94A3B8", lty = 3)
          legend("topleft", legend = "Exponential Trend", col = "#0284C7", pch = 15, lwd = 3, bty = "o", bg = "white")
          cat("CUSTOM_OK\n")
        """.trimIndent(),
        "Area, Time Series, Heatmap, Contour & 3D" to """
          # Test multiple sequential advanced plots inside one program (3 figures)
          par(mfrow = c(1, 2))
          x <- 1:10; y <- c(3, 5, 4, 7, 10, 9, 12, 15, 14, 18)
          plot(x, y, type = "l", col = "#059669", lwd = 2, ylim = c(0, 20), main = "Area Plot")
          polygon(c(x, rev(x)), c(y, rep(0, length(y))), col = adjustcolor("#10B981", 0.35), border = NA)
          plot(AirPassengers, col = "#2563EB", lwd = 2, main = "Time Series")

          par(mfrow = c(1, 1))
          heatmap(cor(mtcars[, 1:4]), symm = TRUE, main = "Heatmap")

          gx <- seq(-2.5, 2.5, length.out = 28)
          gz <- outer(gx, gx, function(a, b) cos(a) * sin(b))
          filled.contour(gx, gx, gz, color.palette = terrain.colors, plot.title = title(main = "Contour"))
          persp(gx, gx, gz, theta = 30, phi = 25, col = "#38BDF8", shade = 0.4, main = "3D Surface")
          cat("ADVANCED_OK\n")
        """.trimIndent(),
        "Lattice Multivariate & 3D Cloud" to """
          library(lattice)
          print(cloud(mpg ~ wt * hp | factor(cyl), data = mtcars, pch = 19, col = "#7C3AED", main = "Lattice 3D Cloud"))
          cat("LATTICE_OK\n")
        """.trimIndent()
      )

      testCases.forEachIndexed { idx, (label, code) ->
        if (idx > 0) delay(450L)
        val res = Judge0CompilerService.executeProgram(CompilerLanguage.R, code)
        assertTrue(
          "$label failed: err=[${res.compilerError} ${res.runtimeError}] out=[${res.output}]",
          res.success && res.runtimeError.isBlank()
        )
        assertFalse("Raw marker leaked in stdout for $label", res.output.contains(RGraphExecutionSupport.PLOT_MARKER_PREFIX))
        assertTrue("Expected at least 1 PNG plot for $label", res.generatedPlots.isNotEmpty())
        res.generatedPlots.forEach { assertValidRenderedPng(it) }

        if (label == "Area, Time Series, Heatmap, Contour & 3D") {
          assertEquals("Expected 4 separate figures", 4, res.generatedPlots.size)
          assertTrue(res.output.contains("ADVANCED_OK"))
        }
        if (label == "Customized Dimensions, Legend, Grid & BG") {
          val p = res.generatedPlots.first()
          assertTrue("Custom dev.new(8x4) should yield wide aspect ratio (${p.widthPx}x${p.heightPx})", p.widthPx > p.heightPx * 1.5)
        }
      }
    }

  @Test
  fun `live Judge0 R renders ggplot2 charts, themes, labels, facets, and reports unsupported packages cleanly`() =
    runBlocking(Dispatchers.IO) {
      val ggCode = """
        library(ggplot2)
        dept <- data.frame(name = c("AI", "Data", "Cloud", "Sec"), score = c(92, 85, 88, 79))
        p1 <- ggplot(dept, aes(x = name, y = score, fill = name)) +
          geom_col(width = 0.6) +
          labs(title = "ggplot2 Bar Chart", x = "Team", y = "Score") +
          theme_minimal()
        print(p1)

        p2 <- ggplot(mtcars, aes(wt, mpg, color = factor(cyl))) +
          geom_point(size = 3) +
          geom_smooth(method = "lm", se = FALSE) +
          facet_wrap(~cyl) +
          labs(title = "ggplot2 Faceted Scatter", x = "Weight", y = "MPG", color = "Cylinders") +
          theme_bw()
        print(p2)

        set.seed(5)
        dist_df <- data.frame(val = c(rnorm(80, 10, 2), rnorm(80, 15, 2)), grp = rep(c("A", "B"), each = 80))
        p3 <- ggplot(dist_df, aes(x = val, color = grp, fill = grp)) +
          geom_density(alpha = 0.35) +
          labs(title = "ggplot2 Density", x = "Value", y = "Density") +
          theme_light()
        print(p3)

        p4 <- ggplot(mtcars, aes(x = factor(cyl), y = mpg, fill = factor(cyl))) +
          geom_boxplot() +
          labs(title = "ggplot2 Boxplot", x = "Cyl", y = "MPG") +
          theme_classic()
        print(p4)

        p5 <- ggplot(dist_df, aes(x = val)) +
          geom_histogram(bins = 12, fill = "#2563EB") +
          labs(title = "ggplot2 Histogram", x = "Value", y = "Count")
        print(p5)

        cat("GGPLOT_ALL_OK\n")
      """.trimIndent()

      val ggRes = Judge0CompilerService.executeProgram(CompilerLanguage.R, ggCode)
      assertTrue(
        "ggplot2 execution failed: ${ggRes.runtimeError} out=${ggRes.output}",
        ggRes.success && ggRes.runtimeError.isBlank()
      )
      assertTrue(ggRes.output.contains("GGPLOT_ALL_OK"))
      assertEquals("Expected 5 ggplot2 PNG figures", 5, ggRes.generatedPlots.size)
      assertEquals("ggplot2 Bar Chart", ggRes.generatedPlots[0].title)
      assertEquals("ggplot2 Faceted Scatter", ggRes.generatedPlots[1].title)
      assertEquals("ggplot2 Density", ggRes.generatedPlots[2].title)
      assertEquals("ggplot2 Boxplot", ggRes.generatedPlots[3].title)
      assertEquals("ggplot2 Histogram", ggRes.generatedPlots[4].title)
      ggRes.generatedPlots.forEach { assertValidRenderedPng(it) }

      // Verify explicit unsupported package errors (`plotly`, `corrplot`)
      delay(450L)
      val plotlyRes = Judge0CompilerService.executeProgram(
        CompilerLanguage.R,
        "library(plotly)\nplot_ly(mtcars, x = ~wt, y = ~mpg)"
      )
      assertFalse(plotlyRes.success)
      assertTrue(
        "Expected friendly plotly error diagnostic, got: ${plotlyRes.runtimeError}",
        plotlyRes.runtimeError.contains("plotly", ignoreCase = true) &&
          plotlyRes.runtimeError.contains("persp()", ignoreCase = true)
      )

      delay(450L)
      val corrplotRes = Judge0CompilerService.executeProgram(
        CompilerLanguage.R,
        "library(corrplot)\ncorrplot(cor(mtcars[,1:4]))"
      )
      assertFalse(corrplotRes.success)
      assertTrue(
        "Expected friendly corrplot error diagnostic, got: ${corrplotRes.runtimeError}",
        corrplotRes.runtimeError.contains("corrplot", ignoreCase = true) &&
          corrplotRes.runtimeError.contains("heatmap", ignoreCase = true)
      )

      // Verify invalid plotting arguments fail cleanly
      delay(450L)
      val invalidPlotRes = Judge0CompilerService.executeProgram(
        CompilerLanguage.R,
        "plot(1:3, 1:5)"
      )
      assertFalse(invalidPlotRes.success)
      assertTrue(invalidPlotRes.runtimeError.contains("lengths differ", ignoreCase = true))

      // Verify existing PDF file export lesson r_l_86 still succeeds identically without stray PNG clutter
      delay(450L)
      val pdfLesson = RLessonsAdvancedPart2Data.lessons.first { it.id == "r_l_86" }
      val pdfRes = Judge0CompilerService.executeProgram(CompilerLanguage.R, pdfLesson.workingProgram)
      assertTrue("r_l_86 PDF export failed: ${pdfRes.runtimeError}", pdfRes.success)
      assertEquals("Saved PDF chart: TRUE\n", pdfRes.output)
      assertTrue("pdf() script should not emit stray blank PNGs", pdfRes.generatedPlots.isEmpty())
    }

  @Test
  fun `RCompilerTab displays graph previews, multiple figure switching, inline download, fullscreen zoom, packages, and errors`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val plot1 = GeneratedPlotImage(
      id = "r_fig_1",
      index = 1,
      title = "Quarterly Sales",
      widthPx = 1008,
      heightPx = 720,
      pngBase64 = createSamplePngBase64(AndroidColor.BLUE)
    )
    val plot2 = GeneratedPlotImage(
      id = "r_fig_2",
      index = 2,
      title = "Correlation Heatmap",
      widthPx = 1008,
      heightPx = 720,
      pngBase64 = createSamplePngBase64(AndroidColor.RED)
    )

    val vm = RCourseViewModel(
      application = app,
      compilerExecutor = { _, _ ->
        CodeExecutionResult(
          success = true,
          language = CompilerLanguage.R,
          compilerVersion = CompilerLanguage.R.defaultCompilerVersion,
          statusId = 3,
          statusDescription = "Accepted",
          exitStatus = "0",
          output = "Rendered 2 figures\n",
          executionTimeSeconds = "0.42",
          memoryKb = 28500,
          generatedPlots = listOf(plot1, plot2)
        )
      }
    )

    composeTestRule.setContent {
      val state by vm.uiState.collectAsStateWithLifecycle()
      RCompilerTab(viewModel = vm, uiState = state)
    }
    composeTestRule.waitForIdle()

    // R Graph samples strip & package details toggle work
    composeTestRule.onNodeWithTag("r_graph_samples_strip").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("r_packages_toggle_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("r_packages_info_panel").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("r_packages_toggle_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    // Load ggplot2 preset sample and run
    composeTestRule.onNodeWithTag("r_graph_samples_strip").performScrollTo()
    composeTestRule.onNodeWithTag("r_graph_sample_7").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertTrue(
      "Expected ggplot2 code after clicking sample 7, got: ${vm.uiState.value.compilerState.selectedSampleTitle}",
      vm.uiState.value.compilerState.code.contains("library(ggplot2)")
    )

    composeTestRule.onNodeWithTag("r_compiler_run_button").performScrollTo().performClick()
    composeTestRule.waitUntil(timeoutMillis = 3000) {
      !vm.uiState.value.compilerState.isRunning && vm.uiState.value.compilerState.generatedPlots.isNotEmpty()
    }
    composeTestRule.waitForIdle()

    // Text output and R Plots preview card both appear together
    composeTestRule.onNodeWithTag("r_compiler_output_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("generated_plots_preview_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("plot_preview_chip_1").performScrollTo().performClick()
    composeTestRule.waitUntil(timeoutMillis = 3000) {
      composeTestRule.onAllNodesWithTag("plot_preview_image").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.waitForIdle()

    // Direct inline download button saves PNG and shows banner
    composeTestRule.onNodeWithTag("plot_preview_download_button").performScrollTo().performClick()
    composeTestRule.waitUntil(timeoutMillis = 3000) {
      composeTestRule.onAllNodesWithTag("plot_preview_save_banner").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("plot_preview_save_banner").assertIsDisplayed()

    // Open fullscreen viewer & zoom
    composeTestRule.onNodeWithTag("open_plot_viewer_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("matplotlib_plot_viewer_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("plot_viewer_title").assertTextContains("Correlation Heatmap")
    composeTestRule.onNodeWithTag("plot_viewer_zoom_in_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("plot_viewer_zoom_label").assertTextContains("135%")
    composeTestRule.onNodeWithTag("plot_viewer_close_button").performClick()
    composeTestRule.waitForIdle()

    // Clear output clears both text output and plots
    composeTestRule.onNodeWithTag("r_compiler_clear_output_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertTrue(vm.uiState.value.compilerState.generatedPlots.isEmpty())
  }

  @Test
  fun `GeneratedPlotsPreviewCard displays clear error fallback for corrupted PNG data`() {
    val corruptedPlot = GeneratedPlotImage(
      id = "bad_plot",
      index = 1,
      title = "Broken Graph",
      widthPx = 800,
      heightPx = 600,
      pngBase64 = "iVBORw0KGgoAAAANSUhEUg==" // valid header prefix but invalid/truncated image payload
    )

    composeTestRule.setContent {
      GeneratedPlotsPreviewCard(plots = listOf(corruptedPlot), engineLabel = "R")
    }
    composeTestRule.waitUntil(timeoutMillis = 3000) {
      composeTestRule.onAllNodesWithTag("plot_preview_decode_error").fetchSemanticsNodes().isNotEmpty()
    }

    composeTestRule.onNodeWithTag("generated_plots_preview_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("plot_preview_decode_error").assertIsDisplayed()
    assertTrue(composeTestRule.onAllNodesWithTag("plot_preview_image").fetchSemanticsNodes().isEmpty())
    assertTrue(composeTestRule.onAllNodesWithTag("plot_preview_download_button").fetchSemanticsNodes().isEmpty())
  }
}
