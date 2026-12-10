package com.example.data.quizdb

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import androidx.room.TypeConverter

enum class QuizFormat(val label: String) {
  MULTIPLE_CHOICE("Multiple Choice"),
  FILL_IN_THE_BLANK("Fill in the Blank"),
  CODE_DEBUGGING("Code Debugging")
}

class QuizTypeConverters {
  @TypeConverter
  fun fromQuizFormat(format: QuizFormat): String = format.name

  @TypeConverter
  fun toQuizFormat(value: String): QuizFormat {
    return runCatching { QuizFormat.valueOf(value) }
      .getOrDefault(QuizFormat.MULTIPLE_CHOICE)
  }
}

@Entity(tableName = "quiz_questions")
data class QuizQuestionEntity(
  @PrimaryKey val id: String,
  val topic: String,
  val mode: String, // "MCQ", "QUICK", "DAILY"
  val format: QuizFormat,
  val prompt: String,
  val codeSnippet: String? = null,
  val correctAnswerText: String,
  val acceptedAliases: String = "", // Pipe-separated aliases for fill-in-the-blank
  val explanation: String,
  val difficulty: String = "Medium",
  val isUserCreated: Boolean = false,
  val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
  tableName = "quiz_options",
  foreignKeys = [
    ForeignKey(
      entity = QuizQuestionEntity::class,
      parentColumns = ["id"],
      childColumns = ["questionId"],
      onDelete = ForeignKey.CASCADE
    )
  ],
  indices = [Index(value = ["questionId"])]
)
data class QuizOptionEntity(
  @PrimaryKey(autoGenerate = true) val optionId: Long = 0L,
  val questionId: String,
  val optionIndex: Int,
  val optionText: String,
  val isCorrect: Boolean
)

data class QuizQuestionWithOptions(
  @Embedded val question: QuizQuestionEntity,
  @Relation(
    parentColumn = "id",
    entityColumn = "questionId"
  )
  val options: List<QuizOptionEntity>
) {
  val sortedOptions: List<QuizOptionEntity>
    get() = options.sortedBy { it.optionIndex }
}
