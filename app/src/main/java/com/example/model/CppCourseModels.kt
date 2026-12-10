package com.example.model

import com.example.network.InteractiveSessionState

enum class CppCourseTab(val label: String) {
  HOME("Home"),
  LESSONS("Lessons"),
  PROGRAMS("100+ Programs"),
  PRACTICE("Practice"),
  QUIZ("Quizzes"),
  INTERVIEW("Interview Q&A"),
  COMPILER("C++ Compiler")
}

enum class CppLevel(val label: String) {
  BEGINNER("Beginner"),
  INTERMEDIATE("Intermediate"),
  ADVANCED("Advanced")
}

data class CppStandardVersion(
  val year: String,
  val standardName: String,
  val summary: String,
  val keyAdditions: List<String>
)

data class CppHistoryInfo(
  val whatIsCpp: String,
  val creatorOverview: String,
  val milestones: List<Pair<String, String>>,
  val cVsCppRelationship: List<String>,
  val features: List<Pair<String, String>>,
  val advantages: List<String>,
  val disadvantages: List<String>,
  val applications: List<Pair<String, String>>,
  val installationSteps: List<Pair<String, String>>,
  val standards: List<CppStandardVersion>
)

data class CppLineExplanation(
  val line: String,
  val explanation: String
)

data class CppLessonMcq(
  val question: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
)

data class CppLesson(
  val id: String,
  val number: Int,
  val level: CppLevel,
  val topicName: String,
  val introduction: String,
  val definition: String,
  val detailedExplanation: String,
  val importantPoints: List<String>,
  val syntax: String,
  val exampleSummary: String,
  val workingProgram: String,
  val expectedOutput: String,
  val sampleStdin: String = "",
  val lineByLineExplanation: List<CppLineExplanation>,
  val realWorldApplications: List<String>,
  val commonErrors: List<String>,
  val practiceQuestions: List<String>,
  val mcq: CppLessonMcq
)

enum class CppProgramCategory(val label: String) {
  BASIC("Basic"),
  CONDITIONAL("Conditional"),
  LOOP("Loop"),
  NUMBER("Number"),
  ARRAY("Array"),
  STRING("String"),
  FUNCTION("Function"),
  OOP("OOP"),
  ADVANCED("Advanced"),
  MINI_PROJECT("Mini Projects")
}

data class CppPracticalProgram(
  val id: String,
  val number: Int,
  val title: String,
  val category: CppProgramCategory,
  val difficulty: String,
  val problemDescription: String,
  val sourceCode: String,
  val requiredInput: String,
  val sampleStdin: String,
  val expectedOutput: String,
  val explanation: String
)

enum class CppPracticeDifficulty(val label: String) {
  EASY("Easy"),
  MEDIUM("Medium"),
  HARD("Hard")
}

data class CppTestCase(
  val label: String,
  val stdin: String,
  val expectedOutput: String
)

data class CppTestCaseEvaluation(
  val label: String,
  val stdin: String,
  val expectedOutput: String,
  val actualOutput: String,
  val errorMessage: String,
  val passed: Boolean
)

data class CppPracticeProblem(
  val id: String,
  val title: String,
  val difficulty: CppPracticeDifficulty,
  val topicTag: String,
  val problemDescription: String,
  val inputFormat: String,
  val outputFormat: String,
  val sampleInput: String,
  val sampleOutput: String,
  val starterCode: String,
  val testCases: List<CppTestCase>
)

data class CppQuizQuestion(
  val id: String,
  val level: CppLevel,
  val topicTag: String,
  val question: String,
  val codeSnippet: String? = null,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
)

data class CppInterviewQuestion(
  val id: String,
  val number: Int,
  val category: String,
  val question: String,
  val answer: String,
  val codeExample: String? = null
)

data class CppPracticeHistoryEntry(
  val problemId: String,
  val problemTitle: String,
  val passedCount: Int,
  val totalCount: Int,
  val timestampMillis: Long
)

data class CppCompilerUiState(
  val compilerVersion: String = CompilerLanguage.CPP.defaultCompilerVersion,
  val code: String = DEFAULT_CPP_PROGRAM,
  val stdin: String = "",
  val isRunning: Boolean = false,
  val programOutput: String = "",
  val compilerError: String = "",
  val runtimeError: String = "",
  val statusDescription: String = "",
  val executionTimeSeconds: String? = null,
  val memoryKb: Int? = null,
  val exitStatus: String? = null,
  val selectedSampleTitle: String = "Welcome to Pbrain C++",
  val statusMessage: String? = null,
  val interactiveSession: InteractiveSessionState = InteractiveSessionState()
) {
  companion object {
    const val DEFAULT_CPP_PROGRAM = """#include <iostream>
using namespace std;

int main() {
    cout << "Welcome to Pbrain C++";
    return 0;
}"""
  }
}

data class CppCourseProgress(
  val completedLessonIds: Set<String> = emptySet(),
  val completedProgramIds: Set<String> = emptySet(),
  val solvedPracticeIds: Set<String> = emptySet(),
  val answeredQuizIds: Set<String> = emptySet(),
  val correctQuizIds: Set<String> = emptySet(),
  val beginnerQuizBest: Int = 0,
  val intermediateQuizBest: Int = 0,
  val advancedQuizBest: Int = 0,
  val lastOpenedLessonId: String = "cpp_b_01",
  val savedPrograms: List<CSavedProgram> = emptyList(),
  val practiceHistory: List<CppPracticeHistoryEntry> = emptyList()
)
