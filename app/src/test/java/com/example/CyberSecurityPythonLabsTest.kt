package com.example

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.example.data.cyber.CyberSecurityLabsAndPracticeData
import com.example.model.CompilerLanguage
import com.example.model.CyberLevel
import com.example.model.CyberSecurityTab
import com.example.network.CodeExecutionResult
import com.example.network.GeneratedPlotImage
import com.example.network.Judge0CompilerService
import com.example.network.MlRuntimeTarget
import com.example.network.PythonMlExecutionSupport
import com.example.ui.screens.cybersecurity.CyberSecurityCourseHubScreen
import com.example.ui.viewmodel.CyberSecurityViewModel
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
class CyberSecurityPythonLabsTest {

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

  private fun createSamplePngBase64(fillColor: Int = 0xFF0D9488.toInt(), width: Int = 340, height: Int = 220): String {
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    canvas.drawColor(AndroidColor.WHITE)
    val paint = Paint().apply { color = fillColor; strokeWidth = 6f }
    canvas.drawRect(30f, 36f, width - 30f, height - 36f, paint)
    val baos = ByteArrayOutputStream()
    bmp.compress(Bitmap.CompressFormat.PNG, 100, baos)
    return android.util.Base64.encodeToString(baos.toByteArray(), android.util.Base64.NO_WRAP)
  }

  private fun assertValidRenderedPng(plot: GeneratedPlotImage, minWidth: Int = 240, minHeight: Int = 140) {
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

    val sampledColors = hashSetOf<Int>()
    val stepX = (bitmap.width / 20).coerceAtLeast(1)
    val stepY = (bitmap.height / 20).coerceAtLeast(1)
    var x = 0
    while (x < bitmap.width) {
      var y = 0
      while (y < bitmap.height) {
        sampledColors += bitmap.getPixel(x, y)
        y += stepY
      }
      x += stepX
    }
    assertTrue("Rendered graph PNG appears blank for ${plot.title}", sampledColors.size >= 3)
  }

  @Test
  fun `all 20 cyber security python labs have complete metadata, valid routing, and all required graph types`() {
    val labs = CyberSecurityLabsAndPracticeData.pythonLabs
    assertEquals(20, labs.size)
    assertEquals((1..20).toList(), labs.map { it.number })
    assertEquals(labs.size, labs.map { it.id }.toSet().size)

    val allChartTypes = mutableSetOf<String>()
    labs.forEach { lab ->
      assertTrue("${lab.id} missing aim", lab.aim.isNotBlank())
      assertTrue("${lab.id} missing theory", lab.theory.isNotBlank())
      assertTrue("${lab.id} missing algorithm", lab.algorithm.isNotEmpty())
      assertTrue("${lab.id} missing sourceCode", lab.sourceCode.isNotBlank())
      assertTrue("${lab.id} missing explanationSteps", lab.explanationSteps.isNotEmpty())
      assertTrue("${lab.id} missing sampleStdin", lab.sampleStdin.isNotBlank())
      assertTrue("${lab.id} missing expectedOutput", lab.expectedOutput.isNotBlank())
      assertTrue("${lab.id} missing chartTypes", lab.chartTypes.isNotEmpty())
      assertTrue("${lab.id} missing graphicalOutputSummary", lab.graphicalOutputSummary.isNotBlank())
      assertTrue("${lab.id} missing advantages", lab.advantages.isNotEmpty())
      assertTrue("${lab.id} missing realWorldApplications", lab.realWorldApplications.isNotEmpty())
      assertTrue("${lab.id} missing vivaQuestions", lab.vivaQuestions.isNotEmpty())
      assertTrue("${lab.id} missing interviewQuestions", lab.interviewQuestions.isNotEmpty())
      assertTrue("${lab.id} missing securityTakeaways", lab.securityTakeaways.isNotEmpty())

      assertFalse("${lab.id} code should not contain double-escaped \\\\d regex bug", lab.sourceCode.contains("\\\\d"))
      val analysis = PythonMlExecutionSupport.analyzePythonCode(lab.sourceCode)
      assertEquals("${lab.id} should route to Python for ML runtime", MlRuntimeTarget.EXTRA_CE_PYTHON_ML_312, analysis.targetRuntime)
      assertTrue("${lab.id} must use matplotlib plotting", PythonMlExecutionSupport.usesMatplotlibPlotting(lab.sourceCode))
      allChartTypes += lab.chartTypes
    }

    val requiredCharts = listOf(
      "Bar Graph",
      "Line Graph",
      "Pie Chart",
      "Scatter Plot",
      "Histogram",
      "Heatmap",
      "Security Activity Graph",
      "Network Traffic Graph",
      "Threat Detection Graph",
      "Password Strength Graph",
      "CPU Usage Graph",
      "Phishing Detection Graph",
      "Log Analysis Graph"
    )
    requiredCharts.forEach { required ->
      assertTrue("Missing chart type coverage: $required", allChartTypes.contains(required))
    }
  }

  @Test
  fun `execute all 20 cyber security python labs individually via Judge0 and verify real output and matplotlib PNG graphs`(): Unit = runBlocking(Dispatchers.IO) {
    val labs = CyberSecurityLabsAndPracticeData.pythonLabs
    val failures = mutableListOf<String>()

    labs.forEach { lab ->
      val result = Judge0CompilerService.executeProgram(
        language = CompilerLanguage.PYTHON,
        code = lab.sourceCode,
        stdin = lab.sampleStdin
      )
      if (!result.success) {
        failures += "${lab.id} (${lab.title}) failed: status=${result.statusDescription}, compilerErr=${result.compilerError}, runtimeErr=${result.runtimeError}, stdout=${result.output.take(200)}"
      } else {
        if (result.output.isBlank()) {
          failures += "${lab.id} (${lab.title}) produced empty stdout"
        }
        if (result.output.contains(PythonMlExecutionSupport.PLOT_MARKER_PREFIX)) {
          failures += "${lab.id} (${lab.title}) leaked raw plot marker into stdout"
        }
        if (result.generatedPlots.isEmpty()) {
          failures += "${lab.id} (${lab.title}) generated 0 Matplotlib plots"
        } else {
          result.generatedPlots.forEach { plot ->
            try {
              assertValidRenderedPng(plot)
            } catch (t: Throwable) {
              failures += "${lab.id} (${lab.title}) invalid PNG '${plot.title}': ${t.message}"
            }
          }
        }
      }
      // Gentle pacing against public Judge0 CE rate limits
      delay(350)
    }

    assertTrue("Failed Cyber Security Python Labs:\n${failures.joinToString("\n")}", failures.isEmpty())
  }

  @Test
  fun `cyber security python labs UI displays stdin editor plots card error banner and learning sections`(): Unit = runBlocking {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val sampleB64 = createSamplePngBase64()
    var returnError = false

    val vm = CyberSecurityViewModel(app) { code, stdin ->
      if (returnError) {
        CodeExecutionResult(
          success = false,
          language = CompilerLanguage.PYTHON,
          statusDescription = "Graph Render Error",
          runtimeError = "Matplotlib figure render error: empty axis",
          friendlyErrorHeadline = "Graph Rendering Failed"
        )
      } else {
        CodeExecutionResult(
          success = true,
          language = CompilerLanguage.PYTHON,
          compilerVersion = "Python for ML (3.12.5)",
          statusDescription = "Accepted",
          executionTimeSeconds = "0.42",
          memoryKb = 42100,
          output = "Executed with stdin_len=${stdin.length} code_len=${code.length}",
          generatedPlots = listOf(
            GeneratedPlotImage(
              id = "plot_1",
              index = 1,
              title = "Password Strength & Effective Entropy Analysis",
              widthPx = 340,
              heightPx = 220,
              pngBase64 = sampleB64
            )
          )
        )
      }
    }

    composeTestRule.setContent {
      val state by vm.uiState.collectAsStateWithLifecycle()
      CyberSecurityCourseHubScreen(
        onNavigateBack = {},
        initialTab = CyberSecurityTab.PYTHON_LABS,
        viewModel = vm
      )
      // Touch state so Compose stays observed cleanly
      assertTrue(state.selectedPythonLabId.isNotBlank())
    }
    composeTestRule.waitForIdle()

    // Filter to Advanced and verify cs_py_14 (Malware Classification) becomes accessible
    composeTestRule.onNodeWithTag("cyber_py_filter_advanced").performClick()
    composeTestRule.waitForIdle()
    assertEquals(CyberLevel.ADVANCED, vm.uiState.value.selectedPythonLabLevelFilter)

    fun scrollToLabNode(tag: String) {
      composeTestRule.onNodeWithTag("cyber_python_labs_list")
        .performScrollToNode(hasTestTag(tag))
      composeTestRule.waitForIdle()
    }

    // Edit stdin, run lab, verify output & Matplotlib plot card appear
    scrollToLabNode("cyber_py_stdin_editor")
    composeTestRule.onNodeWithTag("cyber_py_stdin_editor").performTextReplacement("7.8,14,4.1,0.9,1")
    composeTestRule.waitForIdle()
    assertEquals("7.8,14,4.1,0.9,1", vm.uiState.value.pythonLabStdin)

    scrollToLabNode("cyber_py_run_button")
    composeTestRule.onNodeWithTag("cyber_py_run_button").performClick()
    composeTestRule.waitUntil(timeoutMillis = 3000L) {
      !vm.uiState.value.isPythonLabRunning && vm.uiState.value.pythonLabPlots.isNotEmpty()
    }
    composeTestRule.waitForIdle()

    scrollToLabNode("cyber_py_output_card")
    composeTestRule.onNodeWithTag("cyber_py_output_card").assertIsDisplayed()
    scrollToLabNode("cyber_py_plots_card")
    composeTestRule.onNodeWithTag("cyber_py_plots_card").assertIsDisplayed()

    // Expand learning sections and verify presence
    scrollToLabNode("cyber_py_section_theory")
    composeTestRule.onNodeWithTag("cyber_py_section_theory").assertIsDisplayed()
    scrollToLabNode("cyber_py_section_viva")
    composeTestRule.onNodeWithTag("cyber_py_section_viva").performClick()
    composeTestRule.waitForIdle()
    scrollToLabNode("cyber_py_section_interview")
    composeTestRule.onNodeWithTag("cyber_py_section_interview").performClick()
    composeTestRule.waitForIdle()

    // Verify graph render failure displays explicit error banner
    returnError = true
    scrollToLabNode("cyber_py_run_button")
    composeTestRule.onNodeWithTag("cyber_py_run_button").performClick()
    composeTestRule.waitUntil(timeoutMillis = 3000L) {
      !vm.uiState.value.isPythonLabRunning && vm.uiState.value.pythonLabError.isNotBlank()
    }
    composeTestRule.waitForIdle()
    scrollToLabNode("cyber_py_error_banner")
    composeTestRule.onNodeWithTag("cyber_py_error_banner").assertIsDisplayed()
  }
}
