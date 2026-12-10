package com.example.data

import com.example.model.CompilerLanguage
import com.example.model.LinuxLevel
import com.example.model.LinuxPracticalProgram
import com.example.model.LinuxProgramCategory

object LinuxProgramsData {
  private fun categoryFor(number: Int, lang: CompilerLanguage): LinuxProgramCategory {
    if (lang == CompilerLanguage.C) return LinuxProgramCategory.C_SYSTEMS
    return when (number) {
      309, 310, 311, 318, 320, 323, 324, 327, 328 -> LinuxProgramCategory.SYSTEM_ADMIN
      313, 314, 315, 316, 321 -> LinuxProgramCategory.TEXT_DATA
      else -> LinuxProgramCategory.BASH_AUTOMATION
    }
  }

  private fun levelFor(number: Int): LinuxLevel = when {
    number <= 316 -> LinuxLevel.BEGINNER
    number <= 328 -> LinuxLevel.INTERMEDIATE
    else -> LinuxLevel.ADVANCED
  }

  val programs: List<LinuxPracticalProgram> by lazy {
    (LinuxLessonsM15Part1Data.lessons + LinuxLessonsM15Part2Data.lessons)
      .sortedBy { it.number }
      .mapIndexed { idx, lesson ->
        val progNum = idx + 1
        LinuxPracticalProgram(
          id = "linux_prog_${progNum.toString().padStart(2, '0')}",
          number = progNum,
          title = lesson.topicName.removePrefix("Program $progNum: "),
          category = categoryFor(lesson.number, lesson.codeLanguage),
          level = levelFor(lesson.number),
          language = lesson.codeLanguage,
          problemDescription = lesson.introduction,
          sourceCode = lesson.workingProgram,
          sampleInput = lesson.sampleInput,
          sampleStdin = lesson.sampleStdin,
          expectedOutput = lesson.expectedOutput,
          explanation = buildString {
            append(lesson.detailedExplanation)
            val exp = lesson.lineByLineExplanation.firstOrNull()
            if (exp != null) {
              append("\n\nKey Pattern (${exp.line}): ${exp.explanation}")
            }
          }
        )
      }
  }
}
