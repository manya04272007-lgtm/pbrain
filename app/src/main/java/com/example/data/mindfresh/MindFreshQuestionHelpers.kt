package com.example.data.mindfresh

import com.example.model.MindFreshCategory
import com.example.model.MindFreshDifficulty
import com.example.model.MindFreshQuestion
import kotlin.random.Random

internal object MindFreshQuestionBuilder {

  fun buildMcq(
    id: String,
    category: MindFreshCategory,
    difficulty: MindFreshDifficulty,
    prompt: String,
    correctAnswer: String,
    wrongAnswers: List<String>,
    explanation: String
  ): MindFreshQuestion {
    val distinctWrong = wrongAnswers
      .map { it.trim() }
      .filter { it.isNotBlank() && !it.equals(correctAnswer.trim(), ignoreCase = true) }
      .distinct()
      .take(3)
      .toMutableList()

    var filler = 1
    while (distinctWrong.size < 3) {
      val fallback = correctAnswer.toLongOrNull()?.let { (it + filler * 3 + 1).toString() }
        ?: "$correctAnswer (alt $filler)"
      if (!fallback.equals(correctAnswer, ignoreCase = true) && !distinctWrong.contains(fallback)) {
        distinctWrong.add(fallback)
      }
      filler++
    }

    val combined = (listOf(correctAnswer.trim()) + distinctWrong).shuffled(Random(id.hashCode()))
    val correctIdx = combined.indexOf(correctAnswer.trim()).coerceAtLeast(0)
    return MindFreshQuestion(
      id = id,
      category = category,
      difficulty = difficulty,
      prompt = prompt.trim(),
      options = combined,
      correctIndex = correctIdx,
      explanation = explanation.trim()
    )
  }

  fun numericWrongs(correct: Int, offsets: List<Int> = listOf(-4, 3, 7, -2, 5, 9)): List<String> {
    return offsets.map { (correct + it).toString() }.filter { it != correct.toString() }.distinct().take(3)
  }
}
