package com.example.model

enum class HtmlCssCourseTab(val label: String) {
  HOME("Home"),
  LESSONS("Lessons"),
  PROGRAMS("120+ Programs"),
  PROJECTS("Projects"),
  PRACTICE("Practice"),
  QUIZ("200+ Quizzes"),
  INTERVIEW("200+ Interview"),
  EDITOR("Live Editor")
}

enum class HtmlCssTech(val label: String) {
  HTML("HTML5"),
  CSS("CSS3")
}

enum class HtmlCssLevel(val label: String) {
  BEGINNER("Beginner"),
  INTERMEDIATE("Intermediate"),
  ADVANCED("Advanced")
}

enum class HtmlCssPreviewViewport(val label: String, val maxWidthDp: Int?) {
  MOBILE("Mobile", 360),
  TABLET("Tablet", 640),
  DESKTOP("Desktop", null)
}

enum class HtmlCssDiagnosticSeverity {
  ERROR,
  WARNING
}

data class HtmlCssDiagnostic(
  val line: Int?,
  val language: String,
  val severity: HtmlCssDiagnosticSeverity,
  val message: String
)

data class HtmlCssInfoTopic(
  val id: String,
  val title: String,
  val summary: String,
  val bulletPoints: List<String>
)

data class HtmlCssVersionEntry(
  val version: String,
  val year: String,
  val steward: String,
  val summary: String
)

data class CssInclusionTypeInfo(
  val id: String,
  val title: String,
  val summary: String,
  val codeExample: String,
  val pros: List<String>,
  val cons: List<String>,
  val whenToUse: String
)

data class WebTrioComparisonRow(
  val aspect: String,
  val htmlRole: String,
  val cssRole: String,
  val jsRole: String
)

data class HtmlCssOverviewInfo(
  val htmlHistoryTopics: List<HtmlCssInfoTopic>,
  val htmlVersionsTimeline: List<HtmlCssVersionEntry>,
  val htmlIntroTopics: List<HtmlCssInfoTopic>,
  val cssHistoryTopics: List<HtmlCssInfoTopic>,
  val cssVersionsTimeline: List<HtmlCssVersionEntry>,
  val cssIntroTopics: List<HtmlCssInfoTopic>,
  val cssTypes: List<CssInclusionTypeInfo>,
  val webTrioComparison: List<WebTrioComparisonRow>,
  val browserWorkflowSteps: List<Pair<String, String>>,
  val combinedTrioHtml: String,
  val combinedTrioCss: String,
  val combinedTrioExplanation: String
)

data class HtmlCssLineExplanation(
  val line: String,
  val explanation: String
)

data class HtmlCssLessonMcq(
  val question: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
)

data class HtmlCssLesson(
  val id: String,
  val tech: HtmlCssTech,
  val number: Int,
  val level: HtmlCssLevel,
  val sectionTag: String,
  val topicName: String,
  val introduction: String,
  val definition: String,
  val detailedExplanation: String,
  val importantPoints: List<String>,
  val syntax: String,
  val htmlCode: String,
  val cssCode: String,
  val expectedBrowserPreview: String,
  val lineByLineExplanation: List<HtmlCssLineExplanation>,
  val realWorldApplications: List<String>,
  val commonErrors: List<String>,
  val practiceQuestions: List<String>,
  val mcq: HtmlCssLessonMcq
)

enum class HtmlCssProgramCategory(val label: String) {
  HTML_BASICS("HTML Basics"),
  HTML_MEDIA_FORMS("Forms & Media"),
  HTML_SEMANTIC_ADVANCED("Semantic & HTML5"),
  CSS_STYLING("CSS Basics & Box"),
  CSS_LAYOUT("Flexbox & Grid"),
  CSS_EFFECTS_RESPONSIVE("Effects & Responsive")
}

data class HtmlCssPracticalProgram(
  val id: String,
  val number: Int,
  val title: String,
  val techFocus: HtmlCssTech,
  val category: HtmlCssProgramCategory,
  val difficulty: String,
  val aim: String,
  val htmlCode: String,
  val cssCode: String,
  val explanation: String,
  val expectedBrowserPreview: String,
  val lineByLineExplanation: List<HtmlCssLineExplanation>,
  val practicalUse: String,
  val commonMistakes: List<String>,
  val practiceTask: String
)

data class HtmlCssMiniProject(
  val id: String,
  val number: Int,
  val title: String,
  val difficulty: String,
  val description: String,
  val requirements: List<String>,
  val htmlCode: String,
  val cssCode: String,
  val expectedPreview: String,
  val stepByStepExplanation: List<String>,
  val howToCustomize: List<String>,
  val realWorldUsage: String
)

enum class HtmlCssPracticeType(val label: String) {
  TOPIC_EXERCISE("Topic Exercise"),
  DAILY_CHALLENGE("Daily Challenge"),
  MINI_ASSIGNMENT("Mini Assignment")
}

data class HtmlCssPracticeExercise(
  val id: String,
  val number: Int,
  val title: String,
  val type: HtmlCssPracticeType,
  val tech: HtmlCssTech,
  val level: HtmlCssLevel,
  val topicTag: String,
  val prompt: String,
  val instructions: List<String>,
  val starterHtml: String,
  val starterCss: String,
  val requiredHtmlTokens: List<String>,
  val requiredCssTokens: List<String>,
  val hint: String,
  val solutionHtml: String,
  val solutionCss: String
)

data class HtmlCssPracticeEvaluation(
  val exerciseId: String,
  val passed: Boolean,
  val summary: String,
  val passedChecks: List<String>,
  val missingChecks: List<String>,
  val diagnostics: List<HtmlCssDiagnostic>
)

data class HtmlCssQuizQuestion(
  val id: String,
  val tech: HtmlCssTech,
  val level: HtmlCssLevel,
  val topicTag: String,
  val question: String,
  val codeSnippet: String? = null,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
)

enum class HtmlCssInterviewCategory(val label: String) {
  BEGINNER("Beginner"),
  INTERMEDIATE("Intermediate"),
  ADVANCED("Advanced"),
  PRACTICAL("Practical"),
  OUTPUT_BASED("Output-Based"),
  FRESHER("Fresher Must-Know")
}

data class HtmlCssInterviewQuestion(
  val id: String,
  val tech: HtmlCssTech,
  val number: Int,
  val category: HtmlCssInterviewCategory,
  val question: String,
  val answer: String,
  val htmlSnippet: String? = null,
  val cssSnippet: String? = null
)

data class HtmlCssSavedPage(
  val id: String,
  val title: String,
  val htmlCode: String,
  val cssCode: String,
  val savedAtMillis: Long
)

data class HtmlCssEditorUiState(
  val selectedTitle: String = "Personal Hero Card",
  val htmlCode: String = DEFAULT_HTML,
  val cssCode: String = DEFAULT_CSS,
  val renderedDocument: String = "",
  val diagnostics: List<HtmlCssDiagnostic> = emptyList(),
  val viewportMode: HtmlCssPreviewViewport = HtmlCssPreviewViewport.MOBILE,
  val isFullScreenPreview: Boolean = false,
  val activeCodeTab: HtmlCssTech = HtmlCssTech.HTML,
  val runVersion: Int = 1,
  val statusMessage: String? = null
) {
  companion object {
    const val DEFAULT_HTML = """<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <title>Pbrain Web Studio</title>
</head>
<body>
  <header class="hero">
    <span class="badge">HTML5 + CSS3</span>
    <h1>Welcome to Pbrain Web Studio</h1>
    <p>Edit HTML and CSS tabs, then tap Run to see your real page render live.</p>
    <a class="cta" href="#learn">Explore Curriculum</a>
  </header>

  <main class="grid">
    <article class="card">
      <h2>Semantic HTML</h2>
      <p>Organize headings, sections, forms, and media cleanly.</p>
    </article>
    <article class="card">
      <h2>Modern CSS</h2>
      <p>Style layouts using Flexbox, Grid, gradients, and custom variables.</p>
    </article>
  </main>
</body>
</html>"""

    const val DEFAULT_CSS = """:root {
  --accent: #e11d48;
  --ink: #0f172a;
  --muted: #475569;
}

* {
  box-sizing: border-box;
}

body {
  margin: 0;
  font-family: system-ui, -apple-system, sans-serif;
  background: #fff1f2;
  color: var(--ink);
  padding: 16px;
}

.hero {
  background: linear-gradient(135deg, #881337, #e11d48);
  color: #ffffff;
  padding: 20px;
  border-radius: 16px;
  margin-bottom: 16px;
}

.badge {
  display: inline-block;
  background: rgba(255, 255, 255, 0.2);
  padding: 4px 10px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.5px;
}

.hero h1 {
  margin: 10px 0 6px;
  font-size: 22px;
}

.hero p {
  margin: 0 0 14px;
  font-size: 14px;
  line-height: 1.5;
  color: #ffe4e6;
}

.cta {
  display: inline-block;
  background: #ffffff;
  color: #9f1239;
  text-decoration: none;
  font-weight: 700;
  padding: 9px 16px;
  border-radius: 10px;
  font-size: 13px;
}

.grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 12px;
}

.card {
  background: #ffffff;
  border: 1px solid #fecdd3;
  border-radius: 14px;
  padding: 14px;
  box-shadow: 0 4px 12px rgba(15, 23, 42, 0.05);
}

.card h2 {
  margin: 0 0 6px;
  font-size: 16px;
  color: var(--accent);
}

.card p {
  margin: 0;
  font-size: 13px;
  color: var(--muted);
  line-height: 1.45;
}"""
  }
}

data class HtmlCssCourseProgress(
  val completedLessonIds: Set<String> = emptySet(),
  val bookmarkedLessonIds: Set<String> = emptySet(),
  val completedProgramIds: Set<String> = emptySet(),
  val completedProjectIds: Set<String> = emptySet(),
  val completedPracticeIds: Set<String> = emptySet(),
  val completedDailyChallengeIds: Set<String> = emptySet(),
  val answeredQuizIds: Set<String> = emptySet(),
  val correctQuizIds: Set<String> = emptySet(),
  val wrongQuizIds: Set<String> = emptySet(),
  val htmlBeginnerQuizBest: Int = 0,
  val htmlIntermediateQuizBest: Int = 0,
  val htmlAdvancedQuizBest: Int = 0,
  val cssBeginnerQuizBest: Int = 0,
  val cssIntermediateQuizBest: Int = 0,
  val cssAdvancedQuizBest: Int = 0,
  val lastOpenedLessonId: String = "html_b_01",
  val savedPages: List<HtmlCssSavedPage> = emptyList()
)
