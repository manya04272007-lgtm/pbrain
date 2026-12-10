package com.example.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.CompilerLanguage
import com.example.ui.viewmodel.Judge0PlaygroundViewModel

@Composable
fun CodePlaygroundScreen(
  initialLanguage: CompilerLanguage = CompilerLanguage.PYTHON,
  onNavigateBack: () -> Unit,
  playgroundViewModel: Judge0PlaygroundViewModel = viewModel(),
  onAskAiWithSearch: ((String) -> Unit)? = null,
  onOpenVoiceTranscribe: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  Judge0CodeRunnerScreen(
    initialLanguage = initialLanguage,
    onNavigateBack = onNavigateBack,
    playgroundViewModel = playgroundViewModel,
    onAskAiWithSearch = onAskAiWithSearch,
    onOpenVoiceTranscribe = onOpenVoiceTranscribe,
    modifier = modifier
  )
}
