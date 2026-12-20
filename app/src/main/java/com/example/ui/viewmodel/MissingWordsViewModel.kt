package com.example.ui.viewmodel

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.mindfresh.GridCoord
import com.example.data.mindfresh.MissingWordBoard
import com.example.data.mindfresh.MissingWordLevel
import com.example.data.mindfresh.MissingWordsDifficulty
import com.example.data.mindfresh.MissingWordsGameEngine
import com.example.data.mindfresh.MissingWordsProgress
import com.example.data.mindfresh.MissingWordsStore
import com.example.data.mindfresh.MissingWordsSubject
import com.example.data.mindfresh.MissingWordsWordBank
import com.example.data.mindfresh.PlacedWord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MissingWordsScreenMode {
  LEVELS,
  PLAYING
}

enum class FeedbackTone {
  NONE,
  SUCCESS,
  ERROR,
  HINT
}

@Immutable
data class MissingWordsUiState(
  val screenMode: MissingWordsScreenMode = MissingWordsScreenMode.LEVELS,
  val selectedDifficultyFilter: MissingWordsDifficulty? = null,
  val selectedSubjectFilter: MissingWordsSubject? = null,
  val currentBoard: MissingWordBoard? = null,
  val currentWordIndex: Int = 0,
  val foundWordIds: Set<String> = emptySet(),
  val selectedCoords: List<GridCoord> = emptyList(),
  val magnifierCoord: GridCoord? = null,
  val hintHighlightCoords: Set<GridCoord> = emptySet(),
  val hintsRevealedForWord: Int = 0,
  val totalHintsUsedInLevel: Int = 0,
  val wrongAttemptsInLevel: Int = 0,
  val feedbackMessage: String? = null,
  val feedbackTone: FeedbackTone = FeedbackTone.NONE,
  val celebrationVisible: Boolean = false,
  val lastEarnedStars: Int = 0,
  val lastEarnedScore: Int = 0,
  val errorShakeToken: Int = 0,
  val successPopToken: Int = 0,
  val progress: MissingWordsProgress = MissingWordsProgress()
) {
  val currentPlacedWord: PlacedWord?
    get() = currentBoard?.placedWords?.getOrNull(currentWordIndex)

  val selectedText: String
    get() = currentBoard?.let { MissingWordsGameEngine.selectedString(it, selectedCoords) }.orEmpty()

  val totalWordsInLevel: Int
    get() = currentBoard?.placedWords?.size ?: 0

  val solvedCoords: Set<GridCoord>
    get() {
      val board = currentBoard ?: return emptySet()
      return board.placedWords
        .filter { it.entry.id in foundWordIds }
        .flatMap { it.coords }
        .toSet()
    }

  val filteredLevels: List<MissingWordLevel>
    get() = MissingWordsWordBank.levels.filter { level ->
      (selectedDifficultyFilter == null || level.difficulty == selectedDifficultyFilter) &&
        (selectedSubjectFilter == null || level.subject == selectedSubjectFilter)
    }

  val nextLevelNumber: Int?
    get() {
      val cur = currentBoard?.level?.levelNumber ?: return null
      return if (cur < MissingWordsWordBank.levels.size) cur + 1 else null
    }
}

class MissingWordsViewModel(
  private val store: MissingWordsStore? = null
) : ViewModel() {

  private val _uiState = MutableStateFlow(MissingWordsUiState())
  val uiState: StateFlow<MissingWordsUiState> = _uiState.asStateFlow()

  init {
    store?.let { s ->
      viewModelScope.launch {
        s.progressFlow.collect { saved ->
          _uiState.update { it.copy(progress = saved) }
        }
      }
    }
  }

  fun setDifficultyFilter(difficulty: MissingWordsDifficulty?) {
    _uiState.update { it.copy(selectedDifficultyFilter = difficulty) }
  }

  fun setSubjectFilter(subject: MissingWordsSubject?) {
    _uiState.update { it.copy(selectedSubjectFilter = subject) }
  }

  fun openLevelMap() {
    _uiState.update {
      it.copy(
        screenMode = MissingWordsScreenMode.LEVELS,
        celebrationVisible = false,
        feedbackMessage = null,
        feedbackTone = FeedbackTone.NONE
      )
    }
  }

  fun startLevel(levelNumber: Int) {
    val level = MissingWordsWordBank.levelByNumber(levelNumber)
    val board = MissingWordsGameEngine.buildBoard(level)
    val startWord = board.placedWords.firstOrNull()
    val startFocus = startWord?.coords?.firstOrNull()
    _uiState.update {
      it.copy(
        screenMode = MissingWordsScreenMode.PLAYING,
        currentBoard = board,
        currentWordIndex = 0,
        foundWordIds = emptySet(),
        selectedCoords = emptyList(),
        magnifierCoord = startFocus,
        hintHighlightCoords = emptySet(),
        hintsRevealedForWord = 0,
        totalHintsUsedInLevel = 0,
        wrongAttemptsInLevel = 0,
        feedbackMessage = null,
        feedbackTone = FeedbackTone.NONE,
        celebrationVisible = false,
        lastEarnedStars = 0,
        lastEarnedScore = 0
      )
    }
  }

  fun toggleOrSelectTile(coord: GridCoord) {
    val state = _uiState.value
    val board = state.currentBoard ?: return
    if (state.celebrationVisible) return
    if (coord.row !in 0 until board.gridSize || coord.col !in 0 until board.gridSize) return

    val targetLen = state.currentPlacedWord?.entry?.missingWord?.length ?: 7
    val current = state.selectedCoords
    val updated = when {
      current.isNotEmpty() && current.last() == coord -> current.dropLast(1)
      coord in current -> current
      current.size >= targetLen -> current
      else -> current + coord
    }

    _uiState.update {
      it.copy(
        selectedCoords = updated,
        magnifierCoord = coord,
        feedbackMessage = if (it.feedbackTone == FeedbackTone.ERROR) null else it.feedbackMessage,
        feedbackTone = if (it.feedbackTone == FeedbackTone.ERROR) FeedbackTone.NONE else it.feedbackTone
      )
    }
  }

  fun beginDragAt(coord: GridCoord) {
    val state = _uiState.value
    val board = state.currentBoard ?: return
    if (state.celebrationVisible) return
    if (coord.row !in 0 until board.gridSize || coord.col !in 0 until board.gridSize) return
    _uiState.update {
      it.copy(
        selectedCoords = listOf(coord),
        magnifierCoord = coord,
        feedbackMessage = if (it.feedbackTone == FeedbackTone.ERROR) null else it.feedbackMessage,
        feedbackTone = if (it.feedbackTone == FeedbackTone.ERROR) FeedbackTone.NONE else it.feedbackTone
      )
    }
  }

  fun extendDragTo(coord: GridCoord) {
    val state = _uiState.value
    val board = state.currentBoard ?: return
    if (state.celebrationVisible) return
    if (coord.row !in 0 until board.gridSize || coord.col !in 0 until board.gridSize) return
    val targetLen = state.currentPlacedWord?.entry?.missingWord?.length ?: 7
    val current = state.selectedCoords
    if (current.isEmpty()) {
      beginDragAt(coord)
      return
    }
    if (current.last() == coord) {
      _uiState.update { it.copy(magnifierCoord = coord) }
      return
    }
    if (current.size >= 2 && current[current.size - 2] == coord) {
      _uiState.update {
        it.copy(
          selectedCoords = current.dropLast(1),
          magnifierCoord = coord
        )
      }
      return
    }
    if (coord in current || current.size >= targetLen) {
      _uiState.update { it.copy(magnifierCoord = coord) }
      return
    }
    _uiState.update {
      it.copy(
        selectedCoords = current + coord,
        magnifierCoord = coord
      )
    }
  }

  fun clearSelection() {
    _uiState.update { it.copy(selectedCoords = emptyList()) }
  }

  fun requestHint() {
    val state = _uiState.value
    val placed = state.currentPlacedWord ?: return
    if (state.celebrationVisible) return

    val nextStep = state.hintsRevealedForWord + 1
    val revealCount = nextStep.coerceAtMost(placed.coords.size)
    val highlighted = placed.coords.take(revealCount).toSet()
    val firstLetter = placed.entry.missingWord.first()
    val msg = when (nextStep) {
      1 -> "Hint: ${placed.entry.hint} Look ${placed.direction.label} starting near '$firstLetter'."
      else -> "Hint ($revealCount/${placed.entry.missingWord.length} letters glowing): ${placed.entry.hint}"
    }

    _uiState.update {
      it.copy(
        hintsRevealedForWord = nextStep,
        totalHintsUsedInLevel = it.totalHintsUsedInLevel + 1,
        hintHighlightCoords = highlighted,
        magnifierCoord = placed.coords.getOrNull(revealCount - 1) ?: placed.coords.first(),
        feedbackMessage = msg,
        feedbackTone = FeedbackTone.HINT
      )
    }
  }

  fun checkAnswer() {
    val state = _uiState.value
    val board = state.currentBoard ?: return
    val placed = state.currentPlacedWord ?: return
    if (state.celebrationVisible) return

    val typed = state.selectedText
    if (typed.isBlank()) {
      _uiState.update {
        it.copy(
          feedbackMessage = "Tap or drag across letters in the grid to fill the blanks!",
          feedbackTone = FeedbackTone.HINT
        )
      }
      return
    }

    val isMatch = MissingWordsGameEngine.checkSelection(board, placed.entry.missingWord, state.selectedCoords)
    if (!isMatch && MissingWordsGameEngine.checkSelection(placed.entry.missingWord, typed) &&
      !MissingWordsGameEngine.isStraightContiguousLine(state.selectedCoords)
    ) {
      _uiState.update {
        it.copy(
          wrongAttemptsInLevel = it.wrongAttemptsInLevel + 1,
          selectedCoords = emptyList(),
          hintHighlightCoords = setOf(placed.coords.first()),
          magnifierCoord = placed.coords.first(),
          errorShakeToken = it.errorShakeToken + 1,
          feedbackMessage = "Select '${placed.entry.missingWord}' in one continuous straight line (${placed.direction.label}) starting from the glowing letter!",
          feedbackTone = FeedbackTone.ERROR
        )
      }
      return
    }
    if (isMatch) {
      val updatedFound = state.foundWordIds + placed.entry.id
      val allFound = updatedFound.size >= board.placedWords.size
      if (allFound) {
        val earnedStars = MissingWordsGameEngine.computeStars(
          hintsUsed = state.totalHintsUsedInLevel,
          wrongAttempts = state.wrongAttemptsInLevel
        )
        val earnedScore = MissingWordsGameEngine.computeScore(
          difficulty = board.level.difficulty,
          stars = earnedStars,
          wordsFound = board.placedWords.size
        )
        val curLevelNum = board.level.levelNumber
        val nextLevelNum = (curLevelNum + 1).takeIf { it <= MissingWordsWordBank.levels.size }
        val prevProgress = state.progress
        val prevBestScore = prevProgress.bestScoreByLevel[curLevelNum] ?: 0
        val newBestStars = maxOf(prevProgress.bestStarsByLevel[curLevelNum] ?: 0, earnedStars)
        val newBestScore = maxOf(prevBestScore, earnedScore)
        val scoreDelta = (newBestScore - prevBestScore).coerceAtLeast(0)
        val updatedProgress = prevProgress.copy(
          completedLevels = prevProgress.completedLevels + curLevelNum,
          unlockedLevels = buildSet {
            addAll(prevProgress.unlockedLevels)
            add(curLevelNum)
            if (nextLevelNum != null) add(nextLevelNum)
          },
          bestStarsByLevel = prevProgress.bestStarsByLevel + (curLevelNum to newBestStars),
          bestScoreByLevel = prevProgress.bestScoreByLevel + (curLevelNum to newBestScore),
          totalScore = prevProgress.totalScore + if (scoreDelta > 0) scoreDelta else 0,
          totalWordsFound = prevProgress.totalWordsFound + if (curLevelNum !in prevProgress.completedLevels) board.placedWords.size else 0
        )

        _uiState.update {
          it.copy(
            foundWordIds = updatedFound,
            selectedCoords = emptyList(),
            hintHighlightCoords = emptySet(),
            feedbackMessage = "Well done, Programmer!",
            feedbackTone = FeedbackTone.SUCCESS,
            celebrationVisible = true,
            lastEarnedStars = earnedStars,
            lastEarnedScore = earnedScore,
            successPopToken = it.successPopToken + 1,
            progress = updatedProgress
          )
        }
        store?.let { s ->
          viewModelScope.launch { s.saveProgress(updatedProgress) }
        }
      } else {
        val nextIdx = (state.currentWordIndex + 1 until board.placedWords.size)
          .firstOrNull { board.placedWords[it].entry.id !in updatedFound }
          ?: board.placedWords.indexOfFirst { it.entry.id !in updatedFound }
            .coerceAtLeast(0)
        val nextPlaced = board.placedWords[nextIdx]
        _uiState.update {
          it.copy(
            foundWordIds = updatedFound,
            currentWordIndex = nextIdx,
            selectedCoords = emptyList(),
            hintHighlightCoords = emptySet(),
            hintsRevealedForWord = 0,
            magnifierCoord = nextPlaced.coords.firstOrNull(),
            feedbackMessage = "Awesome! Found ${placed.entry.missingWord}!",
            feedbackTone = FeedbackTone.SUCCESS,
            successPopToken = it.successPopToken + 1
          )
        }
      }
    } else {
      val hintWord = placed.entry
      val firstChar = hintWord.missingWord.first()
      _uiState.update {
        it.copy(
          wrongAttemptsInLevel = it.wrongAttemptsInLevel + 1,
          selectedCoords = emptyList(),
          hintHighlightCoords = setOf(placed.coords.first()),
          magnifierCoord = placed.coords.first(),
          errorShakeToken = it.errorShakeToken + 1,
          feedbackMessage = "Not quite ('$typed'). Try again! Hint: starts with '$firstChar', runs ${placed.direction.label}. (${hintWord.hint})",
          feedbackTone = FeedbackTone.ERROR
        )
      }
    }
  }

  fun goToNextLevel() {
    val next = _uiState.value.nextLevelNumber
    if (next != null) {
      startLevel(next)
    } else {
      openLevelMap()
    }
  }

  companion object {
    fun factory(context: Context): ViewModelProvider.Factory {
      val appCtx = context.applicationContext
      return object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return MissingWordsViewModel(store = MissingWordsStore(appCtx)) as T
        }
      }
    }
  }
}
