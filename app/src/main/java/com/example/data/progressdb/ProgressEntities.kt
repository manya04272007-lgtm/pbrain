package com.example.data.progressdb

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverter

enum class ProgressTargetType {
  ROADMAP_MILESTONE,
  ROADMAP_PATH,
  COURSE,
  GENERAL_QUIZ
}

class ProgressTypeConverters {
  @TypeConverter
  fun fromTargetType(type: ProgressTargetType): String = type.name

  @TypeConverter
  fun toTargetType(raw: String): ProgressTargetType {
    return runCatching { ProgressTargetType.valueOf(raw) }
      .getOrDefault(ProgressTargetType.COURSE)
  }
}

@Entity(
  tableName = "completed_topics",
  indices = [
    Index(value = ["targetType", "parentId"]),
    Index(value = ["itemId"])
  ]
)
data class CompletedTopicEntity(
  @PrimaryKey
  val topicKey: String,
  val targetType: ProgressTargetType,
  val parentId: String,
  val itemId: String,
  val title: String,
  val completedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
  tableName = "quiz_scores",
  indices = [
    Index(value = ["targetType", "targetId"])
  ]
)
data class QuizScoreEntity(
  @PrimaryKey
  val quizKey: String,
  val targetType: ProgressTargetType,
  val targetId: String,
  val title: String,
  val bestScorePercent: Int,
  val latestScorePercent: Int,
  val correctAnswers: Int,
  val totalQuestions: Int,
  val attemptsCount: Int,
  val lastAttemptAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "progress_seed_markers")
data class ProgressSeedMarkerEntity(
  @PrimaryKey
  val id: String = INITIAL_SEED_MARKER_ID,
  val seededAtMillis: Long = System.currentTimeMillis()
) {
  companion object {
    const val INITIAL_SEED_MARKER_ID = "initial_seed_v1"
  }
}
