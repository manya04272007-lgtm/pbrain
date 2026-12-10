package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.cppdb.CppLessonEntity
import com.example.data.cppdb.CppLessonRepository
import com.example.data.cppdb.CppTierWithLessons
import com.example.data.cppdb.PbrainCppDatabase
import com.example.model.CppLevel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CppCurriculumUiState(
  val isLoading: Boolean = true,
  val tiersWithLessons: List<CppTierWithLessons> = emptyList(),
  val allLessons: List<CppLessonEntity> = emptyList(),
  val searchQuery: String = "",
  val showBookmarkedOnly: Boolean = false,
  val lastOpenedLesson: CppLessonEntity? = null,
  val mcqSelections: Map<String, Int> = emptyMap(),
  val mcqSubmittedIds: Set<String> = emptySet(),
  val errorMessage: String? = null
) {
  val totalLessonsCount: Int
    get() = allLessons.size

  val totalCompletedCount: Int
    get() = allLessons.count { it.isCompleted }

  val filteredSearchResults: List<CppLessonEntity>
    get() {
      val q = searchQuery.trim().lowercase()
      return allLessons.filter { lesson ->
        val matchesQuery = q.isEmpty() ||
          lesson.topicName.lowercase().contains(q) ||
          lesson.introduction.lowercase().contains(q) ||
          lesson.definition.lowercase().contains(q)
        val matchesBookmark = !showBookmarkedOnly || lesson.isBookmarked
        matchesQuery && matchesBookmark
      }
    }
}

private data class CppLessonInteractionState(
  val searchQuery: String = "",
  val showBookmarkedOnly: Boolean = false,
  val mcqSelections: Map<String, Int> = emptyMap(),
  val mcqSubmittedIds: Set<String> = emptySet(),
  val errorMessage: String? = null
)

class CppLessonViewModel(
  private val repository: CppLessonRepository
) : ViewModel() {

  private val interactionState = MutableStateFlow(CppLessonInteractionState())

  val uiState: StateFlow<CppCurriculumUiState> = combine(
    repository.tiersWithLessons,
    repository.allLessons,
    repository.lastOpenedLesson,
    interactionState
  ) { tiers, lessons, lastOpened, interaction ->
    CppCurriculumUiState(
      isLoading = lessons.isEmpty() && interaction.errorMessage == null,
      tiersWithLessons = tiers,
      allLessons = lessons,
      searchQuery = interaction.searchQuery,
      showBookmarkedOnly = interaction.showBookmarkedOnly,
      lastOpenedLesson = lastOpened,
      mcqSelections = interaction.mcqSelections,
      mcqSubmittedIds = interaction.mcqSubmittedIds,
      errorMessage = interaction.errorMessage
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = CppCurriculumUiState()
  )

  init {
    viewModelScope.launch {
      runCatching { repository.ensureSeeded() }
        .onFailure { err ->
          interactionState.update {
            it.copy(errorMessage = err.localizedMessage ?: "Failed to initialize C++ curriculum database.")
          }
        }
    }
  }

  fun observeLessonsForTier(level: CppLevel): Flow<List<CppLessonEntity>> =
    repository.observeLessonsByTier(level)

  fun observeLesson(lessonId: String): Flow<CppLessonEntity?> =
    repository.observeLessonById(lessonId)

  fun onSearchQueryChanged(query: String) {
    interactionState.update { it.copy(searchQuery = query) }
  }

  fun toggleBookmarkedOnly() {
    interactionState.update { it.copy(showBookmarkedOnly = !it.showBookmarkedOnly) }
  }

  fun markLessonOpened(lessonId: String) {
    viewModelScope.launch {
      repository.markLessonOpened(lessonId)
    }
  }

  fun toggleLessonCompleted(lessonId: String) {
    viewModelScope.launch {
      repository.toggleLessonCompleted(lessonId)
    }
  }

  fun toggleLessonBookmarked(lessonId: String) {
    viewModelScope.launch {
      repository.toggleLessonBookmarked(lessonId)
    }
  }

  fun selectMcqOption(lessonId: String, optionIndex: Int) {
    if (interactionState.value.mcqSubmittedIds.contains(lessonId)) return
    interactionState.update { state ->
      state.copy(mcqSelections = state.mcqSelections + (lessonId to optionIndex))
    }
  }

  fun submitMcq(lessonId: String) {
    val current = interactionState.value
    if (current.mcqSubmittedIds.contains(lessonId)) return
    if (current.mcqSelections[lessonId] == null) return
    interactionState.update { state ->
      state.copy(mcqSubmittedIds = state.mcqSubmittedIds + lessonId)
    }
  }

  fun adjacentLessonIds(currentLessonId: String): Pair<String?, String?> {
    val ordered = uiState.value.allLessons
    val idx = ordered.indexOfFirst { it.id == currentLessonId }
    if (idx < 0) return null to null
    val prev = ordered.getOrNull(idx - 1)?.id
    val next = ordered.getOrNull(idx + 1)?.id
    return prev to next
  }

  companion object {
    fun factory(context: Context): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          val db = PbrainCppDatabase.getInstance(context.applicationContext)
          val repo = CppLessonRepository(db.cppLessonDao())
          return CppLessonViewModel(repo) as T
        }
      }
  }
}
