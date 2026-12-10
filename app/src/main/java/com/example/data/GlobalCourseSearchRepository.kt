package com.example.data

import com.example.model.AiCourseTab
import com.example.model.AiLesson
import com.example.model.AiPracticalProject
import com.example.model.CCourseTab
import com.example.model.CLesson
import com.example.model.CppCourseTab
import com.example.model.CppLesson
import com.example.model.DataScienceCourseTab
import com.example.model.DsLesson
import com.example.model.GlobalSearchCourseFilter
import com.example.model.GlobalSearchItemType
import com.example.model.GlobalSearchResponse
import com.example.model.GlobalSearchResult
import com.example.model.HomeTopicItem
import com.example.model.HtmlCssCourseTab
import com.example.model.HtmlCssLesson
import com.example.model.HtmlCssTech
import com.example.model.JavaCourseTab
import com.example.data.linuxdb.LinuxCurriculumCatalog
import com.example.model.JavaFrameworkInfo
import com.example.model.JavaLesson
import com.example.model.LinuxCourseTab
import com.example.model.MLCourseTab
import com.example.model.MLLesson
import com.example.model.MLPracticalProject
import com.example.model.PythonCourseTab
import com.example.model.PythonLesson
import com.example.model.RCourseTab
import com.example.model.RLesson
import com.example.model.Screen
import com.example.model.TopicCategory
import com.example.data.cyber.CyberSecurityCoreData
import com.example.data.cyber.CyberSecurityLabsAndPracticeData
import com.example.data.cyber.CyberSecuritySystemsAndCryptoData
import com.example.data.dsa.DsaRepository
import com.example.model.CyberSecurityTab
import com.example.model.DsaCourseTab

private data class IndexedSearchEntry(
  val id: String,
  val orderIndex: Int,
  val filterCategory: GlobalSearchCourseFilter,
  val courseName: String,
  val itemType: GlobalSearchItemType,
  val badgeLabel: String,
  val title: String,
  val snippet: String,
  val levelLabel: String,
  val accentColorHex: Long,
  val targetScreen: Screen,
  val titleLower: String,
  val keywordsLower: String,
  val summaryLower: String,
  val codeLower: String,
  val combinedLower: String
)

object GlobalCourseSearchRepository {

  val popularKeywordSuggestions: List<String> = listOf(
    "Pointers",
    "Flexbox",
    "Pandas",
    "ARIMA",
    "Decorators",
    "HashMap",
    "ggplot2",
    "Polymorphism",
    "SQL",
    "Neural Networks"
  )

  private val indexedEntries: List<IndexedSearchEntry> by lazy { buildIndex() }

  fun totalIndexedCount(): Int = indexedEntries.size

  fun search(
    rawQuery: String,
    activeFilter: GlobalSearchCourseFilter = GlobalSearchCourseFilter.ALL,
    maxResults: Int = 80
  ): GlobalSearchResponse {
    val trimmed = rawQuery.trim()
    if (trimmed.isEmpty()) {
      return GlobalSearchResponse(
        query = rawQuery,
        activeFilter = activeFilter,
        results = emptyList(),
        totalMatchesInFilter = 0,
        totalMatchesAcrossAllCourses = 0,
        countsByFilter = emptyMap()
      )
    }

    val queryLower = trimmed.lowercase()
    val tokens = queryLower.split(Regex("\\s+")).filter { it.isNotBlank() }
    val tokenWordPatterns = tokens.map { token ->
      Regex("(^|[^a-z0-9_+#])${Regex.escape(token)}($|[^a-z0-9_+#])")
    }

    val allMatched = ArrayList<GlobalSearchResult>()
    val counts = LinkedHashMap<GlobalSearchCourseFilter, Int>()

    for (entry in indexedEntries) {
      if (!tokens.all { token -> entry.combinedLower.contains(token) }) {
        continue
      }

      var score = 0
      var matchedHint = "Matched in Course Content"

      when {
        entry.titleLower == queryLower -> {
          score += 1200
          matchedHint = "Exact Topic Match"
        }
        entry.titleLower.startsWith(queryLower) -> {
          score += 750
          matchedHint = "Topic Title"
        }
        entry.titleLower.contains(queryLower) -> {
          score += 560
          matchedHint = "Topic Title"
        }
        tokens.all { entry.titleLower.contains(it) } -> {
          score += 420
          matchedHint = "Topic Title"
        }
      }

      var tokenMatchesInTitle = 0
      var tokenMatchesInKeywords = 0
      var tokenMatchesInSummary = 0
      var tokenMatchesInCode = 0

      for (i in tokens.indices) {
        val token = tokens[i]
        val wordPattern = tokenWordPatterns[i]
        if (entry.titleLower.contains(token)) {
          tokenMatchesInTitle++
          score += if (wordPattern.containsMatchIn(entry.titleLower)) 140 else 85
        }
        if (entry.keywordsLower.contains(token)) {
          tokenMatchesInKeywords++
          score += if (wordPattern.containsMatchIn(entry.keywordsLower)) 75 else 45
        }
        if (entry.summaryLower.contains(token)) {
          tokenMatchesInSummary++
          score += if (wordPattern.containsMatchIn(entry.summaryLower)) 45 else 25
        }
        if (entry.codeLower.contains(token)) {
          tokenMatchesInCode++
          score += 18
        }
      }

      if (entry.keywordsLower.contains(queryLower)) {
        score += 180
      }
      if (entry.summaryLower.contains(queryLower)) {
        score += 110
      }

      if (matchedHint == "Matched in Course Content") {
        matchedHint = when {
          tokenMatchesInTitle > 0 -> "Topic Title"
          tokenMatchesInKeywords > 0 -> "Keywords & Section"
          tokenMatchesInSummary > 0 -> "Concept & Explanation"
          tokenMatchesInCode > 0 -> "Syntax & Code"
          else -> "Course Content"
        }
      }

      // Slightly prefer lessons & concepts over generic track summaries on tie
      score += when (entry.itemType) {
        GlobalSearchItemType.LESSON -> 15
        GlobalSearchItemType.PROJECT -> 13
        GlobalSearchItemType.FRAMEWORK -> 12
        GlobalSearchItemType.CONCEPT -> 10
        GlobalSearchItemType.TRACK -> 8
      }

      counts[entry.filterCategory] = (counts[entry.filterCategory] ?: 0) + 1
      allMatched.add(
        GlobalSearchResult(
          id = entry.id,
          filterCategory = entry.filterCategory,
          courseName = entry.courseName,
          itemType = entry.itemType,
          badgeLabel = entry.badgeLabel,
          title = entry.title,
          snippet = entry.snippet,
          levelLabel = entry.levelLabel,
          matchedHint = matchedHint,
          accentColorHex = entry.accentColorHex,
          targetScreen = entry.targetScreen,
          relevanceScore = score
        )
      )
    }

    val orderLookup = indexedEntries.withIndex().associate { it.value.id to it.index }
    allMatched.sortWith(
      compareByDescending<GlobalSearchResult> { it.relevanceScore }
        .thenBy { orderLookup[it.id] ?: Int.MAX_VALUE }
    )

    counts[GlobalSearchCourseFilter.ALL] = allMatched.size

    val filtered = if (activeFilter == GlobalSearchCourseFilter.ALL) {
      allMatched
    } else {
      allMatched.filter { it.filterCategory == activeFilter }
    }

    return GlobalSearchResponse(
      query = rawQuery,
      activeFilter = activeFilter,
      results = filtered.take(maxResults),
      totalMatchesInFilter = filtered.size,
      totalMatchesAcrossAllCourses = allMatched.size,
      countsByFilter = counts
    )
  }

  private fun buildIndex(): List<IndexedSearchEntry> {
    val items = ArrayList<IndexedSearchEntry>(700)
    var order = 0

    // 1. C Programming Lessons (138)
    val cLessons: List<CLesson> =
      CLessonsBeginnerPart1.lessons + CLessonsBeginnerPart2.lessons +
        CLessonsIntermediatePart1.lessons + CLessonsIntermediatePart2.lessons +
        CLessonsAdvancedPart1.lessons + CLessonsAdvancedPart2.lessons
    cLessons.forEach { lesson ->
      items.add(
        createEntry(
          id = "c_${lesson.id}",
          orderIndex = order++,
          filterCategory = GlobalSearchCourseFilter.C,
          courseName = "C Programming",
          itemType = GlobalSearchItemType.LESSON,
          badgeLabel = "C • #${lesson.number} • ${lesson.level.label}",
          title = lesson.topicName,
          snippet = lesson.definition.ifBlank { lesson.introduction },
          levelLabel = lesson.level.label,
          accentColorHex = 0xFF2563EBL,
          targetScreen = Screen.CCourse(
            initialTab = CCourseTab.LESSONS,
            initialLessonId = lesson.id
          ),
          keywords = listOf(
            "C",
            "C programming",
            lesson.sectionTag,
            lesson.level.label,
            lesson.realWorldApplications.joinToString(" "),
            lesson.importantPoints.joinToString(" ")
          ),
          summaryParts = listOf(
            lesson.introduction,
            lesson.definition,
            lesson.detailedExplanation,
            lesson.exampleSummary
          ),
          codeParts = listOf(lesson.syntax, lesson.workingProgram)
        )
      )
    }

    // 2. C++ Programming Lessons (82)
    val cppLessons: List<CppLesson> =
      CppLessonsBeginnerData.lessons +
        CppLessonsIntermediateData.lessons +
        CppLessonsAdvancedPart1.lessons +
        CppLessonsAdvancedPart2.lessons
    cppLessons.forEach { lesson ->
      items.add(
        createEntry(
          id = "cpp_${lesson.id}",
          orderIndex = order++,
          filterCategory = GlobalSearchCourseFilter.CPP,
          courseName = "C++ Programming",
          itemType = GlobalSearchItemType.LESSON,
          badgeLabel = "C++ • #${lesson.number} • ${lesson.level.label}",
          title = lesson.topicName,
          snippet = lesson.definition.ifBlank { lesson.introduction },
          levelLabel = lesson.level.label,
          accentColorHex = 0xFF7C3AEDL,
          targetScreen = Screen.CppCourse(
            initialTab = CppCourseTab.LESSONS,
            initialLessonId = lesson.id
          ),
          keywords = listOf(
            "C++",
            "Cpp",
            "OOP",
            "STL",
            lesson.level.label,
            lesson.realWorldApplications.joinToString(" "),
            lesson.importantPoints.joinToString(" ")
          ),
          summaryParts = listOf(
            lesson.introduction,
            lesson.definition,
            lesson.detailedExplanation,
            lesson.exampleSummary
          ),
          codeParts = listOf(lesson.syntax, lesson.workingProgram)
        )
      )
    }

    // 3. Python Programming Lessons (106)
    val pythonLessons: List<PythonLesson> =
      PythonLessonsBeginnerPart1.lessons + PythonLessonsBeginnerPart2.lessons +
        PythonLessonsIntermediatePart1.lessons + PythonLessonsIntermediatePart2.lessons +
        PythonLessonsAdvancedPart1.lessons + PythonLessonsAdvancedPart2.lessons
    pythonLessons.forEach { lesson ->
      items.add(
        createEntry(
          id = "py_${lesson.id}",
          orderIndex = order++,
          filterCategory = GlobalSearchCourseFilter.PYTHON,
          courseName = "Python",
          itemType = GlobalSearchItemType.LESSON,
          badgeLabel = "Python • #${lesson.number} • ${lesson.level.label}",
          title = lesson.topicName,
          snippet = lesson.definition.ifBlank { lesson.introduction },
          levelLabel = lesson.level.label,
          accentColorHex = 0xFF059669L,
          targetScreen = Screen.PythonCourse(
            initialTab = PythonCourseTab.LESSONS,
            initialLessonId = lesson.id
          ),
          keywords = listOf(
            "Python",
            "Python 3",
            lesson.level.label,
            lesson.realWorldApplications.joinToString(" "),
            lesson.importantPoints.joinToString(" ")
          ),
          summaryParts = listOf(
            lesson.introduction,
            lesson.definition,
            lesson.detailedExplanation,
            lesson.exampleSummary
          ),
          codeParts = listOf(lesson.syntax, lesson.workingProgram)
        )
      )
    }

    // 4. Java Programming Lessons (188) & Frameworks
    val javaLessons: List<JavaLesson> =
      JavaLessonsBeginnerPart1.lessons + JavaLessonsBeginnerPart2.lessons + JavaLessonsBeginnerPart3.lessons +
        JavaLessonsIntermediatePart1.lessons + JavaLessonsIntermediatePart2.lessons + JavaLessonsIntermediatePart3.lessons +
        JavaLessonsAdvancedPart1.lessons + JavaLessonsAdvancedPart2.lessons + JavaLessonsAdvancedPart3.lessons +
        JavaLessonsAdvancedPart4.lessons + JavaLessonsAdvancedPart5.lessons + JavaLessonsAdvancedPart6.lessons
    javaLessons.forEach { lesson ->
      items.add(
        createEntry(
          id = "java_${lesson.id}",
          orderIndex = order++,
          filterCategory = GlobalSearchCourseFilter.JAVA,
          courseName = "Java",
          itemType = GlobalSearchItemType.LESSON,
          badgeLabel = "Java • #${lesson.number} • ${lesson.level.label}",
          title = lesson.topicName,
          snippet = lesson.definition.ifBlank { lesson.introduction },
          levelLabel = lesson.level.label,
          accentColorHex = 0xFFD97706L,
          targetScreen = Screen.JavaCourse(
            initialTab = JavaCourseTab.LESSONS,
            initialLessonId = lesson.id
          ),
          keywords = listOf(
            "Java",
            "JVM",
            lesson.sectionTag,
            lesson.level.label,
            lesson.realWorldApplications.joinToString(" "),
            lesson.importantPoints.joinToString(" ")
          ),
          summaryParts = listOf(
            lesson.introduction,
            lesson.definition,
            lesson.detailedExplanation,
            lesson.exampleSummary
          ),
          codeParts = listOf(lesson.syntax, lesson.workingProgram)
        )
      )
    }
    JavaFrameworksData.frameworks.forEach { fw: JavaFrameworkInfo ->
      items.add(
        createEntry(
          id = "java_fw_${fw.id}",
          orderIndex = order++,
          filterCategory = GlobalSearchCourseFilter.JAVA,
          courseName = "Java Frameworks",
          itemType = GlobalSearchItemType.FRAMEWORK,
          badgeLabel = "Java Framework • ${fw.category.label}",
          title = fw.name,
          snippet = fw.summary,
          levelLabel = fw.category.label,
          accentColorHex = 0xFFD97706L,
          targetScreen = Screen.JavaCourse(initialTab = JavaCourseTab.FRAMEWORKS),
          keywords = listOf("Java", "Framework", fw.category.label, fw.coreVsExternalNote),
          summaryParts = listOf(fw.summary, fw.whatItDoes, fw.whenToUse.joinToString(" ")),
          codeParts = listOf(fw.codeExample)
        )
      )
    }

    // 5. HTML & CSS Lessons (106)
    val htmlCssLessons: List<HtmlCssLesson> =
      HtmlLessonsPart1Data.lessons + HtmlLessonsPart2Data.lessons + HtmlLessonsPart3Data.lessons +
        CssLessonsPart1Data.lessons + CssLessonsPart2Data.lessons + CssLessonsPart3Data.lessons
    htmlCssLessons.forEach { lesson ->
      val isHtml = lesson.tech == HtmlCssTech.HTML
      items.add(
        createEntry(
          id = "hc_${lesson.id}",
          orderIndex = order++,
          filterCategory = GlobalSearchCourseFilter.HTML_CSS,
          courseName = "HTML & CSS",
          itemType = GlobalSearchItemType.LESSON,
          badgeLabel = "${lesson.tech.label} • #${lesson.number} • ${lesson.level.label}",
          title = lesson.topicName,
          snippet = lesson.definition.ifBlank { lesson.introduction },
          levelLabel = lesson.level.label,
          accentColorHex = if (isHtml) 0xFFE11D48L else 0xFF2563EBL,
          targetScreen = Screen.HtmlCssCourse(
            initialTab = HtmlCssCourseTab.LESSONS,
            initialLessonId = lesson.id
          ),
          keywords = listOf(
            "HTML",
            "HTML5",
            "CSS",
            "CSS3",
            "Web",
            "Frontend",
            lesson.tech.label,
            lesson.sectionTag,
            lesson.level.label,
            lesson.realWorldApplications.joinToString(" "),
            lesson.importantPoints.joinToString(" ")
          ),
          summaryParts = listOf(
            lesson.introduction,
            lesson.definition,
            lesson.detailedExplanation
          ),
          codeParts = listOf(lesson.syntax, lesson.htmlCode, lesson.cssCode)
        )
      )
    }

    // 6. R Programming Lessons (94)
    val rLessons: List<RLesson> =
      RLessonsBeginnerData.lessons +
        RLessonsIntermediatePart1Data.lessons + RLessonsIntermediatePart2Data.lessons +
        RLessonsAdvancedPart1Data.lessons + RLessonsAdvancedPart2Data.lessons
    rLessons.forEach { lesson ->
      items.add(
        createEntry(
          id = "r_${lesson.id}",
          orderIndex = order++,
          filterCategory = GlobalSearchCourseFilter.R,
          courseName = "R Programming",
          itemType = GlobalSearchItemType.LESSON,
          badgeLabel = "R • #${lesson.number} • ${lesson.level.label}",
          title = lesson.topicName,
          snippet = lesson.definition.ifBlank { lesson.introduction },
          levelLabel = lesson.level.label,
          accentColorHex = 0xFF7C3AEDL,
          targetScreen = Screen.RCourse(
            initialTab = RCourseTab.LESSONS,
            initialLessonId = lesson.id
          ),
          keywords = listOf(
            "R",
            "R programming",
            "RStudio",
            "CRAN",
            "Statistics",
            lesson.level.label,
            lesson.realWorldApplications.joinToString(" "),
            lesson.importantPoints.joinToString(" ")
          ),
          summaryParts = listOf(
            lesson.introduction,
            lesson.definition,
            lesson.detailedExplanation,
            lesson.exampleSummary
          ),
          codeParts = listOf(lesson.syntax, lesson.workingProgram)
        )
      )
    }

    // 7. Data Science Course Lessons (50)
    val dsLessons: List<DsLesson> =
      DataScienceLessonsPart1Data.lessons +
        DataScienceLessonsPart2Data.lessons +
        DataScienceLessonsPart3Data.lessons +
        DataScienceLessonsPart4Data.lessons +
        DataScienceLessonsPart5Data.lessons
    dsLessons.forEach { lesson ->
      items.add(
        createEntry(
          id = "ds_${lesson.id}",
          orderIndex = order++,
          filterCategory = GlobalSearchCourseFilter.DATA_SCIENCE,
          courseName = "Data Science",
          itemType = GlobalSearchItemType.LESSON,
          badgeLabel = "Data Science • #${lesson.number} • ${lesson.level.label}",
          title = lesson.topicName,
          snippet = lesson.definition.ifBlank { lesson.introduction },
          levelLabel = lesson.level.label,
          accentColorHex = 0xFF059669L,
          targetScreen = Screen.DataScienceCourse(
            initialTab = DataScienceCourseTab.LESSONS,
            initialLessonId = lesson.id
          ),
          keywords = listOf(
            "Data Science",
            lesson.module.title,
            lesson.module.shortLabel,
            lesson.primaryLanguage.label,
            lesson.secondaryLanguage?.label.orEmpty(),
            lesson.level.label,
            lesson.classifications.joinToString(" ") { "${it.name} ${it.description}" },
            lesson.realWorldApplications.joinToString(" "),
            lesson.importantPoints.joinToString(" ")
          ),
          summaryParts = listOf(
            lesson.introduction,
            lesson.definition,
            lesson.detailedExplanation
          ),
          codeParts = listOf(lesson.syntax, lesson.primaryCode, lesson.secondaryCode.orEmpty())
        )
      )
    }

    // 7b. Machine Learning Course Lessons (100) & Practical Projects (10)
    val mlLessons: List<MLLesson> =
      MLLessonsPart1Data.lessons +
        MLLessonsPart2Data.lessons +
        MLLessonsPart3Data.lessons +
        MLLessonsPart4Data.lessons +
        MLLessonsPart5Data.lessons +
        MLLessonsPart6Data.lessons +
        MLLessonsPart7Data.lessons +
        MLLessonsPart8Data.lessons +
        MLLessonsPart9Data.lessons
    mlLessons.forEach { lesson ->
      items.add(
        createEntry(
          id = "ml_${lesson.id}",
          orderIndex = order++,
          filterCategory = GlobalSearchCourseFilter.MACHINE_LEARNING,
          courseName = "Machine Learning",
          itemType = GlobalSearchItemType.LESSON,
          badgeLabel = "ML • M${lesson.module.number} • #${lesson.number} • ${lesson.level.label}",
          title = lesson.topicName,
          snippet = lesson.definition.ifBlank { lesson.introduction },
          levelLabel = lesson.level.label,
          accentColorHex = 0xFFE11D48L,
          targetScreen = Screen.MachineLearningCourse(
            initialTab = MLCourseTab.LESSONS,
            initialLessonId = lesson.id
          ),
          keywords = listOf(
            "Machine Learning",
            "ML",
            "Python",
            lesson.module.title,
            lesson.module.shortLabel,
            lesson.level.label,
            lesson.typesAndClassifications.joinToString(" ") { "${it.name} ${it.description}" },
            lesson.realWorldApplications.joinToString(" "),
            lesson.importantConcepts.joinToString(" "),
            lesson.importantPoints.joinToString(" ")
          ),
          summaryParts = listOf(
            lesson.introduction,
            lesson.definition,
            lesson.detailedExplanation
          ),
          codeParts = listOf(lesson.syntax, lesson.workingProgram)
        )
      )
    }

    MLProjectsData.projects.forEach { project: MLPracticalProject ->
      items.add(
        createEntry(
          id = "ml_proj_${project.id}",
          orderIndex = order++,
          filterCategory = GlobalSearchCourseFilter.MACHINE_LEARNING,
          courseName = "Machine Learning",
          itemType = GlobalSearchItemType.PROJECT,
          badgeLabel = "ML Project #${project.number} • ${project.difficulty}",
          title = project.title,
          snippet = project.projectObjective.ifBlank { project.projectIntroduction },
          levelLabel = project.difficulty,
          accentColorHex = 0xFFE11D48L,
          targetScreen = Screen.MachineLearningCourse(
            initialTab = MLCourseTab.PROJECTS,
            initialProjectId = project.id
          ),
          keywords = listOf(
            "Machine Learning",
            "ML Project",
            project.difficulty,
            project.requiredLibraries.joinToString(" "),
            project.realWorldApplications.joinToString(" ")
          ),
          summaryParts = listOf(
            project.projectIntroduction,
            project.projectObjective,
            project.datasetDetails,
            project.projectResult
          ),
          codeParts = listOf(project.sourceCode)
        )
      )
    }

    // 7c. Artificial Intelligence Course Lessons (222) & Practical Projects (15)
    val aiLessons: List<AiLesson> =
      AiLessonsM1M2Data.lessons +
        AiLessonsM3M4Data.lessons +
        AiLessonsM5Data.lessons +
        AiLessonsM6Data.lessons +
        AiLessonsM7Data.lessons +
        AiLessonsM8Data.lessons +
        AiLessonsM9Data.lessons +
        AiLessonsM10M11Data.lessons +
        AiLessonsM12M13Data.lessons +
        AiLessonsM14M15Data.lessons
    aiLessons.forEach { lesson ->
      items.add(
        createEntry(
          id = "ai_${lesson.id}",
          orderIndex = order++,
          filterCategory = GlobalSearchCourseFilter.AI,
          courseName = "Artificial Intelligence",
          itemType = GlobalSearchItemType.LESSON,
          badgeLabel = "AI • M${lesson.module.number} • #${lesson.number} • ${lesson.level.label}",
          title = lesson.topicName,
          snippet = lesson.definition.ifBlank { lesson.introduction },
          levelLabel = lesson.level.label,
          accentColorHex = 0xFFD97706L,
          targetScreen = Screen.AiCourse(
            initialTab = AiCourseTab.LESSONS,
            initialLessonId = lesson.id
          ),
          keywords = listOf(
            "Artificial Intelligence",
            "AI",
            "Python",
            lesson.module.title,
            lesson.module.shortLabel,
            lesson.level.label,
            lesson.importantTerminology.joinToString(" ") { "${it.term} ${it.meaning}" },
            lesson.typesAndClassifications.joinToString(" ") { "${it.name} ${it.description}" },
            lesson.realWorldApplications.joinToString(" "),
            lesson.importantNotes.joinToString(" ")
          ),
          summaryParts = listOf(
            lesson.introduction,
            lesson.definition,
            lesson.detailedExplanation,
            lesson.completeConceptInfo
          ),
          codeParts = listOf(lesson.syntax, lesson.workingProgram)
        )
      )
    }

    AiProjectsData.projects.forEach { project: AiPracticalProject ->
      items.add(
        createEntry(
          id = "ai_proj_${project.id}",
          orderIndex = order++,
          filterCategory = GlobalSearchCourseFilter.AI,
          courseName = "Artificial Intelligence",
          itemType = GlobalSearchItemType.PROJECT,
          badgeLabel = "AI Project #${project.number} • ${project.difficulty}",
          title = project.title,
          snippet = project.objective.ifBlank { project.overview },
          levelLabel = project.difficulty,
          accentColorHex = 0xFFD97706L,
          targetScreen = Screen.AiCourse(
            initialTab = AiCourseTab.PROJECTS,
            initialProjectId = project.id
          ),
          keywords = listOf(
            "Artificial Intelligence",
            "AI Project",
            project.difficulty,
            project.requiredTechnologies.joinToString(" "),
            project.requiredLibraries.joinToString(" "),
            project.realWorldApplications.joinToString(" ")
          ),
          summaryParts = listOf(
            project.overview,
            project.objective,
            project.datasetInfo,
            project.architecture,
            project.expectedResult
          ),
          codeParts = listOf(project.sourceCode)
        )
      )
    }

    // 7b. Complete Linux Course (358 Topics & 15 Capstone Projects)
    LinuxCurriculumCatalog.allLessons.forEach { lesson ->
      items.add(
        createEntry(
          id = "linux_${lesson.id}",
          orderIndex = order++,
          filterCategory = GlobalSearchCourseFilter.LINUX,
          courseName = "Linux Programming",
          itemType = GlobalSearchItemType.LESSON,
          badgeLabel = "Linux • #${lesson.number} • ${lesson.level.label}",
          title = lesson.topicName,
          snippet = lesson.definition.ifBlank { lesson.introduction },
          levelLabel = lesson.level.label,
          accentColorHex = 0xFF0891B2L,
          targetScreen = Screen.LinuxCourse(
            initialTab = LinuxCourseTab.LESSONS,
            initialLessonId = lesson.id
          ),
          keywords = listOf(
            "Linux",
            "Bash",
            lesson.module.title,
            lesson.level.label,
            lesson.realWorldApplications.joinToString(" ")
          ),
          summaryParts = listOf(
            lesson.introduction,
            lesson.definition,
            lesson.detailedExplanation
          ),
          codeParts = listOf(lesson.syntax, lesson.workingProgram)
        )
      )
    }

    LinuxCurriculumCatalog.allProjects.forEach { project ->
      items.add(
        createEntry(
          id = "linux_proj_${project.id}",
          orderIndex = order++,
          filterCategory = GlobalSearchCourseFilter.LINUX,
          courseName = "Linux Programming",
          itemType = GlobalSearchItemType.PROJECT,
          badgeLabel = "Linux Project • #${project.number}",
          title = project.title,
          snippet = project.overview,
          levelLabel = project.difficulty,
          accentColorHex = 0xFF0891B2L,
          targetScreen = Screen.LinuxCourse(
            initialTab = LinuxCourseTab.PROJECTS,
            initialProjectId = project.id
          ),
          keywords = listOf(
            "Linux",
            "Linux Project",
            project.difficulty,
            project.requiredTools.joinToString(" "),
            project.realWorldApplications.joinToString(" ")
          ),
          summaryParts = listOf(
            project.overview,
            project.objective,
            project.architecture,
            project.expectedResult
          ),
          codeParts = listOf(project.sourceCode)
        )
      )
    }

    // 8. Specialization Tracks & Key Concepts (Campus Prep)
    val trackTopicIdsToIndexConcepts = setOf("campus_prep")
    PbrainRepository.specializationTracks
      .filter { it.id in trackTopicIdsToIndexConcepts }
      .forEach { topic ->
        val screenTarget = Screen.InterviewPrep
        items.add(
          createEntry(
            id = "track_${topic.id}",
            orderIndex = order++,
            filterCategory = GlobalSearchCourseFilter.SPECIALIZATIONS,
            courseName = topic.title,
            itemType = GlobalSearchItemType.TRACK,
            badgeLabel = "${topic.tag} • ${topic.totalLessons} Lessons",
            title = topic.title,
            snippet = topic.subtitle,
            levelLabel = topic.difficulty,
            accentColorHex = colorToHexLong(topic),
            targetScreen = screenTarget,
            keywords = listOf(
              topic.title,
              topic.tag,
              topic.category.displayName,
              topic.difficulty,
              topic.practicalTips.joinToString(" ")
            ),
            summaryParts = listOf(
              topic.subtitle,
              topic.shortDescription,
              topic.keyConcepts.joinToString(" ") { "${it.title} ${it.description}" }
            ),
            codeParts = topic.keyConcepts.mapNotNull { it.codeSnippet }
          )
        )

        topic.keyConcepts.forEachIndexed { idx, concept ->
          items.add(
            createEntry(
              id = "track_concept_${topic.id}_$idx",
              orderIndex = order++,
              filterCategory = GlobalSearchCourseFilter.SPECIALIZATIONS,
              courseName = topic.title,
              itemType = GlobalSearchItemType.CONCEPT,
              badgeLabel = "${topic.title} • Key Concept",
              title = concept.title,
              snippet = concept.description,
              levelLabel = topic.difficulty,
              accentColorHex = colorToHexLong(topic),
              targetScreen = screenTarget,
              keywords = listOf(topic.title, topic.tag, concept.title),
              summaryParts = listOf(concept.description),
              codeParts = listOfNotNull(concept.codeSnippet)
            )
          )
        }
      }

    // 9. Cyber Security Concepts, Tools, Systems, Crypto & Python Labs
    CyberSecurityCoreData.concepts.forEach { concept ->
      items.add(
        createEntry(
          id = "cs_concept_${concept.id}",
          orderIndex = order++,
          filterCategory = GlobalSearchCourseFilter.CYBER_SECURITY,
          courseName = "Cyber Security",
          itemType = GlobalSearchItemType.CONCEPT,
          badgeLabel = "Cyber Security • ${concept.level.label}",
          title = concept.title,
          snippet = concept.definition,
          levelLabel = concept.level.label,
          accentColorHex = 0xFF0F766EL,
          targetScreen = Screen.CyberSecurityCourse(CyberSecurityTab.CONCEPTS),
          keywords = listOf("Cyber Security", concept.domainTag, concept.title) + concept.keyPrinciples,
          summaryParts = listOf(concept.definition, concept.explanation),
          codeParts = listOf(concept.defensiveExample)
        )
      )
    }

    CyberSecurityCoreData.tools.forEach { tool ->
      items.add(
        createEntry(
          id = "cs_tool_${tool.id}",
          orderIndex = order++,
          filterCategory = GlobalSearchCourseFilter.CYBER_SECURITY,
          courseName = "Cyber Security Tools",
          itemType = GlobalSearchItemType.FRAMEWORK,
          badgeLabel = "Cyber Tool • ${tool.category}",
          title = tool.name,
          snippet = tool.purpose,
          levelLabel = tool.level.label,
          accentColorHex = 0xFF0F766EL,
          targetScreen = Screen.CyberSecurityCourse(CyberSecurityTab.TOOLS),
          keywords = listOf("Cyber Security", tool.category, tool.name) + tool.defensiveUseCases,
          summaryParts = listOf(tool.purpose, tool.safetyGuardrail),
          codeParts = listOf(tool.safeCommand)
        )
      )
    }

    CyberSecuritySystemsAndCryptoData.linuxSecurityGuides.forEach { guide ->
      items.add(
        createEntry(
          id = "cs_linux_${guide.id}",
          orderIndex = order++,
          filterCategory = GlobalSearchCourseFilter.CYBER_SECURITY,
          courseName = "Cyber Security (Linux)",
          itemType = GlobalSearchItemType.LESSON,
          badgeLabel = "Linux Security • ${guide.area}",
          title = guide.title,
          snippet = guide.summary,
          levelLabel = guide.level.label,
          accentColorHex = 0xFF0F766EL,
          targetScreen = Screen.CyberSecurityCourse(CyberSecurityTab.LINUX_SEC),
          keywords = listOf("Cyber Security", "Linux Security", guide.area),
          summaryParts = listOf(guide.summary),
          codeParts = guide.safeCommands
        )
      )
    }

    CyberSecurityLabsAndPracticeData.pythonLabs.forEach { lab ->
      items.add(
        createEntry(
          id = "cs_py_${lab.id}",
          orderIndex = order++,
          filterCategory = GlobalSearchCourseFilter.CYBER_SECURITY,
          courseName = "Cyber Security (Python)",
          itemType = GlobalSearchItemType.PROJECT,
          badgeLabel = "Python Security Lab • #${lab.number}",
          title = lab.title,
          snippet = lab.aim.ifBlank { lab.defenseGoal },
          levelLabel = lab.level.label,
          accentColorHex = 0xFF0F766EL,
          targetScreen = Screen.CyberSecurityCourse(CyberSecurityTab.PYTHON_LABS),
          keywords = listOf("Cyber Security", "Python Security", "Matplotlib", lab.title) + lab.chartTypes,
          summaryParts = listOf(lab.defenseGoal, lab.aim, lab.theory),
          codeParts = listOf(lab.sourceCode)
        )
      )
    }

    // 10. DSA 15 Visual Topics & 29 Multi-Language Coding Exercises
    DsaRepository.topics.forEach { dsaTopic ->
      items.add(
        createEntry(
          id = "dsa_topic_${dsaTopic.id.id}",
          orderIndex = order++,
          filterCategory = GlobalSearchCourseFilter.DSA,
          courseName = "DSA Visual Studio",
          itemType = GlobalSearchItemType.CONCEPT,
          badgeLabel = "DSA • ${dsaTopic.id.difficulty}",
          title = dsaTopic.id.title,
          snippet = dsaTopic.id.shortDescription,
          levelLabel = dsaTopic.id.difficulty,
          accentColorHex = 0xFF2563EBL,
          targetScreen = Screen.DsaCourse(
            initialTab = DsaCourseTab.TOPIC_DETAIL,
            initialTopicId = dsaTopic.id.id
          ),
          keywords = listOf("DSA", "Data Structures", "Algorithms", dsaTopic.id.title, dsaTopic.id.categoryHint) + dsaTopic.types,
          summaryParts = listOf(dsaTopic.introduction, dsaTopic.definition, dsaTopic.workingPrinciple, dsaTopic.timeComplexity),
          codeParts = listOf(dsaTopic.pseudocode) + dsaTopic.programmingExamples.map { it.code }
        )
      )
    }

    DsaRepository.practiceProblems.forEach { prob ->
      items.add(
        createEntry(
          id = "dsa_practice_${prob.id}",
          orderIndex = order++,
          filterCategory = GlobalSearchCourseFilter.DSA,
          courseName = "DSA Practice Zone",
          itemType = GlobalSearchItemType.PROJECT,
          badgeLabel = "DSA Practice • ${prob.category.label}",
          title = prob.title,
          snippet = prob.description,
          levelLabel = prob.difficulty.label,
          accentColorHex = 0xFF4F46E5L,
          targetScreen = Screen.DsaCourse(
            initialTab = DsaCourseTab.PRACTICE,
            initialPracticeId = prob.id
          ),
          keywords = listOf("DSA", prob.category.label, prob.difficulty.label, prob.title),
          summaryParts = listOf(prob.description, prob.explanation),
          codeParts = prob.solutionCodeByLanguage.values.toList()
        )
      )
    }

    return items
  }

  private fun colorToHexLong(topic: HomeTopicItem): Long = when (topic.id) {
    "linux" -> 0xFF0891B2L
    "machine_learning" -> 0xFFE11D48L
    "ai" -> 0xFFD97706L
    "campus_prep" -> 0xFFE11D48L
    else -> 0xFF2563EBL
  }

  private fun createEntry(
    id: String,
    orderIndex: Int,
    filterCategory: GlobalSearchCourseFilter,
    courseName: String,
    itemType: GlobalSearchItemType,
    badgeLabel: String,
    title: String,
    snippet: String,
    levelLabel: String,
    accentColorHex: Long,
    targetScreen: Screen,
    keywords: List<String>,
    summaryParts: List<String>,
    codeParts: List<String>
  ): IndexedSearchEntry {
    val titleLower = title.lowercase()
    val keywordsLower = keywords.filter { it.isNotBlank() }.joinToString(" ").lowercase()
    val summaryLower = summaryParts.filter { it.isNotBlank() }.joinToString(" ").lowercase()
    val codeLower = codeParts.filter { it.isNotBlank() }.joinToString(" ").lowercase()
    val combinedLower = "$titleLower $keywordsLower $summaryLower $codeLower"

    return IndexedSearchEntry(
      id = id,
      orderIndex = orderIndex,
      filterCategory = filterCategory,
      courseName = courseName,
      itemType = itemType,
      badgeLabel = badgeLabel,
      title = title,
      snippet = snippet,
      levelLabel = levelLabel,
      accentColorHex = accentColorHex,
      targetScreen = targetScreen,
      titleLower = titleLower,
      keywordsLower = keywordsLower,
      summaryLower = summaryLower,
      codeLower = codeLower,
      combinedLower = combinedLower
    )
  }
}
