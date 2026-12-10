package com.example.data.interviewdb

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.example.model.AptitudePracticeQuestion
import com.example.model.CompilerLanguage
import com.example.model.InterviewCodingChallenge
import com.example.model.InterviewDifficulty
import com.example.model.InterviewEvaluationResult
import com.example.model.InterviewPrepQuestion
import com.example.model.InterviewPrepTab
import org.json.JSONArray
import org.json.JSONObject

class InterviewPrepRoomTypeConverters {
  @TypeConverter
  fun fromStringList(items: List<String>): String {
    val array = JSONArray()
    items.forEach { array.put(it) }
    return array.toString()
  }

  @TypeConverter
  fun toStringList(serialized: String): List<String> {
    if (serialized.isBlank()) return emptyList()
    return runCatching {
      val array = JSONArray(serialized)
      List(array.length()) { index -> array.optString(index, "") }
    }.getOrElse { emptyList() }
  }

  @TypeConverter
  fun fromLangCodeMap(map: Map<CompilerLanguage, String>): String {
    val obj = JSONObject()
    map.forEach { (lang, code) -> obj.put(lang.id, code) }
    return obj.toString()
  }

  @TypeConverter
  fun toLangCodeMap(serialized: String): Map<CompilerLanguage, String> {
    if (serialized.isBlank()) return emptyMap()
    return runCatching {
      val obj = JSONObject(serialized)
      val out = linkedMapOf<CompilerLanguage, String>()
      val keys = obj.keys()
      while (keys.hasNext()) {
        val key = keys.next()
        val lang = CompilerLanguage.fromId(key)
        if (lang != null) {
          out[lang] = obj.optString(key, "")
        }
      }
      out
    }.getOrElse { emptyMap() }
  }

  @TypeConverter
  fun fromTab(tab: InterviewPrepTab): String = tab.name

  @TypeConverter
  fun toTab(value: String): InterviewPrepTab {
    return runCatching { InterviewPrepTab.valueOf(value) }
      .getOrDefault(InterviewPrepTab.TECHNICAL)
  }

  @TypeConverter
  fun fromDifficulty(difficulty: InterviewDifficulty): String = difficulty.name

  @TypeConverter
  fun toDifficulty(value: String): InterviewDifficulty {
    return runCatching { InterviewDifficulty.valueOf(value) }
      .getOrDefault(InterviewDifficulty.INTERMEDIATE)
  }
}

@Entity(
  tableName = "interview_text_questions",
  indices = [
    Index(value = ["tab", "difficulty"]),
    Index(value = ["topic"])
  ]
)
data class InterviewTextQuestionEntity(
  @PrimaryKey
  @ColumnInfo(name = "id")
  val id: String,
  @ColumnInfo(name = "tab")
  val tab: InterviewPrepTab,
  @ColumnInfo(name = "topic")
  val topic: String,
  @ColumnInfo(name = "difficulty")
  val difficulty: InterviewDifficulty,
  @ColumnInfo(name = "question")
  val question: String,
  @ColumnInfo(name = "model_answer")
  val modelAnswer: String,
  @ColumnInfo(name = "key_takeaway")
  val keyTakeaway: String,
  @ColumnInfo(name = "expected_points")
  val expectedPoints: List<String>,
  @ColumnInfo(name = "order_index")
  val orderIndex: Int,
  @ColumnInfo(name = "cached_at_millis")
  val cachedAtMillis: Long = System.currentTimeMillis()
) {
  fun toDomainModel(): InterviewPrepQuestion = InterviewPrepQuestion(
    id = id,
    tab = tab,
    topic = topic,
    difficulty = difficulty,
    question = question,
    modelAnswer = modelAnswer,
    keyTakeaway = keyTakeaway,
    expectedPoints = expectedPoints
  )

  companion object {
    fun fromDomainModel(
      q: InterviewPrepQuestion,
      orderIndex: Int,
      now: Long = System.currentTimeMillis()
    ): InterviewTextQuestionEntity = InterviewTextQuestionEntity(
      id = q.id,
      tab = q.tab,
      topic = q.topic,
      difficulty = q.difficulty,
      question = q.question,
      modelAnswer = q.modelAnswer,
      keyTakeaway = q.keyTakeaway,
      expectedPoints = q.expectedPoints,
      orderIndex = orderIndex,
      cachedAtMillis = now
    )
  }
}

@Entity(
  tableName = "interview_aptitude_questions",
  indices = [
    Index(value = ["difficulty"]),
    Index(value = ["topic"])
  ]
)
data class InterviewAptitudeQuestionEntity(
  @PrimaryKey
  @ColumnInfo(name = "id")
  val id: String,
  @ColumnInfo(name = "topic")
  val topic: String,
  @ColumnInfo(name = "difficulty")
  val difficulty: InterviewDifficulty,
  @ColumnInfo(name = "question")
  val question: String,
  @ColumnInfo(name = "options")
  val options: List<String>,
  @ColumnInfo(name = "correct_index")
  val correctIndex: Int,
  @ColumnInfo(name = "explanation")
  val explanation: String,
  @ColumnInfo(name = "formula_tip")
  val formulaTip: String,
  @ColumnInfo(name = "order_index")
  val orderIndex: Int,
  @ColumnInfo(name = "cached_at_millis")
  val cachedAtMillis: Long = System.currentTimeMillis()
) {
  fun toDomainModel(): AptitudePracticeQuestion = AptitudePracticeQuestion(
    id = id,
    topic = topic,
    difficulty = difficulty,
    question = question,
    options = options,
    correctIndex = correctIndex,
    explanation = explanation,
    formulaTip = formulaTip
  )

  companion object {
    fun fromDomainModel(
      q: AptitudePracticeQuestion,
      orderIndex: Int,
      now: Long = System.currentTimeMillis()
    ): InterviewAptitudeQuestionEntity = InterviewAptitudeQuestionEntity(
      id = q.id,
      topic = q.topic,
      difficulty = q.difficulty,
      question = q.question,
      options = q.options,
      correctIndex = q.correctIndex,
      explanation = q.explanation,
      formulaTip = q.formulaTip,
      orderIndex = orderIndex,
      cachedAtMillis = now
    )
  }
}

@Entity(
  tableName = "interview_coding_challenges",
  indices = [
    Index(value = ["difficulty"]),
    Index(value = ["topic"])
  ]
)
data class InterviewCodingChallengeEntity(
  @PrimaryKey
  @ColumnInfo(name = "id")
  val id: String,
  @ColumnInfo(name = "topic")
  val topic: String,
  @ColumnInfo(name = "difficulty")
  val difficulty: InterviewDifficulty,
  @ColumnInfo(name = "title")
  val title: String,
  @ColumnInfo(name = "problem_statement")
  val problemStatement: String,
  @ColumnInfo(name = "sample_input")
  val sampleInput: String,
  @ColumnInfo(name = "sample_output")
  val sampleOutput: String,
  @ColumnInfo(name = "constraints")
  val constraints: String,
  @ColumnInfo(name = "hint")
  val hint: String,
  @ColumnInfo(name = "starter_code_by_lang")
  val starterCodeByLang: Map<CompilerLanguage, String>,
  @ColumnInfo(name = "reference_solution_by_lang")
  val referenceSolutionByLang: Map<CompilerLanguage, String>,
  @ColumnInfo(name = "complexity_analysis")
  val complexityAnalysis: String,
  @ColumnInfo(name = "explanation")
  val explanation: String,
  @ColumnInfo(name = "order_index")
  val orderIndex: Int,
  @ColumnInfo(name = "cached_at_millis")
  val cachedAtMillis: Long = System.currentTimeMillis()
) {
  fun toDomainModel(): InterviewCodingChallenge = InterviewCodingChallenge(
    id = id,
    topic = topic,
    difficulty = difficulty,
    title = title,
    problemStatement = problemStatement,
    sampleInput = sampleInput,
    sampleOutput = sampleOutput,
    constraints = constraints,
    hint = hint,
    starterCodeByLang = starterCodeByLang,
    referenceSolutionByLang = referenceSolutionByLang,
    complexityAnalysis = complexityAnalysis,
    explanation = explanation
  )

  companion object {
    fun fromDomainModel(
      c: InterviewCodingChallenge,
      orderIndex: Int,
      now: Long = System.currentTimeMillis()
    ): InterviewCodingChallengeEntity = InterviewCodingChallengeEntity(
      id = c.id,
      topic = c.topic,
      difficulty = c.difficulty,
      title = c.title,
      problemStatement = c.problemStatement,
      sampleInput = c.sampleInput,
      sampleOutput = c.sampleOutput,
      constraints = c.constraints,
      hint = c.hint,
      starterCodeByLang = c.starterCodeByLang,
      referenceSolutionByLang = c.referenceSolutionByLang,
      complexityAnalysis = c.complexityAnalysis,
      explanation = c.explanation,
      orderIndex = orderIndex,
      cachedAtMillis = now
    )
  }
}

@Entity(
  tableName = "interview_mock_question_cache",
  indices = [
    Index(value = ["round_type", "target_role", "difficulty"])
  ]
)
data class CachedMockQuestionEntity(
  @PrimaryKey
  @ColumnInfo(name = "id")
  val id: String,
  @ColumnInfo(name = "round_type")
  val roundType: String,
  @ColumnInfo(name = "target_role")
  val targetRole: String,
  @ColumnInfo(name = "difficulty")
  val difficulty: InterviewDifficulty,
  @ColumnInfo(name = "question_text")
  val questionText: String,
  @ColumnInfo(name = "source")
  val source: String,
  @ColumnInfo(name = "cached_at_millis")
  val cachedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "interview_evaluation_cache")
data class CachedInterviewEvaluationEntity(
  @PrimaryKey
  @ColumnInfo(name = "cache_key")
  val cacheKey: String,
  @ColumnInfo(name = "round_type")
  val roundType: String,
  @ColumnInfo(name = "target_role")
  val targetRole: String,
  @ColumnInfo(name = "difficulty")
  val difficulty: InterviewDifficulty,
  @ColumnInfo(name = "question_text")
  val questionText: String,
  @ColumnInfo(name = "score_percent")
  val scorePercent: Int,
  @ColumnInfo(name = "verdict")
  val verdict: String,
  @ColumnInfo(name = "strengths")
  val strengths: List<String>,
  @ColumnInfo(name = "improvements")
  val improvements: List<String>,
  @ColumnInfo(name = "ideal_answer")
  val idealAnswer: String,
  @ColumnInfo(name = "follow_up_question")
  val followUpQuestion: String?,
  @ColumnInfo(name = "cached_at_millis")
  val cachedAtMillis: Long = System.currentTimeMillis()
) {
  fun toDomainModel(): InterviewEvaluationResult = InterviewEvaluationResult(
    scorePercent = scorePercent,
    verdict = verdict,
    strengths = strengths,
    improvements = improvements,
    idealAnswer = idealAnswer,
    followUpQuestion = followUpQuestion
  )
}

@Entity(tableName = "interview_coding_output_cache")
data class CachedInterviewCodingOutputEntity(
  @PrimaryKey
  @ColumnInfo(name = "challenge_id")
  val challengeId: String,
  @ColumnInfo(name = "language_id")
  val languageId: String,
  @ColumnInfo(name = "draft_code")
  val draftCode: String,
  @ColumnInfo(name = "success")
  val success: Boolean,
  @ColumnInfo(name = "compiler_version")
  val compilerVersion: String,
  @ColumnInfo(name = "status_id")
  val statusId: Int,
  @ColumnInfo(name = "status_description")
  val statusDescription: String,
  @ColumnInfo(name = "output_text")
  val outputText: String,
  @ColumnInfo(name = "updated_at_millis")
  val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "interview_progress_cache")
data class InterviewProgressCacheEntity(
  @PrimaryKey
  @ColumnInfo(name = "snapshot_key")
  val snapshotKey: String = "default",
  @ColumnInfo(name = "progress_json")
  val progressJson: String,
  @ColumnInfo(name = "updated_at_millis")
  val updatedAtMillis: Long = System.currentTimeMillis()
)
