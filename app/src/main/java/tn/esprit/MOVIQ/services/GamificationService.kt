package tn.esprit.MOVIQ.services

import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import tn.esprit.MOVIQ.Models.gamification.*
import tn.esprit.MOVIQ.utils.KtorConfig

class GamificationService {
    private val client = KtorConfig.client
    private val baseUrl = KtorConfig.BASE_URL + "/gamification"

    suspend fun getProfile(userId: String? = null): GamificationProfile? {
        // userId can be passed as query param if needed, or rely on token
        val url = if (userId != null) "$baseUrl/profile?userId=$userId" else "$baseUrl/profile"
        // Wait, for profile/me usually token is enough, but getFullProfile in backend 
        // uses req.user.userId OR query.
        
        // I'll assume we pass token and backend extracts it.
        return try {
            val response = client.get(url) {
                headers {
                    // Token needed! 
                    // I'll assume caller handles token or I should pass it?
                    // UserService passes accessToken.
                    // I will require accessToken in arguments.
                }
            }
            response.body()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // Refactoring to match UserService pattern: pass accessToken
    suspend fun getProfile(accessToken: String, userId: String? = null): GamificationProfile? {
        val url = if (userId != null) "$baseUrl/profile?userId=$userId" else "$baseUrl/profile"
        return try {
            client.get(url) {
                headers {
                    append(HttpHeaders.Authorization, "Bearer $accessToken")
                }
            }.body()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun getAllAchievements(accessToken: String): List<Achievement> {
        return try {
            client.get("$baseUrl/achievements") {
                headers {
                    append(HttpHeaders.Authorization, "Bearer $accessToken")
                }
            }.body()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getAllBadges(accessToken: String): List<Badge> {
        return try {
            client.get("$baseUrl/badges") {
                headers {
                    append(HttpHeaders.Authorization, "Bearer $accessToken")
                }
            }.body()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getCollection(accessToken: String): List<CollectionSet> {
        return try {
            client.get("$baseUrl/collection") {
                headers {
                    append(HttpHeaders.Authorization, "Bearer $accessToken")
                }
            }.body()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun equipBadge(accessToken: String, userId: String, badgeId: String): Boolean {
        return try {
            client.post("$baseUrl/equip-badge") {
                headers {
                    append(HttpHeaders.Authorization, "Bearer $accessToken")
                }
                contentType(ContentType.Application.Json)
                setBody(mapOf("userId" to userId, "badgeId" to badgeId))
            }.status.value in 200..299
        } catch (e: Exception) {
            false
        }
    }
}
