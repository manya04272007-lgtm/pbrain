package com.example

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.dsa.DsaGraphAlgorithmsLabRepository
import com.example.data.dsa.DsaLessonEnrichmentRepository
import com.example.data.dsa.DsaRepository
import com.example.model.CompilerLanguage
import com.example.model.DsaTopicId
import com.example.ui.screens.dsa.DsaTopicDetailPage
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.DsaCourseViewModel
import com.example.ui.viewmodel.DsaUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DsaEnrichmentIntegrityTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun allExistingTopicsPracticeAndGraphLabsPreserved() {
    assertEquals("Expected all 15 DSA topics preserved", 15, DsaRepository.topics.size)
    assertEquals("Expected all 37 DSA practice problems preserved", 37, DsaRepository.practiceProblems.size)
    assertEquals("Expected all 5 Graph Visual Labs preserved", 5, DsaGraphAlgorithmsLabRepository.algorithms.size)
  }

  @Test
  fun all15LessonsHaveCompleteEnrichmentsAndFourLanguageLineExplanations() {
    val requiredLanguages = listOf(
      CompilerLanguage.C,
      CompilerLanguage.CPP,
      CompilerLanguage.JAVA,
      CompilerLanguage.PYTHON
    )

    DsaTopicId.entries.forEach { topicId ->
      val enrichment = DsaLessonEnrichmentRepository.forTopic(topicId)
      assertNotNull("Missing enrichment for $topicId", enrichment)
      enrichment!!

      assertTrue("Missing objectives for $topicId", enrichment.learningObjectives.isNotEmpty())
      assertTrue("Missing detailed explanation for $topicId", enrichment.detailedExplanation.isNotBlank())
      assertTrue("Missing why/when section for $topicId", enrichment.whyAndWhenToUse.isNotBlank())
      assertTrue("Missing terminology for $topicId", enrichment.terminology.isNotEmpty())
      assertTrue("Missing step-by-step working for $topicId", enrichment.stepByStepWorking.isNotEmpty())
      assertTrue("Missing ASCII diagram for $topicId", enrichment.visualDiagramAscii.isNotBlank())
      assertTrue("Missing visual flow caption for $topicId", enrichment.visualFlowCaption.isNotBlank())
      assertTrue("Missing dry run title for $topicId", enrichment.dryRunTitle.isNotBlank())
      assertTrue("Missing dry run rows for $topicId", enrichment.dryRunRows.isNotEmpty())
      assertTrue("Missing complexity table rows for $topicId", enrichment.complexityRows.isNotEmpty())
      assertTrue("Missing common mistakes for $topicId", enrichment.commonMistakes.isNotEmpty())
      assertTrue("Missing interview Q&As for $topicId", enrichment.interviewQas.isNotEmpty())
      assertTrue("Missing practice exercises for $topicId", enrichment.practiceExercises.isNotEmpty())
      assertTrue("Missing key points for $topicId", enrichment.keyPoints.isNotEmpty())
      assertTrue("Missing lesson summary for $topicId", enrichment.lessonSummary.isNotBlank())

      requiredLanguages.forEach { lang ->
        val lines = enrichment.lineByLineExplanations[lang]
        assertNotNull("Missing $lang line-by-line explanation for $topicId", lines)
        assertTrue("Empty $lang line-by-line explanation for $topicId", !lines.isNullOrEmpty())
      }
    }
  }

  @Test
  fun topicDetailPageRendersOriginalAndEnrichedSections() {
    val treesTopic = DsaRepository.topicById(DsaTopicId.TREES)
    val vm = DsaCourseViewModel(ApplicationProvider.getApplicationContext<Application>())
    vm.openTopic(DsaTopicId.TREES)

    composeTestRule.setContent {
      MyApplicationTheme {
        DsaTopicDetailPage(
          topic = treesTopic,
          uiState = DsaUiState(selectedTopicId = DsaTopicId.TREES, selectedExampleLanguage = CompilerLanguage.PYTHON),
          viewModel = vm,
          onBackToHome = {}
        )
      }
    }

    val requiredTags = listOf(
      "dsa_section_objectives",
      "dsa_section_introduction",
      "dsa_section_detailed_explanation",
      "dsa_section_terminology",
      "dsa_section_step_working",
      "dsa_section_visual_diagram",
      "dsa_section_visual_demonstration",
      "dsa_section_complexity_table",
      "dsa_section_programming_examples",
      "dsa_section_line_by_line",
      "dsa_section_dry_run",
      "dsa_section_common_mistakes",
      "dsa_section_interview_qas",
      "dsa_section_practice_exercises",
      "dsa_section_summary",
      "dsa_detail_practice_cta"
    )

    requiredTags.forEach { tag ->
      composeTestRule.onNodeWithTag(tag).performScrollTo().assertIsDisplayed()
    }
  }
}
