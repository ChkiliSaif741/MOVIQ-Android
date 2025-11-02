package tn.esprit.planora.Models

import kotlinx.serialization.Serializable

@Serializable
data class OtpVerify(val contact:String, val otp: String)

@Serializable
data class Reset(val resetToken: String)
