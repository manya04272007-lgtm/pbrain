package com.example.data.mcqdb

import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class TechnicalMcqRepository(
  private val dao: TechnicalMcqDao
) {
  private val seedMutex = Mutex()

  val allSubjects: Flow<List<TechnicalSubjectEntity>> = dao.observeSubjects()
  val allSubjectsWithMcqs: Flow<List<SubjectWithMcqs>> = dao.observeSubjectsWithMcqs()
  val subjectStats: Flow<List<SubjectQuestionStats>> = dao.observeSubjectStats()
  val allQuestions: Flow<List<McqQuestionWithOptions>> = dao.observeAllQuestionsWithOptions()

  suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
    seedMutex.withLock {
      if (dao.getSubjectCount() == 0 || dao.getQuestionCount() == 0) {
        val bundle = TechnicalMcqSeedData.buildSeedBundle()
        dao.seedInitialBank(
          subjects = bundle.subjects,
          questions = bundle.questions,
          options = bundle.options
        )
      }
    }
  }

  fun observeFilteredQuestions(
    subjectId: String?,
    difficulty: McqDifficulty?,
    bookmarkedOnly: Boolean,
    searchQuery: String
  ): Flow<List<McqQuestionWithOptions>> {
    return dao.observeFilteredQuestions(
      subjectId = subjectId,
      difficulty = difficulty,
      bookmarkedOnly = bookmarkedOnly,
      searchQuery = searchQuery.trim()
    )
  }

  suspend fun getQuestionById(questionId: String): McqQuestionWithOptions? =
    withContext(Dispatchers.IO) {
      dao.getQuestionWithOptionsById(questionId)
    }

  suspend fun createSubject(
    name: String,
    categoryTag: String,
    description: String
  ): String = withContext(Dispatchers.IO) {
    val cleanName = name.trim()
    require(cleanName.isNotEmpty()) { "Subject name cannot be empty." }
    val id = "sub_custom_${UUID.randomUUID().toString().take(8)}"
    val nextOrder = dao.getSubjectCount() + 1
    dao.insertSubject(
      TechnicalSubjectEntity(
        id = id,
        name = cleanName,
        categoryTag = categoryTag.trim().ifEmpty { cleanName.take(8) },
        description = description.trim(),
        displayOrder = nextOrder
      )
    )
    id
  }

  suspend fun addQuestion(
    subjectId: String,
    prompt: String,
    codeSnippet: String? = null,
    options: List<String>,
    correctIndex: Int,
    explanation: String,
    difficulty: McqDifficulty = McqDifficulty.MEDIUM
  ): String = withContext(Dispatchers.IO) {
    val cleanPrompt = prompt.trim()
    val cleanOptions = options.map { it.trim() }.filter { it.isNotEmpty() }
    require(cleanPrompt.isNotEmpty()) { "Question prompt cannot be empty." }
    require(cleanOptions.size >= 2) { "At least two answer options are required." }

    val safeCorrectIndex = correctIndex.coerceIn(0, cleanOptions.lastIndex)
    val id = "mcq_custom_${UUID.randomUUID().toString().take(8)}"
    val entity = McqQuestionEntity(
      id = id,
      subjectId = subjectId,
      prompt = cleanPrompt,
      codeSnippet = codeSnippet?.trim()?.takeIf { it.isNotEmpty() },
      explanation = explanation.trim().ifEmpty { "Review the selected concept carefully." },
      difficulty = difficulty,
      isBookmarked = false,
      timesAttempted = 0,
      timesCorrect = 0,
      isUserCreated = true,
      createdAtMillis = System.currentTimeMillis()
    )
    val optionEntities = cleanOptions.mapIndexed { idx, optionText ->
      McqOptionEntity(
        questionId = id,
        optionIndex = idx,
        optionText = optionText,
        isCorrect = (idx == safeCorrectIndex)
      )
    }
    dao.upsertQuestionWithOptions(entity, optionEntities)
    id
  }

  suspend fun updateQuestion(
    questionId: String,
    subjectId: String,
    prompt: String,
    codeSnippet: String? = null,
    options: List<String>,
    correctIndex: Int,
    explanation: String,
    difficulty: McqDifficulty
  ) = withContext(Dispatchers.IO) {
    val existing = dao.getQuestionWithOptionsById(questionId)
      ?: throw IllegalArgumentException("Question not found: $questionId")

    val cleanPrompt = prompt.trim()
    val cleanOptions = options.map { it.trim() }.filter { it.isNotEmpty() }
    require(cleanPrompt.isNotEmpty()) { "Question prompt cannot be empty." }
    require(cleanOptions.size >= 2) { "At least two answer options are required." }

    val safeCorrectIndex = correctIndex.coerceIn(0, cleanOptions.lastIndex)
    val updatedEntity = existing.question.copy(
      subjectId = subjectId,
      prompt = cleanPrompt,
      codeSnippet = codeSnippet?.trim()?.takeIf { it.isNotEmpty() },
      explanation = explanation.trim().ifEmpty { existing.question.explanation },
      difficulty = difficulty
    )
    val updatedOptions = cleanOptions.mapIndexed { idx, optionText ->
      McqOptionEntity(
        questionId = questionId,
        optionIndex = idx,
        optionText = optionText,
        isCorrect = (idx == safeCorrectIndex)
      )
    }
    dao.upsertQuestionWithOptions(updatedEntity, updatedOptions)
  }

  suspend fun deleteQuestion(questionId: String) = withContext(Dispatchers.IO) {
    dao.deleteQuestionById(questionId)
  }

  suspend fun deleteSubject(subjectId: String) = withContext(Dispatchers.IO) {
    dao.deleteSubjectById(subjectId)
  }

  suspend fun toggleBookmark(questionId: String, bookmarked: Boolean) = withContext(Dispatchers.IO) {
    dao.setBookmarked(questionId, bookmarked)
  }

  fun evaluateAnswer(
    item: McqQuestionWithOptions,
    selectedOptionIndex: Int
  ): McqAnswerResult {
    val sorted = item.sortedOptions
    val correctIndex = sorted.indexOfFirst { it.isCorrect }
    val selectedOption = sorted.getOrNull(selectedOptionIndex)
    val correctOption = sorted.getOrNull(correctIndex)
    val isCorrect = selectedOption?.isCorrect == true

    return McqAnswerResult(
      questionId = item.question.id,
      isCorrect = isCorrect,
      selectedOptionIndex = selectedOptionIndex,
      correctOptionIndex = correctIndex,
      correctOptionText = correctOption?.optionText ?: "",
      explanation = item.question.explanation
    )
  }

  suspend fun submitAndRecordAnswer(
    item: McqQuestionWithOptions,
    selectedOptionIndex: Int
  ): McqAnswerResult {
    val result = evaluateAnswer(item, selectedOptionIndex)
    withContext(Dispatchers.IO) {
      dao.recordAttempt(
        questionId = item.question.id,
        correctIncrement = if (result.isCorrect) 1 else 0
      )
    }
    return result
  }
}
