package tn.esprit.MOVIQ.services.games

import com.google.gson.Gson
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import tn.esprit.MOVIQ.utils.KtorConfig

data class ReplaySceneQuestion(
    val description: String,
    val correctAnswer: String,
    val options: List<String>,
    val year: Int
)

data class ReplaySceneValidateResponse(
    val correct: Boolean,
    val similarity: Double
)

object ReplaySceneApi {
    private val gson = Gson()
    private val client = KtorConfig.client

    suspend fun generateQuestions(
        rounds: Int = 5,
        difficulty: String = "medium",
        category: String = "general"
    ): List<ReplaySceneQuestion> {
        val response: HttpResponse = client.post("/games/movie-scene/generate") {
            contentType(ContentType.Application.Json)
            setBody(mapOf(
                "rounds" to rounds,
                "difficulty" to difficulty,
                "category" to category
            ))
        }
        val json = response.bodyAsText()
        return gson.fromJson(json, Array<ReplaySceneQuestion>::class.java).toList()
    }

    suspend fun validateAnswer(userAnswer: String, correctAnswer: String): ReplaySceneValidateResponse {
        val response: HttpResponse = client.post("/games/movie-scene/validate") {
            contentType(ContentType.Application.Json)
            setBody(mapOf(
                "userAnswer" to userAnswer,
                "correctAnswer" to correctAnswer
            ))
        }
        val json = response.bodyAsText()
        return gson.fromJson(json, ReplaySceneValidateResponse::class.java)
    }
}
