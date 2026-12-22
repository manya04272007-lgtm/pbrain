package com.example.ui.viewmodel

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CareerRoadmapPath
import com.example.data.CareerRoadmapRepository
import com.example.data.PbrainRepository
import com.example.data.mcqdb.TechnicalMcqSeedData
import com.example.data.progressdb.CompletedTopicEntity
import com.example.data.progressdb.PbrainProgressDatabase
import com.example.data.progressdb.ProgressTargetType
import com.example.data.progressdb.QuizScoreEntity
import com.example.data.progressdb.UserProgressRepository
import com.example.model.HomeTopicItem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class LearningPathProgressSummary(
  val pathId: String,
  val title: String,
  val badge: String,
  val estimatedWeeks: String,
  val accentColor: Color,
  val completedMilestones: Int,
  val totalMilestones: Int,
  val progressPercent: Int,
  val progressFraction: Float,
  val completedMilestoneIds: Set<String>,
  val bestQuizScorePercent: Int?,
  val latestQuizScorePercent: Int?,
  val quizAttemptsCount: Int
)

data class CourseProgressSummary(
  val courseId: String,
  val title: String,
  val tag: String,
  val difficulty: String,
  val totalLessons: Int,
  val accentColor: Color,
  val isCompleted: Boolean,
  val bestQuizScorePercent: Int?,
  val latestQuizScorePercent: Int?,
  val quizAttemptsCount: Int
)

data class LearningProgressUiState(
  val isLoading: Boolean = true,
  val pathProgressList: List<LearningPathProgressSummary> = emptyList(),
  val courseProgressList: List<CourseProgressSummary> = emptyList(),
  val completedRoadmapMilestoneIds: Set<String> = emptySet(),
  val completedCourseIds: Set<String> = emptySet(),
  val quizScores: List<QuizScoreEntity> = emptyList(),
  val overallRoadmapPercent: Int = 0,
  val overallCoursesPercent: Int = 0,
  val averageQuizScorePercent: Int? = null
) {
  fun progressForPath(pathId: String): LearningPathProgressSummary? {
    return pathProgressList.firstOrNull { it.pathId == pathId }
  }
}

class LearningProgressViewModel(
  private val repository: UserProgressRepository,
  private val roadmapPaths: List<CareerRoadmapPath> = CareerRoadmapRepository.paths,
  private val courses: List<HomeTopicItem> = PbrainRepository.topics
) : ViewModel() {

  init {
    viewModelScope.launch {
      repository.ensureSeeded()
    }
  }

  val uiState: StateFlow<LearningProgressUiState> = combine(
    repository.completedTopicsFlow,
    repository.quizScoresFlow
  ) { completedEntities, quizScoreEntities ->
    buildUiState(
      completedEntities = completedEntities,
      quizScoreEntities = quizScoreEntities,
      isLoading = false
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = buildUiState(
      completedEntities = emptyList(),
      quizScoreEntities = emptyList(),
      isLoading = true
    )
  )

  fun toggleRoadmapMilestoneCompleted(milestoneId: String) {
    val (pathId, title) = resolveMilestoneMeta(milestoneId)
    toggleRoadmapMilestoneCompleted(
      pathId = pathId,
      milestoneId = milestoneId,
      milestoneTitle = title
    )
  }

  fun toggleRoadmapMilestoneCompleted(
    pathId: String,
    milestoneId: String,
    milestoneTitle: String
  ) {
    viewModelScope.launch {
      repository.toggleRoadmapMilestoneCompleted(
        pathId = pathId,
        milestoneId = milestoneId,
        milestoneTitle = milestoneTitle
      )
    }
  }

  fun setRoadmapMilestoneCompleted(
    pathId: String,
    milestoneId: String,
    milestoneTitle: String,
    completed: Boolean
  ) {
    viewModelScope.launch {
      repository.setRoadmapMilestoneCompleted(
        pathId = pathId,
        milestoneId = milestoneId,
        milestoneTitle = milestoneTitle,
        completed = completed
      )
    }
  }

  fun toggleCourseCompleted(courseId: String) {
    val title = courses.firstOrNull { it.id == courseId }?.title ?: courseId
    viewModelScope.launch {
      repository.toggleCourseTopicCompleted(
        courseId = courseId,
        title = title
      )
    }
  }

  fun setCourseCompleted(courseId: String, completed: Boolean) {
    val title = courses.firstOrNull { it.id == courseId }?.title ?: courseId
    viewModelScope.launch {
      repository.setCourseTopicCompleted(
        courseId = courseId,
        title = title,
        completed = completed
      )
    }
  }

  fun recordQuizAttempt(
    targetType: ProgressTargetType,
    targetId: String,
    title: String,
    correctAnswers: Int,
    totalQuestions: Int
  ) {
    viewModelScope.launch {
      repository.recordQuizAttempt(
        targetType = targetType,
        targetId = targetId,
        title = title,
        correctAnswers = correctAnswers,
        totalQuestions = totalQuestions
      )
    }
  }

  fun recordQuizPercentage(
    targetType: ProgressTargetType,
    targetId: String,
    title: String,
    scorePercent: Int
  ) {
    viewModelScope.launch {
      repository.recordQuizPercentage(
        targetType = targetType,
        targetId = targetId,
        title = title,
        scorePercent = scorePercent
      )
    }
  }

  fun clearAllProgress() {
    viewModelScope.launch {
      repository.clearAllProgress()
    }
  }

  private fun buildUiState(
    completedEntities: List<CompletedTopicEntity>,
    quizScoreEntities: List<QuizScoreEntity>,
    isLoading: Boolean
  ): LearningProgressUiState {
    val completedMilestoneEntities = completedEntities.filter {
      it.targetType == ProgressTargetType.ROADMAP_MILESTONE
    }
    val completedMilestoneIds = completedMilestoneEntities.map { it.itemId }.toSet()

    val completedCourseIds = completedEntities
      .filter { it.targetType == ProgressTargetType.COURSE }
      .map { it.parentId }
      .toSet()

    val quizScoresByTargetKey = quizScoreEntities.associateBy { it.quizKey }

    val pathProgressList = roadmapPaths.map { path ->
      val allPathMilestoneIds = path.stages.flatMap { stage -> stage.milestones.map { it.id } }
      val totalMilestones = allPathMilestoneIds.size.coerceAtLeast(1)
      val completedForPath = allPathMilestoneIds.filter { milestoneId ->
        completedMilestoneEntities.any {
          it.itemId == milestoneId && (it.parentId == path.id || it.parentId.isBlank())
        }
      }.toSet()
      val completedCount = completedForPath.size
      val fraction = (completedCount.toFloat() / totalMilestones.toFloat()).coerceIn(0f, 1f)
      val percent = (fraction * 100f).roundToInt().coerceIn(0, 100)

      val directPathQuiz = quizScoresByTargetKey[
        UserProgressRepository.quizScoreKey(ProgressTargetType.ROADMAP_PATH, path.id)
      ]
      val linkedCourseIds = path.stages
        .flatMap { stage -> stage.milestones }
        .mapNotNull { it.courseTopicId }
        .distinct()
      val linkedCourseScores = linkedCourseIds.mapNotNull { courseId ->
        quizScoresByTargetKey[
          UserProgressRepository.quizScoreKey(ProgressTargetType.COURSE, courseId)
        ]
      }

      val bestQuiz = directPathQuiz?.bestScorePercent
        ?: linkedCourseScores.takeIf { it.isNotEmpty() }?.maxOf { it.bestScorePercent }
      val latestQuiz = directPathQuiz?.latestScorePercent
        ?: linkedCourseScores.takeIf { it.isNotEmpty() }
          ?.map { it.latestScorePercent }
          ?.average()
          ?.roundToInt()
      val attempts = (directPathQuiz?.attemptsCount ?: 0) +
        linkedCourseScores.sumOf { it.attemptsCount }

      LearningPathProgressSummary(
        pathId = path.id,
        title = path.title,
        badge = path.badge,
        estimatedWeeks = path.estimatedWeeks,
        accentColor = path.accentColor,
        completedMilestones = completedCount,
        totalMilestones = allPathMilestoneIds.size,
        progressPercent = percent,
        progressFraction = fraction,
        completedMilestoneIds = completedForPath,
        bestQuizScorePercent = bestQuiz,
        latestQuizScorePercent = latestQuiz,
        quizAttemptsCount = attempts
      )
    }

    val courseProgressList = courses.map { course ->
      val courseQuiz = quizScoresByTargetKey[
        UserProgressRepository.quizScoreKey(ProgressTargetType.COURSE, course.id)
      ]
      CourseProgressSummary(
        courseId = course.id,
        title = course.title,
        tag = course.tag,
        difficulty = course.difficulty,
        totalLessons = course.totalLessons,
        accentColor = course.accentColor,
        isCompleted = completedCourseIds.contains(course.id),
        bestQuizScorePercent = courseQuiz?.bestScorePercent,
        latestQuizScorePercent = courseQuiz?.latestScorePercent,
        quizAttemptsCount = courseQuiz?.attemptsCount ?: 0
      )
    }

    val totalRoadmapMilestones = roadmapPaths.sumOf { it.totalMilestones }.coerceAtLeast(1)
    val totalCompletedMilestones = pathProgressList.sumOf { it.completedMilestones }
    val overallRoadmapPercent = ((totalCompletedMilestones.toFloat() / totalRoadmapMilestones.toFloat()) * 100f)
      .roundToInt()
      .coerceIn(0, 100)

    val totalCoursesCount = courses.size.coerceAtLeast(1)
    val overallCoursesPercent = ((completedCourseIds.size.toFloat() / totalCoursesCount.toFloat()) * 100f)
      .roundToInt()
      .coerceIn(0, 100)

    val averageQuizPercent = if (quizScoreEntities.isEmpty()) {
      null
    } else {
      quizScoreEntities.map { it.latestScorePercent }.average().roundToInt().coerceIn(0, 100)
    }

    return LearningProgressUiState(
      isLoading = isLoading,
      pathProgressList = pathProgressList,
      courseProgressList = courseProgressList,
      completedRoadmapMilestoneIds = completedMilestoneIds,
      completedCourseIds = completedCourseIds,
      quizScores = quizScoreEntities,
      overallRoadmapPercent = overallRoadmapPercent,
      overallCoursesPercent = overallCoursesPercent,
      averageQuizScorePercent = averageQuizPercent
    )
  }

  private fun resolveMilestoneMeta(milestoneId: String): Pair<String, String> {
    roadmapPaths.forEach { path ->
      path.stages.forEach { stage ->
        stage.milestones.firstOrNull { it.id == milestoneId }?.let { milestone ->
          return path.id to milestone.title
        }
      }
    }
    return "custom" to milestoneId
  }

  companion object {
    fun courseIdForMcqSubject(subjectId: String?): String? = when (subjectId?.trim()?.lowercase()) {
      TechnicalMcqSeedData.SUBJECT_C, "c_programming", "c" -> "lang_c"
      TechnicalMcqSeedData.SUBJECT_CPP, "cpp", "c++" -> "lang_cpp"
      TechnicalMcqSeedData.SUBJECT_PYTHON, "python" -> "lang_python"
      TechnicalMcqSeedData.SUBJECT_JAVA, "java" -> "lang_java"
      TechnicalMcqSeedData.SUBJECT_HTML_CSS, "html", "css", "javascript", "html_css" -> "lang_html_css"
      TechnicalMcqSeedData.SUBJECT_R, "r_programming", "r" -> "r_programming"
      TechnicalMcqSeedData.SUBJECT_LINUX, "linux" -> "linux"
      TechnicalMcqSeedData.SUBJECT_AI, "artificial_intelligence", "ai" -> "ai"
      "machine_learning", "ml" -> "machine_learning"
      "data_science", "ds", "sql", "dbms" -> "data_science"
      "cyber_security", "cyber" -> "cyber_security"
      TechnicalMcqSeedData.SUBJECT_OS, "operating_systems", "os" -> "linux"
      else -> null
    }

    fun roadmapPathIdForMcqSubject(subjectId: String?): String? = when (subjectId?.trim()?.lowercase()) {
      TechnicalMcqSeedData.SUBJECT_HTML_CSS,
      "html", "css", "javascript", "html_css",
      TechnicalMcqSeedData.SUBJECT_JAVA,
      "java" -> "full_stack"
      TechnicalMcqSeedData.SUBJECT_AI,
      "artificial_intelligence", "ai", "machine_learning", "ml",
      TechnicalMcqSeedData.SUBJECT_PYTHON,
      "python" -> "ai_engineer"
      TechnicalMcqSeedData.SUBJECT_C,
      "c_programming", "c",
      TechnicalMcqSeedData.SUBJECT_CPP,
      "cpp", "c++",
      TechnicalMcqSeedData.SUBJECT_OS,
      "operating_systems", "os",
      TechnicalMcqSeedData.SUBJECT_LINUX,
      "linux", "cyber_security", "cyber", "computer_networks", "cn", "computer_fundamentals", "cf",
      TechnicalMcqSeedData.SUBJECT_DSA,
      "data_structures", "dsa" -> "systems_dsa"
      TechnicalMcqSeedData.SUBJECT_R,
      "r_programming", "r", "data_science", "ds", "sql", "dbms" -> "data_scientist"
      else -> null
    }

    fun factory(context: Context): ViewModelProvider.Factory {
      val appContext = context.applicationContext
      return object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          val db = PbrainProgressDatabase.getInstance(appContext)
          val repository = UserProgressRepository(db.progressDao())
          return LearningProgressViewModel(repository) as T
        }
      }
    }
  }
}
