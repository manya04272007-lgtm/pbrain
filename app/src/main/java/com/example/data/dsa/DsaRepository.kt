package com.example.data.dsa

import com.example.model.DsaPracticeProblem
import com.example.model.DsaTopicContent
import com.example.model.DsaTopicId

object DsaRepository {
  val topics: List<DsaTopicContent> by lazy {
    DsaTopicsCatalogPart1.topics +
      DsaTopicsCatalogPart2.topics +
      DsaTopicsCatalogPart3.topics
  }

  val practiceProblems: List<DsaPracticeProblem> by lazy {
    DsaPracticePart1.problems + DsaPracticePart2.problems
  }

  fun topicById(topicId: DsaTopicId): DsaTopicContent {
    return topics.first { it.id == topicId }
  }

  fun topicByStringId(rawId: String?): DsaTopicContent? {
    if (rawId.isNullOrBlank()) return null
    return topics.firstOrNull { it.id.id == rawId || it.id.name.equals(rawId, ignoreCase = true) }
  }
}
