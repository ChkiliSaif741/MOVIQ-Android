package tn.esprit.MOVIQ.Models

import com.google.gson.annotations.SerializedName

data class CineTalkCharacter(
    val id: String,
    val name: String,
    val movie: String,
    val avatarUrl: String,
    val greeting: String,
    val role: String? = null,        // "Actor" or "Director"
    val character: String? = null,   // Character name (for actors)
    val movieTitle: String? = null,  // Movie context
    val gender: Int? = null          // 0 = not specified, 1 = female, 2 = male (TMDB format)
)

data class CineTalkMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

data class ChatRequest(
    @SerializedName("characterId") val characterId: String,
    @SerializedName("message") val message: String,
    @SerializedName("history") val history: List<ChatHistoryItem>
)

data class ChatHistoryItem(
    @SerializedName("role") val role: String,
    @SerializedName("content") val content: String
)

data class ChatResponse(
    @SerializedName("response") val response: String
)
