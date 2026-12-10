package com.example.data

import com.example.model.JavaInterviewQuestion

object JavaInterviewData {
  val questions: List<JavaInterviewQuestion> =
    JavaInterviewPart1Data.questions + JavaInterviewPart2Data.questions

  val categories: List<String> = listOf("All") + questions.map { it.category }.distinct()
}
