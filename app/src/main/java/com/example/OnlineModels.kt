package com.example

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class OnlinePlayer(
    val id: String,
    val name: String,
    val role: String = "", // "INSIDE", "OUTSIDE"
    val isHost: Boolean = false,
    val isReady: Boolean = false,
    val voteTargetId: String? = null,
    val hasVoted: Boolean = false,
    val finalGuess: String? = null,
    val targetIdPhase1: String? = null,
    val targetIdPhase2: String? = null
)

@JsonClass(generateAdapter = true)
data class TextMessage(
    val senderId: String,
    val senderName: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class VoiceSnippet(
    val senderId: String,
    val senderName: String,
    val audioBase64: String, // Compressed AMR voice encoded in base64
    val timestamp: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class OnlineTurn(
    val phase: Int, // 1 or 2
    val askerId: String,
    val targetId: String,
    val textMessages: List<TextMessage> = emptyList(),
    val voiceSnippets: List<VoiceSnippet> = emptyList(),
    val isCompleted: Boolean = false
)

@JsonClass(generateAdapter = true)
data class OnlineRoomState(
    val roomCode: String,
    val hostId: String,
    val status: String, // "LOBBY", "SELECTING_TARGETS_P1", "TURNS_P1", "SELECTING_TARGETS_P2", "TURNS_P2", "VOTING", "FINISHED"
    val communicationMode: String, // "TEXT", "VOICE", "FREE"
    val selectedCategoryId: String,
    val isAIGenerated: Boolean = false,
    val secretWord: String = "",
    val relatedWords: List<String> = emptyList(),
    val players: List<OnlinePlayer> = emptyList(),
    val currentTurnIndex: Int = 0,
    val turnsList: List<OnlineTurn> = emptyList(),
    val winnerSide: String = "" // "INSIDERS" or "OUTSIDER"
)
