package tn.esprit.MOVIQ.ViewModel

import android.media.MediaRecorder
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.AudioAnalysisResult
import tn.esprit.MOVIQ.services.CineEarService
import java.io.File
import java.util.Timer
import java.util.TimerTask

class CineEarViewModel(private val cineEarService: CineEarService) : ViewModel() {

    private val _uiState = MutableStateFlow<CineEarUiState>(CineEarUiState.Idle)
    val uiState: StateFlow<CineEarUiState> = _uiState

    private val _audioPower = MutableStateFlow(0f)
    val audioPower: StateFlow<Float> = _audioPower

    private var mediaRecorder: MediaRecorder? = null
    private var audioFile: File? = null
    private var timer: Timer? = null

    fun startRecording(outputFile: File) {
        try {
            audioFile = outputFile
            mediaRecorder = MediaRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(outputFile.absolutePath)
                prepare()
                start()
            }
            _uiState.value = CineEarUiState.Recording

            // Start timer for audio visualization
            timer = Timer()
            timer?.schedule(object : TimerTask() {
                override fun run() {
                    mediaRecorder?.let {
                        val amplitude = it.maxAmplitude
                        // Normalize amplitude (0-32767) to 0-1 range roughly
                        val power = (amplitude / 32767f).coerceIn(0f, 1f)
                        _audioPower.value = power
                    }
                }
            }, 0, 100)

        } catch (e: Exception) {
            _uiState.value = CineEarUiState.Error("Recording failed: ${e.message}")
        }
    }

    fun stopRecording() {
        try {
            mediaRecorder?.stop()
            mediaRecorder?.release()
            mediaRecorder = null
            timer?.cancel()
            timer = null
            _audioPower.value = 0f

            analyzeRecording()
        } catch (e: Exception) {
            _uiState.value = CineEarUiState.Error("Stop recording failed: ${e.message}")
        }
    }

    private fun analyzeRecording() {
        val file = audioFile ?: return
        _uiState.value = CineEarUiState.Analyzing

        viewModelScope.launch {
            val result = cineEarService.analyzeAudio(file)
            if (result != null) {
                _uiState.value = CineEarUiState.Success(result)
            } else {
                _uiState.value = CineEarUiState.Error("Analysis failed")
            }
        }
    }

    fun reset() {
        _uiState.value = CineEarUiState.Idle
    }
}

sealed class CineEarUiState {
    object Idle : CineEarUiState()
    object Recording : CineEarUiState()
    object Analyzing : CineEarUiState()
    data class Success(val result: AudioAnalysisResult) : CineEarUiState()
    data class Error(val message: String) : CineEarUiState()
}
