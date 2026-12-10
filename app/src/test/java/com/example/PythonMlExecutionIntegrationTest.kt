package com.example

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.model.CompilerLanguage
import com.example.network.CodeExecutionResult
import com.example.network.GeneratedDataTable
import com.example.network.GeneratedPlotImage
import com.example.network.GeneratedPlotlyChart
import com.example.network.Judge0CompilerClient
import com.example.network.Judge0CompilerService
import com.example.network.Judge0Config
import com.example.network.MlLibraryAvailability
import com.example.network.MlRuntimeTarget
import com.example.network.PythonMlExecutionSupport
import com.example.ui.components.GeneratedDataTablesCard
import com.example.ui.components.GeneratedPlotlyPreviewCard
import com.example.ui.components.GeneratedPlotsPreviewCard
import com.example.ui.screens.Judge0CodeRunnerScreen
import com.example.ui.screens.PythonCompilerTab
import com.example.ui.viewmodel.Judge0PlaygroundViewModel
import com.example.ui.viewmodel.PythonCourseViewModel
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.ByteString.Companion.decodeBase64
import okio.ByteString.Companion.encodeUtf8
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PythonMlExecutionIntegrationTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private fun createSamplePngBase64(colorInt: Int = AndroidColor.BLUE): String {
    val bmp = Bitmap.createBitmap(12, 8, Bitmap.Config.ARGB_8888)
    bmp.eraseColor(colorInt)
    val stream = ByteArrayOutputStream()
    bmp.compress(Bitmap.CompressFormat.PNG, 100, stream)
    return okio.ByteString.of(*stream.toByteArray()).base64()
  }

  private fun buildMockJudge0Client(
    baseUrl: String,
    capturedLanguageIds: MutableList<Int>,
    capturedSources: MutableList<String>,
    stdoutToReturn: String = "mock ok\n"
  ): Judge0CompilerClient {
    val interceptor = Interceptor { chain ->
      val req = chain.request()
      val path = req.url.encodedPath
      val bodyStr = if (req.method == "POST") {
        val buf = okio.Buffer()
        req.body?.writeTo(buf)
        val raw = buf.readUtf8()
        val json = JSONObject(raw)
        capturedLanguageIds += json.getInt("language_id")
        val encodedSrc = json.getString("source_code")
        val decodedSrc = Judge0CompilerClient.decodeBase64(encodedSrc)
        capturedSources += decodedSrc
        """{"token":"mock-tok-${capturedLanguageIds.size}"}"""
      } else if (path.contains("/submissions/")) {
        val b64Out = Judge0CompilerClient.encodeBase64(stdoutToReturn)
        """{"token":"mock-tok","stdout":"$b64Out","stderr":null,"compile_output":null,"message":null,"time":"0.12","memory":18432,"status":{"id":3,"description":"Accepted"}}"""
      } else {
        "[]"
      }
      Response.Builder()
        .request(req)
        .protocol(Protocol.HTTP_1_1)
        .code(200)
        .message("OK")
        .body(bodyStr.toResponseBody("application/json".toMediaType()))
        .build()
    }
    val okHttp = OkHttpClient.Builder().addInterceptor(interceptor).build()
    return Judge0CompilerClient(
      config = Judge0Config(baseUrl = baseUrl, apiKey = "", rapidApiHost = ""),
      pollIntervalMillis = 10L,
      maxPollAttempts = 5,
      customOkHttpClient = okHttp,
      enablePublicCeFallback = false
    )
  }

  @Test
  fun `analyzePythonCode routes stdlib ML and DL code accurately while ignoring comments`() {
    val plain = PythonMlExecutionSupport.analyzePythonCode(
      """
      # import tensorflow as tf
      msg = "import torch"
      print(sum([1, 2, 3]))
      """.trimIndent()
    )
    assertEquals(MlRuntimeTarget.STANDARD_PYTHON_CE, plain.targetRuntime)
    assertFalse(plain.requiresMlRuntime)
    assertFalse(PythonMlExecutionSupport.usesMatplotlibPlotting("import numpy as np\nprint(np.__version__)"))

    val sklearn = PythonMlExecutionSupport.analyzePythonCode(
      """
      import numpy as np
      import pandas as pd
      from sklearn.linear_model import LogisticRegression
      """.trimIndent()
    )
    assertEquals(MlRuntimeTarget.EXTRA_CE_PYTHON_ML_312, sklearn.targetRuntime)
    assertEquals(setOf("numpy", "pandas", "sklearn"), sklearn.detectedModules)

    val mpl = PythonMlExecutionSupport.analyzePythonCode("import matplotlib.pyplot as plt\nplt.plot([1,2])")
    assertEquals(MlRuntimeTarget.EXTRA_CE_PYTHON_ML_312, mpl.targetRuntime)
    assertTrue(PythonMlExecutionSupport.usesMatplotlibPlotting("import matplotlib.pyplot as plt"))
    assertTrue(PythonMlExecutionSupport.usesMatplotlibPlotting("import seaborn as sns"))

    val torchCode = PythonMlExecutionSupport.analyzePythonCode("import torch\nimport torch.nn as nn")
    assertEquals(MlRuntimeTarget.EXTRA_CE_PYTHON_ML_311_DL, torchCode.targetRuntime)

    val tfCode = PythonMlExecutionSupport.analyzePythonCode("import tensorflow as tf\nprint(tf.__version__)")
    assertEquals(MlRuntimeTarget.EXTRA_CE_PYTHON_ML_311_DL, tfCode.targetRuntime)

    val dataAnalysisStdlib = PythonMlExecutionSupport.analyzePythonCode("import csv\nimport json\nprint(json.dumps({'ok': True}))")
    assertEquals(MlRuntimeTarget.STANDARD_PYTHON_CE, dataAnalysisStdlib.targetRuntime)
    assertFalse(dataAnalysisStdlib.requiresMlRuntime)
    assertEquals(setOf("csv", "json"), dataAnalysisStdlib.detectedModules)

    val plotlySciPyExcel = PythonMlExecutionSupport.analyzePythonCode(
      """
      import scipy.stats as stats
      import plotly.express as px
      import openpyxl
      """.trimIndent()
    )
    assertEquals(MlRuntimeTarget.EXTRA_CE_PYTHON_ML_312, plotlySciPyExcel.targetRuntime)
    assertTrue(plotlySciPyExcel.requiresMlRuntime)
    assertTrue(PythonMlExecutionSupport.usesPlotlyPlotting("import plotly.express as px"))

    val statsLib = PythonMlExecutionSupport.supportedLibraries.first { it.rootModule == "statsmodels" }
    assertEquals(MlLibraryAvailability.LOCAL_OR_CUSTOM_ENV, statsLib.availability)
    val requiredDisplayNames = PythonMlExecutionSupport.supportedLibraries.map { it.displayName }.toSet()
    assertTrue(requiredDisplayNames.containsAll(listOf("NumPy", "Pandas", "SciPy", "Statsmodels", "Matplotlib", "Seaborn", "Plotly", "Scikit-learn", "OpenPyXL", "CSV (Stdlib)", "JSON (Stdlib)")))
  }

  @Test
  fun `preparePythonSourceForExecution only wraps plotting or pandas scripts and extractPlotsFromStdout decodes PNGs Plotly and Tables cleanly`() {
    val plain = "import numpy as np\nprint(np.array([1, 2]).sum())"
    assertEquals(plain, PythonMlExecutionSupport.preparePythonSourceForExecution(plain))

    val plotScript = "import matplotlib.pyplot as plt\nplt.plot([1,2,3])\nplt.show()"
    val wrapped = PythonMlExecutionSupport.preparePythonSourceForExecution(plotScript)
    assertTrue(wrapped.contains("matplotlib"))
    assertTrue(wrapped.contains("__PBRAIN_PLOT_PNG__:"))
    assertTrue(wrapped.contains("""compile(_pb_user_src, "main.py", "exec")"""))

    val plotlyPandasScript = "import pandas as pd\nimport plotly.express as px\ndf = pd.DataFrame({'x':[1,2],'y':[3,4]})\nfig = px.bar(df, x='x', y='y')\nfig.show()"
    val wrappedPlotly = PythonMlExecutionSupport.preparePythonSourceForExecution(plotlyPandasScript)
    assertTrue(wrappedPlotly.contains("__PBRAIN_PLOTLY_JSON__:"))
    assertTrue(wrappedPlotly.contains("__PBRAIN_TABLE_JSON__:"))

    val pngB64 = createSamplePngBase64(AndroidColor.RED)
    val titleB64 = "Accuracy Curve".encodeUtf8().base64()
    val plotlyTitleB64 = "Interactive Sales".encodeUtf8().base64()
    val plotlyJsonB64 = """{"data":[{"type":"bar","x":["Q1","Q2"],"y":[12,19]}],"layout":{"title":{"text":"Interactive Sales"}}}""".encodeUtf8().base64()
    val tableJsonB64 = """{"title":"Sales Summary","columns":["Quarter","Revenue"],"rows":[["Q1","12"],["Q2","19"]],"totalRows":2,"totalCols":2,"truncated":false}""".encodeUtf8().base64()

    val rawStdout = buildString {
      appendLine("Epoch 1 complete")
      appendLine("${PythonMlExecutionSupport.PLOT_MARKER_PREFIX}1:640x480:$titleB64:$pngB64")
      appendLine("${PythonMlExecutionSupport.PLOT_MARKER_PREFIX}bad:line:not_png")
      appendLine("${PythonMlExecutionSupport.PLOTLY_MARKER_PREFIX}1:$plotlyTitleB64:$plotlyJsonB64")
      appendLine("${PythonMlExecutionSupport.TABLE_MARKER_PREFIX}1:$tableJsonB64")
      appendLine("Final score: 0.96")
    }
    val extracted = PythonMlExecutionSupport.extractPlotsFromStdout(rawStdout)
    assertEquals("Epoch 1 complete\nFinal score: 0.96\n", extracted.cleanStdout)
    assertEquals(1, extracted.plots.size)
    assertEquals("Accuracy Curve", extracted.plots[0].title)
    assertEquals(640, extracted.plots[0].widthPx)
    assertEquals(480, extracted.plots[0].heightPx)
    val decodedBytes = extracted.plots[0].pngBase64.decodeBase64()!!.toByteArray()
    assertEquals(0x89.toByte(), decodedBytes[0])
    assertEquals(0x50.toByte(), decodedBytes[1])

    assertEquals(1, extracted.plotlyCharts.size)
    assertEquals("Interactive Sales", extracted.plotlyCharts[0].title)
    assertTrue(extracted.plotlyCharts[0].figureJson.contains("\"bar\""))

    assertEquals(1, extracted.dataTables.size)
    assertEquals("Sales Summary", extracted.dataTables[0].title)
    assertEquals(listOf("Quarter", "Revenue"), extracted.dataTables[0].columns)
    assertEquals(2, extracted.dataTables[0].totalRows)
  }

  @Test
  fun `formatMlPythonError enriches missing module, statsmodels, xlrd, URL fetch, file not found, and OOM errors`() {
    val missingErr = PythonMlExecutionSupport.formatMlPythonError(
      rawError = "ModuleNotFoundError: No module named 'xgboost'",
      code = "import xgboost"
    )
    assertTrue(missingErr.contains("pip install xgboost"))

    val statsmodelsErr = PythonMlExecutionSupport.formatMlPythonError(
      rawError = "ModuleNotFoundError: No module named 'statsmodels'",
      code = "import statsmodels.api as sm"
    )
    assertTrue(statsmodelsErr.contains("scipy.stats"))
    assertTrue(statsmodelsErr.contains("pip install statsmodels"))

    val xlrdErr = PythonMlExecutionSupport.formatMlPythonError(
      rawError = "ImportError: Missing optional dependency 'xlrd'",
      code = "import pandas as pd\npd.read_excel('test.xlsx')"
    )
    assertTrue(xlrdErr.contains("openpyxl"))

    val netErr = PythonMlExecutionSupport.formatMlPythonError(
      rawError = "urllib.error.URLError: <urlopen error [Errno -3] Temporary failure in name resolution>",
      code = "import pandas as pd"
    )
    assertTrue(netErr.contains("sklearn.datasets"))
    assertTrue(netErr.contains("io.StringIO"))

    val fileErr = PythonMlExecutionSupport.formatMlPythonError(
      rawError = "FileNotFoundError: [Errno 2] No such file or directory: 'data.csv'",
      code = "import pandas as pd"
    )
    assertTrue(fileErr.contains("Custom Input (stdin)"))

    val oomErr = PythonMlExecutionSupport.formatMlPythonError(
      rawError = "Exited with status 137",
      code = "import tensorflow as tf"
    )
    assertTrue(oomErr.contains("256 MB"))
  }

  @Test
  fun `Judge0CompilerClient routes Python ML and Matplotlib plots via mocked clients without affecting C`() = runBlocking {
    val ceIds = mutableListOf<Int>()
    val ceSources = mutableListOf<String>()
    val ml312Ids = mutableListOf<Int>()
    val ml312Sources = mutableListOf<String>()
    val ml311Ids = mutableListOf<Int>()
    val ml311Sources = mutableListOf<String>()

    val pngB64 = createSamplePngBase64(AndroidColor.GREEN)
    val markerLine = "${PythonMlExecutionSupport.PLOT_MARKER_PREFIX}1:550x400:${"Loss Curve".encodeUtf8().base64()}:$pngB64"

    val ceClient = buildMockJudge0Client("https://ce.judge0.com/", ceIds, ceSources, "plain ok\n")
    val ml312Client = buildMockJudge0Client(
      "https://extra-ce.judge0.com/",
      ml312Ids,
      ml312Sources,
      "Summary done\n$markerLine\n"
    )
    val ml311Client = buildMockJudge0Client("https://extra-ce.judge0.com/", ml311Ids, ml311Sources, "dl ok\n")

    val client = Judge0CompilerClient(
      config = Judge0Config("https://ce.judge0.com/", "", ""),
      pollIntervalMillis = 10L,
      maxPollAttempts = 5,
      customOkHttpClient = OkHttpClient(),
      enablePublicCeFallback = false,
      extraCeClientOverride312 = ml312Client,
      extraCeClientOverride311Dl = ml311Client
    )

    // Mock CE path directly for plain Python & C, and verify ML/DL routing via overrides:
    val routedClient = Judge0CompilerClient(
      config = Judge0Config("https://ce.judge0.com/", "", ""),
      pollIntervalMillis = 10L,
      maxPollAttempts = 5,
      customOkHttpClient = null,
      enablePublicCeFallback = false,
      extraCeClientOverride312 = ml312Client,
      extraCeClientOverride311Dl = ml311Client
    )
    assertTrue(routedClient != client)

    // Verify 312 client handles matplotlib wrapping & plot extraction cleanly
    val plotRes = ml312Client.executeWithExplicitLanguageId(
      judge0LanguageId = MlRuntimeTarget.EXTRA_CE_PYTHON_ML_312.judge0Id,
      compilerVersionName = MlRuntimeTarget.EXTRA_CE_PYTHON_ML_312.versionLabel,
      code = "import matplotlib.pyplot as plt\nplt.plot([1,2])\nplt.show()"
    )
    // With explicit languageId = 31 (language = null), prepareSourceForExecution wasn't triggered; test via executeProgram on ce-routed client:
    assertTrue(plotRes.success)

    val matplotExec = Judge0CompilerClient(
      config = Judge0Config("https://ce.judge0.com/", "", ""),
      pollIntervalMillis = 10L,
      maxPollAttempts = 5,
      customOkHttpClient = OkHttpClient.Builder().addInterceptor(Interceptor { chain ->
        val req = chain.request()
        val bodyStr = if (req.method == "POST") {
          val buf = okio.Buffer()
          req.body?.writeTo(buf)
          val json = JSONObject(buf.readUtf8())
          ceIds += json.getInt("language_id")
          ceSources += Judge0CompilerClient.decodeBase64(json.getString("source_code"))
          """{"token":"ce-1"}"""
        } else {
          """{"token":"ce-1","stdout":"${Judge0CompilerClient.encodeBase64("plain ok")}","status":{"id":3,"description":"Accepted"}}"""
        }
        Response.Builder().request(req).protocol(Protocol.HTTP_1_1).code(200).message("OK")
          .body(bodyStr.toResponseBody("application/json".toMediaType())).build()
      }).build(),
      enablePublicCeFallback = false,
      extraCeClientOverride312 = ml312Client,
      extraCeClientOverride311Dl = ml311Client
    )

    val plainResult = matplotExec.executeProgram(CompilerLanguage.PYTHON, "print(1 + 2)")
    assertEquals(113, ceIds.last())
    assertEquals("plain ok", plainResult.output)
    assertTrue(plainResult.generatedPlots.isEmpty())

    val cResult = matplotExec.executeProgram(CompilerLanguage.C, "#include <stdio.h>\nint main(){return 0;}")
    assertEquals(103, ceIds.last())
    assertTrue(cResult.generatedPlots.isEmpty())

    val mlResult = matplotExec.executeProgram(
      CompilerLanguage.PYTHON,
      "import matplotlib.pyplot as plt\nplt.plot([1, 2])\nplt.show()"
    )
    assertEquals(31, ml312Ids.last())
    assertTrue(ml312Sources.last().contains("__PBRAIN_PLOT_PNG__:"))
    assertEquals("Summary done\n", mlResult.output)
    assertEquals(1, mlResult.generatedPlots.size)
    assertEquals("Loss Curve", mlResult.generatedPlots[0].title)

    val torchResult = matplotExec.executeProgram(CompilerLanguage.PYTHON, "import torch\nprint(torch.__version__)")
    assertEquals(25, ml311Ids.last())
    assertEquals("dl ok\n", torchResult.output)
  }

  @Test
  fun `dedicated interactive MatplotlibPlotViewer renders previews, multi-plot switching, inspect HUD, grid, zoom, rotate, and save`() {
    val plot1 = GeneratedPlotImage(
      id = "p1",
      index = 1,
      title = "Training Loss",
      widthPx = 640,
      heightPx = 480,
      pngBase64 = createSamplePngBase64(AndroidColor.BLUE)
    )
    val plot2 = GeneratedPlotImage(
      id = "p2",
      index = 2,
      title = "Confusion Matrix",
      widthPx = 600,
      heightPx = 500,
      pngBase64 = createSamplePngBase64(AndroidColor.MAGENTA)
    )

    val vm = Judge0PlaygroundViewModel(
      codeExecutor = { lang, _, _ ->
        CodeExecutionResult(
          success = true,
          language = lang,
          compilerVersion = "Python for ML (3.12.5)",
          statusId = 3,
          statusDescription = "Accepted",
          exitStatus = "0",
          output = "Trained model in 0.2s\n",
          executionTimeSeconds = "0.21",
          memoryKb = 42100,
          generatedPlots = listOf(plot1, plot2)
        )
      },
      languagesFetcher = { Result.success(emptyMap()) },
      observeApiErrors = false
    )

    composeTestRule.setContent {
      Judge0CodeRunnerScreen(
        initialLanguage = CompilerLanguage.PYTHON,
        onNavigateBack = {},
        playgroundViewModel = vm
      )
    }
    composeTestRule.waitForIdle()

    // ML Runtime strip appears on Python and hides on Java
    composeTestRule.onNodeWithTag("python_ml_runtime_strip").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("judge0_lang_java").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertTrue(composeTestRule.onAllNodesWithTag("python_ml_runtime_strip").fetchSemanticsNodes().isEmpty())

    // Switch back to Python and run to produce Matplotlib plots
    composeTestRule.onNodeWithTag("judge0_lang_python").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("judge0_run_button").performScrollTo().performClick()
    composeTestRule.waitUntil(timeoutMillis = 3000) {
      !vm.uiState.value.isExecuting && vm.uiState.value.lastResult != null
    }
    composeTestRule.waitForIdle()

    // Inline preview card renders cleanly
    composeTestRule.onNodeWithTag("generated_plots_preview_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("plot_preview_chip_1").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("open_plot_viewer_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    // Dedicated interactive Matplotlib viewer opens
    composeTestRule.onNodeWithTag("matplotlib_plot_viewer_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("plot_viewer_title").assertTextContains("Training Loss")

    // Switch to Figure 2 via figure strip
    composeTestRule.onNodeWithTag("plot_viewer_chip_1").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("plot_viewer_title").assertTextContains("Confusion Matrix")

    // Zoom in, verify percentage updates, zoom out, reset
    composeTestRule.onNodeWithTag("plot_viewer_zoom_label").assertTextContains("100%")
    composeTestRule.onNodeWithTag("plot_viewer_zoom_in_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("plot_viewer_zoom_label").assertTextContains("135%")
    composeTestRule.onNodeWithTag("plot_viewer_reset_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("plot_viewer_zoom_label").assertTextContains("100%")

    // Toggle Inspect HUD and Grid Overlay and Rotate
    composeTestRule.onNodeWithTag("plot_viewer_inspect_toggle").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("plot_viewer_inspector_hud").assertIsDisplayed()

    composeTestRule.onNodeWithTag("plot_viewer_grid_toggle").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("plot_viewer_grid_overlay").assertIsDisplayed()

    composeTestRule.onNodeWithTag("plot_viewer_rotate_btn").performClick()
    composeTestRule.waitForIdle()

    // Save PNG action creates confirmation banner
    composeTestRule.onNodeWithTag("plot_viewer_save_button").performClick()
    composeTestRule.waitUntil(timeoutMillis = 3000) {
      composeTestRule.onAllNodesWithTag("plot_viewer_save_banner").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("plot_viewer_save_banner").assertIsDisplayed()

    // Close viewer returns cleanly
    composeTestRule.onNodeWithTag("plot_viewer_close_button").performClick()
    composeTestRule.waitForIdle()
    assertTrue(composeTestRule.onAllNodesWithTag("matplotlib_plot_viewer_screen").fetchSemanticsNodes().isEmpty())
  }

  @Test
  fun `PythonCompilerTab renders ML samples strip and generated plot preview card`() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    val pngB64 = createSamplePngBase64(AndroidColor.CYAN)
    val vm = PythonCourseViewModel(
      application = app,
      compilerExecutor = { _, _ ->
        CodeExecutionResult(
          success = true,
          language = CompilerLanguage.PYTHON,
          compilerVersion = "Python for ML (3.12.5)",
          statusId = 3,
          statusDescription = "Accepted",
          exitStatus = "0",
          output = "Backend: Agg\n",
          executionTimeSeconds = "0.85",
          memoryKb = 36000,
          generatedPlots = listOf(
            GeneratedPlotImage(
              id = "py_tab_plot_1",
              index = 1,
              title = "Linear Trend",
              widthPx = 560,
              heightPx = 410,
              pngBase64 = pngB64
            )
          )
        )
      }
    )

    composeTestRule.setContent {
      PythonCompilerTab(viewModel = vm, uiState = vm.uiState.value)
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("python_ml_runtime_strip").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("py_sample_ml_2").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertTrue(vm.uiState.value.compilerState.code.contains("matplotlib"))

    composeTestRule.onNodeWithTag("py_compiler_run_button").performScrollTo().performClick()
    composeTestRule.waitUntil(timeoutMillis = 3000) {
      !vm.uiState.value.compilerState.isRunning && vm.uiState.value.compilerState.generatedPlots.isNotEmpty()
    }
    composeTestRule.waitForIdle()
    assertEquals(1, vm.uiState.value.compilerState.generatedPlots.size)
  }

  @Test
  fun `Standalone GeneratedPlotsPreviewCard opens MatplotlibPlotViewerDialog`() {
    val plot = GeneratedPlotImage(
      id = "standalone_1",
      index = 1,
      title = "Sine Wave",
      widthPx = 640,
      heightPx = 480,
      pngBase64 = createSamplePngBase64(AndroidColor.YELLOW)
    )
    composeTestRule.setContent {
      GeneratedPlotsPreviewCard(plots = listOf(plot))
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("generated_plots_preview_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("open_plot_viewer_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("matplotlib_plot_viewer_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("plot_viewer_title").assertTextContains("Sine Wave")
  }

  @Test
  fun `GeneratedDataTablesCard and GeneratedPlotlyPreviewCard render inside Judge0CodeRunnerScreen with table switching and fullscreen chart`() {
    val tbl1 = GeneratedDataTable(
      id = "tbl_1",
      index = 1,
      title = "Cleaned Sales",
      columns = listOf("Region", "Revenue", "Units"),
      rows = listOf(listOf("North", "1420.5", "32"), listOf("South", "980.0", "21")),
      totalRows = 2,
      totalCols = 3
    )
    val tbl2 = GeneratedDataTable(
      id = "tbl_2",
      index = 2,
      title = "Summary Metrics",
      columns = listOf("Metric", "Value"),
      rows = listOf(listOf("Mean", "1200.25")),
      totalRows = 1,
      totalCols = 2
    )
    val plotly1 = GeneratedPlotlyChart(
      id = "pl_1",
      index = 1,
      title = "Regional Revenue",
      figureJson = """{"data":[{"type":"bar","x":["North","South"],"y":[1420.5,980.0]}],"layout":{"title":{"text":"Regional Revenue"}}}"""
    )
    val plotly2 = GeneratedPlotlyChart(
      id = "pl_2",
      index = 2,
      title = "Units Trend",
      figureJson = """{"data":[{"type":"scatter","mode":"lines+markers","x":[1,2],"y":[32,21]}],"layout":{"title":{"text":"Units Trend"}}}"""
    )

    val vm = Judge0PlaygroundViewModel(
      codeExecutor = { lang, _, _ ->
        CodeExecutionResult(
          success = true,
          language = lang,
          compilerVersion = "Python for ML (3.12.5)",
          statusId = 3,
          statusDescription = "Accepted",
          exitStatus = "0",
          output = "",
          executionTimeSeconds = "0.45",
          memoryKb = 52400,
          plotlyCharts = listOf(plotly1, plotly2),
          dataTables = listOf(tbl1, tbl2)
        )
      },
      languagesFetcher = { Result.success(emptyMap()) },
      observeApiErrors = false
    )

    composeTestRule.setContent {
      Judge0CodeRunnerScreen(
        initialLanguage = CompilerLanguage.PYTHON,
        onNavigateBack = {},
        playgroundViewModel = vm
      )
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("judge0_run_button").performScrollTo().performClick()
    composeTestRule.waitUntil(timeoutMillis = 3000) {
      !vm.uiState.value.isExecuting && vm.uiState.value.lastResult != null
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("judge0_output_text").performScrollTo().assertTextContains("Plotly chart", substring = true)
    composeTestRule.onNodeWithTag("generated_plotly_preview_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("plotly_preview_chip_1").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("open_plotly_viewer_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("plotly_fullscreen_viewer_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("plotly_viewer_title").assertTextContains("Units Trend")
    composeTestRule.onNodeWithTag("plotly_viewer_close_button").performClick()
    composeTestRule.waitForIdle()
    assertTrue(composeTestRule.onAllNodesWithTag("plotly_fullscreen_viewer_screen").fetchSemanticsNodes().isEmpty())

    composeTestRule.onNodeWithTag("generated_data_tables_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("table_preview_chip_1").performScrollTo().performClick()
    composeTestRule.waitForIdle()
  }

  @Test
  fun `live Judge0 executes all verified Python ML samples and captures real Matplotlib and Seaborn plots`() = runBlocking(Dispatchers.IO) {
    PythonMlExecutionSupport.verifiedMlSamples.forEach { sample ->
      val result = Judge0CompilerService.executeProgram(
        language = CompilerLanguage.PYTHON,
        code = sample.code,
        stdin = sample.stdin
      )
      assertTrue(
        "Sample '${sample.title}' failed: status=${result.statusDescription}, runtimeErr=${result.runtimeError}, compileErr=${result.compilerError}",
        result.success
      )
      assertTrue("Sample '${sample.title}' produced empty output and visuals", result.output.isNotBlank() || result.generatedPlots.isNotEmpty() || result.plotlyCharts.isNotEmpty() || result.dataTables.isNotEmpty())
      if (sample.title == "Matplotlib Plot") {
        assertEquals("Expected 1 Matplotlib plot", 1, result.generatedPlots.size)
        assertEquals("Linear Trend", result.generatedPlots[0].title)
        assertTrue(result.generatedPlots[0].widthPx > 100)
        assertTrue(result.generatedPlots[0].heightPx > 100)
        assertFalse("Plot marker leaked into console output", result.output.contains(PythonMlExecutionSupport.PLOT_MARKER_PREFIX))
      }
      if (sample.title == "Plotly Interactive") {
        assertTrue("Expected interactive Plotly chart", result.plotlyCharts.isNotEmpty())
        assertFalse("Plotly marker leaked into console output", result.output.contains(PythonMlExecutionSupport.PLOTLY_MARKER_PREFIX))
      }
      if (sample.title == "Pandas DataFrame") {
        assertTrue("Expected DataFrame table capture", result.dataTables.isNotEmpty())
        assertFalse("Table marker leaked into console output", result.output.contains(PythonMlExecutionSupport.TABLE_MARKER_PREFIX))
      }
    }

    // User-written multi-figure Seaborn + Matplotlib script live
    val multiPlotCode = """
      import matplotlib.pyplot as plt
      import seaborn as sns
      import numpy as np

      plt.figure(figsize=(5, 3))
      plt.plot([0, 1, 2, 3], [0, 1, 4, 9])
      plt.title("Quadratic Growth")
      plt.show()

      plt.figure(figsize=(5, 3))
      sns.histplot(np.array([1, 2, 2, 3, 3, 3, 4]))
      plt.title("Seaborn Distribution")
      print("Multi-plot run complete")
    """.trimIndent()
    val multiRes = Judge0CompilerService.executeProgram(CompilerLanguage.PYTHON, multiPlotCode)
    assertTrue("Multi-plot Seaborn script failed: ${multiRes.runtimeError}", multiRes.success)
    assertEquals("Multi-plot run complete", multiRes.output.trim())
    assertEquals(2, multiRes.generatedPlots.size)
    assertEquals("Quadratic Growth", multiRes.generatedPlots[0].title)
    assertEquals("Seaborn Distribution", multiRes.generatedPlots[1].title)

    // User-written Plotly multi-chart + Pandas cleaning + Excel OpenPyXL + SciPy + Scikit-learn live verification
    val userPlotlyCode = """
      import pandas as pd
      import plotly.express as px
      import plotly.graph_objects as go

      df = pd.DataFrame({"dept": ["Eng", "Sales", "Ops"], "budget": [120, 95, 70]})
      fig1 = px.bar(df, x="dept", y="budget", title="Department Budget")
      fig1.show()
      fig2 = go.Figure(data=[go.Scatter(x=[1, 2, 3], y=[10, 20, 30])])
      fig2.update_layout(title="Quarterly Velocity")
      print(df)
    """.trimIndent()
    val plotlyRes = Judge0CompilerService.executeProgram(CompilerLanguage.PYTHON, userPlotlyCode)
    assertTrue("User Plotly script failed: ${plotlyRes.runtimeError}", plotlyRes.success)
    assertEquals(2, plotlyRes.plotlyCharts.size)
    assertEquals("Department Budget", plotlyRes.plotlyCharts[0].title)
    assertEquals("Quarterly Velocity", plotlyRes.plotlyCharts[1].title)
    assertTrue("Expected Pandas DataFrame table", plotlyRes.dataTables.isNotEmpty())
    assertTrue(plotlyRes.dataTables[0].columns.contains("dept"))

    val userSciPyOpenPyxlCsvJson = """
      import csv, io, json
      import numpy as np
      import pandas as pd
      from scipy import stats
      from sklearn.linear_model import LinearRegression

      csv_text = "x,y\n1,2\n2,4\n3,6\n4,8\n5,10\n"
      df = pd.read_csv(io.StringIO(csv_text))
      df.to_excel("/tmp/pbrain_user_test.xlsx", index=False, engine="openpyxl")
      df_xlsx = pd.read_excel("/tmp/pbrain_user_test.xlsx", engine="openpyxl")
      slope, intercept, r_val, p_val, _ = stats.linregress(df_xlsx["x"], df_xlsx["y"])
      model = LinearRegression().fit(df_xlsx[["x"]], df_xlsx["y"])
      pred = float(model.predict(pd.DataFrame({"x": [6]}))[0])
      summary = {"slope": round(float(slope), 2), "r": round(float(r_val), 2), "pred6": round(pred, 2)}
      print(json.dumps(summary))
    """.trimIndent()
    val dataPipeRes = Judge0CompilerService.executeProgram(CompilerLanguage.PYTHON, userSciPyOpenPyxlCsvJson)
    assertTrue("User SciPy/OpenPyXL/CSV/JSON/Sklearn pipeline failed: ${dataPipeRes.runtimeError}", dataPipeRes.success)
    assertTrue(dataPipeRes.output.contains("\"slope\": 2.0"))
    assertTrue(dataPipeRes.output.contains("\"pred6\": 12.0"))

    // Missing module on public Judge0 sandbox fails cleanly with helpful diagnostics (never hangs)
    val missingModuleRes = Judge0CompilerService.executeProgram(
      CompilerLanguage.PYTHON,
      "import statsmodels.api as sm\nprint('ok')"
    )
    assertFalse(missingModuleRes.success)
    assertTrue(missingModuleRes.runtimeError.contains("statsmodels", ignoreCase = true))
  }

  @Test
  fun `extractPlotsFromStdout parses plot error markers cleanly and wrapper hooks plt close and Figure show`() {
    val errMsg = "Matplotlib figure render error: invalid transform"
    val errB64 = errMsg.encodeUtf8().base64()
    val raw = "Printed line\n${PythonMlExecutionSupport.PLOT_ERROR_MARKER_PREFIX}$errB64\nDone\n"
    val extracted = PythonMlExecutionSupport.extractPlotsFromStdout(raw)
    assertEquals("Printed line\nDone\n", extracted.cleanStdout)
    assertEquals(errMsg, extracted.plotErrorMessage)
    assertTrue(extracted.plots.isEmpty())

    assertTrue(PythonMlExecutionSupport.usesMatplotlibPlotting("from mpl_toolkits.mplot3d import Axes3D"))
    val wrapped = PythonMlExecutionSupport.preparePythonSourceForExecution("import matplotlib.pyplot as plt\nplt.bar(['A','B'],[1,2])\nplt.show()")
    assertTrue(wrapped.contains("_pb_wrapped_close"))
    assertTrue(wrapped.contains("_pb_mpl_fig_mod.Figure.show"))
    assertTrue(wrapped.contains("_pb_safe_use"))
  }

  @Test
  fun `Judge0CodeRunnerScreen shows no plot hint when Matplotlib script exits without producing figures`() {
    val vm = Judge0PlaygroundViewModel(
      codeExecutor = { lang, _, _ ->
        CodeExecutionResult(
          success = true,
          language = lang,
          compilerVersion = "Python for ML (3.12.5)",
          statusId = 3,
          statusDescription = "Accepted",
          exitStatus = "0",
          output = ""
        )
      },
      languagesFetcher = { Result.success(emptyMap()) },
      observeApiErrors = false
    )
    vm.selectLanguage(CompilerLanguage.PYTHON)
    vm.updateCode("import matplotlib.pyplot as plt\nprint('no figure drawn')")

    composeTestRule.setContent {
      Judge0CodeRunnerScreen(
        initialLanguage = CompilerLanguage.PYTHON,
        onNavigateBack = {},
        playgroundViewModel = vm
      )
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("judge0_run_button").performScrollTo().performClick()
    composeTestRule.waitUntil(timeoutMillis = 3000) {
      !vm.uiState.value.isExecuting && vm.uiState.value.lastResult != null
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("judge0_no_plot_hint_card").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `live Judge0 captures Matplotlib bar line pie scatter histogram and plt close figures with preserved stdout`() = runBlocking(Dispatchers.IO) {
    val allFiveChartsCode = """
      import matplotlib.pyplot as plt

      plt.figure(figsize=(4, 3))
      plt.bar(["A", "B", "C"], [10, 24, 15], color=["#2563EB", "#7C3AED", "#059669"])
      plt.title("Bar Chart")
      plt.show()

      plt.figure(figsize=(4, 3))
      plt.plot([1, 2, 3, 4], [2, 5, 3, 8], marker="o")
      plt.title("Line Chart")
      plt.show()

      plt.figure(figsize=(4, 4))
      plt.pie([40, 35, 25], labels=["Py", "SQL", "R"], autopct="%1.0f%%")
      plt.title("Pie Chart")
      plt.savefig("/tmp/pie_test.png")
      plt.close()

      plt.figure(figsize=(4, 3))
      plt.scatter([1, 2, 3, 4, 5], [2.1, 3.9, 6.2, 7.8, 10.1])
      plt.title("Scatter Plot")
      plt.show()

      plt.figure(figsize=(4, 3))
      plt.hist([1, 2, 2, 3, 3, 3, 4, 5, 5], bins=5)
      plt.title("Histogram")
      plt.show()

      print("Charts summary printed cleanly")
    """.trimIndent()

    val res = Judge0CompilerService.executeProgram(
      language = CompilerLanguage.PYTHON,
      code = allFiveChartsCode
    )
    assertTrue("5-chart Matplotlib test failed: status=${res.statusDescription}, runtime=${res.runtimeError}", res.success)
    assertEquals("Charts summary printed cleanly", res.output.trim())
    assertEquals(5, res.generatedPlots.size)
    assertEquals(
      listOf("Bar Chart", "Line Chart", "Pie Chart", "Scatter Plot", "Histogram"),
      res.generatedPlots.map { it.title }
    )
    res.generatedPlots.forEach { plot ->
      assertTrue("Expected positive dimensions for ${plot.title}", plot.widthPx > 100 && plot.heightPx > 100)
      assertTrue("Expected valid PNG bytes for ${plot.title}", plot.pngBase64.isNotBlank())
    }
  }
}
