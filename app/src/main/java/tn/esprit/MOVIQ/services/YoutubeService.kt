package tn.esprit.MOVIQ.services

import com.google.gson.annotations.SerializedName
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import tn.esprit.MOVIQ.utils.KtorConfig

data class YouTubeVideoResult(
    @SerializedName("videoId") val videoId: String,
    @SerializedName("url") val url: String,
    @SerializedName("title") val title: String,
    @SerializedName("channel_name") val channelName: String,
    @SerializedName("description") val description: String
) {
    val embedUrl: String
        get() = "https://www.youtube.com/embed/$videoId?rel=0&modestbranding=1&playsinline=1"
    
    val thumbnailUrl: String
        get() = "https://img.youtube.com/vi/$videoId/hqdefault.jpg"
}

class YoutubeService {
    private val client = KtorConfig.client
    private val baseUrl = KtorConfig.BASE_URL

    suspend fun fetchMovieReviews(movieName: String): List<YouTubeVideoResult> {
        val payload = mapOf("movie_name" to movieName)
        return client.post("$baseUrl/youtube/movie-reviews") {
            contentType(ContentType.Application.Json)
            setBody(payload)
        }.body()
    }

    suspend fun fetchSeriesRecaps(
        seriesName: String,
        season: Int,
        episode: Int?
    ): List<YouTubeVideoResult> {
        val payload = buildMap {
            put("series_name", seriesName)
            put("season", season)
            episode?.let { put("episode", it) }
        }
        return client.post("$baseUrl/youtube/series-recaps") {
            contentType(ContentType.Application.Json)
            setBody(payload)
        }.body()
    }

    companion object {
        val shared = YoutubeService()
    }
}

