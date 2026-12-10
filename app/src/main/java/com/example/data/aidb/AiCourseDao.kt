package com.example.data.aidb

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.model.AiLevel
import com.example.model.AiModule
import com.example.model.AiProgramCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface AiCourseDao {

  @Transaction
  @Query("SELECT * FROM ai_modules ORDER BY displayOrder ASC")
  fun observeModulesWithTopics(): Flow<List<AiModuleWithTopics>>

  @Query("SELECT * FROM ai_topics ORDER BY topicNumber ASC")
  fun observeAllTopics(): Flow<List<AiTopicEntity>>

  @Query("SELECT * FROM ai_topics WHERE module = :module ORDER BY topicNumber ASC")
  fun observeTopicsByModule(module: AiModule): Flow<List<AiTopicEntity>>

  @Query("SELECT * FROM ai_topics WHERE level = :level ORDER BY topicNumber ASC")
  fun observeTopicsByLevel(level: AiLevel): Flow<List<AiTopicEntity>>

  @Query("SELECT * FROM ai_topics WHERE isBookmarked = 1 ORDER BY topicNumber ASC")
  fun observeBookmarkedTopics(): Flow<List<AiTopicEntity>>

  @Query("SELECT * FROM ai_topics WHERE id = :topicId LIMIT 1")
  fun observeTopicById(topicId: String): Flow<AiTopicEntity?>

  @Query("SELECT * FROM ai_topics WHERE id = :topicId LIMIT 1")
  suspend fun getTopicById(topicId: String): AiTopicEntity?

  @Query(
    """
    SELECT * FROM ai_topics
    WHERE topicName LIKE '%' || :query || '%'
       OR introduction LIKE '%' || :query || '%'
       OR definition LIKE '%' || :query || '%'
       OR detailedExplanation LIKE '%' || :query || '%'
    ORDER BY topicNumber ASC
    """
  )
  fun searchTopics(query: String): Flow<List<AiTopicEntity>>

  @Query("SELECT * FROM ai_topics WHERE lastOpenedAtMillis > 0 ORDER BY lastOpenedAtMillis DESC LIMIT 1")
  fun observeLastOpenedTopic(): Flow<AiTopicEntity?>

  @Query("SELECT COUNT(*) FROM ai_modules")
  suspend fun getModuleCount(): Int

  @Query("SELECT COUNT(*) FROM ai_topics")
  suspend fun getTopicCount(): Int

  @Query("SELECT COUNT(*) FROM ai_programs")
  suspend fun getProgramCount(): Int

  @Query("SELECT COUNT(*) FROM ai_projects")
  suspend fun getProjectCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertModules(modules: List<AiModuleEntity>)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertTopicsIgnoreConflicts(topics: List<AiTopicEntity>)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertProgramsIgnoreConflicts(programs: List<AiProgramEntity>)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertProjectsIgnoreConflicts(projects: List<AiProjectEntity>)

  @Transaction
  suspend fun seedCatalog(
    modules: List<AiModuleEntity>,
    topics: List<AiTopicEntity>,
    programs: List<AiProgramEntity>,
    projects: List<AiProjectEntity>
  ) {
    upsertModules(modules)
    insertTopicsIgnoreConflicts(topics)
    insertProgramsIgnoreConflicts(programs)
    insertProjectsIgnoreConflicts(projects)
  }

  @Query("UPDATE ai_topics SET isCompleted = :completed WHERE id = :topicId")
  suspend fun updateTopicCompleted(topicId: String, completed: Boolean)

  @Query("UPDATE ai_topics SET isBookmarked = :bookmarked WHERE id = :topicId")
  suspend fun updateTopicBookmarked(topicId: String, bookmarked: Boolean)

  @Query("UPDATE ai_topics SET lastOpenedAtMillis = :timestampMillis WHERE id = :topicId")
  suspend fun updateLastOpenedAt(topicId: String, timestampMillis: Long)

  @Query("SELECT * FROM ai_programs ORDER BY programNumber ASC")
  fun observeAllPrograms(): Flow<List<AiProgramEntity>>

  @Query("SELECT * FROM ai_programs WHERE category = :category ORDER BY programNumber ASC")
  fun observeProgramsByCategory(category: AiProgramCategory): Flow<List<AiProgramEntity>>

  @Query("SELECT * FROM ai_programs WHERE id = :programId LIMIT 1")
  suspend fun getProgramById(programId: String): AiProgramEntity?

  @Query("UPDATE ai_programs SET isCompleted = :completed WHERE id = :programId")
  suspend fun updateProgramCompleted(programId: String, completed: Boolean)

  @Query("SELECT * FROM ai_projects ORDER BY projectNumber ASC")
  fun observeAllProjects(): Flow<List<AiProjectEntity>>

  @Query("SELECT * FROM ai_projects WHERE id = :projectId LIMIT 1")
  suspend fun getProjectById(projectId: String): AiProjectEntity?

  @Query("UPDATE ai_projects SET isCompleted = :completed WHERE id = :projectId")
  suspend fun updateProjectCompleted(projectId: String, completed: Boolean)
}
