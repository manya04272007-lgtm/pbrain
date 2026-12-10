package com.example.data.questiondb

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import org.json.JSONArray

enum class DifficultyLevel(val label: String) {
  EASY("Easy"),
  MEDIUM("Medium"),
  HARD("Hard")
}

class QuestionTypeConverters {
  @TypeConverter
  fun fromOptionsList(options: List<String>): String {
    val array = JSONArray()
    options.forEach { array.put(it) }
    return array.toString()
  }

  @TypeConverter
  fun toOptionsList(serialized: String): List<String> {
    if (serialized.isBlank()) return emptyList()
    return runCatching {
      val array = JSONArray(serialized)
      List(array.length()) { index -> array.optString(index, "") }
    }.getOrElse { emptyList() }
  }

  @TypeConverter
  fun fromDifficultyLevel(level: DifficultyLevel): String = level.name

  @TypeConverter
  fun toDifficultyLevel(value: String): DifficultyLevel {
    return runCatching { DifficultyLevel.valueOf(value.uppercase()) }
      .getOrDefault(DifficultyLevel.MEDIUM)
  }
}

@Entity(
  tableName = "questions",
  indices = [
    Index(value = ["subject"]),
    Index(value = ["difficulty_level"])
  ]
)
data class Question(
  @PrimaryKey(autoGenerate = true)
  val id: Int = 0,
  @ColumnInfo(name = "subject")
  val subject: String,
  @ColumnInfo(name = "question_text")
  val questionText: String,
  @ColumnInfo(name = "options")
  val options: List<String>,
  @ColumnInfo(name = "correct_answer_index")
  val correctAnswerIndex: Int,
  @ColumnInfo(name = "difficulty_level")
  val difficultyLevel: DifficultyLevel = DifficultyLevel.MEDIUM,
  @ColumnInfo(name = "explanation")
  val explanation: String = "",
  @ColumnInfo(name = "code_snippet")
  val codeSnippet: String? = null,
  @ColumnInfo(name = "is_user_created")
  val isUserCreated: Boolean = false,
  @ColumnInfo(name = "created_at")
  val createdAt: Long = System.currentTimeMillis()
) {
  val correctAnswerText: String
    get() = options.getOrElse(correctAnswerIndex) { "" }

  fun isCorrectChoice(selectedIndex: Int): Boolean =
    selectedIndex in options.indices && selectedIndex == correctAnswerIndex
}
