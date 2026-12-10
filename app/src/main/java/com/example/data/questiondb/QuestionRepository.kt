package com.example.data.questiondb

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

data class QuestionAnswerEvaluation(
  val questionId: Int,
  val isCorrect: Boolean,
  val selectedAnswerIndex: Int,
  val correctAnswerIndex: Int,
  val correctAnswerText: String,
  val explanation: String
)

class QuestionRepository(
  private val dao: QuestionDao
) {
  private val seedMutex = Mutex()

  val allQuestions: Flow<List<Question>> = dao.getAllQuestions()
  val allSubjects: Flow<List<String>> = dao.observeSubjects()

  suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
    seedMutex.withLock {
      if (dao.getQuestionCount() == 0) {
        dao.insertQuestions(QuestionSeedData.buildInitialQuestions())
      }
    }
  }

  fun observeBySubject(subject: String): Flow<List<Question>> =
    dao.getQuestionsBySubject(subject)

  fun observeByDifficulty(difficultyLevel: DifficultyLevel): Flow<List<Question>> =
    dao.getQuestionsByDifficulty(difficultyLevel)

  fun observeFilteredQuestions(
    subject: String? = null,
    difficultyLevel: DifficultyLevel? = null,
    searchQuery: String = ""
  ): Flow<List<Question>> = dao.observeFilteredQuestions(
    subject = subject,
    difficultyLevel = difficultyLevel,
    searchQuery = searchQuery.trim()
  )

  suspend fun getQuestionById(id: Int): Question? = withContext(Dispatchers.IO) {
    dao.getQuestionById(id)
  }

  suspend fun addQuestion(
    subject: String,
    questionText: String,
    options: List<String>,
    correctAnswerIndex: Int,
    difficultyLevel: DifficultyLevel = DifficultyLevel.MEDIUM,
    explanation: String = "",
    codeSnippet: String? = null
  ): Int = withContext(Dispatchers.IO) {
    val cleanSubject = subject.trim()
    val cleanText = questionText.trim()
    val cleanOptions = options.map { it.trim() }.filter { it.isNotEmpty() }
    require(cleanSubject.isNotEmpty()) { "Subject cannot be empty." }
    require(cleanText.isNotEmpty()) { "Question text cannot be empty." }
    require(cleanOptions.size >= 2) { "At least two options are required." }

    val safeIndex = correctAnswerIndex.coerceIn(0, cleanOptions.lastIndex)
    val entity = Question(
      subject = cleanSubject,
      questionText = cleanText,
      options = cleanOptions,
      correctAnswerIndex = safeIndex,
      difficultyLevel = difficultyLevel,
      explanation = explanation.trim(),
      codeSnippet = codeSnippet?.trim()?.takeIf { it.isNotEmpty() },
      isUserCreated = true,
      createdAt = System.currentTimeMillis()
    )
    dao.insertQuestion(entity).toInt()
  }

  suspend fun updateQuestion(question: Question) = withContext(Dispatchers.IO) {
    val cleanOptions = question.options.map { it.trim() }.filter { it.isNotEmpty() }
    require(question.subject.trim().isNotEmpty()) { "Subject cannot be empty." }
    require(question.questionText.trim().isNotEmpty()) { "Question text cannot be empty." }
    require(cleanOptions.size >= 2) { "At least two options are required." }
    dao.updateQuestion(
      question.copy(
        subject = question.subject.trim(),
        questionText = question.questionText.trim(),
        options = cleanOptions,
        correctAnswerIndex = question.correctAnswerIndex.coerceIn(0, cleanOptions.lastIndex)
      )
    )
  }

  suspend fun deleteQuestion(question: Question) = withContext(Dispatchers.IO) {
    dao.deleteQuestion(question)
  }

  suspend fun deleteQuestionById(id: Int) = withContext(Dispatchers.IO) {
    dao.deleteQuestionById(id)
  }

  fun evaluateAnswer(question: Question, selectedIndex: Int): QuestionAnswerEvaluation {
    val isCorrect = question.isCorrectChoice(selectedIndex)
    return QuestionAnswerEvaluation(
      questionId = question.id,
      isCorrect = isCorrect,
      selectedAnswerIndex = selectedIndex,
      correctAnswerIndex = question.correctAnswerIndex,
      correctAnswerText = question.correctAnswerText,
      explanation = question.explanation
    )
  }
}
