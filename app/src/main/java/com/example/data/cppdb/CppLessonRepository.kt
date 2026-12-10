package com.example.data.cppdb

import com.example.data.CppLessonsAdvancedPart1
import com.example.data.CppLessonsAdvancedPart2
import com.example.data.CppLessonsBeginnerData
import com.example.data.CppLessonsIntermediateData
import com.example.model.CppLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class CppLessonRepository(private val cppLessonDao: CppLessonDao) {

  val tiersWithLessons: Flow<List<CppTierWithLessons>> = cppLessonDao.observeTiersWithLessons()

  val allLessons: Flow<List<CppLessonEntity>> = cppLessonDao.observeAllLessons()

  val lastOpenedLesson: Flow<CppLessonEntity?> = cppLessonDao.observeLastOpenedLesson()

  fun observeLessonsByTier(level: CppLevel): Flow<List<CppLessonEntity>> =
    cppLessonDao.observeLessonsByTier(level)

  fun observeLessonById(lessonId: String): Flow<CppLessonEntity?> =
    cppLessonDao.observeLessonById(lessonId)

  fun searchLessons(query: String): Flow<List<CppLessonEntity>> =
    cppLessonDao.searchLessons(query)

  suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
    val domainLessons = CppLessonsBeginnerData.lessons +
      CppLessonsIntermediateData.lessons +
      CppLessonsAdvancedPart1.lessons +
      CppLessonsAdvancedPart2.lessons

    if (cppLessonDao.getTierCount() < 3 || cppLessonDao.getLessonCount() < domainLessons.size) {
      val tiers = defaultTiers()
      val entities = domainLessons.map { CppLessonEntity.fromDomainModel(it) }
      cppLessonDao.seedCatalog(tiers = tiers, lessons = entities)
    }
  }

  suspend fun setLessonCompleted(lessonId: String, completed: Boolean) = withContext(Dispatchers.IO) {
    cppLessonDao.updateLessonCompleted(lessonId = lessonId, completed = completed)
  }

  suspend fun toggleLessonCompleted(lessonId: String) = withContext(Dispatchers.IO) {
    val existing = cppLessonDao.getLessonById(lessonId) ?: return@withContext
    cppLessonDao.updateLessonCompleted(lessonId = lessonId, completed = !existing.isCompleted)
  }

  suspend fun toggleLessonBookmarked(lessonId: String) = withContext(Dispatchers.IO) {
    val existing = cppLessonDao.getLessonById(lessonId) ?: return@withContext
    cppLessonDao.updateLessonBookmarked(lessonId = lessonId, bookmarked = !existing.isBookmarked)
  }

  suspend fun markLessonOpened(lessonId: String) = withContext(Dispatchers.IO) {
    cppLessonDao.updateLastOpenedAt(lessonId = lessonId, timestampMillis = System.currentTimeMillis())
  }

  companion object {
    fun defaultTiers(): List<CppTierEntity> = listOf(
      CppTierEntity(
        level = CppLevel.BEGINNER,
        title = "Beginner",
        subtitle = "Syntax, I/O, Variables, Operators, Conditionals & Loops",
        displayOrder = 0,
        accentColorHex = 0xFF059669L
      ),
      CppTierEntity(
        level = CppLevel.INTERMEDIATE,
        title = "Intermediate",
        subtitle = "Arrays, Strings, Functions, Recursion, Pointers, Structs & Classes",
        displayOrder = 1,
        accentColorHex = 0xFF2563EBL
      ),
      CppTierEntity(
        level = CppLevel.ADVANCED,
        title = "Advanced",
        subtitle = "OOP Pillars, Inheritance, Polymorphism, Templates, STL, Smart Pointers & Concurrency",
        displayOrder = 2,
        accentColorHex = 0xFF7C3AEDL
      )
    )
  }
}
