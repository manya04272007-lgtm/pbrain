package com.example.ui.screens.practice

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.practice.BugHunterData
import com.example.data.practice.BugHunterDifficulty
import com.example.data.practice.BugHunterMode
import com.example.data.practice.PbrainXpCalculator
import com.example.model.CompilerLanguage
import com.example.model.Screen
import com.example.ui.components.CodeSnippetView
import com.example.ui.components.PbrainAdaptiveWorkspace
import com.example.ui.components.PbrainCodeEditorCard
import com.example.ui.theme.pbrainAdaptiveAccent
import com.example.ui.theme.pbrainSuccessAccent
import com.example.ui.viewmodel.BugHunterViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BugHunterScreen(
  onNavigateBack: () -> Unit,
  onNavigateBottomBar: (Screen) -> Unit,
  modifier: Modifier = Modifier,
  initialChallengeId: String? = null,
  bugHunterViewModel: BugHunterViewModel = viewModel()
) {
  BackHandler(onBack = onNavigateBack)

  LaunchedEffect(initialChallengeId) {
    bugHunterViewModel.refreshTelemetry()
    if (!initialChallengeId.isNullOrBlank()) {
      bugHunterViewModel.selectChallenge(initialChallengeId)
    }
  }

  val state by bugHunterViewModel.uiState.collectAsStateWithLifecycle()
  val bugAccent = pbrainAdaptiveAccent(Color(0xFFD97706))
  val crimsonAccent = pbrainAdaptiveAccent(Color(0xFFDC2626))
  val successAccent = pbrainSuccessAccent()
  val challenge = state.activeChallenge
  val canonActiveId = PbrainXpCalculator.canonicalBugId(challenge.id)
  val isChallengeSolved = state.solvedBugIds.contains(canonActiveId)

  PbrainAdaptiveWorkspace(
    currentScreen = Screen.BugHunter,
    onNavigate = onNavigateBottomBar,
    modifier = modifier.fillMaxSize()
  ) { _, _, bottomBar ->
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      topBar = {
        TopAppBar(
          title = {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Icon(
                imageVector = Icons.Default.BugReport,
                contentDescription = "Bug Hunter",
                tint = bugAccent,
                modifier = Modifier.size(22.dp)
              )
              Column {
                Text(
                  text = "Bug Hunter",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold
                )
                Text(
                  text = "${state.solvedBugIds.size}/${state.totalChallengesCount} Fixed • ${state.xpBreakdown.bugHunterXp} Bug XP",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          },
          navigationIcon = {
            IconButton(
              onClick = onNavigateBack,
              modifier = Modifier.testTag("bug_hunter_back_button")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back"
              )
            }
          },
          actions = {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = bugAccent.copy(alpha = 0.14f),
              modifier = Modifier.padding(end = 12.dp)
            ) {
              Text(
                text = "${state.xpBreakdown.totalXp} XP",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = bugAccent,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
              )
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface
          )
        )
      },
      bottomBar = bottomBar
    ) { paddingValues ->
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(paddingValues),
        contentAlignment = Alignment.TopCenter
      ) {
        LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 980.dp)
            .testTag("bug_hunter_list"),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          // Search Bar
          item {
            OutlinedTextField(
              value = state.searchQuery,
              onValueChange = bugHunterViewModel::onSearchQueryChange,
              placeholder = { Text("Search bugs by title, topic, or language...") },
              leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
              trailingIcon = {
                if (state.searchQuery.isNotEmpty()) {
                  IconButton(onClick = { bugHunterViewModel.onSearchQueryChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = "Clear search")
                  }
                }
              },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("bug_hunter_search_input")
            )
          }

          // Language Filters
          item {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              BugHunterData.languages.forEach { lang ->
                FilterChip(
                  selected = state.selectedLanguage == lang,
                  onClick = { bugHunterViewModel.selectLanguage(lang) },
                  label = { Text(lang, fontWeight = if (state.selectedLanguage == lang) FontWeight.Bold else FontWeight.Medium) },
                  modifier = Modifier.testTag("bug_lang_${lang.lowercase().replace(Regex("[^a-z0-9]+"), "_")}")
                )
              }
            }
          }

          // Difficulty Filters (4 verified levels)
          item {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              FilterChip(
                selected = state.selectedDifficulty == null,
                onClick = { bugHunterViewModel.selectDifficulty(null) },
                label = { Text("All Levels") }
              )
              BugHunterDifficulty.entries.forEach { diff ->
                FilterChip(
                  selected = state.selectedDifficulty == diff,
                  onClick = { bugHunterViewModel.selectDifficulty(diff) },
                  label = { Text(diff.label) },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = bugAccent.copy(alpha = 0.18f),
                    selectedLabelColor = bugAccent
                  ),
                  modifier = Modifier.testTag("bug_level_${diff.name.lowercase()}")
                )
              }
            }
          }

          if (state.filteredChallenges.isEmpty()) {
            item {
              Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
              ) {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  Text("No matching bug challenges", fontWeight = FontWeight.Bold)
                  Text(
                    text = "Try clearing the search query or selecting All Levels.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                  OutlinedButton(onClick = {
                    bugHunterViewModel.selectLanguage("All")
                    bugHunterViewModel.selectDifficulty(null)
                    bugHunterViewModel.onSearchQueryChange("")
                  }) {
                    Text("Reset Filters")
                  }
                }
              }
            }
          } else {
            // Challenge Selector Strip
            item {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                state.filteredChallenges.forEach { item ->
                  val itemSolved = state.solvedBugIds.contains(PbrainXpCalculator.canonicalBugId(item.id))
                  val selected = item.id == challenge.id
                  FilterChip(
                    selected = selected,
                    onClick = { bugHunterViewModel.selectChallenge(item.id) },
                    leadingIcon = if (itemSolved) {
                      {
                        Icon(
                          imageVector = Icons.Default.CheckCircle,
                          contentDescription = "Solved",
                          tint = successAccent,
                          modifier = Modifier.size(16.dp)
                        )
                      }
                    } else null,
                    label = {
                      Text(
                        text = "${item.title} • ${item.languageLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                      )
                    },
                    modifier = Modifier.testTag("bug_chip_${item.id}")
                  )
                }
              }
            }

            // Challenge Overview + Mode Switcher
            item {
              Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, if (isChallengeSolved) successAccent.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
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
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = bugAccent.copy(alpha = 0.14f)
                      ) {
                        Text(
                          text = challenge.languageLabel,
                          style = MaterialTheme.typography.labelSmall,
                          fontWeight = FontWeight.Bold,
                          color = bugAccent,
                          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                      }
                      Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = crimsonAccent.copy(alpha = 0.12f)
                      ) {
                        Text(
                          text = challenge.difficulty.label,
                          style = MaterialTheme.typography.labelSmall,
                          fontWeight = FontWeight.Bold,
                          color = crimsonAccent,
                          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                      }
                      if (isChallengeSolved) {
                        Surface(
                          shape = RoundedCornerShape(8.dp),
                          color = successAccent.copy(alpha = 0.14f)
                        ) {
                          Text(
                            text = "Solved +${PbrainXpCalculator.XP_PER_BUG_HUNTER} XP",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = successAccent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                          )
                        }
                      }
                    }
                  }
                  Text(
                    text = challenge.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                  )
                  Text(
                    text = "${challenge.topic} • ${challenge.bugSummary}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BugHunterMode.entries.forEach { mode ->
                      val active = state.activeMode == mode
                      FilterChip(
                        selected = active,
                        onClick = { bugHunterViewModel.selectMode(mode) },
                        label = { Text(mode.label, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium) },
                        modifier = Modifier.testTag("bug_mode_${mode.name.lowercase()}")
                      )
                    }
                  }
                }
              }
            }

            // Status Banner
            state.statusBanner?.let { banner ->
              item {
                val isPositive = banner.contains("awarded") || banner.contains("passed") || banner.contains("verified") || banner.contains("Correct")
                val tint = if (isPositive) successAccent else bugAccent
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = tint.copy(alpha = 0.14f),
                  border = BorderStroke(1.dp, tint.copy(alpha = 0.4f)),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bug_hunter_status_banner")
                ) {
                  Text(
                    text = banner,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp)
                  )
                }
              }
            }

            if (state.activeMode == BugHunterMode.IDENTIFY_BUG) {
              item {
                Card(
                  shape = RoundedCornerShape(16.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  modifier = Modifier.fillMaxWidth()
                ) {
                  Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                  ) {
                    Text(
                      text = "Inspect the Buggy Code",
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold
                    )
                    CodeSnippetView(code = challenge.buggyCode)
                    Text(
                      text = "Select the exact root cause / fix:",
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val picked = state.mcqSelections[challenge.id]
                    challenge.options.forEachIndexed { idx, opt ->
                      val isSelected = picked == idx
                      val isCorrect = idx == challenge.correctOptionIndex
                      val bg = when {
                        picked == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        isCorrect -> successAccent.copy(alpha = 0.16f)
                        isSelected -> MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                      }
                      val border = when {
                        picked != null && isCorrect -> successAccent
                        picked != null && isSelected -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.outlineVariant
                      }
                      Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = bg,
                        border = BorderStroke(1.dp, border),
                        modifier = Modifier
                          .fillMaxWidth()
                          .defaultMinSize(minHeight = 48.dp)
                          .clickable(enabled = picked == null) {
                            bugHunterViewModel.pickMcqOption(challenge.id, idx)
                          }
                          .testTag("bug_option_${challenge.id}_$idx")
                      ) {
                        Text(
                          text = opt,
                          style = MaterialTheme.typography.bodyMedium,
                          fontWeight = if (isSelected || (picked != null && isCorrect)) FontWeight.Bold else FontWeight.Normal,
                          color = MaterialTheme.colorScheme.onSurface,
                          modifier = Modifier.padding(14.dp)
                        )
                      }
                    }
                    if (picked != null) {
                      Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                      ) {
                        Text(
                          text = challenge.explanation,
                          style = MaterialTheme.typography.bodySmall,
                          color = MaterialTheme.colorScheme.onPrimaryContainer,
                          modifier = Modifier.padding(12.dp)
                        )
                      }
                    }
                  }
                }
              }
            } else {
              // Fix the Code Editor + Runnable Test Cases
              item {
                val editorCode = state.editorCodeById[challenge.id] ?: challenge.buggyCode
                PbrainCodeEditorCard(
                  code = editorCode,
                  onCodeChange = { bugHunterViewModel.updateEditorCode(challenge.id, it) },
                  language = challenge.compilerLanguage ?: CompilerLanguage.PYTHON,
                  headerTitle = "${challenge.languageLabel} • Fix the Bug",
                  editorTestTag = "bug_fix_editor",
                  minHeight = 220.dp,
                  maxHeight = 360.dp
                )
              }
              item {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                  Button(
                    onClick = { bugHunterViewModel.runFixTests(challenge.id) },
                    enabled = !state.isRunningTests,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = bugAccent),
                    modifier = Modifier
                      .weight(1f)
                      .defaultMinSize(minHeight = 48.dp)
                      .testTag("bug_run_tests_button")
                  ) {
                    if (state.isRunningTests) {
                      CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp), color = Color.White)
                      Spacer(modifier = Modifier.width(8.dp))
                      Text("Testing...")
                    } else {
                      Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = if (challenge.compilerLanguage != null && challenge.testCases.isNotEmpty()) {
                          "Run & Grade Fix"
                        } else {
                          "Verify Fix"
                        },
                        fontWeight = FontWeight.Bold
                      )
                    }
                  }
                  OutlinedButton(
                    onClick = { bugHunterViewModel.resetEditorCode(challenge.id) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                      .defaultMinSize(minHeight = 48.dp)
                      .testTag("bug_reset_code_button")
                  ) {
                    Icon(Icons.Default.RestartAlt, contentDescription = "Reset code", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset")
                  }
                }
              }
              val results = state.testResultsById[challenge.id].orEmpty()
              if (results.isNotEmpty()) {
                item {
                  Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                      .fillMaxWidth()
                      .testTag("bug_test_results_card")
                  ) {
                    Column(
                      modifier = Modifier.padding(14.dp),
                      verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                      Text("Test Results", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                      results.forEach { res ->
                        val tint = if (res.passed) successAccent else crimsonAccent
                        Surface(
                          shape = RoundedCornerShape(10.dp),
                          color = tint.copy(alpha = 0.12f),
                          border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
                          modifier = Modifier.fillMaxWidth()
                        ) {
                          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                              text = "${if (res.passed) "PASS" else "FAIL"} • ${res.label}",
                              style = MaterialTheme.typography.labelMedium,
                              fontWeight = FontWeight.Bold,
                              color = tint
                            )
                            Text("Expected: ${res.expected}", fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                            Text("Actual: ${res.actual}", fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                            if (res.errorMessage.isNotBlank()) {
                              Text(
                                text = res.errorMessage.take(240),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = crimsonAccent
                              )
                            }
                          }
                        }
                      }
                    }
                  }
                }
              }
            }

            // Hints & Verified Solution Controls
            item {
              val hintsShown = state.hintsRevealedById[challenge.id] ?: 0
              val showSolution = state.solutionRevealedIds.contains(challenge.id)
              Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
              ) {
                Column(
                  modifier = Modifier.padding(14.dp),
                  verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                  ) {
                    OutlinedButton(
                      onClick = { bugHunterViewModel.revealNextHint(challenge.id) },
                      enabled = hintsShown < challenge.hints.size,
                      modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("bug_hint_button")
                    ) {
                      Icon(Icons.Default.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                      Spacer(modifier = Modifier.width(6.dp))
                      Text("Hint ($hintsShown/${challenge.hints.size})")
                    }
                    OutlinedButton(
                      onClick = { bugHunterViewModel.toggleSolution(challenge.id) },
                      modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("bug_solution_toggle")
                    ) {
                      Icon(
                        imageVector = if (showSolution) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                      )
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(if (showSolution) "Hide Solution" else "Verified Fix")
                    }
                  }
                  repeat(hintsShown) { idx ->
                    Surface(
                      shape = RoundedCornerShape(10.dp),
                      color = bugAccent.copy(alpha = 0.1f),
                      modifier = Modifier.fillMaxWidth()
                    ) {
                      Text(
                        text = "Hint ${idx + 1}: ${challenge.hints[idx]}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                      )
                    }
                  }
                  if (showSolution) {
                    CodeSnippetView(code = challenge.fixedCode)
                    Text(
                      text = challenge.explanation,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }
                }
              }
            }
          }

          item { Spacer(modifier = Modifier.height(16.dp)) }
        }
      }
    }
  }
}
