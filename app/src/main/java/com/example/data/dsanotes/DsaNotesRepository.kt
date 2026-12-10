package com.example.data.dsanotes

import com.example.model.DsaInterviewQuestion
import com.example.model.DsaNotesDifficultyFilter
import com.example.model.DsaNotesTopic

object DsaNotesRepository {

  val topics: List<DsaNotesTopic> = dsaNotesTopicsPart1 + dsaNotesTopicsPart2

  val questions: List<DsaInterviewQuestion> = (
    dsaQuestionsArraysAndTwoPointers +
      dsaQuestionsWindowStackBs +
      dsaQuestionsLinkedList +
      dsaQuestionsTrees +
      dsaQuestionsHeapBacktrackingGraphs +
      dsaQuestionsDp +
      dsaQuestionsGreedyAndTriesBits
    )

  val finalInterviewChecklist: List<String> = listOf(
    "Explain brute force first, then optimise and state time/space complexity.",
    "Dry-run your code on a small example and an edge case (empty, single element, duplicates, negatives).",
    "Revise patterns, not just answers: the same idea solves many of these questions.",
    "Total questions in this sheet: 123."
  )

  const val SUGGESTED_ORDER_GUIDE: String =
    "Suggested order: Arrays & Hashing -> Two Pointers -> Sliding Window -> Stack -> Binary Search -> Linked List -> Trees -> Heap -> Backtracking -> Graphs -> Dynamic Programming -> Greedy/Intervals -> Tries/Bits."

  const val HOW_TO_USE_GUIDE: String =
    "For each topic, make sure you are comfortable with every item in Know before you start, then solve the questions top to bottom. They are ordered roughly from warm-up to hardest and repeat across Blind 75, NeetCode 150, Striver's SDE sheet, FAANG, and service-company interviews."

  fun topicById(topicId: String): DsaNotesTopic {
    return topics.firstOrNull { it.id == topicId } ?: topics.first()
  }

  fun questionsForTopic(topicId: String): List<DsaInterviewQuestion> {
    return questions.filter { it.topicId == topicId }
  }

  fun questionById(questionId: String): DsaInterviewQuestion {
    return questions.firstOrNull { it.id == questionId } ?: questions.first()
  }

  fun nextTopic(currentTopicId: String): DsaNotesTopic? {
    val idx = topics.indexOfFirst { it.id == currentTopicId }
    return if (idx in 0 until topics.lastIndex) topics[idx + 1] else null
  }

  fun previousTopic(currentTopicId: String): DsaNotesTopic? {
    val idx = topics.indexOfFirst { it.id == currentTopicId }
    return if (idx > 0) topics[idx - 1] else null
  }

  fun nextQuestionInTopic(currentQuestionId: String): DsaInterviewQuestion? {
    val current = questions.firstOrNull { it.id == currentQuestionId } ?: return null
    val list = questionsForTopic(current.topicId)
    val idx = list.indexOfFirst { it.id == currentQuestionId }
    return if (idx in 0 until list.lastIndex) list[idx + 1] else null
  }

  fun previousQuestionInTopic(currentQuestionId: String): DsaInterviewQuestion? {
    val current = questions.firstOrNull { it.id == currentQuestionId } ?: return null
    val list = questionsForTopic(current.topicId)
    val idx = list.indexOfFirst { it.id == currentQuestionId }
    return if (idx > 0) list[idx - 1] else null
  }

  fun filterQuestions(
    topicId: String? = null,
    query: String = "",
    difficultyFilter: DsaNotesDifficultyFilter = DsaNotesDifficultyFilter.ALL,
    bookmarkedOnly: Boolean = false,
    bookmarkedIds: Set<String> = emptySet()
  ): List<DsaInterviewQuestion> {
    val q = query.trim().lowercase()
    return questions.filter { item ->
      val matchTopic = topicId == null || item.topicId == topicId
      val matchDifficulty = item.difficulty.matchesFilter(difficultyFilter)
      val matchBookmark = !bookmarkedOnly || bookmarkedIds.contains(item.id)
      val matchQuery = q.isEmpty() ||
        item.title.lowercase().contains(q) ||
        item.keyIdeaPattern.lowercase().contains(q) ||
        item.problemDescription.lowercase().contains(q) ||
        item.approach.lowercase().contains(q) ||
        item.globalNumber.toString() == q
      matchTopic && matchDifficulty && matchBookmark && matchQuery
    }
  }
}
