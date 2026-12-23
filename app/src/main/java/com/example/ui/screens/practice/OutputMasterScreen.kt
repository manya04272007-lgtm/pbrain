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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.data.practice.OutputMasterData
import com.example.data.practice.OutputMasterDifficulty
import com.example.data.practice.OutputMasterTopic
import com.example.data.practice.PbrainXpCalculator
import com.example.model.Screen
import com.example.ui.components.CodeSnippetView
import com.example.ui.components.PbrainAdaptiveWorkspace
import com.example.ui.theme.pbrainAdaptiveAccent
import com.example.ui.theme.pbrainSuccessAccent
import com.example.ui.viewmodel.OutputMasterViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OutputMasterScreen(
  onNavigateBack: () -> Unit,
  onNavigateBottomBar: (Screen) -> Unit,
  modifier: Modifier = Modifier,
  initialChallengeId: String? = null,
  outputMasterViewModel: OutputMasterViewModel = viewModel()
) {
  BackHandler(onBack = onNavigateBack)

  LaunchedEffect(initialChallengeId) {
    outputMasterViewModel.refreshTelemetry()
    if (!initialChallengeId.isNullOrBlank()) {
      outputMasterViewModel.selectChallenge(initialChallengeId)
    }
  }

  val state by outputMasterViewModel.uiState.collectAsStateWithLifecycle()
  val violetAccent = pbrainAdaptiveAccent(Color(0xFF7C3AED))
  val indigoAccent = pbrainAdaptiveAccent(Color(0xFF4F46E5))
  val successAccent = pbrainSuccessAccent()
  val challenge = state.activeChallenge
  val canonActiveId = PbrainXpCalculator.canonicalOutputId(challenge.id)
  val isChallengeSolved = state.solvedOutputIds.contains(canonActiveId)
  val submitted = state.submittedPredictionById[challenge.id]
  val draft = state.draftSelectionById[challenge.id]
  val progressFraction = (state.solvedOutputIds.size.toFloat() / state.totalChallengesCount.coerceAtLeast(1).toFloat())
    .coerceIn(0f, 1f)

  PbrainAdaptiveWorkspace(
    currentScreen = Screen.OutputMaster,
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
                imageVector = Icons.Default.Bolt,
                contentDescription = "Output Master",
                tint = violetAccent,
                modifier = Modifier.size(22.dp)
              )
              Column {
                Text(
                  text = "Output Master",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold
                )
                Text(
                  text = "${state.solvedOutputIds.size}/${state.totalChallengesCount} Solved • ${state.xpBreakdown.outputMasterXp} Output XP",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          },
          navigationIcon = {
            IconButton(
              onClick = onNavigateBack,
              modifier = Modifier.testTag("output_master_back_button")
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
              color = violetAccent.copy(alpha = 0.14f),
              modifier = Modifier.padding(end = 12.dp)
            ) {
              Text(
                text = "${state.xpBreakdown.totalXp} XP",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = violetAccent,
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
            .testTag("output_master_list"),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          // Progress, Streak & Achievements Summary Card
          item {
            Card(
              shape = RoundedCornerShape(18.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, violetAccent.copy(alpha = 0.25f)),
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
                  Column {
                    Text(
                      text = "Prediction Progress",
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold
                    )
                    Text(
                      text = "${state.solvedOutputIds.size} of ${state.totalChallengesCount} mastered • Streak ${state.currentStreak} (Best ${state.bestStreak})",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }
                  Text(
                    text = "${(progressFraction * 100).toInt()}%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = violetAccent
                  )
                }
                LinearProgressIndicator(
                  progress = { progressFraction },
                  color = violetAccent,
                  trackColor = violetAccent.copy(alpha = 0.14f),
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                )
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  val badges = listOf(
                    Triple("First Trace", state.solvedOutputIds.isNotEmpty(), "1+"),
                    Triple("Streak x3", state.bestStreak >= 3, "3 streak"),
                    Triple("Output Pro", state.solvedOutputIds.size >= 5, "5+"),
                    Triple("Mastermind", state.solvedOutputIds.size >= 10, "10+")
                  )
                  badges.forEach { (title, unlocked, req) ->
                    Surface(
                      shape = RoundedCornerShape(10.dp),
                      color = if (unlocked) violetAccent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                      border = BorderStroke(
                        1.dp,
                        if (unlocked) violetAccent.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
                      )
                    ) {
                      Text(
                        text = if (unlocked) "✓ $title" else "🔒 $title ($req)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (unlocked) FontWeight.Bold else FontWeight.Normal,
                        color = if (unlocked) violetAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                      )
                    }
                  }
                }
              }
            }
          }

          // Search Bar
          item {
            OutlinedTextField(
              value = state.searchQuery,
              onValueChange = outputMasterViewModel::onSearchQueryChange,
              placeholder = { Text("Search snippets by title, language, or topic...") },
              leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
              trailingIcon = {
                if (state.searchQuery.isNotEmpty()) {
                  IconButton(onClick = { outputMasterViewModel.onSearchQueryChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = "Clear search")
                  }
                }
              },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("output_master_search_input")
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
              OutputMasterData.languages.forEach { lang ->
                FilterChip(
                  selected = state.selectedLanguage == lang,
                  onClick = { outputMasterViewModel.selectLanguage(lang) },
                  label = { Text(lang, fontWeight = if (state.selectedLanguage == lang) FontWeight.Bold else FontWeight.Medium) },
                  modifier = Modifier.testTag("om_lang_${lang.lowercase().replace(Regex("[^a-z0-9]+"), "_")}")
                )
              }
            }
          }

          // Difficulty Filters (4 Levels)
          item {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              FilterChip(
                selected = state.selectedDifficulty == null,
                onClick = { outputMasterViewModel.selectDifficulty(null) },
                label = { Text("All Levels") }
              )
              OutputMasterDifficulty.entries.forEach { diff ->
                FilterChip(
                  selected = state.selectedDifficulty == diff,
                  onClick = { outputMasterViewModel.selectDifficulty(diff) },
                  label = { Text(diff.label) },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = violetAccent.copy(alpha = 0.16f),
                    selectedLabelColor = violetAccent
                  ),
                  modifier = Modifier.testTag("om_level_${diff.name.lowercase()}")
                )
              }
            }
          }

          // Topic Filters (8 Required Topics)
          item {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              FilterChip(
                selected = state.selectedTopic == null,
                onClick = { outputMasterViewModel.selectTopic(null) },
                label = { Text("All Topics") }
              )
              OutputMasterTopic.entries.forEach { topic ->
                FilterChip(
                  selected = state.selectedTopic == topic,
                  onClick = { outputMasterViewModel.selectTopic(topic) },
                  label = { Text(topic.label) },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = indigoAccent.copy(alpha = 0.16f),
                    selectedLabelColor = indigoAccent
                  ),
                  modifier = Modifier.testTag("om_topic_${topic.name.lowercase()}")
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
                  Text("No matching output challenges", fontWeight = FontWeight.Bold)
                  Text(
                    text = "Adjust language, level, topic, or search query.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                  OutlinedButton(onClick = outputMasterViewModel::resetFilters) {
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
                  val solved = state.solvedOutputIds.contains(PbrainXpCalculator.canonicalOutputId(item.id))
                  val selected = item.id == challenge.id
                  FilterChip(
                    selected = selected,
                    onClick = { outputMasterViewModel.selectChallenge(item.id) },
                    leadingIcon = if (solved) {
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
                        text = "${item.title} · ${item.languageLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                      )
                    },
                    modifier = Modifier.testTag("om_chip_${item.id}")
                  )
                }
              }
            }

            // Status Banner
            state.statusBanner?.let { banner ->
              item {
                val isPositive = banner.contains("Exact") || banner.contains("Correct") || banner.contains("complete") || banner.contains("Verified")
                val tint = if (isPositive) successAccent else violetAccent
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = tint.copy(alpha = 0.14f),
                  border = BorderStroke(1.dp, tint.copy(alpha = 0.4f)),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("output_master_status_banner")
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

            // Active Snippet & Prediction Options
            item {
              Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                  1.dp,
                  if (isChallengeSolved) successAccent.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth()
              ) {
                Column(
                  modifier = Modifier.padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                  Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(shape = RoundedCornerShape(8.dp), color = violetAccent.copy(alpha = 0.14f)) {
                      Text(
                        text = challenge.languageLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = violetAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                      )
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = indigoAccent.copy(alpha = 0.12f)) {
                      Text(
                        text = challenge.difficulty.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = indigoAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                      )
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                      Text(
                        text = challenge.topic.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                      )
                    }
                    if (isChallengeSolved) {
                      Surface(shape = RoundedCornerShape(8.dp), color = successAccent.copy(alpha = 0.14f)) {
                        Text(
                          text = "+${PbrainXpCalculator.XP_PER_OUTPUT_MASTER} XP",
                          style = MaterialTheme.typography.labelSmall,
                          fontWeight = FontWeight.Bold,
                          color = successAccent,
                          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                      }
                    }
                  }

                  Text(
                    text = challenge.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                  )

                  CodeSnippetView(code = challenge.code)

                  Text(
                    text = if (submitted == null) {
                      "Step 1: Predict the output before running the code:"
                    } else {
                      "Prediction submitted — Run Code is now unlocked:"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                  )

                  challenge.options.forEachIndexed { idx, opt ->
                    val isDraft = submitted == null && draft == idx
                    val isSubmittedPick = submitted == idx
                    val isCorrect = idx == challenge.correctOptionIndex
                    val bg = when {
                      submitted == null && isDraft -> violetAccent.copy(alpha = 0.16f)
                      submitted == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                      isCorrect -> successAccent.copy(alpha = 0.16f)
                      isSubmittedPick -> MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                      else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    }
                    val border = when {
                      submitted == null && isDraft -> violetAccent
                      submitted != null && isCorrect -> successAccent
                      submitted != null && isSubmittedPick -> MaterialTheme.colorScheme.error
                      else -> MaterialTheme.colorScheme.outlineVariant
                    }
                    Surface(
                      shape = RoundedCornerShape(12.dp),
                      color = bg,
                      border = BorderStroke(1.dp, border),
                      modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable(enabled = submitted == null) {
                          outputMasterViewModel.selectDraftOption(challenge.id, idx)
                        }
                        .testTag("om_option_${challenge.id}_$idx")
                    ) {
                      Text(
                        text = opt,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isDraft || isSubmittedPick || (submitted != null && isCorrect)) FontWeight.Bold else FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(14.dp)
                      )
                    }
                  }

                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                  ) {
                    Button(
                      onClick = { outputMasterViewModel.submitPrediction(challenge.id) },
                      enabled = submitted == null && draft != null,
                      shape = RoundedCornerShape(12.dp),
                      colors = ButtonDefaults.buttonColors(containerColor = violetAccent),
                      modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("om_submit_prediction_button")
                    ) {
                      Text(
                        text = if (submitted == null) "Submit Prediction" else "Submitted",
                        fontWeight = FontWeight.Bold
                      )
                    }
                    OutlinedButton(
                      onClick = { outputMasterViewModel.runChallengeCode(challenge.id) },
                      enabled = submitted != null && !state.isRunningCode,
                      shape = RoundedCornerShape(12.dp),
                      modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("om_run_code_button")
                    ) {
                      if (state.isRunningCode) {
                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Running...")
                      } else if (submitted == null) {
                        Icon(Icons.Default.Lock, contentDescription = "Locked until predicted", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Run Code")
                      } else {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (challenge.compilerLanguage != null) "Run Code" else "Show Trace", fontWeight = FontWeight.Bold)
                      }
                    }
                  }

                  if (submitted != null) {
                    Surface(
                      shape = RoundedCornerShape(12.dp),
                      color = MaterialTheme.colorScheme.primaryContainer,
                      modifier = Modifier
                        .fillMaxWidth()
                        .testTag("om_explanation_card")
                    ) {
                      Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                          text = if (submitted == challenge.correctOptionIndex) "Why you got it right:" else "Verified Output: ${challenge.expectedOutput}",
                          style = MaterialTheme.typography.labelMedium,
                          fontWeight = FontWeight.Bold,
                          color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                          text = challenge.explanation,
                          style = MaterialTheme.typography.bodySmall,
                          color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                      }
                    }
                  }

                  state.runResultById[challenge.id]?.let { runRes ->
                    Surface(
                      shape = RoundedCornerShape(12.dp),
                      color = Color(0xFF0F172A),
                      border = BorderStroke(
                        1.dp,
                        (if (runRes.matchedExpected) Color(0xFF34D399) else Color(0xFFF87171)).copy(alpha = 0.5f)
                      ),
                      modifier = Modifier
                        .fillMaxWidth()
                        .testTag("om_run_output_card")
                    ) {
                      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                          text = if (runRes.isLiveExecution) "Live Compiler Output" else "Verified Output Trace",
                          style = MaterialTheme.typography.labelMedium,
                          fontWeight = FontWeight.Bold,
                          color = if (runRes.matchedExpected) Color(0xFF34D399) else Color(0xFFF87171)
                        )
                        Text(
                          text = runRes.output,
                          fontFamily = FontFamily.Monospace,
                          fontSize = 13.sp,
                          color = Color(0xFFE2E8F0)
                        )
                        if (runRes.errorMessage.isNotBlank()) {
                          Text(
                            text = runRes.errorMessage.take(240),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = Color(0xFFFCA5A5)
                          )
                        }
                      }
                    }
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
