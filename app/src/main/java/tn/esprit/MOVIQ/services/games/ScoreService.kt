package tn.esprit.MOVIQ.services.games

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import tn.esprit.MOVIQ.Models.games.ScoreRequest
import tn.esprit.MOVIQ.utils.KtorConfig.BASE_URL

class ScoreService {

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                ignoreUnknownKeys = true
            })
        }
    }

    private val baseUrl = BASE_URL

    suspend fun submitScore(score: ScoreRequest): Boolean {
        return try {
            val response = client.post("$baseUrl/scores") {
                contentType(ContentType.Application.Json)
                setBody(score)
            }

            println("📤 STATUS = ${response.status}")
            println("📤 BODY   = ${response.bodyAsText()}")

            response.status.value in 200..299
        } catch (e: Exception) {
            e.printStackTrace()
            println("🔥 ERROR submitting score: ${e.message}")
            false
        }
    }
}
