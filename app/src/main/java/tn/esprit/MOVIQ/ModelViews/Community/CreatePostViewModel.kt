package tn.esprit.MOVIQ.ModelViews.Community

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.Community.MediaType
import tn.esprit.MOVIQ.Models.Community.Mood
import tn.esprit.MOVIQ.Models.Community.Post
import tn.esprit.MOVIQ.services.FeedService
import java.io.ByteArrayOutputStream

class CreatePostViewModel(
    private val feedService: FeedService = FeedService.shared
) : ViewModel() {

    data class MediaItem(
        val data: ByteArray,
        val type: MediaType,
        val fileName: String,
        val mimeType: String,
        val thumbnail: ByteArray? = null
    ) {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (javaClass != other?.javaClass) return false

            other as MediaItem

            if (!data.contentEquals(other.data)) return false
            if (type != other.type) return false
            if (fileName != other.fileName) return false
            if (mimeType != other.mimeType) return false
            if (thumbnail != null) {
                if (other.thumbnail == null) return false
                if (!thumbnail.contentEquals(other.thumbnail)) return false
            } else if (other.thumbnail != null) return false

            return true
        }

        override fun hashCode(): Int {
            var result = data.contentHashCode()
            result = 31 * result + type.hashCode()
            result = 31 * result + fileName.hashCode()
            result = 31 * result + mimeType.hashCode()
            result = 31 * result + (thumbnail?.contentHashCode() ?: 0)
            return result
        }
    }

    var text by mutableStateOf("")

    var selectedEmotion by mutableStateOf<Mood?>(null)

    var selectedTags = mutableStateOf(setOf<String>())

    var selectedMedia by mutableStateOf<MediaItem?>(null)

    var searchMovieText by mutableStateOf("")

    var selectedTMDBMovieId by mutableStateOf<Int?>(null)

    var isCreating by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    // Static AI suggestions
    val aiSuggestedTags = listOf(
        "thriller", "mindblown", "intense", "action", 
        "drama", "comedy", "horror", "romance"
    )

    val isValid: Boolean
        get() = text.trim().isNotEmpty()

    fun toggleTag(tag: String) {
        val currentTags = selectedTags.value.toMutableSet()
        if (currentTags.contains(tag)) {
            currentTags.remove(tag)
        } else {
            currentTags.add(tag)
        }
        selectedTags.value = currentTags
    }

    fun removeMedia() {
        selectedMedia = null
    }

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
            
            // Get proper file extension from mimeType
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
                    // Try to extract from URI
                    val uriPath = uri.path ?: ""
                    val lastDot = uriPath.lastIndexOf('.')
                    if (lastDot != -1) uriPath.substring(lastDot) else ".jpg"
                }
            }
            
            // Create filename with proper extension
            val timestamp = System.currentTimeMillis()
            val fileName = "upload_${timestamp}${fileExtension}"
            
            selectedMedia = MediaItem(
                data = byteArray,
                type = mediaType,
                fileName = fileName,
                mimeType = mimeType,
                thumbnail = if (mediaType == MediaType.VIDEO) byteArray else null
            )
        } catch (e: Exception) {
            error = "Failed to load media: ${e.message}"
        }
    }

    suspend fun createPost(): Post? {
        if (!isValid) {
            error = "Content is required"
            return null
        }

        return try {
            isCreating = true
            error = null

            // Extract hashtags from text
            val textTags = extractTags(text)

            // Combine with selected tags
            val allTags = (textTags + selectedTags.value).toList()

            val post = feedService.createPost(
                content = text,
                tmdbMovieId = selectedTMDBMovieId,
                mood = selectedEmotion?.value,
                tags = if (allTags.isEmpty()) null else allTags,
                imageData = selectedMedia?.data,
                fileName = selectedMedia?.fileName,
                mimeType = selectedMedia?.mimeType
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

    private fun extractTags(text: String): List<String> {
        val words = text.split(Regex("\\s+"))
        return words.filter { it.startsWith("#") }.map { it.substring(1) }
    }

    fun reset() {
        text = ""
        selectedEmotion = null
        selectedTags.value = emptySet()
        selectedMedia = null
        searchMovieText = ""
        selectedTMDBMovieId = null
    }
}
