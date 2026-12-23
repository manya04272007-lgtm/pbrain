package com.example.ui.navigation

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ai.AiStudioTab
import com.example.model.CompilerLanguage
import com.example.model.Screen
import com.example.ui.screens.AiCourseHubScreen
import com.example.ui.screens.AiStudioScreen
import com.example.ui.screens.CCourseHubScreen
import com.example.ui.screens.CareerRoadmapScreen
import com.example.ui.screens.CodePlaygroundScreen
import com.example.ui.screens.CodingPracticeScreen
import com.example.ui.screens.CppCourseHubScreen
import com.example.ui.screens.DataScienceCourseHubScreen
import com.example.ui.screens.DetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HtmlCssCourseHubScreen
import com.example.ui.screens.InterviewPrepScreen
import com.example.ui.screens.JavaCourseHubScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.LinuxCourseHubScreen
import com.example.ui.screens.LinuxTerminalSimulatorScreen
import com.example.ui.screens.MLCourseHubScreen
import com.example.ui.screens.MindFreshScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.PythonCourseHubScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.RCourseHubScreen
import com.example.ui.screens.StartingScreen
import com.example.ui.screens.StorageBackupScreen
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.MasteryProgressTracker
import com.example.data.PbrainActivityTracker
import com.example.data.progressdb.ProgressTargetType
import com.example.ui.screens.TechnicalMcqBankScreen
import com.example.ui.screens.cybersecurity.CyberSecurityCourseHubScreen
import com.example.ui.screens.dsa.DsaCourseHubScreen
import com.example.ui.screens.quizzone.QuizZoneScreen
import com.example.ui.viewmodel.LearningProgressUiState
import com.example.ui.viewmodel.LearningProgressViewModel
import com.example.ui.viewmodel.PbrainUiState
import com.example.ui.viewmodel.PbrainViewModel
import kotlin.math.roundToInt

object AppRoutes {
  const val MAIN = "pbrain_main"
  const val ARG_PATH_ID = "pathId"
  const val ARG_LANGUAGE_ID = "languageId"

  const val ROADMAP_PATTERN = "learning_roadmap?$ARG_PATH_ID={$ARG_PATH_ID}"
  const val CODE_EXECUTION_PATTERN = "code_execution?$ARG_LANGUAGE_ID={$ARG_LANGUAGE_ID}"

  fun roadmap(pathId: String? = null): String {
    return if (pathId.isNullOrBlank()) {
      "learning_roadmap"
    } else {
      "learning_roadmap?$ARG_PATH_ID=$pathId"
    }
  }

  fun codeExecution(language: CompilerLanguage = CompilerLanguage.PYTHON): String {
    return "code_execution?$ARG_LANGUAGE_ID=${language.id}"
  }
}

@Composable
fun AppNavigation(
  pbrainViewModel: PbrainViewModel,
  uiState: PbrainUiState,
  showStartingScreen: Boolean,
  onStartingFinished: () -> Unit,
  modifier: Modifier = Modifier,
  navController: NavHostController = rememberNavController(),
  startDestination: String = AppRoutes.MAIN,
  learningProgressViewModel: LearningProgressViewModel? = null
) {
  val progressUiState: LearningProgressUiState? = if (learningProgressViewModel != null) {
    learningProgressViewModel.uiState.collectAsStateWithLifecycle().value
  } else {
    null
  }
  val effectiveRoadmapCompletedIds = if (progressUiState != null && !progressUiState.isLoading) {
    progressUiState.completedRoadmapMilestoneIds
  } else {
    uiState.completedRoadmapMilestoneIds
  }
  val effectiveCourseCompletedIds = if (progressUiState != null && !progressUiState.isLoading) {
    progressUiState.completedCourseIds
  } else {
    uiState.completedTopicIds
  }
  // Synchronize PbrainViewModel screen state changes (e.g., from Home cards or Deep links)
  // onto the Navigation Compose NavHostController for smooth transitions between
  // the Roadmap screen, Code Execution screen, and the primary Pbrain workspace.
  LaunchedEffect(showStartingScreen, uiState.currentScreen) {
    if (showStartingScreen) return@LaunchedEffect

    val currentRoute = navController.currentBackStackEntry?.destination?.route
    when (val screen = uiState.currentScreen) {
      is Screen.LearningRoadmap -> {
        if (currentRoute != AppRoutes.ROADMAP_PATTERN) {
          val poppedToExisting = navController.popBackStack(AppRoutes.ROADMAP_PATTERN, inclusive = false)
          if (!poppedToExisting) {
            navController.navigate(AppRoutes.roadmap(screen.initialPathId)) {
              launchSingleTop = true
            }
          }
        }
      }

      is Screen.CodePlayground -> {
        if (currentRoute != AppRoutes.CODE_EXECUTION_PATTERN) {
          navController.navigate(AppRoutes.codeExecution(screen.initialLanguage)) {
            launchSingleTop = true
          }
        }
      }

      else -> {
        if (startDestination == AppRoutes.MAIN && currentRoute != null && currentRoute != AppRoutes.MAIN) {
          navController.popBackStack(AppRoutes.MAIN, inclusive = false)
        }
      }
    }
  }

  NavHost(
    navController = navController,
    startDestination = startDestination,
    enterTransition = {
      slideInHorizontally(initialOffsetX = { it / 3 }, animationSpec = tween(260)) + fadeIn(tween(220))
    },
    exitTransition = {
      slideOutHorizontally(targetOffsetX = { -it / 4 }, animationSpec = tween(240)) + fadeOut(tween(180))
    },
    popEnterTransition = {
      slideInHorizontally(initialOffsetX = { -it / 4 }, animationSpec = tween(260)) + fadeIn(tween(220))
    },
    popExitTransition = {
      slideOutHorizontally(targetOffsetX = { it / 3 }, animationSpec = tween(240)) + fadeOut(tween(180))
    },
    modifier = modifier.fillMaxSize()
  ) {
    composable(route = AppRoutes.MAIN) {
      Crossfade(
        targetState = showStartingScreen,
        label = "starting_crossfade"
      ) { isStarting ->
        if (isStarting) {
          StartingScreen(
            onFinished = onStartingFinished
          )
        } else {
          PbrainMainScreenHost(
            pbrainViewModel = pbrainViewModel,
            uiState = uiState,
            progressUiState = progressUiState,
            completedCourseIds = effectiveCourseCompletedIds,
            learningProgressViewModel = learningProgressViewModel
          )
        }
      }
    }

    composable(
      route = AppRoutes.ROADMAP_PATTERN,
      arguments = listOf(
        navArgument(AppRoutes.ARG_PATH_ID) {
          type = NavType.StringType
          nullable = true
          defaultValue = null
        }
      )
    ) { backStackEntry ->
      val pathArg = backStackEntry.arguments?.getString(AppRoutes.ARG_PATH_ID)
      CareerRoadmapScreen(
        initialPathId = pathArg,
        completedMilestoneIds = effectiveRoadmapCompletedIds,
        pathProgressMap = progressUiState?.pathProgressList?.associateBy { it.pathId }.orEmpty(),
        onToggleMilestoneCompleted = { milestoneId ->
          learningProgressViewModel?.toggleRoadmapMilestoneCompleted(milestoneId)
          pbrainViewModel.toggleRoadmapMilestoneCompleted(milestoneId)
        },
        onOpenCodeExecution = { language ->
          pbrainViewModel.navigateTo(Screen.CodePlayground(initialLanguage = language))
          navController.navigate(AppRoutes.codeExecution(language)) {
            launchSingleTop = true
          }
        },
        onOpenTopicCourse = { topicId ->
          val topic = pbrainViewModel.allTopics.firstOrNull { it.id == topicId }
          if (topic != null) {
            pbrainViewModel.openTopic(topic)
            navController.popBackStack(AppRoutes.MAIN, inclusive = false)
          }
        },
        onSearchLatestDocs = { query ->
          pbrainViewModel.navigateTo(
            Screen.AiStudio(
              initialTab = AiStudioTab.CHAT_AND_SEARCH,
              initialSearchGrounding = true,
              initialPrompt = query,
              autoSendInitialPrompt = true
            )
          )
          navController.popBackStack(AppRoutes.MAIN, inclusive = false)
        },
        onNavigateBack = {
          if (!pbrainViewModel.navigateBack()) {
            navController.popBackStack()
          }
        }
      )
    }

    composable(
      route = AppRoutes.CODE_EXECUTION_PATTERN,
      arguments = listOf(
        navArgument(AppRoutes.ARG_LANGUAGE_ID) {
          type = NavType.StringType
          defaultValue = CompilerLanguage.PYTHON.id
        }
      )
    ) { backStackEntry ->
      val langId = backStackEntry.arguments?.getString(AppRoutes.ARG_LANGUAGE_ID)
      val initialLanguage = CompilerLanguage.fromId(langId) ?: CompilerLanguage.PYTHON
      CodePlaygroundScreen(
        initialLanguage = initialLanguage,
        onNavigateBack = {
          val handledByViewModel = pbrainViewModel.navigateBack()
          if (!handledByViewModel || startDestination != AppRoutes.MAIN) {
            navController.popBackStack()
          }
        },
        onAskAiWithSearch = { prompt ->
          pbrainViewModel.navigateTo(
            Screen.AiStudio(
              initialTab = AiStudioTab.CHAT_AND_SEARCH,
              initialSearchGrounding = true,
              initialPrompt = prompt,
              autoSendInitialPrompt = true
            )
          )
          navController.popBackStack(AppRoutes.MAIN, inclusive = false)
        },
        onOpenVoiceTranscribe = {
          pbrainViewModel.navigateTo(
            Screen.AiStudio(initialTab = AiStudioTab.TRANSCRIBE)
          )
          navController.popBackStack(AppRoutes.MAIN, inclusive = false)
        }
      )
    }
  }
}

@Composable
private fun PbrainMainScreenHost(
  pbrainViewModel: PbrainViewModel,
  uiState: PbrainUiState,
  progressUiState: LearningProgressUiState?,
  completedCourseIds: Set<String>,
  learningProgressViewModel: LearningProgressViewModel?
) {
  Crossfade(
    targetState = uiState.currentScreen,
    label = "screen_crossfade"
  ) { screen ->
    when (screen) {
      is Screen.Home -> {
        HomeScreen(
          viewModel = pbrainViewModel,
          uiState = uiState
        )
      }
      is Screen.Learn -> {
        LearnScreen(
          viewModel = pbrainViewModel,
          uiState = uiState
        )
      }
      is Screen.CCourse -> {
        CCourseHubScreen(
          initialTab = screen.initialTab,
          initialLessonId = screen.initialLessonId,
          onNavigateBack = { pbrainViewModel.navigateBack() }
        )
      }
      is Screen.CppCourse -> {
        CppCourseHubScreen(
          initialTab = screen.initialTab,
          initialLessonId = screen.initialLessonId,
          onNavigateBack = { pbrainViewModel.navigateBack() }
        )
      }
      is Screen.PythonCourse -> {
        PythonCourseHubScreen(
          initialTab = screen.initialTab,
          initialLessonId = screen.initialLessonId,
          onNavigateBack = { pbrainViewModel.navigateBack() }
        )
      }
      is Screen.JavaCourse -> {
        JavaCourseHubScreen(
          initialTab = screen.initialTab,
          initialLessonId = screen.initialLessonId,
          onNavigateBack = { pbrainViewModel.navigateBack() }
        )
      }
      is Screen.HtmlCssCourse -> {
        HtmlCssCourseHubScreen(
          initialTab = screen.initialTab,
          initialLessonId = screen.initialLessonId,
          onNavigateBack = { pbrainViewModel.navigateBack() }
        )
      }
      is Screen.RCourse -> {
        RCourseHubScreen(
          initialTab = screen.initialTab,
          initialLessonId = screen.initialLessonId,
          onNavigateBack = { pbrainViewModel.navigateBack() }
        )
      }
      is Screen.DataScienceCourse -> {
        DataScienceCourseHubScreen(
          initialTab = screen.initialTab,
          initialLessonId = screen.initialLessonId,
          onNavigateBack = { pbrainViewModel.navigateBack() }
        )
      }
      is Screen.MachineLearningCourse -> {
        MLCourseHubScreen(
          initialTab = screen.initialTab,
          initialLessonId = screen.initialLessonId,
          initialProjectId = screen.initialProjectId,
          onNavigateBack = { pbrainViewModel.navigateBack() }
        )
      }
      is Screen.AiCourse -> {
        AiCourseHubScreen(
          initialTab = screen.initialTab,
          initialLessonId = screen.initialLessonId,
          initialProjectId = screen.initialProjectId,
          onNavigateBack = { pbrainViewModel.navigateBack() }
        )
      }
      is Screen.LinuxCourse -> {
        LinuxCourseHubScreen(
          initialTab = screen.initialTab,
          initialLessonId = screen.initialLessonId,
          initialProjectId = screen.initialProjectId,
          onNavigateBack = { pbrainViewModel.navigateBack() },
          onOpenCliSimulator = { pbrainViewModel.navigateTo(Screen.LinuxTerminal) }
        )
      }
      is Screen.CyberSecurityCourse -> {
        CyberSecurityCourseHubScreen(
          initialTab = screen.initialTab,
          onNavigateBack = { pbrainViewModel.navigateBack() }
        )
      }
      is Screen.DsaCourse -> {
        DsaCourseHubScreen(
          initialTab = screen.initialTab,
          initialTopicId = screen.initialTopicId,
          initialPracticeId = screen.initialPracticeId,
          onNavigateBack = { pbrainViewModel.navigateBack() }
        )
      }
      is Screen.TopicDetail -> {
        DetailScreen(
          topic = screen.topic,
          viewModel = pbrainViewModel,
          isCompleted = completedCourseIds.contains(screen.topic.id),
          isBookmarked = uiState.bookmarkedTopicIds.contains(screen.topic.id),
          onToggleCompletedCallback = {
            learningProgressViewModel?.toggleCourseCompleted(screen.topic.id)
            pbrainViewModel.toggleTopicCompleted(screen.topic.id)
          }
        )
      }
      is Screen.CodingPractice -> {
        CodingPracticeScreen(
          viewModel = pbrainViewModel,
          uiState = uiState
        )
      }
      is Screen.BugHunter -> {
        val pendingId = remember { pbrainViewModel.consumePendingBugHunterChallengeId() }
        com.example.ui.screens.practice.BugHunterScreen(
          onNavigateBack = { pbrainViewModel.navigateBack() },
          onNavigateBottomBar = { pbrainViewModel.navigateFromBottomBar(it) },
          initialChallengeId = pendingId
        )
      }
      is Screen.OutputMaster -> {
        val pendingId = remember { pbrainViewModel.consumePendingOutputMasterChallengeId() }
        com.example.ui.screens.practice.OutputMasterScreen(
          onNavigateBack = { pbrainViewModel.navigateBack() },
          onNavigateBottomBar = { pbrainViewModel.navigateFromBottomBar(it) },
          initialChallengeId = pendingId
        )
      }
      is Screen.Quiz -> {
        QuizScreen(
          viewModel = pbrainViewModel,
          uiState = uiState,
          onRecordQuizAttempt = { mode, correct, total ->
            learningProgressViewModel?.recordQuizAttempt(
              targetType = ProgressTargetType.GENERAL_QUIZ,
              targetId = mode.name,
              title = mode.label,
              correctAnswers = correct,
              totalQuestions = total
            )
            val pct = ((correct.toFloat() / total.coerceAtLeast(1).toFloat()) * 100f)
              .roundToInt()
              .coerceIn(0, 100)
            MasteryProgressTracker.recordQuizScore(
              quizId = mode.name,
              title = mode.label,
              scorePercent = pct
            )
          }
        )
      }
      is Screen.QuizZone -> {
        QuizZoneScreen(
          initialCategoryId = screen.initialCategoryId,
          onNavigateBack = { pbrainViewModel.navigateBack() },
          onRecordResult = { result ->
            val mappedCourseId = LearningProgressViewModel.courseIdForMcqSubject(result.categoryId)
            val targetType = if (mappedCourseId != null) {
              ProgressTargetType.COURSE
            } else {
              ProgressTargetType.GENERAL_QUIZ
            }
            learningProgressViewModel?.recordQuizAttempt(
              targetType = targetType,
              targetId = mappedCourseId ?: "quizzone_${result.categoryId}",
              title = "${result.categoryName} Quiz Zone",
              correctAnswers = result.correctAnswers,
              totalQuestions = result.totalQuestions
            )
            PbrainActivityTracker.recordQuizCompleted(
              title = "${result.categoryName} (${result.difficultyFilterLabel})",
              percentage = result.percentage
            )
            MasteryProgressTracker.recordQuizScore(
              quizId = "quizzone_${result.categoryId}",
              title = "${result.categoryName} Quiz",
              scorePercent = result.percentage
            )
          }
        )
      }
      is Screen.TechnicalMcqBank -> {
        TechnicalMcqBankScreen(
          initialSubjectId = screen.initialSubjectId,
          onNavigateBack = { pbrainViewModel.navigateBack() },
          onRecordSessionScore = { subjectId, subjectTitle, correct, total ->
            val mappedCourseId = LearningProgressViewModel.courseIdForMcqSubject(subjectId)
            val targetType = if (mappedCourseId != null) {
              ProgressTargetType.COURSE
            } else {
              ProgressTargetType.GENERAL_QUIZ
            }
            val targetId = mappedCourseId ?: (subjectId ?: "TECHNICAL_MCQ_ALL")
            learningProgressViewModel?.recordQuizAttempt(
              targetType = targetType,
              targetId = targetId,
              title = subjectTitle,
              correctAnswers = correct,
              totalQuestions = total
            )
            val pct = ((correct.toFloat() / total.coerceAtLeast(1).toFloat()) * 100f)
              .roundToInt()
              .coerceIn(0, 100)
            MasteryProgressTracker.recordQuizScore(
              quizId = "mcq_$targetId",
              title = subjectTitle,
              scorePercent = pct
            )
          }
        )
      }
      is Screen.MindFresh -> {
        MindFreshScreen(
          viewModel = pbrainViewModel,
          uiState = uiState
        )
      }
      is Screen.Progress -> {
        ProgressScreen(
          viewModel = pbrainViewModel,
          uiState = uiState,
          progressUiState = progressUiState
        )
      }
      is Screen.InterviewPrep -> {
        InterviewPrepScreen(
          viewModel = pbrainViewModel,
          initialTab = uiState.activeInterviewPrepTab
        )
      }
      is Screen.Profile -> {
        ProfileScreen(
          viewModel = pbrainViewModel,
          uiState = uiState,
          progressUiState = progressUiState
        )
      }
      is Screen.StorageBackup -> {
        StorageBackupScreen(
          onNavigateBack = { pbrainViewModel.navigateBack() }
        )
      }
      is Screen.AiStudio -> {
        AiStudioScreen(
          pbrainViewModel = pbrainViewModel,
          initialTab = screen.initialTab,
          initialSearchGrounding = screen.initialSearchGrounding,
          initialPrompt = screen.initialPrompt,
          autoSendInitialPrompt = screen.autoSendInitialPrompt,
          initial3DScene = screen.initial3DScene
        )
      }
      is Screen.LinuxTerminal -> {
        LinuxTerminalSimulatorScreen(
          onNavigateBack = { pbrainViewModel.navigateBack() }
        )
      }
      // Handled directly by NavHost destinations above; fallback to Home if backStack is mid-pop
      is Screen.LearningRoadmap,
      is Screen.CodePlayground -> {
        HomeScreen(
          viewModel = pbrainViewModel,
          uiState = uiState
        )
      }
    }
  }
}
