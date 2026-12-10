package com.example.data.cppdb

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import androidx.room.TypeConverter
import com.example.model.CppLesson
import com.example.model.CppLessonMcq
import com.example.model.CppLevel
import com.example.model.CppLineExplanation
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@JsonClass(generateAdapter = true)
data class CppLineExplanationDto(
  val line: String,
  val explanation: String
)

class CppRoomTypeConverters {
  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val stringListType = Types.newParameterizedType(List::class.java, String::class.java)
  private val stringListAdapter = moshi.adapter<List<String>>(stringListType)

  private val lineListType = Types.newParameterizedType(List::class.java, CppLineExplanationDto::class.java)
  private val lineListAdapter = moshi.adapter<List<CppLineExplanationDto>>(lineListType)

  @TypeConverter
  fun fromCppLevel(level: CppLevel): String = level.name

  @TypeConverter
  fun toCppLevel(value: String): CppLevel =
    runCatching { CppLevel.valueOf(value) }.getOrDefault(CppLevel.BEGINNER)

  @TypeConverter
  fun fromStringList(list: List<String>): String = stringListAdapter.toJson(list)

  @TypeConverter
  fun toStringList(json: String?): List<String> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching { stringListAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
  }

  @TypeConverter
  fun fromLineExplanationList(list: List<CppLineExplanation>): String {
    val dtos = list.map { CppLineExplanationDto(line = it.line, explanation = it.explanation) }
    return lineListAdapter.toJson(dtos)
  }

  @TypeConverter
  fun toLineExplanationList(json: String?): List<CppLineExplanation> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching {
      lineListAdapter.fromJson(json).orEmpty().map { dto ->
        CppLineExplanation(line = dto.line, explanation = dto.explanation)
      }
    }.getOrDefault(emptyList())
  }
}

@Entity(tableName = "cpp_tiers")
data class CppTierEntity(
  @PrimaryKey val level: CppLevel,
  val title: String,
  val subtitle: String,
  val displayOrder: Int,
  val accentColorHex: Long
)

@Entity(
  tableName = "cpp_lessons",
  foreignKeys = [
    ForeignKey(
      entity = CppTierEntity::class,
      parentColumns = ["level"],
      childColumns = ["tierLevel"],
      onDelete = ForeignKey.CASCADE
    )
  ],
  indices = [Index(value = ["tierLevel"]), Index(value = ["lessonNumber"])]
)
data class CppLessonEntity(
  @PrimaryKey val id: String,
  val tierLevel: CppLevel,
  val lessonNumber: Int,
  val topicName: String,
  val introduction: String,
  val definition: String,
  val detailedExplanation: String,
  val importantPoints: List<String>,
  val syntax: String,
  val exampleSummary: String,
  val workingProgram: String,
  val expectedOutput: String,
  val sampleStdin: String = "",
  val lineByLineExplanation: List<CppLineExplanation>,
  val realWorldApplications: List<String>,
  val commonErrors: List<String>,
  val practiceQuestions: List<String>,
  val mcqQuestion: String,
  val mcqOptions: List<String>,
  val mcqCorrectIndex: Int,
  val mcqExplanation: String,
  val isCompleted: Boolean = false,
  val isBookmarked: Boolean = false,
  val lastOpenedAtMillis: Long = 0L
) {
  fun toDomainModel(): CppLesson = CppLesson(
    id = id,
    number = lessonNumber,
    level = tierLevel,
    topicName = topicName,
    introduction = introduction,
    definition = definition,
    detailedExplanation = detailedExplanation,
    importantPoints = importantPoints,
    syntax = syntax,
    exampleSummary = exampleSummary,
    workingProgram = workingProgram,
    expectedOutput = expectedOutput,
    sampleStdin = sampleStdin,
    lineByLineExplanation = lineByLineExplanation,
    realWorldApplications = realWorldApplications,
    commonErrors = commonErrors,
    practiceQuestions = practiceQuestions,
    mcq = CppLessonMcq(
      question = mcqQuestion,
      options = mcqOptions,
      correctIndex = mcqCorrectIndex,
      explanation = mcqExplanation
    )
  )

  companion object {
    fun fromDomainModel(lesson: CppLesson): CppLessonEntity = CppLessonEntity(
      id = lesson.id,
      tierLevel = lesson.level,
      lessonNumber = lesson.number,
      topicName = lesson.topicName,
      introduction = lesson.introduction,
      definition = lesson.definition,
      detailedExplanation = lesson.detailedExplanation,
      importantPoints = lesson.importantPoints,
      syntax = lesson.syntax,
      exampleSummary = lesson.exampleSummary,
      workingProgram = lesson.workingProgram,
      expectedOutput = lesson.expectedOutput,
      sampleStdin = lesson.sampleStdin,
      lineByLineExplanation = lesson.lineByLineExplanation,
      realWorldApplications = lesson.realWorldApplications,
      commonErrors = lesson.commonErrors,
      practiceQuestions = lesson.practiceQuestions,
      mcqQuestion = lesson.mcq.question,
      mcqOptions = lesson.mcq.options,
      mcqCorrectIndex = lesson.mcq.correctIndex,
      mcqExplanation = lesson.mcq.explanation
    )
  }
}

data class CppTierWithLessons(
  @Embedded val tier: CppTierEntity,
  @Relation(
    parentColumn = "level",
    entityColumn = "tierLevel"
  )
  val lessons: List<CppLessonEntity>
) {
  val sortedLessons: List<CppLessonEntity>
    get() = lessons.sortedBy { it.lessonNumber }

  val completedCount: Int
    get() = lessons.count { it.isCompleted }
}
