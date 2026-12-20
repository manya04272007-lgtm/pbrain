package com.example.data.quizzone

import kotlin.math.roundToInt
import kotlin.random.Random

class QuizZoneRepository(
  private val questions: List<QuizZoneQuestion> = ALL_QUESTIONS
) {

  companion object {
    const val TOPIC_ALL = "All Topics"

    val ALL_QUESTIONS: List<QuizZoneQuestion> by lazy {
      val combined = QuizZoneBankCAndCpp.cQuestions +
        QuizZoneBankCAndCpp.cppQuestions +
        QuizZoneBankJavaAndPython.javaQuestions +
        QuizZoneBankJavaAndPython.pythonQuestions +
        QuizZoneBankJsAndHtml.jsQuestions +
        QuizZoneBankJsAndHtml.htmlQuestions +
        QuizZoneBankCssAndSql.cssQuestions +
        QuizZoneBankCssAndSql.sqlQuestions +
        QuizZoneBankDbmsAndR.dbmsQuestions +
        QuizZoneBankDbmsAndR.rQuestions +
        QuizZoneBankLinuxAndDsa.linuxQuestions +
        QuizZoneBankLinuxAndDsa.dsaQuestions +
        QuizZoneBankAiAndMl.aiQuestions +
        QuizZoneBankAiAndMl.mlQuestions +
        QuizZoneBankDsAndCompFund.dataScienceQuestions +
        QuizZoneBankDsAndCompFund.computerFundamentalsQuestions +
        QuizZoneExtendedBanks.courseQuestions +
        QuizZoneInterviewCore.coreQuestions +
        QuizZoneInterviewWebDb.webDbQuestions +
        QuizZoneInterviewDataSec.dataSecQuestions +
        QuizZoneInterviewSys.sysQuestions

      val seenIds = HashSet<String>(combined.size)
      val seenTexts = HashSet<String>(combined.size)
      combined.filter { q ->
        val normText = q.questionText.trim().lowercase().replace(Regex("\\s+"), " ")
        seenIds.add(q.id) && seenTexts.add(normText)
      }
    }
  }

  private val questionById: Map<String, QuizZoneQuestion> by lazy {
    questions.associateBy { it.id }
  }

  fun allQuestions(): List<QuizZoneQuestion> = questions

  fun questionsForCategory(category: QuizZoneCategory): List<QuizZoneQuestion> =
    questions.filter { it.category == category }

  fun topicsForCategory(category: QuizZoneCategory): List<String> {
    val distinctFromBank = questions
      .asSequence()
      .filter { it.category == category }
      .map { it.topic }
      .distinct()
      .toList()
    return listOf(TOPIC_ALL) + distinctFromBank
  }

  fun countMatching(
    category: QuizZoneCategory,
    topicFilter: String = TOPIC_ALL,
    difficultyFilter: QuizZoneDifficulty? = null
  ): Int = filterPool(category, topicFilter, difficultyFilter).size

  fun selectQuizQuestions(
    category: QuizZoneCategory,
    topicFilter: String = TOPIC_ALL,
    difficultyFilter: QuizZoneDifficulty? = null,
    requestedCount: Int = 10,
    randomize: Boolean = true,
    random: Random = Random.Default,
    recentlySeenIds: Set<String> = emptySet()
  ): List<QuizZoneQuestion> {
    val pool = filterPool(category, topicFilter, difficultyFilter)
    if (pool.isEmpty() || requestedCount <= 0) return emptyList()
    val target = requestedCount.coerceIn(1, pool.size)
    val unseen = if (recentlySeenIds.isEmpty()) pool else pool.filter { it.id !in recentlySeenIds }
    val seen = if (recentlySeenIds.isEmpty()) emptyList() else pool.filter { it.id in recentlySeenIds }
    val ordered = if (randomize) {
      unseen.shuffled(random) + seen.shuffled(random)
    } else {
      unseen + seen
    }
    return ordered.take(target)
  }

  fun resolveQuestionsByIds(ids: List<String>): List<QuizZoneQuestion> =
    ids.mapNotNull { questionById[it] }

  fun recommendedDurationSeconds(questions: List<QuizZoneQuestion>): Int {
    if (questions.isEmpty()) return 300
    return questions.sumOf { it.difficulty.secondsPerQuestion }.coerceAtLeast(60)
  }

  fun evaluateQuiz(
    sessionId: String,
    category: QuizZoneCategory,
    topicFilter: String,
    difficultyFilter: QuizZoneDifficulty?,
    questions: List<QuizZoneQuestion>,
    selectedAnswers: Map<String, Int>,
    timeTakenSeconds: Int,
    timedOut: Boolean,
    completedAtMillis: Long = System.currentTimeMillis()
  ): QuizZoneResultRecord {
    var correct = 0
    var incorrect = 0
    var unanswered = 0

    val reviews = questions.mapIndexed { idx, q ->
      val rawChosen = selectedAnswers[q.id]
      val chosen = rawChosen?.takeIf { it in q.options.indices }
      when {
        chosen == null -> unanswered++
        chosen == q.correctIndex -> correct++
        else -> incorrect++
      }
      QuizZoneAnswerReview(
        questionId = q.id,
        questionNumber = idx + 1,
        questionText = q.questionText,
        codeSnippet = q.codeSnippet,
        topic = q.topic,
        difficultyLabel = q.difficulty.label,
        options = q.options,
        selectedIndex = chosen,
        correctIndex = q.correctIndex,
        explanation = q.explanation
      )
    }

    val percentage = if (questions.isEmpty()) {
      0
    } else {
      ((correct.toFloat() / questions.size.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
    }
    val feedback = performanceFeedbackFor(percentage)

    return QuizZoneResultRecord(
      sessionId = sessionId,
      categoryId = category.id,
      categoryName = category.displayName,
      topicFilter = topicFilter,
      difficultyFilterLabel = difficultyFilter?.label ?: "Mixed",
      totalQuestions = questions.size,
      correctAnswers = correct,
      incorrectAnswers = incorrect,
      unansweredCount = unanswered,
      score = correct,
      percentage = percentage,
      performanceFeedback = feedback,
      timeTakenSeconds = timeTakenSeconds.coerceAtLeast(0),
      timedOut = timedOut,
      completedAtMillis = completedAtMillis,
      reviews = reviews
    )
  }

  fun computeCategoryProgress(
    history: List<QuizZoneResultRecord>
  ): Map<QuizZoneCategory, QuizZoneCategoryProgress> {
    val grouped = history.groupBy { it.categoryId }
    return QuizZoneCategory.entries.associateWith { cat ->
      val records = grouped[cat.id].orEmpty()
      val uniqueAnswered = records
        .flatMap { rec -> rec.reviews }
        .filter { it.selectedIndex != null }
        .map { it.questionId }
        .toSet()
        .size
      QuizZoneCategoryProgress(
        category = cat,
        totalBankQuestions = questionsForCategory(cat).size,
        attemptsCount = records.size,
        bestPercentage = records.maxOfOrNull { it.percentage } ?: 0,
        latestPercentage = records.maxByOrNull { it.completedAtMillis }?.percentage,
        uniqueQuestionsAnsweredCount = uniqueAnswered
      )
    }
  }

  fun performanceFeedbackFor(percentage: Int): String = when {
    percentage >= 90 -> "Outstanding Mastery! Interview-ready command of the concepts."
    percentage >= 75 -> "Strong Performance! Great accuracy across core and tricky questions."
    percentage >= 50 -> "Good Effort! Review the missed explanations to sharpen weak areas."
    else -> "Needs Practice — Study every detailed solution below and retake the quiz."
  }

  private fun filterPool(
    category: QuizZoneCategory,
    topicFilter: String,
    difficultyFilter: QuizZoneDifficulty?
  ): List<QuizZoneQuestion> {
    return questions.filter { q ->
      q.category == category &&
        (topicFilter == TOPIC_ALL || q.topic == topicFilter) &&
        (difficultyFilter == null || q.difficulty == difficultyFilter)
    }
  }
}
