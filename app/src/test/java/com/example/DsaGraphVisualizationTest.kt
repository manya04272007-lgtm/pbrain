package com.example

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.example.data.dsa.DsaAdjacencyGraphParser
import com.example.data.dsa.DsaGraphLayoutMode
import com.example.data.dsa.DsaPracticeGraphResult
import com.example.data.dsa.DsaRepository
import com.example.model.CompilerLanguage
import com.example.model.DsaPracticeCategory
import com.example.network.CodeExecutionResult
import com.example.ui.screens.dsa.DsaPracticeTab
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.DsaCourseViewModel
import com.example.ui.viewmodel.DsaOutputTab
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
class DsaGraphVisualizationTest {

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
  fun `parser handles undirected cycle A B C D in arrow format`() {
    val stdout = """
      A -> B C
      B -> A D
      C -> A D
      D -> B C
    """.trimIndent()

    val res = DsaAdjacencyGraphParser.parse(stdout)
    assertTrue(res is DsaPracticeGraphResult.Success)
    val graph = (res as DsaPracticeGraphResult.Success).graph
    assertEquals(listOf("A", "B", "C", "D"), graph.nodes.map { it.id })
    assertEquals(4, graph.edges.size)
    assertFalse(graph.isDirected)
    assertFalse(graph.isWeighted)
    assertTrue(graph.hasCycles)
    assertEquals(1, graph.componentCount)
  }

  @Test
  fun `parser handles directed graph with sink None and directed cycle`() {
    val stdout = """
      A -> B C
      B -> D
      C -> None
      D -> A
    """.trimIndent()

    val res = DsaAdjacencyGraphParser.parse(stdout)
    assertTrue(res is DsaPracticeGraphResult.Success)
    val graph = (res as DsaPracticeGraphResult.Success).graph
    assertTrue(graph.isDirected)
    assertTrue(graph.hasCycles)
    assertEquals(4, graph.nodes.size)
    assertEquals(4, graph.edges.size)
    val sink = graph.nodes.first { it.id == "C" }
    assertEquals(0, sink.outDegree)
    assertEquals(1, sink.inDegree)
  }

  @Test
  fun `parser handles weighted edges, self loops, chained arrows, and disconnected components`() {
    val weighted = DsaAdjacencyGraphParser.parse("A -> B(4) C(2)\nB -> D(5)\nC -> D(1)\nD -> None")
    assertTrue(weighted is DsaPracticeGraphResult.Success)
    val wGraph = (weighted as DsaPracticeGraphResult.Success).graph
    assertTrue(wGraph.isWeighted)
    assertEquals("4", wGraph.edges.first { it.from == "A" && it.to == "B" }.weight)

    val selfLoop = DsaAdjacencyGraphParser.parse("A -> A B\nB -> None")
    assertTrue(selfLoop is DsaPracticeGraphResult.Success)
    val sGraph = (selfLoop as DsaPracticeGraphResult.Success).graph
    assertTrue(sGraph.edges.any { it.isSelfLoop })
    assertTrue(sGraph.hasCycles)

    val disconnected = DsaAdjacencyGraphParser.parse("A -> B\nB -> A\nC -> D\nD -> C")
    assertTrue(disconnected is DsaPracticeGraphResult.Success)
    assertEquals(2, (disconnected as DsaPracticeGraphResult.Success).graph.componentCount)

    val chained = DsaAdjacencyGraphParser.parse("0 -> 1 -> 2 -> NULL")
    assertTrue(chained is DsaPracticeGraphResult.Success)
    assertEquals(listOf("0", "1", "2"), (chained as DsaPracticeGraphResult.Success).graph.nodes.map { it.id })
  }

  @Test
  fun `parser handles non-arrow output, oversized graphs, and malformed lines gracefully`() {
    assertTrue(DsaAdjacencyGraphParser.parse("") is DsaPracticeGraphResult.Empty)
    assertTrue(DsaAdjacencyGraphParser.parse("5\n12 22 25 34 64") is DsaPracticeGraphResult.Empty)

    val invalidArrows = DsaAdjacencyGraphParser.parse("-> B\n-> C")
    assertTrue(invalidArrows is DsaPracticeGraphResult.Error)

    val oversizedLines = (1..40).joinToString("\n") { idx -> "N$idx -> N${idx + 1}" }
    val oversized = DsaAdjacencyGraphParser.parse(oversizedLines)
    assertTrue(oversized is DsaPracticeGraphResult.Error)
  }

  @Test
  fun `all three layout modes compute valid normalized coordinates`() {
    val res = DsaAdjacencyGraphParser.parse("A -> B C\nB -> A D\nC -> A D\nD -> B C")
    val graph = (res as DsaPracticeGraphResult.Success).graph

    DsaGraphLayoutMode.entries.forEach { mode ->
      val points = DsaAdjacencyGraphParser.computeLayout(graph, mode)
      assertEquals(4, points.size)
      points.values.forEach { pt ->
        assertTrue("x out of bounds for $mode: ${pt.xFraction}", pt.xFraction in 0.05f..0.95f)
        assertTrue("y out of bounds for $mode: ${pt.yFraction}", pt.yFraction in 0.05f..0.95f)
      }
      assertEquals("Distinct coordinates expected in $mode", 4, points.values.toSet().size)
    }
  }

  @Test
  @Config(sdk = [36], qualifiers = "w411dp-h891dp")
  fun `practice zone Graph Diagram tab renders white interactive graph, controls, node tap, and error fallback`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    var nextStdout = "A -> B C\nB -> A D\nC -> A D\nD -> B C"

    val vm = DsaCourseViewModel(app) { lang, _, _ ->
      CodeExecutionResult(
        success = true,
        language = lang,
        compilerVersion = lang.defaultCompilerVersion,
        statusId = 3,
        statusDescription = "Accepted",
        exitStatus = "0",
        output = nextStdout,
        executionTimeSeconds = "0.014"
      )
    }

    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        val uiState by vm.uiState.collectAsStateWithLifecycle()
        DsaPracticeTab(viewModel = vm, uiState = uiState)
      }
    }
    composeTestRule.waitForIdle()

    // Select the new Graphs category and verify #30 Graph Adjacency List loads
    composeTestRule.onNodeWithTag("dsa_practice_cat_graphs").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(DsaPracticeCategory.GRAPHS, vm.uiState.value.selectedPracticeCategory)
    assertEquals("dsa_p30", vm.uiState.value.activeProblemId)

    // Run code -> Output tab keeps exact verbatim stdout
    vm.loadSolutionCode()
    composeTestRule.onNodeWithTag("dsa_practice_run_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(DsaOutputTab.OUTPUT, vm.uiState.value.activeOutputTab)
    composeTestRule.onNodeWithTag("dsa_practice_explanation_card").performScrollTo()
    composeTestRule.onNodeWithTag("dsa_practice_stdout_text").assertIsDisplayed().assertTextEquals(nextStdout)

    // Switch to Graph Diagram tab -> white interactive canvas & controls appear
    composeTestRule.onNodeWithTag("dsa_output_tab_graph_diagram").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(DsaOutputTab.GRAPH_DIAGRAM, vm.uiState.value.activeOutputTab)

    composeTestRule.onNodeWithTag("dsa_practice_graph_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("dsa_graph_counts_badge").assertTextEquals("4 Nodes • 4 Edges")
    composeTestRule.onNodeWithTag("dsa_graph_canvas").assertIsDisplayed()
    val canvasBounds = composeTestRule.onNodeWithTag("dsa_graph_canvas").getUnclippedBoundsInRoot()
    assertTrue(canvasBounds.width.value > 0f && canvasBounds.height.value > 0f)

    // Layout toggles & Zoom / Reset controls
    composeTestRule.onNodeWithTag("dsa_graph_layout_force").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("dsa_graph_layout_layered").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("dsa_graph_layout_circular").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("dsa_graph_zoom_in").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dsa_graph_zoom_label").assertTextEquals("125%")
    composeTestRule.onNodeWithTag("dsa_graph_zoom_out").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dsa_graph_zoom_label").assertTextEquals("100%")

    // Tap circular node A (top-left of 4-node circular layout at normalized ~0.288, 0.288)
    val aPt = DsaAdjacencyGraphParser.computeLayout(
      (vm.uiState.value.parsedGraphResult as DsaPracticeGraphResult.Success).graph,
      DsaGraphLayoutMode.CIRCULAR
    ).getValue("A")
    composeTestRule.onNodeWithTag("dsa_graph_canvas").performTouchInput {
      click(Offset(width * aPt.xFraction, height * aPt.yFraction))
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dsa_graph_node_inspector").assertTextContains("Node A", substring = true)

    // Reset clears selection and restores 100%
    composeTestRule.onNodeWithTag("dsa_graph_reset_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dsa_graph_node_inspector").assertTextContains("Tap any circular node", substring = true)

    // Rendering error fallback (oversized graph)
    nextStdout = (1..40).joinToString("\n") { i -> "V$i -> V${i + 1}" }
    composeTestRule.onNodeWithTag("dsa_practice_run_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dsa_output_tab_graph_diagram").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dsa_graph_error_card").performScrollTo().assertIsDisplayed()

    // Empty / non-graph stdout shows helpful white empty card
    nextStdout = "No edges"
    composeTestRule.onNodeWithTag("dsa_practice_run_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dsa_output_tab_graph_diagram").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dsa_graph_empty_card").performScrollTo().assertIsDisplayed()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w1040dp-h900dp")
  fun `graph diagram renders cleanly in wide desktop split view`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = DsaCourseViewModel(app) { lang, _, _ ->
      CodeExecutionResult(
        success = true,
        language = lang,
        statusId = 3,
        statusDescription = "Accepted",
        exitStatus = "0",
        output = "A -> B(4) C(2)\nB -> D(5)\nC -> D(1)\nD -> None"
      )
    }

    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        val uiState by vm.uiState.collectAsStateWithLifecycle()
        DsaPracticeTab(viewModel = vm, uiState = uiState)
      }
    }
    composeTestRule.waitForIdle()

    vm.selectPracticeCategory(DsaPracticeCategory.GRAPHS)
    vm.selectPracticeProblem("dsa_p32")
    vm.loadSolutionCode()
    vm.runPracticeCode()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("dsa_output_tab_graph_diagram").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dsa_practice_graph_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("dsa_graph_structure_badge").performScrollTo().assertTextContains("Weighted", substring = true)
    val bounds = composeTestRule.onNodeWithTag("dsa_graph_canvas").performScrollTo().getUnclippedBoundsInRoot()
    assertTrue(bounds.width.value > 200f && bounds.height.value > 200f)
  }

  @Test
  fun `graph algorithm engine computes accurate traces for Dijkstra, Kruskal, Prim, Topological Sort, and Bellman-Ford`() {
    // 1. Problem numbering 1..37 with zero gaps or overwrites
    val problems = DsaRepository.practiceProblems
    assertEquals(37, problems.size)
    assertEquals((1..37).toList(), problems.map { it.number })
    assertEquals((1..37).map { "dsa_p$it" }, problems.map { it.id })
    assertEquals(8, problems.count { it.category == DsaPracticeCategory.GRAPHS })

    // 2. Dijkstra
    val dijkstraOut = """
      A -> B(4) C(2)
      B -> D(5)
      C -> B(1) D(8)
      D -> None
      ALGORITHM: DIJKSTRA
      SOURCE: A
      DISTANCES: A=0 B=3 C=2 D=8
    """.trimIndent()
    val dijkstraGraph = (DsaAdjacencyGraphParser.parse(dijkstraOut) as DsaPracticeGraphResult.Success).graph
    val dTrace = dijkstraGraph.algorithmTrace!!
    assertEquals(com.example.data.dsa.DsaGraphAlgorithmKind.DIJKSTRA, dTrace.algorithmKind)
    assertEquals("d=3", dTrace.finalNodeBadges["B"])
    assertEquals("d=8", dTrace.finalNodeBadges["D"])
    assertTrue(dTrace.steps.size >= 4)

    // 3. Kruskal
    val kruskalOut = """
      A -> B(4) C(2)
      B -> A(4) C(1) D(5)
      C -> A(2) B(1) D(3)
      D -> B(5) C(3)
      ALGORITHM: KRUSKAL
      MST_EDGES: B-C A-C C-D
      MST_COST: 6
    """.trimIndent()
    val kruskalGraph = (DsaAdjacencyGraphParser.parse(kruskalOut) as DsaPracticeGraphResult.Success).graph
    val kTrace = kruskalGraph.algorithmTrace!!
    assertEquals(com.example.data.dsa.DsaGraphAlgorithmKind.KRUSKAL, kTrace.algorithmKind)
    assertEquals(3, kTrace.finalEdgeKeys.size)
    assertTrue(kTrace.steps.any { it.title.startsWith("Skip") })

    // 4. Prim
    val primOut = """
      A -> B(4) C(2)
      B -> A(4) C(1) D(5)
      C -> A(2) B(1) D(3)
      D -> B(5) C(3)
      ALGORITHM: PRIM
      SOURCE: A
      MST_EDGES: A-C C-B C-D
      MST_COST: 6
    """.trimIndent()
    val primGraph = (DsaAdjacencyGraphParser.parse(primOut) as DsaPracticeGraphResult.Success).graph
    val pTrace = primGraph.algorithmTrace!!
    assertEquals(com.example.data.dsa.DsaGraphAlgorithmKind.PRIM, pTrace.algorithmKind)
    assertEquals(3, pTrace.finalEdgeKeys.size)

    // 5. Topological Sort
    val topoOut = """
      A -> B C
      B -> D
      C -> D
      D -> None
      ALGORITHM: TOPOLOGICAL_SORT
      ORDER: A B C D
    """.trimIndent()
    val topoGraph = (DsaAdjacencyGraphParser.parse(topoOut) as DsaPracticeGraphResult.Success).graph
    val tTrace = topoGraph.algorithmTrace!!
    assertEquals(com.example.data.dsa.DsaGraphAlgorithmKind.TOPOLOGICAL_SORT, tTrace.algorithmKind)
    assertEquals("#1", tTrace.finalNodeBadges["A"])
    assertEquals("#4", tTrace.finalNodeBadges["D"])

    // 6. Bellman-Ford with negative weight edge
    val bfOut = """
      A -> B(4) C(5)
      B -> C(-2) D(6)
      C -> D(3)
      D -> None
      ALGORITHM: BELLMAN_FORD
      SOURCE: A
      DISTANCES: A=0 B=4 C=2 D=5
    """.trimIndent()
    val bfGraph = (DsaAdjacencyGraphParser.parse(bfOut) as DsaPracticeGraphResult.Success).graph
    val bTrace = bfGraph.algorithmTrace!!
    assertEquals(com.example.data.dsa.DsaGraphAlgorithmKind.BELLMAN_FORD, bTrace.algorithmKind)
    assertEquals("d=2", bTrace.finalNodeBadges["C"])
    assertEquals("d=5", bTrace.finalNodeBadges["D"])
  }

  @Test
  @Config(sdk = [36], qualifiers = "w411dp-h891dp")
  fun `graph diagram step trace controls advance steps and toggle final result for Kruskal problem 34`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val kruskalStdout = """
      A -> B(4) C(2)
      B -> A(4) C(1) D(5)
      C -> A(2) B(1) D(3)
      D -> B(5) C(3)
      ALGORITHM: KRUSKAL
      MST_EDGES: B-C A-C C-D
      MST_COST: 6
    """.trimIndent()

    val vm = DsaCourseViewModel(app) { lang, _, _ ->
      CodeExecutionResult(
        success = true,
        language = lang,
        compilerVersion = lang.defaultCompilerVersion,
        statusId = 3,
        statusDescription = "Accepted",
        exitStatus = "0",
        output = kruskalStdout,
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

    vm.selectPracticeCategory(DsaPracticeCategory.GRAPHS)
    vm.selectPracticeProblem("dsa_p34")
    vm.loadSolutionCode()
    vm.runPracticeCode()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("dsa_practice_explanation_card").performScrollTo()
    composeTestRule.onNodeWithTag("dsa_output_tab_graph_diagram").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dsa_practice_graph_card").performScrollTo().assertIsDisplayed()

    composeTestRule.onNodeWithTag("dsa_graph_trace_bar").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("dsa_graph_trace_step_label").assertTextContains("Step 1/", substring = true)

    composeTestRule.onNodeWithTag("dsa_graph_trace_next").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dsa_graph_trace_step_label").assertTextContains("Step 2/", substring = true)

    composeTestRule.onNodeWithTag("dsa_graph_trace_mode_toggle").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dsa_graph_trace_step_label").assertTextEquals("Final Result")

    composeTestRule.onNodeWithTag("dsa_graph_trace_reset").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dsa_graph_trace_step_label").assertTextContains("Step 1/", substring = true)
  }
}
