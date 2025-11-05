package tn.esprit.planora.Models

import kotlinx.serialization.Serializable

@Serializable
data class LogoutResponse(
    val statusCode: Int,
    val message: String
)