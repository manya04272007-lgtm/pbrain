package com.example.data.linuxdb

import android.content.Context
import com.example.data.LinuxCommandsData
import com.example.data.LinuxInterviewData
import com.example.data.LinuxLessonsM10Part1Data
import com.example.data.LinuxLessonsM10Part2Data
import com.example.data.LinuxLessonsM11Part1Data
import com.example.data.LinuxLessonsM11Part2Data
import com.example.data.LinuxLessonsM12Data
import com.example.data.LinuxLessonsM13Part1Data
import com.example.data.LinuxLessonsM13Part2Data
import com.example.data.LinuxLessonsM14Part1Data
import com.example.data.LinuxLessonsM14Part2Data
import com.example.data.LinuxLessonsM15Part1Data
import com.example.data.LinuxLessonsM15Part2Data
import com.example.data.LinuxLessonsM16Data
import com.example.data.LinuxLessonsM17AndExpertData
import com.example.data.LinuxLessonsM1Data
import com.example.data.LinuxLessonsM2Part1Data
import com.example.data.LinuxLessonsM2Part2Data
import com.example.data.LinuxLessonsM3Part1Data
import com.example.data.LinuxLessonsM3Part2Data
import com.example.data.LinuxLessonsM4Part1Data
import com.example.data.LinuxLessonsM4Part2Data
import com.example.data.LinuxLessonsM5Part1Data
import com.example.data.LinuxLessonsM5Part2Data
import com.example.data.LinuxLessonsM6Part1Data
import com.example.data.LinuxLessonsM6Part2Data
import com.example.data.LinuxLessonsM7Part1Data
import com.example.data.LinuxLessonsM7Part2Data
import com.example.data.LinuxLessonsM8Part1Data
import com.example.data.LinuxLessonsM8Part2Data
import com.example.data.LinuxLessonsM9Data
import com.example.data.LinuxOverviewData
import com.example.data.LinuxPracticeAndQuizData
import com.example.data.LinuxProgramsData
import com.example.data.LinuxProjectsData
import com.example.model.LinuxCommandEntry
import com.example.model.LinuxInterviewQuestion
import com.example.model.LinuxLesson
import com.example.model.LinuxLevel
import com.example.model.LinuxModule
import com.example.model.LinuxOverviewInfo
import com.example.model.LinuxPracticalProgram
import com.example.model.LinuxPracticalProject
import com.example.model.LinuxPracticeProblem
import com.example.model.LinuxQuizQuestion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

object LinuxCurriculumCatalog {
  val overviewInfo: LinuxOverviewInfo get() = LinuxOverviewData.overviewInfo

  val allLessons: List<LinuxLesson> by lazy {
    (LinuxLessonsM1Data.lessons +
      LinuxLessonsM2Part1Data.lessons +
      LinuxLessonsM2Part2Data.lessons +
      LinuxLessonsM3Part1Data.lessons +
      LinuxLessonsM3Part2Data.lessons +
      LinuxLessonsM4Part1Data.lessons +
      LinuxLessonsM4Part2Data.lessons +
      LinuxLessonsM5Part1Data.lessons +
      LinuxLessonsM5Part2Data.lessons +
      LinuxLessonsM6Part1Data.lessons +
      LinuxLessonsM6Part2Data.lessons +
      LinuxLessonsM7Part1Data.lessons +
      LinuxLessonsM7Part2Data.lessons +
      LinuxLessonsM8Part1Data.lessons +
      LinuxLessonsM8Part2Data.lessons +
      LinuxLessonsM9Data.lessons +
      LinuxLessonsM10Part1Data.lessons +
      LinuxLessonsM10Part2Data.lessons +
      LinuxLessonsM11Part1Data.lessons +
      LinuxLessonsM11Part2Data.lessons +
      LinuxLessonsM12Data.lessons +
      LinuxLessonsM13Part1Data.lessons +
      LinuxLessonsM13Part2Data.lessons +
      LinuxLessonsM14Part1Data.lessons +
      LinuxLessonsM14Part2Data.lessons +
      LinuxLessonsM15Part1Data.lessons +
      LinuxLessonsM15Part2Data.lessons +
      LinuxLessonsM16Data.lessons +
      LinuxLessonsM17AndExpertData.lessons)
      .map { lesson ->
        if (lesson.id in LinuxLessonsM17AndExpertData.promotedExpertLessonIds && lesson.level != LinuxLevel.EXPERT) {
          lesson.copy(level = LinuxLevel.EXPERT)
        } else {
          lesson
        }
      }
      .sortedBy { it.number }
  }

  val allCommands: List<LinuxCommandEntry> get() = LinuxCommandsData.commands
  val commandCategories: List<String> get() = LinuxCommandsData.categories
  val allPrograms: List<LinuxPracticalProgram> get() = LinuxProgramsData.programs
  val allProjects: List<LinuxPracticalProject> get() = LinuxProjectsData.projects
  val allPracticeProblems: List<LinuxPracticeProblem> get() = LinuxPracticeAndQuizData.practiceProblems
  val allQuizQuestions: List<LinuxQuizQuestion> get() = LinuxPracticeAndQuizData.quizQuestions
  val allInterviewQuestions: List<LinuxInterviewQuestion> get() = LinuxInterviewData.interviewQuestions
}

class LinuxCourseRepository(private val dao: LinuxCourseDao) {
  constructor(context: Context) : this(PbrainLinuxDatabase.getInstance(context).linuxCourseDao())

  private val seedMutex = Mutex()
  @Volatile
  private var seeded = false

  suspend fun ensureSeeded() {
    if (seeded) return
    seedMutex.withLock {
      if (seeded) return
      withContext(Dispatchers.IO) {
        val modules = LinuxModule.entries.map { mod ->
          LinuxModuleEntity.fromDomainModule(mod, accentHexForModule(mod))
        }
        val topics = LinuxCurriculumCatalog.allLessons.map { LinuxTopicEntity.fromDomainModel(it) }
        val programs = LinuxCurriculumCatalog.allPrograms.map { LinuxProgramEntity.fromDomainModel(it) }
        val projects = LinuxCurriculumCatalog.allProjects.map { LinuxProjectEntity.fromDomainModel(it) }
        dao.seedCatalog(modules, topics, programs, projects)
        seeded = true
      }
    }
  }

  fun observeModulesWithTopics(): Flow<List<LinuxModuleWithTopics>> = dao.observeModulesWithTopics()

  fun observeAllTopics(): Flow<List<LinuxTopicEntity>> = dao.observeAllTopics()

  fun observeTopicsByModule(module: LinuxModule): Flow<List<LinuxTopicEntity>> = dao.observeTopicsByModule(module)

  fun observeTopicsByLevel(level: LinuxLevel): Flow<List<LinuxTopicEntity>> = dao.observeTopicsByLevel(level)

  fun observeBookmarkedTopics(): Flow<List<LinuxTopicEntity>> = dao.observeBookmarkedTopics()

  fun observeTopicById(topicId: String): Flow<LinuxTopicEntity?> = dao.observeTopicById(topicId)

  fun searchTopics(query: String): Flow<List<LinuxTopicEntity>> =
    if (query.isBlank()) dao.observeAllTopics() else dao.searchTopics(query.trim())

  fun observeLastOpenedTopic(): Flow<LinuxTopicEntity?> = dao.observeLastOpenedTopic()

  suspend fun toggleTopicCompleted(topicId: String): Boolean = withContext(Dispatchers.IO) {
    ensureSeeded()
    val current = dao.getTopicById(topicId) ?: return@withContext false
    val next = !current.isCompleted
    dao.updateTopicCompleted(topicId, next)
    next
  }

  suspend fun toggleTopicBookmarked(topicId: String): Boolean = withContext(Dispatchers.IO) {
    ensureSeeded()
    val current = dao.getTopicById(topicId) ?: return@withContext false
    val next = !current.isBookmarked
    dao.updateTopicBookmarked(topicId, next)
    next
  }

  suspend fun recordTopicOpened(topicId: String, timestampMillis: Long = System.currentTimeMillis()) =
    withContext(Dispatchers.IO) {
      ensureSeeded()
      dao.updateLastOpenedAt(topicId, timestampMillis)
    }

  fun observeAllPrograms(): Flow<List<LinuxPracticalProgram>> =
    dao.observeAllPrograms().map { entities ->
      entities.map { entity ->
        LinuxPracticalProgram(
          id = entity.id,
          number = entity.programNumber,
          title = entity.title,
          category = entity.category,
          level = entity.level,
          language = entity.language,
          problemDescription = entity.problemDescription,
          sourceCode = entity.sourceCode,
          sampleInput = entity.sampleInput,
          sampleStdin = entity.sampleStdin,
          expectedOutput = entity.expectedOutput,
          explanation = entity.explanation
        )
      }
    }

  fun observeAllProgramEntities(): Flow<List<LinuxProgramEntity>> = dao.observeAllPrograms()

  suspend fun toggleProgramCompleted(programId: String): Boolean = withContext(Dispatchers.IO) {
    ensureSeeded()
    val current = dao.getProgramById(programId) ?: return@withContext false
    val next = !current.isCompleted
    dao.updateProgramCompleted(programId, next)
    next
  }

  fun observeAllProjects(): Flow<List<LinuxPracticalProject>> =
    dao.observeAllProjects().map { entities ->
      entities.map { entity ->
        LinuxPracticalProject(
          id = entity.id,
          number = entity.projectNumber,
          title = entity.title,
          difficulty = entity.difficulty,
          language = entity.language,
          overview = entity.overview,
          objective = entity.objective,
          architecture = entity.architecture,
          requiredTools = entity.requiredTools,
          sourceCode = entity.sourceCode,
          sampleStdin = entity.sampleStdin,
          stepByStepExplanation = entity.stepByStepExplanation,
          expectedResult = entity.expectedResult,
          realWorldApplications = entity.realWorldApplications
        )
      }
    }

  fun observeAllProjectEntities(): Flow<List<LinuxProjectEntity>> = dao.observeAllProjects()

  suspend fun toggleProjectCompleted(projectId: String): Boolean = withContext(Dispatchers.IO) {
    ensureSeeded()
    val current = dao.getProjectById(projectId) ?: return@withContext false
    val next = !current.isCompleted
    dao.updateProjectCompleted(projectId, next)
    next
  }

  private fun accentHexForModule(module: LinuxModule): Long = when {
    module.number <= 4 -> 0xFF0891B2L
    module.number <= 10 -> 0xFF2563EBL
    module.number <= 14 -> 0xFF7C3AEDL
    else -> 0xFF059669L
  }
}
