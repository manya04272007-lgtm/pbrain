package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.InterviewPrepTab
import com.example.ui.screens.interview.AiMockAndVoiceSection
import com.example.ui.screens.interview.AptitudeQuestionPracticeCard
import com.example.ui.screens.interview.CodingInterviewSection
import com.example.ui.screens.interview.InterviewPrepHeaderBanner
import com.example.ui.screens.interview.InterviewProgressAndHistorySection
import com.example.ui.screens.interview.InterviewStructuredQuestionCard
import com.example.ui.screens.interview.InterviewTabRow
import com.example.ui.screens.interview.InterviewTopicAndDifficultyFilters
import com.example.ui.viewmodel.InterviewPrepViewModel
import com.example.ui.viewmodel.PbrainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InterviewPrepScreen(
  viewModel: PbrainViewModel,
  initialTab: InterviewPrepTab = InterviewPrepTab.TECHNICAL,
  modifier: Modifier = Modifier,
  interviewViewModel: InterviewPrepViewModel = viewModel(
    factory = InterviewPrepViewModel.provideFactory(LocalContext.current)
  )
) {
  val uiState by interviewViewModel.uiState.collectAsStateWithLifecycle()

  LaunchedEffect(initialTab) {
    interviewViewModel.selectTab(initialTab)
  }

  val totalItemsCount = remember(interviewViewModel) {
    interviewViewModel.technicalQuestions.size +
      interviewViewModel.hrQuestions.size +
      interviewViewModel.aptitudeQuestions.size +
      interviewViewModel.codingChallenges.size
  }

  val topicsForTab = interviewViewModel.availableTopicsForActiveTab()
  val textQuestions = when (uiState.activeTab) {
    InterviewPrepTab.TECHNICAL, InterviewPrepTab.HR ->
      interviewViewModel.filteredTextQuestions(uiState.activeTab)
    else -> emptyList()
  }
  val aptitudeQuestions = if (uiState.activeTab == InterviewPrepTab.APTITUDE) {
    interviewViewModel.filteredAptitudeQuestions()
  } else emptyList()
  val codingChallenges = if (uiState.activeTab == InterviewPrepTab.CODING) {
    interviewViewModel.filteredCodingChallenges()
  } else emptyList()

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = Color.White,
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = "Campus Interview Preparation",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
          )
        },
        navigationIcon = {
          IconButton(
            onClick = { viewModel.navigateBack() },
            modifier = Modifier.testTag("interview_back_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
              tint = Color(0xFF0F172A)
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = Color.White
        )
      )
    }
  ) { paddingValues ->
    val listState = rememberLazyListState()
    LazyColumn(
      state = listState,
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .testTag("interview_prep_screen_list"),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      item {
        InterviewPrepHeaderBanner(
          progress = uiState.progress,
          totalItemsCount = totalItemsCount
        )
      }

      item {
        InterviewTabRow(
          activeTab = uiState.activeTab,
          onSelectTab = { interviewViewModel.selectTab(it) }
        )
      }

      if (uiState.activeTab in listOf(
          InterviewPrepTab.TECHNICAL,
          InterviewPrepTab.HR,
          InterviewPrepTab.APTITUDE,
          InterviewPrepTab.CODING
        )
      ) {
        item {
          InterviewTopicAndDifficultyFilters(
            selectedDifficulty = uiState.selectedDifficulty,
            selectedTopic = uiState.selectedTopic,
            topics = topicsForTab,
            onSelectDifficulty = { interviewViewModel.selectDifficulty(it) },
            onSelectTopic = { interviewViewModel.selectTopic(it) }
          )
        }
      }

      when (uiState.activeTab) {
        InterviewPrepTab.TECHNICAL, InterviewPrepTab.HR -> {
          items(textQuestions, key = { it.id }) { question ->
            InterviewStructuredQuestionCard(
              question = question,
              draftAnswer = uiState.draftAnswers[question.id].orEmpty(),
              evaluation = uiState.evaluationsByQuestionId[question.id],
              isEvaluating = uiState.evaluatingQuestionIds.contains(question.id),
              isModelAnswerRevealed = uiState.revealedModelAnswerIds.contains(question.id),
              isRecordingThisQuestion = uiState.isVoiceRecording && uiState.voiceRecordingTargetQuestionId == question.id,
              isTranscribing = uiState.isVoiceTranscribing && uiState.voiceRecordingTargetQuestionId == question.id,
              onDraftChange = { interviewViewModel.onDraftAnswerChanged(question.id, it) },
              onEvaluateLocal = { interviewViewModel.evaluatePracticeAnswer(question, useAiFeedback = false) },
              onEvaluateWithAi = { interviewViewModel.evaluatePracticeAnswer(question, useAiFeedback = true) },
              onToggleRevealAnswer = { interviewViewModel.toggleRevealModelAnswer(question.id) },
              onStartVoice = { interviewViewModel.startVoiceRecording(question.id) },
              onStopVoice = { interviewViewModel.stopVoiceRecordingAndTranscribe() }
            )
          }
        }

        InterviewPrepTab.APTITUDE -> {
          items(aptitudeQuestions, key = { it.id }) { question ->
            AptitudeQuestionPracticeCard(
              question = question,
              selectedIndex = uiState.aptitudeSelectedOptions[question.id],
              isSubmitted = uiState.aptitudeSubmittedIds.contains(question.id),
              onSelectOption = { interviewViewModel.selectAptitudeOption(question.id, it) },
              onSubmit = { interviewViewModel.submitAptitudeAnswer(question) },
              onRetry = { interviewViewModel.retryAptitudeQuestion(question.id) }
            )
          }
        }

        InterviewPrepTab.CODING -> {
          item {
            CodingInterviewSection(
              challenges = codingChallenges,
              uiState = uiState,
              viewModel = interviewViewModel
            )
          }
        }

        InterviewPrepTab.AI_MOCK -> {
          item {
            AiMockAndVoiceSection(
              uiState = uiState,
              viewModel = interviewViewModel
            )
          }
        }

        InterviewPrepTab.PROGRESS -> {
          item {
            InterviewProgressAndHistorySection(
              uiState = uiState,
              onResetProgress = { interviewViewModel.resetInterviewProgress() }
            )
          }
        }
      }

      item {
        Spacer(modifier = Modifier.height(20.dp))
      }
    }
  }
}
