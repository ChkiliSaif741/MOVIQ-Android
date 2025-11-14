package tn.esprit.MOVIQ.Models

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponse(
    val accessToken: String,
    val refreshToken: String,
    val userId: String? = null,
    val email: String? = null,
    val username: String? = null,
    val hasCompletedSetup: Boolean? = null,
    val message: String? = null
)
