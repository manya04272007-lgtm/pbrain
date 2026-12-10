package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.model.PbrainThemeMode
import com.example.ui.navigation.AppNavigation
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.LearningProgressViewModel
import com.example.ui.viewmodel.PbrainViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
    enableEdgeToEdge()
    setContent {
      val pbrainViewModel: PbrainViewModel = viewModel()
      val context = LocalContext.current
      LaunchedEffect(context) {
        pbrainViewModel.attachContext(context)
      }
      val uiState by pbrainViewModel.uiState.collectAsStateWithLifecycle()
      val systemDark = isSystemInDarkTheme()
      val isDarkTheme = when (uiState.themeMode) {
        PbrainThemeMode.DARK -> true
        PbrainThemeMode.LIGHT -> false
        PbrainThemeMode.SYSTEM -> systemDark
      }
      val view = LocalView.current
      if (!view.isInEditMode) {
        SideEffect {
          val window = (view.context as? Activity)?.window
          if (window != null) {
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !isDarkTheme
            controller.isAppearanceLightNavigationBars = !isDarkTheme
          }
        }
      }
      MyApplicationTheme(darkTheme = isDarkTheme) {
        PbrainApp(pbrainViewModel = pbrainViewModel)
      }
    }
  }
}

@Composable
fun PbrainApp(
  pbrainViewModel: PbrainViewModel = viewModel(),
  learningProgressViewModel: LearningProgressViewModel = viewModel(
    factory = LearningProgressViewModel.factory(LocalContext.current)
  )
) {
  val context = LocalContext.current
  LaunchedEffect(context) {
    pbrainViewModel.attachContext(context)
  }

  val uiState by pbrainViewModel.uiState.collectAsStateWithLifecycle()
  var showStartingScreen by rememberSaveable { mutableStateOf(true) }

  // Real active coding session practice timer (records 15s ticks while user uses the workspace)
  LaunchedEffect(showStartingScreen, uiState.profile.isLoggedIn) {
    if (!showStartingScreen && uiState.profile.isLoggedIn) {
      while (true) {
        delay(15_000L)
        pbrainViewModel.addPracticeTimeSeconds(15L)
      }
    }
  }

  BackHandler(enabled = !showStartingScreen && uiState.backStack.size > 1) {
    pbrainViewModel.navigateBack()
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    contentWindowInsets = WindowInsets(0, 0, 0, 0)
  ) { innerPadding ->
    Surface(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {
      AppNavigation(
        pbrainViewModel = pbrainViewModel,
        uiState = uiState,
        showStartingScreen = showStartingScreen,
        onStartingFinished = { showStartingScreen = false },
        learningProgressViewModel = learningProgressViewModel
      )
    }
  }
}
