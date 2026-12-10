package com.example.model

import com.example.network.InteractiveSessionState

enum class JavaCourseTab(val label: String) {
  HOME("Home"),
  LESSONS("Lessons"),
  PROGRAMS("100 Programs"),
  PROJECTS("Projects"),
  FRAMEWORKS("Frameworks"),
  PRACTICE("Practice"),
  QUIZ("Quizzes"),
  INTERVIEW("Interview Q&A"),
  COMPILER("Java Compiler")
}

enum class JavaLevel(val label: String) {
  BEGINNER("Beginner"),
  INTERMEDIATE("Intermediate"),
  ADVANCED("Advanced")
}

data class JavaIntroTopic(
  val number: Int,
  val id: String,
  val title: String,
  val summary: String,
  val keyPoints: List<String>
)

data class JavaVersionRelease(
  val version: String,
  val releaseDate: String,
  val isLts: Boolean,
  val statusLabel: String,
  val highlights: List<String>
)

data class JavaEditionRow(
  val edition: String,
  val fullName: String,
  val primaryUse: String,
  val keyTechnologies: String
)

data class JavaVsJsRow(
  val aspect: String,
  val javaDetail: String,
  val javascriptDetail: String
)

data class JavaHistoryInfo(
  val defaultTargetVersion: String,
  val latestFeatureVersion: String,
  val ltsExplanation: String,
  val introTopics: List<JavaIntroTopic>,
  val versionsTimeline: List<JavaVersionRelease>,
  val editions: List<JavaEditionRow>,
  val jdkJreJvmBreakdown: List<Pair<String, String>>,
  val jvmArchitectureSteps: List<Pair<String, String>>,
  val javaVsJavascript: List<JavaVsJsRow>,
  val features: List<Pair<String, String>>,
  val advantages: List<String>,
  val disadvantages: List<String>,
  val applications: List<Pair<String, String>>,
  val careerOpportunities: List<Pair<String, String>>,
  val whyStudentsLearn: List<String>,
  val jdkAndIdeSetup: List<Pair<String, String>>
)

data class JavaLineExplanation(
  val line: String,
  val explanation: String
)

data class JavaLessonMcq(
  val question: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
)

data class JavaLesson(
  val id: String,
  val number: Int,
  val level: JavaLevel,
  val sectionTag: String,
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
  val lineByLineExplanation: List<JavaLineExplanation>,
  val realWorldApplications: List<String>,
  val commonErrors: List<String>,
  val practiceQuestions: List<String>,
  val mcq: JavaLessonMcq
)

enum class JavaProgramCategory(val label: String) {
  BASIC("Basic"),
  CONDITIONAL("Conditional"),
  LOOP("Loop"),
  NUMBER("Number"),
  ARRAY("Array"),
  STRING("String"),
  METHOD("Method"),
  OOP("OOP"),
  COLLECTION("Collection"),
  ADVANCED("Advanced")
}

data class JavaPracticalProgram(
  val id: String,
  val number: Int,
  val title: String,
  val category: JavaProgramCategory,
  val difficulty: String,
  val problemDescription: String,
  val sourceCode: String,
  val requiredInput: String,
  val sampleStdin: String,
  val expectedOutput: String,
  val explanation: String
)

data class JavaMiniProject(
  val id: String,
  val number: Int,
  val title: String,
  val difficulty: String,
  val projectDescription: String,
  val requirements: List<String>,
  val sourceCode: String,
  val sampleStdin: String,
  val stepByStepExplanation: List<String>,
  val howToRun: String,
  val expectedOutput: String
)

enum class JavaFrameworkCategory(val label: String) {
  DATA_WEB("Data & Web"),
  SPRING_ECOSYSTEM("Spring & Jakarta"),
  UI_MOBILE("Android & Desktop"),
  BUILD_TESTING("Build & Testing")
}

data class JavaFrameworkInfo(
  val id: String,
  val number: Int,
  val name: String,
  val category: JavaFrameworkCategory,
  val summary: String,
  val whatItDoes: String,
  val coreVsExternalNote: String,
  val whenToUse: List<String>,
  val codeExample: String,
  val runnableInCompilerNote: String
)

enum class JavaPracticeDifficulty(val label: String) {
  EASY("Easy"),
  MEDIUM("Medium"),
  HARD("Hard")
}

data class JavaTestCase(
  val label: String,
  val stdin: String,
  val expectedOutput: String
)

data class JavaTestCaseEvaluation(
  val label: String,
  val stdin: String,
  val expectedOutput: String,
  val actualOutput: String,
  val errorMessage: String,
  val passed: Boolean
)

data class JavaPracticeProblem(
  val id: String,
  val title: String,
  val difficulty: JavaPracticeDifficulty,
  val topicTag: String,
  val problemDescription: String,
  val inputFormat: String,
  val outputFormat: String,
  val sampleInput: String,
  val sampleOutput: String,
  val starterCode: String,
  val testCases: List<JavaTestCase>
)

data class JavaQuizQuestion(
  val id: String,
  val level: JavaLevel,
  val topicTag: String,
  val question: String,
  val codeSnippet: String? = null,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
)

data class JavaInterviewQuestion(
  val id: String,
  val number: Int,
  val category: String,
  val question: String,
  val answer: String,
  val codeExample: String? = null
)

data class JavaPracticeHistoryEntry(
  val problemId: String,
  val problemTitle: String,
  val passedCount: Int,
  val totalCount: Int,
  val timestampMillis: Long
)

data class JavaBatchInputResult(
  val caseIndex: Int,
  val stdin: String,
  val output: String,
  val errorMessage: String,
  val success: Boolean,
  val executionTimeSeconds: String? = null
)

data class JavaCompilerUiState(
  val targetSpecVersion: String = "Java 25 LTS (Educational Default)",
  val compilerVersion: String = CompilerLanguage.JAVA.defaultCompilerVersion,
  val code: String = DEFAULT_JAVA_PROGRAM,
  val stdin: String = DEFAULT_JAVA_STDIN,
  val isRunning: Boolean = false,
  val programOutput: String = "",
  val compilerError: String = "",
  val runtimeError: String = "",
  val statusDescription: String = "",
  val executionTimeSeconds: String? = null,
  val memoryKb: Int? = null,
  val exitStatus: String? = null,
  val selectedSampleTitle: String = "Welcome Greeting (Scanner)",
  val statusMessage: String? = null,
  val batchInputsText: String = DEFAULT_BATCH_STDIN,
  val isBatchRunning: Boolean = false,
  val batchResults: List<JavaBatchInputResult> = emptyList(),
  val interactiveSession: InteractiveSessionState = InteractiveSessionState()
) {
  companion object {
    const val DEFAULT_JAVA_PROGRAM = """import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter your name: ");
        String name = sc.nextLine();
        System.out.println("Welcome to Pbrain " + name);
        sc.close();
    }
}"""
    const val DEFAULT_JAVA_STDIN = "Manya"
    const val DEFAULT_BATCH_STDIN = "Manya\n---\nPbrain Developer"
  }
}

data class JavaCourseProgress(
  val completedLessonIds: Set<String> = emptySet(),
  val completedProgramIds: Set<String> = emptySet(),
  val completedProjectIds: Set<String> = emptySet(),
  val exploredFrameworkIds: Set<String> = emptySet(),
  val solvedPracticeIds: Set<String> = emptySet(),
  val answeredQuizIds: Set<String> = emptySet(),
  val correctQuizIds: Set<String> = emptySet(),
  val beginnerQuizBest: Int = 0,
  val intermediateQuizBest: Int = 0,
  val advancedQuizBest: Int = 0,
  val lastOpenedLessonId: String = "java_b_01",
  val savedPrograms: List<CSavedProgram> = emptyList(),
  val practiceHistory: List<JavaPracticeHistoryEntry> = emptyList()
)
