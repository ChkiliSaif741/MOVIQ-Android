package tn.esprit.MOVIQ.ModelViews.Community

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.Community.Mood
import tn.esprit.MOVIQ.Models.Community.Post
import tn.esprit.MOVIQ.services.FeedService

class CommunityFeedViewModel(
    private val feedService: FeedService = FeedService.shared
) : ViewModel() {

    enum class FilterType(val displayName: String) {
        TRENDING("Trending"),
        FOLLOWING("Following"),
        MOOD("Mood")
    }

    var posts = mutableStateListOf<Post>()
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isLoadingMore by mutableStateOf(false)
        private set

    var searchQuery by mutableStateOf("")

    var currentFilter by mutableStateOf(FilterType.TRENDING)

    var selectedMood by mutableStateOf<Mood?>(null)

    var showCreatePost by mutableStateOf(false)

    private var nextCursor: String? = null
    private var hasMore = true

    fun fetchPosts() {
        loadPosts()
    }

    private fun loadPosts() {
        if (isLoading) return

        viewModelScope.launch {
            try {
                isLoading = true
                nextCursor = null
                val response = feedService.getPosts(limit = 10, cursor = null)
                posts.clear()
                posts.addAll(response.data)
                nextCursor = response.nextCursor
                hasMore = response.hasMore ?: false
            } catch (e: Exception) {
                println("Error loading posts: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    fun refreshPosts() {
        loadPosts()
    }

    fun loadMoreIfNeeded() {
        if (!isLoadingMore && hasMore && nextCursor != null) {
            loadMorePosts()
        }
    }

    private fun loadMorePosts() {
        if (isLoadingMore) return

        viewModelScope.launch {
            try {
                isLoadingMore = true
                val response = feedService.getPosts(limit = 10, cursor = nextCursor)
                posts.addAll(response.data)
                nextCursor = response.nextCursor
                hasMore = response.hasMore ?: false
            } catch (e: Exception) {
                println("Error loading more posts: ${e.message}")
            } finally {
                isLoadingMore = false
            }
        }
    }

    fun filteredPosts(): List<Post> {
        var filtered = when (currentFilter) {
            FilterType.TRENDING -> posts.sortedByDescending { it.likesCount + it.commentsCount }
            FilterType.FOLLOWING -> posts // TODO: Implement following filter
            FilterType.MOOD -> {
                if (selectedMood != null) {
                    posts.filter { it.mood == selectedMood }
                } else {
                    posts
                }
            }
        }

        return if (searchQuery.isNotEmpty()) {
            filtered.filter {
                it.content.contains(searchQuery, ignoreCase = true) ||
                it.user.username?.contains(searchQuery, ignoreCase = true) == true ||
                it.parsedTags.any { tag -> tag.contains(searchQuery, ignoreCase = true) }
            }
        } else {
            filtered
        }
    }

    fun toggleLike(post: Post) {
        viewModelScope.launch {
            try {
                val index = posts.indexOf(post)
                if (index != -1) {
                    val isCurrentlyLiked = post.isLiked ?: false
                    
                    // Optimistic update
                    posts[index] = post.copy(
                        isLiked = !isCurrentlyLiked,
                        likesCount = if (isCurrentlyLiked) post.likesCount - 1 else post.likesCount + 1
                    )

                    // API call
                    if (isCurrentlyLiked) {
                        feedService.unlikePost(post.id)
                    } else {
                        feedService.likePost(post.id)
                    }
                }
            } catch (e: Exception) {
                println("Error toggling like: ${e.message}")
                // Revert on error
                val index = posts.indexOfFirst { it.id == post.id }
                if (index != -1) {
                    posts[index] = post
                }
            }
        }
    }

    fun addPost(newPost: Post) {
        posts.add(0, newPost)
    }
}
