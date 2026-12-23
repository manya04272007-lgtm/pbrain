package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PbrainRepository
import com.example.data.practice.BugHunterData
import com.example.data.practice.CodingPracticeHubHelper
import com.example.data.practice.HubChallengeCategory
import com.example.data.practice.OutputMasterData
import com.example.data.practice.PbrainXpCalculator
import com.example.model.DsaCourseTab
import com.example.model.PracticeMode
import com.example.model.ProfileActivityStatus
import com.example.model.Screen
import com.example.ui.theme.pbrainAdaptiveAccent
import com.example.ui.viewmodel.PbrainUiState
import com.example.ui.viewmodel.PbrainViewModel

@Composable
fun CodingPracticeHubSection(
  viewModel: PbrainViewModel,
  uiState: PbrainUiState,
  isDark: Boolean,
  modifier: Modifier = Modifier
) {
  val telemetry = uiState.telemetry
  val xp = remember(telemetry) { PbrainXpCalculator.computeBreakdown(telemetry) }
  val streakDays = telemetry.activeDatesIso.size
  val achievements = remember(xp, streakDays) { CodingPracticeHubHelper.achievements(xp, streakDays) }
  val unlockedCount = achievements.count { it.unlocked }
  val totalSolved = CodingPracticeHubHelper.totalSolved(xp)
  val totalCatalog = remember { CodingPracticeHubHelper.totalCatalogCount() }
  val dailyChallenge = remember { CodingPracticeHubHelper.dailyChallenge() }

  var searchQuery by remember { mutableStateOf("") }
  var selectedLanguage by remember { mutableStateOf("All") }
  var selectedDifficulty by remember { mutableStateOf("All") }
  val hasActiveFilter = searchQuery.isNotBlank() || selectedLanguage != "All" || selectedDifficulty != "All"

  val filteredCatalog by remember(searchQuery, selectedLanguage, selectedDifficulty) {
    derivedStateOf {
      CodingPracticeHubHelper.filterCatalog(searchQuery, selectedLanguage, selectedDifficulty)
    }
  }

  val primaryBlue = Color(0xFF2563EB)
  val bugAmber = pbrainAdaptiveAccent(Color(0xFFD97706))
  val outputViolet = pbrainAdaptiveAccent(Color(0xFF7C3AED))

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    shadowElevation = 2.dp,
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp)
      .testTag("coding_practice_hub_card")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      // 1. Hub Header + Quick Start Practice
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = primaryBlue.copy(alpha = 0.12f)
        ) {
          Icon(
            imageVector = Icons.Default.Code,
            contentDescription = "Coding Practice Hub",
            tint = primaryBlue,
            modifier = Modifier
              .padding(8.dp)
              .size(22.dp)
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Coding Practice Hub",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "Problems, Bug Hunter & Output Master",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
        TextButton(
          onClick = { viewModel.navigateTo(Screen.CodingPractice()) },
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("hub_see_all_btn")
        ) {
          Text("See All ›", fontWeight = FontWeight.Bold)
        }
      }

      // Quick Start + Real XP / Streak / Achievements strip
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        HubStatPill(
          icon = Icons.Default.Bolt,
          tint = outputViolet,
          label = "${xp.totalXp} XP",
          modifier = Modifier.weight(1f)
        )
        HubStatPill(
          icon = Icons.Default.LocalFireDepartment,
          tint = bugAmber,
          label = "$streakDays Day${if (streakDays == 1) "" else "s"}",
          modifier = Modifier.weight(1f)
        )
        HubStatPill(
          icon = Icons.Default.Star,
          tint = Color(0xFF059669),
          label = "$unlockedCount/${achievements.size} Badges",
          modifier = Modifier.weight(1f)
        )
      }

      Button(
        onClick = { viewModel.navigateTo(Screen.CodingPractice(PracticeMode.CODING_PROBLEMS)) },
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = primaryBlue, contentColor = Color.White),
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag("home_hub_quick_start_btn")
      ) {
        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Quick Start Practice", fontWeight = FontWeight.Bold)
      }

      // 2. Daily Coding Challenge (real problem)
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isDark) Color(0xFF1E293B) else Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, primaryBlue.copy(alpha = 0.30f)),
        modifier = Modifier
          .fillMaxWidth()
          .defaultMinSize(minHeight = 48.dp)
          .clip(RoundedCornerShape(14.dp))
          .clickable {
            dailyChallenge.practiceProblemId?.let { viewModel.selectPracticeProblem(it) }
            viewModel.navigateTo(dailyChallenge.targetScreen)
          }
          .testTag("home_daily_challenge_card")
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Text(
                text = "DAILY CHALLENGE",
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = primaryBlue,
                letterSpacing = 0.6.sp
              )
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = primaryBlue.copy(alpha = 0.12f)
              ) {
                Text(
                  text = dailyChallenge.difficulty,
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = primaryBlue,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
              }
            }
            Text(
              text = dailyChallenge.title,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = "${dailyChallenge.subtitle} • +${PbrainXpCalculator.XP_PER_PRACTICE_PROBLEM} XP",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "Open Daily Challenge",
            tint = primaryBlue,
            modifier = Modifier.size(18.dp)
          )
        }
      }

      // 3. Three Distinct Practice Cards
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(IntrinsicSize.Max)
          .testTag("practice_zone_row"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        HubModeCard(
          title = "Coding Problems",
          subtitle = "${PbrainRepository.practiceProblems.size} problems • +25 XP",
          icon = Icons.Default.Extension,
          accent = primaryBlue,
          onClick = { viewModel.navigateTo(Screen.CodingPractice(PracticeMode.CODING_PROBLEMS)) },
          testTag = "card_coding_problems",
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
        )
        HubModeCard(
          title = "Bug Hunter",
          subtitle = "${BugHunterData.allChallenges.size} bugs • +20 XP",
          icon = Icons.Default.BugReport,
          accent = bugAmber,
          onClick = { viewModel.navigateTo(Screen.BugHunter) },
          testTag = "card_find_bug",
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
        )
        HubModeCard(
          title = "Output Master",
          subtitle = "${OutputMasterData.allChallenges.size} traces • +15 XP",
          icon = Icons.Default.Terminal,
          accent = outputViolet,
          onClick = { viewModel.navigateTo(Screen.OutputMaster) },
          testTag = "card_guess_output",
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
        )
      }

      // 4. My Coding Journey (Real Stats)
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isDark) Color(0xFF0F172A) else Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("hub_coding_journey_card")
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "My Coding Journey",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "$totalSolved / $totalCatalog solved • ${CodingPracticeHubHelper.formatPracticeTime(telemetry.totalPracticeSeconds)}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
          LinearProgressIndicator(
            progress = { if (totalCatalog == 0) 0f else (totalSolved.toFloat() / totalCatalog.toFloat()).coerceIn(0f, 1f) },
            color = primaryBlue,
            trackColor = primaryBlue.copy(alpha = 0.14f),
            modifier = Modifier
              .fillMaxWidth()
              .height(6.dp)
              .clip(RoundedCornerShape(999.dp))
          )
          Text(
            text = if (totalSolved == 0) {
              "Fresh start — solve your first challenge to earn XP and unlock badges."
            } else {
              "Problems: ${xp.practiceSolvedCount} • Bugs Fixed: ${xp.bugHunterSolvedCount} • Outputs: ${xp.outputMasterSolvedCount} • Runs: ${telemetry.successfulPrograms}"
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            achievements.forEach { ach ->
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (ach.unlocked) Color(0xFF059669).copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                  1.dp,
                  if (ach.unlocked) Color(0xFF059669).copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
                )
              ) {
                Text(
                  text = if (ach.unlocked) "✓ ${ach.title}" else "🔒 ${ach.title}",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = if (ach.unlocked) Color(0xFF047857) else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
              }
            }
          }
        }
      }

      // 5. Programming Language Selection Cards (all 12 routes -> exact Practice tab)
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Practice by Language & Track (13 Routes)",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          CodingPracticeHubHelper.languageRoutes.forEach { route ->
            val accent = Color(route.accentHex)
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
              modifier = Modifier
                .defaultMinSize(minWidth = 76.dp, minHeight = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { viewModel.navigateTo(route.targetScreen) }
                .testTag("hub_lang_${route.id}")
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
              ) {
                Text(
                  text = route.shortCode,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = accent
                )
                Text(
                  text = route.label,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Medium,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1
                )
              }
            }
          }
        }
      }

      // 6. Live Search + Language / Difficulty Filters
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          singleLine = true,
          placeholder = { Text("Search problems, bugs, or output traces…", fontSize = 13.sp) },
          leadingIcon = {
            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
          },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(onClick = { searchQuery = "" }) {
                Icon(Icons.Default.Close, contentDescription = "Clear search", modifier = Modifier.size(18.dp))
              }
            }
          },
          shape = RoundedCornerShape(12.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = primaryBlue,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("hub_search_input")
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          CodingPracticeHubHelper.difficultyFilters.forEach { diff ->
            val selected = selectedDifficulty == diff
            FilterChip(
              selected = selected,
              onClick = { selectedDifficulty = diff },
              label = { Text(if (diff == "All") "All Levels" else diff, fontSize = 12.sp) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = primaryBlue.copy(alpha = 0.14f),
                selectedLabelColor = primaryBlue
              )
            )
          }
        }
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          CodingPracticeHubHelper.availableLanguages.forEach { lang ->
            val selected = selectedLanguage == lang
            FilterChip(
              selected = selected,
              onClick = { selectedLanguage = lang },
              label = { Text(lang, fontSize = 12.sp) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = outputViolet.copy(alpha = 0.14f),
                selectedLabelColor = outputViolet
              )
            )
          }
        }

        if (hasActiveFilter) {
          if (filteredCatalog.isEmpty()) {
            Text(
              text = "No matching challenges found. Try resetting filters.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(vertical = 4.dp)
            )
          } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = "Matches (${filteredCatalog.size})",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              filteredCatalog.take(4).forEach { entry ->
                val catColor = when (entry.category) {
                  HubChallengeCategory.CODING -> primaryBlue
                  HubChallengeCategory.BUG_HUNTER -> bugAmber
                  HubChallengeCategory.OUTPUT_MASTER -> outputViolet
                }
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = MaterialTheme.colorScheme.surface,
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                  modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                      when (entry.category) {
                        HubChallengeCategory.CODING -> entry.practiceProblemId?.let { viewModel.selectPracticeProblem(it) }
                        HubChallengeCategory.BUG_HUNTER -> viewModel.requestBugHunterChallenge(entry.id)
                        HubChallengeCategory.OUTPUT_MASTER -> viewModel.requestOutputMasterChallenge(entry.id)
                      }
                      viewModel.navigateTo(entry.targetScreen)
                    }
                    .testTag("hub_result_${entry.id}")
                ) {
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = entry.title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                      )
                      Text(
                        text = "${entry.category.label} • ${entry.languageLabel} • ${entry.difficulty}",
                        style = MaterialTheme.typography.labelSmall,
                        color = catColor
                      )
                    }
                    Icon(
                      imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                      contentDescription = "Open ${entry.title}",
                      tint = catColor,
                      modifier = Modifier.size(16.dp)
                    )
                  }
                }
              }
            }
          }
        }
      }

      // 7. Recently Practiced (real telemetry only)
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Recently Practiced",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (telemetry.recentActivity.isEmpty()) {
          Text(
            text = "No practice activity yet — start a challenge above to track your history.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        } else {
          telemetry.recentActivity.take(3).forEach { act ->
            val statusColor = when (act.status) {
              ProfileActivityStatus.COMPLETED, ProfileActivityStatus.SUCCESS -> Color(0xFF059669)
              ProfileActivityStatus.FAILED -> Color(0xFFDC2626)
              ProfileActivityStatus.PRACTICED -> primaryBlue
            }
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (isDark) Color(0xFF0F172A) else Color(0xFFF8FAFC),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth()
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = act.title,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                  Text(
                    text = "${act.languageLabel}${if (act.detail.isNotBlank()) " • ${act.detail}" else ""}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
                Text(
                  text = act.status.label,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = statusColor
                )
              }
            }
          }
        }
      }

      // 8. Existing DSA Coding Practice Labs Banner (preserved)
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 1.dp,
        modifier = Modifier
          .fillMaxWidth()
          .defaultMinSize(minHeight = 48.dp)
          .clip(RoundedCornerShape(14.dp))
          .clickable {
            viewModel.navigateTo(Screen.DsaCourse(initialTab = DsaCourseTab.PRACTICE))
          }
          .testTag("home_dsa_practice_card")
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Icon(
            imageVector = Icons.Default.AccountTree,
            contentDescription = "DSA Practice Labs",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "DSA Coding Practice Labs (29 Exercises)",
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "Arrays, Strings, Lists, Stacks, Queues, Trees & Sorting in C/C++/Java/Python",
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "Open DSA Practice Zone",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun HubStatPill(
  icon: ImageVector,
  tint: Color,
  label: String,
  modifier: Modifier = Modifier
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = tint.copy(alpha = 0.10f),
    border = BorderStroke(1.dp, tint.copy(alpha = 0.25f)),
    modifier = modifier
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center
    ) {
      Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = label,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = tint,
        maxLines = 1
      )
    }
  }
}

@Composable
private fun HubModeCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  accent: Color,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    shadowElevation = 1.dp,
    modifier = modifier
      .defaultMinSize(minHeight = 48.dp)
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick)
      .testTag(testTag)
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = accent.copy(alpha = 0.12f)
      ) {
        Icon(
          imageVector = icon,
          contentDescription = title,
          tint = accent,
          modifier = Modifier
            .padding(6.dp)
            .size(18.dp)
        )
      }
      Text(
        text = title,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
      )
      Text(
        text = subtitle,
        fontSize = 10.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}
