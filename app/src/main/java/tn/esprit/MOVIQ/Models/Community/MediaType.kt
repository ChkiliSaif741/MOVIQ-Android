package tn.esprit.MOVIQ.Models.Community

import com.google.gson.annotations.SerializedName

enum class MediaType(val value: String) {
    @SerializedName("image") IMAGE("image"),
    @SerializedName("video") VIDEO("video"),
    @SerializedName("gif") GIF("gif");

    companion object {
        fun fromValue(value: String): MediaType? {
            return values().find { it.value == value }
        }
    }
}
