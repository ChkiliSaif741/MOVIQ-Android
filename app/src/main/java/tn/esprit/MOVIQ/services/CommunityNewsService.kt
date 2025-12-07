package tn.esprit.MOVIQ.services

import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.Serializable
import tn.esprit.MOVIQ.utils.KtorConfig

// Models for community news articles
data class CommunityArticle(
    val title: String,
    val link: String,
    val image: String?
)

@Serializable
data class CommunityArticleDetail(
    val title: String,
    val subheadline: String?,
    val author: String?,
    val authorAvatar: String?,
    val publishDate: String?,
    val publishDateFormatted: String?,
    val content: String,
    val contentImages: List<String>
)

class CommunityNewsService {
    private val client = KtorConfig.client
    private val baseUrl = KtorConfig.BASE_URL

    suspend fun getArticles(): List<CommunityArticle> {
        return client.get("$baseUrl/community-scraping/articles").body()
    }

    suspend fun getArticleDetail(link: String): CommunityArticleDetail? {
        return try {
            val response: ArticleDetailResponseDTO = client.post("$baseUrl/community-scraping/articles/details") {
                contentType(ContentType.Application.Json)
                setBody(mapOf("data" to link))
            }.body()

            CommunityArticleDetail(
                title = response.article.title,
                subheadline = null,
                author = response.article.author?.name,
                authorAvatar = response.article.author?.avatar,
                publishDate = response.article.datePublished,
                publishDateFormatted = response.article.datePublishedFormatted,
                content = response.article.content.text,
                contentImages = response.article.media.contentImages
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // DTOs
    @Serializable
    private data class ArticleDetailResponseDTO(
        val article: ArticleDetailDTO
    )

    @Serializable
    private data class ArticleDetailDTO(
        val title: String,
        val author: AuthorDTO?,
        val datePublished: String?,
        val datePublishedFormatted: String?,
        val content: ContentDTO,
        val media: MediaDTO
    )

    @Serializable
    private data class AuthorDTO(
        val name: String?,
        val avatar: String?
    )

    @Serializable
    private data class ContentDTO(
        val text: String
    )
    
    @Serializable
    private data class MediaDTO(
        val contentImages: List<String>
    )

    companion object {
        val shared = CommunityNewsService()
    }
}
