package com.example.data.quizdb

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizDao {

  @Transaction
  @Query("SELECT * FROM quiz_questions ORDER BY createdAtMillis ASC, id ASC")
  fun observeAllQuestionsWithOptions(): Flow<List<QuizQuestionWithOptions>>

  @Transaction
  @Query("SELECT * FROM quiz_questions WHERE format = :format ORDER BY createdAtMillis ASC, id ASC")
  fun observeQuestionsByFormat(format: QuizFormat): Flow<List<QuizQuestionWithOptions>>

  @Transaction
  @Query("SELECT * FROM quiz_questions WHERE id = :questionId LIMIT 1")
  suspend fun getQuestionWithOptionsById(questionId: String): QuizQuestionWithOptions?

  @Query("SELECT COUNT(*) FROM quiz_questions")
  suspend fun getQuestionCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertQuestion(question: QuizQuestionEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertQuestions(questions: List<QuizQuestionEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOptions(options: List<QuizOptionEntity>)

  @Query("DELETE FROM quiz_options WHERE questionId = :questionId")
  suspend fun deleteOptionsForQuestion(questionId: String)

  @Query("DELETE FROM quiz_questions WHERE id = :questionId")
  suspend fun deleteQuestionById(questionId: String)

  @Transaction
  suspend fun upsertQuestionWithOptions(
    question: QuizQuestionEntity,
    options: List<QuizOptionEntity>
  ) {
    insertQuestion(question)
    deleteOptionsForQuestion(question.id)
    if (options.isNotEmpty()) {
      insertOptions(options)
    }
  }

  @Transaction
  suspend fun seedInitialQuestions(
    questions: List<QuizQuestionEntity>,
    options: List<QuizOptionEntity>
  ) {
    insertQuestions(questions)
    if (options.isNotEmpty()) {
      insertOptions(options)
    }
  }
}
