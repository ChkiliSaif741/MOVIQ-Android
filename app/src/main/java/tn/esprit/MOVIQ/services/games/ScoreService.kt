package tn.esprit.MOVIQ.services.games

import io.ktor.client.call.body
import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.client.request.get
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import tn.esprit.MOVIQ.Models.games.CreateScoreDto
import tn.esprit.MOVIQ.Models.games.ScoreResponse
import tn.esprit.MOVIQ.utils.KtorConfig

class ScoreService {
    private val client = KtorConfig.client
    private val baseUrl = KtorConfig.BASE_URL + "/scores"

    suspend fun submitScore(accessToken: String, dto: CreateScoreDto): ScoreResponse? {
        return try {
            client.post(baseUrl) {
                headers {
                    append(HttpHeaders.Authorization, "Bearer $accessToken")
                }
                contentType(ContentType.Application.Json)
                setBody(dto)
            }.body()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun submitEmojiScore(submission: tn.esprit.MOVIQ.Models.games.ScoreSubmission): ScoreResponse? {
        // Mapping ScoreSubmission to CreateScoreDto for backend consistency
        val dto = CreateScoreDto(
            userId = submission.userId,
            username = submission.username,
            gameMode = submission.gameMode,
            totalScore = submission.totalScore,
            difficulty = submission.difficulty,
            baseScore = submission.baseScore,
            difficultyMultiplier = submission.difficultyMultiplier,
            timeBonus = submission.timeBonus,
            timeTaken = submission.timeTaken.toInt(),
            correctAnswers = submission.correctAnswers,
            totalQuestions = submission.totalQuestions
        )
        
        return try {
            client.post(baseUrl) {
                contentType(ContentType.Application.Json)
                setBody(dto)
            }.body()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun getLeaderboard(gameMode: String): List<tn.esprit.MOVIQ.Models.games.LeaderboardEntry> {
        return try {
             client.get("$baseUrl/leaderboard") {
                 url {
                     parameters.append("gameMode", gameMode)
                 }
             }.body()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getUserStats(userId: String): tn.esprit.MOVIQ.Models.games.UserStats? {
        return try {
            client.get("$baseUrl/stats?userId=$userId").body()
        } catch (e: Exception) {
            e.printStackTrace()
             // Return dummy for now if fails, to avoid crashes
            tn.esprit.MOVIQ.Models.games.UserStats(userId, 0, 0, 0, 0)
        }
    }

    suspend fun getUserRank(userId: String, gameMode: String): Int {
         return try {
             // Assuming backend returns an integer or object
             // For now, return 0 if failed
             0
         } catch (e: Exception) {
             0
         }
    }
}
