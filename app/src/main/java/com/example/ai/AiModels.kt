package com.example.ai

import com.squareup.moshi.JsonClass

enum class AiStudioTab(val label: String) {
  CHAT_AND_SEARCH("AI Chat & Search"),
  LEARNING_3D("3D Learning Lab"),
  VOICE_LIVE("Live Voice"),
  TRANSCRIBE("Transcribe")
}

enum class AiChatbotModel(
  val modelId: String,
  val displayName: String,
  val speedTag: String,
  val description: String
) {
  HYDROGEN(
    modelId = "gemini-3.8-flash",
    displayName = "Gemini 3.8 Flash",
    speedTag = "General & Search",
    description = "Multilingual all-topic assistant, coding tutor, and live web search."
  ),
  CARBON(
    modelId = "gemini-3.8-flash",
    displayName = "Gemini 3.8 Deep",
    speedTag = "Deep Reasoning",
    description = "Deep science, mathematics, system architecture, and proofs."
  ),
  ARGON(
    modelId = "gemini-4-argon",
    displayName = "Gemini 4 Argon",
    speedTag = "Complex Tasks",
    description = "Hard debugging, advanced STEM, and multi-step reasoning."
  ),
  FLASH_LITE(
    modelId = "gemini-3.5-flash-lite",
    displayName = "Gemini 3.5 Flash-Lite",
    speedTag = "Ultra-Fast",
    description = "Instant Q&A, definitions, and quick concept summaries."
  )
}

private const val MULTILINGUAL_CONTEXT_DIRECTIVE =
  "Understand and respond naturally in whichever language the user writes in " +
    "(including English, Kannada / ಕನ್ನಡ, Hindi / हिन्दी, and other languages). " +
    "Remember earlier messages in the conversation to handle follow-up questions accurately."

enum class AiTutorRole(
  val label: String,
  val systemInstruction: String
) {
  GENERAL_ASSISTANT(
    label = "All Topics & Languages",
    systemInstruction = "You are Pbrain AI, a friendly, accurate, and comprehensive conversational assistant. " +
      "Answer questions on ANY topic — education, science, technology, general knowledge, mathematics, and programming. " +
      MULTILINGUAL_CONTEXT_DIRECTIVE + " " +
      "Provide clear, detailed, well-structured answers. When helping with programming, generate clean runnable code, explain logic step-by-step, and debug issues thoroughly."
  ),
  C_SYSTEMS_TUTOR(
    label = "C & Systems Tutor",
    systemInstruction = "You are Pbrain's expert C & Systems Programming tutor. Explain pointers, memory allocation, structs, and compiler errors clearly with beginner-friendly analogies, clean C examples, and concise step-by-step guidance. $MULTILINGUAL_CONTEXT_DIRECTIVE"
  ),
  DSA_COACH(
    label = "DSA & Logic Coach",
    systemInstruction = "You are Pbrain's Algorithms and Data Structures coach. Guide students through time/space complexity, edge cases, and optimal problem-solving strategies without skipping logical steps. $MULTILINGUAL_CONTEXT_DIRECTIVE"
  ),
  DEBUG_REVIEWER(
    label = "Debug & Code Reviewer",
    systemInstruction = "You are Pbrain's senior code reviewer. Identify bugs, off-by-one errors, memory leaks, and undefined behavior, then show the exact corrected code and explain why. $MULTILINGUAL_CONTEXT_DIRECTIVE"
  ),
  INTERVIEW_MENTOR(
    label = "Campus Interview Mentor",
    systemInstruction = "You are Pbrain's technical interview mentor. Prepare students for campus placements with crisp conceptual answers, trade-offs, and practical follow-up questions. $MULTILINGUAL_CONTEXT_DIRECTIVE"
  )
}

@JsonClass(generateAdapter = true)
data class GroundingSource(
  val title: String,
  val uri: String,
  val domain: String = "",
  val snippet: String = ""
)

@JsonClass(generateAdapter = true)
data class AiChatMessage(
  val id: String,
  val isUser: Boolean,
  val text: String,
  val modelName: String = "",
  val usedSearchGrounding: Boolean = false,
  val sources: List<GroundingSource> = emptyList(),
  val webSearchQueries: List<String> = emptyList(),
  val searchEntryPointHtml: String? = null,
  val isStreaming: Boolean = false,
  val isError: Boolean = false,
  val retryPrompt: String? = null
)

@JsonClass(generateAdapter = true)
data class AiChatSession(
  val id: String,
  val title: String,
  val updatedAtMillis: Long,
  val role: AiTutorRole = AiTutorRole.GENERAL_ASSISTANT,
  val model: AiChatbotModel = AiChatbotModel.HYDROGEN,
  val searchGroundingEnabled: Boolean = false,
  val messages: List<AiChatMessage>
)

enum class VoiceSessionStatus {
  IDLE,
  CONNECTING,
  ACTIVE,
  ERROR
}

enum class TranscriptionStatus {
  IDLE,
  RECORDING,
  TRANSCRIBING,
  SUCCESS,
  ERROR
}
