package tn.esprit.MOVIQ.services.games

import com.google.gson.Gson
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import tn.esprit.MOVIQ.Models.games.*
import tn.esprit.MOVIQ.utils.KtorConfig

object OnlineMultiplayerAPI {
    private val gson = Gson()
    private val client = KtorConfig.client

    suspend fun findOrCreateMatch(
        userId: String,
        userName: String,
        difficulty: String,
        category: String,
        rounds: Int,
        isPrivate: Boolean = false
    ): MatchStatusResponse {
        val response: HttpResponse = client.post("/online-match/find-or-create") {
            contentType(ContentType.Application.Json)
            setBody(
                CreateMatchRequest(
                    userId = userId,
                    userName = userName,
                    difficulty = difficulty,
                    category = category,
                    rounds = rounds,
                    isPrivate = isPrivate
                )
            )
        }

        val json = response.bodyAsText()

        return gson.fromJson(json, MatchStatusResponse::class.java)
    }

    suspend fun joinPrivateMatch(
        userId: String,
        userName: String,
        joinCode: String
    ): MatchStatusResponse {
        val response: HttpResponse = client.post("/online-match/join-private") {
            contentType(ContentType.Application.Json)
            setBody(
                JoinPrivateMatchRequest(
                    userId = userId,
                    userName = userName,
                    joinCode = joinCode
                )
            )
        }

        val json = response.bodyAsText()
        return gson.fromJson(json, MatchStatusResponse::class.java)
    }

    suspend fun getMatchStatus(matchId: String, userId: String): MatchStatusResponse {
        val response: HttpResponse = client.get("/online-match/status/$matchId/$userId")

        val json = response.bodyAsText()
        return gson.fromJson(json, MatchStatusResponse::class.java)
    }

    suspend fun submitAnswer(
        userId: String,
        matchId: String,
        answer: String,
        round: Int,
        timeRemaining: Int
    ): SubmitAnswerResponse {
        val response: HttpResponse = client.post("/online-match/submit-answer") {
            contentType(ContentType.Application.Json)
            setBody(
                SubmitAnswerRequest(
                    userId = userId,
                    matchId = matchId,
                    answer = answer,
                    round = round,
                    timeRemaining = timeRemaining
                )
            )
        }

        val json = response.bodyAsText()

        return gson.fromJson(json, SubmitAnswerResponse::class.java)
    }

    suspend fun cancelMatch(matchId: String, userId: String) {
        client.post("/online-match/cancel") {
            contentType(ContentType.Application.Json)
            setBody(
                CancelMatchRequest(
                    matchId = matchId,
                    userId = userId
                )
            )
        }
    }
}



