// ModelViews/Community/CreatePostViewModel.kt
package tn.esprit.MOVIQ.ModelViews.Community

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.Community.MediaType
import tn.esprit.MOVIQ.Models.Community.Mood
import tn.esprit.MOVIQ.Models.Community.MovieSearchResult
import tn.esprit.MOVIQ.Models.Community.Post
import tn.esprit.MOVIQ.services.FeedService
import tn.esprit.MOVIQ.services.ModerationService
import tn.esprit.MOVIQ.services.PostIntelligenceService
import tn.esprit.MOVIQ.utils.KtorConfig
import java.io.ByteArrayOutputStream

class CreatePostViewModel(
    private val feedService: FeedService = FeedService.shared,
    private val intelligenceService: PostIntelligenceService = PostIntelligenceService.shared,
    private val moderationService: ModerationService = ModerationService.shared
) : ViewModel() {

    data class MediaItem(
        val data: Any, // ByteArray for uploaded media, String for GIF URL
        val type: MediaType,
        val fileName: String,
        val mimeType: String,
        val thumbnail: ByteArray? = null,
        val isGif: Boolean = false // true if selected from GIF suggestions
    )

    // Movie search
    var movieSearchQuery by mutableStateOf("")
    var movieSearchResults by mutableStateOf<List<MovieSearchResult>>(emptyList())
    var selectedMovie by mutableStateOf<MovieSearchResult?>(null)
    var isSearchingMovies by mutableStateOf(false)
    var showMovieDropdown by mutableStateOf(false)
    private var movieSearchJob: Job? = null

    // Emotion
    var selectedEmotion by mutableStateOf<Mood?>(null)

    // Content
    var text by mutableStateOf("")

    // AI Tags
    var aiSuggestedTags by mutableStateOf<List<String>>(emptyList())
    var selectedTags = mutableStateOf(setOf<String>())
    var isGeneratingTags by mutableStateOf(false)
    private var tagGenerationJob: Job? = null

    // Media & GIFs
    var selectedMedia by mutableStateOf<MediaItem?>(null)
    var gifSuggestions by mutableStateOf<List<String>>(emptyList())
    var isLoadingGifs by mutableStateOf(false)

    var isCreating by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set
    
    var moderationError by mutableStateOf<String?>(null)

    val isValid: Boolean
        get() = text.trim().isNotEmpty()

    // Movie search with debounce
    fun onMovieSearchQueryChange(query: String) {
        movieSearchQuery = query
        movieSearchJob?.cancel()

        if (query.trim().length < 2) {
            movieSearchResults = emptyList()
            showMovieDropdown = false
            return
        }

        movieSearchJob = viewModelScope.launch {
            delay(500) // Debounce
            searchMovies(query)
        }
    }

    private suspend fun searchMovies(query: String) {
        isSearchingMovies = true
        movieSearchResults = intelligenceService.searchMovies(query)
        showMovieDropdown = movieSearchResults.isNotEmpty()
        isSearchingMovies = false
    }

    fun selectMovie(movie: MovieSearchResult) {
        selectedMovie = movie
        movieSearchQuery = movie.title
        showMovieDropdown = false
        movieSearchResults = emptyList()
    }

    fun clearMovieSelection() {
        selectedMovie = null
        movieSearchQuery = ""
        showMovieDropdown = false
    }

    // Text change with tag generation
    fun onTextChange(newText: String) {
        text = newText
        tagGenerationJob?.cancel()

        if (newText.trim().length < 10) {
            return
        }

        tagGenerationJob = viewModelScope.launch {
            delay(1000) // Debounce
            generateTags(newText)
        }
    }

    private suspend fun generateTags(textContent: String) {
        isGeneratingTags = true
        aiSuggestedTags = intelligenceService.generateSmartTags(textContent)
        isGeneratingTags = false
    }

    fun toggleTag(tag: String) {
        val currentTags = selectedTags.value.toMutableSet()
        if (currentTags.contains(tag)) {
            currentTags.remove(tag)
        } else {
            currentTags.add(tag)
        }
        selectedTags.value = currentTags

        // Refresh GIF suggestions when tags change
        loadGifSuggestions()
    }

    // Emotion selection
    fun selectEmotion(mood: Mood) {
        selectedEmotion = mood

        // Refresh GIF suggestions when emotion changes
        loadGifSuggestions()
    }

    // Load GIF suggestions based on mood and tags
    private fun loadGifSuggestions() {
        viewModelScope.launch {
            isLoadingGifs = true

            val mood = selectedEmotion?.value
            val tags = selectedTags.value.toList().ifEmpty {
                aiSuggestedTags.take(3) // Use AI tags if no tags selected
            }

            if (mood != null || tags.isNotEmpty()) {
                gifSuggestions = intelligenceService.getGifSuggestions(mood, tags)
            }

            isLoadingGifs = false
        }
    }

    // Media handling
    suspend fun handleMediaSelection(context: Context, uri: Uri) {
        try {
            val contentResolver = context.contentResolver
            val mimeType = contentResolver.getType(uri) ?: "image/*"

            val mediaType = when {
                mimeType.startsWith("image/gif") -> MediaType.GIF
                mimeType.startsWith("image/") -> MediaType.IMAGE
                mimeType.startsWith("video/") -> MediaType.VIDEO
                else -> MediaType.IMAGE
            }

            val inputStream = contentResolver.openInputStream(uri)
            val byteArray = inputStream?.use { stream ->
                ByteArrayOutputStream().use { output ->
                    stream.copyTo(output)
                    output.toByteArray()
                }
            } ?: return

            val fileExtension = when (mimeType) {
                "image/jpeg", "image/jpg" -> ".jpg"
                "image/png" -> ".png"
                "image/gif" -> ".gif"
                "video/mp4" -> ".mp4"
                "video/webm" -> ".webm"
                "video/avi" -> ".avi"
                "video/quicktime" -> ".mov"
                "video/x-matroska" -> ".mkv"
                "video/x-flv" -> ".flv"
                else -> {
                    val uriPath = uri.path ?: ""
                    val lastDot = uriPath.lastIndexOf('.')
                    if (lastDot != -1) uriPath.substring(lastDot) else ".jpg"
                }
            }

            val timestamp = System.currentTimeMillis()
            val fileName = "upload_${timestamp}${fileExtension}"

            selectedMedia = MediaItem(
                data = byteArray,
                type = mediaType,
                fileName = fileName,
                mimeType = mimeType,
                thumbnail = if (mediaType == MediaType.VIDEO) byteArray else null,
                isGif = false
            )
        } catch (e: Exception) {
            error = "Failed to load media: ${e.message}"
        }
    }

    fun selectGif(gifUrl: String) {
        selectedMedia = MediaItem(
            data = gifUrl,
            type = MediaType.GIF,
            fileName = "gif_${System.currentTimeMillis()}.gif",
            mimeType = "image/gif",
            isGif = true
        )
    }

    private suspend fun downloadGif(url: String): ByteArray {
        return try {
            KtorConfig.client.get(url).body()
        } catch (e: Exception) {
            println("Error downloading GIF: ${e.message}")
            throw Exception("Failed to download GIF")
        }
    }

    fun removeMedia() {
        selectedMedia = null
    }

    suspend fun createPost(): Post? {
        if (!isValid) {
            error = "Content is required"
            return null
        }

        // Check content moderation
        val isSafe = moderationService.checkContent(text)
        if (!isSafe) {
            moderationError = "Your post contains inappropriate content and cannot be posted"
            return null
        }

        return try {
            isCreating = true
            error = null
            moderationError = null

            val textTags = extractHashtags(text)
            val allTags = (textTags + selectedTags.value).toList()

            val media = selectedMedia

            // If GIF from suggestions, download it first
            val imageData: ByteArray? = when {
                media == null -> null
                media.isGif && media.data is String -> {
                    // Download GIF from URL
                    try {
                        downloadGif(media.data as String)
                    } catch (e: Exception) {
                        error = "Failed to download GIF: ${e.message}"
                        return null
                    }
                }
                media.data is ByteArray -> media.data as ByteArray
                else -> null
            }

            val post = feedService.createPost(
                content = text,
                tmdbMovieId = selectedMovie?.id,
                mood = selectedEmotion?.value,
                tags = if (allTags.isEmpty()) null else allTags,
                imageData = imageData,
                fileName = media?.fileName,
                mimeType = media?.mimeType
            )

            reset()
            post
        } catch (e: Exception) {
            error = e.message
            println("Error creating post: ${e.message}")
            null
        } finally {
            isCreating = false
        }
    }

    private fun extractHashtags(text: String): List<String> {
        val words = text.split(Regex("\\s+"))
        return words.filter { it.startsWith("#") }.map { it.substring(1) }
    }

    fun reset() {
        text = ""
        selectedEmotion = null
        selectedTags.value = emptySet()
        selectedMedia = null
        selectedMovie = null
        movieSearchQuery = ""
        movieSearchResults = emptyList()
        showMovieDropdown = false
        aiSuggestedTags = emptyList()
        gifSuggestions = emptyList()
    }
}