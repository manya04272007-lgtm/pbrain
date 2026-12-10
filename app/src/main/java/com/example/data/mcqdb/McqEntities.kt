package com.example.data.mcqdb

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import androidx.room.TypeConverter

enum class McqDifficulty(val label: String) {
  EASY("Easy"),
  MEDIUM("Medium"),
  HARD("Hard")
}

class TechnicalMcqTypeConverters {
  @TypeConverter
  fun fromDifficulty(difficulty: McqDifficulty): String = difficulty.name

  @TypeConverter
  fun toDifficulty(value: String): McqDifficulty {
    return runCatching { McqDifficulty.valueOf(value) }
      .getOrDefault(McqDifficulty.MEDIUM)
  }
}

@Entity(tableName = "technical_subjects")
data class TechnicalSubjectEntity(
  @PrimaryKey val id: String,
  val name: String,
  val categoryTag: String,
  val description: String,
  val displayOrder: Int = 0
)

@Entity(
  tableName = "mcq_questions",
  foreignKeys = [
    ForeignKey(
      entity = TechnicalSubjectEntity::class,
      parentColumns = ["id"],
      childColumns = ["subjectId"],
      onDelete = ForeignKey.CASCADE
    )
  ],
  indices = [
    Index(value = ["subjectId"]),
    Index(value = ["difficulty"]),
    Index(value = ["isBookmarked"])
  ]
)
data class McqQuestionEntity(
  @PrimaryKey val id: String,
  val subjectId: String,
  val prompt: String,
  val codeSnippet: String? = null,
  val explanation: String,
  val difficulty: McqDifficulty = McqDifficulty.MEDIUM,
  val isBookmarked: Boolean = false,
  val timesAttempted: Int = 0,
  val timesCorrect: Int = 0,
  val isUserCreated: Boolean = false,
  val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
  tableName = "mcq_options",
  foreignKeys = [
    ForeignKey(
      entity = McqQuestionEntity::class,
      parentColumns = ["id"],
      childColumns = ["questionId"],
      onDelete = ForeignKey.CASCADE
    )
  ],
  indices = [Index(value = ["questionId"])]
)
data class McqOptionEntity(
  @PrimaryKey(autoGenerate = true) val optionId: Long = 0L,
  val questionId: String,
  val optionIndex: Int,
  val optionText: String,
  val isCorrect: Boolean
)

data class McqQuestionWithOptions(
  @Embedded val question: McqQuestionEntity,
  @Relation(
    parentColumn = "subjectId",
    entityColumn = "id"
  )
  val subject: TechnicalSubjectEntity?,
  @Relation(
    parentColumn = "id",
    entityColumn = "questionId"
  )
  val options: List<McqOptionEntity>
) {
  val sortedOptions: List<McqOptionEntity>
    get() = options.sortedBy { it.optionIndex }

  val correctOptionIndex: Int
    get() = sortedOptions.indexOfFirst { it.isCorrect }

  val accuracyPercent: Int
    get() = if (question.timesAttempted == 0) {
      0
    } else {
      ((question.timesCorrect.toFloat() / question.timesAttempted.toFloat()) * 100f).toInt()
    }
}

data class SubjectWithMcqs(
  @Embedded val subject: TechnicalSubjectEntity,
  @Relation(
    entity = McqQuestionEntity::class,
    parentColumn = "id",
    entityColumn = "subjectId"
  )
  val questions: List<McqQuestionWithOptions>
)

data class SubjectQuestionStats(
  val subjectId: String,
  val totalQuestions: Int,
  val totalAttempted: Int,
  val totalCorrect: Int
)

data class McqAnswerResult(
  val questionId: String,
  val isCorrect: Boolean,
  val selectedOptionIndex: Int,
  val correctOptionIndex: Int,
  val correctOptionText: String,
  val explanation: String
)
