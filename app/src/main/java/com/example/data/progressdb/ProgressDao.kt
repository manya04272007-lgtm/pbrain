package com.example.data.progressdb

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {

  @Query("SELECT * FROM completed_topics ORDER BY completedAtMillis DESC, topicKey ASC")
  fun observeCompletedTopics(): Flow<List<CompletedTopicEntity>>

  @Query("SELECT * FROM completed_topics WHERE targetType = :targetType ORDER BY completedAtMillis DESC")
  fun observeCompletedTopicsByType(targetType: ProgressTargetType): Flow<List<CompletedTopicEntity>>

  @Query("SELECT * FROM completed_topics WHERE parentId = :parentId ORDER BY completedAtMillis DESC")
  fun observeCompletedTopicsForParent(parentId: String): Flow<List<CompletedTopicEntity>>

  @Query("SELECT * FROM quiz_scores ORDER BY lastAttemptAtMillis DESC, quizKey ASC")
  fun observeQuizScores(): Flow<List<QuizScoreEntity>>

  @Query("SELECT * FROM quiz_scores WHERE targetType = :targetType ORDER BY lastAttemptAtMillis DESC")
  fun observeQuizScoresByType(targetType: ProgressTargetType): Flow<List<QuizScoreEntity>>

  @Query("SELECT * FROM completed_topics WHERE topicKey = :topicKey LIMIT 1")
  suspend fun getCompletedTopicByKey(topicKey: String): CompletedTopicEntity?

  @Query("SELECT * FROM quiz_scores WHERE quizKey = :quizKey LIMIT 1")
  suspend fun getQuizScoreByKey(quizKey: String): QuizScoreEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertCompletedTopic(entity: CompletedTopicEntity)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertCompletedTopicsIgnore(entities: List<CompletedTopicEntity>)

  @Query("DELETE FROM completed_topics WHERE topicKey = :topicKey")
  suspend fun deleteCompletedTopicByKey(topicKey: String)

  @Query("DELETE FROM completed_topics")
  suspend fun clearCompletedTopics()

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertQuizScore(entity: QuizScoreEntity)

  @Query("DELETE FROM quiz_scores")
  suspend fun clearQuizScores()

  @Query("SELECT COUNT(*) FROM progress_seed_markers WHERE id = :markerId")
  suspend fun hasSeedMarker(
    markerId: String = ProgressSeedMarkerEntity.INITIAL_SEED_MARKER_ID
  ): Int

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertSeedMarker(marker: ProgressSeedMarkerEntity)

  @Transaction
  suspend fun seedInitialDefaultsIfNeeded(initialTopics: List<CompletedTopicEntity>) {
    if (hasSeedMarker() > 0) return
    insertSeedMarker(ProgressSeedMarkerEntity())
    if (initialTopics.isNotEmpty()) {
      insertCompletedTopicsIgnore(initialTopics)
    }
  }
}
