package com.example.data.interviewdb

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.model.InterviewDifficulty
import com.example.model.InterviewPrepTab
import kotlinx.coroutines.flow.Flow

@Dao
interface InterviewPrepDao {

  @Query("SELECT * FROM interview_text_questions WHERE tab = :tab ORDER BY order_index ASC")
  fun observeTextQuestionsByTab(tab: InterviewPrepTab): Flow<List<InterviewTextQuestionEntity>>

  @Query("SELECT * FROM interview_aptitude_questions ORDER BY order_index ASC")
  fun observeAptitudeQuestions(): Flow<List<InterviewAptitudeQuestionEntity>>

  @Query("SELECT * FROM interview_coding_challenges ORDER BY order_index ASC")
  fun observeCodingChallenges(): Flow<List<InterviewCodingChallengeEntity>>

  @Query("SELECT COUNT(*) FROM interview_mock_question_cache")
  fun observeCachedMockQuestionCount(): Flow<Int>

  @Query("SELECT * FROM interview_coding_output_cache")
  fun observeCodingOutputs(): Flow<List<CachedInterviewCodingOutputEntity>>

  @Query("SELECT * FROM interview_progress_cache WHERE snapshot_key = 'default' LIMIT 1")
  fun observeProgressCache(): Flow<InterviewProgressCacheEntity?>

  @Query("SELECT COUNT(*) FROM interview_text_questions")
  suspend fun countTextQuestions(): Int

  @Query("SELECT COUNT(*) FROM interview_aptitude_questions")
  suspend fun countAptitudeQuestions(): Int

  @Query("SELECT COUNT(*) FROM interview_coding_challenges")
  suspend fun countCodingChallenges(): Int

  @Query("SELECT COUNT(*) FROM interview_mock_question_cache")
  suspend fun countMockQuestions(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTextQuestions(items: List<InterviewTextQuestionEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAptitudeQuestions(items: List<InterviewAptitudeQuestionEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCodingChallenges(items: List<InterviewCodingChallengeEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertMockQuestion(item: CachedMockQuestionEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertMockQuestions(items: List<CachedMockQuestionEntity>)

  @Query(
    """
    SELECT * FROM interview_mock_question_cache
    WHERE round_type = :roundType AND difficulty = :difficulty
    ORDER BY cached_at_millis DESC
    """
  )
  suspend fun getMockQuestionsForRoundAndDifficulty(
    roundType: String,
    difficulty: InterviewDifficulty
  ): List<CachedMockQuestionEntity>

  @Query(
    """
    SELECT * FROM interview_mock_question_cache
    WHERE round_type = :roundType
    ORDER BY cached_at_millis DESC
    """
  )
  suspend fun getMockQuestionsForRound(roundType: String): List<CachedMockQuestionEntity>

  @Query("SELECT * FROM interview_mock_question_cache ORDER BY cached_at_millis DESC")
  suspend fun getAllCachedMockQuestions(): List<CachedMockQuestionEntity>

  @Query("SELECT * FROM interview_evaluation_cache WHERE cache_key = :cacheKey LIMIT 1")
  suspend fun getEvaluationByKey(cacheKey: String): CachedInterviewEvaluationEntity?

  @Query("SELECT * FROM interview_evaluation_cache WHERE question_text = :questionText ORDER BY cached_at_millis DESC LIMIT 1")
  suspend fun getLatestEvaluationForQuestion(questionText: String): CachedInterviewEvaluationEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertEvaluation(item: CachedInterviewEvaluationEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertCodingOutput(item: CachedInterviewCodingOutputEntity)

  @Query("SELECT * FROM interview_coding_output_cache WHERE challenge_id = :challengeId LIMIT 1")
  suspend fun getCodingOutput(challengeId: String): CachedInterviewCodingOutputEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertProgressCache(item: InterviewProgressCacheEntity)

  @Query("SELECT * FROM interview_progress_cache WHERE snapshot_key = 'default' LIMIT 1")
  suspend fun getProgressCache(): InterviewProgressCacheEntity?
}
