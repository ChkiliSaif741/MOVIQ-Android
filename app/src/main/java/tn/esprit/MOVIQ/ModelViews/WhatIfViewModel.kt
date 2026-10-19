package tn.esprit.MOVIQ.ModelViews

import android.app.Application
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import android.media.MediaPlayer
import android.net.Uri
import tn.esprit.MOVIQ.Models.SavedScenario
import tn.esprit.MOVIQ.Models.WhatIfChoice
import tn.esprit.MOVIQ.Models.WhatIfResponse
import tn.esprit.MOVIQ.services.WhatIfService
import tn.esprit.MOVIQ.utils.KtorConfig
import java.util.Locale

sealed class WhatIfState {
    object Idle : WhatIfState()
    object Loading : WhatIfState()
    data class Success(val response: WhatIfResponse) : WhatIfState()
    data class Error(val message: String) : WhatIfState()
}

enum class AudioPlaybackState {
    IDLE, PLAYING_NARRATION, PLAYING_PREVIEW
}

enum class WhatIfTab {
    CREATE, SAVED
}

class WhatIfViewModel(application: Application) : AndroidViewModel(application) {

    private val service = WhatIfService.getInstance()

    private val _state = MutableStateFlow<WhatIfState>(WhatIfState.Idle)
    val state: StateFlow<WhatIfState> = _state.asStateFlow()

    private val _showName = MutableStateFlow("")
    val showName: StateFlow<String> = _showName.asStateFlow()

    private val _whatIfPrompt = MutableStateFlow("")
    val whatIfPrompt: StateFlow<String> = _whatIfPrompt.asStateFlow()

    private val _audioState = MutableStateFlow(AudioPlaybackState.IDLE)
    val audioState: StateFlow<AudioPlaybackState> = _audioState.asStateFlow()

    private val _currentPreviewChoiceId = MutableStateFlow<String?>(null)
    val currentPreviewChoiceId: StateFlow<String?> = _currentPreviewChoiceId.asStateFlow()

    private val _storyHistory = MutableStateFlow<List<WhatIfResponse>>(emptyList())
    val storyHistory: StateFlow<List<WhatIfResponse>> = _storyHistory.asStateFlow()

    private val _stories = MutableStateFlow<List<SavedScenario>>(emptyList())
    val stories: StateFlow<List<SavedScenario>> = _stories.asStateFlow()

    private val _currentTab = MutableStateFlow(WhatIfTab.CREATE)
    val currentTab: StateFlow<WhatIfTab> = _currentTab.asStateFlow()

    // Text-to-Speech & Audio Player
    private var tts: TextToSpeech? = null
    private var isTtsReady = false
    private var mediaPlayer: MediaPlayer? = null

    init {
        initializeTTS()
    }

    private fun initializeTTS() {
        tts = TextToSpeech(getApplication()) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
                tts?.setSpeechRate(0.9f)
                tts?.setPitch(0.95f)
                isTtsReady = true
                Log.d("WhatIfViewModel", "✅ TTS initialized")
            } else {
                Log.e("WhatIfViewModel", "❌ TTS initialization failed")
            }
        }
    }

    fun updateShowName(name: String) {
        _showName.value = name
    }

    fun updateWhatIfPrompt(prompt: String) {
        _whatIfPrompt.value = prompt
    }

    fun switchTab(tab: WhatIfTab) {
        _currentTab.value = tab
        if (tab == WhatIfTab.SAVED) {
            fetchStories()
        }
    }

    fun fetchStories() {
        viewModelScope.launch {
            _stories.value = service.getSavedStories()
        }
    }

    fun resumeStory(story: SavedScenario) {
        _state.value = WhatIfState.Success(story.lastResponse)
        _storyHistory.value = listOf(story.lastResponse) // Set initial history for session
        // If ended, UI handles it via response.isEnded
    }

    fun generate() {
        if (_showName.value.isBlank() || _whatIfPrompt.value.isBlank()) {
            _state.value = WhatIfState.Error("Please enter both show name and your what-if question")
            return
        }

        viewModelScope.launch {
            _state.value = WhatIfState.Loading
            stopAudio()

            val response = service.generate(_showName.value, _whatIfPrompt.value)

            if (response != null) {
                _storyHistory.value = listOf(response)
                _state.value = WhatIfState.Success(response)
                // Auto-play narration
                playNarration(response)
            } else {
                _state.value = WhatIfState.Error("Failed to generate scenario. Please try again.")
            }
        }
    }

    fun chooseOption(choice: WhatIfChoice) {
        val currentState = _state.value
        if (currentState !is WhatIfState.Success) return

        viewModelScope.launch {
            _state.value = WhatIfState.Loading
            stopAudio()

            val response = service.continueStory(currentState.response.whatIfId, choice.id)

            if (response != null) {
                _storyHistory.value = _storyHistory.value + response
                _state.value = WhatIfState.Success(response)
                // Auto-play narration
                playNarration(response)
            } else {
                _state.value = WhatIfState.Error("Failed to continue story. Please try again.")
            }
        }
    }

    fun playNarration(response: WhatIfResponse) {
        stopAudio()
        _audioState.value = AudioPlaybackState.PLAYING_NARRATION

        val url = response.audio.narration
        
        if (url.endsWith(".mp3", ignoreCase = true)) {
            // Play MP3 using MediaPlayer
            playMp3(url) {
                _audioState.value = AudioPlaybackState.IDLE
            }
        } else {
             // Fallback to TTS (Text-to-Speech)
            if (!isTtsReady) return
            
            viewModelScope.launch {
                try {
                    val narrationText = fetchTextFromUrl(url)
                    if (narrationText != null) {
                        speakText(narrationText) {
                            _audioState.value = AudioPlaybackState.IDLE
                        }
                    }
                } catch (e: Exception) {
                    // Fallback: speak the scene description
                    speakText(response.scene) {
                        _audioState.value = AudioPlaybackState.IDLE
                    }
                }
            }
        }
    }
    
    private fun playMp3(url: String, onDone: () -> Unit) {
        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer()
            
            val resolvedUrl = resolveUrl(url)
            Log.d("WhatIfViewModel", "Playing MP3 from: $resolvedUrl")
            
            mediaPlayer?.apply {
                setDataSource(getApplication(), Uri.parse(resolvedUrl))
                prepareAsync() // Use prepareAsync to prevent UI freezing
                setOnPreparedListener { 
                    start() 
                }
                setOnCompletionListener {
                    onDone()
                }
                setOnErrorListener { _, what, extra ->
                    Log.e("WhatIfViewModel", "MediaPlayer error: $what, $extra")
                    onDone()
                    true // Handled
                }
            }
        } catch (e: Exception) {
            Log.e("WhatIfViewModel", "Failed to play MP3: ${e.message}")
            onDone()
        }
    }

    fun playChoicePreview(choice: WhatIfChoice) {
        if (!isTtsReady) return

        stopAudio()
        _audioState.value = AudioPlaybackState.PLAYING_PREVIEW
        _currentPreviewChoiceId.value = choice.id

        speakText(choice.previewLine) {
            _audioState.value = AudioPlaybackState.IDLE
            _currentPreviewChoiceId.value = null
        }
    }

    fun stopAudio() {
        tts?.stop()
        try {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.stop()
            }
            mediaPlayer?.release()
            mediaPlayer = null
        } catch (e: Exception) {
            Log.e("WhatIfViewModel", "Error stopping MediaPlayer: ${e.message}")
        }
        _audioState.value = AudioPlaybackState.IDLE
        _currentPreviewChoiceId.value = null
    }

    private fun speakText(text: String?, onDone: () -> Unit = {}) {
        tts?.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) { onDone() }
            override fun onError(utteranceId: String?) { onDone() }
        })

        val params = android.os.Bundle()
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, params, "whatif_utterance")
    }

    private suspend fun fetchTextFromUrl(url: String): String? {
        if (tn.esprit.MOVIQ.utils.DemoMode.enabled) return try { tn.esprit.MOVIQ.utils.DemoMode.fetch(url) } catch (e: Exception) { null }
        return try {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                // Replace localhost with 10.0.2.2 (for emulator) or use the IP from KtorConfig
                val fixedUrl = resolveUrl(url)
                
                android.util.Log.d("WhatIfViewModel", "Fetching text from: $fixedUrl (Original: $url)")
                java.net.URL(fixedUrl).readText()
            }
        } catch (e: Exception) {
            Log.e("WhatIfViewModel", "Failed to fetch text: ${e.message}")
            null
        }
    }

    private fun resolveUrl(url: String): String {
        return if (url.contains("localhost") || url.contains("127.0.0.1")) {
            // Extract the IP from KtorConfig.BASE_URL (remove http:// and :3000)
            val baseUrl = KtorConfig.BASE_URL.replace("http://", "").split(":")[0]
            url.replace("localhost", baseUrl).replace("127.0.0.1", baseUrl)
        } else {
            url
        }
    }

    fun reset() {
        stopAudio()
        _state.value = WhatIfState.Idle
        _showName.value = ""
        _whatIfPrompt.value = ""
        _storyHistory.value = emptyList()
    }

    override fun onCleared() {
        super.onCleared()
        tts?.shutdown()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
