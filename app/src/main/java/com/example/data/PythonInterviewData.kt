package com.example.data

import com.example.model.PythonInterviewQuestion

object PythonInterviewData {
  val questions: List<PythonInterviewQuestion> =
    PythonInterviewPart1Data.questions + PythonInterviewPart2Data.questions

  val categories: List<String> = listOf(
    "All",
    "Basics",
    "Variables",
    "Data Types",
    "Operators",
    "Loops",
    "Functions",
    "Lists",
    "Tuples",
    "Dictionaries",
    "Sets",
    "Strings",
    "OOP",
    "Inheritance",
    "Polymorphism",
    "Exception Handling",
    "File Handling",
    "Modules",
    "Libraries",
    "NumPy",
    "Pandas",
    "Django",
    "Flask",
    "Advanced Python"
  )
}
