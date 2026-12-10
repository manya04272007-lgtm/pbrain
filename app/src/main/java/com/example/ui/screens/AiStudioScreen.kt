package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.AiChatSession
import com.example.ai.AiStudioTab
import com.example.ai.ThreeDSceneId
import com.example.ui.components.PbrainLogoMark
import com.example.ui.viewmodel.AiStudioViewModel
import com.example.ui.viewmodel.PbrainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val StudioPureWhite = Color(0xFFFFFFFF)
private val StudioDarkInk = Color(0xFF0F172A)
private val StudioMutedInk = Color(0xFF475569)
private val StudioLightBorder = Color(0xFFE2E8F0)
private val StudioBlueAccent = Color(0xFF2563EB)
private val StudioPurpleAccent = Color(0xFF7C3AED)
private val StudioBlueTint = Color(0xFFEFF6FF)
private val StudioPurpleTint = Color(0xFFF3E8FF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiStudioScreen(
  pbrainViewModel: PbrainViewModel,
  initialTab: AiStudioTab = AiStudioTab.CHAT_AND_SEARCH,
  initialSearchGrounding: Boolean = false,
  initialPrompt: String? = null,
  autoSendInitialPrompt: Boolean = false,
  initial3DScene: ThreeDSceneId? = null,
  modifier: Modifier = Modifier,
  aiViewModel: AiStudioViewModel = viewModel(
    factory = AiStudioViewModel.factory(LocalContext.current)
  )
) {
  val state by aiViewModel.uiState.collectAsStateWithLifecycle()

  LaunchedEffect(initialTab, initialSearchGrounding, initialPrompt, autoSendInitialPrompt, initial3DScene) {
    aiViewModel.setInitialTab(
      tab = initialTab,
      enableSearchGrounding = initialSearchGrounding,
      initialPrompt = initialPrompt,
      autoSendInitialPrompt = autoSendInitialPrompt,
      initial3DScene = initial3DScene
    )
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = StudioPureWhite,
    topBar = {
      TopAppBar(
        title = {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            PbrainLogoMark(
              size = 34.dp,
              modifier = Modifier.testTag("ai_studio_header_logo")
            )
            Column {
              Text(
                text = "Pbrain AI Studio",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = StudioDarkInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = "${state.selectedModel.displayName} • ${state.selectedRole.label}",
                style = MaterialTheme.typography.labelSmall,
                color = StudioMutedInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
        },
        navigationIcon = {
          IconButton(
            onClick = { pbrainViewModel.navigateBack() },
            modifier = Modifier.testTag("ai_back_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back"
            )
          }
        },
        actions = {
          if (state.activeTab == AiStudioTab.CHAT_AND_SEARCH) {
            IconButton(
              onClick = { aiViewModel.toggleHistorySheet(true) },
              modifier = Modifier.testTag("ai_history_button")
            ) {
              BadgedBox(
                badge = {
                  if (state.chatHistory.isNotEmpty()) {
                    Badge(
                      containerColor = StudioPurpleAccent,
                      contentColor = Color.White
                    ) {
                      Text(
                        text = state.chatHistory.size.coerceAtMost(99).toString(),
                        fontSize = 10.sp
                      )
                    }
                  }
                }
              ) {
                Icon(
                  imageVector = Icons.Default.History,
                  contentDescription = "Chat History",
                  tint = StudioPurpleAccent
                )
              }
            }
            IconButton(
              onClick = { aiViewModel.startNewChat() },
              enabled = !state.isSendingChat,
              modifier = Modifier.testTag("ai_new_chat_button")
            ) {
              Icon(
                imageVector = Icons.Default.AddComment,
                contentDescription = "New Chat",
                tint = StudioBlueAccent
              )
            }
            IconButton(
              onClick = { aiViewModel.clearChatHistory() },
              modifier = Modifier.testTag("ai_clear_chat_button")
            ) {
              Icon(
                imageVector = Icons.Default.DeleteSweep,
                contentDescription = "Clear Chat",
                tint = StudioMutedInk
              )
            }
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = StudioPureWhite,
          titleContentColor = StudioDarkInk,
          navigationIconContentColor = StudioDarkInk,
          actionIconContentColor = StudioDarkInk
        )
      )
    }
  ) { paddingValues ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
    ) {
      val tabs = listOf(AiStudioTab.CHAT_AND_SEARCH, AiStudioTab.LEARNING_3D)
      val selectedIndex = tabs.indexOf(state.activeTab).coerceAtLeast(0)
      TabRow(
        selectedTabIndex = selectedIndex,
        containerColor = StudioPureWhite,
        contentColor = StudioBlueAccent,
        indicator = { tabPositions ->
          if (selectedIndex in tabPositions.indices) {
            TabRowDefaults.SecondaryIndicator(
              modifier = Modifier.tabIndicatorOffset(tabPositions[selectedIndex]),
              height = 3.dp,
              color = StudioBlueAccent
            )
          }
        },
        divider = {
          HorizontalDivider(color = StudioLightBorder, thickness = 1.dp)
        }
      ) {
        tabs.forEach { tab ->
          val isSelected = state.activeTab == tab
          Tab(
            selected = isSelected,
            onClick = { aiViewModel.selectTab(tab) },
            selectedContentColor = StudioBlueAccent,
            unselectedContentColor = StudioMutedInk,
            text = {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
              ) {
                Icon(
                  imageVector = if (tab == AiStudioTab.LEARNING_3D) {
                    Icons.Default.ViewInAr
                  } else {
                    Icons.Default.ChatBubbleOutline
                  },
                  contentDescription = null,
                  modifier = Modifier.size(16.dp)
                )
                Text(
                  text = tab.label,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  fontSize = 12.5.sp
                )
              }
            },
            modifier = Modifier.testTag("ai_tab_${tab.name}")
          )
        }
      }

      if (state.activeTab == AiStudioTab.LEARNING_3D) {
        ThreeDLearningTab(
          selectedSceneId = state.selected3DScene,
          explanationLang = state.selected3DLang,
          onSelectScene = { aiViewModel.select3DScene(it) },
          onSelectLang = { aiViewModel.select3DExplanationLang(it) },
          onAskAiExplainScene = { prompt -> aiViewModel.askAiAbout3DScene(prompt) }
        )
      } else {
        AiChatTab(
          state = state,
          onSelectModel = { aiViewModel.selectModel(it) },
          onSelectRole = { aiViewModel.selectRole(it) },
          onToggleSearchGrounding = { aiViewModel.toggleSearchGrounding(it) },
          onInputChange = { aiViewModel.onChatInputChange(it) },
          onSend = { prompt, forceSearch ->
            aiViewModel.sendChatMessage(
              overridePrompt = prompt,
              forceSearchGrounding = forceSearch
            )
          },
          onNewChat = { aiViewModel.startNewChat() },
          onOpenHistory = { aiViewModel.toggleHistorySheet(true) },
          onClearChat = { aiViewModel.clearChatHistory() },
          onDismissError = { id -> aiViewModel.dismissChatError(id) },
          onRetryError = { id -> aiViewModel.retryChatMessage(id) }
        )
      }
    }
  }

  if (state.showHistorySheet && state.activeTab == AiStudioTab.CHAT_AND_SEARCH) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { aiViewModel.toggleHistorySheet(false) },
      sheetState = sheetState,
      containerColor = StudioPureWhite,
      contentColor = StudioDarkInk,
      modifier = Modifier.testTag("ai_history_sheet")
    ) {
      ChatHistorySheetContent(
        sessions = state.chatHistory,
        activeSessionId = state.activeSessionId,
        onNewChat = { aiViewModel.startNewChat() },
        onSelectSession = { sessionId -> aiViewModel.loadChatSession(sessionId) },
        onDeleteSession = { sessionId -> aiViewModel.deleteChatSession(sessionId) },
        onClearAllHistory = { aiViewModel.clearAllSavedHistory() }
      )
    }
  }
}

@Composable
private fun ChatHistorySheetContent(
  sessions: List<AiChatSession>,
  activeSessionId: String,
  onNewChat: () -> Unit,
  onSelectSession: (String) -> Unit,
  onDeleteSession: (String) -> Unit,
  onClearAllHistory: () -> Unit
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .widthIn(max = 600.dp)
      .padding(horizontal = 16.dp)
      .padding(bottom = 24.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Surface(
          shape = CircleShape,
          color = StudioPurpleTint,
          modifier = Modifier.size(34.dp)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Default.History,
              contentDescription = null,
              tint = StudioPurpleAccent,
              modifier = Modifier.size(18.dp)
            )
          }
        }
        Column {
          Text(
            text = "Chat History",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = StudioDarkInk
          )
          Text(
            text = "${sessions.size} saved conversation${if (sessions.size == 1) "" else "s"}",
            style = MaterialTheme.typography.labelSmall,
            color = StudioMutedInk
          )
        }
      }
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedButton(
          onClick = onNewChat,
          border = BorderStroke(1.dp, StudioBlueAccent),
          shape = RoundedCornerShape(10.dp),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
          modifier = Modifier.testTag("ai_history_new_chat_button")
        ) {
          Icon(
            imageVector = Icons.Default.AddComment,
            contentDescription = null,
            tint = StudioBlueAccent,
            modifier = Modifier.size(15.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text("New Chat", color = StudioBlueAccent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        if (sessions.isNotEmpty()) {
          TextButton(
            onClick = onClearAllHistory,
            modifier = Modifier.testTag("ai_clear_all_history_button")
          ) {
            Text(
              text = "Clear All",
              color = Color(0xFFDC2626),
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))
    HorizontalDivider(color = StudioLightBorder)
    Spacer(modifier = Modifier.height(12.dp))

    if (sessions.isEmpty()) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, StudioLightBorder),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Text(
            text = "No saved chat history yet",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = StudioDarkInk
          )
          Text(
            text = "Send a message in AI Chat or AI Search and your conversation threads will appear here automatically.",
            style = MaterialTheme.typography.bodySmall,
            color = StudioMutedInk
          )
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 380.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        items(sessions, key = { it.id }) { session ->
          val isActive = session.id == activeSessionId
          val userTurns = session.messages.count { it.isUser }
          val formattedTime = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
            .format(Date(session.updatedAtMillis))
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
              containerColor = if (isActive) StudioBlueTint else StudioPureWhite
            ),
            border = BorderStroke(
              width = if (isActive) 1.5.dp else 1.dp,
              color = if (isActive) StudioBlueAccent else StudioLightBorder
            ),
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onSelectSession(session.id) }
              .testTag("ai_history_item_${session.id}")
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
              ) {
                Text(
                  text = session.title,
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.Bold,
                  color = StudioDarkInk,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                  Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (session.searchGroundingEnabled) StudioPurpleTint else Color(0xFFF1F5F9)
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                      if (session.searchGroundingEnabled) {
                        Icon(
                          imageVector = Icons.Default.Language,
                          contentDescription = null,
                          tint = StudioPurpleAccent,
                          modifier = Modifier.size(11.dp)
                        )
                      }
                      Text(
                        text = if (session.searchGroundingEnabled) "AI Search" else session.role.label,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (session.searchGroundingEnabled) StudioPurpleAccent else StudioMutedInk
                      )
                    }
                  }
                  Text(
                    text = "$userTurns Q • $formattedTime",
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioMutedInk
                  )
                }
              }
              IconButton(
                onClick = { onDeleteSession(session.id) },
                modifier = Modifier.testTag("ai_history_delete_${session.id}")
              ) {
                Icon(
                  imageVector = Icons.Default.DeleteOutline,
                  contentDescription = "Delete conversation",
                  tint = StudioMutedInk,
                  modifier = Modifier.size(18.dp)
                )
              }
            }
          }
        }
      }
    }
  }
}
