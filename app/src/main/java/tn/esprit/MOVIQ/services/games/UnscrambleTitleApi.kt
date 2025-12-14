package tn.esprit.MOVIQ.services.games

import com.google.gson.Gson
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import tn.esprit.MOVIQ.utils.KtorConfig

data class UnscrambleQuestion(
    val scrambledTitle: String,
    val availableLetters: List<String>, // Array of letters for tiles
    val correctTitle: String,
    val hint: String,
    val year: Int
)

data class UnscrambleValidateResponse(
    val correct: Boolean,
    val correctAnswer: String
)

object UnscrambleTitleApi {
    private val gson = Gson()
    private val client = KtorConfig.client

    suspend fun generateQuestions(
        rounds: Int = 5,
        difficulty: String = "medium",
        category: String = "general"
    ): List<UnscrambleQuestion> {
        val response: HttpResponse = client.post("/games/unscramble-title/generate") {
            contentType(ContentType.Application.Json)
            setBody(mapOf(
                "rounds" to rounds,
                "difficulty" to difficulty,
                "category" to category
            ))
        }
        val json = response.bodyAsText()
        return gson.fromJson(json, Array<UnscrambleQuestion>::class.java).toList()
    }

    suspend fun validateAnswer(userAnswer: String, correctAnswer: String): UnscrambleValidateResponse {
        val response: HttpResponse = client.post("/games/unscramble-title/validate") {
            contentType(ContentType.Application.Json)
            setBody(mapOf(
                "userAnswer" to userAnswer,
                "correctAnswer" to correctAnswer
            ))
        }
        val json = response.bodyAsText()
        return gson.fromJson(json, UnscrambleValidateResponse::class.java)
    }
}
