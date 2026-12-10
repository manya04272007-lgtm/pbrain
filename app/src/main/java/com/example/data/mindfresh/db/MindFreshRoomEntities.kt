package com.example.data.mindfresh.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.example.model.MindFreshCategory
import com.example.model.MindFreshDifficulty
import com.example.model.MindFreshQuestion
import org.json.JSONArray

class MindFreshRoomTypeConverters {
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
  fun fromCategory(category: MindFreshCategory): String = category.name

  @TypeConverter
  fun toCategory(value: String): MindFreshCategory {
    return runCatching { MindFreshCategory.valueOf(value) }
      .getOrDefault(MindFreshCategory.LOGIC_PUZZLES)
  }

  @TypeConverter
  fun fromDifficulty(difficulty: MindFreshDifficulty): String = difficulty.name

  @TypeConverter
  fun toDifficulty(value: String): MindFreshDifficulty {
    return runCatching { MindFreshDifficulty.valueOf(value) }
      .getOrDefault(MindFreshDifficulty.MEDIUM)
  }
}

@Entity(
  tableName = "mind_fresh_questions",
  indices = [
    Index(value = ["category"]),
    Index(value = ["category", "difficulty"])
  ]
)
data class MindFreshQuestionEntity(
  @PrimaryKey
  @ColumnInfo(name = "id")
  val id: String,
  @ColumnInfo(name = "category")
  val category: MindFreshCategory,
  @ColumnInfo(name = "difficulty")
  val difficulty: MindFreshDifficulty,
  @ColumnInfo(name = "prompt")
  val prompt: String,
  @ColumnInfo(name = "options")
  val options: List<String>,
  @ColumnInfo(name = "correct_index")
  val correctIndex: Int,
  @ColumnInfo(name = "explanation")
  val explanation: String,
  @ColumnInfo(name = "order_index")
  val orderIndex: Int,
  @ColumnInfo(name = "cached_at_millis")
  val cachedAtMillis: Long = System.currentTimeMillis()
) {
  fun toDomainModel(): MindFreshQuestion = MindFreshQuestion(
    id = id,
    category = category,
    difficulty = difficulty,
    prompt = prompt,
    options = options,
    correctIndex = correctIndex,
    explanation = explanation
  )

  companion object {
    fun fromDomainModel(
      question: MindFreshQuestion,
      orderIndex: Int,
      cachedAtMillis: Long = System.currentTimeMillis()
    ): MindFreshQuestionEntity = MindFreshQuestionEntity(
      id = question.id,
      category = question.category,
      difficulty = question.difficulty,
      prompt = question.prompt,
      options = question.options,
      correctIndex = question.correctIndex,
      explanation = question.explanation,
      orderIndex = orderIndex,
      cachedAtMillis = cachedAtMillis
    )
  }
}

@Entity(tableName = "mind_fresh_category_cache")
data class MindFreshCategoryCacheEntity(
  @PrimaryKey
  @ColumnInfo(name = "category_name")
  val categoryName: String,
  @ColumnInfo(name = "question_count")
  val questionCount: Int,
  @ColumnInfo(name = "bank_version")
  val bankVersion: Int,
  @ColumnInfo(name = "last_synced_millis")
  val lastSyncedMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "mind_fresh_progress_snapshot")
data class MindFreshProgressCacheEntity(
  @PrimaryKey
  @ColumnInfo(name = "snapshot_key")
  val snapshotKey: String = "default",
  @ColumnInfo(name = "progress_json")
  val progressJson: String,
  @ColumnInfo(name = "updated_at_millis")
  val updatedAtMillis: Long = System.currentTimeMillis()
)
