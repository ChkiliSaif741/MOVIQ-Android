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
    
    fun speak(text: String, gender: Int? = null) {
        if (text.isBlank()) return
        
        // Wait for TTS to be ready
        if (!isTtsReady) {
            Log.w("VoiceManager", "TTS not ready yet, waiting...")
            // Retry after a short delay if TTS is still initializing
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                if (isTtsReady) {
                    speak(text, gender)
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
            // CRITICAL: Force stop and clear queue to ensure clean state
            tts.stop()
            
            // Select English locale based on gender preference
            val englishLocale = when {
                gender == 1 -> {
                    // Female - prefer British English
                    Locale("en", "GB")
                }
                gender == 2 -> {
                    // Male - prefer British English
                    Locale("en", "GB")
                }
                else -> {
                    // Default to British English
                    Locale("en", "GB")
                }
            }
            
            // FORCE language reset - check current language first
            val currentLangBefore = tts.language
            if (currentLangBefore?.language != "en") {
                Log.w("VoiceManager", "⚠️ Language was not English before setting: ${currentLangBefore?.displayLanguage}")
            }
            
            // Set language to English (British preferred) - FORCE it every time
            var result = tts.setLanguage(englishLocale)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.w("VoiceManager", "en-GB not available, trying en-US")
                result = tts.setLanguage(Locale("en", "US"))
            }
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.w("VoiceManager", "en-US not available, trying generic English")
                result = tts.setLanguage(Locale.ENGLISH)
            }
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e("VoiceManager", "❌ CRITICAL: Could not set English language!")
                Log.e("VoiceManager", "   Current language: ${tts.language}")
                Log.e("VoiceManager", "   Available locales: ${Locale.getAvailableLocales().filter { it.language == "en" }.take(5)}")
                // Try to use system default but log error
                errorMessage = "English language not available on device"
            } else {
                Log.d("VoiceManager", "✅ Language set successfully: ${tts.language?.displayLanguage}")
            }
            
            // Verify language was actually set (immediate check)
            val langAfterSet = tts.language
            if (langAfterSet?.language != "en") {
                Log.e("VoiceManager", "❌ Language verification failed! Expected 'en', got: ${langAfterSet?.displayLanguage}")
                // Force reset one more time
                tts.setLanguage(Locale("en", "GB")) ?: tts.setLanguage(Locale("en", "US")) ?: tts.setLanguage(Locale.ENGLISH)
            }
            
            // Set voice based on gender (Android 6.0+)
            // Note: We try to set voice but don't fail if it doesn't work - TTS will use default
            var voiceSetSuccessfully = false
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                try {
                    val selectedVoice = when (gender) {
                        1 -> {
                            Log.d("VoiceManager", "🔍 Looking for female voice...")
                            getFemaleVoice(tts)  // Female voice
                        }
                        2 -> {
                            Log.d("VoiceManager", "🔍 Looking for male voice...")
                            getMaleVoice(tts)     // Male voice
                        }
                        else -> {
                            Log.d("VoiceManager", "🔍 No gender specified, using default voice")
                            null              // Default voice
                        }
                    }
                    
                    if (selectedVoice != null) {
                        val setVoiceResult = tts.setVoice(selectedVoice)
                        if (setVoiceResult == TextToSpeech.SUCCESS) {
                            Log.d("VoiceManager", "✅ Voice set to: ${selectedVoice.name} (${selectedVoice.locale})")
                            voiceSetSuccessfully = true
                            
                            // CRITICAL: Check if language changed after setting voice
                            val langAfterVoice = tts.language
                            if (langAfterVoice?.language != "en") {
                                Log.w("VoiceManager", "⚠️ Language changed after setting voice! Resetting...")
                                Log.w("VoiceManager", "   Language after voice: ${langAfterVoice?.displayLanguage}")
                                tts.setLanguage(Locale("en", "GB")) ?: tts.setLanguage(Locale("en", "US")) ?: tts.setLanguage(Locale.ENGLISH)
                            }
                            
                            // Verify the voice was actually set
                            val currentVoice = tts.voice
                            if (currentVoice != null) {
                                Log.d("VoiceManager", "   Verified current voice: ${currentVoice.name} (${currentVoice.locale})")
                                // Check if it's the wrong gender
                                val femaleNames = listOf("female", "samantha", "karen", "susan", "victoria", "kate")
                                val maleNames = listOf("male", "daniel", "alex", "tom", "oliver", "richard")
                                if (gender == 2 && femaleNames.any { currentVoice.name.contains(it, ignoreCase = true) }) {
                                    Log.e("VoiceManager", "❌ ERROR: Male character but female voice selected: ${currentVoice.name}")
                                } else if (gender == 1 && maleNames.any { currentVoice.name.contains(it, ignoreCase = true) }) {
                                    Log.e("VoiceManager", "❌ ERROR: Female character but male voice selected: ${currentVoice.name}")
                                }
                            }
                        } else {
                            Log.w("VoiceManager", "⚠️ Failed to set voice: ${selectedVoice.name}, result: $setVoiceResult")
                            Log.w("VoiceManager", "   Will continue with default TTS voice")
                            // Continue anyway - TTS will use default voice
                            // But still check language
                            val langAfterFailedVoice = tts.language
                            if (langAfterFailedVoice?.language != "en") {
                                Log.w("VoiceManager", "⚠️ Language check after failed voice set: ${langAfterFailedVoice?.displayLanguage}")
                                tts.setLanguage(Locale("en", "GB")) ?: tts.setLanguage(Locale("en", "US")) ?: tts.setLanguage(Locale.ENGLISH)
                            }
                        }
                    } else {
                        Log.w("VoiceManager", "⚠️ No specific voice found for gender $gender, using default TTS voice")
                        // Log what voice will be used
                        val defaultVoice = tts.voice
                        if (defaultVoice != null) {
                            Log.d("VoiceManager", "   Default voice: ${defaultVoice.name} (${defaultVoice.locale})")
                        }
                        // Don't set voice - let TTS use default
                        // But still verify language
                        val langWithDefaultVoice = tts.language
                        if (langWithDefaultVoice?.language != "en") {
                            Log.w("VoiceManager", "⚠️ Language check with default voice: ${langWithDefaultVoice?.displayLanguage}")
                            tts.setLanguage(Locale("en", "GB")) ?: tts.setLanguage(Locale("en", "US")) ?: tts.setLanguage(Locale.ENGLISH)
                        }
                    }
                } catch (e: Exception) {
                    Log.e("VoiceManager", "❌ Exception while setting voice: ${e.message}")
                    e.printStackTrace()
                    // Continue - TTS will use default voice
                }
            } else {
                Log.d("VoiceManager", "⚠️ Android version < 6.0, cannot set specific voice")
            }
            
            // CRITICAL: Verify language is still set correctly after voice selection
            // This is important because setting a voice can sometimes change the language
            val currentLang = tts.language
            if (currentLang?.language != "en") {
                Log.w("VoiceManager", "⚠️ Language changed after voice selection, resetting to English")
                Log.w("VoiceManager", "   Was: ${currentLang?.displayLanguage}, forcing back to English")
                var resetResult = tts.setLanguage(Locale("en", "GB"))
                if (resetResult == TextToSpeech.LANG_MISSING_DATA || resetResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    resetResult = tts.setLanguage(Locale("en", "US"))
                }
                if (resetResult == TextToSpeech.LANG_MISSING_DATA || resetResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    resetResult = tts.setLanguage(Locale.ENGLISH)
                }
                if (resetResult == TextToSpeech.LANG_MISSING_DATA || resetResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Log.e("VoiceManager", "❌ Failed to reset language after voice selection!")
                } else {
                    Log.d("VoiceManager", "✅ Language reset to: ${tts.language?.displayLanguage}")
                }
            }
            
            // Set voice parameters based on gender
            val pitch = when (gender) {
                1 -> 1.1f  // Slightly higher pitch for female
                2 -> 0.9f  // Slightly lower pitch for male
                else -> 1.0f // Default pitch
            }
            
            // Configurer les paramètres de voix
            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_PAN, 0.0f)
            }
            
            // Définir le taux de parole et le pitch
            tts.setSpeechRate(1.0f) // Normal speed
            tts.setPitch(pitch) // Adjusted pitch based on gender
            
            val utteranceId = UUID.randomUUID().toString()
            
            // Log current TTS state before speaking
            Log.d("VoiceManager", "🎙️ About to speak:")
            Log.d("VoiceManager", "   Text: $text")
            Log.d("VoiceManager", "   Language: ${tts.language?.displayLanguage} (${tts.language})")
            Log.d("VoiceManager", "   Gender: $gender")
            Log.d("VoiceManager", "   isTtsReady: $isTtsReady")
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                Log.d("VoiceManager", "   Current voice: ${tts.voice?.name} (${tts.voice?.locale})")
                Log.d("VoiceManager", "   Available voices count: ${tts.voices?.size ?: 0}")
            }
            Log.d("VoiceManager", "   Pitch: $pitch, Rate: 1.0")
            
            // FINAL CHECK: Force language one last time before speaking
            // This is critical because the language might have changed between checks
            val finalLang = tts.language
            if (finalLang == null || finalLang.language != "en") {
                Log.e("VoiceManager", "❌ CRITICAL WARNING: Language is not English before speaking!")
                Log.e("VoiceManager", "   Current: ${finalLang?.displayLanguage} (${finalLang})")
                // Force reset one more time with all options
                var finalResetResult = tts.setLanguage(Locale("en", "GB"))
                if (finalResetResult == TextToSpeech.LANG_MISSING_DATA || finalResetResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    finalResetResult = tts.setLanguage(Locale("en", "US"))
                }
                if (finalResetResult == TextToSpeech.LANG_MISSING_DATA || finalResetResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    finalResetResult = tts.setLanguage(Locale.ENGLISH)
                }
                if (finalResetResult == TextToSpeech.LANG_MISSING_DATA || finalResetResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Log.e("VoiceManager", "❌ CRITICAL: Cannot set any English language! Aborting speak.")
                    errorMessage = "Cannot set English language for speech"
                    return
                } else {
                    Log.d("VoiceManager", "✅ Language force-reset to: ${tts.language?.displayLanguage}")
                }
            }
            
            // One more verification after final reset
            val verifiedLang = tts.language
            if (verifiedLang?.language != "en") {
                Log.e("VoiceManager", "❌ FATAL: Language verification failed even after reset!")
                Log.e("VoiceManager", "   Current language: ${verifiedLang?.displayLanguage}")
                errorMessage = "Language verification failed"
                return
            }
            
            val speakResult = tts.speak(text, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
            if (speakResult == TextToSpeech.ERROR) {
                errorMessage = "Failed to speak text"
                Log.e("VoiceManager", "❌ ERROR: Failed to speak text - speak() returned ERROR")
                Log.e("VoiceManager", "   TTS state: language=${tts.language}, isTtsReady=$isTtsReady")
                Log.e("VoiceManager", "   Text length: ${text.length}")
                
                // Try to diagnose the issue
                if (tts.language == null) {
                    Log.e("VoiceManager", "   Issue: Language is null!")
                }
                if (!isTtsReady) {
                    Log.e("VoiceManager", "   Issue: TTS not ready!")
                }
            } else {
                val genderStr = when (gender) {
                    1 -> "female"
                    2 -> "male"
                    else -> "default"
                }
                Log.d("VoiceManager", "✅ Started speaking ($genderStr) in ${tts.language?.displayLanguage}")
                Log.d("VoiceManager", "   Voice: ${if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) tts.voice?.name else "N/A"}")
            }
        } ?: run {
            errorMessage = "Text-to-speech not initialized"
            Log.e("VoiceManager", "TTS not initialized")
        }
    }
    
    // Helper to get female voice (prefer British English)
    // Uses the SAME voice names as iOS for consistency
    @android.annotation.TargetApi(android.os.Build.VERSION_CODES.M)
    private fun getFemaleVoice(tts: TextToSpeech): android.speech.tts.Voice? {
        val voices = tts.voices
        // Exact same list as iOS
        val femaleVoiceNames = listOf(
            "samantha", "karen", "susan", "victoria", "kate", "zira", "hazel",
            "sarah", "emily", "linda", "lisa", "amy", "anna", "helen", "fiona",
            "moira", "tessa", "veena", "sangeeta", "sin-ji", "yuna", "yuri"
        )
        
        Log.d("VoiceManager", "🔍 Searching for FEMALE voice (iOS-compatible)...")
        Log.d("VoiceManager", "   Total voices available: ${voices?.size ?: 0}")
        
        // Try British English first (same order as iOS)
        for (femaleName in femaleVoiceNames) {
            voices?.firstOrNull { voice ->
                voice.locale.language == "en" && 
                voice.locale.country == "GB" && 
                voice.name.contains(femaleName, ignoreCase = true)
            }?.let { 
                Log.d("VoiceManager", "✅ Found en-GB female voice by name ($femaleName): ${it.name}")
                return it 
            }
        }
        
        // Try US English (same order as iOS)
        for (femaleName in femaleVoiceNames) {
            voices?.firstOrNull { voice ->
                voice.locale.language == "en" && 
                voice.locale.country == "US" && 
                voice.name.contains(femaleName, ignoreCase = true)
            }?.let { 
                Log.d("VoiceManager", "✅ Found en-US female voice by name ($femaleName): ${it.name}")
                return it 
            }
        }
        
        // Try any English (same order as iOS)
        for (femaleName in femaleVoiceNames) {
            voices?.firstOrNull { voice ->
                voice.locale.language == "en" && 
                voice.name.contains(femaleName, ignoreCase = true)
            }?.let { 
                Log.d("VoiceManager", "✅ Found English female voice by name ($femaleName): ${it.name}")
                return it 
            }
        }
        
        // Last resort: exclude all known male voices (same as iOS)
        val maleVoiceNames = listOf("daniel", "alex", "tom", "lee", "oliver", "richard", "mark", "david", "james", "john", "paul", "nick")
        voices?.firstOrNull { voice ->
            voice.locale.language == "en" && 
            !maleVoiceNames.any { voice.name.contains(it, ignoreCase = true) }
        }?.let { 
            Log.d("VoiceManager", "⚠️ Found voice by exclusion (not male): ${it.name}")
            return it 
        }
        
        Log.w("VoiceManager", "❌ No female voice found!")
        return null
    }
    
    // Helper to get male voice (prefer British English)
    // Uses the SAME voice names as iOS for consistency
    @android.annotation.TargetApi(android.os.Build.VERSION_CODES.M)
    private fun getMaleVoice(tts: TextToSpeech): android.speech.tts.Voice? {
        val voices = tts.voices
        // Exact same lists as iOS
        val femaleVoiceNames = listOf(
            "samantha", "karen", "susan", "victoria", "kate", "zira", "hazel",
            "sarah", "emily", "linda", "lisa", "amy", "anna"
        )
        val maleVoiceNames = listOf(
            "daniel", "alex", "tom", "lee", "oliver", "richard", "mark",
            "david", "james", "john", "paul", "nick"
        )
        
        Log.d("VoiceManager", "🔍 Searching for MALE voice (iOS-compatible)...")
        Log.d("VoiceManager", "   Total voices available: ${voices?.size ?: 0}")
        
        // Try by name first (same order as iOS: any English, not just GB/US)
        for (maleName in maleVoiceNames) {
            voices?.firstOrNull { voice ->
                voice.locale.language == "en" && 
                voice.name.contains(maleName, ignoreCase = true)
            }?.let { 
                Log.d("VoiceManager", "✅ Found male voice by name ($maleName): ${it.name} (${it.locale})")
                return it 
            }
        }
        
        // Exclude known female voices (same as iOS)
        voices?.firstOrNull { voice ->
            voice.locale.language == "en" && 
            !femaleVoiceNames.any { voice.name.contains(it, ignoreCase = true) }
        }?.let { 
            Log.d("VoiceManager", "✅ Found voice (excluding female): ${it.name} (${it.locale})")
            return it 
        }
        
        Log.w("VoiceManager", "❌ No male voice found!")
        return null
    }
    
    fun stopSpeaking() {
        textToSpeech?.let { tts ->
            // Force stop and clear queue
            tts.stop()
            // Small delay to ensure TTS is fully stopped before next operation
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                // Ensure it's still stopped
                tts.stop()
            }, 50)
        }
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

