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

  private val browseCategoryByQuestionId: Map<String, QuizZoneBrowseCategory> by lazy {
    questions.associate { it.id to QuizZoneBrowseCategory.classify(it) }
  }

  fun allQuestions(): List<QuizZoneQuestion> = questions

  fun browseCategoryFor(question: QuizZoneQuestion): QuizZoneBrowseCategory =
    browseCategoryByQuestionId[question.id] ?: QuizZoneBrowseCategory.classify(question)

  fun questionsForCategory(category: QuizZoneCategory): List<QuizZoneQuestion> =
    questions.filter { it.category == category }

  fun questionsForBrowseCategory(browseCategory: QuizZoneBrowseCategory): List<QuizZoneQuestion> =
    if (browseCategory.isAll) questions
    else questions.filter { browseCategoryFor(it) == browseCategory }

  fun topicsForCategory(category: QuizZoneCategory): List<String> =
    deduplicateTopics(questions.asSequence().filter { it.category == category }.map { it.topic })

  fun topicsForBrowseCategory(browseCategory: QuizZoneBrowseCategory): List<String> {
    val source = questionsForBrowseCategory(browseCategory)
    return deduplicateTopics(source.asSequence().map { it.topic })
  }

  fun resolveTopicMatch(rawTopic: String?, availableTopics: List<String>): String {
    val trimmed = rawTopic?.trim().orEmpty()
    if (trimmed.isEmpty() || normalizeTopicKey(trimmed) == normalizeTopicKey(TOPIC_ALL)) {
      return TOPIC_ALL
    }
    availableTopics.firstOrNull { it == trimmed }?.let { return it }
    val targetKey = normalizeTopicKey(trimmed)
    return availableTopics.firstOrNull { normalizeTopicKey(it) == targetKey } ?: TOPIC_ALL
  }

  fun countMatching(
    category: QuizZoneCategory,
    topicFilter: String = TOPIC_ALL,
    difficultyFilter: QuizZoneDifficulty? = null,
    searchQuery: String = ""
  ): Int = filterPool(category, topicFilter, difficultyFilter, searchQuery).size

  fun filterQuestions(
    browseCategory: QuizZoneBrowseCategory,
    topicFilter: String = TOPIC_ALL,
    difficultyFilter: QuizZoneDifficulty? = null,
    searchQuery: String = ""
  ): List<QuizZoneQuestion> {
    val pool = questionsForBrowseCategory(browseCategory)
    return applyFilters(pool, topicFilter, difficultyFilter, searchQuery)
  }

  fun filterQuestionsForLegacyCategory(
    category: QuizZoneCategory,
    topicFilter: String = TOPIC_ALL,
    difficultyFilter: QuizZoneDifficulty? = null,
    searchQuery: String = ""
  ): List<QuizZoneQuestion> = filterPool(category, topicFilter, difficultyFilter, searchQuery)

  fun countByDifficulty(pool: List<QuizZoneQuestion>): Map<QuizZoneDifficulty, Int> =
    QuizZoneDifficulty.entries.associateWith { diff -> pool.count { it.difficulty == diff } }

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
    return sampleFromPool(pool, requestedCount, randomize, random, recentlySeenIds)
  }

  fun selectQuizQuestionsForBrowse(
    browseCategory: QuizZoneBrowseCategory,
    topicFilter: String = TOPIC_ALL,
    difficultyFilter: QuizZoneDifficulty? = null,
    searchQuery: String = "",
    requestedCount: Int = 10,
    randomize: Boolean = true,
    random: Random = Random.Default,
    recentlySeenIds: Set<String> = emptySet()
  ): List<QuizZoneQuestion> {
    val pool = filterQuestions(browseCategory, topicFilter, difficultyFilter, searchQuery)
    return sampleFromPool(pool, requestedCount, randomize, random, recentlySeenIds)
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
  ): QuizZoneResultRecord = evaluateQuizInternal(
    sessionId = sessionId,
    categoryId = category.id,
    categoryName = category.displayName,
    topicFilter = topicFilter,
    difficultyFilter = difficultyFilter,
    questions = questions,
    selectedAnswers = selectedAnswers,
    timeTakenSeconds = timeTakenSeconds,
    timedOut = timedOut,
    completedAtMillis = completedAtMillis
  )

  fun evaluateQuizForBrowse(
    sessionId: String,
    browseCategory: QuizZoneBrowseCategory,
    topicFilter: String,
    difficultyFilter: QuizZoneDifficulty?,
    questions: List<QuizZoneQuestion>,
    selectedAnswers: Map<String, Int>,
    timeTakenSeconds: Int,
    timedOut: Boolean,
    completedAtMillis: Long = System.currentTimeMillis()
  ): QuizZoneResultRecord = evaluateQuizInternal(
    sessionId = sessionId,
    categoryId = browseCategory.id,
    categoryName = browseCategory.displayName,
    topicFilter = topicFilter,
    difficultyFilter = difficultyFilter,
    questions = questions,
    selectedAnswers = selectedAnswers,
    timeTakenSeconds = timeTakenSeconds,
    timedOut = timedOut,
    completedAtMillis = completedAtMillis
  )

  private fun evaluateQuizInternal(
    sessionId: String,
    categoryId: String,
    categoryName: String,
    topicFilter: String,
    difficultyFilter: QuizZoneDifficulty?,
    questions: List<QuizZoneQuestion>,
    selectedAnswers: Map<String, Int>,
    timeTakenSeconds: Int,
    timedOut: Boolean,
    completedAtMillis: Long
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
      categoryId = categoryId,
      categoryName = categoryName,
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

  fun computeBrowseCategoryStats(
    history: List<QuizZoneResultRecord>
  ): Map<QuizZoneBrowseCategory, QuizZoneBrowseCategoryStats> {
    return QuizZoneBrowseCategory.entries.associateWith { browseCat ->
      val records = if (browseCat.isAll) {
        history
      } else {
        history.filter { rec ->
          rec.categoryId == browseCat.id ||
            QuizZoneBrowseCategory.fromId(rec.categoryId) == browseCat
        }
      }
      val uniqueAnswered = records
        .flatMap { it.reviews }
        .filter { it.selectedIndex != null }
        .map { it.questionId }
        .toSet()
        .size
      QuizZoneBrowseCategoryStats(
        category = browseCat,
        totalQuestions = questionsForBrowseCategory(browseCat).size,
        attemptsCount = records.size,
        bestPercentage = records.maxOfOrNull { it.percentage } ?: 0,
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

  private fun deduplicateTopics(rawTopics: Sequence<String>): List<String> {
    val seenKeys = HashSet<String>()
    val result = ArrayList<String>()
    for (topic in rawTopics) {
      val trimmed = topic.trim()
      if (trimmed.isEmpty()) continue
      val key = normalizeTopicKey(trimmed)
      if (key.isEmpty() || key == normalizeTopicKey(TOPIC_ALL)) continue
      if (seenKeys.add(key)) result.add(trimmed)
    }
    return listOf(TOPIC_ALL) + result
  }

  private fun sampleFromPool(
    pool: List<QuizZoneQuestion>,
    requestedCount: Int,
    randomize: Boolean,
    random: Random,
    recentlySeenIds: Set<String>
  ): List<QuizZoneQuestion> {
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

  private fun filterPool(
    category: QuizZoneCategory,
    topicFilter: String,
    difficultyFilter: QuizZoneDifficulty?,
    searchQuery: String = ""
  ): List<QuizZoneQuestion> = applyFilters(
    pool = questions.filter { it.category == category },
    topicFilter = topicFilter,
    difficultyFilter = difficultyFilter,
    searchQuery = searchQuery
  )

  private fun applyFilters(
    pool: List<QuizZoneQuestion>,
    topicFilter: String,
    difficultyFilter: QuizZoneDifficulty?,
    searchQuery: String
  ): List<QuizZoneQuestion> {
    val targetTopicKey = normalizeTopicKey(topicFilter)
    val matchAllTopics = targetTopicKey.isEmpty() || targetTopicKey == normalizeTopicKey(TOPIC_ALL)
    val query = searchQuery.trim().lowercase()
    return pool.filter { q ->
      val topicOk = matchAllTopics || normalizeTopicKey(q.topic) == targetTopicKey
      val diffOk = difficultyFilter == null || q.difficulty == difficultyFilter
      val searchOk = query.isEmpty() ||
        q.questionText.lowercase().contains(query) ||
        q.topic.lowercase().contains(query) ||
        q.category.displayName.lowercase().contains(query) ||
        (q.codeSnippet?.lowercase()?.contains(query) == true) ||
        q.options.any { it.lowercase().contains(query) }
      topicOk && diffOk && searchOk
    }
  }
}

data class QuizZoneBrowseCategoryStats(
  val category: QuizZoneBrowseCategory,
  val totalQuestions: Int,
  val attemptsCount: Int,
  val bestPercentage: Int,
  val uniqueQuestionsAnsweredCount: Int
) {
  val isCompleted: Boolean
    get() = attemptsCount > 0
}
