package com.example.data.cppdb

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.model.CppLevel
import kotlinx.coroutines.flow.Flow

@Dao
interface CppLessonDao {

  @Transaction
  @Query("SELECT * FROM cpp_tiers ORDER BY displayOrder ASC")
  fun observeTiersWithLessons(): Flow<List<CppTierWithLessons>>

  @Query(
    """
    SELECT * FROM cpp_lessons
    ORDER BY CASE tierLevel
      WHEN 'BEGINNER' THEN 0
      WHEN 'INTERMEDIATE' THEN 1
      ELSE 2
    END ASC, lessonNumber ASC
    """
  )
  fun observeAllLessons(): Flow<List<CppLessonEntity>>

  @Query("SELECT * FROM cpp_lessons WHERE tierLevel = :level ORDER BY lessonNumber ASC")
  fun observeLessonsByTier(level: CppLevel): Flow<List<CppLessonEntity>>

  @Query("SELECT * FROM cpp_lessons WHERE id = :lessonId LIMIT 1")
  fun observeLessonById(lessonId: String): Flow<CppLessonEntity?>

  @Query("SELECT * FROM cpp_lessons WHERE id = :lessonId LIMIT 1")
  suspend fun getLessonById(lessonId: String): CppLessonEntity?

  @Query(
    """
    SELECT * FROM cpp_lessons
    WHERE topicName LIKE '%' || :query || '%'
       OR introduction LIKE '%' || :query || '%'
       OR definition LIKE '%' || :query || '%'
    ORDER BY CASE tierLevel
      WHEN 'BEGINNER' THEN 0
      WHEN 'INTERMEDIATE' THEN 1
      ELSE 2
    END ASC, lessonNumber ASC
    """
  )
  fun searchLessons(query: String): Flow<List<CppLessonEntity>>

  @Query("SELECT * FROM cpp_lessons WHERE lastOpenedAtMillis > 0 ORDER BY lastOpenedAtMillis DESC LIMIT 1")
  fun observeLastOpenedLesson(): Flow<CppLessonEntity?>

  @Query("SELECT COUNT(*) FROM cpp_lessons")
  suspend fun getLessonCount(): Int

  @Query("SELECT COUNT(*) FROM cpp_tiers")
  suspend fun getTierCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertTiers(tiers: List<CppTierEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertLessons(lessons: List<CppLessonEntity>)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertLessonsIgnoreConflicts(lessons: List<CppLessonEntity>)

  @Transaction
  suspend fun seedCatalog(tiers: List<CppTierEntity>, lessons: List<CppLessonEntity>) {
    upsertTiers(tiers)
    insertLessonsIgnoreConflicts(lessons)
  }

  @Query("UPDATE cpp_lessons SET isCompleted = :completed WHERE id = :lessonId")
  suspend fun updateLessonCompleted(lessonId: String, completed: Boolean)

  @Query("UPDATE cpp_lessons SET isBookmarked = :bookmarked WHERE id = :lessonId")
  suspend fun updateLessonBookmarked(lessonId: String, bookmarked: Boolean)

  @Query("UPDATE cpp_lessons SET lastOpenedAtMillis = :timestampMillis WHERE id = :lessonId")
  suspend fun updateLastOpenedAt(lessonId: String, timestampMillis: Long)
}
