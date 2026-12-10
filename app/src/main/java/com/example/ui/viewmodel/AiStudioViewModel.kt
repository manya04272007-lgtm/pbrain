package com.example.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ai.AiChatHistoryStore
import com.example.ai.AiChatMessage
import com.example.ai.AiChatSession
import com.example.ai.AiChatbotModel
import com.example.ai.AiGateway
import com.example.ai.AiStudioTab
import com.example.ai.AiTutorRole
import com.example.ai.FirebaseAiGateway
import com.example.ai.ThreeDExplanationLang
import com.example.ai.ThreeDSceneId
import com.example.ai.GeminiErrorKind
import com.example.ai.GeminiServiceException
import com.example.ai.MAX_AI_RETRY_ATTEMPTS
import com.example.ai.classifyGeminiError
import com.example.ai.executeWithExponentialBackoff
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "AiStudioViewModel"

private fun buildWelcomeMessage(
  role: AiTutorRole,
  model: AiChatbotModel,
  isNewThread: Boolean = false
): AiChatMessage {
  val text = if (isNewThread) {
    "Started a new ${role.label} chat. Ask any question across education, science, technology, math, general knowledge, or programming in English, ಕನ್ನಡ, हिन्दी, or any language — or toggle Google Search for live web sources."
  } else {
    "Hi! I'm Pbrain AI. Ask anything across Education, Science, Math, Tech, General Knowledge, or Programming in English, ಕನ್ನಡ, हिन्दी, or any language — or enable Google Search for real-time web sources."
  }
  return AiChatMessage(
    id = "welcome_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}",
    isUser = false,
    text = text,
    modelName = model.displayName
  )
}

data class AiStudioUiState(
  val activeTab: AiStudioTab = AiStudioTab.CHAT_AND_SEARCH,
  val selectedModel: AiChatbotModel = AiChatbotModel.HYDROGEN,
  val selectedRole: AiTutorRole = AiTutorRole.GENERAL_ASSISTANT,
  val searchGroundingEnabled: Boolean = false,
  val chatInput: String = "",
  val isSendingChat: Boolean = false,
  val activeSessionId: String = "session_initial",
  val chatHistory: List<AiChatSession> = emptyList(),
  val showHistorySheet: Boolean = false,
  val selected3DScene: ThreeDSceneId? = null,
  val selected3DLang: ThreeDExplanationLang = ThreeDExplanationLang.ENGLISH,
  val chatMessages: List<AiChatMessage> = listOf(
    AiChatMessage(
      id = "welcome_ai",
      isUser = false,
      text = "Hi! I'm Pbrain AI. Ask anything across Education, Science, Math, Tech, General Knowledge, or Programming in English, ಕನ್ನಡ, हिन्दी, or any language — or enable Google Search for real-time web sources.",
      modelName = AiChatbotModel.HYDROGEN.displayName
    )
  )
)

class AiStudioViewModel(
  private val aiGateway: AiGateway,
  private val retryDelayFn: suspend (Long) -> Unit = { delay(it) },
  private val chatHistoryStore: AiChatHistoryStore? = null
) : ViewModel() {

  private val _uiState = MutableStateFlow(AiStudioUiState())
  val uiState: StateFlow<AiStudioUiState> = _uiState.asStateFlow()

  private var lastAppliedPromptKey: String? = null

  init {
    if (chatHistoryStore != null) {
      viewModelScope.launch {
        runCatching { chatHistoryStore.readSessions() }
          .onSuccess { savedSessions ->
            if (savedSessions.isNotEmpty()) {
              _uiState.update { state ->
                val merged = mergeHistoryLists(state.chatHistory, savedSessions)
                state.copy(chatHistory = merged)
              }
            }
          }
      }
    }
  }

  fun setInitialTab(
    tab: AiStudioTab,
    enableSearchGrounding: Boolean = false,
    initialPrompt: String? = null,
    autoSendInitialPrompt: Boolean = false,
    initial3DScene: ThreeDSceneId? = null
  ) {
    val resolvedTab = if (tab == AiStudioTab.LEARNING_3D) {
      AiStudioTab.LEARNING_3D
    } else {
      AiStudioTab.CHAT_AND_SEARCH
    }
    _uiState.update { state ->
      state.copy(
        activeTab = resolvedTab,
        selected3DScene = if (resolvedTab == AiStudioTab.LEARNING_3D && initial3DScene != null) {
          initial3DScene
        } else {
          state.selected3DScene
        },
        searchGroundingEnabled = enableSearchGrounding,
        selectedModel = if (enableSearchGrounding) AiChatbotModel.HYDROGEN else state.selectedModel,
        chatInput = if (!initialPrompt.isNullOrBlank() && !autoSendInitialPrompt) {
          initialPrompt
        } else {
          state.chatInput
        }
      )
    }
    if (!initialPrompt.isNullOrBlank() && autoSendInitialPrompt && resolvedTab == AiStudioTab.CHAT_AND_SEARCH) {
      val promptKey = "${AiStudioTab.CHAT_AND_SEARCH.name}:$enableSearchGrounding:$initialPrompt"
      if (lastAppliedPromptKey != promptKey) {
        lastAppliedPromptKey = promptKey
        sendChatMessage(overridePrompt = initialPrompt, forceSearchGrounding = enableSearchGrounding)
      }
    }
  }

  fun selectTab(tab: AiStudioTab) {
    val resolvedTab = if (tab == AiStudioTab.LEARNING_3D) {
      AiStudioTab.LEARNING_3D
    } else {
      AiStudioTab.CHAT_AND_SEARCH
    }
    _uiState.update { it.copy(activeTab = resolvedTab) }
  }

  fun select3DScene(sceneId: ThreeDSceneId?) {
    _uiState.update { it.copy(selected3DScene = sceneId) }
  }

  fun select3DExplanationLang(lang: ThreeDExplanationLang) {
    _uiState.update { it.copy(selected3DLang = lang) }
  }

  fun askAiAbout3DScene(prompt: String) {
    _uiState.update { it.copy(activeTab = AiStudioTab.CHAT_AND_SEARCH) }
    sendChatMessage(overridePrompt = prompt, forceSearchGrounding = false)
  }

  fun selectModel(model: AiChatbotModel) {
    _uiState.update {
      it.copy(
        selectedModel = model,
        // Grounding uses the default Gemini 3.8 Flash model (HYDROGEN)
        searchGroundingEnabled = if (model != AiChatbotModel.HYDROGEN) false else it.searchGroundingEnabled
      )
    }
  }

  fun selectRole(role: AiTutorRole) {
    _uiState.update { it.copy(selectedRole = role) }
  }

  fun toggleSearchGrounding(enabled: Boolean) {
    _uiState.update { state ->
      state.copy(
        searchGroundingEnabled = enabled,
        selectedModel = if (enabled) AiChatbotModel.HYDROGEN else state.selectedModel
      )
    }
  }

  fun onChatInputChange(value: String) {
    _uiState.update { it.copy(chatInput = value) }
  }

  fun startNewChat() {
    if (_uiState.value.isSendingChat) return
    val updatedHistory = computeUpdatedHistory(_uiState.value)
    _uiState.update { state ->
      state.copy(
        activeSessionId = "session_${UUID.randomUUID()}",
        chatHistory = updatedHistory,
        showHistorySheet = false,
        chatInput = "",
        chatMessages = listOf(
          buildWelcomeMessage(
            role = state.selectedRole,
            model = state.selectedModel,
            isNewThread = true
          )
        ),
        isSendingChat = false
      )
    }
    persistHistory(updatedHistory)
  }

  fun clearChatHistory() {
    val currentId = _uiState.value.activeSessionId
    val updatedHistory = _uiState.value.chatHistory.filterNot { it.id == currentId }
    _uiState.update { state ->
      state.copy(
        chatHistory = updatedHistory,
        chatMessages = listOf(
          buildWelcomeMessage(
            role = state.selectedRole,
            model = state.selectedModel,
            isNewThread = true
          )
        ),
        isSendingChat = false
      )
    }
    persistHistory(updatedHistory)
  }

  fun toggleHistorySheet(visible: Boolean) {
    val updatedHistory = computeUpdatedHistory(_uiState.value)
    _uiState.update { state ->
      state.copy(
        chatHistory = updatedHistory,
        showHistorySheet = visible
      )
    }
    if (visible) {
      persistHistory(updatedHistory)
    }
  }

  fun loadChatSession(sessionId: String) {
    val stateSnapshot = _uiState.value
    if (stateSnapshot.isSendingChat) return
    val mergedHistory = computeUpdatedHistory(stateSnapshot)
    val target = mergedHistory.firstOrNull { it.id == sessionId } ?: return
    _uiState.update { state ->
      state.copy(
        activeSessionId = target.id,
        selectedRole = target.role,
        selectedModel = target.model,
        searchGroundingEnabled = target.searchGroundingEnabled,
        chatMessages = target.messages,
        chatHistory = mergedHistory,
        showHistorySheet = false,
        chatInput = ""
      )
    }
    persistHistory(mergedHistory)
  }

  fun deleteChatSession(sessionId: String) {
    val currentState = _uiState.value
    val nextHistory = currentState.chatHistory.filterNot { it.id == sessionId }
    val resettingCurrent = currentState.activeSessionId == sessionId
    _uiState.update { state ->
      state.copy(
        chatHistory = nextHistory,
        activeSessionId = if (resettingCurrent) "session_${UUID.randomUUID()}" else state.activeSessionId,
        chatMessages = if (resettingCurrent) {
          listOf(buildWelcomeMessage(state.selectedRole, state.selectedModel, isNewThread = true))
        } else {
          state.chatMessages
        }
      )
    }
    persistHistory(nextHistory)
  }

  fun clearAllSavedHistory() {
    _uiState.update { state ->
      state.copy(
        chatHistory = emptyList(),
        showHistorySheet = false,
        activeSessionId = "session_${UUID.randomUUID()}",
        chatMessages = listOf(buildWelcomeMessage(state.selectedRole, state.selectedModel, isNewThread = true)),
        isSendingChat = false
      )
    }
    if (chatHistoryStore != null) {
      viewModelScope.launch {
        runCatching { chatHistoryStore.clearAllSessions() }
      }
    }
  }

  private fun computeUpdatedHistory(state: AiStudioUiState): List<AiChatSession> {
    val hasConversation = state.chatMessages.any { it.isUser && it.text.isNotBlank() }
    if (!hasConversation) return state.chatHistory
    val firstUserTitle = state.chatMessages
      .firstOrNull { it.isUser && it.text.isNotBlank() }
      ?.text
      ?.trim()
      ?.replace(Regex("\\s+"), " ")
      ?.let { if (it.length > 52) it.take(49).trimEnd() + "..." else it }
      ?: "Conversation"
    val cleanMessages = state.chatMessages.map { if (it.isStreaming) it.copy(isStreaming = false) else it }
    val updatedSession = AiChatSession(
      id = state.activeSessionId,
      title = firstUserTitle,
      updatedAtMillis = System.currentTimeMillis(),
      role = state.selectedRole,
      model = state.selectedModel,
      searchGroundingEnabled = state.searchGroundingEnabled,
      messages = cleanMessages
    )
    return (listOf(updatedSession) + state.chatHistory.filterNot { it.id == updatedSession.id })
      .take(30)
  }

  private fun mergeHistoryLists(
    primary: List<AiChatSession>,
    secondary: List<AiChatSession>
  ): List<AiChatSession> {
    return (primary + secondary)
      .distinctBy { it.id }
      .sortedByDescending { it.updatedAtMillis }
      .take(30)
  }

  private fun persistHistory(sessions: List<AiChatSession>) {
    if (chatHistoryStore == null) return
    viewModelScope.launch {
      runCatching { chatHistoryStore.saveAllSessions(sessions) }
    }
  }

  fun dismissChatError(messageId: String) {
    _uiState.update { state ->
      state.copy(
        chatMessages = state.chatMessages.filterNot { it.id == messageId && it.isError }
      )
    }
  }

  fun retryChatMessage(messageId: String) {
    val currentState = _uiState.value
    if (currentState.isSendingChat) return
    val errorMsg = currentState.chatMessages.firstOrNull { it.id == messageId && it.isError } ?: return
    val retryPrompt = errorMsg.retryPrompt?.takeIf { it.isNotBlank() } ?: return
    val useSearch = errorMsg.usedSearchGrounding
    _uiState.update { state ->
      state.copy(chatMessages = state.chatMessages.filterNot { it.id == messageId })
    }
    sendChatMessage(overridePrompt = retryPrompt, forceSearchGrounding = useSearch)
  }

  fun sendChatMessage(
    overridePrompt: String? = null,
    forceSearchGrounding: Boolean? = null
  ) {
    val currentState = _uiState.value
    val prompt = (overridePrompt ?: currentState.chatInput).trim()
    if (prompt.isEmpty() || currentState.isSendingChat) return

    val useGrounding = forceSearchGrounding ?: currentState.searchGroundingEnabled
    val activeModel = if (useGrounding) AiChatbotModel.HYDROGEN else currentState.selectedModel
    val priorHistory = currentState.chatMessages
    val userMsg = AiChatMessage(
      id = "user_${UUID.randomUUID()}",
      isUser = true,
      text = prompt
    )
    val assistantId = "assistant_${UUID.randomUUID()}"
    val placeholderMsg = AiChatMessage(
      id = assistantId,
      isUser = false,
      text = "",
      modelName = activeModel.displayName,
      usedSearchGrounding = useGrounding,
      isStreaming = true
    )

    _uiState.update {
      it.copy(
        chatInput = if (overridePrompt == null) "" else it.chatInput,
        searchGroundingEnabled = useGrounding,
        selectedModel = activeModel,
        isSendingChat = true,
        chatMessages = it.chatMessages + userMsg + placeholderMsg
      )
    }

    viewModelScope.launch {
      try {
        if (useGrounding) {
          val grounded = executeWithExponentialBackoff(
            maxAttempts = MAX_AI_RETRY_ATTEMPTS,
            delayFn = retryDelayFn
          ) {
            aiGateway.generateWithSearchGrounding(
              role = currentState.selectedRole,
              history = priorHistory,
              userPrompt = prompt
            )
          }
          replaceMessage(assistantId) { msg ->
            msg.copy(
              text = grounded.text,
              sources = grounded.sources,
              webSearchQueries = grounded.webSearchQueries,
              searchEntryPointHtml = grounded.searchEntryPointHtml,
              isStreaming = false
            )
          }
        } else {
          var receivedPartial = false
          executeWithExponentialBackoff(
            maxAttempts = MAX_AI_RETRY_ATTEMPTS,
            delayFn = retryDelayFn
          ) {
            if (receivedPartial) {
              throw IllegalStateException("Interrupted mid-stream")
            }
            aiGateway.streamChatReply(
              model = activeModel,
              role = currentState.selectedRole,
              history = priorHistory,
              userPrompt = prompt
            ).collect { partial ->
              receivedPartial = true
              replaceMessage(assistantId) { msg ->
                msg.copy(text = partial, isStreaming = true)
              }
            }
          }
          replaceMessage(assistantId) { msg -> msg.copy(isStreaming = false) }
        }
        val savedHistory = computeUpdatedHistory(_uiState.value)
        _uiState.update { it.copy(chatHistory = savedHistory) }
        persistHistory(savedHistory)
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "Chat generation timed out", e)
        replaceMessage(assistantId) { msg ->
          msg.copy(
            text = formatChatOrSearchError(classifyGeminiError(e), useGrounding),
            isStreaming = false,
            isError = true,
            retryPrompt = prompt
          )
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Chat generation failed", e)
        val classified = classifyGeminiError(e)
        replaceMessage(assistantId) { msg ->
          msg.copy(
            text = formatChatOrSearchError(classified, useGrounding),
            isStreaming = false,
            isError = true,
            retryPrompt = prompt
          )
        }
      } finally {
        _uiState.update { it.copy(isSendingChat = false) }
      }
    }
  }

  private fun formatChatOrSearchError(
    classified: GeminiServiceException,
    isSearch: Boolean
  ): String {
    return when (classified.errorKind) {
      GeminiErrorKind.SERVICE_UNAVAILABLE_503 -> if (isSearch) {
        "Live AI Web Search is temporarily busy (HTTP 503). Please tap Retry in a moment."
      } else {
        "Pbrain AI Chat is temporarily busy (HTTP 503). Please tap Retry in a moment."
      }
      GeminiErrorKind.RATE_LIMIT_429 -> if (isSearch) {
        "AI Web Search rate limit reached (HTTP 429). Please wait a few seconds and tap Retry."
      } else {
        "AI Chat rate limit reached (HTTP 429). Please wait a few seconds and tap Retry."
      }
      GeminiErrorKind.NETWORK_OFFLINE -> if (isSearch) {
        "Real-time AI Search is unavailable offline. Please check your internet connection and tap Retry."
      } else {
        "Unable to reach Pbrain AI Chat. Please check your internet connection and tap Retry."
      }
      GeminiErrorKind.TIMEOUT -> if (isSearch) {
        "Live AI Search timed out while fetching sources. Please tap Retry."
      } else {
        "Pbrain AI Chat took too long to respond. Please tap Retry."
      }
      GeminiErrorKind.AUTH_OR_APP_CHECK -> if (isSearch) {
        "Live AI Search could not be verified (HTTP 403 / App Check). Ensure Firebase AI Logic & App Check are provisioned, then tap Retry."
      } else {
        "Pbrain AI Chat could not be verified (HTTP 403 / App Check). Ensure Firebase AI Logic & App Check are provisioned, then tap Retry."
      }
      GeminiErrorKind.NOT_FOUND_404 -> "Selected AI model is temporarily unavailable (HTTP 404). Tap Retry to reconnect with Gemini 3.8 Flash."
      GeminiErrorKind.UNKNOWN -> if (isSearch) {
        "AI Web Search is currently unavailable for this query. Please check your connection or tap Retry."
      } else {
        "Pbrain AI Chat could not complete this request right now. Please tap Retry."
      }
    }
  }

  private fun replaceMessage(id: String, transform: (AiChatMessage) -> AiChatMessage) {
    _uiState.update { state ->
      state.copy(
        chatMessages = state.chatMessages.map { if (it.id == id) transform(it) else it }
      )
    }
  }

  companion object {
    fun factory(context: Context): ViewModelProvider.Factory {
      val appContext = context.applicationContext
      return object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return AiStudioViewModel(
            aiGateway = FirebaseAiGateway(),
            chatHistoryStore = AiChatHistoryStore(appContext)
          ) as T
        }
      }
    }
  }
}
