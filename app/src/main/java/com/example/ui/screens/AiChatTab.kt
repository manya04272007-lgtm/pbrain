package com.example.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ai.AiChatMessage
import com.example.ai.AiChatbotModel
import com.example.ai.AiTutorRole
import com.example.ai.GroundingSource
import com.example.ui.theme.PbrainRoseAccent
import com.example.ui.viewmodel.AiStudioUiState
import kotlinx.coroutines.delay

private val ChatPureWhite = Color(0xFFFFFFFF)
private val ChatCardAlt = Color(0xFFF8FAFC)
private val ChatDarkInk = Color(0xFF0F172A)
private val ChatMutedInk = Color(0xFF475569)
private val ChatLightBorder = Color(0xFFE2E8F0)
private val ChatBlueAccent = Color(0xFF2563EB)
private val ChatBlueTint = Color(0xFFEFF6FF)
private val ChatBlueBorder = Color(0xFFBFDBFE)
private val ChatPurpleAccent = Color(0xFF7C3AED)
private val ChatPurpleDeep = Color(0xFF6D28D9)
private val ChatPurpleTint = Color(0xFFF3E8FF)
private val ChatPurpleBorder = Color(0xFFDDD6FE)

@Composable
fun AiChatTab(
  state: AiStudioUiState,
  onSelectModel: (AiChatbotModel) -> Unit,
  onSelectRole: (AiTutorRole) -> Unit,
  onToggleSearchGrounding: (Boolean) -> Unit,
  onInputChange: (String) -> Unit,
  onSend: (String?, Boolean?) -> Unit,
  onNewChat: () -> Unit = {},
  onOpenHistory: () -> Unit = {},
  onClearChat: () -> Unit = {},
  onDismissError: (String) -> Unit = {},
  onRetryError: (String) -> Unit = {},
  modifier: Modifier = Modifier
) {
  val listState = rememberLazyListState()
  val uriHandler = LocalUriHandler.current
  val clipboardManager = LocalClipboardManager.current

  val expectedItemCount = remember(state.chatMessages) {
    val quickStarterCount = if (state.chatMessages.size <= 1) 1 else 0
    val messageAndSourceCount = state.chatMessages.sumOf { msg ->
      1 + if (msg.sources.isNotEmpty()) 1 + msg.sources.size else 0
    }
    quickStarterCount + messageAndSourceCount
  }

  LaunchedEffect(
    expectedItemCount,
    state.chatMessages.lastOrNull()?.text?.length
  ) {
    if (expectedItemCount > 0) {
      val targetIndex = (expectedItemCount - 1).coerceAtLeast(0)
      listState.animateScrollToItem(targetIndex)
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(ChatPureWhite)
  ) {
    Surface(
      color = ChatPureWhite,
      shadowElevation = 1.dp
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 4.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
      ) {
        // Tutor Role / Topic & Multilingual Mode selector
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          AiTutorRole.entries.forEach { role ->
            val selected = state.selectedRole == role
            FilterChip(
              selected = selected,
              onClick = { onSelectRole(role) },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Default.Psychology,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp)
                )
              },
              label = { Text(role.label, fontSize = 12.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal) },
              colors = FilterChipDefaults.filterChipColors(
                containerColor = ChatPureWhite,
                labelColor = ChatMutedInk,
                iconColor = ChatMutedInk,
                selectedContainerColor = ChatBlueTint,
                selectedLabelColor = ChatBlueAccent,
                selectedLeadingIconColor = ChatBlueAccent
              ),
              border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = selected,
                borderColor = ChatLightBorder,
                selectedBorderColor = ChatBlueBorder
              ),
              modifier = Modifier.testTag("role_chip_${role.name}")
            )
          }
        }

        // Real-Time AI Web Search toggle + Model selector
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          FilterChip(
            selected = state.searchGroundingEnabled,
            onClick = { onToggleSearchGrounding(!state.searchGroundingEnabled) },
            leadingIcon = {
              Icon(
                imageVector = Icons.Default.Language,
                contentDescription = "AI Web Search",
                modifier = Modifier.size(16.dp)
              )
            },
            label = {
              Text(
                text = "AI Web Search",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              containerColor = ChatPureWhite,
              labelColor = ChatPurpleDeep,
              iconColor = ChatPurpleAccent,
              selectedContainerColor = ChatPurpleTint,
              selectedLabelColor = ChatPurpleDeep,
              selectedLeadingIconColor = ChatPurpleAccent
            ),
            border = FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = state.searchGroundingEnabled,
              borderColor = ChatPurpleBorder,
              selectedBorderColor = ChatPurpleAccent
            ),
            modifier = Modifier.testTag("search_grounding_toggle")
          )

          AiChatbotModel.entries.forEach { model ->
            val selected = state.selectedModel == model
            FilterChip(
              selected = selected,
              onClick = { onSelectModel(model) },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Default.AutoAwesome,
                  contentDescription = null,
                  modifier = Modifier.size(15.dp)
                )
              },
              label = {
                Text(
                  text = "${model.displayName} • ${model.speedTag}",
                  fontSize = 11.5.sp
                )
              },
              colors = FilterChipDefaults.filterChipColors(
                containerColor = ChatPureWhite,
                labelColor = ChatMutedInk,
                iconColor = ChatMutedInk,
                selectedContainerColor = ChatBlueTint,
                selectedLabelColor = ChatBlueAccent,
                selectedLeadingIconColor = ChatBlueAccent
              ),
              border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = selected,
                borderColor = ChatLightBorder,
                selectedBorderColor = ChatBlueBorder
              ),
              modifier = Modifier.testTag("model_chip_${model.name}")
            )
          }
        }
      }
    }

    HorizontalDivider(color = ChatLightBorder, thickness = 1.dp)

    BoxWithConstraints(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .background(ChatPureWhite)
    ) {
      val maxBubbleWidth = (maxWidth * 0.86f).coerceIn(240.dp, 540.dp)
      LazyColumn(
        state = listState,
        modifier = Modifier
          .fillMaxSize()
          .testTag("ai_chat_messages"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        if (state.chatMessages.size <= 1) {
          item {
            QuickPromptStarters(
              onPromptSelected = { prompt, useSearch ->
                onSend(prompt, if (useSearch) true else null)
              },
              onOpenHistory = onOpenHistory,
              onNewChat = onNewChat,
              onClearChat = onClearChat,
              hasHistory = state.chatHistory.isNotEmpty()
            )
          }
        }

        state.chatMessages.forEach { msg ->
          item(key = msg.id) {
            ChatMessageBubble(
              message = msg,
              maxBubbleWidth = maxBubbleWidth,
              onCopyText = { textToCopy ->
                clipboardManager.setText(AnnotatedString(textToCopy))
              },
              onOpenUri = { uri ->
                runCatching { uriHandler.openUri(uri) }
              },
              onDismissError = { onDismissError(msg.id) },
              onRetryError = { onRetryError(msg.id) }
            )
          }

          if (msg.sources.isNotEmpty()) {
            item(key = "${msg.id}_sources_header") {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                  .widthIn(max = maxBubbleWidth)
                  .padding(top = 2.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.Public,
                  contentDescription = null,
                  tint = ChatBlueAccent,
                  modifier = Modifier.size(14.dp)
                )
                Text(
                  text = "Web Sources (${msg.sources.size})",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = ChatBlueAccent
                )
              }
            }
            items(msg.sources.size, key = { idx -> "${msg.id}_src_$idx" }) { idx ->
              val source = msg.sources[idx]
              Box(modifier = Modifier.widthIn(max = maxBubbleWidth)) {
                SearchSourceCard(
                  source = source,
                  onOpenUri = { runCatching { uriHandler.openUri(source.uri) } },
                  modifier = Modifier.testTag("ai_search_source_card_$idx")
                )
              }
            }
          }
        }
      }
    }

    HorizontalDivider(color = ChatLightBorder, thickness = 1.dp)

    // Bottom Composer
    Surface(
      color = ChatPureWhite,
      shadowElevation = 4.dp
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .windowInsetsPadding(WindowInsets.navigationBars)
      ) {

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          OutlinedTextField(
            value = state.chatInput,
            onValueChange = onInputChange,
            placeholder = {
              Text(
                text = if (state.searchGroundingEnabled) {
                  "Search the web with AI on any topic..."
                } else {
                  "Ask anything in English, ಕನ್ನಡ, हिन्दी..."
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = ChatMutedInk
              )
            },
            maxLines = 4,
            shape = RoundedCornerShape(22.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedTextColor = ChatDarkInk,
              unfocusedTextColor = ChatDarkInk,
              focusedContainerColor = ChatCardAlt,
              unfocusedContainerColor = ChatCardAlt,
              focusedBorderColor = if (state.searchGroundingEnabled) ChatPurpleAccent else ChatBlueAccent,
              unfocusedBorderColor = ChatLightBorder
            ),
            modifier = Modifier
              .weight(1f)
              .testTag("ai_chat_input")
          )
          Spacer(modifier = Modifier.width(8.dp))
          IconButton(
            onClick = { onSend(null, null) },
            enabled = state.chatInput.isNotBlank() && !state.isSendingChat,
            colors = IconButtonDefaults.filledIconButtonColors(
              containerColor = if (state.searchGroundingEnabled) ChatPurpleAccent else ChatBlueAccent,
              contentColor = Color.White,
              disabledContainerColor = ChatLightBorder,
              disabledContentColor = ChatMutedInk
            ),
            modifier = Modifier
              .size(48.dp)
              .testTag("ai_send_button")
          ) {
            if (state.isSendingChat) {
              CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.dp,
                modifier = Modifier.size(20.dp)
              )
            } else {
              Icon(
                imageVector = if (state.searchGroundingEnabled) Icons.Default.Language else Icons.AutoMirrored.Filled.Send,
                contentDescription = if (state.searchGroundingEnabled) "Search Web with AI" else "Send Message"
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickPromptStarters(
  onPromptSelected: (String, Boolean) -> Unit,
  onOpenHistory: () -> Unit,
  onNewChat: () -> Unit,
  onClearChat: () -> Unit,
  hasHistory: Boolean
) {
  val prompts = listOf(
    "Explain photosynthesis & climate impact simply" to false,
    "Latest global technology & science headlines today" to true,
    "ಕನ್ನಡದಲ್ಲಿ ಕೃತಕ ಬುದ್ಧಿಮತ್ತೆ (AI) ಬಗ್ಗೆ ವಿವರಿಸಿ" to false,
    "सरल हिंदी में क्वांटम कंप्यूटिंग समझाइए" to false,
    "Solve 2x² - 5x + 2 = 0 step by step" to false,
    "Write & explain binary search in Python" to false,
    "Latest C23 & Java 25 LTS highlights" to true
  )
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Text(
        text = "Try Any Topic, Language, or Live Search",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = ChatDarkInk
      )
      if (hasHistory) {
        Text(
          text = "View History",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = ChatPurpleAccent,
          modifier = Modifier
            .clickable { onOpenHistory() }
            .padding(horizontal = 4.dp, vertical = 2.dp)
        )
      }
    }
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      prompts.forEach { (prompt, useSearch) ->
        AssistChip(
          onClick = { onPromptSelected(prompt, useSearch) },
          leadingIcon = {
            Icon(
              imageVector = if (useSearch) Icons.Default.Language else Icons.Default.AutoAwesome,
              contentDescription = if (useSearch) "Live Web Search" else "AI Chat",
              tint = if (useSearch) ChatPurpleAccent else ChatBlueAccent,
              modifier = Modifier.size(16.dp)
            )
          },
          label = {
            Text(
              text = prompt,
              fontSize = 12.sp,
              color = ChatDarkInk
            )
          },
          colors = AssistChipDefaults.assistChipColors(
            containerColor = if (useSearch) ChatPurpleTint.copy(alpha = 0.45f) else ChatCardAlt
          ),
          border = AssistChipDefaults.assistChipBorder(
            enabled = true,
            borderColor = if (useSearch) ChatPurpleBorder else ChatLightBorder
          )
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChatMessageBubble(
  message: AiChatMessage,
  maxBubbleWidth: androidx.compose.ui.unit.Dp,
  onCopyText: (String) -> Unit,
  onOpenUri: (String) -> Unit,
  onDismissError: () -> Unit,
  onRetryError: () -> Unit
) {
  var copiedRecently by remember(message.id) { mutableStateOf(false) }

  LaunchedEffect(copiedRecently) {
    if (copiedRecently) {
      delay(1600L)
      copiedRecently = false
    }
  }

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
  ) {
    val bubbleColor = when {
      message.isUser -> ChatBlueAccent
      message.isError -> Color(0xFFFEF2F2)
      else -> ChatPureWhite
    }
    val textColor = when {
      message.isUser -> Color.White
      message.isError -> PbrainRoseAccent
      else -> ChatDarkInk
    }

    Card(
      shape = RoundedCornerShape(
        topStart = 18.dp,
        topEnd = 18.dp,
        bottomStart = if (message.isUser) 18.dp else 4.dp,
        bottomEnd = if (message.isUser) 4.dp else 18.dp
      ),
      colors = CardDefaults.cardColors(containerColor = bubbleColor),
      elevation = CardDefaults.cardElevation(defaultElevation = if (message.isUser) 0.dp else 1.dp),
      border = if (!message.isUser) {
        BorderStroke(
          width = 1.dp,
          color = when {
            message.isError -> PbrainRoseAccent.copy(alpha = 0.35f)
            message.usedSearchGrounding -> ChatPurpleBorder
            else -> ChatLightBorder
          }
        )
      } else {
        null
      },
      modifier = Modifier.widthIn(max = maxBubbleWidth)
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
        if (!message.isUser) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Box(
              modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(
                  when {
                    message.isError -> PbrainRoseAccent.copy(alpha = 0.14f)
                    message.usedSearchGrounding -> ChatPurpleTint
                    else -> ChatBlueTint
                  }
                ),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = when {
                  message.isError -> Icons.Default.ErrorOutline
                  message.usedSearchGrounding -> Icons.Default.Language
                  else -> Icons.Default.AutoAwesome
                },
                contentDescription = null,
                tint = when {
                  message.isError -> PbrainRoseAccent
                  message.usedSearchGrounding -> ChatPurpleAccent
                  else -> ChatBlueAccent
                },
                modifier = Modifier.size(13.dp)
              )
            }
            Text(
              text = message.modelName.ifBlank { "Gemini" },
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = if (message.isError) PbrainRoseAccent else ChatMutedInk,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            if (message.usedSearchGrounding) {
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = ChatPurpleTint
              ) {
                Text(
                  text = "AI Web Search",
                  style = MaterialTheme.typography.labelSmall,
                  color = ChatPurpleDeep,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
              }
            }
            Spacer(modifier = Modifier.weight(1f))
            if (!message.isStreaming && !message.isError && message.text.isNotBlank()) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (copiedRecently) ChatBlueTint else ChatCardAlt,
                border = BorderStroke(1.dp, if (copiedRecently) ChatBlueBorder else ChatLightBorder),
                modifier = Modifier
                  .clickable {
                    onCopyText(message.text)
                    copiedRecently = true
                  }
                  .testTag("ai_copy_message_button")
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                  Icon(
                    imageVector = if (copiedRecently) Icons.Default.Check else Icons.Default.ContentCopy,
                    contentDescription = "Copy response",
                    tint = if (copiedRecently) ChatBlueAccent else ChatMutedInk,
                    modifier = Modifier.size(12.dp)
                  )
                  Text(
                    text = if (copiedRecently) "Copied" else "Copy",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (copiedRecently) ChatBlueAccent else ChatMutedInk,
                    fontWeight = FontWeight.SemiBold
                  )
                }
              }
            }
            if (message.isError) {
              if (!message.retryPrompt.isNullOrBlank()) {
                Text(
                  text = "Retry",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = ChatBlueAccent,
                  modifier = Modifier
                    .clickable { onRetryError() }
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .testTag("ai_chat_retry_button")
                )
              }
              Text(
                text = "Dismiss",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = PbrainRoseAccent,
                modifier = Modifier
                  .clickable { onDismissError() }
                  .padding(horizontal = 4.dp, vertical = 2.dp)
              )
            }
          }
          Spacer(modifier = Modifier.height(8.dp))
        }

        if (message.isStreaming && message.text.isBlank()) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(
              modifier = Modifier.size(16.dp),
              strokeWidth = 2.dp,
              color = if (message.usedSearchGrounding) ChatPurpleAccent else ChatBlueAccent
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = if (message.usedSearchGrounding) {
                "Searching live web sources & summarizing..."
              } else {
                "Thinking..."
              },
              style = MaterialTheme.typography.bodySmall,
              color = ChatMutedInk
            )
          }
        } else if (message.isUser) {
          Text(
            text = message.text,
            style = MaterialTheme.typography.bodyMedium,
            color = textColor
          )
        } else {
          SelectionContainer {
            Text(
              text = message.text,
              style = MaterialTheme.typography.bodyMedium,
              color = textColor,
              lineHeight = 21.sp
            )
          }
        }

        if (message.webSearchQueries.isNotEmpty()) {
          Spacer(modifier = Modifier.height(8.dp))
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            message.webSearchQueries.take(3).forEach { queryText ->
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = ChatPurpleTint.copy(alpha = 0.65f)
              ) {
                Text(
                  text = "Searched: $queryText",
                  style = MaterialTheme.typography.labelSmall,
                  color = ChatPurpleDeep,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
              }
            }
          }
        }

        if (message.usedSearchGrounding && message.sources.isEmpty() && !message.isStreaming && !message.isError && message.text.isNotBlank()) {
          Spacer(modifier = Modifier.height(8.dp))
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = ChatCardAlt,
            border = BorderStroke(1.dp, ChatLightBorder),
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = "No verified external web URLs were returned for this query. Try more specific search keywords or tap Retry.",
              style = MaterialTheme.typography.labelSmall,
              color = ChatMutedInk,
              modifier = Modifier.padding(10.dp)
            )
          }
        }

        val htmlSnippet = message.searchEntryPointHtml
        if (!htmlSnippet.isNullOrBlank()) {
          Spacer(modifier = Modifier.height(8.dp))
          SearchEntryPointWebView(
            html = htmlSnippet,
            onOpenExternalUri = onOpenUri
          )
        }
      }
    }
  }
}

@Composable
private fun SearchSourceCard(
  source: GroundingSource,
  onOpenUri: () -> Unit,
  modifier: Modifier = Modifier
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = ChatCardAlt,
    border = BorderStroke(1.dp, ChatBlueBorder),
    modifier = modifier
      .fillMaxWidth()
      .clickable { onOpenUri() }
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 10.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        Text(
          text = source.title,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = ChatDarkInk,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )
        Icon(
          imageVector = Icons.AutoMirrored.Filled.OpenInNew,
          contentDescription = "Open source link",
          tint = ChatBlueAccent,
          modifier = Modifier.size(14.dp)
        )
      }
      if (source.snippet.isNotBlank()) {
        Text(
          text = source.snippet,
          style = MaterialTheme.typography.bodySmall,
          color = ChatMutedInk,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          fontSize = 11.5.sp,
          lineHeight = 16.sp
        )
      }
      Text(
        text = source.uri,
        style = MaterialTheme.typography.labelSmall,
        color = ChatBlueAccent,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        fontSize = 11.sp
      )
    }
  }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun SearchEntryPointWebView(
  html: String,
  onOpenExternalUri: (String) -> Unit
) {
  AndroidView(
    factory = { ctx ->
      WebView(ctx).apply {
        runCatching {
          settings.javaScriptEnabled = false
          settings.allowFileAccess = false
          settings.allowContentAccess = false
          settings.domStorageEnabled = false
          settings.setSupportMultipleWindows(false)
          settings.builtInZoomControls = false
        }
        setBackgroundColor(android.graphics.Color.TRANSPARENT)
        webViewClient = object : WebViewClient() {
          override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
            val uri = request?.url?.toString().orEmpty()
            if (uri.startsWith("https://") || uri.startsWith("http://")) {
              onOpenExternalUri(uri)
            }
            return true
          }

          override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
            val scheme = request?.url?.scheme?.lowercase()
            return if (scheme == "http" || scheme == "https" || scheme == "file" || scheme == "content") {
              WebResourceResponse("text/plain", "utf-8", 403, "Blocked", emptyMap(), null)
            } else {
              null
            }
          }
        }
      }
    },
    update = { webView ->
      if (webView.tag != html) {
        webView.tag = html
        runCatching {
          webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
        }
      }
    },
    onRelease = { webView ->
      runCatching {
        webView.stopLoading()
        webView.clearHistory()
        webView.removeAllViews()
        webView.destroy()
      }
    },
    modifier = Modifier
      .fillMaxWidth()
      .height(72.dp)
  )
}
