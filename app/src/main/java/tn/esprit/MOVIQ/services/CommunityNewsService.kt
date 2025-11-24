package tn.esprit.MOVIQ.services

import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import tn.esprit.MOVIQ.utils.KtorConfig

// Models for community news articles
data class CommunityArticle(
    val title: String,
    val link: String,
    val image: String
)

data class CommunityArticleDetail(
    val title: String,
    val subheadline: String?,
    val author: String?,
    val publishDate: String?,
    val content: String
)

class CommunityNewsService {
    private val client = KtorConfig.client
    private val baseUrl = KtorConfig.BASE_URL

    suspend fun getArticles(): List<CommunityArticle> {
        return client.get("$baseUrl/community-scraping/articles").body()
    }

    suspend fun getArticleDetail(link: String): CommunityArticleDetail? {
        val response: List<CommunityArticleDetail> = client.post("$baseUrl/community-scraping/articles/details") {
            contentType(ContentType.Application.Json)
            setBody(mapOf("data" to link))
        }.body()

        return response.firstOrNull()
    }

    companion object {
        val shared = CommunityNewsService()
    }
}
