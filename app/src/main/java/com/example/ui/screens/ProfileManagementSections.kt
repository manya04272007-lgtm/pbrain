package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CompilerLanguage
import com.example.model.PbrainThemeMode
import com.example.model.ProfileAccountSettings
import com.example.model.ProfilePrivacySettings
import com.example.model.StudentProfileData
import com.example.ui.components.PbrainLogoMark
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
private fun whiteProfileFieldColors() = OutlinedTextFieldDefaults.colors(
  focusedContainerColor = Color.White,
  unfocusedContainerColor = Color.White,
  focusedTextColor = ProfileWhitePalette.TextDark,
  unfocusedTextColor = ProfileWhitePalette.TextDark,
  focusedBorderColor = ProfileWhitePalette.BlueAccent,
  unfocusedBorderColor = ProfileWhitePalette.BorderLightGrey,
  focusedLabelColor = ProfileWhitePalette.BlueAccent,
  unfocusedLabelColor = ProfileWhitePalette.TextMuted,
  cursorColor = ProfileWhitePalette.BlueAccent
)

@Composable
internal fun ProfileAvatarImage(
  avatarPath: String?,
  name: String,
  modifier: Modifier = Modifier
) {
  val bitmap by produceState<Bitmap?>(initialValue = null, key1 = avatarPath) {
    value = if (avatarPath.isNullOrBlank()) {
      null
    } else {
      withContext(Dispatchers.IO) {
        val file = File(avatarPath)
        if (file.exists()) {
          runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
        } else {
          null
        }
      }
    }
  }

  val initials = remember(name) {
    name.trim()
      .split(Regex("\\s+"))
      .filter { it.isNotEmpty() }
      .take(2)
      .mapNotNull { it.firstOrNull()?.uppercaseChar()?.toString() }
      .joinToString("")
      .ifEmpty { "PD" }
  }

  Box(
    modifier = modifier
      .clip(CircleShape)
      .background(ProfileWhitePalette.BluePurpleGradient),
    contentAlignment = Alignment.Center
  ) {
    val loadedBitmap = bitmap
    if (loadedBitmap != null) {
      Image(
        bitmap = loadedBitmap.asImageBitmap(),
        contentDescription = "Profile photo of $name",
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .fillMaxSize()
          .testTag("profile_avatar_custom_image")
      )
    } else {
      Text(
        text = initials,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.ExtraBold,
        color = Color.White,
        modifier = Modifier.testTag("profile_avatar_initials")
      )
    }
  }
}

@Composable
internal fun PersonalInformationCard(
  profile: StudentProfileData,
  onEditClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  var expanded by remember { mutableStateOf(true) }

  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = ProfileWhitePalette.CardWhite),
    border = BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = modifier
      .fillMaxWidth()
      .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))
      .testTag("personal_info_card")
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .defaultMinSize(minHeight = 48.dp)
          .clickable { expanded = !expanded }
          .testTag("personal_info_toggle"),
        verticalAlignment = Alignment.CenterVertically
      ) {
        ProfileSectionIconBadge(
          icon = Icons.Default.Person,
          tint = ProfileWhitePalette.BlueAccent
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Personal Information",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = ProfileWhitePalette.TextDark
          )
          Text(
            text = "Academic details, bio, and learning objective",
            style = MaterialTheme.typography.bodySmall,
            color = ProfileWhitePalette.TextSecondary
          )
        }
        IconButton(
          onClick = onEditClick,
          modifier = Modifier.testTag("personal_info_edit_btn")
        ) {
          Icon(
            imageVector = Icons.Default.Edit,
            contentDescription = "Edit personal information",
            tint = ProfileWhitePalette.BlueAccent
          )
        }
        Icon(
          imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
          contentDescription = if (expanded) "Collapse" else "Expand",
          tint = ProfileWhitePalette.TextMuted
        )
      }

      AnimatedVisibility(visible = expanded) {
        Column(
          modifier = Modifier.padding(top = 12.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          HorizontalDivider(color = ProfileWhitePalette.DividerLightGrey)
          PersonalInfoRow(
            icon = Icons.Default.Email,
            label = "Email",
            value = profile.email.ifBlank { "Not added yet — tap Edit to link email" }
          )
          PersonalInfoRow(
            icon = Icons.Default.School,
            label = "College / Organization",
            value = profile.college.ifBlank { "Add your university or company" }
          )
          PersonalInfoRow(
            icon = Icons.Default.WorkOutline,
            label = "Program & Role Target",
            value = "${profile.degree} • ${profile.targetRole}"
          )
          PersonalInfoRow(
            icon = Icons.Default.Insights,
            label = "Developer Bio",
            value = profile.bio.ifBlank { "Share what you are building in Pbrain." }
          )
          PersonalInfoRow(
            icon = Icons.Default.Check,
            label = "Learning Goal",
            value = profile.learningGoal.ifBlank { "Build problem-solving speed & mastery" }
          )
        }
      }
    }
  }
}

@Composable
private fun PersonalInfoRow(
  icon: ImageVector,
  label: String,
  value: String
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.Top
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = ProfileWhitePalette.IndigoAccent,
      modifier = Modifier
        .padding(top = 2.dp)
        .size(18.dp)
    )
    Spacer(modifier = Modifier.width(10.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = ProfileWhitePalette.TextMuted
      )
      Text(
        text = value,
        style = MaterialTheme.typography.bodyMedium,
        color = ProfileWhitePalette.TextDark,
        fontWeight = FontWeight.Medium
      )
    }
  }
}

@Composable
internal fun ThemeSettingsCard(
  currentThemeMode: PbrainThemeMode,
  onSelectThemeMode: (PbrainThemeMode) -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = ProfileWhitePalette.CardWhite),
    border = BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = modifier
      .fillMaxWidth()
      .testTag("theme_settings_card")
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        ProfileSectionIconBadge(
          icon = Icons.Default.DarkMode,
          tint = ProfileWhitePalette.PurpleAccent
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Text(
            text = "Appearance & Theme",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = ProfileWhitePalette.TextDark
          )
          Text(
            text = "Switch smoothly between System, Light, and Dark workspaces",
            style = MaterialTheme.typography.bodySmall,
            color = ProfileWhitePalette.TextSecondary
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        PbrainThemeMode.entries.forEach { mode ->
          val selected = mode == currentThemeMode
          val containerColor by animateColorAsState(
            targetValue = if (selected) {
              ProfileWhitePalette.TintBlueBg
            } else {
              ProfileWhitePalette.SoftSurface
            },
            label = "theme_chip_bg"
          )
          val icon = when (mode) {
            PbrainThemeMode.SYSTEM -> Icons.Default.BrightnessAuto
            PbrainThemeMode.LIGHT -> Icons.Default.LightMode
            PbrainThemeMode.DARK -> Icons.Default.DarkMode
          }
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = containerColor,
            border = if (selected) {
              BorderStroke(1.5.dp, ProfileWhitePalette.BluePurpleGradient)
            } else {
              BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey)
            },
            modifier = Modifier
              .weight(1f)
              .defaultMinSize(minHeight = 56.dp)
              .clip(RoundedCornerShape(14.dp))
              .clickable { onSelectThemeMode(mode) }
              .testTag("theme_option_${mode.name}")
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center
            ) {
              Icon(
                imageVector = icon,
                contentDescription = mode.label,
                tint = if (selected) ProfileWhitePalette.BlueAccent else ProfileWhitePalette.TextMuted,
                modifier = Modifier.size(20.dp)
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = mode.label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) ProfileWhitePalette.IndigoAccent else ProfileWhitePalette.TextDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
        }
      }
    }
  }
}

@Composable
internal fun AccountSettingsCard(
  accountSettings: ProfileAccountSettings,
  onDefaultLanguageSelected: (CompilerLanguage) -> Unit,
  onAutoSaveChanged: (Boolean) -> Unit,
  onRemindersChanged: (Boolean) -> Unit,
  onExportSummary: () -> Unit,
  onRequestResetStats: () -> Unit,
  modifier: Modifier = Modifier
) {
  val featuredLanguages = remember {
    listOf(
      CompilerLanguage.PYTHON,
      CompilerLanguage.C,
      CompilerLanguage.CPP,
      CompilerLanguage.JAVA,
      CompilerLanguage.R,
      CompilerLanguage.KOTLIN
    )
  }

  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = ProfileWhitePalette.CardWhite),
    border = BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = modifier
      .fillMaxWidth()
      .testTag("account_settings_card")
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        ProfileSectionIconBadge(
          icon = Icons.Default.Code,
          tint = ProfileWhitePalette.BlueAccent
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Text(
            text = "Account Settings",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = ProfileWhitePalette.TextDark
          )
          Text(
            text = "Default sandbox compiler, coding history, and reminders",
            style = MaterialTheme.typography.bodySmall,
            color = ProfileWhitePalette.TextSecondary
          )
        }
      }

      Text(
        text = "Default Sandbox Language",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = ProfileWhitePalette.TextDark
      )

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        featuredLanguages.forEach { lang ->
          val selected = lang == accountSettings.defaultCompilerLanguage
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (selected) {
              ProfileWhitePalette.TintBlueBg
            } else {
              ProfileWhitePalette.SoftSurface
            },
            border = if (selected) {
              BorderStroke(1.5.dp, ProfileWhitePalette.BluePurpleGradient)
            } else {
              BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey)
            },
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .clip(RoundedCornerShape(12.dp))
              .clickable { onDefaultLanguageSelected(lang) }
              .testTag("default_lang_${lang.id}")
          ) {
            Box(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = lang.displayName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) ProfileWhitePalette.IndigoAccent else ProfileWhitePalette.TextDark
              )
            }
          }
        }
      }

      HorizontalDivider(color = ProfileWhitePalette.DividerLightGrey)

      ProfileSettingSwitchRow(
        icon = Icons.Default.History,
        title = "Auto-Save Coding Activity",
        subtitle = "Log compiler runs & graph outputs in your timeline",
        checked = accountSettings.autoSaveCodeHistory,
        onCheckedChange = onAutoSaveChanged,
        testTag = "switch_auto_save_history"
      )

      ProfileSettingSwitchRow(
        icon = Icons.Default.NotificationsActive,
        title = "Daily Practice Nudges",
        subtitle = "Keep coding streak reminders enabled in updates",
        checked = accountSettings.dailyPracticeReminders,
        onCheckedChange = onRemindersChanged,
        testTag = "switch_practice_reminders"
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        OutlinedButton(
          onClick = onExportSummary,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = ProfileWhitePalette.BlueAccent
          ),
          border = BorderStroke(1.dp, ProfileWhitePalette.BlueAccent.copy(alpha = 0.45f)),
          modifier = Modifier
            .weight(1f)
            .defaultMinSize(minHeight = 48.dp)
            .testTag("export_profile_summary_button")
        ) {
          Icon(
            imageVector = Icons.Default.Download,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Copy Summary", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        OutlinedButton(
          onClick = onRequestResetStats,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = ProfileWhitePalette.Rose
          ),
          border = BorderStroke(1.dp, ProfileWhitePalette.Rose.copy(alpha = 0.45f)),
          modifier = Modifier
            .weight(1f)
            .defaultMinSize(minHeight = 48.dp)
            .testTag("reset_stats_button")
        ) {
          Icon(
            imageVector = Icons.Default.RestartAlt,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Reset Stats", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
      }
    }
  }
}

@Composable
internal fun PrivacySecuritySettingsCard(
  privacySettings: ProfilePrivacySettings,
  onHideEmailChanged: (Boolean) -> Unit,
  onPrivateModeChanged: (Boolean) -> Unit,
  onTelemetryChanged: (Boolean) -> Unit,
  onOpenPinDialog: () -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = ProfileWhitePalette.CardWhite),
    border = BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = modifier
      .fillMaxWidth()
      .testTag("privacy_settings_card")
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        ProfileSectionIconBadge(
          icon = Icons.Default.Security,
          tint = ProfileWhitePalette.PurpleAccent
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Text(
            text = "Privacy & Security",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = ProfileWhitePalette.TextDark
          )
          Text(
            text = "Control visibility, telemetry collection, and local PIN protection",
            style = MaterialTheme.typography.bodySmall,
            color = ProfileWhitePalette.TextSecondary
          )
        }
      }

      ProfileSettingSwitchRow(
        icon = Icons.Default.VisibilityOff,
        title = "Hide Email on Profile Card",
        subtitle = "Mask your email address in the header banner",
        checked = privacySettings.hideEmailInHeader,
        onCheckedChange = onHideEmailChanged,
        testTag = "switch_hide_email"
      )

      ProfileSettingSwitchRow(
        icon = Icons.Default.Lock,
        title = "Private Coding Mode",
        subtitle = "Pause adding new runs to your Recent Activity feed",
        checked = privacySettings.privateActivityMode,
        onCheckedChange = onPrivateModeChanged,
        testTag = "switch_private_activity"
      )

      ProfileSettingSwitchRow(
        icon = Icons.Default.Insights,
        title = "Real-Time Skill Telemetry",
        subtitle = "Track execution counts, pass rates, and practice time locally",
        checked = privacySettings.analyticsTelemetryEnabled,
        onCheckedChange = onTelemetryChanged,
        testTag = "switch_analytics_telemetry"
      )

      HorizontalDivider(color = ProfileWhitePalette.DividerLightGrey)

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .defaultMinSize(minHeight = 52.dp)
          .clip(RoundedCornerShape(12.dp))
          .clickable { onOpenPinDialog() }
          .padding(horizontal = 4.dp, vertical = 6.dp)
          .testTag("security_pin_row"),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(
          imageVector = Icons.Default.Lock,
          contentDescription = null,
          tint = if (privacySettings.securityPinEnabled) ProfileWhitePalette.Emerald else ProfileWhitePalette.TextMuted,
          modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Profile Security PIN",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = ProfileWhitePalette.TextDark
          )
          Text(
            text = if (privacySettings.securityPinEnabled) {
              "4-digit PIN lock is active — tap to change or disable"
            } else {
              "Protect profile & settings with a 4-digit PIN"
            },
            style = MaterialTheme.typography.bodySmall,
            color = ProfileWhitePalette.TextSecondary
          )
        }
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (privacySettings.securityPinEnabled) {
            ProfileWhitePalette.TintGreenBg
          } else {
            ProfileWhitePalette.TintBlueBg
          },
          border = BorderStroke(
            1.dp,
            if (privacySettings.securityPinEnabled) Color(0xFFA7F3D0) else Color(0xFFBFDBFE)
          )
        ) {
          Text(
            text = if (privacySettings.securityPinEnabled) "Active" else "Set PIN",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (privacySettings.securityPinEnabled) ProfileWhitePalette.Emerald else ProfileWhitePalette.BlueAccent,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
          )
        }
      }
    }
  }
}

@Composable
internal fun LogoutSectionCard(
  onLogoutClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = ProfileWhitePalette.CardWhite),
    border = BorderStroke(1.dp, ProfileWhitePalette.Rose.copy(alpha = 0.35f)),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Session Control",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = ProfileWhitePalette.TextDark
        )
        Text(
          text = "Sign out while keeping your local courses & progress safe",
          style = MaterialTheme.typography.bodySmall,
          color = ProfileWhitePalette.TextSecondary
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      OutlinedButton(
        onClick = onLogoutClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(
          containerColor = Color.White,
          contentColor = ProfileWhitePalette.Rose
        ),
        border = BorderStroke(1.dp, ProfileWhitePalette.Rose.copy(alpha = 0.65f)),
        modifier = Modifier
          .defaultMinSize(minHeight = 48.dp)
          .testTag("logout_button")
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.Logout,
          contentDescription = null,
          modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text("Log Out", fontWeight = FontWeight.Bold)
      }
    }
  }
}

@Composable
internal fun SignedOutProfileCard(
  lastKnownName: String,
  lastKnownEmail: String,
  onSignIn: (String, String) -> Unit,
  onContinueGuest: () -> Unit,
  modifier: Modifier = Modifier
) {
  var nameInput by remember(lastKnownName) { mutableStateOf(lastKnownName) }
  var emailInput by remember(lastKnownEmail) { mutableStateOf(lastKnownEmail) }

  Card(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = ProfileWhitePalette.CardWhite),
    border = BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey),
    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    modifier = modifier
      .fillMaxWidth()
      .testTag("profile_signed_out_card")
  ) {
    Column(
      modifier = Modifier.padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        PbrainLogoMark(
          size = 44.dp,
          modifier = Modifier.testTag("signin_brand_logo")
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Text(
            text = "Signed Out",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = ProfileWhitePalette.TextDark
          )
          Text(
            text = "Sign back in to manage your developer profile & live stats",
            style = MaterialTheme.typography.bodySmall,
            color = ProfileWhitePalette.TextSecondary
          )
        }
      }

      OutlinedTextField(
        value = nameInput,
        onValueChange = { nameInput = it },
        label = { Text("Developer Name") },
        singleLine = true,
        colors = whiteProfileFieldColors(),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("signin_name_field")
      )
      OutlinedTextField(
        value = emailInput,
        onValueChange = { emailInput = it },
        label = { Text("Email Address") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        colors = whiteProfileFieldColors(),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("signin_email_field")
      )

      ProfileGradientActionButton(
        text = "Sign In to Profile",
        icon = Icons.AutoMirrored.Filled.Login,
        onClick = { onSignIn(nameInput, emailInput) },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("signin_submit_button")
      )

      TextButton(
        onClick = onContinueGuest,
        colors = ButtonDefaults.textButtonColors(contentColor = ProfileWhitePalette.IndigoAccent),
        modifier = Modifier
          .fillMaxWidth()
          .defaultMinSize(minHeight = 48.dp)
          .testTag("continue_guest_button")
      ) {
        Text("Continue with Current Local Workspace")
      }
    }
  }
}

@Composable
internal fun EditProfileModalDialog(
  profile: StudentProfileData,
  onDismiss: () -> Unit,
  onPickPhoto: () -> Unit,
  onRemovePhoto: () -> Unit,
  onSave: (
    name: String,
    email: String,
    college: String,
    degree: String,
    targetRole: String,
    bio: String,
    learningGoal: String
  ) -> Unit
) {
  var editName by remember(profile.name) { mutableStateOf(profile.name) }
  var editEmail by remember(profile.email) { mutableStateOf(profile.email) }
  var editCollege by remember(profile.college) { mutableStateOf(profile.college) }
  var editDegree by remember(profile.degree) { mutableStateOf(profile.degree) }
  var editTargetRole by remember(profile.targetRole) { mutableStateOf(profile.targetRole) }
  var editBio by remember(profile.bio) { mutableStateOf(profile.bio) }
  var editGoal by remember(profile.learningGoal) { mutableStateOf(profile.learningGoal) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = Color.White,
    titleContentColor = ProfileWhitePalette.TextDark,
    textContentColor = ProfileWhitePalette.TextSecondary,
    title = {
      Text(
        text = "Edit Developer Profile",
        fontWeight = FontWeight.Bold,
        color = ProfileWhitePalette.TextDark
      )
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          ProfileAvatarImage(
            avatarPath = profile.avatarPath,
            name = editName.ifBlank { profile.name },
            modifier = Modifier.size(64.dp)
          )
          Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
            OutlinedButton(
              onClick = onPickPhoto,
              shape = RoundedCornerShape(10.dp),
              colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = ProfileWhitePalette.BlueAccent
              ),
              border = BorderStroke(1.dp, ProfileWhitePalette.BlueAccent.copy(alpha = 0.5f)),
              modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("dialog_upload_photo_button")
            ) {
              Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Upload Photo", maxLines = 1)
            }
            if (!profile.avatarPath.isNullOrBlank()) {
              TextButton(
                onClick = onRemovePhoto,
                colors = ButtonDefaults.textButtonColors(contentColor = ProfileWhitePalette.Rose),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("dialog_remove_photo_button")
              ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Remove Photo")
              }
            }
          }
        }

        val colors = whiteProfileFieldColors()
        OutlinedTextField(
          value = editName,
          onValueChange = { editName = it },
          label = { Text("Full Name") },
          singleLine = true,
          colors = colors,
          modifier = Modifier.fillMaxWidth().testTag("edit_name_field")
        )
        OutlinedTextField(
          value = editEmail,
          onValueChange = { editEmail = it },
          label = { Text("Email Address") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
          colors = colors,
          modifier = Modifier.fillMaxWidth().testTag("edit_email_field")
        )
        OutlinedTextField(
          value = editCollege,
          onValueChange = { editCollege = it },
          label = { Text("College / Organization") },
          singleLine = true,
          colors = colors,
          modifier = Modifier.fillMaxWidth().testTag("edit_college_field")
        )
        OutlinedTextField(
          value = editDegree,
          onValueChange = { editDegree = it },
          label = { Text("Degree / Track") },
          singleLine = true,
          colors = colors,
          modifier = Modifier.fillMaxWidth().testTag("edit_degree_field")
        )
        OutlinedTextField(
          value = editTargetRole,
          onValueChange = { editTargetRole = it },
          label = { Text("Target Role / Dream Job") },
          singleLine = true,
          colors = colors,
          modifier = Modifier.fillMaxWidth().testTag("edit_role_field")
        )
        OutlinedTextField(
          value = editBio,
          onValueChange = { editBio = it },
          label = { Text("Developer Bio") },
          maxLines = 3,
          colors = colors,
          modifier = Modifier.fillMaxWidth().testTag("edit_bio_field")
        )
        OutlinedTextField(
          value = editGoal,
          onValueChange = { editGoal = it },
          label = { Text("Learning Goal") },
          maxLines = 2,
          colors = colors,
          modifier = Modifier.fillMaxWidth().testTag("edit_goal_field")
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(editName, editEmail, editCollege, editDegree, editTargetRole, editBio, editGoal)
        },
        colors = ButtonDefaults.buttonColors(
          containerColor = ProfileWhitePalette.IndigoAccent,
          contentColor = Color.White
        ),
        modifier = Modifier.testTag("save_profile_button")
      ) {
        Text("Save Profile")
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        colors = ButtonDefaults.textButtonColors(contentColor = ProfileWhitePalette.TextSecondary)
      ) {
        Text("Cancel")
      }
    }
  )
}

@Composable
internal fun SecurityPinDialog(
  isPinCurrentlyEnabled: Boolean,
  onDismiss: () -> Unit,
  onSavePin: (String) -> Boolean,
  onDisablePin: () -> Unit
) {
  var pinInput by remember { mutableStateOf("") }
  var errorText by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = Color.White,
    titleContentColor = ProfileWhitePalette.TextDark,
    textContentColor = ProfileWhitePalette.TextSecondary,
    title = {
      Text(
        text = if (isPinCurrentlyEnabled) "Manage Security PIN" else "Set 4-Digit Security PIN",
        fontWeight = FontWeight.Bold,
        color = ProfileWhitePalette.TextDark
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "Enter a 4-digit numeric PIN to protect your local Pbrain profile settings.",
          style = MaterialTheme.typography.bodySmall,
          color = ProfileWhitePalette.TextSecondary
        )
        OutlinedTextField(
          value = pinInput,
          onValueChange = { raw ->
            if (raw.length <= 4 && raw.all { it.isDigit() }) {
              pinInput = raw
              errorText = null
            }
          },
          label = { Text("4-Digit PIN") },
          singleLine = true,
          visualTransformation = PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
          isError = errorText != null,
          colors = whiteProfileFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("pin_input_field")
        )
        if (errorText != null) {
          Text(
            text = errorText!!,
            style = MaterialTheme.typography.labelSmall,
            color = ProfileWhitePalette.Rose
          )
        }
        if (isPinCurrentlyEnabled) {
          OutlinedButton(
            onClick = {
              onDisablePin()
              onDismiss()
            },
            colors = ButtonDefaults.outlinedButtonColors(
              containerColor = Color.White,
              contentColor = ProfileWhitePalette.Rose
            ),
            border = BorderStroke(1.dp, ProfileWhitePalette.Rose.copy(alpha = 0.6f)),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("disable_pin_button")
          ) {
            Text("Disable Existing PIN")
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (onSavePin(pinInput)) {
            onDismiss()
          } else {
            errorText = "PIN must be exactly 4 digits."
          }
        },
        colors = ButtonDefaults.buttonColors(
          containerColor = ProfileWhitePalette.IndigoAccent,
          contentColor = Color.White
        ),
        modifier = Modifier.testTag("confirm_pin_button")
      ) {
        Text("Save PIN")
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        colors = ButtonDefaults.textButtonColors(contentColor = ProfileWhitePalette.TextSecondary)
      ) {
        Text("Cancel")
      }
    }
  )
}

@Composable
internal fun LogoutConfirmationDialog(
  onDismiss: () -> Unit,
  onConfirmLogout: (clearActivity: Boolean) -> Unit
) {
  var clearActivity by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = Color.White,
    titleContentColor = ProfileWhitePalette.TextDark,
    textContentColor = ProfileWhitePalette.TextSecondary,
    title = {
      Text(
        "Log Out of Pbrain Profile?",
        fontWeight = FontWeight.Bold,
        color = ProfileWhitePalette.TextDark
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "Your completed courses and profile preferences remain stored safely on this device.",
          style = MaterialTheme.typography.bodyMedium,
          color = ProfileWhitePalette.TextSecondary
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { clearActivity = !clearActivity }
            .testTag("logout_clear_activity_row"),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Checkbox(
            checked = clearActivity,
            onCheckedChange = { clearActivity = it },
            colors = CheckboxDefaults.colors(checkedColor = ProfileWhitePalette.IndigoAccent)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Also clear recent activity feed on sign out",
            style = MaterialTheme.typography.bodySmall,
            color = ProfileWhitePalette.TextDark
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirmLogout(clearActivity) },
        colors = ButtonDefaults.buttonColors(
          containerColor = ProfileWhitePalette.Rose,
          contentColor = Color.White
        ),
        modifier = Modifier.testTag("confirm_logout_button")
      ) {
        Text("Log Out")
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        colors = ButtonDefaults.textButtonColors(contentColor = ProfileWhitePalette.TextSecondary),
        modifier = Modifier.testTag("cancel_logout_button")
      ) {
        Text("Stay Signed In")
      }
    }
  )
}

@Composable
internal fun ResetStatsConfirmationDialog(
  onDismiss: () -> Unit,
  onConfirmReset: () -> Unit
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = Color.White,
    titleContentColor = ProfileWhitePalette.TextDark,
    textContentColor = ProfileWhitePalette.TextSecondary,
    title = {
      Text(
        "Reset Coding Statistics?",
        fontWeight = FontWeight.Bold,
        color = ProfileWhitePalette.TextDark
      )
    },
    text = {
      Text(
        text = "This resets your execution counts, language skill progress, practice time, and activity timeline back to zero.",
        style = MaterialTheme.typography.bodyMedium,
        color = ProfileWhitePalette.TextSecondary
      )
    },
    confirmButton = {
      Button(
        onClick = onConfirmReset,
        colors = ButtonDefaults.buttonColors(
          containerColor = ProfileWhitePalette.Rose,
          contentColor = Color.White
        ),
        modifier = Modifier.testTag("confirm_reset_stats_button")
      ) {
        Text("Reset to Zero")
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        colors = ButtonDefaults.textButtonColors(contentColor = ProfileWhitePalette.TextSecondary)
      ) {
        Text("Cancel")
      }
    }
  )
}

@Composable
private fun ProfileSettingSwitchRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .defaultMinSize(minHeight = 52.dp)
      .clip(RoundedCornerShape(12.dp))
      .clickable { onCheckedChange(!checked) }
      .padding(horizontal = 4.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = if (checked) ProfileWhitePalette.IndigoAccent else ProfileWhitePalette.TextMuted,
      modifier = Modifier.size(20.dp)
    )
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.SemiBold,
        color = ProfileWhitePalette.TextDark
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = ProfileWhitePalette.TextSecondary
      )
    }
    Spacer(modifier = Modifier.width(8.dp))
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors = SwitchDefaults.colors(
        checkedThumbColor = Color.White,
        checkedTrackColor = ProfileWhitePalette.IndigoAccent,
        uncheckedThumbColor = ProfileWhitePalette.TextMuted,
        uncheckedTrackColor = ProfileWhitePalette.DividerLightGrey,
        uncheckedBorderColor = ProfileWhitePalette.BorderLightGrey
      ),
      modifier = Modifier.testTag(testTag)
    )
  }
}

@Composable
internal fun ProfileSectionIconBadge(
  icon: ImageVector,
  tint: Color,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .size(38.dp)
      .clip(RoundedCornerShape(12.dp))
      .background(tint.copy(alpha = 0.12f)),
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = tint,
      modifier = Modifier.size(20.dp)
    )
  }
}
