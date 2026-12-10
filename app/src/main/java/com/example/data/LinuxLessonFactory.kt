package com.example.data

import com.example.model.CompilerLanguage
import com.example.model.LinuxClassificationItem
import com.example.model.LinuxCommandOption
import com.example.model.LinuxLesson
import com.example.model.LinuxLessonInterviewQa
import com.example.model.LinuxLessonMcq
import com.example.model.LinuxLevel
import com.example.model.LinuxLineExplanation
import com.example.model.LinuxModule
import com.example.model.LinuxTermItem

internal data class LinuxTopicSpec(
  val number: Int,
  val module: LinuxModule,
  val level: LinuxLevel,
  val topicName: String,
  val introduction: String,
  val definition: String,
  val detailedExplanation: String,
  val completeConceptInfo: String,
  val terms: List<Pair<String, String>>,
  val classifications: List<Pair<String, String>>,
  val workingPrinciples: String,
  val architectureSummary: String,
  val syntax: String,
  val commandDescription: String,
  val options: List<Pair<String, String>>,
  val codeLanguage: CompilerLanguage = CompilerLanguage.BASH,
  val workingProgram: String,
  val sampleInput: String = "No stdin required (self-contained execution)",
  val sampleStdin: String = "",
  val expectedOutput: String,
  val lineExplanations: List<Pair<String, String>>,
  val realWorldApplications: List<String>,
  val advantages: List<String>,
  val disadvantages: List<String>,
  val commonErrors: List<String>,
  val troubleshooting: List<String>,
  val importantNotes: List<String>,
  val interviewQas: List<Pair<String, String>>,
  val practiceQuestions: List<String>,
  val mcqQuestion: String,
  val mcqOptions: List<String>,
  val mcqCorrectIndex: Int,
  val mcqExplanation: String,
  val secondMcq: LinuxLessonMcq? = null
)

internal fun buildLinuxLesson(spec: LinuxTopicSpec): LinuxLesson {
  val padded = spec.number.toString().padStart(3, '0')
  val defaultSecondMcq = spec.secondMcq ?: LinuxLessonMcq(
    question = "In ${spec.module.title}, which statement best describes a verified practice for ${spec.topicName}?",
    options = listOf(
      spec.importantNotes.firstOrNull() ?: "Validate exit codes, quoting, and permissions before running.",
      "Always execute unverified scripts directly as root with 777 permissions",
      "Ignore stderr output because Linux discards diagnostic streams",
      "Skip testing with sample inputs before production rollout"
    ),
    correctIndex = 0,
    explanation = spec.importantNotes.firstOrNull()
      ?: "Checking exit statuses, safe permissions, and verified inputs prevents silent failures."
  )

  return LinuxLesson(
    id = "linux_t_$padded",
    number = spec.number,
    module = spec.module,
    level = spec.level,
    topicName = spec.topicName,
    introduction = spec.introduction,
    definition = spec.definition,
    detailedExplanation = spec.detailedExplanation,
    completeConceptInfo = spec.completeConceptInfo,
    importantTerminology = spec.terms.map { LinuxTermItem(it.first, it.second) },
    typesAndClassifications = spec.classifications.map { LinuxClassificationItem(it.first, it.second) },
    workingPrinciples = spec.workingPrinciples,
    architectureSummary = spec.architectureSummary,
    syntax = spec.syntax,
    commandDescription = spec.commandDescription,
    commandOptions = spec.options.map { LinuxCommandOption(it.first, it.second) },
    codeLanguage = spec.codeLanguage,
    workingProgram = spec.workingProgram,
    sampleInput = spec.sampleInput,
    sampleStdin = spec.sampleStdin,
    expectedOutput = spec.expectedOutput,
    lineByLineExplanation = spec.lineExplanations.map { LinuxLineExplanation(it.first, it.explanationPair()) },
    realWorldApplications = spec.realWorldApplications,
    advantages = spec.advantages,
    disadvantages = spec.disadvantages,
    commonErrors = spec.commonErrors,
    troubleshooting = spec.troubleshooting,
    importantNotes = spec.importantNotes,
    interviewQuestions = spec.interviewQas.map { LinuxLessonInterviewQa(it.first, it.second) },
    practiceQuestions = spec.practiceQuestions,
    mcqs = listOf(
      LinuxLessonMcq(
        question = spec.mcqQuestion,
        options = spec.mcqOptions,
        correctIndex = spec.mcqCorrectIndex,
        explanation = spec.mcqExplanation
      ),
      defaultSecondMcq
    )
  )
}

private fun Pair<String, String>.explanationPair(): String = second
