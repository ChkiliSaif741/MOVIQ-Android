package tn.esprit.MOVIQ.Models.Community

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MovieSearchResult(
    val id: Int,
    val title: String,
    val poster: String?,
    @SerialName("releaseDate") val releaseDate: String?,
    val overview: String?,
    val rating: Double?
)

@Serializable
data class GifSuggestion(
    val url: String
)

@Serializable
data class TagSuggestion(
    val tags: List<String>
)

@Serializable
data class GenerateTagsRequest(
    val text: String
)