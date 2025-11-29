package tn.esprit.MOVIQ.ModelViews.Community

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.AiCharacterChatListItem
import tn.esprit.MOVIQ.services.AiCharacterService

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
}
