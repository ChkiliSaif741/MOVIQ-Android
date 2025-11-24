package tn.esprit.MOVIQ.services

import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.Serializable
import tn.esprit.MOVIQ.utils.KtorConfig

@Serializable
data class ModerationRequest(
    val input: String
)

@Serializable
data class ModerationResponse(
    val result: String
)

class ModerationService {
    companion object {
        val shared = ModerationService()
    }

    suspend fun checkContent(text: String): Boolean {
        return try {
            val response = KtorConfig.client.post("${KtorConfig.BASE_URL}/moderation/check") {
                contentType(ContentType.Application.Json)
                setBody(ModerationRequest(input = text))
            }.body<ModerationResponse>()
            
            response.result == "safe"
        } catch (e: Exception) {
            println("❌ Moderation check failed: ${e.message}")
            // Default to safe if moderation service fails
            true
        }
    }
}
