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
@Serializable
data class CommunityArticle(
    val _id: String,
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
        val articles: List<CommunityArticle> = client.get("$baseUrl/community-scraping/articles").body()
        return articles.map { article ->
            article.copy(image = resolveImageUrl(article.image))
        }
    }

    suspend fun getArticleDetail(id: String): CommunityArticleDetail? {
        return try {
            val response: ArticleDetailDTO = client.get("$baseUrl/community-scraping/articles/$id").body()

            CommunityArticleDetail(
                title = response.title,
                subheadline = null,
                author = response.details.author?.name,
                authorAvatar = resolveImageUrl(response.details.author?.avatar),
                publishDate = response.publishedAt,
                publishDateFormatted = response.publishedAt?.take(10),
                content = response.details.content.text,
                contentImages = response.details.media.contentImages.map { resolveImageUrl(it) ?: it }
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun resolveImageUrl(path: String?): String? {
        if (path == null) return null
        if (path.startsWith("http")) return path
        if (path.startsWith("/")) return "$baseUrl$path"
        return path
    }

    companion object {
        val shared = CommunityNewsService()
    }
}

// DTOs matching the backend response
@Serializable
data class ArticleDetailDTO(
    val title: String,
    val publishedAt: String?,
    val details: ArticleContentDTO
)

@Serializable
data class ArticleContentDTO(
    val author: ArticleAuthorDTO?,
    val content: ArticleTextDTO,
    val media: ArticleMediaDTO
)

@Serializable
data class ArticleAuthorDTO(
    val name: String?,
    val avatar: String?
)

@Serializable
data class ArticleTextDTO(
    val text: String
)

@Serializable
data class ArticleMediaDTO(
    val contentImages: List<String>
)
