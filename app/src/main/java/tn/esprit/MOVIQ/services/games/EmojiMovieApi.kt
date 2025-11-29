package tn.esprit.MOVIQ.services.games

import tn.esprit.MOVIQ.utils.KtorConfig.client
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import com.google.gson.Gson

object EmojiMovieApi {

    private val gson = Gson()

    // ---------------------------------------------------------
    // 🔥 GENERATE QUESTIONS
    // ---------------------------------------------------------
    suspend fun generateQuestions(
        rounds: Int,
        difficulty: String,
        category: String
    ): List<EmojiPuzzleDto> {

        println("\n==============================")
        println("➡️ API CALL: /emoji-game/generate")
        println("➡️ Sending: rounds=$rounds, diff=$difficulty, cat=$category")
        println("==============================\n")

        val response: HttpResponse = client.post("/emoji-game/generate") {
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

        // 🔥 Handle possible backend format:
        // A) `[ { "emojis": "...", "answer": "..."} ]`
        // B) `{ "questions": [ ... ] }`
        return try {

            // Try direct list first (solo mode format)
            val direct = gson.fromJson(json, Array<EmojiPuzzleDto>::class.java)?.toList()

            if (direct != null && direct.isNotEmpty()) {
                println("✅ Parsed ${direct.size} questions (ARRAY MODE).")
                return direct
            }

            // Try object wrapper
            val wrapper = gson.fromJson(json, EmojiQuestionWrapper::class.java)

            if (wrapper?.questions != null && wrapper.questions!!.isNotEmpty()) {
                println("✅ Parsed ${wrapper.questions!!.size} questions (WRAPPED MODE).")
                return wrapper.questions!!
            }

            println("⚠️ Backend returned NO questions.")
            emptyList()

        } catch (e: Exception) {
            println("❌ JSON PARSE ERROR: ${e.message}")
            e.printStackTrace()
            emptyList()
        }
    }

    // ---------------------------------------------------------
    // 🔥 VALIDATE ANSWER
    // ---------------------------------------------------------
    suspend fun validateAnswer(
        userAnswer: String,
        correctAnswer: String
    ): ValidationResponseDto {

        println("\n==============================")
        println("➡️ API CALL: /emoji-game/validate")
        println("➡️ Sending: userAnswer=$userAnswer, correctAnswer=$correctAnswer")
        println("==============================")

        val response: HttpResponse = client.post("/emoji-game/validate") {
            contentType(ContentType.Application.Json)
            setBody(
                mapOf(
                    "userAnswer" to userAnswer,
                    "correctAnswer" to correctAnswer
                )
            )
        }

        val json = response.bodyAsText()
        println("⬅️ VALIDATION RESPONSE RAW: $json")

        return try {
            gson.fromJson(json, ValidationResponseDto::class.java)
        } catch (e: Exception) {
            println("❌ ERROR PARSING VALIDATION JSON: ${e.message}")
            ValidationResponseDto(correct = false, similarity = 0.0)
        }
    }
}

// Wrapper for backend responses like:
// { "questions": [ ... ] }
data class EmojiQuestionWrapper(
    val questions: List<EmojiPuzzleDto>?
)

// DTOs
data class EmojiPuzzleDto(
    val emojis: String,
    val answer: String
)

data class ValidationResponseDto(
    val correct: Boolean,
    val similarity: Double
)
