package tn.esprit.MOVIQ.Models

import com.google.gson.annotations.SerializedName

data class TvdbMediaResult(
    val id: String,
    val name: String,
    val type: String?,
    val poster: String?
)

data class TvdbCharacterResult(
    val id: Int,
    val name: String?,
    val image: String?,
    val role: String?
)

data class TvdbSeason(
    val seasonNumber: Int,
    val episodeCount: Int
)

data class TvdbSeriesDetails(
    val seasons: List<TvdbSeason>
)
