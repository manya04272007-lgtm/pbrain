package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.AiStudioTab
import com.example.data.mcqdb.TechnicalMcqSeedData
import com.example.model.CompilerLanguage
import com.example.model.HomeTopicItem
import com.example.model.Screen
import com.example.model.TopicCategory
import com.example.ui.components.CodeSnippetView
import com.example.ui.components.LanguageEmblem
import com.example.ui.components.getCategoryIcon
import com.example.ui.theme.PbrainAmberAccent
import com.example.ui.theme.PbrainEmeraldTertiary
import com.example.ui.viewmodel.PbrainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
  topic: HomeTopicItem,
  viewModel: PbrainViewModel,
  isCompleted: Boolean,
  isBookmarked: Boolean,
  onToggleCompletedCallback: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = topic.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1
          )
        },
        navigationIcon = {
          IconButton(
            onClick = { viewModel.navigateBack() },
            modifier = Modifier.testTag("detail_back_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back"
            )
          }
        },
        actions = {
          IconButton(
            onClick = { viewModel.toggleTopicBookmarked(topic.id) },
            modifier = Modifier.testTag("detail_bookmark_button")
          ) {
            Icon(
              imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
              contentDescription = if (isBookmarked) "Bookmarked" else "Bookmark",
              tint = if (isBookmarked) PbrainAmberAccent else MaterialTheme.colorScheme.onSurface
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface
        )
      )
    }
  ) { paddingValues ->
    val listState = rememberLazyListState()
    LazyColumn(
      state = listState,
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // Header Card
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(
            containerColor = topic.accentColor.copy(alpha = 0.1f)
          ),
          modifier = Modifier.fillMaxWidth().testTag("detail_header_card")
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            if (topic.id.startsWith("lang_")) {
              LanguageEmblem(topicId = topic.id)
            } else {
              Box(
                modifier = Modifier
                  .size(52.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(topic.accentColor.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = getCategoryIcon(topic.category),
                  contentDescription = topic.title,
                  tint = topic.accentColor,
                  modifier = Modifier.size(30.dp)
                )
              }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
              Text(
                text = topic.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = topic.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Spacer(modifier = Modifier.height(6.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = topic.accentColor.copy(alpha = 0.2f)
                ) {
                  Text(
                    text = topic.tag,
                    style = MaterialTheme.typography.labelSmall,
                    color = topic.accentColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                  )
                }
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                  Text(
                    text = topic.difficulty,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                  )
                }
              }
            }
          }
        }
      }

      // Mark Complete Action Bar
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Button(
            onClick = {
              if (onToggleCompletedCallback != null) {
                onToggleCompletedCallback()
              } else {
                viewModel.toggleTopicCompleted(topic.id)
              }
            },
            modifier = Modifier.weight(1f).testTag("toggle_completed_button"),
            colors = ButtonDefaults.buttonColors(
              containerColor = if (isCompleted) PbrainEmeraldTertiary else MaterialTheme.colorScheme.primary
            )
          ) {
            Icon(
              imageVector = Icons.Default.CheckCircle,
              contentDescription = null,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (isCompleted) "Completed ✓" else "Mark as Complete")
          }

          OutlinedButton(
            onClick = { viewModel.navigateTo(Screen.Quiz()) },
            modifier = Modifier.testTag("practice_quiz_button")
          ) {
            Text("Take Quiz")
          }
        }
      }

      // Subject-Specific Room MCQ Bank Launcher
      val mappedSubjectId = when (topic.id) {
        "lang_c" -> TechnicalMcqSeedData.SUBJECT_C
        "lang_cpp" -> TechnicalMcqSeedData.SUBJECT_CPP
        "lang_python" -> TechnicalMcqSeedData.SUBJECT_PYTHON
        "lang_java" -> TechnicalMcqSeedData.SUBJECT_JAVA
        "lang_html_css" -> TechnicalMcqSeedData.SUBJECT_HTML_CSS
        "r_programming" -> TechnicalMcqSeedData.SUBJECT_R
        else -> when (topic.category) {
          TopicCategory.ARTIFICIAL_INTELLIGENCE,
          TopicCategory.MACHINE_LEARNING,
          TopicCategory.DATA_SCIENCE -> TechnicalMcqSeedData.SUBJECT_AI
          TopicCategory.LINUX -> TechnicalMcqSeedData.SUBJECT_LINUX
          TopicCategory.R_PROGRAMMING -> TechnicalMcqSeedData.SUBJECT_R
          else -> null
        }
      }
      if (mappedSubjectId != null) {
        item {
          OutlinedButton(
            onClick = { viewModel.navigateTo(Screen.TechnicalMcqBank(initialSubjectId = mappedSubjectId)) },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("open_subject_mcq_bank_button")
          ) {
            Text("Open ${topic.title} MCQ Repository")
          }
        }
      }

      val mappedCompilerLanguage = when (topic.id) {
        "lang_c" -> CompilerLanguage.C
        "lang_cpp" -> CompilerLanguage.CPP
        "lang_python", "data_science", "machine_learning", "ai" -> CompilerLanguage.PYTHON
        "lang_java" -> CompilerLanguage.JAVA
        "r_programming" -> CompilerLanguage.R
        else -> null
      }
      if (mappedCompilerLanguage != null) {
        item {
          Button(
            onClick = {
              viewModel.navigateTo(Screen.CodePlayground(initialLanguage = mappedCompilerLanguage))
            },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("open_language_compiler_button")
          ) {
            Icon(
              imageVector = Icons.Default.PlayArrow,
              contentDescription = null,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Practice & Run ${mappedCompilerLanguage.displayName} Code")
          }
        }
      }

      if (topic.category == TopicCategory.LINUX || topic.id == "linux") {
        item {
          Button(
            onClick = {
              viewModel.navigateTo(Screen.LinuxTerminal)
            },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("open_linux_simulator_button")
          ) {
            Icon(
              imageVector = Icons.Default.Terminal,
              contentDescription = "Launch Linux Terminal Simulator",
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Launch Interactive Linux Terminal")
          }
        }
      }

      // Live Google Search Grounding (gemini-3.8-flash) for latest official updates & docs
      item {
        OutlinedButton(
          onClick = {
            viewModel.navigateTo(
              Screen.AiStudio(
                initialTab = AiStudioTab.CHAT_AND_SEARCH,
                initialSearchGrounding = true,
                initialPrompt = "What are the latest official updates, modern best practices, and key documentation highlights for ${topic.title}?",
                autoSendInitialPrompt = true
              )
            )
          },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("detail_ai_search_button")
        ) {
          Icon(
            imageVector = Icons.Default.Language,
            contentDescription = "Google Search Grounding",
            tint = PbrainEmeraldTertiary,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text("Search Latest ${topic.title} Docs (Gemini Search)")
        }
      }

      // Section: Key Concepts
      item {
        Text(
          text = "Core Curriculum & Concepts",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
      }

      items(topic.keyConcepts) { concept ->
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          modifier = Modifier.fillMaxWidth().testTag("concept_card_${concept.title.replace(" ", "_")}")
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              text = concept.title,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = concept.description,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface
            )

            concept.codeSnippet?.let { snippet ->
              Spacer(modifier = Modifier.height(12.dp))
              CodeSnippetView(code = snippet)
            }
          }
        }
      }

      // Practical Interview Tips
      if (topic.practicalTips.isNotEmpty()) {
        item {
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "Interview & Placement Tips",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
        }

        item {
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
              containerColor = PbrainAmberAccent.copy(alpha = 0.1f)
            ),
            modifier = Modifier.fillMaxWidth().testTag("tips_card")
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.Lightbulb,
                  contentDescription = null,
                  tint = PbrainAmberAccent,
                  modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Pro Interview Tips",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface
                )
              }
              Spacer(modifier = Modifier.height(8.dp))
              topic.practicalTips.forEach { tip ->
                Row(
                  modifier = Modifier.padding(vertical = 4.dp),
                  verticalAlignment = Alignment.Top
                ) {
                  Text(
                    text = "•",
                    fontWeight = FontWeight.Bold,
                    color = PbrainAmberAccent,
                    modifier = Modifier.padding(end = 8.dp)
                  )
                  Text(
                    text = tip,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                }
              }
            }
          }
        }
      }

      item {
        Spacer(modifier = Modifier.height(24.dp))
      }
    }
  }
}
