package tn.esprit.planora.entities

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponse(val data: UserLogin,val message: String,val isError: Boolean)
