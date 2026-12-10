package com.example.data

import com.example.model.CInterviewQuestion

object CInterviewData {
  val questions: List<CInterviewQuestion> =
    CInterviewPart1Data.questions + CInterviewPart2Data.questions

  val categories: List<String> = listOf("All") + questions.map { it.category }.distinct()
}
