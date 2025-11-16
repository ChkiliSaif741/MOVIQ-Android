package tn.esprit.MOVIQ.services

import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.http.ContentType
import io.ktor.http.contentType
import tn.esprit.MOVIQ.Models.Community.GenerateTagsRequest
import tn.esprit.MOVIQ.Models.Community.MovieSearchResult
import tn.esprit.MOVIQ.utils.KtorConfig

class PostIntelligenceService {
    private val client = KtorConfig.client
    private val baseUrl = KtorConfig.BASE_URL

    suspend fun searchMovies(query: String): List<MovieSearchResult> {
        return try {
            client.get("$baseUrl/post-intelligence/movies") {
                parameter("query", query)
            }.body()
        } catch (e: Exception) {
            println("Error searching movies: ${e.message}")
            emptyList()
        }
    }

    suspend fun getGifSuggestions(mood: String?, tags: List<String>): List<String> {
        return try {
            val queryParams = buildList {
                mood?.let { add("mood=$it") }
                tags.forEach { add("tags=$it") }
            }.joinToString("&")

            val queryString = if (queryParams.isNotEmpty()) "?$queryParams" else ""

            client.get("$baseUrl/post-intelligence/gifs$queryString").body()
        } catch (e: Exception) {
            println("Error fetching GIFs: ${e.message}")
            emptyList()
        }
    }

    suspend fun generateSmartTags(text: String): List<String> {
        return try {
            client.post("$baseUrl/post-intelligence/tags") {
                contentType(ContentType.Application.Json)
                setBody(GenerateTagsRequest(text))
            }.body()
        } catch (e: Exception) {
            println("Error generating tags: ${e.message}")
            // Return default tags on error
            listOf("movie", "cinema", "film", "entertainment", "review", "recommendation")
        }
    }

    companion object {
        val shared = PostIntelligenceService()
    }
}