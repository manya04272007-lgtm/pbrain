package com.example.data.mcqdb

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TechnicalMcqDao {

  @Query("SELECT * FROM technical_subjects ORDER BY displayOrder ASC, name ASC")
  fun observeSubjects(): Flow<List<TechnicalSubjectEntity>>

  @Transaction
  @Query("SELECT * FROM technical_subjects ORDER BY displayOrder ASC, name ASC")
  fun observeSubjectsWithMcqs(): Flow<List<SubjectWithMcqs>>

  @Query(
    """
    SELECT subjectId,
           COUNT(*) AS totalQuestions,
           COALESCE(SUM(timesAttempted), 0) AS totalAttempted,
           COALESCE(SUM(timesCorrect), 0) AS totalCorrect
    FROM mcq_questions
    GROUP BY subjectId
    """
  )
  fun observeSubjectStats(): Flow<List<SubjectQuestionStats>>

  @Transaction
  @Query("SELECT * FROM mcq_questions ORDER BY createdAtMillis ASC, id ASC")
  fun observeAllQuestionsWithOptions(): Flow<List<McqQuestionWithOptions>>

  @Transaction
  @Query(
    """
    SELECT * FROM mcq_questions
    WHERE (:subjectId IS NULL OR subjectId = :subjectId)
      AND (:difficulty IS NULL OR difficulty = :difficulty)
      AND (:bookmarkedOnly = 0 OR isBookmarked = 1)
      AND (
        :searchQuery = ''
        OR LOWER(prompt) LIKE '%' || LOWER(:searchQuery) || '%'
        OR LOWER(explanation) LIKE '%' || LOWER(:searchQuery) || '%'
      )
    ORDER BY createdAtMillis ASC, id ASC
    """
  )
  fun observeFilteredQuestions(
    subjectId: String?,
    difficulty: McqDifficulty?,
    bookmarkedOnly: Boolean,
    searchQuery: String
  ): Flow<List<McqQuestionWithOptions>>

  @Transaction
  @Query("SELECT * FROM mcq_questions WHERE id = :questionId LIMIT 1")
  suspend fun getQuestionWithOptionsById(questionId: String): McqQuestionWithOptions?

  @Query("SELECT COUNT(*) FROM technical_subjects")
  suspend fun getSubjectCount(): Int

  @Query("SELECT COUNT(*) FROM mcq_questions")
  suspend fun getQuestionCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSubject(subject: TechnicalSubjectEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSubjects(subjects: List<TechnicalSubjectEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertQuestion(question: McqQuestionEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertQuestions(questions: List<McqQuestionEntity>)

  @Update
  suspend fun updateQuestion(question: McqQuestionEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOptions(options: List<McqOptionEntity>)

  @Query("DELETE FROM mcq_options WHERE questionId = :questionId")
  suspend fun deleteOptionsForQuestion(questionId: String)

  @Query("DELETE FROM mcq_questions WHERE id = :questionId")
  suspend fun deleteQuestionById(questionId: String)

  @Query("DELETE FROM technical_subjects WHERE id = :subjectId")
  suspend fun deleteSubjectById(subjectId: String)

  @Query("UPDATE mcq_questions SET isBookmarked = :bookmarked WHERE id = :questionId")
  suspend fun setBookmarked(questionId: String, bookmarked: Boolean)

  @Query(
    """
    UPDATE mcq_questions
    SET timesAttempted = timesAttempted + 1,
        timesCorrect = timesCorrect + :correctIncrement
    WHERE id = :questionId
    """
  )
  suspend fun recordAttempt(questionId: String, correctIncrement: Int)

  @Transaction
  suspend fun upsertQuestionWithOptions(
    question: McqQuestionEntity,
    options: List<McqOptionEntity>
  ) {
    insertQuestion(question)
    deleteOptionsForQuestion(question.id)
    if (options.isNotEmpty()) {
      insertOptions(options)
    }
  }

  @Transaction
  suspend fun seedInitialBank(
    subjects: List<TechnicalSubjectEntity>,
    questions: List<McqQuestionEntity>,
    options: List<McqOptionEntity>
  ) {
    if (subjects.isNotEmpty()) {
      insertSubjects(subjects)
    }
    if (questions.isNotEmpty()) {
      insertQuestions(questions)
    }
    if (options.isNotEmpty()) {
      insertOptions(options)
    }
  }
}
