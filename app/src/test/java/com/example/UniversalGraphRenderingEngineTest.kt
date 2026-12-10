package com.example

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.example.data.cyber.CyberSecurityLabsAndPracticeData
import com.example.model.CompilerLanguage
import com.example.network.BackupAttemptOutcome
import com.example.network.BackupCompilerExecutor
import com.example.network.BackupCompilerProvider
import com.example.network.BackupCompilerRouter
import com.example.network.BackupCompilerSecretsConfig
import com.example.network.CodapiBackupProvider
import com.example.network.CodeExecutionResult
import com.example.network.GeneratedPlotImage
import com.example.network.JDoodleBackupProvider
import com.example.network.Judge0CompilerClient
import com.example.network.Judge0CompilerService
import com.example.network.Judge0Config
import com.example.network.PythonMlExecutionSupport
import com.example.network.RGraphExecutionSupport
import com.example.network.UniversalGraphRenderingEngine
import com.example.network.WandboxBackupProvider
import com.example.ui.screens.cybersecurity.CyberPracticeUpgradeTab
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.CyberSecurityViewModel
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import java.util.concurrent.atomic.AtomicInteger
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.ByteString.Companion.decodeBase64
import okio.ByteString.Companion.encodeUtf8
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
class UniversalGraphRenderingEngineTest {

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

  private fun createSamplePngBase64(fillColor: Int = 0xFF2563EB.toInt(), width: Int = 360, height: Int = 240): String {
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    canvas.drawColor(AndroidColor.WHITE)
    val paint = Paint().apply { color = fillColor; strokeWidth = 6f }
    canvas.drawRect(32f, 36f, width - 32f, height - 36f, paint)
    val baos = ByteArrayOutputStream()
    bmp.compress(Bitmap.CompressFormat.PNG, 100, baos)
    return android.util.Base64.encodeToString(baos.toByteArray(), android.util.Base64.NO_WRAP)
  }

  private fun assertValidRenderedPng(plot: GeneratedPlotImage, minWidth: Int = 240, minHeight: Int = 150) {
    assertEquals(UniversalGraphRenderingEngine.MIME_TYPE_PNG, plot.mimeType)
    val bytes = plot.pngBase64.decodeBase64()?.toByteArray()
    assertNotNull("Expected valid base64 PNG for ${plot.title}", bytes)
    requireNotNull(bytes)
    assertTrue("PNG byte size too small (${bytes.size}) for ${plot.title}", bytes.size > 1500)
    assertTrue("Invalid PNG header for ${plot.title}", UniversalGraphRenderingEngine.isValidPngBytes(bytes))

    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    assertNotNull("BitmapFactory failed to decode PNG for ${plot.title}", bitmap)
    requireNotNull(bitmap)
    assertTrue("Width ${bitmap.width} < $minWidth for ${plot.title}", bitmap.width >= minWidth)
    assertTrue("Height ${bitmap.height} < $minHeight for ${plot.title}", bitmap.height >= minHeight)

    val sampledColors = hashSetOf<Int>()
    val stepX = (bitmap.width / 20).coerceAtLeast(1)
    val stepY = (bitmap.height / 20).coerceAtLeast(1)
    var x = 0
    while (x < bitmap.width) {
      var y = 0
      while (y < bitmap.height) {
        sampledColors += bitmap.getPixel(x, y)
        if (sampledColors.size >= 4) break
        y += stepY
      }
      if (sampledColors.size >= 4) break
      x += stepX
    }
    assertTrue("Rendered graph PNG appears blank for ${plot.title}", sampledColors.size >= 3)
  }

  @Test
  fun `test 1 live Python Matplotlib line graph renders cleanly without X11 errors`() {
    runBlocking(Dispatchers.IO) {
      val code = """
        import matplotlib.pyplot as plt
        x = [1, 2, 3, 4, 5]
        y = [2, 4, 6, 8, 10]
        plt.figure(figsize=(6, 3.6))
        plt.plot(x, y, marker="o", color="#2563EB", linewidth=2.5)
        plt.title("Test 1 Line Graph")
        plt.xlabel("X")
        plt.ylabel("Y")
        plt.grid(True, linestyle="--", alpha=0.4)
        plt.show()
        print("LINE_GRAPH_DONE")
      """.trimIndent()

      val result = Judge0CompilerService.executeProgram(CompilerLanguage.PYTHON, code)
      assertTrue(
        "Test 1 failed: err=[${result.compilerError} ${result.runtimeError}] out=[${result.output}]",
        result.success && result.runtimeError.isBlank()
      )
      assertFalse(result.runtimeError.contains("X11", ignoreCase = true))
      assertTrue("Expected clean stdout, got: ${result.output}", result.output.contains("LINE_GRAPH_DONE"))
      assertFalse(result.output.contains(UniversalGraphRenderingEngine.PLOT_MARKER_PREFIX))
      assertEquals(1, result.generatedPlots.size)
      assertValidRenderedPng(result.generatedPlots.first())
    }
  }

  @Test
  fun `test 2 live Python Matplotlib bar chart and Pandas plotting without explicit matplotlib`() {
    runBlocking(Dispatchers.IO) {
      val pandasOnlyPlotCode = """
        import pandas as pd
        df = pd.DataFrame({"Protocol": ["HTTPS", "DNS", "SSH"], "Requests": [48, 22, 14]})
        ax = df.plot(kind="bar", x="Protocol", y="Requests", color="#059669", title="Pandas Bar Chart")
        ax.set_ylabel("Requests")
        print("PANDAS_PLOT_DONE")
      """.trimIndent()

      assertTrue(
        "Pandas plot detection should activate headless matplotlib wrapper even without explicit matplotlib import",
        PythonMlExecutionSupport.usesMatplotlibPlotting(pandasOnlyPlotCode)
      )
      assertTrue(UniversalGraphRenderingEngine.expectingGraphOutput(CompilerLanguage.PYTHON, pandasOnlyPlotCode))

      val pandasPrepared = UniversalGraphRenderingEngine.prepareSourceForExecution(CompilerLanguage.PYTHON, pandasOnlyPlotCode)
      assertTrue(pandasPrepared.contains("""MPLBACKEND"] = "Agg""""))
      assertTrue(pandasPrepared.contains("""matplotlib.use("Agg", force=True)"""))

      val res = Judge0CompilerService.executeProgram(CompilerLanguage.PYTHON, pandasOnlyPlotCode)
      assertTrue(
        "Test 2 failed: err=[${res.compilerError} ${res.runtimeError}] out=[${res.output}]",
        res.success && res.runtimeError.isBlank()
      )
      assertTrue(res.output.contains("PANDAS_PLOT_DONE"))
      assertTrue("Expected at least 1 bar plot from Pandas .plot()", res.generatedPlots.isNotEmpty())
      assertValidRenderedPng(res.generatedPlots.first())
    }
  }

  @Test
  fun `test 3 live R Base Graphics plot and X11 png headless redirection plus PDF fallback`() {
    runBlocking(Dispatchers.IO) {
      val rBaseCode = """
        x <- c(1, 2, 3, 4, 5)
        y <- c(10, 22, 18, 27, 35)
        plot(x, y, type = "o", pch = 19, col = "#2563EB", lwd = 2.5,
             main = "R Base Headless Trend", xlab = "Step", ylab = "Metric")
        grid(col = "#CBD5E1")
        cat("R_BASE_PLOT_DONE\n")
      """.trimIndent()

      val prepared = UniversalGraphRenderingEngine.prepareSourceForExecution(CompilerLanguage.R, rBaseCode)
      assertTrue(prepared.contains("pbrain:headless_devices"))
      assertTrue(prepared.contains("grDevices::pdf"))
      assertTrue(prepared.contains(RGraphExecutionSupport.PLOT_PDF_MARKER_PREFIX))

      val res = Judge0CompilerService.executeProgram(CompilerLanguage.R, rBaseCode)
      assertTrue(
        "Test 3 live R failed: err=[${res.compilerError} ${res.runtimeError}] out=[${res.output}]",
        res.success && res.runtimeError.isBlank()
      )
      assertFalse(res.runtimeError.contains("X11", ignoreCase = true))
      assertTrue(res.output.contains("R_BASE_PLOT_DONE"))
      assertEquals(1, res.generatedPlots.size)
      assertValidRenderedPng(res.generatedPlots.first())

      // Verify X11 error formatter + PDF fallback marker pipeline without triggering Robolectric PdfDocument close issues
      val x11Formatted = UniversalGraphRenderingEngine.formatGraphOrRuntimeError(
        language = CompilerLanguage.R,
        rawError = "Error in .External2(C_X11, ...) : X11 is not available",
        sourceCode = rBaseCode
      )
      assertTrue(x11Formatted.contains("Graphics Device Hint"))

      val syntheticPdfBytes = (
        "%PDF-1.4\n1 0 obj\n<< /Type /Catalog >>\nendobj\n" +
          "2 0 obj\n<< /Type /Pages /Count 0 /Kids [] >>\nendobj\n" +
          "trailer\n<< /Root 1 0 R >>\n%%EOF\n"
        ).toByteArray(Charsets.US_ASCII)
      val titleB64 = "PDF Fallback Graph".encodeUtf8().base64()
      val pdfB64 = syntheticPdfBytes.decodeBase64OrRawBase64()
      val pdfExtracted = UniversalGraphRenderingEngine.extractVisualOutput(
        language = CompilerLanguage.R,
        rawStdout = "BEFORE_LINE\n${RGraphExecutionSupport.PLOT_PDF_MARKER_PREFIX}1:640x480:$titleB64:$pdfB64\nAFTER_LINE\n"
      )
      assertEquals("BEFORE_LINE\nAFTER_LINE\n", pdfExtracted.cleanStdout)
      assertFalse(pdfExtracted.cleanStdout.contains(RGraphExecutionSupport.PLOT_PDF_MARKER_PREFIX))
    }
  }

  private fun ByteArray.decodeBase64OrRawBase64(): String {
    return android.util.Base64.encodeToString(this, android.util.Base64.NO_WRAP)
  }

  @Test
  fun `test 4 live R ggplot2 graph renders valid PNG cleanly`() {
    runBlocking(Dispatchers.IO) {
      delay(400L)
      val rGgplotCode = """
        library(ggplot2)
        df <- data.frame(
          Track = c("Network", "AppSec", "Cloud", "SOC"),
          Score = c(86, 92, 79, 95)
        )
        p <- ggplot(df, aes(x = Track, y = Score, fill = Track)) +
          geom_col(width = 0.65) +
          labs(title = "R ggplot2 Track Benchmark", x = "Track", y = "Score") +
          theme_minimal()
        print(p)
        cat("R_GGPLOT_DONE\n")
      """.trimIndent()

      val res = Judge0CompilerService.executeProgram(CompilerLanguage.R, rGgplotCode)
      assertTrue(
        "Test 4 R ggplot2 failed: err=[${res.compilerError} ${res.runtimeError}] out=[${res.output}]",
        res.success && res.runtimeError.isBlank()
      )
      assertTrue(res.output.contains("R_GGPLOT_DONE"))
      assertEquals(1, res.generatedPlots.size)
      assertValidRenderedPng(res.generatedPlots.first())
    }
  }

  @Test
  fun `test 5 live Cybersecurity network traffic graph cs_py_09 and CyberPracticeUpgradeTab displays graphs and error banner`() {
    val lab09 = CyberSecurityLabsAndPracticeData.pythonLabs.first { it.id == "cs_py_09" }
    runBlocking(Dispatchers.IO) {
      delay(400L)
      val res = Judge0CompilerService.executeProgram(
        language = CompilerLanguage.PYTHON,
        code = lab09.sourceCode,
        stdin = lab09.sampleStdin
      )
      assertTrue(
        "Test 5 live cs_py_09 failed: err=[${res.compilerError} ${res.runtimeError}] out=[${res.output}]",
        res.success && res.runtimeError.isBlank()
      )
      assertTrue("Expected Top Talker in cs_py_09 output", res.output.contains("Top Talker"))
      assertTrue("Expected at least 1 plot from cs_py_09", res.generatedPlots.isNotEmpty())
      assertValidRenderedPng(res.generatedPlots.first())
    }

    val app = ApplicationProvider.getApplicationContext<Application>()
    var returnGraphError = false
    val vm = CyberSecurityViewModel(
      application = app,
      pythonExecutor = { _, _ ->
        if (!returnGraphError) {
          CodeExecutionResult(
            success = true,
            language = CompilerLanguage.PYTHON,
            statusDescription = "Accepted",
            output = "Traffic burst detected cleanly",
            generatedPlots = listOf(
              GeneratedPlotImage(
                id = "cyber_code_plot_1",
                index = 1,
                title = "Cyber Traffic Graph",
                widthPx = 360,
                heightPx = 240,
                pngBase64 = createSamplePngBase64()
              )
            )
          )
        } else {
          CodeExecutionResult(
            success = true,
            language = CompilerLanguage.PYTHON,
            statusDescription = "Accepted",
            output = "Ran without figure"
          )
        }
      }
    )

    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = true, dynamicColor = false) {
        val uiState by vm.uiState.collectAsStateWithLifecycle()
        CyberPracticeUpgradeTab(viewModel = vm, uiState = uiState)
      }
    }
    composeTestRule.waitForIdle()

    vm.updateCodeSampleSource(
      """
      import matplotlib.pyplot as plt
      plt.plot([1, 2, 3], [4, 6, 9])
      plt.show()
      """.trimIndent()
    )
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("cyber_codelab_run_btn").performScrollTo().performClick()
    composeTestRule.waitUntil(timeoutMillis = 5000) {
      !vm.uiState.value.isCodeSampleRunning && vm.uiState.value.codeSamplePlots.isNotEmpty()
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("cyber_codelab_plots_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("plot_preview_image", useUnmergedTree = true).performScrollTo().assertIsDisplayed()

    // Now verify missing-graph warning banner renders inside dark Code Labs output panel
    returnGraphError = true
    composeTestRule.onNodeWithTag("cyber_codelab_run_btn").performScrollTo().performClick()
    composeTestRule.waitUntil(timeoutMillis = 5000) {
      !vm.uiState.value.isCodeSampleRunning && vm.uiState.value.codeSamplePlotError.isNotBlank()
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("cyber_codelab_plot_error_banner").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `test 6 live Cybersecurity threat detection graph cs_py_12 renders valid PNG cleanly`() {
    val lab12 = CyberSecurityLabsAndPracticeData.pythonLabs.first { it.id == "cs_py_12" }
    runBlocking(Dispatchers.IO) {
      delay(400L)
      val res = Judge0CompilerService.executeProgram(
        language = CompilerLanguage.PYTHON,
        code = lab12.sourceCode,
        stdin = lab12.sampleStdin
      )
      assertTrue(
        "Test 6 live cs_py_12 failed: err=[${res.compilerError} ${res.runtimeError}] out=[${res.output}]",
        res.success && res.runtimeError.isBlank()
      )
      assertTrue("Expected CRITICAL alert in cs_py_12 output", res.output.contains("CRITICAL"))
      assertTrue("Expected at least 1 plot from cs_py_12", res.generatedPlots.isNotEmpty())
      assertValidRenderedPng(res.generatedPlots.first())
    }
  }

  @Test
  fun `unit test BackupCompilerRouter orders ML requests prioritizes Codapi Python stdin and fails over on missing module`() {
    runBlocking {
      val wandboxMock = WandboxBackupProvider(
        baseUrl = "http://localhost/",
        retryBaseDelayMs = 0L
      )
      val codapiMock = CodapiBackupProvider(
        baseUrl = "http://localhost/",
        retryBaseDelayMs = 0L
      )
      val jdoodleMock = JDoodleBackupProvider(
        baseUrl = "http://localhost/",
        retryBaseDelayMs = 0L
      )
      val router = BackupCompilerRouter(
        providers = listOf(wandboxMock, codapiMock, jdoodleMock)
      )

      val mlOrder = router.orderProvidersForRequest(
        CompilerLanguage.PYTHON,
        "import matplotlib.pyplot as plt\nplt.plot([1,2],[3,4])"
      )
      assertEquals(listOf("jdoodle", "codapi", "wandbox"), mlOrder.map { it.providerId })

      val nonMlOrder = router.orderProvidersForRequest(
        CompilerLanguage.PYTHON,
        "print('hello world')"
      )
      assertEquals(listOf("wandbox", "codapi", "jdoodle"), nonMlOrder.map { it.providerId })

      val injected = codapiMock.injectPythonStdin("import sys\nprint(sys.stdin.read())", "10\n20")
      assertTrue(injected.contains("_pb_stdin_sys.stdin = _pb_stdin_io.StringIO"))
      assertTrue(injected.endsWith("print(sys.stdin.read())"))

      val pngB64 = createSamplePngBase64()
      val missingLibProvider = object : BackupCompilerProvider {
        override val providerId = "wandbox"
        override val providerDisplayName = "Wandbox Fake"
        override suspend fun verifySupportedLanguages(forceRefresh: Boolean) = setOf(CompilerLanguage.PYTHON)
        override suspend fun supportsLanguage(language: CompilerLanguage) = language == CompilerLanguage.PYTHON
        override suspend fun execute(language: CompilerLanguage, rawCode: String, stdin: String) =
          BackupAttemptOutcome.Executed(
            CodeExecutionResult(
              success = false,
              language = CompilerLanguage.PYTHON,
              statusDescription = "Runtime Error",
              runtimeError = "ModuleNotFoundError: No module named 'matplotlib'"
            )
          )
      }
      val workingPlotProvider = object : BackupCompilerProvider {
        override val providerId = "codapi"
        override val providerDisplayName = "Codapi Fake"
        override suspend fun verifySupportedLanguages(forceRefresh: Boolean) = setOf(CompilerLanguage.PYTHON)
        override suspend fun supportsLanguage(language: CompilerLanguage) = language == CompilerLanguage.PYTHON
        override suspend fun execute(language: CompilerLanguage, rawCode: String, stdin: String): BackupAttemptOutcome {
          assertEquals("row1\nrow2", stdin)
          return BackupAttemptOutcome.Executed(
            CodeExecutionResult(
              success = true,
              language = CompilerLanguage.PYTHON,
              statusDescription = "Accepted (Backup)",
              output = "OK",
              generatedPlots = listOf(
                GeneratedPlotImage("p1", 1, "Fallback Plot", 360, 240, pngB64)
              ),
              executedProvider = providerDisplayName,
              usedBackupProvider = true
            )
          )
        }
      }

      val failoverRouter = BackupCompilerRouter(providers = listOf(missingLibProvider, workingPlotProvider))
      val routed = failoverRouter.executeBackup(
        language = CompilerLanguage.PYTHON,
        rawCode = "import matplotlib.pyplot as plt\nplt.plot([1,2],[3,4])",
        stdin = "row1\nrow2",
        primaryFailureReason = "Primary unavailable"
      )
      assertNotNull(routed)
      requireNotNull(routed)
      assertTrue(routed.success)
      assertEquals("Codapi Fake", routed.executedProvider)
      assertEquals(1, routed.generatedPlots.size)
    }
  }

  @Test
  fun `unit test Judge0CompilerClient retries statusId 13 container errors once and fails over to backup when persistent`() {
    runBlocking {
      val requestCount = AtomicInteger(0)
      val crunMsgB64 = "crun: OCI runtime error: Resource temporarily unavailable".encodeUtf8().base64()
      val mockHttp = OkHttpClient.Builder()
        .addInterceptor(Interceptor { chain ->
          val req = chain.request()
          val callIndex = requestCount.incrementAndGet()
          val (code, body) = when (callIndex) {
            1 -> 201 to """{"token":"tok1"}"""
            2 -> 200 to """{"status":{"id":13,"description":"Internal Error"},"message":"$crunMsgB64"}"""
            3 -> 201 to """{"token":"tok2"}"""
            else -> 200 to """{"status":{"id":13,"description":"Internal Error"},"message":"$crunMsgB64"}"""
          }
          Response.Builder()
            .request(req)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message(if (code in 200..299) "OK" else "Error")
            .body(body.toResponseBody("application/json".toMediaType()))
            .build()
        })
        .build()

      var backupCalled = false
      val fakeBackup = object : BackupCompilerExecutor {
        override suspend fun verifySupportedLanguages(forceRefresh: Boolean) = setOf(CompilerLanguage.PYTHON)
        override suspend fun isBackupReachable(forceRefresh: Boolean) = true
        override fun buildMissingCredentialsNotice(): String? = null
        override suspend fun executeBackup(
          language: CompilerLanguage,
          rawCode: String,
          stdin: String,
          primaryFailureReason: String
        ): CodeExecutionResult {
          backupCalled = true
          return CodeExecutionResult(
            success = true,
            language = language,
            statusDescription = "Accepted (Backup)",
            output = "recovered",
            executedProvider = "Codapi Backup",
            usedBackupProvider = true
          )
        }
      }

      val client = Judge0CompilerClient(
        config = Judge0Config(
          baseUrl = "https://mock.judge0.local/",
          apiKey = "",
          rapidApiHost = ""
        ),
        customOkHttpClient = mockHttp,
        backupExecutor = fakeBackup,
        pollIntervalMillis = 10L,
        maxPollAttempts = 4,
        maxPollDurationMs = 5_000L,
        retryBaseDelayMs = 0L,
        maxRetryAfterWaitMs = 0L
      )

      val result = client.executeProgram(CompilerLanguage.PYTHON, "print('hello')")
      assertTrue("Expected backup failover after repeated statusId=13 container errors", backupCalled)
      assertTrue(result.success)
      assertTrue(result.usedBackupProvider)
      assertEquals("recovered", result.output)
      // Verify single retry occurred before failover (2 POSTs + 2 GETs = 4 requests)
      assertEquals(4, requestCount.get())
    }
  }
}
