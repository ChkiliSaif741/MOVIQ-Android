package tn.esprit.MOVIQ.Models

import com.google.gson.annotations.SerializedName

data class AiCharacter(
    @SerializedName("_id")
    val id: String,
    val name: String,
    @SerializedName("source_media")
    val sourceMedia: String,
    @SerializedName("tmdb_id")
    val tmdbId: Int
)

data class AiCharacterChatListItem(
    val chatId: String,
    val character: AiCharacter,
    val lastMessage: String?,
    val lastMessageRole: String?,
    val lastMessageAt: String?
)

data class AiCharacterChatMessage(
    @SerializedName("_id")
    val id: String,
    val role: String,
    val content: String,
    val createdAt: String
)

data class AiCharacterChatWithHistory(
    val chatId: String,
    val character: AiCharacter,
    val messages: List<AiCharacterChatMessage>
)

data class CreateAiCharacterRequest(
    val name: String,
    @SerializedName("source_media")
    val sourceMedia: String,
    @SerializedName("tmdb_id")
    val tmdbId: Int
)
