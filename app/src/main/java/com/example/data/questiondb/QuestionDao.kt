package com.example.data.questiondb

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionDao {

  @Query("SELECT * FROM questions ORDER BY created_at ASC, id ASC")
  fun getAllQuestions(): Flow<List<Question>>

  @Query("SELECT * FROM questions WHERE subject = :subject ORDER BY created_at ASC, id ASC")
  fun getQuestionsBySubject(subject: String): Flow<List<Question>>

  @Query("SELECT * FROM questions WHERE difficulty_level = :difficultyLevel ORDER BY created_at ASC, id ASC")
  fun getQuestionsByDifficulty(difficultyLevel: DifficultyLevel): Flow<List<Question>>

  @Query(
    """
    SELECT * FROM questions
    WHERE (:subject IS NULL OR subject = :subject)
      AND (:difficultyLevel IS NULL OR difficulty_level = :difficultyLevel)
      AND (
        :searchQuery = ''
        OR LOWER(question_text) LIKE '%' || LOWER(:searchQuery) || '%'
        OR LOWER(subject) LIKE '%' || LOWER(:searchQuery) || '%'
        OR LOWER(explanation) LIKE '%' || LOWER(:searchQuery) || '%'
      )
    ORDER BY created_at ASC, id ASC
    """
  )
  fun observeFilteredQuestions(
    subject: String?,
    difficultyLevel: DifficultyLevel?,
    searchQuery: String
  ): Flow<List<Question>>

  @Query("SELECT DISTINCT subject FROM questions ORDER BY subject ASC")
  fun observeSubjects(): Flow<List<String>>

  @Query("SELECT * FROM questions WHERE id = :id LIMIT 1")
  suspend fun getQuestionById(id: Int): Question?

  @Query("SELECT COUNT(*) FROM questions")
  suspend fun getQuestionCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertQuestion(question: Question): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertQuestions(questions: List<Question>): List<Long>

  @Update
  suspend fun updateQuestion(question: Question)

  @Delete
  suspend fun deleteQuestion(question: Question)

  @Query("DELETE FROM questions WHERE id = :id")
  suspend fun deleteQuestionById(id: Int)
}
