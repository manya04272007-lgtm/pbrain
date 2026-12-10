package com.example.data.quizzone

internal fun qzQ(
  id: String,
  category: QuizZoneCategory,
  topic: String,
  difficulty: QuizZoneDifficulty,
  question: String,
  a: String,
  b: String,
  c: String,
  d: String,
  correctIndex: Int,
  explanation: String,
  code: String? = null
): QuizZoneQuestion = QuizZoneQuestion(
  id = id,
  category = category,
  topic = topic,
  difficulty = difficulty,
  questionText = question,
  codeSnippet = code,
  options = listOf(a, b, c, d),
  correctIndex = correctIndex,
  explanation = explanation
)
