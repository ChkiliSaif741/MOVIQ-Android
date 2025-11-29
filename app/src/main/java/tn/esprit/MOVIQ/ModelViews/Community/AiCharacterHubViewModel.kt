package tn.esprit.MOVIQ.ModelViews.Community

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.AiCharacterChatListItem
import tn.esprit.MOVIQ.services.AiCharacterService
import java.text.SimpleDateFormat
import java.time.Duration
import java.time.Instant
import java.util.*

class AiCharacterHubViewModel(
    private val service: AiCharacterService = AiCharacterService.shared
) : ViewModel() {

    var chats by mutableStateOf<List<AiCharacterChatListItem>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun loadChats() {
        if (isLoading) return

        viewModelScope.launch {
            try {
                isLoading = true
                errorMessage = null
                chats = service.getUserChats()
            } catch (e: Exception) {
                errorMessage = e.message
                chats = emptyList()
            } finally {
                isLoading = false
            }
        }
    }

    fun formatRelativeDate(dateString: String?): String {
        if (dateString.isNullOrBlank()) return ""
        
        return try {
            val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
            isoFormat.timeZone = TimeZone.getTimeZone("UTC")
            val date = isoFormat.parse(dateString) ?: return dateString.take(16)
            
            val now = Date()
            val diffMillis = now.time - date.time
            val diffMinutes = diffMillis / (60 * 1000)
            val diffHours = diffMillis / (60 * 60 * 1000)
            val diffDays = diffMillis / (24 * 60 * 60 * 1000)
            
            when {
                diffMinutes < 1 -> "Just now"
                diffMinutes < 60 -> "${diffMinutes}m ago"
                diffHours < 24 -> "${diffHours}h ago"
                diffDays < 7 -> "${diffDays}d ago"
                else -> {
                    val displayFormat = SimpleDateFormat("MMM d", Locale.US)
                    displayFormat.format(date)
                }
            }
        } catch (e: Exception) {
            dateString.take(16).replace("T", " ")
        }
    }
}
