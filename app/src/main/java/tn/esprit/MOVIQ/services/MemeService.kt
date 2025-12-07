package tn.esprit.MOVIQ.services

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import tn.esprit.MOVIQ.Models.*
import tn.esprit.MOVIQ.utils.KtorConfig
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import java.io.File

class MemeService(private val httpClient: HttpClient) {

    private val apiBaseURL = KtorConfig.BASE_URL

    // Upload manual meme image
    suspend fun uploadManualMeme(file: File): String? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.post("$apiBaseURL/memes/create-manual-offline") {
                setBody(
                    MultiPartFormDataContent(
                        formData {
                            append("memeImage", file.readBytes(), Headers.build {
                                append(HttpHeaders.ContentType, "image/png")
                                append(HttpHeaders.ContentDisposition, "filename=\"${file.name}\"")
                            })
                        }
                    )
                )
            }
            // Response format: { "memeUrl": "..." }
            val responseBody = response.body<Map<String, String>>()
            responseBody["memeUrl"]
        } catch (e: Exception) {
            android.util.Log.e("MemeService", "❌ Error uploading meme image: ${e.message}")
            null
        }
    }

    // Generate AI meme
    suspend fun generateAiMeme(request: GenerateAiMemeRequest): Meme? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.post("$apiBaseURL/memes/generate") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            response.body<Meme>()
        } catch (e: Exception) {
            android.util.Log.e("MemeService", "❌ Error generating AI meme: ${e.message}")
            null
        }
    }

    // Create manual meme
    suspend fun createManualMeme(request: CreateManualMemeRequest): Meme? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.post("$apiBaseURL/memes/create-manual") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            response.body<Meme>()
        } catch (e: Exception) {
            android.util.Log.e("MemeService", "❌ Error creating manual meme: ${e.message}")
            null
        }
    }

    // Get community memes
    suspend fun getCommunityMemes(page: Int = 1, limit: Int = 20): PaginatedMemes? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/memes/community") {
                parameter("page", page)
                parameter("limit", limit)
            }
            response.body<PaginatedMemes>()
        } catch (e: Exception) {
            android.util.Log.e("MemeService", "❌ Error fetching community memes: ${e.message}")
            null
        }
    }

    // Get user's memes
    suspend fun getMyMemes(page: Int = 1, limit: Int = 20): PaginatedMemes? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/memes/my") {
                parameter("page", page)
                parameter("limit", limit)
            }
            response.body<PaginatedMemes>()
        } catch (e: Exception) {
            android.util.Log.e("MemeService", "❌ Error fetching my memes: ${e.message}")
            null
        }
    }

    // Like meme
    suspend fun likeMeme(memeId: String): Meme? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.post("$apiBaseURL/memes/$memeId/like")
            response.body<Meme>()
        } catch (e: Exception) {
            android.util.Log.e("MemeService", "❌ Error liking meme: ${e.message}")
            null
        }
    }

    // Share meme
    suspend fun shareMeme(memeId: String): Meme? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.post("$apiBaseURL/memes/$memeId/share")
            response.body<Meme>()
        } catch (e: Exception) {
            android.util.Log.e("MemeService", "❌ Error sharing meme: ${e.message}")
            null
        }
    }

    // Get templates
    suspend fun getTemplates(): List<MemeTemplate>? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/memes/templates")
            response.body<List<MemeTemplate>>()
        } catch (e: Exception) {
            android.util.Log.e("MemeService", "❌ Error fetching templates: ${e.message}")
            null
        }
    }

    // Search TMDB content
    suspend fun searchTmdbContent(query: String, type: String = "all"): TmdbSearchResult? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/memes/search-content") {
                parameter("query", query)
                parameter("type", type)
            }
            response.body<TmdbSearchResult>()
        } catch (e: Exception) {
            android.util.Log.e("MemeService", "❌ Error searching TMDB content: ${e.message}")
            null
        }
    }

    companion object {
        private var instance: MemeService? = null

        fun getInstance(): MemeService {
            return instance ?: MemeService(KtorConfig.client).also { instance = it }
        }
    }
}
