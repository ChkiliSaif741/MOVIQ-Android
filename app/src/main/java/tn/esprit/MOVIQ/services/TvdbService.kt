package tn.esprit.MOVIQ.services

import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import tn.esprit.MOVIQ.Models.TvdbCharacterResult
import tn.esprit.MOVIQ.Models.TvdbMediaResult
import tn.esprit.MOVIQ.Models.TvdbSeriesDetails
import tn.esprit.MOVIQ.utils.KtorConfig

class TvdbService {
    private val client = KtorConfig.client
    private val baseUrl = KtorConfig.BASE_URL

    suspend fun search(query: String): List<TvdbMediaResult> {
        return client.get("$baseUrl/tvdb/search") {
            parameter("q", query)
        }.body()
    }

    suspend fun getCharacters(type: String, mediaId: String): List<TvdbCharacterResult> {
        val results: List<TvdbCharacterResult> = client.get("$baseUrl/tvdb/$type/$mediaId/characters").body()
        // Filter out characters with no name
        return results.filter { !it.name.isNullOrBlank() }
    }

    suspend fun getSeriesDetails(seriesId: String): TvdbSeriesDetails {
        return client.get("$baseUrl/tvdb/series/$seriesId/details").body()
    }

    companion object {
        val shared = TvdbService()
    }
}
