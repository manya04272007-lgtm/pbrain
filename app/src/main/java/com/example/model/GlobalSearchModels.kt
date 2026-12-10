package com.example.model

enum class GlobalSearchCourseFilter(val label: String) {
  ALL("All"),
  C("C"),
  CPP("C++"),
  PYTHON("Python"),
  JAVA("Java"),
  HTML_CSS("HTML & CSS"),
  R("R"),
  DATA_SCIENCE("Data Science"),
  MACHINE_LEARNING("Machine Learning"),
  AI("Artificial Intelligence"),
  LINUX("Linux"),
  CYBER_SECURITY("Cyber Security"),
  DSA("DSA"),
  SPECIALIZATIONS("Tracks & Prep")
}

enum class GlobalSearchItemType(val label: String) {
  LESSON("Lesson"),
  PROJECT("Project"),
  CONCEPT("Key Concept"),
  FRAMEWORK("Framework"),
  TRACK("Track")
}

data class GlobalSearchResult(
  val id: String,
  val filterCategory: GlobalSearchCourseFilter,
  val courseName: String,
  val itemType: GlobalSearchItemType,
  val badgeLabel: String,
  val title: String,
  val snippet: String,
  val levelLabel: String,
  val matchedHint: String,
  val accentColorHex: Long,
  val targetScreen: Screen,
  val relevanceScore: Int
)

data class GlobalSearchResponse(
  val query: String,
  val activeFilter: GlobalSearchCourseFilter,
  val results: List<GlobalSearchResult>,
  val totalMatchesInFilter: Int,
  val totalMatchesAcrossAllCourses: Int,
  val countsByFilter: Map<GlobalSearchCourseFilter, Int>
)
