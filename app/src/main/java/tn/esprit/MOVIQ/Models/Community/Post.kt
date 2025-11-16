package tn.esprit.MOVIQ.Models.Community

import com.google.gson.annotations.SerializedName
import tn.esprit.MOVIQ.Models.UserProfile
import tn.esprit.MOVIQ.utils.KtorConfig
import java.util.Date

data class MovieData(
    val title: String,
    val poster: String?,
    val genres: List<String> = emptyList(),
    val releaseDate: String? = null,
    val rating: Double? = null
)

data class Post(
    @SerializedName("_id")
    val id: String,
    val user: UserProfile,
    @SerializedName("tmdb_movie_id")
    val tmdbMovieId: Int? = null,
    @SerializedName("movie_data")
    val movieData: MovieData? = null,
    val content: String,
    val mood: Mood? = null,
    val tags: List<String> = emptyList(),
    @SerializedName("likes_count")
    var likesCount: Int = 0,
    @SerializedName("comments_count")
    var commentsCount: Int = 0,
    @SerializedName("media_url")
    val mediaUrl: String? = null,
    @SerializedName("media_type")
    val mediaType: MediaType? = null,
    val createdAt: Date,
    val updatedAt: Date,
    @SerializedName("isLikedByCurrentUser")
    var isLiked: Boolean? = false
) {
    val mediaURL: String?
        get() = mediaUrl?.let { KtorConfig.BASE_URL + it }

    val parsedTags: List<String>
        get() = tags.flatMap { it.split(",") }.map { it.trim() }

    val isTrending: Boolean
        get() = (likesCount + commentsCount) > 100
}

data class PostsResponse(
    val data: List<Post>,
    val nextCursor: String? = null,
    val hasMore: Boolean? = false,
    val total: Int? = 0,
    val page: Int? = 1,
    val limit: Int? = 10,
    val totalPages: Int? = 1
)

data class CreatePostRequest(
    val content: String,
    @SerializedName("tmdb_movie_id")
    val tmdbMovieId: Int? = null,
    val mood: String? = null,
    val tags: List<String>? = null
)

data class UpdatePostRequest(
    val content: String? = null,
    val mood: String? = null,
    val tags: List<String>? = null
)
