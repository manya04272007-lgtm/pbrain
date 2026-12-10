package com.example.data.quizdb

import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

data class QuizAnswerEvaluation(
  val isCorrect: Boolean,
  val expectedAnswer: String,
  val explanation: String
)

class QuizRepository(private val quizDao: QuizDao) {

  val allQuestions: Flow<List<QuizQuestionWithOptions>> =
    quizDao.observeAllQuestionsWithOptions()

  fun observeQuestions(
    mode: String,
    formatFilter: QuizFormat? = null
  ): Flow<List<QuizQuestionWithOptions>> {
    return allQuestions.map { items ->
      val byFormat = if (formatFilter != null) {
        items.filter { it.question.format == formatFilter }
      } else {
        items
      }
      // Prioritize items matching the selected Quiz Zone mode while keeping full variety
      byFormat.sortedByDescending { it.question.mode == mode }
    }
  }

  suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
    if (quizDao.getQuestionCount() == 0) {
      val seeds = QuizSeedData.buildSeedEntries()
      quizDao.seedInitialQuestions(
        questions = seeds.map { it.question },
        options = seeds.flatMap { it.options }
      )
    }
  }

  suspend fun addQuestion(
    topic: String,
    mode: String,
    format: QuizFormat,
    prompt: String,
    codeSnippet: String?,
    options: List<String>,
    correctIndex: Int,
    fillBlankAnswer: String,
    explanation: String,
    difficulty: String = "Medium"
  ): String = withContext(Dispatchers.IO) {
    val id = "user_${UUID.randomUUID()}"
    val cleanTopic = topic.trim().ifBlank { "General Programming" }
    val cleanPrompt = prompt.trim()
    val cleanCode = codeSnippet?.trim()?.takeIf { it.isNotEmpty() }
    val cleanExplanation = explanation.trim().ifBlank { "Stored in Pbrain local Room quiz bank." }

    val canonicalCorrect = when (format) {
      QuizFormat.FILL_IN_THE_BLANK -> fillBlankAnswer.trim()
      QuizFormat.MULTIPLE_CHOICE, QuizFormat.CODE_DEBUGGING -> {
        options.getOrElse(correctIndex) { options.firstOrNull().orEmpty() }.trim()
      }
    }

    val entity = QuizQuestionEntity(
      id = id,
      topic = cleanTopic,
      mode = mode,
      format = format,
      prompt = cleanPrompt,
      codeSnippet = cleanCode,
      correctAnswerText = canonicalCorrect,
      explanation = cleanExplanation,
      difficulty = difficulty,
      isUserCreated = true,
      createdAtMillis = System.currentTimeMillis()
    )

    val optionEntities = if (format == QuizFormat.FILL_IN_THE_BLANK) {
      emptyList()
    } else {
      options.mapIndexed { idx, opt ->
        QuizOptionEntity(
          questionId = id,
          optionIndex = idx,
          optionText = opt.trim(),
          isCorrect = idx == correctIndex
        )
      }
    }

    quizDao.upsertQuestionWithOptions(entity, optionEntities)
    id
  }

  suspend fun deleteQuestion(questionId: String) = withContext(Dispatchers.IO) {
    quizDao.deleteQuestionById(questionId)
  }

  fun evaluateAnswer(
    item: QuizQuestionWithOptions,
    selectedOptionIndex: Int? = null,
    typedAnswer: String = ""
  ): QuizAnswerEvaluation {
    val q = item.question
    return when (q.format) {
      QuizFormat.MULTIPLE_CHOICE, QuizFormat.CODE_DEBUGGING -> {
        val sorted = item.sortedOptions
        val selectedOpt = selectedOptionIndex?.let { sorted.getOrNull(it) }
        val correctOpt = sorted.firstOrNull { it.isCorrect }
        val isRight = selectedOpt?.isCorrect == true
        QuizAnswerEvaluation(
          isCorrect = isRight,
          expectedAnswer = correctOpt?.optionText ?: q.correctAnswerText,
          explanation = q.explanation
        )
      }

      QuizFormat.FILL_IN_THE_BLANK -> {
        val normalizedInput = typedAnswer.trim()
        val validAnswers = buildList {
          add(q.correctAnswerText.trim())
          if (q.acceptedAliases.isNotBlank()) {
            q.acceptedAliases.split("|").map { it.trim() }.filter { it.isNotEmpty() }.forEach(::add)
          }
        }
        val isRight = normalizedInput.isNotEmpty() &&
          validAnswers.any { it.equals(normalizedInput, ignoreCase = true) }
        QuizAnswerEvaluation(
          isCorrect = isRight,
          expectedAnswer = q.correctAnswerText,
          explanation = q.explanation
        )
      }
    }
  }
}
