package tn.esprit.MOVIQ.Models

import kotlinx.serialization.Serializable

@Serializable
data class MemeTemplate(
    val id: String,
    val name: String,
    val url: String,
    val width: Int,
    val height: Int,
    val box_count: Int
)

@Serializable
data class GenerateAiMemeRequest(
    val tmdbId: Int,
    val tmdbType: String, // "movie" or "tv"
    val templateId: String,
    val tone: String? = null
)

@Serializable
data class CreateManualMemeRequest(
    val tmdbId: Int,
    val tmdbType: String,
    val title: String,
    val posterPath: String? = null,
    val templateId: String,
    val templateName: String,
    val captions: Map<String, String>,
    val memeUrl: String? = null,
    val isPublic: Boolean = true
)

@Serializable
data class Meme(
    val _id: String,
    val userId: String,
    val tmdbId: Int,
    val tmdbType: String,
    val title: String,
    val posterPath: String? = null,
    val templateId: String,
    val templateName: String,
    val captions: Map<String, String>,
    val memeUrl: String,
    val creationMethod: String, // "ai" or "manual"
    val isPublic: Boolean,
    val likes: Int = 0,
    val shares: Int = 0,
    val createdAt: String? = null,
    val updatedAt: String? = null
) {
    val fullMemeUrl: String
        get() = if (memeUrl.startsWith("http")) memeUrl else "${tn.esprit.MOVIQ.utils.KtorConfig.BASE_URL}$memeUrl"
}

@Serializable
data class PaginatedMemes(
    val memes: List<Meme>,
    val total: Int,
    val page: Int,
    val limit: Int,
    val hasMore: Boolean
)

@Serializable
data class TmdbContent(
    val id: Int,
    val title: String? = null,
    val name: String? = null,
    val poster_path: String? = null,
    val backdrop_path: String? = null,
    val overview: String? = null,
    val media_type: String, // "movie" or "tv"
    val release_date: String? = null,
    val first_air_date: String? = null
) {
    val displayTitle: String
        get() = title ?: name ?: "Unknown"
    
    val displayDate: String
        get() = release_date ?: first_air_date ?: ""
    
    val posterUrl: String?
        get() = poster_path?.let { "https://image.tmdb.org/t/p/w500$it" }
}

@Serializable
data class TmdbSearchResult(
    val results: List<TmdbContent>
)
