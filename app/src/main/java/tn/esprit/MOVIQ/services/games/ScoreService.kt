package tn.esprit.MOVIQ.services.games

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import tn.esprit.MOVIQ.Models.games.ScoreSubmission
import tn.esprit.MOVIQ.Models.games.ScoreRequest
import tn.esprit.MOVIQ.Models.games.LeaderboardEntry
import tn.esprit.MOVIQ.Models.games.UserStats
import tn.esprit.MOVIQ.Models.games.UserRankResponse
import tn.esprit.MOVIQ.utils.KtorConfig.BASE_URL

class ScoreService {

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                ignoreUnknownKeys = true
                isLenient = true
                coerceInputValues = true
            })
        }
    }

    private val baseUrl = BASE_URL

    // Emoji movie scoring with ScoreSubmission model
    suspend fun submitEmojiScore(score: ScoreSubmission): Boolean {
        return try {
            println("🚀 Submitting emoji score to: $baseUrl/scores")
            val response = client.post("$baseUrl/scores") {
                contentType(ContentType.Application.Json)
                setBody(score)
            }

            println("📤 STATUS = ${response.status}")
            println("📤 BODY   = ${response.bodyAsText()}")

            response.status.value in 200..299
        } catch (e: Exception) {
            e.printStackTrace()
            println("🔥 ERROR submitting emoji score: ${e.message}")
            false
        }
    }

    // Legacy method for simple score submission (other games)
    suspend fun submitScore(score: ScoreRequest): Boolean {
        return try {
            // Convert ScoreRequest to ScoreSubmission format
            val submission = ScoreSubmission(
                userId = score.userId,
                username = "Player", // TODO: Get from auth
                gameMode = "solo-quiz", // or other game mode
                totalScore = score.score,
                difficulty = score.difficulty,
                baseScore = score.score,
                difficultyMultiplier = 1.0,
                timeBonus = 0,
                timeTaken = score.timeSpentSeconds.toDouble(),
                correctAnswers = score.correctCount,
                totalQuestions = score.totalQuestions
            )

            val response = client.post("$baseUrl/scores") {
                contentType(ContentType.Application.Json)
                setBody(submission)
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

    suspend fun getLeaderboard(gameMode: String = "emoji-movie"): List<LeaderboardEntry> {
        return try {
            val response = client.get("$baseUrl/scores/leaderboard?gameMode=$gameMode")
            
            if (response.status.value in 200..299) {
                val jsonString = response.bodyAsText()
                println("📊 Leaderboard RAW JSON: $jsonString")
                val json = Json { ignoreUnknownKeys = true; isLenient = true }
                json.decodeFromString<List<LeaderboardEntry>>(jsonString)
            } else {
                println("❌ Failed to fetch leaderboard: ${response.status}")
                emptyList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            println("🔥 ERROR fetching leaderboard: ${e.message}")
            emptyList()
        }
    }

    suspend fun getUserStats(userId: String): UserStats? {
        return try {
            val response = client.get("$baseUrl/scores/stats/$userId")
            
            if (response.status.value in 200..299) {
                val jsonString = response.bodyAsText()
                println("📊 UserStats RAW JSON: $jsonString")
                val json = Json { ignoreUnknownKeys = true; isLenient = true }
                json.decodeFromString<UserStats>(jsonString)
            } else {
                println("❌ Failed to fetch user stats: ${response.status}")
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            println("🔥 ERROR fetching user stats: ${e.message}")
            null
        }
    }

    suspend fun getUserRank(userId: String, gameMode: String = "emoji-movie"): Int? {
        return try {
            val response = client.get("$baseUrl/scores/rank/$userId?gameMode=$gameMode")
            
            if (response.status.value in 200..299) {
                val rankResponse = response.body<UserRankResponse>()
                rankResponse.rank
            } else {
                println("❌ Failed to fetch user rank: ${response.status}")
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            println("🔥 ERROR fetching user rank: ${e.message}")
            null
        }
    }
}
