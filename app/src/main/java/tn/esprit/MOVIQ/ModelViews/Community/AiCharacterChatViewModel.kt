package tn.esprit.MOVIQ.ModelViews.Community

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.AiCharacter
import tn.esprit.MOVIQ.Models.AiCharacterChatMessage
import tn.esprit.MOVIQ.Models.UserProfile
import tn.esprit.MOVIQ.services.AiCharacterService
import tn.esprit.MOVIQ.services.AiCharacterSocketManager
import tn.esprit.MOVIQ.services.UserService
import tn.esprit.MOVIQ.utils.KtorConfig

class AiCharacterChatViewModel(
    private val service: AiCharacterService = AiCharacterService.shared,
    private val userService: UserService = UserService()
) : ViewModel() {

    var messages by mutableStateOf<List<AiCharacterChatMessage>>(emptyList())
        private set

    var character by mutableStateOf<AiCharacter?>(null)
        private set

    var currentUser by mutableStateOf<UserProfile?>(null)
        private set

    var isTyping by mutableStateOf(false)
        private set

    var isLoadingHistory by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var inputText by mutableStateOf("")

    private var characterId: String? = null

    fun initialize(characterId: String) {
        if (this.characterId == characterId && messages.isNotEmpty()) return
        this.characterId = characterId
        
        viewModelScope.launch {
            fetchCurrentUser()
            loadHistory(characterId)
            connectSocket(characterId)
        }
    }

    private suspend fun fetchCurrentUser() {
        try {
            val token = KtorConfig.tokenManager?.getAccessToken()
            if (!token.isNullOrBlank()) {
                currentUser = userService.getUserProfile(token)
            }
        } catch (e: Exception) {
            println("Failed to fetch user profile: ${e.message}")
        }
    }

    private suspend fun loadHistory(characterId: String) {
        isLoadingHistory = true
        errorMessage = null
        try {
            val history = service.getChatWithCharacter(characterId)
            messages = history.messages
            character = history.character
        } catch (e: Exception) {
            errorMessage = e.message
        } finally {
            isLoadingHistory = false
        }
    }

    private suspend fun connectSocket(characterId: String) {
        try {
            val token = KtorConfig.tokenManager?.getAccessToken()
            if (token.isNullOrBlank()) {
                errorMessage = "Not authenticated"
                return
            }

            AiCharacterSocketManager.connect(
                token = token,
                onMessageReceived = { incomingCharacterId, content ->
                    if (incomingCharacterId != characterId) return@connect
                    viewModelScope.launch(Dispatchers.Main) {
                        val msg = AiCharacterChatMessage(
                            id = "assistant-${System.currentTimeMillis()}",
                            role = "assistant",
                            content = content,
                            createdAt = System.currentTimeMillis().toString()
                        )
                        isTyping = false
                        messages = messages + msg
                    }
                },
                onConnected = {
                    // No-op for now
                },
                onError = { error ->
                    viewModelScope.launch(Dispatchers.Main) {
                        errorMessage = error
                    }
                }
            )
        } catch (e: Exception) {
            errorMessage = e.message
        }
    }

    fun sendMessage() {
        val text = inputText.trim()
        val characterId = this.characterId ?: return
        if (text.isEmpty()) return

        inputText = ""

        val userMessage = AiCharacterChatMessage(
            id = "user-${System.currentTimeMillis()}",
            role = "user",
            content = text,
            createdAt = System.currentTimeMillis().toString()
        )

        messages = messages + userMessage
        isTyping = true

        AiCharacterSocketManager.sendMessage(characterId, text)
    }

    override fun onCleared() {
        super.onCleared()
        AiCharacterSocketManager.disconnect()
    }
}
