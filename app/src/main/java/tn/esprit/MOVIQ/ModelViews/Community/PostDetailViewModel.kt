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

class PostDetailViewModel(
    private val feedService: FeedService = FeedService.shared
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
                isLoading = true
                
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
}
