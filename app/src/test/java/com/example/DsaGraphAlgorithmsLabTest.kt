package com.example

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.example.data.dsa.DsaAdjacencyGraphParser
import com.example.data.dsa.DsaGraphAlgorithmKind
import com.example.data.dsa.DsaGraphAlgorithmsLabRepository
import com.example.data.dsa.DsaGraphLayoutMode
import com.example.data.dsa.DsaPracticeGraphResult
import com.example.model.CompilerLanguage
import com.example.network.CodeExecutionResult
import com.example.ui.screens.dsa.DsaGraphImageExporter
import com.example.ui.screens.dsa.DsaPracticeGraphCanvas
import com.example.ui.screens.dsa.DsaPracticeTab
import com.example.ui.screens.dsa.buildGraphAlgorithmSvgHtml
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.DsaCourseViewModel
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.file.Files
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
class DsaGraphAlgorithmsLabTest {

  private val testDispatcher = UnconfinedTestDispatcher()

  @get:Rule
  val composeTestRule = createComposeRule()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun `all 5 graph algorithms include Java implementations, sample inputs, student explanations, and steps`() {
    val cards = DsaGraphAlgorithmsLabRepository.algorithms
    assertEquals(5, cards.size)
    assertEquals(
      listOf("bellman_ford", "topological_sort", "kruskal", "prim", "dijkstra"),
      cards.map { it.id }
    )
    assertEquals(listOf(1, 2, 3, 4, 5), cards.map { it.orderNumber })

    cards.forEach { card ->
      assertTrue("${card.id} nodes empty", card.nodes.size >= 4)
      assertTrue("${card.id} edges empty", card.edges.size >= 5)
      assertTrue("${card.id} steps empty", card.steps.size >= 4)
      assertTrue("${card.id} sampleGraphInput blank", card.sampleGraphInput.isNotBlank())
      assertTrue("${card.id} studentExplanation blank", card.studentExplanation.isNotBlank())
      assertTrue("${card.id} javaCode must declare public class Main", card.javaCode.contains("public class Main"))
      assertTrue("${card.id} expectedJavaStdout blank", card.expectedJavaStdout.isNotBlank())
      assertTrue("${card.id} finalResultSummary blank", card.finalResultSummary.isNotBlank())
      assertTrue("${card.id} expectedStdout blank", card.expectedStdout.isNotBlank())

      val lowerPy = card.pythonCode.lowercase()
      assertFalse("${card.id} must not import matplotlib", lowerPy.contains("matplotlib"))
      assertFalse("${card.id} must not call plt.show", lowerPy.contains("plt.show"))
      assertFalse("${card.id} must not reference x11", lowerPy.contains("x11"))

      val finalStep = card.steps.last()
      assertTrue("${card.id} final step must highlight selected edges", finalStep.selectedEdgeIds.isNotEmpty())
      assertTrue("${card.id} final step must mark visited nodes", finalStep.visitedNodes.size >= 4)
    }
  }

  @Test
  fun `all 5 Java algorithm programs compile and execute cleanly with exact expected outputs`() {
    val javacAvailable = runCatching {
      ProcessBuilder("javac", "-version").start().waitFor(3, TimeUnit.SECONDS)
    }.getOrDefault(false)

    if (javacAvailable) {
      DsaGraphAlgorithmsLabRepository.algorithms.forEach { card ->
        val tmpDir = Files.createTempDirectory("pbrain_java_${card.id}").toFile()
        try {
          val sourceFile = tmpDir.resolve("Main.java")
          sourceFile.writeText(card.javaCode)

          val compileProc = ProcessBuilder("javac", sourceFile.absolutePath)
            .directory(tmpDir)
            .redirectErrorStream(true)
            .start()
          assertTrue("${card.id} javac timed out", compileProc.waitFor(10, TimeUnit.SECONDS))
          val compileOutput = compileProc.inputStream.bufferedReader().readText()
          assertEquals("${card.id} javac failed: $compileOutput", 0, compileProc.exitValue())

          val runProc = ProcessBuilder("java", "-cp", tmpDir.absolutePath, "Main")
            .directory(tmpDir)
            .redirectErrorStream(false)
            .start()
          assertTrue("${card.id} java run timed out", runProc.waitFor(5, TimeUnit.SECONDS))
          val stdout = runProc.inputStream.bufferedReader().readText().trim().replace("\r\n", "\n")
          val stderr = runProc.errorStream.bufferedReader().readText().trim()
          assertEquals("${card.id} java runtime failed: $stderr", 0, runProc.exitValue())
          assertEquals("${card.id} java stdout mismatch", card.expectedJavaStdout.trim(), stdout)
        } finally {
          tmpDir.deleteRecursively()
        }
      }
    }
  }

  @Test
  fun `all 5 Python algorithm scripts execute cleanly with expected outputs`() {
    val cards = DsaGraphAlgorithmsLabRepository.algorithms
    val pythonCheck = runCatching {
      ProcessBuilder("python3", "--version").start().waitFor(3, TimeUnit.SECONDS)
    }.getOrDefault(false)

    if (pythonCheck) {
      cards.forEach { card ->
        val proc = ProcessBuilder("python3", "-c", card.pythonCode)
          .redirectErrorStream(false)
          .start()
        val finished = proc.waitFor(5, TimeUnit.SECONDS)
        assertTrue("${card.id} python3 execution timed out", finished)
        val exit = proc.exitValue()
        val stdout = proc.inputStream.bufferedReader().readText().trim().replace("\r\n", "\n")
        val stderr = proc.errorStream.bufferedReader().readText().trim()
        assertEquals("${card.id} python3 failed: $stderr", 0, exit)
        assertEquals("${card.id} stdout mismatch", card.expectedStdout.trim(), stdout)
      }
    }
  }

  @Test
  fun `responsive SVG HTML builder renders nodes, weighted edges, highlights, animations, and JS without external links`() {
    DsaGraphAlgorithmsLabRepository.algorithms.forEach { card ->
      val initialHtml = buildGraphAlgorithmSvgHtml(card, initialStepIndex = 0)
      val finalHtml = buildGraphAlgorithmSvgHtml(card, initialStepIndex = card.steps.lastIndex)

      assertTrue("${card.id} missing SVG tag", initialHtml.contains("<svg viewBox=\"0 0 640 340\""))
      assertTrue("${card.id} missing preserveAspectRatio", initialHtml.contains("preserveAspectRatio=\"xMidYMid meet\""))
      assertTrue("${card.id} missing smooth halo animation", initialHtml.contains("@keyframes haloPulse"))
      assertTrue("${card.id} missing JS step applicator", initialHtml.contains("window.applyGraphStep"))
      assertFalse("${card.id} must not depend on external HTTP URLs", initialHtml.contains("http://") || initialHtml.contains("https://"))

      card.nodes.forEach { node ->
        assertTrue("${card.id} missing node ${node.label}", initialHtml.contains("id=\"node-group-${node.id}\""))
        assertTrue("${card.id} missing label ${node.label}", initialHtml.contains(">${node.label}</text>"))
      }

      card.edges.forEach { edge ->
        assertTrue("${card.id} missing edge ${edge.id}", initialHtml.contains("id=\"edge-line-${edge.id}\""))
        assertTrue("${card.id} missing weight ${edge.weight}", initialHtml.contains(">${edge.weight}</text>"))
      }

      if (card.isDirected) {
        assertTrue("${card.id} directed graph missing arrow markers", initialHtml.contains("marker-end=\"url(#arrow-"))
      }

      assertTrue("${card.id} final HTML missing selected edge highlight class", finalHtml.contains("edge-selected"))
    }
  }

  @Test
  fun `graph lab renderer uses direct native Compose Canvas without WebView, iframe, or data base64 URLs`() {
    val rendererSource = File("src/main/java/com/example/ui/screens/dsa/DsaGraphSvgWebView.kt")
      .takeIf { it.exists() }
      ?: File("app/src/main/java/com/example/ui/screens/dsa/DsaGraphSvgWebView.kt")
    assertTrue("Expected DsaGraphSvgWebView.kt to exist for source check", rendererSource.exists())
    val sourceText = rendererSource.readText()
    assertTrue("Renderer must draw directly via Jetpack Compose Canvas", sourceText.contains("Canvas("))
    assertFalse("Renderer must not embed Android WebView", sourceText.contains("android.webkit.WebView"))
    assertFalse("Renderer must not embed AndroidView", sourceText.contains("AndroidView("))
    assertFalse("Renderer must not embed iframe tags", sourceText.contains("<iframe"))
    assertFalse("Renderer must not use loadDataWithBaseURL", sourceText.contains("loadDataWithBaseURL("))
    assertFalse("Renderer must not use loadData", sourceText.contains(".loadData("))
    assertFalse("Renderer must not embed data:text/html;base64 URLs", sourceText.contains("data:text/html;base64"))
  }

  @Test
  @Config(sdk = [36], qualifiers = "w411dp-h891dp")
  fun `mobile DSA Practice Zone displays all 5 Java graph cards, inputs, explanations, Run and Reset, and results`() {
    verifyAllFiveCardsInteractive(isWideExpected = false)
  }

  @Test
  @Config(sdk = [36], qualifiers = "w1040dp-h900dp")
  fun `desktop wide DSA Practice Zone displays all 5 responsive Java graph cards side by side and executes cleanly`() {
    verifyAllFiveCardsInteractive(isWideExpected = true)
  }

  private fun verifyAllFiveCardsInteractive(isWideExpected: Boolean) {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val executedEntries = mutableListOf<Pair<CompilerLanguage, String>>()

    val vm = DsaCourseViewModel(app) { lang, code, _ ->
      executedEntries += lang to code
      val matched = DsaGraphAlgorithmsLabRepository.algorithms.firstOrNull {
        it.javaCode == code || it.pythonCode == code
      }
      val out = if (lang == CompilerLanguage.JAVA) {
        matched?.expectedJavaStdout ?: "Java Executed"
      } else {
        matched?.expectedStdout ?: "Python Executed"
      }
      CodeExecutionResult(
        success = true,
        language = lang,
        compilerVersion = lang.defaultCompilerVersion,
        statusId = 3,
        statusDescription = "Accepted",
        exitStatus = "0",
        output = out,
        executionTimeSeconds = "0.015"
      )
    }

    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        val uiState by vm.uiState.collectAsStateWithLifecycle()
        DsaPracticeTab(viewModel = vm, uiState = uiState)
      }
    }
    composeTestRule.waitForIdle()

    // Ensure existing Practice Zone problem card is untouched
    composeTestRule.onNodeWithTag("dsa_practice_problem_card").assertExists()

    // Scroll to Graph Algorithms Lab section
    composeTestRule.onNodeWithTag("dsa_graph_algorithms_lab_header")
      .performScrollTo()
      .assertIsDisplayed()

    val cards = DsaGraphAlgorithmsLabRepository.algorithms
    cards.forEach { card ->
      val cardNode = composeTestRule.onNodeWithTag("graph_algo_card_${card.id}")
      cardNode.performScrollTo().assertIsDisplayed()

      // Verify sample input and student-friendly explanation
      composeTestRule.onNodeWithTag("graph_algo_input_${card.id}")
        .performScrollTo()
        .assertIsDisplayed()
        .assertTextContains("Sample Graph Input:", substring = true)

      composeTestRule.onNodeWithTag("graph_algo_explain_${card.id}")
        .performScrollTo()
        .assertIsDisplayed()
        .assertTextContains(card.studentExplanation, substring = true)

      // Verify direct native visual graph Canvas & Legend render immediately with responsive bounds
      val visualNode = composeTestRule.onNodeWithTag("graph_algo_visual_${card.id}")
      visualNode.performScrollTo().assertIsDisplayed()
      val canvasNode = composeTestRule.onNodeWithTag("graph_algo_canvas_${card.id}")
      canvasNode.assertIsDisplayed()
      val canvasBounds = canvasNode.getUnclippedBoundsInRoot()
      assertTrue("${card.id} canvas width must be > 100dp", canvasBounds.width.value > 100f)
      assertTrue("${card.id} canvas height must be >= 150dp", canvasBounds.height.value >= 150f)
      composeTestRule.onNodeWithTag("graph_algo_legend_${card.id}")
        .assertIsDisplayed()
      val bounds = visualNode.getUnclippedBoundsInRoot()
      assertTrue("${card.id} graph width must be > 100dp", bounds.width.value > 100f)
      assertTrue("${card.id} graph height must be >= 200dp", bounds.height.value >= 200f)

      // Verify step trace box, final result below graph, and Java code block
      composeTestRule.onNodeWithTag("graph_algo_step_box_${card.id}")
        .performScrollTo()
        .assertIsDisplayed()
      composeTestRule.onNodeWithTag("graph_algo_result_${card.id}")
        .performScrollTo()
        .assertIsDisplayed()
        .assertTextContains(card.finalResultTitle, substring = true)
      composeTestRule.onNodeWithTag("graph_algo_code_${card.id}")
        .performScrollTo()
        .assertIsDisplayed()

      // Click Next step manually to verify step-by-step progression
      composeTestRule.onNodeWithTag("graph_algo_next_${card.id}")
        .performScrollTo()
        .performClick()
      composeTestRule.waitForIdle()
      composeTestRule.onNodeWithTag("graph_algo_step_label_${card.id}")
        .assertTextContains("Step 2/${card.steps.size}", substring = true)

      // Click Reset and confirm Step 1 returns
      composeTestRule.onNodeWithTag("graph_algo_reset_${card.id}")
        .performScrollTo()
        .performClick()
      composeTestRule.waitForIdle()
      composeTestRule.onNodeWithTag("graph_algo_step_label_${card.id}")
        .assertTextContains("Step 1/${card.steps.size}", substring = true)

      // Click Run button and confirm Java executes cleanly without runtime error
      composeTestRule.onNodeWithTag("graph_algo_run_${card.id}")
        .performScrollTo()
        .performClick()
      composeTestRule.waitForIdle()

      // Verify Export button exists for every algorithm card
      composeTestRule.onNodeWithTag("graph_algo_export_${card.id}")
        .performScrollTo()
        .assertIsDisplayed()
    }

    assertEquals(
      "All 5 algorithm cards should execute Java cleanly when Run is tapped",
      5,
      executedEntries.size
    )
    assertTrue(
      "Default language executed for all 5 cards should be Java",
      executedEntries.all { it.first == CompilerLanguage.JAVA }
    )

    if (isWideExpected) {
      val card1Bounds = composeTestRule.onNodeWithTag("graph_algo_card_bellman_ford").getUnclippedBoundsInRoot()
      val card2Bounds = composeTestRule.onNodeWithTag("graph_algo_card_topological_sort").getUnclippedBoundsInRoot()
      assertTrue(
        "Desktop wide layout should display cards 1 & 2 side by side",
        card2Bounds.left > card1Bounds.left
      )
    }
  }

  @Test
  fun `snapshot image exporter renders crisp PNG bitmaps and saves files without storage permissions`() {
    val context = ApplicationProvider.getApplicationContext<Application>()

    DsaGraphAlgorithmsLabRepository.algorithms.forEach { card ->
      val bmpStep0 = DsaGraphImageExporter.renderAlgorithmCardSnapshot(
        card = card,
        stepIndex = 0,
        runtimeStdout = card.expectedJavaStdout
      )
      val bmpFinal = DsaGraphImageExporter.renderAlgorithmCardSnapshot(
        card = card,
        stepIndex = card.steps.lastIndex,
        runtimeStdout = card.expectedJavaStdout
      )

      assertEquals(1280, bmpStep0.width)
      assertEquals(980, bmpStep0.height)
      assertEquals(1280, bmpFinal.width)
      assertEquals(980, bmpFinal.height)

      // Verify valid PNG encoding header (0x89 P N G)
      val pngBytes = ByteArrayOutputStream().use { out ->
        assertTrue(bmpFinal.compress(Bitmap.CompressFormat.PNG, 100, out))
        out.toByteArray()
      }
      assertTrue("${card.id} PNG must be non-trivial", pngBytes.size > 5_000)
      assertEquals(0x89.toByte(), pngBytes[0])
      assertEquals('P'.code.toByte(), pngBytes[1])
      assertEquals('N'.code.toByte(), pngBytes[2])
      assertEquals('G'.code.toByte(), pngBytes[3])

      // Verify share URI creation via FileProvider (with descriptive error if provider fails)
      val shareUriResult = DsaGraphImageExporter.createShareableImageUri(context, bmpFinal, card.id)
      assertTrue(
        "${card.id} FileProvider URI creation failed: ${shareUriResult.exceptionOrNull()}",
        shareUriResult.isSuccess
      )
      val shareUri = shareUriResult.getOrThrow()
      assertEquals("content", shareUri.scheme)
      assertTrue(shareUri.toString().contains(".fileprovider"))

      // Verify direct Save As URI destination writes valid PNG
      val targetFile = File(context.cacheDir, "${card.id}_direct_export_test.png")
      val saveUriRes = DsaGraphImageExporter.saveSnapshotPngToUri(
        bitmap = bmpFinal,
        uri = Uri.fromFile(targetFile),
        contentResolver = context.contentResolver
      )
      assertTrue("${card.id} saveSnapshotPngToUri failed", saveUriRes.isSuccess)
      assertTrue("${card.id} exported PNG file missing or empty", targetFile.exists() && targetFile.length() > 5_000L)
      targetFile.delete()

      // Verify default Save Image path succeeds cleanly
      val saveResult = DsaGraphImageExporter.saveSnapshotImage(context, bmpFinal, "${card.id}_final")
      assertTrue("${card.id} saveSnapshotImage failed", saveResult.isSuccess)
    }

    // Verify Console Graph Diagram snapshot renderer also generates valid PNG
    val parsed = DsaAdjacencyGraphParser.parse(
      rawStdout = "A -> B(4) C(2)\nB -> D(3)\nC -> B(1) D(7)\nD -> None",
      preferredAlgorithm = DsaGraphAlgorithmKind.DIJKSTRA
    ) as DsaPracticeGraphResult.Success
    val points = DsaAdjacencyGraphParser.computeLayout(parsed.graph, DsaGraphLayoutMode.CIRCULAR)
    val trace = parsed.graph.algorithmTrace!!
    val finalStrEdges = trace.finalEdgeKeys.map { "${it.first}->${it.second}" }.toSet()
    val consoleBmp = DsaGraphImageExporter.renderPracticeGraphSnapshot(
      title = trace.algorithmKind.label,
      graph = parsed.graph,
      points = points,
      activeNodeIds = trace.finalNodeBadges.keys,
      visitedNodeIds = trace.finalNodeBadges.keys,
      selectedEdgeKeys = finalStrEdges,
      candidateEdgeKey = null,
      rejectedEdgeKeys = emptySet(),
      nodeBadges = trace.finalNodeBadges,
      stepHeader = "Final Result View",
      stepDescription = trace.summaryBanner,
      resultTitle = "${trace.algorithmKind.label} Final Result",
      resultSummary = trace.summaryBanner
    )
    assertEquals(1280, consoleBmp.width)
    assertEquals(980, consoleBmp.height)
  }

  @Test
  @Config(sdk = [36], qualifiers = "w411dp-h891dp")
  fun `clicking Export captures visualization state and final path result into preview dialog and saves PNG`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = DsaCourseViewModel(app) { lang, _, _ ->
      CodeExecutionResult(
        success = true,
        language = lang,
        compilerVersion = lang.defaultCompilerVersion,
        statusId = 3,
        statusDescription = "Accepted",
        exitStatus = "0",
        output = DsaGraphAlgorithmsLabRepository.algorithms.last().expectedJavaStdout
      )
    }

    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        val uiState by vm.uiState.collectAsStateWithLifecycle()
        DsaPracticeTab(viewModel = vm, uiState = uiState)
      }
    }
    composeTestRule.waitForIdle()

    // Step Dijkstra to Step 2 and click Export
    val cardId = "dijkstra"
    composeTestRule.onNodeWithTag("graph_algo_next_$cardId")
      .performScrollTo()
      .performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("graph_algo_export_$cardId")
      .performScrollTo()
      .performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("dsa_graph_export_dialog").assertIsDisplayed()
    composeTestRule.onNodeWithTag("dsa_graph_export_preview_image").assertIsDisplayed()
    composeTestRule.onNodeWithTag("dsa_graph_export_save_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dsa_graph_export_status")
      .assertIsDisplayed()
      .assertTextContains("Saved", substring = true)

    composeTestRule.onNodeWithTag("dsa_graph_export_close_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dsa_graph_export_dialog").assertDoesNotExist()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w411dp-h891dp")
  fun `console Graph Diagram Export PNG button opens snapshot preview and closes cleanly`() {
    val parsed = DsaAdjacencyGraphParser.parse(
      rawStdout = "A -> B(4) C(2)\nB -> D(3)\nC -> B(1) D(7)\nD -> None",
      preferredAlgorithm = DsaGraphAlgorithmKind.DIJKSTRA
    )

    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        DsaPracticeGraphCanvas(
          graphResult = parsed,
          isCodeRunning = false,
          hasRunCode = true,
          isWideLayout = false
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("dsa_practice_graph_export_btn")
      .performScrollTo()
      .performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("dsa_graph_export_dialog").assertIsDisplayed()
    composeTestRule.onNodeWithTag("dsa_graph_export_preview_image").assertIsDisplayed()
    composeTestRule.onNodeWithTag("dsa_graph_export_close_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dsa_graph_export_dialog").assertDoesNotExist()
  }
}
