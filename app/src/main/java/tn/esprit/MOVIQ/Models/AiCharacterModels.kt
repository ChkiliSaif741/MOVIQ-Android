package tn.esprit.MOVIQ.Models

import com.google.gson.annotations.SerializedName
import tn.esprit.MOVIQ.utils.KtorConfig

data class AiCharacter(
    @SerializedName("_id")
    val id: String,
    val name: String,
    @SerializedName("source_media")
    val sourceMedia: String,
    @SerializedName("tmdb_id")
    val tmdbId: Int?,
    @SerializedName("avatar_url")
    val avatarUrl: String?,
    @SerializedName("avatar_source_url")
    val avatarSourceUrl: String?,
    @SerializedName("tvdb_character_id")
    val tvdbCharacterId: Int?,
    @SerializedName("media_type")
    val mediaType: String?
) {
    val fullAvatarUrl: String?
        get() {
            val url = avatarUrl
            return if (url != null && url.startsWith("/")) {
                "${KtorConfig.BASE_URL}$url"
            } else {
                url ?: avatarSourceUrl
            }
        }
}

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
    val tmdbId: Int,
    @SerializedName("tvdb_character_id")
    val tvdbCharacterId: Int?,
    @SerializedName("avatar_source_url")
    val avatarSourceUrl: String?,
    @SerializedName("media_type")
    val mediaType: String?
)

