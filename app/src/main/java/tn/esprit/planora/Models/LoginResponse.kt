package tn.esprit.planora.Models

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponse(val data: UserLogin,val message: String,val isError: Boolean)
