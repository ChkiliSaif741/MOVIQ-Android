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

    // Scroll control
    var shouldScrollToTop by mutableStateOf(false)
        private set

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

                // Determine API parameters based on filter type
                val mood = if (currentFilter == FilterType.MOOD && selectedMood != null) {
                    selectedMood!!.name.lowercase()
                } else {
                    null
                }

                val sortBy = when (currentFilter) {
                    FilterType.TRENDING -> "trending"
                    else -> null // Default is recent
                }

                val response = feedService.getPosts(
                    limit = 10,
                    cursor = null,
                    mood = mood,
                    sortBy = sortBy
                )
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

                // Use same parameters for pagination
                val mood = if (currentFilter == FilterType.MOOD && selectedMood != null) {
                    selectedMood!!.name.lowercase()
                } else {
                    null
                }

                val sortBy = when (currentFilter) {
                    FilterType.TRENDING -> "trending"
                    else -> null
                }

                val response = feedService.getPosts(
                    limit = 10,
                    cursor = nextCursor,
                    mood = mood,
                    sortBy = sortBy
                )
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
        // Apply local search filtering only
        return if (searchQuery.isNotEmpty()) {
            posts.filter {
                it.content.contains(searchQuery, ignoreCase = true) ||
                        it.user.username?.contains(searchQuery, ignoreCase = true) == true ||
                        it.parsedTags.any { tag -> tag.contains(searchQuery, ignoreCase = true) }
            }
        } else {
            posts
        }
    }

    // Trigger reload when filter changes
    fun onFilterChanged(filter: FilterType) {
        if (currentFilter != filter) {
            currentFilter = filter
            shouldScrollToTop = true // Trigger scroll to top
            loadPosts()
        }
    }

    // Trigger reload when mood changes
    fun onMoodChanged(mood: Mood?) {
        if (selectedMood != mood) {
            selectedMood = mood
            currentFilter = FilterType.MOOD
            shouldScrollToTop = true // Trigger scroll to top
            loadPosts()
        }
    }

    fun resetScrollToTop() {
        shouldScrollToTop = false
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