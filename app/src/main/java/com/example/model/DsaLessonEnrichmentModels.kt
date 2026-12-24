package com.example.model

data class DsaTerm(
  val term: String,
  val definition: String
)

data class DsaComplexityRow(
  val operation: String,
  val best: String,
  val average: String,
  val worst: String,
  val space: String
)

data class DsaDryRunRow(
  val step: String,
  val state: String,
  val variables: String,
  val action: String
)

data class DsaQaItem(
  val question: String,
  val answer: String
)

data class DsaExerciseItem(
  val title: String,
  val prompt: String,
  val hint: String,
  val difficulty: String
)

/**
 * Rich educational companion data for each existing DSA Course Hub lesson.
 * Preserves all existing DsaTopicContent fields without replacing them.
 */
data class DsaLessonEnrichment(
  val topicId: DsaTopicId,
  val learningObjectives: List<String>,
  val detailedExplanation: String,
  val whyAndWhenToUse: String,
  val terminology: List<DsaTerm>,
  val stepByStepWorking: List<String>,
  val visualDiagramAscii: String,
  val visualFlowCaption: String,
  val lineByLineExplanations: Map<CompilerLanguage, List<String>>,
  val dryRunTitle: String,
  val dryRunRows: List<DsaDryRunRow>,
  val complexityRows: List<DsaComplexityRow>,
  val commonMistakes: List<String>,
  val interviewQas: List<DsaQaItem>,
  val practiceExercises: List<DsaExerciseItem>,
  val keyPoints: List<String>,
  val lessonSummary: String
)
