package com.example.data.dsa

import com.example.model.DsaLessonEnrichment
import com.example.model.DsaTopicId

/**
 * Provides enriched educational companion content for all 15 DSA Course Hub lessons
 * without altering or replacing any original DsaTopicContent data.
 */
object DsaLessonEnrichmentRepository {
  val all: Map<DsaTopicId, DsaLessonEnrichment> =
    DsaLessonEnrichmentsPart1.enrichments +
      DsaLessonEnrichmentsPart2.items +
      DsaLessonEnrichmentsPart3.items

  fun forTopic(topicId: DsaTopicId): DsaLessonEnrichment? = all[topicId]
}
