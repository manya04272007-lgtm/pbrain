package com.example.data.mindfresh.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.model.MindFreshCategory
import com.example.model.MindFreshDifficulty
import kotlinx.coroutines.flow.Flow

@Dao
interface MindFreshDao {

  @Query("SELECT * FROM mind_fresh_questions WHERE category = :category ORDER BY order_index ASC")
  fun observeQuestionsByCategory(category: MindFreshCategory): Flow<List<MindFreshQuestionEntity>>

  @Query("SELECT * FROM mind_fresh_category_cache ORDER BY category_name ASC")
  fun observeCategoryCacheMeta(): Flow<List<MindFreshCategoryCacheEntity>>

  @Query("SELECT * FROM mind_fresh_category_cache WHERE category_name = :categoryName LIMIT 1")
  suspend fun getCategoryCacheMeta(categoryName: String): MindFreshCategoryCacheEntity?

  @Query(
    """
    SELECT COUNT(*) FROM mind_fresh_questions
    WHERE category = :category
      AND (:difficulty IS NULL OR difficulty = :difficulty)
    """
  )
  suspend fun countQuestions(category: MindFreshCategory, difficulty: MindFreshDifficulty?): Int

  @Query("SELECT COUNT(*) FROM mind_fresh_questions WHERE category = :category")
  suspend fun countCategoryQuestions(category: MindFreshCategory): Int

  @Query(
    """
    SELECT * FROM mind_fresh_questions
    WHERE category = :category
      AND (:difficulty IS NULL OR difficulty = :difficulty)
    ORDER BY order_index ASC
    LIMIT :limit OFFSET :offset
    """
  )
  suspend fun getPagedQuestions(
    category: MindFreshCategory,
    difficulty: MindFreshDifficulty?,
    limit: Int,
    offset: Int
  ): List<MindFreshQuestionEntity>

  @Query(
    """
    SELECT * FROM mind_fresh_questions
    WHERE category = :category
      AND (:difficulty IS NULL OR difficulty = :difficulty)
    ORDER BY order_index ASC
    """
  )
  suspend fun getQuestionsForCategory(
    category: MindFreshCategory,
    difficulty: MindFreshDifficulty?
  ): List<MindFreshQuestionEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertQuestions(questions: List<MindFreshQuestionEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertCategoryCacheMeta(meta: MindFreshCategoryCacheEntity)

  @Query("DELETE FROM mind_fresh_questions WHERE category = :category")
  suspend fun deleteQuestionsByCategory(category: MindFreshCategory)

  @Transaction
  suspend fun replaceCategoryQuestions(
    category: MindFreshCategory,
    meta: MindFreshCategoryCacheEntity,
    questions: List<MindFreshQuestionEntity>
  ) {
    deleteQuestionsByCategory(category)
    insertQuestions(questions)
    upsertCategoryCacheMeta(meta)
  }

  @Query("SELECT * FROM mind_fresh_progress_snapshot WHERE snapshot_key = 'default' LIMIT 1")
  fun observeProgressSnapshot(): Flow<MindFreshProgressCacheEntity?>

  @Query("SELECT * FROM mind_fresh_progress_snapshot WHERE snapshot_key = 'default' LIMIT 1")
  suspend fun getProgressSnapshot(): MindFreshProgressCacheEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertProgressSnapshot(snapshot: MindFreshProgressCacheEntity)
}
