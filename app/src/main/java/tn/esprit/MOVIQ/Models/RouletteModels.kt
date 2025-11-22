package tn.esprit.MOVIQ.Models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.google.gson.annotations.SerializedName

@Serializable
data class RouletteMovieResponse(
    val movie: Movie,
    @SerialName("hasMore")
    @SerializedName("hasMore")
    val hasMore: Boolean,
    @SerialName("remainingCount")
    @SerializedName("remainingCount")
    val remainingCount: Int? = null
)

@Serializable
data class SwipeMovieRequest(
    @SerialName("movieId")
    @SerializedName("movieId")
    val movieId: String,
    val action: SwipeAction
)

@Serializable
enum class SwipeAction(val value: String) {
    @SerialName("like")
    LIKE("like"),
    
    @SerialName("dislike")
    DISLIKE("dislike"),
    
    @SerialName("save_for_later")
    SAVE_FOR_LATER("save_for_later");
    
    // Pour Gson : utiliser la valeur au lieu du nom de l'enum
    override fun toString(): String = value
}

@Serializable
data class RouletteStats(
    @SerialName("totalLikes")
    @SerializedName("totalLikes")
    val totalLikes: Int,
    @SerialName("totalDislikes")
    @SerializedName("totalDislikes")
    val totalDislikes: Int,
    @SerialName("preferredGenres")
    @SerializedName("preferredGenres")
    val preferredGenres: Map<String, Int> = emptyMap(),
    @SerialName("preferredDuration")
    @SerializedName("preferredDuration")
    val preferredDuration: Int? = null,
    @SerialName("lastSwipeAt")
    @SerializedName("lastSwipeAt")
    val lastSwipeAt: String? = null
)

