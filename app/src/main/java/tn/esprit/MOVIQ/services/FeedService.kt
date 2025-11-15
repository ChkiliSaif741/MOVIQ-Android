package tn.esprit.MOVIQ.services

import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import tn.esprit.MOVIQ.Models.Community.*
import tn.esprit.MOVIQ.utils.KtorConfig

class FeedService {
    private val client = KtorConfig.client
    private val baseUrl = KtorConfig.BASE_URL

    // Posts
    suspend fun getPosts(
        page: Int? = null,
        limit: Int? = null,
        cursor: String? = null,
        mood: String? = null,
        sortBy: String? = null
    ): PostsResponse {
        val queryParams = buildList {
            page?.let { add("page=$it") }
            limit?.let { add("limit=$it") }
            cursor?.let { add("cursor=$it") }
            mood?.let { add("mood=$it") }
            sortBy?.let { add("sortBy=$it") }
        }.joinToString("&")

        val queryString = if (queryParams.isNotEmpty()) "?$queryParams" else ""

        return client.get("$baseUrl/posts$queryString").body()
    }

    suspend fun getPost(id: String): Post {
        return client.get("$baseUrl/posts/$id").body()
    }

    suspend fun createPost(
        content: String,
        tmdbMovieId: Int? = null,
        mood: String? = null,
        tags: List<String>? = null,
        imageData: ByteArray? = null,
        fileName: String? = null,
        mimeType: String? = null
    ): Post {
        return client.post("$baseUrl/posts") {
            setBody(
                MultiPartFormDataContent(
                    formData {
                        append("content", content)
                        tmdbMovieId?.let { append("tmdb_movie_id", it.toString()) }
                        mood?.let { append("mood", it) }
                        tags?.forEach { append("tags", it) }
                        
                        if (imageData != null && fileName != null && mimeType != null) {
                            append("file", imageData, Headers.build {
                                append(HttpHeaders.ContentType, mimeType)
                                append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                            })
                        }
                    }
                )
            )
        }.body()
    }

    suspend fun updatePost(
        id: String,
        content: String? = null,
        mood: String? = null,
        tags: List<String>? = null
    ): Post {
        return client.patch("$baseUrl/posts/$id") {
            contentType(ContentType.Application.Json)
            setBody(UpdatePostRequest(content, mood, tags))
        }.body()
    }

    suspend fun deletePost(id: String): LikeResponse {
        return client.delete("$baseUrl/posts/$id").body()
    }

    suspend fun likePost(id: String): LikeResponse {
        return client.post("$baseUrl/posts/$id/like").body()
    }

    suspend fun unlikePost(id: String): LikeResponse {
        return client.delete("$baseUrl/posts/$id/like").body()
    }

    // Comments
    suspend fun getComments(
        postId: String,
        page: Int? = null,
        limit: Int? = null,
        cursor: String? = null
    ): CommentsResponse {
        val queryParams = buildList {
            page?.let { add("page=$it") }
            limit?.let { add("limit=$it") }
            cursor?.let { add("cursor=$it") }
        }.joinToString("&")

        val queryString = if (queryParams.isNotEmpty()) "?$queryParams" else ""

        return client.get("$baseUrl/posts/$postId/comments$queryString").body()
    }

    suspend fun createComment(postId: String, content: String): Comment {
        return client.post("$baseUrl/posts/$postId/comments") {
            contentType(ContentType.Application.Json)
            setBody(CreateCommentRequest(content))
        }.body()
    }

    suspend fun updateComment(commentId: String, content: String): Comment {
        return client.patch("$baseUrl/posts/comments/$commentId") {
            contentType(ContentType.Application.Json)
            setBody(CreateCommentRequest(content))
        }.body()
    }

    suspend fun deleteComment(commentId: String): LikeResponse {
        return client.delete("$baseUrl/posts/comments/$commentId").body()
    }

    suspend fun likeComment(commentId: String): LikeResponse {
        return client.post("$baseUrl/posts/comments/$commentId/like").body()
    }

    suspend fun unlikeComment(commentId: String): LikeResponse {
        return client.delete("$baseUrl/posts/comments/$commentId/like").body()
    }

    // Replies
    suspend fun getReplies(
        commentId: String,
        page: Int? = null,
        limit: Int? = null
    ): RepliesResponse {
        val queryParams = buildList {
            page?.let { add("page=$it") }
            limit?.let { add("limit=$it") }
        }.joinToString("&")

        val queryString = if (queryParams.isNotEmpty()) "?$queryParams" else ""

        return client.get("$baseUrl/posts/comments/$commentId/replies$queryString").body()
    }

    suspend fun createReply(commentId: String, content: String): CommentReply {
        return client.post("$baseUrl/posts/comments/$commentId/replies") {
            contentType(ContentType.Application.Json)
            setBody(CreateReplyRequest(content))
        }.body()
    }

    suspend fun updateReply(replyId: String, content: String): CommentReply {
        return client.patch("$baseUrl/posts/replies/$replyId") {
            contentType(ContentType.Application.Json)
            setBody(CreateReplyRequest(content))
        }.body()
    }

    suspend fun deleteReply(replyId: String): LikeResponse {
        return client.delete("$baseUrl/posts/replies/$replyId").body()
    }

    suspend fun likeReply(replyId: String): LikeResponse {
        return client.post("$baseUrl/posts/replies/$replyId/like").body()
    }

    suspend fun unlikeReply(replyId: String): LikeResponse {
        return client.delete("$baseUrl/posts/replies/$replyId/like").body()
    }

    companion object {
        val shared = FeedService()
    }
}
