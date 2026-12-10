package com.example

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.example.ai.AiChatHistoryStore
import com.example.ai.AiChatMessage
import com.example.ai.AiChatSession
import com.example.data.CProgressDataStore
import com.example.data.PbrainActivityTracker
import com.example.data.backup.StorageAnalyzer
import com.example.data.backup.StorageBackupManager
import com.example.data.backup.StorageBackupRepository
import com.example.data.cyber.CyberSecurityProgressDataStore
import com.example.data.dsa.DsaNotesProgressDataStore
import com.example.data.progressdb.CompletedTopicEntity
import com.example.data.progressdb.PbrainProgressDatabase
import com.example.data.progressdb.ProgressTargetType
import com.example.model.BackupStatusState
import com.example.model.BackupTriggerType
import com.example.model.CSavedProgram
import com.example.model.Screen
import com.example.model.StorageCategory
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProfileWhitePalette
import com.example.ui.screens.StorageBackupScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.PbrainViewModel
import com.example.ui.viewmodel.StorageBackupViewModel
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StorageBackupSystemTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private val testDispatcher = UnconfinedTestDispatcher()
  private lateinit var app: Application

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
    app = ApplicationProvider.getApplicationContext()
    StorageBackupManager.resetForTest()
    PbrainActivityTracker.resetInMemoryForTest()
    File(app.filesDir, StorageBackupRepository.BACKUPS_DIR_NAME).deleteRecursively()
  }

  @After
  fun tearDown() {
    StorageBackupManager.resetForTest()
    PbrainActivityTracker.resetInMemoryForTest()
    Dispatchers.resetMain()
  }

  @Test
  fun `storage analyzer reports notes programs chat history and other data accurately`() = runBlocking(Dispatchers.IO) {
    val cyberStore = CyberSecurityProgressDataStore(app)
    cyberStore.upsertNote(null, "TLS Handshake", "Network", "Verify server certificate chain before key exchange.")

    val cStore = CProgressDataStore(app)
    cStore.saveProgram(
      CSavedProgram(
        id = "prog_test_1",
        title = "Binary Search C",
        code = "#include <stdio.h>\nint main(){return 0;}",
        stdin = "",
        savedAtMillis = 1700000001000L,
        languageId = "c"
      )
    )

    val chatStore = AiChatHistoryStore(app)
    chatStore.saveAllSessions(
      listOf(
        AiChatSession(
          id = "chat_test_1",
          title = "Pointer Arithmetic",
          updatedAtMillis = 1700000002000L,
          messages = listOf(
            AiChatMessage(id = "m1", isUser = true, text = "Explain pointer arithmetic in C"),
            AiChatMessage(id = "m2", isUser = false, text = "Adding 1 to int* advances by sizeof(int) bytes.")
          )
        )
      )
    )

    val breakdown = StorageAnalyzer.analyzeStorage(app)
    assertTrue("Total used should be > 0", breakdown.totalUsedBytes > 0L)
    assertTrue("Notes bytes should be > 0", breakdown.notesBytes > 0L)
    assertTrue("Programs bytes should be > 0", breakdown.programsBytes > 0L)
    assertTrue("Chat history bytes should be > 0", breakdown.chatHistoryBytes > 0L)
    assertTrue("Other data bytes should be > 0", breakdown.otherDataBytes > 0L)
    assertTrue(breakdown.notesCount >= 1)
    assertTrue(breakdown.programsCount >= 1)
    assertTrue(breakdown.chatSessionsCount >= 1)
    assertEquals(4, breakdown.categories.size)
    assertEquals(
      listOf(
        StorageCategory.NOTES,
        StorageCategory.PROGRAMS,
        StorageCategory.CHAT_HISTORY,
        StorageCategory.OTHER_DATA
      ),
      breakdown.categories.map { it.category }
    )
  }

  @Test
  fun `storage cleaner clears only temporary cache and never deletes saved user data`() = runBlocking(Dispatchers.IO) {
    val cyberStore = CyberSecurityProgressDataStore(app)
    cyberStore.upsertNote(null, "Protected Note", "Security", "Never delete my study notes.")

    val cStore = CProgressDataStore(app)
    cStore.saveProgram(
      CSavedProgram(
        id = "prog_keep_1",
        title = "Protected Program",
        code = "print('keep me')",
        stdin = "",
        savedAtMillis = 1700000003000L,
        languageId = "python"
      )
    )

    val chatStore = AiChatHistoryStore(app)
    chatStore.saveAllSessions(
      listOf(
        AiChatSession(
          id = "chat_keep_1",
          title = "Protected Chat",
          updatedAtMillis = 1700000004000L,
          messages = listOf(AiChatMessage(id = "mk1", isUser = true, text = "Keep this chat"))
        )
      )
    )

    val plotsDir = File(app.filesDir, "plots").apply { mkdirs() }
    val protectedPlot = File(plotsDir, "plot_keep.png").apply { writeBytes(ByteArray(256) { 1 }) }

    // Create disposable cache files
    val cacheFile1 = File(app.cacheDir, "pbrain_audio_temp.m4a").apply { writeBytes(ByteArray(2048) { 7 }) }
    val cacheFile2 = File(app.filesDir, "scratch_render.tmp").apply { writeBytes(ByteArray(1024) { 3 }) }

    val before = StorageAnalyzer.analyzeStorage(app)
    assertTrue(before.temporaryCacheBytes >= 3072L)
    assertTrue(before.cacheFileCount >= 2)

    val clearResult = StorageAnalyzer.clearTemporaryCache(app)
    assertTrue(clearResult.freedBytes >= 3072L)
    assertTrue(clearResult.deletedFilesCount >= 2)
    assertFalse("Cache file should be removed", cacheFile1.exists())
    assertFalse("Temp .tmp file should be removed", cacheFile2.exists())

    // Verify all user data remains untouched
    assertTrue("Plot PNG must not be deleted", protectedPlot.exists())
    assertTrue(cyberStore.readSnapshot().notes.any { it.title == "Protected Note" })
    assertTrue(cStore.progressFlow.first().savedPrograms.any { it.id == "prog_keep_1" })
    assertTrue(chatStore.readSessions().any { it.id == "chat_keep_1" })

    val after = StorageAnalyzer.analyzeStorage(app)
    assertEquals(0L, after.temporaryCacheBytes)
    assertEquals(0, after.cacheFileCount)
  }

  @Test
  fun `auto backup respects toggle and records verified timestamp and status`() = runBlocking(Dispatchers.IO) {
    val manager = StorageBackupManager.getInstance(app)

    // Disable auto backup -> should skip when called
    manager.setAutoBackupEnabled(false)
    val skippedResult = manager.runAutoBackupIfDue()
    assertNull("Auto backup must not run when disabled", skippedResult)

    // Enable auto backup -> runs since no backup exists yet
    manager.setAutoBackupEnabled(true)
    val autoResult = manager.runAutoBackupIfDue()
    assertNotNull(autoResult)
    assertTrue(autoResult!!.success)
    assertNotNull(autoResult.summary)
    assertEquals(BackupTriggerType.AUTO, autoResult.summary!!.triggerType)
    assertTrue(autoResult.summary!!.isIntegrityVerified)

    val settings = manager.readSettings()
    assertTrue(settings.autoBackupEnabled)
    assertTrue(settings.lastBackupTimestampMillis > 0L)
    assertEquals(BackupStatusState.VERIFIED, settings.lastBackupStatus)
  }

  @Test
  fun `corrupted backup fails verification before restore and does not modify existing data`() = runBlocking(Dispatchers.IO) {
    val cyberStore = CyberSecurityProgressDataStore(app)
    cyberStore.upsertNote(null, "Original Intact Note", "Crypto", "AES-256-GCM")

    val repo = StorageBackupRepository(app)
    val backupRes = repo.createVerifiedBackup(BackupTriggerType.MANUAL)
    assertTrue(backupRes.success)
    val backupFile = File(backupRes.summary!!.filePath)
    val validJson = backupFile.readText(Charsets.UTF_8)

    // Tamper payload without updating checksum
    val tamperedJson = validJson.replace("Original Intact Note", "Tampered Malicious Note")
    val inspection = repo.verifyBackupJson(tamperedJson)
    assertFalse("Tampered backup must fail SHA-256 verification", inspection.isValid)

    val restoreRes = repo.restoreFromBackupJson(tamperedJson)
    assertFalse("Restore must abort on verification failure", restoreRes.success)

    // Existing data must remain untouched
    val currentNotes = cyberStore.readSnapshot().notes
    assertTrue(currentNotes.any { it.title == "Original Intact Note" })
    assertFalse(currentNotes.any { it.title == "Tampered Malicious Note" })

    // Malformed JSON must also fail gracefully
    val malformedRestore = repo.restoreFromBackupJson("{ not valid json")
    assertFalse(malformedRestore.success)
  }

  @Test
  fun `verified restore restores missing data and prevents duplicates on repeated restores`() = runBlocking(Dispatchers.IO) {
    val cyberStore = CyberSecurityProgressDataStore(app)
    cyberStore.upsertNote(null, "Firewall Rules", "Defense", "Allow only required ports.")

    val dsaStore = DsaNotesProgressDataStore(app)
    dsaStore.toggleQuestionBookmarked("dsa_two_sum")

    val cStore = CProgressDataStore(app)
    cStore.saveProgram(
      CSavedProgram(
        id = "prog_restore_1",
        title = "QuickSort C",
        code = "void qsort_demo(){}",
        stdin = "",
        savedAtMillis = 1700000005000L,
        languageId = "c"
      )
    )

    val chatStore = AiChatHistoryStore(app)
    chatStore.saveAllSessions(
      listOf(
        AiChatSession(
          id = "chat_restore_1",
          title = "Graph BFS",
          updatedAtMillis = 1700000006000L,
          messages = listOf(AiChatMessage(id = "cr1", isUser = true, text = "When to use BFS?"))
        )
      )
    )

    val progressDao = PbrainProgressDatabase.getInstance(app).progressDao()
    progressDao.upsertCompletedTopic(
      CompletedTopicEntity(
        topicKey = "COURSE:backup_test_course:backup_test_course",
        targetType = ProgressTargetType.COURSE,
        parentId = "backup_test_course",
        itemId = "backup_test_course",
        title = "Backup Course",
        completedAtMillis = 1700000007000L
      )
    )

    // Create verified backup
    val repo = StorageBackupRepository(app)
    val created = repo.createVerifiedBackup(BackupTriggerType.MANUAL)
    assertTrue(created.success)
    val backupJson = File(created.summary!!.filePath).readText(Charsets.UTF_8)

    // Simulate data loss across stores
    cyberStore.resetAllProgress()
    cStore.deleteSavedProgram("prog_restore_1")
    chatStore.clearAllSessions()
    progressDao.deleteCompletedTopicByKey("COURSE:backup_test_course:backup_test_course")

    assertEquals(0, cyberStore.readSnapshot().notes.size)
    assertEquals(0, chatStore.readSessions().size)

    // Restore 1st time
    val restore1 = repo.restoreFromBackupJson(backupJson)
    assertTrue(restore1.success)
    assertEquals(1, cyberStore.readSnapshot().notes.count { it.title == "Firewall Rules" })
    assertEquals(1, cStore.progressFlow.first().savedPrograms.count { it.id == "prog_restore_1" })
    assertEquals(1, chatStore.readSessions().count { it.id == "chat_restore_1" })
    assertNotNull(progressDao.getCompletedTopicByKey("COURSE:backup_test_course:backup_test_course"))

    // Restore SAME backup a 2nd time -> must NOT create duplicates!
    val restore2 = repo.restoreFromBackupJson(backupJson)
    assertTrue(restore2.success)
    assertTrue("Expected duplicatesSkippedCount > 0 on second restore", restore2.duplicatesSkippedCount > 0)
    assertEquals(1, cyberStore.readSnapshot().notes.count { it.title == "Firewall Rules" })
    assertEquals(1, cStore.progressFlow.first().savedPrograms.count { it.id == "prog_restore_1" })
    assertEquals(1, chatStore.readSessions().count { it.id == "chat_restore_1" })
  }

  @Test
  @Config(sdk = [36], qualifiers = "w412dp-h915dp")
  fun `storage and backup white screen displays dashboard cleaner settings and verified restore flow`() {
    val pbrainVm = PbrainViewModel()
    val storageVm = StorageBackupViewModel(app)
    runBlocking(Dispatchers.IO) {
      pbrainVm.attachContext(app)
      delay(200L)
    }

    composeTestRule.setContent {
      val state by pbrainVm.uiState.collectAsStateWithLifecycle()
      MyApplicationTheme(darkTheme = false) {
        when (state.currentScreen) {
          Screen.StorageBackup -> StorageBackupScreen(
            onNavigateBack = { pbrainVm.navigateBack() },
            storageBackupViewModel = storageVm
          )
          else -> ProfileScreen(viewModel = pbrainVm, uiState = state)
        }
      }
    }
    composeTestRule.waitForIdle()

    // Navigate from ProfileScreen Storage & Backup card
    pbrainVm.navigateTo(Screen.Profile)
    composeTestRule.waitForIdle()
    assertEquals(Color.White, ProfileWhitePalette.BackgroundWhite)

    composeTestRule.onNodeWithTag("profile_scroll_list")
      .performScrollToNode(hasTestTag("profile_storage_backup_card"))
    composeTestRule.onNodeWithTag("profile_storage_backup_card").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()

    // Verify Storage & Backup screen root & dashboard
    composeTestRule.onNodeWithTag("storage_backup_screen_root").assertIsDisplayed()
    composeTestRule.onNodeWithTag("storage_dashboard_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("storage_total_value").assertIsDisplayed()
    composeTestRule.onNodeWithTag("storage_multi_progress_bar").assertIsDisplayed()
    composeTestRule.onNodeWithTag("storage_category_NOTES").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("storage_category_PROGRAMS").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("storage_category_CHAT_HISTORY").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("storage_category_OTHER_DATA").performScrollTo().assertIsDisplayed()

    // Scroll to Storage Cleaner & Backup Settings
    composeTestRule.onNodeWithTag("storage_backup_scroll_list")
      .performScrollToNode(hasTestTag("storage_cleaner_card"))
    composeTestRule.onNodeWithTag("clear_cache_button").performScrollTo().assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("storage_backup_scroll_list")
      .performScrollToNode(hasTestTag("backup_settings_card"))
    composeTestRule.onNodeWithTag("auto_backup_switch").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("last_backup_time_text").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("backup_status_badge").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("manual_backup_button").performScrollTo().assertIsDisplayed().performClick()
    composeTestRule.waitUntil(3000) {
      !storageVm.uiState.value.isBackupWorking && storageVm.uiState.value.backups.isNotEmpty()
    }
    composeTestRule.waitForIdle()

    // Open Restore Verification Dialog and verify it displays SHA-256 verification summary
    composeTestRule.onNodeWithTag("restore_backup_button").performScrollTo().assertIsDisplayed().performClick()
    composeTestRule.waitUntil(3000) { storageVm.uiState.value.showRestorePickerDialog }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Select Backup to Verify & Restore").assertIsDisplayed()

    val firstBackupId = storageVm.uiState.value.backups.first().backupId
    composeTestRule.onNodeWithTag("picker_backup_$firstBackupId").performClick()
    composeTestRule.waitUntil(3000) { storageVm.uiState.value.pendingRestoreInspection != null }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("restore_verification_dialog").assertIsDisplayed()
    composeTestRule.onNodeWithTag("confirm_restore_button").assertIsDisplayed().performClick()
    composeTestRule.waitUntil(3000) { storageVm.uiState.value.pendingRestoreInspection == null && !storageVm.uiState.value.isRestoreWorking }
    composeTestRule.waitForIdle()
  }
}
