package tn.esprit.MOVIQ.services

import io.ktor.client.call.body
import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import tn.esprit.MOVIQ.utils.KtorConfig
import java.io.ByteArrayOutputStream
import java.io.File

data class SceneQuoteResult(
    val videoUrl: String,
    val timestamp: String,
    val title: String,
    val thumbnailUrl: String?,
    val confidence: Double,
    val reasoning: String? = null,
    val isWinner: Boolean = false
)

private data class QuoteSearchItemResponse(
    val videoUrl: String,
    val timestamp: String,
    val title: String,
    val thumbnailUrl: String?,
    val confidence: Double,
    val reasoning: String? = null
)

private data class QuoteSearchResponse(
    val winner: QuoteSearchItemResponse?,
    val others: List<QuoteSearchItemResponse>?
)

class QuoteDetectorService {
    private val client = KtorConfig.client
    private val baseUrl = KtorConfig.BASE_URL

    suspend fun searchQuotes(query: String): List<SceneQuoteResult> {
        val response: QuoteSearchResponse = client.post("$baseUrl/community-scraping/quotes/scene") {
            contentType(ContentType.Application.Json)
            setBody(mapOf("input" to query))
        }.body()

        val results = mutableListOf<SceneQuoteResult>()

        response.winner?.let { winnerItem ->
            results += SceneQuoteResult(
                videoUrl = winnerItem.videoUrl,
                timestamp = winnerItem.timestamp,
                title = winnerItem.title,
                thumbnailUrl = winnerItem.thumbnailUrl,
                confidence = winnerItem.confidence,
                reasoning = winnerItem.reasoning,
                isWinner = true
            )
        }

        response.others.orEmpty().forEach { item ->
            results += SceneQuoteResult(
                videoUrl = item.videoUrl,
                timestamp = item.timestamp,
                title = item.title,
                thumbnailUrl = item.thumbnailUrl,
                confidence = item.confidence,
                reasoning = item.reasoning,
                isWinner = false
            )
        }

        return results
    }

    suspend fun searchQuotesByAudio(audioFile: File): List<SceneQuoteResult> {
        val boundary = "Boundary-${'$'}{System.currentTimeMillis()}"
        val lineBreak = "\r\n"
        val fileName = audioFile.name
        val fileBytes = audioFile.readBytes()

        val byteStream = ByteArrayOutputStream().apply {
            write("--$boundary$lineBreak".toByteArray())
            write("Content-Disposition: form-data; name=\"input\"; filename=\"$fileName\"$lineBreak".toByteArray())
            write("Content-Type: audio/m4a$lineBreak$lineBreak".toByteArray())
            write(fileBytes)
            write(lineBreak.toByteArray())
            write("--$boundary--$lineBreak".toByteArray())
        }

        val requestBody = byteStream.toByteArray()

        val response: QuoteSearchResponse = client.post("$baseUrl/community-scraping/quotes/scene") {
            headers {
                // override default JSON content-type
                remove(HttpHeaders.ContentType)
                append(HttpHeaders.ContentType, "multipart/form-data; boundary=$boundary")
            }
            setBody(requestBody)
        }.body()

        val results = mutableListOf<SceneQuoteResult>()

        response.winner?.let { winnerItem ->
            results += SceneQuoteResult(
                videoUrl = winnerItem.videoUrl,
                timestamp = winnerItem.timestamp,
                title = winnerItem.title,
                thumbnailUrl = winnerItem.thumbnailUrl,
                confidence = winnerItem.confidence,
                reasoning = winnerItem.reasoning,
                isWinner = true
            )
        }

        response.others.orEmpty().forEach { item ->
            results += SceneQuoteResult(
                videoUrl = item.videoUrl,
                timestamp = item.timestamp,
                title = item.title,
                thumbnailUrl = item.thumbnailUrl,
                confidence = item.confidence,
                reasoning = item.reasoning,
                isWinner = false
            )
        }

        return results
    }

    companion object {
        val shared = QuoteDetectorService()
    }
}
