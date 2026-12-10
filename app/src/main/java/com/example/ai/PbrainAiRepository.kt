package com.example.ai

import android.Manifest
import android.annotation.SuppressLint
import android.util.Log
import androidx.annotation.RequiresPermission
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.LiveSession
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.liveGenerationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "PbrainAiRepository"
private const val AI_CALL_TIMEOUT_MS = 60_000L
private const val LIVE_VOICE_MODEL = "gemini-3.8-live"
private const val TRANSCRIBE_MODEL = "gemini-3.8-flash"
private const val SEARCH_GROUNDING_MODEL = "gemini-3.8-flash"
private const val FALLBACK_FLASH_MODEL = "gemini-3.5-flash-lite"

data class GroundedAiResult(
  val text: String,
  val sources: List<GroundingSource>,
  val searchEntryPointHtml: String? = null,
  val webSearchQueries: List<String> = emptyList()
)

interface AiGateway {
  fun streamChatReply(
    model: AiChatbotModel,
    role: AiTutorRole,
    history: List<AiChatMessage>,
    userPrompt: String
  ): Flow<String>

  suspend fun generateWithSearchGrounding(
    role: AiTutorRole,
    history: List<AiChatMessage>,
    userPrompt: String
  ): GroundedAiResult

  suspend fun transcribeAudio(
    audioBytes: ByteArray,
    mimeType: String = "audio/mp4"
  ): String

  @RequiresPermission(Manifest.permission.RECORD_AUDIO)
  suspend fun startLiveVoiceConversation(role: AiTutorRole): LiveVoiceHandle
}

interface LiveVoiceHandle {
  suspend fun sendTextPrompt(text: String)
  suspend fun stop()
}

class FirebaseAiGateway : AiGateway {

  private val chatModelsCache = mutableMapOf<Pair<String, AiTutorRole>, GenerativeModel>()

  private val searchGroundedModelByRole = mutableMapOf<AiTutorRole, GenerativeModel>()
  private val fallbackSearchModelByRole = mutableMapOf<AiTutorRole, GenerativeModel>()

  private val transcriptionModel by lazy {
    buildTranscriptionModel(TRANSCRIBE_MODEL)
  }

  private val fallbackTranscriptionModel by lazy {
    buildTranscriptionModel(FALLBACK_FLASH_MODEL)
  }

  private fun buildTranscriptionModel(modelName: String): GenerativeModel {
    return Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
      modelName = modelName,
      systemInstruction = content {
        text(
          "You are an accurate speech-to-text transcriber for programming students. " +
            "Transcribe the spoken audio faithfully, preserving code keywords, C/Python/Java/R symbols, and technical terms."
        )
      }
    )
  }

  private fun getChatModel(modelId: String, role: AiTutorRole): GenerativeModel {
    val key = modelId to role
    return chatModelsCache.getOrPut(key) {
      Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
        modelName = modelId,
        systemInstruction = content { text(role.systemInstruction) }
      )
    }
  }

  private fun getSearchModel(role: AiTutorRole, modelName: String = SEARCH_GROUNDING_MODEL): GenerativeModel {
    val cache = if (modelName != SEARCH_GROUNDING_MODEL) fallbackSearchModelByRole else searchGroundedModelByRole
    return cache.getOrPut(role) {
      Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
        modelName = modelName,
        tools = listOf(Tool.googleSearch()),
        systemInstruction = content {
          text(
            "${role.systemInstruction}\n" +
              "You are also a real-time Google Search AI Assistant for ANY topic (world events, science, education, technology, general knowledge, math, and programming). " +
              "Use Google Search grounding to retrieve current, reliable sources, then provide a clear, well-organized summary grounded in those sources. " +
              "Prioritize authoritative and up-to-date information. NEVER fabricate, guess, or invent URLs or website names."
          )
        }
      )
    }
  }

  private fun isModelOrBillingFallbackError(error: Throwable): Boolean {
    if (error is CancellationException) return false
    var current: Throwable? = error
    val messages = StringBuilder()
    var depth = 0
    while (current != null && depth < 6) {
      val msg = current.message
      if (!msg.isNullOrBlank()) {
        messages.append(msg.lowercase()).append(' ')
      }
      current = current.cause
      depth++
    }
    val combined = messages.toString()
    if (combined.isBlank()) return false
    // Do not mask App Check, auth token, or connectivity failures with a model fallback
    if (combined.contains("appcheck") ||
      combined.contains("app check") ||
      combined.contains("unknownhost") ||
      combined.contains("unable to resolve host") ||
      combined.contains("failed to connect") ||
      combined.contains("timed out")
    ) {
      return false
    }
    return combined.contains("404") ||
      combined.contains("not found") ||
      combined.contains("is not supported") ||
      combined.contains("unsupported") ||
      combined.contains("billing") ||
      combined.contains("blaze") ||
      combined.contains("upgrade") ||
      combined.contains("quota") ||
      combined.contains("resource_exhausted") ||
      combined.contains("resource exhausted")
  }

  private fun buildHistoryContent(history: List<AiChatMessage>): List<Content> {
    return history
      .filter { !it.isError && !it.isStreaming && it.text.isNotBlank() && !it.id.startsWith("welcome_") }
      .takeLast(20)
      .map { msg ->
        content(role = if (msg.isUser) "user" else "model") {
          text(msg.text)
        }
      }
  }

  private suspend fun collectChatStream(
    modelId: String,
    role: AiTutorRole,
    history: List<AiChatMessage>,
    userPrompt: String,
    onPartial: suspend (String) -> Unit
  ) {
    val chat = getChatModel(modelId, role).startChat(history = buildHistoryContent(history))
    val accumulated = StringBuilder()
    withTimeout(AI_CALL_TIMEOUT_MS) {
      chat.sendMessageStream(userPrompt).collect { chunk ->
        val chunkText = chunk.text.orEmpty()
        if (chunkText.isNotEmpty()) {
          accumulated.append(chunkText)
          onPartial(accumulated.toString())
        }
      }
    }
    if (accumulated.isBlank()) {
      throw IllegalStateException("Gemini returned an empty response.")
    }
  }

  override fun streamChatReply(
    model: AiChatbotModel,
    role: AiTutorRole,
    history: List<AiChatMessage>,
    userPrompt: String
  ): Flow<String> = flow {
    var emittedAny = false
    var activeModelId = model.modelId
    try {
      executeWithExponentialBackoff(maxAttempts = MAX_AI_RETRY_ATTEMPTS) {
        if (emittedAny) {
          throw IllegalStateException("Interrupted mid-stream")
        }
        try {
          collectChatStream(activeModelId, role, history, userPrompt) { partial ->
            emittedAny = true
            emit(partial)
          }
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          if (!emittedAny && activeModelId != FALLBACK_FLASH_MODEL && isModelOrBillingFallbackError(e)) {
            val nextFallback = if (activeModelId != SEARCH_GROUNDING_MODEL) {
              SEARCH_GROUNDING_MODEL
            } else {
              FALLBACK_FLASH_MODEL
            }
            Log.w(TAG, "Primary model $activeModelId failed (${sanitizeAiErrorMessage(e.message)}); switching to $nextFallback")
            activeModelId = nextFallback
            collectChatStream(nextFallback, role, history, userPrompt) { partial ->
              emittedAny = true
              emit(partial)
            }
          } else {
            throw e
          }
        }
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      throw classifyGeminiError(e)
    }
  }

  override suspend fun generateWithSearchGrounding(
    role: AiTutorRole,
    history: List<AiChatMessage>,
    userPrompt: String
  ): GroundedAiResult {
    val historyContent = buildHistoryContent(history)
    val response = try {
      executeWithExponentialBackoff(maxAttempts = MAX_AI_RETRY_ATTEMPTS) {
        try {
          val chat = getSearchModel(role, SEARCH_GROUNDING_MODEL).startChat(history = historyContent)
          withTimeout(AI_CALL_TIMEOUT_MS) {
            chat.sendMessage(userPrompt)
          }
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          if (isModelOrBillingFallbackError(e)) {
            Log.w(TAG, "Search model $SEARCH_GROUNDING_MODEL failed (${sanitizeAiErrorMessage(e.message)}); falling back to $FALLBACK_FLASH_MODEL")
            val fallbackChat = getSearchModel(role, FALLBACK_FLASH_MODEL).startChat(history = historyContent)
            withTimeout(AI_CALL_TIMEOUT_MS) {
              fallbackChat.sendMessage(userPrompt)
            }
          } else {
            throw e
          }
        }
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      throw classifyGeminiError(e)
    }
    val text = response.text?.takeIf { it.isNotBlank() }
      ?: throw GeminiServiceException(
        errorKind = GeminiErrorKind.SERVICE_UNAVAILABLE_503,
        userFriendlyMessage = "Search-grounded response was empty. Please tap Retry.",
        httpStatusCode = 503
      )

    val groundingMetadata = response.candidates.firstOrNull()?.groundingMetadata
    val renderedContent = groundingMetadata?.searchEntryPoint?.renderedContent
    val webSearchQueries = groundingMetadata?.webSearchQueries
      .orEmpty()
      .map { it.trim() }
      .filter { it.isNotBlank() }
      .distinct()

    val snippetsByChunkIndex = mutableMapOf<Int, MutableList<String>>()
    groundingMetadata?.groundingSupports.orEmpty().forEach { support ->
      val segmentText = support.segment?.text?.trim().orEmpty()
      if (segmentText.isNotBlank()) {
        support.groundingChunkIndices.forEach { chunkIndex ->
          snippetsByChunkIndex.getOrPut(chunkIndex) { mutableListOf() }.add(segmentText)
        }
      }
    }

    val sources = groundingMetadata?.groundingChunks.orEmpty().mapIndexedNotNull { index, chunk ->
      val web = chunk.web ?: return@mapIndexedNotNull null
      val uri = web.uri?.trim().orEmpty()
      val isRealHttpUrl = uri.startsWith("https://", ignoreCase = true) ||
        uri.startsWith("http://", ignoreCase = true)
      if (!isRealHttpUrl) return@mapIndexedNotNull null

      val parsedHost = runCatching { java.net.URI(uri).host.orEmpty() }
        .getOrDefault("")
        .removePrefix("www.")
      val domain = web.domain?.trim()?.takeIf { it.isNotBlank() } ?: parsedHost
      val title = web.title?.trim()?.takeIf { it.isNotBlank() } ?: domain.ifBlank { uri }
      val snippet = snippetsByChunkIndex[index]
        .orEmpty()
        .distinct()
        .joinToString(" ")
        .trim()
        .let { combined ->
          if (combined.length > 220) combined.take(217).trimEnd() + "..." else combined
        }

      GroundingSource(
        title = title,
        uri = uri,
        domain = domain,
        snippet = snippet
      )
    }.distinctBy { it.uri }

    return GroundedAiResult(
      text = text,
      sources = sources,
      searchEntryPointHtml = renderedContent,
      webSearchQueries = webSearchQueries
    )
  }

  override suspend fun transcribeAudio(
    audioBytes: ByteArray,
    mimeType: String
  ): String {
    val prompt = content {
      inlineData(audioBytes, mimeType)
      text("Transcribe everything spoken in this audio recording accurately.")
    }
    val response = try {
      executeWithExponentialBackoff(maxAttempts = MAX_AI_RETRY_ATTEMPTS) {
        try {
          withTimeout(AI_CALL_TIMEOUT_MS) {
            transcriptionModel.generateContent(prompt)
          }
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          if (isModelOrBillingFallbackError(e)) {
            Log.w(TAG, "Transcribe model $TRANSCRIBE_MODEL failed (${sanitizeAiErrorMessage(e.message)}); falling back to $FALLBACK_FLASH_MODEL")
            withTimeout(AI_CALL_TIMEOUT_MS) {
              fallbackTranscriptionModel.generateContent(prompt)
            }
          } else {
            throw e
          }
        }
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      throw classifyGeminiError(e)
    }
    return response.text?.trim()?.takeIf { it.isNotBlank() }
      ?: throw GeminiServiceException(
        errorKind = GeminiErrorKind.SERVICE_UNAVAILABLE_503,
        userFriendlyMessage = "No speech was transcribed from the recording. Please try speaking again.",
        httpStatusCode = 503
      )
  }

  @OptIn(PublicPreviewAPI::class)
  @SuppressLint("MissingPermission")
  @RequiresPermission(Manifest.permission.RECORD_AUDIO)
  override suspend fun startLiveVoiceConversation(role: AiTutorRole): LiveVoiceHandle {
    val liveModel = Firebase.ai(backend = GenerativeBackend.googleAI()).liveModel(
      modelName = LIVE_VOICE_MODEL,
      generationConfig = liveGenerationConfig {
        responseModality = ResponseModality.AUDIO
        speechConfig = SpeechConfig(voice = Voice("PUCK"))
      },
      systemInstruction = content {
        text("${role.systemInstruction} Keep spoken replies concise, conversational, and encouraging.")
      }
    )

    val session: LiveSession = try {
      executeWithExponentialBackoff(maxAttempts = MAX_AI_RETRY_ATTEMPTS) {
        withTimeout(AI_CALL_TIMEOUT_MS) {
          liveModel.connect()
        }
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      throw classifyGeminiError(e)
    }

    try {
      session.startAudioConversation()
    } catch (e: CancellationException) {
      try {
        session.close()
      } catch (_: Exception) {
      }
      throw e
    } catch (e: Exception) {
      Log.e(TAG, "Failed to start audio conversation", e)
      try {
        session.close()
      } catch (_: Exception) {
      }
      throw classifyGeminiError(e)
    }

    return object : LiveVoiceHandle {
      override suspend fun sendTextPrompt(text: String) {
        try {
          session.send(text)
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          throw classifyGeminiError(e)
        }
      }

      override suspend fun stop() {
        try {
          session.stopAudioConversation()
        } catch (e: Exception) {
          Log.w(TAG, "Error stopping audio conversation", e)
        }
        try {
          session.close()
        } catch (e: Exception) {
          Log.w(TAG, "Error closing live session", e)
        }
      }
    }
  }
}
