package com.example.ui.viewmodel

import com.example.model.LinuxCourseProgress
import com.example.model.LinuxCourseTab
import com.example.model.LinuxLevel
import com.example.model.LinuxModule
import com.example.model.LinuxPracticeDifficulty
import com.example.model.LinuxProgramCategory
import com.example.model.LinuxTerminalUiState
import com.example.model.LinuxTestCaseResult

data class LinuxCourseUiState(
  val isDatabaseReady: Boolean = false,
  val activeTab: LinuxCourseTab = LinuxCourseTab.HOME,
  // 376 Structured Lessons across 16 Core Modules + Git Workflow (M17) & 4 Levels (Room-backed)
  val selectedLessonModule: LinuxModule? = LinuxModule.MODULE_1,
  val selectedLessonLevel: LinuxLevel? = null,
  val selectedLessonId: String = "linux_t_001",
  val lessonSearchQuery: String = "",
  val bookmarkedOnly: Boolean = false,
  val lessonMcqSelections: Map<String, Int> = emptyMap(),
  val lessonMcqSubmittedKeys: Set<String> = emptySet(),
  // 45 Searchable Commands Reference
  val selectedCommandCategory: String = "All",
  val commandSearchQuery: String = "",
  val selectedCommandId: String = "cmd_ls",
  // 35 Practical Bash & C Programs
  val selectedProgramCategory: LinuxProgramCategory? = null,
  val selectedProgramId: String = "linux_prog_01",
  val programSearchQuery: String = "",
  // 15 Capstone Projects
  val selectedProjectId: String = "linux_proj_01",
  val projectSearchQuery: String = "",
  // 12 Multi-Test-Case Coding Practice Problems
  val selectedPracticeDifficulty: LinuxPracticeDifficulty? = null,
  val selectedPracticeProblemId: String = "linux_prac_01",
  val practiceCodeInput: String = "",
  val practiceStdinInput: String = "",
  val showPracticeSolution: Boolean = false,
  val isPracticeRunning: Boolean = false,
  val practiceRunStatus: String = "",
  val practiceRunOutput: String = "",
  val practiceRunError: String = "",
  val practiceEvaluations: List<LinuxTestCaseResult> = emptyList(),
  // 30 Topic Quizzes (10 Beginner / 10 Intermediate / 10 Advanced)
  val selectedQuizLevel: LinuxLevel = LinuxLevel.BEGINNER,
  val quizSelectedOptions: Map<String, Int> = emptyMap(),
  val quizSubmittedIds: Set<String> = emptySet(),
  // 30 Categorized Interview Q&As
  val selectedInterviewCategory: String = "All",
  val selectedInterviewDifficulty: String = "All",
  val interviewSearchQuery: String = "",
  val expandedInterviewIds: Set<String> = setOf("liq_01"),
  // Interactive Linux Terminal Compiler (Bash 5.0.0 + GCC 14.1.0)
  val terminalState: LinuxTerminalUiState = LinuxTerminalUiState(),
  val activeSampleCode: String = LinuxTerminalUiState().code,
  val activeSampleStdin: String = LinuxTerminalUiState().stdin,
  // Synced Progress (Room + DataStore)
  val progress: LinuxCourseProgress = LinuxCourseProgress()
)
