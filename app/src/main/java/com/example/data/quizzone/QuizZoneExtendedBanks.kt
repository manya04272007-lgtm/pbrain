package com.example.data.quizzone

import com.example.data.AiPracticeAndQuizData
import com.example.data.CPracticeAndQuizData
import com.example.data.CppPracticeAndQuizData
import com.example.data.CssQuizData
import com.example.data.DataScienceQuizData
import com.example.data.HtmlQuizData
import com.example.data.JavaQuizQuestionsData
import com.example.data.LinuxPracticeAndQuizData
import com.example.data.MLPracticeAndQuizData
import com.example.data.PythonPracticeAndQuizData
import com.example.data.RPracticeAndQuizData
import com.example.data.cyber.CyberSecurityAssessmentsData
import com.example.data.cyber.CyberSecurityLabsAndPracticeData
import com.example.data.cyber.CyberSecurityPracticeDomainsData
import com.example.model.AiLevel
import com.example.model.CLevel
import com.example.model.CppLevel
import com.example.model.CyberLevel
import com.example.model.CyberPracticeDifficulty
import com.example.model.DsLevel
import com.example.model.HtmlCssLevel
import com.example.model.JavaLevel
import com.example.model.LinuxLevel
import com.example.model.MLLevel
import com.example.model.PythonLevel
import com.example.model.RLevel

/**
 * Directly maps PBrain's existing, verified course quiz banks into QuizZoneQuestion entries
 * without duplicating question text in the APK.
 */
internal object QuizZoneExtendedBanks {

  private fun mapCourseQuiz(
    id: String,
    category: QuizZoneCategory,
    topic: String,
    difficulty: QuizZoneDifficulty,
    question: String,
    codeSnippet: String?,
    options: List<String>,
    correctIndex: Int,
    explanation: String
  ): QuizZoneQuestion? {
    val cleanOpts = options.map { it.trim() }
    if (cleanOpts.size != 4 || cleanOpts.any { it.isBlank() } || cleanOpts.toSet().size != 4) return null
    if (correctIndex !in 0..3) return null
    val qText = question.trim()
    val exp = explanation.trim()
    if (qText.isBlank() || exp.isBlank()) return null
    return QuizZoneQuestion(
      id = id,
      category = category,
      topic = topic.trim().ifBlank { "Core Concepts" },
      difficulty = difficulty,
      questionText = qText,
      codeSnippet = codeSnippet?.takeIf { it.isNotBlank() },
      options = cleanOpts,
      correctIndex = correctIndex,
      explanation = exp
    )
  }

  val courseQuestions: List<QuizZoneQuestion> by lazy {
    buildList {
      CPracticeAndQuizData.quizQuestions.forEach { q ->
        val diff = when (q.level) {
          CLevel.BEGINNER -> QuizZoneDifficulty.EASY
          CLevel.INTERMEDIATE -> QuizZoneDifficulty.MEDIUM
          CLevel.ADVANCED -> QuizZoneDifficulty.HARD
        }
        mapCourseQuiz("cq_${q.id}", QuizZoneCategory.C_PROGRAMMING, q.topicTag, diff, q.question, q.codeSnippet, q.options, q.correctIndex, q.explanation)?.let(::add)
      }

      CppPracticeAndQuizData.quizQuestions.forEach { q ->
        val diff = when (q.level) {
          CppLevel.BEGINNER -> QuizZoneDifficulty.EASY
          CppLevel.INTERMEDIATE -> QuizZoneDifficulty.MEDIUM
          CppLevel.ADVANCED -> QuizZoneDifficulty.HARD
        }
        mapCourseQuiz("cppq_${q.id}", QuizZoneCategory.CPP, q.topicTag, diff, q.question, q.codeSnippet, q.options, q.correctIndex, q.explanation)?.let(::add)
      }

      JavaQuizQuestionsData.quizQuestions.forEach { q ->
        val diff = when (q.level) {
          JavaLevel.BEGINNER -> QuizZoneDifficulty.EASY
          JavaLevel.INTERMEDIATE -> QuizZoneDifficulty.MEDIUM
          JavaLevel.ADVANCED -> QuizZoneDifficulty.HARD
        }
        mapCourseQuiz("javaq_${q.id}", QuizZoneCategory.JAVA, q.topicTag, diff, q.question, q.codeSnippet, q.options, q.correctIndex, q.explanation)?.let(::add)
      }

      PythonPracticeAndQuizData.quizQuestions.forEach { q ->
        val diff = when (q.level) {
          PythonLevel.BEGINNER -> QuizZoneDifficulty.EASY
          PythonLevel.INTERMEDIATE -> QuizZoneDifficulty.MEDIUM
          PythonLevel.ADVANCED -> QuizZoneDifficulty.HARD
        }
        mapCourseQuiz("pyq_${q.id}", QuizZoneCategory.PYTHON, q.topicTag, diff, q.question, q.codeSnippet, q.options, q.correctIndex, q.explanation)?.let(::add)
      }

      HtmlQuizData.questions.forEach { q ->
        val diff = when (q.level) {
          HtmlCssLevel.BEGINNER -> QuizZoneDifficulty.EASY
          HtmlCssLevel.INTERMEDIATE -> QuizZoneDifficulty.MEDIUM
          HtmlCssLevel.ADVANCED -> QuizZoneDifficulty.HARD
        }
        mapCourseQuiz("hcq_${q.id}", QuizZoneCategory.HTML, q.topicTag, diff, q.question, q.codeSnippet, q.options, q.correctIndex, q.explanation)?.let(::add)
      }

      CssQuizData.questions.forEach { q ->
        val diff = when (q.level) {
          HtmlCssLevel.BEGINNER -> QuizZoneDifficulty.EASY
          HtmlCssLevel.INTERMEDIATE -> QuizZoneDifficulty.MEDIUM
          HtmlCssLevel.ADVANCED -> QuizZoneDifficulty.HARD
        }
        mapCourseQuiz("hcq_${q.id}", QuizZoneCategory.CSS, q.topicTag, diff, q.question, q.codeSnippet, q.options, q.correctIndex, q.explanation)?.let(::add)
      }

      RPracticeAndQuizData.quizQuestions.forEach { q ->
        val diff = when (q.level) {
          RLevel.BEGINNER -> QuizZoneDifficulty.EASY
          RLevel.INTERMEDIATE -> QuizZoneDifficulty.MEDIUM
          RLevel.ADVANCED -> QuizZoneDifficulty.HARD
        }
        mapCourseQuiz("rq_${q.id}", QuizZoneCategory.R_PROGRAMMING, q.topicTag, diff, q.question, q.codeSnippet, q.options, q.correctIndex, q.explanation)?.let(::add)
      }

      LinuxPracticeAndQuizData.quizQuestions.forEach { q ->
        val diff = when (q.level) {
          LinuxLevel.BEGINNER -> QuizZoneDifficulty.EASY
          LinuxLevel.INTERMEDIATE -> QuizZoneDifficulty.MEDIUM
          LinuxLevel.ADVANCED, LinuxLevel.EXPERT -> QuizZoneDifficulty.HARD
        }
        mapCourseQuiz("linq_${q.id}", QuizZoneCategory.LINUX, q.moduleTag, diff, q.question, q.codeSnippet, q.options, q.correctIndex, q.explanation)?.let(::add)
      }

      AiPracticeAndQuizData.quizQuestions.forEach { q ->
        val diff = when (q.level) {
          AiLevel.BEGINNER -> QuizZoneDifficulty.EASY
          AiLevel.INTERMEDIATE -> QuizZoneDifficulty.MEDIUM
          AiLevel.ADVANCED -> QuizZoneDifficulty.HARD
        }
        mapCourseQuiz("aiq_${q.id}", QuizZoneCategory.ARTIFICIAL_INTELLIGENCE, q.topicTag, diff, q.question, q.codeSnippet, q.options, q.correctIndex, q.explanation)?.let(::add)
      }

      MLPracticeAndQuizData.quizQuestions.forEach { q ->
        val diff = when (q.level) {
          MLLevel.BEGINNER -> QuizZoneDifficulty.EASY
          MLLevel.INTERMEDIATE -> QuizZoneDifficulty.MEDIUM
          MLLevel.ADVANCED -> QuizZoneDifficulty.HARD
        }
        mapCourseQuiz("mlq_${q.id}", QuizZoneCategory.MACHINE_LEARNING, q.topicTag, diff, q.question, q.codeSnippet, q.options, q.correctIndex, q.explanation)?.let(::add)
      }

      DataScienceQuizData.allQuestions.forEach { q ->
        val diff = when (q.level) {
          DsLevel.BEGINNER -> QuizZoneDifficulty.EASY
          DsLevel.INTERMEDIATE -> QuizZoneDifficulty.MEDIUM
          DsLevel.ADVANCED -> QuizZoneDifficulty.HARD
        }
        mapCourseQuiz("dsq_${q.id}", QuizZoneCategory.DATA_SCIENCE, q.topicTag, diff, q.question, q.codeSnippet, q.options, q.correctIndex, q.explanation)?.let(::add)
      }

      CyberSecurityAssessmentsData.quizQuestions.forEach { q ->
        val diff = when (q.level) {
          CyberLevel.BEGINNER -> QuizZoneDifficulty.EASY
          CyberLevel.INTERMEDIATE -> QuizZoneDifficulty.MEDIUM
          CyberLevel.ADVANCED -> QuizZoneDifficulty.HARD
        }
        mapCourseQuiz("cyq_${q.id}", QuizZoneCategory.CYBER_SECURITY, q.topicTag, diff, q.question, null, q.options, q.correctIndex, q.explanation)?.let(::add)
      }

      CyberSecurityPracticeDomainsData.domains.forEach { d ->
        val diff = when (d.difficulty) {
          CyberPracticeDifficulty.EASY -> QuizZoneDifficulty.EASY
          CyberPracticeDifficulty.MEDIUM -> QuizZoneDifficulty.MEDIUM
          CyberPracticeDifficulty.HARD -> QuizZoneDifficulty.HARD
        }
        mapCourseQuiz("cyd_${d.id}", QuizZoneCategory.CYBER_SECURITY, d.title, diff, d.exerciseQuestion, null, d.exerciseOptions, d.correctOptionIndex, d.detailedExplanation)?.let(::add)
      }

      CyberSecurityLabsAndPracticeData.practiceChallenges.forEach { c ->
        val diff = when (c.level) {
          CyberLevel.BEGINNER -> QuizZoneDifficulty.EASY
          CyberLevel.INTERMEDIATE -> QuizZoneDifficulty.MEDIUM
          CyberLevel.ADVANCED -> QuizZoneDifficulty.HARD
        }
        mapCourseQuiz("cyp_${c.id}", QuizZoneCategory.CYBER_SECURITY, c.scenarioType, diff, c.scenarioPrompt, c.artifactSnippet, c.options, c.correctIndex, c.remediationExplanation)?.let(::add)
      }
    }
  }
}
