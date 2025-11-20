package tn.esprit.MOVIQ.services

import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import tn.esprit.MOVIQ.utils.KtorConfig

data class SceneQuoteResult(
    val videoUrl: String,
    val timestamp: String,
    val title: String,
    val thumbnailUrl: String?
)

class QuoteDetectorService {
    private val client = KtorConfig.client
    private val baseUrl = KtorConfig.BASE_URL

    suspend fun searchQuotes(query: String): List<SceneQuoteResult> {
        return client.post("$baseUrl/community-scraping/quotes/scene") {
            contentType(ContentType.Application.Json)
            setBody(mapOf("data" to query))
        }.body()
    }

    companion object {
        val shared = QuoteDetectorService()
    }
}
