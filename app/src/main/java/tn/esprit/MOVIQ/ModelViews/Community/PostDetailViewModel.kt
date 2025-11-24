package tn.esprit.MOVIQ.ModelViews.Community

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.Community.Comment
import tn.esprit.MOVIQ.Models.Community.CommentReply
import tn.esprit.MOVIQ.Models.Community.Post
import tn.esprit.MOVIQ.services.FeedService
import tn.esprit.MOVIQ.services.ModerationService

class PostDetailViewModel(
    private val feedService: FeedService = FeedService.shared,
    private val moderationService: ModerationService = ModerationService.shared
) : ViewModel() {

    var post by mutableStateOf<Post?>(null)
        private set

    var comments = mutableStateListOf<Comment>()
        private set

    var replies = mutableStateMapOf<String, List<CommentReply>>()
        private set

    var isLoadingComments by mutableStateOf(false)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var replyText by mutableStateOf("")

    var activeReplyCommentId by mutableStateOf<String?>(null)
    
    var moderationError by mutableStateOf<String?>(null)

    fun loadPost(postId: String) {
        viewModelScope.launch {
            try {
                isLoading = true
                val fetchedPost = feedService.getPost(postId)
                post = fetchedPost
                loadComments()
            } catch (e: Exception) {
                println("Error loading post: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    private fun loadComments() {
        val currentPost = post ?: return

        viewModelScope.launch {
            try {
                isLoadingComments = true
                val response = feedService.getComments(currentPost.id)
                comments.clear()
                comments.addAll(response.data)

                // Load replies for each comment
                comments.forEach { comment ->
                    loadReplies(comment.id)
                }
            } catch (e: Exception) {
                println("Error loading comments: ${e.message}")
            } finally {
                isLoadingComments = false
            }
        }
    }

    fun togglePostLike() {
        val currentPost = post ?: return

        viewModelScope.launch {
            try {
                val isCurrentlyLiked = currentPost.isLiked ?: false

                // Optimistic update
                post = currentPost.copy(
                    isLiked = !isCurrentlyLiked,
                    likesCount = if (isCurrentlyLiked) currentPost.likesCount - 1 else currentPost.likesCount + 1
                )

                // API call
                if (isCurrentlyLiked) {
                    feedService.unlikePost(currentPost.id)
                } else {
                    feedService.likePost(currentPost.id)
                }
            } catch (e: Exception) {
                println("Error toggling like: ${e.message}")
                // Revert on error
                post = currentPost
            }
        }
    }

    fun postComment() {
        val currentPost = post ?: return
        val content = if (activeReplyCommentId != null) replyText else replyText
        if (content.isBlank()) return

        viewModelScope.launch {
            try {
                // Check content moderation
                val isSafe = moderationService.checkContent(content)
                if (!isSafe) {
                    moderationError = if (activeReplyCommentId != null) {
                        "Your reply contains inappropriate content and cannot be posted"
                    } else {
                        "Your comment contains inappropriate content and cannot be posted"
                    }
                    return@launch
                }
                
                isLoading = true
                moderationError = null

                if (activeReplyCommentId != null) {
                    // Add reply
                    val newReply = feedService.createReply(activeReplyCommentId!!, content)

                    val currentReplies = replies[activeReplyCommentId!!]?.toMutableList() ?: mutableListOf()
                    currentReplies.add(0, newReply)
                    replies[activeReplyCommentId!!] = currentReplies

                    // Update comment reply count
                    val index = comments.indexOfFirst { it.id == activeReplyCommentId }
                    if (index != -1) {
                        comments[index] = comments[index].copy(
                            repliesCount = comments[index].repliesCount + 1
                        )
                    }

                    replyText = ""
                    activeReplyCommentId = null
                } else {
                    // Add comment
                    val newComment = feedService.createComment(currentPost.id, content)
                    comments.add(0, newComment)
                    replyText = ""
                    post = currentPost.copy(commentsCount = currentPost.commentsCount + 1)
                }
            } catch (e: Exception) {
                println("Error posting comment: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    fun toggleCommentLike(commentId: String) {
        viewModelScope.launch {
            try {
                val index = comments.indexOfFirst { it.id == commentId }
                if (index != -1) {
                    val comment = comments[index]
                    val wasLiked = comment.isLiked ?: false

                    // Optimistic update
                    comments[index] = comment.copy(
                        isLiked = !wasLiked,
                        likesCount = if (wasLiked) comment.likesCount - 1 else comment.likesCount + 1
                    )

                    // API call
                    if (wasLiked) {
                        feedService.unlikeComment(commentId)
                    } else {
                        feedService.likeComment(commentId)
                    }
                }
            } catch (e: Exception) {
                println("Error toggling comment like: ${e.message}")
            }
        }
    }

    fun loadReplies(commentId: String) {
        viewModelScope.launch {
            try {
                val response = feedService.getReplies(commentId)
                replies[commentId] = response.data
            } catch (e: Exception) {
                println("Error loading replies: ${e.message}")
            }
        }
    }

    fun toggleReplyLike(commentId: String, replyId: String) {
        viewModelScope.launch {
            try {
                val commentReplies = replies[commentId]?.toMutableList() ?: return@launch
                val index = commentReplies.indexOfFirst { it.id == replyId }
                if (index != -1) {
                    val reply = commentReplies[index]
                    val wasLiked = reply.isLiked ?: false

                    // Optimistic update
                    commentReplies[index] = reply.copy(
                        isLiked = !wasLiked,
                        likesCount = if (wasLiked) reply.likesCount - 1 else reply.likesCount + 1
                    )
                    replies[commentId] = commentReplies

                    // API call
                    if (wasLiked) {
                        feedService.unlikeReply(replyId)
                    } else {
                        feedService.likeReply(replyId)
                    }
                }
            } catch (e: Exception) {
                println("Error toggling reply like: ${e.message}")
            }
        }
    }

    // CRUD Operations for Posts
    fun deletePost(postId: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                feedService.deletePost(postId)
                onSuccess()
            } catch (e: Exception) {
                println("Error deleting post: ${e.message}")
            }
        }
    }

    fun updatePost(postId: String, content: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                val updatedPost = feedService.updatePost(postId, content, null, emptyList())
                // Update the local state with the fresh data from the API
                post = updatedPost
                onSuccess()
            } catch (e: Exception) {
                println("Error updating post: ${e.message}")
            }
        }
    }

    // CRUD Operations for Comments
    fun deleteComment(commentId: String) {
        viewModelScope.launch {
            try {
                feedService.deleteComment(commentId)
                comments.removeAll { it.id == commentId }
                post?.let { currentPost ->
                    post = currentPost.copy(commentsCount = maxOf(0, currentPost.commentsCount - 1))
                }
            } catch (e: Exception) {
                println("Error deleting comment: ${e.message}")
            }
        }
    }

    fun updateComment(commentId: String, content: String) {
        viewModelScope.launch {
            try {
                val updatedComment = feedService.updateComment(commentId, content)
                // Update the local state with the fresh data from the API
                val index = comments.indexOfFirst { it.id == commentId }
                if (index != -1) {
                    comments[index] = updatedComment
                }
            } catch (e: Exception) {
                println("Error updating comment: ${e.message}")
            }
        }
    }

    // CRUD Operations for Replies
    fun deleteReply(commentId: String, replyId: String) {
        viewModelScope.launch {
            try {
                feedService.deleteReply(replyId)
                val currentReplies = replies[commentId]?.toMutableList() ?: return@launch
                currentReplies.removeAll { it.id == replyId }
                replies[commentId] = currentReplies

                // Update comment reply count
                val index = comments.indexOfFirst { it.id == commentId }
                if (index != -1) {
                    comments[index] = comments[index].copy(
                        repliesCount = maxOf(0, comments[index].repliesCount - 1)
                    )
                }
            } catch (e: Exception) {
                println("Error deleting reply: ${e.message}")
            }
        }
    }

    fun updateReply(commentId: String, replyId: String, content: String) {
        viewModelScope.launch {
            try {
                val updatedReply = feedService.updateReply(replyId, content)
                // Update the local state with the fresh data from the API
                val commentReplies = replies[commentId]?.toMutableList() ?: return@launch
                val index = commentReplies.indexOfFirst { it.id == replyId }
                if (index != -1) {
                    commentReplies[index] = updatedReply
                    replies[commentId] = commentReplies
                }
            } catch (e: Exception) {
                println("Error updating reply: ${e.message}")
            }
        }
    }
}