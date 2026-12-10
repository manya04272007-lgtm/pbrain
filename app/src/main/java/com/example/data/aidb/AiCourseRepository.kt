package com.example.data.aidb

import com.example.data.AiLessonsM10M11Data
import com.example.data.AiLessonsM12M13Data
import com.example.data.AiLessonsM14M15Data
import com.example.data.AiLessonsM1M2Data
import com.example.data.AiLessonsM3M4Data
import com.example.data.AiLessonsM5Data
import com.example.data.AiLessonsM6Data
import com.example.data.AiLessonsM7Data
import com.example.data.AiLessonsM8Data
import com.example.data.AiLessonsM9Data
import com.example.data.AiProgramsData
import com.example.data.AiProjectsData
import com.example.model.AiLesson
import com.example.model.AiLevel
import com.example.model.AiModule
import com.example.model.AiProgramCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class AiCourseRepository(private val aiCourseDao: AiCourseDao) {

  val modulesWithTopics: Flow<List<AiModuleWithTopics>> = aiCourseDao.observeModulesWithTopics()

  val allTopics: Flow<List<AiTopicEntity>> = aiCourseDao.observeAllTopics()

  val bookmarkedTopics: Flow<List<AiTopicEntity>> = aiCourseDao.observeBookmarkedTopics()

  val lastOpenedTopic: Flow<AiTopicEntity?> = aiCourseDao.observeLastOpenedTopic()

  val allPrograms: Flow<List<AiProgramEntity>> = aiCourseDao.observeAllPrograms()

  val allProjects: Flow<List<AiProjectEntity>> = aiCourseDao.observeAllProjects()

  fun observeTopicsByModule(module: AiModule): Flow<List<AiTopicEntity>> =
    aiCourseDao.observeTopicsByModule(module)

  fun observeTopicsByLevel(level: AiLevel): Flow<List<AiTopicEntity>> =
    aiCourseDao.observeTopicsByLevel(level)

  fun observeTopicById(topicId: String): Flow<AiTopicEntity?> =
    aiCourseDao.observeTopicById(topicId)

  fun searchTopics(query: String): Flow<List<AiTopicEntity>> =
    aiCourseDao.searchTopics(query)

  fun observeProgramsByCategory(category: AiProgramCategory): Flow<List<AiProgramEntity>> =
    aiCourseDao.observeProgramsByCategory(category)

  suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
    val domainLessons = allCurriculumLessons()
    val domainPrograms = AiProgramsData.programs
    val domainProjects = AiProjectsData.projects

    val needsSeed = aiCourseDao.getModuleCount() < AiModule.entries.size ||
      aiCourseDao.getTopicCount() < domainLessons.size ||
      aiCourseDao.getProgramCount() < domainPrograms.size ||
      aiCourseDao.getProjectCount() < domainProjects.size

    if (needsSeed) {
      aiCourseDao.seedCatalog(
        modules = defaultModuleEntities(),
        topics = domainLessons.map { AiTopicEntity.fromDomainModel(it) },
        programs = domainPrograms.map { AiProgramEntity.fromDomainModel(it) },
        projects = domainProjects.map { AiProjectEntity.fromDomainModel(it) }
      )
    }
  }

  suspend fun setTopicCompleted(topicId: String, completed: Boolean) = withContext(Dispatchers.IO) {
    aiCourseDao.updateTopicCompleted(topicId = topicId, completed = completed)
  }

  suspend fun toggleTopicCompleted(topicId: String) = withContext(Dispatchers.IO) {
    val existing = aiCourseDao.getTopicById(topicId) ?: return@withContext
    aiCourseDao.updateTopicCompleted(topicId = topicId, completed = !existing.isCompleted)
  }

  suspend fun toggleTopicBookmarked(topicId: String) = withContext(Dispatchers.IO) {
    val existing = aiCourseDao.getTopicById(topicId) ?: return@withContext
    aiCourseDao.updateTopicBookmarked(topicId = topicId, bookmarked = !existing.isBookmarked)
  }

  suspend fun markTopicOpened(topicId: String) = withContext(Dispatchers.IO) {
    aiCourseDao.updateLastOpenedAt(topicId = topicId, timestampMillis = System.currentTimeMillis())
  }

  suspend fun toggleProgramCompleted(programId: String) = withContext(Dispatchers.IO) {
    val existing = aiCourseDao.getProgramById(programId) ?: return@withContext
    aiCourseDao.updateProgramCompleted(programId = programId, completed = !existing.isCompleted)
  }

  suspend fun toggleProjectCompleted(projectId: String) = withContext(Dispatchers.IO) {
    val existing = aiCourseDao.getProjectById(projectId) ?: return@withContext
    aiCourseDao.updateProjectCompleted(projectId = projectId, completed = !existing.isCompleted)
  }

  companion object {
    fun allCurriculumLessons(): List<AiLesson> = (
      AiLessonsM1M2Data.lessons +
        AiLessonsM3M4Data.lessons +
        AiLessonsM5Data.lessons +
        AiLessonsM6Data.lessons +
        AiLessonsM7Data.lessons +
        AiLessonsM8Data.lessons +
        AiLessonsM9Data.lessons +
        AiLessonsM10M11Data.lessons +
        AiLessonsM12M13Data.lessons +
        AiLessonsM14M15Data.lessons
      ).sortedBy { it.number }

    fun defaultModuleEntities(): List<AiModuleEntity> {
      val palette = listOf(
        0xFFD97706L,
        0xFF2563EBL,
        0xFF059669L,
        0xFF7C3AEDL,
        0xFF0284C7L,
        0xFFE11D48L,
        0xFF4F46E5L,
        0xFF0D9488L,
        0xFFB45309L,
        0xFF9333EAL,
        0xFF0369A1L,
        0xFF15803DL,
        0xFFBE123CL,
        0xFF1D4ED8L,
        0xFF0F172AL
      )
      return AiModule.entries.mapIndexed { idx, mod ->
        AiModuleEntity.fromDomainModule(
          module = mod,
          accentColorHex = palette[idx % palette.size]
        )
      }
    }
  }
}
