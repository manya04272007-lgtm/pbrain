package com.example.model

import com.example.ai.AiChatSession
import com.example.data.QuizScoreRecord
import com.example.data.progressdb.ProgressTargetType
import com.example.data.quizzone.InProgressQuizSession
import com.example.data.quizzone.QuizZoneResultRecord
import com.squareup.moshi.JsonClass

enum class StorageCategory(val label: String, val description: String) {
  NOTES("Notes", "Study notes & DSA topic bookmarks"),
  PROGRAMS("Programs", "Saved code snippets, scripts & generated plots"),
  CHAT_HISTORY("Chat History", "AI Studio conversation sessions & messages"),
  OTHER_DATA("Other Data", "Profile, avatar, course progress & quiz history")
}

data class StorageCategoryUsage(
  val category: StorageCategory,
  val bytes: Long,
  val itemCount: Int,
  val itemLabel: String,
  val fractionOfUserData: Float
)

data class StorageBreakdownUiState(
  val totalUsedBytes: Long = 0L,
  val totalUserDataBytes: Long = 0L,
  val notesBytes: Long = 0L,
  val programsBytes: Long = 0L,
  val chatHistoryBytes: Long = 0L,
  val otherDataBytes: Long = 0L,
  val temporaryCacheBytes: Long = 0L,
  val cacheFileCount: Int = 0,
  val backupArchivesBytes: Long = 0L,
  val notesCount: Int = 0,
  val programsCount: Int = 0,
  val chatSessionsCount: Int = 0,
  val otherItemsCount: Int = 0,
  val categories: List<StorageCategoryUsage> = emptyList(),
  val measuredAtMillis: Long = 0L
)

enum class BackupTriggerType(val label: String) {
  AUTO("Automatic"),
  MANUAL("Manual")
}

enum class BackupStatusState(val label: String) {
  IDLE("Ready"),
  IN_PROGRESS("Working..."),
  VERIFIED("Verified"),
  RESTORED("Restored"),
  ERROR("Attention Needed")
}

data class BackupSummaryMetadata(
  val backupId: String,
  val fileName: String,
  val filePath: String,
  val createdAtMillis: Long,
  val triggerType: BackupTriggerType,
  val sizeBytes: Long,
  val sha256Checksum: String,
  val notesCount: Int,
  val programsCount: Int,
  val chatSessionsCount: Int,
  val progressItemsCount: Int,
  val isIntegrityVerified: Boolean
)

data class BackupSettingsUiState(
  val autoBackupEnabled: Boolean = true,
  val lastBackupTimestampMillis: Long = 0L,
  val lastBackupStatus: BackupStatusState = BackupStatusState.IDLE,
  val lastBackupMessage: String = "No backup created yet",
  val lastBackupFileName: String? = null,
  val lastBackupChecksumShort: String? = null
)

data class CacheClearResult(
  val freedBytes: Long,
  val deletedFilesCount: Int,
  val failedCount: Int
)

data class VerifiedBackupInspection(
  val isValid: Boolean,
  val summary: BackupSummaryMetadata? = null,
  val archive: PbrainBackupArchive? = null,
  val errorMessage: String? = null
)

data class BackupOperationResult(
  val success: Boolean,
  val message: String,
  val summary: BackupSummaryMetadata? = null
)

data class RestoreOperationResult(
  val success: Boolean,
  val message: String,
  val restoredNotesCount: Int = 0,
  val restoredProgramsCount: Int = 0,
  val restoredChatsCount: Int = 0,
  val restoredProgressItemsCount: Int = 0,
  val duplicatesSkippedCount: Int = 0
)

// ---- Moshi Backup Serialization DTOs ----

@JsonClass(generateAdapter = true)
data class PbrainBackupArchive(
  val formatVersion: Int = CURRENT_FORMAT_VERSION,
  val appId: String = "com.aistudio.pbrain.flhqsb",
  val backupId: String = "",
  val createdAtMillis: Long = 0L,
  val triggerType: String = BackupTriggerType.MANUAL.name,
  val sha256Checksum: String = "",
  val payload: PbrainBackupPayload? = null
) {
  companion object {
    const val CURRENT_FORMAT_VERSION = 1
  }
}

@JsonClass(generateAdapter = true)
data class PbrainBackupPayload(
  val profileSection: ProfileBackupDto = ProfileBackupDto(),
  val cyberSecuritySection: CyberSecurityBackupDto = CyberSecurityBackupDto(),
  val dsaNotesSection: DsaNotesBackupDto = DsaNotesBackupDto(),
  val savedPrograms: List<SavedProgramBackupDto> = emptyList(),
  val savedHtmlCssPages: List<HtmlCssPageBackupDto> = emptyList(),
  val savedDataScienceScripts: List<DsScriptBackupDto> = emptyList(),
  val chatSessions: List<AiChatSession> = emptyList(),
  val masterySection: MasteryBackupDto = MasteryBackupDto(),
  val courseSetsSection: CourseSetsBackupDto = CourseSetsBackupDto(),
  val quizZoneHistory: List<QuizZoneResultRecord> = emptyList(),
  val quizZoneInProgress: InProgressQuizSession? = null,
  val mindFreshProgress: MindFreshProgressData = MindFreshProgressData(),
  val interviewPrepProgress: InterviewPrepProgressData = InterviewPrepProgressData(),
  val roomCompletedTopics: List<RoomCompletedTopicBackupDto> = emptyList(),
  val roomQuizScores: List<RoomQuizScoreBackupDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ProfileBackupDto(
  val userId: String = "PB-DEV-0001",
  val name: String = "Pbrain Developer",
  val college: String = "",
  val degree: String = "Computer Science & Engineering",
  val email: String = "",
  val bio: String = "",
  val targetRole: String = "Software & AI Engineer",
  val learningGoal: String = "",
  val themeModeName: String = PbrainThemeMode.SYSTEM.name,
  val defaultCompilerLanguageId: String = CompilerLanguage.PYTHON.id,
  val autoSaveCodeHistory: Boolean = true,
  val dailyPracticeReminders: Boolean = true,
  val hideEmailInHeader: Boolean = false,
  val privateActivityMode: Boolean = false,
  val analyticsTelemetryEnabled: Boolean = true,
  val totalProgramsExecuted: Int = 0,
  val successfulPrograms: Int = 0,
  val failedPrograms: Int = 0,
  val totalPracticeSeconds: Long = 0L,
  val perLanguageTotalRuns: Map<String, Int> = emptyMap(),
  val perLanguageSuccessfulRuns: Map<String, Int> = emptyMap(),
  val activeDatesIso: List<String> = emptyList(),
  val quizAttemptsCount: Int = 0,
  val quizScoreSumPercent: Int = 0,
  val solvedPracticeIds: List<String> = emptyList(),
  val bugHunterSolvedIds: List<String> = emptyList(),
  val outputMasterSolvedIds: List<String> = emptyList(),
  val recentActivity: List<RecentActivityBackupDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class RecentActivityBackupDto(
  val id: String,
  val title: String,
  val languageId: String,
  val languageLabel: String,
  val statusName: String,
  val durationSeconds: String? = null,
  val detail: String = "",
  val timestampMillis: Long = 0L
)

@JsonClass(generateAdapter = true)
data class CyberSecurityBackupDto(
  val completedConceptIds: List<String> = emptyList(),
  val completedToolIds: List<String> = emptyList(),
  val completedLinuxIds: List<String> = emptyList(),
  val completedNetworkIds: List<String> = emptyList(),
  val completedCryptoIds: List<String> = emptyList(),
  val completedPythonLabIds: List<String> = emptyList(),
  val solvedPracticeIds: List<String> = emptyList(),
  val quizSelections: Map<String, Int> = emptyMap(),
  val quizSubmittedIds: List<String> = emptyList(),
  val bestQuizPercent: Int = 0,
  val reviewedVivaIds: List<String> = emptyList(),
  val reviewedInterviewIds: List<String> = emptyList(),
  val notes: List<CyberStudyNote> = emptyList(),
  val bookmarkedIds: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class DsaNotesBackupDto(
  val completedQuestionIds: List<String> = emptyList(),
  val bookmarkedQuestionIds: List<String> = emptyList(),
  val completedTopicIds: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SavedProgramBackupDto(
  val courseScope: String,
  val id: String,
  val title: String,
  val code: String,
  val stdin: String = "",
  val savedAtMillis: Long = 0L,
  val languageId: String = "c"
)

@JsonClass(generateAdapter = true)
data class HtmlCssPageBackupDto(
  val id: String,
  val title: String,
  val htmlCode: String,
  val cssCode: String,
  val savedAtMillis: Long = 0L
)

@JsonClass(generateAdapter = true)
data class DsScriptBackupDto(
  val id: String,
  val title: String,
  val languageName: String,
  val code: String,
  val stdin: String = "",
  val savedAtMillis: Long = 0L
)

@JsonClass(generateAdapter = true)
data class MasteryBackupDto(
  val completedLessonIds: List<String> = emptyList(),
  val quizScores: List<QuizScoreRecord> = emptyList()
)

@JsonClass(generateAdapter = true)
data class CourseSetsBackupDto(
  val stringSetsByKey: Map<String, List<String>> = emptyMap(),
  val intMetricsByKey: Map<String, Int> = emptyMap(),
  val stringValuesByKey: Map<String, String> = emptyMap()
)

@JsonClass(generateAdapter = true)
data class RoomCompletedTopicBackupDto(
  val topicKey: String,
  val targetTypeName: String = ProgressTargetType.COURSE.name,
  val parentId: String,
  val itemId: String,
  val title: String,
  val completedAtMillis: Long
)

@JsonClass(generateAdapter = true)
data class RoomQuizScoreBackupDto(
  val quizKey: String,
  val targetTypeName: String = ProgressTargetType.GENERAL_QUIZ.name,
  val targetId: String,
  val title: String,
  val bestScorePercent: Int,
  val latestScorePercent: Int,
  val correctAnswers: Int,
  val totalQuestions: Int,
  val attemptsCount: Int,
  val lastAttemptAtMillis: Long
)
