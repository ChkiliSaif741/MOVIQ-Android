package tn.esprit.MOVIQ.services

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import tn.esprit.MOVIQ.Models.*
import tn.esprit.MOVIQ.utils.KtorConfig
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.get
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.request.parameter
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.HttpHeaders

class EventsService(private val httpClient: HttpClient) {
    
    private val apiBaseURL = KtorConfig.BASE_URL
    
    // MARK: - Get All Events
    suspend fun getAllEvents(
        status: EventStatus? = null,
        type: EventType? = null,
        limit: Int? = null,
        token: String? = null
    ): List<Event> = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/events") {
                if (token != null) {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }
                if (status != null) {
                    parameter("status", status.name)
                }
                if (type != null) {
                    parameter("type", type.name)
                }
                if (limit != null) {
                    parameter("limit", limit)
                }
            }
            response.body<List<Event>>()
        } catch (e: Exception) {
            println("❌ Error fetching events: ${e.message}")
            emptyList()
        }
    }
    
    // MARK: - Get Events by Status
    suspend fun getEventsByStatus(
        status: EventStatus,
        token: String? = null
    ): List<Event> = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/events/status/${status.name}") {
                if (token != null) {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }
            }
            response.body<List<Event>>()
        } catch (e: Exception) {
            println("❌ Error fetching events by status: ${e.message}")
            emptyList()
        }
    }
    
    // MARK: - Get Event by ID
    suspend fun getEventById(
        eventId: String,
        token: String? = null
    ): Event? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/events/$eventId") {
                if (token != null) {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }
            }
            response.body<Event>()
        } catch (e: Exception) {
            println("❌ Error fetching event: ${e.message}")
            null
        }
    }
    
    // MARK: - Get Event Details
    suspend fun getEventDetails(
        eventId: String,
        token: String? = null
    ): EventDetails? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/events/$eventId/details") {
                if (token != null) {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }
            }
            response.body<EventDetails>()
        } catch (e: Exception) {
            println("❌ Error fetching event details: ${e.message}")
            null
        }
    }
    
    // MARK: - Get Categories by Event
    suspend fun getCategoriesByEvent(
        eventId: String,
        token: String? = null
    ): List<AwardCategory> = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/events/$eventId/categories") {
                if (token != null) {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }
            }
            response.body<List<AwardCategory>>()
        } catch (e: Exception) {
            println("❌ Error fetching categories: ${e.message}")
            emptyList()
        }
    }
    
    // MARK: - Get Nominations by Category
    suspend fun getNominationsByCategory(
        categoryId: String,
        token: String? = null
    ): List<AwardNomination> = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/events/categories/$categoryId/nominations") {
                if (token != null) {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }
            }
            response.body<List<AwardNomination>>()
        } catch (e: Exception) {
            println("❌ Error fetching nominations: ${e.message}")
            emptyList()
        }
    }
    
    // MARK: - Make Prediction
    suspend fun makePrediction(
        request: MakePredictionRequest,
        token: String
    ): UserEventParticipation? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.post("$apiBaseURL/api/events/predictions") {
                header(HttpHeaders.Authorization, "Bearer $token")
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            response.body<UserEventParticipation>()
        } catch (e: Exception) {
            println("❌ Error making prediction: ${e.message}")
            null
        }
    }
    
    // MARK: - Get User Predictions
    suspend fun getUserPredictions(
        userId: String,
        eventId: String,
        token: String
    ): UserPredictions? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/events/users/$userId/predictions/$eventId") {
                header(HttpHeaders.Authorization, "Bearer $token")
            }
            response.body<UserPredictions>()
        } catch (e: Exception) {
            println("❌ Error fetching user predictions: ${e.message}")
            null
        }
    }
    
    // MARK: - Get My Predictions
    suspend fun getMyPredictions(
        eventId: String,
        token: String
    ): UserPredictions? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/events/me/predictions/$eventId") {
                header(HttpHeaders.Authorization, "Bearer $token")
            }
            response.body<UserPredictions>()
        } catch (e: Exception) {
            println("❌ Error fetching my predictions: ${e.message}")
            null
        }
    }
    
    // MARK: - Get Event Leaderboard
    suspend fun getEventLeaderboard(
        eventId: String,
        limit: Int = 50,
        token: String? = null
    ): List<LeaderboardEntry> = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/events/$eventId/leaderboard") {
                if (token != null) {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }
                parameter("limit", limit)
            }
            response.body<List<LeaderboardEntry>>()
        } catch (e: Exception) {
            println("❌ Error fetching leaderboard: ${e.message}")
            emptyList()
        }
    }
    
    // MARK: - Get My Participation
    suspend fun getMyParticipation(
        eventId: String,
        token: String
    ): UserEventParticipation? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/api/events/me/participation/$eventId") {
                header(HttpHeaders.Authorization, "Bearer $token")
            }
            response.body<UserEventParticipation>()
        } catch (e: Exception) {
            println("❌ Error fetching participation: ${e.message}")
            null
        }
    }
    
    // MARK: - Refresh Events (Scraping)
    suspend fun refreshEvents(
        token: String? = null
    ): List<RefreshResult> = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.post("$apiBaseURL/api/events/refresh") {
                if (token != null) {
                    header(HttpHeaders.Authorization, "Bearer $token")
                }
            }
            response.body<List<RefreshResult>>()
        } catch (e: Exception) {
            println("❌ Error refreshing events: ${e.message}")
            emptyList()
        }
    }
    
    companion object {
        @Volatile
        private var INSTANCE: EventsService? = null
        
        fun getInstance(httpClient: HttpClient = KtorConfig.client): EventsService {
            return INSTANCE ?: synchronized(this) {
                val instance = EventsService(httpClient)
                INSTANCE = instance
                instance
            }
        }
    }
}

