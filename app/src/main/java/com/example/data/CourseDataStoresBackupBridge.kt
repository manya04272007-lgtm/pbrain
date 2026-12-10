package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.example.model.CourseSetsBackupDto
import com.example.model.DsScriptBackupDto
import com.example.model.HtmlCssPageBackupDto
import com.example.model.SavedProgramBackupDto
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.first

internal data class CourseDataStoresBackupSnapshot(
  val savedPrograms: List<SavedProgramBackupDto>,
  val savedHtmlCssPages: List<HtmlCssPageBackupDto>,
  val savedDataScienceScripts: List<DsScriptBackupDto>,
  val courseSets: CourseSetsBackupDto
)

/**
 * Reads and merges user-authored saved programs, scripts, HTML/CSS pages, and course progress
 * across shared DataStore instances without opening duplicate DataStore delegates.
 */
internal class CourseDataStoresBackupBridge(context: Context) {

  private val appContext = context.applicationContext

  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val savedProgramsAdapter = moshi.adapter<List<SavedProgramDto>>(
    Types.newParameterizedType(List::class.java, SavedProgramDto::class.java)
  )
  private val htmlPagesAdapter = moshi.adapter<List<SavedHtmlCssPageDto>>(
    Types.newParameterizedType(List::class.java, SavedHtmlCssPageDto::class.java)
  )
  private val dsScriptsAdapter = moshi.adapter<List<SavedDsScriptDto>>(
    Types.newParameterizedType(List::class.java, SavedDsScriptDto::class.java)
  )

  private data class ProgramScopeSpec(
    val scopeId: String,
    val store: (Context) -> DataStore<Preferences>,
    val keyName: String
  )

  private val programScopes = listOf(
    ProgramScopeSpec("c", { it.cCourseDataStore }, "c_saved_programs_json"),
    ProgramScopeSpec("cpp", { it.cCourseDataStore }, "cpp_saved_programs_json"),
    ProgramScopeSpec("py", { it.cCourseDataStore }, "py_saved_programs_json"),
    ProgramScopeSpec("java", { it.cCourseDataStore }, "java_saved_programs_json"),
    ProgramScopeSpec("r", { it.cCourseDataStore }, "r_saved_programs_json"),
    ProgramScopeSpec("ml", { it.mlCourseDataStore }, "ml_saved_programs_json"),
    ProgramScopeSpec("ai", { it.aiCourseDataStore }, "ai_saved_programs_json"),
    ProgramScopeSpec("linux", { it.linuxCourseDataStore }, "linux_saved_scripts_json")
  )

  private val cCourseStringSetKeys = listOf(
    "c_completed_lessons", "c_completed_programs", "c_answered_questions", "c_correct_questions",
    "cpp_completed_lessons", "cpp_completed_programs", "cpp_solved_practice",
    "cpp_answered_quizzes", "cpp_correct_quizzes",
    "py_completed_lessons", "py_completed_programs", "py_completed_projects",
    "py_solved_practice", "py_answered_quizzes", "py_correct_quizzes",
    "java_completed_lessons", "java_completed_programs", "java_completed_projects",
    "java_explored_frameworks", "java_solved_practice", "java_answered_quizzes", "java_correct_quizzes",
    "r_completed_lessons", "r_bookmarked_lessons", "r_completed_programs",
    "r_solved_practice", "r_answered_quizzes", "r_correct_quizzes", "r_wrong_quizzes",
    "html_css_completed_lessons", "html_css_bookmarked_lessons", "html_css_completed_programs",
    "html_css_completed_projects", "html_css_completed_practice", "html_css_completed_daily",
    "html_css_answered_quizzes", "html_css_correct_quizzes", "html_css_wrong_quizzes",
    "ds_completed_lessons", "ds_bookmarked_lessons", "ds_completed_programs",
    "ds_completed_projects", "ds_completed_practice", "ds_answered_quizzes",
    "ds_correct_quizzes", "ds_wrong_quizzes"
  )

  private val cCourseIntKeys = listOf(
    "c_final_test_best_score",
    "cpp_quiz_best_beginner", "cpp_quiz_best_intermediate", "cpp_quiz_best_advanced",
    "py_quiz_best_beginner", "py_quiz_best_intermediate", "py_quiz_best_advanced",
    "java_quiz_best_beginner", "java_quiz_best_intermediate", "java_quiz_best_advanced",
    "r_quiz_best_beginner", "r_quiz_best_intermediate", "r_quiz_best_advanced",
    "html_css_html_quiz_best_b", "html_css_html_quiz_best_i", "html_css_html_quiz_best_a",
    "html_css_css_quiz_best_b", "html_css_css_quiz_best_i", "html_css_css_quiz_best_a",
    "ds_quiz_best_beginner", "ds_quiz_best_intermediate", "ds_quiz_best_advanced"
  )

  private val cCourseStringKeys = listOf(
    "cpp_last_opened_lesson", "py_last_opened_lesson", "java_last_opened_lesson",
    "r_last_opened_lesson", "html_css_last_opened_lesson", "ds_last_opened_lesson"
  )

  private val mlSetKeys = listOf(
    "ml_completed_lessons", "ml_completed_programs", "ml_completed_projects",
    "ml_solved_practice", "ml_answered_quizzes", "ml_correct_quizzes"
  )
  private val mlIntKeys = listOf(
    "ml_quiz_best_beginner", "ml_quiz_best_intermediate", "ml_quiz_best_advanced"
  )

  private val aiSetKeys = listOf(
    "ai_completed_lessons", "ai_bookmarked_lessons", "ai_completed_programs",
    "ai_completed_projects", "ai_solved_practice", "ai_answered_quizzes", "ai_correct_quizzes"
  )
  private val aiIntKeys = listOf(
    "ai_quiz_best_beginner", "ai_quiz_best_intermediate", "ai_quiz_best_advanced"
  )

  private val linuxSetKeys = listOf(
    "linux_completed_lessons", "linux_bookmarked_lessons", "linux_completed_programs",
    "linux_completed_projects", "linux_solved_practice", "linux_answered_quizzes", "linux_correct_quizzes"
  )
  private val linuxIntKeys = listOf(
    "linux_quiz_best_beginner", "linux_quiz_best_intermediate", "linux_quiz_best_advanced"
  )

  private val cExtSetKeys = listOf(
    "c_full_completed_lessons", "c_full_completed_programs", "c_completed_projects",
    "c_solved_practice", "c_answered_quizzes", "c_correct_quizzes"
  )
  private val cExtIntKeys = listOf(
    "c_quiz_best_beginner", "c_quiz_best_intermediate", "c_quiz_best_advanced"
  )

  suspend fun readSnapshot(): CourseDataStoresBackupSnapshot {
    val cPrefs = appContext.cCourseDataStore.data.first()
    val mlPrefs = appContext.mlCourseDataStore.data.first()
    val aiPrefs = appContext.aiCourseDataStore.data.first()
    val linuxPrefs = appContext.linuxCourseDataStore.data.first()
    val cExtPrefs = appContext.cExtendedDataStore.data.first()

    val prefsByScope: Map<String, Preferences> = mapOf(
      "c" to cPrefs, "cpp" to cPrefs, "py" to cPrefs, "java" to cPrefs, "r" to cPrefs,
      "ml" to mlPrefs, "ai" to aiPrefs, "linux" to linuxPrefs
    )

    val allPrograms = mutableListOf<SavedProgramBackupDto>()
    programScopes.forEach { spec ->
      val prefs = prefsByScope[spec.scopeId] ?: return@forEach
      val rawJson = prefs[stringPreferencesKey(spec.keyName)]
      decodePrograms(rawJson).forEach { dto ->
        allPrograms.add(
          SavedProgramBackupDto(
            courseScope = spec.scopeId,
            id = dto.id,
            title = dto.title,
            code = dto.code,
            stdin = dto.stdin,
            savedAtMillis = dto.savedAtMillis,
            languageId = dto.languageId
          )
        )
      }
    }

    val htmlPages = decodeHtmlPages(cPrefs[stringPreferencesKey("html_css_saved_pages_json")]).map {
      HtmlCssPageBackupDto(
        id = it.id,
        title = it.title,
        htmlCode = it.htmlCode,
        cssCode = it.cssCode,
        savedAtMillis = it.savedAtMillis
      )
    }

    val dsScripts = decodeDsScripts(cPrefs[stringPreferencesKey("ds_saved_scripts_json")]).map {
      DsScriptBackupDto(
        id = it.id,
        title = it.title,
        languageName = it.languageName,
        code = it.code,
        stdin = it.stdin,
        savedAtMillis = it.savedAtMillis
      )
    }

    val setsMap = mutableMapOf<String, List<String>>()
    val intsMap = mutableMapOf<String, Int>()
    val stringsMap = mutableMapOf<String, String>()

    fun captureSets(prefs: Preferences, keys: List<String>) {
      keys.forEach { k ->
        val values = prefs[stringSetPreferencesKey(k)].orEmpty()
        if (values.isNotEmpty()) setsMap[k] = values.sorted()
      }
    }

    fun captureInts(prefs: Preferences, keys: List<String>) {
      keys.forEach { k ->
        val value = prefs[intPreferencesKey(k)] ?: 0
        if (value > 0) intsMap[k] = value
      }
    }

    fun captureStrings(prefs: Preferences, keys: List<String>) {
      keys.forEach { k ->
        val value = prefs[stringPreferencesKey(k)]
        if (!value.isNullOrBlank()) stringsMap[k] = value
      }
    }

    captureSets(cPrefs, cCourseStringSetKeys)
    captureInts(cPrefs, cCourseIntKeys)
    captureStrings(cPrefs, cCourseStringKeys)

    captureSets(mlPrefs, mlSetKeys)
    captureInts(mlPrefs, mlIntKeys)
    captureStrings(mlPrefs, listOf("ml_last_opened_lesson"))

    captureSets(aiPrefs, aiSetKeys)
    captureInts(aiPrefs, aiIntKeys)
    captureStrings(aiPrefs, listOf("ai_last_opened_lesson"))

    captureSets(linuxPrefs, linuxSetKeys)
    captureInts(linuxPrefs, linuxIntKeys)
    captureStrings(linuxPrefs, listOf("linux_last_opened_lesson"))

    captureSets(cExtPrefs, cExtSetKeys)
    captureInts(cExtPrefs, cExtIntKeys)
    captureStrings(cExtPrefs, listOf("c_last_opened_lesson"))

    return CourseDataStoresBackupSnapshot(
      savedPrograms = allPrograms,
      savedHtmlCssPages = htmlPages,
      savedDataScienceScripts = dsScripts,
      courseSets = CourseSetsBackupDto(
        stringSetsByKey = setsMap,
        intMetricsByKey = intsMap,
        stringValuesByKey = stringsMap
      )
    )
  }

  /**
   * Restores all saved programs, web pages, DS scripts, and course progress sets with strict
   * deduplication. Returns Pair(restoredProgramsCount, duplicatesSkippedCount).
   */
  suspend fun restoreMerged(snapshot: CourseDataStoresBackupSnapshot): Pair<Int, Int> {
    var addedPrograms = 0
    var skippedDuplicates = 0

    val programsByScope = snapshot.savedPrograms.groupBy { it.courseScope }

    // 1. Merge cCourseDataStore (C, C++, Python, Java, R, HtmlCss, DS)
    appContext.cCourseDataStore.edit { prefs ->
      listOf("c", "cpp", "py", "java", "r").forEach { scopeId ->
        val spec = programScopes.first { it.scopeId == scopeId }
        val key = stringPreferencesKey(spec.keyName)
        val incomingForScope = programsByScope[scopeId].orEmpty()
        if (incomingForScope.isNotEmpty()) {
          val current = decodePrograms(prefs[key]).toMutableList()
          val seenIds = current.map { it.id }.toMutableSet()
          val seenSignatures = current.map { programSignature(it.languageId, it.title, it.code) }.toMutableSet()
          incomingForScope.forEach { inc ->
            val sig = programSignature(inc.languageId, inc.title, inc.code)
            if (seenIds.contains(inc.id) || seenSignatures.contains(sig)) {
              skippedDuplicates++
            } else {
              current.add(
                SavedProgramDto(
                  id = inc.id,
                  title = inc.title,
                  code = inc.code,
                  stdin = inc.stdin,
                  savedAtMillis = inc.savedAtMillis,
                  languageId = inc.languageId
                )
              )
              seenIds.add(inc.id)
              seenSignatures.add(sig)
              addedPrograms++
            }
          }
          prefs[key] = savedProgramsAdapter.toJson(current.sortedByDescending { it.savedAtMillis })
        }
      }

      // HtmlCss saved pages
      if (snapshot.savedHtmlCssPages.isNotEmpty()) {
        val key = stringPreferencesKey("html_css_saved_pages_json")
        val current = decodeHtmlPages(prefs[key]).toMutableList()
        val seenIds = current.map { it.id }.toMutableSet()
        val seenSig = current.map { "${it.title.trim().lowercase()}|${it.htmlCode.trim()}|${it.cssCode.trim()}" }.toMutableSet()
        snapshot.savedHtmlCssPages.forEach { page ->
          val sig = "${page.title.trim().lowercase()}|${page.htmlCode.trim()}|${page.cssCode.trim()}"
          if (seenIds.contains(page.id) || seenSig.contains(sig)) {
            skippedDuplicates++
          } else {
            current.add(
              SavedHtmlCssPageDto(
                id = page.id,
                title = page.title,
                htmlCode = page.htmlCode,
                cssCode = page.cssCode,
                savedAtMillis = page.savedAtMillis
              )
            )
            seenIds.add(page.id)
            seenSig.add(sig)
            addedPrograms++
          }
        }
        prefs[key] = htmlPagesAdapter.toJson(current.sortedByDescending { it.savedAtMillis }.take(40))
      }

      // Data Science saved scripts
      if (snapshot.savedDataScienceScripts.isNotEmpty()) {
        val key = stringPreferencesKey("ds_saved_scripts_json")
        val current = decodeDsScripts(prefs[key]).toMutableList()
        val seenIds = current.map { it.id }.toMutableSet()
        val seenSig = current.map { programSignature(it.languageName, it.title, it.code) }.toMutableSet()
        snapshot.savedDataScienceScripts.forEach { script ->
          val sig = programSignature(script.languageName, script.title, script.code)
          if (seenIds.contains(script.id) || seenSig.contains(sig)) {
            skippedDuplicates++
          } else {
            current.add(
              SavedDsScriptDto(
                id = script.id,
                title = script.title,
                languageName = script.languageName,
                code = script.code,
                stdin = script.stdin,
                savedAtMillis = script.savedAtMillis
              )
            )
            seenIds.add(script.id)
            seenSig.add(sig)
            addedPrograms++
          }
        }
        prefs[key] = dsScriptsAdapter.toJson(current.sortedByDescending { it.savedAtMillis }.take(40))
      }

      mergeCourseSetsIntoPrefs(prefs, snapshot.courseSets, cCourseStringSetKeys, cCourseIntKeys, cCourseStringKeys)
    }

    // 2. Merge ML, AI, Linux, CExtended stores
    mergeScopedStore(
      store = appContext.mlCourseDataStore,
      programKeyName = "ml_saved_programs_json",
      incomingPrograms = programsByScope["ml"].orEmpty(),
      courseSets = snapshot.courseSets,
      setKeys = mlSetKeys,
      intKeys = mlIntKeys,
      stringKeys = listOf("ml_last_opened_lesson")
    ).also { (added, skipped) ->
      addedPrograms += added
      skippedDuplicates += skipped
    }

    mergeScopedStore(
      store = appContext.aiCourseDataStore,
      programKeyName = "ai_saved_programs_json",
      incomingPrograms = programsByScope["ai"].orEmpty(),
      courseSets = snapshot.courseSets,
      setKeys = aiSetKeys,
      intKeys = aiIntKeys,
      stringKeys = listOf("ai_last_opened_lesson")
    ).also { (added, skipped) ->
      addedPrograms += added
      skippedDuplicates += skipped
    }

    mergeScopedStore(
      store = appContext.linuxCourseDataStore,
      programKeyName = "linux_saved_scripts_json",
      incomingPrograms = programsByScope["linux"].orEmpty(),
      courseSets = snapshot.courseSets,
      setKeys = linuxSetKeys,
      intKeys = linuxIntKeys,
      stringKeys = listOf("linux_last_opened_lesson")
    ).also { (added, skipped) ->
      addedPrograms += added
      skippedDuplicates += skipped
    }

    appContext.cExtendedDataStore.edit { prefs ->
      mergeCourseSetsIntoPrefs(prefs, snapshot.courseSets, cExtSetKeys, cExtIntKeys, listOf("c_last_opened_lesson"))
    }

    return addedPrograms to skippedDuplicates
  }

  private suspend fun mergeScopedStore(
    store: DataStore<Preferences>,
    programKeyName: String,
    incomingPrograms: List<SavedProgramBackupDto>,
    courseSets: CourseSetsBackupDto,
    setKeys: List<String>,
    intKeys: List<String>,
    stringKeys: List<String>
  ): Pair<Int, Int> {
    var added = 0
    var skipped = 0
    store.edit { prefs ->
      if (incomingPrograms.isNotEmpty()) {
        val key = stringPreferencesKey(programKeyName)
        val current = decodePrograms(prefs[key]).toMutableList()
        val seenIds = current.map { it.id }.toMutableSet()
        val seenSignatures = current.map { programSignature(it.languageId, it.title, it.code) }.toMutableSet()
        incomingPrograms.forEach { inc ->
          val sig = programSignature(inc.languageId, inc.title, inc.code)
          if (seenIds.contains(inc.id) || seenSignatures.contains(sig)) {
            skipped++
          } else {
            current.add(
              SavedProgramDto(
                id = inc.id,
                title = inc.title,
                code = inc.code,
                stdin = inc.stdin,
                savedAtMillis = inc.savedAtMillis,
                languageId = inc.languageId
              )
            )
            seenIds.add(inc.id)
            seenSignatures.add(sig)
            added++
          }
        }
        prefs[key] = savedProgramsAdapter.toJson(current.sortedByDescending { it.savedAtMillis }.take(30))
      }
      mergeCourseSetsIntoPrefs(prefs, courseSets, setKeys, intKeys, stringKeys)
    }
    return added to skipped
  }

  private fun mergeCourseSetsIntoPrefs(
    prefs: androidx.datastore.preferences.core.MutablePreferences,
    courseSets: CourseSetsBackupDto,
    setKeys: List<String>,
    intKeys: List<String>,
    stringKeys: List<String>
  ) {
    setKeys.forEach { k ->
      val extra = courseSets.stringSetsByKey[k].orEmpty()
      if (extra.isNotEmpty()) {
        val prefKey = stringSetPreferencesKey(k)
        prefs[prefKey] = prefs[prefKey].orEmpty() + extra
      }
    }
    intKeys.forEach { k ->
      val incomingVal = courseSets.intMetricsByKey[k] ?: 0
      if (incomingVal > 0) {
        val prefKey = intPreferencesKey(k)
        val currentVal = prefs[prefKey] ?: 0
        if (incomingVal > currentVal) {
          prefs[prefKey] = incomingVal
        }
      }
    }
    stringKeys.forEach { k ->
      val incomingVal = courseSets.stringValuesByKey[k]
      if (!incomingVal.isNullOrBlank()) {
        val prefKey = stringPreferencesKey(k)
        if (prefs[prefKey].isNullOrBlank()) {
          prefs[prefKey] = incomingVal
        }
      }
    }
  }

  private fun programSignature(languageId: String, title: String, code: String): String {
    return "${languageId.trim().lowercase()}|${title.trim().lowercase()}|${code.trim()}"
  }

  private fun decodePrograms(json: String?): List<SavedProgramDto> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching { savedProgramsAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
  }

  private fun decodeHtmlPages(json: String?): List<SavedHtmlCssPageDto> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching { htmlPagesAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
  }

  private fun decodeDsScripts(json: String?): List<SavedDsScriptDto> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching { dsScriptsAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
  }
}
