package tn.esprit.MOVIQ.Models

import com.google.gson.annotations.SerializedName

data class AudioAnalysisResult(
    val success: Boolean,
    val confidence: Double,
    val type: String, // "movie", "series", "trailer", "unknown"
    val title: String?,
    val year: Int?,
    @SerializedName("scene_type") val sceneType: String?,
    @SerializedName("actors_detected") val actorsDetected: List<String>?,
    @SerializedName("audio_signature") val audioSignature: AudioSignature?,
    @SerializedName("psychological_impact") val psychologicalImpact: String?,
    val recommendations: Recommendations?,
    @SerializedName("blind_mode_question") val blindModeQuestion: String?,
    @SerializedName("social_message") val socialMessage: String?,
    val transcription: String?
)

data class AudioSignature(
    @SerializedName("music_style") val musicStyle: String?,
    @SerializedName("dominant_emotion") val dominantEmotion: String?,
    val environment: String?
)

data class Recommendations(
    val similar: List<String>,
    val opposite: List<String>,
    @SerializedName("hidden_gem") val hiddenGem: String
)
