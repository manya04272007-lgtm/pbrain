package com.example.data.linuxdb

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import androidx.room.TypeConverter
import com.example.model.CompilerLanguage
import com.example.model.LinuxClassificationItem
import com.example.model.LinuxCommandOption
import com.example.model.LinuxLesson
import com.example.model.LinuxLessonInterviewQa
import com.example.model.LinuxLessonMcq
import com.example.model.LinuxLevel
import com.example.model.LinuxLineExplanation
import com.example.model.LinuxModule
import com.example.model.LinuxPracticalProgram
import com.example.model.LinuxPracticalProject
import com.example.model.LinuxProgramCategory
import com.example.model.LinuxTermItem
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@JsonClass(generateAdapter = true)
data class LinuxTermItemDto(
  val term: String,
  val meaning: String
)

@JsonClass(generateAdapter = true)
data class LinuxClassificationItemDto(
  val name: String,
  val description: String
)

@JsonClass(generateAdapter = true)
data class LinuxCommandOptionDto(
  val flag: String,
  val description: String
)

@JsonClass(generateAdapter = true)
data class LinuxLineExplanationDto(
  val line: String,
  val explanation: String
)

@JsonClass(generateAdapter = true)
data class LinuxLessonInterviewQaDto(
  val question: String,
  val answer: String
)

@JsonClass(generateAdapter = true)
data class LinuxLessonMcqDto(
  val question: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
)

class LinuxRoomTypeConverters {
  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val stringListAdapter = moshi.adapter<List<String>>(
    Types.newParameterizedType(List::class.java, String::class.java)
  )
  private val termListAdapter = moshi.adapter<List<LinuxTermItemDto>>(
    Types.newParameterizedType(List::class.java, LinuxTermItemDto::class.java)
  )
  private val classificationListAdapter = moshi.adapter<List<LinuxClassificationItemDto>>(
    Types.newParameterizedType(List::class.java, LinuxClassificationItemDto::class.java)
  )
  private val optionListAdapter = moshi.adapter<List<LinuxCommandOptionDto>>(
    Types.newParameterizedType(List::class.java, LinuxCommandOptionDto::class.java)
  )
  private val lineListAdapter = moshi.adapter<List<LinuxLineExplanationDto>>(
    Types.newParameterizedType(List::class.java, LinuxLineExplanationDto::class.java)
  )
  private val iqListAdapter = moshi.adapter<List<LinuxLessonInterviewQaDto>>(
    Types.newParameterizedType(List::class.java, LinuxLessonInterviewQaDto::class.java)
  )
  private val mcqListAdapter = moshi.adapter<List<LinuxLessonMcqDto>>(
    Types.newParameterizedType(List::class.java, LinuxLessonMcqDto::class.java)
  )

  @TypeConverter
  fun fromLinuxLevel(level: LinuxLevel): String = level.name

  @TypeConverter
  fun toLinuxLevel(raw: String): LinuxLevel =
    runCatching { LinuxLevel.valueOf(raw) }.getOrDefault(LinuxLevel.BEGINNER)

  @TypeConverter
  fun fromLinuxModule(module: LinuxModule): String = module.name

  @TypeConverter
  fun toLinuxModule(raw: String): LinuxModule =
    runCatching { LinuxModule.valueOf(raw) }.getOrDefault(LinuxModule.MODULE_1)

  @TypeConverter
  fun fromCompilerLanguage(lang: CompilerLanguage): String = lang.name

  @TypeConverter
  fun toCompilerLanguage(raw: String): CompilerLanguage =
    runCatching { CompilerLanguage.valueOf(raw) }.getOrDefault(CompilerLanguage.BASH)

  @TypeConverter
  fun fromLinuxProgramCategory(category: LinuxProgramCategory): String = category.name

  @TypeConverter
  fun toLinuxProgramCategory(raw: String): LinuxProgramCategory =
    runCatching { LinuxProgramCategory.valueOf(raw) }.getOrDefault(LinuxProgramCategory.BASH_AUTOMATION)

  @TypeConverter
  fun fromStringList(list: List<String>): String = stringListAdapter.toJson(list)

  @TypeConverter
  fun toStringList(json: String?): List<String> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching { stringListAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
  }

  @TypeConverter
  fun fromTermList(list: List<LinuxTermItem>): String =
    termListAdapter.toJson(list.map { LinuxTermItemDto(it.term, it.meaning) })

  @TypeConverter
  fun toTermList(json: String?): List<LinuxTermItem> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching {
      termListAdapter.fromJson(json).orEmpty().map { LinuxTermItem(it.term, it.meaning) }
    }.getOrDefault(emptyList())
  }

  @TypeConverter
  fun fromClassificationList(list: List<LinuxClassificationItem>): String =
    classificationListAdapter.toJson(list.map { LinuxClassificationItemDto(it.name, it.description) })

  @TypeConverter
  fun toClassificationList(json: String?): List<LinuxClassificationItem> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching {
      classificationListAdapter.fromJson(json).orEmpty().map { LinuxClassificationItem(it.name, it.description) }
    }.getOrDefault(emptyList())
  }

  @TypeConverter
  fun fromCommandOptionList(list: List<LinuxCommandOption>): String =
    optionListAdapter.toJson(list.map { LinuxCommandOptionDto(it.flag, it.description) })

  @TypeConverter
  fun toCommandOptionList(json: String?): List<LinuxCommandOption> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching {
      optionListAdapter.fromJson(json).orEmpty().map { LinuxCommandOption(it.flag, it.description) }
    }.getOrDefault(emptyList())
  }

  @TypeConverter
  fun fromLineList(list: List<LinuxLineExplanation>): String =
    lineListAdapter.toJson(list.map { LinuxLineExplanationDto(it.line, it.explanation) })

  @TypeConverter
  fun toLineList(json: String?): List<LinuxLineExplanation> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching {
      lineListAdapter.fromJson(json).orEmpty().map { LinuxLineExplanation(it.line, it.explanation) }
    }.getOrDefault(emptyList())
  }

  @TypeConverter
  fun fromInterviewQaList(list: List<LinuxLessonInterviewQa>): String =
    iqListAdapter.toJson(list.map { LinuxLessonInterviewQaDto(it.question, it.answer) })

  @TypeConverter
  fun toInterviewQaList(json: String?): List<LinuxLessonInterviewQa> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching {
      iqListAdapter.fromJson(json).orEmpty().map { LinuxLessonInterviewQa(it.question, it.answer) }
    }.getOrDefault(emptyList())
  }

  @TypeConverter
  fun fromMcqList(list: List<LinuxLessonMcq>): String =
    mcqListAdapter.toJson(list.map { LinuxLessonMcqDto(it.question, it.options, it.correctIndex, it.explanation) })

  @TypeConverter
  fun toMcqList(json: String?): List<LinuxLessonMcq> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching {
      mcqListAdapter.fromJson(json).orEmpty().map { LinuxLessonMcq(it.question, it.options, it.correctIndex, it.explanation) }
    }.getOrDefault(emptyList())
  }
}

@Entity(
  tableName = "linux_modules",
  indices = [Index(value = ["displayOrder"]), Index(value = ["moduleNumber"])]
)
data class LinuxModuleEntity(
  @PrimaryKey val moduleKey: LinuxModule,
  val moduleNumber: Int,
  val title: String,
  val shortLabel: String,
  val levelRangeLabel: String,
  val topicRangeLabel: String,
  val description: String,
  val displayOrder: Int,
  val accentColorHex: Long
) {
  companion object {
    fun fromDomainModule(module: LinuxModule, accentColorHex: Long = 0xFF0891B2L): LinuxModuleEntity =
      LinuxModuleEntity(
        moduleKey = module,
        moduleNumber = module.number,
        title = module.title,
        shortLabel = module.shortLabel,
        levelRangeLabel = module.levelRangeLabel,
        topicRangeLabel = module.topicRangeLabel,
        description = module.description,
        displayOrder = module.number - 1,
        accentColorHex = accentColorHex
      )
  }
}

@Entity(
  tableName = "linux_topics",
  foreignKeys = [
    ForeignKey(
      entity = LinuxModuleEntity::class,
      parentColumns = ["moduleKey"],
      childColumns = ["module"],
      onDelete = ForeignKey.CASCADE
    )
  ],
  indices = [
    Index(value = ["module"]),
    Index(value = ["level"]),
    Index(value = ["topicNumber"])
  ]
)
data class LinuxTopicEntity(
  @PrimaryKey val id: String,
  val topicNumber: Int,
  val module: LinuxModule,
  val level: LinuxLevel,
  val topicName: String,
  val introduction: String,
  val definition: String,
  val detailedExplanation: String,
  val completeConceptInfo: String,
  val importantTerminology: List<LinuxTermItem>,
  val typesAndClassifications: List<LinuxClassificationItem>,
  val workingPrinciples: String,
  val architectureSummary: String,
  val syntax: String,
  val commandDescription: String,
  val commandOptions: List<LinuxCommandOption>,
  val codeLanguage: CompilerLanguage = CompilerLanguage.BASH,
  val workingProgram: String,
  val sampleInput: String,
  val sampleStdin: String = "",
  val expectedOutput: String,
  val lineByLineExplanation: List<LinuxLineExplanation>,
  val realWorldApplications: List<String>,
  val advantages: List<String>,
  val disadvantages: List<String>,
  val commonErrors: List<String>,
  val troubleshooting: List<String>,
  val importantNotes: List<String>,
  val interviewQuestions: List<LinuxLessonInterviewQa>,
  val practiceQuestions: List<String>,
  val mcqs: List<LinuxLessonMcq>,
  val isCompleted: Boolean = false,
  val isBookmarked: Boolean = false,
  val lastOpenedAtMillis: Long = 0L
) {
  fun toDomainModel(): LinuxLesson = LinuxLesson(
    id = id,
    number = topicNumber,
    module = module,
    level = level,
    topicName = topicName,
    introduction = introduction,
    definition = definition,
    detailedExplanation = detailedExplanation,
    completeConceptInfo = completeConceptInfo,
    importantTerminology = importantTerminology,
    typesAndClassifications = typesAndClassifications,
    workingPrinciples = workingPrinciples,
    architectureSummary = architectureSummary,
    syntax = syntax,
    commandDescription = commandDescription,
    commandOptions = commandOptions,
    codeLanguage = codeLanguage,
    workingProgram = workingProgram,
    sampleInput = sampleInput,
    sampleStdin = sampleStdin,
    expectedOutput = expectedOutput,
    lineByLineExplanation = lineByLineExplanation,
    realWorldApplications = realWorldApplications,
    advantages = advantages,
    disadvantages = disadvantages,
    commonErrors = commonErrors,
    troubleshooting = troubleshooting,
    importantNotes = importantNotes,
    interviewQuestions = interviewQuestions,
    practiceQuestions = practiceQuestions,
    mcqs = mcqs
  )

  companion object {
    fun fromDomainModel(
      lesson: LinuxLesson,
      isCompleted: Boolean = false,
      isBookmarked: Boolean = false,
      lastOpenedAtMillis: Long = 0L
    ): LinuxTopicEntity = LinuxTopicEntity(
      id = lesson.id,
      topicNumber = lesson.number,
      module = lesson.module,
      level = lesson.level,
      topicName = lesson.topicName,
      introduction = lesson.introduction,
      definition = lesson.definition,
      detailedExplanation = lesson.detailedExplanation,
      completeConceptInfo = lesson.completeConceptInfo,
      importantTerminology = lesson.importantTerminology,
      typesAndClassifications = lesson.typesAndClassifications,
      workingPrinciples = lesson.workingPrinciples,
      architectureSummary = lesson.architectureSummary,
      syntax = lesson.syntax,
      commandDescription = lesson.commandDescription,
      commandOptions = lesson.commandOptions,
      codeLanguage = lesson.codeLanguage,
      workingProgram = lesson.workingProgram,
      sampleInput = lesson.sampleInput,
      sampleStdin = lesson.sampleStdin,
      expectedOutput = lesson.expectedOutput,
      lineByLineExplanation = lesson.lineByLineExplanation,
      realWorldApplications = lesson.realWorldApplications,
      advantages = lesson.advantages,
      disadvantages = lesson.disadvantages,
      commonErrors = lesson.commonErrors,
      troubleshooting = lesson.troubleshooting,
      importantNotes = lesson.importantNotes,
      interviewQuestions = lesson.interviewQuestions,
      practiceQuestions = lesson.practiceQuestions,
      mcqs = lesson.mcqs,
      isCompleted = isCompleted,
      isBookmarked = isBookmarked,
      lastOpenedAtMillis = lastOpenedAtMillis
    )
  }
}

@Entity(
  tableName = "linux_programs",
  indices = [Index(value = ["programNumber"]), Index(value = ["category"])]
)
data class LinuxProgramEntity(
  @PrimaryKey val id: String,
  val programNumber: Int,
  val title: String,
  val category: LinuxProgramCategory,
  val level: LinuxLevel,
  val language: CompilerLanguage,
  val problemDescription: String,
  val sourceCode: String,
  val sampleInput: String,
  val sampleStdin: String,
  val expectedOutput: String,
  val explanation: String,
  val isCompleted: Boolean = false
) {
  companion object {
    fun fromDomainModel(program: LinuxPracticalProgram, isCompleted: Boolean = false): LinuxProgramEntity =
      LinuxProgramEntity(
        id = program.id,
        programNumber = program.number,
        title = program.title,
        category = program.category,
        level = program.level,
        language = program.language,
        problemDescription = program.problemDescription,
        sourceCode = program.sourceCode,
        sampleInput = program.sampleInput,
        sampleStdin = program.sampleStdin,
        expectedOutput = program.expectedOutput,
        explanation = program.explanation,
        isCompleted = isCompleted
      )
  }
}

@Entity(
  tableName = "linux_projects",
  indices = [Index(value = ["projectNumber"])]
)
data class LinuxProjectEntity(
  @PrimaryKey val id: String,
  val projectNumber: Int,
  val title: String,
  val difficulty: String,
  val language: CompilerLanguage,
  val overview: String,
  val objective: String,
  val architecture: String,
  val requiredTools: List<String>,
  val sourceCode: String,
  val sampleStdin: String,
  val stepByStepExplanation: List<String>,
  val expectedResult: String,
  val realWorldApplications: List<String>,
  val isCompleted: Boolean = false
) {
  companion object {
    fun fromDomainModel(project: LinuxPracticalProject, isCompleted: Boolean = false): LinuxProjectEntity =
      LinuxProjectEntity(
        id = project.id,
        projectNumber = project.number,
        title = project.title,
        difficulty = project.difficulty,
        language = project.language,
        overview = project.overview,
        objective = project.objective,
        architecture = project.architecture,
        requiredTools = project.requiredTools,
        sourceCode = project.sourceCode,
        sampleStdin = project.sampleStdin,
        stepByStepExplanation = project.stepByStepExplanation,
        expectedResult = project.expectedResult,
        realWorldApplications = project.realWorldApplications,
        isCompleted = isCompleted
      )
  }
}

data class LinuxModuleWithTopics(
  @Embedded val module: LinuxModuleEntity,
  @Relation(
    parentColumn = "moduleKey",
    entityColumn = "module"
  )
  val topics: List<LinuxTopicEntity>
)
