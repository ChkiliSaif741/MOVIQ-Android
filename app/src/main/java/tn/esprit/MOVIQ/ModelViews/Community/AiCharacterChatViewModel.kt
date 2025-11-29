package tn.esprit.MOVIQ.ModelViews.Community

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.AiCharacterChatMessage
import tn.esprit.MOVIQ.services.AiCharacterService
import tn.esprit.MOVIQ.services.AiCharacterSocketManager
import tn.esprit.MOVIQ.utils.KtorConfig

class AiCharacterChatViewModel(
    private val service: AiCharacterService = AiCharacterService.shared
) : ViewModel() {

    var messages by mutableStateOf<List<AiCharacterChatMessage>>(emptyList())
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
        loadHistory(characterId)
        connectSocket(characterId)
    }

    private fun loadHistory(characterId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                isLoadingHistory = true
                errorMessage = null
                val history = service.getChatWithCharacter(characterId)
                messages = history.messages
            } catch (e: Exception) {
                errorMessage = e.message
            } finally {
                isLoadingHistory = false
            }
        }
    }

    private fun connectSocket(characterId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val token = KtorConfig.tokenManager?.getAccessToken()
                if (token.isNullOrBlank()) {
                    errorMessage = "Not authenticated"
                    return@launch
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
