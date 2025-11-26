package tn.esprit.MOVIQ.utils

import android.content.Context
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.content.Intent
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.*

class VoiceManager(private val context: Context) : RecognitionListener {
    var isRecording by mutableStateOf(false)
        private set
    
    var isSpeaking by mutableStateOf(false)
        private set
    
    var recognizedText by mutableStateOf("")
        private set
    
    var errorMessage by mutableStateOf<String?>(null)
    
    var audioLevel by mutableStateOf(0f)
        private set
    
    private var speechRecognizer: SpeechRecognizer? = null
    private var textToSpeech: TextToSpeech? = null
    private var onRecognitionResult: ((String) -> Unit)? = null
    private var isTtsReady = false
    
    init {
        initializeSpeechRecognizer()
        initializeTextToSpeech()
    }
    
    private fun initializeSpeechRecognizer() {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
            speechRecognizer?.setRecognitionListener(this)
        } else {
            errorMessage = "Speech recognition not available on this device"
            Log.e("VoiceManager", "Speech recognition not available")
        }
    }
    
    private fun initializeTextToSpeech() {
        textToSpeech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                // Utiliser l'anglais avec accent anglais
                val englishLocale = Locale("en", "GB") // Anglais britannique
                var result = textToSpeech?.setLanguage(englishLocale)
                
                // Si l'anglais britannique n'est pas disponible, essayer anglais américain
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Log.w("VoiceManager", "en-GB not available, trying en-US")
                    result = textToSpeech?.setLanguage(Locale("en", "US"))
                }
                
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Log.w("VoiceManager", "en-US not available, trying generic English")
                    result = textToSpeech?.setLanguage(Locale.ENGLISH)
                }
                
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    // Essayer de télécharger les données de langue anglaise
                    Log.w("VoiceManager", "English language data missing, attempting to install...")
                    val installIntent = Intent(android.speech.tts.TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA)
                    try {
                        context.startActivity(installIntent)
                        Log.d("VoiceManager", "Opened TTS data installer")
                    } catch (e: Exception) {
                        Log.w("VoiceManager", "Could not open TTS installer: ${e.message}")
                    }
                    Log.w("VoiceManager", "English language not available")
                } else {
                    Log.d("VoiceManager", "✅ English TTS language set successfully: ${textToSpeech?.language}")
                }
                
                // Set utterance progress listener
                textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        isSpeaking = true
                        Log.d("VoiceManager", "🔊 Started speaking")
                    }
                    
                    override fun onDone(utteranceId: String?) {
                        isSpeaking = false
                        Log.d("VoiceManager", "🔇 Finished speaking")
                    }
                    
                    override fun onError(utteranceId: String?) {
                        isSpeaking = false
                        Log.e("VoiceManager", "Error speaking")
                    }
                })
                
                isTtsReady = true
                Log.d("VoiceManager", "✅ TTS initialized and ready")
            } else {
                errorMessage = "Text-to-speech initialization failed"
                Log.e("VoiceManager", "TTS initialization failed")
                isTtsReady = false
            }
        }
    }
    
    fun startRecording(onResult: (String) -> Unit) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            errorMessage = "Speech recognition not available"
            return
        }
        
        if (isRecording) {
            stopRecording()
        }
        
        onRecognitionResult = onResult
        recognizedText = ""
        errorMessage = null
        
        val intent = android.content.Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.FRENCH.toString())
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        
        try {
            speechRecognizer?.startListening(intent)
            isRecording = true
            Log.d("VoiceManager", "🎙️ Started recording")
        } catch (e: Exception) {
            errorMessage = "Failed to start recording: ${e.message}"
            Log.e("VoiceManager", "Failed to start recording", e)
            isRecording = false
        }
    }
    
    fun stopRecording() {
        speechRecognizer?.stopListening()
        isRecording = false
        Log.d("VoiceManager", "🛑 Stopped recording")
    }
    
    fun speak(text: String) {
        if (text.isBlank()) return
        
        // Wait for TTS to be ready
        if (!isTtsReady) {
            Log.w("VoiceManager", "TTS not ready yet, waiting...")
            // Retry after a short delay if TTS is still initializing
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                if (isTtsReady) {
                    speak(text)
                } else {
                    errorMessage = "Text-to-speech not ready"
                    Log.e("VoiceManager", "TTS still not ready after delay")
                }
            }, 500)
            return
        }
        
        // Stop any ongoing speech
        stopSpeaking()
        
        textToSpeech?.let { tts ->
            // S'assurer que la langue anglaise est toujours utilisée avant de parler
            val currentLang = tts.language
            if (currentLang?.language != "en") {
                Log.w("VoiceManager", "Language changed to $currentLang, resetting to English")
                val englishLocale = Locale("en", "GB") // Anglais britannique
                var result = tts.setLanguage(englishLocale)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    result = tts.setLanguage(Locale("en", "US")) // Anglais américain
                }
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    result = tts.setLanguage(Locale.ENGLISH)
                }
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Log.w("VoiceManager", "Could not set English, using current language")
                }
            }
            
            // Configurer les paramètres de voix comme iOS (rate: 0.5, pitch: 1.0, volume: 1.0)
            // Note: En iOS, rate 0.5 = vitesse normale. En Android, 1.0 = vitesse normale.
            // Pour avoir la même vitesse que iOS (normal), on utilise 1.0 en Android
            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_PAN, 0.0f)
            }
            
            // Définir le taux de parole (rate) - iOS 0.5 (normal) = Android 1.0 (normal)
            tts.setSpeechRate(1.0f) // Normal speed (équivalent à iOS 0.5)
            tts.setPitch(1.0f) // Normal pitch (comme iOS)
            
            val utteranceId = UUID.randomUUID().toString()
            val speakResult = tts.speak(text, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
            if (speakResult == TextToSpeech.ERROR) {
                errorMessage = "Failed to speak text"
                Log.e("VoiceManager", "Failed to speak text")
            } else {
                Log.d("VoiceManager", "🔊 Started speaking in ${tts.language?.displayLanguage}: $text (rate: 0.5, pitch: 1.0)")
            }
        } ?: run {
            errorMessage = "Text-to-speech not initialized"
            Log.e("VoiceManager", "TTS not initialized")
        }
    }
    
    fun stopSpeaking() {
        textToSpeech?.stop()
        isSpeaking = false
        Log.d("VoiceManager", "🔇 Stopped speaking")
    }
    
    fun clearError() {
        errorMessage = null
    }
    
    fun cleanup() {
        stopRecording()
        stopSpeaking()
        speechRecognizer?.destroy()
        textToSpeech?.shutdown()
        speechRecognizer = null
        textToSpeech = null
    }
    
    // RecognitionListener implementation
    override fun onReadyForSpeech(params: Bundle?) {
        Log.d("VoiceManager", "Ready for speech")
    }
    
    override fun onBeginningOfSpeech() {
        Log.d("VoiceManager", "Beginning of speech")
    }
    
    override fun onRmsChanged(rmsdB: Float) {
        // Mettre à jour le niveau audio pour feedback visuel
        // Normaliser entre 0 et 1 pour l'affichage
        audioLevel = (rmsdB + 10f) / 20f.coerceAtLeast(0f).coerceAtMost(1f)
        Log.d("VoiceManager", "Audio level: $rmsdB dB (normalized: $audioLevel)")
    }
    
    override fun onBufferReceived(buffer: ByteArray?) {
        // Not used
    }
    
    override fun onEndOfSpeech() {
        Log.d("VoiceManager", "End of speech")
        isRecording = false
    }
    
    override fun onError(error: Int) {
        isRecording = false
        audioLevel = 0f
        
        val errorMessage = when (error) {
            SpeechRecognizer.ERROR_AUDIO -> "Audio error"
            SpeechRecognizer.ERROR_CLIENT -> "Client error"
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Insufficient permissions"
            SpeechRecognizer.ERROR_NETWORK -> "Network error"
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout"
            SpeechRecognizer.ERROR_NO_MATCH -> {
                // Si on a eu des résultats partiels, les utiliser même si pas de match final
                val partialText = recognizedText
                if (partialText.isNotEmpty()) {
                    Log.d("VoiceManager", "Using partial result: $partialText")
                    onRecognitionResult?.invoke(partialText)
                    onRecognitionResult = null
                    return // Ne pas traiter comme erreur
                }
                // This is normal if user didn't speak or spoke too quietly
                "Parlez plus fort ou plus près du microphone"
            }
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognizer busy"
            SpeechRecognizer.ERROR_SERVER -> "Server error"
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> {
                // Si on a eu des résultats partiels avant le timeout, les utiliser
                val partialText = recognizedText
                if (partialText.isNotEmpty()) {
                    Log.d("VoiceManager", "Using partial result after timeout: $partialText")
                    onRecognitionResult?.invoke(partialText)
                    onRecognitionResult = null
                    return
                }
                "Timeout - parlez plus fort"
            }
            else -> "Unknown error: $error"
        }
        this.errorMessage = errorMessage
        Log.e("VoiceManager", "Recognition error: $errorMessage")
        if (onRecognitionResult != null) {
            onRecognitionResult?.invoke("")
            onRecognitionResult = null
        }
    }
    
    override fun onResults(results: Bundle?) {
        // Sauvegarder les résultats partiels avant de les écraser
        val previousPartialText = recognizedText
        
        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
        val text = matches?.firstOrNull() ?: ""
        recognizedText = text
        audioLevel = 0f
        isRecording = false
        Log.d("VoiceManager", "📝 Recognized text: $text")
        
        if (text.isNotEmpty()) {
            onRecognitionResult?.invoke(text)
        } else {
            // Si pas de résultat final mais on a des résultats partiels, les utiliser
            if (previousPartialText.isNotEmpty()) {
                Log.d("VoiceManager", "Using partial result as final: $previousPartialText")
                recognizedText = previousPartialText
                onRecognitionResult?.invoke(previousPartialText)
            } else {
                errorMessage = "No speech recognized"
                onRecognitionResult?.invoke("")
            }
        }
        onRecognitionResult = null
    }
    
    override fun onPartialResults(partialResults: Bundle?) {
        val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
        val text = matches?.firstOrNull() ?: ""
        if (text.isNotEmpty()) {
            recognizedText = text
            Log.d("VoiceManager", "📝 Partial result: $text")
            // Mettre à jour le callback avec le résultat partiel pour affichage en temps réel
            // Ne pas appeler onRecognitionResult ici car on veut attendre le résultat final
        }
    }
    
    override fun onEvent(eventType: Int, params: Bundle?) {
        // Not used
    }
}

