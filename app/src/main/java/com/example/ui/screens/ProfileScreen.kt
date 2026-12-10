package com.example.ui.screens

import android.text.format.DateUtils
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.PbrainActivityTracker
import com.example.model.CompilerLanguage
import com.example.model.LanguageSkillStat
import com.example.model.ProfileActivityStatus
import com.example.model.ProfileBadgeMilestone
import com.example.model.RecentCodingActivityItem
import com.example.model.Screen
import com.example.ui.components.PbrainAdaptiveWorkspace
import com.example.ui.components.PbrainLogoMark
import com.example.ui.components.PbrainWindowWidthClass
import com.example.ui.components.pbrainHeaderLogoSize
import com.example.ui.viewmodel.LearningProgressUiState
import com.example.ui.viewmodel.PbrainUiState
import com.example.ui.viewmodel.PbrainViewModel

// Pure White + Blue/Purple Gradient Design Tokens (scoped strictly to Profile)
internal object ProfileWhitePalette {
  val BackgroundWhite = Color(0xFFFFFFFF)
  val CardWhite = Color(0xFFFFFFFF)
  val SoftSurface = Color(0xFFF8FAFC)
  val BorderLightGrey = Color(0xFFE5E7EB)
  val DividerLightGrey = Color(0xFFF1F5F9)

  val TextDark = Color(0xFF0F172A)
  val TextSecondary = Color(0xFF475569)
  val TextMuted = Color(0xFF64748B)

  val BlueAccent = Color(0xFF2563EB)
  val IndigoAccent = Color(0xFF4F46E5)
  val PurpleAccent = Color(0xFF7C3AED)

  val TintBlueBg = Color(0xFFEFF6FF)
  val TintPurpleBg = Color(0xFFF3E8FF)
  val TintGreenBg = Color(0xFFECFDF5)
  val TintAmberBg = Color(0xFFFFFBEB)
  val TintRoseBg = Color(0xFFFFF1F2)

  val Emerald = Color(0xFF059669)
  val Amber = Color(0xFFD97706)
  val Rose = Color(0xFFE11D48)

  val BluePurpleGradient = Brush.linearGradient(
    colors = listOf(BlueAccent, IndigoAccent, PurpleAccent)
  )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
  viewModel: PbrainViewModel,
  uiState: PbrainUiState,
  modifier: Modifier = Modifier,
  progressUiState: LearningProgressUiState? = null
) {
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(context) {
    viewModel.attachContext(context)
  }

  LaunchedEffect(uiState.profileStatusMessage) {
    val msg = uiState.profileStatusMessage
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearProfileStatusMessage()
    }
  }

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri ->
    if (uri != null) {
      viewModel.updateAvatarFromUri(context, uri)
    }
  }

  var showLogoutConfirmDialog by remember { mutableStateOf(false) }
  var showResetStatsConfirmDialog by remember { mutableStateOf(false) }
  var showPinDialog by remember { mutableStateOf(false) }
  var localToastHint by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(localToastHint) {
    val msg = localToastHint
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(msg)
      localToastHint = null
    }
  }

  val profile = uiState.profile
  val telemetry = uiState.telemetry
  val effectiveCompletedCourseIds = remember(progressUiState, uiState.completedTopicIds) {
    if (progressUiState != null && !progressUiState.isLoading) {
      progressUiState.completedCourseIds
    } else {
      uiState.completedTopicIds
    }
  }

  val languageSkills = remember(telemetry, effectiveCompletedCourseIds) {
    PbrainActivityTracker.computeLanguageSkills(telemetry, effectiveCompletedCourseIds)
  }
  val badges = remember(telemetry, effectiveCompletedCourseIds, languageSkills) {
    PbrainActivityTracker.computeBadges(
      telemetry = telemetry,
      completedCoursesCount = effectiveCompletedCourseIds.size,
      skills = languageSkills
    )
  }

  val displayStats = remember(telemetry, profile.quizAverageScore, effectiveCompletedCourseIds) {
    resolveProfileDisplayStats(
      telemetry = telemetry,
      quizAverageScore = profile.quizAverageScore,
      completedCoursesCount = effectiveCompletedCourseIds.size
    )
  }
  val animatedPassRate by animateFloatAsState(
    targetValue = displayStats.passRateFraction,
    animationSpec = tween(durationMillis = 550),
    label = "pass_rate_progress"
  )

  PbrainAdaptiveWorkspace(
    currentScreen = uiState.currentScreen,
    onNavigate = { viewModel.navigateFromBottomBar(it) },
    railContainerColor = ProfileWhitePalette.BackgroundWhite,
    railContentColor = ProfileWhitePalette.TextDark,
    railDividerColor = ProfileWhitePalette.BorderLightGrey,
    modifier = modifier
      .fillMaxSize()
      .background(ProfileWhitePalette.BackgroundWhite)
      .testTag("profile_screen_root")
  ) { widthClass, _, bottomBar ->
    Scaffold(
      modifier = Modifier
        .fillMaxSize()
        .background(ProfileWhitePalette.BackgroundWhite),
      containerColor = ProfileWhitePalette.BackgroundWhite,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        Column {
          TopAppBar(
            title = {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                PbrainLogoMark(
                  size = pbrainHeaderLogoSize(widthClass),
                  modifier = Modifier.testTag("profile_header_logo")
                )
                Column {
                  Text(
                    text = "Developer Profile",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ProfileWhitePalette.TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                  Text(
                    text = if (profile.isLoggedIn) profile.userId else "Signed out",
                    style = MaterialTheme.typography.labelSmall,
                    color = ProfileWhitePalette.IndigoAccent,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
              }
            },
            navigationIcon = {
              IconButton(
                onClick = { viewModel.navigateBack() },
                modifier = Modifier.testTag("profile_back_button")
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                  contentDescription = "Back",
                  tint = ProfileWhitePalette.TextDark
                )
              }
            },
            actions = {
              if (profile.isLoggedIn) {
                IconButton(
                  onClick = { viewModel.navigateTo(Screen.StorageBackup) },
                  modifier = Modifier.testTag("profile_storage_backup_icon_button")
                ) {
                  Icon(
                    imageVector = Icons.Default.Storage,
                    contentDescription = "Storage and Backup",
                    tint = ProfileWhitePalette.IndigoAccent
                  )
                }
                IconButton(
                  onClick = { viewModel.toggleEditProfileDialog(true) },
                  modifier = Modifier.testTag("edit_profile_icon_button")
                ) {
                  Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit Profile",
                    tint = ProfileWhitePalette.BlueAccent
                  )
                }
              }
            },
            colors = TopAppBarDefaults.topAppBarColors(
              containerColor = ProfileWhitePalette.BackgroundWhite,
              titleContentColor = ProfileWhitePalette.TextDark,
              navigationIconContentColor = ProfileWhitePalette.TextDark,
              actionIconContentColor = ProfileWhitePalette.BlueAccent
            )
          )
          HorizontalDivider(color = ProfileWhitePalette.BorderLightGrey, thickness = 1.dp)
        }
      },
      bottomBar = bottomBar
    ) { paddingValues ->
      val listState = rememberLazyListState()
      val contentMaxWidth = if (widthClass == PbrainWindowWidthClass.EXPANDED) 920.dp else 680.dp
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(ProfileWhitePalette.BackgroundWhite)
          .padding(paddingValues),
        contentAlignment = Alignment.TopCenter
      ) {
        LazyColumn(
          state = listState,
          modifier = Modifier
            .fillMaxSize()
            .background(ProfileWhitePalette.BackgroundWhite)
            .widthIn(max = contentMaxWidth)
            .testTag("profile_scroll_list"),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
        if (!profile.isLoggedIn) {
          item {
            SignedOutProfileCard(
              lastKnownName = profile.name,
              lastKnownEmail = profile.email,
              onSignIn = { name, email -> viewModel.signIn(name, email) },
              onContinueGuest = { viewModel.continueAsGuest() }
            )
          }
          item {
            ThemeSettingsCard(
              currentThemeMode = uiState.themeMode,
              onSelectThemeMode = { viewModel.setThemeMode(it) }
            )
          }
          item { Spacer(modifier = Modifier.height(16.dp)) }
          return@LazyColumn
        }

        // 1. Modern Blue-to-Purple Gradient Profile Header Card on Pure White Shell
        item {
          DeveloperHeroProfileCard(
            profile = profile,
            hideEmail = uiState.privacySettings.hideEmailInHeader,
            unlockedBadgesCount = badges.count { it.unlocked },
            onPickAvatar = {
              photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
              )
            },
            onCopyUserId = {
              clipboardManager.setText(AnnotatedString(profile.userId))
              localToastHint = "Copied Pbrain User ID: ${profile.userId}"
            },
            onEditProfile = { viewModel.toggleEditProfileDialog(true) }
          )
        }

        // 2. Programming Statistics (Sample Preview until real live activity replaces them)
        item {
          SectionTitleRow(
            title = "Programming Statistics",
            subtitle = if (displayStats.isSamplePreview) {
              "Sample preview until your first code run or quiz"
            } else {
              "Live metrics tracked from your actual runs & coding time"
            },
            trailingBadge = {
              ProfileStatsModeBadge(
                isSamplePreview = displayStats.isSamplePreview,
                modifier = Modifier.testTag(
                  if (displayStats.isSamplePreview) "profile_stats_sample_badge" else "profile_stats_live_badge"
                )
              )
            }
          )
        }

        item {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("profile_stats_grid"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              StatCard(
                title = "Programs Executed",
                value = "${displayStats.programsExecuted}",
                icon = Icons.Default.Terminal,
                accentColor = ProfileWhitePalette.BlueAccent,
                containerColor = ProfileWhitePalette.CardWhite,
                borderColor = ProfileWhitePalette.BorderLightGrey,
                valueColor = ProfileWhitePalette.TextDark,
                titleColor = ProfileWhitePalette.TextSecondary,
                modifier = Modifier
                  .weight(1f)
                  .testTag("stat_total_executed")
              )
              StatCard(
                title = "Successful Runs",
                value = "${displayStats.successfulPrograms}",
                icon = Icons.Default.CheckCircle,
                accentColor = ProfileWhitePalette.Emerald,
                containerColor = ProfileWhitePalette.CardWhite,
                borderColor = ProfileWhitePalette.BorderLightGrey,
                valueColor = ProfileWhitePalette.TextDark,
                titleColor = ProfileWhitePalette.TextSecondary,
                modifier = Modifier
                  .weight(1f)
                  .testTag("stat_successful_programs")
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              StatCard(
                title = "Failed Runs",
                value = "${displayStats.failedPrograms}",
                icon = Icons.Default.ErrorOutline,
                accentColor = ProfileWhitePalette.Rose,
                containerColor = ProfileWhitePalette.CardWhite,
                borderColor = ProfileWhitePalette.BorderLightGrey,
                valueColor = ProfileWhitePalette.TextDark,
                titleColor = ProfileWhitePalette.TextSecondary,
                modifier = Modifier
                  .weight(1f)
                  .testTag("stat_failed_programs")
              )
              StatCard(
                title = "Practice Time",
                value = displayStats.practiceTimeLabel,
                icon = Icons.Default.Schedule,
                accentColor = ProfileWhitePalette.PurpleAccent,
                containerColor = ProfileWhitePalette.CardWhite,
                borderColor = ProfileWhitePalette.BorderLightGrey,
                valueColor = ProfileWhitePalette.TextDark,
                titleColor = ProfileWhitePalette.TextSecondary,
                modifier = Modifier
                  .weight(1f)
                  .testTag("stat_practice_time")
              )
            }

            // Pass Rate & Secondary Highlights White Card
            Card(
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = ProfileWhitePalette.CardWhite),
              border = BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier
                .fillMaxWidth()
                .animateContentSize()
            ) {
              Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "Execution Pass Rate",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = ProfileWhitePalette.TextDark
                  )
                  Text(
                    text = displayStats.passRateLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = ProfileWhitePalette.IndigoAccent,
                    modifier = Modifier.testTag("stat_pass_rate_label")
                  )
                }
                LinearProgressIndicator(
                  progress = { animatedPassRate },
                  color = ProfileWhitePalette.IndigoAccent,
                  trackColor = ProfileWhitePalette.DividerLightGrey,
                  strokeCap = StrokeCap.Round,
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(6.dp))
                )
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  MiniMetricChip(
                    icon = Icons.Default.LocalFireDepartment,
                    label = "${displayStats.activeDays} Active Days",
                    tint = ProfileWhitePalette.Amber
                  )
                  MiniMetricChip(
                    icon = Icons.Default.Code,
                    label = "${displayStats.solvedCount} Solved",
                    tint = ProfileWhitePalette.BlueAccent
                  )
                  MiniMetricChip(
                    icon = Icons.Default.EmojiEvents,
                    label = "${displayStats.completedCoursesBadgeCount} Courses Done",
                    tint = ProfileWhitePalette.PurpleAccent
                  )
                  MiniMetricChip(
                    icon = Icons.Default.Verified,
                    label = "${displayStats.quizAveragePercent}% Quiz Avg",
                    tint = ProfileWhitePalette.Emerald
                  )
                }
              }
            }
          }
        }

        // 2.5 Completed Courses Section
        item {
          CompletedCoursesCard(
            allTopics = viewModel.allTopics,
            completedCourseIds = effectiveCompletedCourseIds,
            onOpenTopic = { topic -> viewModel.openTopic(topic) }
          )
        }

        // 3. Programming Language Skills with Animated Progress Bars
        item {
          LanguageSkillsCard(
            skills = languageSkills,
            onPracticeLanguage = { language ->
              viewModel.navigateTo(Screen.CodePlayground(initialLanguage = language))
            }
          )
        }

        // 4. Achievement Badges & Milestones
        item {
          AchievementBadgesCard(badges = badges)
        }

        // 5. Recent Coding Activity Feed
        item {
          RecentCodingActivityCard(
            activities = telemetry.recentActivity,
            isPrivateMode = uiState.privacySettings.privateActivityMode,
            onClearHistory = { viewModel.clearRecentCodingActivity() },
            onLaunchSandbox = {
              viewModel.navigateTo(
                Screen.CodePlayground(initialLanguage = uiState.accountSettings.defaultCompilerLanguage)
              )
            }
          )
        }

        // 6. Personal Information Management
        item {
          PersonalInformationCard(
            profile = profile,
            onEditClick = { viewModel.toggleEditProfileDialog(true) }
          )
        }

        // 7. Theme Settings (preserved for workspace theme preference)
        item {
          ThemeSettingsCard(
            currentThemeMode = uiState.themeMode,
            onSelectThemeMode = { viewModel.setThemeMode(it) }
          )
        }

        // 8. Account Settings
        item {
          AccountSettingsCard(
            accountSettings = uiState.accountSettings,
            onDefaultLanguageSelected = { viewModel.updateDefaultCompilerLanguage(it) },
            onAutoSaveChanged = { viewModel.setAutoSaveCodeHistory(it) },
            onRemindersChanged = { viewModel.setDailyPracticeReminders(it) },
            onExportSummary = {
              val summary = viewModel.buildProfileExportSummary(effectiveCompletedCourseIds.size)
              clipboardManager.setText(AnnotatedString(summary))
              localToastHint = "Profile summary copied to clipboard"
            },
            onRequestResetStats = { showResetStatsConfirmDialog = true }
          )
        }

        // 9. Privacy & Security Settings
        item {
          PrivacySecuritySettingsCard(
            privacySettings = uiState.privacySettings,
            onHideEmailChanged = { viewModel.setHideEmailInHeader(it) },
            onPrivateModeChanged = { viewModel.setPrivateActivityMode(it) },
            onTelemetryChanged = { viewModel.setAnalyticsTelemetryEnabled(it) },
            onOpenPinDialog = { showPinDialog = true }
          )
        }

        // 9.5 Storage Management & Verified Local Backup
        item {
          StorageAndBackupEntryCard(
            onOpenStorageBackup = { viewModel.navigateTo(Screen.StorageBackup) }
          )
        }

        // Bookmarked Modules (preserved feature)
        val bookmarkedTopics = viewModel.allTopics.filter {
          uiState.bookmarkedTopicIds.contains(it.id)
        }

        item {
          SectionTitleRow(
            title = "Bookmarked Tracks (${bookmarkedTopics.size})",
            subtitle = "Quick shortcuts to your saved Pbrain courses"
          )
        }

        if (bookmarkedTopics.isEmpty()) {
          item {
            Text(
              text = "No tracks bookmarked yet. Tap the bookmark icon on any topic to save it for quick review.",
              style = MaterialTheme.typography.bodySmall,
              color = ProfileWhitePalette.TextSecondary
            )
          }
        } else {
          items(bookmarkedTopics, key = { it.id }) { topic ->
            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = ProfileWhitePalette.CardWhite),
              border = BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier
                .fillMaxWidth()
                .clickable { viewModel.openTopic(topic) }
                .testTag("bookmarked_topic_${topic.id}")
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = Icons.Default.Bookmark,
                  contentDescription = null,
                  tint = ProfileWhitePalette.PurpleAccent,
                  modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = topic.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = ProfileWhitePalette.TextDark
                  )
                  Text(
                    text = topic.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = ProfileWhitePalette.TextSecondary
                  )
                }
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                  contentDescription = "Open ${topic.title}",
                  tint = ProfileWhitePalette.BlueAccent,
                  modifier = Modifier.size(18.dp)
                )
              }
            }
          }
        }

        // 10. Logout Card with Confirmation
        item {
          LogoutSectionCard(
            onLogoutClick = { showLogoutConfirmDialog = true }
          )
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
      }
    }
    }
  }

  // Edit Profile Modal Dialog
  if (uiState.showEditProfileDialog) {
    EditProfileModalDialog(
      profile = profile,
      onDismiss = { viewModel.toggleEditProfileDialog(false) },
      onPickPhoto = {
        photoPickerLauncher.launch(
          PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
      },
      onRemovePhoto = { viewModel.removeAvatar(context) },
      onSave = { name, email, college, degree, targetRole, bio, learningGoal ->
        viewModel.updateStudentProfile(
          name = name,
          email = email,
          college = college,
          degree = degree,
          targetRole = targetRole,
          bio = bio,
          learningGoal = learningGoal
        )
      }
    )
  }

  // Security PIN Dialog
  if (showPinDialog) {
    SecurityPinDialog(
      isPinCurrentlyEnabled = uiState.privacySettings.securityPinEnabled,
      onDismiss = { showPinDialog = false },
      onSavePin = { pin -> viewModel.enableSecurityPin(pin) },
      onDisablePin = { viewModel.disableSecurityPin() }
    )
  }

  // Logout Confirmation Dialog
  if (showLogoutConfirmDialog) {
    LogoutConfirmationDialog(
      onDismiss = { showLogoutConfirmDialog = false },
      onConfirmLogout = { clearActivity ->
        showLogoutConfirmDialog = false
        viewModel.logout(clearActivity = clearActivity)
      }
    )
  }

  // Reset Statistics Confirmation Dialog
  if (showResetStatsConfirmDialog) {
    ResetStatsConfirmationDialog(
      onDismiss = { showResetStatsConfirmDialog = false },
      onConfirmReset = {
        showResetStatsConfirmDialog = false
        viewModel.resetAllProfileStats()
      }
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DeveloperHeroProfileCard(
  profile: com.example.model.StudentProfileData,
  hideEmail: Boolean,
  unlockedBadgesCount: Int,
  onPickAvatar: () -> Unit,
  onCopyUserId: () -> Unit,
  onEditProfile: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = ProfileWhitePalette.CardWhite),
    border = BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey),
    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    modifier = Modifier
      .fillMaxWidth()
      .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))
      .testTag("profile_info_card")
  ) {
    Column {
      // Blue & Purple Gradient Profile Accent Header
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(ProfileWhitePalette.BluePurpleGradient)
          .padding(horizontal = 20.dp, vertical = 22.dp)
      ) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Box(
            modifier = Modifier.size(104.dp),
            contentAlignment = Alignment.Center
          ) {
            ProfileAvatarImage(
              avatarPath = profile.avatarPath,
              name = profile.name,
              modifier = Modifier
                .size(92.dp)
                .border(3.dp, Color.White, CircleShape)
                .clickable { onPickAvatar() }
                .testTag("profile_avatar_box")
            )

            Box(
              modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(48.dp)
                .clip(CircleShape)
                .clickable { onPickAvatar() }
                .testTag("edit_avatar_button"),
              contentAlignment = Alignment.Center
            ) {
              Surface(
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 3.dp,
                modifier = Modifier.size(32.dp)
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Change profile picture",
                    tint = ProfileWhitePalette.IndigoAccent,
                    modifier = Modifier.size(17.dp)
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
          ) {
            Text(
              text = profile.name,
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.ExtraBold,
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
              imageVector = Icons.Default.Verified,
              contentDescription = "Verified Pbrain Developer",
              tint = Color.White,
              modifier = Modifier.size(20.dp)
            )
          }

          val emailLabel = when {
            profile.email.isBlank() -> "Add email in Edit Profile"
            hideEmail -> maskEmailForPrivacy(profile.email)
            else -> profile.email
          }
          Text(
            text = emailLabel,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.92f),
            modifier = Modifier.testTag("profile_header_email")
          )

          Spacer(modifier = Modifier.height(10.dp))

          // Copyable Unique Pbrain User ID Chip
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White.copy(alpha = 0.2f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
            modifier = Modifier
              .defaultMinSize(minHeight = 40.dp)
              .clip(RoundedCornerShape(12.dp))
              .clickable { onCopyUserId() }
              .testTag("copy_user_id_button")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "ID: ${profile.userId}",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.testTag("profile_user_id_text")
              )
              Spacer(modifier = Modifier.width(6.dp))
              Icon(
                imageVector = Icons.Default.ContentCopy,
                contentDescription = "Copy Pbrain User ID",
                tint = Color.White,
                modifier = Modifier.size(14.dp)
              )
            }
          }
        }
      }

      // Lower Pure White Details + Blue-Purple Gradient Action CTA
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(ProfileWhitePalette.CardWhite)
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = ProfileWhitePalette.TintBlueBg,
            border = BorderStroke(1.dp, Color(0xFFBFDBFE))
          ) {
            Text(
              text = profile.targetRole,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = ProfileWhitePalette.BlueAccent,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
          }
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = ProfileWhitePalette.TintPurpleBg,
            border = BorderStroke(1.dp, Color(0xFFE9D5FF))
          ) {
            Text(
              text = "$unlockedBadgesCount Badges",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = ProfileWhitePalette.PurpleAccent,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
          }
        }

        val educationLine = if (profile.college.isNotBlank()) {
          "${profile.degree} • ${profile.college}"
        } else {
          profile.degree
        }
        Text(
          text = educationLine,
          style = MaterialTheme.typography.bodySmall,
          color = ProfileWhitePalette.TextSecondary
        )

        ProfileGradientActionButton(
          text = "Edit Profile & Photo",
          icon = Icons.Default.Edit,
          onClick = onEditProfile,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("edit_profile_button")
        )
      }
    }
  }
}

@Composable
internal fun ProfileGradientActionButton(
  text: String,
  icon: ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    shadowElevation = 2.dp,
    modifier = modifier
      .defaultMinSize(minHeight = 48.dp)
      .clip(RoundedCornerShape(12.dp))
      .clickable { onClick() }
  ) {
    Box(
      modifier = Modifier
        .background(ProfileWhitePalette.BluePurpleGradient)
        .padding(horizontal = 16.dp, vertical = 12.dp),
      contentAlignment = Alignment.Center
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = text,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = Color.White
        )
      }
    }
  }
}

@Composable
private fun StorageAndBackupEntryCard(
  onOpenStorageBackup: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = ProfileWhitePalette.CardWhite),
    border = BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onOpenStorageBackup() }
      .testTag("profile_storage_backup_card")
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      ProfileSectionIconBadge(
        icon = Icons.Default.Storage,
        tint = ProfileWhitePalette.IndigoAccent
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Storage & Backup",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = ProfileWhitePalette.TextDark
        )
        Text(
          text = "Storage breakdown, cache cleaner, automatic backup & verified restore",
          style = MaterialTheme.typography.bodySmall,
          color = ProfileWhitePalette.TextSecondary
        )
      }
      Spacer(modifier = Modifier.width(8.dp))
      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = "Open Storage and Backup",
        tint = ProfileWhitePalette.BlueAccent,
        modifier = Modifier.size(20.dp)
      )
    }
  }
}

@Composable
private fun LanguageSkillsCard(
  skills: List<LanguageSkillStat>,
  onPracticeLanguage: (CompilerLanguage) -> Unit
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = ProfileWhitePalette.CardWhite),
    border = BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("language_skills_card")
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        ProfileSectionIconBadge(icon = Icons.Default.Code, tint = ProfileWhitePalette.BlueAccent)
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Text(
            text = "Programming Language Skills",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = ProfileWhitePalette.TextDark
          )
          Text(
            text = "Progress updates dynamically from executed code & tracks",
            style = MaterialTheme.typography.bodySmall,
            color = ProfileWhitePalette.TextSecondary
          )
        }
      }

      skills.forEach { skill ->
        val animatedProgress by animateFloatAsState(
          targetValue = skill.progressFraction,
          animationSpec = tween(durationMillis = 500),
          label = "skill_${skill.language.id}"
        )
        val accent = when (skill.language) {
          CompilerLanguage.PYTHON -> ProfileWhitePalette.BlueAccent
          CompilerLanguage.C -> ProfileWhitePalette.IndigoAccent
          CompilerLanguage.CPP -> ProfileWhitePalette.PurpleAccent
          CompilerLanguage.JAVA -> ProfileWhitePalette.Amber
          CompilerLanguage.R -> ProfileWhitePalette.Emerald
          else -> ProfileWhitePalette.BlueAccent
        }

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onPracticeLanguage(skill.language) }
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag("skill_row_${skill.language.id}"),
          verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = skill.displayName,
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.Bold,
              color = ProfileWhitePalette.TextDark
            )
            Text(
              text = "${(skill.progressFraction * 100).toInt()}% • ${skill.runsCount} runs (${skill.levelLabel})",
              style = MaterialTheme.typography.labelSmall,
              color = ProfileWhitePalette.TextSecondary
            )
          }
          LinearProgressIndicator(
            progress = { animatedProgress },
            color = accent,
            trackColor = ProfileWhitePalette.DividerLightGrey,
            strokeCap = StrokeCap.Round,
            modifier = Modifier
              .fillMaxWidth()
              .height(7.dp)
              .clip(RoundedCornerShape(5.dp))
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AchievementBadgesCard(badges: List<ProfileBadgeMilestone>) {
  val unlockedCount = badges.count { it.unlocked }
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = ProfileWhitePalette.CardWhite),
    border = BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("badges_card")
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          ProfileSectionIconBadge(icon = Icons.Default.EmojiEvents, tint = ProfileWhitePalette.PurpleAccent)
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = "Achievements & Milestones",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = ProfileWhitePalette.TextDark
            )
            Text(
              text = "$unlockedCount of ${badges.size} developer milestones unlocked",
              style = MaterialTheme.typography.bodySmall,
              color = ProfileWhitePalette.TextSecondary
            )
          }
        }
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        badges.forEach { badge ->
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (badge.unlocked) {
              ProfileWhitePalette.TintBlueBg
            } else {
              ProfileWhitePalette.SoftSurface
            },
            border = BorderStroke(
              width = 1.dp,
              color = if (badge.unlocked) {
                ProfileWhitePalette.IndigoAccent.copy(alpha = 0.45f)
              } else {
                ProfileWhitePalette.BorderLightGrey
              }
            ),
            modifier = Modifier
              .semantics(mergeDescendants = true) {}
              .testTag("badge_item_${badge.id}")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = if (badge.unlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                contentDescription = null,
                tint = if (badge.unlocked) ProfileWhitePalette.PurpleAccent else ProfileWhitePalette.TextMuted,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Column {
                Text(
                  text = "${badge.title} (${badge.progressLabel})",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = if (badge.unlocked) {
                    ProfileWhitePalette.IndigoAccent
                  } else {
                    ProfileWhitePalette.TextSecondary
                  }
                )
                Text(
                  text = badge.description,
                  style = MaterialTheme.typography.labelSmall,
                  color = ProfileWhitePalette.TextMuted
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun RecentCodingActivityCard(
  activities: List<RecentCodingActivityItem>,
  isPrivateMode: Boolean,
  onClearHistory: () -> Unit,
  onLaunchSandbox: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = ProfileWhitePalette.CardWhite),
    border = BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier
      .fillMaxWidth()
      .animateContentSize()
      .testTag("recent_activity_card")
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          ProfileSectionIconBadge(icon = Icons.Default.History, tint = ProfileWhitePalette.IndigoAccent)
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = "Recent Coding Activity",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = ProfileWhitePalette.TextDark
            )
            Text(
              text = if (isPrivateMode) "Private mode active — logging paused" else "Latest runs, quizzes & challenges",
              style = MaterialTheme.typography.bodySmall,
              color = ProfileWhitePalette.TextSecondary
            )
          }
        }

        if (activities.isNotEmpty()) {
          IconButton(
            onClick = onClearHistory,
            modifier = Modifier.testTag("clear_recent_activity_button")
          ) {
            Icon(
              imageVector = Icons.Default.DeleteSweep,
              contentDescription = "Clear recent coding activity",
              tint = ProfileWhitePalette.TextSecondary
            )
          }
        }
      }

      AnimatedVisibility(
        visible = activities.isEmpty(),
        enter = fadeIn(),
        exit = fadeOut()
      ) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = ProfileWhitePalette.SoftSurface,
          border = BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Text(
              text = "No coding sessions recorded yet.",
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.SemiBold,
              color = ProfileWhitePalette.TextDark
            )
            Text(
              text = "Execute code in Python, C, C++, Java, or R to build your live coding timeline.",
              style = MaterialTheme.typography.bodySmall,
              color = ProfileWhitePalette.TextSecondary
            )
            ProfileGradientActionButton(
              text = "Open Code Runner",
              icon = Icons.Default.PlayArrow,
              onClick = onLaunchSandbox,
              modifier = Modifier.testTag("empty_activity_run_button")
            )
          }
        }
      }

      activities.take(6).forEachIndexed { index, item ->
        val statusColor = when (item.status) {
          ProfileActivityStatus.SUCCESS -> ProfileWhitePalette.Emerald
          ProfileActivityStatus.FAILED -> ProfileWhitePalette.Rose
          ProfileActivityStatus.PRACTICED -> ProfileWhitePalette.BlueAccent
          ProfileActivityStatus.COMPLETED -> ProfileWhitePalette.PurpleAccent
        }
        val relTime = remember(item.timestampMillis) {
          runCatching {
            DateUtils.getRelativeTimeSpanString(
              item.timestampMillis,
              System.currentTimeMillis(),
              DateUtils.MINUTE_IN_MILLIS
            ).toString()
          }.getOrDefault("Just now")
        }

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = ProfileWhitePalette.SoftSurface,
          border = BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("recent_activity_item_$index")
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(statusColor)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = item.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = ProfileWhitePalette.TextDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = buildString {
                  append(item.languageLabel)
                  if (item.detail.isNotBlank()) append(" • ${item.detail}")
                  item.durationSeconds?.let { append(" • $it") }
                  append(" • $relTime")
                },
                style = MaterialTheme.typography.labelSmall,
                color = ProfileWhitePalette.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = statusColor.copy(alpha = 0.12f)
            ) {
              Text(
                text = item.status.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = statusColor,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SectionTitleRow(
  title: String,
  subtitle: String,
  trailingBadge: (@Composable () -> Unit)? = null
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = ProfileWhitePalette.TextDark
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = ProfileWhitePalette.TextSecondary
      )
    }
    if (trailingBadge != null) {
      Spacer(modifier = Modifier.width(8.dp))
      trailingBadge()
    }
  }
}

@Composable
private fun MiniMetricChip(
  icon: ImageVector,
  label: String,
  tint: Color
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = tint.copy(alpha = 0.1f),
    border = BorderStroke(1.dp, tint.copy(alpha = 0.25f))
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(14.dp)
      )
      Spacer(modifier = Modifier.width(5.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = tint
      )
    }
  }
}

private fun maskEmailForPrivacy(email: String): String {
  val atIndex = email.indexOf('@')
  if (atIndex <= 1) return "••••" + email.substringAfter('@', "").let { if (it.isNotEmpty()) "@$it" else "" }
  val local = email.substring(0, atIndex)
  val domain = email.substring(atIndex)
  return "${local.take(2)}••••$domain"
}

@Composable
fun StatCard(
  title: String,
  value: String,
  icon: ImageVector,
  accentColor: Color,
  modifier: Modifier = Modifier,
  containerColor: Color = MaterialTheme.colorScheme.surface,
  borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
  valueColor: Color = MaterialTheme.colorScheme.onSurface,
  titleColor: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
  Card(
    modifier = modifier.semantics(mergeDescendants = true) {},
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = containerColor),
    border = BorderStroke(1.dp, borderColor),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Box(
        modifier = Modifier
          .size(38.dp)
          .clip(RoundedCornerShape(11.dp))
          .background(accentColor.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.size(20.dp)
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.ExtraBold,
        color = valueColor
      )
      Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = titleColor
      )
    }
  }
}
