package tn.esprit.MOVIQ.services

import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import tn.esprit.MOVIQ.Models.AiCharacter
import tn.esprit.MOVIQ.Models.AiCharacterChatListItem
import tn.esprit.MOVIQ.Models.AiCharacterChatWithHistory
import tn.esprit.MOVIQ.Models.CreateAiCharacterRequest
import tn.esprit.MOVIQ.utils.KtorConfig

class AiCharacterService {
    private val client = KtorConfig.client
    private val baseUrl = KtorConfig.BASE_URL

    suspend fun getUserChats(): List<AiCharacterChatListItem> {
        return client.get("$baseUrl/characters/chats").body()
    }

    suspend fun getChatWithCharacter(characterId: String, limit: Int = 50): AiCharacterChatWithHistory {
        val token = KtorConfig.tokenManager?.getAccessToken()
        return client.get("$baseUrl/characters/$characterId/chat") {
            parameter("limit", limit)
            if (token != null) {
                header(HttpHeaders.Authorization, "Bearer $token")
            }
        }.body()
    }

    suspend fun createCharacter(request: CreateAiCharacterRequest): AiCharacter {
        return client.post("$baseUrl/characters") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    companion object {
        val shared = AiCharacterService()
    }
}
