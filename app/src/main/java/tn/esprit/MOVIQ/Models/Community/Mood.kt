package tn.esprit.MOVIQ.Models.Community

import androidx.compose.ui.graphics.Color
import com.google.gson.annotations.SerializedName

enum class Mood(val value: String) {
    @SerializedName("happy") HAPPY("happy"),
    @SerializedName("sad") SAD("sad"),
    @SerializedName("neutral") NEUTRAL("neutral"),
    @SerializedName("thriller") THRILLER("thriller"),
    @SerializedName("excited") EXCITED("excited"),
    @SerializedName("angry") ANGRY("angry");

    val color: Color
        get() = when (this) {
            HAPPY -> Color(0xFFFFEB3B)
            SAD -> Color(0xFF2196F3)
            NEUTRAL -> Color(0xFF9E9E9E)
            THRILLER -> Color(0xFF9C27B0)
            EXCITED -> Color(0xFFFF9800)
            ANGRY -> Color(0xFFF44336)
        }

    val emoji: String
        get() = when (this) {
            HAPPY -> "😊"
            SAD -> "😢"
            NEUTRAL -> "😐"
            THRILLER -> "😱"
            EXCITED -> "🤩"
            ANGRY -> "😠"
        }

    val icon: String
        get() = when (this) {
            HAPPY -> "😊" // Will use actual icon resources in composables
            SAD -> "🌧️"
            NEUTRAL -> "😐"
            THRILLER -> "⚡"
            EXCITED -> "⭐"
            ANGRY -> "🔥"
        }

    companion object {
        fun fromValue(value: String): Mood? {
            return values().find { it.value == value }
        }
    }
}
