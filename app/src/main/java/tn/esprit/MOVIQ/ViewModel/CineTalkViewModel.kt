package tn.esprit.MOVIQ.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.CineTalkCharacter
import tn.esprit.MOVIQ.Models.CineTalkMessage
import tn.esprit.MOVIQ.Models.ChatRequest
import tn.esprit.MOVIQ.Models.ChatHistoryItem
import tn.esprit.MOVIQ.Models.ChatResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import tn.esprit.MOVIQ.utils.TokenManager
import android.util.Log

class CineTalkViewModel(
    private val client: HttpClient,
    private val tokenManager: TokenManager,
    private val movieId: String? = null,
    val movieTitle: String? = null
) : ViewModel() {

    private val _characters = MutableStateFlow<List<CineTalkCharacter>>(emptyList())
    val characters: StateFlow<List<CineTalkCharacter>> = _characters.asStateFlow()

    private val _messages = MutableStateFlow<List<CineTalkMessage>>(emptyList())
    val messages: StateFlow<List<CineTalkMessage>> = _messages.asStateFlow()

    private val _selectedCharacter = MutableStateFlow<CineTalkCharacter?>(null)
    val selectedCharacter: StateFlow<CineTalkCharacter?> = _selectedCharacter.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val baseUrl = "http://10.0.2.2:3000/api/cine-talk" // Emulator localhost

    init {
        if (movieId != null) {
            fetchCharactersFromMovie(movieId)
        } else {
            fetchCharacters()
        }
    }

    fun fetchCharacters() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val token = tokenManager.getAccessToken()
                val response: List<CineTalkCharacter> = client.get("$baseUrl/characters") {
                    if (token != null) {
                        headers.append("Authorization", "Bearer $token")
                    }
                }.body()
                _characters.value = response
            } catch (e: Exception) {
                Log.e("CineTalkViewModel", "Error fetching characters", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun fetchCharactersFromMovie(movieId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val token = tokenManager.getAccessToken()
                val response: List<CineTalkCharacter> = client.get("$baseUrl/characters/movie/$movieId") {
                    if (token != null) {
                        headers.append("Authorization", "Bearer $token")
                    }
                }.body()
                _characters.value = response
            } catch (e: Exception) {
                Log.e("CineTalkViewModel", "Error fetching characters from movie", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun selectCharacter(character: CineTalkCharacter) {
        _selectedCharacter.value = character
        _messages.value = listOf(
            CineTalkMessage(
                text = character.greeting,
                isUser = false
            )
        )
    }

    fun sendMessage(text: String) {
        val character = _selectedCharacter.value ?: return
        if (text.isBlank()) return

        val userMessage = CineTalkMessage(text = text, isUser = true)
        _messages.value = _messages.value + userMessage

        viewModelScope.launch {
            _isLoading.value = true
            try {
                val token = tokenManager.getAccessToken()
                
                // Prepare history
                val history = _messages.value.dropLast(1).map { msg ->
                    ChatHistoryItem(
                        role = if (msg.isUser) "user" else "model",
                        content = msg.text
                    )
                }

                val request = ChatRequest(
                    characterId = character.id,
                    message = text,
                    history = history
                )

                val response: ChatResponse = client.post("$baseUrl/chat") {
                    contentType(ContentType.Application.Json)
                    if (token != null) {
                        headers.append("Authorization", "Bearer $token")
                    }
                    setBody(request)
                }.body()

                val botMessage = CineTalkMessage(
                    text = response.response,
                    isUser = false
                )
                _messages.value = _messages.value + botMessage

            } catch (e: Exception) {
                Log.e("CineTalkViewModel", "Error sending message", e)
                val errorMessage = CineTalkMessage(
                    text = "Error: Could not reach ${character.name}. Try again.",
                    isUser = false
                )
                _messages.value = _messages.value + errorMessage
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun clearSelection() {
        _selectedCharacter.value = null
        _messages.value = emptyList()
    }
}
