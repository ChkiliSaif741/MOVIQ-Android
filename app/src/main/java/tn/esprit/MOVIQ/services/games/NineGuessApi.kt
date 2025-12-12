package tn.esprit.MOVIQ.services.games

import tn.esprit.MOVIQ.utils.KtorConfig.client
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import com.google.gson.Gson

data class NineGuessQuestion(
    val question: String,
    val category: String,
    val correctAnswers: List<String>,
    val bombAnswers: List<String>,
    val allAnswers: List<String>
)

object NineGuessApi {
    private val gson = Gson()

    suspend fun generateQuestions(
        rounds: Int,
        difficulty: String = "medium",
        category: String = "general"
    ): List<NineGuessQuestion> {
        println("\n==============================")
        println("➡️ API CALL: /games/nine-guess/generate")
        println("➡️ Sending: rounds=$rounds, diff=$difficulty, cat=$category")
        println("==============================\n")

        val response: HttpResponse = client.post("/games/nine-guess/generate") {
            contentType(ContentType.Application.Json)
            setBody(
                mapOf(
                    "rounds" to rounds,
                    "difficulty" to difficulty,
                    "category" to category
                )
            )
        }

        val json = response.bodyAsText()
        println("⬅️ RAW RESPONSE FROM BACKEND:\n$json\n")

        return try {
            val questions = gson.fromJson(json, Array<NineGuessQuestion>::class.java)?.toList()

            if (questions != null && questions.isNotEmpty()) {
                println("✅ Parsed ${questions.size} Nine Guess questions.")
                return questions
            }

            println("⚠️ Backend returned NO questions.")
            emptyList()
        } catch (e: Exception) {
            println("❌ JSON PARSE ERROR: ${e.message}")
            e.printStackTrace()
            emptyList()
        }
    }
}
