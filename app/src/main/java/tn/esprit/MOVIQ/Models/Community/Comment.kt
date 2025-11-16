package tn.esprit.MOVIQ.Models.Community

import com.google.gson.annotations.SerializedName
import tn.esprit.MOVIQ.Models.UserProfile
import java.util.Date

data class Comment(
    @SerializedName("_id")
    val id: String,
    val user: UserProfile,
    val post: String,
    val content: String,
    @SerializedName("likes_count")
    var likesCount: Int = 0,
    @SerializedName("replies_count")
    var repliesCount: Int = 0,
    val createdAt: Date,
    val updatedAt: Date,
    @SerializedName("isLikedByCurrentUser")
    var isLiked: Boolean? = false
)

data class CommentReply(
    @SerializedName("_id")
    val id: String,
    val user: UserProfile,
    val comment: String,
    val post: String,
    val content: String,
    @SerializedName("likes_count")
    var likesCount: Int = 0,
    val createdAt: Date,
    val updatedAt: Date,
    @SerializedName("isLikedByCurrentUser")
    var isLiked: Boolean? = false
)

data class CommentsResponse(
    val data: List<Comment>,
    val nextCursor: String? = null,
    val hasMore: Boolean? = false,
    val total: Int? = 0,
    val page: Int? = 1,
    val limit: Int? = 10,
    val totalPages: Int? = 1
)

data class RepliesResponse(
    val data: List<CommentReply>,
    val total: Int = 0,
    val page: Int = 1,
    val limit: Int = 10,
    val totalPages: Int = 1
)

data class CreateCommentRequest(
    val content: String
)

data class CreateReplyRequest(
    val content: String
)

data class LikeResponse(
    val message: String? = null
)
