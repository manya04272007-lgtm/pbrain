package com.example.data.progressdb

import kotlinx.coroutines.flow.Flow
import kotlin.math.roundToInt

class UserProgressRepository(
  private val dao: ProgressDao
) {

  val completedTopicsFlow: Flow<List<CompletedTopicEntity>> = dao.observeCompletedTopics()
  val quizScoresFlow: Flow<List<QuizScoreEntity>> = dao.observeQuizScores()

  suspend fun ensureSeeded() {
    dao.seedInitialDefaultsIfNeeded(initialDefaultCompletions())
  }

  suspend fun toggleRoadmapMilestoneCompleted(
    pathId: String,
    milestoneId: String,
    milestoneTitle: String
  ): Boolean {
    val key = roadmapMilestoneKey(pathId, milestoneId)
    val existing = dao.getCompletedTopicByKey(key)
    return if (existing != null) {
      dao.deleteCompletedTopicByKey(key)
      false
    } else {
      dao.upsertCompletedTopic(
        CompletedTopicEntity(
          topicKey = key,
          targetType = ProgressTargetType.ROADMAP_MILESTONE,
          parentId = pathId,
          itemId = milestoneId,
          title = milestoneTitle
        )
      )
      true
    }
  }

  suspend fun setRoadmapMilestoneCompleted(
    pathId: String,
    milestoneId: String,
    milestoneTitle: String,
    completed: Boolean
  ) {
    val key = roadmapMilestoneKey(pathId, milestoneId)
    if (completed) {
      dao.upsertCompletedTopic(
        CompletedTopicEntity(
          topicKey = key,
          targetType = ProgressTargetType.ROADMAP_MILESTONE,
          parentId = pathId,
          itemId = milestoneId,
          title = milestoneTitle
        )
      )
    } else {
      dao.deleteCompletedTopicByKey(key)
    }
  }

  suspend fun toggleCourseTopicCompleted(
    courseId: String,
    title: String,
    itemId: String = courseId
  ): Boolean {
    val key = courseTopicKey(courseId, itemId)
    val existing = dao.getCompletedTopicByKey(key)
    return if (existing != null) {
      dao.deleteCompletedTopicByKey(key)
      false
    } else {
      dao.upsertCompletedTopic(
        CompletedTopicEntity(
          topicKey = key,
          targetType = ProgressTargetType.COURSE,
          parentId = courseId,
          itemId = itemId,
          title = title
        )
      )
      true
    }
  }

  suspend fun setCourseTopicCompleted(
    courseId: String,
    title: String,
    completed: Boolean,
    itemId: String = courseId
  ) {
    val key = courseTopicKey(courseId, itemId)
    if (completed) {
      dao.upsertCompletedTopic(
        CompletedTopicEntity(
          topicKey = key,
          targetType = ProgressTargetType.COURSE,
          parentId = courseId,
          itemId = itemId,
          title = title
        )
      )
    } else {
      dao.deleteCompletedTopicByKey(key)
    }
  }

  suspend fun recordQuizAttempt(
    targetType: ProgressTargetType,
    targetId: String,
    title: String,
    correctAnswers: Int,
    totalQuestions: Int
  ) {
    val safeTotal = totalQuestions.coerceAtLeast(1)
    val safeCorrect = correctAnswers.coerceIn(0, safeTotal)
    val percent = ((safeCorrect.toFloat() / safeTotal.toFloat()) * 100f)
      .roundToInt()
      .coerceIn(0, 100)
    recordQuizPercentage(
      targetType = targetType,
      targetId = targetId,
      title = title,
      scorePercent = percent,
      correctAnswers = safeCorrect,
      totalQuestions = safeTotal
    )
  }

  suspend fun recordQuizPercentage(
    targetType: ProgressTargetType,
    targetId: String,
    title: String,
    scorePercent: Int,
    correctAnswers: Int = scorePercent.coerceIn(0, 100),
    totalQuestions: Int = 100
  ) {
    val normalizedPercent = scorePercent.coerceIn(0, 100)
    val key = quizScoreKey(targetType, targetId)
    val existing = dao.getQuizScoreByKey(key)
    val updatedBest = maxOf(existing?.bestScorePercent ?: 0, normalizedPercent)
    val updatedAttempts = (existing?.attemptsCount ?: 0) + 1
    dao.upsertQuizScore(
      QuizScoreEntity(
        quizKey = key,
        targetType = targetType,
        targetId = targetId,
        title = title,
        bestScorePercent = updatedBest,
        latestScorePercent = normalizedPercent,
        correctAnswers = correctAnswers,
        totalQuestions = totalQuestions.coerceAtLeast(1),
        attemptsCount = updatedAttempts,
        lastAttemptAtMillis = System.currentTimeMillis()
      )
    )
  }

  suspend fun clearAllProgress() {
    dao.clearCompletedTopics()
    dao.clearQuizScores()
  }

  companion object {
    fun roadmapMilestoneKey(pathId: String, milestoneId: String): String =
      "${ProgressTargetType.ROADMAP_MILESTONE.name}:$pathId:$milestoneId"

    fun courseTopicKey(courseId: String, itemId: String = courseId): String =
      "${ProgressTargetType.COURSE.name}:$courseId:$itemId"

    fun quizScoreKey(targetType: ProgressTargetType, targetId: String): String =
      "${targetType.name}:$targetId"

    fun initialDefaultCompletions(): List<CompletedTopicEntity> = listOf(
      CompletedTopicEntity(
        topicKey = roadmapMilestoneKey("full_stack", "fs_html_css"),
        targetType = ProgressTargetType.ROADMAP_MILESTONE,
        parentId = "full_stack",
        itemId = "fs_html_css",
        title = "Semantic HTML5 & Modern CSS Grid/Flexbox"
      ),
      CompletedTopicEntity(
        topicKey = roadmapMilestoneKey("ai_engineer", "ai_python_core"),
        targetType = ProgressTargetType.ROADMAP_MILESTONE,
        parentId = "ai_engineer",
        itemId = "ai_python_core",
        title = "Python Data Structures & Algorithmic Fluency"
      ),
      CompletedTopicEntity(
        topicKey = courseTopicKey("lang_c"),
        targetType = ProgressTargetType.COURSE,
        parentId = "lang_c",
        itemId = "lang_c",
        title = "C"
      ),
      CompletedTopicEntity(
        topicKey = courseTopicKey("lang_cpp"),
        targetType = ProgressTargetType.COURSE,
        parentId = "lang_cpp",
        itemId = "lang_cpp",
        title = "C++"
      ),
      CompletedTopicEntity(
        topicKey = courseTopicKey("lang_python"),
        targetType = ProgressTargetType.COURSE,
        parentId = "lang_python",
        itemId = "lang_python",
        title = "Python"
      ),
      CompletedTopicEntity(
        topicKey = courseTopicKey("linux"),
        targetType = ProgressTargetType.COURSE,
        parentId = "linux",
        itemId = "linux",
        title = "Linux"
      )
    )
  }
}
