package com.example.data.aidb

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import androidx.room.TypeConverter
import com.example.model.AiClassificationItem
import com.example.model.AiLesson
import com.example.model.AiLessonInterviewQa
import com.example.model.AiLessonMcq
import com.example.model.AiLevel
import com.example.model.AiLineExplanation
import com.example.model.AiModule
import com.example.model.AiPracticalProject
import com.example.model.AiProgramCategory
import com.example.model.AiStructuredProgram
import com.example.model.AiTermItem
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@JsonClass(generateAdapter = true)
data class AiTermItemDto(
  val term: String,
  val meaning: String
)

@JsonClass(generateAdapter = true)
data class AiClassificationItemDto(
  val name: String,
  val description: String
)

@JsonClass(generateAdapter = true)
data class AiLineExplanationDto(
  val line: String,
  val explanation: String
)

@JsonClass(generateAdapter = true)
data class AiLessonInterviewQaDto(
  val question: String,
  val answer: String
)

@JsonClass(generateAdapter = true)
data class AiLessonMcqDto(
  val question: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
)

class AiRoomTypeConverters {
  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val stringListAdapter = moshi.adapter<List<String>>(
    Types.newParameterizedType(List::class.java, String::class.java)
  )
  private val termListAdapter = moshi.adapter<List<AiTermItemDto>>(
    Types.newParameterizedType(List::class.java, AiTermItemDto::class.java)
  )
  private val classificationListAdapter = moshi.adapter<List<AiClassificationItemDto>>(
    Types.newParameterizedType(List::class.java, AiClassificationItemDto::class.java)
  )
  private val lineListAdapter = moshi.adapter<List<AiLineExplanationDto>>(
    Types.newParameterizedType(List::class.java, AiLineExplanationDto::class.java)
  )
  private val iqListAdapter = moshi.adapter<List<AiLessonInterviewQaDto>>(
    Types.newParameterizedType(List::class.java, AiLessonInterviewQaDto::class.java)
  )
  private val mcqListAdapter = moshi.adapter<List<AiLessonMcqDto>>(
    Types.newParameterizedType(List::class.java, AiLessonMcqDto::class.java)
  )

  @TypeConverter
  fun fromAiLevel(level: AiLevel): String = level.name

  @TypeConverter
  fun toAiLevel(raw: String): AiLevel =
    runCatching { AiLevel.valueOf(raw) }.getOrDefault(AiLevel.BEGINNER)

  @TypeConverter
  fun fromAiModule(module: AiModule): String = module.name

  @TypeConverter
  fun toAiModule(raw: String): AiModule =
    runCatching { AiModule.valueOf(raw) }.getOrDefault(AiModule.MODULE_1)

  @TypeConverter
  fun fromAiProgramCategory(category: AiProgramCategory): String = category.name

  @TypeConverter
  fun toAiProgramCategory(raw: String): AiProgramCategory =
    runCatching { AiProgramCategory.valueOf(raw) }.getOrDefault(AiProgramCategory.FUNDAMENTALS_AGENTS)

  @TypeConverter
  fun fromStringList(list: List<String>): String = stringListAdapter.toJson(list)

  @TypeConverter
  fun toStringList(json: String?): List<String> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching { stringListAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
  }

  @TypeConverter
  fun fromTermList(list: List<AiTermItem>): String =
    termListAdapter.toJson(list.map { AiTermItemDto(it.term, it.meaning) })

  @TypeConverter
  fun toTermList(json: String?): List<AiTermItem> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching {
      termListAdapter.fromJson(json).orEmpty().map { AiTermItem(it.term, it.meaning) }
    }.getOrDefault(emptyList())
  }

  @TypeConverter
  fun fromClassificationList(list: List<AiClassificationItem>): String =
    classificationListAdapter.toJson(list.map { AiClassificationItemDto(it.name, it.description) })

  @TypeConverter
  fun toClassificationList(json: String?): List<AiClassificationItem> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching {
      classificationListAdapter.fromJson(json).orEmpty().map { AiClassificationItem(it.name, it.description) }
    }.getOrDefault(emptyList())
  }

  @TypeConverter
  fun fromLineList(list: List<AiLineExplanation>): String =
    lineListAdapter.toJson(list.map { AiLineExplanationDto(it.line, it.explanation) })

  @TypeConverter
  fun toLineList(json: String?): List<AiLineExplanation> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching {
      lineListAdapter.fromJson(json).orEmpty().map { AiLineExplanation(it.line, it.explanation) }
    }.getOrDefault(emptyList())
  }

  @TypeConverter
  fun fromInterviewQaList(list: List<AiLessonInterviewQa>): String =
    iqListAdapter.toJson(list.map { AiLessonInterviewQaDto(it.question, it.answer) })

  @TypeConverter
  fun toInterviewQaList(json: String?): List<AiLessonInterviewQa> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching {
      iqListAdapter.fromJson(json).orEmpty().map { AiLessonInterviewQa(it.question, it.answer) }
    }.getOrDefault(emptyList())
  }

  @TypeConverter
  fun fromMcqList(list: List<AiLessonMcq>): String =
    mcqListAdapter.toJson(list.map { AiLessonMcqDto(it.question, it.options, it.correctIndex, it.explanation) })

  @TypeConverter
  fun toMcqList(json: String?): List<AiLessonMcq> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching {
      mcqListAdapter.fromJson(json).orEmpty().map { AiLessonMcq(it.question, it.options, it.correctIndex, it.explanation) }
    }.getOrDefault(emptyList())
  }
}

@Entity(
  tableName = "ai_modules",
  indices = [Index(value = ["displayOrder"]), Index(value = ["moduleNumber"])]
)
data class AiModuleEntity(
  @PrimaryKey val moduleKey: AiModule,
  val moduleNumber: Int,
  val title: String,
  val shortLabel: String,
  val levelRangeLabel: String,
  val description: String,
  val displayOrder: Int,
  val accentColorHex: Long
) {
  companion object {
    fun fromDomainModule(module: AiModule, accentColorHex: Long = 0xFFD97706L): AiModuleEntity = AiModuleEntity(
      moduleKey = module,
      moduleNumber = module.number,
      title = module.title,
      shortLabel = module.shortLabel,
      levelRangeLabel = module.levelRangeLabel,
      description = module.description,
      displayOrder = module.number - 1,
      accentColorHex = accentColorHex
    )
  }
}

@Entity(
  tableName = "ai_topics",
  foreignKeys = [
    ForeignKey(
      entity = AiModuleEntity::class,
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
data class AiTopicEntity(
  @PrimaryKey val id: String,
  val topicNumber: Int,
  val module: AiModule,
  val level: AiLevel,
  val topicName: String,
  val introduction: String,
  val definition: String,
  val detailedExplanation: String,
  val completeConceptInfo: String,
  val importantTerminology: List<AiTermItem>,
  val typesAndClassifications: List<AiClassificationItem>,
  val workingPrinciples: String,
  val architectureComponents: String,
  val syntax: String,
  val exampleSummary: String,
  val workingProgram: String,
  val requiredLibraries: List<String>,
  val executionInstructions: String,
  val sampleInput: String,
  val sampleStdin: String = "",
  val expectedOutput: String,
  val lineByLineExplanation: List<AiLineExplanation>,
  val realWorldApplications: List<String>,
  val advantages: List<String>,
  val disadvantages: List<String>,
  val practicalUseCases: List<String>,
  val importantNotes: List<String>,
  val interviewQuestions: List<AiLessonInterviewQa>,
  val practiceQuestions: List<String>,
  val mcqs: List<AiLessonMcq>,
  val isCompleted: Boolean = false,
  val isBookmarked: Boolean = false,
  val lastOpenedAtMillis: Long = 0L
) {
  fun toDomainModel(): AiLesson = AiLesson(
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
    architectureComponents = architectureComponents,
    syntax = syntax,
    exampleSummary = exampleSummary,
    workingProgram = workingProgram,
    requiredLibraries = requiredLibraries,
    executionInstructions = executionInstructions,
    sampleInput = sampleInput,
    sampleStdin = sampleStdin,
    expectedOutput = expectedOutput,
    lineByLineExplanation = lineByLineExplanation,
    realWorldApplications = realWorldApplications,
    advantages = advantages,
    disadvantages = disadvantages,
    practicalUseCases = practicalUseCases,
    importantNotes = importantNotes,
    interviewQuestions = interviewQuestions,
    practiceQuestions = practiceQuestions,
    mcqs = mcqs
  )

  companion object {
    fun fromDomainModel(lesson: AiLesson): AiTopicEntity = AiTopicEntity(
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
      architectureComponents = lesson.architectureComponents,
      syntax = lesson.syntax,
      exampleSummary = lesson.exampleSummary,
      workingProgram = lesson.workingProgram,
      requiredLibraries = lesson.requiredLibraries,
      executionInstructions = lesson.executionInstructions,
      sampleInput = lesson.sampleInput,
      sampleStdin = lesson.sampleStdin,
      expectedOutput = lesson.expectedOutput,
      lineByLineExplanation = lesson.lineByLineExplanation,
      realWorldApplications = lesson.realWorldApplications,
      advantages = lesson.advantages,
      disadvantages = lesson.disadvantages,
      practicalUseCases = lesson.practicalUseCases,
      importantNotes = lesson.importantNotes,
      interviewQuestions = lesson.interviewQuestions,
      practiceQuestions = lesson.practiceQuestions,
      mcqs = lesson.mcqs
    )
  }
}

@Entity(
  tableName = "ai_programs",
  indices = [Index(value = ["category"]), Index(value = ["programNumber"])]
)
data class AiProgramEntity(
  @PrimaryKey val id: String,
  val programNumber: Int,
  val title: String,
  val category: AiProgramCategory,
  val difficulty: AiLevel,
  val requiredLibraries: List<String>,
  val problemDescription: String,
  val sourceCode: String,
  val executionInstructions: String,
  val requiredInput: String,
  val sampleStdin: String,
  val expectedOutput: String,
  val explanation: String,
  val isCompleted: Boolean = false
) {
  fun toDomainModel(): AiStructuredProgram = AiStructuredProgram(
    id = id,
    number = programNumber,
    title = title,
    category = category,
    difficulty = difficulty,
    requiredLibraries = requiredLibraries,
    problemDescription = problemDescription,
    sourceCode = sourceCode,
    executionInstructions = executionInstructions,
    requiredInput = requiredInput,
    sampleStdin = sampleStdin,
    expectedOutput = expectedOutput,
    explanation = explanation
  )

  companion object {
    fun fromDomainModel(program: AiStructuredProgram): AiProgramEntity = AiProgramEntity(
      id = program.id,
      programNumber = program.number,
      title = program.title,
      category = program.category,
      difficulty = program.difficulty,
      requiredLibraries = program.requiredLibraries,
      problemDescription = program.problemDescription,
      sourceCode = program.sourceCode,
      executionInstructions = program.executionInstructions,
      requiredInput = program.requiredInput,
      sampleStdin = program.sampleStdin,
      expectedOutput = program.expectedOutput,
      explanation = program.explanation
    )
  }
}

@Entity(
  tableName = "ai_projects",
  indices = [Index(value = ["projectNumber"])]
)
data class AiProjectEntity(
  @PrimaryKey val id: String,
  val projectNumber: Int,
  val title: String,
  val difficulty: String,
  val overview: String,
  val objective: String,
  val requiredTechnologies: List<String>,
  val requiredLibraries: List<String>,
  val datasetInfo: String,
  val architecture: String,
  val sourceCode: String,
  val stepByStepExplanation: List<String>,
  val sampleInput: String,
  val sampleStdin: String,
  val expectedOutput: String,
  val expectedResult: String,
  val testingInstructions: List<String>,
  val realWorldApplications: List<String>,
  val possibleImprovements: List<String>,
  val isCompleted: Boolean = false
) {
  fun toDomainModel(): AiPracticalProject = AiPracticalProject(
    id = id,
    number = projectNumber,
    title = title,
    difficulty = difficulty,
    overview = overview,
    objective = objective,
    requiredTechnologies = requiredTechnologies,
    requiredLibraries = requiredLibraries,
    datasetInfo = datasetInfo,
    architecture = architecture,
    sourceCode = sourceCode,
    stepByStepExplanation = stepByStepExplanation,
    sampleInput = sampleInput,
    sampleStdin = sampleStdin,
    expectedOutput = expectedOutput,
    expectedResult = expectedResult,
    testingInstructions = testingInstructions,
    realWorldApplications = realWorldApplications,
    possibleImprovements = possibleImprovements
  )

  companion object {
    fun fromDomainModel(project: AiPracticalProject): AiProjectEntity = AiProjectEntity(
      id = project.id,
      projectNumber = project.number,
      title = project.title,
      difficulty = project.difficulty,
      overview = project.overview,
      objective = project.objective,
      requiredTechnologies = project.requiredTechnologies,
      requiredLibraries = project.requiredLibraries,
      datasetInfo = project.datasetInfo,
      architecture = project.architecture,
      sourceCode = project.sourceCode,
      stepByStepExplanation = project.stepByStepExplanation,
      sampleInput = project.sampleInput,
      sampleStdin = project.sampleStdin,
      expectedOutput = project.expectedOutput,
      expectedResult = project.expectedResult,
      testingInstructions = project.testingInstructions,
      realWorldApplications = project.realWorldApplications,
      possibleImprovements = project.possibleImprovements
    )
  }
}

data class AiModuleWithTopics(
  @Embedded val module: AiModuleEntity,
  @Relation(
    parentColumn = "moduleKey",
    entityColumn = "module"
  )
  val topics: List<AiTopicEntity>
) {
  val sortedTopics: List<AiTopicEntity>
    get() = topics.sortedBy { it.topicNumber }

  val completedCount: Int
    get() = topics.count { it.isCompleted }

  val bookmarkedCount: Int
    get() = topics.count { it.isBookmarked }
}
