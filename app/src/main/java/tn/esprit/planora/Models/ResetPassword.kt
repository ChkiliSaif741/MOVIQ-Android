package tn.esprit.planora.Models

import kotlinx.serialization.Serializable

@Serializable
data class ResetPassword(val resetToken: String,val newPassword: String)
