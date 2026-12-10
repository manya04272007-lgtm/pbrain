package com.example.data.linuxdb

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.model.LinuxLevel
import com.example.model.LinuxModule
import com.example.model.LinuxProgramCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface LinuxCourseDao {

  @Transaction
  @Query("SELECT * FROM linux_modules ORDER BY displayOrder ASC")
  fun observeModulesWithTopics(): Flow<List<LinuxModuleWithTopics>>

  @Query("SELECT * FROM linux_topics ORDER BY topicNumber ASC")
  fun observeAllTopics(): Flow<List<LinuxTopicEntity>>

  @Query("SELECT * FROM linux_topics WHERE module = :module ORDER BY topicNumber ASC")
  fun observeTopicsByModule(module: LinuxModule): Flow<List<LinuxTopicEntity>>

  @Query("SELECT * FROM linux_topics WHERE level = :level ORDER BY topicNumber ASC")
  fun observeTopicsByLevel(level: LinuxLevel): Flow<List<LinuxTopicEntity>>

  @Query("SELECT * FROM linux_topics WHERE isBookmarked = 1 ORDER BY topicNumber ASC")
  fun observeBookmarkedTopics(): Flow<List<LinuxTopicEntity>>

  @Query("SELECT * FROM linux_topics WHERE id = :topicId LIMIT 1")
  fun observeTopicById(topicId: String): Flow<LinuxTopicEntity?>

  @Query("SELECT * FROM linux_topics WHERE id = :topicId LIMIT 1")
  suspend fun getTopicById(topicId: String): LinuxTopicEntity?

  @Query(
    """
    SELECT * FROM linux_topics
    WHERE topicName LIKE '%' || :query || '%'
       OR syntax LIKE '%' || :query || '%'
       OR introduction LIKE '%' || :query || '%'
       OR definition LIKE '%' || :query || '%'
       OR detailedExplanation LIKE '%' || :query || '%'
       OR commandDescription LIKE '%' || :query || '%'
    ORDER BY topicNumber ASC
    """
  )
  fun searchTopics(query: String): Flow<List<LinuxTopicEntity>>

  @Query("SELECT * FROM linux_topics WHERE lastOpenedAtMillis > 0 ORDER BY lastOpenedAtMillis DESC LIMIT 1")
  fun observeLastOpenedTopic(): Flow<LinuxTopicEntity?>

  @Query("SELECT COUNT(*) FROM linux_modules")
  suspend fun getModuleCount(): Int

  @Query("SELECT COUNT(*) FROM linux_topics")
  suspend fun getTopicCount(): Int

  @Query("SELECT COUNT(*) FROM linux_programs")
  suspend fun getProgramCount(): Int

  @Query("SELECT COUNT(*) FROM linux_projects")
  suspend fun getProjectCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertModules(modules: List<LinuxModuleEntity>)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertTopicsIgnoreConflicts(topics: List<LinuxTopicEntity>)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertProgramsIgnoreConflicts(programs: List<LinuxProgramEntity>)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertProjectsIgnoreConflicts(projects: List<LinuxProjectEntity>)

  @Transaction
  suspend fun seedCatalog(
    modules: List<LinuxModuleEntity>,
    topics: List<LinuxTopicEntity>,
    programs: List<LinuxProgramEntity>,
    projects: List<LinuxProjectEntity>
  ) {
    upsertModules(modules)
    insertTopicsIgnoreConflicts(topics)
    insertProgramsIgnoreConflicts(programs)
    insertProjectsIgnoreConflicts(projects)
  }

  @Query("UPDATE linux_topics SET isCompleted = :completed WHERE id = :topicId")
  suspend fun updateTopicCompleted(topicId: String, completed: Boolean)

  @Query("UPDATE linux_topics SET isBookmarked = :bookmarked WHERE id = :topicId")
  suspend fun updateTopicBookmarked(topicId: String, bookmarked: Boolean)

  @Query("UPDATE linux_topics SET lastOpenedAtMillis = :timestampMillis WHERE id = :topicId")
  suspend fun updateLastOpenedAt(topicId: String, timestampMillis: Long)

  @Query("SELECT * FROM linux_programs ORDER BY programNumber ASC")
  fun observeAllPrograms(): Flow<List<LinuxProgramEntity>>

  @Query("SELECT * FROM linux_programs WHERE category = :category ORDER BY programNumber ASC")
  fun observeProgramsByCategory(category: LinuxProgramCategory): Flow<List<LinuxProgramEntity>>

  @Query("SELECT * FROM linux_programs WHERE id = :programId LIMIT 1")
  suspend fun getProgramById(programId: String): LinuxProgramEntity?

  @Query("UPDATE linux_programs SET isCompleted = :completed WHERE id = :programId")
  suspend fun updateProgramCompleted(programId: String, completed: Boolean)

  @Query("SELECT * FROM linux_projects ORDER BY projectNumber ASC")
  fun observeAllProjects(): Flow<List<LinuxProjectEntity>>

  @Query("SELECT * FROM linux_projects WHERE id = :projectId LIMIT 1")
  suspend fun getProjectById(projectId: String): LinuxProjectEntity?

  @Query("UPDATE linux_projects SET isCompleted = :completed WHERE id = :projectId")
  suspend fun updateProjectCompleted(projectId: String, completed: Boolean)
}
