package tn.esprit.MOVIQ.Models

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

data class UserProfile(
    @SerializedName("_id")
    val id: String,
    val email: String,
    val username: String,
    val dateOfBirth: String? = null,
    val gender: String? = null,
    val bio: String? = null,
    val avatar: String? = null,
    val country: String? = null,
    val preferredLanguages: List<String>? = null,
    val favoriteGenres: List<String>? = null,
    val watchFrequency: String? = null,
    val hasCompletedSetup: Boolean = false
)
@Serializable
data class UpdateUserData(
    val username: String? = null,
    val dateOfBirth: String,
    val gender: String,
    val bio: String? = null,
    val country: String? = null,
    val preferredLanguages: List<String>? = null,
    val favoriteGenres: List<String>? = null,
    val watchFrequency: String? = null
)

data class OnboardingData(
    val username: String,
    val gender: String,
    val dateOfBirth: String,
    val bio: String?
)
