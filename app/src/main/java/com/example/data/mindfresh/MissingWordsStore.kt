package com.example.data.mindfresh

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.missingWordsDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "pbrain_missing_words_prefs"
)

class MissingWordsStore(private val context: Context) {

  private object Keys {
    val COMPLETED = stringPreferencesKey("completed_levels")
    val UNLOCKED = stringPreferencesKey("unlocked_levels")
    val BEST_STARS = stringPreferencesKey("best_stars_by_level")
    val BEST_SCORE = stringPreferencesKey("best_score_by_level")
    val TOTAL_SCORE = intPreferencesKey("total_score")
    val TOTAL_WORDS_FOUND = intPreferencesKey("total_words_found")
  }

  val progressFlow: Flow<MissingWordsProgress> = context.missingWordsDataStore.data.map { prefs ->
    val completed = parseIntSet(prefs[Keys.COMPLETED])
    val unlocked = parseIntSet(prefs[Keys.UNLOCKED]).ifEmpty { setOf(1, 14, 27, 40) } + setOf(1, 14, 27, 40)
    MissingWordsProgress(
      completedLevels = completed,
      unlockedLevels = unlocked,
      bestStarsByLevel = parseIntMap(prefs[Keys.BEST_STARS]),
      bestScoreByLevel = parseIntMap(prefs[Keys.BEST_SCORE]),
      totalScore = prefs[Keys.TOTAL_SCORE] ?: 0,
      totalWordsFound = prefs[Keys.TOTAL_WORDS_FOUND] ?: 0
    )
  }

  suspend fun saveProgress(progress: MissingWordsProgress) {
    context.missingWordsDataStore.edit { prefs ->
      prefs[Keys.COMPLETED] = progress.completedLevels.sorted().joinToString(",")
      prefs[Keys.UNLOCKED] = progress.unlockedLevels.sorted().joinToString(",")
      prefs[Keys.BEST_STARS] = progress.bestStarsByLevel.entries.sortedBy { it.key }.joinToString(",") { "${it.key}:${it.value}" }
      prefs[Keys.BEST_SCORE] = progress.bestScoreByLevel.entries.sortedBy { it.key }.joinToString(",") { "${it.key}:${it.value}" }
      prefs[Keys.TOTAL_SCORE] = progress.totalScore
      prefs[Keys.TOTAL_WORDS_FOUND] = progress.totalWordsFound
    }
  }

  private fun parseIntSet(raw: String?): Set<Int> {
    if (raw.isNullOrBlank()) return emptySet()
    return raw.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
  }

  private fun parseIntMap(raw: String?): Map<Int, Int> {
    if (raw.isNullOrBlank()) return emptyMap()
    return raw.split(",").mapNotNull { token ->
      val parts = token.split(":")
      if (parts.size != 2) return@mapNotNull null
      val k = parts[0].trim().toIntOrNull() ?: return@mapNotNull null
      val v = parts[1].trim().toIntOrNull() ?: return@mapNotNull null
      k to v
    }.toMap()
  }
}
